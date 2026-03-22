package com.chargelink.worker.data.models

data class UserProfile(
    val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val employeeId: String,
    val joinDate: String
)

