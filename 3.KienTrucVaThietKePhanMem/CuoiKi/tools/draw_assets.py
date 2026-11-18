"""Generate editable SVG diagrams and matching PNGs for the design report."""
from pathlib import Path
from html import escape
import math
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'assets'
OUT.mkdir(exist_ok=True)
INK, BLUE, TEAL = '#17324D', '#245E93', '#087E8B'
LIGHT, GRAY, BORDER = '#F1F6FA', '#586C7D', '#B9C9D5'


class Canvas:
    def __init__(self, name, height=1000, width=1500):
        self.name, self.width, self.height = name, width, height
        self.im = Image.new('RGB', (width, height), 'white')
        self.d = ImageDraw.Draw(self.im)
        self.svg = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" viewBox="0 0 {width} {height}">', '<rect width="100%" height="100%" fill="white"/>']

    def rect(self, x, y, w, h, fill=LIGHT, stroke=BORDER, radius=14):
        self.d.rounded_rectangle((x,y,x+w,y+h), radius, fill, stroke, 2)
        self.svg.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{radius}" fill="{fill}" stroke="{stroke}" stroke-width="2"/>')

    def ellipse(self, x,y,w,h, fill=LIGHT):
        self.d.ellipse((x,y,x+w,y+h), fill, BLUE, 2)
        self.svg.append(f'<ellipse cx="{x+w/2}" cy="{y+h/2}" rx="{w/2}" ry="{h/2}" fill="{fill}" stroke="{BLUE}" stroke-width="2"/>')

    def text(self,x,y,text,size=30,color=INK,bold=False,center=False):
        font = ImageFont.truetype('C:/Windows/Fonts/arialbd.ttf' if bold else 'C:/Windows/Fonts/arial.ttf', size)
        for i,line in enumerate(text.split('\n')):
            yy=y+i*(size+10)
            xx=x-self.d.textlength(line,font=font)/2 if center else x
            self.d.text((xx,yy),line,font=font,fill=color)
            self.svg.append(f'<text x="{x if center else xx}" y="{yy+size}" font-family="Arial, sans-serif" font-size="{size}" font-weight="{700 if bold else 400}" fill="{color}" text-anchor="{"middle" if center else "start"}">{escape(line)}</text>')

    def line(self,points,color=GRAY,arrow=False,dashed=False):
        for a,b in zip(points,points[1:]):
            if dashed:
                dist=math.dist(a,b)
                for pos in range(0,int(dist),18):
                    lo,hi=pos/dist,min(pos+9,dist)/dist
                    p=(a[0]+(b[0]-a[0])*lo,a[1]+(b[1]-a[1])*lo)
                    q=(a[0]+(b[0]-a[0])*hi,a[1]+(b[1]-a[1])*hi)
                    self.d.line((p,q),fill=color,width=3)
            else:
                self.d.line((a,b),fill=color,width=3)
        coords=' '.join(f'{x},{y}' for x,y in points)
        dash='stroke-dasharray="9,9"' if dashed else ''
        self.svg.append(f'<polyline points="{coords}" fill="none" stroke="{color}" stroke-width="3" {dash}/>')
        if arrow:
            (x0,y0),(x,y)=points[-2:]
            angle=math.atan2(y-y0,x-x0)
            tri=[(x,y),(x-17*math.cos(angle-.5),y-17*math.sin(angle-.5)),(x-17*math.cos(angle+.5),y-17*math.sin(angle+.5))]
            self.d.polygon(tri,fill=color)
            self.svg.append(f'<polygon points="{" ".join(f"{a},{b}" for a,b in tri)}" fill="{color}"/>')

    def box(self,x,y,w,h,title,body='',fill=LIGHT):
        self.rect(x,y,w,h,fill)
        self.text(x+w/2,y+15,title,31,BLUE,True,True)
        if body:
            self.line([(x+12,y+58),(x+w-12,y+58)],BORDER)
            self.text(x+20,y+73,body,28)

    def save(self):
        self.im.save(OUT/(self.name+'.png'))
        (OUT/(self.name+'.svg')).write_text('\n'.join(self.svg+['</svg>']),encoding='utf-8')


def usecase():
    c=Canvas('01_usecase',1020)
    c.rect(320,30,870,950,'#FFFFFF')
    c.text(755,45,'HỆ THỐNG ĐẶT LỊCH SỬA CHỮA XE',32,BLUE,True,True)
    groups=[('Khách hàng',180,['Quản lý xe','Đặt / đổi / hủy lịch','Xem tiến độ']),('Lễ tân',480,['Xác nhận / tiếp nhận','Phân công / gia hạn','Bàn giao xe']),('Kỹ thuật viên',780,['Xem việc được giao','Cập nhật sửa chữa'])]
    for actor,y,uses in groups:
        c.ellipse(105,y-22,55,55,'#FFFFFF')
        c.line([(132,y+33),(132,y+100)]);c.line([(92,y+60),(172,y+60)])
        c.line([(132,y+100),(96,y+145)]);c.line([(132,y+100),(168,y+145)])
        c.text(132,y+153,actor,28,center=True)
        for j,use in enumerate(uses):
            yy=y-45+j*90
            c.ellipse(390,yy,530,70)
            c.text(655,yy+17,use,29,center=True)
            c.line([(185,y+64),(390,yy+35)])
    c.ellipse(1320,365,55,55,'#FFFFFF');c.line([(1347,420),(1347,487)])
    c.line([(1307,447),(1387,447)]);c.line([(1347,487),(1310,530)]);c.line([(1347,487),(1384,530)])
    c.text(1347,544,'Quản trị viên',27,center=True)
    c.ellipse(940,610,220,100);c.text(1050,632,'Quản trị\ndanh mục',26,center=True)
    c.ellipse(940,750,220,100);c.text(1050,772,'Xem\nthống kê',26,center=True)
    c.line([(1305,450),(1160,660)]);c.line([(1305,450),(1160,800)])
    c.save()


def components():
    c=Canvas('02_components',1070)
    c.box(60,30,1380,160,'FRONTEND · React / TypeScript','Khách hàng       |       Lễ tân       |       Kỹ thuật viên       |       Quản trị viên')
    c.line([(750,190),(750,275)],arrow=True);c.text(780,210,'HTTPS · REST / JSON',29)
    c.rect(35,275,1430,650,'#FFFFFF');c.text(65,290,'BACKEND · một ứng dụng, các module phân lớp',32,BLUE,True)
    c.box(65,355,1370,115,'API / Security','Controller · DTO · phiên · kiểm tra vai trò · xử lý lỗi')
    for x,title,body in [(65,'Identity / Vehicle','AuthService\nVehicleService'),(535,'Appointment','AppointmentService\nĐiều phối transaction'),(1005,'Catalog','CatalogService\nGiá / thời lượng')]:
        c.box(x,525,430,170,title,body)
    c.line([(750,470),(750,525)],arrow=True)
    c.line([(535,610),(495,610)],arrow=True);c.line([(965,610),(1005,610)],arrow=True)
    c.box(65,755,660,130,'Scheduling / Workforce','AvailabilityQuery · AssignmentService')
    c.box(775,755,660,130,'Persistence','Repository · truy vấn có tham số')
    c.line([(680,695),(680,755)],arrow=True);c.line([(830,695),(830,755)],arrow=True)
    c.line([(725,820),(775,820)],arrow=True)
    c.box(430,955,640,90,'MySQL / InnoDB')
    c.line([(1100,885),(1100,1000),(1070,1000)],arrow=True)
    c.save()


def classes():
    c=Canvas('03_classes',1070)
    nodes=[(40,40,480,170,'AppointmentController','+ create(dto)\n+ reschedule(id, dto)'),(40,290,480,245,'«interface»','AppointmentService\n+ create(command)\n+ cancel(id, version)\n+ transition(id, action)'),(620,290,830,245,'AppointmentServiceImpl','- vehicleRepository\n- appointmentRepository\n- baySlotRepository\n+ create(command)'),(40,650,430,200,'VehicleRepository','+ findOwned(id, customer)\n+ lockById(id)'),(535,650,430,200,'AppointmentRepository','+ findOwned(id, customer)\n+ lockById(id)\n+ save(appointment)'),(1030,650,430,200,'BaySlotRepository','+ lockOrdered(slotIds)\n+ findAvailable(...)')]
    for n in nodes:c.box(*n)
    c.line([(280,210),(280,290)],arrow=True)
    c.line([(620,410),(520,410)],arrow=True,dashed=True);c.text(555,350,'implements',23,center=True)
    for x in [255,750,1245]:c.line([(1035,535),(1035,590),(x,590),(x,650)],arrow=True)
    c.box(380,920,750,115,'Appointment / AppointmentDraft','Entity lưu trữ / dữ liệu yêu cầu đã chuẩn hóa')
    c.line([(750,850),(750,920)],arrow=True)
    c.save()


def sequence():
    c=Canvas('04_sequence',1220)
    xs=[150,470,850,1300]
    for x,t in zip(xs,['Khách / FE','Controller','Service','MySQL']):
        c.box(x-130,20,260,75,t)
        c.line([(x,95),(x,1160)],dashed=True)
    steps=[(0,1,160,'1. POST + khóa yêu cầu'),(1,2,260,'2. DTO + actor'),(2,3,365,'3. BEGIN; khóa xe / ô'),(3,2,465,'4. Đọc trạng thái mới nhất')]
    for a,b,y,t in steps:
        c.line([(xs[a],y),(xs[b],y)],arrow=True,dashed=(a>b));c.text((xs[a]+xs[b])/2,y-50,t,27,center=True)
    c.rect(25,530,1440,535,'#FFFFFF',BORDER,0);c.text(45,542,'alt',29,BLUE,True)
    c.text(175,545,'[đủ ô và quyền hợp lệ]',29,TEAL,True)
    for a,b,y,t in [(2,3,640,'5. INSERT lịch / history; gán ô'),(2,3,730,'6. COMMIT'),(2,0,810,'7. 201 · mã hẹn · PENDING')]:
        c.line([(xs[a],y),(xs[b],y)],arrow=True);c.text((xs[a]+xs[b])/2,y-43,t,27,center=True)
    c.line([(25,855),(1465,855)],dashed=True);c.text(175,870,'[ô đã bị chiếm]',29,'#B45309',True)
    c.line([(850,965),(1300,965)],arrow=True);c.text(1075,920,'ROLLBACK',29,center=True)
    c.line([(850,1035),(150,1035)],arrow=True);c.text(500,987,'409 SLOT_UNAVAILABLE',28,center=True)
    c.text(750,1120,'Chỉ trả thành công sau COMMIT. Mất phản hồi: thử lại cùng khóa.',29,center=True)
    c.save()


def states():
    c=Canvas('05_states',920)
    pos={'PENDING':(80,120),'CONFIRMED':(570,120),'CHECKED_IN':(1060,120),'IN_PROGRESS':(1060,410),'READY':(570,410),'COMPLETED':(80,410),'REJECTED':(80,720),'CANCELLED':(570,720),'NO_SHOW':(1060,720)}
    for n,(x,y) in pos.items():c.box(x,y,350,90,n,fill='#E8F5F1' if n in ['READY','COMPLETED'] else LIGHT)
    for a,b,pts in [('PENDING','CONFIRMED',[(430,165),(570,165)]),('CONFIRMED','CHECKED_IN',[(920,165),(1060,165)]),('CHECKED_IN','IN_PROGRESS',[(1235,210),(1235,410)]),('IN_PROGRESS','READY',[(1060,455),(920,455)]),('READY','COMPLETED',[(570,455),(430,455)])]:c.line(pts,arrow=True)
    c.line([(80,180),(45,180),(45,765),(80,765)],arrow=True)
    c.line([(255,210),(255,280),(510,280),(510,650),(745,650),(745,720)],arrow=True)
    c.line([(745,210),(745,280),(510,280)],arrow=False)
    c.line([(920,180),(990,180),(990,650),(1235,650),(1235,720)],arrow=True)
    # Crossing without a junction: leave a short gap in the cancellation path.
    c.rect(505,446,10,18,'#FFFFFF','#FFFFFF',0)
    c.line([(570,455),(430,455)],arrow=True)
    c.text(500,95,'xác nhận',24,center=True);c.text(990,95,'nhận xe',24,center=True)
    c.text(1260,285,'bắt đầu',24);c.text(500,510,'bàn giao',24,center=True)
    c.text(990,510,'xong sửa',24,center=True)
    c.text(255,665,'từ chối',25,center=True);c.text(745,665,'hủy',25,center=True);c.text(1235,665,'vắng mặt',25,center=True)
    c.text(750,35,'VÒNG ĐỜI LỊCH HẸN',35,BLUE,True,True)
    c.text(750,855,'Mỗi lệnh kiểm tra trạng thái hiện tại, vai trò và expectedVersion.',29,center=True)
    c.save()


def erd():
    c=Canvas('06_erd',1150)
    items=[(40,30,390,165,'app_user','PK id\nemail, active'),(40,330,390,165,'vehicle','PK id; FK customer_id\nplate_normalized'),(550,330,430,245,'appointment','PK id; FK vehicle_id\nFK customer_id, bay_id\nFK technician_id (null)\nstart_at, end_at, status'),(1050,30,410,165,'service','PK id\nprice, duration_minutes'),(1050,330,410,200,'appointment_service','PK/FK appointment_id\nPK/FK service_id\nprice/name snapshot'),(40,740,390,175,'bay','PK id\ncode, active'),(550,740,430,175,'bay_slot','PK id; FK bay_id\nFK appointment_id (null)\nstart_at, is_open'),(1050,740,410,175,'technician_slot','PK id; FK technician_id\nFK appointment_id (null)\nstart_at, is_open'),(550,1000,910,115,'appointment_history','PK id; FK appointment_id, actor_id; action; detail')]
    for n in items:
        if n[4] in ['bay_slot','technician_slot']:
            n=(*n[:3],195,*n[4:])
        c.box(*n)
    c.line([(235,195),(235,330)],arrow=True);c.text(255,250,'1 : N',28)
    c.line([(430,415),(550,415)],arrow=True);c.text(490,370,'1 : N',25,center=True)
    c.line([(430,110),(765,110),(765,330)],arrow=True);c.text(600,65,'khách 1 : N',25,center=True)
    c.line([(1255,195),(1255,330)],arrow=True);c.text(1280,250,'1 : N',28)
    c.line([(980,425),(1050,425)],arrow=True);c.text(1015,375,'1:N',23,center=True)
    c.line([(765,575),(765,740)],arrow=True);c.text(790,645,'0..1 : N',26)
    c.line([(980,530),(1255,600),(1255,740)],arrow=True);c.text(1290,645,'0..1:N',25)
    c.line([(430,825),(550,825)],arrow=True);c.text(490,775,'1 : N',25,center=True)
    c.line([(980,565),(1010,565),(1010,965),(750,965),(750,1000)],arrow=True)
    c.text(150,990,'PK: khóa chính\nFK: khóa ngoại',27)
    c.save()


def customer():
    c=Canvas('07_customer_ui',1000)
    c.rect(20,15,1460,970,'#F5F8FB');c.rect(20,15,1460,100,INK,INK)
    c.text(60,42,'GARA / ĐẶT LỊCH',34,'#FFFFFF',True);c.text(920,47,'Dịch vụ     Lịch của tôi     Hồ sơ',27,'#FFFFFF')
    c.text(65,150,'Đặt lịch sửa chữa xe',45,INK,True);c.text(65,215,'1  Xe & dịch vụ     →     2  Ngày giờ     →     3  Xác nhận',29,TEAL)
    c.rect(55,280,880,650,'#FFFFFF');c.rect(970,280,460,650,'#FFFFFF')
    c.text(85,305,'Xe của bạn',30,bold=True);c.rect(85,355,820,72,'#FFFFFF');c.text(110,372,'Toyota Vios  •  30A-123.45',30)
    c.text(85,455,'Dịch vụ đã chọn',30,bold=True);c.text(105,510,'✓  Kiểm tra phanh      30 phút      250.000 đ',30);c.text(105,563,'✓  Thay dầu máy          30 phút      400.000 đ',30)
    c.text(85,635,'Thứ Sáu, 20/11/2026',31,bold=True)
    for i,t in enumerate(['08:00','09:00','10:00','13:00']):
        x=85+i*207;c.rect(x,700,180,75,TEAL if i==1 else '#FFFFFF');c.text(x+90,720,t,29,'#FFFFFF' if i==1 else INK,center=True)
    c.text(85,815,'Giờ trống được kiểm tra lại khi xác nhận.',28,GRAY)
    c.text(1000,315,'Thông tin lịch hẹn',32,bold=True);c.text(1000,390,'20/11/2026\n09:00 – 10:00\n\n2 dịch vụ · 60 phút',30)
    c.text(1000,620,'Tổng dự kiến',29,GRAY);c.text(1000,665,'650.000 đ',42,TEAL,True)
    c.rect(1000,760,400,85,TEAL,TEAL);c.text(1200,783,'Xác nhận đặt lịch',30,'#FFFFFF',True,True)
    c.text(1000,865,'Thanh toán tại gara',26,GRAY)
    c.save()


def reception():
    c=Canvas('08_reception_ui',1050)
    c.rect(15,15,1470,1015,'#F5F8FB');c.rect(15,15,260,1015,INK,INK)
    c.text(45,50,'GARA',40,'#FFFFFF',True);c.text(45,135,'LỄ TÂN',28,'#B8D8EF')
    for i,t in enumerate(['Lịch hôm nay','Lịch hẹn','Khách hàng','Kỹ thuật viên']):c.text(45,235+i*85,t,29,'#FFFFFF')
    c.text(315,55,'Lịch điều phối',44,bold=True);c.text(315,125,'20/11/2026    |    Tất cả trạng thái',30,GRAY)
    c.rect(315,210,1125,740,'#FFFFFF')
    for i,t in enumerate(['Giờ','Khoang 1','Khoang 2','Khoang 3','Khoang 4']):c.text(340+i*220,240,t,27,bold=True)
    for i,t in enumerate(['08:00','08:30','09:00','09:30','10:00']):
        y=330+i*115;c.text(340,y,t,26,GRAY);c.line([(445,y-15),(1410,y-15)],BORDER)
    cards=[(545,320,'LH-0098','30A-456.78','Đã xác nhận','#E8F1FA'),(765,550,'LH-0101','30A-123.45','Chờ xác nhận','#FFF3D9'),(985,320,'LH-0099','30G-234.56','Đang sửa','#E0F3EC')]
    for x,y,code,plate,state,fill in cards:
        c.rect(x,y,210,200,fill);c.text(x+12,y+14,code,27,bold=True);c.text(x+12,y+63,plate,25);c.text(x+12,y+116,state,23)
    c.text(315,980,'Chọn một lịch để xác nhận, phân công hoặc tiếp nhận xe.',28,GRAY)
    c.save()


def mobile():
    c=Canvas('09_mobile_ui',1120,950)
    c.rect(160,15,630,1090,'#F7FAFC',INK,30)
    c.rect(160,15,630,100,INK,INK,28);c.text(475,43,'‹  Chi tiết lịch hẹn',34,'#FFFFFF',True,True)
    c.text(200,145,'LH-20261120-0101',35,bold=True)
    c.rect(200,210,310,60,'#FFF3D9');c.text(355,225,'Chờ xác nhận',28,'#855600',True,True)
    c.text(200,305,'20/11/2026 · 09:00–10:00',30,bold=True);c.text(200,360,'Toyota Vios · 30A-123.45',29,GRAY)
    c.line([(200,420),(750,420)],BORDER)
    c.text(200,450,'Dịch vụ',30,bold=True);c.text(200,505,'Kiểm tra phanh          250.000 đ\nThay dầu máy              400.000 đ',28)
    c.text(200,620,'Tổng dự kiến',28,GRAY);c.text(650,620,'650.000 đ',32,TEAL,True,True)
    c.text(200,710,'Tiến độ',30,bold=True)
    c.ellipse(205,770,24,24,'#087E8B');c.text(250,760,'Đã gửi yêu cầu đặt lịch',28)
    c.text(250,807,'Đang chờ gara xác nhận',26,GRAY)
    c.rect(200,895,255,80,'#FFFFFF',TEAL);c.text(327,918,'Đổi lịch',29,TEAL,True,True)
    c.rect(485,895,265,80,'#FFFFFF');c.text(617,918,'Hủy lịch',29,GRAY,True,True)
    c.text(475,1015,'Đổi / hủy trước giờ hẹn ít nhất 2 giờ.',24,GRAY,center=True)
    c.save()


def deployment():
    c=Canvas('10_deployment',850)
    c.box(35,100,360,180,'«device» Trình duyệt','Khách / nhân viên\nReact chạy trên client')
    c.box(570,100,410,180,'«node» Web / Proxy','HTTPS · tệp FE\n/api → Backend')
    c.box(570,480,410,180,'«node» Java Backend','Spring · API / Service\nKiểm tra quyền / lịch')
    c.box(1120,480,345,180,'«database»','MySQL / InnoDB\nMạng nội bộ')
    c.line([(395,190),(570,190)],arrow=True);c.text(485,130,'HTTPS',27,center=True)
    c.line([(775,280),(775,480)],arrow=True);c.text(810,355,'REST',29)
    c.line([(980,570),(1120,570)],arrow=True);c.text(1050,510,'JDBC',26,center=True)
    c.rect(520,420,965,300,'#FFFFFF',BORDER,0)
    # Redraw the enclosed nodes above the boundary fill.
    c.box(570,480,410,180,'«node» Java Backend','Spring · API / Service\nKiểm tra quyền / lịch')
    c.box(1120,480,345,180,'«database»','MySQL / InnoDB\nMạng nội bộ')
    c.line([(980,570),(1120,570)],arrow=True);c.text(1050,510,'JDBC',26,center=True)
    c.line([(775,280),(775,480)],arrow=True);c.text(810,355,'REST',29)
    c.text(750,770,'FE và API cùng origin; DB chỉ nhận kết nối từ Backend.',30,center=True)
    c.save()


if __name__ == '__main__':
    for draw in [usecase,components,classes,sequence,states,erd,customer,reception,mobile,deployment]:
        draw()
    assert len(list(OUT.glob('*.png'))) == 10
    assert len(list(OUT.glob('*.svg'))) == 10
    print('Generated 10 PNG diagrams and 10 editable SVG sources.')
