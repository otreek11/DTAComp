import { useEffect, useState } from "react";
import { fetchArquivo } from "../../services/api.js";

/**
 * Exibe um PDF da API. O arquivo é baixado com o token e entregue ao navegador
 * como URL temporária (blob:), para que trabalhos não publicados também abram.
 */
export function PdfViewer({ caminho, titulo }) {
  const [estado, setEstado] = useState({}); // { caminho, url } | { caminho, erro }

  useEffect(() => {
    const controle = new AbortController();
    let url;
    fetchArquivo(caminho, { signal: controle.signal })
      .then((blob) => {
        if (controle.signal.aborted) return;
        url = URL.createObjectURL(blob);
        setEstado({ caminho, url });
      })
      .catch(() => {
        if (!controle.signal.aborted) setEstado({ caminho, erro: true });
      });
    return () => {
      controle.abort();
      if (url) URL.revokeObjectURL(url);
    };
  }, [caminho]);

  // Ignora o resultado de um arquivo anterior enquanto o novo carrega.
  if (estado.caminho !== caminho) return <p className="dta-meta" role="status">Carregando PDF…</p>;
  if (estado.erro) return <p className="dta-meta" role="alert">Não foi possível carregar o PDF.</p>;

  return (
    <object
      data={estado.url}
      type="application/pdf"
      className="dta-revisao__pdf-viewer"
      aria-label={`PDF do trabalho: ${titulo}`}
    >
      <p className="dta-meta">
        Seu navegador não exibe PDFs aqui.{" "}
        <a href={estado.url} target="_blank" rel="noreferrer">Abrir em nova aba</a>
      </p>
    </object>
  );
}
