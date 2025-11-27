package com.example.espaciapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.espaciapp.data.model.ParkingSpace
import com.example.espaciapp.ui.theme.*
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
fun EspaciAppScreen() {
    var selectedZone by remember { mutableStateOf("A") }
    var isConnected by remember { mutableStateOf(true) }

    // Datos simulados de espacios de estacionamiento
    // En el futuro, estos datos vendrán del Arduino
    val parkingSpaces = remember {
        mutableStateListOf(
            ParkingSpace("A-1", false, 81),
            ParkingSpace("A-2", true, 0),
            ParkingSpace("A-3", false, 42),
            ParkingSpace("A-4", false, 114),
            ParkingSpace("A-5", true, 0),
            ParkingSpace("A-6", false, 57),
            ParkingSpace("A-7", true, 0),
            ParkingSpace("A-8", true, 0),
            ParkingSpace("A-9", false, 25),
            ParkingSpace("A-10", false, 52),
            ParkingSpace("A-11", false, 16),
            ParkingSpace("A-12", true, 0)
        )
    }

    // Simulación de actualización en tiempo real
    // Aquí conectarás con Arduino más adelante
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000) // Actualiza cada 5 segundos
            // TODO: Cuando integres Arduino, aquí leerás los datos reales
        }
    }

    val availableSpaces = parkingSpaces.count { it.isAvailable }
    val totalSpaces = parkingSpaces.size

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
                            text = "Encuentra tu espacio",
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
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = "WiFi",
                            tint = White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isConnected) "Conectado" else "Desconectado",
                            color = White,
                            fontSize = 14.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBlue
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
            // Card de información de zona
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Zona $selectedZone",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Espacios Disponibles",
                        fontSize = 14.sp,
                        color = TextGray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = availableSpaces.toString(),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = AvailableGreen
                            )
                            Text(
                                text = "Libres",
                                fontSize = 14.sp,
                                color = TextGray
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = totalSpaces.toString(),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextGray
                            )
                            Text(
                                text = "Total",
                                fontSize = 14.sp,
                                color = TextGray
                            )
                        }
                    }
                }
            }

            // Botones de zonas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("A", "B", "C", "D").forEach { zone ->
                    Button(
                        onClick = { selectedZone = zone },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedZone == zone) PrimaryBlue else White,
                            contentColor = if (selectedZone == zone) White else TextDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = if (selectedZone == zone) 4.dp else 2.dp
                        )
                    ) {
                        Text(
                            text = "Zona $zone",
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Grid de espacios de estacionamiento
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(parkingSpaces) { space ->
                    ParkingSpaceCard(space)
                }
            }
        }
    }
}

@Composable
fun ParkingSpaceCard(space: ParkingSpace) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (space.isAvailable) AvailableGreen else OccupiedRed
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.DirectionsCar,
                contentDescription = "Auto",
                tint = White,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = space.id,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = White
            )
            if (!space.isAvailable && space.occupiedTime > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${space.occupiedTime} min",
                    fontSize = 14.sp,
                    color = White
                )
            }
        }
    }
}