-- Enable UUID generation extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
-- Or, if you prefer pgcrypto's gen_random_uuid():
-- CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Create the user table
CREATE TABLE IF NOT EXISTS "user" (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(), -- use uuid_generate_v4() if uuid-ossp
    type TEXT NOT NULL,                            -- type of user (e.g., 'admin', 'customer')
    name TEXT NOT NULL,
    created_date TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

-- Optional: add an index on type if you query/filter by it often
CREATE INDEX IF NOT EXISTS idx_user_type ON "user"(type);
