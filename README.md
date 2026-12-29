# Spring AI Human in the Loop Payment Approval

This Java 21 / Spring Boot 3.5 / Spring AI 1.1 learning application demonstrates AI-assisted payment review with a persistent human approval gate. It uses PostgreSQL, Spring Data JPA, Flyway and a simulated payment gateway. It never connects to a bank or transfers real money.

## Workflow and safety boundary

```mermaid
flowchart TD
  A[Authenticated employee submits payment] --> B[Persist payment and audit event]
  B --> C[Payment analysis agent]
  B --> D[Fraud detection agent with stored history]
  B --> E[Compliance agent with configurable internal policy]
  C --> F[Risk assessment agent]
  D --> F
  E --> F
  F --> G[Persist findings and approval request]
  G --> H[Workflow pauses at PENDING_APPROVAL]
  H --> I{Authenticated manager decision}
  I -->|Approve with comments| J[Deterministic approval guard]
  I -->|Reject| K[Persist rejection]
  I -->|Request information| L[Wait for requester resume]
  J --> M[Idempotent simulated payment gateway]
```

Payment, fraud and compliance analysis run concurrently using `CompletableFuture` on a bounded executor with per-agent timeouts. Risk assessment follows those results. AI output is advisory: deterministic backend state checks require an authenticated manager, a pending approval, and an approver different from the requester before execution can start. All payments require explicit manager approval regardless of the model risk score. The gateway checks the persisted approval again and uses unique payment and idempotency constraints to prevent duplicate execution.

The employee cannot call approval endpoints. Managers use HTTP Basic authentication and must add comments to approve/reject/request information. Audit records are append-only in application code and protected by a PostgreSQL trigger against update/delete. Workflow status is stored in PostgreSQL, so pending approvals remain available after an application restart. No in-memory future waits for a human.

## AI and payment guardrails

- Employee input has required fields, maximum lengths, amount bounds, currency format checks, and a unique idempotency key.
- Beneficiary references are masked before being sent to an LLM. Agent evidence is JSON-serialized and clearly delimited as untrusted data. Agents have no tool callbacks and cannot call approval or gateway code.
- Structured model results are checked for status, identity, confidence/risk bounds, item counts, and text lengths. Malformed output becomes a failed agent result; agent failure applies a deterministic high-risk floor. Risk output remains advisory.
- A configured high-value threshold applies an additional deterministic risk floor. Regardless of score or model recommendation, only a distinct authenticated manager can approve a still-pending request.
- `PaymentExecutionService` reloads and locks payment and approval rows, then checks matching IDs, `APPROVED` states, approval timestamp, and manager identity different from requester before calling the simulated gateway.
- The gateway has no network client. Database uniqueness and transaction locks protect the idempotency path. No model output is executed as a command, SQL statement, or payment action.

Prompt content is untrusted data. Agents are not given tools or approval authority, and the system never executes model recommendations. Compliance is an internal demo policy check only: there is no legal, sanctions, or regulatory verification. Fraud history is limited to earlier payment requests stored by this sample app.

## Start

1. Start the local PostgreSQL database:

   ```powershell
   cd C:\Users\PC\Documents\Codex\2026-12-13\c\outputs\spring-ai-hitl-payment-approval
   docker compose up -d postgres
   docker compose ps
   ```

   Defaults: DB `payment_approval`, username `payment_app`, password `payment_local_password`, host port `5436`.

2. Set environment variables in PowerShell or the IntelliJ Run Configuration. The app deliberately fails startup if employee or manager credentials are missing.

   ```powershell
   $env:OPENAI_API_KEY = "your-api-key"
   $env:APP_EMPLOYEE_USERNAME = "employee"
   $env:APP_EMPLOYEE_PASSWORD = "use-a-local-employee-password"
   $env:APP_MANAGER_USERNAME = "manager"
   $env:APP_MANAGER_PASSWORD = "use-a-different-manager-password"
   mvn spring-boot:run
   ```

   Provider configuration: `OPENAI_BASE_URL` defaults to `https://api.openai.com`; `OPENAI_CHAT_MODEL` defaults to `gpt-4.1-mini`. Store actual keys/passwords in environment variables only. Optional `COMPANY_PAYMENT_POLICY` changes the internal demo policy. `PAYMENT_AGENT_TIMEOUT_SECONDS` defaults to 45; `PAYMENT_AGENT_POOL_SIZE` defaults to 6; `PAYMENT_HIGH_VALUE_THRESHOLD` defaults to `100000` in the payment currency.

3. Health check: `GET http://localhost:8093/api/health` (public). All payment and approval endpoints require HTTP Basic authentication.

## Test with Postman

Create two Postman environments or use the Authorization tab → **Basic Auth**:

- Employee: the `APP_EMPLOYEE_USERNAME` and `APP_EMPLOYEE_PASSWORD` values.
- Manager: the distinct `APP_MANAGER_USERNAME` and `APP_MANAGER_PASSWORD` values.

### 1. Submit as employee

`POST http://localhost:8093/api/payments` with `Content-Type: application/json` and Basic Auth as the employee:

```json
{
  "amount": 1250.00,
  "currency": "USD",
  "beneficiaryName": "Northwind Office Supplies",
  "beneficiaryReference": "VENDOR-0042",
  "purpose": "Quarterly office supply invoice INV-2026-104",
  "complianceInformation": "Invoice reference INV-2026-104",
  "idempotencyKey": "payment-demo-2026-104"
}
```

The response is `202 Accepted` with `paymentId` and status `SUBMITTED`. Analysis then runs. Poll `GET /api/payments/{paymentId}` as employee or manager until it reaches `PENDING_APPROVAL` or `FAILED`.

### 2. Inspect the AI review

As the requester or a manager, call `GET /api/payments/{paymentId}/analysis`. It returns the three specialist results and the risk assessment. `GET /api/payments/{paymentId}/audit` returns the audit timeline.

### 3. Review and approve as a different manager

As manager, call `GET http://localhost:8093/api/approvals/pending`. Use the returned `approvalId`, then send:

`POST http://localhost:8093/api/approvals/{approvalId}/approve`

```json
{"comments":"Reviewed invoice and beneficiary details; approved for simulated execution."}
```

The manager must not be the requester. A successful decision moves through `APPROVED` to `EXECUTED` and returns a fake `SIM-...` reference in the audit history. No actual money is moved.

### Reject or request information

- `POST /api/approvals/{approvalId}/reject` with `{"comments":"Reason for rejection"}` sets `REJECTED`; that approval cannot later be approved.
- `POST /api/approvals/{approvalId}/request-information` with `{"comments":"Please attach the invoice number and explain the beneficiary change."}` sets `NEEDS_MORE_INFORMATION`.
- The original employee resumes with `POST /api/payments/{paymentId}/resume` and `{"information":"Invoice INV-2026-104 is attached; beneficiary change approved by procurement."}`. The old approval is superseded and the AI review runs again, creating a fresh approval request.

To demonstrate a simulated gateway failure, submit a fake `beneficiaryReference` beginning with `SIMULATE-FAIL`. After manager approval, execution records `FAILED`; this never calls an external service.

## Status transitions

`SUBMITTED → ANALYSING → PENDING_APPROVAL → APPROVED → EXECUTED` (or `FAILED` if the fake gateway reports failure). A manager can instead send the payment to `REJECTED` or `NEEDS_MORE_INFORMATION`; the requester can provide information and resume analysis. AI risk levels and confidence values do not themselves approve or execute payments.

## Persistence

Flyway creates tables for payment requests, agent analyses, risk assessments, approval requests, payment executions, workflow states and immutable audit entries. `@Version`, locked approval reads, unique idempotency constraints and database foreign keys protect state updates. A pending request is loaded from PostgreSQL by the pending approvals endpoint after restart; no waiting thread is needed.

## Tests

Includes JUnit/Mockito unit tests for execution gating and prevention of self-approval, plus a Testcontainers PostgreSQL migration/persistence test. Run where Docker and Maven are available:

```powershell
mvn test
```
