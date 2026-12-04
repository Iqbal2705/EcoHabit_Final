package com.example.mobile_iqbal.data.model

import com.google.gson.annotations.SerializedName

data class EcoLog(
    val id: Int? = null,

    @SerializedName("goal_id")
    val goalId: Int,

    val activity: String,

    @SerializedName("activity_date")
    val activityDate: String,

    val status: String,

    @SerializedName("created_at")
    val createdAt: String? = null
)