#!/usr/bin/env python3
"""Gera a collection do Postman a partir de docs/api/*.openapi.json (só stdlib)."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def sample(schema, spec):
    if "$ref" in schema:
        schema = spec["components"]["schemas"][schema["$ref"].rsplit("/", 1)[1]]
    kind = schema.get("type")
    if kind == "object" or "properties" in schema:
        return {name: sample(prop, spec) for name, prop in schema.get("properties", {}).items()}
    if kind == "array":
        return [sample(schema.get("items", {}), spec)]
    return schema.get("example", {"number": 10.0, "integer": 1, "boolean": True}.get(kind, ""))


folders = []
for file in sorted((ROOT / "api").glob("*.openapi.json")):
    spec = json.loads(file.read_text())
    base = spec["servers"][0]["url"]
    items = []
    for path, operations in spec["paths"].items():
        for method, operation in operations.items():
            url = base + path.replace("{", "{{").replace("}", "}}")
            request = {"method": method.upper(), "url": url}
            content = operation.get("requestBody", {}).get("content", {}).get("application/json")
            if content:
                request["header"] = [{"key": "Content-Type", "value": "application/json"}]
                request["body"] = {"mode": "raw", "raw": json.dumps(sample(content["schema"], spec), indent=2)}
            items.append({"name": f"{method.upper()} {path}", "request": request})
    folders.append({"name": file.name.removesuffix(".openapi.json"), "item": items})

collection = {"info": {"name": "pix-sandbox", "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"}, "item": folders}
(ROOT / "postman" / "pix-sandbox.postman_collection.json").write_text(json.dumps(collection, indent=2, ensure_ascii=False) + "\n")
print(f"{sum(len(f['item']) for f in folders)} requisições")
