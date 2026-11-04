from pathlib import Path
import json, sys
import pypdfium2 as pdfium
from pypdf import PdfReader
from PIL import Image, ImageDraw, ImageFont
sys.stdout.reconfigure(encoding='utf-8')
root=Path(__file__).resolve().parent
render=root/'pages';render.mkdir(exist_ok=True)
pdf=pdfium.PdfDocument(str(root/'assignment.pdf'))
reader=PdfReader(root/'assignment.pdf')
report=[]
for i in range(len(pdf)):
    page=pdf[i]
    image=page.render(scale=1.6).to_pil().convert('RGB')
    image.save(render/f'page-{i+1:02}.png')
    text=reader.pages[i].extract_text()
    lines=[x.strip() for x in text.splitlines() if x.strip()]
    report.append({'page':i+1,'lines':len(lines),'first':lines[:2],'last':lines[-2:]})
for start in range(0,len(pdf),4):
    sheet=Image.new('RGB',(1240,1800),'#cccccc');draw=ImageDraw.Draw(sheet)
    font=ImageFont.truetype('C:/Windows/Fonts/arial.ttf',23)
    for n in range(start,min(start+4,len(pdf))):
        im=Image.open(render/f'page-{n+1:02}.png');im.thumbnail((600,850))
        x=10+620*((n-start)%2);y=40+900*((n-start)//2)
        sheet.paste(im,(x,y));draw.text((x,y-30),f'Trang {n+1}',font=font,fill='black')
    sheet.save(render/f'overview-{start//4+1}.png')
ref=pdfium.PdfDocument(str(root/'reference.pdf'))
ref[0].render(scale=1.6).to_pil().save(render/'reference-page-01.png')
(root/'page-audit.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
for item in report:
    print(json.dumps(item,ensure_ascii=False))
