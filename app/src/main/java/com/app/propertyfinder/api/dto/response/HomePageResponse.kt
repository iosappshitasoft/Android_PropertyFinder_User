package com.app.propertyfinder.api.dto.response

import com.google.gson.annotations.SerializedName

data class HomePageData(
    @SerializedName("settings")
    val settings: HomePageSettings? = null,
    @SerializedName("mediaBaseUrl")
    val mediaBaseUrl: HomeMediaBaseUrl? = null
)

data class HomePageSettings(
    @SerializedName("mobile_banner")
    val mobileBanner: String? = null
)

data class HomeMediaBaseUrl(
    @SerializedName("img")
    val img: String? = null
)
