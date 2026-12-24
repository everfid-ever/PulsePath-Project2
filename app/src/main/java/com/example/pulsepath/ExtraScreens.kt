package com.example.pulsepath

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.DateFormat
import java.util.Date
import kotlin.math.sqrt

@Composable
private fun ExtraPage(title: String, subtitle: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("‹  Home") }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        content()
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun InfoCard(title: String, body: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Card(modifier = modifier, shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = colors.primary, fontWeight = FontWeight.SemiBold)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
        }
    }
}

private data class WeatherData(val temperature: Double, val humidity: Int, val observedAt: String)

@Composable
fun WeatherScreen(onBack: () -> Unit) {
    var weather by remember { mutableStateOf<WeatherData?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    fun refresh() {
        loading = true
        error = null
        scope.launch {
            try {
                weather = withContext(Dispatchers.IO) {
                    val connection = URL("https://api.open-meteo.com/v1/forecast?latitude=3.139&longitude=101.6869&current=temperature_2m,relative_humidity_2m&timezone=auto")
                        .openConnection() as HttpURLConnection
                    try {
                        connection.connectTimeout = 10000
                        connection.readTimeout = 10000
                        check(connection.responseCode == 200) { "HTTP " + connection.responseCode }
                        val current = JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).getJSONObject("current")
                        WeatherData(current.getDouble("temperature_2m"), current.getInt("relative_humidity_2m"), current.getString("time"))
                    } finally { connection.disconnect() }
                }
            } catch (e: Exception) {
                error = "Could not load weather. Check your connection and try again."
            } finally { loading = false }
        }
    }
    LaunchedEffect(Unit) { refresh() }
    ExtraPage("Outdoor weather", "Live conditions for planning your day", onBack) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = colors.primary)) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("☀  KUALA LUMPUR", color = colors.onPrimary.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
                if (weather != null) {
                    Text("%.1f°C".format(weather!!.temperature), color = colors.onPrimary, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                    Text("Relative humidity  " + weather!!.humidity + "%", color = colors.onPrimary, style = MaterialTheme.typography.titleMedium)
                    Text("Observed: " + weather!!.observedAt.replace('T', ' '), color = colors.onPrimary.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                } else {
                    Text(if (loading) "Loading conditions…" else "Weather unavailable", color = colors.onPrimary, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
        if (weather != null) {
            val tip = if (weather!!.temperature >= 30) "It's warm outside. Bring water and take breaks in the shade." else "Bring water along when you head out."
            InfoCard("OUTDOOR REMINDER", tip, Modifier.fillMaxWidth())
        }
        if (error != null) Text(error!!, color = colors.error, style = MaterialTheme.typography.bodyMedium)
        Text("Source: Open-Meteo · fixed Kuala Lumpur location", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Button(onClick = { refresh() }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text(if (loading) "Refreshing…" else "Refresh weather")
        }
    }
}

private data class MotionReading(val x: Float, val y: Float, val z: Float) {
    val magnitude: Float get() = sqrt(x * x + y * y + z * z)
}

@Composable
fun MotionScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    var reading by remember { mutableStateOf<MotionReading?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    DisposableEffect(context) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            override fun onSensorChanged(event: SensorEvent) {
                reading = MotionReading(event.values[0], event.values[1], event.values[2])
            }
        }
        if (sensor == null) error = "This device does not have an accelerometer."
        else if (!manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)) error = "Unable to start the accelerometer."
        onDispose { manager.unregisterListener(listener) }
    }
    val target = ((reading?.magnitude ?: 0f) / 20f).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = target, label = "acceleration")
    ExtraPage("Movement", "Explore the accelerometer in real time", onBack) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = colors.primaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("LIVE ACCELERATION", style = MaterialTheme.typography.labelLarge, color = colors.onPrimaryContainer)
                Box(Modifier.size(170.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(progress = { animatedProgress }, modifier = Modifier.fillMaxSize(), strokeWidth = 10.dp,
                        color = colors.primary, trackColor = colors.onPrimaryContainer.copy(alpha = 0.12f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(reading?.let { "%.1f".format(it.magnitude) } ?: "—", fontSize = 38.sp, fontWeight = FontWeight.Bold, color = colors.onPrimaryContainer)
                        Text("m/s²", style = MaterialTheme.typography.bodyMedium, color = colors.onPrimaryContainer)
                    }
                }
                Text(if (error != null) error!! else if (reading == null) "Waiting for sensor…" else "Tilt or move your device",
                    color = colors.onPrimaryContainer, textAlign = TextAlign.Center)
            }
        }
        Text("Sensor axes · m/s²", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("X" to reading?.x, "Y" to reading?.y, "Z" to reading?.z).forEach { (label, value) ->
                InfoCard(label, value?.let { "%.2f".format(it) } ?: "—", Modifier.weight(1f))
            }
        }
        Text("Acceleration includes gravity. This is not a step count or an exercise measurement.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun CloudScreen(viewModel: WaterEntryViewModel, onCommunity: () -> Unit, onBack: () -> Unit) {
    val entries by viewModel.waterEntries.collectAsState()
    val newest = entries.firstOrNull()
    val colors = MaterialTheme.colorScheme
    var result by remember { mutableStateOf("Ready to back up your latest record.") }
    var busy by remember { mutableStateOf(false) }
    var savedAt by remember { mutableStateOf<String?>(null) }
    ExtraPage("Cloud backup", "Keep a copy of your latest water record", onBack) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = colors.primaryContainer)) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("☁", fontSize = 34.sp)
                Text(if (busy) "Backing up…" else if (savedAt != null) "Backup complete" else "Your cloud backup", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(result, style = MaterialTheme.typography.bodyMedium)
                if (savedAt != null) Text("Completed: " + savedAt, style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("Record to back up", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (newest != null) {
            InfoCard(newest.glasses.toString() + " glasses", newest.note + "\n" + newest.createdAt, Modifier.fillMaxWidth())
        } else {
            InfoCard("No records yet", "Add a water record on the home screen first.", Modifier.fillMaxWidth())
        }
        Text("Only this newest record is uploaded when you tap the button. Repeating a backup creates another cloud copy; this is not automatic sync.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Button(enabled = !busy && newest != null, onClick = {
            val entry = newest ?: return@Button
            try {
                busy = true
                savedAt = null
                result = "Signing in…"
                val auth = FirebaseAuth.getInstance()
                fun upload(uid: String) {
                    result = "Uploading your record…"
                    FirebaseFirestore.getInstance().collection("users").document(uid)
                        .collection("water_backups")
                        .add(mapOf("glasses" to entry.glasses, "note" to entry.note, "createdAt" to entry.createdAt))
                        .addOnSuccessListener {
                            savedAt = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date())
                            result = "Your latest record was saved to Firestore."
                            busy = false
                        }
                        .addOnFailureListener {
                            result = "Backup failed: " + (it.localizedMessage ?: "Check your connection and Firestore settings.")
                            busy = false
                        }
                }
                val existing = auth.currentUser
                if (existing != null) upload(existing.uid)
                else auth.signInAnonymously()
                    .addOnSuccessListener { authResult ->
                        val user = authResult.user
                        if (user != null) upload(user.uid)
                        else { result = "Sign-in returned no user."; busy = false }
                    }
                    .addOnFailureListener {
                        result = "Sign-in failed: " + (it.localizedMessage ?: "Check Authentication settings.")
                        busy = false
                    }
            } catch (e: Exception) {
                result = "Backup could not start: " + (e.localizedMessage ?: "Check Firebase settings.")
                busy = false
            }
        }, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Backing up…" else "Back up latest record") }
        Text("An anonymous account separates records by user. Uninstalling the app or clearing its data may make this anonymous backup inaccessible.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = onCommunity, modifier = Modifier.fillMaxWidth()) { Text("Explore community hydration") }
    }
}

private data class HealthTip(val label: String, val title: String, val description: String)

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val tips = listOf(
        HealthTip("HYDRATE", "Keep water close", "Keep a water bottle nearby and take regular sips during the day."),
        HealthTip("MOVE", "Take a movement break", "After a long period of sitting, stand up and take a short walk or stretch."),
        HealthTip("REST", "Make time to recharge", "Build a regular sleep routine and give yourself time to rest."),
        HealthTip("BALANCE", "Choose a balanced meal", "Include a variety of foods, such as fruit and vegetables, in your meals.")
    )
    var index by rememberSaveable { mutableIntStateOf(0) }
    val tip = tips[index]
    val colors = MaterialTheme.colorScheme
    ExtraPage("Healthy tips", "Small habits, one day at a time", onBack) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = colors.primary)) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("✦  " + tip.label, color = colors.onPrimary.copy(alpha = 0.75f), style = MaterialTheme.typography.labelLarge)
                Text(tip.title, color = colors.onPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(tip.description, color = colors.onPrimary.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyLarge)
                Text((index + 1).toString() + " / " + tips.size, color = colors.onPrimary.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium)
            }
        }
        Button(onClick = { index = (index + 1) % tips.size }, modifier = Modifier.fillMaxWidth()) { Text("Next tip  →") }
        Text("Everyday essentials", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        InfoCard("WATER", "Log your water intake and review your history.", Modifier.fillMaxWidth())
        InfoCard("OUTDOORS", "Check the current weather before you head out.", Modifier.fillMaxWidth())
        Text("PulsePath supports SDG 3: Good Health and Well-being.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}
