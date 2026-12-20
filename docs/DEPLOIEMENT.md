# Déploiement : Obtainium d'abord, F-Droid évalué honnêtement

Attention : Code généré par IA

## Obtainium : prêt dès la première release signée

- Release GitHub **stable**, un seul APK signé nommé
  `ocelys-downloader-vX.Y.Z.apk`, aucun APK debug dans la release stable.
- **Règle permanente de Miai (2026-12-20)** : « à chaque maj, copie
  l'apk des actions dans un release, qui doit être un pré-release, sauf
  contre indication ». Donc à **chaque livraison** : pré-release GitHub
  `v<version>-test` avec l'APK des Actions en asset unique
  `ocelys-downloader-v<version>-test.apk`, notes de version en français
  et lien de la pré-release en texte brut copiable dans le rapport de
  livraison. Précision de Miai (2026-12-20) : pas besoin de lui
  redonner le lien `obtainium://add/...` à chaque livraison ; ce lien
  ne se donne que lorsqu'il le demande ou pour un nouveau dépôt. Le
  workflow réutilisable
  `.github/workflows/prerelease-test.yml` le fait automatiquement après
  chaque Android CI verte sur `main` (taille et SHA-256 calculés et
  publiés dans les notes, commit cible = commit du run) ; première
  application manuelle : `v0.1.0-test` recopiant l'APK du run CI
  50609198757, taille et SHA-256 revérifiés avant publication.
  La pré-release ne brûle jamais le tag stable `v<version>`, réservé à
  la release stable. Depuis 0.2.1, son APK est signé par la **clé
  stable du cache CI, comme Ocelys** (empreinte épinglée et vérifiée),
  installation par-dessus ; plus aucun APK debug éphémère en
  pré-release (0.1.0-test et 0.2.0-test, signées éphémère, exigent une
  dernière désinstallation). Voir SIGNATURE-ET-RELEASES.md.
- Tag `vX.Y.Z` exactement égal à `versionName`, `versionCode` croissant.
- Notes de version en français générées par la CI : taille de l'APK,
  SHA-256 de l'APK, empreinte SHA-256 du certificat de signature.
- Même clé de signature à chaque version, restaurée depuis le cache CI
  comme Ocelys et vérifiée contre l'empreinte épinglée avant
  publication (voir SIGNATURE-ET-RELEASES.md). Cache absent ou
  empreinte différente : échec explicite, jamais de régénération
  silencieuse.
- Lien d'ajout, format vérifié dans la documentation Obtainium
  (`obtainium://add/<url>` pré-remplit l'écran d'ajout), en texte copiable :

```
obtainium://add/https://github.com/mialai-ai/ocelys-downloader
```

Variante cliquable par la redirection Obtainium :
https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/mialai-ai/ocelys-downloader

## F-Droid : verdict incertain, pas improbable

Rien n'est soumis à F-Droid sans accord explicite de Miai. Ce qui suit est
une évaluation, pas une promesse d'acceptation.

### Ce qui joue en notre faveur

- Licence claire **GPL-3.0**, code neuf, build 100 % depuis les sources.
- **Aucune dépendance d'exécution** : framework Android et bibliothèque
  standard Kotlin seulement. Pas de JitPack, pas de dépendance
  propriétaire, pas de Google Play Services. Outils de build depuis
  Google Maven / Maven Central uniquement.
- Aucun tracking, aucune analytics, aucune publicité.
- Les modèles téléchargés sont des **données libres**, pas du code
  exécutable : Tesseract `tessdata_fast` Apache-2.0,
  Bergamot/Mozilla MPL-2.0. Téléchargement uniquement sur appui
  explicite, source, taille et licence affichées avant, empreinte
  SHA-256 épinglée et vérifiée.
- Permission `INTERNET` assumée et expliquée dans la description :
  c'est la raison d'être de l'application, pour qu'Ocelys n'en ait aucune.
- **Import manuel d'un fichier modèle** déjà implémenté, sans réseau,
  avec la même vérification d'empreinte : l'application ne dépend donc
  pas entièrement d'une instance précise (GitHub) pour obtenir les
  modèles, ce qui répond à l'anti-feature *Tethered Network Services*
  et affaiblit *Non-Free Network Services* (la source par défaut reste
  GitHub, service non libre, même si les données sont libres : un
  relecteur peut quand même apposer l'étiquette).
- Métadonnées fastlane prêtes dans le dépôt (fr-FR et en-US : titre,
  descriptions, changelogs par `versionCode`, icône PNG 512×512 dérivée
  du vectoriel réel, image de présentation, capture réelle recadrée).
  Brouillon fdroiddata non soumis dans `docs/fdroiddata-dev.miai.ocelys.downloader.yml`,
  procédure et captures restantes dans `docs/FDROID.md`.

### Les risques réels

1. **Utilité autonome faible** : sans Ocelys, cette application ne sert
   presque à rien, et Ocelys n'est pas (encore) sur F-Droid. C'est le
   risque principal : un relecteur peut demander d'attendre, ou refuser
   une application « compagnon » dont l'application principale est
   absente du catalogue.
2. **Maturité** : projet tout neuf, historique court, maintenance à
   prouver. F-Droid regarde l'activité et la pérennité.
3. **Anti-feature possible** *Non-Free Network Services* à cause du
   téléchargement par défaut depuis GitHub (raw) et Google Cloud Storage (Mozilla),
   malgré l'import manuel. Une URL miroir configurable serait une parade
   supplémentaire, au prix d'affaiblir l'épinglage de l'hôte ; l'empreinte
   épinglée continuerait de garantir l'intégrité. À décider seulement si
   un relecteur le demande.
4. **Signature** : sans build reproductible prouvé, F-Droid signe avec
   sa propre clé. Conséquence concrète : un utilisateur Obtainium
   (clé développeur) et un utilisateur F-Droid (clé F-Droid) ne peuvent
   pas se mettre à jour l'un vers l'autre sans désinstaller d'abord
   (réglages et modèles perdus). Le build reproductible avec APK
   développeur publié dans les releases GitHub supprimerait cette
   friction, mais il faut le prouver, pas le déclarer.

### Ce qui resterait côté Miai, le jour venu

- Décider du moment : Miai a demandé le 2026-12-20 de préparer les
  métadonnées dès maintenant et de déposer quand ce sera stable ;
  probablement après une période de stabilité, et idéalement quand
  Ocelys lui-même est présentable à F-Droid.
- Compte GitLab et merge request sur `fdroiddata` (ou demande
  d'inclusion), réponses aux relecteurs, éventuelle attente de maturité.
- Captures propres de la version stable sur l'appareil (liste précise
  dans `docs/FDROID.md`).

### Préparé dès maintenant dans ce dépôt

- Métadonnées `fastlane/metadata/android/fr-FR` et `en-US`.
- Gardes CI compatibles F-Droid : permissions exactes, aucun composant
  d'arrière-plan, catalogue épinglé, aucune dépendance d'exécution,
  licence GPL-3.0 présente.
- Aucune soumission faite ni à faire sans accord explicite.
