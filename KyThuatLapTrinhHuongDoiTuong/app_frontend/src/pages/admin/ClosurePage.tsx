import {useEffect, useState, type FormEvent} from "react";
import {Link} from "react-router-dom";
import {api, dateTime, message, today} from "../../api";
import {Notice} from "../../components/Notice";
import {type Court, type Closure} from "../../types";
import {AdminNav} from "./AdminNav";

export function ClosurePage() {
    const [courts, setCourts] = useState<Court[]>([]),
        [courtId, setCourtId] = useState(""),
        [date, setDate] = useState(today());
    const [closures, setClosures] = useState<Closure[]>([]),
        [error, setError] = useState(""),
        [success, setSuccess] = useState("");
    const [revision, setRevision] = useState(0),
        [busy, setBusy] = useState(false);
    useEffect(() => {
        api<Court[]>("/admin/courts")
            .then((c) => {
                setCourts(c);
                setCourtId(c[0]?.id || "");
            })
            .catch((e) => setError(message(e)));
    }, []);
    useEffect(() => {
        if (!courtId) return;
        let live = true;
        api<Closure[]>("/admin/court-closures?courtId=" + courtId + "&date=" + date)
            .then((c) => live && setClosures(c))
            .catch((e) => live && setError(message(e)));
        return () => {
            live = false;
        };
    }, [courtId, date, revision]);

    async function close(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setBusy(true);
        setError("");
        setSuccess("");
        const form = e.currentTarget;
        const data = new FormData(form);
        try {
            await api("/admin/court-closures", "POST", {
                courtId,
                startsAt: data.get("start") + ":00+07:00",
                endsAt: data.get("end") + ":00+07:00",
                reason: data.get("reason"),
            });
            setSuccess("Đã thêm khoảng đóng sân.");
            setRevision((r) => r + 1);
            form.reset();
        } catch (e) {
            setError(message(e));
        } finally {
            setBusy(false);
        }
    }

    async function open(id: string) {
        if (!window.confirm("Gỡ khoảng đóng sân này?")) return;
        setBusy(true);
        setError("");
        setSuccess("");
        try {
            await api("/admin/court-closures/" + id, "DELETE");
            setRevision((r) => r + 1);
            setSuccess("Đã gỡ khoảng đóng sân.");
        } catch (e) {
            setError(message(e));
        } finally {
            setBusy(false);
        }
    }

    return (
        <section className="page">
            <p className="eyebrow">QUẦY ĐIỀU HÀNH</p>
            <h1>Lịch đóng sân</h1>
            <AdminNav/>
            <Notice error={error} success={success}/>
            <div className="filters">
                <label>
                    Sân
                    <select value={courtId} onChange={(e) => setCourtId(e.target.value)}>
                        {courts.map((c) => (
                            <option key={c.id} value={c.id}>
                                {c.name}
                            </option>
                        ))}
                    </select>
                </label>
                <label>
                    Ngày xem
                    <input
                        type="date"
                        value={date}
                        onChange={(e) => e.target.value && setDate(e.target.value)}
                    />
                </label>
            </div>
            <div className="detail-layout">
                <section className="panel">
                    <h2>Các khoảng đã đóng</h2>
                    {!closures.length && (
                        <p className="muted">Chưa có lịch đóng trong ngày.</p>
                    )}
                    {closures.map((c) => (
                        <div className="closure-row" key={c.id}>
                            <div>
                                <strong>
                                    {dateTime(c.startsAt)} — {dateTime(c.endsAt)}
                                </strong>
                                <p>{c.reason}</p>
                            </div>
                            <button
                                disabled={busy}
                                className="secondary"
                                onClick={() => open(c.id)}
                            >
                                Gỡ
                            </button>
                        </div>
                    ))}
                </section>
                <form className="panel editor" onSubmit={close}>
                    <h2>Thêm khoảng đóng</h2>
                    <p className="muted">
                        Không thể đóng khoảng thời gian đã có đơn đặt. Các giờ bên dưới theo
                        Việt Nam.
                    </p>
                    <label>
                        Bắt đầu
                        <input
                            type="datetime-local"
                            name="start"
                            defaultValue={date + "T06:00"}
                            required
                        />
                    </label>
                    <label>
                        Kết thúc
                        <input
                            type="datetime-local"
                            name="end"
                            defaultValue={date + "T07:00"}
                            required
                        />
                    </label>
                    <label>
                        Lý do
                        <textarea name="reason" maxLength={500} required/>
                    </label>
                    <button disabled={busy || !courtId}>Đóng khoảng giờ</button>
                </form>
            </div>
            <Link className="back-link" to="/admin">
                ← Trở lại lịch vận hành
            </Link>
        </section>
    );
}
