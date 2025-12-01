package com.example.friendsurvey.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.friendsurvey.SessionManager
import com.example.friendsurvey.SurveyRepository
import com.example.friendsurvey.databinding.FragmentProfileBinding
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var surveyRepository: SurveyRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        surveyRepository = SurveyRepository(requireContext())
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        updateProfileData()
    }

    private fun updateProfileData() {
        val currentUsername = SessionManager.getUsername()
        binding.textViewName.text = currentUsername ?: "Гость"

        val userId = SessionManager.getUserId()
        if (userId != -1L) {
            viewLifecycleOwner.lifecycleScope.launch {
                val surveys = surveyRepository.getSurveysForUser(userId)
                binding.textViewSurveysCount.text = surveys.size.toString()
            }
        } else {
            binding.textViewSurveysCount.text = "0"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}