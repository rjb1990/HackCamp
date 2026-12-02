PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS InferenceResult;
DROP TABLE IF EXISTS ExceptionRecord;
DROP TABLE IF EXISTS Messages;
DROP TABLE IF EXISTS RoutingRule;

CREATE TABLE IF NOT EXISTS RoutingRule(
    id TEXT PRIMARY KEY, 
    name TEXT NOT NULL UNIQUE,
    condition TEXT NOT NULL,
    destination TEXT NOT NULL,
    priority INTEGER NOT NULL DEFAULT 0
        CHECK (priority IN (0, 1, 2, 3)),
    enabled INTEGER NOT NULL DEFAULT 1
        CHECK (enabled IN (0, 1))
);

CREATE TABLE IF NOT EXISTS Messages(
    id TEXT PRIMARY KEY,                -- UUID generated in Java
    type TEXT NOT NULL,
    payload TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'RECEIVED'
        CHECK (status IN ('RECEIVED', 'VALIDATED', 'ROUTED', 'EXCEPTION', 'COMPLETED')),
    receivedAt TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%S', 'now', 'localtime')),
    -- Routing result (NULL until routed)
    ruleId TEXT REFERENCES RoutingRule(id),
    routedTo TEXT,
    routedAt TEXT
);

CREATE TABLE IF NOT EXISTS ExceptionRecord(
    id TEXT PRIMARY KEY,
    messageId TEXT NOT NULL REFERENCES Messages(id),
    reason TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'OPEN'
        CHECK (status IN ('OPEN', 'ANALYSED', 'RETRY', 'RESOLVED')),
    createdAt TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%S', 'now', 'localtime'))
);

CREATE TABLE IF NOT EXISTS InferenceResult(
    id TEXT PRIMARY KEY,
    messageId TEXT NOT NULL REFERENCES Messages(id),
    summary TEXT NOT NULL,
    suggestion TEXT NOT NULL,
    createdAt TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%S', 'now', 'localtime'))
);