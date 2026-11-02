package com.example.mvvmdrills

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class  DiceRepository{
    suspend fun getDieValue():Int{
        delay(1000)
        return (1..6).random()

    }
}



class DiceViewModel : ViewModel() {
    private val repository = DiceRepository()
    var dieValue by mutableIntStateOf(1)
        private set
    var rollCount by mutableIntStateOf(0)
        private set
    var isLoading by mutableStateOf(false)
        private set


    fun reset(){
        dieValue = 1
        rollCount = 0
    }


     fun roll(){
        viewModelScope.launch {
            isLoading = true
            dieValue = repository.getDieValue()
            rollCount++
            isLoading =false
    }



    }
}

@Composable
fun DiceScreen(viewModel: DiceViewModel = viewModel()) {
    DiceContent(
        dieValue = viewModel.dieValue,
        isLoading = viewModel.isLoading,
        rollCount = viewModel.rollCount,
        onRollClick = { viewModel.roll() },
        onResetClick = { viewModel.reset() }
    )
}

@Composable
fun DiceContent(dieValue: Int, isLoading: Boolean, rollCount: Int, onRollClick: () -> Unit, onResetClick: () -> Unit) {
    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)){
        Text("Dice Value:$dieValue")
        Text("You have rolled $rollCount times")
        if (isLoading){
            CircularProgressIndicator()

        }else{
            Button(onClick = onRollClick) { Text("Roll") }
            Button(onClick = onResetClick) { Text("Reset") }
        }



    }
}








