import { Link } from "react-router-dom";
import { dateTime, money, statusName } from "../api";
import { type BookingSummary, type Page } from "../types";
import { PaymentBadge } from "./PaymentBadge";

export function BookingTable({
  page,
  changePage,
  rental = false,
}: {
  page: Page<BookingSummary>;
  rental?: boolean;
  changePage: (n: number) => void;
}) {
  return (
    <>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Đơn đặt</th>
              <th>{rental ? "Loại đơn & thời gian" : "Sân & thời gian"}</th>
              <th>Trạng thái</th>
              <th>Thanh toán</th>
              <th>Tổng tiền</th>
            </tr>
          </thead>
          <tbody>
            {page.content.map((b) => (
              <tr key={b.id}>
                <td>
                  <Link className="code-link" to={(b.equipmentRental ? "/rentals/" : "/bookings/") + b.id}>
                    {b.bookingCode.slice(0, 11)}…
                  </Link>
                  <small>Tạo: {dateTime(b.createdAt)}</small>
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
                <td><PaymentBadge status={b.paymentStatus} /></td>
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
