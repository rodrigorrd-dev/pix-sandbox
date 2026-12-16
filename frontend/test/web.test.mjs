import { after, before, describe, it } from 'node:test';
import assert from 'node:assert/strict';
import http from 'node:http';
import { createApp } from '../src/app.mjs';
import { loadConfig, secret } from '../src/config.mjs';
import { request as upstreamRequest, tokenProvider } from '../src/upstream.mjs';
import { resolveRoute } from '../src/routes.mjs';
import { cents, createApi, day, runFlow, STEPS, until } from '../public/flow.js';
import { fakeBank } from './fake-bank.mjs';

const calls = [];
const app = createApp(
  { targets: { ms: 'http://ms', ledger: 'https://ledger', spi: 'https://spi', utilities: 'https://utl' }, tls: {} },
  {
    token: async (client) => 'token-de-' + client,
    request: async (url, options) => {
      calls.push({ url, options });
      return { status: 200, headers: { 'content-type': 'application/json', etag: '"1"', 'set-cookie': 'x' }, body: Buffer.from('{}') };
    },
  },
);
let port;

before(() => new Promise((resolve) => app.listen(0, '127.0.0.1', () => { port = app.address().port; resolve(); })));
after(() => app.close());

/** http.request (e não fetch) para controlar o Host e mandar o caminho cru. */
function send(path, { method = 'GET', headers = {} } = {}) {
  return new Promise((resolve, reject) => {
    http.request({ host: '127.0.0.1', port, path, method, headers }, (response) => {
      let body = '';
      response.on('data', (chunk) => { body += chunk; });
      response.on('end', () => resolve({ status: response.statusCode, headers: response.headers, body }));
    }).on('error', reject).end();
  });
}

describe('BR-WEB-01 lista de permissões', () => {
  it('aceita as rotas do fluxo', () => {
    assert.equal(resolveRoute('GET', '/ledger/v1/accounts/abc/statement'), 'ledger');
    assert.equal(resolveRoute('POST', '/v1/payment-orders'), 'ms');
  });
  it('recusa o resto, inclusive fuga de caminho', () => {
    for (const path of ['/actuator/env', '/ledger/v1/reservations', '/v1/pix-keys/../med-cases', '/v1/pix-keys/%2e%2e', '/v1/pix-keys/a%2Fb']) {
      assert.equal(resolveRoute('GET', path), null, path);
    }
    assert.equal(resolveRoute('DELETE', '/v1/payment-orders'), null);
  });
  it('responde 404 sem repassar', async () => {
    const before = calls.length;
    assert.equal((await send('/proxy/ledger/v1/reservations', { method: 'POST', headers: { 'x-pix-web': '1' } })).status, 404);
    assert.equal((await send('/proxy/v1/pix-keys/x/../../payment-orders/1')).status, 404);
    assert.equal(calls.length, before);
  });
});

describe('proteções do BFF', () => {
  it('BR-WEB-02 recusa Host estranho', async () => {
    assert.equal((await send('/', { headers: { host: 'evil.example' } })).status, 421);
  });
  it('BR-WEB-03 escrita exige X-Pix-Web', async () => {
    assert.equal((await send('/proxy/v1/payment-orders', { method: 'POST' })).status, 403);
  });
  it('BR-WEB-04 escolhe o token pela rota e não devolve cabeçalhos de sessão', async () => {
    const answer = await send('/proxy/api/pix/v2/cob/tx1');
    assert.equal(calls.at(-1).options.headers.authorization, 'Bearer token-de-pix-partner-dev');
    assert.equal(answer.headers.etag, '"1"');
    assert.equal(answer.headers['set-cookie'], undefined);
    await send('/proxy/v1/pix-keys');
    assert.equal(calls.at(-1).options.headers.authorization, 'Bearer token-de-pix-backoffice-dev');
    await send('/proxy/ledger/v1/accounts/1');
    assert.equal(calls.at(-1).options.headers.authorization, undefined);
  });
  it('serve a tela com CSP', async () => {
    const page = await send('/');
    assert.equal(page.status, 200);
    assert.match(page.headers['content-security-policy'], /default-src 'self'/);
    assert.equal((await send('/flow.js')).status, 200);
    assert.equal((await send('/../src/config.mjs')).status, 404);
  });
});

describe('configuração e fluxo', () => {
  it('SPEC 05 a variável secreta aceita o PEM direto e acusa a falta', () => {
    assert.equal(secret({ X: 'PEM' }, 'X', 'nao-existe'), 'PEM');
    assert.throws(() => secret({}, 'X', 'nao-existe', '/nao/existe'), /Falta X/);
  });
  it('dinheiro em centavos inteiros', () => {
    assert.equal(cents('10000.60'), 1000060);
  });
  it('BR-WEB-05 falha de uma etapa não interrompe as outras', async () => {
    const realFetch = globalThis.fetch;
    globalThis.fetch = async () => new Response('{"detail":"fora"}', { status: 503 });
    try {
      const states = [];
      const result = await runFlow(createApi('http://x'), (event) => states.push(event.state));
      assert.equal(result.passed, 0);
      assert.equal(states.filter((s) => s === 'fail').length, STEPS.length);
    } finally {
      globalThis.fetch = realFetch;
    }
  });
});

describe('BR-WEB-05 fluxo completo contra um banco de mentira', () => {
  it('passa as etapas todas, só por rotas que o BFF permite', async () => {
    const realFetch = globalThis.fetch;
    const bank = fakeBank();
    globalThis.fetch = bank.fetch;
    try {
      const failures = [];
      const result = await runFlow(createApi('http://x'), ({ state, title, info }) => state === 'fail' && failures.push(`${title}: ${info}`));
      assert.deepEqual(failures, []);
      assert.equal(result.passed, STEPS.length);
      for (const { method, path } of bank.calls) assert.notEqual(resolveRoute(method, path), null, `BR-WEB-01 ${method} ${path}`);
    } finally {
      globalThis.fetch = realFetch;
    }
  });
});

describe('BR-WEB-04 chamadas de saída', () => {
  let server;
  let url;
  let issued = 0;

  before(() => new Promise((resolve) => {
    server = http.createServer((incoming, response) => {
      if (incoming.url === '/lento') return undefined;
      let body = '';
      incoming.on('data', (chunk) => { body += chunk; });
      return incoming.on('end', () => {
        if (body.includes('client_id=recusado')) return response.writeHead(401).end();
        issued++;
        return response.end(JSON.stringify({ access_token: `t${issued}-${incoming.headers.host}`, expires_in: 300 }));
      });
    }).listen(0, '127.0.0.1', () => { url = `http://127.0.0.1:${server.address().port}`; resolve(); });
  }));
  after(() => server.close());

  it('reaproveita o token e manda o Host público pedido', async () => {
    const token = tokenProvider({ tokenUrl: url + '/token', tokenHost: 'localhost:18180', clientSecret: 's' });
    assert.equal(await token('a'), 't1-localhost:18180');
    assert.equal(await token('a'), 't1-localhost:18180');
    await assert.rejects(token('recusado'), /recusou o client recusado \(401\)/);
  });
  it('desiste depois do tempo limite', async () => {
    await assert.rejects(upstreamRequest(url + '/lento', { timeout: 50 }), /tempo esgotado/);
  });
});

describe('BFF diante de problemas', () => {
  it('corpo grande demais é 413, destino fora é 502 e /health aponta o que caiu', async () => {
    const down = createApp({ targets: { ms: 'http://ms', ledger: 'http://l', spi: 'http://s', utilities: 'http://u' }, tls: {} },
      { token: async () => 't', request: async () => { throw new Error('recusado'); } });
    await new Promise((resolve) => down.listen(0, '127.0.0.1', resolve));
    const base = `http://127.0.0.1:${down.address().port}`;
    const silence = console.error;
    console.error = () => {};
    try {
      assert.deepEqual(await (await fetch(base + '/health')).json(), { ms: false, ledger: false, spi: false, utilities: false });
      assert.equal((await fetch(base + '/proxy/v1/pix-keys')).status, 502);
      assert.equal((await fetch(base + '/proxy/v1/pix-keys', { method: 'POST', headers: { 'x-pix-web': '1' }, body: 'x'.repeat(70000) })).status, 413);
      assert.equal((await fetch(base + '/favicon.ico')).status, 204);
      assert.equal((await fetch(base + '/nada')).status, 404);
    } finally {
      console.error = silence;
      down.close();
    }
  });
  it('configuração: padrões só locais e segredos por variável', () => {
    const config = loadConfig({
      PIX_MTLS_CERTIFICATE: 'c', PIX_MTLS_PRIVATE_KEY: 'k', PIX_MTLS_PRIVATE_KEY_PASSWORD: 'p\n', PIX_MTLS_CA: 'ca',
    });
    assert.equal(config.host, '127.0.0.1');
    assert.equal(config.tls.passphrase, 'p');
    assert.equal(config.targets.ms, 'http://localhost:8088');
  });
  it('espera até a condição ou o tempo limite; datas em AAAA-MM-DD', async () => {
    let count = 0;
    assert.equal(await until(() => ++count, (v) => v === 3, { every: 1 }), 3);
    assert.equal(await until(() => 0, () => false, { timeout: 5, every: 1 }), 0);
    assert.equal(day(3, new Date(2026, 11, 30, 12)), '2027-01-02');
  });
});
