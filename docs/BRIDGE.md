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
| `language` | texte | code langue, ex. `eng`, `fra` |
| `kind` | texte | `ocr` (plus tard `translation`) |
| `file_name` | texte | nom de fichier attendu, ex. `eng.traineddata` |
| `size_bytes` | entier | taille exacte en octets |
| `sha256` | texte | empreinte SHA-256 attendue, hex minuscules |
| `license` | texte | licence du modèle |
| `installed` | entier | 1 si présent ici avec la taille exacte, sinon 0 |

`content://dev.miai.ocelys.downloader.models/models/<id>` renvoie la seule
ligne du modèle demandé (ou zéro ligne si l'id est inconnu du catalogue).

### Fichier modèle

`openFile(content://dev.miai.ocelys.downloader.models/models/<id>, "r")`

- Lecture seule : tout autre mode est refusé.
- L'empreinte complète du fichier est revérifiée avant l'ouverture ;
  modèle absent ou empreinte invalide = `FileNotFoundException` avec un
  message en français.
- `insert`, `update`, `delete` sont refusés.

## Côté Ocelys (à brancher dans le dépôt principal)

1. Vérifier package + certificat de l'extension.
2. Interroger le catalogue ; si `SecurityException`, guider l'utilisateur
   vers l'interrupteur du bridge dans Ocelys Downloader.
3. Lire le flux, écrire en fichier temporaire privé, vérifier taille et
   SHA-256 contre le catalogue épinglé **dans Ocelys** (pas seulement
   celui annoncé par l'extension), puis installer atomiquement.
4. Dire à l'utilisateur qu'il peut supprimer la copie dans Ocelys
   Downloader pour ne pas garder deux exemplaires. Le bridge étant en
   lecture seule, l'extension ne peut pas savoir seule que le transfert a
   réussi : suppression manuelle assumée pour cette première version,
   plutôt qu'un canal d'écriture déguisé.

## Limites honnêtes de la 0.1.0

- Le côté Ocelys du bridge n'est pas encore branché : la chaîne complète
  n'est pas prouvée sur l'appareil, seul le côté extension l'est par
  construction et par le bouton de test interne.
- Catalogue OCR seulement ; traduction Bergamot/Marian à venir avec
  source, taille et empreinte vérifiées de la même manière.
