"""Certificado `operator` dos roteiros (docs/specs/05-mtls.md). Sem `.secrets/mtls`, os serviços são chamados em HTTP."""
import os, ssl, urllib.request

_DIR = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), ".secrets", "mtls")
ENABLED = os.path.isfile(os.path.join(_DIR, "operator.crt"))


def context(with_client_certificate=True):
    ctx = ssl.create_default_context(cafile=os.path.join(_DIR, "ca.crt"))
    if with_client_certificate:
        with open(os.path.join(_DIR, "password")) as password:
            ctx.load_cert_chain(os.path.join(_DIR, "operator.crt"), os.path.join(_DIR, "operator.key"), password.read())
    return ctx


def url(variable, port):
    return os.environ.get(variable, "%s://localhost:%d" % ("https" if ENABLED else "http", port))


if ENABLED:
    urllib.request.install_opener(urllib.request.build_opener(urllib.request.HTTPSHandler(context=context())))
