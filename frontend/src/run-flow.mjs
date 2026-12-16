// `npm run flow`: o mesmo fluxo da tela, no terminal. Exige o front no ar (compose ou `npm start`).
import { createApi, runFlow } from '../public/flow.js';

const base = process.env.WEB_URL ?? 'http://localhost:18000';
const result = await runFlow(createApi(base), ({ title, state, info }) => {
  if (state !== 'running') console.log(`${state === 'ok' ? '  OK   ' : '  FALHA'} ${title} — ${info}`);
});
console.log(`\nRESULTADO: ${result.passed}/${result.total} etapas OK`);
process.exit(result.passed === result.total ? 0 : 1);
