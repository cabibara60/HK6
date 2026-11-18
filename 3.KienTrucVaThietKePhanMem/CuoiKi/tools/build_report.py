"""Build the editable Word report from BaoCao.md using local assets."""
from pathlib import Path
import re
from docx import Document
from docx.shared import Cm, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT

ROOT = Path(__file__).resolve().parents[1]
NAME = 'K24DTCN115_NguyenDucAnh_BaoCaoCuoiKy_DatLichSuaChuaXe'


def shade(cell, color):
    el = OxmlElement('w:shd'); el.set(qn('w:fill'), color)
    cell._tc.get_or_add_tcPr().append(el)


def field(p, instruction):
    run = p.add_run()
    start = OxmlElement('w:fldChar'); start.set(qn('w:fldCharType'), 'begin')
    code = OxmlElement('w:instrText'); code.set(qn('xml:space'), 'preserve'); code.text = instruction
    sep = OxmlElement('w:fldChar'); sep.set(qn('w:fldCharType'), 'separate')
    result = OxmlElement('w:t'); result.text = 'Cập nhật mục lục trong Word'
    end = OxmlElement('w:fldChar'); end.set(qn('w:fldCharType'), 'end')
    for el in [start,code,sep,result,end]: run._r.append(el)


def font(style, name='Times New Roman', size=12):
    style.font.name = name; style.font.size = Pt(size)
    style._element.get_or_add_rPr().rFonts.set(qn('w:eastAsia'), name)


def add_table(doc, rows):
    count = len(rows[0])
    t = doc.add_table(rows=1, cols=count)
    t.alignment = WD_TABLE_ALIGNMENT.CENTER; t.autofit = False
    if count == 4: weights = [.11,.29,.34,.26]
    elif count == 3: weights = [.22,.40,.38]
    else: weights = [.24,.76]
    if rows[0][0].startswith('Phương thức'): weights = [.50,.12,.38]
    elif rows[0][0] == 'Mã': weights = [.10,.46,.44]
    elif rows[0][0] == 'Bảng': weights = [.21,.47,.32]
    elif rows[0][0] == 'Phương án': weights = [.22,.26,.32,.20]
    elif rows[0][0] == 'HTTP': weights = [.10,.42,.48]
    elif rows[0][0] == 'Thành viên': weights = [.21,.12,.39,.28]
    for col,weight in zip(t.columns,weights): col.width = Cm(16.5*weight)
    for i,row in enumerate(rows):
        cells = t.rows[0].cells if i == 0 else t.add_row().cells
        for j,(cell,txt) in enumerate(zip(cells,row)):
            cell.width=Cm(16.5*weights[j]); cell.vertical_alignment=WD_CELL_VERTICAL_ALIGNMENT.CENTER
            p=cell.paragraphs[0];p.paragraph_format.space_after=Pt(2);p.paragraph_format.space_before=Pt(2)
            p.paragraph_format.line_spacing=1.04
            r=p.add_run(txt);r.font.name='Times New Roman';r.font.size=Pt(10)
            if i==0:r.bold=True;r.font.color.rgb=RGBColor.from_string('FFFFFF');shade(cell,'17324D')
            elif i%2:shade(cell,'F1F5F8')
            props=cell._tc.get_or_add_tcPr(); margins=OxmlElement('w:tcMar')
            for side in ['top','left','bottom','right']:
                e=OxmlElement('w:'+side);e.set(qn('w:w'),'60');e.set(qn('w:type'),'dxa');margins.append(e)
            props.append(margins)
        trpr=t.rows[i]._tr.get_or_add_trPr()
        trpr.append(OxmlElement('w:cantSplit'))
        if i==0:trpr.append(OxmlElement('w:tblHeader'))
    doc.add_paragraph().paragraph_format.space_after=Pt(0)


def build():
    doc=Document();sec=doc.sections[0]
    sec.page_width=Cm(21);sec.page_height=Cm(29.7)
    sec.top_margin=Cm(2);sec.bottom_margin=Cm(2)
    sec.left_margin=Cm(2.5);sec.right_margin=Cm(2)
    sec.header_distance=Cm(.8);sec.footer_distance=Cm(.8)
    sec.different_first_page_header_footer=True
    normal=doc.styles['Normal'];font(normal,size=11.5)
    normal.paragraph_format.line_spacing=1.08
    normal.paragraph_format.space_after=Pt(7)
    for level,size in [(1,16),(2,13)]:
        st=doc.styles[f'Heading {level}'];font(st,size=size)
        st.font.bold=True;st.font.color.rgb=RGBColor.from_string('17324D')
        st.paragraph_format.space_before=Pt(5);st.paragraph_format.space_after=Pt(10)
        st.paragraph_format.keep_with_next=True
    for name,size in [('Title',22),('Subtitle',16),('Caption',10)]:font(doc.styles[name],size=size)
    for n in range(1,4):
        name=f'TOC {n}'
        if name not in doc.styles:doc.styles.add_style(name,1)
        font(doc.styles[name],size=9.5)
        doc.styles[name].paragraph_format.space_after=Pt(0)
        doc.styles[name].paragraph_format.line_spacing=1
        doc.styles[name].paragraph_format.keep_with_next=False
        doc.styles[name].paragraph_format.keep_together=False
    h=sec.header.paragraphs[0]
    h.add_run('KIẾN TRÚC VÀ THIẾT KẾ PHẦN MỀM  |  HỆ THỐNG ĐẶT LỊCH SỬA CHỮA XE').font.size=Pt(8)
    h.runs[0].font.color.rgb=RGBColor.from_string('586C7D')
    f=sec.footer.paragraphs[0];f.alignment=WD_ALIGN_PARAGRAPH.RIGHT
    f.add_run('Nhóm thực hiện · 04 thành viên     |     ').font.size=Pt(9)
    field(f,' PAGE ')
    doc.core_properties.title='Hệ thống đặt lịch sửa chữa xe — Báo cáo cuối kỳ'
    doc.core_properties.author='Nhóm 4 thành viên; Nguyễn Đức Anh phụ trách tổng hợp'
    doc.core_properties.subject='Kiến trúc và Thiết kế phần mềm; thiết kế Backend và Frontend'
    doc.core_properties.keywords='gara, đặt lịch, BE, FE, DI, UML'
    text=(ROOT/'BaoCao.md').read_text(encoding='utf-8')
    pages=text.split('<!-- page -->')
    for index,page in enumerate(pages):
        if index==0:
            p=doc.add_paragraph('HỌC VIỆN CÔNG NGHỆ BƯU CHÍNH VIỄN THÔNG');p.alignment=1;p.runs[0].bold=True
            p=doc.add_paragraph('KHOA CÔNG NGHỆ THÔNG TIN');p.alignment=1
            doc.add_paragraph('\n\n')
            for line,sz in [('BÁO CÁO CUỐI KỲ',24),('KIẾN TRÚC VÀ THIẾT KẾ PHẦN MỀM',16)]:
                p=doc.add_paragraph();p.alignment=1;r=p.add_run(line);r.bold=True;r.font.size=Pt(sz);r.font.color.rgb=RGBColor.from_string('17324D')
            doc.add_paragraph('\n')
            p=doc.add_paragraph();p.alignment=1;r=p.add_run('HỆ THỐNG ĐẶT LỊCH\nSỬA CHỮA XE');r.bold=True;r.font.size=Pt(25);r.font.color.rgb=RGBColor.from_string('087E8B')
            p=doc.add_paragraph('Thiết kế Backend và Frontend');p.alignment=1;p.runs[0].italic=True
            doc.add_paragraph('\n\n')
            for line in ['Nhóm thực hiện: 04 thành viên','Phụ trách tổng hợp: Nguyễn Đức Anh','Mã sinh viên: K24DTCN115','Giảng viên: ThS. Lâm Duy Quý']:
                p=doc.add_paragraph(line);p.paragraph_format.left_indent=Cm(2.7)
            doc.add_paragraph('\n\n')
            p=doc.add_paragraph('Hà Nội, tháng 11 năm 2026');p.alignment=1
            continue
        lines=page.strip().splitlines();i=0
        while i<len(lines):
            line=lines[i].strip()
            if not line:i+=1;continue
            if line=='{{TOC}}':field(doc.add_paragraph(),' TOC \\o "1-2" \\h \\z \\u ')
            elif line.startswith('# '):
                p=doc.add_paragraph(line[2:],'Title' if index==1 else 'Heading 1')
                if i==0:p.paragraph_format.page_break_before=True
            elif line.startswith('## '):
                p=doc.add_paragraph(line[3:],'Heading 2')
                if i==0:p.paragraph_format.page_break_before=True
            elif line.startswith('!['):
                m=re.match(r'!\[(.*?)\]\((.*?)\)',line);caption,path=m.groups()
                p=doc.add_paragraph();p.alignment=1
                p.add_run().add_picture(str(ROOT/path),width=Cm(9 if 'mobile' in path else 15.5))
                p=doc.add_paragraph(caption,'Caption');p.alignment=1;p.paragraph_format.keep_with_next=True
            elif line.startswith('|'):
                rows=[]
                while i<len(lines) and lines[i].strip().startswith('|'):
                    cells=[x.strip() for x in lines[i].strip().strip('|').split('|')]
                    if not all(re.fullmatch(r'[:\-\s]+',x) for x in cells):rows.append(cells)
                    i+=1
                add_table(doc,rows);continue
            elif line.startswith('```'):
                i+=1;code=[]
                while i<len(lines) and not lines[i].strip().startswith('```'):code.append(lines[i]);i+=1
                for code_line in code:
                    p=doc.add_paragraph();p.paragraph_format.space_after=Pt(0);p.paragraph_format.line_spacing=1
                    r=p.add_run(code_line);r.font.name='Consolas';r.font.size=Pt(9.5)
                    shade_el=OxmlElement('w:shd');shade_el.set(qn('w:fill'),'F1F5F8');p._p.get_or_add_pPr().append(shade_el)
                doc.add_paragraph().paragraph_format.space_after=Pt(0)
            else:
                p=doc.add_paragraph(line)
                p.alignment=WD_ALIGN_PARAGRAPH.JUSTIFY
                if index==len(pages)-1:
                    p.paragraph_format.line_spacing=1.04
                    for run in p.runs:run.font.size=Pt(10.5)
            i+=1
    update=OxmlElement('w:updateFields');update.set(qn('w:val'),'true');doc.settings._element.append(update)
    target=ROOT/(NAME+'.docx');doc.save(target)
    # Check observable document structure before handing it to the renderer.
    reopened=Document(target)
    assert len(reopened.inline_shapes)==10, 'All ten diagrams must be embedded.'
    assert len(reopened.tables)>=20, 'Expected design and verification tables.'
    assert all((ROOT/p).is_file() for p in re.findall(r'!\[.*?\]\((.*?)\)',text))
    print(f'Created {target.name}; {len(pages)} planned pages; {len(reopened.tables)} tables; 10 images.')


if __name__=='__main__':build()
