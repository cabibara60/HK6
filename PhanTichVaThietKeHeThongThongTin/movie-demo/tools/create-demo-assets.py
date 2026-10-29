"""Generate original placeholder posters and one 30-second video. No external film sources."""
from pathlib import Path
import sys, subprocess, math
from PIL import Image, ImageDraw, ImageFont
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'.runtime/python'))
import imageio_ffmpeg
public=ROOT/'frontend/public'
(public/'posters').mkdir(parents=True,exist_ok=True)
(public/'media').mkdir(parents=True,exist_ok=True)
colors=[('#b46b46','#263e43','#fed08e'),('#183849','#151c35','#a7c5cf'),('#686553','#203e39','#e8cfa3'),('#cc8a5d','#2b5c5b','#ffe2a0'),('#555376','#121f35','#ba9fb5'),('#866052','#36454a','#e4c1a0'),('#5b8b7d','#233340','#b3d4b3'),('#243d6b','#152335','#eed6a3')]
labels=['DAWN','ORBIT','A NEW DAY','SUMMER','TOMORROW','SERENITY','THE WIND','STAR MAP']
for i,((top,bottom,sun),label) in enumerate(zip(colors,labels),1):
 svg=f'''<svg xmlns="http://www.w3.org/2000/svg" width="480" height="720" viewBox="0 0 480 720"><defs><linearGradient id="g" x2="0" y2="1"><stop stop-color="{top}"/><stop offset="1" stop-color="{bottom}"/></linearGradient></defs><rect width="480" height="720" fill="url(#g)"/><circle cx="{280+i*8}" cy="220" r="102" fill="{sun}" opacity=".85"/><circle cx="{280+i*8}" cy="220" r="150" fill="none" stroke="{sun}" opacity=".17"/><path d="M0 530L150 320L290 470L420 300L480 430V720H0Z" fill="{bottom}"/><path d="M0 620L150 480L310 575L480 470V720H0Z" fill="#0d1926" opacity=".7"/><text x="34" y="65" fill="#fff" font-family="Arial" font-size="13" letter-spacing="5">A SHORT STORY</text><text x="34" y="600" fill="{sun}" font-family="Arial" font-size="34" font-weight="bold" letter-spacing="3">{label}</text><text x="35" y="636" fill="#e6e6e6" font-family="Arial" font-size="11" letter-spacing="4">PTIT / MOVIE COLLECTION {i:02}</text></svg>'''
 (public/'posters'/f'{i}.svg').write_text(svg,encoding='utf-8')
# Render a locally generated title card; ffmpeg adds a moving progress bar and gentle soundtrack.
im=Image.new('RGB',(1280,720),'#152434');draw=ImageDraw.Draw(im)
for y in range(720):
 draw.line((0,y,1280,y),fill=(21+int(y*.015),36+int(y*.01),52+int(y*.01)))
draw.ellipse((840,80,1160,400),fill='#e8ba76')
draw.polygon([(650,720),(870,300),(1040,480),(1200,330),(1280,500),(1280,720)],fill='#304957')
fontfile=Path('C:/Windows/Fonts/arial.ttf')
def font(size):return ImageFont.truetype(str(fontfile),size) if fontfile.exists() else ImageFont.load_default(size=size)
draw.text((80,140),'PTIT / MOVIE DEMO',font=font(22),fill='#ffd875')
draw.text((75,215),'A little pause.',font=font(76),fill='white')
draw.text((80,320),'30 seconds. One simple story.',font=font(30),fill='#c1c9cf')
draw.text((80,560),'Play / Pause / Seek / Volume / Fullscreen',font=font(21),fill='#aeb8c2')
frame=ROOT/'.runtime/demo-frame.png';frame.parent.mkdir(exist_ok=True);im.save(frame)
cmd=[imageio_ffmpeg.get_ffmpeg_exe(),'-hide_banner','-loglevel','error','-y','-loop','1','-i',str(frame),'-f','lavfi','-i','sine=frequency=220:sample_rate=44100:duration=30','-vf',"drawbox=x=80:y=620:w=1120:h=4:color=white@0.15:t=fill,drawbox=x=80:y=620:w=1120:h=4:color=0xffd875:t=fill:enable='lt(mod(t,2),1)'",'-af','volume=0.025,afade=t=in:d=2,afade=t=out:st=28:d=2','-t','30','-r','24','-c:v','libx264','-preset','fast','-pix_fmt','yuv420p','-c:a','aac','-movflags','+faststart',str(public/'media/demo.mp4')]
subprocess.run(cmd,check=True)
print('Generated 8 original posters and one original 30-second MP4.')
