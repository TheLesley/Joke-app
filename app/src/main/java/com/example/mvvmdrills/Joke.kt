package com.example.mvvmdrills

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

data class Joke(val setup:String, val punchline:String)
class JokeViewModel :ViewModel(){
    private val jokes = listOf(
        Joke("Why don't eggs tell jokes?", punchline = ("Because they'd crack each other up.")),
        Joke("Why did the computer go to the doctor?", punchline = ("Because it had a virus.")),
        Joke("Why can't your nose be 12 inches long?", punchline = ("Because then it would be a foot"))
    )
    private var index by mutableIntStateOf(0)
    val joke:Joke get() = jokes[index]
    val jokeNumber:Int get() = index + 1
    val totalJokes = jokes.size

    var showPunchline by mutableStateOf(false)
        private set


    fun revealPunchline(){
        showPunchline = true
    }
    fun nextJoke(){
        index =(index+1)%jokes.size
        showPunchline = false
    }
    fun previousJoke(){
        index =(index -1).mod(jokes.size)
        showPunchline = false
    }
    fun reset(){
        index = 0
        showPunchline = false
    }


}
@Composable
fun JokeScreen(viewModel: JokeViewModel= viewModel()){
    JokeContent(
        joke = viewModel.joke,
        jokeNumber = viewModel.jokeNumber,
        totalJokes = viewModel.totalJokes,
        showPunchline = viewModel.showPunchline,
        onRevealPunchlineClick = {viewModel.revealPunchline()},
        onNextJokeClick ={viewModel.nextJoke()},
        onPreviousJokeClick = {viewModel.previousJoke()},
        onResetClick = {viewModel.reset()}
    )

}
@Composable
fun JokeContent(joke:Joke,jokeNumber:Int,totalJokes:Int,showPunchline:Boolean,onRevealPunchlineClick:()->Unit,onNextJokeClick:()->Unit, onPreviousJokeClick:()-> Unit,onResetClick:()-> Unit){
    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)){
        Text(text = joke.setup, fontSize =20.sp)
        Text(text = "Joke $jokeNumber of $totalJokes", color = Color.Red)
        if (showPunchline)
            Text(text = joke.punchline, color = Color.Blue)
        Button(onClick= onRevealPunchlineClick){Text("Reveal", color = Color.Magenta) }
        Button(onClick = onNextJokeClick){Text("Next", color = Color.Magenta)}
        Button(onClick = onPreviousJokeClick){Text("Previous", color = Color.Magenta)}
        Button(onClick=onResetClick){Text("Reset", color = Color.Magenta)}

    }
}

@Preview(showBackground = true)
@Composable
fun JokeContentPreview(){
    JokeContent(joke =Joke("Why don't eggs tell jokes?", "Because they'd crack each other up."),
        jokeNumber = 1,
        totalJokes = 3,
        showPunchline = true,
        onRevealPunchlineClick = {},
        onNextJokeClick = {},
        onPreviousJokeClick = {},
        onResetClick = {}
    )
}


