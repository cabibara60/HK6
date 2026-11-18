"""Check the delivered design documents; does not test an application."""
from pathlib import Path
import json
import re
import unicodedata
import xml.etree.ElementTree as ET
from docx import Document
import pymupdf
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
NAME = 'K24DTCN115_NguyenDucAnh_BaoCaoCuoiKy_DatLichSuaChuaXe'


def normal(text):
    return ' '.join(unicodedata.normalize('NFC',text).replace('\u200b','').split())


def verify():
    source=(ROOT/'BaoCao.md').read_text(encoding='utf-8')
    logical=source.split('<!-- page -->')
    word=Document(ROOT/(NAME+'.docx'))
    pdf=pymupdf.open(ROOT/(NAME+'.pdf'))
    word_pages=json.loads((ROOT/'.work/word-pages.json').read_text(encoding='utf-8-sig'))
    assert len(logical)==len(pdf)==len(word_pages)==33
    assert len(word.inline_shapes)==10 and len(word.tables)==23
    text_word=normal(' '.join(x.text for x in word.paragraphs)+' '+' '.join(c.text for t in word.tables for r in t.rows for c in r.cells))
    text_pdf=normal(' '.join(p.get_text() for p in pdf))
    required=['Nguyễn Đức Anh','K24DTCN115','Lâm Duy Quý','Factory Method','Builder','Prototype','Singleton','Dependency Injection']
    required += [f'FR{i:02}' for i in range(1,11)] + [f'BR{i:02}' for i in range(1,11)] + [f'TC{i:02}' for i in range(1,19)]
    for term in required:
        assert term in text_word,('Word missing',term)
        assert term in text_pdf,('PDF missing',term)
    assignments=[row.cells for row in word.tables[0].rows[1:]]
    assert len(assignments)==4
    shares=[int(cells[1].text.strip().rstrip('%')) for cells in assignments]
    assert shares==[40,20,20,20] and sum(shares)==100
    assert 'Nguyễn Đức Anh' in assignments[0][0].text
    for text in [text_word,text_pdf]:
        assert 'PHÂN CÔNG THỰC HIỆN BÁO CÁO' in text
        assert 'chưa phải bảng xác nhận đóng góp thực tế' in text
    for index,page in enumerate(logical):
        if index<2:continue
        first=re.search(r'^#{1,2} (.+)$',page,re.M).group(1)
        assert normal(first) in normal(pdf[index].get_text()),('PDF heading/page',index+1,first)
        assert normal(first) in normal(word_pages[index]['text']),('Word heading/page',index+1,first)
    for path in re.findall(r'!\[.*?\]\((.*?)\)',source):
        image_path=ROOT/path
        with Image.open(image_path) as im:im.verify()
        ET.parse(image_path.with_suffix('.svg'))
    assert sum(len(page.get_images()) for page in pdf)==10
    for index,page in enumerate(pdf):
        assert len(normal(page.get_text()))>120,('Unexpected sparse/blank page',index+1)
        for block in page.get_text('dict')['blocks']:
            if block['type']!=0:continue
            for line in block['lines']:
                for span in line['spans']:
                    x0,y0,x1,y1=span['bbox']
                    assert x0>=0 and y0>=0 and x1<=page.rect.width+1 and y1<=page.rect.height+1,('Text outside page',index+1,span['text'])
    assert '{{TOC}}' not in text_word and '{{TOC}}' not in text_pdf
    assert 'Cập nhật mục lục trong Word' not in text_word
    result={'word_pages':len(word_pages),'pdf_pages':len(pdf),'tables':len(word.tables),'assignment_percentages':shares,'embedded_figures':10,'svg_sources':10,'pdf_bookmarks':len(pdf.get_toc()),'functional_requirements':10,'business_rules':10,'planned_application_test_cases':18,'application_tests_executed':False,'heading_page_alignment':'passed','page_boundary_check':'passed'}
    (ROOT/'.work/verification.json').write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf-8')
    print(json.dumps(result,ensure_ascii=False,indent=2))


if __name__=='__main__':verify()
