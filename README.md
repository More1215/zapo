<p align="center">
  <img src="docs/images/banner.svg" alt="Zapo" width="640">
</p>

<p align="center">
  <strong>Lecteur IPTV rapide et léger pour Fire TV, Android TV, Android et Windows.</strong><br>
  Pensé pour la télécommande, à l'aise au tactile, sobre sur les petites box.
</p>

<p align="center">
  <a href="https://github.com/More1215/zapo/releases/latest"><img alt="Dernière version" src="https://img.shields.io/github/v/release/More1215/zapo?style=flat-square&color=FFC53D&labelColor=151515&label=version"></a>
  <img alt="Plateformes" src="https://img.shields.io/badge/plateformes-Fire%20TV%20%C2%B7%20Android%20TV%20%C2%B7%20Android%20%C2%B7%20Windows-FFC53D?style=flat-square&labelColor=151515">
  <img alt="Android 7.1 et plus" src="https://img.shields.io/badge/Android-7.1%2B-FFC53D?style=flat-square&labelColor=151515">
  <a href="LICENSE"><img alt="Licence GPL-3.0" src="https://img.shields.io/badge/licence-GPL--3.0-FFC53D?style=flat-square&labelColor=151515"></a>
</p>

> [!IMPORTANT]
> **Zapo est un lecteur, pas un fournisseur de contenu.** Il ne contient, ne vend, n'héberge et ne
> référence aucune chaîne, aucun film ni aucun abonnement. Il lit uniquement le portail que **tu**
> renseignes. Utilise-le seulement avec des contenus que tu as le droit de regarder. Voir
> [Mentions légales](#mentions-légales).

<p align="center">
  <img src="docs/images/accueil.jpg" alt="Accueil de Zapo : tuiles Live TV, Films, Séries, Recherche, puis Reprendre et Chaînes favorites" width="860"><br>
  <sub>Chaînes et films d'exemple, fictifs : <b>aucun contenu n'est inclus dans Zapo</b>.</sub>
</p>

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Captures d'écran](#captures-décran)
- [Installation](#installation)
- [Premiers pas](#premiers-pas)
- [Utilisation](#utilisation)
- [Confidentialité et sécurité](#confidentialité-et-sécurité)
- [Configuration requise](#configuration-requise)
- [Questions fréquentes](#questions-fréquentes)
- [Développement](#développement)
- [Licence](#licence)
- [Mentions légales](#mentions-légales)

## Fonctionnalités

| Fonction | Description |
|---|---|
| **Live TV** | Catégories, chaînes, aperçu vidéo, guide des programmes (EPG), favoris, zapping instantané avec les flèches ou CH+ / CH-. |
| **Films et séries** | Catalogue par catégories, fiches détaillées, saisons et épisodes, épisode suivant automatique. |
| **Reprendre** | Les films et épisodes commencés reprennent là où tu t'es arrêté, sur l'accueil comme dans les fiches. |
| **Recherche** | Instantanée et sans tenir compte des accents : « ete » trouve « Un Été… ». |
| **Lecteur** | Pistes audio, sous-titres (avec taille), format d'image, vitesse, mémoire tampon réglable. |
| **Plusieurs portails** | Chaque portail garde ses favoris, son cache et ses reprises. |
| **Saisie depuis le téléphone** | Un QR code s'affiche : tu remplis le portail sur ton téléphone au lieu de taper à la télécommande. |
| **Sauvegarde chiffrée** | Portails, favoris et reprises dans un fichier protégé par une phrase secrète, pour changer de box sans tout ressaisir. |
| **Mises à jour** | L'appli Android prévient quand une nouvelle version est disponible et l'installe en deux clics. |
| **Petites box** | Testé sur des appareils à 1 Go de RAM : catalogues paginés, images allégées, mémoire vidéo plafonnée. |

## Captures d'écran

> [!NOTE]
> **Chaînes et films d'exemple.** Tout ce que montrent ces captures (noms de chaînes, programmes,
> films, affiches, vidéos) est fictif et généré par le portail de test du projet. **Zapo n'inclut
> aucune chaîne ni aucun film** : l'appli est vide tant que tu n'as pas ajouté ton propre portail.

<table>
  <tr>
    <td width="50%"><img src="docs/images/live-tv.jpg" alt="Live TV : catégories, chaînes avec programme en cours, aperçu et guide"><br><sub><b>Live TV</b> : catégories, chaînes, programme en cours et aperçu.</sub></td>
    <td width="50%"><img src="docs/images/films.jpg" alt="Grille des films par catégorie"><br><sub><b>Films</b> : catalogue par catégories, la progression sous chaque affiche.</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/images/fiche-film.jpg" alt="Fiche d'un film avec le bouton Reprendre"><br><sub><b>Fiche film</b> : reprendre ou repartir du début.</sub></td>
    <td width="50%"><img src="docs/images/windows.jpg" alt="Zapo sur Windows : onglets, catégories, chaînes et lecteur"><br><sub><b>Windows</b> : la même appli, à la souris et au clavier.</sub></td>
  </tr>
</table>

<sub>Contenus d'exemple fictifs, non inclus dans l'appli.</sub>

## Installation

Toutes les versions se trouvent dans les [Releases](https://github.com/More1215/zapo/releases/latest).

| Appareil | Fichier |
|---|---|
| Fire TV, Android TV, téléphone ou tablette Android | `zapo.apk` |
| PC Windows 10 / 11 (64 bits) | `zapo-windows.msi` |

### Fire TV / Android TV, avec Downloader (recommandé)

1. Installe l'appli **Downloader** depuis la boutique de ta box.
2. Autorise-la à installer des applis :
   **Paramètres → Ma Fire TV → Options pour les développeurs → Installer des applis inconnues → Downloader**.
3. Dans Downloader, saisis le code **`8105840`**, ou ce lien :

   ```
   https://github.com/More1215/zapo/releases/latest/download/zapo.apk
   ```

4. Installe, puis ouvre **Zapo** depuis tes applis.

Ce lien pointe toujours vers la dernière version.

> [!TIP]
> Si « Options pour les développeurs » n'apparaît pas : **Paramètres → Ma Fire TV → À propos**,
> puis appuie 7 fois sur le nom de l'appareil.

### Téléphone ou tablette Android

Ouvre le lien de `zapo.apk` dans le navigateur, puis autorise l'installation quand Android le demande.

### Windows

1. Télécharge **`zapo-windows.msi`** et double-clique dessus.
2. Zapo s'installe pour ta session, sans droits administrateur, avec un raccourci sur le Bureau et
   dans le menu Démarrer.
3. Windows SmartScreen peut afficher « Windows a protégé votre ordinateur » : l'appli n'est pas
   encore signée par un certificat payant. Clique sur **Informations complémentaires → Exécuter
   quand même**.

Les nouvelles versions s'installent par-dessus l'ancienne. Pour désinstaller :
**Paramètres → Applications → Zapo → Désinstaller**.

## Premiers pas

1. Au premier lancement, Zapo demande ton portail **Xtream Codes** : l'adresse du serveur, le nom
   d'utilisateur et le mot de passe fournis par ton fournisseur.
2. Sur TV, le plus simple est **« Saisir depuis mon téléphone »** : scanne le QR code (même Wi-Fi),
   puis colle le lien ou le message reçu de ton fournisseur. La TV vérifie le portail et l'enregistre.
3. C'est prêt : **Live TV** est sélectionné, un simple OK lance la télé.

Pour ajouter, changer ou supprimer un portail : **Réglages → Portails**.

## Utilisation

### À la télécommande

**Live TV**

| Touche | Action |
|---|---|
| Haut / Bas | Parcourir les catégories ou les chaînes |
| Gauche / Droite | Passer d'une colonne à l'autre |
| OK | Regarder en plein écran |
| Appui long sur OK | Ajouter ou retirer des favoris |

**Pendant une chaîne**

| Touche | Action |
|---|---|
| Haut / Bas, CH+ / CH- | Changer de chaîne |
| Gauche ou OK | Liste complète des chaînes |
| Droite | Programme en cours et heure |
| Menu ☰ | Ajouter ou retirer des favoris |

**Pendant un film ou un épisode**

| Touche | Action |
|---|---|
| OK ou ⏯ | Pause / lecture |
| Gauche / Droite | −10 s / +30 s (les appuis rapides se cumulent) |
| Bas ou Menu ☰ | Audio, sous-titres, format d'image, vitesse |
| Retour | Quitter, la position est enregistrée |

Sur l'accueil, un **appui long sur OK** retire un élément de « Reprendre » ou des chaînes favorites.

### Au tactile (téléphone, tablette, box tactile)

Tout se touche directement : tuiles, listes, boutons et champs de saisie. Dans le lecteur de films,
touche le tiers gauche pour reculer de 10 s, le tiers droit pour avancer de 30 s, le centre pour
mettre en pause. Un appui long ouvre les réglages de lecture.

### Sur Windows

Clique sur une catégorie puis une chaîne ou un film. Double-clic sur la vidéo ou **F11** pour le
plein écran. En plein écran : **Échap** pour sortir, **Haut / Bas** pour zapper, **Espace** pour la
pause, **Gauche / Droite** pour reculer ou avancer.

## Confidentialité et sécurité

**Tes identifiants restent sur ton appareil.**
- Sur Android, le mot de passe du portail est chiffré en AES-256-GCM avec une clé de l'Android
  Keystore, qui ne peut pas être extraite de l'appareil.
- Sur Windows, il est chiffré avec la protection de données de Windows (DPAPI), liée à ta session.
- Les sauvegardes sont chiffrées (PBKDF2 + AES-256-GCM) avec la phrase secrète que tu choisis.
  Elles transitent uniquement sur ton réseau local, jamais par Internet ni par un service tiers.

**Zapo limite ce que ton fournisseur d'accès peut voir.**

| Protection | Effet |
|---|---|
| DNS chiffré (DoH), via Cloudflare puis Quad9 | Les noms des serveurs contactés ne circulent plus en clair. |
| Passage automatique en HTTPS | Quand le portail le permet, les adresses, identifiants et vidéos sont chiffrés. |
| Identification neutre | Les requêtes ne portent aucun nom d'appli IPTV connu. |
| Indicateur « 🔒 VPN actif » | S'affiche quand ton trafic passe par un VPN. |

Un VPN reste facultatif. Sans VPN, ton fournisseur d'accès voit toujours l'adresse IP du serveur
contacté, et, si le portail n'est accessible qu'en HTTP, le contenu en clair.

**Aucune collecte.** Zapo n'intègre ni publicité, ni statistiques, ni traceur. Il ne contacte que
ton portail, les résolveurs DNS ci-dessus et GitHub, pour vérifier les mises à jour.

## Configuration requise

| Appareil | Minimum |
|---|---|
| Fire TV / Android TV | Fire OS 6 ou Android 7.1, 1 Go de RAM |
| Téléphone / tablette | Android 7.1 |
| Windows | Windows 10 ou 11, 64 bits |
| Réseau | Pour la HD, une connexion stable d'au moins 10 Mbit/s est recommandée |

## Questions fréquentes

<details>
<summary><b>Zapo fournit-il des chaînes ?</b></summary>

Non. Zapo est un lecteur, comme un lecteur vidéo. Tu dois disposer de ton propre abonnement, auprès
d'un service autorisé à diffuser ces contenus.
</details>

<details>
<summary><b>« Impossible d'installer » ou « Appli bloquée » sur Fire TV</b></summary>

Autorise l'appli qui installe (Downloader) dans **Options pour les développeurs → Installer des
applis inconnues**. Pour les mises à jour faites depuis Zapo, autorise aussi **Zapo** au même endroit,
une seule fois.
</details>

<details>
<summary><b>Une chaîne ne démarre pas ou saccade</b></summary>

Dans **Réglages → Lecteur**, essaie le format de chaîne **HLS** et la mémoire tampon **Stabilité**.
Si l'image est cassée, passe le décodage vidéo en **Logiciel**. Vérifie aussi que ton abonnement est
actif.
</details>

<details>
<summary><b>Comment passer sur une nouvelle box sans tout ressaisir ?</b></summary>

Sur l'ancienne : **Réglages → Sauvegarde et restauration**, ouvre l'adresse affichée sur un PC ou un
téléphone du même Wi-Fi, puis télécharge la sauvegarde. Sur la nouvelle : « Restaurer une
sauvegarde » et envoie le fichier avec sa phrase secrète.
</details>

## Développement

Zapo est écrit en Kotlin. Le code Xtream, réseau et DNS est partagé entre les deux applis :

- **Android / Fire TV** : Jetpack Compose for TV, Media3 (ExoPlayer), Room, Hilt.
- **Windows** : Compose Multiplatform, lecteur [libmpv](https://mpv.io).

Compilation, architecture, faux portail de test et choix techniques :
**[docs/DEVELOPPEMENT.md](docs/DEVELOPPEMENT.md)**.

## Licence

Zapo est un logiciel libre, publié sous la licence **GNU GPL v3.0**. Tu peux l'utiliser, l'étudier,
le modifier et le redistribuer, à condition que toute version redistribuée reste sous la même
licence, avec son code source. Texte complet : [LICENSE](LICENSE).

Le nom « Zapo » et son logo ne sont pas couverts par cette licence : une version modifiée doit porter
un autre nom et un autre logo.

## Mentions légales

**Contenus.** Les chaînes, programmes et films visibles sur les captures d'écran sont des exemples
fictifs créés pour la démonstration ; ils ne sont pas inclus dans l'appli. Zapo ne fournit, ne vend, n'héberge et ne référence aucun contenu audiovisuel, aucune
liste de chaînes et aucun abonnement. L'appli se contente de lire les flux du portail renseigné par
l'utilisateur. Chaque utilisateur est seul responsable des sources qu'il configure et doit s'assurer
qu'il a le droit d'y accéder. Regarder ou diffuser des contenus sans l'autorisation de leurs ayants
droit est illégal dans de nombreux pays, dont la France. Les auteurs de Zapo ne cautionnent aucun
usage contraire au droit d'auteur.

**Marques.** Zapo n'est ni affilié, ni approuvé, ni sponsorisé par Amazon, Google, Microsoft ou
les éditeurs de Xtream Codes. Fire TV, Android TV, Android et Windows sont des marques de leurs
propriétaires respectifs, citées uniquement pour indiquer la compatibilité.

**Garantie.** Comme le prévoit la licence GPL-3.0, Zapo est fourni « tel quel », sans garantie d'aucune sorte. Les auteurs ne peuvent
être tenus responsables d'un dommage lié à son utilisation.

**Composants tiers.** Zapo utilise des logiciels libres, chacun soumis à sa propre licence :

| Composant | Licence |
|---|---|
| [mpv / libmpv](https://github.com/mpv-player/mpv) (lecteur de l'appli Windows) | GPL-2.0-or-later |
| [AndroidX, Jetpack Compose, Media3](https://developer.android.com/jetpack) | Apache-2.0 |
| [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform), [Kotlin](https://kotlinlang.org) | Apache-2.0 |
| [OkHttp, Retrofit](https://square.github.io/okhttp/) | Apache-2.0 |
| [Coil](https://coil-kt.github.io/coil/) | Apache-2.0 |
| [Hilt / Dagger](https://dagger.dev/hilt/) | Apache-2.0 |
| [JNA](https://github.com/java-native-access/jna) | Apache-2.0 / LGPL-2.1 |

Le code source de libmpv est disponible sur [github.com/mpv-player/mpv](https://github.com/mpv-player/mpv).
