import './style.css';

const $ = (id) => document.getElementById(id);
const form = $('booking-form');
let rooms = [];
let selectedRoom;
let submitting = false;
let agendaVersion = 0;
const zone = 'Asia/Ho_Chi_Minh';
const timeFormat = new Intl.DateTimeFormat('vi-VN', { timeZone: zone, hour: '2-digit', minute: '2-digit' });
const dateFormat = new Intl.DateTimeFormat('vi-VN', { timeZone: zone, day: '2-digit', month: '2-digit', year: 'numeric' });
const roomIcon = '<svg viewBox="0 0 32 32" fill="none" stroke="currentColor" stroke-width="1.5" aria-hidden="true"><path d="M5 13h22v4H5zM8 17v10m16-10v10M9 13V5h14v8M3 27h26"/></svg>';
const calendarIcon = '<svg viewBox="0 0 32 32" fill="none" stroke="currentColor" stroke-width="1.4" aria-hidden="true"><rect x="5" y="7" width="22" height="21" rx="3"/><path d="M10 4v7m12-7v7M5 14h22m-16 5h3m4 0h3m-10 5h3"/></svg>';

function vietnamDate(date) {
  const parts = new Intl.DateTimeFormat('en-GB', { timeZone: zone, year: 'numeric', month: '2-digit', day: '2-digit' }).formatToParts(date);
  const pick = (key) => parts.find((p) => p.type === key).value;
  return `${pick('year')}-${pick('month')}-${pick('day')}`;
}
const tomorrow = vietnamDate(new Date(Date.now() + 86400000));
$('startsAt').value = `${tomorrow}T09:00`;
$('endsAt').value = `${tomorrow}T10:00`;
$('agenda-date').value = tomorrow;
$('today-label').textContent = new Intl.DateTimeFormat('vi-VN', { timeZone: zone, weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' }).format(new Date());

async function api(path, options) {
  const response = await fetch(path, options);
  const data = await response.json();
  if (!response.ok) throw { ...data, status: response.status };
  return data;
}

function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}

function resetErrors() {
  for (const node of form.querySelectorAll('.field-error')) node.textContent = '';
  for (const node of form.querySelectorAll('[aria-invalid]')) node.removeAttribute('aria-invalid');
}

function fieldError(field, message) {
  const node = $(field);
  const error = $(`${field}-error`);
  if (node && error) { error.textContent = message; node.setAttribute('aria-invalid', 'true'); }
}

function message(title, body, error = false, id) {
  const result = $('result');
  result.replaceChildren(el('strong', '', title), el('p', '', body));
  result.classList.toggle('error', error);
  if (id) result.append(el('code', 'result-id', `Mã phiếu: ${id}`));
  result.hidden = false;
}

function setBusy(busy) {
  submitting = busy;
  $('booking-fields').disabled = busy || !selectedRoom;
  $('submit-button').replaceChildren(document.createTextNode(busy ? 'Đang ghi nhận…' : 'Đặt phòng '));
  if (!busy) {
    const arrow = el('span', '', '↗');
    arrow.setAttribute('aria-hidden', 'true');
    $('submit-button').append(arrow);
  }
  for (const button of $('rooms').querySelectorAll('button')) button.disabled = busy;
  form.setAttribute('aria-busy', String(busy));
}

function selectRoom(room) {
  if (submitting) return;
  selectedRoom = room;
  for (const node of $('rooms').children) node.setAttribute('aria-pressed', String(node.dataset.id === room.id));
  $('selected-room-tag').textContent = `Phòng ${room.code}`;
  $('capacity-note').textContent = `Tối đa ${room.capacity} người`;
  $('attendeeCount').max = room.capacity;
  $('agenda-room').textContent = room.code;
  $('booking-fields').disabled = false;
  $('result').hidden = true;
  resetErrors();
  loadAgenda();
}

function renderRooms() {
  $('rooms').replaceChildren();
  for (const room of rooms) {
    const button = el('button', 'room-card');
    button.type = 'button';
    button.dataset.id = room.id;
    button.setAttribute('aria-pressed', 'false');
    button.setAttribute('aria-label', `Chọn phòng ${room.code}, sức chứa ${room.capacity} người`);
    const icon = el('span', 'room-icon'); icon.innerHTML = roomIcon;
    const info = el('span', '');
    info.append(el('span', 'room-code', room.code), el('span', 'room-meta', `${room.capacity} chỗ · Đang hoạt động`));
    const dot = el('span', 'selection-dot'); dot.setAttribute('aria-hidden', 'true');
    button.append(icon, info, dot);
    button.addEventListener('click', () => selectRoom(room));
    $('rooms').append(button);
  }
  $('rooms').setAttribute('aria-busy', 'false');
  $('room-count').textContent = `${rooms.length} phòng đang hoạt động`;
  if (rooms.length) selectRoom(rooms[0]);
  else $('rooms').append(el('p', 'muted', 'Chưa có phòng hoạt động.'));
}

async function loadAgenda() {
  if (!selectedRoom || !$('agenda-date').value) return;
  const version = ++agendaVersion;
  const list = $('agenda-list');
  list.replaceChildren(el('p', 'muted', 'Đang tải lịch phòng…'));
  list.setAttribute('aria-busy', 'true');
  try {
    const query = new URLSearchParams({ roomId: selectedRoom.id, date: $('agenda-date').value });
    const bookings = await api(`/api/bookings?${query}`);
    if (version !== agendaVersion) return;
    list.replaceChildren();
    if (!bookings.length) {
      const empty = el('div', 'agenda-empty');
      const icon = el('span', ''); icon.innerHTML = calendarIcon;
      empty.append(icon, el('strong', '', 'Chưa có lịch đặt'), el('p', '', 'Phòng chưa có lượt đăng ký trong ngày này.'));
      list.append(empty);
    }
    for (const booking of bookings) {
      const item = el('div', 'agenda-item');
      const sameDay = vietnamDate(new Date(booking.startsAt)) === vietnamDate(new Date(booking.endsAt));
      const range = sameDay ? `${timeFormat.format(new Date(booking.startsAt))} – ${timeFormat.format(new Date(booking.endsAt))}`
        : `${dateFormat.format(new Date(booking.startsAt))} ${timeFormat.format(new Date(booking.startsAt))} → ${dateFormat.format(new Date(booking.endsAt))} ${timeFormat.format(new Date(booking.endsAt))}`;
      item.append(el('div', 'agenda-time', range), el('p', 'agenda-purpose', booking.purpose), el('span', 'agenda-count', `${booking.attendeeCount} người · Đã xác nhận`));
      list.append(item);
    }
  } catch (error) {
    if (version !== agendaVersion) return;
    list.replaceChildren(el('p', 'field-error', error.message || 'Chưa tải được lịch. Bấm nút tải lại để thử.'));
  } finally {
    if (version === agendaVersion) list.setAttribute('aria-busy', 'false');
  }
}

form.addEventListener('input', () => {
  $('result').hidden = true;
  $('purpose-count').textContent = `${$('purpose').value.length} / 200`;
  resetErrors();
});
$('startsAt').addEventListener('change', () => {
  if ($('startsAt').value) { $('agenda-date').value = $('startsAt').value.slice(0, 10); loadAgenda(); }
});
$('agenda-date').addEventListener('change', loadAgenda);
$('refresh-agenda').addEventListener('click', loadAgenda);

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  if (submitting || !selectedRoom) return;
  resetErrors();
  const startsAt = `${$('startsAt').value}:00+07:00`;
  const endsAt = `${$('endsAt').value}:00+07:00`;
  if (Date.parse(startsAt) <= Date.now()) { fieldError('startsAt', 'Thời gian bắt đầu phải ở trong tương lai.'); $('startsAt').focus(); return; }
  if (Date.parse(endsAt) <= Date.parse(startsAt)) { fieldError('endsAt', 'Kết thúc phải sau thời gian bắt đầu.'); $('endsAt').focus(); return; }
  if (!$('purpose').value.trim()) { fieldError('purpose', 'Vui lòng nhập mục đích sử dụng.'); $('purpose').focus(); return; }
  const payload = { roomId: selectedRoom.id, startsAt, endsAt, attendeeCount: Number($('attendeeCount').value), purpose: $('purpose').value.trim() };
  setBusy(true);
  try {
    const booking = await api('/api/bookings', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) });
    message('Đặt phòng thành công', `Phòng ${booking.roomCode} · ${timeFormat.format(new Date(booking.startsAt))} – ${timeFormat.format(new Date(booking.endsAt))}, ${dateFormat.format(new Date(booking.startsAt))} · ${booking.attendeeCount} người.`, false, booking.bookingId);
    $('agenda-date').value = vietnamDate(new Date(booking.startsAt));
    await loadAgenda();
  } catch (error) {
    if (error.status) {
      message(error.code === 'ROOM_CONFLICT' ? 'Khung giờ này đã có lịch đặt' : 'Chưa thể đặt phòng', error.message || 'Vui lòng kiểm tra lại thông tin.', true);
      for (const item of error.fieldErrors || []) fieldError(item.field, item.message);
      if (error.code === 'ROOM_CONFLICT') await loadAgenda();
    } else {
      message('Chưa xác định được kết quả', 'Kết nối bị gián đoạn. Hãy tải lại lịch để đối chiếu trước khi gửi một yêu cầu mới. Hệ thống không tự gửi lại yêu cầu.', true);
    }
  } finally { setBusy(false); }
});

async function initialize() {
  $('connection-error').hidden = true;
  $('room-count').textContent = 'Đang tải danh sách phòng';
  try {
    const [availableRooms, profile] = await Promise.all([api('/api/rooms'), api('/api/profile')]);
    rooms = availableRooms;
    $('profile-name').textContent = profile.fullName;
    $('avatar').textContent = profile.fullName.split(/\s+/).slice(-2).map((s) => s[0]).join('');
    renderRooms();
  } catch {
    $('connection-error').hidden = false;
    $('room-count').textContent = 'Chưa tải được dữ liệu';
    $('profile-name').textContent = 'Chưa kết nối';
  }
}
$('retry-load').addEventListener('click', initialize);
initialize();
