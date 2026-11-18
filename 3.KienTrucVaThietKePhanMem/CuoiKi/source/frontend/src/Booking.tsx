import { useEffect, useRef, useState } from 'react';
import { api, ApiError, useResource } from './api';
import { Empty, ErrorBox, Field, Icon, Loading } from './components';
import type { Appointment, Available, Notify, ServiceItem, User, Vehicle } from './types';
import { dateInput, dateText, money, time, tomorrow } from './utils';

export default function Booking({ user, notify, navigate }: { user: User; notify: Notify; navigate: (path: string) => void }) {
  const staff = user.role !== 'CUSTOMER';
  const [customer,setCustomer] = useState(staff ? '' : String(user.id)), [vehicle,setVehicle] = useState('');
  const [selected,setSelected] = useState<number[]>([]), [date,setDate] = useState(tomorrow), [slot,setSlot] = useState(''), [note,setNote] = useState('');
  const [busy,setBusy] = useState(false), [error,setError] = useState(''), [refresh,setRefresh] = useState(0);
  const requestKey = useRef(crypto.randomUUID());
  const customers = useResource<User[]>(staff ? '/staff/customers' : null);
  const services = useResource<ServiceItem[]>('/services');
  const vehicles = useResource<Vehicle[]>(staff ? customer ? `/staff/customers/${customer}/vehicles` : null : '/vehicles');
  const available = useResource<Available[]>(selected.length ? `/availability?date=${date}&serviceIds=${[...selected].sort((a,b) => a-b).join(',')}` : null,refresh);
  useEffect(() => { setSlot(''); }, [date,selected]);
  useEffect(() => { setVehicle(''); }, [customer]);
  useEffect(() => { requestKey.current = crypto.randomUUID(); }, [customer,vehicle,selected,date,slot,note]);
  const chosen = services.data?.filter(s => selected.includes(s.id)) || [];
  const total = chosen.reduce((sum,s) => sum+s.price,0), duration = chosen.reduce((sum,s) => sum+s.durationMinutes,0);
  function toggle(id: number) { setSelected(ids => ids.includes(id) ? ids.filter(x => x !== id) : [...ids,id]); }
  async function submit(event: React.FormEvent) {
    event.preventDefault();setBusy(true);setError('');
    try {
      const body = { vehicleId: Number(vehicle), serviceIds: selected, startAt: slot, note, ...(staff ? { customerId: Number(customer) } : {}) };
      const created = await api<Appointment>(staff ? '/staff/appointments' : '/appointments','POST',body,{ 'Idempotency-Key': requestKey.current });
      notify(`Đã tạo lịch ${created.code}. Gara sẽ xác nhận lịch hẹn của bạn.`); navigate(staff ? '/staff/calendar' : '/appointments');
    } catch (error) {
      if (error instanceof ApiError) {
        setError(error.message);
        if (['SLOT_UNAVAILABLE','VEHICLE_UNAVAILABLE'].includes(error.code)) { setSlot(''); setRefresh(n => n+1); }
      } else setError('Chưa xác định được kết quả gửi. Kiểm tra danh sách lịch hoặc thử lại mà không đổi thông tin.');
    } finally { setBusy(false); }
  }
  return <><div className="page-heading"><div><span className="eyebrow">MỘT LỊCH HẸN, MỘT HÀNH TRÌNH AN TÂM</span><h1>{staff ? 'Tạo lịch cho khách hàng' : 'Đặt lịch sửa chữa'}</h1><p>Chọn dịch vụ và khung giờ phù hợp. Chúng tôi sẽ chuẩn bị trước khi bạn đến.</p></div></div>
    <form className="booking-layout" onSubmit={submit}><div className="booking-main">
      <section className="panel"><h2><span className="step-number">01</span>Xe cần chăm sóc</h2>
        {staff && <Field label="Khách hàng"><select value={customer} onChange={e => setCustomer(e.target.value)} required><option value="">Chọn khách hàng</option>{customers.data?.map(c => <option key={c.id} value={c.id}>{c.fullName} · {c.email}</option>)}</select></Field>}
        {customers.error && <ErrorBox>{customers.error}</ErrorBox>}{vehicles.error && <ErrorBox>{vehicles.error}</ErrorBox>}
        {vehicles.loading ? <Loading/> : vehicles.data?.length ? <div className="select-vehicle">{vehicles.data.map(v => <label key={v.id} className={`vehicle-option ${vehicle === String(v.id) ? 'selected' : ''}`}><input type="radio" name="vehicle" value={v.id} checked={vehicle === String(v.id)} onChange={() => setVehicle(String(v.id))} required/><Icon name="car" size={32}/><span><strong>{v.brand} {v.model}</strong><small>{v.plate}</small></span><span className="radio-indicator"/></label>)}</div> : <Empty title={staff && !customer ? 'Chọn khách hàng trước' : 'Chưa có xe trong hồ sơ'} action={!staff && <button type="button" className="button secondary" onClick={() => navigate('/vehicles')}>Thêm xe của bạn</button>}>{staff ? 'Khách hàng cần có tài khoản và xe trong hệ thống.' : 'Thêm thông tin xe trước khi chọn dịch vụ.'}</Empty>}
      </section>
      <section className="panel"><h2><span className="step-number">02</span>Dịch vụ sửa chữa</h2><p className="muted">Bạn có thể chọn nhiều dịch vụ cho cùng một lần hẹn.</p>
        {services.error && <ErrorBox>{services.error}</ErrorBox>}{services.loading ? <Loading/> : <div className="booking-services">{services.data?.map(s => <label key={s.id} className={`booking-service ${selected.includes(s.id) ? 'selected' : ''}`}><input type="checkbox" checked={selected.includes(s.id)} onChange={() => toggle(s.id)}/><span className="check-indicator">{selected.includes(s.id) && <Icon name="check" size={14}/>}</span><span><strong>{s.name}</strong><small>{s.durationMinutes} phút · {s.description}</small></span><b>{money(s.price)}</b></label>)}</div>}
      </section>
      <section className="panel"><h2><span className="step-number">03</span>Ngày và giờ hẹn</h2><div className="date-picker-row"><Field label="Ngày đến gara"><input type="date" value={date} min={dateInput()} max={dateInput(new Date(Date.now()+30*86400000))} onChange={e => { if(e.target.value) setDate(e.target.value); }} required/></Field><span className="muted"><Icon name="clock" size={18}/>08–12h và 13–17h</span></div>
        {!selected.length ? <p className="hint">Chọn dịch vụ để xem các khung giờ phù hợp.</p> : available.loading ? <Loading/> : available.error ? <ErrorBox>{available.error}</ErrorBox> : !available.data?.length ? <Empty title="Chưa có khung giờ phù hợp">Thử một ngày khác hoặc giảm thời lượng dịch vụ.</Empty> : <div className="slot-grid">{available.data.map(s => <button type="button" key={s.startAt} className={`slot ${slot === s.startAt ? 'chosen' : ''}`} onClick={() => setSlot(s.startAt)} aria-pressed={slot === s.startAt}>{time(s.startAt)}</button>)}</div>}
        <Field label="Mô tả tình trạng xe (không bắt buộc)"><textarea rows={3} value={note} onChange={e => setNote(e.target.value)} maxLength={1000} placeholder="Ví dụ: Phanh phát ra tiếng kêu khi giảm tốc…"/></Field>
      </section>
    </div><aside className="booking-summary"><div className="panel"><span className="eyebrow">KIỂM TRA TRƯỚC KHI GỬI</span><h2>Lịch hẹn của bạn</h2><div className="summary-date"><Icon name="calendar" size={27}/><div><strong>{slot ? dateText(slot) : 'Chưa chọn giờ'}</strong><span>{slot ? `${time(slot)} – ${time(new Date(new Date(slot).getTime()+duration*60000).toISOString())}` : 'Chọn khung giờ bên trái'}</span></div></div>
      <div className="summary-items">{chosen.length ? chosen.map(s => <div key={s.id}><span>{s.name}</span><strong>{money(s.price)}</strong></div>) : <p className="muted">Các dịch vụ đã chọn sẽ xuất hiện tại đây.</p>}</div><div className="summary-total"><span>Tổng dự kiến<small>{chosen.length} dịch vụ · {duration} phút</small></span><strong>{money(total)}</strong></div>
      {duration > 240 && <ErrorBox>Thời lượng vượt một buổi làm việc. Vui lòng giảm dịch vụ.</ErrorBox>}{error && <ErrorBox>{error}</ErrorBox>}
      <button className="button primary full" disabled={busy || !vehicle || !slot || !selected.length || duration > 240}>{busy ? 'Đang gửi yêu cầu…' : 'Xác nhận đặt lịch'}<Icon name="arrow"/></button><p className="summary-note">Thanh toán tại gara. Giá cuối cùng được xác nhận sau khi kiểm tra xe.</p>
    </div><div className="policy-note"><Icon name="clock"/><p>Đổi hoặc hủy trước giờ hẹn ít nhất <strong>2 giờ</strong>. Lịch được giữ chỗ khi hệ thống xác nhận tạo thành công.</p></div></aside></form>
  </>;
}
