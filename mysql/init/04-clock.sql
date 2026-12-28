CREATE TABLE punches(
    id                  CHAR(36)        PRIMARY KEY,
    organization_id     CHAR(36)        NOT NULL,
    person_id           CHAR(36)        NOT NULL,
    type                VARCHAR(3)      NOT NULL,
    origin              VARCHAR(4)      NOT NULL,
    occurred_at         TIMESTAMP(3)    NOT NULL,
    FOREIGN KEY (organization_id) REFERENCES  organizations(id),
    FOREIGN KEY (person_id) REFERENCES users(id),
    INDEX   idx_punches_person_date (organization_id, person_id, occurred_at)
);

CREATE TABLE clock_codes (
    organization_id     CHAR(36)    NOT NULL,
    code                CHAR(6)     NOT NULL,
    expires_at          TIMESTAMP(3)   NOT NULL,
    PRIMARY KEY (organization_id, code),
    FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE
);
