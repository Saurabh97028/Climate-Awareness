package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PreferencesManager
import com.example.service.NotificationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    prefs: PreferencesManager,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val notificationHelper = remember { NotificationHelper(context) }

    var notifyFact by remember { mutableStateOf(prefs.notifyDailyFact) }
    var notifyTip by remember { mutableStateOf(prefs.notifyDailyTip) }

    var alertStatusMessage by remember { mutableStateOf<String?>(null) }
    var showCustomAlertDialog by remember { mutableStateOf(false) }

    // Admin Authentication State
    var isAdminUnlocked by remember { mutableStateOf(prefs.isAdminUnlocked) }
    var adminPinInput by remember { mutableStateOf("") }
    var adminPinError by remember { mutableStateOf<String?>(null) }

    // Custom Alert Form States
    var customAlertTitle by remember { mutableStateOf("Heavy Rain & Waterlogging Alert") }
    var customAlertMessage by remember { mutableStateOf("Heavy rainfall (>75mm) recorded in the region. Low-lying areas on alert. Stay safe.") }
    var customAlertSeverity by remember { mutableStateOf("RED (CRITICAL)") }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notification & Alert Center") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Admin Emergency Broadcast Section (Exclusive to Administrator)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isAdminUnlocked)
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                    else
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (isAdminUnlocked) Icons.Default.Campaign else Icons.Default.Security,
                                contentDescription = null,
                                tint = if (isAdminUnlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isAdminUnlocked) "Admin Emergency Alert Dispatcher" else "Restricted Admin Dispatcher",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isAdminUnlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Text(
                                    text = if (isAdminUnlocked)
                                        "Authorized Administrator Access Active"
                                    else
                                        "Restricted to Authorized Administrator",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }

                        if (isAdminUnlocked) {
                            IconButton(
                                onClick = {
                                    isAdminUnlocked = false
                                    prefs.isAdminUnlocked = false
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Lock Console",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    if (!isAdminUnlocked) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Emergency siren broadcasting and live disaster notification push are restricted. Enter Admin PIN to unlock the dispatcher controls.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = adminPinInput,
                                onValueChange = {
                                    adminPinInput = it
                                    adminPinError = null
                                },
                                label = { Text("Admin PIN") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                isError = adminPinError != null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val validPins = listOf("2026", "1234", "admin")
                                    if (validPins.contains(adminPinInput.trim().lowercase())) {
                                        isAdminUnlocked = true
                                        prefs.isAdminUnlocked = true
                                        adminPinError = null
                                        adminPinInput = ""
                                    } else {
                                        adminPinError = "Incorrect PIN"
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Unlock")
                            }
                        }

                        if (adminPinError != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = adminPinError ?: "",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.error)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "1-TAP EMERGENCY PRESET BROADCASTS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.error,
                                letterSpacing = 1.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Preset 1: Heavy Rain Alert
                        AdminPresetAlertButton(
                            icon = Icons.Default.Thunderstorm,
                            title = "⛈️ Heavy Rain & Flood Alert",
                            subtitle = "Continuous downpour (>75mm), waterlogging risk. Avoid low routes.",
                            tint = Color(0xFF0288D1),
                            onClick = {
                                notificationHelper.sendEmergencyAlert(
                                    title = "Heavy Rain & Flood Advisory",
                                    message = "Heavy rainfall (>75mm) recorded in the area. Waterlogging warning issued for low-lying zones. Avoid travel if possible."
                                )
                                alertStatusMessage = "🚨 Heavy Rain Alert broadcasted to Notification Tray!"
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Preset 2: Heatwave Warning
                        AdminPresetAlertButton(
                            icon = Icons.Default.LocalFireDepartment,
                            title = "🔥 Extreme Heatwave Warning",
                            subtitle = "Temperature exceeding 42°C. High dehydration risk, stay indoors.",
                            tint = Color(0xFFD84315),
                            onClick = {
                                notificationHelper.sendEmergencyAlert(
                                    title = "Extreme Heatwave Warning (42°C+)",
                                    message = "Severe heatwave condition active. Limit direct sun exposure between 11 AM - 4 PM and maintain hydration."
                                )
                                alertStatusMessage = "🚨 Heatwave Warning broadcasted to Notification Tray!"
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Preset 3: Cyclone & Severe Storm
                        AdminPresetAlertButton(
                            icon = Icons.Default.Air,
                            title = "🌪️ Cyclone / Severe Wind Warning",
                            subtitle = "Wind gusts >80 km/h detected. Stay sheltered indoors.",
                            tint = Color(0xFF455A64),
                            onClick = {
                                notificationHelper.sendEmergencyAlert(
                                    title = "Severe Cyclone & Wind Gust Alert",
                                    message = "High velocity wind gusts (>80 km/h) and heavy lightning detected. Take shelter inside sturdy buildings."
                                )
                                alertStatusMessage = "🚨 Cyclone Alert broadcasted to Notification Tray!"
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Preset 4: Hazardous AQI
                        AdminPresetAlertButton(
                            icon = Icons.Default.Warning,
                            title = "⚡ Hazardous AQI & Smog Alert",
                            subtitle = "AQI >300 (Severe). Wear N95 masks, avoid outdoor workouts.",
                            tint = Color(0xFF6A1B9A),
                            onClick = {
                                notificationHelper.sendEmergencyAlert(
                                    title = "Hazardous Air Quality Index Alert (AQI >300)",
                                    message = "Severe smog and elevated particulate levels. Sensitive groups and children advised to remain indoors."
                                )
                                alertStatusMessage = "🚨 AQI Emergency Alert broadcasted to Notification Tray!"
                            }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Custom Alert Broadcast Button
                        Button(
                            onClick = { showCustomAlertDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "✍️ Compose Custom Admin Alert",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            if (alertStatusMessage != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = alertStatusMessage ?: "",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Daily Automated Climate Feeds",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Receive scheduled daily educational facts and eco tips.",
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Daily Fact Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Daily Climate Fact", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
                                Text("Receive an interesting daily fact", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            }
                        }

                        Switch(
                            checked = notifyFact,
                            onCheckedChange = {
                                notifyFact = it
                                prefs.notifyDailyFact = it
                            }
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Daily Tip Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Eco, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Daily Green Tip", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
                                Text("Receive practical daily eco actions", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            }
                        }

                        Switch(
                            checked = notifyTip,
                            onCheckedChange = {
                                notifyTip = it
                                prefs.notifyDailyTip = it
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Standard Notification Tests",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        notificationHelper.sendTestFactNotification()
                        alertStatusMessage = "Climate Fact posted to notification tray!"
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Test Fact")
                }

                OutlinedButton(
                    onClick = {
                        notificationHelper.sendTestTipNotification()
                        alertStatusMessage = "Green Tip posted to notification tray!"
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Eco, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Test Tip")
                }
            }
        }
    }

    // Custom Alert Modal Dialog
    if (showCustomAlertDialog) {
        AlertDialog(
            onDismissRequest = { showCustomAlertDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Admin Emergency Broadcast", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Broadcast an urgent alert message directly to users' notification bar.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = customAlertTitle,
                        onValueChange = { customAlertTitle = it },
                        label = { Text("Alert Title / Headline") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = customAlertMessage,
                        onValueChange = { customAlertMessage = it },
                        label = { Text("Detailed Alert Advisory") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Severity Level:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("RED (CRITICAL)", "ORANGE (WARN)", "YELLOW (ADVISORY)").forEach { level ->
                            FilterChip(
                                selected = customAlertSeverity == level,
                                onClick = { customAlertSeverity = level },
                                label = { Text(level, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customAlertTitle.isNotBlank() && customAlertMessage.isNotBlank()) {
                            notificationHelper.sendEmergencyAlert(
                                title = "$customAlertSeverity: $customAlertTitle",
                                message = customAlertMessage
                            )
                            alertStatusMessage = "🚨 Custom Alert '$customAlertTitle' broadcasted successfully!"
                            showCustomAlertDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Broadcast Alert Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomAlertDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AdminPresetAlertButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tint.copy(alpha = 0.15f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    text = "SEND",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 10.sp
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

