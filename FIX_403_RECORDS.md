# Fix for 403 Error on /api/records

## Problem
Getting 403 Forbidden errors when trying to access `/api/records` endpoint.

## Root Causes
1. **Backend not restarted** - Security configuration changes require restart
2. **JWT token not being sent** - Token might not be in localStorage or not being added to request
3. **Token expired or invalid** - Token might have expired or be corrupted
4. **JWT validation failing** - Token signature might not match

## Solutions Applied

### 1. Enhanced JWT Filter Logging
- Added debug logging to see if token is being received
- Added warnings for invalid tokens
- Clear security context on errors

### 2. Enhanced Frontend Error Handling
- Added console logging to track token usage
- Better error messages for 403 errors
- Automatic redirect to login if token is missing

### 3. Token Verification
The API interceptor now:
- Checks for token before each request
- Logs token presence/absence
- Handles 403 errors gracefully

## Steps to Fix

### Step 1: Restart Backend (CRITICAL)
```bash
cd backend
# Stop if running (Ctrl+C)
mvn spring-boot:run
```

Wait for: `Started HealthRecordApplication`

### Step 2: Clear Browser Storage
1. Open browser DevTools (F12)
2. Go to Application tab → Local Storage
3. Clear all items for `http://localhost:3000`
4. Or use: `localStorage.clear()` in console

### Step 3: Login Again
1. Go to login page
2. Login with credentials
3. Check browser console for: "Adding token to request: /records"
4. Check Network tab → Headers → Authorization header should be present

### Step 4: Verify Token
Open browser console and run:
```javascript
console.log('Token:', localStorage.getItem('token'));
```

If token is null, login again.

### Step 5: Check Backend Logs
Look for these messages in backend console:
- "Successfully authenticated user: [email]"
- "No JWT token found in request: /api/records"
- "Invalid JWT token for request: /api/records"

## Debugging

### Check if Token is Being Sent
1. Open DevTools → Network tab
2. Click on the failed `/api/records` request
3. Check Request Headers
4. Look for: `Authorization: Bearer [token]`

If missing:
- Token not in localStorage
- API interceptor not working
- Check browser console for errors

### Check Backend Logs
Backend should show:
```
Successfully authenticated user: user@example.com
```

If you see:
```
No JWT token found in request: /api/records
```
→ Token is not being sent from frontend

If you see:
```
Invalid JWT token for request: /api/records
```
→ Token is expired or invalid

### Test Token Manually
```bash
# Get token from localStorage in browser console
# Then test:
curl -X GET http://localhost:8080/api/records \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Origin: http://localhost:3000"
```

## Common Issues

### Issue: Token exists but still 403
**Solution**: 
1. Token might be expired (default: 24 hours)
2. JWT secret might have changed
3. Backend needs restart

### Issue: No token in localStorage
**Solution**:
1. Login again
2. Check if login is successful
3. Check browser console for errors

### Issue: Token in localStorage but not in request
**Solution**:
1. Check API interceptor is working
2. Check browser console for "Adding token to request"
3. Clear cache and reload

## Verification

After fixing, you should see:
1. ✅ Backend logs: "Successfully authenticated user: [email]"
2. ✅ Browser console: "Adding token to request: /records"
3. ✅ Network tab: Authorization header present
4. ✅ Records page loads successfully

