-- Run once as a MySQL administrator against the clinic database.
-- Replace the placeholder password locally; never commit a real password.
CREATE USER IF NOT EXISTS 'clinic_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_LOCAL_DB_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON webdev2_lab7.* TO 'clinic_app'@'localhost';
FLUSH PRIVILEGES;

-- Verify the runtime account is not root:
SHOW GRANTS FOR 'clinic_app'@'localhost';
