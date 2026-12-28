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
