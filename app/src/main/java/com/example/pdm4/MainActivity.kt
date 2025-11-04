package com.example.trickortreattracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState

// ==================== ACTIVITY PRINCIPAL ====================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaHalloween {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppHalloween()
                }
            }
        }
    }
}

// ==================== TEMA ====================
@Composable
fun TemaHalloween(
    temaEscuro: Boolean = isSystemInDarkTheme(),
    conteudo: @Composable () -> Unit
) {
    val coresEscuras = darkColorScheme(
        primary = Color(0xFFFF6B35),
        onPrimary = Color.White,
        secondary = Color(0xFF6A0572),
        background = Color(0xFF1A1A1A),
        surface = Color(0xFF2A2A2A),
        onSurface = Color.White
    )

    val coresClaras = lightColorScheme(
        primary = Color(0xFFFF6B35),
        onPrimary = Color.White,
        secondary = Color(0xFF6A0572),
        background = Color.White,
        surface = Color(0xFFFFF8F0),
        onSurface = Color.Black
    )

    MaterialTheme(
        colorScheme = if (temaEscuro) coresEscuras else coresClaras,
        content = conteudo
    )
}

// ==================== NAVEGAÇÃO ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppHalloween() {
    val navController = rememberNavController()
    val rotaAtual = navController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "🎃 Rastreador Halloween",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFF6B35),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFFFF6B35).copy(alpha = 0.9f)
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, "Início") },
                    label = { Text("Casas") },
                    selected = rotaAtual == "inicio",
                    onClick = { navController.navigate("inicio") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFFFF8C42),
                        unselectedIconColor = Color.White.copy(alpha = 0.6f),
                        unselectedTextColor = Color.White.copy(alpha = 0.6f)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Add, "Adicionar") },
                    label = { Text("Adicionar") },
                    selected = rotaAtual == "adicionar",
                    onClick = { navController.navigate("adicionar") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFFFF8C42),
                        unselectedIconColor = Color.White.copy(alpha = 0.6f),
                        unselectedTextColor = Color.White.copy(alpha = 0.6f)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.ShowChart, "Stats") },
                    label = { Text("Estatísticas") },
                    selected = rotaAtual == "estatisticas",
                    onClick = { navController.navigate("estatisticas") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFFFF8C42),
                        unselectedIconColor = Color.White.copy(alpha = 0.6f),
                        unselectedTextColor = Color.White.copy(alpha = 0.6f)
                    )
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "inicio",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("inicio") {
                TelaInicio(
                    aoNavegarParaAdicionar = { navController.navigate("adicionar") }
                )
            }
            composable("adicionar") {
                TelaAdicionar(
                    aoCasaAdicionada = {
                        navController.navigate("inicio") {
                            popUpTo("inicio") { inclusive = true }
                        }
                    }
                )
            }
            composable("estatisticas") {
                TelaEstatisticas()
            }
        }
    }
}