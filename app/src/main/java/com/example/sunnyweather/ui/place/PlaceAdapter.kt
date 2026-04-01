package com.example.sunnyweather.ui.place

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.sunnyweather.R
import com.example.sunnyweather.ui.weather.WeatherActivity
import com.example.sunnyweather.logic.model.Place

//这里传入了Fragment作为参数，为了后续能方便进行页面翻转
class PlaceAdapter (private val fragment: Fragment, private val placeList: List<Place>) :
    RecyclerView.Adapter<PlaceAdapter.ViewHolder>(){
        //1.模具车间：找到我们刚画的两个TextView
    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val placeName : TextView = view.findViewById(R.id.placeName)
        val placeAddress : TextView = view.findViewById(R.id.placeAddress)
    }
    //2.加载XML图纸
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.place_item, parent, false)
        val holder = ViewHolder(view)

        //给整个卡片设置点击事件
        holder.itemView.setOnClickListener {
            val position = holder.adapterPosition
            val place = placeList[position]

            //2.召唤传送门(intent），准备跳往WeatherActivity
            val intent = Intent(parent.context, WeatherActivity::class.java).apply {
                //3.把这个城市的经纬度城市名打包进Intent
                putExtra("location_lng", place.location.lng)
                putExtra("location_lat", place.location.lat)
                putExtra("place_name",place.name)
            }
            //4.发射传送门，开始跳转
            fragment.startActivity(intent)
            //5.结束当前页面
            fragment.activity?.finish()

        }
        return holder
    }
//3.填馅车间：把服务器拿回来的数据，填入界面的文本框里
    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val place = placeList[position]
        holder.placeName.text = place.name
        holder.placeAddress.text = place.address

    }
//4.统计数量
    override fun getItemCount(): Int {
        return placeList.size
    }


}