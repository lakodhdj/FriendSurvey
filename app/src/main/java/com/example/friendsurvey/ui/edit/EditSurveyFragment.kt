package com.example.friendsurvey.ui.edit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.view.children
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.friendsurvey.databinding.FragmentEditSurveyBinding
import com.example.friendsurvey.databinding.ItemQuestionBinding
import com.example.friendsurvey.Question
import com.example.friendsurvey.QuestionWithOptions
import com.example.friendsurvey.Option
import com.example.friendsurvey.Survey
import com.example.friendsurvey.SurveyRepository
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import com.example.friendsurvey.R
import com.example.friendsurvey.SessionManager

class EditSurveyFragment : Fragment() {

    private var _binding: FragmentEditSurveyBinding? = null
    private val binding get() = _binding!!

    private var surveyId: Long = -1
    private lateinit var surveyRepository: SurveyRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            surveyId = it.getLong("surveyId")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditSurveyBinding.inflate(inflater, container, false)
        surveyRepository = SurveyRepository(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadSurveyData()

        binding.buttonCreate.setOnClickListener {
            updateSurvey()
        }

        binding.buttonAddQuestion.setOnClickListener {
            addQuestionView(null)
        }
    }

    private fun loadSurveyData() {
        viewLifecycleOwner.lifecycleScope.launch {
            val survey = surveyRepository.getSurveyById(surveyId)
            if (survey != null) {
                binding.editTextSurveyTitle.setText(survey.survey.title)
                binding.questionsContainer.removeAllViews() // Очищаем контейнер перед добавлением
                for (questionData in survey.questions) {
                    addQuestionView(questionData)
                }
            } else {
                Toast.makeText(context, "Опрос не найден", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    private fun updateSurvey() {
        val surveyTitle = binding.editTextSurveyTitle.text.toString().trim()
        if (surveyTitle.isEmpty()) {
            Toast.makeText(context, "Введите название опроса", Toast.LENGTH_SHORT).show()
            return
        }

        val questionsData = mutableListOf<QuestionWithOptions>()

        for (questionView in binding.questionsContainer.children) {
            val questionBinding = ItemQuestionBinding.bind(questionView)
            val questionText = questionBinding.editTextQuestion.text.toString().trim()

            if (questionText.isNotEmpty()) {
                val options = questionBinding.optionsContainer.children
                    .mapNotNull { (it as? TextInputLayout)?.editText?.text?.toString()?.trim() }
                    .filter { it.isNotEmpty() }
                    .map { Option(text = it, questionId = 0) }
                    .toList()

                if (options.size < 2) {
                    Toast.makeText(context, "В вопросе \"$questionText\" должно быть минимум два варианта ответа", Toast.LENGTH_SHORT).show()
                    return
                }

                val question = Question(text = questionText, surveyId = surveyId)
                questionsData.add(QuestionWithOptions(question, options))
            }
        }

        if (questionsData.isEmpty()) {
            Toast.makeText(context, "Добавьте хотя бы один вопрос", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = SessionManager.getUserId()
        if (userId != -1L) {
            val updatedSurvey = Survey(id = surveyId, title = surveyTitle, userId = userId)

            viewLifecycleOwner.lifecycleScope.launch {
                surveyRepository.updateSurveyWithQuestionsAndOptions(updatedSurvey, questionsData)
                Toast.makeText(context, "Опрос '$surveyTitle' обновлен!", Toast.LENGTH_LONG).show()
                findNavController().popBackStack()
            }
        } else {
            Toast.makeText(context, "Ошибка сессии!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addQuestionView(questionData: QuestionWithOptions?) {
        val inflater = LayoutInflater.from(requireContext())
        val questionBinding = ItemQuestionBinding.inflate(inflater, binding.questionsContainer, false)

        if (questionData != null) {
            questionBinding.editTextQuestion.setText(questionData.question.text)
            for (option in questionData.options) {
                addOptionField(questionBinding.optionsContainer, option.text)
            }
        } else {
            addOptionField(questionBinding.optionsContainer, null)
            addOptionField(questionBinding.optionsContainer, null)
        }

        questionBinding.buttonAddOption.setOnClickListener {
            addOptionField(questionBinding.optionsContainer, null)
        }

        binding.questionsContainer.addView(questionBinding.root)
    }

    private fun addOptionField(optionsContainer: LinearLayout, optionText: String?) {
        val inflater = LayoutInflater.from(requireContext())
        val newOptionLayout = TextInputLayout(requireContext(), null, com.google.android.material.R.style.Widget_MaterialComponents_TextInputLayout_OutlinedBox).apply {
            layoutParams = ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).also {
                it.topMargin = resources.getDimensionPixelSize(R.dimen.option_field_margin)
            }
            hint = "Вариант ${optionsContainer.childCount + 1}"
        }
        val newOptionEditText = EditText(requireContext()).apply {
            id = View.generateViewId()
            if (optionText != null) {
                setText(optionText)
            }
        }
        newOptionLayout.addView(newOptionEditText)
        optionsContainer.addView(newOptionLayout)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}