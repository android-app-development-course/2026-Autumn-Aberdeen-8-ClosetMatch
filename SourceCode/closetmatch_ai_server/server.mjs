import http from 'node:http';
import {randomBytes, timingSafeEqual} from 'node:crypto';

const PORT=Number(process.env.PORT||3000);
const API_KEY=process.env.DEEPSEEK_API_KEY||'';
const ACCESS_CODE=process.env.TEST_ACCESS_CODE||randomBytes(4).toString('hex');
const MODEL='deepseek-flash';
const cities={'北京':[39.90,116.41],'上海':[31.23,121.47],'广州':[23.13,113.26],'深圳':[22.54,114.06],'成都':[30.57,104.07],'杭州':[30.27,120.16]};
const hits=new Map(), weatherCache=new Map();
let activeAI=0;
function send(res,status,obj){res.writeHead(status,{'Content-Type':'application/json; charset=utf-8','Access-Control-Allow-Origin':'*','Access-Control-Allow-Headers':'Content-Type, X-ClosetMatch-Code, Bypass-Tunnel-Reminder','Access-Control-Allow-Methods':'GET,POST,OPTIONS','Cache-Control':'no-store'});res.end(JSON.stringify(obj));}
function authorized(req){const actual=Buffer.from(String(req.headers['x-closetmatch-code']||'')),expected=Buffer.from(ACCESS_CODE);return actual.length===expected.length&&timingSafeEqual(actual,expected);}
function rateLimit(req){const id=String(req.headers['x-forwarded-for']||req.socket.remoteAddress||'unknown').split(',')[0].trim();const now=Date.now(),recent=(hits.get(id)||[]).filter(t=>now-t<600000);recent.push(now);hits.set(id,recent);if(recent.length>80)throw Error('请求太频繁，请稍后再试');}
async function readBody(req){let raw='';for await(const chunk of req){raw+=chunk;if(raw.length>6_000_000)throw Error('图片或请求过大');}return JSON.parse(raw||'{}');}
async function deepseek(messages,timeoutMs=60000){
  if(!API_KEY)throw Error('电脑服务未设置 DEEPSEEK_API_KEY');
  if(activeAI>=4)throw Error('当前试用人数较多，请稍后再试');
  activeAI++;
  try{
    for(let attempt=0;attempt<2;attempt++){
      const response=await fetch('https://api.deepseek.com/chat/completions',{method:'POST',signal:AbortSignal.timeout(timeoutMs),headers:{Authorization:`Bearer ${API_KEY}`,'Content-Type':'application/json'},body:JSON.stringify({model:MODEL,messages,thinking:{type:'disabled'},response_format:{type:'json_object'},max_tokens:1500,stream:false})});
      const data=await response.json();
      if(!response.ok)throw Error(data.error?.message||`DeepSeek 请求失败 ${response.status}`);
      const choice=data.choices?.[0];
      const result=choice?.message?.content?.trim();
      if(!result){
        if(attempt===0)continue;
        throw Error('DeepSeek 连续返回空内容，请稍后重试');
      }
      if(choice.finish_reason==='length')throw Error('DeepSeek 输出被截断，请重试');
      try{return JSON.parse(result)}catch{throw Error('DeepSeek 返回格式不正确，请重试')}
    }
  }finally{activeAI--}
}

const categories=['Tops','Bottoms','Dresses','Outerwear','Shoes','Accessories'];
const colors=['白色','黑色','灰色','红色','橙色','黄色','绿色','青色','蓝色','紫色','粉色','棕色','卡其','藏青'];
const styles=['Casual','Minimalist','Sporty','Formal','Sweet'];
const seasons=['Spring / Autumn','Spring / Summer','Summer','Autumn / Winter','Winter','All Seasons'];
async function recognize(input){
  let image=input.image;
  if(input.sample===true){const {readFile}=await import('node:fs/promises');image='data:image/jpeg;base64,'+(await readFile(new URL('./sample-pink-coat.jpg',import.meta.url))).toString('base64');}
  if(typeof image!=='string'||!/^data:image\/(jpeg|png|webp);base64,/.test(image)||image.length>5_500_000)throw Error('请上传不超过 4 MB 的 JPG、PNG 或 WebP 图片');
  const prompt=`识别照片里最主要的一件衣物。只输出 JSON 对象 {"name":"中文名称","category":"Tops","color":"白色","style":"Casual","season":"All Seasons"}。category 仅限 ${categories.join(', ')}；color 仅限 ${colors.join('、')}；style 仅限 ${styles.join(', ')}；season 仅限 ${seasons.join(', ')}。不要猜品牌。`;
  const x=await deepseek([{role:'system',content:'你是衣物图片识别助手，只输出 JSON。'},{role:'user',content:[{type:'text',text:prompt},{type:'image_url',image_url:{url:image,detail:'low'}}]}]);
  if(typeof x.name!=='string'||!x.name.trim())throw Error('AI 没有识别出衣物名称');
  for(const [k,choices] of Object.entries({category:categories,color:colors,style:styles,season:seasons}))if(!choices.includes(x[k]))throw Error(`AI 返回的 ${k} 无效`);
  return {name:x.name.trim().slice(0,30),category:x.category,color:x.color,style:x.style,season:x.season};
}
async function outfits(input){
  const raw=Array.isArray(input.clothes)?input.clothes:[];
  if(raw.length>150)throw Error('衣橱单品超过 150 件');
  const aliases={上衣:'Tops',上装:'Tops',下装:'Bottoms',裤子:'Bottoms',裙子:'Bottoms',连衣裙:'Dresses',外套:'Outerwear',鞋子:'Shoes',鞋履:'Shoes',配饰:'Accessories'};
  const catalog=raw.filter(x=>x&&typeof x.id==='string'&&typeof x.name==='string').map(x=>({id:x.id.slice(0,80),name:x.name.slice(0,40),category:aliases[x.category]||x.category,color:x.color,style:x.style,season:x.season,userAdded:x.userAdded===true||x.id.startsWith('clothes-')})).filter(x=>categories.includes(x.category));
  const tops=catalog.filter(x=>['Tops','Outerwear'].includes(x.category));
  const bottoms=catalog.filter(x=>x.category==='Bottoms');
  const dresses=catalog.filter(x=>x.category==='Dresses');
  const shoes=catalog.filter(x=>x.category==='Shoes');
  if(!shoes.length)throw Error('请先在衣橱添加鞋子');
  if(!(dresses.length||(tops.length&&bottoms.length)))throw Error('请添加上衣、下装和鞋子，或连衣裙和鞋子');
  const score=x=>(x.style===input.style?4:0)+(x.season==='All Seasons'?1:0)+((input.temp==='Cold'||input.temp==='Cool')&&x.category==='Outerwear'?3:0)+(x.userAdded?12:0);
  const rank=items=>items.slice().sort((a,b)=>score(b)-score(a)).slice(0,12);
  const candidates=[];
  if(tops.length&&bottoms.length){
    for(const top of rank(tops))for(const bottom of rank(bottoms))for(const shoe of rank(shoes))candidates.push([top,bottom,shoe]);
  }
  if(dresses.length){
    for(const dress of rank(dresses))for(const shoe of rank(shoes)){
      candidates.push([dress,shoe]);
      for(const jacket of rank(catalog.filter(x=>x.category==='Outerwear')))candidates.push([dress,jacket,shoe]);
    }
  }
  const colorPairs=new Set(['白色:黑色','白色:蓝色','黑色:灰色','卡其:白色','藏青:白色','粉色:白色','蓝色:白色','棕色:卡其']);
  candidates.sort((a,b)=>{
    const total=items=>items.reduce((sum,x)=>sum+score(x),0)+(colorPairs.has(items[0].color+':'+items[1].color)?2:0);
    return total(b)-total(a);
  });
  const names=['温柔而坚定','把日常穿成诗','刚刚好的轻松','属于你的松弛感'];
  const outfits=[];
  const seen=new Set();
  for(const items of candidates){
    const key=items.map(x=>x.id).join('|');
    if(seen.has(key))continue;
    seen.add(key);
    const accessory=rank(catalog.filter(x=>x.category==='Accessories'))[outfits.length];
    const selected=accessory?[...items,accessory]:items;
    outfits.push({name:names[outfits.length%names.length],reason:'根据你衣橱中的单品、所选风格和天气组合而成。',itemIds:selected.map(x=>x.id)});
    if(outfits.length===4)break;
  }
  if(!outfits.length)throw Error('你的衣橱暂时无法组成穿搭，请再添加几件衣物');
  if(API_KEY){
    try{
      const prompt=JSON.stringify({catalog,weather:input.weather,temp:input.temp,scene:input.scene,style:input.style,instruction:'请只使用catalog中的ID，生成最多4套穿搭。优先使用userAdded=true的用户新添加单品，每套尽量至少包含一件新添加单品。连衣裙搭配一双鞋，最多加一件外套，不搭上衣或下装。其他方案必须恰好包含一件上衣或外套、一件下装和一双鞋。上衣和外套共用一个位置，禁止叠穿。两种方案均可选配饰。输出JSON对象 {"outfits":[{"name":"中文标题","reason":"搭配理由","itemIds":["ID"]}]}。'});
      const result=await deepseek([{role:'system',content:'你是穿搭顾问，只可选择用户衣橱里的真实单品ID，输出合法JSON。'},{role:'user',content:prompt}],18000);
      const valid=[];
      for(const row of result.outfits||[]){
        if(!Array.isArray(row.itemIds)||row.itemIds.length<2||row.itemIds.length>6||new Set(row.itemIds).size!==row.itemIds.length)continue;
        const pieces=row.itemIds.map(id=>catalog.find(x=>x.id===id));
        if(pieces.some(x=>!x))continue;
        const count=category=>pieces.filter(x=>x.category===category).length;
        if(count('Shoes')!==1)continue;
        const upperCount=count('Tops')+count('Outerwear');
        const dressLook=count('Dresses')===1&&count('Bottoms')===0&&count('Tops')===0&&upperCount<=1;
        const separates=count('Dresses')===0&&upperCount===1&&count('Bottoms')===1;
        if(!dressLook&&!separates)continue;
        valid.push({name:String(row.name||'今日穿搭').slice(0,20),reason:String(row.reason||'适合今天的搭配。').slice(0,180),itemIds:row.itemIds});
        if(valid.length===4)break;
      }
      if(valid.length){valid.sort((a,b)=>Number(b.itemIds.some(id=>catalog.find(x=>x.id===id)?.userAdded))-Number(a.itemIds.some(id=>catalog.find(x=>x.id===id)?.userAdded)));const withNewItems=valid.filter(row=>row.itemIds.some(id=>catalog.find(x=>x.id===id)?.userAdded));if(withNewItems.length)return {outfits:withNewItems};}
    }catch(error){console.warn('穿搭 AI 暂不可用，返回衣橱搭配：',error.message)}
  }
  return {outfits};
}

async function weather(city){
  const coords=cities[city];if(!coords)throw Error('暂不支持这个城市');
  const cached=weatherCache.get(city);if(cached&&cached.expires>Date.now())return cached.value;
  const url=new URL('https://api.open-meteo.com/v1/forecast');url.searchParams.set('latitude',coords[0]);url.searchParams.set('longitude',coords[1]);url.searchParams.set('current','temperature_2m,weather_code');url.searchParams.set('daily','temperature_2m_max,temperature_2m_min');url.searchParams.set('timezone','auto');url.searchParams.set('forecast_days','1');
  const response=await fetch(url,{signal:AbortSignal.timeout(15000)});if(!response.ok)throw Error(`天气查询失败 ${response.status}`);const x=await response.json();const temperature=x.current?.temperature_2m,code=x.current?.weather_code,min=x.daily?.temperature_2m_min?.[0],max=x.daily?.temperature_2m_max?.[0];if(![temperature,code,min,max].every(Number.isFinite))throw Error('天气数据不完整');const kind=code<=1?'Sunny':code>=51?'Rainy':'Cloudy';const value={city,temperature:Math.round(temperature),min:Math.round(min),max:Math.round(max),weather:kind,temp:temperature>=28?'Hot':temperature>=18?'Warm':temperature>=10?'Cool':'Cold',updatedAt:x.current.time};weatherCache.set(city,{value,expires:Date.now()+15*60*1000});return value;
}
const server=http.createServer(async(req,res)=>{if(req.method==='OPTIONS')return send(res,204,{});try{const url=new URL(req.url,'http://localhost');if(url.pathname==='/api/health')return send(res,200,{ok:true,aiConfigured:!!API_KEY});if(!authorized(req))return send(res,401,{error:'体验码不正确'});rateLimit(req);if(req.method==='GET'&&url.pathname==='/api/weather')return send(res,200,await weather(url.searchParams.get('city')||'北京'));if(req.method==='POST'&&url.pathname==='/api/recognize')return send(res,200,await recognize(await readBody(req)));if(req.method==='POST'&&url.pathname==='/api/outfits')return send(res,200,await outfits(await readBody(req)));send(res,404,{error:'接口不存在'});}catch(error){send(res,400,{error:error.message||'请求失败'});}});
server.listen(PORT,'0.0.0.0',()=>{console.log(`ClosetMatch 服务已启动：端口 ${PORT}`);console.log(`本次体验码：${ACCESS_CODE}`);console.log('保持此窗口运行；另开一个 PowerShell 执行 npx localtunnel --port '+PORT);});
