-- Seed roles
INSERT INTO role (id, name) VALUES
    (uuid_generate_v4(), 'ROLE_ADMIN'),
    (uuid_generate_v4(), 'ROLE_USER');

-- Seed users (temporary plain password in password_hash column, will be replaced later)
INSERT INTO "user" (id, username, password_hash, role_id)
SELECT uuid_generate_v4(), 'admin', 'admin123', r.id
FROM role r
WHERE r.name = 'ROLE_ADMIN';

INSERT INTO "user" (id, username, password_hash, role_id)
SELECT uuid_generate_v4(), 'user', 'user123', r.id
FROM role r
WHERE r.name = 'ROLE_USER';
