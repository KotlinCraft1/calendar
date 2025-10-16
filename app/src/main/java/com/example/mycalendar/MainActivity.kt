package com.example.mycalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat.Style
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mycalendar.ui.theme.MyCalendarTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyCalendarTheme {
CalendarScreen()
                }
            }
        }
    }


@Composable
fun CalendarScreen(viewModel: HolidayViewModel= viewModel()){

    val holidays=viewModel.holidays
    val isLoading=viewModel.isLoading

    val currentDate= remember { LocalDate.now() }
    var displayMonth by remember { mutableStateOf(YearMonth.now()) }
    val firstDayOfMonth= displayMonth.atDay(1).dayOfWeek.value %7 //Sunday =0
    val daysInMonth=displayMonth.lengthOfMonth()
    val selectedDate= remember { mutableStateOf<LocalDate?>(null) }

   LaunchedEffect(displayMonth.year)

   {
       viewModel.fetchHolidays(displayMonth.year,"US")
   }

Column (modifier = Modifier.fillMaxSize()
    .padding(16.dp)
){
   Row(
       verticalAlignment = Alignment.CenterVertically,
       horizontalArrangement = Arrangement.SpaceBetween,
       modifier = Modifier
           .fillMaxWidth()
   ) {


       IconButton(onClick = {displayMonth=displayMonth.minusMonths(1)}) {
           Icon(Icons.Default.ArrowBack, contentDescription = "Previous Month")
       }
       Text(text = displayMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())+""+
       displayMonth.year,
         fontSize = 20.sp,
           fontWeight = FontWeight.Bold

       )
       IconButton(onClick = {displayMonth=displayMonth.plusMonths(1)}) {
           Icon(Icons.Default.ArrowForward, contentDescription = "NextMonth")
       }
   }
    Spacer(modifier = Modifier.height(8.dp))

val daysOfWeek= listOf("Sun","Mon","Tue","Wed","Thu","Fri","Sat")
Row (modifier = Modifier
    .fillMaxWidth()
){
    daysOfWeek.forEach {
        Box(modifier = Modifier
                .weight(1f), contentAlignment = Alignment.Center)
        {
           Text(text = it, fontWeight = FontWeight.Bold)
        }

    }
}

Spacer(modifier = Modifier.height(8.dp))

    val totalCells=daysInMonth+firstDayOfMonth
    val weeks=(totalCells+6)/7


    LazyVerticalGrid(
    columns = GridCells.Fixed(7), modifier = Modifier.fillMaxWidth(),
        userScrollEnabled = false

    ) {


        items(weeks * 7){
            index ->

            val dayNumber=index-firstDayOfMonth+1
            Box(modifier = Modifier
                .weight(1f)
                .wrapContentSize(Alignment.Center)
                .clickable{
                    if (index >= firstDayOfMonth && dayNumber <= daysInMonth)
                    {
                        selectedDate.value= LocalDate.of(displayMonth.year,
                            displayMonth.month,
                            dayNumber
                            )
                    }
                }
                .wrapContentSize(Alignment.Center)
                )
            {
                if( index>=firstDayOfMonth && dayNumber<= daysInMonth)
                {
                  val thisDate=LocalDate.of(displayMonth.year,
                      displayMonth.month,
                      dayNumber
                      )
                    val isToday=thisDate==currentDate
                    val isHolidays=holidays.any{it.date==thisDate.toString()}

                    Text(

                        text = dayNumber.toString(),
                        color = when{
                            isToday ->Color.Red
                            isHolidays ->Color.Blue
                            else -> Color.Black
                        }

                    )
                }
            }
        }




    }

     Spacer(modifier = Modifier.height(16.dp))
if (isLoading){
    Box (modifier = Modifier.fillMaxWidth()
        .wrapContentSize(Alignment.Center)
    ){
        CircularProgressIndicator()
    }
}
    selectedDate.value?.let {

        date ->
        val holiday=holidays.find { it.date==date.toString() }
        if(holiday!=null){
            Card (modifier = Modifier
                .fillMaxWidth()
                .padding(top= 8.dp)
            ){
                Column(modifier = Modifier
                    .padding(16.dp)
                ) {
                    Text(text = "📆${holiday.date}",
                      style = MaterialTheme.typography.bodyLarge
                        )
                    Text(text = holiday.localName,
                        style = MaterialTheme.typography.bodyMedium
                        )

                }
            }
        }
        else{
            Text(text = "در این روز مناسبتی وجود ندارد ",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
                )
        }
    }
}


}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyCalendarTheme {
CalendarScreen()
    }
}