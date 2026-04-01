package com.example.sunnyweather.ui.weather

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.sunnyweather.R
import com.example.sunnyweather.logic.model.Weather
import com.example.sunnyweather.logic.model.getSky
import java.text.SimpleDateFormat
import java.util.Locale
import android.view.LayoutInflater
import android.widget.ImageView

class WeatherActivity : AppCompatActivity() {

    // 1. 请出我们的大堂经理 (ViewModel)
    val viewModel by lazy { ViewModelProvider(this).get(WeatherViewModel::class.java) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weather)

        // 2. 从星际传送门 (Intent) 中提取上一个页面传过来的数据
        // 如果 ViewModel 里还没存，就把它存进去
        if (viewModel.locationLng.isEmpty()) {
            viewModel.locationLng = intent.getStringExtra("location_lng") ?: ""
        }
        if (viewModel.locationLat.isEmpty()) {
            viewModel.locationLat = intent.getStringExtra("location_lat") ?: ""
        }
        if (viewModel.placeName.isEmpty()) {
            viewModel.placeName = intent.getStringExtra("place_name") ?: ""
        }

        // 3. 极其关键：大堂经理开始监听天气数据的变化！
        viewModel.weatherLiveData.observe(this, Observer { result ->
            val weather = result.getOrNull()
            if (weather != null) {
                // 如果数据成功拿到了，就调用我们的渲染方法，把数据填入 UI
                showWeatherInfo(weather)
            } else {
                Toast.makeText(this, "无法成功获取天气信息", Toast.LENGTH_SHORT).show()
                result.exceptionOrNull()?.printStackTrace()
            }
        })
        println("当前城市的经纬度是: 经度=${viewModel.locationLng}, 纬度=${viewModel.locationLat}")

        // 4. 一切准备就绪，按下启动按钮！通知 ViewModel 去刷新天气
        viewModel.refreshWeather(viewModel.locationLng, viewModel.locationLat)
    }

    // 🎨 渲染 UI 的专属方法
    private fun showWeatherInfo(weather: Weather) {
        val placeName = findViewById<TextView>(R.id.placeName)
        val currentTemp = findViewById<TextView>(R.id.currentTemp)
        val currentSky = findViewById<TextView>(R.id.currentSky)
        val currentAQI = findViewById<TextView>(R.id.currentAQI)
        val nowLayout = findViewById<LinearLayout>(R.id.nowLayout)
        val weatherLayout = findViewById<ScrollView>(R.id.weatherLayout)

        // 1. 填充 now.xml (当前天气) 上的数据
        placeName.text = viewModel.placeName
        val realtime = weather.realtime
        val daily = weather.daily

        val currentSkycon = getSky(realtime.skycon)


        currentTemp.text = "${realtime.temperature.toInt()} ℃"
        currentSky.text = currentSkycon.info // 暂时显示英文的天气代码 (比如 CLEAR_DAY)
        currentAQI.text = "空气质量指数 ${realtime.airQuality.aqi.chn.toInt()}"

        nowLayout.setBackgroundResource(currentSkycon.bg)

        // 2. 填充 forecast.xml (未来预报) 上的数据
        val forecastLayout = findViewById<LinearLayout>(R.id.forecastLayout)
        forecastLayout.removeAllViews() // 清空之前的数据
        val days = daily.skycon.size

        for (i in 0 until days) {
            val skycon = daily.skycon[i]
            val temperature = daily.temperature[i]

            // 💥 升级 1：不再捏 TextView，而是直接把我们刚写的 forecast_item.xml 像印钞票一样“印”出来！
            val view = LayoutInflater.from(this).inflate(R.layout.forecast_item, forecastLayout, false)

            // 找到这个小模具里的各个控件
            val dateInfo = view.findViewById<TextView>(R.id.dateInfo)
            val skyIcon = view.findViewById<ImageView>(R.id.skyIcon)
            val skyInfo = view.findViewById<TextView>(R.id.skyInfo)
            val temperatureInfo = view.findViewById<TextView>(R.id.temperatureInfo)

            // 格式化日期
            val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            dateInfo.text = simpleDateFormat.format(skycon.date)

            // 💥 升级 2：呼叫翻译官！获取当天的天气对应的中文和图标
            val sky = getSky(skycon.value)
            skyIcon.setImageResource(sky.icon) // 设置太阳/雨伞等小图标
            skyInfo.text = sky.info            // 设置"晴"、"多云"等中文

            // 设置温度
            temperatureInfo.text = "${temperature.min.toInt()} ~ ${temperature.max.toInt()} ℃"

            // 把填充好数据的这一行，塞进大列表中
            forecastLayout.addView(view)
        }

        // 3. 填充 life_index.xml (生活指数) 上的数据
        val coldRiskText = findViewById<TextView>(R.id.coldRiskText)
        val dressingText = findViewById<TextView>(R.id.dressingText)
        val ultravioletText = findViewById<TextView>(R.id.ultravioletText)
        val carWashingText = findViewById<TextView>(R.id.carWashingText)

        val lifeIndex = daily.lifeIndex
        coldRiskText.text = "感冒风险: ${lifeIndex.coldRisk[0].desc}"
        dressingText.text = "穿衣建议: ${lifeIndex.dressing[0].desc}"
        ultravioletText.text = "紫外线强: ${lifeIndex.ultraviolet[0].desc}"
        carWashingText.text = "洗车指数: ${lifeIndex.carWashing[0].desc}"

        // 💥 终极魔法：所有数据都填好后，让原本隐身的 ScrollView 瞬间现身！
        weatherLayout.visibility = View.VISIBLE
    }
}