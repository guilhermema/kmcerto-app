package com.guilherme.kmcerto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.guilherme.kmcerto.abastecimento.AbastecimentoScreen
import com.guilherme.kmcerto.abastecimento.HistoricoAbastecimentoScreen
import com.guilherme.kmcerto.components.SplashScreen // Import da nova Splash
import com.guilherme.kmcerto.dashboard.DashboardScreen
import com.guilherme.kmcerto.login.LoginScreen
import com.guilherme.kmcerto.login.RegistroScreen
import com.guilherme.kmcerto.model.Veiculo
import com.guilherme.kmcerto.network.TokenManager
import com.guilherme.kmcerto.ui.theme.KmCertoTheme
import com.guilherme.kmcerto.veiculo.VeiculoScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(applicationContext)

        setContent {
            KmCertoTheme {
                val navController = rememberNavController()
                var veiculoSelecionado by remember { mutableStateOf<Veiculo?>(null) }

                // O startDestination agora inicia estritamente na Splash Screen
                NavHost(navController = navController, startDestination = "splash") {

                    composable("splash") {
                        SplashScreen(
                            tokenManager = tokenManager,
                            onNavigateToLogin = {
                                navController.navigate("login") {
                                    popUpTo("splash") { inclusive = true } // Remove a splash da pilha
                                }
                            },
                            onNavigateToDashboard = {
                                navController.navigate("dashboard") {
                                    popUpTo("splash") { inclusive = true } // Remove a splash da pilha
                                }
                            }
                        )
                    }

                    composable("login") {
                        LoginScreen(
                            tokenManager = tokenManager,
                            onLoginSuccess = {
                                navController.navigate("dashboard") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateToRegistro = {
                                navController.navigate("registro")
                            }
                        )
                    }

                    composable("registro") {
                        RegistroScreen(
                            onRegistroSuccess = {
                                navController.navigate("login") {
                                    popUpTo("registro") { inclusive = true }
                                }
                            },
                            onNavigateToLogin = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("dashboard") {
                        DashboardScreen(
                            tokenManager = tokenManager,
                            onVeiculoClick = { veiculo ->
                                veiculoSelecionado = veiculo
                                navController.navigate("veiculo")
                            },
                            onLogout = {
                                navController.navigate("login") {
                                    popUpTo("dashboard") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("veiculo") {
                        veiculoSelecionado?.let { veiculo ->
                            VeiculoScreen(
                                veiculo = veiculo,
                                tokenManager = tokenManager,
                                onBack = { navController.popBackStack() },
                                onAbastecimento = { navController.navigate("abastecimento") },
                                onVerHistorico = { navController.navigate("historico_abastecimento") }
                            )
                        }
                    }

                    composable("abastecimento") {
                        veiculoSelecionado?.let { veiculo ->
                            AbastecimentoScreen(
                                veiculo = veiculo,
                                tokenManager = tokenManager,
                                onBack = { navController.popBackStack() },
                                onSuccess = { navController.popBackStack() }
                            )
                        }
                    }

                    composable("historico_abastecimento") {
                        veiculoSelecionado?.let { veiculo ->
                            HistoricoAbastecimentoScreen(
                                veiculo = veiculo,
                                tokenManager = tokenManager,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}