# Signature et releases Obtainium

Attention : Code généré par IA

La première signature est une décision durable : Obtainium et Android
n'acceptent les mises à jour que si elles sont signées par la même clé.
La CI ne génère donc **jamais** de clé. Sans secrets configurés, elle
produit seulement un APK debug de test clairement nommé
(`ocelys-downloader-debug-test.apk`, artefact Actions temporaire) et une
release R8 non signée qui reste en CI pour prouver taille et permissions.
Un tag `v*` sans secrets fait échouer la CI plutôt que publier un APK
signé par une clé éphémère.

## Configuration unique à faire par Miai

### 1. Générer la clé de signature (sur ton ordinateur, une seule fois)

```bash
keytool -genkeypair -v \
  -keystore ocelys-downloader-release.jks \
  -storetype JKS \
  -alias ocelys-downloader \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -dname "CN=Ocelys Downloader, O=Miai, C=FR"
```

Choisis un mot de passe de keystore et un mot de passe de clé, et
**sauvegarde le fichier `.jks` et les mots de passe en lieu sûr** : les
perdre signifie que plus aucune mise à jour ne pourra s'installer
par-dessus l'application installée (désinstallation forcée, modèles à
retélécharger).

### 2. Lire l'empreinte du certificat

```bash
keytool -list -v -keystore ocelys-downloader-release.jks -alias ocelys-downloader
```

Note la ligne `SHA-256:` : c'est l'empreinte publique à épingler.

### 3. Encoder le keystore en base64

```bash
base64 -w0 ocelys-downloader-release.jks > ocelys-downloader-release.jks.base64
```

### 4. Ajouter les secrets et la variable dans GitHub

Dépôt `mialai-ai/ocelys-downloader` → **Settings** → **Secrets and
variables** → **Actions** :

Secrets (onglet *Secrets*, bouton *New repository secret*) :

| Nom exact | Valeur |
| --- | --- |
| `OCELYS_DOWNLOADER_KEYSTORE_BASE64` | contenu du fichier `.base64` |
| `OCELYS_DOWNLOADER_KEYSTORE_PASSWORD` | mot de passe du keystore |
| `OCELYS_DOWNLOADER_KEY_ALIAS` | `ocelys-downloader` |
| `OCELYS_DOWNLOADER_KEY_PASSWORD` | mot de passe de la clé |

Variable (onglet *Variables*, bouton *New repository variable*) :

| Nom exact | Valeur |
| --- | --- |
| `EXPECTED_SIGNING_CERT_SHA256` | empreinte SHA-256 de l'étape 2 |

Ne colle jamais ces valeurs dans un chat, un commit ou un log.

## Publier une release

1. Mettre à jour `versionCode` (croissant) et `versionName` dans
   `app/build.gradle.kts`, et le changelog fastlane du nouveau
   `versionCode`.
2. Pousser sur `main`, vérifier la CI verte et l'artefact
   `ocelys-downloader-release-apk`.
3. Créer le tag `vX.Y.Z` exactement égal à `versionName` et le pousser.
4. La CI revérifie taille (≤ 5 Mio), permissions et certificat épinglé,
   puis crée la release GitHub stable avec un seul APK
   `ocelys-downloader-vX.Y.Z.apk` et des notes en français contenant
   taille, SHA-256 de l'APK, empreinte du certificat et le lien Obtainium
   en texte copiable.

## Installer l'APK debug de test

L'APK debug de test a le même package que la future release, pour pouvoir
tester le vrai bridge avec Ocelys. Il est signé par une clé de debug
éphémère de CI : avant d'installer la première release signée, il faudra
le désinstaller (réglages et modèles téléchargés seront perdus, à
retélécharger). Ne jamais le publier dans une release GitHub.
