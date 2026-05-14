package com.example.project

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.project.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// Model for Medicine
data class Medicine(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val time: String, // format: "dd/MM/yyyy HH:mm"
    val type: String = "💊",
    val isTaken: Boolean = false,
    val stock: Int = 10,
    val takenTime: String = ""
)

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val dataStore = remember { DataStoreManager(context) }
    var currentScreen by remember { mutableStateOf("home") }
    val scope = rememberCoroutineScope()
    
    // Data States
    val rawMedicineData by dataStore.medicineListFlow.collectAsState(initial = "")
    val sosNumber by dataStore.sosNumberFlow.collectAsState(initial = "")
    val userName by dataStore.userNameFlow.collectAsState(initial = "Lina")
    val profileImageUri by dataStore.profileImageUriFlow.collectAsState(initial = "")
    val userMood by dataStore.userMoodFlow.collectAsState(initial = "😊")
    
    // Health Tracker Data
    val heartRate by dataStore.heartRateFlow.collectAsState(initial = "72 bpm")
    val waterIntake by dataStore.waterIntakeFlow.collectAsState(initial = "2.1 L")
    val stepsCount by dataStore.stepsCountFlow.collectAsState(initial = "6,400")
    val sleepHours by dataStore.sleepHoursFlow.collectAsState(initial = "7h 15m")

    val medicineList = remember(rawMedicineData) {
        if (rawMedicineData.isNotBlank()) {
            rawMedicineData.split("|").filter { it.contains(",") }.mapNotNull {
                try {
                    val parts = it.split(",")
                    Medicine(
                        name = parts[0], 
                        time = parts[1],
                        id = if (parts.size > 2) parts[2] else UUID.randomUUID().toString(),
                        type = if (parts.size > 3) parts[3] else "💊",
                        isTaken = if (parts.size > 4) parts[4].toBoolean() else false,
                        stock = if (parts.size > 5) (parts[5].toIntOrNull() ?: 10) else 10,
                        takenTime = if (parts.size > 6) parts[6] else ""
                    )
                } catch (e: Exception) { null }
            }
        } else emptyList()
    }

    var showNameDialog by remember { mutableStateOf(false) }
    var tempName by remember { mutableStateOf("") }
    var showHealthDialog by remember { mutableStateOf<String?>(null) }
    var healthEditValue by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch { dataStore.saveUserData(userName, it.toString()) }
        }
    }

    val saveToDataStore: (List<Medicine>) -> Unit = { list ->
        val finalData = list.joinToString("|") { 
            // Sanitize name to prevent CSV corruption
            val safeName = it.name.replace(",", " ").replace("|", " ")
            "$safeName,${it.time},${it.id},${it.type},${it.isTaken},${it.stock},${it.takenTime}" 
        }
        scope.launch(Dispatchers.IO) { dataStore.saveMedicineList(finalData) }
    }

    // Dialogs
    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Update Name") },
            text = { OutlinedTextField(value = tempName, onValueChange = { tempName = it }, singleLine = true) },
            confirmButton = { TextButton(onClick = { if (tempName.isNotBlank()) { scope.launch { dataStore.saveUserData(tempName, profileImageUri); showNameDialog = false } } }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showNameDialog = false }) { Text("Cancel") } }
        )
    }

    if (showHealthDialog != null) {
        AlertDialog(
            onDismissRequest = { showHealthDialog = null },
            title = { Text("Update $showHealthDialog") },
            text = { OutlinedTextField(value = healthEditValue, onValueChange = { healthEditValue = it }, singleLine = true) },
            confirmButton = { TextButton(onClick = {
                scope.launch {
                    when (showHealthDialog) {
                        "Heart" -> dataStore.saveHealthData(healthEditValue, waterIntake, stepsCount, sleepHours)
                        "Water" -> dataStore.saveHealthData(heartRate, healthEditValue, stepsCount, sleepHours)
                        "Steps" -> dataStore.saveHealthData(heartRate, waterIntake, healthEditValue, sleepHours)
                        "Sleep" -> dataStore.saveHealthData(heartRate, waterIntake, stepsCount, healthEditValue)
                    }
                    showHealthDialog = null
                }
            }) { Text("Update") } },
            dismissButton = { TextButton(onClick = { showHealthDialog = null }) { Text("Cancel") } }
        )
    }

    Scaffold(
        bottomBar = { if (currentScreen == "home") CustomBottomNav(currentScreen) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); currentScreen = it } },
        containerColor = MedBackground
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (currentScreen) {
                "home" -> MainDashboard(
                    medicineList = medicineList,
                    userName = userName,
                    profileImageUri = profileImageUri,
                    userMood = userMood,
                    heartRate = heartRate,
                    waterIntake = waterIntake,
                    stepsCount = stepsCount,
                    sleepHours = sleepHours,
                    onProfileClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); imagePickerLauncher.launch("image/*") },
                    onNameClick = { tempName = userName; showNameDialog = true },
                    onHealthClick = { type, currentVal -> showHealthDialog = type; healthEditValue = currentVal },
                    onTake = { med ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val currentTime = SimpleDateFormat("HH:mm", Locale.US).format(Date())
                        saveToDataStore(medicineList.map { if (it.id == med.id) it.copy(isTaken = true, stock = (it.stock - 1).coerceAtLeast(0), takenTime = currentTime) else it })
                    },
                    onDelete = { med ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        saveToDataStore(medicineList.filter { it.id != med.id })
                    },
                    onSOS = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        SOSHelper.sendSOS(context, sosNumber, "EMERGENCY! I need help.") 
                    },
                    onFeatureClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        currentScreen = it 
                    },
                    onMoodSelect = { mood -> 
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch { dataStore.saveMood(mood) } 
                    }
                )
                "add" -> AddMedicineScreen(
                    existingMedicines = medicineList.map { it.name },
                    onBack = { currentScreen = "home" },
                    onSave = { name, time, type, stock ->
                        val newMed = Medicine(
                            name = name,
                            time = time,
                            type = type,
                            stock = stock.toIntOrNull() ?: 10
                        )
                        saveToDataStore(medicineList + newMed)
                        currentScreen = "home"
                    }
                )
                "chat" -> ChatScreen(onBack = { currentScreen = "home" })
                "settings" -> SettingsScreen(onBack = { currentScreen = "home" })
                "scanner" -> MedicineScannerScreen(onBack = { currentScreen = "home" })
                "refill" -> StockRefillScreen(medicineList, onBack = { currentScreen = "home" })
                "maps" -> NearbyPlacesScreen(onBack = { currentScreen = "home" })
            }
        }
    }
}

@Composable
fun MainDashboard(
    medicineList: List<Medicine>,
    userName: String,
    profileImageUri: String,
    userMood: String,
    heartRate: String,
    waterIntake: String,
    stepsCount: String,
    sleepHours: String,
    onProfileClick: () -> Unit,
    onNameClick: () -> Unit,
    onHealthClick: (String, String) -> Unit,
    onTake: (Medicine) -> Unit,
    onDelete: (Medicine) -> Unit,
    onSOS: () -> Unit,
    onFeatureClick: (String) -> Unit,
    onMoodSelect: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf("Today") }
    val tabs = listOf("Today", "Upcoming", "History")
    val haptic = LocalHapticFeedback.current
    
    val todayDate = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.US)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        item { HomeHeader(userName, profileImageUri, onProfileClick, onNameClick) }
        item { Box(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) { HealthInsightCard() } }
        item { MoodHub(userMood, onMoodSelect) }
        
        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                Text("Smart Actions", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = MedTextMain)
                Spacer(modifier = Modifier.height(16.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    item { FeatureItem(Icons.Default.QrCodeScanner, "Scan") { onFeatureClick("scanner") } }
                    item { FeatureItem(Icons.Default.Inventory, "Refill") { onFeatureClick("refill") } }
                    item { FeatureItem(Icons.Default.Map, "Nearby") { onFeatureClick("maps") } }
                    item { FeatureItem(Icons.Default.Description, "Reports") { } }
                }
            }
        }

        item { 
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text("Schedule", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MedTextMain)
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalCalendar()
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                tabs.forEach { tab ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { 
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedTab = tab 
                    }) {
                        Text(text = tab, fontSize = 16.sp, fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal, color = if (selectedTab == tab) MedPrimary else MedTextSecondary)
                        if (selectedTab == tab) Box(modifier = Modifier.padding(top = 4.dp).size(20.dp, 3.dp).background(MedPrimary, RoundedCornerShape(2.dp)))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        when (selectedTab) {
            "Today" -> {
                val todayList = medicineList.filter { it.time.startsWith(todayDate) }.sortedBy { it.time }
                item { 
                    if (todayList.isNotEmpty()) {
                        AnimatedEntranceWrapper(index = 0) {
                            Box(modifier = Modifier.padding(horizontal = 24.dp)) { 
                                DailyProgressCard(todayList.count { it.isTaken }, todayList.size) 
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp)) 
                }
                if (todayList.isEmpty()) item { EmptyState("Relax! No doses for today.", "☀️") }
                else {
                    item {
                        LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) { 
                            itemsIndexed(todayList) { index, medicine ->
                                AnimatedEntranceWrapper(index = index) {
                                    MedicineCard(medicine, onTake, onDelete) 
                                }
                            } 
                        }
                    }
                }
            }
            "Upcoming" -> {
                val upcoming = medicineList.filter { 
                    try { 
                        val medDate = sdf.parse(it.time.split(" ")[0])
                        val today = sdf.parse(todayDate)
                        medDate != null && today != null && medDate.after(today)
                    } catch (e: Exception) { false } 
                }.groupBy { it.time.split(" ")[0] }.toSortedMap()

                if (upcoming.isEmpty()) item { EmptyState("No upcoming reminders.", "📅") }
                else {
                    upcoming.forEach { (date, meds) ->
                        item { Text(date, modifier = Modifier.padding(start = 24.dp, top = 8.dp, bottom = 8.dp), fontWeight = FontWeight.Bold, color = MedPrimary, fontSize = 14.sp) }
                        item { 
                            LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) { 
                                itemsIndexed(meds) { index, medicine ->
                                    AnimatedEntranceWrapper(index = index) {
                                        MedicineCard(medicine, onTake, onDelete) 
                                    }
                                } 
                            } 
                        }
                    }
                }
            }
            "History" -> {
                val historyList = medicineList.filter { it.isTaken }.sortedByDescending { it.time }
                item { if (historyList.isNotEmpty()) Box(modifier = Modifier.padding(horizontal = 24.dp)) { SummaryCard(historyList.size) } }
                if (historyList.isEmpty()) item { EmptyState("Log your first dose to see history.", "📜") }
                else itemsIndexed(historyList) { index, it ->
                    AnimatedEntranceWrapper(index = index) {
                        MedicineListItem(it, onDelete)
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp)) {
                Text("Health Metrics", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MedTextMain)
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AnimatedEntranceWrapper(index = 0) { HealthCard(Modifier.weight(1f), "Heart", heartRate, Icons.Default.Favorite, MedAccentRed) { onHealthClick("Heart", heartRate) } }
                    AnimatedEntranceWrapper(index = 1) { HealthCard(Modifier.weight(1f), "Water", waterIntake, Icons.Default.WaterDrop, Color(0xFF3B82F6)) { onHealthClick("Water", waterIntake) } }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AnimatedEntranceWrapper(index = 2) { HealthCard(Modifier.weight(1f), "Steps", stepsCount, Icons.AutoMirrored.Filled.DirectionsWalk, Color(0xFF10B981)) { onHealthClick("Steps", stepsCount) } }
                    AnimatedEntranceWrapper(index = 3) { HealthCard(Modifier.weight(1f), "Sleep", sleepHours, Icons.Default.Bedtime, Color(0xFF8B5CF6)) { onHealthClick("Sleep", sleepHours) } }
                }
                Spacer(modifier = Modifier.height(24.dp))
                AnimatedEntranceWrapper(index = 4) { PremiumSOSButton(onClick = onSOS) }
            }
        }
    }
}

@Composable
fun AnimatedEntranceWrapper(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(index * 100L); visible = true }
    AnimatedVisibility(visible = visible, enter = slideInVertically(initialOffsetY = { 50 }) + fadeIn(animationSpec = tween(durationMillis = 500))) { content() }
}

@Composable
fun HealthInsightCard() {
    val haptic = LocalHapticFeedback.current
    val tips = listOf("Stay hydrated!", "A 10-min walk after lunch improves digestion.", "Consistency is key!", "Aim for 7+ hours of sleep tonight.", "Heart rate is looking stable.")
    val tip = remember { tips.random() }
    Card(modifier = Modifier.fillMaxWidth().clickable { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }.shadow(12.dp, RoundedCornerShape(24.dp), spotColor = MedPrimary.copy(0.4f)), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
        Box(modifier = Modifier.background(Brush.horizontalGradient(listOf(MedPrimary, Color(0xFF8B5CF6)))).border(1.dp, Color.White.copy(0.2f), RoundedCornerShape(24.dp)).padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(48.dp).background(Color.White.copy(0.2f), CircleShape).border(1.dp, Color.White.copy(0.3f), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.AutoAwesome, null, tint = Color.White) }
                Spacer(modifier = Modifier.width(16.dp))
                Column { Text("Daily Insight", color = Color.White.copy(0.8f), fontSize = 12.sp, fontWeight = FontWeight.Medium); Text(tip, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun HomeHeader(userName: String, profileImageUri: String, onProfileClick: () -> Unit, onNameClick: () -> Unit) {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Good Morning,"
            in 12..17 -> "Good Afternoon,"
            else -> "Good Evening,"
        }
    }
    Row(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
            Text(greeting, color = MedTextSecondary, fontSize = 16.sp)
            Text(text = userName, color = MedTextMain, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clickable { onNameClick() })
        }
        Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(Color.White).shadow(4.dp, CircleShape).clickable { onProfileClick() }, contentAlignment = Alignment.Center) {
            if (profileImageUri.isNotEmpty()) Image(rememberAsyncImagePainter(profileImageUri), null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else Icon(Icons.Default.Person, null, tint = MedPrimary, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun HealthCard(modifier: Modifier, title: String, value: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    Card(modifier = modifier.clickable { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick() }.shadow(8.dp, RoundedCornerShape(20.dp), spotColor = color.copy(0.2f)), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(modifier = Modifier.size(40.dp).background(color.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) { Icon(icon, null, tint = color, modifier = Modifier.size(20.dp)) }
            Spacer(modifier = Modifier.height(12.dp)); Text(title, color = MedTextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium); Text(value, color = MedTextMain, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable fun EmptyState(msg: String, emoji: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 56.sp); Spacer(modifier = Modifier.height(12.dp)); Text(msg, color = MedTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable fun MedicineListItem(medicine: Medicine, onDelete: (Medicine) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(45.dp).background(MedSecondary.copy(0.4f), CircleShape), contentAlignment = Alignment.Center) { Text(medicine.type, fontSize = 20.sp) }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(medicine.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Taken at ${medicine.takenTime}", color = MedAccentGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            IconButton(onClick = { onDelete(medicine) }) { Icon(Icons.Default.Delete, null, tint = MedAccentRed.copy(0.6f), modifier = Modifier.size(22.dp)) }
            Icon(Icons.Default.CheckCircle, null, tint = MedAccentGreen)
        }
    }
}

@Composable fun MoodHub(currentMood: String, onMoodSelect: (String) -> Unit) {
    val moods = listOf("😊", "😔", "🤒", "😴", "😠", "🥳")
    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
        Text("Mood Hub", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MedTextMain)
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            moods.forEach { mood ->
                val isSelected = currentMood == mood
                Box(modifier = Modifier.size(45.dp).clip(CircleShape).background(if (isSelected) MedPrimary.copy(0.2f) else Color.White).shadow(if (isSelected) 0.dp else 1.dp, CircleShape).clickable { onMoodSelect(mood) }, contentAlignment = Alignment.Center) { Text(mood, fontSize = 24.sp) }
            }
        }
    }
}

@Composable fun CustomBottomNav(cur: String, onS: (String) -> Unit) {
    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp, modifier = Modifier.clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)).shadow(12.dp)) {
        listOf(Triple("home", Icons.Default.Home, "Home"), Triple("chat", Icons.AutoMirrored.Filled.Chat, "Chat"), Triple("add", Icons.Default.Add, "Add"), Triple("settings", Icons.Default.Settings, "Setup")).forEach { (s, i, l) ->
            NavigationBarItem(selected = cur == s, onClick = { onS(s) }, icon = { Icon(i, l) }, label = { Text(l, fontSize = 10.sp, fontWeight = FontWeight.Medium) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = MedPrimary, selectedTextColor = MedPrimary, indicatorColor = MedSecondary))
        }
    }
}

@Composable fun FeatureItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Box(modifier = Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(Color.White).shadow(4.dp, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) { Icon(icon, label, tint = MedPrimary, modifier = Modifier.size(30.dp)) }
        Spacer(modifier = Modifier.height(8.dp)); Text(label, fontSize = 12.sp, color = MedTextMain, fontWeight = FontWeight.Medium)
    }
}

@Composable fun HorizontalCalendar() {
    val days = (0..6).map { val d = Calendar.getInstance(); d.add(Calendar.DAY_OF_YEAR, it - d.get(Calendar.DAY_OF_WEEK) + 1); d }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        days.forEach { date ->
            val isT = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(date.time) == SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(if (isT) MedPrimary else Color.White).shadow(if(isT) 8.dp else 1.dp).padding(vertical = 12.dp, horizontal = 12.dp)) {
                Text(SimpleDateFormat("EEE", Locale.US).format(date.time).take(1), color = if (isT) Color.White else MedTextSecondary, fontSize = 12.sp)
                Text(date.get(Calendar.DAY_OF_MONTH).toString(), color = if (isT) Color.White else MedTextMain, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable fun MedicineCard(m: Medicine, onT: (Medicine) -> Unit, onDelete: (Medicine) -> Unit) {
    Card(modifier = Modifier.width(165.dp).shadow(4.dp, RoundedCornerShape(24.dp), spotColor = MedPrimary.copy(0.1f)), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = if (m.isTaken) MedSecondary.copy(0.3f) else Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(42.dp).background(if (m.isTaken) Color.White else MedSecondary, CircleShape), contentAlignment = Alignment.Center) { Text(m.type, fontSize = 20.sp) }
                IconButton(onClick = { onDelete(m) }, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Delete, null, tint = MedAccentRed.copy(0.6f), modifier = Modifier.size(20.dp)) }
            }
            Spacer(modifier = Modifier.height(14.dp)); Text(m.name, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, maxLines = 1); Text(m.time.split(" ")[1], fontSize = 13.sp, color = MedTextSecondary)
            Spacer(modifier = Modifier.height(18.dp))
            if (m.isTaken) Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.CheckCircle, null, tint = MedAccentGreen, modifier = Modifier.size(16.dp)); Spacer(modifier = Modifier.width(4.dp)); Text("Done", color = MedAccentGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            else Button(onClick = { onT(m) }, modifier = Modifier.fillMaxWidth().height(40.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = MedPrimary)) { Text("Take Now", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable fun PremiumSOSButton(onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(64.dp).shadow(12.dp, RoundedCornerShape(22.dp), spotColor = MedAccentRed.copy(0.5f)), colors = ButtonDefaults.buttonColors(containerColor = MedAccentRed), shape = RoundedCornerShape(22.dp)) {
        Icon(Icons.Default.Emergency, null, modifier = Modifier.size(28.dp)); Spacer(modifier = Modifier.width(12.dp)); Text("EMERGENCY SOS", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
    }
}

@Composable fun DailyProgressCard(taken: Int, total: Int) {
    val p = if (total > 0) taken.toFloat() / total else 0f
    val animatedP by animateFloatAsState(targetValue = p, label = "")
    Card(modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(26.dp)), shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(modifier = Modifier.padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Today's Progress", fontWeight = FontWeight.Bold, color = MedPrimary, fontSize = 17.sp)
                Text("$taken of $total medications taken", fontSize = 14.sp, color = MedTextSecondary)
                Spacer(modifier = Modifier.height(14.dp)); LinearProgressIndicator(progress = { animatedP }, modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape), color = MedPrimary, trackColor = MedSecondary)
            }
            Spacer(modifier = Modifier.width(20.dp)); Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(progress = { 1f }, modifier = Modifier.size(54.dp), color = MedSecondary, strokeWidth = 5.dp)
                CircularProgressIndicator(progress = { animatedP }, modifier = Modifier.size(54.dp), color = MedPrimary, strokeWidth = 5.dp)
                Text("${(p * 100).toInt()}%", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = MedPrimary)
            }
        }
    }
}

@Composable fun SummaryCard(t: Int) {
    Card(modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(24.dp)), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(50.dp).background(MedAccentGreen.copy(0.15f), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Celebration, null, tint = MedAccentGreen) }
            Spacer(modifier = Modifier.width(18.dp)); Column { Text("Keep it up!", fontWeight = FontWeight.Bold, color = MedAccentGreen, fontSize = 17.sp); Text("You've successfully taken $t doses.", fontSize = 14.sp, color = MedTextSecondary) }
        }
    }
}
