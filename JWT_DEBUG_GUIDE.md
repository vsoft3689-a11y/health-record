# JWT Token Debugging Guide

## Problem
Getting 403 Forbidden errors even though token is being sent. Token appears to be: `eyJhbGciOiJIUzM4NCJ9...`

## Enhanced Logging Added

### Backend Logging
The JWT filter now logs:
- When a token is found
- When token validation succeeds/fails
- Specific error types (expired, malformed, etc.)
- Username extraction
- Authentication success

### Frontend Logging
The API interceptor logs:
- When token is added to requests
- When token is missing
- 403 error details

## Steps to Debug

### 1. Check Backend Logs
After making a request, check the backend console for:

**Success case:**
```
JWT token found for request: /api/records/1
Extracted username from token: user@example.com
Successfully authenticated user: user@example.com for request: /api/records/1
```

**Failure cases:**
```
Invalid or expired JWT token for request: /api/records/1
JWT Token is expired: ...
```
or
```
JWT Token is unsupported: ...
```
or
```
Invalid JWT Token: ...
```

### 2. Check Token Validity
The token might be:
- **Expired**: Tokens expire after 24 hours (86400000 ms)
- **Invalid signature**: Secret key might have changed
- **Malformed**: Token might be corrupted

### 3. Common Issues

#### Issue: Token Expired
**Symptoms:**
- Backend log: "JWT Token is expired"
- Frontend: 403 error

**Solution:**
1. Login again to get a new token
2. Or increase expiration time in `application.yml`

#### Issue: Invalid Secret Key
**Symptoms:**
- Backend log: "Invalid JWT Token" or "JWT validation failed"
- Token was generated with different secret

**Solution:**
1. Clear browser localStorage
2. Login again
3. Make sure `jwt.secret` in `application.yml` hasn't changed

#### Issue: Token Not Being Validated
**Symptoms:**
- Backend log: "No JWT token found"
- Frontend: Token exists in localStorage

**Solution:**
1. Check if Authorization header is being sent
2. Check browser Network tab → Headers
3. Verify API interceptor is working

### 4. Test Token Manually

Decode the token to see its contents:
1. Go to https://jwt.io
2. Paste your token
3. Check:
   - Expiration time (exp)
   - Issued at (iat)
   - Subject (sub) - should be your email

### 5. Verify Secret Key Length

The JWT secret should be at least 256 bits (32 characters) for HS256/HS384.

Current secret: `your-secret-key-change-this-in-production-minimum-256-bits`
Length: 64 characters ✓ (sufficient)

### 6. Check Token Algorithm

The token header shows: `{"alg":"HS384"}`

Make sure the backend is using the same algorithm. The `Keys.hmacShaKeyFor()` method automatically detects the key size and uses the appropriate algorithm.

## Quick Fix

If token is expired or invalid:

1. **Clear browser storage:**
   ```javascript
   localStorage.clear()
   ```

2. **Restart backend** (if secret changed):
   ```bash
   cd backend
   mvn spring-boot:run
   ```

3. **Login again** to get a fresh token

4. **Check backend logs** for authentication success

## Expected Behavior

After successful authentication, you should see in backend logs:
```
JWT token found for request: /api/records/1
Extracted username from token: user@example.com
Successfully authenticated user: user@example.com for request: /api/records/1
```

And the request should succeed with 200 OK.

