'use strict';
// Copia de seguridad para file://. Nunca se mezcla con datos personales.
const ejemplo={"inicio":"2026-01-01","fin":"2026-12-31","mensajes":48210,"fechaMax":"2026-04-14","totalDia":720,"horaPunta":22,"abreYo":60,"abreTu":40,"palabras":[{"forma":"vale","veces":500},{"forma":"luego","veces":400},{"forma":"anda","veces":300},{"forma":"aquí","veces":200},{"forma":"claro","veces":100}],"favoritos":[{"idDibujo":"gato","usos":300},{"idDibujo":"flor","usos":200},{"idDibujo":"corazon","usos":100}],"diasSeguidos":120,"gatos":[{"alias":"Miga","menciones":200},{"alias":"Pipa","menciones":150}],"temas":[{"etiqueta":"Planes","cantidad":400},{"etiqueta":"Comida","cantidad":300},{"etiqueta":"Música","cantidad":200},{"etiqueta":"Cine","cantidad":100}],"mes":"2026-06","diarios":[0,5,12,25,60,10,5,14,30,40,5,20,45,65,0,5,21,30,4,0,12,17,33,56,30,1,4,2,12,20],"hitos":[{"fecha":"2026-02-10","titulo":"El paseo"},{"fecha":"2026-05-20","titulo":"La escapada"},{"fecha":"2026-10-30","titulo":"El concierto"}],"fraseDavid":"[Frase final de David]","meses":12,"cierre":"Me queda una cosa que decirte. Te la mando ahora."};
const $=s=>document.querySelector(s);
const entero=n=>Number.isSafeInteger(n)&&n>=0;
const texto=s=>typeof s==='string' && s.trim() && !/^(undefined|null|nan)$/i.test(s.trim());
const esc=s=>String(s).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;');
const num=n=>String(n).replace(/\B(?=(\d{3})+(?!\d))/g,' ');
const dos=n=>String(n).padStart(2,'0');
const fecha=s=>typeof s==='string'&&/^\d{4}-\d\d-\d\d$/.test(s)&&Number.isFinite(Date.parse(s))&&new Date(s).toISOString().slice(0,10)===s;
const fechaES=(s,opts)=>new Date(s).toLocaleDateString('es-ES',{timeZone:'UTC',...opts});
const mes=s=>fechaES(s,{month:'long'});
const grupo=(a,n,f)=>Array.isArray(a)&&a.length===n&&a.every(x=>x&&f(x));
const titulo=s=>s[0].toUpperCase()+s.slice(1);
const dibujo=k=>'<img alt="" class="dibujo" draggable="false" src="dibujos/'+k+'.svg">';
const par=k=>dibujo(k+'a')+dibujo(k+'b');
const et=(x,y,w,size,label,ang=0,cl='serif')=>'<span class="et '+cl+'" style="left:'+x/10.8+'%;top:'+y/19.2+'%;width:'+w/10.8+'%;font-size:'+size/10.8+'cqw;--rot:'+ang+'deg">'+esc(label)+'</span>';
const sr=s=>'<span class="solo">'+esc(s)+'</span>';
const ritmos=[[],[220,440,180],[200,400,180],[200,360,180],[250,500,200],[180,380,180],[160,500,180],[180,420,160],[200,480,200],[200,400,180],[180,420,180],[200,500,180],[220,540,180],[240,520,220],[260,500,240]];
function calendario(d){
 const desde=new Date(d.mes+'-01'), salto=(desde.getUTCDay()+6)%7;
 const dias=d.diarios,filas=Math.ceil((dias.length+salto)/7);
 let h='<div aria-hidden="true" class="cal '+(filas===6?'seis':'')+'"><div class="semana">'+[...'LMXJVSD'].map(x=>'<b>'+x+'</b>').join('')+'</div>';
 for(let f=0;f<filas;f++){
  h+='<div class="semana">';
  for(let j=0;j<7;j++){
   const k=f*7+j-salto,v=dias[k];
   h+=k<0||k>=dias.length?'<i></i>':'<span class="n'+(v===null?'d':[1,10,25,50].filter(a=>v>=a).length)+'">'+(k+1)+'</span>';
  }
  h+='</div>';
 }
 return h+'<div class="clave">'+['0','1–9','10–24','25–49','50+'].map((l,i)=>'<span><i class="n'+i+'"></i>'+l+'</span>').join('')+'</div></div><button class="verlista">Ver lista de días</button>';
}
function temas(a){
 const total=a.reduce((s,x)=>s+x.cantidad,0),max=Math.max(...a.map(x=>x.cantidad));
 const raw=a.map(x=>x.cantidad*100/total),pct=raw.map(Math.floor);
 const order=raw.map((x,i)=>[i,x-pct[i]]).sort((a,b)=>b[1]-a[1]);
 for(let i=0;i<100-pct.reduce((s,v)=>s+v,0);i++)pct[order[i][0]]++;
 return '<div class="barras">'+a.map((x,i)=>'<div class="fila"><i style="--ancho:'+78*x.cantidad/max+'%;--color:var(--'+['lilac','pink','blue','yellow'][i]+')"></i><span>'+esc(x.etiqueta)+'</span><b>'+pct[i]+' %</b></div>').join('')+'</div>';
}
function rueda(n){
 let marcas='',total=n>180?60:n;
 for(let i=0;i<total;i++)marcas+='<ellipse transform="rotate('+i*360/total+' 540 1060)" cx="540" cy="733" rx="'+(i%10?6:14)+'" ry="'+(i%10?17:37)+'" fill="var(--'+(i%10?'green':'yellow')+')"/>';
 return '<svg class="rueda" viewBox="0 0 1080 1920" aria-hidden="true">'+marcas+'</svg>'+dibujo(8);
}
function paginas(d){
 const lista=[];
 function pon(id,fondo,sub,main,arte,pie,size=164){
  lista.push({id,fondo,sub,main,arte,pie,size,d});
 }
 if(fecha(d.inicio)&&fecha(d.fin)&&d.fin>=d.inicio){
  const anual=d.inicio.slice(5)==='01-01'&&d.fin.slice(5)==='12-31'&&d.inicio.slice(0,4)===d.fin.slice(0,4);
  pon(1,'pink',anual?'Un año de conversación':fechaES(d.inicio,{dateStyle:'medium'})+' – '+fechaES(d.fin,{dateStyle:'medium'}),'Entre líneas',dibujo(1),anual?'Lo que cabe en un año cuando te leo a ti.':'Lo que cabe en nuestros días.');
 }
 if(entero(d.mensajes))pon(2,'paper','Nos hemos mandado',num(d.mensajes),par(2)+et(540,656,620,74,d.mensajes===1?'mensaje':'mensajes'),'Y alguno hasta llevaba un punto final.',232);
 if(fecha(d.fechaMax)&&entero(d.totalDia))pon(3,'yellow','El día más hablador',fechaES(d.fechaMax,{day:'numeric',month:'long'}),dibujo(3)+et(538,1040,575,289,num(d.totalDia),-6)+et(555,1223,515,71,d.totalDia===1?'mensaje':'mensajes',-6,''),'Un '+fechaES(d.fechaMax,{weekday:'long'})+' cualquiera. Bueno, cualquiera no.');
 if(entero(d.horaPunta)&&d.horaPunta<24)pon(4,'ink','Nuestra hora favorita',dos(d.horaPunta)+':00',par(4),d.horaPunta>=19?'Cuando el día se acaba, aún queda algo que contar.':'A esa hora nos encontramos aquí.',212);
 if(entero(d.abreYo)&&entero(d.abreTu)&&d.abreYo+d.abreTu>0){
  const yo=d.abreYo,tu=d.abreTu;
  pon(5,'blue','¿Quién da los buenos días?',num(Math.max(yo,tu))+' de '+num(yo+tu),par(5)+et(303,1258,386,59,'Yo · '+num(yo),0,'')+et(750,1258,386,59,'Tú · '+num(tu),0,''),yo===tu?'Un café para cada uno.':yo>tu?'Yo pongo el primer mensaje. Tú, el segundo café.':'Tú pones el primer mensaje. Yo, el segundo café.');
 }
 if(grupo(d.palabras,5,x=>texto(x.forma)&&entero(x.veces))){
  const sitio=[[349,803,370,-7],[737,881,357,13],[375,1039,368,6],[755,1176,336,-9],[396,1325,445,-12]];
  pon(6,'paper','Cinco palabras muy nuestras','El diccionario',dibujo(6)+d.palabras.map((x,i)=>{let [a,b,w,rot]=sitio[i];return et(a,b,w,85,x.forma,rot)+sr(num(x.veces)+' veces')}).join(''),'Podríamos escribir un libro. Sería bastante corto.');
 }
 if(grupo(d.favoritos,3,x=>['gato','flor','corazon'].includes(x.idDibujo)&&entero(x.usos))){
  const sellos=d.favoritos.map((x,i)=>{
   let k=x.idDibujo,sz={gato:212,flor:204,corazon:134}[k],s=[212,204,134][i]/sz;
   return '<div class="stickers" style="transform:translate('+[-17.7,18.1,23.1][i]+'%,'+[-.1,12.2,-9.2][i]+'%) rotate('+[-12,13,18][i]+'deg) scale('+s+')">'+dibujo(k)+'</div>'+sr((k==='corazon'?'corazón':k)+' · '+num(x.usos)+' usos');
  });
  pon(7,'lilac','Nuestros tres favoritos','Sin palabras',sellos.join(''),'A veces bastaba con uno. Mandábamos tres.');
 }
 if(entero(d.diasSeguidos)&&d.diasSeguidos)pon(8,'ink','La charla más larga',num(d.diasSeguidos)+(d.diasSeguidos===1?' día':' días'),rueda(d.diasSeguidos),'Un día enlazó con otro. También hubo ratos de silencio.',192);
 if(grupo(d.gatos,2,x=>texto(x.alias)&&entero(x.menciones)))pon(9,'green','Dos nombres muy repetidos','Los gatos',par(9)+d.gatos.map((x,i)=>et(308+i*449,1306,386,77,x.alias)+sr(num(x.menciones)+' menciones')).join(''),'Dos gatos en el chat. Los dos pisan el teclado.');
 if(grupo(d.temas,4,x=>texto(x.etiqueta)&&entero(x.cantidad))&&d.temas.some(x=>x.cantidad))pon(10,'paper','De qué hablamos','Cuatro temas',temas(d.temas),d.temas.some(x=>x.etiqueta==='Comida')?'Planear la cena también cuenta como hacer planes.':'Siempre queda hilo para otra charla.');
 if(typeof d.mes==='string'&&fecha(d.mes+'-01')&&Array.isArray(d.diarios)&&d.diarios.length===new Date(Date.UTC(+d.mes.slice(0,4),+d.mes.slice(5),0)).getUTCDate()&&d.diarios.every(x=>x===null||entero(x))&&d.diarios.some(entero)){
  const conocidos=d.diarios.filter(entero),con=conocidos.filter(Boolean).length;
  pon(11,'blue','Un mes de cerca',titulo(mes(d.mes+'-01')),calendario(d),'En '+con+' de '+conocidos.length+' días con datos nos dijimos algo.');
 }
 if(Array.isArray(d.hitos)&&d.hitos.length>=1&&d.hitos.length<=3&&d.hitos.every(x=>x&&fecha(x.fecha)&&texto(x.titulo))){
  pon(12,'pink',['','Un día señalado','Dos días señalados','Tres días señalados'][d.hitos.length],'Para guardar',dibujo('12-'+d.hitos.length)+d.hitos.map((x,i)=>et(620,770+i*246,619,48,x.fecha.slice(-2)+' '+mes(x.fecha).slice(0,3).toUpperCase(),0,'')+et(620,851+i*246,620,71,x.titulo)).join(''),'Hay días que caben enteros en dos palabras.');
 }
 if(d.pausa?.habilitada===true&&texto(d.pausa.texto))pon(15,'paper','','',et(540,960,840,70,d.pausa.texto,0,'nota serif'),'');
 if(texto(d.fraseDavid)&&entero(d.meses))pon(13,'paper','Después de '+num(d.meses)+(d.meses===1?' mes':' meses'),'Una nota',dibujo(13)+et(536,998,640,91,d.fraseDavid,-5,'serif nota'),d.fraseDavid==='[Frase final de David]'?'Un hueco para algo que todavía no he escrito.':'');
 if(fecha(d.fin)&&texto(d.cierre))pon(14,'ink',d.meses===12?'Fin de este año de mensajes':'Hasta aquí, por ahora','¿Seguimos?',par(14),d.cierre);
 return lista;
}
function pintar(c,p,i,n,anima=false){
 c.style.setProperty('--bg','var(--'+p.fondo+')');
 c.style.setProperty('--fg',p.fondo==='ink'?'var(--paper)':'var(--ink)');
 const id=p.id;
 c.querySelector('header span').textContent=dos(i+1)+' / '+dos(n);
 const cont=c.querySelector('.contenido,#contenido');
 cont.innerHTML='<article aria-label="Página '+(i+1)+' de '+n+'">'+(p.main?'<div class="cab"><span class="ajuste">'+esc(p.sub)+'</span><h1 class="ajuste" style="font-size:'+p.size/10.8+'cqw">'+esc(p.main)+'</h1></div>':'')+'<div class="arte">'+p.arte+'</div>'+(p.pie?'<p class="pie">'+esc(p.pie)+'</p>':'')+'</article>';
 if(id===11)cont.querySelector('.verlista').onclick=()=>dias(p.d);
 ajustar(cont);
 if(!anima||id===15||matchMedia('(prefers-reduced-motion: reduce)').matches)return;
 const [a,b,f]=ritmos[id],anim=(node,keyframes,duration,delay=0)=>node?.animate(keyframes,{duration,delay,easing:'cubic-bezier(.2,.7,.25,1)',fill:'backwards'});
 const up=[{opacity:0,translate:'0 11px'},{opacity:1,translate:'0 0'}];
 anim(cont.querySelector('.cab'),up,a);
 const grupos={6:'.et',7:'.stickers',8:'.rueda ellipse',10:'.fila i',11:'.semana',12:'.et'};
 const items=cont.querySelectorAll(grupos[id]||'.arte>.dibujo');
 items.forEach((obj,j)=>{
  let k=up;
  if([2,5,9].includes(id))k=[{opacity:0,translate:((j?1:-1)*(id===2?-16:16))+'px 0'},{opacity:1,translate:'0 0'}];
  if(id===3||id===13)k=[{opacity:0,rotate:'5deg',translate:'0 -12px'},{opacity:1,rotate:'0deg',translate:'0 0'}];
  if(id===10)k=[{scale:'0 1'},{scale:'1 1'}];
  if(id===8)k=[{opacity:0},{opacity:1}];
  const stagger=items.length>1?b*.44:0;
  anim(obj,k,b-stagger,a+stagger*j/Math.max(1,items.length-1));
 });
 if([6,8,12,13].includes(id))anim(cont.querySelector('.arte'),up,b*.6,a);
 anim(cont.querySelector('.pie'),up,f,a+b);
}
function ajustar(root=document){
 for(const el of root.querySelectorAll('.ajuste,.et,.fila span,.pie')){
  if(!el.dataset.base)el.dataset.base=el.style.fontSize||'auto';
  el.style.fontSize=el.dataset.base==='auto'?'':el.dataset.base;
  let size=parseFloat(getComputedStyle(el).fontSize);
  const max=el.matches('.pie')?el.closest('article').offsetWidth*.195:el.matches('.nota')?el.closest('article').offsetWidth*.39:Infinity;
  for(let k=0;k<50&&(el.scrollWidth>el.clientWidth+1||el.scrollHeight>max);k++){
   size*=.95;el.style.fontSize=size+'px';
  }
 }
}
function dias(d){
 const dlg=$('#lista');
 dlg.querySelector('h2').textContent=titulo(mes(d.mes+'-01'))+' · mensajes';
 dlg.querySelector('ol').innerHTML=d.diarios.map(x=>'<li>'+(x===null?'Sin datos':num(x)+(x===1?' mensaje':' mensajes'))+'</li>').join('');
 dlg.showModal();dlg.scrollTop=0;
}
function pruebas(){
 const largos=structuredClone(ejemplo);
 largos.fraseDavid='Hoy me he quedado pensando en lo bien que se está aquí, hablando de cualquier cosa a tu lado.'.padEnd(100,'!');
 largos.palabras.forEach((x,i)=>x.forma=['seguramente','efectivamente'.slice(0,12),'exactamente','casualmente','naturalmente'][i]);
 largos.gatos[0].alias='Mandarinita';largos.gatos[1].alias='Don Calcetines';
 largos.hitos.forEach(x=>x.titulo='Una tarde de domingo');
 largos.temas[1].etiqueta='Recetas de la abuela';
 largos.mes='2026-03';largos.diarios.push(null);
 const casos=[ejemplo,{...ejemplo,gatos:null,temas:null},{...ejemplo,mensajes:999999999999,totalDia:9999999,abreYo:7500000,abreTu:6000000,diasSeguidos:25000000},largos];
 casos.forEach((d,j)=>{
  const a=paginas(d),h=document.createElement('h2');
  h.textContent=['Completo','Sin gatos ni temas','Cifras enormes','Textos largos'][j]+' · '+a.length;
  const s=document.createElement('section');document.body.append(h,s);
  a.forEach((p,i)=>{
   const m=document.createElement('div');m.className='muestra';
   m.innerHTML='<header>ENTRE LÍNEAS<span></span></header><div class="contenido"></div>';s.append(m);pintar(m,p,i,a.length);
  });
 });
}
async function inicio(){
 if(document.body.classList.contains('pruebas'))return pruebas();
 const c=$('#libro'),next=$('#siguiente'),prev=$('#anterior'),file=$('#json');
 let i=0,a=[],pointer=null;
 function aviso(s){$('#aviso').hidden=false;$('#aviso').textContent=s}
 function ir(j,animate=true){
  if(j<0||j>=a.length)return;
  const adelante=j>i||!a[i];i=j;
  pintar(c,a[i],i,a.length,animate&&adelante);
  $('#avance').innerHTML=a.map((_,k)=>'<i class="'+(k<=i?'leido':'')+'"></i>').join('');
  prev.disabled=i===0;const fin=i===a.length-1;
  next.classList.toggle('fin',fin);next.textContent=fin?'Volver al inicio':'→';next.ariaLabel=fin?'Volver al inicio':'Siguiente';
 }
 function cargar(d){
  const lista=d&&typeof d==='object'&&paginas(d);
  if(!lista?.length)throw Error('Datos insuficientes');
  a=lista;i=-1;$('#aviso').hidden=true;ir(0);
 }
 next.onclick=()=>ir((i+1)%a.length);prev.onclick=()=>ir(i-1);
 $('#archivo').onclick=()=>file.click();
 file.onchange=async()=>{try{if(file.files.length)cargar(JSON.parse(await file.files[0].text()))}catch{aviso('No se pudo leer el álbum. Elige un JSON con datos válidos.')}finally{file.value=''}};
 document.addEventListener('keydown',e=>{
  if($('#lista').open||e.repeat)return;
  if(e.key==='ArrowRight')ir(i+1);
  if(e.key==='ArrowLeft')ir(i-1);
 });
 c.onpointerdown=e=>{if(e.isPrimary&&e.button===0&&!e.target.closest('button,input,nav'))pointer=[e.clientX,e.clientY,performance.now(),e.pointerId]};
 c.onpointercancel=()=>pointer=null;
 c.onpointerup=e=>{
  if(!pointer||pointer[3]!==e.pointerId)return;
  const [x,y,t]=pointer;pointer=null;
  const dx=e.clientX-x,dy=e.clientY-y;
  if(Math.abs(dx)>40&&Math.abs(dx)>Math.abs(dy)*1.25)ir(i-Math.sign(dx));
  else if(Math.hypot(dx,dy)<12&&performance.now()-t<450)ir(i+((x-c.getBoundingClientRect().left)<c.clientWidth*.4?-1:1));
 };
 for(const ruta of ['datos.json','datos-ejemplo.json']){
  try{
   const res=await fetch(ruta,{cache:'no-store'});
   if(res.status===404)continue;
   if(!res.ok&&res.status!==0)throw Error();
   try{cargar(await res.json());return}catch{cargar(ejemplo);aviso('El archivo '+ruta+' no contiene un álbum válido. Usa Abrir datos.');return}
  }catch{ /* Algunos navegadores no permiten fetch desde file://. */ }
 }
 cargar(window.albumLocal || ejemplo);
}
inicio().then(()=>document.fonts.ready).then(()=>{ajustar();document.body.dataset.listo='si'});
window.addEventListener('resize',()=>requestAnimationFrame(()=>ajustar()));
