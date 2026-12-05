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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.gifthandler.ui.theme.GiftHandlerTheme
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.sp

// Represents which screen to show — replaces the old isLoggedIn boolean
// Using Sealed class here to stay clear that When statement gets belongs to only this Sealed class only
sealed class Screen {
    object Login: Screen()
    object Register: Screen()
    data class EventList(val username: String): Screen()
    data class EventDetail(val eventId: String, val username: String): Screen()
//  Note: EventDetail class only takes the username parameter, not the Composable EventDetail
    data class CreateEvent(val username: String): Screen()
}

@Composable
fun AppBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.sample_img),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        content()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Scaffold { innerPadding ->
                AppBackground(modifier = Modifier.padding(innerPadding)) {
                    var screen by remember { mutableStateOf<Screen>(Screen.Login) }

//                  On each iteration the updated screen will be assigned to new 'val s'
                    when(val s = screen) {
                        is Screen.Login -> {
                            LoginScreen(
                                onLogin = { username -> screen = Screen.EventList(username) },
                                onRegister = { screen = Screen.Register }
                            )
                        }

                        is Screen.Register -> {
                            RegisterScreen(
                                onRegistered = { screen = Screen.Login },
                                onBack = { screen = Screen.Login }
                            )
                        }

                        is Screen.EventList -> {
                            EventListScreen(
                                username = s.username,
                                onCreateEvent = { screen = Screen.CreateEvent(s.username) },
                                onExplore = { id -> screen = Screen.EventDetail( eventId = id, username = s.username ) }
                            )
                        }

                        is Screen.CreateEvent -> {
                            CreateEventScreen(
                                username = s.username,
                                onCreated = { screen = Screen.EventList(s.username) },
                                onBack = { screen = Screen.EventList(s.username) }
                            )
                        }

                        is Screen.EventDetail -> {
                            EventDetailScreen(
                                eventId = s.eventId,
                                onBack = { screen = Screen.EventList( s.username ) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Login Screen ─────────────────────────────────────────────────────────────

@Composable
fun LoginScreen(onLogin: (String) -> Unit, onRegister: () -> Unit) {
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf(false) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .background(Color.LightGray, RoundedCornerShape(8.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Login",
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.padding(top = 10.dp)
            ) {
                Text("Username: ", modifier = Modifier.padding(top = 4.dp))
                Spacer(modifier = Modifier.width(5.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                    }
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                modifier = Modifier.padding(top = 10.dp)
            ) {
                Text("Password: ", Modifier.padding(top = 4.dp))
                Spacer(modifier = Modifier.width(5.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                    },
                    visualTransformation = PasswordVisualTransformation()
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Button(
                enabled = !isLoading,
                onClick = {
                    scope.launch {
                        isLoading = true
                        val LoggedInAs = AtlasApi.login(username, password)
                        isLoading = false
                        if (LoggedInAs != null) {
                            onLogin(LoggedInAs)
                        } else {
                            errorMessage = true
                        }
                    }
                }
            ) {
                Text(if(isLoading)"Checking..." else "Login")
            }
            Spacer(modifier = Modifier.width(5.dp))
            if(errorMessage) {
                Text("Invalid Username or Password!", color = Color.Red)
            }
            Spacer(modifier = Modifier.width(5.dp))
            Row {
                Text("Haven't Registered? ")
                Text(
                    "Register Here",
                    modifier = Modifier.clickable(
                        onClick = onRegister
                    ),
                    color = Color.Blue
                )
            }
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
            Text(
                "Register",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.align(Alignment.End)) {
                Text(
                    "Name: ",
                    fontSize = 20.sp,
                    modifier = Modifier.padding(top = 20.dp)
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") }
                )
            }
            Row(modifier = Modifier.align(Alignment.End)) {
                Text(
                    "Phone: ",
                    fontSize = 20.sp,
                    modifier = Modifier.padding(top = 20.dp)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") })
            }
            Row {
                Text(
                    "Username: ",
                    fontSize = 20.sp,
                    modifier = Modifier.padding(top = 20.dp)
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") })
            }
            Row {
                Text(
                    "Password: ",
                    fontSize = 20.sp,
                    modifier = Modifier.padding(top = 20.dp)
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") })
            }
            Spacer(Modifier.height(8.dp))

            Button(
                enabled = !isLoading,
                onClick = {
                    scope.launch {
                        isLoading = true
                        val (success, msg) = AtlasApi.register(username, password, name, phone)
                        isLoading = false
                        if(success) onRegistered()
                        message = msg
                    }
                }
            ) {
                Text(if(isLoading) "Registering.." else "Register")
            }
            Spacer(modifier = Modifier.height(5.dp))
            if(message.isNotEmpty()) Text(message)
            Spacer(modifier = Modifier.height(5.dp))
            Row {
                Text("Already Registered? ")
                Text(
                    "Login Here",
                    modifier = Modifier.clickable(onClick = onBack),
                    color = Color.Blue
                )
            }
        }
    }
}

// ── Event List Screen ─────────────────────────────────────────────────────────

@Composable
fun EventListScreen(username: String, onCreateEvent: () -> Unit, onExplore: (String) -> Unit) {
    var list by rememberSaveable { mutableStateOf<List<EventItem>>(emptyList()) }
    var isLoading by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(username) {
        list = AtlasApi.getEvents(username)
        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            isLoading -> CircularProgressIndicator()

            list.isEmpty() -> {
                Column {
                    Text("Wanna create an Event?")
                    Spacer(modifier = Modifier.width(8.dp))
                    ElevatedButton( onClick = onCreateEvent ) { Text("Create Event") }
                }
            }

            else -> {
                Column (
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text("Events:", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))


                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(list) { event ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(event.name)
                                ElevatedButton( onClick = { onExplore(event.id) } ) { Text("Explore") }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    ElevatedButton( onClick = onCreateEvent, modifier = Modifier.fillMaxWidth()) { Text("Create Event") }
                }
            }
        }
    }
}

// ── Create Event Screen ───────────────────────────────────────────────────────

@Composable
fun CreateEventScreen(username: String, onCreated: () -> Unit, onBack: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Box( modifier = Modifier.fillMaxSize().padding(10.dp), contentAlignment = Alignment.Center) {
        Column ( horizontalAlignment = Alignment.CenterHorizontally ) {

            Text("Create Event", fontSize = 25.sp ,fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField (
                value = name,
                onValueChange = { name = it },
                label = { Text("Event Name") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Enter Note") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            ElevatedButton(
                onClick = {
                    scope.launch {
                        isLoading = true
                        val ok = AtlasApi.createEvent(username, name, note)
                        isLoading = false

                        if(ok) onCreated()
                        else errorMessage = "Failed to create event"
                    }
                }
            ) {
                if(errorMessage.isNotEmpty()) Text(errorMessage, color = Color.Red)
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    if(isLoading) "Creating.." else "Create"
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onBack
            ) {
                Text("Back")
            }
        }
    }
}

// ── Event Detail Screen ───────────────────────────────────────────────────────

@Composable
fun EventDetailScreen(eventId: String, onBack: () -> Unit) {
    var eventDetail by rememberSaveable { mutableStateOf<EventDetail?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(eventId) {
        eventDetail = AtlasApi.getEvent(eventId)
        isLoading  = false
    }

    Box (
        modifier = Modifier.fillMaxSize().padding(10.dp), contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            when {
                isLoading -> CircularProgressIndicator()

                (eventDetail != null) -> {
                    Text(text = eventDetail!!.name, style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(eventDetail!!.note)
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton( onClick = onBack ) {
                        Text("Back")
                    }
                }

                else -> {
                    Text("Event not Found!")
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton( onClick = onBack ) {
                        Text("Back")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GiftHandlerPreview() {
    GiftHandlerTheme {
        LoginScreen(onLogin = {}, onRegister = {})
    }
}
