--liquibase formatted sql

--changeset maxpri:01-init-schema
CREATE TABLE users (
    id UUID PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    role VARCHAR(50)
);

CREATE TABLE projects (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    manager_id UUID REFERENCES users(id),
    teamlead_id UUID REFERENCES users(id)
);

CREATE TABLE project_developers (
    project_id UUID REFERENCES projects(id),
    user_id UUID REFERENCES users(id),
    PRIMARY KEY (project_id, user_id)
);

CREATE TABLE project_testers (
    project_id UUID REFERENCES projects(id),
    user_id UUID REFERENCES users(id),
    PRIMARY KEY (project_id, user_id)
);

CREATE TABLE milestones (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    start_date DATE,
    end_date DATE,
    status VARCHAR(50),
    project_id UUID REFERENCES projects(id)
);

CREATE TABLE tickets (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(50),
    project_id UUID REFERENCES projects(id),
    milestone_id UUID REFERENCES milestones(id)
);

CREATE TABLE ticket_assignees (
    ticket_id UUID REFERENCES tickets(id),
    user_id UUID REFERENCES users(id),
    PRIMARY KEY (ticket_id, user_id)
);

CREATE TABLE bug_reports (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(50),
    project_id UUID REFERENCES projects(id),
    reporter_id UUID REFERENCES users(id)
);
