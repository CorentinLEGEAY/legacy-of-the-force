"""Original oscillator/noise synthesis; no samples, downloads or runtime library dependencies."""
from pathlib import Path
import sys,json,re
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'.tools/audio-libs'))
import numpy as np
import soundfile as sf
ASSETS=ROOT/'src/main/resources/assets/legacyoftheforce'
RATE=22050
rng=np.random.default_rng(20261130)
events=json.loads((ASSETS/'sounds.json').read_text(encoding='utf-8'))
labels={locale:json.loads((ASSETS/'lang'/f'{locale}.json').read_text(encoding='utf-8')) for locale in ['fr_fr','en_us']}
reports=[]
def write(event,file,signal,fr,en,stream=False):
    peak=np.max(np.abs(signal));signal=np.asarray(signal,dtype=np.float32)*(.65/max(1,peak))
    path=ASSETS/'sounds'/f'{file}.ogg';path.parent.mkdir(parents=True,exist_ok=True)
    sf.write(path,signal,RATE,format='OGG',subtype='VORBIS')
    decoded,rate=sf.read(path)
    assert rate==RATE and decoded.ndim==1 and len(decoded)==len(signal) and np.isfinite(decoded).all() and np.max(np.abs(decoded))<1
    subtitle='subtitles.legacyoftheforce.'+event
    sound={'name':'legacyoftheforce:'+file,'attenuation_distance':32 if stream else 16}
    if stream:sound['stream']=True
    events[event]={'subtitle':subtitle,'sounds':[sound]}
    labels['fr_fr'][subtitle]=fr;labels['en_us'][subtitle]=en
    reports.append((event,len(signal),path.stat().st_size))
for event,duration,base in [('saber_parry',.19,940),('saber_impact',.14,180)]:
    t=np.arange(round(RATE*duration))/RATE;env=np.minimum(t/.006,1)*np.exp(-t*22)
    noise=rng.uniform(-1,1,len(t));noise=np.convolve(noise,np.ones(5)/5,mode='same')
    signal=env*(.35*np.sin(2*np.pi*(base*t+120*t*t))+.18*np.sin(2*np.pi*base*2.7*t)+.18*noise)
    write(event,'saber/'+event.removeprefix('saber_'),signal,'Lame : parade' if event.endswith('parry') else 'Lame : impact','Blade parry' if event.endswith('parry') else 'Blade impact')
t=np.arange(round(RATE*2.5))/RATE
# Every oscillator completes an integer number of cycles: no hard seam or random-noise boundary.
engine=(.35*np.sin(2*np.pi*80*t)+.14*np.sin(2*np.pi*160*t)+.06*np.sin(2*np.pi*320*t))*(.85+.08*np.sin(2*np.pi*3.2*t))
write('speeder_engine','speeder/engine',engine,'Moteur de speeder','Speeder engine',True)
source=(ROOT/'src/main/java/com/legacyoftheforce/bosses/BossKind.java').read_text(encoding='utf-8')
paths=re.findall(r'\("([a-z]+_[a-z_]+)", RewardCategory\.',source)
assert len(paths)==12 and len(set(paths))==12
for index,path in enumerate(paths):
    dark=index%2==1
    for phase in [False,True]:
        duration=.85 if phase else .55;t=np.arange(round(RATE*duration))/RATE;p=t/duration
        base=145+index*27 if dark else 310+index*31
        sweep=(-.35 if dark else .45)*base
        angle=2*np.pi*(base*t+sweep*t*t/(2*duration))
        envelope=np.minimum(p/.025,1)*np.sin(np.pi*p)**1.4
        rhythm=.55+.45*np.cos(2*np.pi*(2+index%4)*p)**2
        signal=envelope*rhythm*(.32*np.sin(angle)+.14*np.sin(angle*(1.5+index*.025))+.08*np.sin(angle*3))
        if phase:signal+=.1*envelope*np.sin(2*np.pi*(base/2*t+80*t*t))
        suffix='phase' if phase else 'warning';event='boss_'+path+'_'+suffix
        fr=labels['fr_fr'].get('entity.legacyoftheforce.'+path,path);en=labels['en_us'].get('entity.legacyoftheforce.'+path,path)
        write(event,'boss/'+path+'_'+suffix,signal,fr+(' : nouvelle phase' if phase else ' : prépare une attaque'),en+(' enters a new phase' if phase else ' prepares an attack'))
(ASSETS/'sounds.json').write_text(json.dumps(events,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
for locale,values in labels.items():(ASSETS/'lang'/f'{locale}.json').write_text(json.dumps(values,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print(f'Generated {len(reports)} original mono OGG files, {sum(x[2] for x in reports)} bytes; decoded format/range checked. Listening and in-game validation pending.')
