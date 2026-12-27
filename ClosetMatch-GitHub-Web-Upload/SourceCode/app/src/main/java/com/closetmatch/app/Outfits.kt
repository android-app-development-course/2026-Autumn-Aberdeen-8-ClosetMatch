package com.closetmatch.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import org.json.*



@Composable private fun Options(label:String,en:String,values:List<String>,icons:List<String>,selected:String,click:(String)->Unit){
 Gap(25)
 Row(Modifier.fillMaxWidth(),Arrangement.SpaceBetween,Alignment.CenterVertically){T(label,13,weight=bold);T(en,9,muted)}
 Gap(13)
 values.indices.chunked(3).forEachIndexed{index,row->
  if(index>0)Gap(9)
  Row(Modifier.fillMaxWidth(),Arrangement.spacedBy(9.dp)){
   row.forEach{i->
    val v=values[i];val on=v==selected
    Column(Modifier.weight(1f).height(90.dp).panel(14,if(on)Blush else Color.White).border(1.dp,if(on)Color(0xffdca5b3)else Color(0xffeee5e3),shape(14)).tap{click(v)},Arrangement.Center,Alignment.CenterHorizontally){
     Glyph(icons[i],23,if(on)Rose else Color(0xffa5948f));Gap(7)
     T(if(v=="Daily Commute")"通勤" else zh(v),if(gutter==18.dp)9 else 10,if(on)Color(0xffa16575)else Ink)
     Gap(7);T(v,8,if(on)Rose else Color(0xffab9b96),h=10)
    }
   }
  }
 }
}
@Composable internal fun Match(m:Model){
 Page{
  Title("智能穿搭","YOUR DAILY STYLE, REIMAGINED")
  Intro("sparkles","今天想怎么穿？","What’s your mood today?","用已有的衣服，搭出今天的新鲜感。")
  Options("01 今天的天气","WEATHER",listOf("Sunny","Cloudy","Rainy"),listOf("sun","cloud","rain"),m.weather){m.weather=it}
  Gap(10)
  Chips{listOf("Hot","Warm","Cool","Cold").forEachIndexed{i,v->
   Pill((if(i==0)"热" else zh(v))+" · "+v,m.temp==v,Modifier.widthIn(min=listOf(75,98,91,91)[i].dp)){m.temp=v}
  }}
  Options("02 今天去哪里","OCCASION",listOf("Class","Daily Commute","Party","Date","Exercise","Interview"),listOf("book","bag","party","heart","run","shirt"),m.scene){m.scene=it}
  Gap(25);Row(Modifier.fillMaxWidth(),Arrangement.SpaceBetween,Alignment.CenterVertically){T("03 今天的风格",13,weight=bold);T("YOUR STYLE",9,muted)}
  Gap(13);Chips{styles.forEach{v->Pill(zh(v),m.style==v,en=v){m.style=v}}}
  Gap(25);Action("生成我的今日穿搭","sparkles"){m.generate()}
  Foot("只从你的衣橱中挑选 · 每次最多发现 4 种搭配可能")
 }
}
@Composable internal fun Generating(m:Model){
 val preview=remember{m.preview().firstOrNull()}
 val compact=screen.current<=820.dp
 val transition=rememberInfiniteTransition(label="matching")
 LaunchedEffect(Unit){
  try{
   val catalog=JSONArray()
   m.clothes.forEach{catalog.put(it.json())}
   val data=JSONObject().put("clothes",catalog).put("weather",m.weather).put("temp",m.temp).put("scene",m.scene).put("style",m.style)
   val a=m.api("/api/outfits",data).getJSONArray("outfits")
   val result=List(minOf(a.length(),4)){i->
    val o=a.getJSONObject(i);val ids=o.getJSONArray("itemIds")
    val garments=List(ids.length()){ids.getString(it)}.distinct().mapNotNull{id->m.clothes.find{it.id==id}}
    val dress=garments.any{it.category=="Dresses"}
    val upper=garments.firstOrNull{it.category=="Outerwear"||(!dress&&it.category=="Tops")}
    val items=garments.filter{it.category !in listOf("Outerwear","Tops")||it==upper}
    Look("ai-look-"+System.currentTimeMillis()+"-"+i,o.getString("name"),o.getString("reason"),items,m.style,m.scene,m.weather,"LOOK 0"+(i+1))
   }.filter{it.items.isNotEmpty()}
   check(result.isNotEmpty()){"没有可用穿搭"}
   m.looks=result;m.current=null;m.page="looks"
  }catch(e:CancellationException){throw e}catch(e:Exception){m.page="match";m.toast="搭配失败："+e.message}
 }
 Page{
  Title("灵感搭配中","A LITTLE MAGIC IS HAPPENING")
  BoxWithConstraints(Modifier.fillMaxWidth().height(if(compact)235.dp else 275.dp).background(Brush.radialGradient(listOf(Color(0xfff2d9de),Bg)))){
   val entries=preview?.items.orEmpty()
   if(entries.isEmpty())Box(Modifier.align(Alignment.Center)){Glyph("hanger")}
   entries.forEachIndexed{i,x->
    val f by transition.animateFloat(0f,1f,infiniteRepeatable(tween(1800),RepeatMode.Reverse,StartOffset(listOf(0,300,500,700).getOrElse(i){700})),label="piece")
    val bottom=i>1;val width=if(i==2&&entries.size==3)170 else if(i==3)105 else 125
    val height=if(bottom)90 else 145
    Photo(x.img,Modifier.offset(maxWidth*(if(i==2&&entries.size==3).5f else if(i%2==0).25f else .75f)-width.dp/2,maxHeight*(if(bottom).82f else .32f)-height.dp/2)
     .size(width.dp,height.dp).graphicsLayer{
      val r=if(m.motion)1-f else 0f
      translationX=when(i){0->-40f;2->0f;else->40f}*density*r;translationY=(if(i==2)30f else -10f)*density*r;alpha=1-.6f*r
     },multiply=Bg)
   }
  }
  Gap(20)
  Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){
   T("MADE FROM YOUR WARDROBE",10,Rose,spacing=2f);Gap(15);T("正在为你搭配",23);Gap(9);T("Creating Your Perfect Look",19,family=serif,h=22)
   Gap(15);T("正在让你的衣服，遇见新的可能。",12,muted,h=22);Gap(26)
   Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){
    repeat(3){i->
     val a by transition.animateFloat(1f,.25f,infiniteRepeatable(tween(1000),RepeatMode.Reverse,StartOffset(i*300)),label="pulse")
     Box(Modifier.size(6.dp).alpha(if(m.motion)a else 1f).panel(3,ButtonPink))
    }
   }
   Gap(26);Tag(zh(m.weather)+" · "+zh(m.scene)+" · "+zh(m.style),true)
  }
 }
}
private val collageBg=Color(0xfff5efeb)
@Composable private fun Collage(o:Look,height:Dp,stack:Boolean){
 Box(Modifier.fillMaxWidth().height(height).panel(15,collageBg)){
  BoxWithConstraints(Modifier.fillMaxSize().padding(start=10.dp,end=10.dp,top=16.dp,bottom=10.dp)){
   if(stack){
    val order=listOf("Tops","Outerwear","Dresses","Bottoms","Shoes")
    val garments=o.items.filter{it.category!="Accessories"}.sortedBy{order.indexOf(it.category)}
    val extras=o.items.filter{it.category=="Accessories"}
    val skirt=garments.any{it.img=="assets/skirt.jpg"}
    val pants=garments.any{it.category=="Bottoms"&&"裙" !in it.name&&"skirt" !in it.img}
    val weights=when{
     skirt&&garments.size==3->listOf(.36f,.22f,.19f)
     pants&&garments.size==3->listOf(.27f,.42f,.18f)
     pants&&garments.size==4->listOf(.22f,.26f,.34f,.15f)
     else->List(garments.size){1f/garments.size}
    }
    val w=if(extras.isEmpty())maxWidth else maxWidth*(2.4f/3.4f)
    garments.forEachIndexed{i,x->
     val y=when{
      skirt&&garments.size==3->listOf(.04f,.40f,.77f)[i]
      else->(1f-weights.sum())/2+weights.take(i).sum()
     }
     val path=if(x.img.startsWith("assets/")&&x.img.endsWith(".jpg"))x.img.replace("assets/","assets/flat-lay/").replace(".jpg",".webp") else x.img
     Photo(path,Modifier.offset(y=maxHeight*y).size(w,maxHeight*weights[i]),alignment=when(i){0->Alignment.BottomCenter;garments.lastIndex->Alignment.TopCenter;else->Alignment.Center},multiply=collageBg)
    }
    if(extras.isNotEmpty())Column(Modifier.align(Alignment.CenterEnd).width(maxWidth-w).fillMaxHeight(),Arrangement.SpaceEvenly,Alignment.CenterHorizontally){
     extras.forEach{Photo(it.img.replace("assets/","assets/flat-lay/").replace(Regex("^assets/(.*)\\.jpg$"),"assets/$1.webp"),Modifier.fillMaxWidth(.9f).height(this@BoxWithConstraints.maxHeight*.28f),multiply=collageBg)}
    }
   }else{
    val four=o.items.size>3;val split=maxWidth*if(four).52f else .56f;val top=maxHeight*if(four).65f else .64f
    o.items.take(4).forEachIndexed{i,x->
     Photo(x.img,Modifier.offset(if(i%2==0)0.dp else split,if(i<2)0.dp else top)
      .size(if(i%2==0)split else maxWidth-split,if(i==1&&!four)maxHeight else if(i<2)top else maxHeight-top),multiply=collageBg)
    }
   }
  }
  T(o.label,11,Color(0xff9d7a77),Modifier.padding(start=13.dp,top=12.dp),family=serif,italic=true,h=13)
  if(if(stack)o.items.none{it.category=="Accessories"} else o.items.size<=3)
   Box(Modifier.align(Alignment.BottomEnd).padding(13.dp).size(42.dp).graphicsLayer{rotationZ=-12f}.panel(21,Color.White.copy(.8f)).border(1.dp,Color(0xffe9d1d5),CircleShape),Alignment.Center){T("with love",10,Color(0xffb1858f),family=serif,italic=true)}
 }
}
private fun Model.react(o:Look,type:String){feedback[o.id]=if(feedback[o.id]==type)"" else type}
@Composable private fun RowScope.Reaction(m:Model,o:Look,type:String,large:Boolean=false){
 val hist=m.history.find{it.id==o.id}
 val active=when(type){"saved"->hist?.saved==true;"worn"->hist?.worn==true;else->m.feedback[o.id]==type}
 val (icon,cn,en)=when(type){
  "like"->Triple("heart","喜欢","Like")
  "dislike"->Triple("dislike","不喜欢","Dislike")
  "saved"->if(active)Triple("bookmark","取消收藏","Unsave")else Triple("bookmark","收藏穿搭","Save")
  else->if(active)Triple("checkcircle","取消已穿","Undo worn")else Triple("checkcircle","标记穿过","Worn")
 }
 val fg=when{large&&active->Color(0xff8f5b6d);active->Rose;!large->Color(0xffa59692);type=="saved"->Color(0xff603b46);else->Rose}
 val bg=when{large&&active->Mist;active->Blush;!large->Color.Transparent;type=="saved"->ButtonPink;else->Color.White}
 val r=if(large)14 else 9
 Row(Modifier.weight(1f).height(if(large)68.dp else 43.dp).panel(r,bg)
  .then(if(large&&(active||type=="worn"))Modifier.border(1.dp,if(active)Color(0xffc98e9e)else line,shape(r))else Modifier)
  .tap{if(type=="saved"||type=="worn")m.record(o,type=="saved")else m.react(o,type)},
  Arrangement.spacedBy(if(large)9.dp else 4.dp,Alignment.CenterHorizontally),Alignment.CenterVertically){
  val heart=active&&type=="like"
  LineIcon(icon,if(heart)Color(0xffdd5b75)else fg,Modifier.size(if(large)20.dp else 16.dp),heart)
  Column(horizontalAlignment=Alignment.CenterHorizontally){
   T(cn,if(large)13 else 10,fg,weight=if(large)bold else FontWeight.Normal,h=if(large)19 else 11);Gap(3)
   T(en,if(large)9 else 8,fg.copy(.7f),h=if(large)13 else 9)
  }
 }
}
@Composable private fun LookCard(m:Model,o:Look,history:Boolean=false){
 val height=viewport.current
 Column(Modifier.fillMaxWidth().panel(22).border(1.dp,Color(0xfff1e7e5),shape(22)).padding(13.dp)){
  // Measure the copy first so a long recommendation reduces the photo to its CSS minimum.
  androidx.compose.ui.layout.Layout(content={
   Box(Modifier.fillMaxWidth()){Collage(o,if(history)264.dp else height,!history)}
   Column(Modifier.fillMaxWidth().padding(horizontal=4.dp).padding(top=15.dp,bottom=5.dp)){
    T(o.name,16,weight=bold);Gap(10)
    Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){Tag(zh(o.style),true);Tag(zh(o.scene));Tag(zh(o.weather),sun=true)}
    Gap(12);T(o.items.joinToString(" ＋ "){it.name},9,Color(0xffa18e88),spacing=.2f);Gap(12)
    T(o.reason,10,Color(0xff9e8d86),h=19);Gap(11);HorizontalDivider(color=line);Gap(10)
    Row(Modifier.fillMaxWidth(),Arrangement.spacedBy(6.dp)){
     if(!history){Reaction(m,o,"like");Reaction(m,o,"dislike")}
     Reaction(m,o,"saved");Reaction(m,o,"worn")
    }
    Gap(6)
    Row(Modifier.fillMaxWidth().height(41.dp).panel(9,Color(0xfffcf1f3)).tap{m.current=o;m.returnLook=if(history)"history" else "looks";m.page="outfit"},Arrangement.Center,Alignment.CenterVertically){
     Column(horizontalAlignment=Alignment.CenterHorizontally){T("查看详情",10,Rose,h=11);Gap(3);T("Details",8,Rose.copy(.7f),h=9)};Glyph("chevron",14)
    }
   }
  }){children,c->
   val text=children[1].measure(c.copy(minHeight=0))
   val h=if(history)264.dp.roundToPx()else maxOf(355.dp.roundToPx(),(height-26.dp).roundToPx()-text.height)
   val image=children[0].measure(c.copy(minHeight=h,maxHeight=h))
   layout(c.maxWidth,h+text.height){image.place(0,0);text.place(0,h)}
  }
 }
 Gap(20)
}
@Composable internal fun Looks(m:Model){
 Page{
  Title("为你搭好了","YOUR DAILY EDIT","repeat"){m.generate()}
  Row(Modifier.fillMaxWidth().height(48.dp).panel(12,Blush).padding(horizontal=15.dp),verticalAlignment=Alignment.CenterVertically){
   Glyph("sun");T(" "+zh(m.weather)+"  ·  "+zh(m.scene),10,Rose);Spacer(Modifier.weight(1f));T(m.looks.size.toString()+" 套灵感，来自你的衣橱",10,Rose,spacing=.7f)
  }
  Gap(20)
  if(m.looks.isEmpty())Empty("hanger","衣橱需要上衣、下装和鞋，或连衣裙和鞋。","去添加衣物"){m.page="add"}
  m.looks.forEach{LookCard(m,it)}
  Foot("喜欢哪一套，就让它陪你出门吧 ♡")
 }
}
@Composable internal fun History(m:Model){
 val now=System.currentTimeMillis()
 val start=when(m.period){
  "Today"->java.time.LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
  "This Week"->now-7*86400000L
  "This Month"->now-30*86400000L
  else->0L
 }
 val records=m.history.filter{it.date>=start&&when(m.historyType){"Saved"->it.saved;"Worn"->it.worn;else->true}}
 Page{
  Title("穿搭日记","LITTLE LOOKS, LOVELY DAYS")
  T("把喜欢的搭配，留给下一个好天气。",12,muted,h=22);Gap(19)
  Row(Modifier.fillMaxWidth(),Arrangement.spacedBy(7.dp)){
   listOf("All","Saved","Worn").forEachIndexed{i,v->Pill(listOf("全部记录","已收藏","已穿过")[i],m.historyType==v,Modifier.weight(1f)){m.historyType=v}}
  }
  Gap(15)
  Row(Modifier.fillMaxWidth(),Arrangement.spacedBy(7.dp)){
   listOf("Today","This Week","This Month","All").forEach{v->Pill(zh(v),m.period==v,Modifier.weight(1f),v){m.period=v}}
  }
  if(records.isEmpty()){
   Gap(60);Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){
    Glyph("bookmark",38);Gap(16);T("这里等着收藏你的好搭配。",12,muted,h=23)
    Row(verticalAlignment=Alignment.CenterVertically){T("保存一套穿搭，让灵感留下来。",12,muted);T("发现今日穿搭 →",11,Rose,Modifier.tap{m.page="match"}.padding(vertical=6.dp))}
   }
  }
  records.forEach{o->
   Gap(20);Row(Modifier.fillMaxWidth(),Arrangement.SpaceBetween){
    T(java.text.SimpleDateFormat("M月d日",java.util.Locale.CHINA).format(java.util.Date(o.date)),10,Color(0xffa6908c))
    T((if(o.saved)"♡ 已收藏 " else "")+(if(o.worn)"✓ 已穿过" else ""),10,Color(0xffa6908c))
   };Gap(11);LookCard(m,o,true)
  }
 }
}



@Composable internal fun OutfitDetail(m:Model){
 val o=m.current
 if(o==null){Looks(m);return}
 fun replace(i:Int){m.slot=i;m.page="replace"}
 Page{
  Title("穿搭详情","YOUR LOOK, YOUR WAY")
  Collage(o,maxOf(355.dp,viewport.current*.85f),true)
  DetailTitle(o.name,listOf(o.style,o.scene,o.weather).joinToString(" · "){zh(it)}){
   val active=m.feedback[o.id]=="like"
   Box(Modifier.size(44.dp).tap{m.react(o,"like")}.semantics{contentDescription=if(active)"取消喜欢" else "喜欢这套穿搭"},Alignment.Center){
    LineIcon("heart",if(active)Color(0xffdd5b75)else Color(0xff777777),Modifier.size(25.dp),active)
   }
  }
  Gap(2);Tip("✧ 为什么推荐这套搭配",o.reason)
  Section("这套穿搭的单品","替换单品 · Replace"){replace(0)}
  o.items.forEachIndexed{i,g->
   Row(Modifier.fillMaxWidth().panel(14).tap{replace(i)}.padding(11.dp),verticalAlignment=Alignment.CenterVertically){
    Photo(g.img,Modifier.size(61.dp,67.dp).panel(10,collageBg),multiply=collageBg)
    Gap(12)
    Column(Modifier.weight(1f)){
     T(g.name,12,weight=medium);Gap(7)
     val en=when(g.category){"Dresses"->"DRESS";"Tops"->"TOP";"Bottoms"->"BOTTOM";"Accessories"->"ACCESSORY";else->g.category.uppercase()}
     T(zh(g.category)+" / "+en+" · "+g.color,10,muted)
    }
    Glyph("repeat",17)
   };Gap(9)
  }
  Gap(11)
  Row(Modifier.fillMaxWidth(),Arrangement.spacedBy(10.dp)){Reaction(m,o,"saved",true);Reaction(m,o,"worn",true)}
  Gap(22);T("查看穿搭历史 →",11,Rose,Modifier.align(Alignment.CenterHorizontally).tap{m.page="history"})
 }
}
@Composable internal fun ReplacePage(m:Model){
 val o=m.current
 if(o==null||o.items.isEmpty()){Looks(m);return}
 val index=m.slot.coerceIn(o.items.indices)
 val old=o.items[index]
 val uppers=listOf("Tops","Outerwear")
 val eligible=m.clothes.filter{x->o.items.withIndex().none{it.index!=index&&it.value.id==x.id}&&
  (x.category==old.category||old.category in uppers&&o.items.none{it.category=="Dresses"}&&x.category in uppers)}
 Page{
  Title("替换单品","A LITTLE CHANGE, A NEW FEELING")
  Collage(o,220.dp,false);Gap(20)
  Chips{o.items.forEachIndexed{i,g->Pill(zh(g.category)+" · "+g.name,index==i,Modifier.widthIn(min=(67+g.name.length*11).dp)){m.slot=i}}}
  Section("从我的衣橱选择",eligible.size.toString()+" 件可选")
  eligible.chunked(2).forEach{row->
   Row(Modifier.fillMaxWidth(),Arrangement.spacedBy(12.dp)){
    row.forEach{x->Box(Modifier.weight(1f)){
     Tile(x,x.id==old.id){
      if(x.id==old.id)m.toast="已经是这件单品" else{
       val items=o.items.toMutableList().apply{set(index,x)}
       val next=o.copy(id="custom-"+System.currentTimeMillis(),items=items,name="我的专属换搭",reason="本套搭配使用了"+items.joinToString("、"){it.name}+"。",label="YOUR EDIT",saved=false,worn=false)
       m.current=next
       if(m.returnLook=="looks")m.looks=m.looks.map{if(it.id==o.id)next else it}
       m.toast="已换上 "+x.name
      }
     }
    }}
    if(row.size==1)Spacer(Modifier.weight(1f))
   };Gap(18)
  }
  if(eligible.none{it.id!=old.id}){
   Column(Modifier.fillMaxWidth().panel(13,Blush).padding(16.dp)){
    T("衣橱里暂无其他可替换的单品，添加同类衣物后即可换搭。",10,Color(0xff9d7680))
    T("＋ 添加衣物",11,Rose,Modifier.tap{m.page="add"})
   };Gap(18)
  }
  Gap(7);Action("完成替换","check"){m.page="outfit"}
  Foot("点击单品立即预览 · 仅使用你自己的衣物")
 }
}

