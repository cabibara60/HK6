import { useEffect, useState } from "react";
import {
  Routes,
  Route,
  NavLink,
  Link,
  Navigate,
  useNavigate,
} from "react-router-dom";
import type { User } from "./types";
import { api, message, refreshCsrf } from "./api";
import { Notice } from "./components/Notice";
import { LogoutSuccessModal } from "./components/LogoutSuccessModal";
import { AuthPage } from "./pages/AuthPage";
import { PasswordRecoveryPage } from "./pages/PasswordRecoveryPage";
import { RentalPage } from "./pages/rentals/RentalPage";
import { BookingPage } from "./pages/booking/BookingPage";
import { MyBookings } from "./pages/bookings/MyBookings";
import { BookingDetail } from "./pages/bookings/BookingDetail";
import { AdminPage } from "./pages/admin/AdminPage";
import { CatalogPage } from "./pages/admin/CatalogPage";
import { ClosurePage } from "./pages/admin/ClosurePage";
import { SessionContext } from "./session";

// Component gốc quản lý phiên đăng nhập và định tuyến các trang của ứng dụng.
export default function App() {
  const [user, setUser] = useState<User | null>(null);
  const [ready, setReady] = useState(false);
  const [error, setError] = useState("");
  const [logoutSucceeded, setLogoutSucceeded] = useState(false);
  const navigate = useNavigate();
  useEffect(() => {
    api<User>("/auth/me")
      .then(setUser)
      .catch((e) => {
        if (e.status !== 401) setError(message(e));
      })
      .finally(() => setReady(true));
    const expired = () => setUser(null);
    window.addEventListener("session-expired", expired);
    return () => window.removeEventListener("session-expired", expired);
  }, []);
  async function logout() {
    try {
      await api("/auth/logout", "POST");
      sessionStorage.removeItem("sporthub.pending");
      sessionStorage.removeItem("sporthub.pending-rental");
      setUser(null);
      setError("");
      navigate("/");
      setLogoutSucceeded(true);
      await refreshCsrf();
    } catch (e) {
      setError(message(e));
    }
  }
  const protectedPage = (element: React.ReactNode, admin = false) =>
    !user ? (
      <Navigate to="/login" replace />
    ) : admin && user.role !== "ADMIN" ? (
      <Navigate to="/" replace />
    ) : (
      element
    );
  return (
    <SessionContext.Provider value={{ user, setUser }}>
      {logoutSucceeded && (
        <LogoutSuccessModal onClose={() => setLogoutSucceeded(false)} />
      )}
      <div className="app-shell">
        <header className="site-header">
          <Link to="/" className="brand" aria-label="SportHub trang chủ">
            <span className="brand-symbol">S</span>sporthub
            <span className="brand-dot">.</span>
          </Link>
          <nav aria-label="Điều hướng chính">
            <NavLink to="/" end>
              Đặt sân
            </NavLink>
            <NavLink to="/rentals" end>Thuê dụng cụ</NavLink>
            {user?.role === "CUSTOMER" && (
              <><NavLink to="/bookings">Đơn đặt sân</NavLink><NavLink to="/rentals/mine">Đơn thuê dụng cụ</NavLink></>
            )}
            {user?.role === "ADMIN" && <NavLink to="/admin">Quản trị</NavLink>}
          </nav>
          <div className="account">
            {user ? (
              <>
                <span>{user.fullName}</span>
                <Link to="/change-password">Đổi mật khẩu</Link>
                <button className="text-button" onClick={logout}>
                  Đăng xuất
                </button>
              </>
            ) : (
              <Link className="button secondary" to="/login">
                Đăng nhập
              </Link>
            )}
          </div>
        </header>
        <main id="main-content">
          <Notice error={error} />
          {!ready ? (
            <p className="loading" role="status">
              Đang tải phiên làm việc…
            </p>
          ) : (
            <Routes>
              <Route path="/" element={<BookingPage />} />
              <Route path="/rentals" element={<RentalPage />} />
              <Route path="/rentals/mine" element={protectedPage(<MyBookings key="rentals" rental />)} />
              <Route path="/rentals/:id" element={protectedPage(<BookingDetail />)} />
              <Route path="/admin/rentals" element={protectedPage(<AdminPage key="rentals" rental />, true)} />
              <Route path="/login" element={<AuthPage />} />
              <Route path="/forgot-password" element={<PasswordRecoveryPage key="forgot" />} />
              <Route path="/change-password" element={protectedPage(<PasswordRecoveryPage key="change" change />)} />
              <Route path="/register" element={<AuthPage register />} />
              <Route path="/bookings" element={protectedPage(<MyBookings />)} />
              <Route
                path="/bookings/:id"
                element={protectedPage(<BookingDetail />)}
              />
              <Route
                path="/admin"
                element={protectedPage(<AdminPage />, true)}
              />
              <Route
                path="/admin/catalog"
                element={protectedPage(<CatalogPage />, true)}
              />
              <Route
                path="/admin/closures"
                element={protectedPage(<ClosurePage />, true)}
              />
              <Route
                path="*"
                element={
                  <div className="empty">
                    <h1>Không tìm thấy trang</h1>
                    <Link to="/">Về trang đặt sân</Link>
                  </div>
                }
              />
            </Routes>
          )}
        </main>
        <footer>
          <span className="footer-brand">SportHub · Thể thao cực mạnh.</span>
          <span>06:00 – 21:00</span>
        </footer>
      </div>
    </SessionContext.Provider>
  );
}
