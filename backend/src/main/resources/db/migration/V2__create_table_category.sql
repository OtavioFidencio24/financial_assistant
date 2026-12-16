CREATE TABLE categories(
    id UUID PRIMARY KEY,
    name varchar(100) NOT NULL UNIQUE,
    kind varchar(50)  NOT NULL CHECK (kind IN ('EXPENSE','INCOME','INVESTMENT'))
);