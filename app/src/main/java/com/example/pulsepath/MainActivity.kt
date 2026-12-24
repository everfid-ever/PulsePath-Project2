package com.example.pulsepath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pulsepath.data.WaterEntryEntity
import com.example.pulsepath.ui.theme.A206208_GUOHAIPING_Norizal_Lab05Theme

private object Routes {
    const val Home = "home"
    const val AddRecord = "add_record"
    const val Summary = "summary"
    const val Weather = "weather"
    const val Motion = "motion"
    const val Cloud = "cloud"
    const val Community = "community"
    const val About = "about"
}

class MainActivity : ComponentActivity() {
    private val waterEntryViewModel: WaterEntryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A206208_GUOHAIPING_Norizal_Lab05Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PulsePathRoomNavigation(waterEntryViewModel)
                }
            }
        }
    }
}

@Composable
private fun PulsePathRoomNavigation(viewModel: WaterEntryViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.Home) {
        composable(Routes.Home) {
            HomeScreen(
                viewModel = viewModel,
                onAddRecord = { navController.navigate(Routes.AddRecord) },
                onSummary = { navController.navigate(Routes.Summary) },
                onWeather = { navController.navigate(Routes.Weather) },
                onMotion = { navController.navigate(Routes.Motion) },
                onCloud = { navController.navigate(Routes.Cloud) },
                onAbout = { navController.navigate(Routes.About) }
            )
        }
        composable(Routes.AddRecord) {
            AddRecordScreen(
                viewModel = viewModel,
                onSaved = { navController.navigate(Routes.Summary) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.Summary) {
            SummaryScreen(
                viewModel = viewModel,
                onAddRecord = { navController.navigate(Routes.AddRecord) },
                onHome = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Weather) { WeatherScreen { navController.popBackStack() } }
        composable(Routes.Motion) { MotionScreen { navController.popBackStack() } }
        composable(Routes.Cloud) {
            CloudScreen(viewModel, onCommunity = { navController.navigate(Routes.Community) }) { navController.popBackStack() }
        }
        composable(Routes.Community) { CommunityScreen(viewModel) { navController.popBackStack() } }
        composable(Routes.About) { AboutScreen { navController.popBackStack() } }
    }
}

@Composable
private fun PageColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        content()
    }
}

@Composable
private fun ScreenHeader(title: String, subtitle: String) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = colors.onSurface, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = colors.onSurfaceVariant, fontSize = 14.sp)
    }
}

@Composable
private fun HomeScreen(
    viewModel: WaterEntryViewModel,
    onAddRecord: () -> Unit,
    onSummary: () -> Unit,
    onWeather: () -> Unit,
    onMotion: () -> Unit,
    onCloud: () -> Unit,
    onAbout: () -> Unit
) {
    val entries by viewModel.waterEntries.collectAsState()
    val colors = MaterialTheme.colorScheme
    val totalGlasses = entries.sumOf { it.glasses }
    val goal = 8
    val progress = (totalGlasses.toFloat() / goal).coerceAtMost(1f)

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        ScreenHeader("PulsePath", "Your hydration companion")

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.primary),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("YOUR WATER TRACKER", color = colors.onPrimary.copy(alpha = 0.74f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(totalGlasses.toString() + " glasses", color = colors.onPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text("All saved records · reference target: " + goal + " glasses", color = colors.onPrimary.copy(alpha = 0.86f), fontSize = 13.sp)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(12.dp)),
                    color = colors.primaryContainer,
                    trackColor = colors.onPrimary.copy(alpha = 0.25f)
                )
                Text(
                    entries.size.toString() + " saved records",
                    color = colors.onPrimary.copy(alpha = 0.86f),
                    fontSize = 14.sp
                )
            }
        }

        Button(onClick = onAddRecord, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("+  Log water", fontWeight = FontWeight.SemiBold)
        }
        Text("Your activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        HomeAction("◷", "Water history", "View and manage your records", onSummary)
        Text("Explore", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeAction("☀", "Weather", "Outdoor conditions", onWeather, Modifier.weight(1f))
            HomeAction("↗", "Movement", "Motion sensor", onMotion, Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeAction("☁", "Cloud backup", "Save latest record", onCloud, Modifier.weight(1f))
            HomeAction("✦", "Healthy tips", "Everyday wellbeing", onAbout, Modifier.weight(1f))
        }
    }
}

@Composable
private fun HomeAction(symbol: String, title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Card(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(modifier = Modifier.size(36.dp), shape = RoundedCornerShape(12.dp), color = colors.primaryContainer) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Text(symbol, color = colors.onPrimaryContainer, fontSize = 18.sp)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 2)
            }
        }
    }
}

@Composable
private fun AddRecordScreen(
    viewModel: WaterEntryViewModel,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var glassesInput by rememberSaveable { mutableStateOf("") }
    var noteInput by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf("") }

    PageColumn {
        ScreenHeader("Log water", "Add to your water history")
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("New hydration entry", color = colors.onSurface, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = glassesInput,
                    onValueChange = {
                        glassesInput = it.filter { character -> character.isDigit() }
                        errorMessage = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Glasses of water") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Note, for example: After exercise") },
                    singleLine = true
                )
                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = colors.error, fontSize = 13.sp)
                }
                Button(
                    onClick = {
                        val glasses = glassesInput.toIntOrNull()
                        if (glasses != null && glasses in 1..12) {
                            viewModel.addWaterEntry(glasses, noteInput)
                            onSaved()
                        } else {
                            errorMessage = "Please enter a number from 1 to 12."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save record")
                }
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Back to home")
                }
            }
        }
    }
}

@Composable
private fun SummaryScreen(
    viewModel: WaterEntryViewModel,
    onAddRecord: () -> Unit,
    onHome: () -> Unit
) {
    val entries by viewModel.waterEntries.collectAsState()
    val colors = MaterialTheme.colorScheme
    val totalGlasses = entries.sumOf { it.glasses }

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ScreenHeader("Water history", "All your saved water records")
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.secondaryContainer),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("TOTAL SAVED", color = colors.onSecondaryContainer.copy(alpha = 0.72f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(totalGlasses.toString() + if (totalGlasses == 1) " glass" else " glasses", color = colors.onSecondaryContainer, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text(entries.size.toString() + if (entries.size == 1) " saved record" else " saved records", color = colors.onSecondaryContainer, fontSize = 13.sp)
            }
        }
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (entries.isEmpty()) {
                Text("No records yet. Add a water record to save it in Room.", color = colors.onSurfaceVariant)
            } else {
                entries.forEach { entry ->
                    RoomEntryCard(entry = entry, onDelete = { viewModel.deleteWaterEntry(entry) })
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.OutlinedButton(onClick = onHome, modifier = Modifier.weight(1f)) { Text("Home") }
            Button(onClick = onAddRecord, modifier = Modifier.weight(1f)) { Text("+ Add record") }
        }
    }
}

@Composable
private fun RoomEntryCard(
    entry: WaterEntryEntity,
    onDelete: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var confirmDelete by remember { mutableStateOf(false) }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this record?") },
            text = { Text("This removes the record from this device. Cloud backups are not deleted.") },
            confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete() }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(entry.glasses.toString() + if (entry.glasses == 1) " glass" else " glasses", color = colors.onSurface, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("ID: " + entry.id, color = colors.primary, fontSize = 12.sp)
            }
            Text(entry.note, color = colors.onSurfaceVariant, fontSize = 14.sp)
            Text(entry.createdAt, color = colors.onSurfaceVariant, fontSize = 12.sp)
            TextButton(onClick = { confirmDelete = true }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp)) {
                Text("Delete record")
            }
        }
    }
}
