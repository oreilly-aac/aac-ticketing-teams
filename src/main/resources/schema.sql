CREATE TABLE IF NOT EXISTS customers (
    id     VARCHAR(16) PRIMARY KEY,
    name   VARCHAR(200) NOT NULL,
    city   VARCHAR(120),
    state  VARCHAR(120),
    email  VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS experts (
    id     VARCHAR(16) PRIMARY KEY,
    name   VARCHAR(200) NOT NULL,
    city   VARCHAR(120),
    state  VARCHAR(120),
    email  VARCHAR(200),
    status VARCHAR(20) NOT NULL DEFAULT 'available'
);

CREATE TABLE IF NOT EXISTS tickets (
    id             VARCHAR(16) PRIMARY KEY,
    customer_id    VARCHAR(16) NOT NULL,
    customer_name  VARCHAR(200),
    customer_email VARCHAR(200),
    description    TEXT,
    city           VARCHAR(120),
    state          VARCHAR(120),
    status         VARCHAR(20) NOT NULL DEFAULT 'QUEUED',
    expert_id      VARCHAR(16),
    created_at     TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS ticket_queue (
    id          BIGSERIAL PRIMARY KEY,
    ticket_id   VARCHAR(16) NOT NULL,
    city        VARCHAR(120),
    state       VARCHAR(120),
    dispatched  BOOLEAN NOT NULL DEFAULT FALSE,
    enqueued_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS survey_templates (
    id        VARCHAR(64) PRIMARY KEY,
    name      VARCHAR(200) NOT NULL,
    questions TEXT
);

CREATE TABLE IF NOT EXISTS survey_invitations (
    token          VARCHAR(64) PRIMARY KEY,
    ticket_id      VARCHAR(16) NOT NULL,
    customer_email VARCHAR(200),
    link           VARCHAR(300),
    sent_at        TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS survey_responses (
    id           BIGSERIAL PRIMARY KEY,
    token        VARCHAR(64) NOT NULL,
    answers      TEXT,
    submitted_at TIMESTAMP NOT NULL DEFAULT now()
);
