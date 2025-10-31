-- liquibase formatted sql

-- changeset dlok:1
CREATE TABLE notification_task (
   id UUID PRIMARY KEY,
   chat_id BIGINT,
   message TEXT,
   date TIMESTAMP
);

