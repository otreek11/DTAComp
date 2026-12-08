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

