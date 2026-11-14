import { useEffect, useRef, useState } from "react";
import { Link, useParams, useSearchParams } from "react-router-dom";
import { api, dateTime, message, money, statusName, time } from "../../api";
import { Notice } from "../../components/Notice";
import { PaymentBadge } from "../../components/PaymentBadge";
import { useSession } from "../../session";
import type { Booking } from "../../types";

type SepayQr = { qrUrl: string; bank: string; account: string; amount: number; description: string };

export function BookingDetail() {
  const { id } = useParams();
  const [searchParams] = useSearchParams();
  const paymentResult = searchParams.get("sepay");
  const { user } = useSession();
  const [booking, setBooking] = useState<Booking | null>(null),
    [error, setError] = useState(""),
    [success, setSuccess] = useState("");
  const [reason, setReason] = useState(""),
    [busy, setBusy] = useState(false),
    [revision, setRevision] = useState(0);
  const [vnpayEnabled, setVnpayEnabled] = useState(false);
  const [sepayEnabled, setSepayEnabled] = useState(false);
  const [sepayQr, setSepayQr] = useState<SepayQr | null>(null);
  const qrRequestedFor = useRef<string | null>(null);
  const activeId = useRef(id);
  activeId.current = id;
  useEffect(() => {
    qrRequestedFor.current = null;
    setSepayQr(null);
    setBusy(false);
  }, [id]);
  useEffect(() => {
    if (user?.role === "CUSTOMER")
      api<boolean>("/sepay/enabled").then(setSepayEnabled).catch(() => setSepayEnabled(false));
  }, [user?.role]);
  useEffect(() => {
    if (user?.role === "CUSTOMER")
      api<boolean>("/vnpay/enabled").then(setVnpayEnabled).catch(() => setVnpayEnabled(false));
  }, [user?.role]);

  async function payOnline(provider: "sepay" | "vnpay") {
    setBusy(true);
    setError("");
    try {
      if (provider === "sepay") {
        const checkout = await api<SepayQr>(
          "/bookings/" + id + "/sepay", "POST");
        if (activeId.current !== id) return;
        setSepayQr(checkout);
        setBusy(false);
        setRevision(r => r + 1);
        return;
      }
      const { url } = await api<{ url: string }>("/bookings/" + id + "/vnpay", "POST");
      window.location.assign(url);
    } catch (e) {
      if (activeId.current !== id) return;
      setError(message(e));
      setBusy(false);
    }
  }
  const actionNames: Record<string, string> = {
    "check-in": booking?.courtId === null ? "Giao dụng cụ" : booking?.rentalItems.length ? "Nhận sân & giao dụng cụ" : "Nhận sân",
    "return-equipment": "Đã nhận trả toàn bộ",
    "collect-cash": "Xác nhận đã thu đủ tiền",
    "confirm-sepay": "Đã nhận tiền",
    complete: "Hoàn tất đơn",
    cancel: "Hủy đơn",
  };
  useEffect(() => {
    let live = true;
    let timer: ReturnType<typeof setTimeout> | undefined;
    let remaining = 30;
    async function load() {
      try {
        const current = await api<Booking>("/bookings/" + id);
        if (!live) return;
        setBooking(current);
        setError("");
        if (remaining-- > 0 && current.status !== "CANCELLED" && current.paymentStatus !== "PAID"
            && (current.paymentStatus === "PENDING" || paymentResult === "success")) {
          timer = setTimeout(load, 2000);
        }
      } catch (e) {
        if (live) setError(message(e));
      }
    }
    void load();
    return () => {
      live = false;
      clearTimeout(timer);
    };
  }, [id, revision, paymentResult]);
  useEffect(() => {
    if (!id || !booking || String(booking.id) !== id || user?.role !== "CUSTOMER" || !sepayEnabled
        || !["CONFIRMED", "CHECKED_IN"].includes(booking.status)
        || booking.paymentStatus === "PAID" || qrRequestedFor.current === id) return;
    qrRequestedFor.current = id;
    void payOnline("sepay");
  }, [id, booking?.id, booking?.status, booking?.paymentStatus, user?.role, sepayEnabled]);
  async function act(action: string) {
    if (action === "confirm-sepay" && booking && !window.confirm(
      "Đã thực nhận đủ " + money(booking.totalAmount) + " qua SePay?",
    )) return;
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
      setSuccess(action === "confirm-sepay" ? "Đã ghi nhận thanh toán." : "Đã cập nhật đơn.");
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
        to={user?.role === "ADMIN" ? (booking?.courtId === null ? "/admin/rentals" : "/admin") : (booking?.courtId === null ? "/rentals/mine" : "/bookings")}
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
              <p className="eyebrow">{booking.courtId === null ? "CHI TIẾT THUÊ DỤNG CỤ" : "CHI TIẾT ĐẶT SÂN"}</p>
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
                <PaymentBadge status={booking.paymentStatus} />
              </p>
              {booking.rentalItems.length > 0 && <h3>{booking.courtId === null ? "Dụng cụ thuê" : "Dụng cụ kèm theo đơn cũ"}</h3>}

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
              {(searchParams.has("vnp_TxnRef") || paymentResult || booking.paymentStatus === "PENDING") && (
                <p role="status">
                  {booking.paymentStatus === "PAID"
                    ? "Thanh toán đã được xác nhận."
                    : booking.status === "CANCELLED"
                      ? "Đơn đã hủy."
                    : paymentResult === "cancel"
                      ? "Bạn đã quay lại từ trang thanh toán. Có thể tiếp tục thanh toán hoặc kiểm tra trạng thái đơn."
                      : paymentResult === "error"
                        ? "Cổng thanh toán báo lỗi. Hãy kiểm tra trạng thái đơn trước khi thử lại."
                        : "Đơn đang chờ xác nhận thanh toán."}
                </p>
              )}
              {vnpayEnabled && user?.role === "CUSTOMER" && booking.status === "CHECKED_IN" && booking.paymentStatus === "UNPAID" && (
                <button onClick={() => payOnline("vnpay")} disabled={busy}>Thanh toán qua VNPAY Sandbox</button>
              )}
              {sepayEnabled && user?.role === "CUSTOMER" && ["CONFIRMED", "CHECKED_IN"].includes(booking.status) && booking.paymentStatus !== "PAID" && !sepayQr && (
                <button onClick={() => payOnline("sepay")} disabled={busy}>
                  {busy ? "Đang tải mã QR…" : "Tải lại mã QR"}
                </button>
              )}
              {sepayQr && booking.paymentStatus !== "PAID" && booking.status !== "CANCELLED" && (
                <section className="payment-qr" aria-label="Thông tin chuyển khoản">
                  <img src={sepayQr.qrUrl} alt="Mã QR chuyển khoản" />
                  <p>Ngân hàng: {sepayQr.bank}</p>
                  <p>Số tài khoản: {sepayQr.account}</p>
                  <p>Số tiền: {money(sepayQr.amount)}</p>
                  <p>Nội dung: {sepayQr.description}</p>
                </section>
              )}
              {(searchParams.has("vnp_TxnRef") || paymentResult || booking.paymentStatus === "PENDING") && booking.paymentStatus !== "PAID" && (
                <div className="payment-check">
                  <button disabled={busy} onClick={() => setRevision(r => r + 1)}>Kiểm tra thanh toán</button>
                </div>
              )}
              <dl className="costs">
                {booking.courtId !== null && <div>
                  <dt>Tiền sân</dt>
                  <dd>{money(booking.courtAmount)}</dd>
                </div>}
                {booking.rentalItems.length > 0 && <div>
                  <dt>Dụng cụ</dt>
                  <dd>{money(booking.rentalAmount)}</dd>
                </div>}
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
