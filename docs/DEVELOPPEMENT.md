# Développement de Zapo

Guide technique : compiler, tester et comprendre le code. Pour utiliser l'appli, voir le
[README](../README.md).

## Sommaire

- [Stack](#stack)
- [Architecture](#architecture)
- [Configuration locale](#configuration-locale)
- [Compiler](#compiler)
- [Installer sur un Fire TV par ADB](#installer-sur-un-fire-tv-par-adb)
- [Tester sans vrai portail](#tester-sans-vrai-portail)
- [Choix techniques](#choix-techniques)
- [Machines faibles](#machines-faibles)
- [Sécurité](#sécurité)

## Stack

**Android / Fire TV** : Kotlin, Jetpack Compose for TV (`androidx.tv:tv-material`),
Media3 / ExoPlayer, Coroutines / Flow, Retrofit + OkHttp + kotlinx.serialization, Room, DataStore,
Hilt, Coil.

**Windows** : Compose Multiplatform (Desktop), libmpv via JNA, OkHttp.

Toutes les versions sont centralisées dans [`gradle/libs.versions.toml`](../gradle/libs.versions.toml).

- minSdk 25, targetSdk 36, compileSdk 37.2
- AGP 9.5, Gradle 9.9 (via le wrapper), Kotlin 2.4
- **JDK 17** requis

Le paquet Android garde l'identifiant historique `dev.mytv` : le changer empêcherait les box déjà
installées de recevoir les mises à jour.

## Architecture

```
:app      UI Compose TV, ViewModels (MVVM), navigation, Hilt          (Android)
  │
  ▼
:data     Room, DataStore, chiffrement, implémentations des repositories (Android)
  │
  ▼
:core     API Xtream, sources, DNS chiffré, traduction des erreurs     (Kotlin/JVM pur)
  │
  ▼
:domain   Modèles, use cases, interfaces de repositories              (Kotlin pur)

:desktop  Appli Windows : Compose Multiplatform + libmpv, réutilise :core
```

- **Pas de réseau dans l'UI** : les ViewModels n'appellent que des use cases du domain.
- **Erreurs typées** : toute exception technique (timeout, DNS, HTTP, JSON) est traduite une seule
  fois en `AppError` (`core/.../error/ErrorMapper.kt`), et l'UI affiche un message clair pour chaque cas.
- **Sources interchangeables** : les repositories passent par l'interface `IptvSource`. Ajouter le
  M3U revient à écrire un `M3uSource` et à l'enregistrer dans `IptvSourceFactory`.
- **Parsing tolérant** : les panels Xtream renvoient un même champ tantôt en `"1"`, `1`, `true`
  ou `null`. `FlexibleStringSerializer` absorbe ces variations.
- **Télécommande et tactile dans le même APK** : les composants cliquables passent par
  `dev.mytv.ui.touch` (`Surface`, `Button`, `OutlinedButton`), qui ajoutent le toucher sans changer
  le comportement au focus.
- **Champs texte sur TV** : `TvTextField` ne prend le clavier qu'après OK (ou un toucher). Les
  flèches passent d'un champ à l'autre, Retour referme le clavier.

### Charte graphique

Les couleurs sont dans `app/.../ui/theme/Theme.kt` (`MyTvColors`) et reprises dans
`desktop/.../Main.kt` : fond `#121212`, cartes `#1E1E1E`, jaune Zapo `#FFC53D`, texte sur jaune
`#151515`. L'élément sélectionné est toujours rempli de jaune avec le texte en noir. Les sources du
logo (icône, bannière, mot « zapo ») sont dans [`design/`](../design).

## Configuration locale

```powershell
Copy-Item local.properties.example local.properties
```

Puis édite `local.properties` :

- `sdk.dir` : chemin du SDK Android (rempli automatiquement par Android Studio) ;
- facultatif, `mytv.debug.portalUrl` / `mytv.debug.username` / `mytv.debug.password` : ces valeurs
  pré-remplissent le formulaire **dans les builds debug uniquement**. Elles ne sont jamais incluses
  dans un APK release.

## Compiler

**Android, debug** (identifiant `dev.mytv.debug`, installable à côté de la version release) :

```powershell
.\gradlew.bat assembleDebug
```

**Android, release** (minifiée par R8) :

```powershell
.\gradlew.bat assembleRelease
```

Sans `keystore.properties`, l'APK est signé avec la clé debug. Pour signer avec ta propre clé, voir
`keystore.properties.example`.

**Windows** : la bibliothèque `libmpv-2.dll` doit être placée dans `desktop/resources/windows-x64/`
(dossier ignoré par git, voir les [builds Windows de mpv](https://mpv.io/installation/)).

```powershell
.\gradlew.bat :desktop:run
```

```powershell
.\gradlew.bat :desktop:createDistributable
```

Le dossier autonome (avec son runtime Java réduit) est produit dans
`desktop\build\compose\binaries\main\app\Zapo\`.

**Tests unitaires** :

```powershell
.\gradlew.bat :domain:test testDebugUnitTest
```

## Installer sur un Fire TV par ADB

1. Sur le Fire TV : **Paramètres → Ma Fire TV → À propos**, appuie 7 fois sur le nom de l'appareil,
   puis **Options pour les développeurs → Débogage ADB**.
2. Note l'adresse IP dans **À propos → Réseau**.
3. Depuis le PC, sur le même Wi-Fi :

```powershell
adb connect 192.168.1.42:5555
```

```powershell
.\gradlew.bat installDebug
```

À la première connexion, le Fire TV demande d'autoriser le PC : coche **Toujours autoriser**.

Diagnostic :

```powershell
adb logcat -s MyTV-HTTP MyTV-DNS AndroidRuntime
```

Pour voir l'écran du Fire TV depuis le PC : [scrcpy](https://github.com/Genymobile/scrcpy).

## Tester sans vrai portail

Un faux portail Xtream est fourni pour le développement. Toutes ses chaînes, programmes, films et
affiches sont **fictifs** et générés localement.

```powershell
python tools\fake_xtream.py
```

Depuis l'émulateur Android, il répond sur `http://10.0.2.2:8080` (sur le PC : `http://127.0.0.1:8080`).

| Utilisateur / mot de passe | Comportement |
|---|---|
| `demo` / `demo` | compte actif |
| `expired` / `expired` | compte expiré |
| `slow` / `slow` | répond après 60 s (test du délai dépassé) |
| autre | identifiants refusés |

Il simule 4 catégories et 40 chaînes avec un guide XMLTV, 24 films et 6 séries. Les chaînes 31 à 40
n'ont pas de guide, la chaîne 13 renvoie une erreur 404. Si **FFmpeg** est installé, des vidéos de
test (mires colorées) sont générées dans `tools/test_streams/` (ignoré par git).

Émulateur conseillé : **Android TV API 30, x86, 1080p, 2 Go de RAM**. Ses performances ne sont pas
représentatives d'un Fire TV Stick : la fluidité se valide sur l'appareil réel.

## Choix techniques

**Live TV**
- **Démarrage instantané** : tout s'affiche depuis le cache Room. Le catalogue est resynchronisé en
  arrière-plan s'il a plus de 12 h, le guide s'il a plus de 6 h.
- **Guide XMLTV** lu en flux, jamais chargé en entier en mémoire. Seule la fenêtre −2 h / +24 h est
  conservée. Si le XMLTV ne fournit rien pour une chaîne, l'appli demande `get_short_epg` au portail.
- **Un seul lecteur pour la session**, partagé entre l'aperçu et le plein écran.
- **Zapping** : la nouvelle chaîne s'affiche tout de suite, le flux se charge après 350 ms sans
  nouvel appui. Faire défiler 10 chaînes ne lance qu'un seul flux.
- Une chaîne est comptée dans « les plus regardées » après 20 s de visionnage.

**Reprise de lecture**
- Position enregistrée toutes les 15 s, à la pause, en quittant le lecteur et à la mise en veille.
- Rien n'est proposé en dessous de 30 s. Au-delà de 95 %, le contenu est considéré comme vu.

**Sauvegarde**
- Fichier chiffré PBKDF2 (210 000 itérations) + AES-256-GCM.
- Partage uniquement sur le réseau local, pendant que l'écran est ouvert, avec un code à 6 chiffres
  (5 essais maximum).

**Confidentialité réseau**
- DNS chiffré (DoH) vers Cloudflare puis Quad9, IP des résolveurs figées. Repli sur le DNS système
  si aucun ne répond.
- Passage automatique en HTTPS quand le portail annonce un port HTTPS qui fonctionne.
- Sur Windows, mpv passe par un relais local (127.0.0.1) qui résout les noms en DoH.
- Détection du VPN pour l'indicateur uniquement : un VPN n'est pas obligatoire.

## Machines faibles

- **Grilles paginées** : seules les affiches proches de l'écran sont lues en base.
- **Détection automatique** d'une machine faible : images en 16 bits et cache d'images réduit.
- **Tampon vidéo plafonné en octets** (24 Mo sur machine faible, 64 Mo sinon).
- En HLS, la qualité ne dépasse pas la définition réelle de l'écran.
- Listes du portail décodées au fil de l'eau.
- Sur Windows : tas Java limité à 192 Mo, ramasse-miettes série, compilateur JIT léger.

## Sécurité

- Android : mot de passe chiffré en AES-256-GCM avec une clé de l'Android Keystore.
  `android:allowBackup="false"`.
- Windows : identifiants chiffrés avec DPAPI dans `%APPDATA%\Zapo\portal.bin`.
- En debug, les logs HTTP masquent `username` et `password`.
- **Rien de sensible dans le dépôt** : `local.properties`, `keystore.properties` et `*.jks` sont
  ignorés par git.

> [!WARNING]
> Beaucoup de portails Xtream fonctionnent en **HTTP non chiffré** : les identifiants circulent alors
> en clair, quelle que soit l'appli. Le trafic HTTP est autorisé
> (`res/xml/network_security_config.xml`), sinon Android bloquerait ces portails.
