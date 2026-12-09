import { time } from "../../api";
import type { Slot } from "../../types";

type Props = {
  rental?: boolean;
  slots: Slot[];
  selected: Slot | null;
  loading: boolean;
  onSelect: (slot: Slot) => void;
};

export function SlotPicker({ slots, selected, loading, onSelect, rental = false }: Props) {
  return (
    <>
    <div className="section-title">
      <h2>
        {rental ? "01" : "02"} <span>Chọn giờ bắt đầu</span>
      </h2>
      <span className="muted">60 phút / lượt</span>
    </div>
    {loading ? (
      <p className="loading" role="status">
        Đang tải khung giờ…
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
            onClick={() => onSelect(s)}
          >
            <strong>{time(s.startsAt)}</strong>
            <small>{s.available ? "Còn trống" : s.reason}</small>
          </button>
        ))}
      </div>
    )}
    <p className="muted small">
      Lịch trống có thể thay đổi. Đơn được xác nhận khi hệ thống hoàn tất
      {rental ? "đơn thuê dụng cụ" : "đơn đặt sân"}.
    </p>
    </>
  );
}
