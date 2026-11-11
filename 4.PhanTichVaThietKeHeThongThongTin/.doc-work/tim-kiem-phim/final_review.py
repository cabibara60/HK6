from pathlib import Path
from itertools import product
import hashlib, json, re, sys
from docx import Document
from pypdf import PdfReader

sys.stdout.reconfigure(encoding='utf-8')
WORK=Path(__file__).resolve().parent
ROOT=WORK.parents[1]
meta=json.loads((WORK/'verification.json').read_text(encoding='utf-8'))
source=Path(meta['output'])
d=Document(source)
body='\n'.join(p.text for p in d.paragraphs)
checks={}
checks['seven_questions']=set(re.findall(r'Câu ([1-7]):',body))==set('1234567')
checks['student_identity']=all(x in body for x in ['K24DTCN115','Nguyễn Đức Anh','Tên 01 chức năng: Tìm kiếm phim'])
checks['tables_and_figures']=len(d.tables)==7 and len(d.inline_shapes)==2
paras=list(d.paragraphs)+[p for t in d.tables for row in t.rows for c in row.cells for p in c.paragraphs]
runs=[r for p in paras for r in p.runs if r.text]
checks['font_and_size']=all(r.font.name=='Times New Roman' and r.font.size.pt==13 for r in runs)
checks['line_spacing']=all(p.paragraph_format.line_spacing==1.5 for p in paras if p.text)
s=d.sections[0]
checks['a4_and_margins']=round(s.page_width.cm,2)==21 and round(s.page_height.cm,2)==29.7 and all(round(m.cm,2)==2.54 for m in [s.top_margin,s.bottom_margin,s.left_margin,s.right_margin])
checks['three_checklists']=all(len(t.rows)==10 for t in d.tables[:3])
edges={}
for row in d.tables[3].rows[1:]:
    edge,transition,_=[c.text.strip() for c in row.cells]
    a,b=[x.strip() for x in transition.split('→')]
    edge_ids=[x.strip() for x in edge.split('/')]
    starts=[x.strip() for x in a.split('/')]
    assert len(edge_ids)==len(starts),(edge,a)
    for edge_id,start in zip(edge_ids,starts): edges[edge_id]=(start,b)
paths=[re.findall(r'e\d+',p.text) for p in d.paragraphs if p.text.startswith('Đường chạy:')]
covered=set()
for path in paths:
    current='Bắt đầu'
    for edge in path:
        assert edge in edges,(edge,'missing')
        assert current==edges[edge][0],(path,edge,current)
        current=edges[edge][1];covered.add(edge)
checks['ten_valid_paths']=len(paths)==10
checks['thirteen_edges_covered']=covered==set(edges)=={f'e{i}' for i in range(13)}
checks['retry_action']=any('Thử lại' in c.text for row in d.tables[3].rows for c in row.cells) and 'TC-P10' in body
checks['five_decision_testcases']=set(re.findall(r'TC-D([1-5])/R[1-5]',body))==set('12345')
cause_cases=' '.join(c.text for row in d.tables[6].rows for c in row.cells)
checks['five_cause_testcases']=set(re.findall(r'TC-N([1-5])',cause_cases))==set('12345')

for table_index,label in [(4,'decision_table'),(5,'cause_effect_table')]:
    t=d.tables[table_index]
    for bits in product([False,True],repeat=4):
        match=[]
        for col in range(1,6):
            symbols=[t.rows[row].cells[col].text for row in range(1,5)]
            valid=all(symbol=='–' or bit==(symbol in ['Đ','1']) for bit,symbol in zip(bits,symbols))
            if valid:match.append(col)
        assert len(match)==1,(label,bits,match)
        a,b,c,e=bits
        expected=1 if not(a and b) else 2 if not c else 3 if not e else 4
        col=match[0]
        if table_index==4:
            selected=[row-4 for row in range(5,9) if t.rows[row].cells[col].text=='X']
            assert selected==[expected],(bits,selected,expected)
        else:
            assert t.rows[5].cells[col].text==f'E{expected}'
    checks[label+'_all_16_combinations']=True

service=(ROOT/'movie-demo/backend/src/main/java/vn/ptit/movie/service/MovieSearchService.java').read_text(encoding='utf-8')
request=(ROOT/'movie-demo/backend/src/main/java/vn/ptit/movie/dto/SearchRequest.java').read_text(encoding='utf-8')
ui=(ROOT/'movie-demo/frontend/src/SearchPage.tsx').read_text(encoding='utf-8')
code_rows=' '.join(c.text for row in d.tables[2].rows for c in row.cells)
checks['sorting_matches_source']='Sort.Order.desc("releaseYear"), Sort.Order.desc("movieId")' in service and 'releaseYear giảm dần, sau đó movieId giảm dần' in code_rows
checks['validation_matches_source']=all(x in request for x in ['@Size(max = 200)','@Min(1000) @Max(9999)','@Min(0)','@Min(1) @Max(50)'])
checks['retry_matches_source']='Thử lại' in ui and 'setRetry((v) => v + 1)' in ui
sql=(ROOT/'movie-demo/backend/src/main/resources/data.sql').read_text(encoding='utf-8')
movies=re.findall(r"\((\d+),'([^']+)','[^']*',(\d+),\d+,'[^']*','[^']*','(AVAILABLE|UNAVAILABLE)'\)",sql)
checks['seed_data']=sum(m[3]=='AVAILABLE' for m in movies)==8 and sum(m[3]=='UNAVAILABLE' for m in movies)==1
checks['named_fixtures']=all(any(m[0]==i and m[1]==title and m[2]=='2026' and m[3]==status for m in movies) for i,title,status in [('1','Chạm đến bình minh','AVAILABLE'),('8','Bản đồ những vì sao','AVAILABLE'),('9','Phim chưa phát hành','UNAVAILABLE')])
checks['reference_unchanged']=hashlib.sha256(Path(meta['source']).read_bytes()).hexdigest()==meta['source_sha256']
checks['expected_results_not_execution']='không phải kết quả chạy test' in body and 'không phải kết quả đã chạy' in body
pdf=PdfReader(WORK/'assignment.pdf')
text_pages=[page.extract_text() for page in pdf.pages]
checks['requested_page_count_no_orphans']=8<=len(pdf.pages)<=9 and all(len(text.split())>40 for text in text_pages)
expected=['KIỂM TRA','Câu 2:','Câu 3:','Câu 4:','Câu 5:','Câu 5:','Câu 6:','Câu 7:','Câu 7:']
checks['question_page_order']=all(x in text[:250] for x,text in zip(expected,text_pages))
assert all(checks.values()),[k for k,v in checks.items() if not v]
target=ROOT/'N02 Nguyễn Đức Anh.docx'
payload=source.read_bytes()
if target.exists():
    previous=json.loads((WORK/'final-review.json').read_text(encoding='utf-8'))
    current_hash=hashlib.sha256(target.read_bytes()).hexdigest()
    edit_base=WORK/'archive-12-pages/N02 Nguyễn Đức Anh.docx'
    allowed_hashes=[previous['sha256'],hashlib.sha256(payload).hexdigest()]
    if edit_base.exists(): allowed_hashes.append(hashlib.sha256(edit_base.read_bytes()).hexdigest())
    assert current_hash in allowed_hashes,'Submission document changed after the shortening edit began'
    staged=WORK/'submission-reviewed.docx'
    staged.write_bytes(payload)
    try:
        staged.replace(target)
    except PermissionError:
        target=ROOT/'N02 Nguyễn Đức Anh - rút gọn.docx'
        assert not target.exists() or target.read_bytes()==payload,'Shortened filename already has different content'
        target.write_bytes(payload)
else:
    with target.open('xb') as output:output.write(payload)
report={'checks':checks,'submission':str(target),'sha256':hashlib.sha256(payload).hexdigest(),'pages':len(pdf.pages),'test_paths':len(paths),'edges':len(edges),'runtime_tests':'not executed'}
(WORK/'final-review.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps({'passed':len(checks),'failed':0,'pages':len(pdf.pages),'submission':str(target),'runtime_tests':'not executed'},ensure_ascii=False))
