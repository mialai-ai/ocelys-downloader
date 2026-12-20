# F-Droid : métadonnées préparées, aucun dépôt effectué

Attention : Code généré par IA

Décision de Miai (2026-12-20) : préparer les métadonnées F-Droid dès
maintenant, déposer le jour où ce sera stable. **Aucune demande
F-Droid n'a été déposée** et aucune ne le sera sans son feu vert
ultérieur. Obtainium reste le canal principal.

## Ce qui est prêt dans ce dépôt

Structure fastlane vérifiée contre la documentation F-Droid actuelle
(titre ≤ 50 caractères, description courte ≤ 80, description longue
≤ 4000, changelog ≤ 500 par `versionCode`, images PNG/JPEG) :

- `fastlane/metadata/android/fr-FR/` et `en-US/` : `title.txt`,
  `short_description.txt`, `full_description.txt` franches (compagne
  optionnelle d'Ocelys, seule à avoir le réseau, modèles libres sur
  consentement explicite, empreintes vérifiées, import manuel sans
  réseau, jamais de texte/capture/image, aucun tracking, bridge local
  opt-in lecture seule, permission INTERNET expliquée, code généré
  par IA, projet indépendant), `changelogs/1.txt`, `2.txt`, `3.txt`.
- `images/icon.png` 512×512 dérivée du vectoriel réel de l'application
  (fond, anneau et flèche identiques), `images/featureGraphic.png`
  1024×500.
- `images/phoneScreenshots/1.png` : capture réelle de Miai (carte OCR
  français installé, 0.1.0) recadrée sur fond noir, sans barre de
  statut ni donnée personnelle. C'est une vitrine provisoire honnête,
  à remplacer par les captures de la version stable ci-dessous. La
  capture plein écran 0.1.0 avec le défaut de mise en page n'est pas
  utilisée.
- Brouillon de métadonnées fdroiddata, **non soumis** :
  `docs/fdroiddata-dev.miai.ocelys.downloader.yml`.
- Gardes CI : limites fastlane vérifiées par `scripts/check_project.py`.

## Build depuis les sources : plausible, écarts documentés

- Aucune dépendance d'exécution, aucun code propriétaire, pas de
  JitPack ; plugins AGP 8.7.3 et Kotlin 2.0.21 épinglés dans
  `gradle/libs.versions.toml`, dépôts Google Maven / Maven Central /
  Gradle Plugin Portal seulement.
- **Pas de wrapper Gradle dans le dépôt** : la CI installe Gradle
  8.11.1 explicitement. Pour F-Droid, le brouillon fdroiddata déclare
  cette version ; ajouter un wrapper épinglé reste une amélioration
  possible avant dépôt, à faire sans casser le fonctionnel.
- Signature : clé stable du cache CI pour Obtainium. F-Droid signe
  avec sa propre clé sauf build reproductible prouvé avec
  `AllowedAPKSigningKeys` ; conséquence : pas de mise à jour croisée
  Obtainium ↔ F-Droid sans désinstaller. À décider au moment du dépôt.

## Anti-fonctionnalités assumées

- **NonFreeNet** : déclarée dans le brouillon. Les modèles libres sont
  téléchargés, sur appui explicite seulement, depuis GitHub raw
  (Tesseract) et Google Cloud Storage (registre Mozilla), services non
  libres, données libres, empreintes épinglées, aucun envoi de données
  utilisateur, aucun code exécutable téléchargé.
- **TetheredNet** : évaluée, non déclarée dans le brouillon car
  l'import manuel vérifié sans réseau permet d'obtenir les modèles
  hors de ces instances ; un relecteur peut demander de l'ajouter, ou
  une URL miroir configurable. À assumer sans discuter si demandé.
- Risque principal inchangé : utilité autonome faible sans Ocelys,
  absent de F-Droid, plus maturité du projet à prouver.

## Captures à prendre sur l'appareil avant dépôt

Sur la version stable installée, sans barre de statut ni donnée
personnelle, thème de l'application :

1. Écran Modèles complet, cartes OCR et traduction visibles.
2. Téléchargement en cours avec progression et bouton annuler.
3. Modèle installé, état « prêt pour Ocelys » et suppression.
4. Interrupteur du bridge et explication d'autorisation.
5. Import manuel d'un fichier modèle.

Les déposer dans `images/phoneScreenshots/` de fr-FR (et en-US si
l'interface devient anglaise), numérotées dans l'ordre d'affichage.

## Ce qui restera côté Miai le jour venu

Feu vert explicite, compte GitLab, merge request `fdroiddata` ou
demande d'inclusion, réponses aux relecteurs, choix signature
F-Droid contre build reproductible, éventuelle attente de maturité.
