package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.LocationHelper
import com.example.viewmodel.QuitoViewModel

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            LocationHelper.setPermissionGranted(true)
            LocationHelper.requestLocationUpdates(this)
            Toast.makeText(this, "Permiso de ubicación GPS otorgado", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Permiso denegado. Se utilizará ubicación simulada.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Check initial permission
        val fineLoc = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarseLoc = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fineLoc == PackageManager.PERMISSION_GRANTED || coarseLoc == PackageManager.PERMISSION_GRANTED) {
            LocationHelper.setPermissionGranted(true)
            LocationHelper.requestLocationUpdates(this)
        } else {
            // Trigger modern Android permission prompt
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        setContent {
            MyApplicationTheme {
                val viewModel: QuitoViewModel = viewModel()
                var currentScreen by remember { mutableStateOf("splash") }
                var activeLugarIdDetail by remember { mutableStateOf<Int?>(null) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            if (currentScreen != "splash" && activeLugarIdDetail == null) {
                                AppBottomNavigation(
                                    currentTab = currentScreen,
                                    onTabSelected = { tab ->
                                        currentScreen = tab
                                    }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when {
                                activeLugarIdDetail != null -> {
                                    DetailScreen(
                                        lugarId = activeLugarIdDetail!!,
                                        viewModel = viewModel,
                                        onBack = { activeLugarIdDetail = null }
                                    )
                                }
                                currentScreen == "splash" -> {
                                    SplashScreen(
                                        viewModel = viewModel,
                                        onLangSelected = {
                                            currentScreen = "home"
                                        }
                                    )
                                }
                                currentScreen == "home" -> {
                                    PrincipalScreen(
                                        viewModel = viewModel,
                                        onNavigateToLugar = { id ->
                                            activeLugarIdDetail = id
                                        },
                                        onNavigateToMap = {
                                            currentScreen = "map"
                                        }
                                    )
                                }
                                currentScreen == "map" -> {
                                    MapScreen(
                                        viewModel = viewModel,
                                        onNavigateToLugar = { id ->
                                            activeLugarIdDetail = id
                                        }
                                    )
                                }
                                currentScreen == "categories" -> {
                                    CategoriesScreen(
                                        viewModel = viewModel,
                                        onNavigateToCategoryFilter = { categoryName ->
                                            viewModel.setCategory(categoryName)
                                            currentScreen = "home"
                                        }
                                    )
                                }
                                currentScreen == "saved" -> {
                                    SavedPlacesScreen(
                                        viewModel = viewModel,
                                        onNavigateToLugar = { id ->
                                            activeLugarIdDetail = id
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Floating language fast-switcher present on primary tabs so users can switch ES <-> EN on fly!
                    if (currentScreen != "splash" && activeLugarIdDetail == null) {
                        LanguageFastSwitcher(
                            viewModel = viewModel,
                            modifier = Modifier
                                .statusBarsPadding()
                                .align(Alignment.TopEnd)
                                .padding(top = 16.dp, end = 64.dp) // Offset left from search/menu
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageFastSwitcher(
    viewModel: QuitoViewModel,
    modifier: Modifier = Modifier
) {
    val lang by viewModel.currentLanguage.collectAsState()

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.9f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val nextLang = when (lang) {
            com.example.viewmodel.Language.ES -> com.example.viewmodel.Language.EN
            com.example.viewmodel.Language.EN -> com.example.viewmodel.Language.FR
            com.example.viewmodel.Language.FR -> com.example.viewmodel.Language.ES
        }

        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = lang.name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Icon(
            imageVector = Icons.Default.Translate,
            contentDescription = "Switch language fast",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(16.dp)
                .clickable {
                    viewModel.setLanguage(nextLang)
                }
        )
    }
}

@Composable
fun AppBottomNavigation(
    currentTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = Color.White.copy(alpha = 0.95f),
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = currentTab == "home",
            onClick = { onTabSelected("home") },
            icon = {
                Icon(
                    imageVector = if (currentTab == "home") Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "Home"
                )
            },
            label = { Text("Home", fontSize = 11.sp) }
        )

        NavigationBarItem(
            selected = currentTab == "map",
            onClick = { onTabSelected("map") },
            icon = {
                Icon(
                    imageVector = if (currentTab == "map") Icons.Filled.Map else Icons.Outlined.Map,
                    contentDescription = "Map"
                )
            },
            label = { Text("Map", fontSize = 11.sp) }
        )

        NavigationBarItem(
            selected = currentTab == "categories",
            onClick = { onTabSelected("categories") },
            icon = {
                Icon(
                    imageVector = if (currentTab == "categories") Icons.Filled.Category else Icons.Outlined.Category,
                    contentDescription = "Categories"
                )
            },
            label = { Text("Categories", fontSize = 11.sp) }
        )

        NavigationBarItem(
            selected = currentTab == "saved",
            onClick = { onTabSelected("saved") },
            icon = {
                Icon(
                    imageVector = if (currentTab == "saved") Icons.Filled.Bookmark else Icons.Outlined.Bookmark,
                    contentDescription = "Saved"
                )
            },
            label = { Text("Saved", fontSize = 11.sp) }
        )
    }
}
