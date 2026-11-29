package com.example.mvvmdrills


import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.io.IOException




data class Joke(val setup: String, @SerializedName("delivery") val punchline: String )



interface JokeApi{
    @GET("joke/Programming?type=twopart&safe-mode")
    suspend fun getRandomJoke():Joke
}
object RetrofitInstance {
    val api: JokeApi = Retrofit.Builder()
        .baseUrl("https://v2.jokeapi.dev/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(JokeApi::class.java)
}

sealed interface JokeUiState{
    data object Loading: JokeUiState
    data class Success(val joke:Joke,val showPunchLine: Boolean = false): JokeUiState
    data class Error(val message: String):JokeUiState
}
class  JokeRepository{
    suspend fun getRandomJoke():Joke = RetrofitInstance.api.getRandomJoke()

}
class JokeViewModel: ViewModel(){
    private val repository = JokeRepository()
   var uiState by mutableStateOf<JokeUiState>(JokeUiState.Loading)
       private set


    init{
        loadJoke()
    }
    fun revealPunchLine(){
        val current = uiState
        if(current is JokeUiState.Success) {
            uiState = current.copy(showPunchLine = true)


        }
    }
    fun nextJoke() =loadJoke()


    private fun loadJoke(){
        viewModelScope.launch {
            uiState = JokeUiState.Loading
            uiState =try {
                JokeUiState.Success(repository.getRandomJoke())

            }catch (e: IOException){
                Log.e("JokeViewModel", "Network Failure",e)
                JokeUiState.Error("No  Internet Connection. Connect to a Wifi and Try again.")

            } catch (e: HttpException) {
            Log.e("JokeViewModel", "HTTP ${e.code()}", e)
            JokeUiState.Error("Oops. Server down,  it's not your fault")
        }

            
        }
    }

}
@Composable
fun JokeScreen(viewModel: JokeViewModel= viewModel()){
    JokeContent(
        uiState = viewModel.uiState,
        onRevealClick = {viewModel.revealPunchLine()},
        onNextClick  = {viewModel.nextJoke()},
    )
}
@Composable
fun JokeContent(uiState: JokeUiState,onRevealClick:()-> Unit,onNextClick:()-> Unit){
    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)){
       when (uiState){
           is JokeUiState.Loading -> CircularProgressIndicator()
           is JokeUiState.Success->{
               Text(text = uiState.joke.setup, fontSize = 30.sp, color = Color.Red)
               if (uiState.showPunchLine){
                   Text(text = uiState.joke.punchline, color = Color.Blue, fontSize = 20.sp)
               }
               Button(onClick = onRevealClick) {Text("Reveal") }
               Button(onClick = onNextClick) {Text("Next") }
           }
           is JokeUiState.Error->{
               Text(text = uiState.message, color = Color.Red,fontSize = 20.sp)
               Button(onClick = onNextClick) {Text("Try again") }


           }



       }



    }
}
@Preview
@Composable
fun JokeContentPreview(){
    JokeContent(
        uiState = JokeUiState.Success(Joke("Why did the bicycle fall over?","It was two-tired.")),
        onRevealClick = {},
        onNextClick = {}


    )
}
