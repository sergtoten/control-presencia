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
