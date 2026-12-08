# syntax=docker/dockerfile:1

FROM nginx:1.29-alpine
COPY default.conf.template /etc/nginx/templates/default.conf.template

# API_UPSTREAM: URL da API, sem barra no final (obrigatória em produção).
# API_HOST_HEADER: por padrão envia o host da própria API, como o Render exige.
ENV PORT=80 \
    API_UPSTREAM=http://api:8080 \
    API_HOST_HEADER="\$proxy_host"
EXPOSE 80
