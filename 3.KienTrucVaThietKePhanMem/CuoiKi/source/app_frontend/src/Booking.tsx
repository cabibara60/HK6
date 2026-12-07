import { useEffect, useRef, useState } from 'react';
import { api, ApiError, useResource } from './api';
import { Empty, ErrorBox, Field, Loading } from './components';
import type { Appointment, Available, Notify, ServiceItem, User, Vehicle } from './types';
import { dateInput, dateText, money, time, tomorrow } from './utils';
import './booking.css';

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
  const bookedVehicle = vehicles.data?.find(v => String(v.id) === vehicle);
  return <div className="workshop-booking">
    <header className="workshop-banner">
      <div>
        <h1>{staff ? 'Tạo lịch cho khách hàng' : 'Đặt lịch sửa chữa xe'}</h1>
        <p>Chọn hạng mục cần làm và giờ mang xe đến gara.</p>
      </div>
      <div className="workshop-photo" aria-hidden="true"/>
    </header>

    <form className="workshop-form" onSubmit={submit}>
      <div className="workshop-details">
        <section className="workshop-section" aria-labelledby="booking-vehicle-heading">
          <h2 id="booking-vehicle-heading">Xe mang đến</h2>
          {staff && <Field label="Khách hàng">
            <select value={customer} onChange={e => setCustomer(e.target.value)} required>
              <option value="">Chọn khách hàng</option>
              {customers.data?.map(c => <option key={c.id} value={c.id}>{c.fullName} · {c.email}</option>)}
            </select>
          </Field>}
          {customers.error && <ErrorBox>{customers.error}</ErrorBox>}
          {vehicles.error && <ErrorBox>{vehicles.error}</ErrorBox>}
          {vehicles.loading ? <Loading/> : vehicles.data?.length ? <Field label="Xe trong hồ sơ">
            <select value={vehicle} onChange={e => setVehicle(e.target.value)} required>
              <option value="">Chọn xe</option>
              {vehicles.data.map(v => <option key={v.id} value={v.id}>{v.brand} {v.model} · {v.plate}</option>)}
            </select>
          </Field> : <Empty title={staff && !customer ? 'Chọn khách hàng trước' : 'Chưa có xe trong hồ sơ'}
            action={!staff && <button type="button" className="button secondary" onClick={() => navigate('/vehicles')}>Thêm xe của bạn</button>}>
            {staff ? 'Khách hàng cần có tài khoản và xe trong hệ thống.' : 'Thêm thông tin xe trước khi đặt lịch.'}
          </Empty>}
        </section>

        <section className="workshop-section" aria-labelledby="booking-services-heading">
          <h2 id="booking-services-heading">Dịch vụ cần làm</h2>
          {services.error && <ErrorBox>{services.error}</ErrorBox>}
          {services.loading ? <Loading/> : <div className="workshop-services">
            {services.data?.map(service => <label key={service.id} className="workshop-service">
              <input type="checkbox" checked={selected.includes(service.id)} onChange={() => toggle(service.id)}/>
              <span><strong>{service.name}</strong><small>{service.durationMinutes} phút · {service.description}</small></span>
              <b>{money(service.price)}</b>
            </label>)}
          </div>}
        </section>
        <section className="workshop-section">
          <Field label="Ghi chú cho gara (tùy chọn)">
            <textarea rows={3} value={note} onChange={e => setNote(e.target.value)} maxLength={1000}
              placeholder="Ví dụ: Phanh phát ra tiếng kêu khi giảm tốc…"/>
          </Field>
        </section>
      </div>

      <div className="workshop-schedule">
        <section className="workshop-section" aria-labelledby="booking-timing-heading">
          <h2 id="booking-timing-heading">Ngày giờ đến gara</h2>
          <Field label="Ngày đến gara">
            <input type="date" value={date} min={dateInput()} max={dateInput(new Date(Date.now()+30*86400000))}
              onChange={e => { if (e.target.value) setDate(e.target.value); }} required/>
          </Field>
          <p className="workshop-hours">Nhận xe 08:00–12:00 và 13:00–17:00.</p>
          {!selected.length ? <p className="workshop-hint">Chọn dịch vụ để xem các khung giờ phù hợp.</p>
            : available.loading ? <Loading/>
            : available.error ? <ErrorBox>{available.error}</ErrorBox>
            : !available.data?.length ? <Empty title="Chưa có khung giờ phù hợp">Thử một ngày khác hoặc giảm thời lượng dịch vụ.</Empty>
            : <div className="workshop-slots" role="group" aria-label="Giờ hẹn">
              {available.data.map(option => <button key={option.startAt} type="button"
                onClick={() => setSlot(option.startAt)} aria-pressed={slot === option.startAt}>{time(option.startAt)}</button>)}
            </div>}
        </section>

        <aside className="workshop-section workshop-summary">
          <h2>Lịch hẹn dự kiến</h2>
          <dl>
            <div><dt>Biển số</dt><dd>{bookedVehicle?.plate ?? 'Chưa chọn xe'}</dd></div>
            <div>
              <dt>Ngày giờ</dt>
              <dd>{slot ? <>
                {dateText(slot)}
                <small>{time(slot)} – {time(new Date(new Date(slot).getTime() + duration * 60000).toISOString())}</small>
              </> : 'Chưa chọn giờ'}</dd>
            </div>
            <div><dt>Thời lượng</dt><dd>{duration ? duration + ' phút' : '—'}</dd></div>
            {chosen.map(service => <div key={service.id}>
              <dt>{service.name}</dt><dd>{money(service.price)}</dd>
            </div>)}
            <div className="workshop-total"><dt>Tạm tính</dt><dd>{money(total)}</dd></div>
          </dl>
          {duration > 240 && <ErrorBox>Thời lượng vượt một buổi làm việc. Vui lòng giảm dịch vụ.</ErrorBox>}
          {error && <ErrorBox>{error}</ErrorBox>}
          <button className="workshop-confirm" disabled={busy || !vehicle || !slot || !selected.length || duration > 240}>
            {busy ? 'Đang gửi yêu cầu…' : 'Xác nhận đặt lịch'}
          </button>
          <p className="workshop-hours">Thanh toán tại gara. Giá cuối cùng được xác nhận sau khi kiểm tra xe.</p>
          <p className="workshop-hours">Có thể đổi hoặc hủy trước giờ hẹn ít nhất 2 giờ.</p>
        </aside>
      </div>
    </form>
  </div>;
}
