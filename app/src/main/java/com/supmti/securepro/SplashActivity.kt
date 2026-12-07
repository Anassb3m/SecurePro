package com.supmti.securepro

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

// Écran de démarrage (lanceur de l'application)
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si "Rester connecté" a été enregistré, ouvrir directement le tableau de bord
        val prefs = getSharedPreferences("SecureProPrefs", MODE_PRIVATE)
        val resterConnecte = prefs.getBoolean("rester_connecte", false)
        if (resterConnecte) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_splash)

        // Adaptation aux barres système
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        // Bouton Commencer : redirige vers l'écran de connexion
        val btnCommencer = findViewById<MaterialButton>(R.id.btnCommencer)
        btnCommencer.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
