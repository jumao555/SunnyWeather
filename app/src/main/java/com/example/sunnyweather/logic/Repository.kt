package com.example.sunnyweather.logic

import androidx.lifecycle.liveData
import com.example.sunnyweather.logic.model.Weather
import com.example.sunnyweather.logic.network.SunnyWeatherNetwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay

//仓库层的单例类
object Repository {
    //这个方法是给ViewModel调用的
    //liveData函数，他是lifecycle-livedata-ktx 库提供的协程构造器
    //Dispatchers.IO表示这段代码极其聪明的自动在子线程（网络线程）中运行，绝不卡顿主界面
    fun searchPlaces(query: String) = liveData(Dispatchers.IO){
        val result = try {

            //1.去网络层抓取数据
            val placeResponse = SunnyWeatherNetwork.searchPlaces(query)

            /* 2.判断服务器返回的状态是不是ok */
            if (placeResponse.status == "ok") {
                val places = placeResponse.places
                Result.success(places)
            }else{
                Result.failure(RuntimeException("response status is ${placeResponse.status}"))

            }
        }catch (e: Exception){
            //如果断网或者发生异常，也包装成failure返回
            Result.failure<List<com.example.sunnyweather.logic.model.Place>>(e)
        }
        //3.把最终的结果，像子弹一样发射给上层的ViewModel
        emit(result)

    }

    fun refreshWeather(lng: String, lat: String) = liveData(Dispatchers.IO) {
        val result = try {
            coroutineScope {
                // 1. 先发起实时天气请求
                val deferredRealtime = async {
                    SunnyWeatherNetwork.getRealtimeWeather(lng, lat)
                }

                // 💥 核心救命稻草：强制让协程睡 1 秒钟（1000毫秒）！
                // 这样就能完美避开 QPS=1 的服务器限流！
                delay(1000)

                // 2. 1 秒后再发起未来天气请求
                val deferredDaily = async {
                    SunnyWeatherNetwork.getDailyWeather(lng, lat)
                }

                val realtimeResponse = deferredRealtime.await()
                val dailyResponse = deferredDaily.await()

                if (realtimeResponse.status == "ok" && dailyResponse.status == "ok") {
                    val weather = Weather(realtimeResponse.result.realtime, dailyResponse.result.daily)
                    Result.success(weather)
                } else {
                    Result.failure(
                        RuntimeException(
                            "realtime response status is ${realtimeResponse.status}" +
                                    "daily response status is ${dailyResponse.status}"
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Result.failure<Weather>(e)
        }
        emit(result)
    }
}