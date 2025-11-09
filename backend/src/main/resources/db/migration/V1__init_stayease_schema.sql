-- ======================================================
-- StayEase DB Schema Initialization
-- Version: 1.1
-- Description: Base schema for multi-tenant PG management (Static QR onboarding)
-- ======================================================

SET default_storage_engine=INNODB;

-- ======================================================
-- USERS TABLE
-- ======================================================
CREATE TABLE users (
    user_id CHAR(36) PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('tenant','owner','admin','staff') NOT NULL,
    profile JSON DEFAULT JSON_OBJECT(),
    is_active BOOLEAN DEFAULT TRUE,
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ======================================================
-- PROPERTIES TABLE
-- ======================================================
CREATE TABLE properties (
    property_id CHAR(36) PRIMARY KEY,
    owner_id CHAR(36) NOT NULL,
    name VARCHAR(200) NOT NULL,
    address TEXT,
    city VARCHAR(100),
    state VARCHAR(100),
    postal_code VARCHAR(20),
    meta JSON DEFAULT JSON_OBJECT(),
    is_active BOOLEAN DEFAULT TRUE,
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_owner FOREIGN KEY (owner_id) REFERENCES users(user_id)
);

-- ======================================================
-- FLOORS TABLE
-- ======================================================
CREATE TABLE floors (
    floor_id CHAR(36) PRIMARY KEY,
    property_id CHAR(36) NOT NULL,
    floor_number VARCHAR(20),
    name VARCHAR(100),
    meta JSON DEFAULT JSON_OBJECT(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (property_id) REFERENCES properties(property_id) ON DELETE CASCADE
);

-- ======================================================
-- ROOMS TABLE
-- ======================================================
CREATE TABLE rooms (
    room_id CHAR(36) PRIMARY KEY,
    floor_id CHAR(36) NOT NULL,
    room_code VARCHAR(50),
    sharing_type ENUM('single','double','triple','quad') DEFAULT 'single',
    max_capacity INT DEFAULT 1,
    rent_base DECIMAL(12,2),
    status ENUM('available','occupied','maintenance') DEFAULT 'available',
    meta JSON DEFAULT JSON_OBJECT(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (floor_id) REFERENCES floors(floor_id) ON DELETE CASCADE
);

-- ======================================================
-- BEDS TABLE
-- ======================================================
CREATE TABLE beds (
    bed_id CHAR(36) PRIMARY KEY,
    room_id CHAR(36) NOT NULL,
    bed_code VARCHAR(50),
    is_available BOOLEAN DEFAULT TRUE,
    current_tenant_id CHAR(36) NULL,
    meta JSON DEFAULT JSON_OBJECT(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE
);

-- ======================================================
-- TENANTS TABLE
-- ======================================================
CREATE TABLE tenants (
    tenant_id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    property_id CHAR(36) NOT NULL,
    bed_id CHAR(36) NOT NULL,
    qr_ref_id CHAR(36) NULL,
    join_date DATE,
    lease_start DATE,
    lease_end DATE,
    monthly_rent DECIMAL(12,2),
    security_deposit DECIMAL(12,2),
    deposit_paid BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    profile_data JSON DEFAULT JSON_OBJECT(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (property_id) REFERENCES properties(property_id),
    FOREIGN KEY (bed_id) REFERENCES beds(bed_id)
);

-- ======================================================
-- PAYMENTS TABLE
-- ======================================================
CREATE TABLE payments (
    payment_id CHAR(36) PRIMARY KEY,
    tenant_id CHAR(36) NOT NULL,
    amount DECIMAL(12,2),
    currency VARCHAR(10) DEFAULT 'INR',
    payment_method VARCHAR(50),
    provider_ref VARCHAR(255),
    status ENUM('pending','success','failed','refunded') DEFAULT 'pending',
    paid_at TIMESTAMP NULL,
    meta JSON DEFAULT JSON_OBJECT(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (tenant_id) REFERENCES tenants(tenant_id)
);

-- ======================================================
-- INVOICES TABLE
-- ======================================================
CREATE TABLE invoices (
    invoice_id CHAR(36) PRIMARY KEY,
    tenant_id CHAR(36) NOT NULL,
    payment_id CHAR(36) NULL,
    amount DECIMAL(12,2),
    due_date DATE,
    issued_date DATE DEFAULT (CURRENT_DATE),
    status ENUM('issued','paid','overdue','cancelled') DEFAULT 'issued',
    pdf_url VARCHAR(1024),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (tenant_id) REFERENCES tenants(tenant_id),
    FOREIGN KEY (payment_id) REFERENCES payments(payment_id)
);

-- ======================================================
-- COMPLAINTS TABLE
-- ======================================================
CREATE TABLE complaints (
    complaint_id CHAR(36) PRIMARY KEY,
    tenant_id CHAR(36) NOT NULL,
    property_id CHAR(36) NOT NULL,
    room_id CHAR(36),
    title VARCHAR(255),
    description TEXT,
    priority ENUM('low','medium','high') DEFAULT 'medium',
    status ENUM('open','in_progress','resolved','closed') DEFAULT 'open',
    assigned_to CHAR(36),
    attachments JSON DEFAULT JSON_OBJECT(),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    FOREIGN KEY (tenant_id) REFERENCES tenants(tenant_id),
    FOREIGN KEY (property_id) REFERENCES properties(property_id),
    FOREIGN KEY (room_id) REFERENCES rooms(room_id),
    FOREIGN KEY (assigned_to) REFERENCES users(user_id)
);

-- ======================================================
-- NOTIFICATIONS TABLE
-- ======================================================
CREATE TABLE notifications (
    notif_id CHAR(36) PRIMARY KEY,
    user_id CHAR(36),
    type VARCHAR(50),
    channel ENUM('email','whatsapp','push'),
    message TEXT,
    payload JSON DEFAULT JSON_OBJECT(),
    is_sent BOOLEAN DEFAULT FALSE,
    sent_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- ======================================================
-- DOCUMENTS TABLE
-- ======================================================
CREATE TABLE documents (
    doc_id CHAR(36) PRIMARY KEY,
    uploaded_by CHAR(36),
    property_id CHAR(36),
    tenant_id CHAR(36),
    doc_type VARCHAR(50),
    file_url VARCHAR(1024),
    meta JSON DEFAULT JSON_OBJECT(),
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (uploaded_by) REFERENCES users(user_id),
    FOREIGN KEY (property_id) REFERENCES properties(property_id),
    FOREIGN KEY (tenant_id) REFERENCES tenants(tenant_id)
);

-- ======================================================
-- STATIC ONBOARDING QR TABLE
-- ======================================================
CREATE TABLE onboarding_qr (
    qr_id CHAR(36) PRIMARY KEY,
    property_id CHAR(36) NOT NULL,
    floor_id CHAR(36) NULL,
    room_id CHAR(36) NULL,
    bed_id CHAR(36) NULL,
    qr_type ENUM('property','floor','room','bed') DEFAULT 'property',
    qr_code_url VARCHAR(1024) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (property_id) REFERENCES properties(property_id),
    FOREIGN KEY (floor_id) REFERENCES floors(floor_id),
    FOREIGN KEY (room_id) REFERENCES rooms(room_id),
    FOREIGN KEY (bed_id) REFERENCES beds(bed_id)
);

-- ======================================================
-- INDEXES
-- ======================================================
CREATE INDEX idx_user_role ON users(role);
CREATE INDEX idx_property_owner ON properties(owner_id);
CREATE INDEX idx_tenant_property ON tenants(property_id);
CREATE INDEX idx_payment_tenant ON payments(tenant_id);
CREATE INDEX idx_invoice_tenant ON invoices(tenant_id);
CREATE INDEX idx_complaint_status ON complaints(status);
CREATE INDEX idx_notification_user ON notifications(user_id);
CREATE INDEX idx_document_property ON documents(property_id);
CREATE INDEX idx_document_tenant ON documents(tenant_id);
CREATE INDEX idx_onboarding_qr_property ON onboarding_qr(property_id);
CREATE INDEX idx_onboarding_qr_type ON onboarding_qr(qr_type);
