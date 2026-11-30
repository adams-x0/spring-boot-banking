# Project Progress

Updated: November 30, 2026

This document tracks implementation, verification, remaining work, and
shared changes for the banking API.

Completed work may still be on a feature branch. Check the associated
pull request before assuming it is available on main.

## Team Responsibilities

| Contributor | Primary responsibilities |
| --- | --- |
| Adam | Registration, authentication, individual and joint account applications, customer and admin money operations |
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
- Shared API error responses and exception handling.
- Responses exclude passwords and password hashes.

### Manual API Verification

The Postman collection contains saved examples for:

| Scenario | Observed status |
| --- | --- |
| Successful registration | 201 Created |
| Duplicate username | 409 Conflict |
| Invalid email | 400 Bad Request |
| Invalid password | 400 Bad Request |
| Malformed JSON | 400 Bad Request |

Validation examples use the VALIDATION_FAILED error code.

### Remaining Verification

- Verify the password-check service outage response through the API.
- Verify database constraints and concurrent duplicate registrations
  with integration checks.
- Verify database side effects separately from HTTP responses.

## Authentication and Sessions

Implementation branch: `feature/adams-user-management`

### Implemented

- BankUserDetailsService loads users from the database.
- BankUserPrincipal carries the user ID and role authorities.
- AuthenticationManager uses DaoAuthenticationProvider and the existing
  PBKDF2 password encoder.
- JSON login through POST /api/auth/login.
- Successful authentication is saved in the HTTP session.
- Session ID rotation after login.
- GET /api/auth/me returns the authenticated user's ID, username,
  and role.
- GET /api/auth/csrf provides a CSRF token.
- Login and logout require a valid CSRF token.
- POST /api/auth/logout invalidates the session and clears authentication.
- Incorrect credentials return 401 with INVALID_CREDENTIALS.
- Authentication infrastructure failures have a generic 503 handler.
- Authentication responses exclude passwords and password hashes.

The AuthenticationException import in GlobalExceptionHandler was
corrected to use Spring Security's exception type. The negative-login
response now includes the expected JSON error body.

### Manual API Verification

The Postman collection contains saved examples for:

| Scenario | Observed status |
| --- | --- |
| Access current-user endpoint before login | 401 Unauthorized |
| Retrieve CSRF token | 200 OK |
| Login with valid credentials | 200 OK |
| Access current-user endpoint after login | 200 OK |
| Retrieve a fresh CSRF token after login | 200 OK |
| Logout | 204 No Content |
| Access current-user endpoint after logout | 401 Unauthorized |
| Login with an incorrect password | 401 with INVALID_CREDENTIALS |
| Login without a CSRF token | 403 Forbidden |

These examples document manual results. They are not automated
Postman assertions.

### Remaining Verification

- Confirm the combined service test run after the login changes.
- Manually verify unknown-user login and invalid login request bodies.
- Verify the authentication infrastructure failure response.
- Employee/admin endpoint authorization will be verified when those
  endpoints are implemented.

## Automated Test Status

Previously confirmed passing runs:

- 78 tests covering registration service behavior, request DTO validation,
  and password-checker behavior with simulated HTTP responses.
- 18 tests covering RegistrationServiceTest and BankUserDetailsServiceTest.

These runs overlap and must not be added together as a unique test total.

LoginServiceTest was supplied with six cases covering:

- Successful CUSTOMER, EMPLOYEE, and ADMIN authentication.
- Incorrect password.
- Unknown username.
- Database failure.

The successful-login cases also check credential erasure and confirm
that login does not write user records.

Run the combined service checkpoint:

```powershell
.\mvnw.cmd "-Dtest=RegistrationServiceTest,BankUserDetailsServiceTest,LoginServiceTest" test