"""Render the shared Markdown source with MuPDF Story; no Office dependency."""
from pathlib import Path
from html import escape
import json
import re
import pymupdf
from PIL import Image, ImageOps, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
NAME = 'K24DTCN115_NguyenDucAnh_BaoCaoCuoiKy_DatLichSuaChuaXe'
WORK = ROOT / '.work'
WORK.mkdir(exist_ok=True)
PAGE = pymupdf.Rect(0, 0, 595.276, 841.89)
AREA = pymupdf.Rect(63, 53, 538, 788)
CSS = '''
@font-face {font-family: report; src: url(times.ttf);}
@font-face {font-family: report; src: url(timesbd.ttf); font-weight: bold;}
@font-face {font-family: report; src: url(timesi.ttf); font-style: italic;}
body {font-family:report; font-size:11.3pt; line-height:1.16; color:#172f43; margin:0;}
h1 {font-size:16pt; color:#17324d; margin:0 0 11pt;}
h2 {font-size:13pt; color:#17324d; margin:5pt 0 10pt;}
p {margin:0 0 8pt; text-align:justify;}
table {border-collapse:collapse; width:100%; font-size:10pt; margin:5pt 0 10pt;}
td,th {padding:5pt; border:0.4pt solid #bac8d4; vertical-align:top;}
th {background-color:#17324d; color:white; text-align:left;}
.alt td {background-color:#f1f5f8;}
.figure {text-align:center; margin:5pt 0 3pt;}
.caption {text-align:center; font-style:italic; font-size:10pt; margin-bottom:10pt;}
.code {font-family:monospace; font-size:8.7pt; line-height:1.05; background-color:#f1f5f8; padding:6pt; white-space:pre-wrap;}
.toc {font-size:10pt; line-height:1.07; margin-bottom:3pt; text-align:left;}
.cover {text-align:center;}
.refs p {font-size:10pt; line-height:1.07;}
'''


def page_html(page, index, pages):
    if index==0:
        return '''<div class="cover"><p style="text-align:center;font-weight:bold">HỌC VIỆN CÔNG NGHỆ BƯU CHÍNH VIỄN THÔNG</p>
<p style="text-align:center">KHOA CÔNG NGHỆ THÔNG TIN</p><p style="margin-top:65pt;text-align:center;font-size:25pt;font-weight:bold;color:#17324d">BÁO CÁO CUỐI KỲ</p>
<p style="text-align:center;font-size:16pt">KIẾN TRÚC VÀ THIẾT KẾ PHẦN MỀM</p>
<p style="margin-top:55pt;text-align:center;font-size:26pt;font-weight:bold;color:#087e8b">HỆ THỐNG ĐẶT LỊCH<br>SỬA CHỮA XE</p>
<p style="text-align:center;font-style:italic">Thiết kế Backend và Frontend</p>
<p style="margin-top:55pt;text-align:center">Nhóm thực hiện: 04 thành viên</p>
<p style="text-align:center">Phụ trách tổng hợp: Nguyễn Đức Anh</p><p style="text-align:center">Mã sinh viên: K24DTCN115</p>
<p style="text-align:center">Giảng viên: ThS. Lâm Duy Quý</p><p style="margin-top:80pt;text-align:center">Hà Nội, tháng 11 năm 2026</p></div>'''
    lines=page.strip().splitlines();out=[];i=0
    while i<len(lines):
        line=lines[i].strip()
        if not line:i+=1;continue
        if line=='{{TOC}}':
            for pn,source in enumerate(pages):
                if pn<2:continue
                for heading in re.findall(r'^#{1,2} (.+)$',source,re.M):
                    if heading=='Cơ sở xây dựng báo cáo':continue
                    out.append(f'<p class="toc">{escape(heading)} <b> · {pn+1}</b></p>')
        elif line.startswith('# '):out.append('<h1>'+escape(line[2:])+'</h1>')
        elif line.startswith('## '):out.append('<h2>'+escape(line[3:])+'</h2>')
        elif line.startswith('!['):
            caption,path=re.match(r'!\[(.*?)\]\((.*?)\)',line).groups()
            width=280 if 'mobile' in path else 450
            out.append(f'<p class="figure"><img src="{path}" width="{width}"></p><p class="caption">{escape(caption)}</p>')
        elif line.startswith('|'):
            rows=[]
            while i<len(lines) and lines[i].strip().startswith('|'):
                cells=[x.strip() for x in lines[i].strip().strip('|').split('|')]
                if not all(re.fullmatch(r'[:\-\s]+',x) for x in cells):rows.append(cells)
                i+=1
            out.append('<table>')
            for ri,row in enumerate(rows):
                tag='th' if ri==0 else 'td'
                out.append('<tr'+(' class="alt"' if ri%2 else '')+'>')
                for text in row:
                    escaped=escape(text).replace('/', '/\u200b').replace('_','_\u200b')
                    out.append(f'<{tag}>{escaped}</{tag}>')
                out.append('</tr>')
            out.append('</table>');continue
        elif line.startswith('```'):
            code=[];i+=1
            while i<len(lines) and not lines[i].strip().startswith('```'):code.append(lines[i]);i+=1
            out.append('<pre class="code">'+escape('\n'.join(code))+'</pre>')
        else:
            txt=escape(line)
            if 'https://' in txt:txt=txt.replace('/','/\u200b').replace('-','-\u200b')
            out.append('<p>'+txt+'</p>')
        i+=1
    html=''.join(out)
    return '<div class="refs">'+html+'</div>' if index==len(pages)-1 else html


def build():
    pages=(ROOT/'BaoCao.md').read_text(encoding='utf-8').split('<!-- page -->')
    archive=pymupdf.Archive([str(ROOT),'C:/Windows/Fonts'])
    intermediate=WORK/'report-layout.pdf'
    writer=pymupdf.DocumentWriter(str(intermediate))
    layout=[]
    for index,page in enumerate(pages):
        html=page_html(page,index,pages)
        for scale in [1.0,.96,.92,.88]:
            css=CSS+f'body {{font-size:{11.3*scale}pt;}} table {{font-size:{10*scale}pt;}} td,th {{padding:{5*scale}pt;}}'
            if index==1:css+=' .toc {font-size:9.4pt;line-height:1.02;margin-bottom:2pt;}'
            story=pymupdf.Story(html=html,user_css=css,archive=archive)
            more,filled=story.place(AREA)
            if not more:break
        if more:
            raise RuntimeError(f'Logical page {index+1} overflows even after compact layout; edit the page.')
        device=writer.begin_page(PAGE);story.draw(device);writer.end_page()
        layout.append({'page':index+1,'scale':scale,'bottom':filled[3]})
    writer.close()
    doc=pymupdf.open(intermediate)
    for index,page in enumerate(doc):
        if index:
            page.insert_font(fontname='ReportFont',fontfile='C:/Windows/Fonts/times.ttf')
            page.insert_text((63,31),'KIẾN TRÚC VÀ THIẾT KẾ PHẦN MỀM  |  HỆ THỐNG ĐẶT LỊCH SỬA CHỮA XE',fontname='ReportFont',fontsize=7,color=(.34,.42,.49))
            page.insert_text((63,816),f'Nhóm thực hiện · 04 thành viên                                                   {index+1}',fontname='ReportFont',fontsize=9,color=(.34,.42,.49))
    doc.set_metadata({'title':'Hệ thống đặt lịch sửa chữa xe — Báo cáo cuối kỳ','author':'Nhóm 4 thành viên; Nguyễn Đức Anh phụ trách tổng hợp','subject':'Thiết kế Backend và Frontend'})
    toc=[]
    for index,page in enumerate(pages):
        if index<2:continue
        for hashes,title in re.findall(r'^(#{1,2}) (.+)$',page,re.M):toc.append([len(hashes),title,index+1])
    doc.set_toc(toc)
    target=ROOT/(NAME+'.pdf');doc.save(target,garbage=4,deflate=True);doc.close()
    (WORK/'layout.json').write_text(json.dumps(layout,indent=2),encoding='utf-8')
    render=WORK/'render';render.mkdir(exist_ok=True)
    doc=pymupdf.open(target)
    for i,page in enumerate(doc):page.get_pixmap(matrix=pymupdf.Matrix(1.4,1.4)).save(render/f'page-{i+1:02}.png')
    for start in range(0,len(doc),16):
        count=min(16,len(doc)-start);sheet=Image.new('RGB',(1000,385*((count+3)//4)),'#dce3ea');draw=ImageDraw.Draw(sheet)
        for local in range(count):
            thumb=ImageOps.pad(Image.open(render/f'page-{start+local+1:02}.png'),(250,355),color='white')
            x,y=(local%4)*250,(local//4)*385;sheet.paste(thumb,(x,y));draw.text((x+12,y+358),str(start+local+1),fill='black')
        sheet.save(render/f'contact-{start//16+1}.png')
    assert len(doc)==len(pages)
    alltext='\n'.join(p.get_text() for p in doc).replace('\u00a0',' ').replace('\u200b','')
    for term in ['Nguyễn Đức Anh','TC18','Factory Method','CHƯƠNG 5','BR10']:
        assert term in alltext,term
    (WORK/'pdf-text.txt').write_text(alltext,encoding='utf-8')
    print(f'PDF verified: {len(doc)} pages; {len(doc.get_toc())} bookmarks; all {len(doc)} pages rendered.')


if __name__=='__main__':build()
