# Project Progress

This document tracks implementation progress, verification, and shared
changes for the banking API. Update it when completing a checkpoint or
handing work to another contributor.

Completed work may still be on a feature branch. Check the associated
pull request before assuming it is available on main.

## Team Responsibilities

| Contributor | Primary responsibilities |
| --- | --- |
| Adam | Registration, authentication, individual and joint applications, customer money operations, admin money operations |
| Juan | Employee customer/account viewing, approval and denial, admin account viewing/editing and cancellation |

Each contributor owns the service tests and manual API verification
for their features.

## Registration

Implementation branch: `feature/adams-user-management`

### Implemented

- BankUserEntity mapped to bank_users.
- Username lookup and existence checking.
- Registration request and response DTOs.
- Customer registration with PBKDF2 password hashing.
- Automatic CUSTOMER role assignment.
- Required-field, length, email, and password-policy validation.
- Exposed-password checking using the Have I Been Pwned range API.
- Registration stops when password checking is unavailable.
- Duplicate-username handling before insertion and after a database
  uniqueness conflict.
- Public POST /api/auth/register endpoint.
- Shared API error response structure and exception handling.
- Security configuration protecting other endpoints.

### Manual registration API checks

Saved collection: postman/Banking API.postman_collection.json

Observed responses:
- Successful registration: 201 Created.
- Duplicate username: 409 Conflict.
- Invalid email: 400 Bad Request.
- Invalid password: 400 Bad Request.
- Malformed JSON: 400 Bad Request.

The collection contains saved response examples.
These are manual checks, not automated Postman assertions.
Password-check unavailability and database side effects still
require separate verification.

### Verification

- 78 automated tests passed across:
  - Registration service behavior.
  - Request DTO validation.
  - Password-checker behavior with simulated HTTP responses.
- Manual Postman registration returned 201 Created.
- The response included a generated user ID and CUSTOMER role.
- The response excluded the password and password hash.

Compilation and mocked tests do not establish database concurrency
behavior. The successful Postman request verifies the registration
success path, not every API error response.

### Remaining

- Manually verify duplicate username and invalid-input API responses.
- Verify password-check failure responses.
- Verify database constraint behavior with integration checks.
- Review and merge the feature branch.
- Implement database-backed login.

## Shared Coordination

Coordinate changes to these files and areas before editing:

- database/schema.sql
- Entity mappings and shared repositories
- SecurityConfig
- GlobalExceptionHandler and ApiErrorDTO
- pom.xml and application configuration

Registration is public. Other endpoints currently require authentication,
but database-backed login and employee/admin authorization are not
complete.

Review schema and account-related changes in the pull request before
integrating them into another feature branch.

## Development Conventions

- Use Java 17 and the Maven wrapper.
- Keep credentials outside the repository.
- Use DB_URL, DB_USERNAME, and DB_PASSWORD environment variables.
- Return DTOs from controllers rather than JPA entities.
- Never return or log passwords or password hashes.
- Use feature branches and pull requests to integrate into main.
- Record the checks actually performed and any remaining limitations.
- Current testing focus is service-layer tests and manual Postman checks.
  Existing DTO and password-checker tests are retained.

## Next Checkpoints

1. Complete manual registration error-response verification.
2. Implement database-backed login and authenticated user identity.
3. Agree on shared account and ownership mappings.
4. Implement individual and joint account applications.
5. Develop employee review and money operations in parallel.

## Checkpoint Update Template

### Feature name

- Owner:
- Branch or pull request:
- Implemented:
- Verification performed:
- Shared files changed:
- Remaining work: