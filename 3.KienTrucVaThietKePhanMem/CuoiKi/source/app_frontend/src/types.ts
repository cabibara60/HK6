export type Role = 'CUSTOMER' | 'RECEPTIONIST' | 'TECHNICIAN' | 'ADMIN';
export interface User { id: number; fullName: string; email: string; phone: string; role: Role; active: boolean }
export interface Vehicle { id: number; customerId: number; plate: string; brand: string; model: string; manufactureYear: number | null; active: boolean }
export interface ServiceItem { id: number; name: string; description: string; price: number; durationMinutes: number; active: boolean }
export interface Bay { id: number; name: string; active: boolean }
export interface Appointment {
  id: number; code: string; customerId: number; customerName: string; vehicleId: number; plate: string; vehicleName: string;
  bayId: number; bayName: string; technicianId: number | null; technicianName: string | null; startAt: string; endAt: string;
  status: string; estimatedTotal: number; note: string; repairNote: string; version: number; createdAt: string;
}
export interface Detail { appointment: Appointment; services: { serviceId: number; name: string; price: number; durationMinutes: number }[]; history: { id: number; actorName: string; action: string; oldStatus: string | null; newStatus: string; detail: string; createdAt: string }[] }
export interface Page { items: Appointment[]; page: number; size: number; hasNext: boolean }
export interface Available { startAt: string; endAt: string }
export type Notify = (message: string, error?: boolean) => void;
