CREATE TABLE incidents (
    id                  CHAR(36)    PRIMARY KEY,
    person_id           CHAR(36)    NOT NULL,
    organization_id     CHAR(36)    NOT NULL,
    date                DATE        NOT NULL,
    type                VARCHAR(20) NOT NULL,
    description         VARCHAR(500) NOT NULL,
    registered_by       CHAR(36)    NOT NULL,
    registered_at       TIMESTAMP(3) NOT NULL,
    FOREIGN KEY (organization_id) REFERENCES organizations(id),
    FOREIGN KEY (person_id) REFERENCES users(id),
    FOREIGN KEY (registered_by) REFERENCES users(id),
    INDEX idx_incidents_person_date (organization_id, person_id, date)
);
