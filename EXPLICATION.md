# Explication du projet SecurePro

**SecurePro** est une application Android développée en Kotlin (avec XML et SQLite) permettant de gérer des agents de sécurité et des offres de recrutement avec une **gestion stricte des rôles et permissions** : **Administrateur**, **Agence** et **Agent**.

---

## 1. Schéma général de fonctionnement

```text
┌───────────────────┐      findViewById / clics      ┌────────────────────┐
│  Écran (XML)      │ ─────────────────────────────▶ │  Activity (Kotlin) │
│  res/layout/*.xml │ ◀───────────────────────────── │  + Permissions     │
└───────────────────┘      mise à jour des vues      └─────────┬──────────┘
                                                               │
                                              Requêtes filtrées│ (par rôle et
                                              (aucun SQL ici)  │  e-mail compte)
                                                               ▼
┌───────────────────┐       SQL avec "?" et          ┌────────────────────┐
│  Base SQLite      │ ◀───────────────────────────── │   DatabaseHelper   │
│  securepro.db     │         ContentValues          │ (SQLiteOpenHelper) │
└───────────────────┘                                └────────────────────┘
```

### Cloisonnement des données par rôle
- **Administrateur** (`admin@securepro.ci` / `admin123`) : voit toutes les statistiques globales, tous les agents (`Disponible`, `Affecté`, `Indisponible`), toutes les offres de toutes les entreprises, et accède à l'écran **Gestion des rôles et accès** (`UtilisateursActivity`).
- **Agence** (`agence@securepro.ci` / `agence123`) : voit uniquement ses propres statistiques (`Mes offres`, `Mes publiées`, `Mes brouillons`), uniquement les agents **Disponibles** (sans pouvoir les modifier/supprimer), et uniquement **les offres créées par son propre compte** (`cree_par_email`).
- **Agent** (`agent@securepro.ci` / `agent123`) : voit uniquement ses propres informations (`Mon matricule`, `Mon statut`, `Mon expérience`), son propre profil (`Mon profil`) et uniquement les offres **Publiées** en lecture seule. L'accès à la liste complète des agents ou à la publication d'offres lui est refusé.

---

## 2. Rôle des fichiers Kotlin (`app/src/main/java/com/supmti/securepro/`)

### Modèles de données et permissions
- **`Utilisateur.kt`** : Classe de données (`data class`) représentant un compte utilisateur avec son identifiant, nom, e-mail, mot de passe et rôle (`Administrateur`, `Agence`, `Agent`).
- **`Agent.kt`** : Classe de données représentant un agent de sécurité (matricule, nom, prénom, téléphone, e-mail, ville, spécialité, années d'expérience et statut).
- **`StatutOffre.kt`** : Énumération (`enum class`) listant les 3 états possibles d'une offre : `BROUILLON`, `PUBLIEE` et `CLOTUREE`.
- **`Offre.kt`** : Classe de données représentant une offre de recrutement, incluant `creeParEmail` pour isoler les offres de chaque agence.
- **`Permissions.kt`** : Objet centralisant toutes les règles de droits d'accès selon le rôle (`peutGererRoles`, `peutVoirListeAgents`, `peutModifierAgent`, `peutSupprimerOffre`, `peutVoirFicheAgent`, etc.).

### Base de données
- **`DatabaseHelper.kt`** : Classe héritant de `SQLiteOpenHelper` qui centralise tout le SQL : création des 3 tables, données de démo, authentification, gestion des rôles, compteurs `COUNT` filtrés par compte, recherche `LIKE` (tous agents ou disponibles uniquement) et offres filtrées par créateur ou statut.

### Écrans (Activities) et Adaptateurs
- **`SplashActivity.kt`** : Écran de démarrage (lanceur) qui vérifie dans `SharedPreferences` si « Rester connecté » est activé pour ouvrir directement le tableau de bord ou la connexion.
- **`LoginActivity.kt`** : Gère le formulaire de connexion, vérifie les identifiants via `DatabaseHelper.verifierConnexion`, sauvegarde la session (nom, rôle, e-mail) dans `SharedPreferences` et permet d'ouvrir l'inscription.
- **`InscriptionActivity.kt`** : Permet de créer un compte **Agent** ou **Agence** dans SQLite après avoir vérifié que l'e-mail n'est pas déjà utilisé (seul un Administrateur peut promouvoir un compte en Administrateur).
- **`MainActivity.kt`** : Tableau de bord qui adapte les 4 cartes statistiques et les actions rapides selon les permissions du rôle connecté, et donne accès à `UtilisateursActivity` pour l'Administrateur uniquement.
- **`UtilisateursActivity.kt`** : Écran protégé réservé à l'Administrateur permettant de consulter tous les comptes, modifier leur rôle via `AlertDialog` ou supprimer un compte.
- **`UtilisateurAdapter.kt`** : Adaptateur du `RecyclerView` des comptes utilisateurs affichant le badge coloré du rôle et masquant la suppression sur le compte de l'admin connecté.
- **`AgentAdapter.kt`** : Adaptateur du `RecyclerView` des agents qui affiche les initiales dans un cercle, le matricule, la spécialité, la ville et le badge coloré de statut.
- **`AgentsActivity.kt`** : Affiche les agents autorisés (tous pour l'Admin, uniquement les disponibles pour l'Agence), filtre en temps réel avec `LIKE` et bloque l'accès aux comptes Agent.
- **`AgentDetailActivity.kt`** : Contrôle via `Permissions` que l'utilisateur a le droit de voir cette fiche, puis adapte les boutons visibles (`Appeler`, `Message`, `Modifier le profil`, `Supprimer`).
- **`AjoutAgentActivity.kt`** : Écran unique pour ajouter ou modifier un agent (bloqué pour les Agences ; un Agent ne peut modifier que sa propre fiche avec son e-mail verrouillé).
- **`OffreAdapter.kt`** : Adaptateur du `RecyclerView` des offres affichant contrat, régime, salaire, date, postes et masquant la suppression pour le rôle Agent.
- **`OffresActivity.kt`** : Affiche toutes les offres (Admin), uniquement ses propres offres (Agence) ou uniquement les offres publiées (Agent), et vérifie la permission avant toute suppression.
- **`PublierOffreActivity.kt`** : Formulaire protégé (Admin et Agence uniquement) avec sélecteur de postes, `Spinner`, boutons radio, `DatePickerDialog` et cases à cocher qui associe automatiquement l'offre au compte créateur (`creeParEmail`).

---

## 3. Rôle des fichiers de ressources (`app/src/main/res/`)

### Layouts (`res/layout/`)
- **`activity_splash.xml`** : Interface bleu marine du démarrage avec le logo bouclier, le titre et le bouton « Commencer ».
- **`activity_login.xml`** : Interface de connexion avec en-tête dégradé, logo bouclier, carte blanche de connexion et bouton vers l'inscription.
- **`activity_inscription.xml`** : Formulaire d'inscription avec choix du rôle (`Agent` ou `Agence`).
- **`activity_main.xml`** : Tableau de bord avec `MaterialToolbar`, carte de bienvenue avec badge de rôle, grille de 4 statistiques dynamiques et cartes d'action.
- **`activity_utilisateurs.xml` & `item_utilisateur.xml`** : Écran et ligne d'utilisateur pour la gestion des rôles par l'Administrateur.
- **`activity_agents.xml` & `item_agent.xml`** : Liste des agents avec barre de recherche, `RecyclerView`, bouton `+` et carte d'agent.
- **`activity_agent_detail.xml`** : Profil complet d'un agent avec icônes et boutons d'action.
- **`activity_ajout_agent.xml`** : Formulaire d'ajout ou de modification d'un agent.
- **`activity_offres.xml` & `item_offre.xml`** : Liste des offres avec cartes détaillées et bouton flottant `+`.
- **`activity_publier_offre.xml`** : Formulaire défilant (`ScrollView`) pour publier ou sauvegarder en brouillon une offre.

### Valeurs, menus, icônes et Manifest
- **`res/values/colors.xml`** : Palette complète de l'application (`#0F3A6E`, `#F4F6FB`, `#1B9E6B`, `#F59E0B`, `#DC2626`).
- **`res/values/strings.xml`** : Tous les textes en français et la liste fixe des spécialités (`specialites_array`).
- **`res/values/themes.xml` & `res/values-night/themes.xml`** : Thème clair Material3 avec barre de statut bleu marine.
- **`res/menu/menu_main.xml`** : Option « Déconnexion » de la barre d'outils.
- **`res/drawable/*.xml`** : Formes arrondies, logo bouclier (`ic_logo_bouclier`, `ic_launcher_foreground`/`ic_launcher_background`) et icônes vectorielles.
- **`AndroidManifest.xml`** : Déclare toutes les activités (dont `UtilisateursActivity` et `InscriptionActivity`) et `SplashActivity` comme lanceur.

---

## 4. Points clés pour la soutenance orale

1. **Permissions et cloisonnement des données (`Permissions.kt`)** : Chaque rôle ne voit ni les mêmes statistiques ni les mêmes données (une agence ne voit que les agents disponibles et ses propres offres via `cree_par_email` ; un agent ne voit que son profil et les offres publiées ; les écrans vérifient les permissions à l'ouverture).
2. **Navigation (`Intent`)** : Intents explicites (`putExtra("ID", id)`) entre écrans et Intents implicites (`ACTION_DIAL`, `ACTION_SENDTO`) pour appeler et envoyer un SMS sans permission système.
3. **SQLite sécurisé (`DatabaseHelper.kt`)** : Tout le SQL est centralisé avec des paramètres `?` (`arrayOf(...)`) et `ContentValues`.
4. **Actualisation automatique** : `onResume()` recharge les listes et les statistiques à chaque retour sur un écran.
