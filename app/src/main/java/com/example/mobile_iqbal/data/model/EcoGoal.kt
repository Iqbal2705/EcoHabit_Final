package com.example.mobile_iqbal.data.model

import com.google.gson.annotations.SerializedName

data class EcoGoal(
    val id: Int? = null,
    val title: String,
    val description: String,
    val category: String,

    @SerializedName("target_days")
    val targetDays: Int,

    @SerializedName("created_at")
    val createdAt: String? = null
)