import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api, dateTime, message, money, statusName, time } from "../../api";
import { Notice } from "../../components/Notice";
import { useSession } from "../../session";
import type { Booking } from "../../types";

export function BookingDetail() {
  const { id } = useParams();
  const { user } = useSession();
  const [booking, setBooking] = useState<Booking | null>(null),
    [error, setError] = useState(""),
    [success, setSuccess] = useState("");
  const [reason, setReason] = useState(""),
    [busy, setBusy] = useState(false),
    [revision, setRevision] = useState(0);
  const [vnpayEnabled, setVnpayEnabled] = useState(false);
  const [sepayEnabled, setSepayEnabled] = useState(false);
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
        const checkout = await api<{ action: string; fields: Record<string,string> }>(
          "/bookings/" + id + "/sepay", "POST");
        const form = document.createElement("form");
        form.method = "POST";
        form.action = checkout.action;
        for (const [name, value] of Object.entries(checkout.fields)) {
          const input = document.createElement("input");
          input.type = "hidden";
          input.name = name;
          input.value = value;
          form.appendChild(input);
        }
        document.body.appendChild(form);
        form.submit();
        return;
      }
      const { url } = await api<{ url: string }>("/bookings/" + id + "/vnpay", "POST");
      window.location.assign(url);
    } catch (e) {
      setError(message(e));
      setBusy(false);
    }
  }
  const actionNames: Record<string, string> = {
    "check-in": booking?.courtId === null ? "Giao dụng cụ" : booking?.rentalItems.length ? "Nhận sân & giao dụng cụ" : "Nhận sân",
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
                {booking.paymentStatus === "PAID"
                  ? "Đã thanh toán"
                  : (booking.courtId === null ? "Chưa thu tiền · thanh toán khi nhận dụng cụ" : "Chưa thu tiền · thanh toán khi nhận sân")}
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
              {(new URLSearchParams(window.location.search).has("vnp_TxnRef") || new URLSearchParams(window.location.search).has("sepay")) && booking.paymentStatus !== "PAID" && (
                <p role="status">Đơn chưa ghi nhận thanh toán. <button onClick={() => setRevision(r => r + 1)}>Kiểm tra lại</button></p>
              )}
              {vnpayEnabled && user?.role === "CUSTOMER" && booking.status === "CHECKED_IN" && booking.paymentStatus !== "PAID" && (
                <button onClick={() => payOnline("vnpay")} disabled={busy}>Thanh toán qua VNPAY Sandbox</button>
              )}
              {sepayEnabled && user?.role === "CUSTOMER" && booking.status === "CHECKED_IN" && booking.paymentStatus !== "PAID" && (
                <button onClick={() => payOnline("sepay")} disabled={busy}>Thanh toán qua SePay Sandbox</button>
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
