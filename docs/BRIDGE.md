# Bridge Ocelys Downloader → Ocelys

Attention : Code généré par IA

Passage local dans l'esprit du bridge de Breezy Weather : un
`ContentProvider` en lecture seule, opt-in désactivé par défaut, sans
service permanent ni sondage. Il ne sert qu'au moment du transfert demandé
par l'utilisateur. Aucune donnée de l'utilisateur n'y transite, seulement
des fichiers de modèles publics.

## Conditions d'accès

Chaque appel est refusé (`SecurityException`) sauf si **toutes** ces
conditions sont vraies :

1. l'utilisateur a activé « Autoriser Ocelys à récupérer les modèles
   téléchargés » dans Ocelys Downloader (désactivé par défaut) ;
2. l'appelant est le package `dev.miai.orbittouch` ;
3. son certificat de signature unique a exactement l'empreinte SHA-256
   épinglée dans `BuildConfig.OCELYS_CERT_SHA256` (surchargeable à la
   compilation par `-PocelysCertSha256=<hex>` pour un build de test).

Exception : Ocelys Downloader lui-même (même UID), pour son bouton
« Tester le bridge ».

Ocelys doit faire la vérification symétrique avant de faire confiance à
l'extension : package `dev.miai.ocelys.downloader` et empreinte du
certificat de signature de l'extension, épinglée côté Ocelys dès la
première release signée (elle sera publiée dans les notes de release).
Chaque application garde sa propre clé : pas de clé partagée entre dépôts.

## Adresses

Autorité : `dev.miai.ocelys.downloader.models`

### Catalogue local

`content://dev.miai.ocelys.downloader.models/models`

`query()` renvoie une ligne par modèle du catalogue, colonnes :

| Colonne | Type | Sens |
| --- | --- | --- |
| `id` | texte | identifiant stable, ex. `ocr-eng` |
| `name` | texte | nom affiché en français |
| `language` | texte | code langue, ex. `eng`, `fra`, `en-fr` |
| `kind` | texte | `ocr` ou `translation` |
| `file_name` | texte | nom du fichier si modèle à un seul fichier, sinon vide |
| `size_bytes` | entier | taille installée totale exacte, en octets |
| `sha256` | texte | empreinte du fichier unique, sinon vide (voir `/files`) |
| `license` | texte | licence du modèle |
| `installed` | entier | 1 si tout le pack est présent, tailles exactes, sinon 0 |
| `file_count` | entier | nombre de fichiers du pack (1 pour l'OCR, 3 pour Bergamot) |
| `download_size_bytes` | entier | taille totale téléchargée (gzip compris) |

`content://dev.miai.ocelys.downloader.models/models/<id>` renvoie la seule
ligne du modèle demandé (ou zéro ligne si l'id est inconnu du catalogue).

### Fichiers d'un pack

`content://dev.miai.ocelys.downloader.models/models/<id>/files`

`query()` renvoie une ligne par fichier du pack (zéro ligne si l'id est
inconnu) : `model_id`, `file_name`, `size_bytes` (taille installée
exacte), `sha256` (empreinte du contenu installé, hex minuscules),
`installed` (1 si présent avec la taille exacte).

Pack traduction actuel : `translation-en-fr`, 3 fichiers installés
décompressés — `model.enfr.intgemm.alphas.bin` (31 561 787 octets),
`vocab.enfr.spm` (814 404 octets), `lex.50.50.enfr.s2t.bin`
(4 372 936 octets), total installé 36 749 127 octets. Le vocabulaire est
partagé source/cible (`vocab.`), le modèle attend
`gemm-precision: int8shiftAlphaAll` côté Bergamot.

### Fichier modèle

- Modèle à un seul fichier (OCR) :
  `openFile(content://dev.miai.ocelys.downloader.models/models/<id>, "r")`
- Fichier d'un pack :
  `openFile(content://dev.miai.ocelys.downloader.models/models/<id>/files/<file_name>, "r")`
  Demander le flux d'un pack sans préciser le fichier renvoie une
  `FileNotFoundException` qui explique l'adresse à utiliser.
- Lecture seule : tout autre mode est refusé.
- L'empreinte complète du fichier est revérifiée avant l'ouverture ;
  modèle/fichier inconnu, absent ou empreinte invalide =
  `FileNotFoundException` avec un message en français.
- Bridge désactivé (opt-in éteint) ou appelant non autorisé =
  `SecurityException` avec un message en français, pour `query()` comme
  pour `openFile()`. Un id inconnu au catalogue renvoie zéro ligne,
  pas une erreur.
- `insert`, `update`, `delete` sont refusés.

## Côté Ocelys (à brancher dans le dépôt principal)

1. Vérifier package + certificat de l'extension.
2. Interroger le catalogue ; si `SecurityException`, guider l'utilisateur
   vers l'interrupteur du bridge dans Ocelys Downloader.
3. Lire chaque flux du pack (`/files/<file_name>`), écrire en fichiers
   temporaires privés, vérifier taille et SHA-256 de chaque fichier
   contre le catalogue épinglé **dans Ocelys** (pas seulement celui
   annoncé par l'extension), puis installer le pack tout-ou-rien.
4. Dire à l'utilisateur qu'il peut supprimer la copie dans Ocelys
   Downloader pour ne pas garder deux exemplaires. Le bridge étant en
   lecture seule, l'extension ne peut pas savoir seule que le transfert a
   réussi : suppression manuelle assumée pour cette première version,
   plutôt qu'un canal d'écriture déguisé.

## Signature et chemin de test réaliste

L'APK de test debug publié en artefact CI est signé par une clé debug
éphémère de CI : son empreinte change à chaque run, donc Ocelys release
ne peut pas l'épingler durablement, et il ne faut surtout pas affaiblir
la release en acceptant « n'importe quelle signature » pour le package
de l'extension. Deux chemins propres, par ordre de préférence :

1. **Release signée de l'extension d'abord** (recommandé) : une fois les
   secrets de signature configurés (voir docs/SIGNATURE-ET-RELEASES.md),
   la première release Obtainium a une empreinte stable, publiée dans
   les notes de release ; Ocelys release épingle cette empreinte et le
   test sur l'appareil se fait dans les conditions réelles. L'APK debug
   de test doit alors être désinstallé avant d'installer la release.
2. **Épinglage debug limité aux builds debug d'Ocelys** : un build debug
   d'Ocelys peut épingler l'empreinte de l'APK debug de l'extension du
   run précis testé (surcharge à la compilation des deux côtés), à
   condition que ce code d'exception soit absent ou inactif en release.
   Utile pour prouver la chaîne avant la première release signée, mais
   chaque nouveau run CI change l'empreinte à épingler.

Dans les deux cas, la vérification symétrique package + certificat
reste obligatoire ; seul l'endroit où vit l'empreinte de test change.

## Limites honnêtes de la 0.2.0

- Le côté Ocelys du bridge n'est pas encore branché : la chaîne complète
  n'est pas prouvée sur l'appareil, seul le côté extension l'est par
  construction et par le bouton de test interne.
- Catalogue : OCR anglais/français et traduction Bergamot anglais →
  français. Le moteur de traduction n'est pas encore dans Ocelys :
  l'extension télécharge et transmet le pack, rien ne traduit encore.
- Français → anglais absent : il ferait dépasser le budget de base.
