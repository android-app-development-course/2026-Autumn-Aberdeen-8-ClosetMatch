package com.closetmatch.app

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.semantics.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.*
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import org.json.*



@Composable private fun Menu(icon:String,title:String,sub:String,toggle:Boolean?=null,click:()->Unit){
 Row(Modifier.fillMaxWidth().height(69.dp).tap(click).padding(horizontal=16.dp),verticalAlignment=Alignment.CenterVertically){
  Glyph(icon,20);Gap(12)
  Column(Modifier.weight(1f)){T(title);Gap(4);T(sub,9,muted)}
  if(toggle==null)Glyph("chevron",15,Color(0xffb6a7a1))else{
   Box(Modifier.size(35.dp,21.dp).panel(20,if(toggle)ButtonPink else Color(0xffdddddd)).padding(3.dp),if(toggle)Alignment.CenterEnd else Alignment.CenterStart){
    Box(Modifier.size(15.dp).panel(8))
   }
  }
 }
}
@Composable private fun Separator()=HorizontalDivider(thickness=.5.dp,color=Color(0xfff7efed))
@Composable internal fun Profile(m:Model){
 val scroll=rememberScrollState(m.profileScroll)
 fun open(route:String){m.profileScroll=scroll.value;m.shortcut=route;m.page=route}
 Page(scroll){
  Title("个人中心","ALL ABOUT YOU")
  Column(Modifier.fillMaxWidth().clip(shape(22)).background(Brush.linearGradient(listOf(Color(0xfff8e5e8),Color.White)))
   .padding(horizontal=18.dp,vertical=26.dp),horizontalAlignment=Alignment.CenterHorizontally){
   Box(Modifier.tap{open("preferences")}.semantics{contentDescription="我的偏好"}){Avatar(77,4)};Gap(17);T(m.user,20,weight=bold,spacing=.6f);Gap(5);T(m.email,11,Color(0xffa18d87),spacing=.3f);Gap(19);Stats(m,true)
  }
  Gap(20)
  Column(Modifier.panel(19)){
   Menu("wardrobe","我的衣橱","My Wardrobe"){open("wardrobe")};Separator()
   Menu("history","穿搭历史","Outfit History"){open("history")}
  }
  Gap(18)
  Column(Modifier.panel(19)){
   Menu("edit","编辑资料","Edit Profile"){open("edit-profile")};Separator()
   Menu("settings","设置","Settings"){open("settings")};Separator()
   Menu("help","帮助与反馈","Help & Feedback"){open("help")}
  }
  Gap(18);Action("退出登录 · Log Out","logout",1){m.modal="logout"}
  Note("Your clothes, more than one way to match.");Foot("ClosetMatch · 衣橱搭搭 v1.0")
 }
}
@Composable internal fun Settings(m:Model){
 Page{
  Title("设置","THE LITTLE THINGS")
  Column(Modifier.panel(19)){
   Menu("sparkles","轻柔动画","页面切换与识别动画",m.motion){m.motion=!m.motion;m.disk.edit().putBoolean("motion",m.motion).apply()}
   Separator();Menu("hanger","关于衣橱搭搭","Version 1.0 · 课程交互原型"){m.modal="about"}
   Separator();Menu("lock","数据与隐私","保存在当前设备"){m.modal="privacy"}
  }
  Section("体验服务");Action("填写服务地址与体验码","settings",1){m.modal="service"}
  Section("演示工具");Action("查看全部页面","grid",1){m.page="directory"}
  Gap(12);Action("重置演示数据","repeat",2){m.modal="reset"}
  Foot("仅重置此原型的数据，不影响其他应用。")
 }
}
internal val routes=listOf("splash","login","signup","home","wardrobe","add","recognition","edit","detail","match","generating","looks","outfit","replace","history","profile")
private val routeNames=listOf("开启你的衣橱新日常","Hello again,好久不见。","很高兴，认识你。","今日份的温柔灵感","喜欢的衣服，好好收藏。","从一张照片，开始了解你。","小小细节，都被看见。","刚好是你的风格。","你的衣服，有迹可循。","今天想要，哪一种自己？","一点灵感，正在发生。","同一个你，更多种可能。","每个细节，都恰到好处。","换一件，换个心情。","穿过的日子，也值得收藏。","风格这件事，慢慢认识自己。")
private val routeEn=listOf("Splash Screen","Login","Sign Up","Home","Wardrobe","Add Clothes","AI Recognition","Recognition Result","Clothes Detail","Smart Match","Outfit Generating","Outfit Results","Outfit Detail","替换单品 · Replace","Outfit History","Profile")
internal fun Model.openPage(route:String){
 shortcut=""
 when(route){
  "detail"->{selected=clothes.firstOrNull();if(selected==null){page="wardrobe";return}}
  "recognition"->if(draft==null){page="add";toast="请先选择衣物照片";return}
  "edit"->{editing=false;if(draft==null)draft=sample}
  "looks","outfit","replace"->{
   if(looks.isEmpty())looks=preview()
   current=looks.firstOrNull();returnLook="looks";slot=0
  }
 }
 page=route
}
@Composable internal fun More(m:Model){
 Page{
  when(m.page){
   "edit-profile"->{
    var n by remember{mutableStateOf(m.user)}
    var e by remember{mutableStateOf(m.email)}
    Title("编辑个人资料","EDIT PROFILE")
    Box(Modifier.align(Alignment.CenterHorizontally)){Avatar(80)};Gap(30)
    Field("用户名",n){n=it};Field("邮箱地址",e){e=it}
    Action("保存资料"){
     when{n.isBlank()->m.toast="请输入用户名";!validEmail(e)->m.toast="请输入有效邮箱地址"
      else->{m.profile(n,e);m.page="profile";m.toast="个人资料已更新"}}
    }
   }
   "preferences"->{
    var choice by remember{mutableStateOf(m.preferred)}
    Title("我的偏好","MY PREFERENCES")
    Intro("heart","你的风格，你来决定","Your style, your rules.","选择喜欢的风格，让日常搭配更懂你。")
    Section("喜欢的穿搭风格","可多选")
    Chips{styles.forEach{v->Pill(zh(v),v in choice,en=v){choice=if(v in choice)choice-v else choice+v}}}
    Gap(30);Action("保存偏好","check"){
     if(choice.isEmpty())m.toast="请选择至少一种风格" else{
      m.preferred=choice;m.style=choice.first();m.disk.edit().putString("styles",choice.joinToString(",")).apply()
      m.page="profile";m.toast="穿搭偏好已保存"
     }
    }
   }
   "help"->{
    var draft by remember{mutableStateOf(m.disk.getString("feedback","").orEmpty())}
    Title("帮助与反馈","HERE TO HELP")
    Tip("如何添加衣物？","点击「添加衣物」，拍照或选图，也可以使用粉色外套示例。");Gap(20)
    Tip("识别与穿搭是真正的 AI 吗？","识别使用上传的照片，穿搭只使用衣橱里的单品；请先在设置中连接体验服务。");Gap(20)
    Tip("我的记录保存在哪里？","保存于当前设备。清除应用数据会删除记录，不跨设备同步。");Gap(20)
    T("想告诉我们的话",11,Color(0xff766563));Gap(9)
    BasicTextField(draft,{draft=it},Modifier.fillMaxWidth().height(100.dp).panel(12).border(1.dp,Color(0xffeadddb),shape(12)).padding(13.dp),
     textStyle=TextStyle(color=Ink,fontSize=12.sp),decorationBox={field->Box{if(draft.isBlank())T("写下你的体验建议…",12,muted);field()}})
    Gap(20);Action("保存反馈草稿"){
     if(draft.isBlank())m.toast="请写下你的建议" else{
      m.disk.edit().putString("feedback",draft).apply();draft="";m.toast="反馈草稿已保存在本地"
     }
    }
    Foot("反馈仅在本地保存，不会发送到服务器。")
   }
   else->{
    Title("页面总览","THE COMPLETE EXPERIENCE")
    T("16 个核心页面，点击即可演示。\n建议先按完整流程操作，再使用目录回顾。",12,muted,h=22);Gap(19)
    routes.indices.chunked(2).forEach{row->
     Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),Arrangement.spacedBy(8.dp)){
      row.forEach{i->Column(Modifier.weight(1f).heightIn(min=if(i>=14)70.dp else 55.dp).fillMaxHeight().panel(10).tap{m.openPage(routes[i])}.padding(horizontal=12.dp,vertical=11.dp),Arrangement.Center){
       T((i+1).toString().padStart(2,'0')+"  ·  "+routeNames[i],10,Rose,spacing=.32f);Gap(4);T(routeEn[i],9,muted)
      }}
     };Gap(8)
    }
   }
  }
 }
}
@Composable internal fun Modal(m:Model){
 val id=m.modal.substringBefore(':')
 val sheet=id=="city"||id=="filter"
 fun close(){m.modal=""}
 Box(Modifier.fillMaxSize().background(Color(0x4d4e3439)).clickable(remember{MutableInteractionSource()},null){close()},if(sheet)Alignment.BottomCenter else Alignment.Center){
  Column(Modifier.padding(if(sheet)0.dp else 25.dp).fillMaxWidth().clip(if(sheet)RoundedCornerShape(topStart=26.dp,topEnd=26.dp)else shape(24))
   .background(Bg).clickable(remember{MutableInteractionSource()},null){}.verticalScroll(rememberScrollState())
   .padding(horizontal=25.dp).padding(top=27.dp,bottom=35.dp)){
   if(id=="delete"||id=="forgot"){
    Box(Modifier.size(48.dp).panel(24,Blush),Alignment.Center){Glyph(if(id=="delete")"trash" else "mail")};Gap(20)
   }
   val (title,text)=when(id){
    "filter"->"找到想穿的那一件" to ""
    "city"->"选择天气城市" to ""
    "service"->"连接体验服务" to "输入隧道 HTTPS 地址，或与电脑连接同一 Wi-Fi 时使用电脑的局域网地址。"
    "delete"->"和这件衣服说再见？" to ("将从衣橱移除「"+m.selected?.name+"」。历史穿搭仍保留当时的快照。")
    "logout"->"下次再来，一起搭搭。" to "退出后，你的衣橱与穿搭记录仍保留在此设备。"
    "reset"->"重新开始这段体验？" to "将清除新增衣物、穿搭记录和个人资料，恢复 17 件初始单品。此操作无法撤销。"
    "about"->"衣橱搭搭 ClosetMatch" to "你的衣服，不止一种搭法。\nAndroid 高保真交互原型 · v1.0\n为大学课程 UI 设计展示制作。"
    "forgot"->"重置流程演示完成" to ("模拟邮箱："+m.modal.substringAfter(':')+"\n原型不发送邮件，你可以返回登录页使用演示入口。")
    else->"数据留在你身边" to "衣物、照片和历史保存在当前设备，不保存登录密码。识别时会将所选照片压缩后发到你配置的体验服务。穿搭请求会发送衣物标签。局域网 HTTP 使用明文传输。清除应用数据会移除记录。"
   }
   T(title,19,weight=bold);Gap(12)
   if(text!=""){T(text,12,Color(0xff9f8a86),h=23);Gap(12)}
   when(id){
    "city"->Chips{listOf("北京","上海","广州","深圳","成都","杭州").forEach{v->
     Pill(v,false){m.city=v;m.live=null;m.disk.edit().putString("city",v).apply();close()}
    }}
    "filter"->{
     var c by remember{mutableStateOf(m.filterColor)};var s by remember{mutableStateOf(m.filterSeason)}
     Select("颜色",c,listOf("All")+colors){c=it}
     Select("适合季节",s,listOf("All","Spring","Summer","Autumn","Winter")){s=it}
     Gap(6);Twin({Action("重置",kind=1){m.filterColor="All";m.filterSeason="All";close()}},{Action("应用筛选"){m.filterColor=c;m.filterSeason=s;close()}})
    }
    "service"->{
     var url by remember{mutableStateOf(m.service)};var code by remember{mutableStateOf(m.code)}
     Field("服务地址",url){url=it};Field("体验码",code){code=it}
     Gap(6);Twin({Action("取消",kind=1){close()}},{Action("保存"){
      val base=url.trim().trimEnd('/')
      when{
       !validService(base)->m.toast="请输入有效的 HTTPS 隧道地址，或局域网地址（如 http://192.168.43.146:3000）"
       code.isBlank()->m.toast="请输入体验码"
       else->{m.service=base;m.code=code.trim();m.live=null;m.disk.edit().putString("service",base).putString("code",m.code).apply();close();m.toast="体验服务已保存"}
      }
     }})
    }
    "delete","reset","logout"->{
     Gap(11)
     Twin({Action(if(id=="delete")"再想想" else "取消",kind=1){close()}},{
      Action(when(id){"delete"->"确认删除";"reset"->"确认重置";else->"退出登录"},kind=if(id=="logout")0 else 2){
       close()
       when(id){
        "delete"->{m.changeClothes(m.clothes.filterNot{it.id==m.selected?.id});m.selected=null;m.page="wardrobe";m.toast="已从衣橱移除"}
        "reset"->m.reset()
        else->{m.page="login";m.shortcut="";m.profileScroll=0}
       }
      }
     })
    }
    "forgot"->Action("返回登录"){close();m.page="login"}
    else->Action("知道啦"){close()}
   }
  }
 }
}

