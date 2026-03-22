package com.chargelink.worker.data.models

data class Station(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val workOrderCount: Int
)

