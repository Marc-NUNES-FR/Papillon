# 🏝️ Island API Test

Suite d'Islands de test pour **[Andronomic Island](https://github.com/Marc-NUNES-FR/Andonamic-island)**
(PR #1) : une app Android (Kotlin + XML) qui exerce l'API `SHOW_ISLAND`
à travers 8 scénarios réalistes, pilotables depuis un panneau de contrôle.

## 🚀 Prérequis

1. Installer l'APK **Andronomic Island** et activer l'overlay + le module
   **Notifications**.
2. Installer l'APK de cette app de test.
3. Lancer un scénario depuis le panneau : la pilule affiche les mises à jour
   en direct, avec l'icône de l'app de test (tap = ouverture de l'app).

## 🧪 Scénarios et fonctionnalités API exercées

| Scénario | Ce que ça teste côté API | Rythme |
| --- | --- | --- |
| 🧭 Navigation | Mises à jour périodiques, contenu condensé (manœuvre + distance + ETA), fin propre (`🏁 Arrivée`) | 2 s |
| 📦 Livraison | Transitions d'états (`Acceptée → En préparation → En approche → Livrée`), étape finale distincte | 5 s |
| ⚽ Score live | Événement marquant déclenché manuellement (`But !`), contenu qui bascule, fin à la 90e | 2 s |
| ⬇️ Téléchargement | Mises à jour rapides (0 → 100 %), Pause / Reprendre, état final | 0,5 s |
| 🎙 Enregistrement | Chronomètre 1 s, Pause / Reprendre, arrêt propre avec résumé | 1 s |
| 🌧 Alerte météo | Disparition **automatique** via `duration_ms` (8 s), sans nettoyage | unique |
| ⏱ Minuteur | Décompte temps réel, action `+1 min`, état final `✅ Terminé` | 1 s |
| 🔀 Multi-sessions | 3 scénarios simultanés aux rythmes différents, émissions rapprochées, `Tout arrêter` | 4 s |

Chaque scénario dispose de boutons **Lancer / Arrêter** (+ **Pause /
Reprendre** et actions spécifiques quand c'est pertinent), et un bouton
global **Tout arrêter** nettoie toutes les Islands.

## ⚠️ Limitations API rencontrées

L'API réelle d'Andronomic Island (broadcast `SHOW_ISLAND`) expose
`title`, `text`, `pkg`, `duration_ms` — c'est tout. Ces limites sont
assumées dans les scénarios :

- **Pas d'état Expanded** : l'API ne permet ni vue étendue ni boutons dans
  la pilule. Les « contrôles essentiels » (pause, annuler, but…) vivent
  dans le panneau de contrôle de l'app de test, pas dans l'Island.
- **Pas d'état Minimal ni de multi-sessions** côté API : chaque broadcast
  crée son propre affichage transitoire. Le scénario multi-sessions sert
  justement à observer comment l'overlay encaisse des émissions rapprochées.
- **Pas de mise à jour en place** : un scénario « vivant » est émulé en
  ré-émettant un broadcast à chaque tick (durée d'affichage légèrement
  supérieure à l'intervalle).
- **Pas d'anneau/barre de progression** : la progression passe par du texte
  condensé (`42 % · 2,1 Mo/s`).
- **Durée bornée 1–60 s** : pour les affichages persistants, l'app ré-émet
  périodiquement (voir scénario météo pour une disparition purement
  temporelle).

Si ces cas deviennent supportés côté Andronomic Island (état expanded,
sessions persistantes, progression), les scénarios sont conçus pour être
étendus sans changer leur structure.

## 📚 Références

- Guide d'intégration de l'API :
  [Andonamic-island · docs/INTEGRATION.md](https://github.com/Marc-NUNES-FR/Andonamic-island/blob/vibe/andronomic-island-cc6b7a/docs/INTEGRATION.md)
- Principes de design suivis (états compact/expanded/minimal, transitions,
  fin propre d'activité) : *WWDC23 — Design dynamic Live Activities*
  (Apple Developer) et *I'm Obsessed with Dynamic Island* (Brandon Butch).

## 🔨 Build

```bash
cd island-test-app && ./gradlew assembleDebug   # Gradle 8.5, wrapper inclus
```

Un job CI dédié (`island-test-apk` dans `.github/workflows/build-apk-pr.yml`)
publie l'APK debug en artefact à chaque PR.
