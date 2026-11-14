export type User = {
    id: string;
    fullName: string;
    email: string;
    role: "CUSTOMER" | "ADMIN";
};
export type Court = {
    id: string;
    name: string;
    imageUrl: string | null;
    hourlyPrice: string;
    active: boolean;
};
export type Equipment = {
    id: string;
    name: string;
    totalQuantity: number;
    rentalPrice: string;
    active: boolean;
};
export type Stock = {
    equipmentTypeId: string;
    name: string;
    available: number;
    rentalPrice: string;
};
export type Slot = {
    startsAt: string;
    endsAt: string;
    available: boolean;
    reason: string | null;
    equipment: Stock[];
};
export type Status = "CONFIRMED" | "CHECKED_IN" | "COMPLETED" | "CANCELLED";
export type BookingSummary = {
    equipmentRental: boolean;
    id: string;
    bookingCode: string;
    courtName: string;
    createdAt: string;
    startsAt: string;
    endsAt: string;
    status: Status;
    paymentStatus: string;
    totalAmount: string;
};
export type Booking = Omit<BookingSummary, "equipmentRental" | "createdAt"> & {
    customerId: string;
    courtId: string | null;
    courtAmount: string;
    rentalAmount: string;
    cancelledReason: string | null;
    rentalItems: {
        equipmentTypeId: string;
        name: string;
        quantity: number;
        handedOverQuantity: number;
        returnedQuantity: number;
        unitPrice: string;
        lineTotal: string;
    }[];
    availableActions: string[];
};
export type Page<T> = {
    content: T[];
    page: number;
    size: number;
    totalElements: number;
    totalPages: number;
};
export type Summary = {
    date: string;
    bookingsByStatus: Record<Status, string | number>;
    collectedAmount: string;
    outstandingEquipment: number;
};
export type Closure = {
    id: string;
    courtId: string;
    startsAt: string;
    endsAt: string;
    reason: string;
};
