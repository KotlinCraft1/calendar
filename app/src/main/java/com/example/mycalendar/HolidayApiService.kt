package com.example.mycalendar

import android.util.Log
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import kotlin.math.log

interface HolidayApiService {

@GET ("api/v3/PublicHolidays/{Year}/{CountryCode}")
suspend fun getHolidays(

    @Path("Year")Year:Int,
    @Path("CountryCode")CountryCode:String


):List<HolidayDataClass>

object RetrofitInstance{
    val api:HolidayApiService by lazy {
        Log.d("RetrofitInstance", "Retrofit API is being initialized").toString()
        Retrofit.Builder()
            .baseUrl("https://date.nager.at/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(HolidayApiService::class.java)

    }

}
}