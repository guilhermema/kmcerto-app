package com.guilherme.kmcerto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.guilherme.kmcerto.abastecimento.AbastecimentoScreen
import com.guilherme.kmcerto.dashboard.DashboardScreen
import com.guilherme.kmcerto.login.LoginScreen
import com.guilherme.kmcerto.login.RegistroScreen
import com.guilherme.kmcerto.model.Veiculo
import com.guilherme.kmcerto.network.TokenManager
import com.guilherme.kmcerto.ui.theme.KmCertoTheme
import com.guilherme.kmcerto.veiculo.VeiculoScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import com.guilherme.kmcerto.abastecimento.HistoricoAbastecimentoScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(applicationContext)

        // Verifica se já tem token salvo para decidir tela inicial
        val tokenSalvo = runBlocking { tokenManager.token.first() }
        val telaInicial = if (!tokenSalvo.isNullOrEmpty()) "dashboard" else "login"

        setContent {
            KmCertoTheme {
                val navController = rememberNavController()
                var veiculoSelecionado by remember { mutableStateOf<Veiculo?>(null) }

                NavHost(navController = navController, startDestination = telaInicial) {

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
                                onVerHistorico = { navController.navigate("historico_abastecimento") } // CORRIGIDO: Agora o clique do botão abre a tela de histórico!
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