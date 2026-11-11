from pathlib import Path
from math import atan2, cos, sin
from PIL import Image, ImageDraw, ImageFont

WORK = Path(__file__).resolve().parent

class Drawing:
    def __init__(self, height):
        self.im = Image.new('RGB', (1600, height), 'white')
        self.g = ImageDraw.Draw(self.im)

    def label(self, xy, text, size=40, bold=False):
        font = ImageFont.truetype('C:/Windows/Fonts/' + ('timesbd.ttf' if bold else 'times.ttf'), size)
        self.g.multiline_text(xy, text, font=font, anchor='mm', align='center', spacing=4, fill='black')

    def box(self, xy, text, size=40):
        x,y,w,h = xy
        self.g.rounded_rectangle((x-w/2,y-h/2,x+w/2,y+h/2), radius=12, outline='black', width=4)
        self.label((x,y),text,size,True)

    def line(self, points, arrow=False):
        self.g.line(points,fill='black',width=4)
        if arrow:
            a,b=points[-2:]
            t=atan2(b[1]-a[1],b[0]-a[0])
            self.g.polygon([b,*( (b[0]-20*cos(t+k),b[1]-20*sin(t+k)) for k in (-.42,.42))],fill='black')

    def save(self, name):
        self.im.save(WORK/(name+'.png'))

def create():
    g=Drawing(435)
    for x,name,fields,method in [(238,'Genre','genreId, name, status','isActive()'),(800,'Movie','movieId, title, status','isAvailable()'),(1362,'PlaybackSession','sessionId, status','applyEvent()')]:
        g.g.rectangle((x-207,96,x+207,345),outline='black',width=4)
        for y in (170,260):g.line([(x-207,y),(x+207,y)])
        g.label((x,133),name,42,True)
        g.label((x,215),fields,35);g.label((x,304),method,38)
    g.line([(445,222),(593,222)]);g.line([(1007,222),(1155,222)])
    for x,txt in [(474,'0..*'),(564,'0..*'),(1034,'1'),(1121,'0..*')]:g.label((x,191),txt,33)
    g.save('correct-classes')
    g=Drawing(350)
    for x,y,w,name in [(236,160,300,'genres'),(800,72,440,'movie_genre'),(1364,160,300,'movies'),(803,284,450,'playback_sessions')]:
        g.box((x,y,w,85),name)
    g.line([(386,155),(475,155),(475,72),(580,72)])
    g.line([(1020,72),(1125,72),(1125,155),(1214,155)])
    g.line([(1364,203),(1364,284),(1028,284)])
    for xy,txt in [((408,121),'1'),((538,35),'0..*'),((1060,35),'0..*'),((1190,120),'1'),((1399,229),'1'),((1081,245),'0..*')]:g.label(xy,txt,37)
    g.save('correct-erd')
    g=Drawing(560)
    g.g.ellipse((155,80,193,118),fill='black')
    g.line([(194,99),(660,99)],True);g.label((425,66),'e01 · Mở trang',40)
    g.box((800,100,280,90),'L · Đang tải')
    g.line([(910,55),(910,15),(1115,15),(1115,100),(940,100)],True)
    g.label((1315,58),'e05, e09, e13',39)
    targets=[(250,'R · Có kết quả','e02','e10, e14, e17, e18','e06'),(800,'N · Rỗng','e03','e11, e15','e07'),(1350,'F · Lỗi tải','e04','e12, e16, e19','e08')]
    for x,title,down,up,edit in targets:
        g.box((x,365,380,88),title)
        if x==250:
            g.line([(693,145),(693,205),(175,205),(175,321)],True)
            g.line([(320,321),(320,260),(742,260),(742,145)],True)
            g.label((405,178),down,36);g.label((498,293),up,36)
        elif x==800:
            g.line([(785,145),(785,321)],True);g.line([(857,321),(857,145)],True)
            g.label((744,217),down,31);g.label((934,236),up,32)
        else:
            g.line([(903,145),(903,179),(1420,179),(1420,321)],True)
            g.line([(1280,321),(1280,267),(1002,267),(1002,135),(940,135)],True)
            g.label((1175,153),down,36);g.label((1136,295),up,34)
        g.line([(x+80,410),(x+80,480),(x-80,480),(x-80,410)],True)
        g.label((x,521),edit+' · Sửa tiêu chí',37)
    g.save('correct-states')
