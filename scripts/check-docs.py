#!/usr/bin/env python3
"""Mantém a documentação em dia: toda regra BR-* tem teste e está na matriz, e todo documento está no índice.

    python3 scripts/check-docs.py           # falha (exit 1) se algo estiver desatualizado (usado no CI)
    python3 scripts/check-docs.py --write   # regera a matriz de docs/02
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MATRIX = ROOT / "docs" / "02-requirements-business-rules.md"
START, END = "<!-- matriz:inicio -->", "<!-- matriz:fim -->"
ID = re.compile(r"BR-[A-Z]+-\d+")


def main():
    specified = {}
    for spec in sorted((ROOT / "docs" / "specs").glob("*.md")):
        for line in spec.read_text().splitlines():
            found = re.match(r"\| (BR-[A-Z]+-\d+) \|", line)
            if found:
                specified[found[1]] = spec.name
    tests = {}
    files = list(ROOT.glob("services/*/src/test/**/*.java")) + list(ROOT.glob("frontend/test/*.mjs"))
    for file in files:
        for rule in ID.findall(file.read_text()):
            tests.setdefault(rule, set()).add(file.name)

    rows = ["| Regra | Spec | Testes |", "|---|---|---|"]
    rows += [f"| `{r}` | [{s[:2]}](specs/{s}) | {', '.join(sorted(tests.get(r, []))) or '—'} |" for r, s in specified.items()]
    text = MATRIX.read_text()
    updated = text[: text.index(START) + len(START)] + "\n" + "\n".join(rows) + "\n" + text[text.index(END):]

    problems = [f"regra sem teste que cite o ID: {r}" for r in specified if r not in tests]
    index = (ROOT / "docs" / "00-index.md").read_text()
    problems += [f"documento fora de docs/00-index.md: {d.name}" for d in sorted((ROOT / "docs").glob("*.md"))
                 if d.name != "00-index.md" and f"({d.name})" not in index]
    if "--write" in sys.argv:
        MATRIX.write_text(updated)
    elif updated != text:
        problems.append("matriz de docs/02 desatualizada: rode python3 scripts/check-docs.py --write")
    for problem in problems:
        print(problem)
    print(f"{len(specified)} regras, {len(problems)} problema(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
