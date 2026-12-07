package com.supmti.securepro

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.hamcrest.CoreMatchers.containsString
import org.hamcrest.CoreMatchers.not
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// Tests instrumentés exécutés sur le téléphone pour valider BDD, rôles, permissions et cloisonnement des données
@RunWith(AndroidJUnit4::class)
class SecureProInstrumentedTest {

    private lateinit var context: Context

    @Before
    fun preparerEtatPropre() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        context.getSharedPreferences("SecureProPrefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.deleteDatabase("securepro.db")
    }

    @Test
    fun testBaseDeDonneesCloisonneeEtPermissions() {
        val db = DatabaseHelper(context)

        // Vérification des 3 comptes préremplis
        assertEquals(Permissions.ROLE_ADMIN, db.verifierConnexion("admin@securepro.ci", "admin123")?.role)
        assertEquals(Permissions.ROLE_AGENCE, db.verifierConnexion("agence@securepro.ci", "agence123")?.role)
        assertEquals(Permissions.ROLE_AGENT, db.verifierConnexion("agent@securepro.ci", "agent123")?.role)
        assertNull(db.verifierConnexion("admin@securepro.ci", "mauvais"))

        // Cloisonnement des agents : Admin voit 5, Agence ne voit que les 3 disponibles
        assertEquals(5, db.getTousLesAgents().size)
        val disponibles = db.getAgentsDisponibles()
        assertEquals(3, disponibles.size)
        assertTrue(disponibles.all { it.statut == "Disponible" })

        // Cloisonnement des offres : Admin voit 2, agence@securepro.ci voit 1, autre agence voit 0, Agent voit 1 publiée
        assertEquals(2, db.getToutesLesOffres().size)
        assertEquals(1, db.getOffresParCreateur("agence@securepro.ci").size)
        assertEquals(0, db.getOffresParCreateur("autre@securepro.ci").size)
        assertEquals(1, db.getOffresPubliees().size)

        // Vérification des règles de Permissions
        val jean = db.getAgentParEmail("agent@securepro.ci")!!
        val marie = db.rechercherAgents("AGT-002").first()
        val offreAbc = db.getOffresParCreateur("agence@securepro.ci").first()
        val offreAdmin = db.getOffresParCreateur("admin@securepro.ci").first()

        assertTrue(Permissions.peutGererRoles(Permissions.ROLE_ADMIN))
        assertFalse(Permissions.peutGererRoles(Permissions.ROLE_AGENCE))
        assertFalse(Permissions.peutGererRoles(Permissions.ROLE_AGENT))

        assertTrue(Permissions.peutVoirFicheAgent(Permissions.ROLE_AGENCE, "agence@securepro.ci", jean))
        assertFalse(Permissions.peutVoirFicheAgent(Permissions.ROLE_AGENCE, "agence@securepro.ci", marie))
        assertTrue(Permissions.peutVoirFicheAgent(Permissions.ROLE_AGENT, "agent@securepro.ci", jean))
        assertFalse(Permissions.peutVoirFicheAgent(Permissions.ROLE_AGENT, "agent@securepro.ci", marie))

        assertTrue(Permissions.peutSupprimerOffre(Permissions.ROLE_AGENCE, "agence@securepro.ci", offreAbc))
        assertFalse(Permissions.peutSupprimerOffre(Permissions.ROLE_AGENCE, "agence@securepro.ci", offreAdmin))
        assertFalse(Permissions.peutSupprimerOffre(Permissions.ROLE_AGENT, "agent@securepro.ci", offreAbc))

        // Changement de rôle par l'Administrateur
        assertTrue(db.emailExiste("admin@securepro.ci"))
        val nouveauId = db.ajouterUtilisateur(
            Utilisateur(nom = "Test User", email = "testrole@securepro.ci", motDePasse = "pass123", role = Permissions.ROLE_AGENT)
        )
        assertTrue(nouveauId > 0)
        assertEquals(1, db.modifierRoleUtilisateur(nouveauId, Permissions.ROLE_AGENCE))
        assertEquals(Permissions.ROLE_AGENCE, db.verifierConnexion("testrole@securepro.ci", "pass123")?.role)
        assertEquals(1, db.supprimerUtilisateur(nouveauId))
    }

    @Test
    fun testCandidatureUniqueEtDecisionAgenceProprietaire() {
        val db = DatabaseHelper(context)
        val offre = db.getOffresPubliees().first()

        val candidatureId = db.postuler(offre.id, "agent@securepro.ci")
        assertTrue(candidatureId > 0)
        assertEquals(-1L, db.postuler(offre.id, "agent@securepro.ci"))
        assertEquals(-1L, db.postuler(offre.id, "inconnu@securepro.ci"))

        val candidature = db.getCandidatureParId(candidatureId)!!
        assertEquals(StatutCandidature.EN_ATTENTE, candidature.statut)
        assertEquals(1, db.getCandidaturesParAgent("agent@securepro.ci").size)
        assertEquals(1, db.getCandidaturesParAgence("agence@securepro.ci").size)
        assertEquals(0, db.getCandidaturesParAgence("autre@securepro.ci").size)

        assertEquals(
            0,
            db.mettreAJourStatutCandidature(candidatureId, "autre@securepro.ci", StatutCandidature.ACCEPTEE)
        )
        assertEquals(
            1,
            db.mettreAJourStatutCandidature(candidatureId, "agence@securepro.ci", StatutCandidature.ACCEPTEE)
        )
        assertEquals(
            StatutCandidature.ACCEPTEE,
            db.getCandidatureParId(candidatureId)?.statut
        )
        assertEquals(
            0,
            db.mettreAJourStatutCandidature(candidatureId, "agence@securepro.ci", StatutCandidature.REFUSEE)
        )
    }

    @Test
    fun testMigrationCandidaturesPreserveDonneesExistantes() {
        val legacyDb = context.openOrCreateDatabase("securepro.db", Context.MODE_PRIVATE, null)
        legacyDb.execSQL("CREATE TABLE utilisateurs (id INTEGER PRIMARY KEY, nom TEXT)")
        legacyDb.execSQL("CREATE TABLE agents (id INTEGER PRIMARY KEY, nom TEXT)")
        legacyDb.execSQL("CREATE TABLE offres (id INTEGER PRIMARY KEY, intitule TEXT)")
        legacyDb.execSQL("INSERT INTO utilisateurs VALUES (1, 'Compte existant')")
        legacyDb.execSQL("INSERT INTO agents VALUES (1, 'Agent existant')")
        legacyDb.execSQL("INSERT INTO offres VALUES (1, 'Offre existante')")
        legacyDb.version = 3
        legacyDb.close()

        val migratedDb = DatabaseHelper(context).writableDatabase
        assertEquals(4, migratedDb.version)
        for (table in listOf("utilisateurs", "agents", "offres")) {
            val cursor = migratedDb.rawQuery("SELECT COUNT(*) FROM $table", null)
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
            cursor.close()
        }
        val tableCursor = migratedDb.rawQuery(
            "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = 'candidatures'",
            null
        )
        assertTrue(tableCursor.moveToFirst())
        assertEquals(1, tableCursor.getInt(0))
        tableCursor.close()
        migratedDb.close()
    }

    @Test
    fun testAgentPostuleSuitPuisAgenceAccepte() {
        context.getSharedPreferences("SecureProPrefs", Context.MODE_PRIVATE)
            .edit()
            .putString("nom_admin", "Jean Dupont")
            .putString("role_utilisateur", Permissions.ROLE_AGENT)
            .putString("email_utilisateur", "agent@securepro.ci")
            .commit()

        val db = DatabaseHelper(context)
        val offre = db.getOffresPubliees().first()
        ActivityScenario.launch<OffreDetailActivity>(
            Intent(context, OffreDetailActivity::class.java).putExtra("OFFRE_ID", offre.id)
        ).use {
            onView(withId(R.id.btnPostuler)).perform(click())
            onView(withId(android.R.id.button1)).perform(click())
        }

        val candidature = db.getCandidaturePourOffre(offre.id, "agent@securepro.ci")!!
        assertEquals(StatutCandidature.EN_ATTENTE, candidature.statut)
        ActivityScenario.launch(CandidaturesActivity::class.java).use {
            onView(withText(offre.intitule)).check(matches(isDisplayed()))
            onView(withText(R.string.statut_candidature_attente)).check(matches(isDisplayed()))
        }

        context.getSharedPreferences("SecureProPrefs", Context.MODE_PRIVATE)
            .edit()
            .putString("nom_admin", "ABC SARL")
            .putString("role_utilisateur", Permissions.ROLE_AGENCE)
            .putString("email_utilisateur", "agence@securepro.ci")
            .commit()
        ActivityScenario.launch<CandidatureDetailActivity>(
            Intent(context, CandidatureDetailActivity::class.java)
                .putExtra("CANDIDATURE_ID", candidature.id)
        ).use {
            onView(withId(R.id.btnAccepterCandidature)).perform(click())
            onView(withId(android.R.id.button1)).perform(click())
        }
        assertEquals(StatutCandidature.ACCEPTEE, db.getCandidatureParId(candidature.id)?.statut)
    }

    @Test
    fun testInscriptionEtIsolationNouvelleAgence() {
        DatabaseHelper(context).readableDatabase.close()

        ActivityScenario.launch(SplashActivity::class.java).use {
            onView(withId(R.id.btnCommencer)).perform(click())

            // Inscription d'une nouvelle agence (rôle Agence uniquement, pas d'Admin)
            onView(withId(R.id.btnAllerInscription)).perform(click())
            onView(withId(R.id.etNomInscription)).perform(replaceText("Awa Sécurité"), closeSoftKeyboard())
            onView(withId(R.id.etEmailInscription)).perform(replaceText("awa@securepro.ci"), closeSoftKeyboard())
            onView(withId(R.id.etMotDePasseInscription)).perform(replaceText("awa123"), closeSoftKeyboard())
            onView(withId(R.id.rbRoleAgence)).perform(click())
            onView(withId(R.id.btnCreerCompte)).perform(click())

            // Connexion avec la nouvelle agence : ses stats d'offres sont à 0 (elle ne voit pas ABC SARL)
            onView(withId(R.id.etEmail)).perform(replaceText("awa@securepro.ci"), closeSoftKeyboard())
            onView(withId(R.id.etMotDePasse)).perform(replaceText("awa123"), closeSoftKeyboard())
            onView(withId(R.id.btnSeConnecter)).perform(click())

            onView(withId(R.id.tvBonjour)).check(matches(withText("Bonjour, Awa Sécurité")))
            onView(withId(R.id.tvSousTitreDashboard)).check(matches(withText(R.string.espace_agence)))
            onView(withId(R.id.tvTotalAgents)).check(matches(withText("3")))
            onView(withId(R.id.tvAgentsDisponibles)).check(matches(withText("0")))
            onView(withId(R.id.cardGestionRoles)).check(matches(not(isDisplayed())))

            // La nouvelle agence ne voit aucune offre d'une autre entreprise
            onView(withId(R.id.cardOffresRecrutement)).perform(click())
            onView(withId(R.id.tvAucuneOffre)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun testPermissionsAgenceEtAgent() {
        // Test Agence ABC SARL : voit uniquement les 3 agents disponibles et sa propre offre
        context.getSharedPreferences("SecureProPrefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("rester_connecte", true)
            .putString("nom_admin", "ABC SARL")
            .putString("role_utilisateur", Permissions.ROLE_AGENCE)
            .putString("email_utilisateur", "agence@securepro.ci")
            .commit()

        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.tvAgentsDisponibles)).check(matches(withText("1")))
            onView(withId(R.id.cardGererAgents)).perform(click())
            onView(withId(R.id.fabAjouterAgent)).check(matches(not(isDisplayed())))
            onView(withText("Jean Dupont")).check(matches(isDisplayed()))
            onView(withText("Marie Traoré")).check(doesNotExist())
            onView(withText("Aminata Diallo")).check(doesNotExist())
        }

        ActivityScenario.launch(OffresActivity::class.java).use {
            onView(withText("Agent de Surveillance & Ronde")).check(matches(isDisplayed()))
            onView(withText("Agent Maître-Chien de Nuit")).check(doesNotExist())
        }

        // Test Agent Jean Dupont : voit ses stats perso, son profil, les offres publiées, et est bloqué sur AgentsActivity
        context.getSharedPreferences("SecureProPrefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("rester_connecte", true)
            .putString("nom_admin", "Jean Dupont")
            .putString("role_utilisateur", Permissions.ROLE_AGENT)
            .putString("email_utilisateur", "agent@securepro.ci")
            .commit()

        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.tvSousTitreDashboard)).check(matches(withText(R.string.espace_agent)))
            onView(withId(R.id.tvTotalAgents)).check(matches(withText("AGT-001")))
            onView(withId(R.id.tvAgentsDisponibles)).check(matches(withText("Disponible")))
            onView(withId(R.id.cardGererAgents)).perform(click())
            onView(withId(R.id.tvDetailMatricule)).check(matches(withText("AGT-001")))
            onView(withId(R.id.btnModifierProfil)).check(matches(isDisplayed()))
            onView(withId(R.id.btnAppeler)).check(matches(not(isDisplayed())))
            onView(withId(R.id.btnSupprimerAgent)).check(matches(not(isDisplayed())))
        }

        ActivityScenario.launch(OffresActivity::class.java).use {
            onView(withId(R.id.fabAjouterOffre)).check(matches(not(isDisplayed())))
            onView(withText("Agent de Surveillance & Ronde")).check(matches(isDisplayed()))
            onView(withText("Agent Maître-Chien de Nuit")).check(doesNotExist())
        }
    }

    @Test
    fun testParcoursAdminEtGestionRoles() {
        context.getSharedPreferences("SecureProPrefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("rester_connecte", true)
            .putString("nom_admin", "Admin")
            .putString("role_utilisateur", Permissions.ROLE_ADMIN)
            .putString("email_utilisateur", "admin@securepro.ci")
            .commit()

        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.tvTotalAgents)).check(matches(withText("5")))
            onView(withId(R.id.cardGestionRoles)).check(matches(isDisplayed()))
            onView(withId(R.id.cardGestionRoles)).perform(click())
            onView(withText("ABC SARL")).check(matches(isDisplayed()))
            onView(withText("Jean Dupont")).check(matches(isDisplayed()))
        }

        ActivityScenario.launch(OffresActivity::class.java).use {
            onView(withId(R.id.fabAjouterOffre)).perform(click())
            onView(withId(R.id.etIntituleOffre)).perform(scrollTo(), replaceText("Agent Événementiel"), closeSoftKeyboard())
            onView(withId(R.id.btnPlusPostes)).perform(scrollTo(), click())
            onView(withId(R.id.etEntreprise)).perform(scrollTo(), replaceText("SecurCI"), closeSoftKeyboard())
            onView(withId(R.id.etLieu)).perform(scrollTo(), replaceText("Abidjan"), closeSoftKeyboard())
            onView(withId(R.id.etSalaireMin)).perform(scrollTo(), replaceText("100000"), closeSoftKeyboard())
            onView(withId(R.id.etSalaireMax)).perform(scrollTo(), replaceText("140000"), closeSoftKeyboard())
            onView(withId(R.id.btnChoisirDate)).perform(scrollTo(), click())
            onView(withId(android.R.id.button1)).perform(click())
            onView(withId(R.id.btnChoisirDate)).check(matches(withText(containsString("-"))))
            onView(withId(R.id.cbExigenceCqp)).perform(scrollTo(), click())
            onView(withId(R.id.btnPublierOffre)).perform(scrollTo(), click())
            onView(withText("Agent Événementiel")).check(matches(isDisplayed()))
        }

        // Vérifier blocage direct d'un Agent essayant d'ouvrir AgentDetailActivity d'un autre agent
        context.getSharedPreferences("SecureProPrefs", Context.MODE_PRIVATE)
            .edit()
            .putString("role_utilisateur", Permissions.ROLE_AGENT)
            .putString("email_utilisateur", "agent@securepro.ci")
            .commit()

        val intentInterdit = Intent(context, AgentDetailActivity::class.java).apply {
            putExtra("ID", 2L)
        }
        ActivityScenario.launch<AgentDetailActivity>(intentInterdit).use { scenario ->
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            assertEquals(androidx.lifecycle.Lifecycle.State.DESTROYED, scenario.state)
        }
    }
}
