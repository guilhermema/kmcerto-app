package com.guilherme.kmcerto.model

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

data class Abastecimento(
    val id: String = "",
    val veiculo_id: String = "",
    val data: String = "",
    val km_no_abastecimento: Double = 0.0,
    val litros: Double = 0.0,
    val valor_pago: Double = 0.0,
    val tipo_combustivel: String = "",
    val consumo_calculado: Double? = null,
    val custo_por_km: Double? = null
)

data class AbastecimentoRequest(
    val data: String,
    val km_no_abastecimento: Double,
    val litros: Double,
    val valor_pago: Double,
    val tipo_combustivel: String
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