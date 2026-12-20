# Signature et releases Obtainium

Attention : Code généré par IA

Même mécanisme qu'Ocelys, à la demande de Miai : **clé stable restaurée
depuis le cache CI**, empreinte SHA-256 du certificat épinglée dans le
workflow et vérifiée à chaque run sur le keystore restauré **et** sur
l'APK produit. Échec explicite si le cache est absent ou si l'empreinte
diffère : jamais de nouvelle clé générée en silence, car un APK signé
par une autre clé ne s'installe pas par-dessus l'application installée
(constaté sur 0.2.0-test par-dessus 0.1.0, signatures debug éphémères).

## Mécanisme

- Cache Actions `ocelys-downloader-debug-keystore-v1`, fichier
  `~/.android/debug.keystore`, alias `androiddebugkey`, mot de passe
  public conventionnel `android` comme Ocelys : la stabilité vient du
  cache, pas d'un secret.
- Génération **unique** à l'amorçage, au format **JKS explicite**
  (Gradle attend du JKS ; un keystore PKCS12 restauré serait ignoré et
  la clé régénérée, piège vécu sur Ocelys ; conversion PKCS12 → JKS
  prévue si un ancien cache réapparaît, même clé, même empreinte).
- Empreinte épinglée : `EXPECTED_SIGNING_CERT_SHA256` dans
  `.github/workflows/android.yml` (source unique, relue par le workflow
  pré-release et le workflow de garde du cache) :
  `b0eb1f24d2adf41eed080fa67a556f25a7115c349b87cf4770cbc276774089a4`
  Clé générée au run d'amorçage 50612812335 (0.2.1), empreinte relevée
  sur l'APK release produit.
- L'APK publié (artefact Actions, pré-release Obtainium, release
  stable) est l'APK **release R8 signé par cette clé stable**.
  Plus aucune pré-release avec un APK debug éphémère.
- Pré-release à chaque mise à jour selon la règle de Miai :
  `v<version>-test`, asset unique `ocelys-downloader-v<version>-test.apk`,
  notes avec taille, SHA-256 de l'APK et empreinte du certificat.
  Le tag stable `v<version>` reste réservé à la release stable, signée
  par la même clé.
- Rotation volontaire uniquement : variable de dépôt
  `ALLOW_NEW_DEBUG_KEY=true`, génération d'une nouvelle clé,
  désinstallation nécessaire côté appareil, nouvelle empreinte à
  épingler, puis retirer la variable.

## Limite du cache, en toute honnêteté

GitHub évince les caches non utilisés depuis 7 jours, et peut
désactiver les workflows planifiés après une longue inactivité du
dépôt. Parade : workflow `cache-cle-stable.yml` qui restaure et
vérifie le cache deux fois par semaine, sans rien publier.

Si le cache disparaît malgré tout : la CI **échoue explicitement**,
elle ne régénère rien. Procédure alors : restauration de la sauvegarde
chiffrée ci-dessous si elle existe, sinon rotation volontaire
(désinstallation une fois, modèles à retélécharger). Voie de secours
éventuelle à long terme : clé personnelle de Miai en secrets CI
(`OCELYS_DOWNLOADER_KEYSTORE_BASE64` et compagnie, ancienne procédure),
à décider seulement si le cache devient un problème réel ; ce n'est
pas le mécanisme en place.

## Exporter la sauvegarde chiffrée de la clé

Même mécanisme que l'export Ocelys : le cache n'est pas un coffre,
la sauvegarde chiffrée gardée hors GitHub est la protection durable.

Prérequis : le secret de dépôt `SIGNING_BACKUP_PASSPHRASE` existe
(Settings, Secrets and variables, Actions), phrase de passe forte
gardée dans un gestionnaire de mots de passe, jamais dans le chat,
jamais perdue : sans elle, la sauvegarde est inutilisable.

1. GitHub, onglet Actions, « Exporter la sauvegarde chiffrée de la
   clé », Run workflow, branche `main`. Lien direct :
   https://github.com/mialai-ai/ocelys-downloader/actions/workflows/export-sauvegarde-cle.yml
2. Le run restaure la clé depuis le cache (échec explicite si le
   cache est absent, jamais de régénération), vérifie l'empreinte
   épinglée, chiffre avec `SIGNING_BACKUP_PASSPHRASE`
   (AES-256-CBC, sel, PBKDF2 600 000 itérations, comme Ocelys),
   re-déchiffre dans le runner et revérifie l'empreinte, puis publie
   l'artefact `ocelys-downloader-signature-sauvegarde-chiffree`
   (rétention 3 jours) et le SHA-256 du fichier chiffré dans le
   résumé du run. La clé en clair ne quitte jamais le runner.
3. Télécharger l'artefact, vérifier son SHA-256, garder le fichier
   `ocelys-downloader-cle-signature.keystore.enc` en deux endroits
   hors GitHub (par exemple gestionnaire de mots de passe et disque
   externe), puis supprimer l'artefact du run.

Déchiffrement local, le jour où il faut restaurer :

```sh
openssl enc -d -aes-256-cbc -pbkdf2 -iter 600000 \
  -in ocelys-downloader-cle-signature.keystore.enc \
  -out debug.keystore
keytool -list -v -keystore debug.keystore -storepass android \
  -alias androiddebugkey
```

L'empreinte affichée doit être celle épinglée dans `android.yml` :
`b0eb1f24d2adf41eed080fa67a556f25a7115c349b87cf4770cbc276774089a4`.

## Restauration en cas de perte du cache

1. Retrouver la sauvegarde chiffrée et sa phrase de passe.
2. Déchiffrer localement, vérifier l'empreinte épinglée.
3. Remettre la clé à disposition de la CI : recréer les secrets de
   signature depuis la sauvegarde déchiffrée (voie de secours
   ci-dessus) et basculer le workflow dessus, ou réamorcer le cache
   avec le keystore restauré, sans jamais générer une autre clé.
4. Lancer la CI, vérifier empreinte du keystore, signature de
   l'APK produit, installation par-dessus et réglages conservés.
5. Sauvegarde et phrase de passe perdues toutes les deux : rotation
   volontaire uniquement (`ALLOW_NEW_DEBUG_KEY=true`), nouvelle
   empreinte à épingler, désinstallation unique côté appareil.
   Jamais pour débloquer une CI.

## Transition

- 0.1.0 et 0.2.0 (pré-releases debug éphémères) : **dernière
  désinstallation** avant la première version à signature stable
  (0.2.1), réglages et modèles téléchargés à refaire une fois.
- À partir de 0.2.1 : mises à jour **par-dessus**, réglages et
  modèles conservés, comme Ocelys.

## Publier une version

1. Incrémenter `versionCode` et `versionName`, changelog fastlane du
   nouveau `versionCode`.
2. Pousser sur `main` : CI verte, artefact
   `ocelys-downloader-release-apk` signé clé stable, empreinte vérifiée.
3. La pré-release `v<version>-test` est créée automatiquement
   (idempotente par version).
4. Release stable éventuelle : tag `vX.Y.Z` égal à `versionName`,
   même clé, un seul APK `ocelys-downloader-vX.Y.Z.apk`.
