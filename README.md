<div align="center">

<img src="logo_sos_intervention.png" alt="Logo Officiel SOS Intervention" width="135" />

# SOS Intervention

**Annuaire Mobile Intelligent d'Intervenants en Urgences Domestiques (24h/24 • Tunisie)**

[![Android](https://img.shields.io/badge/Platform-Android%20Native-16A34A?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Language](https://img.shields.io/badge/Language-Java%2011-EA580C?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
[![UI](https://img.shields.io/badge/Design-Material%203-1D4ED8?style=for-the-badge&logo=materialdesign&logoColor=white)](https://m3.material.io/)
[![FSEGT](https://img.shields.io/badge/FSEGT-3%C3%A8me%20BI%20%E2%80%A2%20DS%202-0B132B?style=for-the-badge)](#cadre-académique--équipe)

*Mini-Projet de Développement Mobile (DS 2) — Faculté des Sciences Économiques et de Gestion de Tunis (FSEGT) — Année Universitaire 2026-2027*

</div>

---

## Cadre Académique & Équipe

| Étudiant (Admin) | Rôle | Branche GitHub dédiée |
| :--- | :--- | :--- |
| **FRIKHA Yassine** | Co-créateur & Administrateur | [`dev-yassine`](https://github.com/YassineFrikha03/SOS-Intervention-App/tree/dev-yassine) |
| **EL AYACHI Omar** | Co-créateur & Administrateur | [`dev-omar`](https://github.com/YassineFrikha03/SOS-Intervention-App/tree/dev-omar) |

- **Établissement** : FSEGT — 3ème année Licence Business Intelligence (**3ème BI**)
- **Matière** : Développement Mobile (Android Natif)
- **Préfixe officiel des clés `putExtra`** : `YFOA_` (**Y**assine **F**rikha & **O**mar **A**yachi)
- **Signature officielle des demandes de devis (`ACTION_SENDTO`)** : `Yassine Frikha et Omar Ayachi`
- **Convention de commentaires du code** : Code intégralement commenté en **arabe avec les chiffres** (Derja tunisienne / Arabizi), conformément aux instructions de l'énoncé.

---

## Présentation du Projet

**SOS Intervention** est une application Android native conçue pour mettre rapidement en relation des particuliers avec des ouvriers et experts qualifiés lors d'urgences domestiques en Tunisie (*Plomberie, Serrurerie & Blindage, Réparation de machines à café, Télécom & Fibre, Électricité, Climatisation, Chaudière & Gaz, Électroménager, Vitrerie, Domotique*).

L'application allie le **respect strict de toutes les contraintes techniques du cahier des charges** (`ListView`, `ArrayAdapter<Expert>`, mise à jour sans réinstanciation, règle conditionnelle dans `getView()`, sécurisation des Intents implicites via `resolveActivity()`) à une **expérience utilisateur moderne** (Material Design 3, logo sur mesure, écran de démarrage animé, transitions fluides et loader inter-pages).

---

## Conformité au Cahier des Charges (DS 2)

| Exigence / Contrainte de l'énoncé | Statut | Implémentation dans le projet |
| :--- | :---: | :--- |
| **Modèle `Expert`** avec les 9 attributs exacts (`nom`, `specialite`, `tarifHoraire` en DT, `telephone`, `email`, `latitude`, `longitude`, `estDisponible`, `iconeResId`) | ✅ | `Expert.java` |
| **Chargement initial `>= 12` experts variés** en mémoire (`ArrayList<Expert>`) | ✅ | **14 experts** variés préchargés dans `MainActivity.chargerExpertsInitiaux()` |
| **Filtre dynamique** intitulé « *Afficher uniquement les disponibles* » | ✅ | `MaterialSwitch` (`switchFiltreDisponibles`) en haut de `activity_main.xml` |
| **`ListView` + `ExpertAdapter extends ArrayAdapter<Expert>`** obligatoires | ✅ | `ListView` (`listViewExperts`) + `ExpertAdapter.java` + `item_expert.xml` |
| **Contenu d'une ligne** : icône (`ImageView`), **nom en gras**, spécialité, tarif (`45 DT/h`), **pastille verte/rouge** | ✅ | `item_expert.xml` + `ViewHolder` dans `ExpertAdapter.getView()` |
| **Règle conditionnelle dans `getView()`** : si *indisponible* **ET** *tarif `> 50 DT`* → fond **gris clair** + tarif **rouge barré** (style par défaut conservé sinon, recyclage géré) | ✅ | `if (!expert.isEstDisponible() && expert.getTarifHoraire() > 50.0)` avec `Paint.STRIKE_THRU_TEXT_FLAG` |
| **Rafraîchissement sans réinstanciation** lors du filtrage | ✅ | `new ExpertAdapter(...)` appelé **une seule fois** dans `onCreate()` ; mise à jour via `expertAdapter.mettreAJourListe(...)` |
| **Navigation par Intent explicite** transmettant toutes les infos + position dans la liste affichée | ✅ | `MainActivity.ouvrirFicheAvecLoading(...)` → `DetailActivity.class` |
| **Affichage du profil complet & du rang** (« *Intervenant n°4 sur 12* ») | ✅ | `DetailActivity.afficherProfilComplet()` (`position + 1` sur `total`) |
| **3 Actions rapides par Intents implicites** : *Appeler* (`ACTION_DIAL`), *Localiser* (`ACTION_VIEW` `geo:`), *Demander un devis* (`ACTION_SENDTO`) | ✅ | `DetailActivity.java` (`tel:`, `geo:`, `mailto:` + option bonus `smsto:`) |
| **Sécurisation `intent.resolveActivity(getPackageManager())`** + `Toast` explicite si aucune application compatible n'est installée | ✅ | Vérification systématique avant chaque `startActivity()` + bloc `<queries>` Android 11+ dans `AndroidManifest.xml` |
| **Clés `putExtra` préfixées** par les initiales en majuscules | ✅ | Toutes les clés centralisées dans `IntentKeys.java` (`YFOA_EXPERT_*`) |
| **Signature finale obligatoire** du message `ACTION_SENDTO` | ✅ | Corps du message se terminant strictement par `Yassine Frikha et Omar Ayachi` |
| **Code commenté en arabe (avec les chiffres)** | ✅ | Toutes les classes Java et vues XML commentées en Derja tunisienne / Arabizi |

---

## Parcours Utilisateur & Architecture de Navigation

```mermaid
flowchart LR
    Splash["SplashActivity\n(Logo animé + Barre de loading)"] -->|"Transition Fade/Scale"| Main["MainActivity\n(Annuaire ListView + Filtres & KPI)"]
    Main -->|"Intent explicite (clés YFOA_*)\n+ Loader de transition"| Detail["DetailActivity\n(Profil complet + Rang + Simulateur DT)"]
    Detail -->|"ACTION_DIAL (tel:)\n+ resolveActivity()"| Dialer["Composeur Téléphonique"]
    Detail -->|"ACTION_VIEW (geo:)\n+ resolveActivity()"| Maps["Application Cartographie GPS"]
    Detail -->|"ACTION_SENDTO (mailto: / smsto:)\n+ Signature Yassine Frikha et Omar Ayachi"| Mail["Messagerie Email / SMS"]
```

---

## Fonctionnalités Bonus & Améliorations UX/UI

Conformément à la liberté totale accordée par l'énoncé pour enrichir l'application :

1. **Identité Visuelle & Logo Officiel sur mesure** : création d'un emblème vectoriel multi-dégradés (`ic_logo_sos_emblem.xml`), d'icônes adaptatives Android (`mipmap-anydpi`) et d'un rendu haute définition (`logo_sos_intervention.png`).
2. **Écran d'ouverture animé (`SplashActivity`)** : animation d'entrée du logo avec rebond, halo lumineux pulsé et barre de progression dynamique (`0% → 100%`) détaillant les étapes de chargement.
3. **Loader inter-pages & Transitions fluides** : carte modale animée (`view_page_loader.xml`) avec anneau rotatif autour du logo lors du changement d'écran, animations de transition personnalisées (`res/anim/`) et apparition en cascade des lignes de la `ListView`.
4. **Tableau de bord KPI en temps réel** : affichage dynamique en haut de l'annuaire du nombre d'intervenants affichés, du nombre d'experts disponibles et du tarif horaire moyen en DT/h.
5. **Recherche instantanée & Tri par tarif** : filtrage en direct par nom ou spécialité (avec bouton d'effacement rapide `✕`) et puces de tri (*Ordre initial*, *Tarif croissant ↑*, *Tarif décroissant ↓*) opérant toujours sur **la même instance** de `ExpertAdapter`.
6. **Espace Admin (`dialog_add_expert.xml`)** : bouton flottant permettant aux administrateurs (**Yassine Frikha & Omar Ayachi**) d'ajouter dynamiquement un nouvel intervenant en mémoire avec mise à jour immédiate de la liste.
7. **Simulateur de coût d'intervention & Devis SMS** : calcul interactif du budget estimé en Dinars Tunisiens selon le nombre d'heures (`1h` à `12h`) dans `DetailActivity`, complété par un bouton de demande de devis rapide par SMS (`ACTION_SENDTO` `smsto:`).

---

## Arborescence Principale du Projet

```text
SOS-Intervention-App/
├── logo_sos_intervention.png                  # Logo officiel HD (1024x1024)
├── README.md                                  # Documentation complète du projet
└── app/
    ├── build.gradle.kts                       # Configuration Android & dépendances Material 3
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml            # Activités + <queries> (tel, geo, mailto, smsto)
        │   ├── java/com/example/sosintervention/
        │   │   ├── SplashActivity.java        # Écran d'ouverture animé & barre de chargement
        │   │   ├── MainActivity.java          # Activité 1 : Annuaire, filtres, KPI & ajout Admin
        │   │   ├── DetailActivity.java        # Activité 2 : Fiche complète, simulateur & Intents
        │   │   ├── Expert.java                # Modèle de données (9 attributs métier)
        │   │   ├── ExpertAdapter.java         # ArrayAdapter<Expert> + règle > 50 DT & recyclage
        │   │   └── IntentKeys.java            # Constantes YFOA_* & signature officielle
        │   └── res/
        │       ├── anim/                      # Transitions entre écrans & cascade ListView
        │       ├── drawable/                  # Logo vectoriel, icônes de spécialités & badges UI
        │       ├── layout/
        │       │   ├── activity_splash.xml    # Interface de chargement au lancement
        │       │   ├── activity_main.xml      # Interface principale avec Switch & ListView
        │       │   ├── item_expert.xml        # Layout personnalisé d'une ligne d'expert
        │       │   ├── activity_detail.xml    # Interface détaillée de la fiche d'intervention
        │       │   ├── dialog_add_expert.xml  # Formulaire modal Espace Admin
        │       │   └── view_page_loader.xml   # Overlay animé de chargement entre les pages
        │       └── values/                    # Couleurs (colors.xml), textes (strings.xml), thème
        └── test/java/com/example/sosintervention/
            └── ExampleUnitTest.java           # Tests unitaires (Expert, YFOA_, seuil 50 DT)
```

---

## Prérequis, Installation & Tests

### Prérequis
- **Android Studio** (Ladybug / Meerkat ou plus récent)
- **JDK 11+** (géré automatiquement par le toolchain Gradle)
- **Android SDK** : `minSdk = 35` / `targetSdk = 37`

### Installation & Lancement
1. Cloner le dépôt et basculer sur la branche souhaitée :
   ```bash
   git clone https://github.com/YassineFrikha03/SOS-Intervention-App.git
   cd SOS-Intervention-App
   git checkout dev-yassine
   ```
2. Ouvrir le dossier dans **Android Studio**, laisser **Gradle Sync** se terminer, puis cliquer sur **Run ▶** sur un émulateur ou un smartphone Android.

### Compilation & Tests en ligne de commande
```powershell
# Compiler l'APK de debug
.\gradlew.bat assembleDebug

# Exécuter les tests unitaires JUnit
.\gradlew.bat testDebugUnitTest
```

---

<div align="center">
  <sub>Réalisé avec soin par <strong>Yassine Frikha</strong> &amp; <strong>Omar Ayachi</strong> — 3ème BI • FSEGT (2026-2027)</sub>
</div>
