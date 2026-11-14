import { type FormEvent } from "react";
import { money } from "../../api";
import { type Court } from "../../types";

type Props = {
  courts: Court[];
  court: Court | null;
  onSelect: (value: Court | null) => void;
  revision: number;
  busy: boolean;
  onSave: (event: FormEvent<HTMLFormElement>) => void;
};

export function CourtCatalog({ courts, court, onSelect, revision, busy, onSave }: Props) {
  return (
    <section>
        <h2>Danh mục sân</h2>
        <div className="catalog-list">
            {courts.map((c) => (
                <button
                    className={
                        "catalog-row " + (court?.id === c.id ? "selected" : "")
                    }
                    key={c.id}
                    onClick={() => onSelect(c)}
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
            onSubmit={onSave}
        >
            <div className="section-title">
                <h3>{court ? "Sửa " + court.name : "Thêm sân"}</h3>
                {court && (
                    <button
                        type="button"
                        className="text-button"
                        onClick={() => onSelect(null)}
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
  );
}
