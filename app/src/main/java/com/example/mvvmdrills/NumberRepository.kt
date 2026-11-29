package com.example.mvvmdrills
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

class NumberRepository{
    suspend fun getNumber():Int{
        delay(1000)
        return (1..100).random()
    }
}

class NumberViewModel: ViewModel(){
    private val repository = NumberRepository()

    var number by mutableStateOf<Int?>(null)
        private set
    var isLoading by mutableStateOf(false)
    private set
    var nCount by mutableIntStateOf(0)
        private set


    init {
        load()
    }
    fun refresh() =load()



    private fun load(){
        viewModelScope.launch{
            isLoading = true
            number = repository.getNumber()
            nCount++
            isLoading = false
        }
    }
}
@Composable
fun NumberScreen(viewModel: NumberViewModel= viewModel()){
    NumberContent(
        number =viewModel.number,
        isLoading  =viewModel.isLoading,
        nCount = viewModel.nCount,
        onRefresh = {viewModel.refresh()},

    )
}
@Composable
fun NumberContent(number:Int?,nCount:Int,isLoading: Boolean,onRefresh:()-> Unit,){
    Column(modifier= Modifier.padding(20.dp)) {
        if (number != null){
            Text(text = "Number: $number")
            Text(text = "Loaded  $nCount times")
        }

        if (isLoading){
            CircularProgressIndicator()

        } else{
            Button(onClick = onRefresh){Text("Refresh")}
        }










    }
}