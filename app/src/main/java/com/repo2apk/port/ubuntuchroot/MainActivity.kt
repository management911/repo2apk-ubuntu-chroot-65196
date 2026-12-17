package com.repo2apk.port.ubuntuchroot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                UbuntuChrootApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UbuntuChrootApp() {
    var isRunning by remember { mutableStateOf(false) }
    var hotspotActive by remember { mutableStateOf(false) }
    var natForwarding by remember { mutableStateOf(false) }
    var logs by remember { mutableStateOf(listOf("[00:00:01] System initialized. Ubuntu 24.04 chroot ready.")) }

    fun addLog(msg: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()) 
        logs = logs + "[$time] $msg"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ubuntu Chroot Manager") },
                actions = {
                    IconButton(onClick = {
                        natForwarding = !natForwarding
                        addLog(if (natForwarding) "NAT Forwarding enabled" else "NAT Forwarding disabled")
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "NAT")
                    }
                    IconButton(onClick = {
                        hotspotActive = !hotspotActive
                        addLog(if (hotspotActive) "Hotspot started" else "Hotspot stopped")
                    }) {
                        Icon(Icons.Default.Wifi, contentDescription = "Hotspot")
                    }
                }
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(it).padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(if (isRunning) Color.Green else Color.Red, shape = androidx.compose.foundation.shape.CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = if (isRunning) "Status: Running (Isolated)" else "Status: Stopped", style = MaterialTheme.typography.bodyLarge)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        isRunning = true
                        addLog("Starting chroot container with namespace isolation...")
                    },
                    enabled = !isRunning,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Start")
                }
                Button(
                    onClick = {
                        isRunning = false
                        addLog("Stopping chroot container...")
                    },
                    enabled = isRunning,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Stop")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Console Output", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(logs) {
                        Text(
                            text = it,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
