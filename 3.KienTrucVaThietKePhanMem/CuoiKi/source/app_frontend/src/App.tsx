import { useEffect, useState } from 'react';
import { api, clearCsrf, useResource } from './api';
import { Empty, ErrorBox, Field, Icon, Loading, Modal } from './components';
import type { Notify, Page, ServiceItem, User, Vehicle } from './types';
import { dateText, money, roles } from './utils';
import Booking from './Booking';
import Appointments from './Appointments';
import Admin from './Admin';

const navigation = {
  CUSTOMER: [['/','grid','Tổng quan'],['/booking','plus','Đặt lịch mới'],['/appointments','calendar','Lịch của tôi'],['/vehicles','car','Xe của tôi']],
  RECEPTIONIST: [['/staff/calendar','calendar','Lịch điều phối'],['/booking','plus','Tạo lịch cho khách']],
  TECHNICIAN: [['/technician/jobs','tool','Công việc của tôi']],
  ADMIN: [['/admin/summary','grid','Thống kê'],['/staff/calendar','calendar','Lịch gara'],['/booking','plus','Tạo lịch cho khách'],['/admin/services','tool','Dịch vụ'],['/admin/bays','car','Khoang sửa chữa'],['/admin/users','user','Người dùng']],
};
export default function App() {
  const [user, setUser] = useState<User | null>(null), [booting, setBooting] = useState(true), [path, setPath] = useState(location.pathname);
  const [toast, setToast] = useState<{ text: string; error: boolean } | null>(null);
  const notify: Notify = (text, error = false) => setToast({ text, error });
  const navigate = (target: string) => { history.pushState({}, '', target); setPath(target); window.scrollTo(0,0); };
  useEffect(() => {
    api<User>('/auth/me').then(setUser).catch(error => { if (error.status !== 401) setToast({ text: error.message, error: true }); }).finally(() => setBooting(false));
    const pop = () => setPath(location.pathname), expired = () => { setUser(null); clearCsrf(); };
    window.addEventListener('popstate',pop); window.addEventListener('session-expired',expired);
    return () => { window.removeEventListener('popstate',pop); window.removeEventListener('session-expired',expired); };
  }, []);
  useEffect(() => { if (toast) { const timer = setTimeout(() => setToast(null),7000); return () => clearTimeout(timer); } }, [toast]);
  const onLogin = (account: User) => { clearCsrf(); setUser(account); navigate(navigation[account.role][0][0]); };
  const logout = async () => { try { await api('/auth/logout','POST'); setUser(null); clearCsrf(); navigate('/login'); } catch (error) { notify((error as Error).message,true); } };
  const notification = toast && <div role={toast.error ? 'alert' : 'status'} className={`toast ${toast.error ? 'toast-error' : ''}`}><span>{toast.text}</span><button onClick={() => setToast(null)} aria-label="Đóng thông báo">×</button></div>;
  if (booting) return <div className="boot"><Loading/></div>;
  if (!user) return <><Login onLogin={onLogin}/>{notification}</>;
  const nav = navigation[user.role], current = nav.find(n => n[0] === path) || nav[0], effective = current[0];
  return <div className="app-shell">
    <aside className="sidebar"><a className="brand" href={nav[0][0]} onClick={e => { e.preventDefault(); navigate(nav[0][0]); }}><span className="brand-icon"><Icon name="car" size={27}/></span><span>AN TÂM<small>GARAGE & CARE</small></span></a>
      <p className="nav-label">KHÔNG GIAN CỦA BẠN</p><nav>{nav.map(([url,icon,label]) => <a key={url} href={url} className={effective === url ? 'active' : ''} onClick={e => { e.preventDefault(); navigate(url); }}><Icon name={icon}/>{label}{effective === url && <span className="nav-dot"/>}</a>)}</nav>
      <div className="sidebar-help"><Icon name="clock"/><strong>Luôn sẵn sàng đón bạn</strong><p>08:00–12:00 · 13:00–17:00<br/>Đặt lịch trước ít nhất 2 giờ.</p></div>
      <div className="sidebar-account"><span className="avatar">{user.fullName.split(' ').at(-1)?.charAt(0)}</span><div><strong>{user.fullName}</strong><small>{roles[user.role]}</small></div><button onClick={logout} className="icon-button" title="Đăng xuất" aria-label="Đăng xuất"><Icon name="exit" size={18}/></button></div>
    </aside>
    <main className="main"><header className="topbar"><span>Gara An Tâm <span className="breadcrumb">/</span> <strong>{current[2]}</strong></span><span className="today"><span className="live-dot"/>{dateText(new Date().toISOString())}</span></header>
      <div className="content">
        {effective === '/' && <Home user={user} navigate={navigate}/>}
        {effective === '/vehicles' && <Vehicles notify={notify}/>}
        {effective === '/booking' && <Booking user={user} notify={notify} navigate={navigate}/>}
        {['/appointments','/staff/calendar','/technician/jobs'].includes(effective) && <Appointments user={user} notify={notify} navigate={navigate}/>}
        {effective.startsWith('/admin/') && <Admin page={effective} notify={notify} user={user}/>}
      </div><footer className="app-footer">Gara An Tâm · Hệ thống đặt lịch sửa chữa xe <span>Kiến trúc & Thiết kế phần mềm</span></footer>
    </main>{notification}
  </div>;
}

function Login({ onLogin }: { onLogin: (user: User) => void }) {
  const [register,setRegister] = useState(false), [busy,setBusy] = useState(false), [error,setError] = useState('');
  const [email,setEmail] = useState(''), [password,setPassword] = useState(''), [name,setName] = useState(''), [phone,setPhone] = useState('');
  async function submit(event: React.FormEvent) {
    event.preventDefault();setBusy(true);setError('');
    try {
      if (register) await api('/auth/register','POST',{ fullName: name, email, phone, password });
      const user = await api<User>('/auth/login','POST',{ email,password }); onLogin(user);
    } catch (e) { setError((e as Error).message); } finally { setBusy(false); }
  }
  return <div className="login-layout"><section className="login-story"><div className="brand"><span className="brand-icon"><Icon name="car" size={30}/></span><span>AN TÂM<small>GARAGE & CARE</small></span></div><div><span className="eyebrow">CHĂM XE THEO LỊCH CỦA BẠN</span><h1>Mỗi hành trình,<br/>một sự an tâm.</h1><p>Chọn dịch vụ, đặt giờ phù hợp và theo dõi tiến độ sửa chữa ngay trên một màn hình.</p><div className="login-illustration"><div className="road"/><Icon name="car" size={170}/><span className="floating-note"><Icon name="check"/>Lịch hẹn đã được xác nhận</span></div></div><small>08:00–12:00 & 13:00–17:00 · Giờ Việt Nam</small></section>
    <section className="login-form"><form onSubmit={submit}><span className="eyebrow">CHÀO MỪNG ĐẾN GARA AN TÂM</span><h2>{register ? 'Tạo tài khoản' : 'Đăng nhập'}</h2><p>{register ? 'Bắt đầu với hồ sơ cá nhân và chiếc xe của bạn.' : 'Quản lý lịch hẹn và chăm sóc chiếc xe của bạn.'}</p>
      {error && <ErrorBox>{error}</ErrorBox>}
      {register && <div className="form-grid"><Field label="Họ và tên"><input value={name} onChange={e => setName(e.target.value)} required maxLength={120} autoComplete="name"/></Field><Field label="Số điện thoại"><input value={phone} onChange={e => setPhone(e.target.value)} required maxLength={20} autoComplete="tel"/></Field></div>}
      <Field label="Email"><input type="email" value={email} onChange={e => setEmail(e.target.value)} required autoComplete="username" placeholder="ban@example.com" maxLength={254}/></Field>
      <Field label="Mật khẩu" hint={register ? 'Tối thiểu 10 ký tự.' : undefined}><input type="password" value={password} onChange={e => setPassword(e.target.value)} required minLength={register ? 10 : 1} maxLength={72} autoComplete={register ? 'new-password' : 'current-password'} placeholder="Nhập mật khẩu"/></Field>
      <button className="button primary full" disabled={busy}>{busy ? 'Đang xử lý…' : register ? 'Tạo tài khoản & đăng nhập' : 'Đăng nhập'}<Icon name="arrow"/></button>
      <p className="login-switch">{register ? 'Đã có tài khoản?' : 'Chưa có tài khoản?'} <button type="button" onClick={() => { setRegister(!register); setError(''); }}>{register ? 'Đăng nhập' : 'Đăng ký ngay'}</button></p>
      {import.meta.env.VITE_DEMO_MODE === 'true' && <div className="demo-box"><strong>Trải nghiệm bằng tài khoản mẫu</strong><p>Mật khẩu mặc định: Demo@12345</p><div>{[['customer','Khách'],['reception','Lễ tân'],['tech','Kỹ thuật'],['admin','Quản trị']].map(([account,label]) => <button type="button" key={account} onClick={() => { setEmail(`${account}@garage.test`); setPassword('Demo@12345'); setRegister(false); }}>{label}</button>)}</div></div>}
    </form></section></div>;
}

function Home({ user, navigate }: { user: User; navigate: (url: string) => void }) {
  const services = useResource<ServiceItem[]>('/services'), vehicles = useResource<Vehicle[]>('/vehicles'), bookings = useResource<Page>('/appointments?size=100');
  const upcoming = bookings.data?.items.filter(a => !['COMPLETED','CANCELLED','REJECTED','NO_SHOW'].includes(a.status) && new Date(a.endAt).getTime() > Date.now()).length || 0;
  return <><section className="welcome"><div><span className="eyebrow">CHÀO {user.fullName.toLocaleUpperCase('vi-VN')}</span><h1>Hôm nay, xe bạn cần gì?</h1><p>Chủ động đặt lịch. Yên tâm trên mọi hành trình.</p><button className="button primary" onClick={() => navigate('/booking')}>Đặt lịch sửa chữa<Icon name="arrow"/></button></div><div className="hero-car"><span className="hero-orbit"/><Icon name="car" size={150}/><span className="hero-tag"><Icon name="check"/>Chăm sóc đúng hẹn</span></div></section>
    <div className="stat-grid"><Stat label="Xe đang quản lý" value={vehicles.data?.length ?? '—'} icon="car"/><Stat label="Lịch hẹn sắp tới" value={bookings.loading ? '—' : upcoming} icon="calendar"/><Stat label="Dịch vụ tại gara" value={services.data?.length ?? '—'} icon="tool"/></div>
    <div className="section-heading"><div><h2>Dịch vụ dành cho xe của bạn</h2><p>Giá dự kiến minh bạch trước khi đặt lịch.</p></div><span className="muted">Thanh toán tại gara</span></div>
    {services.error && <ErrorBox>{services.error}</ErrorBox>}{services.loading ? <Loading/> : <div className="service-grid">{services.data?.map((s,i) => <article className="service-card" key={s.id}><span className={`service-symbol tone-${i%3}`}><Icon name="tool" size={28}/></span><h3>{s.name}</h3><p>{s.description}</p><div className="service-bottom"><strong>{money(s.price)}</strong><span><Icon name="clock" size={15}/>{s.durationMinutes} phút</span></div><button className="text-button" onClick={() => navigate('/booking')}>Chọn dịch vụ<Icon name="arrow" size={16}/></button></article>)}</div>}
    <div className="info-strip"><Icon name="calendar"/><p><strong>Kế hoạch thay đổi?</strong> Bạn có thể đổi hoặc hủy lịch trước giờ hẹn ít nhất 2 giờ.</p><button className="text-button" onClick={() => navigate('/appointments')}>Xem lịch của tôi →</button></div>
  </>;
}
export function Stat({ label, value, icon }: { label: string; value: string | number; icon: string }) { return <div className="stat-card"><span className="stat-icon"><Icon name={icon} size={25}/></span><div><span>{label}</span><strong>{value}</strong></div></div>; }

function Vehicles({ notify }: { notify: Notify }) {
  const [version,setVersion] = useState(0), [editing,setEditing] = useState<Vehicle | 'new' | null>(null);
  const resource = useResource<Vehicle[]>('/vehicles',version);
  return <><div className="page-heading"><div><span className="eyebrow">HỒ SƠ PHƯƠNG TIỆN</span><h1>Xe của tôi</h1><p>Thông tin chính xác giúp gara chuẩn bị trước khi bạn đến.</p></div><button className="button primary" onClick={() => setEditing('new')}><Icon name="plus"/>Thêm xe</button></div>
    {resource.error && <ErrorBox>{resource.error}</ErrorBox>}{resource.loading ? <Loading/> : !resource.data?.length ? <Empty title="Bạn chưa thêm xe nào">Thêm xe để bắt đầu đặt lịch sửa chữa.</Empty> : <div className="vehicle-grid">{resource.data.map(v => <article key={v.id} className="vehicle-card"><div className="vehicle-art"><Icon name="car" size={90}/></div><span className="plate">{v.plate}</span><h2>{v.brand} {v.model}</h2><p>Năm sản xuất: {v.manufactureYear || 'Chưa cung cấp'}</p><button className="button secondary" onClick={() => setEditing(v)}>Chỉnh sửa thông tin</button></article>)}</div>}
    {editing && <VehicleForm vehicle={editing} close={() => setEditing(null)} saved={() => { setEditing(null); setVersion(x => x+1); notify('Đã lưu thông tin xe.'); }}/>}</>;
}
function VehicleForm({ vehicle, close, saved }: { vehicle: Vehicle | 'new'; close: () => void; saved: () => void }) {
  const initial = vehicle === 'new' ? { plate: '', brand: '', model: '', manufactureYear: '' } : { ...vehicle, manufactureYear: String(vehicle.manufactureYear || '') };
  const [form,setForm] = useState(initial), [busy,setBusy] = useState(false), [error,setError] = useState('');
  const submit = async (e: React.FormEvent) => { e.preventDefault(); setBusy(true); setError(''); try { await api(vehicle === 'new' ? '/vehicles' : `/vehicles/${vehicle.id}`,vehicle === 'new' ? 'POST' : 'PATCH',{ plate: form.plate, brand: form.brand, model: form.model, manufactureYear: form.manufactureYear ? Number(form.manufactureYear) : null }); saved(); } catch (e) { setError((e as Error).message); } finally { setBusy(false); } };
  return <Modal title={vehicle === 'new' ? 'Thêm xe của bạn' : 'Chỉnh sửa xe'} onClose={close}><form onSubmit={submit}>{error && <ErrorBox>{error}</ErrorBox>}<div className="form-grid">{[['plate','Biển số'],['brand','Hãng xe'],['model','Dòng xe'],['manufactureYear','Năm sản xuất']].map(([key,label]) => <Field key={key} label={label}><input type={key === 'manufactureYear' ? 'number' : 'text'} value={form[key as keyof typeof form] as string} onChange={e => setForm({ ...form,[key]: e.target.value })} required={key !== 'manufactureYear'} maxLength={key === 'plate' ? 15 : 60} min={key === 'manufactureYear' ? 1950 : undefined} max={key === 'manufactureYear' ? 2100 : undefined}/></Field>)}</div><div className="form-actions"><button type="button" className="button secondary" onClick={close}>Đóng</button><button className="button primary" disabled={busy}>Lưu thông tin xe</button></div></form></Modal>;
}
