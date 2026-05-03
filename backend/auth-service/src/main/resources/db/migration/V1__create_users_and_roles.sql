-- Vedat Bitirme Projesi: auth-service ilk schema
CREATE TABLE roles (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(32)  NOT NULL UNIQUE
);

INSERT INTO roles (name) VALUES ('ROLE_USER'), ('ROLE_ADMIN'), ('ROLE_SELLER');

CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(150) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    first_name      VARCHAR(80)  NOT NULL,
    last_name       VARCHAR(80)  NOT NULL,
    phone           VARCHAR(20),
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ
);

CREATE INDEX idx_users_email ON users(email);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- Default admin (sifre: VedatAdmin123!)
-- BCrypt hash $2a$10$XzVa3dD0gFmSgK0xvP0Wee.rYPTyBg9rJgD3gZA5pLTcoPq7mYXIK
INSERT INTO users (email, password_hash, first_name, last_name, is_active)
VALUES ('admin@vedat-ecommerce.com',
        '$2a$10$XzVa3dD0gFmSgK0xvP0Wee.rYPTyBg9rJgD3gZA5pLTcoPq7mYXIK',
        'Vedat', 'Admin', TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'admin@vedat-ecommerce.com' AND r.name IN ('ROLE_ADMIN', 'ROLE_USER');
