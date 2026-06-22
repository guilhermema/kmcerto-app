package com.guilherme.kmcerto.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import com.guilherme.kmcerto.login.KmBlack
import com.guilherme.kmcerto.network.TokenManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

@Composable
fun SplashScreen(
    tokenManager: TokenManager,
    onNavigateToLogin: () -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    // Estado de opacidade para a animação de Fade-In
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(key1 = true) {
        // Roda a animação de fade-in por 1000 milissegundos (1 segundo)
        alphaAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )

        // Mantém a logo na tela por mais 1 segundo para dar o efeito profissional
        delay(1000)

        // Checa em segundo plano se o usuário já possui um token de login salvo
        val token = tokenManager.token.first()
        if (!token.isNullOrEmpty()) {
            onNavigateToDashboard() // Tem token ativo -> Vai para o App principal
        } else {
            onNavigateToLogin() // Não tem token -> Vai para o Login
        }
    }

    // Tela de fundo preta com a logo centralizada e animada
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KmBlack),
        contentAlignment = Alignment.Center
    ) {
        KmLogo(
            modifier = Modifier.alpha(alphaAnim.value)
        )
    }
}