package com.example.friendsurvey.ui.surveys

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.friendsurvey.R
import com.example.friendsurvey.SessionManager
import com.example.friendsurvey.SurveyListAdapter
import com.example.friendsurvey.SurveyRepository
import com.example.friendsurvey.databinding.FragmentSurveysBinding
import kotlinx.coroutines.launch

class SurveysFragment : Fragment() {

    private var _binding: FragmentSurveysBinding? = null
    private val binding get() = _binding!!

    private lateinit var surveyRepository: SurveyRepository
    private lateinit var adapter: SurveyListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSurveysBinding.inflate(inflater, container, false)
        surveyRepository = SurveyRepository(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SurveyListAdapter(emptyList()) { survey ->
            val bundle = Bundle().apply {
                putLong("surveyId", survey.survey.id)
            }
            findNavController().navigate(R.id.action_surveysFragment_to_takeSurveyFragment, bundle)
        }
        binding.recyclerViewSurveys.adapter = adapter
        binding.recyclerViewSurveys.layoutManager = LinearLayoutManager(requireContext())
    }

    override fun onResume() {
        super.onResume()
        loadSurveys()
    }

    private fun loadSurveys() {
        val userId = SessionManager.getUserId()
        if (userId != -1L) {
            viewLifecycleOwner.lifecycleScope.launch {
                val otherUsersSurveys = surveyRepository.getOtherUsersSurveys(userId)
                adapter.updateData(otherUsersSurveys)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
