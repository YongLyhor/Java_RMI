

-- Step 1: Create the database (if it doesn't exist)
CREATE DATABASE IF NOT EXISTS auth_system
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Step 2: Select the database
USE auth_system;

-- Step 3: Drop users table if it already exists (for clean re-run)
DROP TABLE IF EXISTS users;

-- Step 4: Create the users table
CREATE TABLE users (
    id          INT           PRIMARY KEY AUTO_INCREMENT,  -- Unique auto-generated ID
    username    VARCHAR(50)   UNIQUE NOT NULL,              -- Login name (must be unique)
    password    VARCHAR(255)  NOT NULL,                     -- AES-encrypted password (Base64)
    email       VARCHAR(100)  NOT NULL,                     -- User's email address
    phone       VARCHAR(20)   DEFAULT '',                   -- Optional phone number
    created_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP     -- Auto-set on insert
);

-- Step 5: Verify the table was created successfully
DESCRIBE users;

