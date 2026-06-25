-- HealthNet schema for PostgreSQL (database: ps_db)
-- The Java app auto-creates these tables on first run, but you can also
-- run this manually in pgAdmin's Query Tool if you want to inspect things first.

CREATE TABLE IF NOT EXISTS patients (
    patient_id INTEGER PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INTEGER,
    condition VARCHAR(100),
    admission_date VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS medical_records (
    record_id INTEGER PRIMARY KEY,
    patient_id INTEGER NOT NULL,
    diagnosis VARCHAR(150),
    treatment VARCHAR(150),
    cost NUMERIC(10,2),
    record_date VARCHAR(20)
);
