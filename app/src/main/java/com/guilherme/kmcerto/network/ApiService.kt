package com.guilherme.kmcerto.network

import com.guilherme.kmcerto.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/registro")
    suspend fun registro(@Body request: RegistroRequest): Response<MensagemResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("dashboard")
    suspend fun getDashboard(@Header("Authorization") token: String): Response<DashboardResponse>

    @GET("veiculos")
    suspend fun getVeiculos(@Header("Authorization") token: String): Response<List<Veiculo>>

    @POST("veiculos")
    suspend fun criarVeiculo(
        @Header("Authorization") token: String,
        @Body request: VeiculoRequest
    ): Response<MensagemResponse>

    // ATUALIZADO: Tipo de retorno alterado para ManutencaoResponse para carregar o somatório total
    @GET("veiculos/{id}/manutencoes")
    suspend fun getManutencoes(
        @Header("Authorization") token: String,
        @Path("id") veiculoId: String
    ): Response<ManutencaoResponse>

    @GET("veiculos/{id}/abastecimentos")
    suspend fun getAbastecimentos(
        @Header("Authorization") token: String,
        @Path("id") veiculoId: String
    ): Response<List<Abastecimento>>

    @POST("veiculos/{id}/abastecimentos")
    suspend fun criarAbastecimento(
        @Header("Authorization") token: String,
        @Path("id") veiculoId: String,
        @Body request: AbastecimentoRequest
    ): Response<MensagemResponse>

    @POST("veiculos/{id}/manutencoes")
    suspend fun criarManutencao(
        @Header("Authorization") token: String,
        @Path("id") veiculoId: String,
        @Body request: ManutencaoRequest
    ): Response<MensagemResponse>
}