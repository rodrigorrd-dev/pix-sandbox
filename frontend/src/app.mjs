import http from 'node:http';
import { readFile } from 'node:fs/promises';
import { resolveRoute } from './routes.mjs';
import { request, tokenProvider } from './upstream.mjs';

const PUBLIC = new URL('../public/', import.meta.url);
const STATIC = {
  '/': ['index.html', 'text/html'],
  '/app.js': ['app.js', 'text/javascript'],
  '/flow.js': ['flow.js', 'text/javascript'],
  '/style.css': ['style.css', 'text/css'],
};
const SECURITY_HEADERS = {
  'content-security-policy': "default-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'self'",
  'x-content-type-options': 'nosniff',
  'referrer-policy': 'no-referrer',
  'cache-control': 'no-store',
};
const FORWARDED = ['content-type', 'idempotency-key', 'if-match', 'if-none-match'];
const MAX_BODY = 64 * 1024;

export function createApp(config, deps = {}) {
  const call = deps.request ?? request;
  const token = deps.token ?? tokenProvider(config);

  const send = (response, status, body, headers = {}) => {
    response.writeHead(status, { ...SECURITY_HEADERS, ...headers });
    response.end(body);
  };
  const json = (response, status, value) =>
    send(response, status, JSON.stringify(value), { 'content-type': 'application/json; charset=utf-8' });

  async function readBody(incoming) {
    const chunks = [];
    let size = 0;
    for await (const chunk of incoming) {
      size += chunk.length;
      if (size > MAX_BODY) return null;
      chunks.push(chunk);
    }
    return Buffer.concat(chunks);
  }

  /** Qualquer resposta HTTP abaixo de 500 = serviço no ar. */
  async function health() {
    const probes = { ms: '/actuator/health', ledger: '/actuator/health', spi: '/actuator/health', utilities: '/mock/v1/accounts' };
    const results = await Promise.all(Object.entries(probes).map(async ([name, path]) => {
      try {
        const response = await call(config.targets[name] + path, { tls: config.tls, timeout: 3000 });
        return [name, response.status < 500];
      } catch {
        return [name, false];
      }
    }));
    return Object.fromEntries(results);
  }

  async function proxy(incoming, response, url) {
    const path = url.pathname.slice('/proxy'.length);
    const target = resolveRoute(incoming.method, path);
    if (!target) return json(response, 404, { detail: 'Rota não permitida (BR-WEB-01).' });
    if (incoming.method !== 'GET' && incoming.headers['x-pix-web'] !== '1') {
      return json(response, 403, { detail: 'Falta o cabeçalho X-Pix-Web (BR-WEB-03).' });
    }
    const body = await readBody(incoming);
    if (body === null) return json(response, 413, { detail: 'Corpo grande demais.' });
    const headers = {};
    for (const name of FORWARDED) if (incoming.headers[name]) headers[name] = incoming.headers[name];
    if (target === 'ms') {
      headers.authorization = 'Bearer ' + await token(path.startsWith('/api/pix/') ? 'pix-partner-dev' : 'pix-backoffice-dev');
    }
    const answer = await call(config.targets[target] + path + url.search, {
      method: incoming.method, headers, body: body.length ? body : undefined, tls: config.tls,
    });
    const out = {};
    for (const name of ['content-type', 'etag', 'retry-after']) if (answer.headers[name]) out[name] = answer.headers[name];
    return send(response, answer.status, answer.body, out);
  }

  return http.createServer(async (incoming, response) => {
    try {
      // BR-WEB-02
      if (!/^(localhost|127\.0\.0\.1)(:\d+)?$/.test(incoming.headers.host ?? '')) {
        return json(response, 421, { detail: 'Host não aceito (BR-WEB-02).' });
      }
      const url = new URL(incoming.url, 'http://localhost');
      if (url.pathname.startsWith('/proxy/')) {
        // o caminho CRU é o que se confere: new URL() já resolveria "..", escondendo a tentativa
        if (incoming.url.split('?')[0] !== url.pathname) return json(response, 404, { detail: 'Caminho inválido (BR-WEB-01).' });
        return await proxy(incoming, response, url);
      }
      if (url.pathname === '/health') return json(response, 200, await health());
      if (url.pathname === '/favicon.ico') return send(response, 204);
      const file = STATIC[url.pathname];
      if (incoming.method === 'GET' && file) {
        return send(response, 200, await readFile(new URL(file[0], PUBLIC)), { 'content-type': `${file[1]}; charset=utf-8` });
      }
      return json(response, 404, { detail: 'Não encontrado.' });
    } catch (error) {
      console.error('Falha ao atender', incoming.method, incoming.url?.split('?')[0], error.message);
      if (!response.headersSent) json(response, 502, { detail: 'Serviço de destino indisponível.' });
    }
  });
}
