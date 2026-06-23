package com.guilherme.kmcerto.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guilherme.kmcerto.CriativosCarrossel
import com.guilherme.kmcerto.login.KmBlack
import com.guilherme.kmcerto.login.KmRed
import com.guilherme.kmcerto.model.Veiculo
import com.guilherme.kmcerto.network.RetrofitClient
import com.guilherme.kmcerto.network.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    tokenManager: TokenManager,
    onVeiculoClick: (Veiculo) -> Unit,
    onLogout: () -> Unit
) {
    var veiculos by remember { mutableStateOf<List<Veiculo>>(emptyList()) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf("") }
    var userName by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Carrega veículos ao abrir a tela
    LaunchedEffect(Unit) {
        try {
            val token = tokenManager.token.first() ?: ""
            userName = tokenManager.userName.first() ?: ""
            val response = RetrofitClient.api.getVeiculos("Bearer $token")
            if (response.isSuccessful) {
                veiculos = response.body() ?: emptyList()
            } else {
                erro = "Erro ao carregar veículos."
            }
        } catch (e: Exception) {
            erro = "Erro de conexão."
        }
        carregando = false
    }

    Scaffold(
        containerColor = KmBlack,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = KmRed
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar", tint = Color.White)
            }
        }
    ) { padding ->
        // Mantemos a LazyColumn como raiz do layout para suportar a rolagem fluida
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(KmBlack)
        ) {
            // 1. HEADER (Item fixo no topo da rolagem)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF111111))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row {
                                Text("Km", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Certo", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = KmRed)
                            }
                            Text("Gestão de Veículos", fontSize = 12.sp, color = Color.Gray)
                        }
                        TextButton(onClick = {
                            scope.launch {
                                tokenManager.limparToken()
                                onLogout()
                            }
                        }) {
                            Text("Sair", color = Color.Gray)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 2. CARROSSEL DE ANÚNCIOS (Substituindo o card de resumo antigo)
            item {
                CriativosCarrossel()
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 3. TÍTULO SEÇÃO DA FROTA + CONTADOR INTEGRADO (BADGE)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MINHA FROTA",
                        fontSize = 13.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))

                    // Badge compacto indicando a quantidade de veículos atuais
                    Box(
                        modifier = Modifier
                            .background(KmRed, shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = veiculos.size.toString(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 4. TRATAMENTO DE ESTADOS E RENDERIZAÇÃO DA LISTA DINÂMICA
            when {
                carregando -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = KmRed)
                        }
                    }
                }
                erro.isNotEmpty() -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Text(text = erro, color = KmRed)
                        }
                    }
                }
                veiculos.isEmpty() -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Nenhum veículo cadastrado", color = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Toque no + para adicionar", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }
                }
                else -> {
                    // Lista dinâmica renderizando os cards dos seus veículos
                    items(veiculos) { veiculo ->
                        VeiculoCard(veiculo = veiculo, onClick = { onVeiculoClick(veiculo) })
                    }
                }
            }
        }
    }

    // Dialog para adicionar veículo
    if (showAddDialog) {
        AddVeiculoDialog(
            tokenManager = tokenManager,
            onDismiss = { showAddDialog = false },
            onSuccess = {
                showAddDialog = false
                scope.launch {
                    try {
                        val token = tokenManager.token.first() ?: ""
                        val response = RetrofitClient.api.getVeiculos("Bearer $token")
                        if (response.isSuccessful) veiculos = response.body() ?: emptyList()
                    } catch (e: Exception) { }
                }
            }
        )
    }
}

@Composable
fun VeiculoCard(veiculo: Veiculo, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (veiculo.tipo == "MOTO") Icons.Default.TwoWheeler else Icons.Default.DirectionsCar,
                contentDescription = null,
                tint = KmRed,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${veiculo.marca} ${veiculo.modelo} ${veiculo.ano}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "${veiculo.km_atual.toInt()} km · ${veiculo.placa}",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun AddVeiculoDialog(
    tokenManager: TokenManager,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var tipo by remember { mutableStateOf("CARRO") }
    var marca by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }
    var ano by remember { mutableStateOf("") }
    var placa by remember { mutableStateOf("") }
    var km by remember { mutableStateOf("0") }
    var carregando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF2A2A2A),
        title = { Text("Novo Veículo", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Row {
                    FilterChip(
                        selected = tipo == "CARRO",
                        onClick = { tipo = "CARRO" },
                        label = { Text("Carro") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    FilterChip(
                        selected = tipo == "MOTO",
                        onClick = { tipo = "MOTO" },
                        label = { Text("Moto") }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = marca, onValueChange = { marca = it },
                    label = { Text("Marca", color = Color.Gray) }, modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KmRed, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = KmRed))
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = modelo, onValueChange = { modelo = it },
                    label = { Text("Modelo", color = Color.Gray) }, modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KmRed, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = KmRed))
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ano, onValueChange = { ano = it },
                        label = { Text("Ano", color = Color.Gray) }, modifier = Modifier.weight(1f),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KmRed, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = KmRed))
                    OutlinedTextField(value = placa, onValueChange = { placa = it },
                        label = { Text("Placa", color = Color.Gray) }, modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KmRed, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = KmRed))
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = km, onValueChange = { km = it },
                    label = { Text("KM atual", color = Color.Gray) }, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KmRed, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = KmRed))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    carregando = true
                    scope.launch {
                        try {
                            val token = tokenManager.token.first() ?: ""
                            val response = RetrofitClient.api.criarVeiculo(
                                "Bearer $token",
                                com.guilherme.kmcerto.model.VeiculoRequest(
                                    tipo, marca, modelo,
                                    ano.toIntOrNull() ?: 0,
                                    placa, km.toDoubleOrNull() ?: 0.0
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