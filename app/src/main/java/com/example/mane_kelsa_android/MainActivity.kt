package com.example.mane_kelsa_android

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*

/**
 * Mane-Kelsa (Home-Work) - VTU PRO PLATFORM v26.0
 * OFFLINE TEST MODE: Bypasses Firebase for preview and evaluation.
 */

val PrimaryCoral = Color(0xFFFF6B6B)
val SecondaryTeal = Color(0xFF10AC84)
val BackgroundSoft = Color(0xFFF8F7FC)
val TextDark = Color(0xFF1F2937)
val TextGray = Color(0xFF6B7280)

object UserSession {
    var userPhone: String = ""
    var cachedWorker: Worker? = null
}

data class Worker(
    val id: String = "", val name: String = "", val skill: String = "", val rate: Int = 0,
    val phone: String = "", val isAvailable: Boolean = false, val locality: String = "",
    val rating: Double = 4.8, val reviewCount: Int = 24, val isVerified: Boolean = false,
    val experience: String = "", val aboutMe: String = "", val photoUrl: String = ""
)

sealed class BottomNavItem(val route: String, val icon: ImageVector, val labelRes: Int) {
    object Home : BottomNavItem("home_tab", Icons.Default.Home, R.string.nav_home)
    object Find : BottomNavItem("find", Icons.Default.Search, R.string.nav_find)
    object Availability : BottomNavItem("status", Icons.Default.CheckCircle, R.string.nav_status)
    object Profile : BottomNavItem("profile", Icons.Default.Person, R.string.nav_profile)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(primary = PrimaryCoral, secondary = SecondaryTeal, background = BackgroundSoft),
                shapes = Shapes(medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(24.dp))
            ) { Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { ManeKelsaApp() } }
        }
    }
}

@Composable
fun ManeKelsaApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val hideBottomNav = currentDestination?.route in listOf("landing", "login/{role}", "worker_profile_creation")

    Scaffold(
        bottomBar = {
            if (!hideBottomNav) {
                NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                    val items = listOf(BottomNavItem.Home, BottomNavItem.Find, BottomNavItem.Availability, BottomNavItem.Profile)
                    items.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, null) },
                            label = { Text(stringResource(item.labelRes), fontSize = 10.sp) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = "landing", modifier = Modifier.padding(innerPadding)) {
            composable("landing") { ChooseRoleScreen(onUserSelected = { navController.navigate("login/employer") }, onWorkerSelected = { navController.navigate("login/worker") }) }
            composable("login/{role}") { backStackEntry ->
                val role = backStackEntry.arguments?.getString("role") ?: "worker"
                AuthScreen(role = role, onBack = { navController.popBackStack() }, navController = navController)
            }
            composable("home_tab") { MainHomeScreen(onFindClick = { navController.navigate("find") }, onBack = { navController.navigate("landing") { popUpTo(0) { inclusive = true } } }) }
            composable("find") { EmployerDashboard() }
            composable("status") { WorkerAvailabilityScreen() }
            composable("profile") { WorkerProfileScreen(onBack = { navController.popBackStack() }, onEdit = { navController.navigate("worker_profile_creation") }, navController = navController) }
            composable("worker_profile_creation") { CreateWorkerProfileScreen(onBack = { navController.popBackStack() }, onSaveSuccess = { navController.navigate("profile") { popUpTo("landing") { inclusive = true } } }) }
        }
    }
}

@Composable
fun ChooseRoleScreen(onUserSelected: () -> Unit, onWorkerSelected: () -> Unit) {
    val gradient = Brush.verticalGradient(colors = listOf(Color(0xFFF3E5F5), Color.White))
    Box(modifier = Modifier.fillMaxSize().background(gradient)) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 40.dp)) {
                Surface(Modifier.size(80.dp), RoundedCornerShape(24.dp), PrimaryCoral.copy(0.15f)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.HomeWork, null, Modifier.size(40.dp), PrimaryCoral) } }
                Spacer(Modifier.height(16.dp)); Text("Mane-Kelsa", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, color = PrimaryCoral)
                Text("Find trusted local workers instantly", style = MaterialTheme.typography.titleMedium, color = TextGray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("Choose Your Role", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold); Text("Continue as a customer or worker", color = TextGray) }
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                RoleSelectionCard("Find a Worker", "Hire local workers near you", Icons.Default.PersonSearch, SecondaryTeal, onUserSelected)
                RoleSelectionCard("Join as Worker", "Get local jobs instantly", Icons.Default.Engineering, PrimaryCoral, onWorkerSelected)
            }
            Text("Powered by local community services", style = MaterialTheme.typography.labelSmall, color = TextGray.copy(0.5f), modifier = Modifier.padding(bottom = 12.dp))
        }
    }
}

@Composable
fun RoleSelectionCard(title: String, sub: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onClick() }, shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.elevatedCardElevation(4.dp)) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.size(64.dp), RoundedCornerShape(20.dp), color.copy(0.1f)) { Box(contentAlignment = Alignment.Center) { Icon(icon, null, Modifier.size(32.dp), color) } }
            Spacer(Modifier.width(16.dp)); Column(Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold); Text(sub, style = MaterialTheme.typography.bodySmall, color = TextGray) }
            Icon(Icons.Default.ChevronRight, null, tint = TextGray.copy(alpha = 0.4f))
        }
    }
}

@Composable
fun AuthScreen(role: String, onBack: () -> Unit, navController: NavController) {
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize().background(Color.White)) {
        IconButton(onClick = onBack, Modifier.padding(16.dp).align(Alignment.TopStart)) { 
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryCoral) 
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()), 
            horizontalAlignment = Alignment.CenterHorizontally, 
            verticalArrangement = Arrangement.Center
        ) {
            Surface(modifier = Modifier.size(100.dp), shape = RoundedCornerShape(28.dp), color = PrimaryCoral.copy(alpha = 0.08f)) { 
                Box(contentAlignment = Alignment.Center) { 
                    Icon(imageVector = if (role == "worker") Icons.Default.Engineering else Icons.Default.Person, contentDescription = null, modifier = Modifier.size(50.dp), tint = PrimaryCoral) 
                } 
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(text = if (role == "worker") "Worker Login" else "Employer Login", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = PrimaryCoral, textAlign = TextAlign.Center)
            Text(text = "Securely access your account", style = MaterialTheme.typography.bodyMedium, color = TextGray); Spacer(modifier = Modifier.height(40.dp))
            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), shape = RoundedCornerShape(32.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.5.dp)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    OutlinedTextField(value = phone, onValueChange = { if (it.all { char -> char.isDigit() }) phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), leadingIcon = { Icon(Icons.Default.PhoneIphone, null, tint = PrimaryCoral.copy(0.7f)) }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryCoral, unfocusedBorderColor = Color(0xFFEEEEEE)))
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), shape = RoundedCornerShape(16.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), leadingIcon = { Icon(Icons.Default.LockOpen, null, tint = PrimaryCoral.copy(0.7f)) }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryCoral, unfocusedBorderColor = Color(0xFFEEEEEE)))
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { 
                            if (phone.isEmpty() || password.isEmpty()) {
                                Toast.makeText(context, "Enter all fields", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                delay(1000) // Mock loading
                                UserSession.userPhone = phone
                                isLoading = false
                                Toast.makeText(context, "Login Successful (Test Mode)", Toast.LENGTH_SHORT).show()
                                if (role == "worker") {
                                    if (UserSession.cachedWorker == null) navController.navigate("worker_profile_creation")
                                    else navController.navigate("profile")
                                } else {
                                    navController.navigate("home_tab")
                                }
                            }
                        }, 
                        modifier = Modifier.fillMaxWidth().height(60.dp), 
                        enabled = !isLoading, 
                        shape = RoundedCornerShape(16.dp), 
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCoral)
                    ) {
                        if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp)) 
                        else Text(text = "Login", fontSize = 18.sp, fontWeight = FontWeight.Bold) 
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateWorkerProfileScreen(onBack: () -> Unit, onSaveSuccess: () -> Unit) {
    var name by remember { mutableStateOf("") }; var phone by remember { mutableStateOf(UserSession.userPhone) }
    var category by remember { mutableStateOf("") }; var exp by remember { mutableStateOf("") }
    var loc by remember { mutableStateOf("") }; var wage by remember { mutableStateOf("") }; var about by remember { mutableStateOf("") }
    var imgUri by remember { mutableStateOf<Uri?>(null) }; var isSaving by remember { mutableStateOf(false) }
    var showErrors by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope(); val context = LocalContext.current
    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imgUri = it }
    
    val nameErr = showErrors && name.isBlank(); val phoneErr = showErrors && phone.length < 10; val wageErr = showErrors && wage.toIntOrNull() == null
    val fieldColors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SecondaryTeal, focusedLabelColor = SecondaryTeal, errorBorderColor = Color.Red)

    Column(Modifier.fillMaxSize().background(BackgroundSoft).verticalScroll(rememberScrollState()).padding(24.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.size(56.dp).background(Color.White, CircleShape)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = PrimaryCoral, modifier = Modifier.size(32.dp)) }
        Spacer(Modifier.height(24.dp)); Text("Create Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(24.dp)); Box(Modifier.fillMaxWidth(), Alignment.Center) {
            Box(Modifier.size(100.dp).clip(CircleShape).background(Color.White).clickable { photoLauncher.launch("image/*") }.border(2.dp, PrimaryCoral.copy(0.2f), CircleShape), Alignment.Center) {
                if (imgUri != null) AsyncImage(imgUri, null, contentScale = ContentScale.Crop) else Icon(Icons.Default.AddAPhoto, null, tint = TextGray)
            }
        }
        Spacer(Modifier.height(24.dp)); Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(20.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Full Name") }, isError = nameErr, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = fieldColors)
                Spacer(Modifier.height(12.dp)); OutlinedTextField(phone, { if (it.length <= 10) phone = it }, label = { Text("Phone Number") }, isError = phoneErr, supportingText = { if (phoneErr) Text("Must be 10 digits") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), colors = fieldColors)
                Spacer(Modifier.height(12.dp)); OutlinedTextField(category, { category = it }, label = { Text("Category") }, placeholder = { Text("e.g. Cleaner") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = fieldColors)
                Spacer(Modifier.height(12.dp)); OutlinedTextField(exp, { exp = it }, label = { Text("Experience (Years)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = fieldColors)
                Spacer(Modifier.height(12.dp)); OutlinedTextField(loc, { loc = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = fieldColors)
                Spacer(Modifier.height(12.dp)); OutlinedTextField(wage, { if (it.all { char -> char.isDigit() }) wage = it }, label = { Text("Daily Wage (₹)") }, isError = wageErr, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = fieldColors)
                Spacer(Modifier.height(12.dp)); OutlinedTextField(about, { about = it }, label = { Text("About Me") }, placeholder = { Text("Tell employers about your experience...") }, modifier = Modifier.fillMaxWidth(), minLines = 3, shape = RoundedCornerShape(16.dp), colors = fieldColors)
            }
        }
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = {
                showErrors = true
                if (!nameErr && !phoneErr && !wageErr) {
                    isSaving = true
                    scope.launch {
                        delay(1000)
                        val w = Worker(phone, name, category, wage.toIntOrNull() ?: 0, phone, true, loc, 4.8, 24, false, exp, about, imgUri?.toString() ?: "")
                        UserSession.cachedWorker = w
                        Toast.makeText(context, "Profile Saved (Local Mode)", Toast.LENGTH_SHORT).show()
                        isSaving = false; onSaveSuccess()
                    }
                }
            }, 
            Modifier.fillMaxWidth().height(64.dp), enabled = !isSaving, shape = RoundedCornerShape(32.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryCoral)
        ) {
            if (isSaving) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp)) 
            else Text("Create Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(48.dp))
    }
}

@Composable
fun WorkerProfileScreen(onBack: () -> Unit, onEdit: () -> Unit, navController: NavController) {
    val worker = UserSession.cachedWorker ?: Worker(name = "Demo User", skill = "Plumber", rate = 450, locality = "Bangalore", experience = "3", aboutMe = "Demo profile for testing.")

    Column(Modifier.fillMaxSize().background(BackgroundSoft).padding(24.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp).background(Color.White, CircleShape)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = PrimaryCoral) }
        Column(Modifier.verticalScroll(rememberScrollState()).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp)); Surface(Modifier.size(120.dp), CircleShape, Color.White, shadowElevation = 4.dp) {
                if (worker.photoUrl.isNotEmpty()) AsyncImage(worker.photoUrl, null, contentScale = ContentScale.Crop, modifier = Modifier.clip(CircleShape))
                else Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, Modifier.size(60.dp), TextGray) }
            }
            Spacer(Modifier.height(16.dp)); Text(worker.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Surface(color = PrimaryCoral.copy(0.1f), shape = RoundedCornerShape(8.dp), modifier = Modifier.padding(top = 8.dp)) { Text(worker.skill, color = PrimaryCoral, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) }
            Spacer(Modifier.height(32.dp)); Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(24.dp)) { ProfileRow(Icons.Default.History, "Exp: ${worker.experience} Years"); ProfileRow(Icons.Default.LocationOn, "Location: ${worker.locality}"); ProfileRow(Icons.Default.Payments, "Wage: ₹${worker.rate}/day"); Spacer(Modifier.height(16.dp)); Text("About Me", fontWeight = FontWeight.Bold); Text(worker.aboutMe, color = TextGray) }
            }
            Spacer(Modifier.height(32.dp)); Button(onEdit, Modifier.fillMaxWidth().height(60.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryCoral)) { Icon(Icons.Default.Edit, null); Spacer(Modifier.width(8.dp)); Text("Edit Profile", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun ProfileRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) { Icon(icon, null, Modifier.size(18.dp), TextGray); Spacer(Modifier.width(12.dp)); Text(text) }
}

@Composable
fun MainHomeScreen(onFindClick: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        IconButton(onClick = onBack, Modifier.offset(x = (-12).dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextDark) }
        Text("Hello,\nWelcome Back!", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 40.sp)
        Spacer(Modifier.height(32.dp)); Card(Modifier.fillMaxWidth().height(180.dp), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = PrimaryCoral)) {
            Box(Modifier.fillMaxSize().padding(24.dp)) {
                Column { Text("Find Best Help", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold); Text("Near Your Locality", color = Color.White.copy(alpha = 0.8f)); Spacer(Modifier.weight(1f)); Button(onClick = onFindClick, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = PrimaryCoral), shape = RoundedCornerShape(12.dp)) { Text("Search Now", fontWeight = FontWeight.Bold) } }
                Icon(Icons.Default.Search, null, Modifier.size(100.dp).align(Alignment.BottomEnd).offset(x = 20.dp, y = 20.dp), Color.White.copy(alpha = 0.15f))
            }
        }
        Spacer(Modifier.height(32.dp)); Text("Suggested Categories", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) { CategoryIcon(Icons.Default.CleaningServices, "Cleaner"); CategoryIcon(Icons.Default.FlashOn, "Electrician"); CategoryIcon(Icons.Default.Handyman, "Plumber"); CategoryIcon(Icons.Default.Yard, "Gardener") }
    }
}

@Composable
fun CategoryIcon(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) { Surface(modifier = Modifier.size(64.dp), shape = RoundedCornerShape(16.dp), color = Color(0xFFE0F2F1)) { Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = Color(0xFF00897B), modifier = Modifier.size(28.dp)) } }; Spacer(Modifier.height(8.dp)); Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
}

@Composable
fun EmployerDashboard() {
    val context = LocalContext.current
    val mockWorkers = listOf(
        Worker("1", "Ravi Kumar", "Cleaner", 600, "123", true, "Indiranagar"),
        Worker("2", "Suresh M", "Electrician", 800, "456", true, "Koramangala"),
        Worker("3", "Lakshmi", "Maid", 500, "789", true, "Jayanagar")
    )
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Find Helpers", fontSize = 24.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(16.dp)); OutlinedTextField("", {}, placeholder = { Text("Search...") }, modifier = Modifier.fillMaxWidth(), leadingIcon = { Icon(Icons.Default.Search, null, tint = PrimaryCoral) }, shape = RoundedCornerShape(12.dp))
        Spacer(Modifier.height(16.dp)); LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(mockWorkers) { w ->
                Card(Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(Modifier.size(60.dp), CircleShape, Color(0xFFF3F4F6)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, tint = TextGray) } }
                        Spacer(Modifier.width(16.dp)); Column(Modifier.weight(1f)) { Text(w.name, fontWeight = FontWeight.Bold); Text(w.skill, color = PrimaryCoral); Text("📍 ${w.locality}", color = TextGray, fontSize = 12.sp) }
                        IconButton({ context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${w.phone}"))) }, Modifier.background(SecondaryTeal, CircleShape)) { Icon(Icons.Default.Call, null, tint = Color.White) }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkerAvailabilityScreen() {
    var isAvailable by remember { mutableStateOf(true) }
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Surface(Modifier.size(140.dp), CircleShape, if (isAvailable) SecondaryTeal.copy(0.1f) else Color.Red.copy(0.1f)) { Box(contentAlignment = Alignment.Center) { Icon(if (isAvailable) Icons.Default.CheckCircle else Icons.Default.Block, null, Modifier.size(70.dp), if (isAvailable) SecondaryTeal else Color.Red) } }
        Spacer(Modifier.height(32.dp)); Text("Available Today?", fontSize = 24.sp, fontWeight = FontWeight.Bold); Switch(checked = isAvailable, onCheckedChange = { isAvailable = it }, colors = SwitchDefaults.colors(checkedTrackColor = SecondaryTeal))
    }
}
