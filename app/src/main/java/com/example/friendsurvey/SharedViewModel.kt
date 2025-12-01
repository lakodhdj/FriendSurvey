package com.example.friendsurvey

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SharedViewModel : ViewModel() {

    private val _navigateToEditSurvey = MutableLiveData<Long?>()
    val navigateToEditSurvey: LiveData<Long?> = _navigateToEditSurvey

    fun onEditSurveyClicked(surveyId: Long) {
        _navigateToEditSurvey.value = surveyId
    }

    fun onNavigationComplete() {
        _navigateToEditSurvey.value = null
    }
}