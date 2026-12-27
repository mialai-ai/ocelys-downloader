# Règles du projet

Attention : Code généré par IA

Ce fichier regroupe les principes et le processus de travail du
projet, pour les contributeurs. La documentation utilisateur vit dans
le README et les autres fichiers de `docs/` ; les notes de version
publiées sur GitHub restent des notes pour utilisateurs, sans règles
internes.

## Principes

- **Ocelys garde zéro permission réseau.** Cette extension est la
  seule application du duo à avoir accès à Internet, uniquement pour
  télécharger des modèles OCR/traduction depuis leur source officielle,
  sur appui explicite, avec taille, source et licence affichées.
- **Jamais de données de l'utilisateur** : l'extension ne reçoit ni
  texte, ni capture, ni image. L'OCR et la traduction tournent dans
  Ocelys, localement, sur action explicite.
- **Modèles vérifiés** : taille exacte et empreinte SHA-256 épinglée
  vérifiées avant installation, installation tout-ou-rien pour les
  packs, import manuel vérifié possible sans réseau.
- **Bridge local en lecture seule**, désactivé par défaut, appelant
  vérifié par package et certificat épinglés des deux côtés, aucune
  clé de signature partagée entre les deux applications
  (voir [BRIDGE.md](BRIDGE.md)).
- **Fluidité, sécurité, batterie** dans tout le code : aucun service
  permanent, aucun démarrage automatique, aucun sondage ; le bridge ne
  sert qu'au moment du transfert demandé.
- **Fonctionnel d'abord** : tout doit rester fonctionnel sur
  l'appareil de test avant la modernité des dépendances ; en cas de
  doute sur une mise à jour de dépendance, ne pas fusionner. Aucune
  dépendance propriétaire.
- **Optionnel toujours** : chaque fonctionnalité est désactivable
  séparément, jamais imposée, désactivée par défaut quand c'est
  cohérent.
- **Plafond de taille** : pack de base ≤ 100 Mo (extension ≤ 5 Mio,
  vérifié en CI ; Ocelys et moteurs ≤ 25 Mo ; modèles OCR ≤ 10 Mo ;
  modèle de traduction anglais → français ≤ 40 Mo).
- **Interface** : simple, arrondie, icônes vectorielles plutôt
  qu'emojis, français pour les nouvelles chaînes, noir complet OLED
  sans dégradé en option.
- **Transparence** : mention « Attention : Code généré par IA »,
  crédits open source visibles, projet indépendant non affilié aux
  projets dont il s'inspire (voir
  [../THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md)).

## Processus de livraison

- À chaque mise à jour, l'APK produit par les Actions est copié dans
  une **pré-release GitHub** `v<version>-test`, asset unique, pour
  qu'Obtainium le trouve (activer « Inclure les pre-releases »),
  sauf contre-indication explicite. Le tag stable `v<version>` reste
  réservé à une éventuelle release stable.
- L'APK publié est signé par la **clé stable** du projet, empreinte
  épinglée et vérifiée en CI ; jamais d'APK debug éphémère en
  pré-release, jamais de nouvelle clé générée en silence
  (voir [SIGNATURE-ET-RELEASES.md](SIGNATURE-ET-RELEASES.md)).
- Les notes de pré-release et de release sont des **notes de version
  pour utilisateurs** : version, changements, taille, empreintes,
  installation. Pas de règles internes dedans.
- Après chaque livraison, trois pistes d'évolution sont proposées et
  le mainteneur choisit lesquelles suivre ; une piste écartée n'est
  pas reproposée telle quelle.
- **Identité d'auteur** : les commits, tags, commentaires et releases
  paraissent sous le compte du mainteneur ou le bot GitHub Actions,
  jamais sous le nom d'un assistant, qui peut correspondre au compte
  GitHub d'une autre personne.
- Un correctif n'est annoncé comme réglé qu'après test sur l'appareil
  de test ; avant cela, il est « livré, à tester ».

## Déploiement

- **Obtainium** est le canal principal
  (voir [DEPLOIEMENT.md](DEPLOIEMENT.md)).
- **F-Droid** : métadonnées préparées dans le dépôt, aucun dépôt
  effectué à ce jour ; la demande attendra que le projet soit stable
  (voir [FDROID.md](FDROID.md)).
