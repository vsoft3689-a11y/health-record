# Quick Fix for 403 Error

## Immediate Steps

### 1. **Restart the Backend Server** (CRITICAL)
The security configuration changes require a server restart:

```bash
# Stop the backend (Ctrl+C if running)
# Then restart:
cd backend
mvn spring-boot:run
```

Wait until you see: `Started HealthRecordApplication`

### 2. **Test Backend Connection**
Open your browser and go to:
```
http://localhost:8080/api/test/ping
```

You should see: `"Backend is running!"`

If this doesn't work, the backend is not running or not accessible.

### 3. **Check Backend Logs**
Look at the console where the backend is running. You should see:
- No errors about security configuration
- Server started successfully
- Database connection successful

### 4. **Verify Database**
Make sure MySQL is running and the database exists:
```sql
mysql -u root -p
USE health_records_db;
SELECT * FROM users LIMIT 1;
```

### 5. **Test Login Endpoint Directly**
Use curl or Postman to test:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -H "Origin: http://localhost:3000" \
  -d "{\"email\":\"admin@healthrecord.com\",\"password\":\"admin123\"}"
```

If this works but the frontend doesn't, it's a CORS issue.

### 6. **Clear Browser Cache**
- Press `Ctrl+Shift+Delete`
- Clear cached images and files
- Or use Incognito/Private mode

### 7. **Check Browser Console**
Open DevTools (F12) → Network tab:
- Look at the failed request
- Check the Request Headers
- Check the Response Headers
- Look for CORS-related errors

## Common Causes

1. **Backend not restarted** - Most common cause
2. **Backend not running** - Check if port 8080 is in use
3. **Database connection failed** - Check MySQL is running
4. **CORS mismatch** - Origin must match exactly `http://localhost:3000`
5. **Browser cache** - Old cached responses

## Still Not Working?

1. Check if backend is actually running:
   ```powershell
   netstat -ano | findstr :8080
   ```

2. Check backend logs for errors

3. Try accessing: `http://localhost:8080/api/test/ping`

4. Verify the frontend is making requests to the correct URL

