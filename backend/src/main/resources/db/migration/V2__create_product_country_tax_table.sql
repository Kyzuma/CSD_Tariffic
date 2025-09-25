CREATE TABLE country (
  id SERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  isocode VARCHAR(10) NOT NULL,
  UNIQUE(name, isocode)
);

CREATE TABLE product (
  id SERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  category VARCHAR(50) NOT NULL,
  UNIQUE (name, category)

);

CREATE TABLE tax (
  id SERIAL PRIMARY KEY,
  rate NUMERIC(5,2) NOT NULL,
  taxType VARCHAR(50) NOT NULL,
  country_id BIGINT REFERENCES country(id),
  product_id BIGINT REFERENCES product(id)
);