# Ocelys Downloader

Attention : Code généré par IA

Extension optionnelle d'[Ocelys](https://github.com/mialai-ai/ocelys)
(dépôt principal historique, anciennement `orbit-touch`, renommé — même
historique). Seul ce dépôt-ci, `ocelys-downloader`, est nouveau.

Ocelys garde **zéro permission réseau**. Ocelys Downloader est la seule
application du duo à avoir accès à Internet, uniquement pour :

1. télécharger, sur appui explicite, des modèles OCR/traduction depuis leur
   source officielle, avec taille et licence affichées ;
2. vérifier leur empreinte SHA-256 épinglée avant installation ;
3. les transmettre en local à Ocelys par un bridge en lecture seule,
   désactivé par défaut, dans l'esprit du bridge de Breezy Weather.

Elle ne reçoit **jamais** de texte, de capture ou d'image de l'utilisateur.
L'OCR et la traduction tournent dans Ocelys, localement, sur action
explicite. Aucun service permanent, aucun sondage, aucun suivi, aucune
publicité. Permissions Android : `INTERNET` et `ACCESS_NETWORK_STATE`,
rien d'autre — la CI le vérifie sur l'APK produit.

Il est aussi possible d'**importer les fichiers d'un modèle
manuellement**, sans réseau : même vérification de taille et d'empreinte,
fichier par fichier pour les packs.

## État actuel (0.2.1)

- Catalogue OCR Tesseract `tessdata_fast` : anglais (4 113 088 octets) et
  français (1 130 365 octets), source officielle épinglée par commit,
  empreintes SHA-256 vérifiées depuis la source le 2026-12-20.
- Catalogue traduction Bergamot anglais → français (Firefox Translations
  de Mozilla, MPL-2.0) : pack de 3 fichiers gzip depuis le registre
  officiel Mozilla, dossier d'exécution épinglé, 25 752 472 octets à
  télécharger, 36 749 127 octets installés, empreintes compressées et
  décompressées vérifiées depuis les fichiers réels le 2026-12-20.
- Téléchargement HTTPS annulable avec progression, pack tout-ou-rien,
  stockage privé, suppression, import manuel vérifié fichier par fichier.
- Bridge `ContentProvider` lecture seule : opt-in désactivé par défaut,
  appelant refusé sauf Ocelys (package `dev.miai.orbittouch` + certificat
  épinglé), catalogue et flux par fichier de pack.
  Protocole complet : [docs/BRIDGE.md](docs/BRIDGE.md).
- Côté Ocelys, la récupération des modèles par le bridge et les moteurs
  OCR/traduction restent à brancher dans le dépôt principal : cette
  extension prouve son côté du protocole, pas encore la chaîne complète
  sur l'appareil.
- Signature stable comme Ocelys depuis 0.2.1 : clé restaurée depuis le
  cache CI, empreinte épinglée et vérifiée, pré-releases Obtainium
  installables par-dessus (dernière désinstallation depuis les versions
  de test 0.1.0 et 0.2.0). Métadonnées F-Droid préparées, aucun dépôt
  effectué.

Budget taille : pack de base ≤ 100 Mo (extension ≤ 5 Mio, vérifié en CI ;
Ocelys + moteurs ≤ 25 Mo ; OCR eng+fra ≤ 10 Mo ; traduction en→fr ≤ 40 Mo).

## Installation et mises à jour (Obtainium)

À chaque mise à jour, l'APK des Actions est copié en pré-release
GitHub `vX.Y.Z-test` (activer « Inclure les pre-releases » dans
Obtainium), signé par la clé stable ; releases stables éventuelles
avec un seul APK `ocelys-downloader-vX.Y.Z.apk`, même clé. Lien d'ajout
Obtainium, en texte copiable :

```
obtainium://add/https://github.com/mialai-ai/ocelys-downloader
```

Variante cliquable (redirection Obtainium) :
[Ajouter à Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/mialai-ai/ocelys-downloader)

Déploiement Obtainium et évaluation F-Droid : [docs/DEPLOIEMENT.md](docs/DEPLOIEMENT.md).
Règles et principes du projet : [docs/REGLES-DU-PROJET.md](docs/REGLES-DU-PROJET.md).
Signature et publication d'une release : [docs/SIGNATURE-ET-RELEASES.md](docs/SIGNATURE-ET-RELEASES.md).

## Licence et crédits

Code sous licence **GPL-3.0** (voir [LICENSE](LICENSE)), par cohérence
avec Ocelys. Modèles et crédits tiers : [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)
(Tesseract et `tessdata_fast`, Apache-2.0 ; Bergamot/Marian et modèles
Firefox Translations de Mozilla, MPL-2.0).

Projet indépendant, non affilié à Tesseract, Mozilla ni Breezy Weather.
