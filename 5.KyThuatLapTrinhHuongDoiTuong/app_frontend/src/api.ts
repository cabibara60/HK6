type Token = { headerName: string; token: string };
let token: Token | null = null;

// Lớp lỗi trả về từ Backend API.
export class ApiError extends Error {
    constructor(
        public status: number,
        public code: string,
        message: string,
    ) {
        super(message);
    }
}

// Lấy mới CSRF token từ Backend.
export async function refreshCsrf() {
    const response = await fetch("/api/auth/csrf", {
        credentials: "same-origin",
    });
    if (!response.ok)
        throw new Error("Không thể lấy phiên bảo mật. Vui lòng thử lại.");
    token = (await response.json()) as Token;
}

// Hàm fetch gọi API Backend kèm cookie và CSRF token.
export async function api<T>(
    path: string,
    method = "GET",
    body?: unknown,
): Promise<T> {
    const headers: Record<string, string> = {};
    if (method !== "GET") {
        if (!token) await refreshCsrf();
        headers[token!.headerName] = token!.token;
    }
    if (body !== undefined) headers["Content-Type"] = "application/json";
    const response = await fetch("/api" + path, {
        method,
        credentials: "same-origin",
        headers,
        body: body === undefined ? undefined : JSON.stringify(body),
    });
    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        if (response.status === 403) token = null;
        if (response.status === 401 && path !== "/auth/login")
            window.dispatchEvent(new Event("session-expired"));
        const fields = Object.values(error.fieldErrors || {}).join("; ");
        throw new ApiError(
            response.status,
            error.code || "REQUEST_FAILED",
            fields || error.message || "Không thể xử lý yêu cầu.",
        );
    }
    if (response.status === 204 || response.headers.get("content-length") === "0")
        return undefined as T;
    const text = await response.text();
    return (text ? JSON.parse(text) : undefined) as T;
}

export const message = (error: unknown) =>
    error instanceof Error ? error.message : "Có lỗi kết nối. Vui lòng thử lại.";
export const money = (value: string | bigint | number) =>
    new Intl.NumberFormat("vi-VN", {
        style: "currency",
        currency: "VND",
        maximumFractionDigits: 0,
    }).format(BigInt(value));
export const time = (value: string) =>
    new Intl.DateTimeFormat("vi-VN", {
        hour: "2-digit",
        minute: "2-digit",
        timeZone: "Asia/Ho_Chi_Minh",
    }).format(new Date(value));
export const dateTime = (value: string) =>
    new Intl.DateTimeFormat("vi-VN", {
        dateStyle: "short",
        timeStyle: "short",
        timeZone: "Asia/Ho_Chi_Minh",
    }).format(new Date(value));
export const today = () =>
    new Intl.DateTimeFormat("sv-SE", {timeZone: "Asia/Ho_Chi_Minh"}).format(
        new Date(),
    );
export const statusName = {
    CONFIRMED: "Đã xác nhận",
    CHECKED_IN: "Đang sử dụng",
    COMPLETED: "Hoàn tất",
    CANCELLED: "Đã hủy",
};
