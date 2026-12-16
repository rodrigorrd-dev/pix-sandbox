import { actions, cents, createApi, runFlow, STEPS, MINE, PAYER } from '/flow.js';

const $ = (selector) => document.querySelector(selector);
const brl = (value) => (cents(value) / 100).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
const ACCOUNTS = [[PAYER, 'Pagador'], [MINE, 'Minha conta']];

/** Tudo que vem das APIs entra por textContent: nada é interpretado como HTML. */
function el(tag, text, className) {
  const node = document.createElement(tag);
  if (text !== undefined) node.textContent = text;
  if (className) node.className = className;
  return node;
}

const api = createApi('', ({ method, path, status }) => {
  const list = $('#calls');
  list.prepend(el('li', `${status}  ${method}  ${path}`, status >= 400 ? 'fail' : ''));
  while (list.children.length > 60) list.lastChild.remove();
});
const a = actions(api);

async function refreshAccounts() {
  const cards = await Promise.all(ACCOUNTS.map(async ([id, name]) => {
    const card = el('article', undefined, 'card');
    const [account, statement] = await Promise.all([
      api('GET', `/ledger/v1/accounts/${id}`),
      api('GET', `/ledger/v1/accounts/${id}/statement`),
    ]);
    card.append(el('h2', name));
    if (account.status !== 200 || statement.status !== 200) {
      card.append(el('p', 'Saldo indisponível', 'fail'));
      return card;
    }
    card.append(el('p', brl(account.data.balance), 'balance'), el('p', `disponível ${brl(account.data.available)}`, 'muted'));
    const table = el('table');
    for (const posting of statement.data.slice(0, 6)) {
      const row = el('tr');
      const credit = posting.direction === 'CREDIT';
      row.append(el('td', new Date(posting.createdAt).toLocaleTimeString('pt-BR')),
        el('td', posting.reference, 'ref'),
        el('td', (credit ? '+ ' : '− ') + brl(posting.amount), credit ? 'ok' : 'fail'));
      table.append(row);
    }
    card.append(table);
    return card;
  }));
  $('#accounts').replaceChildren(...cards);
}

async function refreshHealth() {
  const names = { ms: 'pix-manager', ledger: 'ledger', spi: 'SPI', utilities: 'utilitários' };
  let health = {};
  try { health = await (await fetch('/health')).json(); } catch { /* o próprio front caiu */ }
  $('#health').replaceChildren(...Object.entries(names).map(([key, label]) =>
    el('li', `${health[key] ? '●' : '○'} ${label}${health[key] ? '' : ' fora'}`, health[key] ? 'ok' : 'fail')));
}

/** Um formulário por vez: desliga o botão, mostra o andamento e atualiza os saldos no fim. */
function onSubmit(selector, outputSelector, handler) {
  $(selector).addEventListener('submit', async (event) => {
    event.preventDefault();
    const button = event.target.querySelector('button');
    const output = $(outputSelector);
    const log = (text, className) => output.append(el('div', text, className));
    button.disabled = true;
    output.replaceChildren();
    try {
      await handler(new FormData(event.target), log);
    } catch (error) {
      log(error.message, 'fail');
    } finally {
      button.disabled = false;
      await refreshAccounts();
    }
  });
}

for (const select of [$('#send [name=payer]'), $('#receive [name=account]')]) {
  for (const [id, name] of ACCOUNTS) select.append(new Option(name, id));
}
$('#receive [name=account]').value = MINE;

onSubmit('#send', '#send-result', async (form, log) => {
  const amount = Number(form.get('amount')).toFixed(2);
  const method = form.get('method');
  const fields = method === 'KEY'
    ? a.byKey(form.get('key'), amount)
    : { method, qrPayload: await a.brCode(form.get('key'), amount) };
  if (fields.qrPayload) log(fields.qrPayload, 'ref');
  await a.autoSettle();
  const created = await a.pay(fields, form.get('payer'));
  log(`ordem criada para ${created.destinationName ?? form.get('key')} · ${created.endToEndId}`, 'ref');
  const order = await a.followOrder(created, (status) => log(status, status === 'REJECTED' ? 'fail' : ''));
  log(order.status === 'SETTLED' ? 'Pix liquidado.' : `Não liquidado: ${order.rejectReasonCode ?? order.status}`,
    order.status === 'SETTLED' ? 'ok' : 'fail');
});

onSubmit('#receive', '#receive-result', async (form, log) => {
  const account = form.get('account');
  const amount = Number(form.get('amount')).toFixed(2);
  const e2e = await a.incoming(account, amount);
  log(`enviado pelo SPI simulado · ${e2e}`, 'ref');
  if (account === PAYER) $('#refund [name=e2e]').value = e2e;
  log('O crédito é assíncrono: acompanhe o extrato acima.');
  await new Promise((resolve) => setTimeout(resolve, 3000));
});

onSubmit('#charge', '#charge-result', async (form, log) => {
  const amount = Number(form.get('amount')).toFixed(2);
  await a.registerWebhook();
  const charge = await a.createCharge(amount);
  log(`cobrança ${charge.status} · ${charge.txid}`, 'ref');
  const e2e = await a.incoming(PAYER, amount, charge.txid);
  const done = await a.chargeStatus(charge.txid);
  log(`cobrança ${done.status}`, done.status === 'CONCLUIDA' ? 'ok' : 'fail');
  const hook = await a.webhookFor(e2e);
  log(hook?.signatureValid ? 'webhook recebido com assinatura válida' : 'webhook não chegou', hook?.signatureValid ? 'ok' : 'fail');
  $('#refund [name=e2e]').value = e2e;
});

onSubmit('#refund', '#refund-result', async (form, log) => {
  await a.autoSettle();
  const done = await a.refund(form.get('e2e').trim(), Number(form.get('amount')).toFixed(2));
  log(`DEVOLVIDO · ${done.rtrId}`, 'ok');
});

const flowItems = STEPS.map(([title]) => el('li', title));
$('#flow-steps').replaceChildren(...flowItems);

$('#run-flow').addEventListener('click', async (event) => {
  event.target.disabled = true;
  $('#flow-summary').textContent = 'Rodando…';
  flowItems.forEach((item, index) => { item.className = ''; item.textContent = STEPS[index][0]; });
  const result = await runFlow(api, ({ index, title, state, info }) => {
    flowItems[index].className = state;
    flowItems[index].textContent = state === 'running' ? `${title}…` : `${title} — ${info}`;
    if (state !== 'running') refreshAccounts();
  });
  $('#flow-summary').textContent = `${result.passed} de ${result.total} etapas OK.`;
  $('#flow-summary').className = result.passed === result.total ? 'ok' : 'fail';
  event.target.disabled = false;
});

refreshHealth();
refreshAccounts();
setInterval(refreshHealth, 15000);
