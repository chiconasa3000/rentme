CREATE TABLE services(
	id BIGSERIAL PRIMARY KEY,
	name VARCHAR(100) NOT NULL UNIQUE,
	is_tenant_service BOOLEAN NOT NULL DEFAULT TRUE
);

-- Seed initial data
INSERT INTO services (name, is_tenant_service) VALUES
	('Electricity', TRUE),
	('Water', TRUE),
	('Wi-fi', TRUE),
	('Cellphone', FALSE),
	('Cable', FALSE);
