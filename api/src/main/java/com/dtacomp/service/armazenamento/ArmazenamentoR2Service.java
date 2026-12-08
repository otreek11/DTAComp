package com.dtacomp.service.armazenamento;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import com.dtacomp.exception.RecursoNaoEncontradoException;

/** Armazenamento no Cloudflare R2 (API compatível com S3). Ativo com app.storage.tipo=r2. */
@Service
@ConditionalOnProperty(name = "app.storage.tipo", havingValue = "r2")
public class ArmazenamentoR2Service implements ArmazenamentoService {

    private static final Pattern PASTA_OU_EXTENSAO = Pattern.compile("[a-z0-9]{1,10}");

    private final S3Client s3;
    private final String bucket;

    @Autowired
    public ArmazenamentoR2Service(@Value("${app.storage.r2.endpoint}") String endpoint,
                                  @Value("${app.storage.r2.bucket}") String bucket,
                                  @Value("${app.storage.r2.access-key-id}") String accessKeyId,
                                  @Value("${app.storage.r2.secret-access-key}") String secretAccessKey) {
        this(criarCliente(endpoint, accessKeyId, secretAccessKey), bucket);
    }

    ArmazenamentoR2Service(S3Client s3, String bucket) {
        if (bucket == null || bucket.isBlank()) {
            throw new IllegalStateException("R2_BUCKET não configurado");
        }
        this.s3 = s3;
        this.bucket = bucket;
    }

    private static S3Client criarCliente(String endpoint, String accessKeyId, String secretAccessKey) {
        if (endpoint.isBlank() || accessKeyId.isBlank() || secretAccessKey.isBlank()) {
            throw new IllegalStateException(
                    "Configure R2_ENDPOINT, R2_ACCESS_KEY_ID e R2_SECRET_ACCESS_KEY");
        }
        return S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of("auto"))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKeyId, secretAccessKey)))
                // O R2 não aceita o envio em blocos assinados (aws-chunked)
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true)
                        .chunkedEncodingEnabled(false)
                        .build())
                // O R2 não suporta os checksums que o SDK envia por padrão
                .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
                .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
                .build();
    }

    @Override
    public String salvar(String pasta, String extensao, InputStream conteudo) {
        String pastaNorm = pasta == null ? "" : pasta.toLowerCase(Locale.ROOT);
        String extNorm = extensao == null ? "" : extensao.toLowerCase(Locale.ROOT);
        if (!PASTA_OU_EXTENSAO.matcher(pastaNorm).matches()
                || !PASTA_OU_EXTENSAO.matcher(extNorm).matches()) {
            throw new IllegalStateException("Pasta ou extensão de armazenamento inválida");
        }

        String chave = pastaNorm + "/" + UUID.randomUUID() + "." + extNorm;
        try {
            // Arquivos são limitados a 20 MB, então cabem em memória
            byte[] bytes = conteudo.readAllBytes();
            s3.putObject(r -> r.bucket(bucket).key(chave), RequestBody.fromBytes(bytes));
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao gravar arquivo", e);
        }
        return chave;
    }

    @Override
    public Resource carregar(String chave) {
        if (chave == null || chave.isBlank()) {
            throw new RecursoNaoEncontradoException("Arquivo não encontrado");
        }
        try {
            return new ByteArrayResource(
                    s3.getObjectAsBytes(r -> r.bucket(bucket).key(chave)).asByteArray());
        } catch (NoSuchKeyException e) {
            throw new RecursoNaoEncontradoException("Arquivo não encontrado", e);
        }
    }

    @Override
    public boolean existe(String chave) {
        if (chave == null || chave.isBlank()) {
            return false;
        }
        try {
            s3.headObject(r -> r.bucket(bucket).key(chave));
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

    @Override
    public void remover(String chave) {
        if (chave == null || chave.isBlank()) {
            return;
        }
        s3.deleteObject(r -> r.bucket(bucket).key(chave));
    }
}
