package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.BasicTextField
import coil.compose.AsyncImage
import com.example.data.Lugar
import com.example.data.PuntoInteres
import com.example.viewmodel.Language
import com.example.viewmodel.QuitoViewModel
import kotlin.math.roundToInt

// Translation Helpers
fun getTranslation(key: String, lang: Language): String {
    return when (lang) {
        Language.ES -> {
            when (key) {
                "welcome" -> "Bienvenido a la Carita de Dios"
                "headline" -> "Descubre tesoros coloniales"
                "explore_map" -> "Explora el Mapa Interactivo"
                "map_sub" -> "Encuentra los tesoros más cercanos a ti"
                "featured" -> "Lugares Destacados"
                "view_all" -> "Ver todos"
                "how_to_get" -> "Cómo llegar"
                "search_placeholder" -> "Buscar monumentos, museos..."
                "history" -> "Historia"
                "points_of_interest" -> "Puntos de Interés"
                "saved_places" -> "Lugares Guardados"
                "no_saved" -> "Todavía no has guardado lugares favoritos."
                "tap_to_save" -> "Presiona el corazón para guardar lugares turísticos importantes."
                "categories" -> "Categorías"
                "promo_title" -> "Ciudad Mitad del Mundo"
                "promo_sub" -> "Visita el ecuador real a solo minutos del centro."
                "near_you" -> "Cerca de ti"
                "ratings" -> "1.2k reseñas"
                "shared" -> "¡Enlace turístico compartido!"
                "back" -> "Volver"
                "church" -> "Iglesia"
                "museum" -> "Museo"
                "park" -> "Parque"
                "lookout" -> "Mirador"
                "monument" -> "Monumento"
                "city" -> "Quito Discovery"
                "subtitle" -> "EXPLORAR LA CIUDAD"
                "about_desc" -> "Explora la riqueza cultural y de la capital del Ecuador a través de sus lugares más emblemáticos."
                "details" -> "Detalle"
                else -> key
            }
        }
        Language.EN -> {
            when (key) {
                "welcome" -> "Welcome to the Face of God"
                "headline" -> "Discover colonial treasures"
                "explore_map" -> "Explore Interactive Map"
                "map_sub" -> "Find the hidden gems closest to you"
                "featured" -> "Featured Destinations"
                "view_all" -> "View all"
                "how_to_get" -> "How to Get There"
                "search_placeholder" -> "Search monuments, museums..."
                "history" -> "History"
                "points_of_interest" -> "Points of Interest"
                "saved_places" -> "Saved Places"
                "no_saved" -> "No saved places yet."
                "tap_to_save" -> "Tap the heart icon to save important tourist spots."
                "categories" -> "Categories"
                "promo_title" -> "Middle of the World City"
                "promo_sub" -> "Visit the real equator just minutes away from downtown."
                "near_you" -> "Near You"
                "ratings" -> "1.2k reviews"
                "shared" -> "Tourist link shared!"
                "back" -> "Back"
                "church" -> "Church"
                "museum" -> "Museum"
                "park" -> "Park"
                "lookout" -> "Lookout"
                "monument" -> "Monument"
                "city" -> "Quito Discovery"
                "subtitle" -> "EXPLORE THE CITY"
                "about_desc" -> "Explore the cultural and natural richness of Ecuador's capital through its most iconic landmarks."
                "details" -> "Details"
                else -> key
            }
        }
        Language.FR -> {
            when (key) {
                "welcome" -> "Bienvenue au Visage de Dieu"
                "headline" -> "Découvrez les trésors coloniaux"
                "explore_map" -> "Explorer la Carte Interactive"
                "map_sub" -> "Trouvez les merveilles les plus proches de vous"
                "featured" -> "Destinations Vedettes"
                "view_all" -> "Voir tout"
                "how_to_get" -> "Comment s'y rendre"
                "search_placeholder" -> "Rechercher des monuments, musées..."
                "history" -> "Histoire"
                "points_of_interest" -> "Points d'Intérêt"
                "saved_places" -> "Lieux Sauvegardés"
                "no_saved" -> "Aucun lieu sauvegardé pour le moment."
                "tap_to_save" -> "Appuyez sur le cœur pour sauvegarder des lieux touristiques."
                "categories" -> "Catégories"
                "promo_title" -> "Cité du Milieu du Monde"
                "promo_sub" -> "Visitez le véritable équateur à quelques minutes du centre."
                "near_you" -> "Près de vous"
                "ratings" -> "1.2k avis"
                "shared" -> "Lien touristique partagé!"
                "back" -> "Retour"
                "church" -> "Église"
                "museum" -> "Musée"
                "park" -> "Parc"
                "lookout" -> "Belvédère"
                "monument" -> "Monument"
                "city" -> "Quito Discovery"
                "subtitle" -> "EXPLORER LA VILLE"
                "about_desc" -> "Explorez la richesse culturelle de la capitale de l'Équateur à travers ses sites les plus emblématiques."
                "details" -> "Détails"
                else -> key
            }
        }
    }
}

// 1. Splash Screen
@Composable
fun SplashScreen(
    viewModel: QuitoViewModel,
    onLangSelected: (Language) -> Unit
) {
    val lang by viewModel.currentLanguage.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // High-end atmospheric wide-angle cinematic background picture of El Panecillo (from Database.kt)
        AsyncImage(
            model = "https://lh3.googleusercontent.com/aida-public/AB6AXuBm7hxpjDcod9CvOpfzP5fpfi9FSz8qcpTIAde9jRp8XI5-mZ-u-H8_6VXBc_tsA6-HJIGIt991gdGe4kq5SC8JUemKo3RbYmCrljH8SJov5yq40DaAuCEhp2l1kKFwy6PeyJW-hkjQ68LxQULCAnQI9SGSfXvfU3ZmLIz7z8n2PxSxtW804WX7WyNrAXSfW5MDaIjf-9ury2JtHzt97TnaQkXkto3uKlFsxCBW3BsI0UJrPHu1igRkuPpNrouaPtasxeuw7SR1JP_d",
            contentDescription = "Quito Sunset Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dark linear bottom-heavy layout scrim overlay for clear text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x33060C1C),
                            Color(0x99060C1C),
                            Color(0xDD060C1C)
                        )
                    )
                )
        )

        // Logo and buttons layout centered
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(32.dp)
                .navigationBarsPadding()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Central / Left-focused Premium Branding Header matching the mockup
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                // Premium gold-outlined brand logo (Background color is matched to UI dark blue 0xFF0B1C30)
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF0B1C30))
                        .border(1.5.dp, Color(0xFFFCB115).copy(alpha = 0.4f), RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = "Explore Logo",
                        tint = Color(0xFFFCB115),
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Quito",
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 44.sp,
                    letterSpacing = (-0.5).sp
                )

                Text(
                    text = "Discovery",
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 44.sp,
                    letterSpacing = (-0.5).sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "sparkle",
                        tint = Color(0xFFFCB115),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "EXPLORA. DESCUBRE. VIVE.",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            // Language Selection Controls (Centered pills at the bottom)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Español Primary Call to Action
                Button(
                    onClick = {
                        viewModel.setLanguage(Language.ES)
                        onLangSelected(Language.ES)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFCB115),
                        contentColor = Color(0xFF131110)
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Español",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "🇪🇸",
                                fontSize = 18.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Select",
                            tint = Color(0xFF131110),
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(22.dp)
                        )
                    }
                }

                // English Button
                OutlinedButton(
                    onClick = {
                        viewModel.setLanguage(Language.EN)
                        onLangSelected(Language.EN)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.5.dp, Color(0xFFFCB115).copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White,
                        containerColor = Color.Black.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "English",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "🇺🇸",
                            fontSize = 18.sp
                        )
                    }
                }

                // Français Button
                OutlinedButton(
                    onClick = {
                        viewModel.setLanguage(Language.FR)
                        onLangSelected(Language.FR)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.5.dp, Color(0xFFFCB115).copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White,
                        containerColor = Color.Black.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Français",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "🇫🇷",
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
    }
}

// 2. Main Principal Screen
@Composable
fun PrincipalScreen(
    viewModel: QuitoViewModel,
    onNavigateToLugar: (Int) -> Unit,
    onNavigateToMap: () -> Unit
) {
    val lang by viewModel.currentLanguage.collectAsState()
    val places by viewModel.lugaresList.collectAsState()
    val allPlaces by viewModel.allLugares.collectAsState()
    val searchVal by viewModel.searchQuery.collectAsState()

    val categories = listOf("Iglesias", "Museos", "Parques", "Miradores", "Monumentos", "Centros históricos")
    var selectedCat by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // High-end Custom App Header bar with profile placeholder
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Modern handsome profile clip avatar
                    AsyncImage(
                        model = "https://lh3.googleusercontent.com/aida-public/AB6AXuD02Kx6fTKLXeXyqWHmv_r_Nh3KZ6BZ-fe2E0jjx0xy3qsbA7b4ILCOiDZPPBIldWTthER9jZqG_VCWt8yvA5I83BUKd1jVS34zRusg6pOK-oDjtqLFzM4OQmD3RQ5y2HuQa6CIvNpPYcF_tsdTv3b_RsQCCfTSUlNpFf6M98ZChfEJFqWQjbKLzSBTMJtNMABFpQ7ShywJ6hsQL-AW3OuPcCffm_okndfTZxTswztvtKqMH-Mq0r_9_2YdAnzG7UCIHNbIKHvWkY9J",
                        contentDescription = "User Profile",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                    )

                    Text(
                        text = "Explora Quito",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                }

                IconButton(
                    onClick = { /* trigger lookup */ },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search icon",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Welcome greetings area
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = getTranslation("welcome", lang),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = getTranslation("headline", lang),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 34.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // Horizontal Category Quick Buttons
        item {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCat == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.surfaceContainerLowest
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(99.dp)
                            )
                            .clickable {
                                if (isSelected) {
                                    selectedCat = null
                                    viewModel.setCategory(null)
                                } else {
                                    selectedCat = cat
                                    viewModel.setCategory(cat)
                                }
                            }
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Lugares Destacados Title bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = getTranslation("featured", lang),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = getTranslation("view_all", lang),
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        selectedCat = null
                        viewModel.setCategory(null)
                    }
                )
            }
        }

        // Bento grid cards listing filtered landmarks
        if (places.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SentimentDissatisfied,
                        contentDescription = "Empty state icon",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(48.dp)
                    )

                    Text(
                        text = "No se encontraron lugares",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            items(places) { place ->
                FeaturedPlaceCard(
                    lugar = place,
                    isEnglish = lang == Language.EN,
                    onClick = { onNavigateToLugar(place.id) },
                    onFavoriteClick = { viewModel.toggleSavePlace(place.id) }
                )
            }
        }

        // Promo Card: Mitad del mundo
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(0.7f)
                    ) {
                        Text(
                            text = getTranslation("promo_title", lang),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = getTranslation("promo_sub", lang),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Icon(
                        imageVector = Icons.Outlined.Public,
                        contentDescription = "World globe Icon",
                        tint = Color.White.copy(alpha = 0.15f),
                        modifier = Modifier
                            .size(72.dp)
                            .weight(0.3f)
                    )
                }
            }
        }

        // Map Discovery quick teaser
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .height(180.dp)
                    .background(Color.LightGray)
                    .clickable { onNavigateToMap() }
            ) {
                // Interactive background image representing the map
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuCP3uOSs_zjD4A1xs0_Tu0SQHfCvHA5_KokdeOVwZRQ9BEKLONR1INVTUPwPDxPVoqm89VnTMY6PtGSN5u_GewrQz30bNgWrT_mWD4MYCOkQmnP6qJOleuZMdNxeslTLW67C3jLUXUkzCArM5W3heEgfYoACJyIijS4mDrR5vjV3rRJ_TJKZTPnErfJ99JC_Skv35YQak4yVrwSR7egpYG-0EBj_yRf1tagtESxf8_WysRF-g4Npm3UqNm8s8pTco8toQZU1E7vYMlE",
                    contentDescription = "Map Access Background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Dark atmospheric overlays
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = "Map marker",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = getTranslation("explore_map", lang),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = getTranslation("map_sub", lang),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedPlaceCard(
    lugar: Lugar,
    isEnglish: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .height(260.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = lugar.imagen,
            contentDescription = lugar.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dark gradient from bottom to top for overlay contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x99000000),
                            Color(0xEE000000)
                        ),
                        startY = 150f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = lugar.categoria.uppercase(),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = lugar.nombre,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isEnglish) lugar.descripcion_en else lugar.descripcion_es,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Animated bouncing heart Favorite button
        val isFavorite = lugar.favorito == 1
        var isBouncing by remember { mutableStateOf(false) }
        val scale by animateFloatAsState(
            targetValue = if (isBouncing) 1.4f else 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "HeartBounceScale"
        )

        LaunchedEffect(isBouncing) {
            if (isBouncing) {
                kotlinx.coroutines.delay(250)
                isBouncing = false
            }
        }

        IconButton(
            onClick = {
                isBouncing = true
                onFavoriteClick()
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(48.dp)
                .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                .graphicsLayer(scaleX = scale, scaleY = scale)
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (isFavorite) MaterialTheme.colorScheme.secondary else Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// 3. Interactive simulated high-performance Map Screen
@Composable
fun MapScreen(
    viewModel: QuitoViewModel,
    onNavigateToLugar: (Int) -> Unit
) {
    val lang by viewModel.currentLanguage.collectAsState()
    val allPlaces by viewModel.allLugares.collectAsState()
    val selectedLugar by viewModel.selectedLugarOnMap.collectAsState()
    val userLoc by viewModel.userLocation.collectAsState()
    val savedIds by viewModel.savedPlaceIds.collectAsState()

    val context = LocalContext.current

    // Drag / panning state simulation
    var mapOffsetX by remember { mutableStateOf(0f) }
    var mapOffsetY by remember { mutableStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE5EEFF)) // map blue ocean background
    ) {
        // High fidelity map landscape drawing with lines representing street grids / parks and volcanoes
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        mapOffsetX += dragAmount.x
                        mapOffsetY += dragAmount.y
                    }
                }
                .drawBehind {
                    // Draw simulated stylized map lines & mountains
                    val size = size
                    val midW = size.width / 2 + mapOffsetX
                    val midH = size.height / 2 + mapOffsetY

                    // Quito volcanic valleys
                    drawCircle(
                        color = Color(0xFFCBE3FB),
                        center = Offset(midW, midH),
                        radius = 800f
                    )

                    // Historic parks
                    drawRect(
                        color = Color(0xFFAFE1AF),
                        topLeft = Offset(midW - 300f, midH - 1200f),
                        size = androidx.compose.ui.geometry.Size(350f, 250f)
                    )

                    // Streets grids
                    val gridRange = -10..10
                    for (i in gridRange) {
                        drawLine(
                            color = Color.White,
                            start = Offset(midW + (i * 240f), midH - 1600f),
                            end = Offset(midW + (i * 240f), midH + 1600f),
                            strokeWidth = 6f
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(midW - 1600f, midH + (i * 280f)),
                            end = Offset(midW + 1600f, midH + (i * 280f)),
                            strokeWidth = 6f
                        )
                    }

                    // Iconic Pichincha range decor element
                    drawLine(
                        color = Color(0x3064748B),
                        start = Offset(midW - 900f, midH - 400f),
                        end = Offset(midW - 500f, midH - 800f),
                        strokeWidth = 20f
                    )
                    drawLine(
                        color = Color(0x3064748B),
                        start = Offset(midW - 500f, midH - 800f),
                        end = Offset(midW - 100, midH - 400f),
                        strokeWidth = 20f
                    )
                }
        ) {
            // Interactive custom markers layer
            allPlaces.forEach { place ->
                // Map coordinate positioning conversion
                val mapScaleX = 14000f
                val mapScaleY = 14000f

                // Reference coordinates: Center around Quito Plaza Grande (-0.2198, -78.5122)
                val pixelX = ((place.longitud - (-78.5122)) * mapScaleX).toFloat() + (this.hashCode() % 10) // slight variance
                val pixelY = -((place.latitud - (-0.2198)) * mapScaleY).toFloat()

                val boxOffsetX = (1080 / 2) + mapOffsetX + pixelX
                val boxOffsetY = (1920 / 2) + mapOffsetY + pixelY

                Box(
                    modifier = Modifier
                        .offset { IntOffset(boxOffsetX.roundToInt(), boxOffsetY.roundToInt()) }
                        .size(64.dp)
                        .clickable { viewModel.selectLugarOnMap(place) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // High resolution picture pinned
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(
                                    3.dp,
                                    if (selectedLugar?.id == place.id) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.primary,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = place.imagen,
                                contentDescription = place.nombre,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                            )
                        }

                        // Little marker triangle beak pointer
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Marker pointer",
                            tint = if (selectedLugar?.id == place.id) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(24.dp)
                                .offset(y = (-6).dp)
                        )
                    }
                }
            }

            // User location pulse coordinate (-0.2200, -78.5120)
            val userLocationX = ((userLoc.second - (-78.5122)) * 14000f).toFloat()
            val userLocationY = -((userLoc.first - (-0.2198)) * 14000f).toFloat()

            val uOffsetX = (1080 / 2) + mapOffsetX + userLocationX
            val uOffsetY = (1920 / 2) + mapOffsetY + userLocationY

            Box(
                modifier = Modifier
                    .offset { IntOffset(uOffsetX.roundToInt(), uOffsetY.roundToInt()) }
                    .size(28.dp),
                contentAlignment = Alignment.Center
            ) {
                // Pulse Animation effect mocked beautifully via drawing
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                )
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }

        // Top Search Floating overlay
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(20.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search map Icon",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.width(12.dp))

                var localSearch by remember { mutableStateOf("") }
                BasicTextField(
                    value = localSearch,
                    onValueChange = {
                        localSearch = it
                        viewModel.setSearchQuery(it)
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    decorationBox = { innerTextField ->
                        if (localSearch.isEmpty()) {
                            Text(
                                text = getTranslation("search_placeholder", lang),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                fontSize = 16.sp
                            )
                        }
                        innerTextField()
                    }
                )

                // Profile clip
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuD02Kx6fTKLXeXyqWHmv_r_Nh3KZ6BZ-fe2E0jjx0xy3qsbA7b4ILCOiDZPPBIldWTthER9jZqG_VCWt8yvA5I83BUKd1jVS34zRusg6pOK-oDjtqLFzM4OQmD3RQ5y2HuQa6CIvNpPYcF_tsdTv3b_RsQCCfTSUlNpFf6M98ZChfEJFqWQjbKLzSBTMJtNMABFpQ7ShywJ6hsQL-AW3OuPcCffm_okndfTZxTswztvtKqMH-Mq0r_9_2YdAnzG7UCIHNbIKHvWkY9J",
                    contentDescription = "Profile avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                )
            }
        }

        // Float GPS My Location FAB anchor
        IconButton(
            onClick = {
                // Center map to user details
                mapOffsetX = 0f
                mapOffsetY = 0f
                // Fire location solver
                viewModel.requestLocationUpdates()
                Toast.makeText(context, "Buscando ubicación GPS...", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 270.dp) // Float above details sheet
                .background(Color.White, CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .size(56.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "My GPS Location indicator icon",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }

        // Animated Sliding Bottom Sheet (Nearest / Selected Place)
        selectedLugar?.let { lugar ->
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 90.dp, start = 20.dp, end = 20.dp)
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Pull Handle drawer
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(width = 40.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Place image clip
                        AsyncImage(
                            model = lugar.imagen,
                            contentDescription = lugar.nombre,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = getTranslation("near_you", lang),
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )

                                Icon(
                                    imageVector = if (savedIds.contains(lugar.id)) Icons.Default.Bookmark else Icons.Outlined.Bookmark,
                                    contentDescription = "Bookmark",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { viewModel.toggleSavePlace(lugar.id) }
                                )
                            }

                            Text(
                                text = lugar.nombre,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1,
                                modifier = Modifier.clickable { onNavigateToLugar(lugar.id) }
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Coordinates",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )

                                Text(
                                    text = "Quito • ${placeDistanceText(userLoc, Pair(lugar.latitud, lugar.longitud))}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Star ratings score",
                                    tint = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )

                                Text(
                                    text = "4.8",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "(${getTranslation("ratings", lang)})",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Buttons Call to Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                launchRouteIntent(context, userLoc, lugar)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Directions,
                                    contentDescription = "Navigate"
                                )
                                Text(
                                    text = getTranslation("how_to_get", lang),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                Toast.makeText(context, getTranslation("shared", lang), Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(56.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share Button link",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

// Distance helper tool
fun placeDistanceText(user: Pair<Double, Double>, dest: Pair<Double, Double>): String {
    // Simple Euclidean distance projection scaled physically to km
    val dx = (dest.second - user.second) * 85.0
    val dy = (dest.first - user.first) * 111.0
    val distanceKm = java.lang.Math.sqrt(dx * dx + dy * dy)

    return if (distanceKm < 1.0) {
        "${(distanceKm * 1000).roundToInt()}m"
    } else {
        String.format("%.1fkm", distanceKm)
    }
}

// real intent routes launcher
fun launchRouteIntent(context: android.content.Context, user: Pair<Double, Double>, lugar: Lugar) {
    try {
        // Create full Navigation URI starting from current user coordinates
        val routeUrl = "https://www.google.com/maps/dir/?api=1&origin=${user.first},${user.second}&destination=${lugar.latitud},${lugar.longitud}&travelmode=driving"
        
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(routeUrl))
        intent.setClassName("com.google.android.apps.maps", "com.google.android.maps.MapsActivity")
        context.startActivity(intent)
    } catch (e: Exception) {
        // Fallback standard maps URL launcher that is foolproof offline & browser
        val webUrl = "https://www.google.com/maps/dir/?api=1&destination=${lugar.latitud},${lugar.longitud}"
        val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webUrl))
        context.startActivity(fallbackIntent)
    }
}

// 4. Detailed Tourist Spot Screen (Exact matches Basílica layout visual checklist!)
@Composable
fun DetailScreen(
    lugarId: Int,
    viewModel: QuitoViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lang by viewModel.currentLanguage.collectAsState()
    val isEnglish = lang == Language.EN

    // Observe our specific place & its points of interest
    val places by viewModel.allLugares.collectAsState()
    val place = places.find { it.id == lugarId }

    if (place == null) {
        // Fallback loading or error
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val puntosDeInteres by viewModel.getPuntosDeInteres(place.id).collectAsState(initial = emptyList())
    val userLoc by viewModel.userLocation.collectAsState()

    // Modals parameters for point clicked popup
    var activePuntoModal by remember { mutableStateOf<PuntoInteres?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // Immersive hero image header with back float button
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(390.dp)
                ) {
                    AsyncImage(
                        model = place.imagen,
                        contentDescription = place.nombre,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Scrim gradient
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.45f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.8f)
                                    )
                                )
                            )
                    )

                    // Back Float Button
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(20.dp)
                            .background(Color.White.copy(alpha = 0.3f), CircleShape)
                            .size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    // Content headers aligned to the bottom of the picture card
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondary)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = place.getSubtitulo(isEnglish),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = place.nombre,
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 38.sp
                        )
                    }
                }
            }

            // Quick Info horizontal Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Schedule Chip
                    InfoChipItem(
                        icon = Icons.Outlined.Schedule,
                        label = place.getHoras()
                    )

                    // Category Chip
                    InfoChipItem(
                        icon = Icons.Outlined.Church,
                        label = place.categoria
                    )

                    // Price Chip
                    InfoChipItem(
                        icon = Icons.Outlined.Payments,
                        label = place.getPrecio()
                    )
                }
            }

            // Description / Historia Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = getTranslation("history", lang),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isEnglish) place.descripcion_en else place.descripcion_es,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Justify
                    )

                    // Extra legendary quoted highlight for the Basilica or place
                    if (place.id == 1) {
                        Spacer(modifier = Modifier.height(16.dp))
                        val dividerColor = MaterialTheme.colorScheme.secondary
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.08f))
                                .drawBehind {
                                    drawLine(
                                        color = dividerColor,
                                        start = Offset(0f, 0f),
                                        end = Offset(0f, size.height),
                                        strokeWidth = 12f
                                    )
                                }
                                .padding(16.dp)
                        ) {
                            Text(
                                text = if (isEnglish) {
                                    "\"It is said that the day the Basilica is completed, Ecuador will disappear as a free state.\""
                                } else {
                                    "\"Se dice que el día que se termine de construir la Basílica por completo, el Ecuador desaparecerá como estado libre.\""
                                },
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Bento-grid beautiful Points of Interest Section
            if (puntosDeInteres.isNotEmpty()) {
                item {
                    Text(
                        text = getTranslation("points_of_interest", lang),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp)
                    )
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        puntosDeInteres.forEach { punto ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activePuntoModal = punto },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(0.85f)
                                    ) {
                                        Text(
                                            text = punto.getLocalizedTitulo(isEnglish),
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = punto.getLocalizedDescripcion(isEnglish),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "More details info icon pointer",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.weight(0.15f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Get Directions call to action button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.9f),
                            Color.White
                        )
                    )
                )
                .padding(20.dp)
                .navigationBarsPadding()
        ) {
            Button(
                onClick = {
                    launchRouteIntent(context, userLoc, place)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color.White
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = "Map trace route"
                    )
                    Text(
                        text = getTranslation("how_to_get", lang),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Open redirection",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Point of Interest Detail Dialog Modal
        activePuntoModal?.let { punto ->
            AlertDialog(
                onDismissRequest = { activePuntoModal = null },
                confirmButton = {
                    TextButton(onClick = { activePuntoModal = null }) {
                        Text("OK", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                    }
                },
                title = {
                    Text(
                        text = punto.getLocalizedTitulo(lang == Language.EN),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                text = {
                    Text(
                        text = punto.getLocalizedDescripcion(lang == Language.EN),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = Color.White
            )
        }
    }
}

@Composable
fun InfoChipItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.padding(end = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// 5. Saved Favorites Places Screen list
@Composable
fun SavedPlacesScreen(
    viewModel: QuitoViewModel,
    onNavigateToLugar: (Int) -> Unit
) {
    val lang by viewModel.currentLanguage.collectAsState()
    val savedIds by viewModel.savedPlaceIds.collectAsState()
    val allPlaces by viewModel.allLugares.collectAsState()

    val savedPlaces = allPlaces.filter { savedIds.contains(it.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = getTranslation("saved_places", lang),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(20.dp)
        )

        if (savedPlaces.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = "Empty Favorites",
                    tint = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(80.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = getTranslation("no_saved", lang),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = getTranslation("tap_to_save", lang),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                items(savedPlaces) { place ->
                    FeaturedPlaceCard(
                        lugar = place,
                        isEnglish = lang == Language.EN,
                        onClick = { onNavigateToLugar(place.id) },
                        onFavoriteClick = { viewModel.toggleSavePlace(place.id) }
                    )
                }
            }
        }
    }
}

// 6. Categories List Screen
@Composable
fun CategoriesScreen(
    viewModel: QuitoViewModel,
    onNavigateToCategoryFilter: (String) -> Unit
) {
    val lang by viewModel.currentLanguage.collectAsState()
    val isEnglish = lang == Language.EN

    // Explicit visual layout cards with beautiful distinct images matching design specification
    val categoryCards = listOf(
        Pair("Iglesias", "https://lh3.googleusercontent.com/aida-public/AB6AXuBIwMC-5uYuyUir-dvicIYeMD70rpiN7BNLUW2XqhV7nxIX7uyQacqflgDZJI2pveSq0Fq0frJMaPOemzajs5VE_HqkkK6FO2mlH1cJRFezQZyEDYy3p8DMv6UVbI1YuzNIiNwWNt8BlROvk0Vb2y930ty-Po-CDKzYX33KGAjuXJx_pijrnY_-D48iG8NDuYMHnoGJ7iP5---eQHpZ5GmfKCehXR_LN7RBr43jSFx0MXnS0_Lj5b7KjZWaXz5FLMLsEGkeMbkYv1Tl"),
        Pair("Centros históricos", "https://lh3.googleusercontent.com/aida-public/AB6AXuCwwkdjgXqV_Kjmlxt1rBNAM0hJPfGWzaX1VTMid-kWEUeJNgv-ybPudjdHO-tJeVuhbgWA4odzPpnk6Ej81CHiCVNjTuQ4PkG8v1574PR-CkfpXcIZNJszbsEkOzix9uZyMnx0dbtr2JHUFGjN9MDiw04z6LbdSZx2ltj0Do7aiTqhQARKYW_UKqkHblgBln0CdLe6ddzJUbB3KDz_zxPcr59GxOe5JXD0RXjev9tzn0olBGmFUsAhYmxB6DVDj7MIa1Osm6eivHGF"),
        Pair("Museos", "https://lh3.googleusercontent.com/aida-public/AB6AXuAjFPXkuh1_5z-Bob9Jyj55c5qhY1haQIpp1EXaYL8WU_zsazfQvRc24Mi7RvYYO5GqOGsvqIfkpzCTMXO1Uj-UXhIbDxMow7H2ACp-iWYbLPFteZfFO8ynLxb2DR1QNjvStqhNJ5WQDLAg8s80tiwXOUpFKG7zCPbmPk-LwQGRQlK8dpshjQbSC3XqKzzI6SDM2gZy_vN-m9w5FnN23oQfzYDq4K57O8IIuZuC4Uz2-VGuO8LqDsj3lOzIv1u7Blb35kZ4CRXn2g5Y"),
        Pair("Parques", "https://lh3.googleusercontent.com/aida-public/AB6AXuAIEscl67jGHn-yyJzfU2cqeMSNH0LQu0XF7BqM8nFZ92KEThMa-cBPMLdgCbhAskN85agNy2yHVndMIUP3SnYYJmGeP-_OGxMt16SarKOG76YCkh70yUE0PwZ7TuVnbyNYefsJ8gUnjLcD6-sKS18cP8GIuioos7zJLvye6nq491QRcBtkj-KAQUAAKZ0m1CBHLW29ICCWcI_H-HA9BtxUYvlCRME_2NZOmHlNiuLQNaocNVz-Jrtu9BxRUW8FyNk5K9a1RLGHrOnX"),
        Pair("Miradores", "https://lh3.googleusercontent.com/aida-public/AB6AXuACVnNMKN2f81Eq29qFZOUDRsdxjP5HWttqsD7rCm_Z1-uFmI6VXVpbF5ldAf4o6R9QCkhU6l6V5TeiCyJA3ygCEGzQaxKjfyoBvWeRfSqM3z_KZz3UQczH5Ry1P_udOfBWq0DaBHLrWfH-_vdYydC4z6-rt6BvscQn0Ve7k_ddl2jLKHHpfNDZIeKbpgka2XsIlLc5GiUFRd8YWfpdVFNmPA2KEEx2jFCyTTAtBuwbXKWKADEHx4_FoiLCNtTY1IkUIs7ypWukD-2A"),
        Pair("Monumentos", "https://lh3.googleusercontent.com/aida-public/AB6AXuB9VHhpc3nqPqI95U-Iv9rZXYkghnr4EyVILWfGP_N9LkJkXApsr3rrCNUCDyRVOTY1ebrIIlnPkf_Zd_-dELgFGG7ctA9tnsRgUO2oZm9vN5SaqyPT_wk4MjuUr4XcRkREvHnJoNsnbfU5JGm3sTNvzC77yqHHDVQ8BFGYRoRQktwVE3lcM3ZEVljrgate577FI2LMNK-1hEiqpVACt1wy5K4B3BltRN69dFjbV0EYOb88feSG6SzAmnoFheceLFEh_SfRNVw1VBBR")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = getTranslation("categories", lang),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(20.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(categoryCards) { cat ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onNavigateToCategoryFilter(cat.first) }
                ) {
                    AsyncImage(
                        model = cat.second,
                        contentDescription = cat.first,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.75f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = cat.first.uppercase(),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}
