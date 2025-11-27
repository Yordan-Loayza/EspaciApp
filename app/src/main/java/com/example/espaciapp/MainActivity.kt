package com.example.espaciapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.espaciapp.data.model.ParkingSpace
import com.example.espaciapp.ui.components.ConfigDialog
import com.example.espaciapp.ui.theme.*
import com.example.espaciapp.viewmodel.ParkingViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EspaciAppTheme {
                EspaciAppScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EspaciAppScreen(
    viewModel: ParkingViewModel = viewModel()
) {
    var selectedZone by remember { mutableStateOf("A") }
    var isVisible by remember { mutableStateOf(false) }
    var showConfigDialog by remember { mutableStateOf(false) }

    // Observar datos del ViewModel
    val parkingSpaces by viewModel.parkingSpaces.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val esp32Ip by viewModel.esp32Ip.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    // Animación de entrada
    LaunchedEffect(Unit) {
        delay(50)
        isVisible = true
    }

    val availableSpaces = parkingSpaces.count { it.isAvailable }
    val totalSpaces = parkingSpaces.size.coerceAtLeast(1)

    // Mostrar diálogo de configuración
    if (showConfigDialog) {
        ConfigDialog(
            currentIp = esp32Ip,
            onDismiss = { showConfigDialog = false },
            onConfirm = { newIp ->
                viewModel.updateEsp32Ip(newIp)
                showConfigDialog = false
                viewModel.testConnection()
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "EspaciApp",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = White
                        )
                        Text(
                            text = "Smart Parking",
                            fontSize = 14.sp,
                            color = White.copy(alpha = 0.9f)
                        )
                    }
                },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Logo",
                        tint = White,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        // Indicador de conexión con animación
                        ConnectionIndicator(isConnected = isConnected)
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        // Botón de configuración
                        IconButton(onClick = { showConfigDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Configuración",
                                tint = White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isConnected) PrimaryBlue else DisconnectedGray
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundGray)
        ) {
            // Card de información con glassmorphism
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn() + slideInVertically()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "📊 Estado en Tiempo Real",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            InfoItem(
                                icon = "✅",
                                label = "Libres",
                                value = "$availableSpaces",
                                color = AvailableGreen
                            )
                            
                            InfoItem(
                                icon = "🚗",
                                label = "Ocupados",
                                value = "${totalSpaces - availableSpaces}",
                                color = OccupiedRed
                            )
                        }
                        
                        if (parkingSpaces.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            val space = parkingSpaces.first()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                InfoItem(
                                    icon = "📏",
                                    label = "Distancia",
                                    value = "${space.distance} cm",
                                    color = PrimaryBlue
                                )
                                
                                InfoItem(
                                    icon = "📍",
                                    label = "Espacio",
                                    value = space.id,
                                    color = PrimaryBlue
                                )
                            }
                        }
                    }
                }
            }

            // Grid de espacios con animación escalonada
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(parkingSpaces, key = { it.id }) { space ->
                    AnimatedParkingSpaceCard(space)
                }
            }
        }
    }
}

@Composable
fun ConnectionIndicator(isConnected: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isConnected) 1.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.Wifi,
            contentDescription = "WiFi",
            tint = if (isConnected) ConnectedGreen else White,
            modifier = Modifier
                .size(20.dp)
                .scale(if (isConnected) scale else 1f)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (isConnected) "En línea" else "Desconectado",
            color = White,
            fontSize = 13.sp,
            fontWeight = if (isConnected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
fun InfoItem(
    icon: String,
    label: String,
    value: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = icon,
            fontSize = 24.sp
        )
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextGray
        )
    }
}

@Composable
fun AnimatedParkingSpaceCard(space: ParkingSpace) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(50)
        isVisible = true
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + scaleIn()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = if (space.isAvailable) 6.dp else 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = if (space.isAvailable) {
                            Brush.verticalGradient(
                                colors = listOf(AvailableGreen, AvailableGreenLight)
                            )
                        } else {
                            Brush.verticalGradient(
                                colors = listOf(OccupiedRed, OccupiedOrange)
                            )
                        }
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header con ID
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🚗 ${space.id}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = White
                        )
                        
                        // Badge de estado con animación
                        val infiniteTransition = rememberInfiniteTransition(label = "badge")
                        val alpha by infiniteTransition.animateFloat(
                            initialValue = 0.7f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(800),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "alpha"
                        )
                        
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = White.copy(alpha = if (!space.isAvailable) alpha else 0.3f)
                        ) {
                            Text(
                                text = if (space.isAvailable) "●" else "●",
                                color = if (space.isAvailable) AvailableGreenDark else OccupiedRedDark,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    
                    // Información central
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Mostrar tiempo de ocupación si está ocupado
                        if (!space.isAvailable && space.occupiedSince != null) {
                            Text(
                                text = "⏱️ ${space.getFormattedOccupiedTime()}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = White.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        
                        // Distancia
                        Text(
                            text = "📏 ${space.distance} cm",
                            fontSize = 13.sp,
                            color = White.copy(alpha = 0.85f)
                        )
                    }
                    
                    // Estado
                    Text(
                        text = if (space.isAvailable) "✨ LIBRE" else "🔴 OCUPADO",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}