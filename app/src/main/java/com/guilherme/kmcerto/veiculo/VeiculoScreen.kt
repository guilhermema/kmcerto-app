package com.guilherme.kmcerto.veiculo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guilherme.kmcerto.login.KmBlack
import com.guilherme.kmcerto.login.KmRed
import com.guilherme.kmcerto.model.Manutencao
import com.guilherme.kmcerto.model.Veiculo
import com.guilherme.kmcerto.network.RetrofitClient
import com.guilherme.kmcerto.network.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VeiculoScreen(
    veiculo: Veiculo,
    tokenManager: TokenManager,
    onBack: () -> Unit,
    onAbastecimento: () -> Unit = {},
    onVerHistorico: () -> Unit = {} // ADICIONADO: Parâmetro para navegar para o histórico
) {
    var manutencoes by remember { mutableStateOf<List<Manutencao>>(emptyList()) }
    var totalGasto by remember { mutableStateOf(0.0) }
    var carregando by remember { mutableStateOf(true) }
    var showAddManutencao by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun carregarManutencoes() {
        scope.launch {
            try {
                val token = tokenManager.token.first() ?: ""
                val response = RetrofitClient.api.getManutencoes("Bearer $token", veiculo.id)
                if (response.isSuccessful) {
                    val dados = response.body()
                    // CORRIGIDO: Extrai a lista de manutencoes e o total do objeto de resposta
                    manutencoes = dados?.manutencoes ?: emptyList()
                    totalGasto = dados?.totalGasto ?: 0.0
                }
            } catch (e: Exception) { }
            carregando = false
        }
    }


    LaunchedEffect(Unit) { carregarManutencoes() }

    Scaffold(
        containerColor = KmBlack,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("${veiculo.marca} ${veiculo.modelo}", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("${veiculo.ano} · Placa ${veiculo.placa}", color = Color.Gray, fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111111))
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddManutencao = true },
                containerColor = KmRed
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar manutenção", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(KmBlack)
        ) {
            item {
                // Linha horizontal para colocar os dois cards principais lado a lado com design premium
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Card 1: Quilometragem Atual
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)), // Cinza escuro discreto
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("QUILOMETRAGEM", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${veiculo.km_atual.toInt()} km", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    // Card 2: Gasto Total Acumulado (ADICIONADO)
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = KmRed), // Vermelho destaque do app
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("TOTAL EM CUSTOS", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            // Exibe a variável totalGasto atualizada em tempo real pela sua API
                            Text("R$ ${String.format("%.2f", totalGasto)}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onAbastecimento,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("+ Registrar Abastecimento", color = KmRed, fontWeight = FontWeight.Bold)
                }
            }

            // ADICIONADO: Botão para abrir o histórico de abastecimentos combinando com seu layout
            item {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onVerHistorico,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2A2A2A)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = KmRed),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Ver Histórico de Abastecimentos", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("MANUTENÇÕES", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            }

            if (carregando) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = KmRed)
                    }
                }
            } else if (manutencoes.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("Nenhuma manutenção registrada", color = Color.Gray)
                    }
                }
            } else {
                items(manutencoes) { manutencao ->
                    ManutencaoCard(manutencao = manutencao)
                }
            }
        }
    }

    if (showAddManutencao) {
        AddManutencaoDialog(
            tokenManager = tokenManager,
            veiculoId = veiculo.id,
            onDismiss = { showAddManutencao = false },
            onSuccess = {
                showAddManutencao = false
                carregando = true
                scope.launch { carregarManutencoes() }
            }
        )
    }
}

@Composable
fun AddManutencaoDialog(
    tokenManager: TokenManager,
    veiculoId: String,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var tipoServico by remember { mutableStateOf("") }
    var custo by remember { mutableStateOf("") }
    var oficina by remember { mutableStateOf("") }
    var observacoes by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val hoje = java.time.LocalDate.now().toString()

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = KmRed, unfocusedBorderColor = Color.Gray,
        focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = KmRed
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF2A2A2A),
        title = { Text("Nova Manutenção", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(value = tipoServico, onValueChange = { tipoServico = it },
                    label = { Text("Tipo de serviço*", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = custo, onValueChange = { custo = it },
                    label = { Text("Custo (R$)", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = fieldColors)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = oficina, onValueChange = { oficina = it },
                    label = { Text("Oficina", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = observacoes, onValueChange = { observacoes = it },
                    label = { Text("Observações", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(), colors = fieldColors)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (tipoServico.isBlank()) return@Button
                    carregando = true
                    scope.launch {
                        try {
                            val token = tokenManager.token.first() ?: ""
                            val response = RetrofitClient.api.criarManutencao(
                                "Bearer $token", veiculoId,
                                com.guilherme.kmcerto.model.ManutencaoRequest(
                                    data = hoje,
                                    tipo_servico = tipoServico,
                                    custo = custo.toDoubleOrNull() ?: 0.0,
                                    oficina = oficina.ifBlank { null },
                                    observacoes = observacoes.ifBlank { null }
                                )
                            )
                            if (response.isSuccessful) onSuccess()
                        } catch (e: Exception) { }
                        carregando = false
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KmRed),
                enabled = !carregando
            ) { Text("Salvar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = Color.Gray) }
        }
    )
}

@Composable
// COLE ESTE BLOCO EXATAMENTE NO FINAL DO ARQUIVO VEICULOSCREEN.KT

fun formatarDataIsoVeiculo(dataCrua: String): String {
    return try {
        val apenasData = dataCrua.take(10)
        val partes = apenasData.split("-")
        "${partes[2]}/${partes[1]}/${partes[0]}"
    } catch (e: Exception) {
        dataCrua
    }
}

@Composable
fun ManutencaoCard(manutencao: Manutencao) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(manutencao.tipo_servico, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)

                // DATA CORRIGIDA: Agora exibe no formato DD/MM/AAAA sem o fuso horário
                Text(formatarDataIsoVeiculo(manutencao.data), color = Color.Gray, fontSize = 12.sp)

                if (!manutencao.oficina.isNullOrEmpty()) {
                    Text(manutencao.oficina, color = Color.Gray, fontSize = 12.sp)
                }

                // ADICIONADO: Exibe a observação da manutenção se ela existir
                if (!manutencao.observacoes.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Obs: ${manutencao.observacoes}",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Text("R$ ${String.format("%.2f", manutencao.custo)}", color = KmRed, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}