# Front de teste (SÓ DEV, docs/specs/06-front-web.md). Sem dependências: não há npm install.
FROM node:26-alpine
RUN apk upgrade --no-cache && rm -rf /usr/local/lib/node_modules /usr/local/bin/npm /usr/local/bin/npx
WORKDIR /app
COPY package.json ./
COPY src src
COPY public public
USER node
ENV HOST=0.0.0.0 PORT=3000
EXPOSE 3000
ENTRYPOINT ["node", "src/server.mjs"]
