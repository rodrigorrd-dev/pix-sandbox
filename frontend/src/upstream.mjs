import http from 'node:http';
import https from 'node:https';

/** Uma chamada HTTP(S); em HTTPS apresenta o certificado de cliente (SPEC 05). */
export function request(url, { method = 'GET', headers = {}, body, tls, timeout = 20000 } = {}) {
  const target = new URL(url);
  const secure = target.protocol === 'https:';
  return new Promise((resolve, reject) => {
    const outgoing = (secure ? https : http).request(
      target,
      { method, headers: { ...headers, ...(body ? { 'content-length': Buffer.byteLength(body) } : {}) }, ...(secure ? tls : {}) },
      (response) => {
        const chunks = [];
        response.on('data', (chunk) => chunks.push(chunk));
        response.on('end', () => resolve({ status: response.statusCode, headers: response.headers, body: Buffer.concat(chunks) }));
      },
    );
    outgoing.setTimeout(timeout, () => outgoing.destroy(new Error('tempo esgotado')));
    outgoing.on('error', reject);
    outgoing.end(body);
  });
}

/** client_credentials com cache até perto do vencimento. */
export function tokenProvider({ tokenUrl, tokenHost, clientSecret }) {
  const cache = new Map();
  return async (clientId) => {
    const cached = cache.get(clientId);
    if (cached && cached.until > Date.now()) return cached.token;
    const form = new URLSearchParams({ grant_type: 'client_credentials', client_id: clientId, client_secret: clientSecret });
    const response = await request(tokenUrl, {
      method: 'POST', body: form.toString(),
      headers: { 'content-type': 'application/x-www-form-urlencoded', ...(tokenHost ? { host: tokenHost } : {}) },
    });
    if (response.status !== 200) throw new Error(`Keycloak recusou o client ${clientId} (${response.status})`);
    const json = JSON.parse(response.body);
    cache.set(clientId, { token: json.access_token, until: Date.now() + (json.expires_in - 15) * 1000 });
    return json.access_token;
  };
}
