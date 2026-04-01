package com.example.sunnyweather

import android.app.Application
import android.content.Context

class SunnyWeatherApplication : Application() {

    companion object {
        // 这里的 @SuppressLint 是为了告诉 Android Studio："我知道我在干嘛，不要给我报内存泄漏的黄色警告"
        @Suppress("StaticFieldLeak")
        lateinit var context: Context

        // 彩云天气令牌值
        const val TOKEN = "aQ1OwRlJYVUD6vpO"

    }

    override fun onCreate() {
        super.onCreate()
        // 获取全局上下文
        context = applicationContext
    }
}