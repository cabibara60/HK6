-- A rental order has its own time, items, payment and lifecycle; it reserves no court.
-- Existing orders and their equipment allocations remain intact.
ALTER TABLE bookings ALTER COLUMN court_id DROP NOT NULL;
ALTER TABLE bookings ADD CONSTRAINT ck_order_court_price
    CHECK ((court_id IS NULL AND court_price_snapshot = 0)
        OR (court_id IS NOT NULL AND court_price_snapshot > 0));
