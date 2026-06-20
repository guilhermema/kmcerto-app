package com.guilherme.kmcerto.login

import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guilherme.kmcerto.network.RetrofitClient
import com.guilherme.kmcerto.network.TokenManager

val KmRed = Color(0xFFCC0000)
val KmBlack = Color(0xFF1A1A1A)
val KmGray = Color(0xFFF5F5F5)

@Composable
fun LoginScreen(
    tokenManager: TokenManager,
    onLoginSuccess: () -> Unit,
    onNavigateToRegistro: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KmBlack),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo
            Text(
                text = "Km",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Certo",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = KmRed
            )
            Text(
                text = "Gestão de Veículos",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 48.dp)
            )

            // Campo email
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("E-mail", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KmRed,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = KmRed
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo senha
            OutlinedTextField(
                value = senha,
                onValueChange = { senha = it },
                label = { Text("Senha", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KmRed,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = KmRed
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Mensagem de erro
            if (erro.isNotEmpty()) {
                Text(text = erro, color = KmRed, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botão entrar
            Button(
                onClick = {
                    if (email.isBlank() || senha.isBlank()) {
                        erro = "Preencha todos os campos."
                        return@Button
                    }
                    carregando = true
                    erro = ""
                    scope.launch {
                        try {
                            val response = RetrofitClient.api.login(
                                com.guilherme.kmcerto.model.LoginRequest(email.trim(), senha)
                            )
                            if (response.isSuccessful && response.body() != null) {
                                val body = response.body()!!
                                tokenManager.salvarToken(
                                    body.token,
                                    body.usuario.id,
                                    body.usuario.nome
                                )
                                onLoginSuccess()
                            } else {
                                erro = "Email ou senha incorretos."
                            }
                        } catch (e: Exception) {
                            erro = "Erro de conexão. Verifique se a API está rodando."
                        }
                        carregando = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KmRed),
                shape = RoundedCornerShape(8.dp),
                enabled = !carregando
            ) {
                if (carregando) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("ENTRAR", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Link para registro
            TextButton(onClick = onNavigateToRegistro) {
                Text("Não tem conta? Cadastre-se", color = Color.Gray)
            }
        }
    }
}