CREATE TABLE tenant_payments(
	id BIGSERIAL PRIMARY KEY,
	tenant_id BIGINT NOT NULL REFERENCES tenants(id) ON DELETE RESTRICT,
	amount_paid NUMERIC(10,2) NOT NULL CHECK (amount_paid > 0),
	payment_date DATE NOT NULL,
	billing_month VARCHAR(7) NOT NULL, -- Format: 'YYYY-MM' (e.g.,  '2026-12')
	late_fee NUMERIC(10,2) NOT NULL DEFAULT 0.00 CHECK (late_fee >=0),
	created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Optional index to speed up querying a tenant's payment history by month
CREATE INDEX idx_tenant_payments_tenant_month
	ON tenant_payments(tenant_id, billing_month);
