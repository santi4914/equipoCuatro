package com.equipocuatro.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.equipocuatro.dogapp.R
import com.equipocuatro.dogapp.databinding.FragmentLoginBinding
import com.equipocuatro.dogapp.model.UserRequest
import com.equipocuatro.dogapp.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginFragment : Fragment() {
    private lateinit var binding: FragmentLoginBinding
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginBinding.inflate(inflater)
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        controladores()
        observadorViewModel()
    }

    private fun controladores() {
        binding.etEmail.doAfterTextChanged { validarCampos() }
        binding.etPassword.doAfterTextChanged { validarCampos() }
        binding.btnLogin.setOnClickListener { loginUser() }
        binding.tvRegistrate.setOnClickListener { registerUser() }
        validarCampos()
    }

    private fun validarCampos() {
        val cargando = loginViewModel.progressState.value == true
        val activos = loginViewModel.camposLlenos(email(), password()) && !cargando
        binding.btnLogin.isEnabled = activos
        binding.tvRegistrate.isEnabled = activos
    }

    private fun loginUser() {
        loginViewModel.loginUser(email().trim(), password())
    }

    private fun registerUser() {
        loginViewModel.registerUser(UserRequest(email().trim(), password()))
    }

    private fun observadorViewModel() {
        loginViewModel.isLogin.observe(viewLifecycleOwner) { isLogin ->
            if (isLogin == null) return@observe
            loginViewModel.resultadoMostrado()
            if (isLogin) {
                irAlHome()
            } else {
                Toast.makeText(context, getString(R.string.loginIncorrecto), Toast.LENGTH_SHORT).show()
            }
        }
        loginViewModel.isRegister.observe(viewLifecycleOwner) { userResponse ->
            if (userResponse == null) return@observe
            loginViewModel.resultadoMostrado()
            if (userResponse.isRegister) {
                irAlHome()
            } else {
                Toast.makeText(context, getString(R.string.errorRegistro), Toast.LENGTH_SHORT).show()
            }
        }
        loginViewModel.progressState.observe(viewLifecycleOwner) { status ->
            binding.progress.isVisible = status
            validarCampos()
        }
    }

    private fun irAlHome() {
        findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
    }

    private fun email() = binding.etEmail.text.toString()

    private fun password() = binding.etPassword.text.toString()
}
