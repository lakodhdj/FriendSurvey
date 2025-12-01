package com.example.friendsurvey.ui.results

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
import com.example.friendsurvey.databinding.FragmentResultsBinding
import kotlinx.coroutines.launch

class ResultsFragment : Fragment() {

    private var _binding: FragmentResultsBinding? = null
    private val binding get() = _binding!!

    private lateinit var surveyRepository: SurveyRepository
    private lateinit var adapter: SurveyListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultsBinding.inflate(inflater, container, false)
        surveyRepository = SurveyRepository(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SurveyListAdapter(emptyList()) { survey ->
            val bundle = Bundle().apply {
                putLong("surveyId", survey.survey.id)
            }
            findNavController().navigate(R.id.action_resultsFragment_to_surveyResultsDetailFragment, bundle)
        }
        binding.recyclerViewResults.adapter = adapter
        binding.recyclerViewResults.layoutManager = LinearLayoutManager(requireContext())
    }

    override fun onResume() {
        super.onResume()
        loadMySurveys()
    }

    private fun loadMySurveys() {
        val userId = SessionManager.getUserId()
        if (userId != -1L) {
            viewLifecycleOwner.lifecycleScope.launch {
                val mySurveys = surveyRepository.getSurveysForUser(userId)
                adapter.updateData(mySurveys)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
