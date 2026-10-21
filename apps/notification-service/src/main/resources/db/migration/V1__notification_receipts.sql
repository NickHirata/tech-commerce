CREATE TABLE notification_receipts (
    event_id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    status VARCHAR(30) NOT NULL,
    processed_at TIMESTAMPTZ NOT NULL,
    submitted_channels VARCHAR(100) NOT NULL
);

CREATE INDEX idx_notification_receipts_order_id ON notification_receipts (order_id);
