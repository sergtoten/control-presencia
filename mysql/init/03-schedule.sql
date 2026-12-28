CREATE TABLE schedules (
    id              CHAR(36)        PRIMARY KEY,
    organization_id CHAR(36)        NOT NULL,
    name            VARCHAR(100)    NOT NULL,
    type            VARCHAR(20)     NOT NULL,
    slots           JSON            NOT NULL,
    days            JSON            NOT NULL,
    created_by      CHAR(36)        NOT NULL,
    created_at      TIMESTAMP       NOT NULL,
    UNIQUE KEY uq_schedules_organization_name (organization_id, name),
    FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE schedule_assignments (
    id              CHAR(36)        PRIMARY KEY,
    organization_id CHAR(36)        NOT NULL,
    person_id       CHAR(36)        NOT NULL,
    schedule_id     CHAR(36)        NOT NULL,
    kind            VARCHAR(10)     NOT NULL,
    from_date       DATE            NOT NULL,
    to_date         DATE            NOT NULL,
    shift_name      VARCHAR(50)     NULL,
    created_by      CHAR(36)        NOT NULL,
    created_at      TIMESTAMP       NOT NULL,
    FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE,
    FOREIGN KEY (person_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (schedule_id) REFERENCES schedules(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_assignments_person_dates (organization_id, person_id, from_date, to_date),
    INDEX idx_assignments_schedule_dates (schedule_id, from_date, to_date)
);

CREATE TABLE schedule_exceptions (
    id              CHAR(36)        PRIMARY KEY,
    organization_id CHAR(36)        NOT NULL,
    person_id       CHAR(36)        NULL,
    date            DATE            NOT NULL,
    slots           JSON            NOT NULL,
    created_by      CHAR(36)        NOT NULL,
    created_at      TIMESTAMP       NOT NULL,
    FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE,
    FOREIGN KEY (person_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_exceptions_date (organization_id, date, person_id)
);
