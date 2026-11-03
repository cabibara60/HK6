import { useEffect, useState, type FormEvent } from "react";
import { Link, NavLink } from "react-router-dom";
import { api, dateTime, message, money, today } from "./api";
import { Notice, BookingTable } from "./components";
import type {
  BookingSummary,
  Closure,
  Court,
  Equipment,
  Page,
  Summary,
} from "./types";

function AdminNav() {
  return (
    <nav className="admin-nav" aria-label="Quản trị">
      <NavLink to="/admin" end>
        Lịch & vận hành
      </NavLink>
      <NavLink to="/admin/catalog">Sân & dụng cụ</NavLink>
      <NavLink to="/admin/closures">Lịch đóng sân</NavLink>
    </nav>
  );
}
export function AdminPage() {
  const [date, setDate] = useState(today()),
    [status, setStatus] = useState(""),
    [page, setPage] = useState(0);
  const [bookings, setBookings] = useState<Page<BookingSummary> | null>(null),
    [summary, setSummary] = useState<Summary | null>(null);
  const [error, setError] = useState("");
  useEffect(() => {
    let live = true;
    setBookings(null);
    setSummary(null);
    Promise.all([
      api<Page<BookingSummary>>(
        "/admin/bookings?date=" +
          date +
          "&page=" +
          page +
          (status ? "&status=" + status : ""),
      ),
      api<Summary>("/admin/summary?date=" + date),
    ])
      .then(([b, s]) => {
        if (live) {
          setBookings(b);
          setSummary(s);
          setError("");
        }
      })
      .catch((e) => live && setError(message(e)));
    return () => {
      live = false;
    };
  }, [date, status, page]);
  return (
    <section className="page">
      <p className="eyebrow">QUẦY ĐIỀU HÀNH</p>
      <div className="page-heading">
        <h1>Lịch & vận hành</h1>
        <label>
          Ngày xem
          <input
            type="date"
            value={date}
            onChange={(e) => {
              if (e.target.value) {
                setDate(e.target.value);
                setPage(0);
              }
            }}
          />
        </label>
      </div>
      <AdminNav />
      <Notice error={error} />
      {summary && (
        <div className="metrics">
          <div>
            <span>Đơn trong ngày</span>
            <strong>
              {Object.values(summary.bookingsByStatus).reduce<number>(
                (a, b) => a + Number(b),
                0,
              )}
            </strong>
          </div>
          <div>
            <span>Đang sử dụng</span>
            <strong>{summary.bookingsByStatus.CHECKED_IN}</strong>
          </div>
          <div>
            <span>Tiền đã thu trong ngày</span>
            <strong>{money(summary.collectedAmount)}</strong>
          </div>
          <div>
            <span>Dụng cụ chưa trả hiện tại</span>
            <strong>{summary.outstandingEquipment}</strong>
          </div>
        </div>
      )}
      <div className="section-title">
        <h2>Danh sách đặt sân</h2>
        <label>
          <span className="sr-only">Lọc trạng thái</span>
          <select
            value={status}
            onChange={(e) => {
              setStatus(e.target.value);
              setPage(0);
            }}
          >
            <option value="">Tất cả trạng thái</option>
            <option value="CONFIRMED">Đã xác nhận</option>
            <option value="CHECKED_IN">Đang sử dụng</option>
            <option value="COMPLETED">Hoàn tất</option>
            <option value="CANCELLED">Đã hủy</option>
          </select>
        </label>
      </div>
      {bookings ? (
        <BookingTable page={bookings} changePage={setPage} />
      ) : (
        !error && <p role="status">Đang tải lịch…</p>
      )}
      <p className="muted small">
        Mở chi tiết đơn để nhận sân, giao/trả dụng cụ, thu tiền và hoàn tất.
        Tiền thu tính theo thời điểm nhận tiền, không theo ngày đặt sân.
      </p>
    </section>
  );
}
export function CatalogPage() {
  const [courts, setCourts] = useState<Court[]>([]),
    [equipment, setEquipment] = useState<Equipment[]>([]);
  const [court, setCourt] = useState<Court | null>(null),
    [item, setItem] = useState<Equipment | null>(null);
  const [error, setError] = useState(""),
    [success, setSuccess] = useState(""),
    [busy, setBusy] = useState(false),
    [revision, setRevision] = useState(0);
  useEffect(() => {
    let live = true;
    Promise.all([
      api<Court[]>("/admin/courts"),
      api<Equipment[]>("/admin/equipment-types"),
    ])
      .then(([c, e]) => {
        if (live) {
          setCourts(c);
          setEquipment(e);
        }
      })
      .catch((e) => live && setError(message(e)));
    return () => {
      live = false;
    };
  }, [revision]);
  async function save(
    e: FormEvent<HTMLFormElement>,
    kind: "court" | "equipment",
  ) {
    e.preventDefault();
    setBusy(true);
    setError("");
    setSuccess("");
    const data = Object.fromEntries(new FormData(e.currentTarget));
    const selected = kind === "court" ? court : item;
    const body =
      kind === "court"
        ? {
            name: data.name,
            imageUrl: null,
            hourlyPrice: data.price,
            active: data.active === "on",
          }
        : {
            name: data.name,
            rentalPrice: data.price,
            totalQuantity: Number(data.quantity),
            active: data.active === "on",
          };
    try {
      await api(
        "/admin/" +
          (kind === "court" ? "courts" : "equipment-types") +
          (selected ? "/" + selected.id : ""),
        selected ? "PATCH" : "POST",
        body,
      );
      setSuccess("Đã lưu " + (kind === "court" ? "sân." : "dụng cụ."));
      setCourt(null);
      setItem(null);
      setRevision((r) => r + 1);
    } catch (e) {
      setError(message(e));
    } finally {
      setBusy(false);
    }
  }
  return (
    <section className="page">
      <p className="eyebrow">QUẦY ĐIỀU HÀNH</p>
      <h1>Sân & dụng cụ</h1>
      <AdminNav />
      <Notice error={error} success={success} />
      <div className="catalog-columns">
        <section>
          <h2>Danh mục sân</h2>
          <div className="catalog-list">
            {courts.map((c) => (
              <button
                className={
                  "catalog-row " + (court?.id === c.id ? "selected" : "")
                }
                key={c.id}
                onClick={() => setCourt(c)}
              >
                <span>
                  <strong>{c.name}</strong>
                  <small>{c.active ? "Đang mở" : "Ngừng nhận đơn"}</small>
                </span>
                <span>{money(c.hourlyPrice)} / giờ</span>
              </button>
            ))}
          </div>
          <form
            className="panel editor"
            key={"court-" + (court?.id || "new") + revision}
            onSubmit={(e) => save(e, "court")}
          >
            <div className="section-title">
              <h3>{court ? "Sửa " + court.name : "Thêm sân"}</h3>
              {court && (
                <button
                  type="button"
                  className="text-button"
                  onClick={() => setCourt(null)}
                >
                  Thêm mới
                </button>
              )}
            </div>
            <label>
              Tên sân
              <input
                name="name"
                defaultValue={court?.name}
                maxLength={100}
                required
              />
            </label>
            <label>
              Giá mỗi giờ (VND)
              <input
                name="price"
                type="number"
                min="1"
                max="99999999999999"
                step="1"
                defaultValue={court?.hourlyPrice || "100000"}
                required
              />
            </label>
            <label className="checkbox">
              <input
                name="active"
                type="checkbox"
                defaultChecked={court?.active ?? true}
              />
              Mở nhận đơn
            </label>
            <button disabled={busy}>Lưu sân</button>
          </form>
        </section>
        <section>
          <h2>Danh mục dụng cụ</h2>
          <div className="catalog-list">
            {equipment.map((e) => (
              <button
                className={
                  "catalog-row " + (item?.id === e.id ? "selected" : "")
                }
                key={e.id}
                onClick={() => setItem(e)}
              >
                <span>
                  <strong>{e.name}</strong>
                  <small>
                    {e.totalQuantity} chiếc ·{" "}
                    {e.active ? "Đang cho thuê" : "Ngừng cho thuê"}
                  </small>
                </span>
                <span>{money(e.rentalPrice)}</span>
              </button>
            ))}
          </div>
          <form
            className="panel editor"
            key={"item-" + (item?.id || "new") + revision}
            onSubmit={(e) => save(e, "equipment")}
          >
            <div className="section-title">
              <h3>{item ? "Sửa dụng cụ" : "Thêm dụng cụ"}</h3>
              {item && (
                <button
                  type="button"
                  className="text-button"
                  onClick={() => setItem(null)}
                >
                  Thêm mới
                </button>
              )}
            </div>
            <label>
              Tên dụng cụ
              <input
                name="name"
                defaultValue={item?.name}
                maxLength={100}
                required
              />
            </label>
            <label>
              Số lượng sử dụng được
              <input
                name="quantity"
                type="number"
                min="0"
                max="100000"
                step="1"
                defaultValue={item?.totalQuantity ?? 10}
                required
              />
            </label>
            <label>
              Giá thuê / chiếc / lượt (VND)
              <input
                name="price"
                type="number"
                min="1"
                max="99999999999999"
                step="1"
                defaultValue={item?.rentalPrice || "20000"}
                required
              />
            </label>
            <label className="checkbox">
              <input
                name="active"
                type="checkbox"
                defaultChecked={item?.active ?? true}
              />
              Cho phép thuê
            </label>
            <button disabled={busy}>Lưu dụng cụ</button>
          </form>
        </section>
      </div>
      <p className="muted">
        Thay đổi giá chỉ áp dụng đơn mới. Không thể giảm tồn hoặc ngừng cho thuê
        khi còn phân bổ có hiệu lực hay dụng cụ chưa trả.
      </p>
    </section>
  );
}
export function ClosurePage() {
  const [courts, setCourts] = useState<Court[]>([]),
    [courtId, setCourtId] = useState(""),
    [date, setDate] = useState(today());
  const [closures, setClosures] = useState<Closure[]>([]),
    [error, setError] = useState(""),
    [success, setSuccess] = useState("");
  const [revision, setRevision] = useState(0),
    [busy, setBusy] = useState(false);
  useEffect(() => {
    api<Court[]>("/admin/courts")
      .then((c) => {
        setCourts(c);
        setCourtId(c[0]?.id || "");
      })
      .catch((e) => setError(message(e)));
  }, []);
  useEffect(() => {
    if (!courtId) return;
    let live = true;
    api<Closure[]>("/admin/court-closures?courtId=" + courtId + "&date=" + date)
      .then((c) => live && setClosures(c))
      .catch((e) => live && setError(message(e)));
    return () => {
      live = false;
    };
  }, [courtId, date, revision]);
  async function close(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setBusy(true);
    setError("");
    setSuccess("");
    const form = e.currentTarget;
    const data = new FormData(form);
    try {
      await api("/admin/court-closures", "POST", {
        courtId,
        startsAt: data.get("start") + ":00+07:00",
        endsAt: data.get("end") + ":00+07:00",
        reason: data.get("reason"),
      });
      setSuccess("Đã thêm khoảng đóng sân.");
      setRevision((r) => r + 1);
      form.reset();
    } catch (e) {
      setError(message(e));
    } finally {
      setBusy(false);
    }
  }
  async function open(id: string) {
    if (!window.confirm("Gỡ khoảng đóng sân này?")) return;
    setBusy(true);
    setError("");
    setSuccess("");
    try {
      await api("/admin/court-closures/" + id, "DELETE");
      setRevision((r) => r + 1);
      setSuccess("Đã gỡ khoảng đóng sân.");
    } catch (e) {
      setError(message(e));
    } finally {
      setBusy(false);
    }
  }
  return (
    <section className="page">
      <p className="eyebrow">QUẦY ĐIỀU HÀNH</p>
      <h1>Lịch đóng sân</h1>
      <AdminNav />
      <Notice error={error} success={success} />
      <div className="filters">
        <label>
          Sân
          <select value={courtId} onChange={(e) => setCourtId(e.target.value)}>
            {courts.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>
        </label>
        <label>
          Ngày xem
          <input
            type="date"
            value={date}
            onChange={(e) => e.target.value && setDate(e.target.value)}
          />
        </label>
      </div>
      <div className="detail-layout">
        <section className="panel">
          <h2>Các khoảng đã đóng</h2>
          {!closures.length && (
            <p className="muted">Chưa có lịch đóng trong ngày.</p>
          )}
          {closures.map((c) => (
            <div className="closure-row" key={c.id}>
              <div>
                <strong>
                  {dateTime(c.startsAt)} — {dateTime(c.endsAt)}
                </strong>
                <p>{c.reason}</p>
              </div>
              <button
                disabled={busy}
                className="secondary"
                onClick={() => open(c.id)}
              >
                Gỡ
              </button>
            </div>
          ))}
        </section>
        <form className="panel editor" onSubmit={close}>
          <h2>Thêm khoảng đóng</h2>
          <p className="muted">
            Không thể đóng khoảng thời gian đã có đơn đặt. Các giờ bên dưới theo
            Việt Nam.
          </p>
          <label>
            Bắt đầu
            <input
              type="datetime-local"
              name="start"
              defaultValue={date + "T06:00"}
              required
            />
          </label>
          <label>
            Kết thúc
            <input
              type="datetime-local"
              name="end"
              defaultValue={date + "T07:00"}
              required
            />
          </label>
          <label>
            Lý do
            <textarea name="reason" maxLength={500} required />
          </label>
          <button disabled={busy || !courtId}>Đóng khoảng giờ</button>
        </form>
      </div>
      <Link className="back-link" to="/admin">
        ← Trở lại lịch vận hành
      </Link>
    </section>
  );
}
