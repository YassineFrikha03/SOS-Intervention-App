# SOS Intervention

![Java](https://img.shields.io/badge/Langage-Java%20Natif-ED8B00?style=flat-square)
![Android](https://img.shields.io/badge/Plateforme-Android%20AndroidX-3DDC84?style=flat-square)
![minSdk](https://img.shields.io/badge/minSdk-24%20(Android%207.0)-blue?style=flat-square)
![targetSdk](https://img.shields.io/badge/compileSdk%20%2F%20targetSdk-34-informational?style=flat-square)

Application Android native développée en **Java pur** (sans Kotlin, sans Compose, sans RecyclerView, sans bibliothèque tierce) servant d'annuaire d'intervenants en urgences domestiques dans le Grand Tunis. Elle permet de consulter 14 experts, de filtrer dynamiquement les intervenants disponibles sans réinstancier l'adaptateur, de consulter une fiche d'intervention complète et de déclencher des actions rapides sécurisées (Appeler, Localiser, Demander un devis par email ou SMS).

---

## 1. Contexte académique

- **Module** : Développement Mobile
- **Niveau** : 3ème année Business Intelligence (BI)
- **Établissement** : Faculté des Sciences Économiques et de Gestion de Tunis (FSEGT)
- **Année universitaire** : 2026–2027
- **Date limite de rendu** : Mercredi 09 décembre à 18h
- **Dépôt GitHub** : https://github.com/YassineFrikha03/SOS-Intervention-App

---

## 2. Membres du groupe

| Membre | Compte GitHub | Branche personnelle | Contributions réalisées |
|---|---|---|---|
| **EL AYACHI Omar** | `omarelayachi-cmd` | `dev-omar` | Parties 1 à 5 complètes (modèle, données, adaptateur, filtre dynamique, navigation explicite, fiche complète, Intents implicites sécurisés, bonus splash screen animé & cascade d'entrée, refonte visuelle Material Design 3, documentation et captures) |
| **Yassine Frikha** | `YassineFrikha03` | `dev-yassine` | Initialisation du dépôt GitHub (`main`) et développement sur la branche dédiée `dev-yassine` |
| **Anas Zaghdoud A02** | `—` | `dev_6-mohamed-anas-zaghdoud` | Membre du groupe — branche dédiée `dev_6-mohamed-anas-zaghdoud` |

---

## 3. Fonctionnalités principales & bonus

- **Annuaire personnalisé (`MainActivity`)** : affichage de **14 experts** tunisiens via `ListView` et `ExpertAdapter` (`ArrayAdapter<Expert>` avec `ViewHolder`). Chaque ligne affiche une icône vectorielle de spécialité, le nom en gras, la spécialité, le tarif horaire formaté (`DT/h`) et une pastille verte/rouge de disponibilité.
- **Mise en forme conditionnelle stricte** : si un expert est indisponible **et** que son tarif horaire est **strictement supérieur à 50 DT/h** (`estIndisponibleEtCher()`), la ligne passe sur fond gris clair et le tarif s'affiche en rouge barré (`Paint.STRIKE_THRU_TEXT_FLAG`), avec réinitialisation complète dans la branche `else` pour le recyclage.
- **Filtre dynamique sans réinstanciation** : `CheckBox` « Afficher uniquement les disponibles » en haut de l'écran, filtrant en temps réel vers les **8 experts disponibles** via `expertAdapter.mettreAJourListe(...)`, compteur dynamique, conservation de l'état à la rotation (`onSaveInstanceState` + `android:saveEnabled="false"`).
- **Navigation explicite & fiche complète (`DetailActivity`)** : transmission champ par champ des **11 extras** préfixés `OE_` (dont le rang `Intervenant n°X sur Y` basé sur la liste affichée), anti double-clic (600 ms), bouton retour conservant le filtre.
- **3 actions rapides sécurisées (Intents implicites)** :
  - **Appeler** : `ACTION_DIAL` avec URI `tel:` nettoyée (aucune permission `CALL_PHONE`).
  - **Localiser** : `ACTION_VIEW` avec URI `geo:lat,lng?q=lat,lng(nom)` formatée en `Locale.US` et encodée via `Uri.encode`.
  - **Demander un devis** : boîte de dialogue Email (`ACTION_SENDTO` `mailto:`) ou SMS (`ACTION_SENDTO` `smsto:`), corps pré-rempli mentionnant le nom et la spécialité et se terminant **exactement** par `ExtraKeys.SIGNATURE` (`EL AYACHI Omar`).
  - **Sécurité Android 11+** : méthode unique `lancerIntentSecurise()` (`resolveActivity` + `try/catch` + `Toast` explicite) et bloc `<queries>` dans le Manifest.
- **Bonus implémentés** :
  - **Refonte visuelle Material Design 3 & sélecteur d'apparence** : thème `DayNight` (`Clair` par défaut / `Sombre` / `Selon le système`) persisté dans `SharedPreferences` (`ThemeManager` + `SosApplication`), barre d'outils dégradée (`MaterialToolbar`), cartes colorées par spécialité (`PaletteSpecialite`), fiche à en-tête dégradé dynamique, nouveau logo adaptatif + monochrome Android 13+ + repli API 24–25.
  - **Splash screen officiel animé** (`androidx.core:core-splashscreen:1.0.1`) avec logo SOS harmonisé en zone sûre 72/108 (`avd_logo_sos.xml`, pulsation sirène 1000 ms), animation de sortie (zoom + fondu 450 ms) et variante mode sombre (`values-night/colors.xml`).
  - **Animations fluides et accessibles** : cascade d'entrée au premier lancement (`res/anim/`), halo pulsant sur les pastilles des disponibles (annulé au recyclage/détachement), filtre animé après mise à jour synchrone + compteur animé (`ValueAnimator`), transition partagée de l'icône vers la fiche (`ActivityOptionsCompat` + `supportFinishAfterTransition()`), cascade des cartes de la fiche + battement du badge « Disponible », et retour d'appui `StateListAnimator` (`res/animator/etat_appui.xml`). Toutes respectent `AnimationHelper.animationsActivees()`.

---

## 4. Apparence et animations (Refonte visuelle)

| Thème clair (cartes colorées) | Thème sombre (`#0F1117` / `#1A1D26`) | Sélecteur d'apparence |
| :---: | :---: | :---: |
| ![Thème clair](docs/screenshots/13_theme_clair.png) | ![Thème sombre](docs/screenshots/14_theme_sombre.png) | ![Sélecteur de thème](docs/screenshots/15_selecteur_theme.png) |

| Nouvelle fiche (en-tête dégradé par spécialité) | Nouveau logo adaptatif (tiroir d'applications) |
| :---: | :---: |
| ![Nouvelle fiche](docs/screenshots/16_fiche_nouvelle.png) | ![Icône lanceur](docs/screenshots/17_icone_lanceur.png) |

---

## 5. Captures d'écran fonctionnelles (Parties 1 à 5)

| Splash screen | Annuaire complet (14 experts) | Annuaire filtré (8 disponibles) |
| :---: | :---: | :---: |
| ![Splash screen](docs/screenshots/01_splash.png) | ![Annuaire complet](docs/screenshots/02_annuaire_complet.png) | ![Annuaire filtré](docs/screenshots/03_annuaire_filtre.png) |

| Fiche disponible (`n°1 sur 8`) | Fiche indisponible > 50 DT (`55 DT/h` barré) | Composeur pré-rempli (`ACTION_DIAL`) |
| :---: | :---: | :---: |
| ![Fiche disponible](docs/screenshots/04_fiche_disponible.png) | ![Fiche indisponible cher](docs/screenshots/05_fiche_indisponible_cher.png) | ![Composeur](docs/screenshots/06_composeur.png) |

| Choix du canal (Email / SMS) | Mode sombre (`values-night`) | Mode paysage (`ScrollView`) |
| :---: | :---: | :---: |
| ![Choix du canal](docs/screenshots/08_choix_canal.png) | ![Mode sombre](docs/screenshots/11_mode_sombre.png) | ![Mode paysage](docs/screenshots/12_paysage.png) |

> *Note : les 3 captures complémentaires dépendant d'applications tierces Google ou d'un émulateur AOSP sans Google Apps (`07_carte.png`, `09_devis_signature.png`, `10_toast_aucune_app.png`) peuvent être ajoutées dans `docs/screenshots/` lors des tests manuels dans Android Studio.*

---

## 6. Architecture du projet

### Arborescence commentée
```text
app/src/main/
├── AndroidManifest.xml                  # SosApplication, activités, thème splash sur MainActivity, <queries> Android 11+
├── java/com/example/sosintervention/
│   ├── SosApplication.java              # Application : applique le thème sauvegardé dès le démarrage
│   ├── MainActivity.java                # MaterialToolbar, sélecteur de thème, splash, cascade, filtre/compteur animés, transition partagée
│   ├── DetailActivity.java              # En-tête dégradé par spécialité, cascade des cartes, lancerIntentSecurise(), 3 actions
│   ├── model/
│   │   └── Expert.java                  # Modèle (9 attributs, getTarifFormate, estIndisponibleEtCher, Serializable)
│   ├── data/
│   │   └── ExpertData.java              # Jeu de 14 experts tunisiens (8 disponibles, 6 indisponibles, cas limite 50.0)
│   ├── adapter/
│   │   └── ExpertAdapter.java           # ArrayAdapter<Expert>, ViewHolder, cartes colorées, règle gris/barré, halo pulsant, mettreAJourListe()
│   └── utils/
│       ├── ExtraKeys.java               # 11 clés OE_EXPERT_* + SIGNATURE = "EL AYACHI Omar"
│       ├── AnimationHelper.java         # Vérification minSdk 24 de ANIMATOR_DURATION_SCALE
│       ├── ThemeManager.java            # Persistance OE_PREFS/OE_PREF_THEME (défaut MODE_CLAIR), fondu fenêtre, barres système
│       └── PaletteSpecialite.java       # Couleur par spécialité (10 spécialités jour/nuit mappées sur iconeResId)
└── res/
    ├── anim/                            # item_entree_liste.xml, layout_entree_liste.xml (cascade d'entrée)
    ├── animator/                        # etat_appui.xml (StateListAnimator scale 0.96 sur les boutons)
    ├── drawable/                        # Icônes spécialités, icônes lanceur adaptatif/monochrome, logo splash, badges, fonds dégradés
    ├── layout/                          # activity_main.xml, item_expert.xml (MaterialCardView), activity_detail.xml
    ├── menu/                            # menu_main.xml (bouton action_theme lune/soleil)
    ├── mipmap-anydpi-v26/               # ic_launcher.xml & ic_launcher_round.xml (adaptive-icon + monochrome)
    ├── mipmap-anydpi/                   # Repli vectoriel API 24–25
    ├── values/                          # colors.xml, strings.xml, themes.xml (Material3 DayNight NoActionBar + Theme.App.Starting)
    └── values-night/                    # colors.xml & themes.xml (palette et surfaces sombres)
```

### Flux de navigation et d'Intents
```mermaid
flowchart LR
    A["MainActivity (Annuaire + CheckBox)"] -->|"Intent explicite + 11 extras OE_EXPERT_*"| B["DetailActivity (Fiche d'intervention)"]
    B -->|"lancerIntentSecurise() : ACTION_DIAL tel:"| C["Composeur téléphonique"]
    B -->|"lancerIntentSecurise() : ACTION_VIEW geo:"| D["Application de cartographie"]
    B -->|"AlertDialog -> ACTION_SENDTO mailto: / smsto:"| E["Email ou SMS signé EL AYACHI Omar"]
    B -.->|"resolveActivity == null"| F["Toast explicite (aucun crash)"]
```

---

## 7. Tableau de conformité au cahier des charges

| Exigence de l'énoncé | Implémentation (fichier + méthode) | Statut |
|---|---|---|
| Classe `Expert` avec 9 attributs exacts | `model/Expert.java` (`nom`, `specialite`, `tarifHoraire`, `telephone`, `email`, `latitude`, `longitude`, `estDisponible`, `@DrawableRes iconeResId`) | ✅ |
| Au moins 12 experts réalistes | `data/ExpertData.java` → `chargerExperts()` (**14 experts**, contexte Grand Tunis, 8 disponibles / 6 indisponibles) | ✅ |
| `CheckBox` de filtre en haut de l'écran | `res/layout/activity_main.xml` (`@+id/cbDisponibles`, `android:saveEnabled="false"`) | ✅ |
| `ListView` + `ArrayAdapter<Expert>` (pas de RecyclerView) | `adapter/ExpertAdapter.java` (`extends ArrayAdapter<Expert>`, pattern `ViewHolder`) | ✅ |
| Ligne `item_expert` (icône, nom gras, spécialité, tarif, pastille) | `res/layout/item_expert.xml` + `ExpertAdapter.getView()` | ✅ |
| Règle indisponible ET tarif > 50 DT (gris clair + rouge barré) | `Expert.estIndisponibleEtCher()` (`SEUIL_TARIF = 50.0`) + `ExpertAdapter.getView()` (`if` + `else` complet) | ✅ |
| Cas limite indisponible à 50.0 exactement → style normal | `ExpertData.java` (`Leila Gharbi`, `50.0`, `false`) + test strict `>` | ✅ |
| Rafraîchissement sans réinstanciation de l'adapter | `MainActivity.appliquerFiltre()` → `ExpertAdapter.mettreAJourListe()` (1 seul `new ExpertAdapter(`) | ✅ |
| Conservation de `listeComplete` intacte | `MainActivity.construireListeFiltree()` crée toujours une nouvelle `ArrayList<Expert>` | ✅ |
| Intent explicite + position dans la liste affichée + total affiché | `MainActivity.ouvrirFicheExpert()` (`expertAdapter.getItem(position)`, `position + 1`, `expertAdapter.getCount()`) | ✅ |
| Rang « Intervenant n°X sur Y » | `DetailActivity.afficherFicheExpert()` + `strings.xml` (`format_rang`) | ✅ |
| Clés `putExtra` préfixées par les initiales | `utils/ExtraKeys.java` (11 clés `OE_EXPERT_*`) + `MainActivity.ETAT_FILTRE` (`OE_ETAT_FILTRE`) | ✅ |
| Action Appeler (`ACTION_DIAL`, sans `CALL_PHONE`) | `DetailActivity.appelerExpert()` → `tel:` nettoyé | ✅ |
| Action Localiser (`ACTION_VIEW` `geo:`) | `DetailActivity.localiserExpert()` → `Locale.US` + `Uri.encode()` | ✅ |
| Action Demander un devis (`ACTION_SENDTO`) avec signature finale | `DetailActivity.construireCorpsDevis()`, `envoyerDevisParEmail()`, `envoyerDevisParSms()` terminés par `ExtraKeys.SIGNATURE` | ✅ |
| Sécurisation `resolveActivity` + `Toast` explicite + `<queries>` | `DetailActivity.lancerIntentSecurise()` + `AndroidManifest.xml` (`<queries>` 4 intents) | ✅ |
| 100 % des commentaires en arabe numérotés | Vérifié automatiquement sur **65 fichiers** (0 anomalie, 0 `TODO`) | ✅ |
| Une branche par membre & nb commits ≥ nb jours | Branches `dev-omar` (**51 commits**), `dev-yassine` (**22 commits**) et `dev_6-mohamed-anas-zaghdoud` sur 2 jours distincts | ✅ |

---

## 8. Choix techniques justifiés

- **Liste maître (`listeComplete`) + copie (`listeAffichee`)** : `ArrayAdapter` stocke la référence de la liste passée à son constructeur ; passer une copie et construire une nouvelle liste dans `construireListeFiltree()` garantit que `clear()` dans `mettreAJourListe()` ne vide jamais la source de données ni la liste passée en paramètre.
- **`expertAdapter.getItem(position)` dans le clic** : quand le filtre est coché, l'indice `position` correspond à la liste filtrée et non à `listeComplete` ; lire l'expert depuis l'adaptateur garantit l'ouverture de la bonne fiche et le bon rang `n°X sur 8`.
- **Bloc `<queries>` dans `AndroidManifest.xml`** : imposé depuis Android 11 (API 30) par les restrictions de visibilité des paquets ; sans lui, `intent.resolveActivity(getPackageManager())` retourne `null` même si l'application cible est installée.
- **`ACTION_DIAL` plutôt que `ACTION_CALL`** : ouvre le composeur pré-rempli en laissant l'utilisateur confirmer l'appel, sans demander la permission dangereuse `CALL_PHONE`.
- **Sujet et corps dans l'URI `mailto:` ET en extras (`EXTRA_SUBJECT` / `EXTRA_TEXT`)** : assure la compatibilité maximale avec les clients mail Android (sans `EXTRA_EMAIL` pour éviter un doublon de destinataire).
- **API officielle `androidx.core:core-splashscreen` + `AnimationHelper`** : évite une `SplashActivity` dédiée et tout double splash sur Android 12+, tout en lisant `Settings.Global.ANIMATOR_DURATION_SCALE` (compatible `minSdk 24`) pour respecter l'accessibilité.

---

## 9. Installation et lancement

### Prérequis
- **Android Studio** (Ladybug / Meerkat ou version récente)
- **JDK 17+** (JBR intégré d'Android Studio compatible)
- **Android SDK** avec plateforme API 34 (`compileSdk 34`, `minSdk 24`)

### Étapes
```bash
git clone https://github.com/YassineFrikha03/SOS-Intervention-App.git
cd SOS-Intervention-App
```
1. Ouvrir le dossier dans **Android Studio** et laisser la synchronisation Gradle se terminer.
2. Sélectionner un émulateur Android (API 24 à 34+) ou un téléphone physique.
3. Cliquer sur **Run ▶** (ou exécuter `./gradlew assembleDebug` en ligne de commande).

---

## 10. Scénarios de test pour le correcteur

1. **Splash screen & cascade initiale** : lancer l'application à froid → observer le fond rouge avec pulsation du logo SOS (~1 s), la sortie fluide (~450 ms) puis l'apparition en cascade des lignes de l'annuaire et le compteur **« 14 experts affichés »**.
2. **Règle d'affichage conditionnelle & cas limite** : vérifier que les 3 premiers experts (`Mohamed Ben Salah` 55 DT, `Sami Trabelsi` 65 DT, `Karim Jebali` 80 DT) ont un fond gris clair et un tarif rouge barré, tandis que `Leila Gharbi` (indisponible à **50 DT** exactement) et `Nizar Bouazizi` (disponible à 60 DT) conservent le style normal. Faire défiler rapidement haut/bas pour vérifier l'absence de résidu de recyclage.
3. **Filtre dynamique & ordre d'origine** : cocher « Afficher uniquement les disponibles » → **« 8 experts affichés »** (uniquement pastilles vertes, sans rejeu de la cascade). Décocher → retour aux **14 experts dans l'ordre d'origine**. Répéter 10 fois.
4. **Clic avec filtre inactif puis actif** :
   - Filtre décoché → cliquer la 4ᵉ ligne (`Leila Gharbi`) → vérifie **« Intervenant n°4 sur 14 »**.
   - Filtre coché → cliquer la 2ᵉ ligne (`Hatem Dridi`, 2ᵉ disponible) → vérifie **« Intervenant n°2 sur 8 »**.
   - Cliquer sur la flèche retour `←` → retour à `MainActivity` avec le filtre **conservé**.
5. **Rotation avec filtre coché** : cocher le filtre, pivoter l'écran en paysage → la case reste cochée, 8 experts restent affichés, ni le splash ni la cascade ne se rejouent.
6. **Actions rapides & vérification de signature** :
   - Cliquer **Appeler** → composeur ouvert avec `+216 98 412 305`.
   - Cliquer **Localiser** → carte ouverte sur la position GPS avec le nom de l'expert.
   - Cliquer **Demander un devis** → choisir **Par email** ou **Par SMS** → vérifier que le message mentionne le nom + la spécialité et se termine exactement par **`EL AYACHI Omar`**.
7. **Émulateur sans application compatible (test du Toast)** : sur un émulateur AOSP sans Google Maps / client mail (ou après désactivation de Maps), cliquer sur **Localiser** ou **Par email** → un **Toast explicite** s'affiche sans aucun crash.
8. **Accessibilité (animations désactivées)** : dans *Options pour les développeurs* → mettre *Échelle de durée d'animation* sur *Désactivée* → relancer l'application : ouverture directe, toutes les vues visibles (alpha 1).

---

## 11. Organisation Git

- **Stratégie de branches** : branche d'intégration `main` protégée + une branche personnelle par membre (`dev-omar`, `dev-yassine`, `dev_6-mohamed-anas-zaghdoud`), intégrées vers `main` par Pull Request avec **merge commit** (sans squash ni suppression des branches).
- **Convention de commits** : format conventionnel en français (`chore:`, `build:`, `feat(model):`, `feat(adapter):`, `feat(main):`, `feat(detail):`, `fix(anim):`, `docs:`, `refactor:`).
- **Activité réelle vérifiée** :
  - `dev-omar` : **51 commits** sur **2 jours distincts** (`2026-12-06`, `2026-12-10`).
  - `dev-yassine` : **22 commits**.
  - `dev_6-mohamed-anas-zaghdoud` : branche dédiée créée sur le dépôt distant.
- **Tag de rendu** : `v1.0-rendu` prévu sur `main` après fusion finale.

---

## 12. Auteurs et mention académique

Projet réalisé par **EL AYACHI Omar**, **Yassine Frikha** et **Anas Zaghdoud A02** dans le cadre de l'examen DS2 du module **Développement Mobile** — **3ème BI, FSEGT (Université de Tunis El Manar), 2026–2027**.
