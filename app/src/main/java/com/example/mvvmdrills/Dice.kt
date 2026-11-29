package com.example.mvvmdrills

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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.random.Random


sealed interface  DiceUiState{
    data object Loading: DiceUiState
    data class Success(val dieValue: Int): DiceUiState
    data class  Error(val message: String): DiceUiState
}

class DiceRepository{
    suspend fun  getDieValue(): Int{
        delay(1000)
        if(Random.nextInt(7)==0) throw IOException("No avalible die")
        return (1..6).random()
    }
}
class DiceViewModel: ViewModel(){
    private val repository = DiceRepository()
    var uiState by mutableStateOf<DiceUiState>(DiceUiState.Success(1))
        private set
    var rollCount by mutableStateOf(0)
        private set

    fun reset(){
        uiState = DiceUiState.Success(1)
        rollCount = 0

    }
    fun roll(){
        viewModelScope.launch{
            uiState = DiceUiState.Loading
            uiState = try {
                val value =  repository.getDieValue()
                rollCount++
                DiceUiState.Success(value)
            }catch (e: IOException){
                DiceUiState.Error("Roll failed.Try again")
            }

        }
    }
}

@Composable
fun DiceScreen(viewmModel: DiceViewModel = viewModel()){
    DiceContent(
        uiState = viewmModel.uiState,
        rollCount = viewmModel.rollCount,
        onRollClick = {viewmModel.roll()},
        onResetClick = {viewmModel.reset()}
    )
}

@Composable
fun DiceContent(uiState: DiceUiState, rollCount:Int, onRollClick:()-> Unit,onResetClick:()-> Unit){
    Column(modifier = Modifier.padding(16.dp), Arrangement.spacedBy(6.dp)) {
        Text("Roll$rollCount")
        when(uiState){
            is DiceUiState.Loading-> CircularProgressIndicator()
            is DiceUiState.Success->{
                Text("Die:${uiState.dieValue}")
                Button(onClick = onRollClick) {Text("Roll") }
                Button(onClick = onResetClick) {Text("Reset") }
            }
            is DiceUiState.Error->{
                Text(uiState.message)
                Button(onClick = onRollClick) {Text("Try again") }
            }
        }

    }
}