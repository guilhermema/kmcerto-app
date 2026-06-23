package com.guilherme.kmcerto.model

import com.google.gson.annotations.SerializedName

data class Usuario(
    val id: String,
    val nome: String,
    val email: String
)

data class LoginRequest(
    val email: String,
    val senha: String
)

data class LoginResponse(
    val token: String,
    val usuario: Usuario
)

data class RegistroRequest(
    val nome: String,
    val email: String,
    val senha: String
)

data class Veiculo(
    val id: String = "",
    val usuario_id: String = "",
    val tipo: String = "",
    val marca: String = "",
    val modelo: String = "",
    val ano: Int = 0,
    val placa: String = "",
    val km_atual: Double = 0.0
)

data class VeiculoRequest(
    val tipo: String,
    val marca: String,
    val modelo: String,
    val ano: Int,
    val placa: String,
    val km_atual: Double
)

data class Manutencao(
    val id: String = "",
    val veiculo_id: String = "",
    val data: String = "",
    val tipo_servico: String = "",
    val custo: Double = 0.0,
    val oficina: String? = null,
    val observacoes: String? = null
)

// VERSÃO CORRIGIDA E SEGURA CONTRA CRASHES (Apenas uma vez no arquivo)
data class Abastecimento(
    val id: String? = null,
    @SerializedName("veiculo_id")
    val veiculoId: String? = null,
    val data: String? = null,
    @SerializedName("km_no_abastecimento")
    val km_no_abastecimento: Double? = 0.0,
    val litros: Double? = 0.0,
    @SerializedName("valor_pago")
    val valor_pago: Double? = 0.0,
    @SerializedName("tipo_combustivel")
    val tipo_combustivel: String? = null,
    @SerializedName("consumo_calculado")
    val consumo_calculado: Double? = 0.0,
    @SerializedName("custo_por_km")
    val custo_por_km: Double? = 0.0
)

data class DashboardResponse(
    val total_veiculos: Int,
    val veiculos: List<Veiculo>,
    val documentos_a_vencer: List<DocumentoVencer>
)

data class DocumentoVencer(
    val tipo: String,
    val data_vencimento: String,
    val placa: String,
    val dias_restantes: Int
)

data class MensagemResponse(
    val mensagem: String,
    val id: String? = null
)

data class ManutencaoRequest(
    val data: String,
    val tipo_servico: String,
    val custo: Double,
    val oficina: String? = null,
    val observacoes: String? = null
)

data class ManutencaoResponse(
    val manutencoes: List<Manutencao>,
    val totalGasto: Double
)

// Adicione esta classe no final do seu arquivo Models.kt (junto com os outros data class)
data class AbastecimentoRequest(
    @SerializedName("data") val data: String,
    @SerializedName("km_no_abastecimento") val km_no_abastecimento: Double,
    @SerializedName("litros") val litros: Double,
    @SerializedName("valor_pago") val valor_pago: Double,
    @SerializedName("tipo_combustivel") val tipo_combustivel: String
)