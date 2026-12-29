CREATE TABLE notice (
    id         BIGINT        NOT NULL AUTO_INCREMENT,
    title      VARCHAR(100)  NOT NULL,
    body       VARCHAR(2000) NOT NULL,
    expires_on DATE          NOT NULL,
    PRIMARY KEY (id)
);
