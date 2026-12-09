import {useState, type FormEvent} from "react";
import {Link, useNavigate} from "react-router-dom";
import {api, message, refreshCsrf} from "../api";
import {Notice} from "../components/Notice";
import {useSession} from "../session";

// Trang quên mật khẩu qua email và đổi mật khẩu.
export function PasswordRecoveryPage({change = false}: { change?: boolean }) {
    const navigate = useNavigate();
    const {setUser} = useSession();
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");
    const [busy, setBusy] = useState(false);

    async function submit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();
        if (busy) return;
        const form = event.currentTarget;
        const values = new FormData(form);
        const password = String(values.get("password") || "");
        const currentPassword = String(values.get("currentPassword") || "");
        setError("");
        setSuccess("");
        if (change && password !== values.get("confirmation")) {
            setError("Mật khẩu nhập lại chưa khớp.");
            return;
        }
        if (change && new TextEncoder().encode(password).length > 72) {
            setError("Mật khẩu tối đa 72 byte UTF-8.");
            return;
        }
        setBusy(true);
        try {
            await refreshCsrf();
            if (change) {
                await api("/auth/change-password", "POST", {currentPassword, password});
                setUser(null);
                form.reset();
                navigate("/login", {replace: true, state: {passwordChanged: true}});
            } else {
                await api("/auth/forgot-password", "POST", {email: String(values.get("email")).trim()});
                setSuccess("Nếu email thuộc tài khoản đang hoạt động, hệ thống sẽ gửi mật khẩu mới. Kiểm tra cả thư rác, sau đó đăng nhập và vào mục Đổi mật khẩu. Bạn có thể yêu cầu lại sau 60 giây.");
            }
        } catch (failure) {
            setError(message(failure));
        } finally {
            setBusy(false);
        }
    }

    return (
        <section className="auth-layout">
            <div className="auth-intro">
                <p className="eyebrow">SPORTHUB</p>
                <h1>{change ? "Đổi mật khẩu" : "Quên mật khẩu?"}</h1>
                <p>{change ? "Nhập mật khẩu hiện tại và mật khẩu mới có ít nhất 8 ký tự." : "Nhập email đã đăng ký để nhận mật khẩu mới do hệ thống tạo."}</p>
            </div>
            <form className="panel auth-form" onSubmit={submit}>
                <Notice error={error} success={success}/>
                {(
                    <>
                        {change ? (
                            <>
                                <label>Mật khẩu hiện tại
                                    <input name="currentPassword" type="password" autoComplete="current-password"
                                           maxLength={72} required disabled={busy}/>
                                </label>
                                <label>Mật khẩu mới
                                    <input name="password" type="password" autoComplete="new-password" minLength={8}
                                           maxLength={72} required disabled={busy}/>
                                </label>
                                <label>Nhập lại mật khẩu mới
                                    <input name="confirmation" type="password" autoComplete="new-password" minLength={8}
                                           maxLength={72} required disabled={busy}/>
                                </label>
                            </>
                        ) : (
                            <label>Email đã đăng ký
                                <input name="email" type="email" autoComplete="email" maxLength={254} required
                                       disabled={busy}/>
                            </label>
                        )}
                        <button
                            disabled={busy}>{busy ? "Đang xử lý…" : change ? "Lưu mật khẩu mới" : "Gửi mật khẩu qua email"}</button>
                    </>
                )}
                <Link to="/login">Quay lại đăng nhập</Link>
            </form>
        </section>
    );
}
