package com.guilherme.kmcerto.abastecimento

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guilherme.kmcerto.login.KmBlack
import com.guilherme.kmcerto.login.KmRed
import com.guilherme.kmcerto.model.Abastecimento
import com.guilherme.kmcerto.model.Veiculo
import com.guilherme.kmcerto.network.RetrofitClient
import com.guilherme.kmcerto.network.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

fun formatarDataIso(dataCrua: String?): String {
    if (dataCrua.isNullOrEmpty()) return "--/--/----"
    return try {
        val apenasData = dataCrua.take(10)
        val partes = apenasData.split("-")
        "${partes[2]}/${partes[1]}/${partes[0]}"
    } catch (e: Exception) {
        dataCrua
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoricoAbastecimentoScreen(
    veiculo: Veiculo,
    tokenManager: TokenManager,
    onBack: () -> Unit
) {
    var abastecimentos by remember { mutableStateOf<List<Abastecimento>>(emptyList()) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun carregarDadosReais() {
        scope.launch(Dispatchers.IO) {
            try {
                val token = tokenManager.token.first() ?: ""
                val response = RetrofitClient.api.getAbastecimentos("Bearer $token", veiculo.id)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        abastecimentos = response.body() ?: emptyList()
                    } else {
                        erro = "Erro ao carregar histórico da API."
                    }
                    carregando = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    erro = "Falha na conexão com o servidor."
                    carregando = false
                }
            }
        }
    }

    LaunchedEffect(veiculo.id) {
        carregarDadosReais()
    }

    Scaffold(
        containerColor = KmBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Histórico — ${veiculo.modelo.uppercase()}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111111))
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(KmBlack)
        ) {
            if (carregando) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = KmRed
                )
            } else if (erro.isNotEmpty()) {
                Text(
                    text = erro,
                    color = KmRed,
                    modifier = Modifier.align(Alignment.Center),
                    fontWeight = FontWeight.Medium
                )
            } else if (abastecimentos.isEmpty()) {
                Text(
                    text = "Nenhum abastecimento para este veículo.",
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Center),
                    fontSize = 14.sp
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(abastecimentos) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Data: ${formatarDataIso(item.data)}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = item.tipo_combustivel ?: "Não Informado",
                                        color = KmRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFF2D2D2D))

                                val kmAbastecimento = item.km_no_abastecimento ?: 0.0
                                val litrosAbastecimento = item.litros ?: 0.0
                                val valorPagoSeguro = item.valor_pago ?: 0.0
                                val consumoSeguro = item.consumo_calculado ?: 0.0
                                val custoKmSeguro = item.custo_por_km ?: 0.0

                                Text(text = "KM no Abastecimento: ${kmAbastecimento.toInt()} km", color = Color.LightGray, fontSize = 13.sp)
                                Text(text = "Quantidade Injetada: ${String.format("%.2f", litrosAbastecimento)} Litros", color = Color.LightGray, fontSize = 13.sp)
                                Text(text = "Valor Total Pago: R$ ${String.format("%.2f", valorPagoSeguro)}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)

                                if (consumoSeguro > 0) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(text = "MÉDIA DE CONSUMO", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "${String.format("%.2f", consumoSeguro)} km/l",
                                                color = Color(0xFF64B5F6),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(text = "CUSTO POR KM", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "R$ ${String.format("%.2f", custoKmSeguro)}",
                                                color = Color.LightGray,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Consumo: (Primeiro abastecimento registrado)",
                                        color = Color.Gray,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}