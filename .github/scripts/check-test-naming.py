#!/usr/bin/env python3
"""Keeps the names of the tests consistent (see CONTRIBUTING.md, "Tests").

Fails when
  1. a Groovy test class under `src/test/groovy` is named `*Test` and no guide page includes it with `snippet::`: Spock classes are `*Spec`.
     The guide macro finds the Java, Kotlin and Groovy example by one class name, so a class that the guide includes keeps the `*Test`
     name of its Java and Kotlin twins;
  2. a Java or Kotlin test method is named `testX`: a test method has a short descriptive name without a `test` prefix.
"""
import re
import subprocess
import sys
from pathlib import Path

root = Path(__file__).resolve().parent.parent.parent
tracked = subprocess.run(["git", "ls-files", "-z"], cwd=root, check=True, capture_output=True, text=True).stdout.split("\0")

included = set()
for page in (f for f in tracked if f.startswith("src/main/docs/") and f.endswith(".adoc")):
    for m in re.finditer(r'snippet::([\w.]+)\[([^\]]*)\]', (root / page).read_text()):
        if 'source="test"' in m.group(2):
            included.add(m.group(1))

problems = []
for f in tracked:
    if "/src/test/groovy/" in f and f.endswith("Test.groovy"):
        fqcn = f.split("/src/test/groovy/", 1)[1][: -len(".groovy")].replace("/", ".")
        if fqcn not in included:
            problems.append(f"{f}: a Spock class is named `*Spec` (rename it to `{Path(f).stem[:-4]}Spec`)")
    if re.search(r"/src/[^/]*[tT]est[^/]*/(java|kotlin)/", f) and f.endswith((".java", ".kt")):
        for n, line in enumerate((root / f).read_text().splitlines(), 1):
            if re.search(r"\b(void|fun)\s+test[A-Z]\w*\s*\(", line):
                problems.append(f"{f}:{n}: a test method has a descriptive name without a `test` prefix")

for p in problems:
    print(f"::error title=check-test-naming::{p}")
if problems:
    sys.exit(1)
print("check-test-naming: every Spock class is a *Spec or is included by the guide, and no test method has a `test` prefix")
