package com.iu.spritfinder.model

data class StationDetailResponse(
    val ok: Boolean,
    val status: String?,
    val message: String?,
    val station: StationDetailDto?
)

data class StationDetailDto(
    val id: String,
    val name: String,
    val brand: String?,
    val street: String?,
    val houseNumber: String?,
    val postCode: Int?,
    val place: String?,
    val lat: Double,
    val lng: Double,
    val diesel: Double?,
    val e5: Double?,
    val e10: Double?,
    val isOpen: Boolean,
    val houseNumberAlt: String? = null
)
