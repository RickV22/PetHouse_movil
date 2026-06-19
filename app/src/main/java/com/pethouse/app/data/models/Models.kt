package com.pethouse.app.data.models

import com.google.gson.annotations.SerializedName

// ============================================================
// AUTH
// ============================================================

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    @SerializedName("role_id") val roleId: Int = 2,
    val name: String,
    @SerializedName("last_name") val lastName: String,
    val email: String,
    val password: String
)

data class UserResponse(
    val id: Int,
    @SerializedName("role_id") val roleId: Int,
    @SerializedName("role_name") val roleName: String?,
    val name: String,
    @SerializedName("last_name") val lastName: String,
    val email: String,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("gps_status") val gpsStatus: String?,
    @SerializedName("gps_imei") val gpsImei: String?,
    @SerializedName("created_at") val createdAt: String?
)

data class LoginResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String,
    val user: UserResponse
)

// ============================================================
// PETS
// ============================================================

data class Pet(
    val id: Int,
    @SerializedName("publisher_id") val publisherId: Int,
    @SerializedName("user_id") val userId: Int?,
    @SerializedName("adoptante_id") val adoptanteId: Int?,
    val name: String,
    val species: String,
    val race: String?,
    @SerializedName("birth_date") val birthDate: String?,
    val gender: String?,
    val description: String?,
    @SerializedName("image_url") val imageUrl: String?,
    val status: String?,
    @SerializedName("created_at") val createdAt: String
)

// ============================================================
// ADOPTIONS
// ============================================================

data class AdoptionRequest(
    @SerializedName("pet_id") val petId: Int,
    @SerializedName("adoptante_id") val adoptanteId: Int,
    @SerializedName("quiere_tracker") val quiereTracker: Boolean = false,
    @SerializedName("cedula_url") val cedulaUrl: String? = null,
    @SerializedName("recibo_url") val reciboUrl: String? = null
)

data class AdoptionResponse(
    val id: Int,
    @SerializedName("pet_id") val petId: Int,
    @SerializedName("adoptante_id") val adoptanteId: Int,
    @SerializedName("status_id") val statusId: Int,
    @SerializedName("fecha_solicitud") val fechaSolicitud: String,
    @SerializedName("fecha_respuesta") val fechaRespuesta: String?,
    @SerializedName("quiere_tracker") val quiereTracker: Boolean
)

// ============================================================
// AI VET
// ============================================================

data class VetMessage(
    val role: String,   // "user" o "assistant"
    val content: String
)