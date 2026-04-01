package com.example.sunnyweather.logic.model


import com.google.gson.annotations.SerializedName

// 1. 最外层的网：拦截整个 JSON 返回结果
// status 代表请求状态 (比如 "ok")，places 包含了一个城市列表
data class PlaceResponse(val status: String, val places: List<Place>)


// 2. 第二层的网：拦截具体的城市信息
// @SerializedName 的魔法：服务器返回的 JSON 叫 "formatted_address"，但我们在 Kotlin 里嫌它太长，想叫 address。
// 用这个注解，Gson 就会自动帮我们把它们对应起来！
data class Place(
    val name: String,
    val location: Location,
    @SerializedName("formatted_address") val address: String
)

//3.最内层的网：拦截经纬度
data class Location(val lng: String, val lat: String)


