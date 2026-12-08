# DTAComp
![status](https://img.shields.io/badge/Status-Em_Desenvolvimento-yellow)
![versão](https://img.shields.io/badge/Versão-Nenhuma-red)
![license](https://img.shields.io/badge/Licença-MIT-green)

Plataforma de Divulgação de Trabalhos Acadêmicos do curso de Ciência da Computação - UFMA.

Projeto realizado como requisito para conclusão da disciplina Laboratório de Programação, 
sob a supervisão do docente Geraldo Braz Júnior.

## Executando com Docker

A arquitetura em containers é composta por 4 serviços e 3 volumes persistentes:

- **proxy** (`nginx`): ponto de entrada na porta `8081` (configurável via `APP_PORT`), roteando as requisições da API para `api:8080` e o restante para `front:80`.
- **front** (`react` + `vite` + `nginx`): interface web compilada.
- **api** (`spring boot` + Java 21): backend usando o perfil `docker` e volumes dedicados para arquivos:
  - `imagens_data` montado em `/app/storage/imagens`
  - `pdfs_data` montado em `/app/storage/pdf`
- **postgres** (`postgres:17-alpine`): banco de dados com volume `pgdata` montado em `/var/lib/postgresql/data`.

### Passo a passo

1. Crie o arquivo `.env` a partir do exemplo:
   ```bash
   cp .env.example .env
   ```
2. Suba todos os containers:
   ```bash
   docker compose up -d --build
   ```
3. Acesse a aplicação em `http://localhost:8081`.


## Implantação (Render + Vercel + Supabase + Cloudflare R2)

O navegador carrega o front da Vercel e chama `https://<proxy>.onrender.com/api`; o proxy repassa
para a API, que usa o Supabase (banco) e o R2 (imagens e PDFs).

### 1. Supabase
- Use a conexão **Session pooler** (a conexão direta é somente IPv6).
- **Desative a Data API** (ou ative RLS em todas as tabelas). A API cria as tabelas no schema `public`
  sem RLS, e a tabela `usuario` contém hashes de senha.

### 2. Cloudflare R2
Crie um bucket **privado** e um token com leitura e escrita apenas nele.

### 3. Render: API
Web Service (Docker), *Root Directory* `api`, *Health Check Path* `/hello`.

| Variável | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `docker` |
| `DB_URL` | `jdbc:postgresql://<host-do-pooler>:5432/postgres?sslmode=require` |
| `DB_USERNAME` | `postgres.<ref-do-projeto>` |
| `DB_PASSWORD` | senha do banco |
| `DB_POOL_SIZE` | `5` |
| `JWT_SECRET` | segredo forte (`openssl rand -base64 48`); não use o padrão |
| `CORS_ORIGINS` | `https://<app>.vercel.app` (sem barra no final) |
| `STORAGE_TYPE` | `r2` |
| `R2_ENDPOINT` | `https://<account-id>.r2.cloudflarestorage.com` |
| `R2_BUCKET`, `R2_ACCESS_KEY_ID`, `R2_SECRET_ACCESS_KEY` | dados do bucket e do token |

### 4. Render: proxy
Web Service (Docker), *Root Directory* `proxy`, com `API_UPSTREAM=https://<api>.onrender.com`
(sem barra no final).

### 5. Vercel
*Root Directory* `front`, preset Vite, com `VITE_API_URL=https://<proxy>.onrender.com/api`.

### 6. Primeiro administrador
Cadastre-se pela aplicação e execute no SQL Editor do Supabase:

```sql
update usuario set perfil = 2 where email = 'seu-email';
```

No plano gratuito do Render os serviços hibernam, então a primeira requisição pode demorar.
