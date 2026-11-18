import { useState, type FormEvent } from 'react';
import { api, useResource } from './api';
import { Empty, ErrorBox, Field, Icon, Loading, Modal, Status } from './components';
import type { Appointment, Detail as AppointmentDetail, Notify, Page, User } from './types';
import { canCustomerChange, dateText, localInput, money, statuses, time, toInstant } from './utils';

export default function Appointments({ user, notify, navigate }: { user: User; notify: Notify; navigate: (path: string) => void }) {
  const customer = user.role === 'CUSTOMER', technician = user.role === 'TECHNICIAN';
  const base = customer ? '/appointments' : technician ? '/technician/appointments' : '/staff/appointments';
  const [date, setDate] = useState(''), [status, setStatus] = useState(''), [page, setPage] = useState(0);
  const [revision, setRevision] = useState(0), [selected, setSelected] = useState<number | null>(null);
  const query = new URLSearchParams({ page: String(page), size: '10', ...(date ? { date } : {}), ...(status ? { status } : {}) });
  const result = useResource<Page>(`${base}?${query}`, revision);
  return <><div className="page-heading"><div><span className="eyebrow">{customer ? 'LỊCH HẸN CỦA BẠN' : 'VẬN HÀNH GARA'}</span><h1>{customer ? 'Lịch của tôi' : technician ? 'Công việc được giao' : 'Lịch điều phối'}</h1><p>Theo dõi lịch hẹn và cập nhật tiến độ sửa chữa.</p></div>{!technician && <button className="button primary" onClick={() => navigate('/booking')}><Icon name="plus"/>Đặt lịch mới</button>}</div>
    <section className="panel"><div className="filters"><Field label="Ngày hẹn"><input type="date" value={date} onChange={e => { setDate(e.target.value); setPage(0); }}/></Field><Field label="Trạng thái"><select value={status} onChange={e => { setStatus(e.target.value); setPage(0); }}><option value="">Tất cả trạng thái</option>{Object.entries(statuses).map(([key,label]) => <option key={key} value={key}>{label}</option>)}</select></Field><button className="button secondary" onClick={() => setRevision(v => v + 1)}>Làm mới</button></div>
      {result.loading ? <Loading/> : result.error ? <ErrorBox>{result.error}</ErrorBox> : result.data?.items.length ? <><div className="table-scroll"><table><thead><tr><th>Mã lịch / khách hàng</th><th>Xe</th><th>Thời gian</th><th>Khoang / kỹ thuật viên</th><th>Trạng thái</th><th/></tr></thead><tbody>{result.data.items.map(a => <tr key={a.id}><td><strong>{a.code}</strong><small>{a.customerName}</small></td><td><strong>{a.plate}</strong><small>{a.vehicleName}</small></td><td>{dateText(a.startAt)}<small>{time(a.startAt)} – {time(a.endAt)}</small></td><td>{a.bayName}<small>{a.technicianName || 'Chưa phân công'}</small></td><td><Status value={a.status}/></td><td><button className="text-button" onClick={() => setSelected(a.id)}>Chi tiết →</button></td></tr>)}</tbody></table></div><div className="pagination"><span>{result.data.items.length} lịch trên trang này</span><button disabled={page === 0} className="button secondary small" onClick={() => setPage(p => p - 1)}>Trước</button><span>Trang {page + 1}</span><button disabled={!result.data.hasNext} className="button secondary small" onClick={() => setPage(p => p + 1)}>Sau</button></div></> : <Empty title="Chưa có lịch hẹn phù hợp">Thử thay đổi bộ lọc hoặc tạo lịch hẹn mới.</Empty>}
    </section>{selected !== null && <Detail id={selected} base={base} user={user} notify={notify} close={() => setSelected(null)} changed={() => setRevision(v => v + 1)}/>}</>;
}

function Detail({ id, base, user, close, changed, notify }: { id: number; base: string; user: User; close: () => void; changed: () => void; notify: Notify }) {
  const [revision,setRevision] = useState(0), [action,setAction] = useState(''), [busy,setBusy] = useState(false), [error,setError] = useState('');
  const data = useResource<AppointmentDetail>(`${base}/${id}`,revision);
  const customer = user.role === 'CUSTOMER', technician = user.role === 'TECHNICIAN';
  const staff = !customer && !technician;
  const people = useResource<User[]>(staff ? '/staff/technicians' : null);
  const [note,setNote] = useState(''), [local,setLocal] = useState(''), [person,setPerson] = useState('');
  const a = data.data?.appointment;
  async function submit(e: FormEvent) {
    e.preventDefault(); if (!a) return; setBusy(true); setError('');
    try {
      const payload: Record<string, unknown> = { expectedVersion: a.version };
      let path = `${base}/${id}/${action}`, method = 'POST';
      if (action === 'reschedule') { payload.startAt = toInstant(local); payload.reason = note; method = 'PATCH'; }
      else if (action === 'cancel') payload.reason = note;
      else if (action === 'assignment') { payload.technicianId = Number(person); method = 'PATCH'; }
      else if (action === 'extension') { payload.endAt = toInstant(local); payload.reason = note; method = 'PATCH'; }
      else { path = `/staff/appointments/${id}/transitions`; payload.status = action; payload.note = note; }
      await api<Appointment>(path,method,payload);
      setAction(''); setNote(''); setRevision(v => v + 1); changed(); notify('Đã cập nhật lịch hẹn.');
    } catch (e) { setError((e as Error).message); setRevision(v => v + 1); changed(); }
    finally { setBusy(false); }
  }
  const startAction = (value: string) => { setAction(value); setNote(''); setError(''); setLocal(a ? localInput(value === 'extension' ? a.endAt : a.startAt) : ''); setPerson(a?.technicianId ? String(a.technicianId) : ''); };
  return <Modal title={a ? `Lịch hẹn ${a.code}` : 'Chi tiết lịch hẹn'} onClose={close}>{data.loading ? <Loading/> : data.error ? <ErrorBox>{data.error}</ErrorBox> : a && <>
    <div className="detail-banner"><Status value={a.status}/><span>{dateText(a.startAt)} · {time(a.startAt)} – {time(a.endAt)}</span></div>
    <dl className="detail-grid"><div><dt>Khách hàng</dt><dd>{a.customerName}</dd></div><div><dt>Phương tiện</dt><dd>{a.plate} · {a.vehicleName}</dd></div><div><dt>Khoang sửa chữa</dt><dd>{a.bayName}</dd></div><div><dt>Kỹ thuật viên</dt><dd>{a.technicianName || 'Chưa phân công'}</dd></div></dl>
    <h3>Dịch vụ đã đăng ký</h3><div className="detail-services">{data.data?.services.map(s => <div key={s.serviceId}><span>{s.name}<small>{s.durationMinutes} phút</small></span><strong>{money(s.price)}</strong></div>)}</div><div className="summary-total"><span>Tổng dự kiến</span><strong>{money(a.estimatedTotal)}</strong></div>
    {a.note && <p className="note"><strong>Ghi chú của khách:</strong> {a.note}</p>}{a.repairNote && <p className="note"><strong>Kết quả sửa chữa:</strong> {a.repairNote}</p>}
    {!action && <div className="action-row">
      {(customer ? canCustomerChange(a.status,a.startAt) : staff && ['PENDING','CONFIRMED'].includes(a.status)) && <><button className="button secondary" onClick={() => startAction('reschedule')}>Đổi lịch</button><button className="button danger" onClick={() => startAction('cancel')}>Hủy lịch</button></>}
      {staff && a.status === 'PENDING' && <><button className="button primary" onClick={() => startAction('CONFIRMED')}>Xác nhận lịch</button><button className="button danger" onClick={() => startAction('REJECTED')}>Từ chối</button></>}
      {staff && ['CONFIRMED','CHECKED_IN'].includes(a.status) && <button className="button secondary" onClick={() => startAction('assignment')}>Phân công kỹ thuật viên</button>}
      {staff && a.status === 'CONFIRMED' && <><button className="button primary" onClick={() => startAction('CHECKED_IN')}>Tiếp nhận xe</button><button className="button secondary" onClick={() => startAction('NO_SHOW')}>Khách không đến</button></>}
      {technician && a.status === 'CHECKED_IN' && <button className="button primary" onClick={() => startAction('IN_PROGRESS')}>Bắt đầu sửa chữa</button>}
      {technician && a.status === 'IN_PROGRESS' && <button className="button primary" onClick={() => startAction('READY')}>Ghi kết quả / chờ bàn giao</button>}
      {staff && a.status === 'READY' && <button className="button primary" onClick={() => startAction('COMPLETED')}>Hoàn tất bàn giao</button>}
      {staff && ['CONFIRMED','CHECKED_IN','IN_PROGRESS','READY'].includes(a.status) && <button className="button secondary" onClick={() => startAction('extension')}>Gia hạn thời gian</button>}
    </div>}
    {customer && !canCustomerChange(a.status,a.startAt) && ['PENDING','CONFIRMED'].includes(a.status) && <p className="note">Đã qua hạn đổi/hủy trực tuyến. Vui lòng liên hệ lễ tân.</p>}
    {action && <form onSubmit={submit} className="action-form"><h3>{({reschedule:'Đổi thời gian',cancel:'Hủy lịch',assignment:'Phân công kỹ thuật viên',extension:'Gia hạn thời gian'} as Record<string,string>)[action] || statuses[action]}</h3>
      {['reschedule','extension'].includes(action) && <Field label={action === 'extension' ? 'Giờ kết thúc mới (giờ Việt Nam)' : 'Giờ bắt đầu mới (giờ Việt Nam)'} hint="Chọn mốc 00 hoặc 30 phút. Hệ thống kiểm tra chỗ trống khi lưu."><input required type="datetime-local" step="1800" value={local} onChange={e => setLocal(e.target.value)}/></Field>}
      {action === 'assignment' ? <Field label="Kỹ thuật viên"><select value={person} onChange={e => setPerson(e.target.value)} required><option value="">Chọn kỹ thuật viên</option>{people.data?.map(p => <option key={p.id} value={p.id}>{p.fullName}</option>)}</select></Field> : <Field label={action === 'READY' ? 'Kết quả sửa chữa' : 'Lý do / ghi chú'}><textarea value={note} maxLength={action === 'READY' ? 2000 : 1000} required={['cancel','REJECTED','READY','extension'].includes(action) || (!customer && action === 'reschedule')} rows={3} onChange={e => setNote(e.target.value)}/></Field>}
      {error && <ErrorBox>{error}</ErrorBox>}<div className="form-actions"><button type="button" className="button secondary" disabled={busy} onClick={() => setAction('')}>Quay lại</button><button className="button primary" disabled={busy}>{busy ? 'Đang lưu…' : 'Xác nhận cập nhật'}</button></div></form>}
    <h3>Lịch sử thay đổi</h3><ol className="timeline">{data.data?.history.map(h => <li key={h.id}><strong>{h.action}</strong><span>{dateText(h.createdAt)} · {time(h.createdAt)} · {h.actorName}</span>{h.detail && <p>{h.detail}</p>}</li>)}</ol>
  </>}</Modal>;
}
