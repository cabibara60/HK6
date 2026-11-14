export function PaymentBadge({ status }: { status: string }) {
  const paid = status === "PAID";
  const pending = status === "PENDING";
  return (
    <span className={"badge " + (paid ? "payment-paid" : pending ? "payment-pending" : "payment-unpaid")}>
      {paid ? "Đã thu tiền" : pending ? "Chờ thanh toán" : "Chưa thu tiền"}
    </span>
  );
}
