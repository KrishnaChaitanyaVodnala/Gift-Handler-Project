package com.example.gifthandler

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.padding
//import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.gifthandler.ui.theme.GiftHandlerTheme
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.runtime.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeScreen()
        }
    }
}

@Composable
fun HomeScreen() {
    var clickingVariable by remember { mutableStateOf(false) }
    if(clickingVariable) {
        EventScreen()
    }else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ){
            Button(
                onClick = { clickingVariable = true }
            ) {
                Text("Event")
            }
        }
    }
}

@Composable
private fun EventScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Welcome to Micky's Birthday Page")
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GiftHandlerTheme {
        HomeScreen()
    }
}