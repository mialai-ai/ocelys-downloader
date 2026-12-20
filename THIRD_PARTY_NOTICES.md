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

## À venir, quand la traduction arrivera

- **Bergamot / Marian** et modèles **Firefox Translations** de Mozilla,
  licence **MPL-2.0** : mêmes règles (source officielle épinglée, taille,
  licence et empreinte affichées avant téléchargement, vérification avant
  installation). Rien n'est encore téléchargé de ce côté.

## Inspiration du bridge

- **Breezy Weather** : idée du partage local opt-in entre applications
  via `ContentProvider`. Aucun code repris ; le protocole d'Ocelys
  Downloader est décrit dans docs/BRIDGE.md.

## Dépendances de compilation

Aucune dépendance d'exécution : framework Android et bibliothèque standard
Kotlin seulement. Outils de build open source (Gradle, plugin Android,
compilateur Kotlin) récupérés depuis Google Maven et Maven Central.
