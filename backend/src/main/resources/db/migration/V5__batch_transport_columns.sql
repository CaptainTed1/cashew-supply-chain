-- Optional transport details captured inline on a purchase batch (no separate
-- transport entity). transport_mode / transport_cost already exist from V1.
ALTER TABLE batches ADD COLUMN IF NOT EXISTS transporter_name VARCHAR(120);
ALTER TABLE batches ADD COLUMN IF NOT EXISTS vehicle_number VARCHAR(40);
ALTER TABLE batches ADD COLUMN IF NOT EXISTS transport_contact VARCHAR(20);
