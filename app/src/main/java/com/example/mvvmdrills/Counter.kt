package com.example.mvvmdrills

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

class CounterViewModel : ViewModel() {
    var count by mutableIntStateOf(0)
        private set

    fun increase() {
        count++
    }

    fun decrease() {
        count--
    }

    fun reset() {
        count = 0
    }
}

@Composable
fun CounterScreen(viewModel: CounterViewModel = viewModel()) {
    CounterContent(
        count = viewModel.count,
        onIncreaseClick = {viewModel.increase()},
        onDecreaseClick = {viewModel.decrease()},
        onResetClick ={viewModel.reset()}
    )
}
@Composable
fun CounterContent(count:Int,onIncreaseClick:()-> Unit,onDecreaseClick:()->Unit,onResetClick:()-> Unit){
    Column(modifier = Modifier.padding(20.dp)) {
        Text("Count:$count")
        Button(onClick = onIncreaseClick){Text("+1")}
        Button(onClick =onDecreaseClick) {Text("-1") }
        Button(onClick =onResetClick) {Text("reset")}
    }
}



