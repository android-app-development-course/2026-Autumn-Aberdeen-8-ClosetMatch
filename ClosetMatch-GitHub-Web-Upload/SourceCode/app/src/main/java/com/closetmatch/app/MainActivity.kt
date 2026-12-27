package com.closetmatch.app

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import android.os.Bundle
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.util.Base64
import java.io.ByteArrayOutputStream
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.*
import org.json.*

internal val Bg=Color(0xFFFDF8F7)
internal val Rose=Color(0xFFB97989)
internal val ButtonPink=Color(0xFFE8B8C1)
internal val Blush=Color(0xFFF9E8EB)
internal val Mist=Color(0xFFF4DADD)
internal val Ink=Color(0xFF444444)
internal val swatch=mapOf("白色" to Color(0xFFFFFFFF),"黑色" to Color(0xFF444444),"灰色" to Color(0xFFA5A5A5),"红色" to Color(0xFFC95454),"橙色" to Color(0xFFD99857),"黄色" to Color(0xFFE2C966),"绿色" to Color(0xFF7C9F7B),"青色" to Color(0xFF78B3AF),"蓝色" to Color(0xFF7D9CBD),"紫色" to Color(0xFFA58AB4),"粉色" to Color(0xFFE8B8C1),"棕色" to Color(0xFF96735A),"卡其" to Color(0xFFC4B18B),"藏青" to Color(0xFF343E57))
internal val cats=listOf("Tops","Bottoms","Dresses","Outerwear","Shoes","Accessories")
internal val styles=listOf("Casual","Minimalist","Sporty","Formal","Sweet")
internal val colors=listOf("白色","黑色","灰色","红色","橙色","黄色","绿色","青色","蓝色","紫色","粉色","棕色","卡其","藏青")
internal val seasons=listOf("Spring / Autumn","Spring / Summer","Summer","Autumn / Winter","Winter","All Seasons")
internal fun zh(s:String)=mapOf("Tops" to "上衣","Bottoms" to "下装","Dresses" to "连衣裙","Outerwear" to "外套","Shoes" to "鞋履","Accessories" to "配饰","All" to "全部","Casual" to "休闲","Minimalist" to "简约","Sporty" to "运动","Formal" to "正式","Sweet" to "甜美","Sunny" to "晴天","Cloudy" to "多云","Rainy" to "雨天","Hot" to "炎热","Warm" to "温暖","Cool" to "凉爽","Cold" to "寒冷","Class" to "上课","Daily Commute" to "日常通勤","Spring" to "春季","Summer" to "夏季","Autumn" to "秋季","Winter" to "冬季","Today" to "今天","This Week" to "近一周","This Month" to "近一月","Party" to "聚会","Date" to "约会","Exercise" to "运动","Interview" to "面试","Spring / Autumn" to "春季 / 秋季","Spring / Summer" to "春季 / 夏季","Autumn / Winter" to "秋季 / 冬季","All Seasons" to "四季")[s]?:s
internal data class Garment(val id:String,val name:String,val category:String,val color:String,val style:String,val season:String,val worn:Int=0,val img:String="assets/$id.jpg")
internal val seed=listOf(Garment("shirt","白色衬衫","Tops","白色","Minimalist","Spring / Autumn",7),Garment("pink-knit","粉色针织衫","Tops","粉色","Sweet","Spring / Autumn",5),Garment("coat","卡其风衣","Outerwear","卡其","Minimalist","Spring / Autumn",3),Garment("skirt","黑色半身裙","Bottoms","黑色","Sweet","Spring / Summer",6),Garment("jeans","蓝色牛仔裤","Bottoms","蓝色","Casual","All Seasons",12),Garment("sneakers","白色运动鞋","Shoes","白色","Sporty","All Seasons",18),Garment("trousers","黑色长裤","Bottoms","黑色","Formal","All Seasons",8),Garment("cardigan","卡其针织开衫","Tops","卡其","Casual","Spring / Autumn",4),Garment("gray-tee","灰色T恤","Tops","灰色","Casual","Spring / Summer"),Garment("navy-shirt","藏青衬衫","Tops","藏青","Minimalist","Spring / Autumn"),Garment("white-dress","白色连衣裙","Dresses","白色","Sweet","Spring / Summer"),Garment("loafers","黑色乐福鞋","Shoes","黑色","Formal","All Seasons"),Garment("bag","棕色单肩包","Accessories","棕色","Minimalist","All Seasons"),Garment("cap","黑色棒球帽","Accessories","黑色","Sporty","All Seasons"),Garment("scarf","粉色围巾","Accessories","粉色","Sweet","Autumn / Winter"),Garment("belt","棕色腰带","Accessories","棕色","Minimalist","All Seasons"),Garment("sunglasses","黑色太阳镜","Accessories","黑色","Casual","Spring / Summer"))
internal fun encodePhoto(c:Context,u:Uri):String{val b=readBitmap(c,u);val z=minOf(1f,1200f/maxOf(b.width,b.height));val x=if(z<1f)Bitmap.createScaledBitmap(b,maxOf(1,(b.width*z).toInt()),maxOf(1,(b.height*z).toInt()),true)else b;val o=ByteArrayOutputStream();x.compress(Bitmap.CompressFormat.JPEG,88,o);return "data:image/jpeg;base64,"+Base64.encodeToString(o.toByteArray(),Base64.NO_WRAP)}
internal fun prefs(c:Context)=c.getSharedPreferences("closetmatch-compose",Context.MODE_PRIVATE)
internal fun load(c:Context):List<Garment> = try{val a=JSONArray(prefs(c).getString("clothes",null)?:return seed);(0 until a.length()).map{val x=a.getJSONObject(it);Garment(x.getString("id"),x.getString("name"),x.getString("category"),x.getString("color"),x.getString("style"),x.getString("season"),x.optInt("worn"),x.getString("img"))}}catch(_:Exception){seed}
internal fun store(c:Context,xs:List<Garment>){val a=JSONArray();xs.forEach{x->a.put(JSONObject().put("id",x.id).put("name",x.name).put("category",x.category).put("color",x.color).put("style",x.style).put("season",x.season).put("worn",x.worn).put("img",x.img))};prefs(c).edit().putString("clothes",a.toString()).apply()}
class MainActivity:ComponentActivity(){@Suppress("DEPRECATION") override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=android.graphics.Color.rgb(253,248,247);window.navigationBarColor=android.graphics.Color.WHITE;window.decorView.systemUiVisibility=(android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE);setContent{MaterialTheme(colorScheme=lightColorScheme(primary=Rose,background=Bg,surface=Color.White,onSurface=Ink)){CompositionLocalProvider(LocalContentColor provides Ink, LocalTextStyle provides androidx.compose.ui.text.TextStyle(fontFamily=androidx.compose.ui.text.font.FontFamily.SansSerif,letterSpacing=0.sp,lineHeight=1.45.em,lineHeightStyle=androidx.compose.ui.text.style.LineHeightStyle(androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,androidx.compose.ui.text.style.LineHeightStyle.Trim.None),platformStyle=androidx.compose.ui.text.PlatformTextStyle(includeFontPadding=false))){App()}}}}}
internal val navigationPaths=mapOf("hanger" to "M9 6a3 3 0 0 1 6 0c0 2-3 2-3 4v1M12 11 3 17a1.5 1.5 0 0 0 1 3h16a1.5 1.5 0 0 0 1-3l-9-6","home" to "m3 10 9-7 9 7v10H3V10m6 10v-7h6v7","wardrobe" to "M4 3h16v18H4zM12 3v18M9 10v4m6-4v4","sparkles" to "m12 3 2.6 6.4L21 12l-6.4 2.6L12 21l-2.6-6.4L3 12l6.4-2.6L12 3M20 2v4m-2-2h4","history" to "M3 5v5h5M3 10a9 9 0 1 1 1 8M12 7v5l3 2","user" to "M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0M4 21v-2a8 8 0 0 1 16 0v2","back" to "m14 5-7 7 7 7","arrow" to "M4 12h16m-6-6 6 6-6 6","chevron" to "m9 5 7 7-7 7","plus" to "M12 5v14M5 12h14","search" to "M16 10a6 6 0 1 1-12 0 6 6 0 0 1 12 0m-1 5 6 6","filter" to "M4 7h16M4 17h16M8 4v6m8 4v6","sun" to "M16 12a4 4 0 1 1-8 0 4 4 0 0 1 8 0M12 2v2m0 16v2M2 12h2m16 0h2M5 5l1 1m12 12 1 1M5 19l1-1M18 6l1-1","cloud" to "M6 18a5 5 0 0 1-1-10 7 7 0 0 1 13-1 5 5 0 0 1 0 11H6","rain" to "M6 15a4 4 0 0 1-1-8 6 6 0 0 1 11-1 4 4 0 0 1 2 9M8 18l-1 3m5-3-1 3m5-3-1 3","thermo" to "M10 14V5a2 2 0 0 1 4 0v9a4 4 0 1 1-4 0M12 9v8","snow" to "M12 2v20M3.3 7l17.4 10M3.3 17 20.7 7M9 4l3 3 3-3M9 20l3-3 3 3","book" to "M3 4h7l2 2 2-2h7v15h-7l-2 2-2-2H3V4M12 6v15","bag" to "M4 7h16v14H4zM8 7V4h8v3M4 12h16","heart" to "M12 21 3 12C-3 4 9-1 12 6 15-1 27 4 21 12l-9 9","dislike" to "M9 14v5a2 2 0 0 0 4 0l1-5h5V3H8l-4 8v3h5M19 3h3v11h-3","check" to "m5 12 4 4L19 6","checkcircle" to "M22 11v1a10 10 0 1 1-6-9M9 11l3 3L22 4","camera" to "M3 7h4l2-3h6l2 3h4v14H3V7M16 13a4 4 0 1 1-8 0 4 4 0 0 1 8 0","image" to "M3 3h18v18H3zM3 17l6-6 4 4 3-3 5 5M9 7h.01","upload" to "M12 16V3m-5 5 5-5 5 5M4 15v6h16v-6","shirt" to "m8 3 4 2 4-2 6 4-3 5-3-2v11H8V10l-3 2-3-5 6-4","edit" to "m15 4 5 5M3 21l5-1L21 7l-5-5L3 15v6","trash" to "M3 6h18M9 6V3h6v3M5 6l1 15h12l1-15M10 10v7m4-7v7","repeat" to "M4 7h16l-4-4m4 4-4 4M20 17H4l4-4m-4 4 4 4","bookmark" to "M5 3h14v18l-7-5-7 5V3","settings" to "M12 8a4 4 0 1 1 0 8 4 4 0 0 1 0-8M10 2h4l1 3 3-1 3 3-1 3 2 1v3l-3 1 1 3-3 3-3-1-1 2h-3l-1-3-3 1-3-3 1-3-2-1v-3l3-1-1-3 3-3 3 1 1-2","help" to "M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0M9 8a3 3 0 0 1 6 0c0 2-3 2-3 5m0 4h.01","logout" to "M9 3H3v18h6M9 12h13m-5-5 5 5-5 5","eye" to "M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0","close" to "m6 6 12 12M6 18 18 6","run" to "M14 5a2 2 0 1 1 0-4 2 2 0 0 1 0 4M5 10l4-3 5 2 3 4h4M14 9l-3 6 5 3v4M11 15l-4 5H3","party" to "m4 21 4-13 9 9-13 4M11 4l2-2m4 6 4-3M18 12h4M9 5l-1-3m8 2 1-2","leaf" to "M20 3C5 1 0 9 6 16c8 6 16 0 14-13M4 21 15 10","mail" to "M3 5h18v14H3V5m0 0 9 8 9-8","lock" to "M5 10h14v11H5zM8 10V6a4 4 0 0 1 8 0v4","grid" to "M3 3h7v7H3zM14 3h7v7h-7zM3 14h7v7H3zM14 14h7v7h-7z")
internal data class LogoStroke(val d:String,val width:Float,val delay:Int,val duration:Int)
internal val logoStrokes=listOf(
 LogoStroke("M145 64 C180 48 204 15 178 14 C126 12 66 61 36 109 C11 150 17 184 44 183 C83 181 132 138 169 98",3.1f,0,410),
 LogoStroke("M114.19 32.75 C82.8 51.04 54 80.2 36 109 C21 133.6 17.16 155.68 22.32 169.19",5.7f,119,142),
 LogoStroke("M169 98 C194 67 218 28 231 27 C243 27 207 79 181 108 C161 131 158 149 170 150 C184 150 201 130 211 115",3.1f,380,285),
 LogoStroke("M223.33 51.76 C212.62 69.14 195.3 92.05 181 108 C169 121.8 163.12 133.8 162.93 141.41",4.8f,497,103),
 LogoStroke("M211 115 C218 103 230 102 233 112 C238 127 221 149 211 143 C201 136 216 108 225 111 C231 113 229 126 239 124 C245 123 250 116 253 112",3.1f,635,205),
 LogoStroke("M233.59 121.56 C231.48 134.68 219 147.8 211 143 C210.2 142.44 209.56 141.75 209.06 140.94",4.7f,686,50),
 LogoStroke("M253 112 C261 101 274 105 269 113 C266 118 256 114 258 121 C260 128 272 143 260 152 C251 160 243 156 247 149 C251 141 273 132 286 121",3.1f,815,200),
 LogoStroke("M258.87 123.33 C261.43 129.25 267.22 138.4 264.59 145.99",4.7f,875,33),
 LogoStroke("M286 121 C298 121 315 105 305 103 C296 100 283 116 283 130 C282 151 307 144 324 124",3.1f,990,175),
 LogoStroke("M296.28 104.86 C289.37 109.42 283 120.2 283 130 C282.8 134.2 283.64 137.28 285.25 139.36",4.7f,1048,54),
 LogoStroke("M324 124 C338 104 350 80 359 69 C350 79 332 110 325 129 C314 158 338 147 361 123",3.1f,1140,175),
 LogoStroke("M352.68 77.26 C343.24 90.92 330.6 113.8 325 129 C323.02 134.22 322.17 138.14 322.25 140.93",4.8f,1207,63),
 LogoStroke("M374 48 C390 25 434 12 445 24 C457 38 419 97 382 169",3.1f,1290,205),
 LogoStroke("M447.2 33.23 C445.72 54.65 417.13 101.81 387.55 158.3",5.6f,1367,118),
 LogoStroke("M409 118 C437 73 467 29 481 31 C498 34 464 93 450 129 C473 99 505 55 521 59 C536 63 508 106 496 138 C484 169 490 185 508 182 C520 180 532 171 540 164",3.1f,1475,285),
 LogoStroke("M485.65 38.89 C485.2 56.68 461.2 100.2 450 129",5.3f,1545,55),
 LogoStroke("M524.48 71.78 C520.64 87.81 504.4 115.6 496 138 C488.2 158.15 488 171.96 493.77 178.34",5.4f,1666,64),
 LogoStroke("M561 110 C548 96 529 114 527 132 C524 153 543 137 563 108 C551 126 545 143 555 142 C567 140 582 122 588 113",3.1f,1740,210),
 LogoStroke("M550.48 105 C539.56 105 528.5 118.5 527 132 C526.55 135.15 526.59 137.47 527.06 139.03",4.9f,1753,49),
 LogoStroke("M563 108 C554.6 120.6 549.14 132.71 550.05 138.5",4.8f,1858,36),
 LogoStroke("M588 113 C600 95 608 78 618 69 C607 83 591 111 584 130 C576 154 602 142 621 121",3.1f,1920,155),
 LogoStroke("M614.56 73.6 C603.89 88.51 590.3 112.9 584 130 C582.64 134.08 582.26 137.12 582.67 139.25",4.8f,1971,63),
 LogoStroke("M651 112 C663 97 643 101 634 111 C621 124 621 139 631 141 C644 145 665 124 681 108",3.1f,2050,160),
 LogoStroke("M634 111 C623.6 121.4 621.52 133.08 626.22 138.36",4.8f,2090,38),
 LogoStroke("M681 108 C709 72 742 21 756 20 C772 19 723 79 688 116 C679 126 673 136 669 144 C689 122 711 101 718 108 C726 117 705 137 722 145 C739 158 771 146 789 127 C795 121 800 114 803 107",3.1f,2190,265),
 LogoStroke("M757.05 29.38 C748.38 47.56 714.25 88.25 688 116 C679 126 673 136 669 144",4.9f,2261,80),
 LogoStroke("M718 108 C725.6 116.55 707.03 135.03 719.73 143.71",4.8f,2377,21),
 LogoStroke("M323 96 C343 94 366 93 386 94",2.8f,2460,70),
 LogoStroke("M583 96 C602 94 625 93 646 94",2.8f,2530,70),
)
@Composable internal fun LineIcon(name:String,tint:Color=LocalContentColor.current,modifier:Modifier=Modifier.size(22.dp),filled:Boolean=false){val path=remember(name){PathParser().parsePathString(navigationPaths.getValue(name)).toPath()};Canvas(modifier){withTransform({scale(size.width/24f,size.height/24f,androidx.compose.ui.geometry.Offset.Zero)}){if(filled)drawPath(path,tint);drawPath(path,tint,style=Stroke(width=1.55f,cap=StrokeCap.Round,join=StrokeJoin.Round))}}}


internal fun readBitmap(c:Context,u:Uri):Bitmap{
 fun stream()=c.contentResolver.openInputStream(u)?:error("无法读取照片")
 val opts=BitmapFactory.Options().apply{inJustDecodeBounds=true;inSampleSize=1}
 stream().use{BitmapFactory.decodeStream(it,null,opts)}
 require(opts.outWidth>0&&opts.outHeight>0){"图片读取异常，请重新拍摄或从相册选择"}
 opts.inJustDecodeBounds=false
 while(maxOf(opts.outWidth,opts.outHeight)/opts.inSampleSize>2400)opts.inSampleSize*=2
 val bitmap=stream().use{BitmapFactory.decodeStream(it,null,opts)}?:error("无法读取照片")
 val orientation=runCatching{stream().use{android.media.ExifInterface(it).getAttributeInt("Orientation",1)}}.getOrDefault(1)
 if(orientation !in 2..8)return bitmap
 val transform=android.graphics.Matrix().apply{
  postRotate(when(orientation){3,4->180f;5,6->90f;7,8->270f;else->0f})
  if(orientation in listOf(2,4,5,7))postScale(-1f,1f)
 }
 return Bitmap.createBitmap(bitmap,0,0,bitmap.width,bitmap.height,transform,true)
}
@Composable private fun App(){
 val ctx=LocalContext.current
 val m:Model=viewModel(factory=object:ViewModelProvider.Factory{
  @Suppress("UNCHECKED_CAST") override fun <T:ViewModel> create(modelClass:Class<T>)=Model(ctx) as T
 })
 val scope=rememberCoroutineScope()
 var pending by androidx.compose.runtime.saveable.rememberSaveable{mutableStateOf("")}
 fun importPhoto(u:Uri){
  scope.launch{
   try{
    val id="clothes-"+System.currentTimeMillis()
    val file=withContext(Dispatchers.IO){
     val folder=java.io.File(ctx.filesDir,"clothes").apply{mkdirs()}
     val dest=java.io.File(folder,"$id.jpg")
     val image=readBitmap(ctx,u)
     dest.outputStream().use{check(image.compress(Bitmap.CompressFormat.JPEG,94,it))}
     dest
    }
    m.draft=Garment(id,"新衣物","Tops","灰色","Casual","All Seasons",img=Uri.fromFile(file).toString())
    m.page="add";m.toast="图片已读取，准备开始识别"
   }catch(e:Exception){m.toast="照片读取失败，请重新选择"}
  }
 }
 val camera=rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()){ok->if(ok&&pending!="")importPhoto(Uri.parse(pending))}
 val gallery=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){u->if(u!=null)importPhoto(u)}
 val launchCamera:()->Unit={
  try{
   val file=java.io.File(java.io.File(ctx.cacheDir,"camera").apply{mkdirs()},"capture.jpg")
   val uri=FileProvider.getUriForFile(ctx,ctx.packageName+".fileprovider",file)
   pending=uri.toString();camera.launch(uri)
  }catch(e:Exception){m.toast="无法启动相机，请从相册上传"}
 }
 BackHandler(m.modal!=""||m.page !in listOf("home","login")){m.back()}
 LaunchedEffect(m.city,m.service,m.code,m.page=="home"&&m.live==null){
  if(m.live==null&&m.page=="home"&&m.service.isNotBlank())try{
   val r=m.api("/api/weather?city="+Uri.encode(m.city));m.live=r
   m.weather=r.getString("weather");m.temp=r.getString("temp")
  }catch(e:CancellationException){throw e}catch(e:Exception){m.toast="天气获取失败："+e.message}
 }
 BoxWithConstraints(Modifier.fillMaxSize().background(Bg).imePadding()){
  val nav=m.page !in listOf("login","signup","forgot","splash")
  CompositionLocalProvider(screen provides maxHeight,viewport provides (maxHeight-if(nav)120.dp else 44.dp)){
   Column(Modifier.fillMaxSize().then(if(m.modal!="")Modifier.blur(3.dp)else Modifier)){
    Row(Modifier.fillMaxWidth().height(29.dp).padding(horizontal=25.dp),Arrangement.SpaceBetween,Alignment.CenterVertically){
     T("9:41",11,weight=bold)
     Row(verticalAlignment=Alignment.CenterVertically){Row(Modifier.padding(top=6.dp),Arrangement.spacedBy(2.dp),Alignment.Bottom){
      listOf(3,6,8).forEach{Box(Modifier.width(11.dp).height(it.dp).background(Ink))}
     };Gap(7);T("◔",14,weight=bold);Gap(7);T("▰",11,weight=bold);Gap(2)}
    }
    key(m.page){
     val anim=remember{Animatable(if(m.motion&&m.page!="splash")0f else 1f)}
     LaunchedEffect(Unit){anim.animateTo(1f,tween(360,easing=CubicBezierEasing(.25f,.1f,.25f,1f)))}
     Box(Modifier.weight(1f).fillMaxWidth().clipToBounds().graphicsLayer{alpha=anim.value;translationX=13.dp.toPx()*(1-anim.value)}){
      when(m.page){
       "splash"->Splash(m)
       "login","signup","forgot"->Auth(m)
       "home"->Home(m)
       "wardrobe"->Wardrobe(m)
       "add"->AddPage(m,{gallery.launch("image/*")},launchCamera)
       "recognition"->Recognition(m)
       "edit"->EditPage(m)
       "detail"->Detail(m)
       "match"->Match(m)
       "generating"->Generating(m)
       "looks"->Looks(m)
       "history"->History(m)
       "profile"->Profile(m)
       "settings"->Settings(m)
       "preferences","help","edit-profile","directory"->More(m)
       "replace"->ReplacePage(m)
       "outfit"->OutfitDetail(m)
      }
     }
    }
    if(nav)Navigation(m)
    Box(Modifier.fillMaxWidth().height(15.dp).background(Color.White),Alignment.TopCenter){
     Box(Modifier.padding(top=6.dp).size(96.dp,4.dp).panel(4,Color(0xff554948)))
    }
   }
   if(m.modal!="")Modal(m)
   if(m.toast!=""){
    LaunchedEffect(m.toast){delay(2200);m.toast=""}
    Row(Modifier.align(Alignment.BottomCenter).padding(bottom=100.dp).shadow(16.dp,shape(14)).panel(14).padding(horizontal=20.dp,vertical=15.dp),verticalAlignment=Alignment.CenterVertically){
     Glyph("checkcircle",19);Gap(7);T(m.toast,12,Rose)
    }
   }
  }
 }
}
@Composable private fun Navigation(m:Model){
 val active=when(m.page){
  "add","edit","recognition","detail"->"wardrobe"
  "generating","looks","outfit","replace"->"match"
  "preferences","edit-profile","settings","help"->"profile"
  else->m.page
 }
 Column(Modifier.fillMaxWidth().height(76.dp).background(Color.White)){
  HorizontalDivider(color=Color(0xfff2e9e7))
  Row(Modifier.fillMaxWidth().padding(horizontal=9.dp)){
   listOf("home","wardrobe","match","history","profile").forEachIndexed{i,r->
    val chosen=active==r
    val c=if(chosen)Rose else Color(0xffb3a5a1)
    Column(Modifier.weight(1f).fillMaxHeight().tap{m.shortcut="";m.profileScroll=0;m.page=r}.padding(top=11.dp),horizontalAlignment=Alignment.CenterHorizontally){
     Box(Modifier.offset(y=if(chosen)(-2).dp else 0.dp).size(45.dp,28.dp).panel(12,if(chosen)Blush else Color.Transparent),Alignment.Center){
      Glyph(listOf("home","wardrobe","sparkles","history","user")[i],21,c)
     }
     Gap(2);T(listOf("首页","衣橱","穿搭","历史","我的")[i],10,c,h=12);Gap(3);T(r.replaceFirstChar{it.uppercase()},7,c.copy(.75f),h=8)
    }
   }
  }
 }
}

