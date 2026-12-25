import re
import sys

ROOT = "TMessagesProj/src/main/"
errors = []


def read(path):
    with open(path, encoding="utf-8") as f:
        return f.read()


manifest = read(ROOT + "AndroidManifest.xml")
app = re.search(r"<application\b.*?>", manifest, re.S)
tag = app.group(0) if app else ""
if 'android:allowBackup="false"' not in tag:
    errors.append('AndroidManifest: android:allowBackup must be "false" (session and database must not leave the device)')
if "android:backupAgent" in tag:
    errors.append("AndroidManifest: android:backupAgent must not be set")
if 'android:debuggable="true"' in manifest:
    errors.append("AndroidManifest: debuggable must not be true")
for attr, name in (("android:fullBackupContent", "seal_full_backup_content"), ("android:dataExtractionRules", "seal_data_extraction_rules")):
    if attr + '="@xml/' + name + '"' not in tag:
        errors.append("AndroidManifest: " + attr + " must point to @xml/" + name)

need = ("root", "file", "database", "sharedpref", "external")
for name in ("seal_full_backup_content", "seal_data_extraction_rules"):
    try:
        xml = read(ROOT + "res/xml/" + name + ".xml")
    except OSError:
        errors.append("missing res/xml/" + name + ".xml")
        continue
    for domain in need:
        if 'exclude domain="' + domain + '"' not in xml:
            errors.append(name + ".xml must exclude domain " + domain)
    if "<include" in xml:
        errors.append(name + ".xml must not contain <include>")

gradle = read("TMessagesProj_App/build.gradle")
i = gradle.find("buildTypes {")
gradle = gradle[i:] if i >= 0 else gradle
for block in ("standalone", "release"):
    m = re.search(r"\n        " + block + r"\s*\{(.*?)\n        \}", gradle, re.S)
    if not m:
        continue
    body = m.group(1)
    if re.search(r"debuggable\s+true", body):
        errors.append(block + ": debuggable must be false")
    if not re.search(r"minifyEnabled\s+true", body):
        errors.append(block + ": minifyEnabled must be true")

if errors:
    print("SECURITY CHECK FAILED:")
    for e in errors:
        print(" - " + e)
    sys.exit(1)
print("security check ok")
