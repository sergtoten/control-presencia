CREATE TABLE users (
    id          CHAR(36)    PRIMARY KEY,
    dni         CHAR(9)    NOT NULL UNIQUE,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(254) NOT NULL UNIQUE,
    created_at  TIMESTAMP   NOT NULL
);

CREATE TABLE credentials (
    user_id         CHAR(36)        PRIMARY KEY ,
    password_hash   VARCHAR(255)    NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE sessions (
    token   CHAR(64)    PRIMARY KEY,
    user_id CHAR(36)    NOT NULL,
    created_at  TIMESTAMP NOT NULL,
    expires_at  TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_sessions_expires_at (expires_at)
);

CREATE TABLE organizations (
    id          CHAR(36)        PRIMARY KEY,
    name        VARCHAR(100)    NOT NULL UNIQUE,
    created_by  CHAR(36)        NOT NULL,
    created_at  TIMESTAMP       NOT NULL,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE memberships (
    user_id         CHAR(36)    NOT NULL ,
    organization_id CHAR(36)    NOT NULL ,
    role            VARCHAR(30) NOT NULL,
    joined_at      TIMESTAMP   NOT NULL,
    PRIMARY KEY (user_id, organization_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE,
    INDEX idx_memberships_organization (organization_id)
);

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

-- ---------- analytics-service: marts construidos desde el data lake ----------
CREATE TABLE IF NOT EXISTS processed_events (
    event_id CHAR(36) PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS attendance_mart (
    organization_id CHAR(36) NOT NULL,
    person_id       CHAR(36) NOT NULL,
    day             DATE     NOT NULL,
    entries         INT      NOT NULL,
    exits           INT      NOT NULL,
    qr_punches      INT      NOT NULL,
    code_punches    INT      NOT NULL,
    rejected        INT      NOT NULL,
    PRIMARY KEY (organization_id, day, person_id)
);

CREATE TABLE IF NOT EXISTS activity_mart (
    organization_id CHAR(36)    NOT NULL,
    day             DATE        NOT NULL,
    event_type      VARCHAR(40) NOT NULL,
    total           INT         NOT NULL,
    PRIMARY KEY (organization_id, day, event_type)
);

CREATE TABLE IF NOT EXISTS incident_mart (
    organization_id CHAR(36)    NOT NULL,
    person_id       CHAR(36)    NOT NULL,
    month           CHAR(7)     NOT NULL,
    type            VARCHAR(30) NOT NULL,
    total           INT         NOT NULL,
    PRIMARY KEY (organization_id, month, person_id, type)
);
