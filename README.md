# SOS Intervention

Application Android native (Java / AndroidX) servant d'annuaire d'experts en urgences domestiques en Tunisie.

## Membres du projet
- **EL AYACHI Omar** (branche : `dev-omar`)
- *(Membre 2 — à compléter)*
- *(Membre 3 — à compléter)*

## Structure prévue du projet (Parties 1 à 5)
1. **Partie 1 — Fondations & Modèle de données** : configuration du projet, modèle `Expert`, clés `ExtraKeys`, ressources drawables/couleurs/chaînes, jeu de données `ExpertData` (14 experts) et vérification dans `MainActivity`.
2. **Partie 2 — Liste personnalisée & Adaptateur** : layout `item_expert.xml`, `ExpertAdapter extends ArrayAdapter<Expert>`, affichage des pastilles et mise en forme conditionnelle (indisponible et tarif > 50 DT/h).
3. **Partie 3 — Filtrage dynamique** : `CheckBox` « Afficher uniquement les disponibles » et rafraîchissement sans réinstanciation de l'adaptateur à partir de `listeComplete`.
4. **Partie 4 — Écran de détail & Intents implicites** : `DetailActivity`, affichage « Intervenant n°X sur Y », actions Appeler (`ACTION_DIAL`), Localiser (`ACTION_VIEW` geo) et Demander un devis (`ACTION_SENDTO`).
5. **Partie 5 — Finitions, tests & documentation** : gestion des cas d'erreur (`Toast`), tests manuels complets et validation finale.
