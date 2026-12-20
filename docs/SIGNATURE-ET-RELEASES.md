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
elle ne régénère rien. Procédure alors : rotation volontaire ci-dessus
(désinstallation une fois, modèles à retélécharger), ou restauration
d'une sauvegarde du keystore si elle existe. Voie de secours éventuelle
à long terme : clé personnelle de Miai en secrets CI
(`OCELYS_DOWNLOADER_KEYSTORE_BASE64` et compagnie, ancienne procédure),
à décider seulement si le cache devient un problème réel ; ce n'est
pas le mécanisme en place.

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
