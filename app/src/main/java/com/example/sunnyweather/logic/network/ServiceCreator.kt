package com.example.sunnyweather.logic.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

//1.使用object关键字，让他成为一个单例加工厂
object ServiceCreator {
    //2.指定彩云天气API的根网址
    private const val BASE_URL = "https://api.caiyunapp.com/"

    //3.在内部构建一个全局通用的Retrofit实例
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        //告诉Retrofit，拿到JSON数据后，用GSON帮我们自动解析成kotlin对象
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    //4.提供一个外部可见的create方法，用来生产具体的Service接口
    fun <T> create(serviceClass: Class<T>): T = retrofit.create(serviceClass)

    // 5. 【极其炫酷的泛型实化】这是一个内联函数魔法！
    // 以后别人调用时，不用再写繁琐的 ServiceCreator.create(PlaceService::class.java)
    // 直接写 ServiceCreator.create<PlaceService>() 就可以了！
    inline fun <reified T> create(): T = create(T::class.java)

}