-- The WIP inventory rework removed DELIVERED from the batch status vocabulary and
-- made ORDERED the default. Migrate any legacy DELIVERED rows to RECEIVED (they were
-- on-hand stock under the old model) so they keep counting and pass @Pattern on update,
-- and align the column default with the new entity default.
UPDATE batches SET status = 'RECEIVED' WHERE status = 'DELIVERED';
ALTER TABLE batches ALTER COLUMN status SET DEFAULT 'ORDERED';

-- Indexes backing the new status-filtered aggregates.
CREATE INDEX IF NOT EXISTS idx_customer_order_items_cashew_type_id ON customer_order_items(cashew_type_id);
CREATE INDEX IF NOT EXISTS idx_customer_orders_user_status ON customer_orders(user_id, status);
CREATE INDEX IF NOT EXISTS idx_batches_user_status ON batches(user_id, status);
