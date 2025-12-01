package com.example.friendsurvey

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SurveyListAdapter(
    private var surveys: List<SurveyWithQuestions>,
    private val onItemClick: (SurveyWithQuestions) -> Unit
) : RecyclerView.Adapter<SurveyListAdapter.SurveyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SurveyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
        return SurveyViewHolder(view)
    }

    override fun onBindViewHolder(holder: SurveyViewHolder, position: Int) {
        val survey = surveys[position]
        holder.bind(survey)
    }

    override fun getItemCount(): Int = surveys.size

    fun updateData(newSurveys: List<SurveyWithQuestions>) {
        surveys = newSurveys
        notifyDataSetChanged()
    }

    inner class SurveyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textView: TextView = itemView.findViewById(android.R.id.text1)

        fun bind(survey: SurveyWithQuestions) {
            textView.text = survey.survey.title
            itemView.setOnClickListener { onItemClick(survey) }
        }
    }
}
