import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api, ApiError, message, today } from "../../api";
import { Notice } from "../../components/Notice";
import { useSession } from "../../session";
import type { Booking, Court, Slot } from "../../types";
import { CourtPicker } from "./CourtPicker";
import { SlotPicker } from "./SlotPicker";
import { BookingSummaryPanel } from "./BookingSummaryPanel";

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
          <CourtPicker courts={courts} courtId={courtId} date={date} loading={loading}
            onCourtChange={setCourtId} onDateChange={setDate} />
          <SlotPicker slots={slots} selected={selected} loading={loading}
            onSelect={(slot) => { setSelected(slot); setQuantities({}); }} />
        </section>
        <BookingSummaryPanel court={court} selected={selected} quantities={quantities}
          onQuantityChange={(id, quantity) => setQuantities((q) => ({ ...q, [id]: quantity }))}
          user={user} busy={busy} hasPending={!!pending} onReserve={() => reserve()} />
      </div>
    </>
  );
}
