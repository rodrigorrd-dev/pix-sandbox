/** BR-WEB-01: lista de permissões. O que não está aqui não é repassado. */
const ID = '[A-Za-z0-9._@+-]+';

const RULES = [
  ['ms', 'POST', '/v1/payment-orders'],
  ['ms', 'GET', `/v1/payment-orders/${ID}`],
  ['ms', 'GET', '/v1/pix-keys'],
  ['ms', 'POST', '/v1/pix-keys'],
  ['ms', 'GET', `/v1/pix-keys/${ID}`],
  ['ms', 'POST', `/v1/pix-keys/${ID}/deletion`],
  ['ms', 'POST', `/v1/pix-keys/${ID}/ownership-proof/(challenges|verifications)`],
  ['ms', 'PUT', `/api/pix/v2/cob/${ID}`],
  ['ms', 'GET', `/api/pix/v2/cob/${ID}`],
  ['ms', 'GET', `/api/pix/v2/pix/${ID}`],
  ['ms', 'PUT', `/api/pix/v2/pix/${ID}/devolucao/${ID}`],
  ['ms', 'GET', `/api/pix/v2/pix/${ID}/devolucao/${ID}`],
  ['ms', 'PUT', `/api/pix/v2/webhook/${ID}`],
  ['ms', 'POST', '/v1/scheduled-payments'],
  ['ms', 'GET', `/v1/scheduled-payments/${ID}(/occurrences)?`],
  ['ms', 'POST', `/v1/scheduled-payments/${ID}/cancellation`],
  ['ms', 'POST', '/v1/med-cases'],
  ['ms', 'GET', `/v1/med-cases/${ID}(/history)?`],
  ['ms', 'POST', `/v1/med-cases/${ID}/(acceptance|refund)`],
  ['ms', 'POST', '/v1/automatic-authorizations'],
  ['ms', 'POST', `/v1/automatic-authorizations/${ID}/(approval|cancellation|charges)`],
  ['ms', 'POST', `/v1/automatic-authorizations/${ID}/charges/${ID}/cancellation`],
  ['ledger', 'GET', `/ledger/v1/accounts/${ID}(/statement)?`],
  ['spi', 'POST', '/spi/v1/simulations/incoming-pix'],
  ['spi', 'PUT', '/spi/v1/simulations/auto-settle'],
  ['utilities', 'GET', '/mock/v1/accounts'],
  ['utilities', 'POST', '/mock/v1/br-codes'],
  ['utilities', 'GET', '/otp/v1/last'],
  ['utilities', 'GET', '/webhook-receiver/last'],
].map(([target, method, path]) => ({ target, method, path: new RegExp(`^${path}$`) }));

export function resolveRoute(method, pathname) {
  // sem "..", barra codificada ou barra invertida: o caminho conferido é o mesmo que o destino vai ler
  if (/(^|\/)\.{1,2}(\/|$)|%2f|%5c|%2e|\\/i.test(pathname)) return null;
  return RULES.find((rule) => rule.method === method && rule.path.test(pathname))?.target ?? null;
}
