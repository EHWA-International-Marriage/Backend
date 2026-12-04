ALTER TABLE users
    ADD COLUMN otp_secret VARCHAR(255) AFTER password;
