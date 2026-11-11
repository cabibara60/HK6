import {NavLink} from "react-router-dom";

export function AdminNav() {
    return (
        <nav className="admin-nav" aria-label="Quản trị">
            <NavLink to="/admin" end>Lịch & vận hành</NavLink>
            <NavLink to="/admin/rentals">Thuê dụng cụ</NavLink>
            <NavLink to="/admin/catalog">Sân & dụng cụ</NavLink>
            <NavLink to="/admin/closures">Lịch đóng sân</NavLink>
        </nav>
    );
}
