package com.example.carcompare.data.model

enum class DealCondition { BRAND_NEW, RECONDITIONED, LOCAL_USED }

data class ShowroomDeal(
    val carId: Int,
    val title: String,
    val showroom: String,
    val condition: DealCondition,
    val url: String,
    val priceBdt: Long? = null,
    val details: String = ""
)
