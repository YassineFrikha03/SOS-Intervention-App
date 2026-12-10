# SOS Intervention — Annuaire d'Urgences Domestiques (Android)

<p align="center">
  <img src="logo_sos_intervention.png" alt="Logo SOS Intervention" width="140" />
</p>

Application Android native développée en **Java** dans le cadre du **Mini-Projet DS 2 (3ème BI — FSEGT, 2026-2027)**.

## Équipe & Administrateurs
- **Yassine Frikha**
- **Omar Ayachi**

## Fonctionnalités Principales
- **Écran d'ouverture animé (`SplashActivity`)** : logo officiel *SOS Intervention*, halo lumineux pulsé et barre de progression dynamique.
- **Annuaire dynamique (`MainActivity` + `ListView` + `ExpertAdapter extends ArrayAdapter<Expert>`)** :
  - 14 experts variés préchargés en mémoire au démarrage.
  - Filtre dynamique **« Afficher uniquement les disponibles »** avec rafraîchissement **sans réinstanciation** de `ExpertAdapter`.
  - Règle d'affichage conditionnel dans `getView()` : fond **gris clair** et tarif en **rouge barré** pour les experts indisponibles dont le tarif est strictement supérieur à `50 DT`.
  - Barre de recherche instantanée, tri par tarif, compteurs KPI en temps réel et **Espace Admin** d'ajout dynamique d'intervenant.
- **Fiche d'Intervention (`DetailActivity`)** :
  - Profil complet et affichage du rang exact (`« Intervenant n°X sur Y »`).
  - Simulateur interactif de coût horaire en Dinars Tunisiens (DT).
  - Transitions fluides et loader animé entre les pages.
  - **Actions rapides par Intents implicites sécurisés** via `resolveActivity(getPackageManager())` + `Toast` explicite :
    - **Appeler** (`ACTION_DIAL`)
    - **Localiser** (`ACTION_VIEW` GPS `geo:`)
    - **Demander un devis** (`ACTION_SENDTO` Email & SMS, clés `putExtra` préfixées `YFOA_` et signature complète `Yassine Frikha et Omar Ayachi`).
