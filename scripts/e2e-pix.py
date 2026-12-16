#!/usr/bin/env python3
"""Aceite ponta a ponta: faz um Pix e confere que o dinheiro CAIU na conta (docs/specs). Só stdlib; exige `docker compose up`.

  python3 scripts/e2e-pix.py                 # pagador (…0001) paga a chave da "minha conta" (…0002); exit 1 se algo divergir
"""
import json, os, ssl, sys, time, urllib.error, urllib.parse, urllib.request, uuid
import mtls
from decimal import Decimal

API = os.environ.get("PIX_BASE_URL", "http://localhost:8088")
KC = os.environ.get("KEYCLOAK_URL", "http://localhost:18180") + "/realms/pix/protocol/openid-connect/token"
LEDGER = mtls.url("LEDGER_URL", 18092) + "/ledger/v1"
SPI = mtls.url("SPI_URL", 18093) + "/spi/v1"
UTILS = mtls.url("MOCKS_URL", 18090)
PAYER, MINE, MY_KEY = "00000000-0000-0000-0000-000000000001", "00000000-0000-0000-0000-000000000002", "minha.conta@example.com"
results = []


def http(method, url, body=None, headers=None):
    request = urllib.request.Request(url, method=method, data=None if body is None else json.dumps(body).encode(),
                                     headers={"Content-Type": "application/json", **(headers or {})})
    try:
        with urllib.request.urlopen(request) as response:
            return response.status, json.loads(response.read() or b"null")
    except urllib.error.HTTPError as error:
        return error.code, json.loads(error.read() or b"null")


def token():
    form = urllib.parse.urlencode({"grant_type": "client_credentials", "client_id": "pix-backoffice-dev",
                                   "client_secret": "dev-secret-local-only"}).encode()
    return json.load(urllib.request.urlopen(urllib.request.Request(KC, form)))["access_token"]


def check(name, condition, info=""):
    results.append(bool(condition))
    print(("  OK    " if condition else "  FALHA ") + name + (f" — {info}" if info else ""))


def wait(read, expected, timeout=60):
    end = time.time() + timeout
    value = read()
    while value != expected and time.time() < end:
        time.sleep(1)
        value = read()
    return value


def balance(account):
    status, body = http("GET", f"{LEDGER}/accounts/{account}")
    return Decimal(body["balance"]) if status == 200 else None


AUTH = {"Authorization": "Bearer " + token()}


def pay(amount, **extra):
    body = {"payerAccountId": PAYER, "amount": amount, **extra}
    status, order = http("POST", API + "/v1/payment-orders", body, {**AUTH, "Idempotency-Key": str(uuid.uuid4())})
    if status != 201:
        sys.exit(f"pagamento recusado: {status} {order}")
    return order


def order_status(order):
    return http("GET", f"{API}/v1/payment-orders/{order['id']}", headers=AUTH)[1]["status"]


by_key = {"method": "KEY", "destination": {"pixKeyType": "EMAIL", "pixKey": MY_KEY}}

print("1) Pix por chave para a minha conta")
mine, payer = balance(MINE), balance(PAYER)
order = pay("10.00", **by_key)
check("ordem liquidada (SETTLED)", wait(lambda: order_status(order), "SETTLED") == "SETTLED")
check("R$ 10,00 caiu na minha conta", wait(lambda: balance(MINE), mine + 10) == mine + 10, f"{mine} → {balance(MINE)}")
check("R$ 10,00 saiu do pagador", wait(lambda: balance(PAYER), payer - 10) == payer - 10, f"{payer} → {balance(PAYER)}")
# o crédito só existe se o ms gravou o Pix recebido e publicou pix.received.v1
credited = lambda: any(p["reference"] == order["endToEndId"] and p["direction"] == "CREDIT"
                       for p in http("GET", f"{LEDGER}/accounts/{MINE}/statement")[1])
check("o extrato traz o crédito com o endToEndId da ordem", wait(credited, True), order["endToEndId"])

print("2) Pix por QR estático (copia e cola)")
_, code = http("POST", UTILS + "/mock/v1/br-codes", {"key": MY_KEY, "amount": "3.50", "name": "Minha Conta"})
mine = balance(MINE)
order = pay(None, method="QR_STATIC", qrPayload=code["payload"])
check("R$ 3,50 caiu na minha conta", wait(lambda: balance(MINE), mine + Decimal("3.50")) == mine + Decimal("3.50"), balance(MINE))

print("3) Pix vindo de outro banco")
mine = balance(MINE)
status, incoming = http("POST", SPI + "/simulations/incoming-pix", {"accountId": MINE, "amount": "7.25"})
check("SPI simulado aceitou", status == 202, incoming)
check("R$ 7,25 caiu na minha conta", wait(lambda: balance(MINE), mine + Decimal("7.25")) == mine + Decimal("7.25"), balance(MINE))

print("4) Falha esperada: rejeição do SPI não move dinheiro")
mine, payer = balance(MINE), balance(PAYER)
order = pay("88.88", **by_key)
check("ordem REJECTED", wait(lambda: order_status(order), "REJECTED") == "REJECTED")
check("saldos intactos", balance(MINE) == mine and balance(PAYER) == payer)

if mtls.ENABLED:
    print("5) mTLS (SPEC 05)")
    try:
        urllib.request.urlopen(f"{LEDGER}/accounts/{MINE}", context=mtls.context(with_client_certificate=False), timeout=10)
        refused = False
    except (urllib.error.URLError, OSError):
        refused = True
    check("BR-TLS-01 sem certificado de cliente a conexão é recusada", refused)
    # porta externa: certificado de dev (CN=mocks), sem certificado de cliente, como um terceiro chamaria
    external = ssl.create_default_context(cafile=os.path.join(os.path.dirname(__file__), "..", "docker", "mocks", "dev-cert.pem"))
    try:
        status = urllib.request.urlopen(urllib.request.Request("https://localhost:18443/otp/v1/messages", data=b"{}"),
                                        context=external, timeout=10).status
    except urllib.error.HTTPError as error:
        status = error.code
    check("BR-TLS-05 a porta externa não expõe rota interna", status == 404, status)

_, statement = http("GET", f"{LEDGER}/accounts/{MINE}/statement")
print("\nExtrato da minha conta:", *[f"  {p['direction']:6} R$ {p['amount']}  {p['reference']}" for p in statement[:5]], sep="\n")
print(f"Saldo: R$ {balance(MINE)}\n\nRESULTADO: {sum(results)}/{len(results)} verificações OK")
sys.exit(0 if all(results) else 1)
