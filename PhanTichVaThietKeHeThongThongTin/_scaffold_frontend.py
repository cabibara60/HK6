from pathlib import Path
import textwrap
r=Path('movie-demo')
def put(path,text):
 p=r/path;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(textwrap.dedent(text).strip()+'\n',encoding='utf-8')
put('frontend/package.json','''
{"name":"movie-demo-web","version":"0.1.0","private":true,"type":"module","scripts":{"dev":"vite --host 127.0.0.1","build":"tsc --noEmit && vite build","preview":"vite preview --host 127.0.0.1"},"dependencies":{"react":"19.2.0","react-dom":"19.2.0"},"devDependencies":{"@types/react":"19.2.2","@types/react-dom":"19.2.2","@vitejs/plugin-react":"5.0.4","typescript":"5.9.3","vite":"7.1.12"}}
''')
put('frontend/tsconfig.json','''
{"compilerOptions":{"target":"ES2022","lib":["ES2022","DOM","DOM.Iterable"],"module":"ESNext","moduleResolution":"Bundler","jsx":"react-jsx","strict":true,"noEmit":true,"skipLibCheck":true,"allowImportingTsExtensions":true},"include":["src","vite.config.ts"]}
''')
put('frontend/vite.config.ts','''
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
export default defineConfig({plugins:[react()],server:{port:5173,strictPort:true,proxy:{'/api':'http://127.0.0.1:8080'}}});
''')
put('frontend/index.html','''
<!doctype html><html lang="vi"><head><meta charset="UTF-8"/><meta name="viewport" content="width=device-width, initial-scale=1.0"/><meta name="theme-color" content="#191b24"/><title>Rổ Phim · Bài tập PTIT</title></head><body><div id="root"></div><script type="module" src="/src/main.tsx"></script></body></html>
''')
put('frontend/src/main.tsx','''
import { createRoot } from 'react-dom/client';
import App from './App';
import './style.css';
createRoot(document.getElementById('root')!).render(<App/>);
''')
put('frontend/src/api.ts','''
export type Genre={genreId:number;name:string};
export type Movie={movieId:number;title:string;synopsis:string;releaseYear:number;durationSeconds:number;posterUrl:string;genres:Genre[]};
export type MoviePage={items:Movie[];page:number;size:number;totalElements:number};
export type PlaybackStatus='CREATED'|'PLAYING'|'PAUSED'|'ENDED'|'FAILED';
export type PlaybackStart={sessionId:string;playbackKey:string;mediaUrl:string;durationSeconds:number;status:PlaybackStatus};
export type PlaybackState={sessionId:string;status:PlaybackStatus;positionSeconds:number;lastEventSeq:number;durationSeconds:number};
export type PlaybackEvent='PLAY'|'PAUSE'|'SEEK'|'ENDED'|'ERROR';
export class ApiError extends Error { constructor(public status:number,message:string){super(message);} }
export async function api<T>(path:string,options:RequestInit={}):Promise<T>{
 const res=await fetch('/api'+path,{...options,headers:{'Content-Type':'application/json',...options.headers}});
 if(!res.ok){const body=await res.json().catch(()=>({}));throw new ApiError(res.status,body.message||'Không kết nối được máy chủ.');}
 return res.json();
}
''')
put('frontend/src/Header.tsx','''
// Adapted from truong210120/rophim, src/component/Header.tsx.
// Retains the scrolling header and search form; removes Next navigation and out-of-scope menus.
import { useEffect, useState, type FormEvent } from 'react';
export default function Header({onSearch,onHome}:{onSearch:(keyword:string)=>void;onHome:()=>void}){
 const [scrolled,setScrolled]=useState(false);
 const [search,setSearch]=useState('');
 useEffect(()=>{const handleScroll=()=>setScrolled(window.scrollY>0);window.addEventListener('scroll',handleScroll);return()=>window.removeEventListener('scroll',handleScroll);},[]);
 const handleSubmit=(e:FormEvent)=>{e.preventDefault();onSearch(search.trim());};
 return <header className={`site-header ${scrolled?'scrolled':''}`}><div className="header-inner">
  <button className="brand" onClick={()=>{setSearch('');onHome();}} aria-label="Về danh sách phim"><span className="brand-icon">▶</span><span>Rổ Phim<small>Phim hay, chuyện nhỏ.</small></span></button>
  <form className="header-search" onSubmit={handleSubmit}><label className="sr-only" htmlFor="quick-search">Tìm tên phim</label><input id="quick-search" value={search} onChange={e=>setSearch(e.target.value)} placeholder="Tìm kiếm phim" maxLength={200}/><button aria-label="Tìm kiếm">⌕</button></form>
  <button className="nav-link" onClick={onHome}>Khám phá phim</button><span className="course-label">PTIT · Bài tập</span>
 </div></header>;
}
''')
put('frontend/src/WatchPage.tsx','''
import { useEffect, useRef, useState } from 'react';
import { api, ApiError, type Movie, type PlaybackEvent, type PlaybackStart, type PlaybackState } from './api';
const labels={CREATED:'Sẵn sàng',PLAYING:'Đang phát',PAUSED:'Tạm dừng',ENDED:'Đã xem xong',FAILED:'Lỗi nguồn phát'};
export default function WatchPage({movie,onBack}:{movie:Movie;onBack:()=>void}){
 const [session,setSession]=useState<PlaybackStart|null>(null),[state,setState]=useState('Đang mở phim…'),[error,setError]=useState(''),[syncError,setSyncError]=useState(''),[attempt,setAttempt]=useState(0);
 const sequence=useRef(0),queue=useRef<Promise<void>>(Promise.resolve()),generation=useRef(0),video=useRef<HTMLVideoElement>(null),lastSecond=useRef(-1),opened=useRef(false);
 useEffect(()=>{const current=++generation.current;let cancelled=false;setSession(null);setError('');setSyncError('');setState('Đang mở phim…');sequence.current=0;queue.current=Promise.resolve();opened.current=false;lastSecond.current=-1;
  api<PlaybackStart>(`/movies/${movie.movieId}/playback`,{method:'POST'}).then(s=>{if(!cancelled&&generation.current===current){setSession(s);setState(labels[s.status]);}}).catch(e=>{if(!cancelled){setError(e.message);setState('Không mở được phim');}});
  return()=>{cancelled=true;generation.current++;};
 },[movie.movieId,attempt]);
 function send(event:PlaybackEvent){
  const el=video.current;if(!session||!el)return;
  if(event==='PAUSE'&&(!opened.current||el.ended||el.error))return;
  if(event==='PLAY')opened.current=true;
  const current=generation.current,positionSeconds=Math.min(session.durationSeconds,Math.max(0,Math.floor(el.currentTime||0))),eventSeq=++sequence.current;
  const headers={'X-Playback-Key':session.playbackKey};
  queue.current=queue.current.then(async()=>{
   if(generation.current!==current)return;
   try{const s=await api<PlaybackState>(`/playback/${session.sessionId}/state`,{method:'PUT',headers,body:JSON.stringify({event,positionSeconds,eventSeq})});if(generation.current===current){setState(labels[s.status]);setSyncError('');}}
   catch(e){if(generation.current!==current)return;setSyncError(e instanceof Error?e.message:'Chưa lưu được trạng thái xem.');
    if(e instanceof ApiError&&e.status===409){try{const s=await api<PlaybackState>(`/playback/${session.sessionId}`,{headers});if(generation.current===current){sequence.current=Math.max(sequence.current,s.lastEventSeq);setState(labels[s.status]);}}catch{}}
   }
  });
 }
 return <main className="watch-page page-width"><button className="back-button" onClick={onBack}>← Quay lại danh sách phim</button>
  <div className="player-shell">{session&&!error?<video key={session.sessionId} ref={video} src={session.mediaUrl} controls playsInline preload="metadata" poster={movie.posterUrl} aria-label={`Xem phim ${movie.title}`} onPlay={()=>send('PLAY')} onPause={()=>send('PAUSE')} onSeeked={()=>send('SEEK')} onTimeUpdate={()=>{const s=Math.floor(video.current?.currentTime||0);if(s>0&&s%5===0&&s!==lastSecond.current){lastSecond.current=s;send('SEEK');}}} onEnded={()=>send('ENDED')} onError={()=>{send('ERROR');setError('Không tải được video. Kiểm tra kết nối rồi thử lại.');}}/>:<div className="player-message"><span className="big-play">▶</span><p>{error||'Đang chuẩn bị video…'}</p>{error&&<button className="primary" onClick={()=>setAttempt(a=>a+1)}>Thử lại</button>}</div>}</div>
  <div className="watch-info"><div><div className="eyebrow">ĐANG XEM</div><h1>{movie.title}</h1><p className="movie-meta">{movie.releaseYear} <span>•</span> {movie.genres.map(g=>g.name).join(' / ')} <span>•</span> 30 giây</p><p>{movie.synopsis}</p><p className="demo-note">Các phim trong danh mục dùng chung một video minh họa 30 giây.</p></div><div className="playback-status" aria-live="polite"><span className="status-dot"/>{state}{state==='Đã xem xong'&&<button className="secondary" onClick={()=>setAttempt(a=>a+1)}>Xem lại</button>}</div></div>
  {syncError&&<p className="notice" role="status">Video vẫn có thể phát. {syncError}</p>}
 </main>;
}
''')
put('frontend/src/App.tsx','''
import { useEffect, useRef, useState, type FormEvent } from 'react';
import { api, type Genre, type Movie, type MoviePage } from './api';
import Header from './Header';
import WatchPage from './WatchPage';
type Filter={keyword:string;genreId:string;year:string;page:number};
const empty:Filter={keyword:'',genreId:'',year:'',page:0};
export default function App(){
 const [genres,setGenres]=useState<Genre[]>([]),[draft,setDraft]=useState(empty),[filter,setFilter]=useState(empty),[data,setData]=useState<MoviePage|null>(null),[loading,setLoading]=useState(true),[error,setError]=useState(''),[selected,setSelected]=useState<Movie|null>(null),[retry,setRetry]=useState(0);
 const section=useRef<HTMLElement>(null);
 useEffect(()=>{const abort=new AbortController();api<Genre[]>('/genres',{signal:abort.signal}).then(setGenres).catch(e=>{if(e.name!=='AbortError')setError(e.message);});return()=>abort.abort();},[retry]);
 useEffect(()=>{const abort=new AbortController();setLoading(true);setError('');const params=new URLSearchParams({page:String(filter.page),size:'6'});for(const key of ['keyword','genreId','year'] as const)if(filter[key])params.set(key,filter[key]);
  api<MoviePage>('/movies?'+params,{signal:abort.signal}).then(setData).catch(e=>{if(e.name!=='AbortError')setError(e.message);}).finally(()=>{if(!abort.signal.aborted)setLoading(false);});return()=>abort.abort();
 },[filter,retry]);
 function home(){setSelected(null);setDraft(empty);setFilter({...empty});window.scrollTo({top:0});}
 function submit(e:FormEvent){e.preventDefault();setFilter({...draft,keyword:draft.keyword.trim(),page:0});}
 const filtered=!!(filter.keyword||filter.genreId||filter.year),pages=Math.ceil((data?.totalElements||0)/6);
 return <><Header onHome={home} onSearch={keyword=>{setSelected(null);const next={...empty,keyword};setDraft(next);setFilter(next);setTimeout(()=>section.current?.scrollIntoView({behavior:'smooth'}),0);}}/>
 {selected?<WatchPage key={selected.movieId} movie={selected} onBack={()=>setSelected(null)}/>:<>
 <section className="hero"><div className="hero-art" aria-hidden="true"><div className="orbit orbit-one"/><div className="orbit orbit-two"/><div className="sun"/><div className="mountains"/></div><div className="hero-content page-width"><p className="eyebrow">MỘT KHOẢNG NGHỈ CHO BẠN</p><h1>Chọn một bộ phim.<br/><em>Bắt đầu một câu chuyện.</em></h1><p>Những chuyến đi xa, những ngày bình yên.<br/>Tìm bộ phim hợp với tâm trạng hôm nay.</p><button className="primary" onClick={()=>section.current?.scrollIntoView({behavior:'smooth'})}>Khám phá phim <span>↘</span></button><span className="hero-caption">BỘ SƯU TẬP PHIM MINH HỌA · 2026</span></div></section>
 <main className="page-width"><section ref={section} className="catalog" id="catalog"><div className="section-heading"><div><p className="eyebrow">DÀNH CHO BẠN</p><h2>{filtered?'Kết quả tìm kiếm':'Khám phá phim'}</h2></div><span className="result-count" aria-live="polite">{loading?'Đang tải…':`${data?.totalElements||0} phim`}</span></div>
 <form className="filters" onSubmit={submit}><label className="title-filter">Tên phim<input value={draft.keyword} onChange={e=>setDraft({...draft,keyword:e.target.value})} placeholder="Bạn muốn xem phim gì?" maxLength={200}/></label><label>Thể loại<select value={draft.genreId} onChange={e=>setDraft({...draft,genreId:e.target.value})}><option value="">Tất cả thể loại</option>{genres.map(g=><option key={g.genreId} value={g.genreId}>{g.name}</option>)}</select></label><label>Năm phát hành<input type="number" min="1000" max="9999" value={draft.year} onChange={e=>setDraft({...draft,year:e.target.value})} placeholder="Tất cả năm"/></label><button className="primary" disabled={loading}>Tìm kiếm</button>{filtered&&<button type="button" className="reset-filter" onClick={()=>{setDraft(empty);setFilter({...empty});}}>Xóa bộ lọc</button>}</form>
 {error?<div className="empty-state" role="alert"><h3>Chưa tải được danh sách phim</h3><p>{error}</p><button className="secondary" onClick={()=>setRetry(v=>v+1)}>Thử lại</button></div>:loading?<div className="loading-state" role="status">Đang tìm những bộ phim dành cho bạn…</div>:data?.items.length?<><div className="movie-grid">{data.items.map(movie=><button className="movie-card" key={movie.movieId} onClick={()=>{setSelected(movie);window.scrollTo({top:0});}} aria-label={`Xem phim ${movie.title}`}><div className="poster-wrap"><img src={movie.posterUrl} alt="" loading="lazy"/><span className="poster-badge">HD · DEMO</span><span className="card-play">▶</span><span className="poster-bottom">{movie.genres[0]?.name}</span></div><h3>{movie.title}</h3><p>{movie.releaseYear}<span>•</span>30 giây</p></button>)}</div><nav className="pagination" aria-label="Phân trang"><button disabled={filter.page===0} onClick={()=>setFilter({...filter,page:filter.page-1})}>← Trước</button><span>Trang {filter.page+1} / {pages}</span><button disabled={filter.page+1>=pages} onClick={()=>setFilter({...filter,page:filter.page+1})}>Sau →</button></nav></>:<div className="empty-state"><span className="empty-symbol">⌕</span><h3>Chưa tìm thấy phim phù hợp</h3><p>Thử tên phim khác hoặc bỏ bớt bộ lọc nhé.</p></div>}
 </section></main></>}
 <footer className="page-width"><span className="footer-brand">Rổ Phim<span> · </span>Bản demo học tập</span><span>Nguyễn Đức Anh · K24DTCN115</span><p>Giao diện điều chỉnh từ truong210120/rophim. Danh mục hư cấu, một video minh họa tự tạo.</p></footer></>;
}
''')
put('frontend/src/style.css','''
/* Header layout, dark palette and yellow accent adapted from truong210120/rophim. */
:root{font-family:Arial,Helvetica,sans-serif;color:#f1f1f3;background:#191b24;font-synthesis:none;color-scheme:dark;--accent:#ffd875;--muted:#a1a4b3;--line:#ffffff13}*{box-sizing:border-box}body{margin:0}button,input,select{font:inherit}button{cursor:pointer}button:disabled{opacity:.45;cursor:default}button:focus-visible,input:focus-visible,select:focus-visible{outline:2px solid var(--accent);outline-offset:4px}button{color:inherit;border:0;background:none}a{color:inherit}.page-width{width:min(1240px,calc(100% - 72px));margin:auto}.site-header{position:sticky;top:0;z-index:20;background:#191b24;border-bottom:1px solid var(--line);transition:background .2s}.site-header.scrolled{background:#0f111af5;backdrop-filter:blur(16px)}.header-inner{max-width:1500px;min-height:84px;padding:0 36px;margin:auto;display:flex;align-items:center;gap:36px}.brand{display:flex;gap:12px;align-items:center;font-size:26px;font-weight:800;white-space:nowrap;text-align:left;padding:0}.brand-icon{color:#191b24;background:var(--accent);width:42px;height:42px;border-radius:14px 6px;display:grid;place-items:center;font-size:21px}.brand small{display:block;font-weight:400;font-size:11px;letter-spacing:.3px;color:#d1d1d7;margin-top:4px}.header-search{display:flex;align-items:center;width:350px;border-radius:8px;background:#ffffff0d}.header-search input{border:0;background:none;color:white;width:100%;padding:14px 16px;font-size:13.5px}.header-search button{padding:4px 16px;font-size:26px}.nav-link{margin-left:auto;font-size:14px}.course-label{font-size:11px;color:var(--muted);border-left:1px solid #ffffff25;padding-left:25px;white-space:nowrap}.hero{position:relative;isolation:isolate;overflow:hidden;min-height:470px;background:#111a27}.hero-content{position:relative;padding-top:65px;padding-bottom:55px}.hero-content h1{font-size:clamp(29px,3.4vw,48px);line-height:1.24;letter-spacing:-1.6px;max-width:730px;margin:17px 0 23px}.hero-content em{font-style:normal;color:var(--accent)}.hero-content>p:not(.eyebrow){color:#b6bdc9;font-size:15px;line-height:1.8}.eyebrow{font-size:10px;font-weight:700;letter-spacing:2.3px;color:var(--accent);margin:0 0 12px}.primary{background:var(--accent);color:#191b24;min-height:44px;padding:12px 22px;border-radius:8px;font-size:14px;font-weight:700;display:inline-flex;gap:24px;align-items:center;justify-content:center}.primary:hover{background:#ffe39b}.hero .primary{margin-top:15px}.hero-caption{display:block;font-size:9px;letter-spacing:1.8px;color:#87939f;margin-top:34px}.hero-art{position:absolute;inset:0;z-index:-1;background:linear-gradient(90deg,#111a27 15%,transparent 90%),radial-gradient(ellipse at 78% 45%,#37626d,transparent 65%)}.sun{position:absolute;right:11%;top:22%;width:210px;height:210px;border-radius:50%;background:linear-gradient(165deg,#f7ce8c,#bd795d);box-shadow:0 0 90px #ffd87519}.mountains{position:absolute;right:0;bottom:-1px;width:65%;height:55%;background:#182c39;clip-path:polygon(0 100%,23% 34%,37% 62%,57% 8%,100% 93%,100% 100%)}.orbit{position:absolute;border:1px solid #edcc9c24;border-radius:50%;width:510px;height:510px;right:0;top:-25px;transform:rotate(-30deg)}.orbit-two{width:650px;height:650px;top:-95px;right:-70px}.catalog{padding:42px 0 52px;scroll-margin-top:105px}.section-heading{display:flex;align-items:center;justify-content:space-between;margin-bottom:24px}.section-heading h2{font-size:27px;margin:0;letter-spacing:-.6px}.result-count{font-size:13px;color:var(--muted)}.filters{display:flex;align-items:flex-end;gap:14px;background:#ffffff03;border:1px solid var(--line);border-radius:12px;padding:20px;margin-bottom:30px}.filters label{display:flex;flex-direction:column;gap:9px;font-size:11px;color:var(--muted);flex:1;min-width:0}.filters .title-filter{flex:2}.filters input,.filters select{width:100%;min-height:44px;padding:10px 12px;background:#22252f;border:1px solid #ffffff10;border-radius:7px;color:#f1f1f3;font-size:13px}.reset-filter{font-size:12px;padding:14px 0;color:var(--accent);white-space:nowrap}.movie-grid{display:grid;grid-template-columns:repeat(6,minmax(0,1fr));gap:20px}.movie-card{text-align:left;padding:0;min-width:0}.poster-wrap{position:relative;aspect-ratio:2/3;overflow:hidden;border-radius:10px;background:#29313e}.poster-wrap img{width:100%;height:100%;object-fit:cover;transition:transform .3s}.movie-card:hover img{transform:scale(1.045)}.movie-card:hover h3{color:var(--accent)}.poster-badge{position:absolute;top:10px;left:10px;background:#13151dc9;color:#ffe3a0;font-size:9px;font-weight:700;padding:5px 6px;border-radius:4px;letter-spacing:.5px}.poster-bottom{position:absolute;bottom:0;inset-inline:0;padding:35px 11px 12px;background:linear-gradient(transparent,#000a);font-size:10px;color:#eee}.card-play{position:absolute;top:45%;left:calc(50% - 20px);width:40px;height:40px;display:grid;place-items:center;background:var(--accent);color:#191b24;border-radius:50%;opacity:0;transition:opacity .2s}.movie-card:hover .card-play,.movie-card:focus-visible .card-play{opacity:1}.movie-card h3{font-size:14px;font-weight:500;line-height:1.45;margin:13px 0 6px}.movie-card p{font-size:12px;color:var(--muted);margin:0}.movie-card p span{margin:0 8px;color:#636675}.pagination{display:flex;align-items:center;justify-content:center;gap:23px;margin-top:35px;font-size:12px;color:var(--muted)}.pagination button,.secondary{padding:10px 16px;border:1px solid #ffffff20;border-radius:7px;font-size:13px;color:#f2f2f2}.loading-state,.empty-state{text-align:center;padding:60px 16px;color:var(--muted)}.empty-state h3{color:#eee;font-size:19px}.empty-state p{font-size:14px;line-height:1.7}.empty-symbol{font-size:45px;color:var(--accent)}footer{border-top:1px solid var(--line);padding:27px 0 32px;display:flex;flex-wrap:wrap;justify-content:space-between;gap:15px;font-size:12px;color:var(--muted)}footer p{width:100%;margin:0;font-size:10px;color:#777d8e}.footer-brand{color:#e7e7eb}.footer-brand span{margin:0 8px;color:var(--accent)}.watch-page{padding:28px 0 60px;min-height:75vh}.back-button{padding:10px 0 22px;color:var(--muted);font-size:13px}.player-shell{background:#080b10;border:1px solid var(--line);border-radius:12px;overflow:hidden}.player-shell video{width:100%;aspect-ratio:16/9;max-height:65vh;display:block;background:black}.player-message{aspect-ratio:16/9;max-height:65vh;display:flex;flex-direction:column;align-items:center;justify-content:center;padding:25px;text-align:center;color:var(--muted)}.big-play{color:var(--accent);font-size:40px}.watch-info{display:flex;gap:30px;justify-content:space-between;margin-top:30px}.watch-info h1{font-size:30px;margin:8px 0 12px}.watch-info p{color:var(--muted);font-size:14px;line-height:1.7;max-width:750px}.movie-meta span{margin:0 10px}.demo-note{font-size:12px!important;color:#777f93!important}.playback-status{font-size:12px;display:flex;gap:8px;align-items:center;align-self:flex-start;flex-wrap:wrap;white-space:nowrap;color:var(--muted);padding-top:28px}.status-dot{width:6px;height:6px;border-radius:100%;background:var(--accent)}.notice{padding:15px;border:1px solid #ffd87545;color:var(--accent);border-radius:8px;font-size:13px}.sr-only{position:absolute;width:1px;height:1px;padding:0;margin:-1px;overflow:hidden;clip:rect(0,0,0,0);white-space:nowrap;border:0}@media(max-width:1050px){.movie-grid{grid-template-columns:repeat(3,minmax(0,1fr))}.course-label{display:none}.header-inner{gap:25px}.sun{right:5%;opacity:.6}.hero-art{opacity:.65}.hero-content h1{font-size:38px}.filters{flex-wrap:wrap}.filters .title-filter{flex-basis:100%}}@media(max-width:600px){.page-width{width:calc(100% - 32px)}.header-inner{padding:12px 16px;gap:15px;flex-wrap:wrap}.brand{font-size:21px}.brand-icon{width:35px;height:35px}.brand small{font-size:9px}.nav-link{font-size:12px}.header-search{order:3;width:100%}.hero{min-height:400px}.hero-content{padding-top:40px}.hero-content h1{font-size:30px;letter-spacing:-.8px}.hero-content>p:not(.eyebrow){font-size:13px}.sun{width:150px;height:150px;right:-40px;top:15%}.hero-caption{font-size:8px}.catalog{padding-top:30px;scroll-margin-top:160px}.section-heading h2{font-size:23px}.filters{padding:14px;gap:12px}.filters label{flex-basis:40%}.filters .primary{flex:1}.movie-grid{grid-template-columns:repeat(2,minmax(0,1fr));gap:23px 15px}.movie-card h3{font-size:13px}.watch-info{flex-direction:column;gap:0}.watch-info h1{font-size:25px}.playback-status{padding-top:5px}.watch-page{padding-top:15px}.player-message{min-height:210px}footer{flex-direction:column}}
''')
put('compose.yml','''
name: ptit-movie-demo
services:
  db:
    image: postgres:17-alpine
    environment:
      POSTGRES_DB: movie_demo
      POSTGRES_USER: movie_demo
      POSTGRES_PASSWORD: ${DB_PASSWORD:-movie_demo_local}
    ports: ["127.0.0.1:5433:5432"]
    volumes: ["movie-data:/var/lib/postgresql/data"]
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U movie_demo -d movie_demo"]
      interval: 3s
      timeout: 3s
      retries: 15
  backend:
    build: ./backend
    environment:
      DB_URL: jdbc:postgresql://db:5432/movie_demo
      DB_USER: movie_demo
      DB_PASSWORD: ${DB_PASSWORD:-movie_demo_local}
    depends_on:
      db:
        condition: service_healthy
  web:
    build: ./frontend
    ports: ["127.0.0.1:8088:80"]
    depends_on: [backend]
volumes:
  movie-data:
''')
put('backend/Dockerfile','''
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src src
RUN mvn -q -DskipTests package
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /app/target/movie-demo-0.0.1-SNAPSHOT.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
''')
put('frontend/Dockerfile','''
FROM node:24-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
''')
put('frontend/nginx.conf','''
server {
 listen 80;
 root /usr/share/nginx/html;
 index index.html;
 location /api/ { proxy_pass http://backend:8080; proxy_set_header Host $host; proxy_set_header X-Real-IP $remote_addr; }
 location /media/ { try_files $uri =404; }
 location / { try_files $uri $uri/ /index.html; }
}
''')
for folder in ['frontend','backend']:put(folder+'/.dockerignore','node_modules\ntarget\ndist\n.runtime\n*.log')
print('Frontend and Compose scaffold created')
