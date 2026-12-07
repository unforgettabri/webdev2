-- Run as a database administrator during initial setup.
-- This account is for application runtime only; keep schema migrations separate.
CREATE USER IF NOT EXISTS 'clinic_app'@'%' IDENTIFIED BY 'REPLACE_WITH_A_UNIQUE_LOCAL_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE
ON webdev2_lab7.* TO 'clinic_app'@'%';
FLUSH PRIVILEGES;
SHOW GRANTS FOR 'clinic_app'@'%';

-- CREATE/ALTER/INDEX/REFERENCES are intentionally not granted to the runtime account.
