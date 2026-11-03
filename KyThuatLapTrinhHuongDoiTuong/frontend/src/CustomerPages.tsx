import { useEffect, useState, type FormEvent } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import {
  api,
  ApiError,
  dateTime,
  message,
  money,
  refreshCsrf,
  statusName,
  time,
  today,
} from "./api";
import { Notice, BookingTable } from "./components";
import { useSession } from "./App";
import type { Booking, BookingSummary, Court, Page, Slot, User } from "./types";

type Intent = {
  owner: string;
  courtId: string;
  startsAt: string;
  rentalItems: { equipmentTypeId: string; quantity: number }[];
  requestKey: string;
};
function newKey() {
  const bytes = crypto.getRandomValues(new Uint8Array(16));
  bytes[6] = (bytes[6] & 15) | 64;
  bytes[8] = (bytes[8] & 63) | 128;
  const hex = Array.from(bytes, (b) => b.toString(16).padStart(2, "0")).join(
    "",
  );
  return [
    hex.slice(0, 8),
    hex.slice(8, 12),
    hex.slice(12, 16),
    hex.slice(16, 20),
    hex.slice(20),
  ].join("-");
}
export function AuthPage({ register = false }: { register?: boolean }) {
  const { user, setUser } = useSession();
  const navigate = useNavigate();
  const [error, setError] = useState(""),
    [busy, setBusy] = useState(false);
  const [success, setSuccess] = useState("");
  async function submit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setError("");
    setSuccess("");
    setBusy(true);
    const data = Object.fromEntries(new FormData(e.currentTarget));
    try {
      if (register) {
        await api("/auth/register", "POST", data);
        setSuccess("Đã tạo tài khoản. Bạn có thể đăng nhập ngay.");
      } else {
        const result = await api<User>("/auth/login", "POST", data);
        setUser(result);
        await refreshCsrf();
        navigate(result.role === "ADMIN" ? "/admin" : "/");
      }
    } catch (e) {
      setError(message(e));
    } finally {
      setBusy(false);
    }
  }
  if (user)
    return (
      <div className="empty">
        <h1>Bạn đã đăng nhập</h1>
        <Link to="/">Tiếp tục đặt sân</Link>
      </div>
    );
  return (
    <section className="auth-layout">
      <div className="auth-intro">
        <p className="eyebrow">GẶP NHAU TRÊN SÂN</p>
        <h1>
          Một giờ vận động.
          <br />
          Cả ngày hứng khởi.
        </h1>
        <p>Đặt sân, chọn vợt và sẵn sàng cho trận đấu tiếp theo.</p>
        <div className="court-lines" aria-hidden="true">
          <span />
        </div>
      </div>
      <form
        className="auth-form panel"
        onSubmit={submit}
        key={register ? "register" : "login"}
      >
        <p className="eyebrow">SPORTHUB ACCOUNT</p>
        <h2>{register ? "Tạo tài khoản" : "Chào bạn trở lại"}</h2>
        <Notice error={error} success={success} />
        {register && (
          <label>
            Họ và tên
            <input
              name="fullName"
              autoComplete="name"
              maxLength={100}
              required
            />
          </label>
        )}
        <label>
          Email
          <input
            name="email"
            type="email"
            autoComplete="email"
            maxLength={254}
            required
          />
        </label>
        <label>
          Mật khẩu
          <input
            name="password"
            type="password"
            autoComplete={register ? "new-password" : "current-password"}
            minLength={8}
            maxLength={72}
            required
          />
        </label>
        <button disabled={busy}>
          {busy ? "Đang xử lý…" : register ? "Tạo tài khoản" : "Đăng nhập"}
        </button>
        <p>
          {register ? "Đã có tài khoản?" : "Chưa có tài khoản?"}{" "}
          <Link to={register ? "/login" : "/register"}>
            {register ? "Đăng nhập" : "Đăng ký"}
          </Link>
        </p>
      </form>
    </section>
  );
}
export function BookingPage() {
  const { user } = useSession();
  const navigate = useNavigate();
  const [courts, setCourts] = useState<Court[]>([]),
    [courtId, setCourtId] = useState("");
  const [date, setDate] = useState(today()),
    [slots, setSlots] = useState<Slot[]>([]);
  const [selected, setSelected] = useState<Slot | null>(null),
    [quantities, setQuantities] = useState<Record<string, number>>({});
  const [error, setError] = useState(""),
    [loading, setLoading] = useState(true),
    [busy, setBusy] = useState(false);
  const [reload, setReload] = useState(0),
    [pending, setPending] = useState<Intent | null>(null);
  useEffect(() => {
    api<Court[]>("/courts")
      .then((data) => {
        setCourts(data);
        setCourtId(data[0]?.id || "");
        if (!data.length) setLoading(false);
      })
      .catch((e) => {
        setError(message(e));
        setLoading(false);
      });
  }, []);
  useEffect(() => {
    try {
      const saved = JSON.parse(
        sessionStorage.getItem("sporthub.pending") || "null",
      ) as Intent | null;
      setPending(saved?.owner === user?.id ? saved : null);
    } catch {
      sessionStorage.removeItem("sporthub.pending");
    }
  }, [user]);
  useEffect(() => {
    if (!courtId) return;
    let active = true;
    setLoading(true);
    setSelected(null);
    setQuantities({});
    setSlots([]);
    api<Slot[]>("/courts/" + courtId + "/availability?date=" + date)
      .then((data) => {
        if (active) {
          setSlots(data);
        }
      })
      .catch((e) => {
        if (active) setError(message(e));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [courtId, date, reload]);
  const court = courts.find((c) => c.id === courtId);
  const rental = (selected?.equipment || []).reduce(
    (sum, e) =>
      sum + BigInt(e.rentalPrice) * BigInt(quantities[e.equipmentTypeId] || 0),
    0n,
  );
  const total = BigInt(court?.hourlyPrice || 0) + rental;
  async function reserve(retry?: Intent) {
    if (!user) {
      navigate("/login");
      return;
    }
    if (!selected && !retry) return;
    const intent: Intent = retry || {
      owner: user.id,
      courtId,
      startsAt: selected!.startsAt,
      requestKey: newKey(),
      rentalItems: Object.entries(quantities)
        .filter(([, q]) => q > 0)
        .map(([equipmentTypeId, quantity]) => ({ equipmentTypeId, quantity })),
    };
    setBusy(true);
    setError("");
    setPending(intent);
    try {
      sessionStorage.setItem("sporthub.pending", JSON.stringify(intent));
      const { owner: _owner, ...body } = intent;
      const result = await api<Booking>("/bookings", "POST", body);
      sessionStorage.removeItem("sporthub.pending");
      setPending(null);
      navigate("/bookings/" + result.id);
    } catch (e) {
      setError(message(e));
      if (
        e instanceof ApiError &&
        [400, 401, 403, 404, 409].includes(e.status)
      ) {
        sessionStorage.removeItem("sporthub.pending");
        setPending(null);
        setReload((v) => v + 1);
      }
    } finally {
      setBusy(false);
    }
  }
  const maxDate = new Date(today() + "T12:00:00Z");
  maxDate.setUTCDate(maxDate.getUTCDate() + 30);
  return (
    <>
      <section className="hero">
        <div>
          <p className="eyebrow">CẦU LÔNG · MỖI NGÀY 06:00–22:00</p>
          <h1>
            Chọn sân.
            <br />
            Lên lịch <em>ra sân.</em>
          </h1>
          <p>
            Một khung giờ cho trận đấu của bạn.
            <br />
            Thêm dụng cụ nếu cần, thanh toán tại quầy.
          </p>
        </div>
        <div className="hero-court" aria-hidden="true">
          <div className="court-lines">
            <span />
          </div>
          <span className="court-label">YOUR NEXT MATCH STARTS HERE</span>
        </div>
      </section>
      <Notice error={error} />
      {pending && (
        <div className="notice">
          <strong>Đơn vừa gửi chưa có kết quả xác nhận.</strong>
          <p>
            Thử lại cùng đơn để tránh tạo trùng, hoặc kiểm tra{" "}
            <Link to="/bookings">đơn của tôi</Link>.
          </p>
          <button disabled={busy} onClick={() => reserve(pending)}>
            Thử lại đơn vừa gửi
          </button>
        </div>
      )}
      <div className="booking-layout">
        <section className="booking-picker">
          <div className="section-title">
            <h2>
              01 <span>Chọn sân & ngày</span>
            </h2>
            <label className="date-field">
              <span className="sr-only">Ngày đặt sân</span>
              <input
                type="date"
                value={date}
                min={today()}
                max={maxDate.toISOString().slice(0, 10)}
                onChange={(e) => e.target.value && setDate(e.target.value)}
              />
            </label>
          </div>
          <div className="court-options">
            {courts.map((c, i) => (
              <button
                key={c.id}
                className={
                  "court-option " + (c.id === courtId ? "selected" : "")
                }
                aria-pressed={c.id === courtId}
                onClick={() => setCourtId(c.id)}
              >
                <span className="court-number">
                  {String(i + 1).padStart(2, "0")}
                </span>
                <strong>{c.name}</strong>
                <span>{money(c.hourlyPrice)} / giờ</span>
              </button>
            ))}
          </div>
          {!courts.length && !loading && (
            <p className="empty">Chưa có sân mở đặt.</p>
          )}
          <div className="section-title">
            <h2>
              02 <span>Chọn giờ bắt đầu</span>
            </h2>
            <span className="muted">60 phút / lượt</span>
          </div>
          {loading ? (
            <p className="loading" role="status">
              Đang tải lịch sân…
            </p>
          ) : (
            <div className="slots">
              {slots.map((s) => (
                <button
                  key={s.startsAt}
                  disabled={!s.available}
                  aria-pressed={selected?.startsAt === s.startsAt}
                  className={
                    "slot " +
                    (selected?.startsAt === s.startsAt ? "selected" : "")
                  }
                  onClick={() => {
                    setSelected(s);
                    setQuantities({});
                  }}
                >
                  <strong>{time(s.startsAt)}</strong>
                  <small>{s.available ? "Còn trống" : s.reason}</small>
                </button>
              ))}
            </div>
          )}
          <p className="muted small">
            Lịch trống có thể thay đổi. Đơn được xác nhận khi hệ thống hoàn tất
            đặt sân.
          </p>
        </section>
        <aside className="booking-summary panel">
          <p className="eyebrow">LƯỢT CHƠI CỦA BẠN</p>
          <h2>{court?.name || "Chọn một sân"}</h2>
          <p className="summary-time">
            {selected
              ? dateTime(selected.startsAt) + " – " + time(selected.endsAt)
              : "Chọn khung giờ để tiếp tục"}
          </p>
          <div className="divider" />
          <h3>Thuê dụng cụ</h3>
          {!selected && (
            <p className="muted">Dụng cụ khả dụng hiển thị sau khi chọn giờ.</p>
          )}
          {selected?.equipment.map((e) => (
            <label className="rental-control" key={e.equipmentTypeId}>
              <span>
                <strong>{e.name}</strong>
                <small>
                  {money(e.rentalPrice)} / chiếc · còn {e.available}
                </small>
              </span>
              <input
                aria-label={"Số lượng " + e.name}
                type="number"
                min={0}
                max={e.available}
                value={quantities[e.equipmentTypeId] || 0}
                onChange={(ev) =>
                  setQuantities((q) => ({
                    ...q,
                    [e.equipmentTypeId]: Math.max(
                      0,
                      Math.min(
                        e.available,
                        Math.floor(Number(ev.target.value) || 0),
                      ),
                    ),
                  }))
                }
              />
            </label>
          ))}
          <div className="divider" />
          <dl className="costs">
            <div>
              <dt>Tiền sân</dt>
              <dd>{money(court?.hourlyPrice || 0)}</dd>
            </div>
            <div>
              <dt>Dụng cụ</dt>
              <dd>{money(rental)}</dd>
            </div>
            <div className="total">
              <dt>Tạm tính</dt>
              <dd>{money(total)}</dd>
            </div>
          </dl>
          {user?.role === "ADMIN" ? (
            <Link className="button" to="/admin">
              Mở trang quản trị
            </Link>
          ) : (
            <button
              className="wide"
              disabled={!selected || busy || !!pending}
              onClick={() => reserve()}
            >
              {busy
                ? "Đang xác nhận…"
                : user
                  ? "Xác nhận đặt sân →"
                  : "Đăng nhập để đặt sân →"}
            </button>
          )}
          <p className="muted small">
            Thu tiền tại quầy khi nhận sân. Khách được hủy trước giờ bắt đầu ít
            nhất 2 tiếng.
          </p>
        </aside>
      </div>
    </>
  );
}
export function MyBookings() {
  const [data, setData] = useState<Page<BookingSummary> | null>(null),
    [page, setPage] = useState(0),
    [error, setError] = useState("");
  useEffect(() => {
    let live = true;
    setData(null);
    api<Page<BookingSummary>>("/bookings/mine?page=" + page)
      .then((d) => {
        if (live) {
          setData(d);
          setError("");
        }
      })
      .catch((e) => live && setError(message(e)));
    return () => {
      live = false;
    };
  }, [page]);
  return (
    <section className="page">
      <div className="page-heading">
        <div>
          <p className="eyebrow">LỊCH CHƠI CỦA BẠN</p>
          <h1>Đơn của tôi</h1>
        </div>
        <Link className="button" to="/">
          Đặt thêm sân
        </Link>
      </div>
      <Notice error={error} />
      {data ? (
        <BookingTable page={data} changePage={setPage} />
      ) : (
        !error && <p role="status">Đang tải đơn…</p>
      )}
    </section>
  );
}
export function BookingDetail() {
  const { id } = useParams();
  const { user } = useSession();
  const [booking, setBooking] = useState<Booking | null>(null),
    [error, setError] = useState(""),
    [success, setSuccess] = useState("");
  const [reason, setReason] = useState(""),
    [busy, setBusy] = useState(false),
    [revision, setRevision] = useState(0);
  const actionNames: Record<string, string> = {
    "check-in": "Nhận sân & giao dụng cụ",
    "return-equipment": "Đã nhận trả toàn bộ",
    "collect-cash": "Xác nhận đã thu đủ tiền",
    complete: "Hoàn tất đơn",
    cancel: "Hủy đơn",
  };
  useEffect(() => {
    let live = true;
    api<Booking>("/bookings/" + id)
      .then((b) => live && setBooking(b))
      .catch((e) => live && setError(message(e)));
    return () => {
      live = false;
    };
  }, [id, revision]);
  async function act(action: string) {
    if (
      action === "collect-cash" &&
      !window.confirm(
        "Đã thực nhận đủ " + money(booking!.totalAmount) + " tiền mặt?",
      )
    )
      return;
    if (action === "cancel" && !window.confirm("Bạn muốn hủy đơn này?")) return;
    setBusy(true);
    setError("");
    setSuccess("");
    try {
      await api(
        action === "cancel"
          ? "/bookings/" + id + "/cancel"
          : "/admin/bookings/" + id + "/" + action,
        "POST",
        action === "cancel" ? { reason } : undefined,
      );
      setBooking(await api<Booking>("/bookings/" + id));
      setSuccess("Đã cập nhật đơn.");
    } catch (e) {
      setError(message(e));
      setRevision((r) => r + 1);
    } finally {
      setBusy(false);
    }
  }
  return (
    <section className="page">
      <Link
        className="back-link"
        to={user?.role === "ADMIN" ? "/admin" : "/bookings"}
      >
        ← Danh sách đơn
      </Link>
      <Notice error={error} success={success} />
      {!booking ? (
        !error && <p role="status">Đang tải chi tiết…</p>
      ) : (
        <>
          <div className="page-heading">
            <div>
              <p className="eyebrow">CHI TIẾT ĐẶT SÂN</p>
              <h1>{booking.courtName}</h1>
              <p className="muted booking-code">{booking.bookingCode}</p>
            </div>
            <span className={"badge " + booking.status.toLowerCase()}>
              {statusName[booking.status]}
            </span>
          </div>
          <div className="detail-layout">
            <section className="panel">
              <h2>
                {dateTime(booking.startsAt)} – {time(booking.endsAt)}
              </h2>
              <p>
                {booking.paymentStatus === "PAID"
                  ? "Đã thu tiền mặt tại quầy"
                  : "Chưa thu tiền · thanh toán khi nhận sân"}
              </p>
              <h3>Dụng cụ kèm theo</h3>
              {!booking.rentalItems.length && (
                <p className="muted">Không thuê dụng cụ.</p>
              )}
              {booking.rentalItems.map((r) => (
                <div className="rental-detail" key={r.equipmentTypeId}>
                  <div>
                    <strong>
                      {r.name} × {r.quantity}
                    </strong>
                    <small>
                      Đã giao {r.handedOverQuantity} · Đã trả{" "}
                      {r.returnedQuantity}
                    </small>
                  </div>
                  <span>{money(r.lineTotal)}</span>
                </div>
              ))}
              {booking.cancelledReason && (
                <p className="notice">Lý do hủy: {booking.cancelledReason}</p>
              )}
            </section>
            <aside className="panel">
              <h2>Thanh toán & thao tác</h2>
              <dl className="costs">
                <div>
                  <dt>Tiền sân</dt>
                  <dd>{money(booking.courtAmount)}</dd>
                </div>
                <div>
                  <dt>Dụng cụ</dt>
                  <dd>{money(booking.rentalAmount)}</dd>
                </div>
                <div className="total">
                  <dt>Tổng tiền</dt>
                  <dd>{money(booking.totalAmount)}</dd>
                </div>
              </dl>
              {booking.availableActions.includes("cancel") && (
                <label>
                  Lý do hủy {user?.role === "ADMIN" && "(bắt buộc)"}
                  <textarea
                    maxLength={500}
                    value={reason}
                    onChange={(e) => setReason(e.target.value)}
                  />
                </label>
              )}
              <div className="actions">
                {booking.availableActions.map((a) => (
                  <button
                    className={a === "cancel" ? "danger" : ""}
                    key={a}
                    disabled={
                      busy ||
                      (a === "cancel" &&
                        user?.role === "ADMIN" &&
                        !reason.trim())
                    }
                    onClick={() => act(a)}
                  >
                    {actionNames[a]}
                  </button>
                ))}
              </div>
              {!booking.availableActions.length && (
                <p className="muted">Hiện không có thao tác khả dụng.</p>
              )}
            </aside>
          </div>
        </>
      )}
    </section>
  );
}
