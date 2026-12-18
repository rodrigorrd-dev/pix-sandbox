# Runbook — O ambiente não sobe

1. O ms está ao lado? `ls ../ms-pix-manager/docker-compose.yml` (ou defina `MS_PIX_MANAGER_DIR`).
2. Quem está doente: `docker compose ps` e `docker compose logs --tail=100 <serviço>`.
3. `secrets ... no such file`: faltam os certificados. `./scripts/gen-mtls-certs.sh`.
4. Porta ocupada: outro ambiente usa a mesma porta ou o mesmo `container_name`. Rodando o compose do próprio ms? Derrube-o antes
   com `docker compose down` (**sem** `-v`, que apaga os dados).
5. O app não sobe e o log cita `PIX_MTLS_*`: a versão do ms e os segredos não combinam; veja [contratos](../06-events-messaging.md).

## Serviço reiniciando sem parar
As peças, o app e a tela usam `restart: on-failure:10`: depois de 10 falhas seguidas o contêiner fica parado (`Exited`) em vez de
subir e cair para sempre gastando CPU. Isso acontece quando Postgres ou Kafka estão fora. Suba a infraestrutura e religue:
`docker compose up -d` (ou `./up.sh`). Para ver quem está em loop: `docker inspect -f '{{.Name}} {{.RestartCount}}' $(docker ps -aq)`.

## Recomeçar do zero
`docker compose down -v` apaga **todos os dados** locais (bancos, tópicos). Só use se puder perdê-los.
