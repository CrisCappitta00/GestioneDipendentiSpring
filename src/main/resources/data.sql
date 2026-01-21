-- Create ADMIN if missing
INSERT INTO permission (permission_type)
SELECT 'ADMIN'
WHERE NOT EXISTS (
SELECT 1 FROM permission WHERE permission_type = 'ADMIN'
);

-- Create USER if missing
INSERT INTO permission (permission_type)
SELECT 'GUEST'
WHERE NOT EXISTS (
SELECT 1 FROM permission WHERE permission_type = 'GUEST'
);

-- email admin@gmail.com, nome admin password admin!1234
INSERT INTO users (username, email, password, permission_id)
SELECT
'Admin',
'admin@gmail.com',
'$2b$10$piasoScClqba/sI2BCzwIeKBKzzGNMeRnTrG4XTiR8X0lfUX5KyF6', -- bcrypt('admin!1234')
(SELECT id FROM permission WHERE permission_type = 'ADMIN')
WHERE NOT EXISTS (
SELECT 1 FROM users WHERE email = 'admin@gmail.com'
);
UPDATE users
SET password = '$2a$10$OcnfGKkLdeDOMYu8iDPp6uWSohJjlXrXD5zHK9LwXpJeW6Y/nzgYm'
where email = 'admin@gmail.com';

