CREATE TABLE servers (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    project_id UUID NOT NULL,
    refresh_at TIMESTAMP,
    status VARCHAR(30) NOT NULL,
    ssh_host VARCHAR(255) NOT NULL,
    ssh_user VARCHAR(255) NOT NULL,
    ssh_port INTEGER NOT NULL,
    ssh_credential_type VARCHAR(30) NOT NULL,
    ssh_secret bytea NOT NULL,
    CONSTRAINT fk_servers_projects FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);