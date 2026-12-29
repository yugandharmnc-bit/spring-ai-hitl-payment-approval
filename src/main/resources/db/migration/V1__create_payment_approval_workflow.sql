CREATE TABLE payment_requests (
    id UUID PRIMARY KEY,
    requester_username VARCHAR(120) NOT NULL,
    amount NUMERIC(15,2) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) NOT NULL,
    beneficiary_name VARCHAR(160) NOT NULL,
    beneficiary_reference VARCHAR(160) NOT NULL,
    purpose VARCHAR(2000) NOT NULL,
    compliance_information TEXT,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX ix_payment_requests_requester_created ON payment_requests(requester_username, created_at DESC);
CREATE INDEX ix_payment_requests_status_updated ON payment_requests(status, updated_at DESC);

CREATE TABLE agent_analyses (
    id UUID PRIMARY KEY,
    payment_id UUID NOT NULL REFERENCES payment_requests(id) ON DELETE RESTRICT,
    agent_name VARCHAR(80) NOT NULL,
    status VARCHAR(16) NOT NULL,
    result_json TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX ix_agent_analyses_payment_created ON agent_analyses(payment_id, created_at);

CREATE TABLE payment_risk_assessments (
    id UUID PRIMARY KEY,
    payment_id UUID NOT NULL REFERENCES payment_requests(id) ON DELETE RESTRICT,
    assessment_json TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX ix_payment_risks_payment_created ON payment_risk_assessments(payment_id, created_at DESC);

CREATE TABLE approval_requests (
    id UUID PRIMARY KEY,
    payment_id UUID NOT NULL REFERENCES payment_requests(id) ON DELETE RESTRICT,
    requested_by VARCHAR(120) NOT NULL,
    requested_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(24) NOT NULL,
    risk_assessment_json TEXT NOT NULL,
    approval_comments TEXT,
    approved_by VARCHAR(120),
    approved_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX ix_approval_status_requested ON approval_requests(status, requested_at);
CREATE INDEX ix_approval_payment_requested ON approval_requests(payment_id, requested_at DESC);

CREATE TABLE payment_executions (
    id UUID PRIMARY KEY,
    payment_id UUID NOT NULL UNIQUE REFERENCES payment_requests(id) ON DELETE RESTRICT,
    approval_id UUID NOT NULL UNIQUE REFERENCES approval_requests(id) ON DELETE RESTRICT,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    status VARCHAR(16) NOT NULL,
    execution_reference VARCHAR(80),
    failure_reason VARCHAR(300),
    created_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ
);

CREATE TABLE payment_workflow_states (
    id UUID PRIMARY KEY,
    payment_id UUID NOT NULL UNIQUE REFERENCES payment_requests(id) ON DELETE RESTRICT,
    state VARCHAR(32) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX ix_payment_workflow_state ON payment_workflow_states(state, updated_at);

CREATE TABLE payment_audit_log (
    id UUID PRIMARY KEY,
    payment_id UUID NOT NULL REFERENCES payment_requests(id) ON DELETE RESTRICT,
    actor VARCHAR(120) NOT NULL,
    event VARCHAR(80) NOT NULL,
    details_json TEXT NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX ix_payment_audit_payment_time ON payment_audit_log(payment_id, occurred_at);

CREATE FUNCTION reject_payment_audit_mutation() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'payment_audit_log is append-only';
END;
$$ LANGUAGE plpgsql;
CREATE TRIGGER payment_audit_no_update_or_delete
    BEFORE UPDATE OR DELETE ON payment_audit_log
    FOR EACH ROW EXECUTE FUNCTION reject_payment_audit_mutation();
