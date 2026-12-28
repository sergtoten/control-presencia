#!/bin/bash
set -e

mysql --user=root --password="$MYSQL_ROOT_PASSWORD" "$MYSQL_DATABASE" <<SQL
CREATE USER 'register'@'%' IDENTIFIED BY '${REGISTER_DB_PASSWORD}';
GRANT INSERT ON ${MYSQL_DATABASE}.users       TO 'register'@'%';
GRANT INSERT ON ${MYSQL_DATABASE}.credentials TO 'register'@'%';

CREATE USER 'login'@'%' IDENTIFIED BY '${LOGIN_DB_PASSWORD}';
GRANT SELECT (id, dni, email) ON ${MYSQL_DATABASE}.users TO 'login'@'%';
GRANT SELECT ON ${MYSQL_DATABASE}.credentials TO 'login'@'%';
GRANT SELECT, INSERT, DELETE ON ${MYSQL_DATABASE}.sessions TO 'login'@'%';
GRANT SELECT (user_id, organization_id, role) ON ${MYSQL_DATABASE}.memberships TO 'login'@'%';

CREATE USER 'organization'@'%' IDENTIFIED BY '${ORGANIZATION_DB_PASSWORD}';
GRANT SELECT, INSERT ON ${MYSQL_DATABASE}.organizations       TO 'organization'@'%';
GRANT SELECT, INSERT, DELETE ON ${MYSQL_DATABASE}.memberships TO 'organization'@'%';
GRANT UPDATE (role) ON ${MYSQL_DATABASE}.memberships TO 'organization'@'%';
GRANT SELECT (id, dni) ON ${MYSQL_DATABASE}.users TO 'organization'@'%';

CREATE USER 'schedule'@'%' IDENTIFIED BY '${SCHEDULE_DB_PASSWORD}';
GRANT SELECT, INSERT ON ${MYSQL_DATABASE}.schedules TO 'schedule'@'%';
GRANT SELECT, INSERT, DELETE ON ${MYSQL_DATABASE}.schedule_assignments TO 'schedule'@'%';
GRANT SELECT, INSERT, DELETE ON ${MYSQL_DATABASE}.schedule_exceptions TO 'schedule'@'%';

CREATE USER 'clock'@'%' IDENTIFIED BY '${CLOCK_DB_PASSWORD}';
GRANT SELECT, INSERT ON ${MYSQL_DATABASE}.punches TO 'clock'@'%';
GRANT SELECT, INSERT, DELETE ON ${MYSQL_DATABASE}.clock_codes TO 'clock'@'%';

CREATE USER 'presence'@'%' IDENTIFIED BY '${PRESENCE_DB_PASSWORD}';
GRANT SELECT, INSERT ON ${MYSQL_DATABASE}.incidents TO 'presence'@'%';

CREATE USER 'employee'@'%' IDENTIFIED BY '${EMPLOYEE_DB_PASSWORD}';
GRANT SELECT, INSERT, UPDATE ON ${MYSQL_DATABASE}.employees TO 'employee'@'%';
GRANT SELECT (id, dni, name, email) ON ${MYSQL_DATABASE}.users TO 'employee'@'%';

CREATE USER 'analytics'@'%' IDENTIFIED BY '${ANALYTICS_DB_PASSWORD}';
GRANT SELECT, INSERT ON ${MYSQL_DATABASE}.processed_events TO 'analytics'@'%';
GRANT SELECT, INSERT, UPDATE ON ${MYSQL_DATABASE}.attendance_mart TO 'analytics'@'%';
GRANT SELECT, INSERT, UPDATE ON ${MYSQL_DATABASE}.activity_mart TO 'analytics'@'%';
GRANT SELECT, INSERT, UPDATE ON ${MYSQL_DATABASE}.incident_mart TO 'analytics'@'%';
SQL
