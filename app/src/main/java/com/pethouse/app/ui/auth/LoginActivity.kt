package com.pethouse.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.pethouse.app.data.models.LoginRequest
import com.pethouse.app.data.models.RegisterRequest
import com.pethouse.app.data.network.RetrofitClient
import com.pethouse.app.databinding.ActivityLoginBinding
import com.pethouse.app.ui.main.MainActivity
import com.pethouse.app.utils.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager
    private var isRegister = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        // Si ya está logueado ir directo al home
        if (session.isLoggedIn()) {
            goToMain()
            return
        }

        setupUI()
    }

    private fun setupUI() {
        binding.btnSubmit.setOnClickListener { handleSubmit() }

        binding.tvToggle.setOnClickListener {
            isRegister = !isRegister
            updateUI()
        }
    }

    private fun updateUI() {
        if (isRegister) {
            binding.layoutName.visibility     = View.VISIBLE
            binding.layoutLastName.visibility = View.VISIBLE
            binding.btnSubmit.text            = "Registrarse"
            binding.tvToggle.text             = "¿Ya tienes cuenta? Inicia sesión"
            binding.tvTitle.text              = "Crear cuenta"
        } else {
            binding.layoutName.visibility     = View.GONE
            binding.layoutLastName.visibility = View.GONE
            binding.btnSubmit.text            = "Iniciar Sesión"
            binding.tvToggle.text             = "¿No tienes cuenta? Regístrate"
            binding.tvTitle.text              = "Bienvenido"
        }
    }

    private fun handleSubmit() {
        val email    = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        setLoading(true)

        lifecycleScope.launch {
            try {
                if (isRegister) {
                    val name     = binding.etName.text.toString().trim()
                    val lastName = binding.etLastName.text.toString().trim()

                    if (name.isEmpty() || lastName.isEmpty()) {
                        Toast.makeText(this@LoginActivity, "Completa tu nombre", Toast.LENGTH_SHORT).show()
                        setLoading(false)
                        return@launch
                    }

                    val res = RetrofitClient.instance.register(
                        RegisterRequest(name = name, lastName = lastName, email = email, password = password)
                    )

                    if (res.isSuccessful) {
                        Toast.makeText(this@LoginActivity, "Cuenta creada. Inicia sesión.", Toast.LENGTH_SHORT).show()
                        isRegister = false
                        updateUI()
                    } else {
                        Toast.makeText(this@LoginActivity, "Error al registrar", Toast.LENGTH_SHORT).show()
                    }

                } else {
                    val res = RetrofitClient.instance.login(LoginRequest(email, password))

                    if (res.isSuccessful && res.body() != null) {
                        val loginResponse = res.body()!!
                        session.saveSession(loginResponse.user, loginResponse.accessToken)
                        goToMain()
                    } else {
                        Toast.makeText(this@LoginActivity, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnSubmit.isEnabled  = !loading
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}