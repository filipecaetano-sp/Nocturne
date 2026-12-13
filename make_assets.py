from PIL import Image, ImageDraw, ImageFont, ImageFilter
from pathlib import Path
import random
D=Path(__file__).parent/'app/src/main/res/drawable'; W,H=900,420
D.mkdir(parents=True,exist_ok=True)
random.seed(24)
stars=[(random.randrange(420,875),random.randrange(25,390),random.choice([1,1,2,2,3])) for _ in range(27)]
def atmosphere(bright):
    img=Image.new('RGBA',(W,H)); d=ImageDraw.Draw(img)
    glow=Image.new('RGBA',(W,H)); gd=ImageDraw.Draw(glow)
    gd.ellipse((540,55,970,405),fill=(68,126,133,48 if bright else 17)); glow=glow.filter(ImageFilter.GaussianBlur(75)); img=Image.alpha_composite(img,glow); d=ImageDraw.Draw(img)
    for x,y,r in stars:
        d.ellipse((x-r,y-r,x+r,y+r),fill=(167,205,208,110 if bright else 45))
    d.arc((555,42,850,337),202,495,fill=(119,163,170,94 if bright else 44),width=2)
    d.arc((576,63,829,316),30,146,fill=(125,173,177,52 if bright else 22),width=2)
    d.line([(575,178),(643,193),(702,224),(761,193),(829,178)],fill=(14,22,27,220),width=19,joint='curve')
    left=[(598,182),(675,205),(690,223),(657,219),(622,204)]
    right=[(806,182),(729,205),(714,223),(747,219),(782,204)]
    halo=Image.new('RGBA',(W,H)); hd=ImageDraw.Draw(halo)
    for p in (left,right): hd.polygon(p,fill=(140,217,225,150 if bright else 55))
    img=Image.alpha_composite(img,halo.filter(ImageFilter.GaussianBlur(14))); d=ImageDraw.Draw(img)
    for p in (left,right): d.polygon(p,fill=(183,221,223,207 if bright else 102))
    d.line([(702,250),(702,278)],fill=(121,160,166,96 if bright else 48),width=2)
    d.ellipse((699,282,705,288),fill=(145,188,193,140 if bright else 55))
    return img
for name,b in [('dim',False),('bright',True)]: atmosphere(b).save(D/f'atmosphere_{name}.png',optimize=True)
base=Image.new('RGBA',(W,H)); px=base.load()
for x in range(W):
    a=x/(W-1); c=tuple(round(s+(e-s)*a) for s,e in zip((10,14,19),(22,37,42)))
    for y in range(H): px[x,y]=(*c,255)
base=Image.alpha_composite(base,atmosphere(True)); d=ImageDraw.Draw(base)
font='/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'; light='/usr/share/fonts/truetype/dejavu/DejaVuSans-ExtraLight.ttf'
if not Path(light).exists(): light=font
d.text((55,83),'20:06',font=ImageFont.truetype(light,138),fill='#E3E7E6'); d.text((62,244),'dom., 13 dez.',font=ImageFont.truetype(font,35),fill='#A1B4B8'); d.text((62,315),'N O C T U R N E',font=ImageFont.truetype(font,21),fill='#809A9E')
mask=Image.new('L',(W,H)); md=ImageDraw.Draw(mask); md.rounded_rectangle((0,0,W-1,H-1),radius=63,fill=255); base.putalpha(mask); d=ImageDraw.Draw(base); d.rounded_rectangle((1,1,W-2,H-2),radius=63,outline='#374B50',width=3); base.save(D/'preview.png',optimize=True)
