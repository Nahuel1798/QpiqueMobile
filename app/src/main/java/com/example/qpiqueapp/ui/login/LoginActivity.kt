package com.example.qpiqueapp.ui.login

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.qpiqueapp.MainActivity
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.ActivityLoginBinding
import com.example.qpiqueapp.request.ApiClient
import com.example.qpiqueapp.ui.common.FormValidator

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var vm: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.configurarBaseUrl(this)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        vm = ViewModelProvider(this)[LoginViewModel::class.java]

        actualizarTextoServidor()
        observarViewModel()
        configurarUI()
    }

    private fun observarViewModel() {
        vm.mensaje.observe(this) { msg ->
            if (!msg.isNullOrEmpty()) {
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
            }
        }

        vm.navegarMain.observe(this) { ir ->
            if (ir == true) {
                val intent = Intent(this@LoginActivity, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }

        vm.loading.observe(this) { cargando ->
            val activo = cargando == true
            binding.loginButton.isEnabled = !activo
            binding.registerButton.isEnabled = !activo
            binding.email.isEnabled = !activo
            binding.password.isEnabled = !activo
            binding.loading.visibility = if (activo) View.VISIBLE else View.GONE
        }
    }

    private fun configurarUI() {
        binding.loginButton.setOnClickListener { intentarLogin() }

        binding.password.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                intentarLogin()
                true
            } else {
                false
            }
        }

        binding.registerButton.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        binding.forgotPassword.setOnClickListener { mostrarDialogoRecuperacion() }

        binding.serverUrl.setOnClickListener { mostrarDialogoServidor() }
    }

    private fun intentarLogin() {
        val validador = FormValidator()
        val email = binding.email.text?.toString()?.trim().orEmpty()
        val clave = binding.password.text?.toString().orEmpty()

        val valido = validador
            .requerido(binding.emailLayout, binding.email, email, getString(R.string.email))
            .email(binding.emailLayout, binding.email, email)
            .requerido(
                binding.passwordLayout,
                binding.password,
                clave,
                getString(R.string.contrase_a)
            )
            .validar()

        if (valido) {
            ocultarTeclado()
            vm.loguear(email, clave)
        }
    }

    private fun ocultarTeclado() {
        val imm = getSystemService(InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    private fun mostrarDialogoRecuperacion() {
        AlertDialog.Builder(this)
            .setTitle(R.string.login_recuperar_titulo)
            .setMessage(R.string.login_recuperar_mensaje)
            .setPositiveButton(R.string.login_entendido, null)
            .show()
    }

    private fun actualizarTextoServidor() {
        binding.serverUrl.text = getString(R.string.servidor_actual, ApiClient.baseUrl)
    }

    private fun mostrarDialogoServidor() {
        val campo = EditText(this).apply {
            inputType = InputType.TYPE_TEXT_VARIATION_URI
            setText(ApiClient.baseUrl)
            setSelection(text.length)
            hint = ApiClient.DEFAULT_BASE_URL
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.servidor_titulo)
            .setMessage(
                getString(
                    R.string.servidor_ayuda,
                    ApiClient.DEFAULT_BASE_URL,
                    ApiClient.EMULATOR_BASE_URL
                )
            )
            .setView(campo)
            .setPositiveButton(R.string.servidor_guardar) { _, _ ->
                val url = campo.text.toString()
                if (url.isBlank()) {
                    Toast.makeText(this, R.string.servidor_url_requerida, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                ApiClient.guardarBaseUrl(this, url)
                actualizarTextoServidor()
                Toast.makeText(this, R.string.servidor_actualizado, Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton(R.string.servidor_emulador) { _, _ ->
                ApiClient.guardarBaseUrl(this, ApiClient.EMULATOR_BASE_URL)
                actualizarTextoServidor()
                Toast.makeText(this, R.string.servidor_config_emulador, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.servidor_pc) { _, _ ->
                ApiClient.guardarBaseUrl(this, ApiClient.DEFAULT_BASE_URL)
                actualizarTextoServidor()
                Toast.makeText(this, R.string.servidor_config_pc, Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}
