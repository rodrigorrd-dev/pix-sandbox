import { createApp } from './app.mjs';
import { loadConfig } from './config.mjs';

const config = loadConfig();
createApp(config).listen(config.port, config.host, () => {
  console.log(`Front de teste (SÓ DEV) em http://localhost:${config.port}`);
});
for (const signal of ['SIGINT', 'SIGTERM']) process.on(signal, () => process.exit(0));
