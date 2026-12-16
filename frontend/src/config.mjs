import { readFileSync, existsSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

const LOCAL_SECRETS = fileURLToPath(new URL('../../.secrets/mtls/', import.meta.url));

/** Variável secreta (SPEC 05): PEM no próprio valor, `file:caminho`, `/run/secrets/<NOME>` ou o par local de dev. */
export function secret(env, name, localFile, secretsDir = '/run/secrets') {
  const value = env[name];
  if (value) return value.startsWith('file:') ? readFileSync(value.slice(5), 'utf8') : value;
  for (const path of [`${secretsDir}/${name}`, LOCAL_SECRETS + localFile]) {
    if (existsSync(path)) return readFileSync(path, 'utf8');
  }
  throw new Error(`Falta ${name}. Gere os pares com ./scripts/gen-mtls-certs.sh ou defina a variável.`);
}

export function loadConfig(env = process.env) {
  return {
    host: env.HOST ?? '127.0.0.1',
    port: Number(env.PORT ?? 18000),
    targets: {
      ms: env.PIX_API_URL ?? 'http://localhost:8088',
      ledger: env.LEDGER_URL ?? 'https://localhost:18092',
      spi: env.SPI_URL ?? 'https://localhost:18093',
      utilities: env.UTILITIES_URL ?? 'https://localhost:18090',
    },
    tokenUrl: env.KEYCLOAK_TOKEN_URL ?? 'http://localhost:18180/realms/pix/protocol/openid-connect/token',
    // o Keycloak de dev assina o emissor pelo Host do pedido; o app só aceita o emissor público (localhost)
    tokenHost: env.KEYCLOAK_PUBLIC_HOST,
    clientSecret: env.PIX_CLIENT_SECRET ?? 'dev-secret-local-only',
    tls: {
      cert: secret(env, 'PIX_MTLS_CERTIFICATE', 'operator.crt'),
      key: secret(env, 'PIX_MTLS_PRIVATE_KEY', 'operator.key'),
      passphrase: secret(env, 'PIX_MTLS_PRIVATE_KEY_PASSWORD', 'password').trim(),
      ca: secret(env, 'PIX_MTLS_CA', 'ca.crt'),
    },
  };
}
