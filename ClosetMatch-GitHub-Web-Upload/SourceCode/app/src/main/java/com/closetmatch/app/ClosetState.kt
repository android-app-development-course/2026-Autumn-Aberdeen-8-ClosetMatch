package com.closetmatch.app

import android.content.Context
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.ui.semantics.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.animation.core.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.*
import org.json.*
import java.net.HttpURLConnection
import java.net.URL



internal val sample=Garment("pink-coat","粉色外套","Outerwear","粉色","Sweet","Spring / Autumn")
internal data class Look(
 val id:String,val name:String,val reason:String,val items:List<Garment>,val style:String,
 val scene:String,val weather:String,val label:String,val date:Long=System.currentTimeMillis(),
 val saved:Boolean=false,val worn:Boolean=false
)
internal fun Garment.json()=JSONObject().put("id",id).put("name",name).put("category",category)
 .put("color",color).put("style",style).put("season",season).put("userAdded",id.startsWith("clothes-"))
internal fun validService(base:String):Boolean = runCatching {
 val u=java.net.URI(base)
 require(u.rawUserInfo==null&&u.rawQuery==null&&u.rawFragment==null&&u.path.isEmpty())
 val host=u.host.lowercase()
 if(u.scheme=="https") return@runCatching u.port in listOf(-1,443)&&listOf(".loca.lt",".localtunnel.me",".trycloudflare.com").any{host.endsWith(it)}
 val parts=host.split(".").map{it.toInt()}
 u.scheme=="http"&&u.port==3000&&parts.size==4&&parts.all{it in 0..255}&&parts.joinToString(".")==host&&
 (parts[0]==10||parts[0]==192&&parts[1]==168||parts[0]==172&&parts[1] in 16..31)
}.getOrDefault(false)

internal class Model(context:Context):ViewModel(){
 private val ctx=context.applicationContext
 val disk=prefs(ctx)
 var page by mutableStateOf("splash")
 var modal by mutableStateOf("")
 var toast by mutableStateOf("")
 var clothes by mutableStateOf(load(ctx))
 var selected by mutableStateOf<Garment?>(null)
 var draft by mutableStateOf<Garment?>(null)
 var editing by mutableStateOf(false)
 var query by mutableStateOf("")
 var category by mutableStateOf("All")
 var filterColor by mutableStateOf("All")
 var filterSeason by mutableStateOf("All")
 var service by mutableStateOf(disk.getString("service","").orEmpty())
 var code by mutableStateOf(disk.getString("code","").orEmpty())
 var city by mutableStateOf(disk.getString("city","北京")?:"北京")
 var live by mutableStateOf<JSONObject?>(null)
 var weather by mutableStateOf("Sunny")
 var temp by mutableStateOf("Warm")
 var scene by mutableStateOf("Class")
 var preferred by mutableStateOf(disk.getString("styles","Casual,Minimalist").orEmpty().split(",").filter{it in styles})
 var style by mutableStateOf(preferred.firstOrNull()?:"Casual")
 var motion by mutableStateOf(disk.getBoolean("motion",true))
 var user by mutableStateOf(disk.getString("user","Mia").orEmpty())
 var email by mutableStateOf(disk.getString("email","mia@example.com").orEmpty())
 var looks by mutableStateOf(emptyList<Look>())
 var current by mutableStateOf<Look?>(null)
 var slot by mutableIntStateOf(0)
 var returnLook="looks"
 var shortcut=""
 var profileScroll=0
 var historyType by mutableStateOf("All")
 var period by mutableStateOf("All")
 val feedback=mutableStateMapOf<String,String>()
 var history by mutableStateOf(restore())
 fun back(){
  if(modal!=""){modal="";return}
  page=when(page){
   "splash","signup","forgot"->"login"
   "detail","add"->"wardrobe"
   "edit"->if(editing)"detail" else "add"
   "recognition"->"add"
   "generating","looks"->"match"
   "outfit"->returnLook
   "replace"->"outfit"
   "settings","preferences","help","edit-profile"->"profile"
   "history","wardrobe"->if(shortcut==page)"profile" else "home"
   else->"home"
  }
 }
 fun profile(n:String,e:String){
  user=n.trim();email=e.trim()
  disk.edit().putString("user",user).putString("email",email).apply()
 }
 fun changeClothes(items:List<Garment>){
  clothes=items;store(ctx,items);looks=emptyList();current=null
 }
 private fun restore():List<Look> = runCatching{
  val arr=JSONArray(disk.getString("history","[]"))
  List(arr.length()){i->
   val r=arr.getJSONObject(i)
   val entries=r.optJSONArray("items")
   val items=if(entries!=null)List(entries.length()){j->
    val x=entries.getJSONObject(j)
    Garment(x.getString("id"),x.getString("name"),x.getString("category"),x.getString("color"),x.getString("style"),x.getString("season"),x.optInt("worn"),x.getString("img"))
   }else{val ids=r.getJSONArray("ids"); List(ids.length()){ids.getString(it)}.mapNotNull{id->clothes.find{it.id==id}}}
   val worn=r.optBoolean("worn",r.getString("id").endsWith("-worn"))
   Look(r.getString("id"),r.getString("name"),r.optString("reason"),items,r.optString("style"),r.optString("scene"),r.optString("weather"),r.optString("label","Your look"),r.optLong("date"),r.optBoolean("saved",!worn),worn)
  }
 }.getOrDefault(emptyList())
 fun record(o:Look,save:Boolean){
  val old=history.find{it.id==o.id}?:o
  val next=if(save)old.copy(saved=!old.saved)else old.copy(worn=!old.worn)
  if(!save){
   clothes=clothes.map{g->if(o.items.any{it.id==g.id})g.copy(worn=(g.worn+if(next.worn)1 else -1).coerceAtLeast(0))else g}
   store(ctx,clothes)
  }
  history=(history.filterNot{it.id==o.id}+next.copy(date=System.currentTimeMillis())).filter{it.saved||it.worn}.sortedByDescending{it.date}
  if(current?.id==o.id)current=next
  val rows=JSONArray()
  history.forEach{h->
   val items=JSONArray()
   h.items.forEach{items.put(it.json().put("img",it.img).put("worn",it.worn))}
   rows.put(JSONObject().put("id",h.id).put("name",h.name).put("reason",h.reason).put("items",items)
    .put("style",h.style).put("scene",h.scene).put("weather",h.weather).put("date",h.date)
    .put("saved",h.saved).put("worn",h.worn).put("label",h.label))
  }
  disk.edit().putString("history",rows.toString()).apply()
  toast=if(save){if(next.saved)"已收藏穿搭" else "已取消收藏"}else if(next.worn)"已记录穿过" else "已取消穿过记录"
 }
 fun reset(){
  changeClothes(seed);history=emptyList();feedback.clear();profile("Mia","mia@example.com")
  preferred=listOf("Casual","Minimalist");motion=true;style="Casual";draft=null;selected=null
  category="All";filterColor="All";filterSeason="All";query="";period="All";historyType="All"
  disk.edit().remove("history").remove("motion").remove("styles").remove("feedback").apply()
  page="home";toast="已恢复初始数据"
 }
 suspend fun api(path:String,payload:JSONObject?=null):JSONObject=withContext(Dispatchers.IO){
  val base=service.trim().trimEnd('/')
  require(validService(base)&&code.isNotBlank()){"请在「我的 → 设置 → 体验服务」填写服务地址与体验码"}
  for(attempt in 0..1){
   ensureActive()
   val c=URL(base+path).openConnection() as HttpURLConnection
   try{
    c.connectTimeout=15000;c.readTimeout=65000;c.instanceFollowRedirects=false
    c.setRequestProperty("X-ClosetMatch-Code",code)
    c.setRequestProperty("Bypass-Tunnel-Reminder","true")
    if(payload!=null){
     c.requestMethod="POST";c.setRequestProperty("Content-Type","application/json")
     c.doOutput=true;c.outputStream.use{it.write(payload.toString().toByteArray())}
    }
    val success=c.responseCode in 200..299
    val body=(if(success)c.inputStream else c.errorStream)?.bufferedReader()?.use{it.readText()}?:"{}"
    val result=JSONObject(body)
    check(success){result.optString("error","服务请求失败")}
    return@withContext result
   }catch(e:java.io.IOException){if(attempt>0||payload==null)throw e}
   finally{c.disconnect()}
   delay(900)
  }
  error("服务请求失败")
 }
 fun preview():List<Look>{
  val shoes=clothes.filter{it.category=="Shoes"}
  val tops=clothes.filter{it.category in listOf("Tops","Outerwear")}
  val bottoms=clothes.filter{it.category=="Bottoms"}
  val dresses=clothes.filter{it.category=="Dresses"}
  val accessories=clothes.filter{it.category=="Accessories"&&
   !("围巾" in it.name&&temp in listOf("Hot","Warm"))&&!("太阳镜" in it.name&&weather!="Sunny")&&
   !(scene=="Interview"&&Regex("棒球帽|太阳镜").containsMatchIn(it.name))&&
   !(scene=="Exercise"&&Regex("单肩包|腰带|围巾").containsMatchIn(it.name))}
   .sortedByDescending{(if(it.style==style)4 else 0)+when{
    "太阳镜" in it.name->3
    "围巾" in it.name||"棒球帽" in it.name&&scene=="Exercise"->5
    Regex("单肩包|腰带").containsMatchIn(it.name)&&scene in listOf("Class","Daily Commute","Interview")->2
    else->0}}
  fun score(x:Garment)=(if(x.style==style)4 else 0)+(if(temp in listOf("Cold","Cool")&&x.category=="Outerwear")3 else 0)+
   (if(scene=="Interview"&&x.style in listOf("Formal","Minimalist"))2 else 0)+(if(x.id.startsWith("clothes-"))5 else 0)
  val ranked=tops.sortedByDescending(::score)
  val pants=bottoms.sortedByDescending(::score)
  val combos=shoes.take(4).flatMap{shoe->pants.take(4).flatMapIndexed{i,_->ranked.take(4).mapIndexed{j,top->listOf(top,pants[(j+i)%pants.size],shoe)}}}+
   dresses.flatMap{dress->shoes.take(4).map{listOf(dress,it)}}
  return combos.sortedByDescending{it.sumOf(::score)}.take(4).mapIndexed{i,items->
   val name=listOf("温柔而坚定","把日常穿成诗","刚刚好的轻松","属于你的松弛感")[i]
   val text=when(weather){"Sunny"->"晴天里，用清爽的层次开启一天。";"Rainy"->"雨天可再搭配防雨外层；";else->"以舒适的层次，应对今天的天气。"}+
    when(scene){"Class"->"舒适单品适合上课与校园漫步。";"Interview"->"利落线条适合面试前的从容准备。";else->"为"+zh(scene)+"留一点自在。"}+
    if(i%2==0)"用熟悉的基础款，穿出轻松的日常感。" else "柔和与简约，让已有单品有了新默契。"
   Look("look-"+System.currentTimeMillis()+"-"+i,name,text,items+if(accessories.isEmpty())emptyList()else listOf(accessories[i%accessories.size]),style,scene,weather,"LOOK 0"+(i+1))
  }
 }
 fun generate(){if(preview().isEmpty())toast="请先添加上衣、下装和鞋子" else page="generating"}
}

