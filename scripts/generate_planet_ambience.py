"""Original periodic wind/forest/bog/rift synthesis, with no imported samples."""
from pathlib import Path
import json,sys
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'.tools/audio-libs'))
import numpy as np
import soundfile as sf
ASSETS=ROOT/'src/main/resources/assets/legacyoftheforce'
RATE=22050;DURATION=16;N=RATE*DURATION;t=np.arange(N)/RATE
events=json.loads((ASSETS/'sounds.json').read_text(encoding='utf-8'))
labels={lang:json.loads((ASSETS/f'lang/{lang}.json').read_text(encoding='utf-8')) for lang in ('fr_fr','en_us')}
names={'ilum':('Vent glaciaire et glace lointaine','Glacial wind and distant ice'),
 'tatooine':('Vent sur les dunes','Wind over the dunes'),'endor':('Souffle de la canopée','Canopy rustle'),
 'mustafar':('Grondement des rifts volcaniques','Volcanic rift rumble'),
 'dagobah':('Murmures des marais','Bog chorus'),'jedha':('Vent dans les arches sacrées','Wind through sacred arches')}
for index,(planet,(fr,en)) in enumerate(names.items()):
 rng=np.random.default_rng(907122+index);freq=np.fft.rfftfreq(N,1/RATE)
 spectrum=rng.normal(size=len(freq))+1j*rng.normal(size=len(freq))
 cutoff=[950,620,1700,220,2100,800][index]
 spectrum*=1/(1+(freq/max(cutoff,1))**3);spectrum*=np.minimum(freq/30,1);spectrum[0]=0
 noise=np.fft.irfft(spectrum,n=N);noise/=max(np.max(np.abs(noise)),1e-6)
 envelope=.65+.22*np.sin(2*np.pi*t/DURATION)+.1*np.cos(6*np.pi*t/DURATION+.7)
 sound=.18*noise*envelope
 for harmonic in range(3):
  hz=[330,92,520,45,1150,172][index]*(1+harmonic*.57)
  hz=round(hz*DURATION)/DURATION
  amplitude=.008 if index!=3 else .018
  sound+=amplitude*np.sin(2*np.pi*hz*t+harmonic)*(.55+.35*np.sin(2*np.pi*(harmonic+1)*t/DURATION+.4))
 path=ASSETS/f'sounds/ambience/{planet}.ogg';path.parent.mkdir(parents=True,exist_ok=True)
 sf.write(path,sound.astype('float32'),RATE,format='OGG',subtype='VORBIS')
 event='ambience_'+planet;subtitle='subtitles.legacyoftheforce.'+event
 events[event]={'subtitle':subtitle,'sounds':[{'name':'legacyoftheforce:ambience/'+planet,'stream':True,'volume':.45}]}
 labels['fr_fr'][subtitle]=fr;labels['en_us'][subtitle]=en
for lang,value in labels.items():(ASSETS/f'lang/{lang}.json').write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
(ASSETS/'sounds.json').write_text(json.dumps(events,indent=2)+'\n',encoding='utf-8')
print('Authored six quiet original16s ambience loops; listening/native playback review pending.')
