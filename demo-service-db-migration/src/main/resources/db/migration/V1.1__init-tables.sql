CREATE TABLE IF NOT EXISTS customer
(
    id
    INT
    NOT
    NULL
    AUTO_INCREMENT,
    status
    VARCHAR
(
    20
) NOT NULL,
    email VARCHAR
(
    50
) UNIQUE,
    name         VARCHAR(50),
    updated_time TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);
