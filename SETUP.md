# Setup Guide

## Quick Start

### Step 1: Database Setup

1. Make sure MySQL is running on your system
2. Open MySQL command line or MySQL Workbench
3. Execute the SQL script:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
   Or copy and paste the contents of `database/schema.sql` into your MySQL client

4. Verify the database was created:
   ```sql
   SHOW DATABASES;
   USE health_records_db;
   SHOW TABLES;
   ```

### Step 2: Configure Backend

1. Open `backend/src/main/resources/application.yml`
2. Update database credentials:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/health_records_db
       username: your_mysql_username
       password: your_mysql_password
   ```

3. Update JWT secret (use a strong secret in production):
   ```yaml
   jwt:
     secret: your-secret-key-change-this-in-production-minimum-256-bits
   ```

### Step 3: Start Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend will start on `http://localhost:8080`

### Step 4: Start Frontend

Open a new terminal:

```bash
cd frontend
npm install
npm start
```

Frontend will start on `http://localhost:3000`

## Default Login Credentials

- **Admin Account:**
  - Email: `admin@healthrecord.com`
  - Password: `admin123`

## Testing the System

1. **Register a new user:**
   - Go to `http://localhost:3000/register`
   - Fill in the registration form
   - Login with your new credentials

2. **Upload a health record:**
   - Login and navigate to "Upload"
   - Select a file (PDF, JPG, PNG, DOC)
   - Add optional description
   - Click "Upload File"

3. **View records:**
   - Navigate to "My Records"
   - View all uploaded records
   - Download or delete records

4. **Admin Dashboard:**
   - Login as admin
   - Navigate to "Admin" section
   - View system statistics and audit logs

## Troubleshooting

### Backend won't start
- Check if MySQL is running
- Verify database credentials in `application.yml`
- Check if port 8080 is available
- Review logs in console for errors

### Frontend won't start
- Make sure Node.js 18+ is installed
- Run `npm install` again
- Check if port 3000 is available
- Clear npm cache: `npm cache clean --force`

### Database connection errors
- Verify MySQL service is running
- Check username/password
- Ensure database `health_records_db` exists
- Check MySQL port (default: 3306)

### CORS errors
- Ensure backend is running on port 8080
- Check `cors.allowed-origins` in `application.yml`
- Verify frontend is on port 3000

## Production Deployment Notes

⚠️ **Important Security Considerations:**

1. **JWT Secret:** Use a strong, randomly generated secret (minimum 256 bits)
2. **Database Password:** Use strong passwords
3. **Encryption Keys:** Implement a proper key management system (AWS KMS, HashiCorp Vault, etc.)
4. **HTTPS:** Always use HTTPS in production
5. **File Storage:** Consider using cloud storage (AWS S3, Azure Blob, etc.)
6. **Environment Variables:** Move sensitive config to environment variables
7. **Database Backups:** Implement regular backup strategy

## File Storage Location

By default, uploaded files are stored in:
- `backend/uploads/` (relative to backend directory)

Make sure this directory has write permissions.

## API Testing

You can test the API using Postman or curl:

```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@healthrecord.com","password":"admin123"}'

# Get records (replace TOKEN with JWT from login)
curl -X GET http://localhost:8080/api/records \
  -H "Authorization: Bearer TOKEN"
```

## Next Steps

- Review the README.md for detailed documentation
- Check the SRS document for requirements
- Customize the system as needed
- Implement additional features from the "Future Enhancements" section

