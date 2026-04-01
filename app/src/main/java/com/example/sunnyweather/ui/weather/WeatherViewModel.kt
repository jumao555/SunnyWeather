package com.example.sunnyweather.ui.weather

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.example.sunnyweather.logic.Repository

class WeatherViewModel : ViewModel() {
    //1.定义三个变量来存储界面传过来的基础数据，方便在屏幕旋转或刷新时使用
    var locationLng = ""
    var locationLat = ""
    var placeName = ""

    //2.观察这个对象，只要他变了，就代表用户想要刷新天气
    private val locationLiveData = MutableLiveData<Pair<String, String>>()

    //3.核心转换魔法：将locationLiveData 转换成包含天气数据的weatherLiveData
    //只要locationLiveData 里的经纬度一变，switchWap 就会自动去调用Repository里的并发请求方法
    val weatherLiveData = locationLiveData.switchMap { location ->
        Repository.refreshWeather(location.first, location.second)

    }
    fun refreshWeather(lng: String, lat: String) {
        locationLiveData.value = lng to lat
    }
}