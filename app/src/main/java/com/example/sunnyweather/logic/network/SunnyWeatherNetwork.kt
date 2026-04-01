package com.example.sunnyweather.logic.network

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

object SunnyWeatherNetwork {
    //1.用刚才的加工厂，生产出我们的“点菜单”（PlaceService
    private val placeService  = ServiceCreator.create<PlaceService>()

    //2.发起搜索城市请求的挂起函数
    suspend fun searchPlaces(query: String) = placeService.searchPlaces(query).await()

    // 新增：天气 API 的网络访问入口
    private val weatherService = ServiceCreator.create<WeatherService>()

    //发起获取实时天气的请求
    suspend fun getRealtimeWeather(lng: String, lat: String) =
        weatherService.getRealtimeWeather(lng, lat).await()
    //发起获取未来几天天气的请求
    suspend fun getDailyWeather(lng: String, lat: String) =
        weatherService.getDailyWeather(lng, lat).await()

    //3.给所有的Retrofit Call对象扩展一个await()函数
    //这个函数的意义是，把原本极其恶心的Callback回调，强行转换成协程的同步写法
    private suspend fun <T> Call<T>.await() : T {
        return suspendCoroutine { continuation ->
            enqueue(object : Callback<T> {
                override fun onResponse(call: Call<T>, response: Response<T>) {
                    val body = response.body()
                    if (body != null) {
                        continuation.resume(body)
                    }
                    else {
                        continuation.resumeWithException(RuntimeException("response body is null"))
                    }
            }
                override fun onFailure(call: Call<T>, t: Throwable) {
                    //网络请求失败，抛出异常
                    continuation.resumeWithException(t)
                }
    })
}
    }
}