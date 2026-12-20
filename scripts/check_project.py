#!/usr/bin/env python3
# Attention : Code généré par IA
"""Gardes du projet Ocelys Downloader, exécutées en CI avant compilation.

Échoue si : permissions Android autres qu'INTERNET + ACCESS_NETWORK_STATE,
composant exporté inattendu, service/receiver présent, catalogue de modèles
sans empreinte SHA-256 ou avec une source non HTTPS épinglée, dépendance
d'exécution ajoutée, ou licence absente.
"""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ANDROID = "{http://schemas.android.com/apk/res/android}"
errors = []


def check(condition, message):
    if not condition:
        errors.append(message)


manifest = ET.parse(ROOT / "app/src/main/AndroidManifest.xml").getroot()
permissions = {
    el.get(f"{ANDROID}name") for el in manifest.findall("uses-permission")
}
check(
    permissions == {
        "android.permission.INTERNET",
        "android.permission.ACCESS_NETWORK_STATE",
    },
    f"Permissions inattendues : {sorted(permissions)}",
)

app = manifest.find("application")
exported = []
for tag in ("activity", "provider", "service", "receiver"):
    for el in app.findall(tag):
        if el.get(f"{ANDROID}exported") == "true":
            exported.append((tag, el.get(f"{ANDROID}name")))
        if tag in ("service", "receiver"):
            errors.append(f"Composant interdit (arrière-plan) : {tag} {el.get(f'{ANDROID}name')}")
check(
    sorted(exported) == [("activity", ".MainActivity"), ("provider", ".ModelsProvider")],
    f"Composants exportés inattendus : {exported}",
)
check(app.get(f"{ANDROID}usesCleartextTraffic") == "false", "Trafic en clair non interdit")
check(app.get(f"{ANDROID}allowBackup") == "false", "Sauvegarde non désactivée")

catalog = (ROOT / "app/src/main/java/dev/miai/ocelys/downloader/Catalog.kt").read_text()
shas = re.findall(r'(?:downloadSha256|installedSha256) = "([0-9a-f]{64})"', catalog)
check(len(shas) >= 10, "Catalogue : empreintes SHA-256 épinglées manquantes")
check("https://raw.githubusercontent.com/tesseract-ocr/tessdata_fast/" in catalog,
      "Catalogue : source Tesseract officielle absente")
check("https://storage.googleapis.com/moz-fx-translations-data--303e-prod-translations-data" in catalog,
      "Catalogue : source Mozilla officielle absente")
check("translation-en-fr" in catalog and "MPL-2.0" in catalog,
      "Catalogue : pack traduction en→fr MPL-2.0 absent")
check("http://" not in catalog, "Catalogue : URL non HTTPS")

build = (ROOT / "app/build.gradle.kts").read_text()
check("dependencies" not in build, "Dépendance d'exécution ajoutée : justifier et mettre à jour les gardes")
check('applicationId = "dev.miai.ocelys.downloader"' in build, "Package inattendu")

license_text = (ROOT / "LICENSE").read_text()
check("GNU GENERAL PUBLIC LICENSE" in license_text and "Version 3" in license_text,
      "Licence GPL-3.0 absente ou illisible")

workflow = (ROOT / ".github/workflows/android.yml").read_text()
prerelease = (ROOT / ".github/workflows/prerelease-test.yml").read_text()
check("ocelys-downloader-debug-keystore-v1" in workflow, "CI : cache clé stable absent")
check("-storetype JKS" in workflow, "CI : génération JKS explicite absente")
check("EXPECTED_SIGNING_CERT_SHA256" in workflow, "CI : empreinte épinglée absente")
check("ocelys-downloader-release-apk" in prerelease, "Pré-release : artefact release signé absent")
check("ocelys-downloader-debug-test-apk" not in prerelease, "Pré-release : APK debug éphémère interdit")
for locale in ("fr-FR", "en-US"):
    base = ROOT / f"fastlane/metadata/android/{locale}"
    for name, limit in (("title.txt", 50), ("short_description.txt", 80), ("full_description.txt", 4000)):
        text = (base / name).read_text().strip()
        check(0 < len(text) <= limit, f"Fastlane {locale}/{name} : {len(text)} caractères (max {limit})")
    for changelog in (base / "changelogs").glob("*.txt"):
        check(len(changelog.read_text().strip()) <= 500, f"Fastlane {locale} changelog {changelog.name} trop long")
workflow_code = "\n".join(
    line for line in workflow.splitlines() if not line.lstrip().startswith("#")
)
check("--refresh-dependencies" not in workflow_code, "CI : --refresh-dependencies interdit")
check("5242880" in workflow, "CI : garde de taille APK (5 Mio) absente")

if errors:
    print("Gardes du projet en échec :")
    for error in errors:
        print(f" - {error}")
    sys.exit(1)
print("Gardes du projet OK : permissions, composants, catalogue, licence, CI.")
