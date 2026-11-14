ALTER TABLE payment_records
    ALTER COLUMN collected_by DROP NOT NULL,
ALTER
COLUMN collected_at DROP
NOT NULL,
    ADD COLUMN invoice varchar(32) UNIQUE,
    ADD COLUMN transaction_id varchar(128) UNIQUE;

-- Import attempts on installations that used the earlier SePay integration.
DO
$$
BEGIN
    IF
to_regclass('sepay_orders') IS NOT NULL THEN
UPDATE payment_records p
SET invoice        = s.invoice,
    transaction_id = s.transaction_id FROM sepay_orders s
WHERE s.booking_id = p.booking_id AND p.method = 'SEPAY' AND s.status = 'PAID';
INSERT INTO payment_records (booking_id, amount, method, invoice)
SELECT booking_id, amount, 'SEPAY', invoice
FROM sepay_orders
WHERE status = 'PENDING';
END IF;
END $$;
