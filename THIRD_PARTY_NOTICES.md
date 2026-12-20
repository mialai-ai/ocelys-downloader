# Crédits et licences tiers

Attention : Code généré par IA

Ocelys Downloader est un projet indépendant, non affilié aux projets
ci-dessous. Son code est sous GPL-3.0 (voir LICENSE).

## Modèles OCR téléchargés (données, pas du code)

- **Tesseract** et modèles **`tessdata_fast`** — dépôt officiel
  `tesseract-ocr/tessdata_fast`, licence **Apache-2.0**. Les fichiers
  `eng.traineddata` et `fra.traineddata` sont téléchargés sur appui
  explicite depuis un commit épinglé de ce dépôt, avec taille et empreinte
  SHA-256 vérifiées avant installation. Aucun modèle n'est embarqué dans
  l'APK.

## Modèles de traduction téléchargés (données, pas du code)

- **Firefox Translations** de **Mozilla**, moteur **Bergamot / Marian**,
  licence **MPL-2.0** : les modèles sont distribués sous MPL-2.0 par le
  projet mozilla/translations. Le pack anglais → français (modèle,
  vocabulaire SentencePiece, lexique court) est téléchargé sur appui
  explicite depuis le registre officiel Mozilla (bucket public Google
  Cloud Storage du projet), dossier d'exécution épinglé, tailles et
  empreintes SHA-256 compressées et décompressées vérifiées avant
  installation tout-ou-rien. Aucun modèle n'est embarqué dans l'APK, et
  aucun moteur de traduction n'est inclus dans cette extension.

## Inspiration du bridge

- **Breezy Weather** : idée du partage local opt-in entre applications
  via `ContentProvider`. Aucun code repris ; le protocole d'Ocelys
  Downloader est décrit dans docs/BRIDGE.md.

## Dépendances de compilation

Aucune dépendance d'exécution : framework Android et bibliothèque standard
Kotlin seulement. Outils de build open source (Gradle, plugin Android,
compilateur Kotlin) récupérés depuis Google Maven et Maven Central.
