// Fluxo Pix completo (SPEC 06, BR-WEB-05). Usado pela tela e por `npm run flow`: sem DOM aqui.

export const PAYER = '00000000-0000-0000-0000-000000000001';
export const MINE = '00000000-0000-0000-0000-000000000002';
export const PAYER_KEY = '123e4567-e89b-42d3-a456-426655440000'; // chave Pix do seed de dev, não é segredo: gitleaks:allow
export const MY_KEY = 'minha.conta@example.com';
export const HOOK = 'https://mocks:8443/webhook-receiver/ok';
const SEED_KEY_ID = '22222222-2222-4222-8222-222222222222';

export const cents = (value) => Math.round(Number(value) * 100);
const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

/** Cliente das rotas do BFF. `base` vazio no navegador; URL completa no Node. */
export function createApi(base = '', onCall = () => {}) {
  return async function api(method, path, body, headers = {}) {
    const response = await fetch(base + '/proxy' + path, {
      method,
      headers: { 'X-Pix-Web': '1', ...(body ? { 'Content-Type': 'application/json' } : {}), ...headers },
      body: body ? JSON.stringify(body) : undefined,
    });
    const text = await response.text();
    let data = text;
    try { data = text ? JSON.parse(text) : null; } catch { /* JWS e outros textos */ }
    onCall({ method, path, status: response.status });
    return { status: response.status, data, etag: response.headers.get('etag') };
  };
}

export async function until(read, done, { timeout = 60000, every = 1000 } = {}) {
  const end = Date.now() + timeout;
  let value = await read();
  while (!done(value) && Date.now() < end) {
    await sleep(every);
    value = await read();
  }
  return value;
}

function must(condition, message) {
  if (!condition) throw new Error(message);
}

const explain = (r) => `${r.status} ${r.data?.code ?? ''} ${r.data?.detail ?? r.data?.message ?? ''}`.trim();
const random = () => crypto.randomUUID().replaceAll('-', '');

/** Data local AAAA-MM-DD daqui a `days` dias. */
export function day(days, from = new Date()) {
  const date = new Date(from);
  date.setDate(date.getDate() + days);
  return date.toLocaleDateString('en-CA');
}

export function actions(api) {
  const balance = async (account) => {
    const r = await api('GET', `/ledger/v1/accounts/${account}`);
    must(r.status === 200, 'saldo indisponível: ' + explain(r));
    return cents(r.data.balance);
  };

  const pay = async (fields, payer = PAYER) => {
    const r = await api('POST', '/v1/payment-orders', { payerAccountId: payer, ...fields }, { 'Idempotency-Key': crypto.randomUUID() });
    must(r.status === 201, 'pagamento recusado: ' + explain(r));
    return r.data;
  };

  const followOrder = (order, onChange = () => {}) => {
    let last;
    return until(async () => {
      const current = (await api('GET', `/v1/payment-orders/${order.id}`)).data;
      if (current.status !== last) onChange(last = current.status);
      return current;
    }, (o) => ['SETTLED', 'REJECTED', 'CANCELLED', 'FAILED'].includes(o.status));
  };

  const byKey = (key, amount) => ({ method: 'KEY', amount, destination: { pixKeyType: 'EMAIL', pixKey: key } });

  const incoming = async (accountId, amount, txid) => {
    const r = await api('POST', '/spi/v1/simulations/incoming-pix', { accountId, amount, ...(txid ? { txid } : {}) });
    must(r.status === 202, 'SPI simulado recusou: ' + explain(r));
    return r.data.endToEndId;
  };

  const brCode = async (key, amount) => {
    const r = await api('POST', '/mock/v1/br-codes', { key, amount, name: key === MY_KEY ? 'Minha Conta' : 'Fulano de Tal' });
    must(r.status === 200, 'BR Code não gerado: ' + explain(r));
    return r.data.payload;
  };

  const keyStatus = (id) => until(async () => (await api('GET', `/v1/pix-keys/${id}`)).data, (k) => k.status === 'ACTIVE');

  const deleteKey = async (id) => {
    const current = await api('GET', `/v1/pix-keys/${id}`);
    return api('POST', `/v1/pix-keys/${id}/deletion`, { reason: 'USER_REQUESTED' }, { 'If-Match': current.etag });
  };

  /** Limite de 5 chaves vivas por conta: remove as criadas por testes, nunca a do seed. */
  const freeKeys = async () => {
    const r = await api('GET', `/v1/pix-keys?accountId=${PAYER}&size=100`);
    must(r.status === 200, 'não listou as chaves: ' + explain(r));
    for (const key of r.data.content) {
      if (key.id !== SEED_KEY_ID && !['DELETED', 'REJECTED'].includes(key.status)) await deleteKey(key.id);
    }
  };

  const createKey = async (pixKeyType, pixKey) => {
    const r = await api('POST', '/v1/pix-keys', { accountId: PAYER, pixKeyType, ...(pixKey ? { pixKey } : {}) },
      { 'Idempotency-Key': crypto.randomUUID() });
    must(r.status === 201, 'chave recusada: ' + explain(r));
    return r.data;
  };

  const proveOwnership = async (id, email) => {
    const challenge = await api('POST', `/v1/pix-keys/${id}/ownership-proof/challenges`);
    must(challenge.status === 202, 'código não enviado: ' + explain(challenge));
    const otp = await api('GET', '/otp/v1/last?destination=' + encodeURIComponent(email));
    must(otp.status === 200, 'código não encontrado no serviço de notificação');
    const verified = await api('POST', `/v1/pix-keys/${id}/ownership-proof/verifications`, { code: otp.data.code });
    must(verified.status === 200, 'código recusado: ' + explain(verified));
  };

  const createCharge = async (amount) => {
    const txid = 'web' + random().slice(0, 29);
    const r = await api('PUT', `/api/pix/v2/cob/${txid}`, {
      calendario: { expiracao: 3600 }, devedor: { cpf: '52998224725', nome: 'Fulano' }, valor: { original: amount }, chave: PAYER_KEY,
    });
    must(r.status === 201, 'cobrança recusada: ' + explain(r));
    return r.data;
  };

  const chargeStatus = (txid) =>
    until(async () => (await api('GET', `/api/pix/v2/cob/${txid}`)).data, (c) => c.status === 'CONCLUIDA');

  const registerWebhook = async () => {
    const r = await api('PUT', `/api/pix/v2/webhook/${PAYER_KEY}`, { webhookUrl: HOOK });
    must([200, 201].includes(r.status), 'webhook recusado: ' + explain(r));
  };

  const webhookFor = (endToEndId) => until(
    async () => (await api('GET', '/webhook-receiver/last')).data,
    (w) => w?.body?.pix?.[0]?.endToEndId === endToEndId,
  );

  const refund = async (endToEndId, amount) => {
    const found = await until(() => api('GET', `/api/pix/v2/pix/${endToEndId}`), (r) => r.status === 200);
    must(found.status === 200, 'Pix recebido não encontrado: ' + explain(found));
    const id = 'dev' + random().slice(0, 20);
    const created = await api('PUT', `/api/pix/v2/pix/${endToEndId}/devolucao/${id}`, { valor: amount, natureza: 'ORIGINAL' });
    must(created.status === 201, 'devolução recusada: ' + explain(created));
    const done = await until(async () => (await api('GET', `/api/pix/v2/pix/${endToEndId}/devolucao/${id}`)).data,
      (d) => d.status !== 'EM_PROCESSAMENTO');
    must(done.status === 'DEVOLVIDO', 'devolução terminou como ' + done.status);
    return done;
  };

  const autoSettle = async () => {
    const r = await api('PUT', '/spi/v1/simulations/auto-settle', { enabled: true });
    must(r.status === 200, 'SPI simulado indisponível: ' + explain(r));
  };

  const post = async (path, body, expected, what, headers) => {
    const r = await api('POST', path, body, headers);
    must(r.status === expected, `${what}: ${explain(r)}`);
    return r.data;
  };
  const once = () => ({ 'Idempotency-Key': crypto.randomUUID() });

  const scheduleAndCancel = async () => {
    const created = await post('/v1/scheduled-payments', {
      payerAccountId: PAYER, recurrence: 'MONTHLY', occurrencesTotal: 3, method: 'KEY', amount: '10.00', firstDate: day(3),
      destination: { pixKeyType: 'EMAIL', pixKey: MY_KEY },
    }, 201, 'agendamento recusado', once());
    const occurrences = await api('GET', `/v1/scheduled-payments/${created.id}/occurrences`);
    must(occurrences.data.length === 3, 'ocorrências: ' + explain(occurrences));
    const { etag } = await api('GET', `/v1/scheduled-payments/${created.id}`);
    const cancelled = await post(`/v1/scheduled-payments/${created.id}/cancellation`, undefined, 200, 'não cancelou', { 'If-Match': etag });
    must(cancelled.status === 'CANCELLED', 'agendamento ' + cancelled.status);
  };

  const medCase = async (amount) => {
    const endToEndId = await incoming(PAYER, amount);
    const found = await until(() => api('GET', `/api/pix/v2/pix/${endToEndId}`), (r) => r.status === 200);
    must(found.status === 200, 'Pix recebido não encontrado: ' + explain(found));
    const opened = await post('/v1/med-cases', {
      role: 'REPORTED', endToEndId, caseType: 'FRAUD', description: 'teste da tela', layer: 1,
    }, 201, 'caso não abriu', once());
    const read = async () => (await api('GET', `/v1/med-cases/${opened.id}`)).data;
    await post(`/v1/med-cases/${opened.id}/acceptance`, undefined, 200, 'não aceitou');
    const blocked = await until(read, (c) => c.blockedAmount === amount);
    must(blocked.blockedAmount === amount, 'o core não bloqueou o valor');
    await post(`/v1/med-cases/${opened.id}/refund`, undefined, 200, 'devolução MED recusada');
    const closed = await until(read, (c) => c.status === 'CLOSED');
    must(closed.status === 'CLOSED', 'caso parou em ' + closed.status);
  };

  const automaticPix = async () => {
    const authorization = await post('/v1/automatic-authorizations', {
      idRec: 'RR' + random().slice(0, 27), payerAccountId: PAYER, payerDocument: '52998224725', receiverDocument: '11222333000181',
      receiverName: 'Academia Forma', contract: 'CONTRATO-77', objectDescription: 'mensalidade', periodicity: 'MENSAL',
      startDate: day(0), fixedAmount: '50.00',
    }, 201, 'solicitação recusada');
    const base = `/v1/automatic-authorizations/${authorization.id}`;
    const approved = await post(`${base}/approval`, { payerMaxAmount: '80.00' }, 200, 'não aprovou');
    must(approved.status === 'APROVADA', 'autorização ' + approved.status);
    const charge = await post(`${base}/charges`, {
      txid: random(), dueDate: day(3), amount: '50.00', receiverIspb: '12345678', receiverBranch: '0001', receiverAccount: '998877',
      receiverAccountType: 'CACC',
    }, 201, 'cobrança recusada');
    const cancelledCharge = await post(`${base}/charges/${charge.id}/cancellation`, undefined, 200, 'cobrança não cancelada');
    must(cancelledCharge.status === 'CANCELADA', 'cobrança ' + cancelledCharge.status);
    const cancelled = await post(`${base}/cancellation`, { cancelledBy: 'PAYER' }, 200, 'autorização não cancelada');
    must(cancelled.status === 'CANCELADA', 'autorização ' + cancelled.status);
  };

  return {
    scheduleAndCancel, medCase, automaticPix, balance, pay, followOrder, byKey, incoming, brCode, keyStatus, deleteKey, freeKeys, createKey, proveOwnership,
    createCharge, chargeStatus, registerWebhook, webhookFor, refund, autoSettle,
  };
}

/** Espera o saldo chegar ao esperado (o crédito é assíncrono) e confere. */
async function expectBalance(a, account, expected, label) {
  const actual = await until(() => a.balance(account), (v) => v === expected);
  must(actual === expected, `${label}: saldo ${(actual / 100).toFixed(2)}, esperado ${(expected / 100).toFixed(2)}`);
}

async function expectRejection(a, amount) {
  const balance = await a.balance(MINE);
  const destination = { pixKeyType: 'EVP', pixKey: PAYER_KEY };
  const order = await a.followOrder(await a.pay({ method: 'KEY', amount, destination }, MINE));
  must(order.status === 'REJECTED', 'ordem ' + order.status);
  must(await a.balance(MINE) === balance, 'o saldo mudou');
  return `REJECTED ${order.rejectReasonCode ?? ''}`;
}

export const STEPS = [
  ['Preparar: liquidação automática e chaves antigas', async (a) => {
    await a.autoSettle();
    await a.freeKeys();
    return 'ambiente pronto';
  }],
  ['Registrar chave aleatória (EVP) e ativar no DICT', async (a) => {
    const key = await a.createKey('EVP');
    const active = await a.keyStatus(key.id);
    must(active.status === 'ACTIVE', 'chave ficou ' + active.status);
    await a.deleteKey(key.id);
    return 'ACTIVE (removida em seguida)';
  }],
  ['Registrar chave de e-mail com prova de posse (código)', async (a) => {
    const email = `web.${Date.now()}@example.com`;
    const key = await a.createKey('EMAIL', email);
    must(key.status === 'PENDING_OWNERSHIP_PROOF', 'nasceu como ' + key.status);
    await a.proveOwnership(key.id, email);
    const active = await a.keyStatus(key.id);
    must(active.status === 'ACTIVE', 'chave ficou ' + active.status);
    await a.deleteKey(key.id);
    return `${email} ACTIVE (removida em seguida)`;
  }],
  ['Pix por chave: pagador → minha conta (R$ 10,00)', async (a) => {
    const [mine, payer] = [await a.balance(MINE), await a.balance(PAYER)];
    const order = await a.followOrder(await a.pay(a.byKey(MY_KEY, '10.00')));
    must(order.status === 'SETTLED', `ordem ${order.status} ${order.rejectReasonCode ?? ''}`);
    await expectBalance(a, MINE, mine + 1000, 'minha conta');
    await expectBalance(a, PAYER, payer - 1000, 'pagador');
    return `SETTLED · ${order.endToEndId}`;
  }],
  ['Pix copia e cola (QR estático, R$ 3,50)', async (a) => {
    const mine = await a.balance(MINE);
    const order = await a.followOrder(await a.pay({ method: 'QR_STATIC', qrPayload: await a.brCode(MY_KEY, '3.50') }));
    must(order.status === 'SETTLED', 'ordem ' + order.status);
    await expectBalance(a, MINE, mine + 350, 'minha conta');
    return 'caiu na minha conta';
  }],
  ['Pix vindo de outro banco (R$ 7,25)', async (a) => {
    const mine = await a.balance(MINE);
    const e2e = await a.incoming(MINE, '7.25');
    await expectBalance(a, MINE, mine + 725, 'minha conta');
    return e2e;
  }],
  ['Cobrança paga: baixa + webhook assinado', async (a, ctx) => {
    await a.registerWebhook();
    const charge = await a.createCharge('50.00');
    ctx.received = await a.incoming(PAYER, '50.00', charge.txid);
    const done = await a.chargeStatus(charge.txid);
    must(done.status === 'CONCLUIDA', 'cobrança ' + done.status);
    const hook = await a.webhookFor(ctx.received);
    must(hook?.signatureValid && hook?.timestampFresh, 'webhook não chegou ou assinatura inválida');
    return 'CONCLUIDA · webhook com assinatura válida';
  }],
  ['Devolver R$ 10,00 do Pix recebido', async (a, ctx) => {
    must(ctx.received, 'depende da etapa anterior');
    const done = await a.refund(ctx.received, '10.00');
    return `DEVOLVIDO · ${done.rtrId}`;
  }],
  ['Pix Agendado: mensal em 3 parcelas, criado e cancelado', async (a) => {
    await a.scheduleAndCancel();
    return '3 ocorrências · CANCELLED';
  }],
  ['MED: Pix suspeito recebido, bloqueado e devolvido', async (a) => {
    await a.autoSettle();
    await a.medCase('20.00');
    return 'valor bloqueado · devolvido · caso CLOSED';
  }],
  ['Pix Automático: autorizar, cobrar e cancelar', async (a) => {
    await a.automaticPix();
    return 'APROVADA · cobrança e autorização CANCELADAS';
  }],
  // As recusas saem da "Minha conta": ordem recusada devolve o limite, então este par nunca esbarra no limite diário do pagador.
  ['Recusa: saldo insuficiente (gatilho 99.99)', (a) => expectRejection(a, '99.99')],
  ['Recusa: rejeição do SPI (gatilho 88.88)', async (a) => {
    const before = await a.balance(MINE);
    await a.incoming(MINE, '100.00');                       // o SPI só rejeita depois da reserva: precisa haver saldo
    await expectBalance(a, MINE, before + 10000, 'minha conta');
    return expectRejection(a, '88.88');
  }],
];

/** Roda as etapas em ordem; uma falha não interrompe as demais. */
export async function runFlow(api, report = () => {}) {
  const a = actions(api);
  const ctx = {};
  let passed = 0;
  for (const [index, [title, step]] of STEPS.entries()) {
    report({ index, title, state: 'running' });
    try {
      report({ index, title, state: 'ok', info: await step(a, ctx) });
      passed++;
    } catch (error) {
      report({ index, title, state: 'fail', info: error.message });
    }
  }
  return { passed, total: STEPS.length };
}
