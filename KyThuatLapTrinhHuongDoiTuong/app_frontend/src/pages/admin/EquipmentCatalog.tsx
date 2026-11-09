import { type FormEvent } from "react";
import { money } from "../../api";
import { type Equipment } from "../../types";

type Props = {
  equipment: Equipment[];
  item: Equipment | null;
  onSelect: (value: Equipment | null) => void;
  revision: number;
  busy: boolean;
  onSave: (event: FormEvent<HTMLFormElement>) => void;
};

export function EquipmentCatalog({ equipment, item, onSelect, revision, busy, onSave }: Props) {
  return (
    <section>
        <h2>Danh mục dụng cụ</h2>
        <div className="catalog-list">
            {equipment.map((e) => (
                <button
                    className={
                        "catalog-row " + (item?.id === e.id ? "selected" : "")
                    }
                    key={e.id}
                    onClick={() => onSelect(e)}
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
            onSubmit={onSave}
        >
            <div className="section-title">
                <h3>{item ? "Sửa dụng cụ" : "Thêm dụng cụ"}</h3>
                {item && (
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
  );
}
