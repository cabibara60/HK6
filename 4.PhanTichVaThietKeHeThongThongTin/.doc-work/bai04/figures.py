from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import math

HERE=Path(__file__).resolve().parent
def canvas(name, height, width=1600):
    im=Image.new('RGB',(width,height),'white'); d=ImageDraw.Draw(im)
    def label(x,y,s,sz=40,bold=False):
        f=ImageFont.truetype('C:/Windows/Fonts/'+('timesbd.ttf' if bold else 'times.ttf'),sz)
        d.multiline_text((x,y),s,font=f,anchor='mm',align='center',spacing=6,fill='black')
    def box(x,y,w,h,s,sz=40):
        d.rounded_rectangle((x-w/2,y-h/2,x+w/2,y+h/2),radius=9,fill='white',outline='black',width=3)
        label(x,y,s,sz)
    def arrow(points):
        d.line(points,fill='black',width=4)
        x,y=points[-1];u,v=points[-2];a=math.atan2(y-v,x-u)
        d.polygon([(x,y),(x-18*math.cos(a-.45),y-18*math.sin(a-.45)),(x-18*math.cos(a+.45),y-18*math.sin(a+.45))],fill='black')
    def save():im.save(HERE/(name+'.png'))
    return d,label,box,arrow,save

def create():
    def dashed(draw,x1,y1,x2,y2,head=True):
        dx=x2-x1;dy=y2-y1;dist=math.hypot(dx,dy);ux,uy=dx/dist,dy/dist
        for pos in range(0,int(dist),20):
            end=min(dist,pos+12)
            draw.line((x1+ux*pos,y1+uy*pos,x1+ux*end,y1+uy*end),fill='black',width=3)
        if head:
            angle=math.atan2(dy,dx)
            for dl in [-.42,.42]:draw.line((x2,y2,x2-22*math.cos(angle+dl),y2-22*math.sin(angle+dl)),fill='black',width=3)
    for name,main,subs in [('uc-search','Tìm kiếm phim',['Lọc phim khả dụng','Hiển thị kết quả','Chuyển trang']),('uc-watch','Xem phim',['Kiểm tra phim','Mở phiên xem','Tạm dừng / tua'])]:
        d,l,b,a,save=canvas(name,407)
        d.rectangle((210,9,1580,396),outline='black',width=3)
        l(514,50,'TRANG WEB XEM PHIM',34,True)
        d.ellipse((70,111,121,162),outline='black',width=3)
        for segment in [(96,162,96,227),(48,187,144,187),(96,227,58,281),(96,227,134,281),(144,187,335,194)]:d.line(segment,fill='black',width=3)
        l(105,323,'Người dùng',33)
        d.ellipse((335,138,733,250),outline='black',width=3);l(535,194,main,44,True)
        for y,txt in zip((77,197,323),subs):
            d.ellipse((1060,y-48,1535,y+48),outline='black',width=3);l(1298,y,txt,38)
        for sy,ey,tag,reverse in [(163,77,'«include»',False),(194,197,'«include»',False),(225,323,'«extend»',True)]:
            if reverse:dashed(d,1060,ey,708,sy)
            else:dashed(d,718,sy,1060,ey)
            l(890,(sy+ey)//2-28,tag,34)
        save()
    def sequence(name,objects,messages):
        height=133+len(messages)*68
        d,l,b,a,save=canvas(name,height)
        cols=[159,478,799,1120,1441]
        for x,title in zip(cols,objects):
            b(x,52,292,89,title,32)
            dashed(d,x,97,x,height-13,False)
        for i,(source,dest,title,reply) in enumerate(messages):
            x1,x2=cols[source],cols[dest];y=149+i*68
            if reply:dashed(d,x1,y,x2,y)
            else:a([(x1,y),(x2,y)])
            l((x1+x2)//2,y-24,title,30)
        save()
    sequence('seq-search',['«actor»\nNgười dùng','«boundary»\nMàn hình tìm','«control»\nXử lý tìm kiếm','«entity»\nThể loại','«entity»\nPhim'],[
        (0,1,'1. Nhập điều kiện',False),(1,2,'2. Gửi tiêu chí',False),(2,3,'3. Kiểm tra thể loại',False),
        (3,2,'4. Thể loại hợp lệ',True),(2,4,'5. Tìm phim khả dụng theo tiêu chí',False),(4,2,'6. Các phim phù hợp',True),
        (2,1,'7. Trang kết quả',True),(1,0,'8. Hiện danh sách',True)])
    sequence('seq-watch',['«actor»\nNgười dùng','«boundary»\nMàn hình xem','«control»\nĐiều phối phiên','«entity»\nPhim','«entity»\nPhiên xem'],[
        (0,1,'1. Chọn phim',False),(1,2,'2. Yêu cầu xem',False),(2,3,'3. Kiểm tra phim',False),
        (3,2,'4. Nguồn phát',True),(2,4,'5. Tạo phiên xem',False),(4,2,'6. Phiên đã tạo',True),
        (2,1,'7. Phiên, nguồn phát',True),(1,0,'8. Hiện video',True),(0,1,'9. Phát / tạm dừng',False),
        (1,2,'10. Gửi sự kiện',False),(2,4,'11. Lưu trạng thái, vị trí phát',False)])
    d,l,b,a,save=canvas('entity',870)
    def cls(x,y,width,title,fields):
        height=69+len(fields)*50
        d.rectangle((x,y,x+width,y+height),outline='black',width=3)
        d.line((x,y+63,x+width,y+63),fill='black',width=3);l(x+width/2,y+32,title,41,True)
        font=ImageFont.truetype('C:/Windows/Fonts/times.ttf',35)
        for j,field in enumerate(fields):d.text((x+19,y+73+j*50),field,fill='black',font=font)
        return height
    left=cls(15,22,665,'Movie',['movieId: Long','title, synopsis: String','releaseYear, durationSeconds: Integer','posterUrl, mediaUrl: String','status: MovieStatus'])
    cls(975,22,610,'Genre',['genreId: Long','name, description: String','status: GenreStatus'])
    cls(704,430,881,'PlaybackSession',['sessionId: UUID','status: PlaybackStatus','positionSeconds: Integer','startedAt, endedAt: Instant','lastEventSeq, version: Long','ownerKeyHash: String'])
    d.line((680,164,975,164),fill='black',width=3);l(733,129,'0..*',35);l(920,129,'0..*',35)
    d.line([(356,22+left),(356,572),(704,572)],fill='black',width=3);l(386,22+left+34,'1',36);l(642,539,'0..*',36)
    save()
    d,l,b,a,save=canvas('ui-search',465)
    d.rounded_rectangle((8,8,1592,457),radius=8,outline='black',width=4)
    l(310,65,'TRANG WEB XEM PHIM',44,True)
    b(1070,65,890,76,'Tìm kiếm:  bình minh',40)
    d.line((10,121,1590,121),fill='black',width=3)
    b(275,187,430,78,'Thể loại: Phiêu lưu');b(680,187,310,78,'Năm: 2026')
    b(1020,187,322,78,'Áp dụng bộ lọc',36);b(1375,187,300,78,'Xóa bộ lọc',36)
    d.rectangle((60,265,1540,414),outline='black',width=3)
    b(162,339,140,110,'Ảnh\nphim',32);l(650,308,'Chạm đến bình minh',43,True)
    l(650,365,'2026  •  Phiêu lưu / Đời sống',35);b(1320,339,320,74,'Xem phim')
    save()
    d,l,b,a,save=canvas('ui-watch',480)
    d.rounded_rectangle((8,8,1592,472),radius=8,outline='black',width=4)
    b(180,58,290,65,'← Quay lại',36);l(920,58,'CHẠM ĐẾN BÌNH MINH',43,True)
    d.rectangle((62,112,1538,349),outline='black',width=3,fill='#eeeeee')
    l(800,202,'Trình phát video',44);l(320,301,'Tạm dừng     00:05 / 00:30',35)
    d.line((655,300,1445,300),fill='black',width=3);d.ellipse((780,287,806,313),fill='black')
    l(420,411,'Trạng thái phiên: Đang phát',37);l(1250,411,'2026  •  30 giây',37)
    save()
    d,l,b,a,save=canvas('components',520)
    b(232,236,385,177,'«component»\nGiao diện React',41)
    b(807,122,440,155,'«component»\nAPI tìm kiếm',41)
    b(807,367,440,155,'«component»\nAPI phiên xem',41)
    b(1380,236,350,177,'«database»\nPostgreSQL',40)
    a([(425,210),(510,210),(510,122),(587,122)]);a([(425,263),(510,263),(510,367),(587,367)])
    a([(1027,122),(1115,122),(1115,211),(1205,211)]);a([(1027,367),(1115,367),(1115,263),(1205,263)])
    l(802,481,'Hai API thuộc cùng một ứng dụng Spring Boot.',36)
    save()
    d,l,b,a,save=canvas('deploy',530)
    b(225,260,350,160,'Máy người dùng\nTrình duyệt',37)
    d.rounded_rectangle((525,30,1564,490),radius=10,outline='black',width=3)
    l(1045,77,'Máy chạy demo • Docker Compose',40,True)
    b(815,222,380,190,'web :80\nNginx • React\nvideo MP4',37)
    b(1310,216,380,150,'backend :8080\nSpring Boot',38)
    b(1310,405,380,113,'db :5432\nPostgreSQL',36)
    a([(400,249),(625,249)]);l(510,202,'HTTP',33);l(510,298,'8088',33)
    a([(1005,215),(1120,215)]);l(1064,169,'/api',31)
    a([(1310,291),(1310,348)]);l(1437,322,'JDBC',32)
    save()
    d,l,b,a,save=canvas('cfg',510)
    xs={1:64,2:218,4:418,6:618,8:818,10:1018,12:1218,14:1390,15:1538}
    yy=251; decisions={2,4,6,8,10,12}
    for i,j in zip(xs,list(xs)[1:]):
        a([(xs[i]+45,yy),(xs[j]-45,yy)])
    for i in [4,6,8]:
        x=xs[i];a([(x,yy+36),(x+62,389)]);a([(x+137,389),(x+200,yy+36)])
        b(x+100,389,75,64,str(i+1),38)
    a([(218,yy-37),(218,108)]);b(218,75,76,64,'3',38)
    a([(256,75),(1538,75),(1538,217)])
    a([(1018,yy-37),(1018,170)]);b(1018,138,76,64,'11',38)
    a([(1056,138),(1495,138),(1495,210),(1520,224)])
    a([(1218,yy+36),(1278,389)]);b(1320,389,79,64,'13',38)
    a([(1360,389),(1538,389),(1538,285)])
    for i,x in xs.items():
        if i in decisions:
            pts=[(x,yy-37),(x+45,yy),(x,yy+37),(x-45,yy)]
            d.polygon(pts,fill='white');d.line(pts+[pts[0]],fill='black',width=3);l(x,yy,str(i),36)
        else:b(x,yy,88,65,str(i),37)
    l(800,469,'Hình thoi: nút quyết định. Mũi tên: hướng thi hành.',34)
    save()
