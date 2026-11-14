import { money, today } from "../../api";
import type { Court } from "../../types";

type Props = {
  courts: Court[];
  courtId: string;
  date: string;
  loading: boolean;
  onCourtChange: (id: string) => void;
  onDateChange: (date: string) => void;
};

export function CourtPicker({ courts, courtId, date, loading, onCourtChange, onDateChange }: Props) {
  const maxDate = new Date(today() + "T12:00:00Z");
  maxDate.setUTCDate(maxDate.getUTCDate() + 30);
  return (
    <>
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
          onChange={(e) => e.target.value && onDateChange(e.target.value)}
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
          onClick={() => onCourtChange(c.id)}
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
    </>
  );
}
