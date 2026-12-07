-- Run only on a disposable MySQL database created specifically for Week 16.
-- The JUnit test independently checks the configured database name before cleanup.
CREATE DATABASE IF NOT EXISTS webdev2_week16_it_local;
-- Configure MYSQL_IT_DATABASE=webdev2_week16_it_local and MYSQL_IT_URL to target it.
-- Use a dedicated local test account; do not reuse production credentials.
