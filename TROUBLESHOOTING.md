# Troubleshooting Guide

## 403 Forbidden Error on Login

If you're getting a 403 error when trying to login, follow these steps:

### 1. Verify Backend is Running

Check if the Spring Boot backend is running on port 8080:
```bash
cd backend
mvn spring-boot:run
```

You should see:
```
Started HealthRecordApplication in X.XXX seconds
```

### 2. Check Database Connection

Make sure MySQL is running and the database exists:
```bash
mysql -u root -p
```

Then check:
```sql
SHOW DATABASES;
USE health_records_db;
SHOW TABLES;
```

### 3. Verify CORS Configuration

The backend should allow requests from `http://localhost:3000`. Check `application.yml`:
```yaml
cors:
  allowed-origins: http://localhost:3000
```

### 4. Check Browser Console

Open browser DevTools (F12) and check:
- **Network tab**: Look at the failed request
  - Check the Request URL
  - Check the Response status
  - Check if there's a CORS error message
- **Console tab**: Look for any error messages

### 5. Test Backend Directly

Test the login endpoint directly using curl or Postman:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@healthrecord.com","password":"admin123"}'
```

If this works, the issue is with CORS or frontend configuration.

### 6. Restart Both Servers

1. Stop the backend (Ctrl+C)
2. Stop the frontend (Ctrl+C)
3. Restart backend:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
4. Restart frontend (in a new terminal):
   ```bash
   cd frontend
   npm start
   ```

### 7. Clear Browser Cache

- Clear browser cache and cookies
- Try in an incognito/private window
- Try a different browser

### 8. Check Port Conflicts

Make sure ports are not in use:
- Backend: 8080
- Frontend: 3000

Windows:
```powershell
netstat -ano | findstr :8080
netstat -ano | findstr :3000
```

### 9. Verify Security Configuration

The security config should have:
- `/api/auth/**` endpoints set to `permitAll()`
- OPTIONS requests allowed
- CORS properly configured

### 10. Check Application Logs

Look at the backend console output for:
- Any error messages
- Security filter chain information
- CORS-related messages

## Common Issues

### Issue: "CORS policy: No 'Access-Control-Allow-Origin' header"
**Solution**: Make sure CORS is enabled in SecurityConfig and the origin matches exactly.

### Issue: "403 Forbidden" but backend is running
**Solution**: 
1. Restart the backend after configuration changes
2. Check that `/api/auth/**` is in `permitAll()`
3. Verify JWT filter is skipping auth endpoints

### Issue: "Network Error" or "Connection Refused"
**Solution**: 
1. Backend is not running - start it
2. Wrong port - check if backend is on 8080
3. Firewall blocking - check firewall settings

## Still Having Issues?

1. Check the backend logs for detailed error messages
2. Verify all dependencies are installed:
   ```bash
   cd backend
   mvn clean install
   ```
3. Check frontend dependencies:
   ```bash
   cd frontend
   npm install
   ```
4. Verify Java version (should be 17+):
   ```bash
   java -version
   ```
5. Verify Node version (should be 18+):
   ```bash
   node -version
   ```

