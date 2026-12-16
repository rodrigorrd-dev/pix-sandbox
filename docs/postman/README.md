# Postman

`pix-sandbox.postman_collection.json` é **gerada** dos OpenAPI: `python3 docs/postman/generate-collection.py`.

As peças exigem mTLS. No Postman, em *Settings → Certificates*, informe a CA `.secrets/mtls/ca.crt` e, para `localhost` nas portas
18090 a 18093, o certificado `operator.crt`, a chave `operator.key` e a senha que está em `.secrets/mtls/password`.
