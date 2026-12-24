# Security and bug fixes

## Security
- Refreshing a token gave any customer the **admin** role. The role is now stored with each refresh token.
- `@PreAuthorize` had no effect (method security was off), so any logged-in user could use admin endpoints.
- A stored password hash was accepted as the admin password.
- Secrets were committed to the repository. They now come from a local file or environment variables.
- The default admin password was hardcoded.
- Creating an address with an `id` could overwrite another customer's address.
- Image upload accepted any extension and any role. It is now seller-only, images only.
- OTPs can be tried 5 times. Forgot-password only mails existing accounts.
- 500 responses no longer return internal error messages.

## Bugs
- The frontend calls `/api/...`, but access rules covered only `/api/v1/...`, which blocked public pages and login-related calls.
- Sellers received 403 on their own order list.
- Two checkouts at once could sell the same stock (rows are now locked).
- `limit=0` caused a divide-by-zero.
- Missing resources returned 500 instead of 404; a missing or expired token returned 403 instead of 401.
- Logout and password reset now revoke refresh tokens.

## After upgrading
- Everyone has to log in again: older refresh tokens have no role.
- Refresh tokens now last 7 days (they expired before the access token did).

## Not fixed yet
- **Old secrets are still in git history. Change the database password, mail app password, SMS key and JWT secret.**
- The frontend calls `/api/otp/seller/*` and `/api/otp/user/*`, which have no controller.
- A seller can delete another seller's uploaded image if they know its URL.
- Changing the mobile number does not require verifying it again.
- Sending OTPs is not rate limited.
