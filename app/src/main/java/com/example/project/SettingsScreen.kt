package com.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.ui.theme.DarkBlueBG
import com.example.project.ui.theme.FieldBG
import com.example.project.ui.theme.AccentOrange
import com.example.project.ui.theme.MedPrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val dataStore = remember { DataStoreManager(context) }
    val isDarkMode by dataStore.darkModeFlow.collectAsState(initial = false)
    val savedSosName by dataStore.sosNameFlow.collectAsState(initial = "")
    val savedSosNumber by dataStore.sosNumberFlow.collectAsState(initial = "")
    
    var sosName by remember { mutableStateOf("") }
    var sosNumber by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()

    LaunchedEffect(savedSosName, savedSosNumber) {
        sosName = savedSosName
        sosNumber = savedSosNumber
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    NeumorphicBackButton(onClick = onBack)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBlueBG
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(DarkBlueBG)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxSize()
            ) {
                Text(
                    "Services", 
                    style = MaterialTheme.typography.titleMedium, 
                    color = AccentOrange
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SettingsActionButton(Icons.Default.Description, "Documents")
                    SettingsActionButton(Icons.Default.EventNote, "Plans")
                    SettingsActionButton(Icons.Default.Download, "Download")
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp), color = FieldBG)

                Text(
                    "General Settings", 
                    style = MaterialTheme.typography.titleMedium, 
                    color = AccentOrange
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Dark Mode", color = Color.White, fontSize = 18.sp)
                    NeumorphicSwitch(
                        checked = isDarkMode,
                        onCheckedChange = { newValue ->
                            scope.launch {
                                dataStore.saveDarkMode(newValue)
                            }
                        }
                    )
                }
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp), color = FieldBG)

                // SOS EMERGENCY SECTION
                Text(
                    "SOS Emergency Contact", 
                    style = MaterialTheme.typography.titleMedium, 
                    color = Color.Red
                )
                Spacer(modifier = Modifier.height(16.dp))

                TextField(
                    value = sosName,
                    onValueChange = { sosName = it },
                    placeholder = { Text("Contact Name (e.g. Dad)", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth().height(55.dp).clip(RoundedCornerShape(25.dp)),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = FieldBG,
                        unfocusedContainerColor = FieldBG,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                TextField(
                    value = sosNumber,
                    onValueChange = { sosNumber = it },
                    placeholder = { Text("Phone Number", color = Color.Gray) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().height(55.dp).clip(RoundedCornerShape(25.dp)),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = FieldBG,
                        unfocusedContainerColor = FieldBG,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        scope.launch {
                            dataStore.saveSOSContact(sosName, sosNumber)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("Save SOS Contact", fontWeight = FontWeight.Bold)
                }
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp), color = FieldBG)
                
                Text("About Pill Buddy", style = MaterialTheme.typography.titleMedium, color = AccentOrange)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Version 1.0.1", color = Color.Gray, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun SettingsActionButton(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(FieldBG, RoundedCornerShape(20.dp))
                .shadow(1.dp, RoundedCornerShape(20.dp))
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = MedPrimary, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Medium)
    }
}
