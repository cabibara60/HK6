from PIL import Image,ImageDraw,ImageFont
from pathlib import Path
from math import atan2,cos,sin,hypot
root=Path(__file__).parent
im=Image.new('RGB',(1690,825),'white'); dr=ImageDraw.Draw(im)
def font(sz=39,style=''):
 return ImageFont.truetype('C:/Windows/Fonts/times'+style+'.ttf',sz)
ink='#202020'
def label(x,y,t,sz=38,style=''):
 dr.multiline_text((x,y),t,font=font(sz,style),fill=ink,anchor='mm',align='center',spacing=2)
def actor(x,y,t):
 dr.ellipse((x-25,y-80,x+25,y-30),outline=ink,width=4)
 for line in [[(x,y-30),(x,y+37)],[(x-40,y-6),(x+40,y-6)],[(x,y+37),(x-34,y+76)],[(x,y+37),(x+34,y+76)]]: dr.line(line,fill=ink,width=4)
 label(x,y+110,t)
def oval(x,y,rx,ry,t): 
 dr.ellipse((x-rx,y-ry,x+rx,y+ry),fill='white',outline=ink,width=4);label(x,y,t,39)
def assoc(a,b): dr.line([a,b],fill=ink,width=4)
def include(x1,y,x2):
 for x in range(x1,x2-8,17):dr.line((x,y,min(x+10,x2-8),y),fill=ink,width=3)
 dr.line([(x2-18,y-10),(x2,y),(x2-18,y+10)],fill=ink,width=3)
 label((x1+x2)//2,y-30,'«include»',32,'i')
dr.rectangle((260,25,1665,800),outline=ink,width=4)
label(960,73,'Quản lý danh sách tour',45,'bd')
actor(120,210,'Khách hàng');actor(120,565,'Nhân viên')
assoc((163,205),(385,221));assoc((162,550),(438,273));assoc((162,556),(385,578))
oval(615,220,230,67,'Xem danh sách tour')
oval(615,578,230,67,'Cập nhật tour')
oval(1310,220,300,67,'Tra cứu thông tin tour')
oval(1310,578,300,85,'Kiểm tra thông tin\ntrước khi lưu')
include(846,220,1010);include(846,578,1010)
im.save(root/'catalog.png',dpi=(260,260))
