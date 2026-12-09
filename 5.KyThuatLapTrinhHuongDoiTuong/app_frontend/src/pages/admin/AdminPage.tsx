import { useEffect, useState } from "react";
import { api, message, money, today } from "../../api";
import { Notice } from "../../components/Notice";
import { BookingTable } from "../../components/BookingTable";
import { type BookingSummary, type Page, type Summary } from "../../types";
import { AdminNav } from "./AdminNav";

// Trang quản trị hiển thị thống kê ngày và danh sách đơn đặt/thuê.
export function AdminPage({ rental = false }: { rental?: boolean }) {
    const [date, setDate] = useState(today()),
        [status, setStatus] = useState(""),
        [page, setPage] = useState(0);
    const [bookings, setBookings] = useState<Page<BookingSummary> | null>(null),
        [summary, setSummary] = useState<Summary | null>(null);
    const [error, setError] = useState("");
    useEffect(() => {
        let live = true;
        setBookings(null);
        setSummary(null);
        Promise.all([
            api<Page<BookingSummary>>(
                (rental ? "/admin/rentals?date=" : "/admin/bookings?date=") +
                date +
                "&page=" +
                page +
                (status ? "&status=" + status : ""),
            ),
            api<Summary>("/admin/summary?date=" + date),
        ])
            .then(([b, s]) => {
                if (live) {
                    setBookings(b);
                    setSummary(s);
                    setError("");
                }
            })
            .catch((e) => live && setError(message(e)));
        return () => {
            live = false;
        };
    }, [date, status, page, rental]);
    return (
        <section className="page">
            <p className="eyebrow">QUẦY ĐIỀU HÀNH</p>
            <div className="page-heading">
                <h1>{rental ? "Quản lý thuê dụng cụ" : "Lịch & vận hành sân"}</h1>
                <label>
                    Ngày xem
                    <input
                        type="date"
                        value={date}
                        onChange={(e) => {
                            if (e.target.value) {
                                setDate(e.target.value);
                                setPage(0);
                            }
                        }}
                    />
                </label>
            </div>
            <AdminNav/>
            <Notice error={error}/>
            {summary && <p className="muted small">Tổng quan toàn bộ đơn đặt sân và thuê dụng cụ trong ngày.</p>}
            {summary && (
                <div className="metrics">
                    <div>
                        <span>Đơn trong ngày</span>
                        <strong>
                            {Object.values(summary.bookingsByStatus).reduce<number>(
                                (a, b) => a + Number(b),
                                0,
                            )}
                        </strong>
                    </div>
                    <div>
                        <span>Đang sử dụng</span>
                        <strong>{summary.bookingsByStatus.CHECKED_IN}</strong>
                    </div>
                    <div>
                        <span>Tiền đã thu trong ngày</span>
                        <strong>{money(summary.collectedAmount)}</strong>
                    </div>
                    <div>
                        <span>Dụng cụ chưa trả hiện tại</span>
                        <strong>{summary.outstandingEquipment}</strong>
                    </div>
                </div>
            )}
            <div className="section-title">
                <h2>{rental ? "Danh sách thuê dụng cụ" : "Danh sách đặt sân"}</h2>
                <label>
                    <span className="sr-only">Lọc trạng thái</span>
                    <select
                        value={status}
                        onChange={(e) => {
                            setStatus(e.target.value);
                            setPage(0);
                        }}
                    >
                        <option value="">Tất cả trạng thái</option>
                        <option value="CONFIRMED">Đã xác nhận</option>
                        <option value="CHECKED_IN">Đang sử dụng</option>
                        <option value="COMPLETED">Hoàn tất</option>
                        <option value="CANCELLED">Đã hủy</option>
                    </select>
                </label>
            </div>
            {bookings ? (
                <BookingTable rental={rental} page={bookings} changePage={setPage}/>
            ) : (
                !error && <p role="status">Đang tải lịch…</p>
            )}
            <p className="muted small">
                Mở chi tiết đơn để {rental ? "giao/trả dụng cụ" : "nhận sân"}, thu tiền và hoàn tất.
                Tiền thu tính theo thời điểm nhận tiền, không theo ngày sử dụng.
            </p>
        </section>
    );
}
