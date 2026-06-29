package com.example.gifthandler

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.gifthandler.ui.theme.GiftHandlerTheme
import kotlinx.coroutines.launch

// Represents which screen to show — replaces the old isLoggedIn boolean
sealed class Screen {
    object Login : Screen()
    object Register : Screen()
    data class EventList(val username: String) : Screen()
    data class CreateEvent(val username: String) : Screen()
    data class EventDetail(val eventId: String, val username: String) : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GiftHandlerTheme {
                var screen by remember { mutableStateOf<Screen>(Screen.Login) }

                when (val s = screen) {
                    is Screen.Login -> LoginScreen(
                        onLogin    = { username -> screen = Screen.EventList(username) },
                        onRegister = { screen = Screen.Register }
                    )
                    is Screen.Register -> RegisterScreen(
                        onRegistered = { screen = Screen.Login },
                        onBack       = { screen = Screen.Login }
                    )
                    is Screen.EventList -> EventListScreen(
                        username      = s.username,
                        onCreateEvent = { screen = Screen.CreateEvent(s.username) },
                        onExplore     = { id -> screen = Screen.EventDetail(id, s.username) }
                    )
                    is Screen.CreateEvent -> CreateEventScreen(
                        username  = s.username,
                        onCreated = { screen = Screen.EventList(s.username) },
                        onBack    = { screen = Screen.EventList(s.username) }
                    )
                    is Screen.EventDetail -> EventDetailScreen(
                        eventId = s.eventId,
                        onBack  = { screen = Screen.EventList(s.username) }
                    )
                }
            }
        }
    }
}

// ── Login Screen ─────────────────────────────────────────────────────────────

@Composable
fun LoginScreen(onLogin: (String) -> Unit, onRegister: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Login")
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") })
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") })
            Spacer(Modifier.height(8.dp))

            Button(
                enabled = !isLoading,
                onClick = {
                    scope.launch {
                        isLoading = true
                        val loggedInAs = AtlasApi.login(username, password) // now returns String? (username)
                        isLoading = false
                        if (loggedInAs != null) {
                            onLogin(loggedInAs)
                        } else {
                            errorMessage = true
                        }
                    }
                }
            ) { Text(if (isLoading) "Checking..." else "Login") }

            if (errorMessage) Text("Invalid username or password")

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onRegister) { Text("Don't have an account? Register") }
        }
    }
}

// ── Register Screen ───────────────────────────────────────────────────────────

@Composable
fun RegisterScreen(onRegistered: () -> Unit, onBack: () -> Unit) {
    var name     by remember { mutableStateOf("") }
    var phone    by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message  by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Register")
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = name,     onValueChange = { name = it },     label = { Text("Name") })
            OutlinedTextField(value = phone,    onValueChange = { phone = it },    label = { Text("Phone") })
            OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") })
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") })
            Spacer(Modifier.height(8.dp))

            Button(
                enabled = !isLoading,
                onClick = {
                    scope.launch {
                        isLoading = true
                        val (success, msg) = AtlasApi.register(username, password, name, phone)
                        isLoading = false
                        message = msg
                        if (success) onRegistered() // goes to Login so they log in with new account
                    }
                }
            ) { Text(if (isLoading) "Registering..." else "Register") }

            if (message.isNotEmpty()) Text(message)

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onBack) { Text("Already have an account? Login") }
        }
    }
}

// ── Event List Screen ─────────────────────────────────────────────────────────

@Composable
fun EventListScreen(username: String, onCreateEvent: () -> Unit, onExplore: (String) -> Unit) {
    var events    by remember { mutableStateOf<List<EventItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Fetch events once when the screen opens
    LaunchedEffect(username) {
        events = AtlasApi.getEvents(username)
        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            isLoading -> CircularProgressIndicator()

            events.isEmpty() -> {
                // New user — no events yet
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Wanna create an event?")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onCreateEvent) { Text("Create Event") }
                }
            }

            else -> {
                // User has events — show list
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text("Events:", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(8.dp))

                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(events) { event ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(event.name)
                                Button(onClick = { onExplore(event.id) }) { Text("Explore") }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onCreateEvent, modifier = Modifier.fillMaxWidth()) {
                        Text("Create New Event")
                    }
                }
            }
        }
    }
}

// ── Create Event Screen ───────────────────────────────────────────────────────

@Composable
fun CreateEventScreen(username: String, onCreated: () -> Unit, onBack: () -> Unit) {
    var name     by remember { mutableStateOf("") }
    var note     by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Create Event")
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Event Name") })
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Enter notes") })
            Spacer(Modifier.height(8.dp))

            Button(
                enabled = !isLoading,
                onClick = {
                    scope.launch {
                        isLoading = true
                        val ok = AtlasApi.createEvent(username, name, note)
                        isLoading = false
                        if (ok) onCreated() else errorMessage = "Failed to create event"
                    }
                }
            ) { Text(if (isLoading) "Creating..." else "Create") }

            if (errorMessage.isNotEmpty()) Text(errorMessage)

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onBack) { Text("Back") }
        }
    }
}

// ── Event Detail Screen ───────────────────────────────────────────────────────

@Composable
fun EventDetailScreen(eventId: String, onBack: () -> Unit) {
    var detail    by remember { mutableStateOf<EventDetail?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(eventId) {
        detail = AtlasApi.getEvent(eventId)
        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            isLoading -> CircularProgressIndicator()

            detail != null -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(detail!!.name, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(8.dp))
                    Text(detail!!.note)
                    Spacer(Modifier.height(16.dp))
                    TextButton(onClick = onBack) { Text("Back") }
                }
            }

            else -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Event not found")
                    TextButton(onClick = onBack) { Text("Back") }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GiftHandlerTheme {
        LoginScreen(onLogin = {}, onRegister = {})
    }
}
