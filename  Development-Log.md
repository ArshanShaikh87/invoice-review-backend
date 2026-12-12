# Development Log – Invoice Review System

## 11 December 2026 – Project Setup & Initial Build Verification

**Work Completed:**
- Created two separate projects: `invoice-review-frontend` (React + Vite) and `invoice-review-backend` (Java 21 + Spring Boot + Maven).
- Confirmed the technology stack: React, Java 21, Spring Boot, Supabase PostgreSQL and Gemini API.
- Successfully installed frontend dependencies and verified the production build using `npm run build`.
- Configured the backend to use Java 21 for the current PowerShell session.
- Added H2 as a test-scope dependency and configured a separate test profile using `application-test.properties`.
- Successfully executed `mvnw clean test`.

**Challenges & Solutions:**
1. **Java Version Mismatch:** Maven was initially using Java 23 instead of the required Java 21. Set `JAVA_HOME` and updated the current PowerShell session's PATH to use Java 21.
2. **Spring Boot Application Context Failure:** The default test failed because no database connection configuration was available. Added H2 for automated tests and configured a separate test profile. The backend tests then passed.

**Current Status:**
- Frontend production build: Successful.
- Backend test build: Successful.
- Initial backend package structure reviewed.
- Next: Finalize backend project structure and verify dependencies before starting implementation.

**Important Note:** H2 is intended only for testing. Supabase PostgreSQL remains the planned production database.

### 11 December 2026 – Requirements Clarification & Assumption-Based Decisions

**Work Completed:**
- Sent 12 clarification questions to the company regarding invoice formats, validation rules, duplicate detection, AI processing, human review, authentication, storage and sample invoices.
- No response received yet.
- Decided not to block development while waiting for clarification.

**Decision & Approach:**
- Continue implementation using reasonable assumptions based on the challenge brief.
- Document all assumptions in the README and Questions & Assumptions note.
- Keep the architecture flexible so confirmed company requirements can be incorporated later.
- Avoid adding features that are not necessary for the MVP.

**Current Status:** Proceeding with the proposed four-table database design: invoices, invoice_line_items, invoice_reviews and invoice_field_corrections.

### 11 December 2026 – Supabase Database Schema Implementation

**Work Completed:**
- Finalized the initial PostgreSQL database schema based on the challenge requirements and documented assumptions.
- Created four tables in Supabase: `invoices`, `invoice_line_items`, `invoice_reviews` and `invoice_field_corrections`.
- Added primary keys, foreign keys, status constraints, timestamps and indexes.
- Verified successful creation of all four tables through the PostgreSQL information schema.

**Challenges:** No database schema execution errors encountered.

**Current Status:** Initial Supabase database schema successfully created. Next: Implement matching Java JPA entities and enum classes.

### 12 December 2026 – Backend Service Layer Progress

**Completed:**
- Created all four JPA entities and corresponding repositories.
- Implemented invoice retrieval, line-item retrieval, invoice validation and duplicate detection services.
- Implemented invoice review service.
- Implemented basic invoice correction history recording.
- Created unit tests for validation, duplicate detection, review and correction recording.
- Successfully executed 22 automated tests.

**Test Result:**
- Total tests: 22
- Passed: 22
- Failed: 0
- Errors: 0

**Pending:**
- Complete actual invoice and line-item field correction.
- Preserve original values in correction history.
- Implement DTOs and REST controllers.
- Implement invoice upload and private file storage.
- Integrate Gemini API after authorization.
- Complete invoice processing workflow.
- Integrate and verify Supabase PostgreSQL.
- Perform API/integration testing.
- Deploy backend on Render.

**Current Development Stage:** Core service layer implementation and unit testing.