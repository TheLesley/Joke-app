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
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.io.IOException

data class AdviceResponse(val slip:Slip)
data class Slip(val id: Int, val advice:String)

interface AdviceApi{
    @GET("advice")
    suspend fun getAdvice(): AdviceResponse
}

object AdviceRetrofitInstance{
    val api: AdviceApi = Retrofit.Builder()
        .baseUrl("https://api.adviceslip.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AdviceApi::class.java)
}

sealed interface AdviceUiState{
    data object Loading: AdviceUiState
    data class Success(val advice: String): AdviceUiState
    data class Error(val message: String): AdviceUiState


}

class AdviceRepository{
    suspend fun getAdvice(): String = AdviceRetrofitInstance.api.getAdvice().slip.advice

}
class AdviceViewModel: ViewModel(){
    private val repository = AdviceRepository()
    var uiState by mutableStateOf<AdviceUiState>(AdviceUiState.Loading)
        private set



    init{
        loadAdvice()
    }
    fun nextAdvice() = loadAdvice()
    private fun loadAdvice(){
        viewModelScope.launch {
            uiState = AdviceUiState.Loading

            uiState = try {
                AdviceUiState.Success(repository.getAdvice())

            }catch (e: IOException){
                Log.e("AdviceViewModel","Network Failure",e)
                AdviceUiState.Error("No internet Connection, Check Wifi and Try again")
            }catch (e: HttpException){
                Log.e("AdviceViewModel", "HTTP ${e.code()}", e)
                AdviceUiState.Error("Server down, Try again later")
            }

        }
    }
}

@Composable
fun AdviceScreen(viewModel: AdviceViewModel = viewModel()){
    AdviceContent(
        uiState = viewModel.uiState,
        onNextAdviceClick = {viewModel.nextAdvice()}

    )
}
@Composable
fun AdviceContent(uiState: AdviceUiState,onNextAdviceClick:()-> Unit){
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        when(uiState){
            is AdviceUiState.Loading -> CircularProgressIndicator()
            is AdviceUiState.Success ->{
                Text(text = uiState.advice, fontSize = 20.sp, color = Color.Red)
                Button(onClick = onNextAdviceClick){Text("Next")}


            }
            is AdviceUiState.Error -> {
                Text(text = uiState.message, fontSize = 18.sp, color = Color.Blue)
                Button(onClick = onNextAdviceClick){Text("Try again")}

            }
        }
    }
}
@Preview
@Composable
fun AdviceSuccessPreview() {
    AdviceContent(
        uiState = AdviceUiState.Success("Always bring a jacket"),
        onNextAdviceClick = {}
    )

}
@Preview
@Composable
fun AdviceErrorPreview(){
    AdviceContent(
        uiState = AdviceUiState.Error("No internet"),
        onNextAdviceClick = {}
    )
}
