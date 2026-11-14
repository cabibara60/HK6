import { useEffect, useRef } from "react";

export function LogoutSuccessModal({ onClose }: { onClose: () => void }) {
  const dialogRef = useRef<HTMLDialogElement>(null);

  useEffect(() => {
    const dialog = dialogRef.current;
    if (dialog && !dialog.open) dialog.showModal();
  }, []);

  return (
    <dialog
      ref={dialogRef}
      className="logout-success-modal"
      aria-labelledby="logout-success-title"
      onClose={onClose}
    >
      <h2 id="logout-success-title">Đăng xuất thành công</h2>
      <form method="dialog">
        <button autoFocus>Đóng</button>
      </form>
    </dialog>
  );
}
