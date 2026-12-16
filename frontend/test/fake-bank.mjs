// Banco em memória com o mínimo do comportamento que o fluxo confere (saldos, estados e recusas por gatilho).
import { MINE, PAYER, MY_KEY } from '../public/flow.js';

export function fakeBank() {
  const balances = { [PAYER]: 1000000, [MINE]: 0 };
  const items = new Map();
  const calls = [];
  let sequence = 0;
  let webhook;
  let otp;
  const next = (prefix) => `${prefix}${++sequence}`;
  const reply = (status, data, etag) => new Response(data === undefined ? '' : JSON.stringify(data), {
    status, headers: etag ? { etag } : {},
  });
  const save = (item) => (items.set(item.id, item), item);
  const cents = (value) => Math.round(Number(value) * 100);

  function handle(method, path, query, body) {
    const parts = path.split('/').filter(Boolean);
    const last = parts.at(-1);
    let m;
    if ((m = path.match(/^\/ledger\/v1\/accounts\/([^/]+)$/))) return reply(200, { balance: (balances[m[1]] / 100).toFixed(2) });
    if (path === '/spi/v1/simulations/auto-settle') return reply(200, body);
    if (path === '/spi/v1/simulations/incoming-pix') {
      const endToEndId = next('E');
      balances[body.accountId] += cents(body.amount);
      if (body.txid) items.get(body.txid).status = 'CONCLUIDA';
      webhook = { signatureValid: true, timestampFresh: true, body: { pix: [{ endToEndId }] } };
      return reply(202, { endToEndId });
    }
    if (path === '/mock/v1/br-codes') return reply(200, { payload: `${body.key}|${body.amount}` });
    if (path === '/otp/v1/last') return reply(200, { code: otp, destination: query.get('destination') });
    if (path === '/webhook-receiver/last') return reply(200, webhook);

    if (parts[1] === 'payment-orders' && parts[2]) return reply(200, items.get(parts[2]));
    if (path === '/v1/payment-orders') {
      const [key, amount] = body.method === 'KEY' ? [body.destination.pixKey, body.amount] : body.qrPayload.split('|');
      const rejected = ['99.99', '88.88'].includes(amount);
      if (!rejected) {
        balances[body.payerAccountId] -= cents(amount);
        if (key === MY_KEY) balances[MINE] += cents(amount);
      }
      return reply(201, save({ id: next('o'), status: rejected ? 'REJECTED' : 'SETTLED', endToEndId: next('E') }));
    }
    if (parts[1] === 'pix-keys') {
      if (method === 'GET' && !parts[2]) {
        return reply(200, { content: [...items.values()].filter((i) => i.pixKeyType && i.status === 'ACTIVE') });
      }
      if (method === 'GET') return reply(200, items.get(parts[2]), '"1"');
      if (!parts[2]) {
        const status = body.pixKeyType === 'EMAIL' ? 'PENDING_OWNERSHIP_PROOF' : 'ACTIVE';
        return reply(201, save({ id: next('k'), pixKeyType: body.pixKeyType, status }));
      }
      if (last === 'challenges') return (otp = '123456', reply(202, {}));
      items.get(parts[2]).status = last === 'deletion' ? 'DELETED' : 'ACTIVE';
      return reply(200, items.get(parts[2]));
    }
    if ((m = path.match(/^\/api\/pix\/v2\/cob\/([^/]+)$/))) {
      if (method === 'PUT') return reply(201, save({ id: m[1], txid: m[1], status: 'ATIVA' }));
      return reply(200, items.get(m[1]));
    }
    if (path.startsWith('/api/pix/v2/webhook/')) return reply(200, body);
    if (path.includes('/devolucao/')) {
      if (method === 'PUT') return reply(201, save({ id: last, status: 'DEVOLVIDO', rtrId: next('D') }));
      return reply(200, items.get(last));
    }
    if (path.startsWith('/api/pix/v2/pix/')) return reply(200, {});
    if (parts[1] === 'scheduled-payments') {
      if (!parts[2]) return reply(201, save({ id: next('s'), status: 'ACTIVE' }));
      if (last === 'occurrences') return reply(200, [{}, {}, {}]);
      if (last === 'cancellation') items.get(parts[2]).status = 'CANCELLED';
      return reply(200, items.get(parts[2]), '"1"');
    }
    if (parts[1] === 'med-cases') {
      if (!parts[2]) return reply(201, save({ id: next('m'), status: 'OPEN' }));
      const medCase = items.get(parts[2]);
      if (last === 'acceptance') Object.assign(medCase, { status: 'ACCEPTED', blockedAmount: '20.00' });
      if (last === 'refund') medCase.status = 'CLOSED';
      return reply(200, medCase);
    }
    if (parts[1] === 'automatic-authorizations') {
      if (!parts[2]) return reply(201, save({ id: next('a'), status: 'CRIADA' }));
      if (last === 'approval') return reply(200, { status: 'APROVADA' });
      if (last === 'charges') return reply(201, { id: next('c'), status: 'ATIVA' });
      return reply(200, { status: 'CANCELADA' });
    }
    return reply(404, { detail: 'rota desconhecida ' + path });
  }

  return {
    calls,
    async fetch(url, { method, body }) {
      const { pathname, searchParams } = new URL(url);
      const path = pathname.replace(/^\/proxy/, '');
      calls.push({ method, path });
      return handle(method, path, searchParams, body ? JSON.parse(body) : undefined);
    },
  };
}
