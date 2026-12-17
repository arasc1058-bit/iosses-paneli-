(function(){
  var cols=['#34c759','#fff','#ff9f0a','#5ac8fa','#0a84ff','#ffd60a','#ff375f','#8e8e93','#5e5ce6','#30d158','#ff453a','#bf5af2'];
  var names=['FaceTime','Takvim','Fotoğraflar','Kamera','Mail','Notlar','Saat','Harita','Videolar','App Store','Oyunlar','Sağlık'];
  var g=document.getElementById('grid');
  names.forEach(function(n,i){
    var d=document.createElement('div');d.className='app';
    d.innerHTML='<div class="ic" style="background:'+cols[i]+'"></div><span>'+n+'</span>';
    g.appendChild(d);
  });
  var dk=document.getElementById('dock');
  ['#34c759','#0a84ff','#30d158','#fff'].forEach(function(c){
    var d=document.createElement('div');d.className='ic';d.style.background=c;dk.appendChild(d);
  });

  var hud=document.getElementById('hud'),fill=document.getElementById('fill');
  var w=[document.getElementById('w1'),document.getElementById('w2'),document.getElementById('w3')];
  var vol=0.5,timer=null,dragging=false;

  function render(){
    fill.style.height=(vol*100)+'%';
    hud.setAttribute('aria-valuenow',Math.round(vol*100));
    w[0].style.opacity=vol>0?1:0;
    w[1].style.opacity=vol>0.33?1:0;
    w[2].style.opacity=vol>0.66?1:0;
  }
  var t2=null;
  function hideIt(){hud.classList.remove('show','open')}
  function shrink(){hud.classList.remove('open');timer=setTimeout(hideIt,1600)}
  function wake(keepOpen){
    var first=!hud.classList.contains('show');
    hud.classList.add('show');
    clearTimeout(timer);clearTimeout(t2);
    if(dragging){hud.classList.add('open');return}
    if(first||keepOpen){hud.classList.add('open');timer=setTimeout(shrink,1200)}
    else{hud.classList.remove('open');timer=setTimeout(hideIt,1600)}
  }
  function setVol(v,vibe){
    vol=Math.max(0,Math.min(1,v));
    render();wake();
    if(vibe&&navigator.vibrate&&(vol===0||vol===1))try{navigator.vibrate(8)}catch(e){}
  }
  function step(d){setVol(Math.round((vol+d)*16)/16,true)}
  document.getElementById('up').onclick=function(){step(.0625)};
  document.getElementById('dn').onclick=function(){step(-.0625)};
  document.addEventListener('keydown',function(e){
    if(e.key==='ArrowUp'||e.key==='ArrowRight')step(.0625);
    if(e.key==='ArrowDown'||e.key==='ArrowLeft')step(-.0625);
  });

  function fromY(y){var r=hud.getBoundingClientRect();return 1-(y-r.top)/r.height}
  hud.addEventListener('pointerdown',function(e){
    dragging=true;hud.setPointerCapture(e.pointerId);
    hud.classList.add('open','drag');wake();
    setVol(fromY(e.clientY));
  });
  hud.addEventListener('pointermove',function(e){if(dragging)setVol(fromY(e.clientY),true)});
  function end(){
    if(!dragging)return;dragging=false;hud.classList.remove('drag');wake(true);
  }
  hud.addEventListener('pointerup',end);
  hud.addEventListener('pointercancel',end);

  render();
  setTimeout(function(){step(.0625)},500);
})();
