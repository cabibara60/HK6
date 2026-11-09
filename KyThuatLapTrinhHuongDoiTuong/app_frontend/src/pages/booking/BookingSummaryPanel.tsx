import { Link } from "react-router-dom";
import { dateTime, money, time } from "../../api";
import type { Court, Slot, User } from "../../types";

type Props = {
  court: Court | undefined;
  selected: Slot | null;
  quantities: Record<string, number>;
  onQuantityChange: (id: string, quantity: number) => void;
  user: User | null;
  busy: boolean;
  hasPending: boolean;
  onReserve: () => void;
};

export function BookingSummaryPanel({ court, selected, quantities, onQuantityChange, user, busy, hasPending, onReserve }: Props) {
  const rental = (selected?.equipment || []).reduce(
    (sum, e) =>
      sum + BigInt(e.rentalPrice) * BigInt(quantities[e.equipmentTypeId] || 0),
    0n,
  );
  const total = BigInt(court?.hourlyPrice || 0) + rental;
  return (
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
              onQuantityChange(e.equipmentTypeId, Math.max(
                  0,
                  Math.min(
                    e.available,
                    Math.floor(Number(ev.target.value) || 0),
                  ),
                ))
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
          disabled={!selected || busy || hasPending}
          onClick={onReserve}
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
  );
}
