import { Link } from "react-router-dom";
import type { BookingSummary, Page } from "./types";
import { dateTime, money, statusName } from "./api";

export function Notice({
  error,
  success,
}: {
  error?: string;
  success?: string;
}) {
  if (!error && !success) return null;
  return (
    <p
      className={"notice " + (error ? "error" : "success")}
      role={error ? "alert" : "status"}
    >
      {error || success}
    </p>
  );
}
export function BookingTable({
  page,
  changePage,
}: {
  page: Page<BookingSummary>;
  changePage: (n: number) => void;
}) {
  return (
    <>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Đơn đặt</th>
              <th>Sân & thời gian</th>
              <th>Trạng thái</th>
              <th>Thanh toán</th>
              <th>Tổng tiền</th>
            </tr>
          </thead>
          <tbody>
            {page.content.map((b) => (
              <tr key={b.id}>
                <td>
                  <Link className="code-link" to={"/bookings/" + b.id}>
                    {b.bookingCode.slice(0, 11)}…
                  </Link>
                </td>
                <td>
                  <strong>{b.courtName}</strong>
                  <small>{dateTime(b.startsAt)}</small>
                </td>
                <td>
                  <span className={"badge " + b.status.toLowerCase()}>
                    {statusName[b.status]}
                  </span>
                </td>
                <td>{b.paymentStatus === "PAID" ? "Đã thu" : "Chưa thu"}</td>
                <td className="amount">{money(b.totalAmount)}</td>
              </tr>
            ))}
          </tbody>
        </table>
        {!page.content.length && (
          <div className="empty">Chưa có đơn trong danh sách này.</div>
        )}
      </div>
      <div className="pagination">
        <span>
          {page.totalElements} đơn · Trang {page.page + 1}/
          {Math.max(page.totalPages, 1)}
        </span>
        <div>
          <button
            className="secondary"
            disabled={page.page === 0}
            onClick={() => changePage(page.page - 1)}
          >
            Trước
          </button>
          <button
            className="secondary"
            disabled={page.page + 1 >= page.totalPages}
            onClick={() => changePage(page.page + 1)}
          >
            Tiếp
          </button>
        </div>
      </div>
    </>
  );
}
