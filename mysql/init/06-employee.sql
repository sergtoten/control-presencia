CREATE TABLE employees (
    person_id           CHAR(36)        NOT NULL,
    organization_id     CHAR(36)        NOT NULL,
    position            VARCHAR(100)    NOT NULL,
    employee_number     VARCHAR(30)     NOT NULL,
    workplace           VARCHAR(100)    NOT NULL,
    contract_type       VARCHAR(30)     NOT NULL,
    hire_date           DATE            NOT NULL,
    PRIMARY KEY (organization_id, person_id),
    FOREIGN KEY (person_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE,
    UNIQUE (organization_id, employee_number)
);
