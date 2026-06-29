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
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.OutlinedTextField
//import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoginScreen()
        }
    }
}

@Composable
fun LoginScreen() {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoggedIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if(isLoggedIn) {
        EventScreen()
    }else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ){
            Column {
                Text("Login: ")
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("username") }
                )

                Text("Password: ")
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("password") }
                )

                Button(
                    enabled = !isLoading,
                    onClick = {
                        scope.launch {
                            isLoading = true
                            val ok = AtlasApi.checkLogin(username, password)
                            isLoading = false
                            if (ok) {
                                isLoggedIn = true
                                errorMessage = false
                            } else {
                                errorMessage = true
                            }
                        }
                    }
                ) {
                    Text(if (isLoading) "Checking..." else "Login")
                }
                if(errorMessage) {
                    Text("Invalid username or password")
                }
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
        LoginScreen()
    }
}