package com.example.friendsurvey.ui.active

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.friendsurvey.R
import com.example.friendsurvey.SessionManager
import com.example.friendsurvey.SurveyAdapter
import com.example.friendsurvey.SurveyRepository
import com.example.friendsurvey.databinding.FragmentActiveBinding
import kotlinx.coroutines.launch

class ActiveFragment : Fragment() {

    private var _binding: FragmentActiveBinding? = null
    private val binding get() = _binding!!

    private lateinit var surveyRepository: SurveyRepository
    private lateinit var adapter: SurveyAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentActiveBinding.inflate(inflater, container, false)
        surveyRepository = SurveyRepository(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SurveyAdapter(emptyList()) { survey ->
            val bundle = Bundle().apply {
                putLong("surveyId", survey.survey.id)
            }
            findNavController().navigate(R.id.action_activeFragment_to_editSurveyFragment, bundle)
        }
        binding.recyclerViewSurveys.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadSurveys()
    }

    private fun loadSurveys() {
        val userId = SessionManager.getUserId()
        if (userId != -1L) {
            viewLifecycleOwner.lifecycleScope.launch {
                val userSurveys = surveyRepository.getSurveysForUser(userId)
                adapter.updateData(userSurveys)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}