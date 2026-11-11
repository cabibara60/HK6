import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, message } from "../../api";
import { Notice } from "../../components/Notice";
import { BookingTable } from "../../components/BookingTable";
import type { BookingSummary, Page } from "../../types";

export function MyBookings({ rental = false }: { rental?: boolean }) {
  const [data, setData] = useState<Page<BookingSummary> | null>(null),
    [page, setPage] = useState(0),
    [error, setError] = useState("");
  useEffect(() => {
    let live = true;
    setData(null);
    api<Page<BookingSummary>>((rental ? "/rentals/mine?page=" : "/bookings/mine?page=") + page)
      .then((d) => {
        if (live) {
          setData(d);
          setError("");
        }
      })
      .catch((e) => live && setError(message(e)));
    return () => {
      live = false;
    };
  }, [page, rental]);
  return (
    <section className="page">
      <div className="page-heading">
        <div>
          <p className="eyebrow">{rental ? "DỤNG CỤ CỦA BẠN" : "LỊCH CHƠI CỦA BẠN"}</p>
          <h1>{rental ? "Đơn thuê dụng cụ" : "Đơn đặt sân"}</h1>
        </div>
        <Link className="button" to={rental ? "/rentals" : "/"}>
          {rental ? "Thuê dụng cụ" : "Đặt thêm sân"}
        </Link>
      </div>
      <Notice error={error} />
      {data ? (
        <BookingTable rental={rental} page={data} changePage={setPage} />
      ) : (
        !error && <p role="status">Đang tải đơn…</p>
      )}
    </section>
  );
}
