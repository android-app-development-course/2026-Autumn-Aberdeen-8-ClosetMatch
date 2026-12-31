package com.closetmatch.app

import android.net.Uri
import android.graphics.BitmapFactory
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.semantics.*
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.*
import org.json.*



internal val muted=Color(0xff999999)
internal val line=Color(0xfff2e9e8)
internal val serif=FontFamily.Serif
internal val medium=FontWeight.Medium
internal val bold=FontWeight.Bold
internal val gutter:Dp @Composable get()=if(LocalConfiguration.current.screenWidthDp<=380)18.dp else 23.dp
internal val viewport=compositionLocalOf{794.dp}
internal val screen=compositionLocalOf{915.dp}
internal fun shape(n:Int)=RoundedCornerShape(n.dp)
internal fun Modifier.panel(radius:Int=20,color:Color=Color.White)=
 (if(radius==20&&color==Color.White)shadow(12.dp,shape(radius),ambientColor=Rose.copy(.09f),spotColor=Rose.copy(.1f))
 else clip(shape(radius))).background(color)
internal fun Modifier.tap(action:()->Unit)=clickable(onClick=action)
@Composable internal fun Gap(n:Int)=Spacer(Modifier.size(n.dp))
@Composable internal fun T(s:String,n:Int=12,color:Color=Ink,mod:Modifier=Modifier,weight:FontWeight=FontWeight.Normal,
 h:Int=(n*1.45f+.5f).toInt(),family:FontFamily=FontFamily.SansSerif,italic:Boolean=false,center:Boolean=false,spacing:Float=0f){
 Text(s,mod,color,fontSize=n.sp,fontWeight=weight,fontFamily=family,lineHeight=h.sp,letterSpacing=spacing.sp,
 fontStyle=if(italic)FontStyle.Italic else FontStyle.Normal,textAlign=if(center)TextAlign.Center else TextAlign.Start)
}
@Composable internal fun Page(scroll:ScrollState=rememberScrollState(),body:@Composable ColumnScope.()->Unit){
 Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal=gutter).padding(bottom=28.dp),content=body)
}
@Composable internal fun Glyph(icon:String,n:Int=22,color:Color=Rose){LineIcon(icon,color,Modifier.size(n.dp))}
@Composable internal fun Title(name:String,en:String,icon:String="",gap:Int=24,onClick:()->Unit={}){
 val dispatcher=androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
 Box(Modifier.fillMaxWidth().padding(top=20.dp,bottom=gap.dp).height(43.dp),Alignment.Center){
  Box(Modifier.align(Alignment.CenterStart).offset(x=(-7).dp).size(38.dp).tap{dispatcher?.onBackPressed()}.semantics{contentDescription="返回"},Alignment.Center){Glyph("back",22,Ink)}
  Column(Modifier.offset(x=(-3.5).dp),horizontalAlignment=Alignment.CenterHorizontally){
   T(name,19,weight=FontWeight.SemiBold,h=27);Gap(3);T(en,9,muted,spacing=.32f)
  }
  if(icon!="")Box(Modifier.align(Alignment.CenterEnd).size(38.dp).clip(CircleShape).background(Blush).tap(onClick).semantics{contentDescription=if(icon=="plus")"添加衣物" else "重新搭配"},Alignment.Center){Glyph(icon)}
 }
}
@Composable internal fun Section(title:String,right:String="",en:String="",action:(()->Unit)?=null){
 Row(Modifier.fillMaxWidth().padding(top=25.dp,bottom=14.dp).height(if(right=="")22.dp else 26.dp),verticalAlignment=Alignment.CenterVertically){
  T(title,15,weight=FontWeight.SemiBold)
  if(en!=""){Gap(9);T(en,12,muted,family=serif,italic=true)}
  Spacer(Modifier.weight(1f))
  Row((if(action!=null)Modifier.tap(action)else Modifier).fillMaxHeight(),verticalAlignment=Alignment.CenterVertically){
   T(right,11,Rose);if(action!=null)Glyph("chevron",12)
  }
 }
}
@Composable internal fun Action(label:String,icon:String="",kind:Int=0,after:Boolean=false,click:()->Unit){
 val color=listOf(Color(0xff603b46),Rose,Color(0xffa85f70))[kind]
 Row(Modifier.fillMaxWidth().height(listOf(49,54,52)[kind].dp).panel(14,listOf(ButtonPink,Color.White,Color(0xfffae8e9))[kind])
  .then(if(kind==1)Modifier.border(1.dp,Color(0xffeadcde),shape(14))else Modifier).tap(click),
  Arrangement.spacedBy(9.dp,Alignment.CenterHorizontally),Alignment.CenterVertically){
  if(icon!=""&&!after)Glyph(icon,if(kind==0)18 else 22,color)
  T(label,13,color,weight=FontWeight.SemiBold)
  if(icon!=""&&after)Glyph(icon,18,color)
 }
}
@Composable internal fun Twin(first:@Composable ()->Unit,second:@Composable ()->Unit){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){Box(Modifier.weight(1f)){first()};Box(Modifier.weight(1f)){second()}}
}
@Composable internal fun Pill(label:String,chosen:Boolean,mod:Modifier=Modifier,en:String="",click:()->Unit){
 val fg=if(chosen)Color(0xff9d6272)else Ink
 val small=LocalConfiguration.current.screenWidthDp<=380
 Column(mod.height(if(en=="")35.dp else 46.dp).panel(22,if(chosen)Blush else Color.White)
  .border(1.dp,if(chosen)Color(0xffe8bac4)else line,shape(22)).tap(click)
  .padding(horizontal=if(small)13.dp else 15.dp),Arrangement.Center,Alignment.CenterHorizontally){
  T(label.replace(" · ","  ·  "),11,fg,h=14);if(en!=""){Gap(3);T(en,8,fg.copy(.72f),h=10)}
 }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun Chips(body:@Composable ()->Unit){
 FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){body()}
}
@Composable internal fun Tag(label:String,pink:Boolean=false,sun:Boolean=false){
 val c=if(pink)Rose else Color(0xff9a817b)
 Row(Modifier.panel(7,if(pink)Blush else Color(0xfff7f2ef)).padding(horizontal=9.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically){
  if(sun){Glyph("sun",11,c);Gap(4)};T(label,10,c,h=14)
 }
}
@Composable internal fun Tip(title:String,body:String){
 val c=Color(0xff9d7680)
 Column(Modifier.fillMaxWidth().panel(13,Blush).padding(horizontal=16.dp,vertical=14.dp)){
  T(title,11,c,weight=bold,h=20);Gap(3);T(body,10,c,h=18)
 }
}
@Composable internal fun Foot(note:String)=T(note,9,Color(0xffb09c96),Modifier.fillMaxWidth().padding(vertical=15.dp),h=16,center=true)
@Composable internal fun Note(note:String)=T(note,11,Color(0xffb79f9b),Modifier.fillMaxWidth().padding(top=25.dp),family=serif,italic=true,center=true,h=13)
@Composable internal fun Intro(icon:String,title:String,en:String,body:String){
 Row(Modifier.fillMaxWidth().clip(shape(19)).background(Brush.linearGradient(listOf(Color(0xfff8e5e9),Color(0xfffff7f5)))).padding(18.dp),verticalAlignment=Alignment.CenterVertically){
  Glyph(icon,33);Gap(13)
  Column{T(title,if(gutter==18.dp)16 else 18,weight=medium);Gap(6);T(en,11,Color(0xffad8a92),family=serif,italic=true,h=13);Gap(7);T(body,10,Color(0xffa38386),h=18)}
 }
}
@Composable internal fun Photo(path:String,mod:Modifier=Modifier,scale:ContentScale=ContentScale.Fit,alignment:Alignment=Alignment.Center,multiply:Color?=null){
 val ctx=LocalContext.current
 val bmp=remember(path){runCatching{
  if(path.startsWith("assets/"))ctx.assets.open(path.removePrefix("assets/")).use{BitmapFactory.decodeStream(it)}
  else readBitmap(ctx,Uri.parse(path))
 }.getOrNull()?.asImageBitmap()}
 if(bmp!=null)Image(bmp,null,mod,alignment=alignment,contentScale=scale,colorFilter=multiply?.let{ColorFilter.tint(it,BlendMode.Modulate)})
 else Box(mod.background(Blush),Alignment.Center){Glyph("hanger")}
}
@Composable internal fun Avatar(size:Int=44,border:Int=3){
 Photo("assets/hero.jpg",Modifier.size(size.dp).clip(CircleShape).background(Color.White).padding(border.dp).clip(CircleShape),ContentScale.Crop)
}
@Composable internal fun Select(label:String,v:String,options:List<String>,change:(String)->Unit){
 var opened by remember{mutableStateOf(false)}
 T(label,11,Color(0xff766563));Gap(9)
 Row(Modifier.fillMaxWidth().height(47.6.dp).panel(12).border(1.dp,if(opened)Rose else Color(0xffeadddb),shape(12)).tap{opened=true}.padding(start=13.dp,end=5.dp),verticalAlignment=Alignment.CenterVertically){
  T(zh(v),13,mod=Modifier.weight(1f));LineIcon("chevron",Ink,Modifier.size(13.dp).graphicsLayer{rotationZ=90f})
 }
 Gap(17)
 if(opened)androidx.compose.ui.window.Dialog(onDismissRequest={opened=false}){
  Column(Modifier.fillMaxWidth().panel(3).verticalScroll(rememberScrollState())){
   options.forEach{value->
    Row(Modifier.fillMaxWidth().height(64.dp).tap{change(value);opened=false}.padding(horizontal=14.dp),verticalAlignment=Alignment.CenterVertically){
     T(zh(value),20,mod=Modifier.weight(1f));RadioButton(value==v,null)
    };HorizontalDivider(color=Color(0xffdddddd))
   }
  }
 }
}

@Composable internal fun Field(label:String,v:String,gap:Dp=17.dp,change:(String)->Unit){
 val secure=label.contains("密码")
 var visible by remember(label){mutableStateOf(false)}
 Column(Modifier.fillMaxWidth().padding(bottom=gap)){
  T(label,11,Color(0xFF766563),Modifier.padding(bottom=9.dp),h=16)
  val interactions=remember(label){MutableInteractionSource()}
  val focused by interactions.collectIsFocusedAsState()
  val fieldShape=RoundedCornerShape(12.dp)
  Box(Modifier.fillMaxWidth().height(44.6.dp).clip(fieldShape).background(Color.White).border(1.dp,if(focused)Rose else Color(0xFFEADCDD),fieldShape).padding(start=14.dp,end=if(secure)4.dp else 13.dp),contentAlignment=Alignment.CenterStart){
   val hint=when(label){"邮箱地址"->"hello@example.com";"用户名"->"你的昵称";"服务地址"->"http://192.168.43.146:3000";"体验码"->"输入组织者提供的体验码";"密码","确认密码"->"至少 6 位字符";else->""}
   if(v.isEmpty()&&hint.isNotEmpty())Text(hint,fontSize=12.sp,color=Color(0xFF888888))
   BasicTextField(value=v,onValueChange=change,modifier=Modifier.fillMaxWidth().padding(end=if(secure)34.dp else 0.dp),singleLine=true,interactionSource=interactions,textStyle=androidx.compose.ui.text.TextStyle(fontSize=12.sp,color=Ink),cursorBrush=androidx.compose.ui.graphics.SolidColor(Rose),visualTransformation=if(secure&&!visible)androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,keyboardOptions=KeyboardOptions(keyboardType=if(label.contains("邮箱"))KeyboardType.Email else if(secure)KeyboardType.Password else KeyboardType.Text))
   if(secure)IconButton(onClick={visible=!visible},modifier=Modifier.align(Alignment.CenterEnd).size(34.dp)){LineIcon("eye",tint=Color(0xFFAA9292),modifier=Modifier.size(18.dp))}
  }
 }
}
