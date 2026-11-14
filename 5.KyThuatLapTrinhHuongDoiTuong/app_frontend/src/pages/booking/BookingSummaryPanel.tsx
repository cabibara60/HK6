import { Link } from "react-router-dom";
import { dateTime, money, time } from "../../api";
import type { Court, Slot, User } from "../../types";

type Props = {
  rentalOnly?: boolean;
  court: Court | undefined;
  selected: Slot | null;
  quantities: Record<string, number>;
  onQuantityChange: (id: string, quantity: number) => void;
  user: User | null;
  busy: boolean;
  hasPending: boolean;
  onReserve: () => void;
};

export function BookingSummaryPanel({ rentalOnly = false, court, selected, quantities, onQuantityChange, user, busy, hasPending, onReserve }: Props) {
  const rental = (selected?.equipment || []).reduce(
    (sum, e) =>
      sum + BigInt(e.rentalPrice) * BigInt(quantities[e.equipmentTypeId] || 0),
    0n,
  );
  const total = rentalOnly ? rental : BigInt(court?.hourlyPrice || 0);
  const hasItems = Object.values(quantities).some(q => q > 0);
  return (
    <aside className="booking-summary panel">
      <p className="eyebrow">{rentalOnly ? "ĐƠN THUÊ CỦA BẠN" : "LƯỢT CHƠI CỦA BẠN"}</p>
      <h2>{rentalOnly ? "Chọn dụng cụ" : court?.name || "Chọn một sân"}</h2>
      <p className="summary-time">
        {selected
          ? dateTime(selected.startsAt) + " – " + time(selected.endsAt)
          : "Chọn khung giờ để tiếp tục"}
      </p>
      <div className="divider" />
      {rentalOnly && <><h3>Dụng cụ và số lượng</h3>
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
      {selected?.equipment.length === 0 && <p className="muted">Chưa có dụng cụ cho thuê.</p>}
      </>}
      <div className="divider" />
      <dl className="costs">
        {!rentalOnly && <div>
          <dt>Tiền sân</dt>
          <dd>{money(court?.hourlyPrice || 0)}</dd>
        </div>}
        {rentalOnly && <div>
          <dt>Dụng cụ</dt>
          <dd>{money(rental)}</dd>
        </div>}
        <div className="total">
          <dt>Tạm tính</dt>
          <dd>{money(total)}</dd>
        </div>
      </dl>
      {user?.role === "ADMIN" ? (
        <Link className="button" to={rentalOnly ? "/admin/rentals" : "/admin"}>
          Mở trang quản trị
        </Link>
      ) : (
        <button
          className="wide"
          disabled={!selected || busy || hasPending || (rentalOnly && !hasItems)}
          onClick={onReserve}
        >
          {busy
            ? "Đang xác nhận…"
            : user
              ? rentalOnly ? "Xác nhận thuê dụng cụ →" : "Xác nhận đặt sân →"
              : rentalOnly ? "Đăng nhập để thuê dụng cụ →" : "Đăng nhập để đặt sân →"}
        </button>
      )}
      <p className="muted small">
        Thu tiền tại quầy khi nhận {rentalOnly ? "dụng cụ" : "sân"}. Khách được hủy trước giờ bắt đầu ít
        nhất 2 tiếng.
      </p>
    </aside>
  );
}
