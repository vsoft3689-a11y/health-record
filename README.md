# Health Record Deduplication System

A secure, streamlined health record management system with automatic deduplication, encryption, and role-based access control.

## Features

- **Secure File Upload**: Upload health records (PDF, JPG, PNG, DOC) with automatic encryption
- **Deduplication**: SHA-256 based duplicate detection to reduce storage
- **Encryption**: AES-256 encryption for all stored files
- **Role-Based Access**: Support for Patients, Doctors, and Admin roles
- **Audit Logging**: Complete audit trail for all actions
- **Admin Dashboard**: Monitor system statistics and audit logs

## Technology Stack

### Backend
- Java 17
- Spring Boot 3.2.0
- Spring Security with JWT
- MySQL Database
- Maven

### Frontend
- React 18
- React Router
- Axios
- Material-UI (optional styling)
- React Toastify

## Prerequisites

- Java 17 or higher
- Node.js 18+ and npm
- MySQL 8.0+
- Maven 3.6+

## Setup Instructions

### 1. Database Setup

```sql
-- Run the schema.sql file in your MySQL database
mysql -u root -p < database/schema.sql
```

Or manually execute the SQL commands from `database/schema.sql`.

### 2. Backend Setup

1. Navigate to the backend directory:
```bash
cd backend
```

2. Update database credentials in `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/health_records_db
    username: your_username
    password: your_password
```

3. Build and run the Spring Boot application:
```bash
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 3. Frontend Setup

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm start
```

The frontend will start on `http://localhost:3000`

## Default Credentials

- **Admin**: 
  - Email: `admin@healthrecord.com`
  - Password: `admin123`

## API Endpoints

### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login

### Health Records
- `POST /api/records/upload` - Upload health record
- `GET /api/records` - Get all user records
- `GET /api/records/{id}` - Get record by ID
- `GET /api/records/{id}/download` - Download record
- `DELETE /api/records/{id}` - Delete record

### Admin
- `GET /api/admin/stats` - Get system statistics
- `GET /api/admin/users` - Get all users
- `GET /api/admin/logs` - Get audit logs

## Project Structure

```
project/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/healthrecord/
│   │   │   │   ├── controller/
│   │   │   │   ├── service/
│   │   │   │   ├── repository/
│   │   │   │   ├── model/
│   │   │   │   ├── security/
│   │   │   │   └── dto/
│   │   │   └── resources/
│   │   │       └── application.yml
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── context/
│   │   ├── services/
│   │   └── App.js
│   └── package.json
└── database/
    └── schema.sql
```

## Security Features

- JWT-based authentication
- AES-256 encryption for stored files
- SHA-256 hashing for deduplication
- Role-based access control
- HTTPS ready (configure in production)
- Audit logging for all actions

## File Upload Limits

- Maximum file size: 20MB
- Supported formats: PDF, JPG, PNG, DOC, DOCX

## Deduplication Process

1. File is uploaded
2. SHA-256 hash is calculated
3. System checks for existing hash in database
4. If duplicate exists:
   - Only metadata is stored
   - Reference count is incremented
5. If new file:
   - File is encrypted with AES-256
   - Encrypted file is stored
   - Hash index is created

## Future Enhancements

- Blockchain-based verification
- Machine learning for record classification
- Distributed deduplication engine
- Cloud storage integration (AWS S3, Firebase)
- Real-time notifications

## License

This project is for academic/educational purposes.

## Support

For issues or questions, please refer to the SRS document or contact the development team.

