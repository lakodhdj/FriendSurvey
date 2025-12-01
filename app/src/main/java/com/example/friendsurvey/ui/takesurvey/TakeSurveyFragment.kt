package com.example.friendsurvey.ui.takesurvey

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.friendsurvey.Answer
import com.example.friendsurvey.AppDatabase
import com.example.friendsurvey.R
import com.example.friendsurvey.SessionManager
import com.example.friendsurvey.SurveyRepository
import com.example.friendsurvey.databinding.FragmentTakeSurveyBinding
import kotlinx.coroutines.launch

class TakeSurveyFragment : Fragment() {

    private var _binding: FragmentTakeSurveyBinding? = null
    private val binding get() = _binding!!

    private lateinit var surveyRepository: SurveyRepository
    private var surveyId: Long = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTakeSurveyBinding.inflate(inflater, container, false)
        surveyRepository = SurveyRepository(requireContext())
        arguments?.let {
            surveyId = it.getLong("surveyId")
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (surveyId != -1L) {
            loadSurvey()
        }

        binding.buttonSubmit.setOnClickListener {
            submitAnswers()
        }
    }

    private fun loadSurvey() {
        viewLifecycleOwner.lifecycleScope.launch {
            val surveyWithQuestions = surveyRepository.getSurveyById(surveyId)
            surveyWithQuestions?.let {
                binding.textViewSurveyTitle.text = it.survey.title
                for (questionWithOptions in it.questions) {
                    val questionView = layoutInflater.inflate(R.layout.item_question_take, binding.questionsContainer, false)
                    val questionTextView = questionView.findViewById<TextView>(R.id.text_view_question)
                    val optionsRadioGroup = questionView.findViewById<RadioGroup>(R.id.radio_group_options)

                    questionTextView.text = questionWithOptions.question.text
                    optionsRadioGroup.tag = questionWithOptions.question.id // Set the question ID as a tag

                    for (option in questionWithOptions.options) {
                        val radioButton = RadioButton(requireContext())
                        radioButton.text = option.text
                        radioButton.id = option.id.toInt()
                        optionsRadioGroup.addView(radioButton)
                    }
                    binding.questionsContainer.addView(questionView)
                }
            }
        }
    }

    private fun submitAnswers() {
        val respondentId = SessionManager.getUserId()
        if (respondentId == -1L) {
            Toast.makeText(requireContext(), "Ошибка сессии!", Toast.LENGTH_SHORT).show()
            return
        }

        val answers = mutableListOf<Answer>()
        for (i in 0 until binding.questionsContainer.childCount) {
            val questionView = binding.questionsContainer.getChildAt(i)
            val radioGroup = questionView.findViewById<RadioGroup>(R.id.radio_group_options)
            val selectedOptionId = radioGroup.checkedRadioButtonId

            if (selectedOptionId == -1) {
                Toast.makeText(requireContext(), "Пожалуйста, ответьте на все вопросы", Toast.LENGTH_SHORT).show()
                return
            }

            val questionId = radioGroup.tag as Long
            answers.add(
                Answer(
                    surveyId = surveyId,
                    questionId = questionId,
                    optionId = selectedOptionId.toLong(),
                    respondentId = respondentId
                )
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            AppDatabase.getDatabase(requireContext()).answerDao().insertAll(answers)
            Toast.makeText(requireContext(), "Спасибо за прохождение опроса!", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
