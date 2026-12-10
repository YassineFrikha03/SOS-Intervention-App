<div align="center">

<img src="logo_sos_intervention.png" alt="SOS Intervention" width="115" />

# SOS Intervention

**Annuaire Android d'experts en urgences domestiques — 24h/24 en Tunisie**

![Android](https://img.shields.io/badge/Android-Java%2011-172554?style=flat-square&logo=android&logoColor=white)
![Material 3](https://img.shields.io/badge/UI-Material%20Design%203-1D4ED8?style=flat-square)
![FSEGT](https://img.shields.io/badge/FSEGT-3%C3%A8me%20BI%20%E2%80%A2%20DS%202-0F172A?style=flat-square)

</div>

---

## À propos

**SOS Intervention** permet de trouver et contacter en quelques secondes un professionnel qualifié (*Plombier, Serrurier, Électricien, Réparateur Machine à Café, Télécom, Climatisation…*) lors d'une urgence domestique. L'application associe une interface **Material 3 épurée** à une architecture Android native rigoureuse.

## Fonctionnalités Clés

- **Ouverture & Transitions fluides** — Écran de lancement animé (`SplashActivity`) autour du logo officiel et transitions soignées entre les vues.
- **Annuaire intelligent (`MainActivity`)** — Recherche instantanée, filtre dynamique *« Afficher uniquement les disponibles »* sans réinstanciation de `ExpertAdapter`, et mise en évidence automatique des tarifs indisponibles `> 50 DT` (fond gris clair et tarif rouge barré).
- **Intervention directe (`DetailActivity`)** — Fiche complète avec rang de l'intervenant et actions rapides sécurisées via `resolveActivity()` : **Appeler**, **Localiser sur GPS** et **Demander un devis signé**.
- **Gestion Admin** — Ajout rapide de nouveaux intervenants en mémoire depuis l'en-tête.

## Architecture

```mermaid
flowchart LR
    A["SplashActivity"] --> B["MainActivity (ListView & ExpertAdapter)"]
    B -->|"Intent explicite (YFOA_*)"| C["DetailActivity"]
    C -->|"Intents implicites sécurisés"| D["Téléphone • Maps • Email"]
```

## Exécution Rapide

```bash
git clone https://github.com/YassineFrikha03/SOS-Intervention-App.git
cd SOS-Intervention-App
./gradlew assembleDebug testDebugUnitTest
```
Ou ouvrir directement le projet dans **Android Studio** puis lancer sur un émulateur Android.

## Équipe

| Membre | Rôle | Branche |
| :--- | :--- | :--- |
| **Yassine Frikha** | Co-créateur & Admin | `dev-yassine` |
| **Omar Ayachi** | Co-créateur & Admin | `dev-omar` |

<div align="center">
  <sub>Mini-Projet Développement Mobile (2026-2027) — FSEGT</sub>
</div>
