-- Create HS_Categories table
CREATE TABLE hs_categories (
    hs_cat_code VARCHAR(2) PRIMARY KEY,
    description VARCHAR(750)
);

-- Create HS_Headings table
CREATE TABLE hs_headings (
    hs_cat_code VARCHAR(2),
    hs_head_code VARCHAR(2),
    description VARCHAR(750),
    PRIMARY KEY (hs_cat_code, hs_head_code),
    FOREIGN KEY (hs_cat_code) REFERENCES hs_categories (hs_cat_code)
);

-- Create HS_Codes table
CREATE TABLE hs_codes (
    hs_code VARCHAR(6) PRIMARY KEY,
    hs_cat_code VARCHAR(2) NOT NULL,
    hs_head_code VARCHAR(2) NOT NULL,
    hs_sub_code VARCHAR(2) NOT NULL,
    description VARCHAR(750),
    UNIQUE (hs_cat_code, hs_head_code, hs_sub_code),
    FOREIGN KEY (hs_cat_code, hs_head_code) REFERENCES hs_headings (hs_cat_code, hs_head_code)
);

-- Add indexes for better performance
CREATE INDEX idx_hs_headings_cat_code ON hs_headings (hs_cat_code);
CREATE INDEX idx_hs_codes_cat_head ON hs_codes (hs_cat_code, hs_head_code);
