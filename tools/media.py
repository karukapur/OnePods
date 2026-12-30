"""Original OnePods artwork, popup loops and gesture cues. Requires Pillow and ffmpeg."""

from pathlib import Path
import math
import subprocess
import wave
from array import array
from PIL import Image, ImageDraw, ImageFont, ImageOps

# Keep generated alternatives separate from the artwork used by release builds.
root = Path(__file__).resolve().parents[1] / 'artifacts/illustrations'
for folder in ('drawable', 'drawable-nodpi', 'raw', 'raw-night'):
    (root / folder).mkdir(parents=True, exist_ok=True)
drawables = root / 'drawable'

def artwork(kind, model=2, pro=True):
    im = Image.new('RGBA', (384,384))
    d = ImageDraw.Draw(im)
    edge = '#98a6bc'
    if kind == 'case':
        d.rounded_rectangle((28,68,356,317),82,'#f6f9ff',edge,5)
        d.rounded_rectangle((41,84,343,301),70,'#e2e9f4')
        d.rounded_rectangle((42,80,342,280),66,'white')
        d.line((34,163,350,163),edge,5)
        d.ellipse((183,194,201,212),'#14bc84')
        return im
    length = 308 + (24 if model < 3 and not pro else 0)
    d.rounded_rectangle((181,124,253,length),35,'#edf2fa',edge,5)
    d.rounded_rectangle((194,141,209,length-18),7,'white')
    d.rounded_rectangle((220,208,237,257),8,'#bdcbe0')
    if pro:
        d.rounded_rectangle((64,101,170,197),38,'#e5ecf7',edge,5)
    d.ellipse((99 if pro else 72,43,285,215),'white',edge,5)
    d.ellipse((134,65,265,194),'#eff4fb')
    d.ellipse((157,74,252,174),'white')
    d.rounded_rectangle((187,100,261,134),17,'#243147')
    d.ellipse((157,149,170,162),'#354463')
    if kind == 'right':
        return ImageOps.mirror(im)
    if kind == 'buds':
        pair = Image.new('RGBA',im.size)
        for x,img in [(0,im),(176,ImageOps.mirror(im))]:
            pair.alpha_composite(img.resize((208,208)),(x,88))
        return pair
    return im

for kind in ('left','right','buds','case'):
    artwork(kind).save(drawables / f'pod_{kind}.png')
    if kind != 'case':
        for style,model in [('long',1),('short',4)]:
            artwork(kind,model,False).save(drawables / f'pod_{style}_{kind}.png')

for name,hz in [('blip_no',510),('confirm_yes',750),('confirm_no',390)]:
    with wave.open(str(root/'raw'/f'{name}.wav'),'wb') as out:
        out.setparams((1,2,24000,0,'NONE',''))
        out.writeframes(array('h',(round(3600*math.sin(2*math.pi*hz*i/24000)*math.sin(math.pi*i/3600)**2) for i in range(3600))).tobytes())

for path,w,h,bg in [('raw/connected',840,284,'white'),('raw-night/connected',840,284,'#171719'),('raw/island',320,320,'black')]:
    proc = subprocess.Popen(['ffmpeg','-v','error','-y','-f','rawvideo','-pix_fmt','rgb24','-s',f'{w}x{h}','-r','24','-i','-','-c:v','libx264','-pix_fmt','yuv420p','-crf','17','-movflags','+faststart',str(root/(path+'.mp4'))],stdin=subprocess.PIPE)
    for i in range(96):
        frame=Image.new('RGB',(w,h),bg)
        phase=math.tau*i/96
        for sign,kind in [(-1,'left'),(1,'right')]:
            size=245 if w>400 else 178
            ear=artwork(kind).resize((size,size)).rotate(sign*(12+6*math.cos(phase)),Image.Resampling.BICUBIC)
            x=round(w/2+sign*(w*.21+5*math.cos(phase))-size/2)
            frame.paste(ear,(x,round((h-size)/2+10*math.sin(phase+sign))),ear)
        if w>400:
            case=artwork('case').resize((190,190))
            frame.paste(case,(325,47),case)
        proc.stdin.write(frame.tobytes())
    assert proc.stdin
    proc.stdin.close()
    assert proc.wait()==0
widget=Image.new('RGBA',(600,256))
draw=ImageDraw.Draw(widget)
draw.rounded_rectangle((0,0,599,255),48,'#191b20')
for index,(kind,label) in enumerate([('left','92%'),('right','86%'),('case','74%')]):
    widget.alpha_composite(artwork(kind).resize((160,160)),(20+index*200,10))
    draw.text((100+index*200,199),label,fill='white',anchor='mm',font=ImageFont.load_default(34))
widget.save(root/'drawable-nodpi/example_appwidget_preview.png')

for mode in ('adaptive','transparency','noise_cancellation'):
    icon=Image.new('RGBA',(240,240))
    d=ImageDraw.Draw(icon)
    for i,v in enumerate([38,92,150,92,38]):
        x=42+39*i
        height=v if mode!='adaptive' else [58,136,84,140,72][i]
        d.rounded_rectangle((x-10,120-height//2,x+10,120+height//2),10,'white')
    if mode=='noise_cancellation':
        d.line((39,35,212,208),(0,0,0,0),42)
        d.line((39,35,212,208),'white',20)
    icon.resize((96,96)).save(drawables/(mode+'.png'))
