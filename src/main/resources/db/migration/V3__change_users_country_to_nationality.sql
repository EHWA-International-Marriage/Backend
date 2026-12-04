ALTER TABLE users
    ADD COLUMN nationality CHAR(2) AFTER email,
    DROP COLUMN country;
