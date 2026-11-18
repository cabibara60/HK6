CREATE TABLE app_user (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 full_name VARCHAR(120) NOT NULL,
 email VARCHAR(254) NOT NULL UNIQUE,
 phone VARCHAR(20) NOT NULL,
 password_hash VARCHAR(255) NOT NULL,
 role VARCHAR(24) NOT NULL,
 active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);
CREATE TABLE vehicle (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 customer_id BIGINT NOT NULL,
 plate VARCHAR(20) NOT NULL UNIQUE,
 brand VARCHAR(60) NOT NULL,
 model VARCHAR(60) NOT NULL,
 manufacture_year SMALLINT,
 active BOOLEAN NOT NULL DEFAULT TRUE,
 FOREIGN KEY (customer_id) REFERENCES app_user(id)
);
CREATE TABLE service_item (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 name VARCHAR(120) NOT NULL,
 description VARCHAR(1000) NOT NULL,
 price DECIMAL(12,0) NOT NULL CHECK (price >= 0),
 duration_minutes INT NOT NULL CHECK (duration_minutes > 0 AND MOD(duration_minutes,30)=0),
 active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE bay (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 name VARCHAR(80) NOT NULL,
 active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE scheduling_lock (id INT PRIMARY KEY);
INSERT INTO scheduling_lock(id) VALUES (1);
CREATE TABLE appointment (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 code VARCHAR(32) NOT NULL UNIQUE,
 customer_id BIGINT NOT NULL,
 vehicle_id BIGINT NOT NULL,
 bay_id BIGINT NOT NULL,
 technician_id BIGINT,
 start_at TIMESTAMP(6) NOT NULL,
 end_at TIMESTAMP(6) NOT NULL,
 status VARCHAR(24) NOT NULL,
 estimated_total DECIMAL(12,0) NOT NULL,
 note VARCHAR(1000) NOT NULL,
 repair_note VARCHAR(2000) NOT NULL DEFAULT '',
 version INT NOT NULL DEFAULT 0,
 created_by BIGINT NOT NULL,
 created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 CHECK (end_at > start_at),
 FOREIGN KEY (customer_id) REFERENCES app_user(id),
 FOREIGN KEY (vehicle_id) REFERENCES vehicle(id),
 FOREIGN KEY (bay_id) REFERENCES bay(id),
 FOREIGN KEY (technician_id) REFERENCES app_user(id),
 FOREIGN KEY (created_by) REFERENCES app_user(id)
);
CREATE INDEX ix_appointment_customer ON appointment(customer_id,start_at,id);
CREATE INDEX ix_appointment_date ON appointment(start_at,id);
CREATE INDEX ix_appointment_technician ON appointment(technician_id,start_at,id);
CREATE TABLE appointment_service (
 appointment_id BIGINT NOT NULL,
 service_id BIGINT NOT NULL,
 name_snapshot VARCHAR(120) NOT NULL,
 price_snapshot DECIMAL(12,0) NOT NULL,
 duration_snapshot INT NOT NULL,
 PRIMARY KEY (appointment_id,service_id),
 FOREIGN KEY (appointment_id) REFERENCES appointment(id),
 FOREIGN KEY (service_id) REFERENCES service_item(id)
);
CREATE TABLE bay_slot (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 bay_id BIGINT NOT NULL,
 vehicle_id BIGINT NOT NULL,
 start_at TIMESTAMP(6) NOT NULL,
 appointment_id BIGINT NOT NULL,
 UNIQUE (bay_id,start_at),
 UNIQUE (vehicle_id,start_at),
 FOREIGN KEY (bay_id) REFERENCES bay(id),
 FOREIGN KEY (vehicle_id) REFERENCES vehicle(id),
 FOREIGN KEY (appointment_id) REFERENCES appointment(id)
);
CREATE TABLE technician_slot (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 technician_id BIGINT NOT NULL,
 start_at TIMESTAMP(6) NOT NULL,
 appointment_id BIGINT NOT NULL,
 UNIQUE (technician_id,start_at),
 FOREIGN KEY (technician_id) REFERENCES app_user(id),
 FOREIGN KEY (appointment_id) REFERENCES appointment(id)
);
CREATE TABLE appointment_history (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 appointment_id BIGINT NOT NULL,
 actor_id BIGINT NOT NULL,
 action VARCHAR(40) NOT NULL,
 old_status VARCHAR(24),
 new_status VARCHAR(24) NOT NULL,
 detail VARCHAR(2000) NOT NULL,
 created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY (appointment_id) REFERENCES appointment(id),
 FOREIGN KEY (actor_id) REFERENCES app_user(id)
);
CREATE INDEX ix_history_appointment ON appointment_history(appointment_id,id);
CREATE TABLE idempotency_record (
 actor_id BIGINT NOT NULL,
 request_key VARCHAR(64) NOT NULL,
 payload_hash VARCHAR(64) NOT NULL,
 appointment_id BIGINT NOT NULL,
 PRIMARY KEY (actor_id,request_key),
 FOREIGN KEY (actor_id) REFERENCES app_user(id),
 FOREIGN KEY (appointment_id) REFERENCES appointment(id)
);
