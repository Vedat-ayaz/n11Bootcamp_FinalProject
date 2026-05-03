ALTER TABLE refresh_tokens
    ALTER COLUMN token TYPE VARCHAR(1024);

ALTER TABLE password_reset_tokens
    ALTER COLUMN token TYPE VARCHAR(1024);
