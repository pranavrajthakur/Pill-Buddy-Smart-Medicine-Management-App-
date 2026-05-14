package com.example.project

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.ui.theme.DarkBlueBG
import com.example.project.ui.theme.FieldBG
import com.example.project.ui.theme.AccentOrange
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicineScreen(
    existingMedicines: List<String>,
    onBack: () -> Unit, 
    onSave: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("Select Date") }
    var time by remember { mutableStateOf("Select Time") }
    var selectedType by remember { mutableStateOf("💊") }
    var stock by remember { mutableStateOf("") }
    var safetyInfo by remember { mutableStateOf("") }
    var isCheckingSafety by remember { mutableStateOf(false) }

    val types = listOf("💊", "🧪", "💉", "🧴", "🩹")
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Medicine", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = { NeumorphicBackButton(onClick = onBack) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBlueBG)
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
                    .verticalScroll(scrollState)
            ) {
                Text(text = "Medicine Details", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = AccentOrange)
                Spacer(modifier = Modifier.height(24.dp))

                TextField(
                    value = name,
                    onValueChange = { 
                        name = it
                        safetyInfo = "" 
                    },
                    placeholder = { Text("Enter Medicine Name...", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth().height(55.dp).clip(RoundedCornerShape(25.dp)),
                    colors = TextFieldDefaults.colors(focusedContainerColor = FieldBG, unfocusedContainerColor = FieldBG, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (name.isNotEmpty()) {
                            isCheckingSafety = true
                            scope.launch {
                                safetyInfo = if (existingMedicines.isEmpty()) {
                                    GeminiHelper.getHealthTip(name)
                                } else {
                                    GeminiHelper.checkInteraction(name, existingMedicines)
                                }
                                isCheckingSafety = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (name.isNotEmpty()) AccentOrange else FieldBG,
                        contentColor = if (name.isNotEmpty()) DarkBlueBG else Color.Gray
                    ),
                    shape = RoundedCornerShape(15.dp),
                    enabled = name.isNotEmpty() && !isCheckingSafety
                ) {
                    if (isCheckingSafety) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DarkBlueBG, strokeWidth = 2.dp)
                    } else {
                        Text("✨ Check Safety with AI", fontWeight = FontWeight.Bold)
                    }
                }

                if (safetyInfo.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = FieldBG.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(16.dp)) {
                            Text("🤖", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = safetyInfo,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextField(
                    value = stock,
                    onValueChange = { stock = it },
                    placeholder = { Text("Total Stock (e.g. 20)", color = Color.Gray) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().height(55.dp).clip(RoundedCornerShape(25.dp)),
                    colors = TextFieldDefaults.colors(focusedContainerColor = FieldBG, unfocusedContainerColor = FieldBG, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text("Select Type:", color = Color.White, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    types.forEach { type ->
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(if (selectedType == type) AccentOrange else FieldBG)
                                .clickable { selectedType = type },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(type, fontSize = 24.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            DatePickerDialog(context, { _, year, month, day -> 
                                // Proper padding for day and month
                                date = String.format("%02d/%02d/%04d", day, month + 1, year)
                            },
                                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
                        },
                        modifier = Modifier.weight(1f).height(55.dp),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FieldBG)
                    ) {
                        Text(if (date == "Select Date") "📅 Date" else date, color = Color.White, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            TimePickerDialog(context, { _, hour, minute -> 
                                time = String.format("%02d:%02d", hour, minute)
                            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
                        },
                        modifier = Modifier.weight(1f).height(55.dp),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FieldBG)
                    ) {
                        Text(if (time == "Select Time") "⏰ Time" else time, color = Color.White, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = {
                        if (name.isNotEmpty() && date != "Select Date" && time != "Select Time") {
                            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                            try {
                                val dateObj = sdf.parse("$date $time")
                                if (dateObj != null) {
                                    setAlarm(context, dateObj.time)
                                }
                            } catch (e: Exception) { e.printStackTrace() }
                            onSave(name, "$date $time", selectedType, stock)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(55.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                    enabled = name.isNotBlank() && date != "Select Date" && time != "Select Time"
                ) {
                    Text("Save Medicine", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkBlueBG)
                }
            }
        }
    }
}
