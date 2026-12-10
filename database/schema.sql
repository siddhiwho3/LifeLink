DROP DATABASE IF EXISTS lifelink_db;
CREATE DATABASE lifelink_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE lifelink_db;


CREATE TABLE users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(30)  NOT NULL,
    password_hash  VARCHAR(200) NOT NULL,            -- PBKDF2: iterations:salt:hash
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(120) NOT NULL,
    phone          VARCHAR(16)  NOT NULL,
    role           ENUM('ADMIN','STAFF','DONOR') NOT NULL,
    is_active      TINYINT(1)   NOT NULL DEFAULT 1,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login     TIMESTAMP    NULL,
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email    UNIQUE (email),
    CONSTRAINT uq_users_phone    UNIQUE (phone)
) ENGINE=InnoDB;


CREATE TABLE hospitals (
    hospital_id  INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(120) NOT NULL,
    address      VARCHAR(200) NOT NULL,
    city         VARCHAR(60)  NOT NULL,
    phone        VARCHAR(16)  NOT NULL,
    email        VARCHAR(120) NULL,
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_hospital_name_city UNIQUE (name, city)
) ENGINE=InnoDB;


CREATE TABLE blood_banks (
    bank_id      INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(120) NOT NULL,
    hospital_id  INT NULL,
    address      VARCHAR(200) NOT NULL,
    city         VARCHAR(60)  NOT NULL,
    phone        VARCHAR(16)  NOT NULL,
    email        VARCHAR(120) NULL,
    license_no   VARCHAR(40)  NOT NULL,
    is_active    TINYINT(1)   NOT NULL DEFAULT 1,
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_bank_license UNIQUE (license_no),
    CONSTRAINT fk_bank_hospital FOREIGN KEY (hospital_id)
        REFERENCES hospitals(hospital_id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE hospital_staff (
    user_id      INT PRIMARY KEY,
    bank_id      INT NOT NULL,
    designation  VARCHAR(60) NOT NULL DEFAULT 'Blood Bank Officer',
    CONSTRAINT fk_staff_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_staff_bank FOREIGN KEY (bank_id) REFERENCES blood_banks(bank_id) ON DELETE RESTRICT
) ENGINE=InnoDB;


CREATE TABLE donors (
    donor_id            INT AUTO_INCREMENT PRIMARY KEY,
    user_id             INT NOT NULL,
    date_of_birth       DATE NOT NULL,
    gender              ENUM('MALE','FEMALE','OTHER') NOT NULL,
    blood_group         ENUM('A+','A-','B+','B-','AB+','AB-','O+','O-') NOT NULL,
    address             VARCHAR(200) NOT NULL,
    city                VARCHAR(60)  NOT NULL,
    last_donation_date  DATE NULL,
    is_available        TINYINT(1) NOT NULL DEFAULT 1,
    contact_consent     TINYINT(1) NOT NULL DEFAULT 0,
    eligibility_status  ENUM('PRELIM_ELIGIBLE','DEFERRED') NOT NULL DEFAULT 'PRELIM_ELIGIBLE',
    screened_on         DATE NULL,
    CONSTRAINT uq_donor_user UNIQUE (user_id),
    CONSTRAINT fk_donor_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_donor_group_city (blood_group, city)
) ENGINE=InnoDB;


CREATE TABLE appointments (
    appointment_id    INT AUTO_INCREMENT PRIMARY KEY,
    donor_id          INT NOT NULL,
    bank_id           INT NOT NULL,
    appointment_time  DATETIME NOT NULL,
    status            ENUM('SCHEDULED','COMPLETED','CANCELLED','MISSED') NOT NULL DEFAULT 'SCHEDULED',
    notes             VARCHAR(255) NULL,
    created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appt_donor FOREIGN KEY (donor_id) REFERENCES donors(donor_id) ON DELETE CASCADE,
    CONSTRAINT fk_appt_bank  FOREIGN KEY (bank_id)  REFERENCES blood_banks(bank_id) ON DELETE RESTRICT,
    INDEX idx_appt_time (appointment_time)
) ENGINE=InnoDB;


CREATE TABLE donations (
    donation_id     INT AUTO_INCREMENT PRIMARY KEY,
    donor_id        INT NOT NULL,
    bank_id         INT NOT NULL,
    appointment_id  INT NULL,
    donation_date   DATE NOT NULL,
    volume_ml       INT  NOT NULL,
    status          ENUM('SCHEDULED','COMPLETED','DEFERRED','CANCELLED') NOT NULL DEFAULT 'COMPLETED',
    receipt_no      VARCHAR(30) NULL,
    notes           VARCHAR(255) NULL,
    recorded_by     INT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_donation_receipt UNIQUE (receipt_no),
    CONSTRAINT chk_donation_volume CHECK (volume_ml BETWEEN 0 AND 500),
    CONSTRAINT fk_don_donor FOREIGN KEY (donor_id) REFERENCES donors(donor_id) ON DELETE RESTRICT,
    CONSTRAINT fk_don_bank  FOREIGN KEY (bank_id)  REFERENCES blood_banks(bank_id) ON DELETE RESTRICT,
    CONSTRAINT fk_don_appt  FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id) ON DELETE SET NULL,
    CONSTRAINT fk_don_user  FOREIGN KEY (recorded_by) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_donation_date (donation_date)
) ENGINE=InnoDB;

CREATE TABLE blood_requests (
    request_id       INT AUTO_INCREMENT PRIMARY KEY,
    request_code     VARCHAR(30) NULL,
    patient_ref      VARCHAR(40) NOT NULL,
    blood_group      ENUM('A+','A-','B+','B-','AB+','AB-','O+','O-') NOT NULL,
    units_required   INT NOT NULL,
    units_allocated  INT NOT NULL DEFAULT 0,
    hospital_id      INT NULL,
    hospital_name    VARCHAR(120) NOT NULL,
    city             VARCHAR(60)  NOT NULL,
    contact_name     VARCHAR(100) NOT NULL,
    contact_phone    VARCHAR(16)  NOT NULL,
    required_date    DATE NOT NULL,
    urgency          ENUM('CRITICAL','HIGH','NORMAL') NOT NULL DEFAULT 'NORMAL',
    status           ENUM('PENDING','PROCESSING','FULFILLED','CANCELLED') NOT NULL DEFAULT 'PENDING',
    created_by       INT NULL,
    notes            VARCHAR(255) NULL,
    created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_request_code UNIQUE (request_code),
    CONSTRAINT chk_req_units CHECK (units_required BETWEEN 1 AND 20),
    CONSTRAINT chk_req_alloc CHECK (units_allocated >= 0 AND units_allocated <= units_required),
    CONSTRAINT fk_req_hospital FOREIGN KEY (hospital_id) REFERENCES hospitals(hospital_id) ON DELETE SET NULL,
    CONSTRAINT fk_req_user     FOREIGN KEY (created_by)  REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_req_status_urgency (status, urgency)
) ENGINE=InnoDB;


CREATE TABLE blood_inventory (
    unit_id            INT AUTO_INCREMENT PRIMARY KEY,
    unit_code          VARCHAR(30) NOT NULL,
    bank_id            INT NOT NULL,
    blood_group        ENUM('A+','A-','B+','B-','AB+','AB-','O+','O-') NOT NULL,
    volume_ml          INT NOT NULL,
    collection_date    DATE NOT NULL,
    expiry_date        DATE NOT NULL,
    status             ENUM('AVAILABLE','RESERVED','ALLOCATED','EXPIRED','DISCARDED') NOT NULL DEFAULT 'AVAILABLE',
    storage_location   VARCHAR(60) NULL,
    donation_id        INT NULL,
    request_id         INT NULL,
    discard_reason     VARCHAR(255) NULL,
    status_changed_on  DATE NULL,
    created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_unit_code UNIQUE (unit_code),
    CONSTRAINT uq_unit_donation UNIQUE (donation_id),
    CONSTRAINT chk_unit_volume CHECK (volume_ml > 0),
    CONSTRAINT chk_unit_dates  CHECK (expiry_date > collection_date),
    CONSTRAINT fk_unit_bank     FOREIGN KEY (bank_id)     REFERENCES blood_banks(bank_id) ON DELETE RESTRICT,
    CONSTRAINT fk_unit_donation FOREIGN KEY (donation_id) REFERENCES donations(donation_id) ON DELETE SET NULL,
    CONSTRAINT fk_unit_request  FOREIGN KEY (request_id)  REFERENCES blood_requests(request_id) ON DELETE SET NULL,
    INDEX idx_unit_lookup (bank_id, blood_group, status),
    INDEX idx_unit_expiry (expiry_date)
) ENGINE=InnoDB;

CREATE TABLE donation_history (
    history_id   INT AUTO_INCREMENT PRIMARY KEY,
    donor_id     INT NOT NULL,
    donation_id  INT NULL,
    event_type   VARCHAR(40) NOT NULL,
    event_time   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description  VARCHAR(255) NOT NULL,
    CONSTRAINT fk_hist_donor    FOREIGN KEY (donor_id)    REFERENCES donors(donor_id) ON DELETE CASCADE,
    CONSTRAINT fk_hist_donation FOREIGN KEY (donation_id) REFERENCES donations(donation_id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE notifications (
    notification_id  INT AUTO_INCREMENT PRIMARY KEY,
    user_id          INT NOT NULL,
    title            VARCHAR(120) NOT NULL,
    message          VARCHAR(500) NOT NULL,
    type             ENUM('INFO','SUCCESS','WARNING','CRITICAL') NOT NULL DEFAULT 'INFO',
    is_read          TINYINT(1) NOT NULL DEFAULT 0,
    created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_notif_user (user_id, is_read)
) ENGINE=InnoDB;

CREATE TABLE audit_logs (
    log_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NULL,
    action      VARCHAR(60) NOT NULL,
    entity      VARCHAR(40) NOT NULL,
    entity_id   INT NULL,
    details     VARCHAR(500) NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_audit_time (created_at)
) ENGINE=InnoDB;

CREATE TABLE stock_thresholds (
    blood_group  ENUM('A+','A-','B+','B-','AB+','AB-','O+','O-') PRIMARY KEY,
    min_units    INT NOT NULL DEFAULT 5,
    CONSTRAINT chk_threshold CHECK (min_units >= 0)
) ENGINE=InnoDB;
