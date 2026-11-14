import { useEffect, useState, type FormEvent } from "react";
import { api, message } from "../../api";
import { Notice } from "../../components/Notice";
import { type Court, type Equipment } from "../../types";
import { AdminNav } from "./AdminNav";
import { CourtCatalog } from "./CourtCatalog";
import { EquipmentCatalog } from "./EquipmentCatalog";

export function CatalogPage() {
    const [courts, setCourts] = useState<Court[]>([]),
        [equipment, setEquipment] = useState<Equipment[]>([]);
    const [court, setCourt] = useState<Court | null>(null),
        [item, setItem] = useState<Equipment | null>(null);
    const [error, setError] = useState(""),
        [success, setSuccess] = useState(""),
        [busy, setBusy] = useState(false),
        [revision, setRevision] = useState(0);
    useEffect(() => {
        let live = true;
        Promise.all([
            api<Court[]>("/admin/courts"),
            api<Equipment[]>("/admin/equipment-types"),
        ])
            .then(([c, e]) => {
                if (live) {
                    setCourts(c);
                    setEquipment(e);
                }
            })
            .catch((e) => live && setError(message(e)));
        return () => {
            live = false;
        };
    }, [revision]);

    async function save(
        e: FormEvent<HTMLFormElement>,
        kind: "court" | "equipment",
    ) {
        e.preventDefault();
        setBusy(true);
        setError("");
        setSuccess("");
        const data = Object.fromEntries(new FormData(e.currentTarget));
        const selected = kind === "court" ? court : item;
        const body =
            kind === "court"
                ? {
                    name: data.name,
                    imageUrl: null,
                    hourlyPrice: data.price,
                    active: data.active === "on",
                }
                : {
                    name: data.name,
                    rentalPrice: data.price,
                    totalQuantity: Number(data.quantity),
                    active: data.active === "on",
                };
        try {
            await api(
                "/admin/" +
                (kind === "court" ? "courts" : "equipment-types") +
                (selected ? "/" + selected.id : ""),
                selected ? "PATCH" : "POST",
                body,
            );
            setSuccess("Đã lưu " + (kind === "court" ? "sân." : "dụng cụ."));
            setCourt(null);
            setItem(null);
            setRevision((r) => r + 1);
        } catch (e) {
            setError(message(e));
        } finally {
            setBusy(false);
        }
    }

    return (
        <section className="page">
            <p className="eyebrow">QUẦY ĐIỀU HÀNH</p>
            <h1>Sân & dụng cụ</h1>
            <AdminNav/>
            <Notice error={error} success={success}/>
            <div className="catalog-columns">
                <CourtCatalog courts={courts} court={court} onSelect={setCourt} revision={revision} busy={busy} onSave={(e) => save(e, "court")} />
                <EquipmentCatalog equipment={equipment} item={item} onSelect={setItem} revision={revision} busy={busy} onSave={(e) => save(e, "equipment")} />
            </div>
            <p className="muted">
                Thay đổi giá chỉ áp dụng đơn mới. Không thể giảm tồn hoặc ngừng cho thuê
                khi còn phân bổ có hiệu lực hay dụng cụ chưa trả.
            </p>
        </section>
    );
}
