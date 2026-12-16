CREATE TABLE account(
    id_account UUID PRIMARY KEY,
    type VARCHAR (20) NOT NULL CHECK ( type IN ('ACCOUNT', 'CREDIT_CARD')),
    id_bank VARCHAR (255) NOT NULL ,
    id_user UUID CONSTRAINT fk_users REFERENCES users(id) NOT NULL
);