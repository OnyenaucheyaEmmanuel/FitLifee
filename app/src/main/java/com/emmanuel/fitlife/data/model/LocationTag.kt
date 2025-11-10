package com.emmanuel.fitlife.data.model

data class LocationTag(
    val id: Long = 0,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val note: String = ""
)
