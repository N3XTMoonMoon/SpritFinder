package com.iu.spritfinder.model

/**
 * Einzelne Tankstelle aus der Tankerkoenig list.php Antwort.
 */
data class Station(
    val id: String,
    val name: String,
    val brand: String?,
    val street: String?,
    val houseNumber: String?,
    val place: String?,
    val lat: Double,
    val lng: Double,
    val dist: Double?,
    val diesel: Double?,
    val e5: Double?,
    val e10: Double?,
    val isOpen: Boolean
)

data class StationListResponse(
    val ok: Boolean,
    val status: String?,
    val message: String?,
    val stations: List<StationDto>?
)

data class StationDto(
    val id: String,
    val name: String,
    val brand: String?,
    val street: String?,
    val houseNumber: String?,
    val place: String?,
    val lat: Double,
    val lng: Double,
    val dist: Double?,
    val diesel: Double?,
    val e5: Double?,
    val e10: Double?,
    val isOpen: Boolean
)

fun StationDto.toStation() = Station(
    id = id,
    name = name,
    brand = brand,
    street = street,
    houseNumber = houseNumber,
    place = place,
    lat = lat,
    lng = lng,
    dist = dist,
    diesel = diesel,
    e5 = e5,
    e10 = e10,
    isOpen = isOpen
)
