package com.example.friendsurvey

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.friendsurvey.databinding.ItemSurveyBinding

class SurveyAdapter(
    private var surveys: List<SurveyWithQuestions>,
    private val onEditClick: (SurveyWithQuestions) -> Unit // Лямбда для обработки нажатия
) : RecyclerView.Adapter<SurveyAdapter.SurveyViewHolder>() {

    inner class SurveyViewHolder(private val binding: ItemSurveyBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(surveyWithQuestions: SurveyWithQuestions) {
            // ИСПРАВЛЕНО: Отображаем заголовок из правильного места
            binding.textViewQuestion.text = surveyWithQuestions.survey.title
            binding.textViewAuthor.visibility = View.GONE
            binding.textViewVotes.visibility = View.GONE

            binding.buttonEditSurvey.setOnClickListener {
                onEditClick(surveyWithQuestions)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SurveyViewHolder {
        val binding = ItemSurveyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SurveyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SurveyViewHolder, position: Int) {
        holder.bind(surveys[position])
    }

    override fun getItemCount() = surveys.size

    // ИСПРАВЛЕНО: Метод теперь принимает правильный тип данных
    fun updateData(newSurveys: List<SurveyWithQuestions>) {
        surveys = newSurveys
        notifyDataSetChanged()
    }
}