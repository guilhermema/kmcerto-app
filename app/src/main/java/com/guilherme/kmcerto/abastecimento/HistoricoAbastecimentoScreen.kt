package com.guilherme.kmcerto.abastecimento

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.guilherme.kmcerto.model.Veiculo
import com.guilherme.kmcerto.network.TokenManager

data class RegistroAbastecimento(
    val id: String,
    val data: String,
    val km: Double,
    val litros: Double,
    val valor: Double,
    val combustivel: String,
    val consumo: String?,
    val custoKm: String?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoricoAbastecimentoScreen(
    veiculo: Veiculo,
    tokenManager: TokenManager, // Mantido para não quebrar a chamada na MainActivity
    onBack: () -> Unit
) {
    // Dados de exemplo baseados nos testes reais do seu banco
    val listaMockada = listOf(
        RegistroAbastecimento("039da3f1", "2026-06-20", 1100.0, 10.0, 60.0, "GASOLINA", "10.000", "0.6000"),
        RegistroAbastecimento("285d833f", "2026-06-20", 1000.0, 10.0, 60.0, "GASOLINA", null, null)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Histórico - ${veiculo.modelo}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(listaMockada) { registro ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Data: ${registro.data}", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "KM Atual: ${registro.km} km")
                        Text(text = "Quantidade: ${registro.litros} Litros")
                        Text(text = "Valor Pago: R$ ${registro.valor}")
                        Text(text = "Combustível: ${registro.combustivel}")

                        Spacer(modifier = Modifier.height(8.dp))
                        if (registro.consumo != null) {
                            Text(
                                text = "Consumo Médio: ${registro.consumo} km/l",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Custo por KM: R$ ${registro.custoKm}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        } else {
                            Text(
                                text = "Consumo: (Primeiro abastecimento do veículo)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }
    }
}