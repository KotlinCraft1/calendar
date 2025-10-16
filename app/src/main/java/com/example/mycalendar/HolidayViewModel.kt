package com.example.mycalendar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import android.util.Log

class HolidayViewModel:ViewModel(){
var holidays= mutableStateListOf<HolidayDataClass>()
    private set
    var  isLoading by mutableStateOf(true)
        private set

    init {
        fetchHolidays()
    }

    fun fetchHolidays(year: Int = 2025, countryCode: String = "US") {
        viewModelScope.launch {
            isLoading = true
            try {
                val result = HolidayApiService.RetrofitInstance.api.getHolidays(year, countryCode)
                holidays.clear()
                holidays.addAll(result)


            } catch (e: Exception) {

            } finally {
                isLoading = false
            }
        }
    }

}