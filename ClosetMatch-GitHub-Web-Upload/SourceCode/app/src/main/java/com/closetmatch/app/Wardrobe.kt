package com.closetmatch.app

import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.semantics.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.*
import org.json.*



@Composable internal fun Home(m:Model){
 Page{
  Gap(25)
  Row(Modifier.fillMaxWidth().height(62.dp),Arrangement.SpaceBetween,Alignment.CenterVertically){
   Column{
    Gap(7);T(java.text.SimpleDateFormat("M月d日EEEE",java.util.Locale.CHINA).format(java.util.Date()),10,Color(0xffaa9693),spacing=.5f)
    Gap(8);Row(verticalAlignment=Alignment.CenterVertically){T("早安，"+m.user,22,weight=FontWeight.SemiBold,spacing=.65f);Gap(6);T("☀\uFE0E",20,Rose,family=serif)}
   }
   Box(Modifier.offset(x=12.dp,y=4.dp).tap{m.page="profile"}){Avatar()}
  }
  Gap(24)
  val w=m.live
  Row(Modifier.fillMaxWidth().height(74.dp).clip(shape(18)).background(Brush.horizontalGradient(listOf(Color(0xfff8e6e9),Color(0xfffbefed))))
   .tap{m.modal="city"}.padding(horizontal=18.dp),Arrangement.spacedBy(14.dp),Alignment.CenterVertically){
   Glyph(when(w?.optString("weather")){"Rainy"->"rain";"Cloudy"->"cloud";else->"sun"},42,Color(0xffbd8e91))
   T((w?.optString("temperature")?:"--")+"°",30,family=serif,spacing=-1f)
   Column{
    T(if(w==null)"天气加载中" else zh(w.optString("weather")),10,h=19)
    T(if(w==null)"--° / --°" else w.optString("min")+"° / "+w.optString("max")+"°",10,Color(0xffab8b8f),h=19)
   }
   Spacer(Modifier.weight(1f))
   Column(horizontalAlignment=Alignment.End){
    T(m.city+" ⌄  ",9,Color(0xffa78287),h=19);T(if(w==null)"点击选择城市" else "实时天气",9,Color(0xffa78287),h=17)
   }
  }
  Section("今日穿搭","为我搭配","Daily inspiration"){m.page="match"}
  Box(Modifier.fillMaxWidth().height(268.dp).panel(22).tap{m.page="match"}){
   Photo("assets/hero.jpg",Modifier.fillMaxSize(),ContentScale.Crop,BiasAlignment(0f,-.26f))
   Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Transparent,.35f to Color.Transparent,1f to Color(0x6e342c27))))
   val cream=Color(0xdfffffff)
   Row(Modifier.padding(15.dp).height(28.dp).panel(20,cream).padding(horizontal=10.dp),verticalAlignment=Alignment.CenterVertically){
    Glyph("sparkles",12,Color(0xff896d6a));T(" A little pink, a little joy",9,Color(0xff896d6a))
   }
   Column(Modifier.align(Alignment.BottomStart).padding(start=19.dp,bottom=20.dp)){
    T("THE SOFT EDIT / 01",9,Color.White,spacing=1.8f);Gap(10)
    T("Less effort. More you.",27,Color.White,h=32,family=serif,spacing=.16f);Gap(7)
    T("把温柔穿在身上，把日常过成喜欢的样子。",11,Color.White)
   }
   Box(Modifier.align(Alignment.BottomEnd).padding(end=18.dp,bottom=23.dp).size(39.dp).panel(20,cream),Alignment.Center){Glyph("arrow",22,Color(0xff8e626b))}
  }
  Section("我的衣橱","查看全部","Your little collection"){m.page="wardrobe"}
  Stats(m);Gap(13)
  Twin({Quick("camera","收纳一件新喜欢","Add clothes · 拍照添加"){m.page="add"}},{Quick("sparkles","今天，穿什么？","Smart match · 发现新搭法"){m.page="match"}})
  Note("A lovely day starts with a little inspiration.");Foot("天气数据来自 Open-Meteo")
 }
}
@Composable private fun Quick(icon:String,title:String,en:String,click:()->Unit){
 Column(Modifier.fillMaxWidth().height(103.dp).panel(17).border(1.dp,Color(0xfff0e4e5),shape(17)).tap(click).padding(18.dp)){
  Glyph(icon,24);Gap(10);T(title,11,weight=medium);Gap(5);T(en,9,muted)
 }
}
@Composable internal fun Stats(m:Model,profile:Boolean=false){
 Row(Modifier.fillMaxWidth().height(if(profile)78.dp else 95.dp).panel().padding(top=17.dp)){
  listOf(m.clothes.size,m.history.count{it.saved},m.history.count{it.worn}).forEachIndexed{i,n->
   if(i>0)VerticalDivider(Modifier.height(61.dp),color=line)
   Column(Modifier.weight(1f).height(61.dp).tap{m.shortcut="";m.page=if(i==0)"wardrobe" else "history"},horizontalAlignment=Alignment.CenterHorizontally){
    T(n.toString().padStart(2,'0'),25,Rose,h=30,family=serif);Gap(13)
    T(listOf("衣橱单品","收藏穿搭","穿搭足迹")[i],9,Color(0xff9b8d8c))
   }
  }
 }
}
@Composable internal fun Tile(x:Garment,chosen:Boolean=false,click:()->Unit){
 Column(Modifier.fillMaxWidth().tap(click)){
  val bg=Color(0xfff0edeb)
  Box(Modifier.fillMaxWidth().height(210.dp).panel(17,bg).then(if(chosen)Modifier.border(2.dp,Color(0xffce94a3),shape(17))else Modifier)){
   Photo(x.img,Modifier.fillMaxSize(),multiply=bg)
   T(zh(x.category),8,Color(0xff8d7a75),Modifier.padding(9.dp).panel(6,Color.White.copy(.6f)).padding(horizontal=6.dp,vertical=4.dp),h=11)
   Box(Modifier.align(Alignment.BottomEnd).padding(10.dp).size(12.dp).shadow(1.dp,CircleShape).background(Color.White).padding(2.dp).clip(CircleShape).background(swatch[x.color]?:Color.Gray))
  }
  Gap(10);T(x.name,11,weight=medium);Gap(11)
  Row(verticalAlignment=Alignment.CenterVertically){T(zh(x.style)+"  ·  "+x.color,10,muted);if(chosen){Gap(4);Tag("✓ 当前单品",true)}}
  Gap(2)
 }
}
@Composable internal fun Empty(icon:String,msg:String,action:String,click:()->Unit){
 Column(Modifier.fillMaxWidth().padding(vertical=45.dp),horizontalAlignment=Alignment.CenterHorizontally){
  Glyph(icon,38);Gap(16);T(msg,12,muted,h=23,center=true);T(action,11,Rose,Modifier.tap(click).padding(vertical=5.dp))
 }
}
@Composable internal fun Wardrobe(m:Model){
 val xs=m.clothes.filter{x->
  val english=listOf("White","Black","Gray","Red","Orange","Yellow","Green","Cyan","Blue","Purple","Pink","Brown","Khaki","Navy").getOrNull(colors.indexOf(x.color))
  (m.category=="All"||x.category==m.category)&&(m.filterColor=="All"||x.color==m.filterColor)&&
  (m.filterSeason=="All"||x.season.contains(m.filterSeason)||x.season=="All Seasons")&&
  listOf(x.name,x.category,zh(x.category),x.color,x.style,zh(x.style),english).joinToString(" ").contains(m.query,true)
 }
 Box(Modifier.fillMaxSize()){
  LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(bottom=95.dp)){
   item{
    Column(Modifier.padding(horizontal=gutter)){
     Title("我的衣橱","MY LITTLE WARDROBE","plus"){m.page="add"}
     Row(Modifier.fillMaxWidth().height(43.dp),Arrangement.spacedBy(9.dp)){
      Row(Modifier.weight(1f).fillMaxHeight().panel(13).border(1.dp,Color(0xfff1e9e6),shape(13)).padding(horizontal=13.dp),verticalAlignment=Alignment.CenterVertically){
       Glyph("search",17,Color(0xffb5a5a1));Gap(10)
       BasicTextField(m.query,{m.query=it},Modifier.fillMaxWidth(),singleLine=true,textStyle=TextStyle(fontSize=11.sp,color=Ink),decorationBox={field->
        Box{if(m.query=="")T("搜寻一件喜欢的衣服…",11,Color.Gray);field()}
       })
      }
      Box(Modifier.size(43.dp).panel(13).border(1.dp,Color(0xffeee3e1),shape(13)).tap{m.modal="filter"}.semantics{contentDescription="筛选"},Alignment.Center){Glyph("filter")}
     }
    }
    LazyRow(contentPadding=PaddingValues(horizontal=gutter,vertical=18.dp),horizontalArrangement=Arrangement.spacedBy(7.dp)){
     items(listOf("All")+cats){v->Pill(zh(v),m.category==v,Modifier.widthIn(min=60.dp),v){m.category=v}}
    }
    Row(Modifier.fillMaxWidth().padding(horizontal=gutter).padding(bottom=16.dp),Arrangement.SpaceBetween){
     T(xs.size.toString()+" 件单品 · 慢慢收集，常常喜欢",10,muted,h=14)
     T(if(m.filterColor=="All"&&m.filterSeason=="All")"按最近添加" else "已筛选",10,muted,h=14)
    }
    if(xs.isEmpty())Empty("hanger","这里还没有衣服\n添加一件，让灵感开始。","添加衣物"){m.page="add"}
   }
   items(xs.chunked(2)){row->
    Row(Modifier.padding(horizontal=gutter).padding(bottom=18.dp),Arrangement.spacedBy(12.dp)){
     row.forEach{x->Box(Modifier.weight(1f)){Tile(x){m.selected=x;m.page="detail"}}}
     if(row.size==1)Spacer(Modifier.weight(1f))
    }
   }
  }
  Box(Modifier.align(Alignment.BottomEnd).padding(end=gutter,bottom=8.dp).size(49.dp).shadow(10.dp,CircleShape,spotColor=Rose).background(ButtonPink)
   .tap{m.page="add"}.semantics{contentDescription="添加衣物"},Alignment.Center){Glyph("plus",22,Color.White)}
 }
}
@Composable internal fun UploadZone(forgot:Boolean=false){
 Column(Modifier.fillMaxWidth().height(if(forgot)180.dp else 270.dp).panel(24).drawBehind{
  drawRoundRect(Color(0xffd9b6bd),cornerRadius=androidx.compose.ui.geometry.CornerRadius(24.dp.toPx()),style=Stroke(2.dp.toPx(),pathEffect=PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(),2.dp.toPx()))))
 },Arrangement.Center,Alignment.CenterHorizontally){
  if(forgot){Glyph("mail",22,Ink);Gap(15)}else{Box(Modifier.size(76.dp).panel(38,Blush),Alignment.Center){Glyph("hanger",33)};Gap(19)}
  T(if(forgot)"别担心，我们来帮你" else "给你的衣服拍张照",16,weight=bold);Gap(10)
  T(if(forgot)"输入注册邮箱，演示密码找回流程。" else "纯色背景、光线充足\n让整件衣服清晰地出现在画面中",11,muted,h=20,center=true)
 }
}
@Composable internal fun AddPage(m:Model,pick:()->Unit,camera:()->Unit){
 Page{
  Title("添加衣物","ADD TO YOUR WARDROBE")
  T("A NEW PIECE, A NEW POSSIBILITY",10,Rose,spacing=2f);Gap(13)
  T("收藏这件小心动。",23,weight=medium);Gap(8)
  T("拍一张照片，让衣橱搭搭帮你整理。",12,muted,h=22);Gap(19)
  val x=m.draft
  if(x==null)UploadZone()else Photo(x.img,Modifier.fillMaxWidth().height(310.dp).panel(20,Color(0xfff4eeeb)))
  Gap(20)
  Row(Modifier.fillMaxWidth(),Arrangement.spacedBy(12.dp)){
   for(i in 0..1)Column(Modifier.weight(1f).height(107.dp).panel().tap(if(i==0)camera else pick),Arrangement.Center,Alignment.CenterHorizontally){
    Glyph(if(i==0)"camera" else "image",25);Gap(8);T(if(i==0)"拍照添加" else "从相册上传",11,h=20);T(if(i==0)"Take a Photo" else "Upload from Gallery",9,muted,h=16)
   }
  }
  if(x==null){
   Gap(22);Text("使用粉色外套，体验识别流程",Modifier.align(Alignment.CenterHorizontally).tap{m.draft=sample;m.toast="粉色外套已准备好"},fontSize=11.sp,color=Rose,textDecoration=androidx.compose.ui.text.style.TextDecoration.Underline)
  }else{Gap(20);Action("开始智能识别","sparkles"){m.page="recognition"}}
  Gap(22);Tip("✧ 让识别更准确的小诀窍","一次上传一件衣服，尽量避免遮挡与复杂背景。\n识别结果可在下一步手动检查和修改。")
 }
}



@Composable internal fun Recognition(m:Model){
 val ctx=LocalContext.current
 val x=m.draft?:sample
 var completed by remember{mutableIntStateOf(0)}
 var percent by remember{mutableIntStateOf(4)}
 var values by remember{mutableStateOf(listOf<String>())}
 LaunchedEffect(Unit){
  while(percent<88){delay(900);if(values.isNotEmpty())break;percent=minOf(88,percent+maxOf(2,((90-percent)*.12+ .5).toInt()))}
 }
 LaunchedEffect(Unit){
  try{
   val payload=if(x.img==sample.img)JSONObject().put("sample",true)else JSONObject().put("image",withContext(Dispatchers.IO){encodePhoto(ctx,Uri.parse(x.img))})
   val result=m.api("/api/recognize",payload)
   val g=x.copy(name=result.getString("name"),category=result.getString("category"),color=result.getString("color"),style=result.getString("style"),season=result.getString("season"))
   values=listOf(g.category,g.color,g.style,g.season)
   for(i in 1..4){completed=i;percent=maxOf(percent,i*25);if(m.motion)delay(105)}
   delay(420);m.draft=g;m.editing=false;m.page="edit"
  }catch(e:CancellationException){throw e}catch(e:Exception){m.page="add";m.toast="识别失败："+e.message}
 }
 val transition=rememberInfiniteTransition(label="scan")
 val lineY by transition.animateFloat(.12f,.88f,infiniteRepeatable(tween(1200),RepeatMode.Reverse),label="line")
 val small=screen.current<=820.dp
 Page{
  Title("智能识别","AI RECOGNITION",gap=15)
  Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){
   T("GETTING TO KNOW YOUR CLOTHES",10,Rose,spacing=2f);Gap(11);T("每一个细节，都被看见。",19,weight=medium);Gap(10)
   if(!small)T("稍等片刻，正在了解这件衣服…",12,muted,h=22)
  }
  Gap(if(small)12 else 15)
  val bg=Color(0xfff5ecea)
  Box(Modifier.fillMaxWidth().height(if(small)180.dp else 235.dp).panel(22,bg)){
   Photo(x.img,Modifier.fillMaxSize().padding(20.dp),multiply=bg)
   Canvas(Modifier.fillMaxSize()){
    val inset=18.dp.toPx()
    for(i in listOf(1,-1))for(j in listOf(1,-1)){
     val a=Offset(if(i==1)inset else size.width-inset,if(j==1)inset else size.height-inset)
     for(b in listOf(Offset(i*25.dp.toPx(),0f),Offset(0f,j*25.dp.toPx())))drawLine(Color(0xffd5a0ad),a,a+b,2.dp.toPx())
    }
    val y=size.height*if(m.motion)lineY else .15f
    drawRect(Brush.verticalGradient(listOf(Color.Transparent,ButtonPink.copy(.3f)),y-60.dp.toPx(),y),Offset(0f,y-60.dp.toPx()),androidx.compose.ui.geometry.Size(size.width,60.dp.toPx()))
    drawLine(Color(0xffd49aa9),Offset(15.dp.toPx(),y),Offset(size.width-15.dp.toPx(),y),2.dp.toPx())
   }
  }
  Gap(14);Row(Modifier.fillMaxWidth(),Arrangement.SpaceBetween){T("正在整理衣物信息",10,Rose);T("$percent%",10,Rose,weight=bold)}
  Gap(12);Box(Modifier.fillMaxWidth().height(4.dp).panel(4,Blush)){Box(Modifier.fillMaxHeight().fillMaxWidth(percent/100f).background(Rose))}
  Gap(16)
  repeat(2){row->
   if(row>0)Gap(7)
   Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){
    repeat(2){col->
     val i=row*2+col;val done=i<completed;val color=if(done)Rose else Color(0xffc3b6b3)
     Row(Modifier.weight(1f).height(58.dp).panel(12).padding(10.dp)){
      Glyph(if(done)"checkcircle" else "sparkles",17,color);Gap(6)
      Column{T(listOf("类别 Category","颜色 Color","风格 Style","季节 Season")[i],10,color);Gap(5);if(done)T(zh(values[i]),11,Color(0xff976171))}
     }
    }
   }
  }
  Foot("正在使用 AI 识别 · 结果支持手动修改")
 }
}
@Composable internal fun EditPage(m:Model){
 val editing=m.editing
 var x by remember{mutableStateOf(if(editing)m.selected?:sample else m.draft?:sample)}
 Page{
  if(editing)Title("编辑衣物","EDIT CLOTHES")else{
   Title("识别完成","A LITTLE CLOSER TO YOUR STYLE")
   Row(Modifier.fillMaxWidth().height(46.dp).panel(12,Blush).padding(horizontal=12.dp),verticalAlignment=Alignment.CenterVertically){
    Glyph("checkcircle",18);Gap(7);T("已识别 4 项信息，确认后就能收进衣橱啦",11,Rose)
   };Gap(20)
  }
  Photo(x.img,Modifier.fillMaxWidth().height(175.dp).panel(17,Color(0xffeee9e6)));Gap(25)
  Field("衣物名称",x.name){x=x.copy(name=it)}
  Row(Modifier.fillMaxWidth(),Arrangement.spacedBy(12.dp)){
   Column(Modifier.weight(1f)){Select("类别 · Category",x.category,cats){x=x.copy(category=it)}}
   Column(Modifier.weight(1f)){Select("颜色 · Color",x.color,colors){x=x.copy(color=it)}}
  }
  Select("风格 · Style",x.style,styles){x=x.copy(style=it)}
  Select("季节 · Season",x.season,seasons){x=x.copy(season=it)}
  Action(if(editing)"保存修改" else "保存到衣橱 · Save","check"){
   if(x.name.isBlank())m.toast="请为衣物起个名字" else{
    m.category="All";m.filterSeason="All";m.filterColor="All";m.query=""
    if(editing){
     m.changeClothes(m.clothes.map{if(it.id==x.id)x else it});m.selected=x;m.page="detail";m.toast="衣物信息已更新"
    }else{
     m.changeClothes(listOf(x.copy(id="clothes-"+System.currentTimeMillis(),worn=0))+m.clothes)
     m.draft=null;m.page="wardrobe";m.toast="已收进衣橱，新的灵感开始了"
    }
   }
  }
 }
}
@Composable internal fun DetailTitle(title:String,sub:String,right:@Composable ()->Unit){
 Row(Modifier.fillMaxWidth().padding(top=22.dp,bottom=18.dp),verticalAlignment=Alignment.CenterVertically){
  Column(Modifier.weight(1f)){T(title,21,weight=bold);Gap(12);T(sub,10,muted);Gap(2)}
  right()
 }
}
@Composable internal fun Detail(m:Model){
 val x=m.selected?:return
 Page{
  Title("衣物详情","THE DETAILS")
  Photo(x.img,Modifier.fillMaxWidth().height(330.dp).panel(22,Color(0xfff0eae6)));Gap(5)
  DetailTitle(x.name,"A little piece of your everyday."){Tag(zh(x.category),true)}
  Column(Modifier.fillMaxWidth().panel().padding(22.dp),Arrangement.spacedBy(20.dp)){
   listOf("类别 Category" to x.category,"颜色 Color" to x.color,"风格 Style" to x.style,"季节 Season" to x.season).chunked(2).forEach{row->
    Row(Modifier.fillMaxWidth(),Arrangement.spacedBy(20.dp)){row.forEach{(k,v)->Column(Modifier.weight(1f)){T(k,10,muted);Gap(7);T(zh(v),12,h=19)}}}
   }
  }
  Gap(18)
  Row(Modifier.fillMaxWidth().height(65.dp).panel(15,Blush).padding(horizontal=17.dp),Arrangement.spacedBy(12.dp),Alignment.CenterVertically){
   Glyph("history",22,Ink);T(x.worn.toString(),26,Rose,family=serif);Column{T("次穿着记录",11);T("每一次出门，都有它的陪伴",9,Color(0xffae9397))}
  }
  Gap(20)
  Twin({Action("编辑 · Edit","edit",1){m.editing=true;m.page="edit"}},{Action("删除 · Delete","trash",2){m.modal="delete"}})
 }
}

