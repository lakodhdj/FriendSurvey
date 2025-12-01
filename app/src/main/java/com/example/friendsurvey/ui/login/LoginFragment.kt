package com.example.friendsurvey.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.friendsurvey.AppDatabase
import com.example.friendsurvey.R
import com.example.friendsurvey.SessionManager
import com.example.friendsurvey.databinding.FragmentLoginBinding
import com.example.friendsurvey.UserRepository
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var userRepository: UserRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        userRepository = UserRepository(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonLogin.setOnClickListener {
            val login = binding.editTextLogin.text.toString().trim()
            val password = binding.editTextPassword.text.toString().trim()

            if (login.isNotEmpty() && password.isNotEmpty()) {
                lifecycleScope.launch {
                    val user = userRepository.findUserByUsername(login)
                    if (user != null && user.pass == password) {
                        Toast.makeText(context, "Вход успешен!", Toast.LENGTH_SHORT).show()
                        SessionManager.saveSession(user.id, user.login)
                        findNavController().navigate(R.id.action_loginFragment_to_main_app_graph)
                    } else {
                        Toast.makeText(context, "Неверный логин или пароль", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show()
            }
        }

        // The ID in the layout file is 'textViewGoToRegister', not 'buttonGoToRegister'
        binding.textViewGoToRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registrationFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}