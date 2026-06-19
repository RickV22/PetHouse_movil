package com.pethouse.app.ui.main

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.pethouse.app.R
import com.pethouse.app.databinding.ActivityMainBinding
import com.pethouse.app.ui.auth.LoginActivity
import com.pethouse.app.ui.main.MyPetsFragment
import com.pethouse.app.ui.vetia.VetIAFragment
import com.pethouse.app.utils.SessionManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionManager

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        // Mostrar nombre del usuario en toolbar
        binding.tvUserName.text = "Hola, ${session.getUserName()} 👋"

        // Cargar fragment inicial
        loadFragment(VetIAFragment())

        // Navegación inferior
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_vet    -> { loadFragment(VetIAFragment()); true }
                R.id.nav_carnet -> { loadFragment(MyPetsFragment()); true }
                else -> false
            }
        }

        // Botón cerrar sesión
        binding.btnLogout.setOnClickListener {
            session.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
