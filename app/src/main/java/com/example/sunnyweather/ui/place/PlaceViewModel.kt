package com.example.sunnyweather.ui.place

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.example.sunnyweather.logic.Repository
import com.example.sunnyweather.logic.model.Place

class PlaceViewModel : ViewModel() {
    //1.这是一个内部观察的liveData，用来记录 用户在搜索框里输入了什么
    private val searchLiveData = MutableLiveData<String>()

    //2.这是一个极其重要的缓存列表
    //保证在屏幕旋转时，我们搜出来的城市列表不会丢失
    val placeList = ArrayList<Place>()

    //3.switchMap转换
    //只要searchLiveData里的搜索词一发生改变，switchMap就会极其敏锐的察觉到，然后全自动去调用Repository发起网络请求
    //最终把包含网络结果的LiveData赋值给PlaceLiveData,供UI界面去监听
    val placeLiveData = searchLiveData.switchMap { query ->
        Repository.searchPlaces(query)

    }
    //4. Ui界面唯一能调用的方法：传进来一个搜索词，塞给大喇叭
    fun searchPlaces(query: String) {
        searchLiveData.value = query
    }
}
