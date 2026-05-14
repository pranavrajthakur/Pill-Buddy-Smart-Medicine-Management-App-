package com.example.project

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.ui.theme.*
import kotlinx.coroutines.launch
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineScannerScreen(onBack: () -> Unit) {
    var scannerResult by remember { mutableStateOf("") }
    var isScanning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            isScanning = true
            scope.launch {
                // In a real app, we'd send the image bytes to Gemini. 
                // Simulating analysis result
                scannerResult = GeminiHelper.getHealthTip("Analysis of medicine packaging... This appears to be Paracetamol 500mg. It is used for pain relief and reducing fever.")
                isScanning = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Medicine Scanner", color = Color.White) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MedPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().background(MedBackground).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(80.dp), tint = MedPrimary)
            Spacer(modifier = Modifier.height(24.dp))
            Text("Scan your medicine to know its details", fontSize = 16.sp, color = MedTextSecondary)
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = { imagePicker.launch("image/*") },
                modifier = Modifier.fillMaxWidth().height(55.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MedPrimary),
                shape = RoundedCornerShape(15.dp)
            ) {
                if (isScanning) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("Pick Image from Gallery", fontWeight = FontWeight.Bold)
            }

            if (scannerResult.isNotEmpty()) {
                Card(
                    modifier = Modifier.padding(top = 32.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Analysis Result", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MedPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(scannerResult, color = MedTextMain, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockRefillScreen(medicines: List<Medicine>, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stock & Refill", color = Color.White) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MedPrimary)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().background(MedBackground),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Medicine Inventory", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MedTextMain)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(medicines) { med ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(med.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Current Stock: ${med.stock}", color = if(med.stock <= 2) Color.Red else MedTextSecondary)
                        }
                        if (med.stock <= 2) {
                            Button(
                                onClick = { },
                                colors = ButtonDefaults.buttonColors(containerColor = MedPrimary.copy(0.1f)),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Text("Refill Now", color = MedPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        } else {
                            Text("OK", color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            
            if (medicines.any { it.stock <= 2 }) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, null, tint = Color.Red)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Reminder: Low Stock! Order soon to avoid missing doses.", color = Color.Red, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

data class MapPlace(val name: String, val location: LatLng, val type: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyPlacesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var filterType by remember { mutableStateOf("hospital") }
    
    // Starting coordinates (Mumbai as example)
    val mumbai = LatLng(19.0760, 72.8777)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(mumbai, 14f)
    }

    val places = remember(filterType) {
        if (filterType == "hospital") {
            listOf(
                MapPlace("City General Hospital", LatLng(19.080, 72.880), "hospital"),
                MapPlace("Seven Hills Hospital", LatLng(19.114, 72.878), "hospital"),
                MapPlace("Lilavati Hospital", LatLng(19.051, 72.828), "hospital")
            )
        } else {
            listOf(
                MapPlace("Apollo Pharmacy", LatLng(19.070, 72.870), "pharmacy"),
                MapPlace("Wellness Forever", LatLng(19.085, 72.865), "pharmacy"),
                MapPlace("Noble Plus Pharmacy", LatLng(19.065, 72.890), "pharmacy")
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nearby Healthcare", color = Color.White) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MedPrimary)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(myLocationButtonEnabled = true),
                properties = MapProperties(isMyLocationEnabled = false) // Real apps request permission first
            ) {
                places.forEach { place ->
                    Marker(
                        state = MarkerState(position = place.location),
                        title = place.name,
                        snippet = "Click to navigate",
                        onInfoWindowClick = {
                            val uri = Uri.parse("google.navigation:q=${place.location.latitude},${place.location.longitude}")
                            val intent = Intent(Intent.ACTION_VIEW, uri)
                            intent.setPackage("com.google.android.apps.maps")
                            context.startActivity(intent)
                        }
                    )
                }
            }
            
            Column(modifier = Modifier.background(Color.White).padding(20.dp).fillMaxWidth()) {
                Text("Search For:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { filterType = "hospital" },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (filterType == "hospital") MedPrimary else MedSecondary,
                            contentColor = if (filterType == "hospital") Color.White else MedPrimary
                        )
                    ) {
                        Icon(Icons.Default.LocalHospital, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Hospitals")
                    }
                    Button(
                        onClick = { filterType = "pharmacy" },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (filterType == "pharmacy") MedPrimary else MedSecondary,
                            contentColor = if (filterType == "pharmacy") Color.White else MedPrimary
                        )
                    ) {
                        Icon(Icons.Default.Storefront, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pharmacy")
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Text("Tip: Click on a marker to see name and navigate via Google Maps.", fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}
