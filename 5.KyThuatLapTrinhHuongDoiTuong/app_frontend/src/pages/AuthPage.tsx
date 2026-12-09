import {useState, type FormEvent} from "react";
import {Link, useLocation, useNavigate} from "react-router-dom";
import {api, message, refreshCsrf} from "../api";
import {Notice} from "../components/Notice";
import {useSession} from "../session";
import type {User} from "../types";

// Trang đăng nhập và đăng ký tài khoản khách hàng.
export function AuthPage({register = false}: { register?: boolean }) {
    const {user, setUser} = useSession();
    const navigate = useNavigate();
    const location = useLocation();
    const [error, setError] = useState(""),
        [busy, setBusy] = useState(false);
    const [success, setSuccess] = useState(location.state?.passwordChanged ? "Đã đổi mật khẩu. Hãy đăng nhập bằng mật khẩu mới." : "");

    async function submit(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setError("");
        setSuccess("");
        setBusy(true);
        const data = Object.fromEntries(new FormData(e.currentTarget));
        try {
            if (register) {
                await api("/auth/register", "POST", data);
                setSuccess("Đã tạo tài khoản. Bạn có thể đăng nhập ngay.");
            } else {
                const result = await api<User>("/auth/login", "POST", data);
                setUser(result);
                await refreshCsrf();
                navigate(result.role === "ADMIN" ? "/admin" : "/");
            }
        } catch (e) {
            setError(message(e));
        } finally {
            setBusy(false);
        }
    }

    if (user)
        return (
            <div className="empty">
                <h1>Bạn đã đăng nhập</h1>
                <Link to="/">Tiếp tục đặt sân</Link>
            </div>
        );
    return (
        <section className="auth-layout">
            <div className="auth-intro">
                <p className="eyebrow">GẶP NHAU TRÊN SÂN</p>
                <h1>
                    Một giờ vận động.
                    <br/>
                    Cả ngày hứng khởi.
                </h1>
                <p>Thể dục thể thao nâng cao sức khoẻ</p>
                <div className="court-lines" aria-hidden="true">
                    <span/>
                </div>
            </div>
            <form
                className="auth-form panel"
                onSubmit={submit}
                key={register ? "register" : "login"}
            >
                <p className="eyebrow">SPORTHUB ACCOUNT</p>
                <h2>{register ? "Tạo tài khoản" : "Chào bạn trở lại"}</h2>
                <Notice error={error} success={success}/>
                {register && (
                    <label>
                        Họ và tên
                        <input
                            name="fullName"
                            autoComplete="name"
                            maxLength={100}
                            required
                        />
                    </label>
                )}
                <label>
                    Email
                    <input
                        name="email"
                        type="email"
                        autoComplete="email"
                        maxLength={254}
                        required
                    />
                </label>
                <label>
                    Mật khẩu
                    <input
                        name="password"
                        type="password"
                        autoComplete={register ? "new-password" : "current-password"}
                        minLength={8}
                        maxLength={72}
                        required
                    />
                </label>
                <button disabled={busy}>
                    {busy ? "Đang xử lý…" : register ? "Tạo tài khoản" : "Đăng nhập"}
                </button>
                {!register && <Link to="/forgot-password">Quên mật khẩu?</Link>}
                <p>
                    {register ? "Đã có tài khoản?" : "Chưa có tài khoản?"}{" "}
                    <Link to={register ? "/login" : "/register"}>
                        {register ? "Đăng nhập" : "Đăng ký"}
                    </Link>
                </p>
            </form>
        </section>
    );
}
