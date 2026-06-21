package com.guilherme.kmcerto.abastecimento

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import com.guilherme.kmcerto.model.AbastecimentoRequest
import com.guilherme.kmcerto.model.Veiculo
import com.guilherme.kmcerto.network.RetrofitClient
import com.guilherme.kmcerto.network.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbastecimentoScreen(
    veiculo: Veiculo,
    tokenManager: TokenManager,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var km by remember { mutableStateOf(veiculo.km_atual.toInt().toString()) }
    var litros by remember { mutableStateOf("") }
    var valor by remember { mutableStateOf("") }
    var tipoCombustivel by remember { mutableStateOf("GASOLINA") }
    var expanded by remember { mutableStateOf(false) }
    var carregando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val combustiveis = listOf("GASOLINA", "ETANOL", "DIESEL", "GNV", "ELETRICO")
    val hoje = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))

    Scaffold(
        containerColor = KmBlack,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Novo Abastecimento",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${veiculo.marca} ${veiculo.modelo}",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111111))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(KmBlack)
                .padding(16.dp)
        ) {
            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = KmRed,
                unfocusedBorderColor = Color.Gray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = KmRed
            )

            Text("VEÍCULO", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "${veiculo.marca} ${veiculo.modelo} — ${veiculo.ano}",
                    color = Color.White,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = km,
                onValueChange = { km = it },
                label = { Text("Quilometragem atual", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fieldColors
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = litros,
                    onValueChange = { litros = it },
                    label = { Text("Litros", color = Color.Gray) },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = valor,
                    onValueChange = { valor = it },
                    label = { Text("Valor total (R$)", color = Color.Gray) },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = fieldColors
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dropdown combustível
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = tipoCombustivel,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de combustível", color = Color.Gray) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    colors = fieldColors
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color(0xFF2A2A2A))
                ) {
                    combustiveis.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item, color = Color.White) },
                            onClick = { tipoCombustivel = item; expanded = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card resultado calculado - CORRIGIDO com tratamento de string para ponto fluído em tempo real
            if (litros.isNotEmpty() && valor.isNotEmpty() && km.isNotEmpty()) {
                val litrosVal = litros.replace(",", ".").toDoubleOrNull() ?: 0.0
                val valorVal = valor.replace(",", ".").toDoubleOrNull() ?: 0.0
                val kmVal = km.replace(",", ".").toDoubleOrNull() ?: 0.0
                val precoLitro = if (litrosVal > 0) valorVal / litrosVal else 0.0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("R$/LITRO", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                "R$ ${String.format("%.2f", precoLitro)}",
                                color = KmRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("TOTAL LITROS", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                "${String.format("%.1f", litrosVal)} L",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("VALOR TOTAL", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                "R$ ${String.format("%.2f", valorVal)}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (erro.isNotEmpty()) {
                Text(text = erro, color = KmRed, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    val kmLimpo = km.replace(",", ".").toDoubleOrNull() ?: 0.0

                    if (kmLimpo <= veiculo.km_atual) {
                        erro = "O KM digitado deve ser maior que o KM atual do veículo (${veiculo.km_atual.toInt()} km)."
                        return@Button
                    }
                    carregando = true
                    erro = ""
                    scope.launch {
                        try {
                            val token = tokenManager.token.first() ?: ""

                            // Converte trocando vírgulas por pontos para evitar quebras
                            val kmLimpo = km.replace(",", ".").toDoubleOrNull()
                            val litrosLimpo = litros.replace(",", ".").toDoubleOrNull()
                            val valorLimpo = valor.replace(",", ".").toDoubleOrNull()

                            // CORRIGIDO: Variáveis todas no singular batendo com a checagem
                            if (kmLimpo == null || litrosLimpo == null || valorLimpo == null) {
                                erro = "Formato de número inválido. Use pontos ou vírgulas."
                                carregando = false
                                return@launch
                            }

                            val response = RetrofitClient.api.criarAbastecimento(
                                "Bearer $token",
                                veiculo.id,
                                AbastecimentoRequest(
                                    data = hoje,
                                    km_no_abastecimento = kmLimpo!!, // CORRIGIDO: !! garante ao Kotlin que o valor não é nulo
                                    litros = litrosLimpo!!,
                                    valor_pago = valorLimpo!!,
                                    tipo_combustivel = tipoCombustivel
                                )
                            )
                            if (response.isSuccessful) {
                                onSuccess()
                            } else {
                                erro = "Erro na API: ${response.code()} - Não foi possível registrar."
                            }
                        } catch (e: Exception) {
                            erro = "Erro interno: ${e.localizedMessage ?: "Falha ao processar os dados."}"
                        }
                        carregando = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KmRed),
                shape = RoundedCornerShape(8.dp),
                enabled = !carregando
            ) {
                if (carregando) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("REGISTRAR ABASTECIMENTO", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

}