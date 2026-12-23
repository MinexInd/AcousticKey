"""Run from the repository root with Python 3."""
import json
import re
from pathlib import Path

folder = Path("src/main/resources/assets/acoustickey/lang")
en, tr = [json.loads((folder / f"{code}.json").read_text(encoding="utf-8"))
          for code in ("en_us", "tr_tr")]
assert en.keys() == tr.keys()
for key in en:
    def parameters(text):
        return sorted(int(n) if n else i for i, n in
                      enumerate(re.findall(r"%(?:([0-9]+)\$)?s", text), 1))
    assert parameters(en[key]) == parameters(tr[key]), key
    assert tr[key].strip() and "\ufffd" not in tr[key], key
print(f"Verified {len(en)} translation keys")
