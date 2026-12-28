package com.example.data

data class NavigationPoint(val name: String, val latitude: Double, val longitude: Double)

object InAppNavigationHtml {
    fun build(points: List<NavigationPoint>): String {
        require(points.isNotEmpty()) { "En az bir güzergâh noktası gerekli." }
        points.forEach {
            require(it.latitude in -90.0..90.0) { "Geçersiz enlem: ${it.name}" }
            require(it.longitude in -180.0..180.0) { "Geçersiz boylam: ${it.name}" }
        }
        val coordinates = points.joinToString(",") { "[${it.latitude},${it.longitude}]" }
        return """
<!doctype html>
<html lang="tr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no">
<link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
<style>
html,body,#map{height:100%;width:100%;margin:0;background:#090909;font-family:Arial,sans-serif}
#status{position:absolute;z-index:1000;top:12px;left:12px;right:12px;padding:12px 14px;border-radius:14px;background:#171411eF;color:#f2e8dd;border:1px solid #8c6748}
#steps{position:absolute;z-index:1000;left:12px;right:12px;bottom:12px;max-height:30%;overflow:auto;border-radius:14px;background:#171411f2;color:#f2e8dd;border:1px solid #8c6748;padding:10px}
.step{padding:8px 4px;border-bottom:1px solid #5a4635;font-size:13px}
.gold{color:#e6c3a0;font-weight:bold}
</style>
</head>
<body>
<div id="map"></div>
<div id="status"><span class="gold">UMRE OTOYOLU • CANLI NAVİGASYON</span><br><span id="message">Harita yükleniyor…</span></div>
<div id="steps">Yol tarifi hazırlanıyor…</div>
<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<script>
const routeStops=[$coordinates];
const map=L.map('map',{zoomControl:true}).setView(routeStops[0],6);
L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{
 maxZoom:19,attribution:'© OpenStreetMap'
}).addTo(map);
const line=L.polyline([],{color:'#e6c3a0',weight:6,opacity:.92}).addTo(map);
let currentMarker=null, lastRouteAt=0, tracking=false;
const msg=document.getElementById('message'), steps=document.getElementById('steps');
function trInstruction(step){
 const type=step.maneuver?.type||'devam edin';
 const mod=step.maneuver?.modifier||'';
 const names={turn:'Dönüş',depart:'Yola çıkın',arrive:'Hedefe ulaştınız',roundabout:'Döner kavşak',merge:'Yola katılın',fork:'Yol ayrımı','new name':'Yol değişimi'};
 return (names[type]||'Devam')+(mod?' • '+mod.replaceAll('_',' '):'')+(step.name?' • '+step.name:'');
}
async function drawRoute(origin){
 const points=[origin,...routeStops];
 if(points.length<2){msg.textContent='Güzergâh noktası yetersiz.';return;}
 const coords=points.map(p=>p[1]+','+p[0]).join(';');
 msg.textContent='Rota hesaplanıyor…';
 try{
  const response=await fetch('https://router.project-osrm.org/route/v1/driving/'+coords+'?overview=full&geometries=geojson&steps=true');
  const data=await response.json();
  if(!data.routes||!data.routes.length)throw new Error('Rota bulunamadı');
  const route=data.routes[0], latlngs=route.geometry.coordinates.map(p=>[p[1],p[0]]);
  line.setLatLngs(latlngs);map.fitBounds(line.getBounds(),{padding:[35,35]});
  const km=(route.distance/1000).toFixed(1), mins=Math.round(route.duration/60);
  msg.textContent=km+' km • yaklaşık '+mins+' dk • rota uygulama içinde';
  const allSteps=route.legs.flatMap(leg=>leg.steps||[]);
  steps.innerHTML=allSteps.slice(0,80).map((s,i)=>'<div class="step"><span class="gold">'+(i+1)+'. '+trInstruction(s)+'</span><br>'+(s.distance/1000).toFixed(1)+' km</div>').join('')||'Rota adımları alınamadı.';
 }catch(e){msg.textContent='Rota servisine ulaşılamadı. İnternet bağlantısını kontrol edin.';steps.textContent='Harita açık; yol tarifi için bağlantı gerekli.';}
}
function updateLocation(lat,lon){
 const here=[lat,lon];
 if(!currentMarker)currentMarker=L.circleMarker(here,{radius:9,color:'#fff',weight:3,fillColor:'#d9a875',fillOpacity:1}).addTo(map).bindPopup('Konumunuz');
 else currentMarker.setLatLng(here);
 if(Date.now()-lastRouteAt>30000){lastRouteAt=Date.now();drawRoute(here);}
}
function startLocationTracking(){
 if(!navigator.geolocation){msg.textContent='Bu cihaz konum bilgisini desteklemiyor.';drawRoute(routeStops[0]);return;}
 if(tracking)return;tracking=true;
 navigator.geolocation.watchPosition(p=>updateLocation(p.coords.latitude,p.coords.longitude),
 e=>{msg.textContent='Konum alınamadı; rota başlangıç noktasından gösteriliyor.';drawRoute(routeStops[0]);},
 {enableHighAccuracy:true,maximumAge:5000,timeout:15000});
}
drawRoute(routeStops[0]);
</script>
</body>
</html>
        """.trimIndent()
    }
}
