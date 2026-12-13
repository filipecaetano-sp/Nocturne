from PIL import Image, ImageDraw, ImageFont, ImageFilter
from pathlib import Path
import random, math
D=Path(__file__).parent/'app/src/main/res/drawable'; W,H=900,420
D.mkdir(parents=True,exist_ok=True)
random.seed(24)
stars=[(random.randrange(480,870),random.randrange(24,396),random.choice([1,1,2,2,3]),random.randrange(40,125)) for _ in range(20)]
left=[(575,166),(615,179),(660,196),(689,213),(661,210),(636,204),(610,191),(590,178)]
right=[(815,166),(775,179),(730,196),(701,213),(729,210),(754,204),(780,191),(800,178)]
def atmosphere(bright):
    img=Image.new('RGBA',(W,H)); halo=Image.new('RGBA',(W,H)); d=ImageDraw.Draw(halo)
    d.ellipse((555,94,835,290),fill=(73,137,147,36 if bright else 14))
    for p in (left,right): d.polygon(p,fill=(115,201,213,150 if bright else 47))
    img=Image.alpha_composite(img,halo.filter(ImageFilter.GaussianBlur(17)))
    d=ImageDraw.Draw(img)
    for x,y,r,a in stars:
        d.ellipse((x-r,y-r,x+r,y+r),fill=(172,206,210,int(a*(1 if bright else .47))))
    mask=Image.new('L',(W,H)); md=ImageDraw.Draw(mask)
    for p in (left,right): md.polygon(p,fill=255)
    eyes=Image.new('RGBA',(W,H)); ed=ImageDraw.Draw(eyes)
    for y in range(160,220):
        t=max(0,min(1,(y-166)/49)); c=tuple(round(a+(b-a)*t) for a,b in zip((218,235,234),(108,159,168)))
        ed.line((0,y,W,y),fill=(*c,255),width=1)
    mask=mask.point(lambda v:int(v*(.96 if bright else .48)))
    eyes.putalpha(mask); img=Image.alpha_composite(img,eyes)
    return img
for name,b in [('dim',False),('bright',True)]: atmosphere(b).save(D/f'atmosphere_{name}.png',optimize=True)
base=Image.new('RGBA',(W,H)); px=base.load()
for x in range(W):
    t=x/(W-1); c=tuple(round(a+(b-a)*t) for a,b in zip((9,16,20),(16,32,37)))
    for y in range(H): px[x,y]=(*c,255)
base=Image.alpha_composite(base,atmosphere(True)); d=ImageDraw.Draw(base)
font='/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'; light='/usr/share/fonts/truetype/dejavu/DejaVuSans-ExtraLight.ttf'
if not Path(light).exists(): light=font
d.text((40,76),'20:29',font=ImageFont.truetype(light,155),fill='#E3E7E6')
d.text((45,256),'DOMINGO, 13 DE DEZEMBRO',font=ImageFont.truetype(font,25),fill='#B4C5C7')
d.line((45,304,325,304),fill='#526F76',width=2)
d.text((45,323),'N O C T U R N E',font=ImageFont.truetype(font,17),fill='#91A8AB')
mask=Image.new('L',(W,H)); ImageDraw.Draw(mask).rounded_rectangle((0,0,W-1,H-1),radius=54,fill=255); base.putalpha(mask); base.save(D/'preview.png',optimize=True)

# Preserve aspect ratio when artwork is placed in a dedicated widget area.
for name in ('dim','bright'):
    with Image.open(D/f'atmosphere_{name}.png') as source:
        source.crop((460,0,900,420)).save(D/f'eyes_{name}.png',optimize=True)
