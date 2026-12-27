package com.closetmatch.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.*
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser
import kotlinx.coroutines.*
import org.json.*



private val ease=CubicBezierEasing(.25f,.1f,.25f,1f)
private val fall=CubicBezierEasing(.45f,.03f,.72f,.65f)
private fun Float.phase(start:Int,duration:Int,easing:Easing=ease)=easing.transform(((this-start)/duration).coerceIn(0f,1f))
@Composable internal fun Splash(m:Model){
 val timer=remember{Animatable(if(m.motion)0f else 8050f)}
 LaunchedEffect(Unit){
  if(m.motion)timer.animateTo(8050f,tween(8050,easing=LinearEasing))else delay(1800)
  m.page="login"
 }
 val t=timer.value
 val paths=remember{logoStrokes.map{PathParser().parsePathString(it.d).toPath()}}
 BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()){
  val w=maxWidth;val h=maxHeight;val small=screen.current<=700.dp
  val intro=t.phase(0,594)-t.phase(1890,810)
  Row(Modifier.offset(w*.09f,h*.13f+(8*(1-intro)).dp).fillMaxWidth(.64f).alpha(intro),verticalAlignment=Alignment.CenterVertically){
   T("01",54,Color(0xffcb8d9d),h=63,family=serif,italic=true,spacing=-4f);Gap(16)
   Box(Modifier.weight(1f).height(1.dp).background(Color(0xffce8e9e)))
  }
  for(i in 0..1){
   val opacity=t.phase(1250+800*i,650)-t.phase(2850+100*i,430)
   val n=(w.value*(if(i==0).52f else .5f)).toInt().coerceIn(140,if(i==0)225 else 210)
   T(if(i==0)"C" else "M",n,Color(0xffd18c9f),Modifier.align(if(i==0)Alignment.TopEnd else Alignment.TopStart)
    .offset(-w*(if(i==0).03f else .02f),h*(if(i==0).15f else .70f)+(16*(1-opacity)).dp).alpha(opacity),h=(n*.8f).toInt(),family=serif,italic=true)
  }
  listOf("blouse","blazer","bag").forEachIndexed{i,name->
   val start=2800+110*i
   val drop=t.phase(start,756,fall)
   val settle=t.phase(start+756,144,fall)
   val width=w*androidx.compose.ui.util.lerp(listOf(.57f,.64f,.47f)[i],.32f,drop)
   val x=w*androidx.compose.ui.util.lerp(listOf(-.03f,.19f,.54f)[i],.02f+i*.32f,drop)
   val y=h*listOf(.12f,.35f,.66f)[i]*(1-drop)+(h-w*.30f+6.dp)*drop-6.dp*settle
   val angle=androidx.compose.ui.util.lerp(listOf(-11f,-5f,-12f)[i],listOf(-7f,-4f,7f)[i],drop)
   val incoming=CubicBezierEasing(.2f,.7f,.2f,1f)
   val opacity=if(i==1)t.phase(0,525,incoming)else t.phase(if(i==0)800 else 1600,700,incoming)
   val r=1f-if(i==1)t.phase(900,600,incoming)else opacity
   Box(Modifier.offset(x,y).width(width).aspectRatio(.8f).graphicsLayer{rotationZ=angle;alpha=opacity}){
    Box(Modifier.fillMaxSize().graphicsLayer{
     rotationZ=r*if(i==1)14f else 5f
     scaleX=1f+r*if(i==1).2f else -.04f;scaleY=scaleX
     translationX=if(i==1)-.09f*size.width*r else 0f
     translationY=if(i==1).16f*size.height*r else 26.dp.toPx()*r
    }.shadow(12.dp,spotColor=Color(0x408c6265)).background(Color.White).padding(6.dp)){
     Photo("assets/splash-"+name+".png",Modifier.fillMaxSize(),ContentScale.Crop)
    }
   }
  }
  val copy=t.phase(6700,650,CubicBezierEasing(.22f,.7f,.2f,1f))
  Column(Modifier.align(Alignment.TopCenter).padding(top=h*if(small).27f else .29f).fillMaxWidth(.94f),horizontalAlignment=Alignment.CenterHorizontally){
   Canvas(Modifier.fillMaxWidth().aspectRatio(900f/220f)){
    val z=size.width/900f
    withTransform({translate(40*z,8*z);scale(z,z,Offset.Zero)}){
     val measure=androidx.compose.ui.graphics.PathMeasure()
     logoStrokes.forEachIndexed{i,stroke->
      val fraction=t.phase(4000+stroke.delay,stroke.duration,LinearEasing)
      if(fraction>0f){
       val path=if(fraction>=1f)paths[i]else Path().also{measure.setPath(paths[i],false);measure.getSegment(0f,fraction*measure.length,it)}
       drawPath(path,Rose,style=Stroke(stroke.width,cap=StrokeCap.Round,join=StrokeJoin.Round))
      }
     }
    }
   }
   Column(Modifier.alpha(copy).offset(y=(9*(1-copy)).dp),horizontalAlignment=Alignment.CenterHorizontally){
    Gap(if(small)8 else 19);T("衣橱搭搭",if(small)25 else 27,Color(0xff92717d),spacing=7f)
    Gap(if(small)23 else 32);Box(Modifier.size(51.dp,1.dp).background(Color(0xffcf91a2)));Gap(if(small)23 else 27)
    T("你的衣服，不止一种搭法。",if(small)13 else 14,Color(0xff966f7e),h=25,spacing=1.5f)
    Gap(12);T("Your clothes, more than one way to match.",10,Color(0xffa88b93),family=serif,italic=true,spacing=.15f)
   }
  }
  T("THE DAILY EDIT",9,Color(0xffbf98a2),Modifier.align(Alignment.BottomCenter).padding(bottom=w*.30f+24.dp).alpha(copy),family=serif,spacing=3f)
  Row(Modifier.align(Alignment.TopEnd).padding(end=19.dp,top=13.dp).height(40.dp).tap{m.page="login"}.padding(horizontal=5.dp),verticalAlignment=Alignment.CenterVertically){
   T("跳过",12,Color(0xff976b79));Gap(7);T("Skip",11,Color(0xff976b79))
  }
 }
}
internal fun validEmail(v:String)=android.util.Patterns.EMAIL_ADDRESS.matcher(v.trim()).matches()
@Composable internal fun Auth(m:Model){
 var name by remember{mutableStateOf("")};var email by remember{mutableStateOf("")}
 var password by remember{mutableStateOf("")};var confirm by remember{mutableStateOf("")}
 var error by remember{mutableStateOf("")}
 val login=m.page=="login"
 if(m.page=="forgot"){
  Page{
   Title("找回密码","FORGOT PASSWORD")
   UploadZone(true);Gap(25);Field("邮箱地址",email){email=it}
   Action("获取重置提示"){if(validEmail(email))m.modal="forgot:"+email else m.toast="请输入有效邮箱地址"}
   Foot("模拟流程，不会发送真实邮件。")
  };return
 }
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
  if(login)Box(Modifier.fillMaxWidth().height(maxOf(screen.current*.31f,220.dp))){
   Photo("assets/hero.jpg",Modifier.fillMaxSize(),ContentScale.Crop,BiasAlignment(0f,-.3f))
   Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent,Color.Transparent,Bg))))
   Column(Modifier.align(Alignment.BottomStart).padding(start=25.dp,bottom=13.dp)){
    T("YOUR EVERYDAY STYLE COMPANION",9,Rose,spacing=2.1f);Gap(7)
    T("ClosetMatch",34,Color(0xff70504f),family=serif,h=40,spacing=.1f);Gap(7)
    T("你的衣服，不止一种搭法。",11,Color(0xff99716f))
   }
  }
  Column(Modifier.fillMaxWidth().padding(horizontal=if(login){if(gutter==18.dp)22.dp else 27.dp}else gutter).padding(bottom=30.dp)){
   if(login){
    Gap(20);Row(verticalAlignment=Alignment.CenterVertically){T("欢迎回来",20,weight=bold);Gap(6);Glyph("heart",19,Ink)};Gap(7)
    T("登录衣橱搭搭，开启今天的穿搭灵感。",10,muted,h=18);Gap(23)
   }else{
    Title("创建账户","SIGN UP")
    Intro("hanger","拥有自己的衣橱","A wardrobe of your own.","很高兴，和你一起发现更多穿搭可能。")
    Gap(25);Field("用户名",name){name=it}
   }
   val gap=if(login)14.dp else 17.dp
   Field("邮箱地址",email,gap){email=it};Field("密码",password,gap){password=it}
   if(login){T("忘记密码？",10,Rose,Modifier.align(Alignment.End).tap{m.page="forgot"}.padding(horizontal=6.dp),h=16);Gap(8)}
   else Field("确认密码",confirm){confirm=it}
   T(error,10,Color(0xffab6175),Modifier.heightIn(min=13.dp),h=13)
   if(login)Gap(20)
   Action(if(login)"登录" else "创建我的衣橱","arrow",after=true){
    error=when{
     !validEmail(email)->"请输入有效邮箱地址"
     password.length<6->"密码至少需要 6 位字符"
     !login&&password!=confirm->"两次输入的密码不一致，请再检查一下"
     !login&&name.isBlank()->"请填写用户名"
     else->{m.profile(if(login)m.user else name,email);m.page="home";m.toast=if(login)"欢迎回来，"+m.user else "你的衣橱已准备好";""}
    }
   }
   if(login){
    Gap(20)
    Row(Modifier.align(Alignment.CenterHorizontally).height(32.dp),verticalAlignment=Alignment.CenterVertically){
     T("还没有账户？",10,Color(0xffaaaaaa));T("立即注册",11,Rose,Modifier.tap{m.page="signup"})
    }
    Box(Modifier.align(Alignment.CenterHorizontally).height(32.dp).tap{m.page="home";m.toast="欢迎来到你的衣橱，"+m.user},Alignment.Center){T("先体验一下 →",11,Rose)}
    T("课程演示 · 登录信息仅在本地模拟，不上传密码",8,Color(0xffaaaaaa),Modifier.align(Alignment.CenterHorizontally),h=20)
   }else Foot("此为课堂交互演示，不创建真实在线账户。")
  }
 }
}

