package com.guilherme.kmcerto

import android.net.Uri
import androidx.annotation.OptIn
import androidx.annotation.RawRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun CriativosCarrossel(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val videos = remember {
        listOf(
            R.raw.video_anuncio,
            R.raw.video_posto,
            R.raw.video_painel
        )
    }

    val pagerState = rememberPagerState(pageCount = { videos.size })
    val coroutineScope = rememberCoroutineScope()

    // 1. INSTÂNCIA ÚNICA GLOBAL: Criamos apenas UM player para o carrossel inteiro
    val sharedExoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
        }
    }

    // Listener para detectar o fim do vídeo e passar de página
    DisposableEffect(sharedExoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    coroutineScope.launch {
                        val nextPage = (pagerState.currentPage + 1) % videos.size
                        pagerState.animateScrollToPage(nextPage)
                    }
                }
            }
        }
        sharedExoPlayer.addListener(listener)
        onDispose {
            sharedExoPlayer.removeListener(listener)
            sharedExoPlayer.release()
        }
    }

    // 2. CONTROLE DE TROCA DE MÍDIA: Quando a página mudar, apenas atualizamos a mídia do mesmo player
    LaunchedEffect(key1 = pagerState.currentPage) {
        val currentVideoRes = videos[pagerState.currentPage]
        val videoUri = Uri.parse("android.resource://${context.packageName}/$currentVideoRes")

        sharedExoPlayer.stop()
        sharedExoPlayer.clearMediaItems()
        sharedExoPlayer.setMediaItem(MediaItem.fromUri(videoUri))
        sharedExoPlayer.seekTo(0)
        sharedExoPlayer.playWhenReady = true
        sharedExoPlayer.prepare()
    }

    HorizontalPager(
        state = pagerState,
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        pageSpacing = 12.dp
    ) { page ->
        Card(
            modifier = Modifier.fillMaxSize(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            if (pagerState.currentPage == page) {
                // Vincula o player único à view que está visível no momento
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = sharedExoPlayer
                            useController = false
                            videoSurfaceView?.setOnTouchListener { _, _ -> true }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black))
            }
        }
    }
}