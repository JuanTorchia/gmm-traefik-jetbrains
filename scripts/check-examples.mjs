import { spawn } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const examples = path.join(root, 'examples');
const serverFile = process.env.TRAEFIK_SERVER_FILE
  ? path.resolve(process.env.TRAEFIK_SERVER_FILE)
  : path.join(root, 'src/main/language-server/server.js');
const gatewayExpected211 = new Map([
  ['gateway-provider/traefik.yml', ['traefik-wrong-version']],
  ['gateway-provider/traefik.toml', []],
]);
let version = '3.8';
const files = [
  'static/traefik.yml',
  'single-file/traefik.yml',
  'dynamic/routes.yml',
  'dynamic/layered-routes.yml',
  'dynamic/rules.yml',
  'compose/docker-compose.yml',
  'compose/compose.blue-green.yml',
  'compose/compose.flags.yml',
  'compose/compose.security.yml',
  'kubernetes/ingressroute.yml',
  'kubernetes/ingressroute-errors.yml',
  'gateway-api/gateway.yml',
  'gateway-api/wildcard-routes.yml',
  'gateway-api/tls-options-only.yml',
  'certificates/routes.yml',
  ...gatewayExpected211.keys(),
];

const child = spawn(process.execPath, [serverFile, '--stdio'], { stdio: ['pipe', 'pipe', 'pipe'] });
let stdout = Buffer.alloc(0);
let stderr = '';
let nextId = 1;
const pending = new Map();
const diagnostics = new Map();
const diagnosticWaiters = new Map();

child.stderr.setEncoding('utf8');
child.stderr.on('data', (chunk) => { stderr += chunk; });
child.on('exit', (code, signal) => {
  if (code !== 0 && code !== null) fail(`Language server exited with ${code}${signal ? ` (${signal})` : ''}.\n${stderr}`);
});

function fail(message) {
  console.error(message);
  child.kill();
  process.exitCode = 1;
}

function send(message) {
  const json = JSON.stringify(message);
  child.stdin.write(`Content-Length: ${Buffer.byteLength(json)}\r\n\r\n${json}`);
}

function request(method, params) {
  const id = nextId++;
  send({ jsonrpc: '2.0', id, method, params });
  return new Promise((resolve, reject) => pending.set(id, { resolve, reject }));
}

function notify(method, params) {
  send({ jsonrpc: '2.0', method, params });
}

function respond(id, result) {
  send({ jsonrpc: '2.0', id, result });
}

function handle(message) {
  if (message.method === 'workspace/configuration' && message.id !== undefined) {
    const config = {
      version,
      validate: { enable: true },
      completion: { enable: true },
      tls: { lint: { enable: true } },
      security: { lint: { enable: true } },
      certificates: { diagnostics: true, expiryWarningDays: 30 },
      certView: { codeLens: false },
    };
    respond(message.id, (message.params?.items ?? []).map(() => config));
    return;
  }
  if (message.method === 'textDocument/publishDiagnostics') {
    diagnostics.set(message.params.uri, message.params.diagnostics);
    diagnosticWaiters.get(message.params.uri)?.(message.params.diagnostics);
    diagnosticWaiters.delete(message.params.uri);
    return;
  }
  if (message.id !== undefined && !message.method) {
    const waiter = pending.get(message.id);
    if (!waiter) return;
    pending.delete(message.id);
    if (message.error) waiter.reject(new Error(message.error.message));
    else waiter.resolve(message.result);
  }
}

child.stdout.on('data', (chunk) => {
  stdout = Buffer.concat([stdout, chunk]);
  while (true) {
    const headerEnd = stdout.indexOf('\r\n\r\n');
    if (headerEnd < 0) return;
    const header = stdout.subarray(0, headerEnd).toString('ascii');
    const length = Number(/Content-Length:\s*(\d+)/i.exec(header)?.[1]);
    if (!Number.isFinite(length)) return fail(`Invalid LSP header: ${header}`);
    const messageEnd = headerEnd + 4 + length;
    if (stdout.length < messageEnd) return;
    const body = stdout.subarray(headerEnd + 4, messageEnd).toString('utf8');
    stdout = stdout.subarray(messageEnd);
    handle(JSON.parse(body));
  }
});

function waitForDiagnostics(uri) {
  if (diagnostics.has(uri)) return Promise.resolve(diagnostics.get(uri));
  return new Promise((resolve, reject) => {
    diagnosticWaiters.set(uri, resolve);
    setTimeout(() => {
      diagnosticWaiters.delete(uri);
      reject(new Error(`Timed out waiting for diagnostics for ${uri}\n${stderr}`));
    }, 10_000).unref();
  });
}

function expected(text) {
  return [...text.matchAll(/# EXPECT:\s*([^\n]+)/g)]
    .flatMap((match) => match[1].trim().split(/\s+/))
    .sort();
}

async function checkDiagnostics(relative, wanted) {
  const uri = pathToFileURL(path.join(examples, relative)).href;
  const actual = (await waitForDiagnostics(uri)).map((item) => String(item.code)).sort();
  if (JSON.stringify(actual) !== JSON.stringify(wanted)) {
    throw new Error(`${relative} (${version}): expected ${JSON.stringify(wanted)}, got ${JSON.stringify(actual)}`);
  }
  console.log(`Checked ${relative} (${version}): ${actual.length ? actual.join(', ') : 'no diagnostics'}`);
}

async function checkQuickFix(relative, text, lineNumber, wanted) {
  const uri = pathToFileURL(path.join(examples, relative)).href;
  notify('textDocument/didOpen', { textDocument: { uri, languageId: 'yaml', version: 1, text } });
  const [diagnostic] = await waitForDiagnostics(uri);
  const [action] = await request('textDocument/codeAction', { textDocument: { uri }, range: diagnostic.range, context: { diagnostics: [diagnostic] } });
  const lines = text.split('\n');
  for (const { range, newText } of action.edit.changes[uri].toReversed()) {
    const line = lines[range.start.line];
    lines[range.start.line] = line.slice(0, range.start.character) + newText + line.slice(range.end.character);
  }
  if (lines[lineNumber] !== wanted) throw new Error(`Unexpected quick fix result: ${lines[lineNumber]}`);
  notify('textDocument/didClose', { textDocument: { uri } });
  console.log(`Checked the quick fix in ${relative}`);
}

try {
  const rootUri = pathToFileURL(`${examples}${path.sep}`).href;
  await request('initialize', {
    processId: process.pid,
    rootUri,
    capabilities: { workspace: { configuration: true, workspaceFolders: true } },
    workspaceFolders: [{ uri: rootUri, name: 'examples' }],
  });
  notify('initialized', {});

  for (const relative of files) {
    const file = path.join(examples, relative);
    const uri = pathToFileURL(file).href;
    const text = fs.readFileSync(file, 'utf8');
    const languageId = relative.endsWith('.toml') ? 'toml' : 'yaml';
    notify('textDocument/didOpen', { textDocument: { uri, languageId, version: 1, text } });
    await checkDiagnostics(relative, expected(text));
    if (!gatewayExpected211.has(relative)) {
      notify('textDocument/didClose', { textDocument: { uri } });
      diagnostics.delete(uri);
    }
  }

  await checkQuickFix('dynamic/quote-fix.yml',
    "http:\n  routers:\n    app:\n      rule: Host('example.com')\n      service: app@docker\n",
    3, '      rule: Host(`example.com`)');
  const users = '      - traefik.http.middlewares.login.basicauth.users=demo:';
  await checkQuickFix('compose/compose.hash-fix.yml',
    `services:\n  app:\n    labels:\n${users}$apr1$H6uskkkW$IgXLP6ewTrSuBkTrqE8wj/\n`,
    3, `${users}$$apr1$$H6uskkkW$$IgXLP6ewTrSuBkTrqE8wj/`);

  // Drain the open notifications before switching both provider examples to 2.11.
  const lastUri = pathToFileURL(path.join(examples, files.at(-1))).href;
  await request('textDocument/documentSymbol', { textDocument: { uri: lastUri } });
  diagnostics.clear();
  version = '2.11';
  notify('workspace/didChangeConfiguration', { settings: {} });
  for (const [relative, wanted] of gatewayExpected211) await checkDiagnostics(relative, wanted);

  await request('shutdown', null);
  notify('exit');
  child.stdin.end();
} catch (error) {
  fail(error.stack ?? String(error));
}
