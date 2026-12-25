import re
import sys

ASSETS = "TMessagesProj/src/main/assets/"
FILES = ["sealgram_changelog.txt", "sealgram_changelog_en.txt", "sealgram_changelog_ru.txt", "sealgram_changelog_kk.txt"]
errors = []
all_ids = {}
for name in FILES:
    try:
        with open(ASSETS + name, encoding="utf-8") as f:
            text = f.read()
    except OSError:
        errors.append("missing " + name)
        continue
    ids = re.findall(r"^## (\w+) \| ", text, re.M)
    if not ids:
        errors.append(name + ": no entries")
    if len(ids) != len(set(ids)):
        errors.append(name + ": duplicate entry ids")
    if "|" in "".join(re.findall(r"^## \w+ \| (.*)$", text, re.M)):
        errors.append(name + ": entry titles must not contain |")
    all_ids[name] = ids
base = all_ids.get(FILES[0])
for name, ids in all_ids.items():
    if ids != base:
        errors.append(name + ": entries differ from " + FILES[0] + " (every update must be added to all four files, newest first)")
if errors:
    print("CHANGELOG CHECK FAILED:")
    for e in errors:
        print(" - " + e)
    sys.exit(1)
print("changelog check ok (" + str(len(base)) + " entries)")
