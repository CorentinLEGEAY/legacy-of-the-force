"use strict";
const planets={
  ilum:{name:"Ilum",biome:"Champs glaciaires",description:"Sous un ciel froid, les glaces dissimulent cavernes, sanctuaires et cristaux bleus. Une expédition aux origines de votre sabre.",crystal:"Bleu · Parade",part:"Propulseur cryogénique"},
  tatooine:{name:"Tatooine",biome:"Dunes & canyons",description:"Des étendues de sable aux parois sculptées par le vent. Explorez épaves et anciennes mines sous un horizon aux deux astres chauds.",crystal:"Jaune · Endurance",part:"Moteur de course"},
  endor:{name:"Endor",biome:"Forêts géantes",description:"Une canopée immense, des arches de racines et la brume entre les troncs. Trouvez votre chemin à travers une forêt pleine de vestiges.",crystal:"Vert · Régénération",part:"Châssis forestier"},
  mustafar:{name:"Mustafar",biome:"Rifts volcaniques",description:"Cendres, roche sombre et rivières de lave. Préparez votre équipement avant de vous aventurer parmi les ruines et les forteresses.",crystal:"Orange · Puissance",part:"Moteur haute puissance"},
  dagobah:{name:"Dagobah",biome:"Marais & racines",description:"Une brume épaisse enveloppe les eaux, les arbres noueux et les végétaux lumineux. Les grottes du marais abritent d’anciens secrets.",crystal:"Cyan · Télékinésie",part:"Stabilisateur de lévitation"},
  jedha:{name:"Jedha",biome:"Falaises sacrées",description:"Arches de pierre, hauts plateaux et sanctuaires oubliés. Une terre d’expéditions et d’énigmes pour approfondir votre maîtrise de la Force.",crystal:"Violet · Pouvoirs avancés",part:"Circuit énergétique avancé"}
};
const photos={force:"Télékinésie — déplacer de vrais blocs",sabers:"Sabres modulaires — vue en première personne",speeder:"Speeder Forge — véhicule de démonstration",workshop:"L’atelier de sabre",boss:"Mustafar — le Seigneur des flammes",progression:"Le profil RPG du personnage"};
for(const [id,p] of Object.entries(planets))photos[`planet-${id}`]=`${p.name} — ${p.biome}`;
const menu=document.querySelector(".menu-toggle"),navigation=document.querySelector("#navigation");
function closeMenu(){navigation.classList.remove("is-open");menu.setAttribute("aria-expanded","false");}
menu.addEventListener("click",()=>{const open=menu.getAttribute("aria-expanded")!=="true";menu.setAttribute("aria-expanded",String(open));navigation.classList.toggle("is-open",open);});
navigation.querySelectorAll("a").forEach(a=>a.addEventListener("click",closeMenu));
document.addEventListener("keydown",event=>{if(event.key==="Escape"&&navigation.classList.contains("is-open")){closeMenu();menu.focus();}});
const tabs=[...document.querySelectorAll("[data-planet]")],panel=document.querySelector("#planet-panel");let selected="ilum";
function choosePlanet(id,focus=false){
  const p=planets[id];if(!p)return;selected=id;
  tabs.forEach(tab=>{const active=tab.dataset.planet===id;tab.setAttribute("aria-selected",String(active));tab.tabIndex=active?0:-1;if(active&&focus)tab.focus();});
  panel.setAttribute("aria-labelledby",`tab-${id}`);
  document.querySelector("#planet-image").src=`assets/planet-${id}.png`;
  document.querySelector("#planet-image").alt=`${p.name} — ${p.biome}, capture native Minecraft`;
  for(const [suffix,value] of Object.entries({name:p.name,biome:p.biome,description:p.description,crystal:p.crystal,part:p.part}))document.querySelector(`#planet-${suffix}`).textContent=value;
}
tabs.forEach((tab,index)=>{tab.addEventListener("click",()=>choosePlanet(tab.dataset.planet));tab.addEventListener("keydown",event=>{
  let next;if(event.key==="ArrowRight")next=(index+1)%tabs.length;else if(event.key==="ArrowLeft")next=(index+tabs.length-1)%tabs.length;else if(event.key==="Home")next=0;else if(event.key==="End")next=tabs.length-1;else return;
  event.preventDefault();choosePlanet(tabs[next].dataset.planet,true);
});});
const dialog=document.querySelector("#photo-dialog"),full=document.querySelector("#photo-full"),title=document.querySelector("#photo-title");let opener;
function openPhoto(id,button){if(!photos[id])return;opener=button;full.src=`assets/${id}.png`;full.alt=photos[id];title.textContent=photos[id];dialog.showModal();document.querySelector("#photo-close").focus();}
document.querySelectorAll("[data-photo]").forEach(button=>button.addEventListener("click",()=>openPhoto(button.dataset.photo,button)));
document.querySelector("#planet-enlarge").addEventListener("click",event=>openPhoto(`planet-${selected}`,event.currentTarget));
document.querySelector("#photo-close").addEventListener("click",()=>dialog.close());
dialog.addEventListener("click",event=>{if(event.target===dialog){const r=dialog.getBoundingClientRect();if(event.clientX<r.left||event.clientX>r.right||event.clientY<r.top||event.clientY>r.bottom)dialog.close();}});
dialog.addEventListener("close",()=>opener?.focus());
const initial=new URLSearchParams(location.search).get("planet");if(initial&&planets[initial])choosePlanet(initial);
