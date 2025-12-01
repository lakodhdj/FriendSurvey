package com.example.friendsurvey.ui.create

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
import com.example.friendsurvey.databinding.FragmentCreateBinding
import com.example.friendsurvey.databinding.ItemQuestionBinding
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import com.example.friendsurvey.Question
import com.example.friendsurvey.QuestionWithOptions
import com.example.friendsurvey.Option
import com.example.friendsurvey.Survey
import com.example.friendsurvey.SurveyRepository
import com.example.friendsurvey.R
import com.example.friendsurvey.SessionManager

class CreateFragment : Fragment() {

    private var _binding: FragmentCreateBinding? = null
    private val binding get() = _binding!!
    private lateinit var surveyRepository: SurveyRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateBinding.inflate(inflater, container, false)
        surveyRepository = SurveyRepository(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        addQuestionView() // Добавляем первый вопрос по умолчанию

        binding.buttonAddQuestion.setOnClickListener {
            addQuestionView()
        }

        binding.buttonCreate.setOnClickListener {
            createSurvey()
        }
    }

    private fun addQuestionView() {
        val inflater = LayoutInflater.from(requireContext())
        val questionBinding = ItemQuestionBinding.inflate(inflater, binding.questionsContainer, false)

        addOptionField(questionBinding.optionsContainer)
        addOptionField(questionBinding.optionsContainer)

        questionBinding.buttonAddOption.setOnClickListener {
            addOptionField(questionBinding.optionsContainer)
        }

        binding.questionsContainer.addView(questionBinding.root)
    }

    private fun addOptionField(optionsContainer: LinearLayout) {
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
        }
        newOptionLayout.addView(newOptionEditText)
        optionsContainer.addView(newOptionLayout)
    }

    private fun createSurvey() {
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

                val question = Question(text = questionText, surveyId = 0)
                questionsData.add(QuestionWithOptions(question, options))
            }
        }

        if (questionsData.isEmpty()) {
            Toast.makeText(context, "Добавьте хотя бы один вопрос", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = SessionManager.getUserId()
        if (userId != -1L) {
            val newSurvey = Survey(title = surveyTitle, userId = userId)

            viewLifecycleOwner.lifecycleScope.launch {
                surveyRepository.addSurveyWithQuestionsAndOptions(newSurvey, questionsData)
                Toast.makeText(context, "Опрос '$surveyTitle' создан!", Toast.LENGTH_LONG).show()
                clearAllFields()
            }

        } else {
            Toast.makeText(context, "Ошибка сессии!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearAllFields() {
        binding.editTextSurveyTitle.text?.clear()
        binding.questionsContainer.removeAllViews()
        addQuestionView()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}