package com.example.qpiqueapp.ui.login

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.ActivityRegistroBinding
import com.example.qpiqueapp.ui.common.FormValidator

class RegistroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistroBinding
    private lateinit var vm: RegistroViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        vm = ViewModelProvider(this)[RegistroViewModel::class.java]

        vm.mensaje.observe(this) { msg ->
            msg?.let { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() }
        }

        vm.registroOk.observe(this) { ok ->
            if (ok == true) {
                finish()
            }
        }

        vm.cargando.observe(this) { cargando ->
            binding.loading.visibility = if (cargando) View.VISIBLE else View.GONE
            binding.btnRegistrar.isEnabled = !cargando
        }

        binding.btnRegistrar.setOnClickListener {
            val validador = FormValidator()
            val email = binding.etEmail.text?.toString()?.trim().orEmpty()
            val pass = binding.etPassword.text?.toString().orEmpty()
            val nombre = binding.etNombre.text?.toString()?.trim().orEmpty()
            val apellido = binding.etApellido.text?.toString()?.trim().orEmpty()

            val valido = validador
                .requerido(binding.tilNombre, binding.etNombre, nombre, getString(R.string.nombre))
                .requerido(binding.tilApellido, binding.etApellido, apellido, getString(R.string.apellido))
                .requerido(binding.tilEmail, binding.etEmail, email, getString(R.string.email))
                .email(binding.tilEmail, binding.etEmail, email)
                .requerido(
                    binding.tilPassword,
                    binding.etPassword,
                    pass,
                    getString(R.string.contrase_a)
                )
                .validar()

            if (valido) vm.Registro(email, pass, nombre, apellido)
        }
        binding.tvVolverLogin.setOnClickListener { finish() }
    }
}
