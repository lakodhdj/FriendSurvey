package com.example.friendsurvey.ui.results

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.friendsurvey.R
import com.example.friendsurvey.SurveyRepository
import com.example.friendsurvey.databinding.FragmentSurveyResultsDetailBinding
import kotlinx.coroutines.launch

class SurveyResultsDetailFragment : Fragment() {

    private var _binding: FragmentSurveyResultsDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var surveyRepository: SurveyRepository
    private var surveyId: Long = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSurveyResultsDetailBinding.inflate(inflater, container, false)
        surveyRepository = SurveyRepository(requireContext())
        arguments?.let {
            surveyId = it.getLong("surveyId")
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (surveyId != -1L) {
            loadResults()
        }
    }

    private fun loadResults() {
        viewLifecycleOwner.lifecycleScope.launch {
            val surveyWithQuestions = surveyRepository.getSurveyById(surveyId)
            val answers = surveyRepository.getAnswersForSurvey(surveyId)

            surveyWithQuestions?.let {
                binding.textViewSurveyTitle.text = it.survey.title

                for (questionWithOptions in it.questions) {
                    val questionResultView = layoutInflater.inflate(R.layout.item_question_result, binding.resultsContainer, false)
                    val questionTextView = questionResultView.findViewById<TextView>(R.id.text_view_question_title)
                    val optionsContainer = questionResultView.findViewById<ViewGroup>(R.id.options_result_container)

                    questionTextView.text = questionWithOptions.question.text

                    val answerCounts = answers.filter { it.questionId == questionWithOptions.question.id }
                        .groupingBy { it.optionId }
                        .eachCount()

                    for (option in questionWithOptions.options) {
                        val optionResultView = layoutInflater.inflate(R.layout.item_option_result, optionsContainer, false)
                        val optionTextView = optionResultView.findViewById<TextView>(R.id.text_view_option_text)
                        val countTextView = optionResultView.findViewById<TextView>(R.id.text_view_option_count)

                        optionTextView.text = option.text
                        countTextView.text = (answerCounts[option.id] ?: 0).toString()
                        optionsContainer.addView(optionResultView)
                    }
                    binding.resultsContainer.addView(questionResultView)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
