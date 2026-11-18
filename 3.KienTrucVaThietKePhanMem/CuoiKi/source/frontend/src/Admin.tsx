import { useState, type FormEvent } from 'react';
import { api, useResource } from './api';
import { Empty, ErrorBox, Field, Loading, Modal } from './components';
import type { Bay, Notify, ServiceItem, User } from './types';
import { money, roles, dateInput, statuses } from './utils';

export default function Admin({ page, notify, user }: { page: string; notify: Notify; user: User }) {
  if (page === '/admin/users') return <Users user={user} notify={notify}/>;
  if (page === '/admin/reports') return <Reports/>;
  return <Catalog notify={notify}/>;
}
function Catalog({ notify }: { notify: Notify }) {
  const [revision,setRevision] = useState(0), [edit,setEdit] = useState<ServiceItem | 'new' | null>(null), [error,setError] = useState('');
  const services = useResource<ServiceItem[]>('/admin/services',revision), bays = useResource<Bay[]>('/admin/bays',revision);
  const [busy,setBusy] = useState(false);
  async function toggle(b: Bay) {
    setBusy(true);setError('');
    try { await api(`/admin/bays/${b.id}`,'PATCH',{name:b.name,active:!b.active});setRevision(v => v + 1);notify('Đã cập nhật khoang sửa chữa.'); }
    catch (e) {setError((e as Error).message);} finally {setBusy(false);}
  }
  return <><div className="page-heading"><div><span className="eyebrow">QUẢN TRỊ DANH MỤC</span><h1>Dịch vụ & khoang sửa chữa</h1><p>Quản lý giá niêm yết, thời lượng và tài nguyên của gara.</p></div><button className="button primary" onClick={() => setEdit('new')}>+ Thêm dịch vụ</button></div>
    <section className="panel"><div className="section-heading"><h2>Danh mục dịch vụ</h2><span>Giá mới chỉ áp dụng cho lịch tạo sau khi thay đổi</span></div>{services.loading ? <Loading/> : services.error ? <ErrorBox>{services.error}</ErrorBox> : <div className="table-scroll"><table><thead><tr><th>Dịch vụ</th><th>Thời lượng</th><th>Đơn giá</th><th>Trạng thái</th><th/></tr></thead><tbody>{services.data?.map(s => <tr key={s.id}><td><strong>{s.name}</strong><small>{s.description}</small></td><td>{s.durationMinutes} phút</td><td>{money(s.price)}</td><td><span className={`status ${s.active ? 'status-confirmed' : ''}`}>{s.active ? 'Đang cung cấp' : 'Tạm ngưng'}</span></td><td><button className="text-button" onClick={() => setEdit(s)}>Chỉnh sửa</button></td></tr>)}</tbody></table></div>}</section>
    <section className="panel"><div className="section-heading"><h2>Khoang sửa chữa</h2><span>Không thể tắt khoang đang giữ lịch chưa kết thúc</span></div>{error && <ErrorBox>{error}</ErrorBox>}{bays.error && <ErrorBox>{bays.error}</ErrorBox>}<div className="bay-grid">{bays.data?.map(b => <div key={b.id} className="bay-card"><span className={`bay-light ${b.active ? 'on' : ''}`}/><h3>{b.name}</h3><p>{b.active ? 'Đang nhận lịch' : 'Tạm ngưng nhận lịch'}</p><button className="button secondary small" disabled={busy} onClick={() => toggle(b)}>{b.active ? 'Tạm ngưng' : 'Mở lại'}</button></div>)}</div></section>
    {edit && <ServiceEditor value={edit} close={() => setEdit(null)} saved={() => {setEdit(null);setRevision(v => v + 1);notify('Đã lưu dịch vụ.');}}/>}</>;
}
function ServiceEditor({ value,close,saved }: {value:ServiceItem | 'new';close:()=>void;saved:()=>void}) {
  const existing=value !== 'new';
  const [form,setForm]=useState(existing ? {name:value.name,description:value.description,price:String(value.price),durationMinutes:String(value.durationMinutes),active:value.active} : {name:'',description:'',price:'',durationMinutes:'30',active:true});
  const [error,setError]=useState(''),[busy,setBusy]=useState(false);
  async function submit(e:FormEvent) {e.preventDefault();setBusy(true);setError('');try {await api(`/admin/services${existing ? `/${value.id}` : ''}`,existing ? 'PATCH' : 'POST',{...form,price:Number(form.price),durationMinutes:Number(form.durationMinutes)});saved();}catch(e){setError((e as Error).message);}finally{setBusy(false);}}
  return <Modal title={existing ? 'Chỉnh sửa dịch vụ' : 'Thêm dịch vụ'} onClose={close}><form onSubmit={submit} className="stack-form"><Field label="Tên dịch vụ"><input required maxLength={120} value={form.name} onChange={e=>setForm({...form,name:e.target.value})}/></Field><Field label="Mô tả"><textarea maxLength={500} rows={3} value={form.description} onChange={e=>setForm({...form,description:e.target.value})}/></Field><div className="form-grid"><Field label="Đơn giá (VNĐ)"><input required type="number" min="0" max="999999999" step="1000" value={form.price} onChange={e=>setForm({...form,price:e.target.value})}/></Field><Field label="Thời lượng (phút)"><input required type="number" min="30" max="240" step="30" value={form.durationMinutes} onChange={e=>setForm({...form,durationMinutes:e.target.value})}/></Field></div><label className="check-label"><input type="checkbox" checked={form.active} onChange={e=>setForm({...form,active:e.target.checked})}/>Đang cung cấp</label>{error && <ErrorBox>{error}</ErrorBox>}<div className="form-actions"><button type="button" className="button secondary" onClick={close}>Đóng</button><button className="button primary" disabled={busy}>Lưu dịch vụ</button></div></form></Modal>;
}
function Users({user,notify}:{user:User;notify:Notify}) {
  const [revision,setRevision]=useState(0),[editing,setEditing]=useState<User|null>(null),[role,setRole]=useState(''),[active,setActive]=useState(true),[error,setError]=useState(''),[busy,setBusy]=useState(false);
  const result=useResource<User[]>('/admin/users',revision);
  async function save(e:FormEvent) {e.preventDefault();if(!editing)return;setBusy(true);setError('');try{await api(`/admin/users/${editing.id}`,'PATCH',{role,active});setEditing(null);setRevision(v=>v+1);notify('Đã cập nhật tài khoản.');}catch(e){setError((e as Error).message);}finally{setBusy(false);}}
  return <><div className="page-heading"><div><span className="eyebrow">QUẢN TRỊ HỆ THỐNG</span><h1>Tài khoản & phân quyền</h1><p>Thay đổi vai trò hoặc khóa tài khoản không còn sử dụng.</p></div></div><section className="panel">{result.loading ? <Loading/> : result.error ? <ErrorBox>{result.error}</ErrorBox> : <div className="table-scroll"><table><thead><tr><th>Thành viên</th><th>Liên hệ</th><th>Vai trò</th><th>Trạng thái</th><th/></tr></thead><tbody>{result.data?.map(u=><tr key={u.id}><td><strong>{u.fullName}</strong>{u.id===user.id && <small>Tài khoản của bạn</small>}</td><td>{u.email}<small>{u.phone}</small></td><td>{roles[u.role]}</td><td>{u.active ? 'Hoạt động' : 'Đã khóa'}</td><td><button className="text-button" disabled={u.id===user.id} onClick={()=>{setEditing(u);setRole(u.role);setActive(u.active);setError('');}}>Chỉnh sửa</button></td></tr>)}</tbody></table></div>}</section>
    {editing && <Modal title={`Cập nhật ${editing.fullName}`} onClose={()=>setEditing(null)}><form className="stack-form" onSubmit={save}><Field label="Vai trò"><select value={role} onChange={e=>setRole(e.target.value)}>{Object.entries(roles).map(([key,label])=><option key={key} value={key}>{label}</option>)}</select></Field><label className="check-label"><input type="checkbox" checked={active} onChange={e=>setActive(e.target.checked)}/>Tài khoản hoạt động</label><p className="note">Đổi vai trò bị từ chối nếu tài khoản còn lịch đang xử lý hoặc còn sở hữu xe khách hàng.</p>{error && <ErrorBox>{error}</ErrorBox>}<div className="form-actions"><button className="button secondary" type="button" onClick={()=>setEditing(null)}>Đóng</button><button className="button primary" disabled={busy}>Lưu thay đổi</button></div></form></Modal>}</>;
}
function Reports() {
  const [from,setFrom]=useState(dateInput()),[to,setTo]=useState(dateInput());
  const result=useResource<Array<Record<string,number|string>>>(`/admin/summary?from=${from}&to=${to}`);
  return <><div className="page-heading"><div><span className="eyebrow">THỐNG KÊ VẬN HÀNH</span><h1>Báo cáo lịch hẹn</h1><p>Tổng hợp theo trạng thái và ngày bắt đầu lịch. Giá trị dịch vụ là dự kiến, chưa phải doanh thu thu tiền.</p></div></div><section className="panel"><div className="filters"><Field label="Từ ngày"><input type="date" value={from} onChange={e=>setFrom(e.target.value)}/></Field><Field label="Đến ngày"><input type="date" min={from} value={to} onChange={e=>setTo(e.target.value)}/></Field></div>{result.loading ? <Loading/> : result.error ? <ErrorBox>{result.error}</ErrorBox> : !result.data?.length ? <Empty title="Chưa có số liệu trong khoảng ngày này"/> : <div className="table-scroll"><table><thead><tr><th>Trạng thái</th><th>Số lịch</th><th>Giá trị dịch vụ dự kiến</th></tr></thead><tbody>{result.data.map((row,index)=><tr key={index}><td>{statuses[String(row.status)] || String(row.status)}</td><td>{String(row.total ?? row.count ?? 0)}</td><td>{money(Number(row.estimated_amount ?? 0))}</td></tr>)}</tbody></table></div>}</section></>;
}
