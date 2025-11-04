# ServiceNest - On-Demand Home Services Platform

A comprehensive RESTful API platform for on-demand home services built with Java 17 and Spring Boot 3.x.

## Features

### Milestone 1: Foundation & Authentication ✅
- **Project Setup**: Spring Boot 3.x with Java 17
- **User Management**: Customer, Service Provider, and Admin roles
- **Secure Authentication**: JWT-based authentication with BCrypt password encoding
- **API Documentation**: Interactive Swagger UI
- **Audit Trail**: Comprehensive logging of user actions

### Milestone 2: Service Catalog, Provider Management & Booking ✅
- **Service Catalog Management**: Admin can create/manage service categories and services
- **Service Provider Onboarding**: Providers can create profiles, list services with pricing
- **Service Discovery**: Customers can browse/search services and providers
- **Booking System**: Full CRUD booking management with status tracking
- **Provider Management**: Service provider profiles with skills, certifications, ratings

### Milestone 3: Payments, Reviews, and Notifications ✅
- **Payment Integration**: Simulated payment processing with multiple payment methods
- **Reviews & Ratings**: Comprehensive review system with detailed ratings
- **Notifications**: Email/SMS simulation for booking events and status updates
- **Payment Management**: Refund processing and earnings tracking
- **Provider Analytics**: Rating calculations and review statistics

### Milestone 4: Admin Controls, Auditing, and System Operations ✅
- **Admin Dashboard**: Comprehensive dashboard with real-time statistics
- **System Audit Trail**: Complete audit logging with advanced search and filtering
- **Pagination & Sorting**: Advanced pagination and sorting for all data views
- **Automated Data Maintenance**: Scheduled cleanup tasks and system health monitoring
- **User Management**: Block/unblock users, approve/reject providers
- **System Reports**: Detailed analytics and reporting capabilities

### Milestone 5: Advanced Features & Robustness ✅
- **Logging & Reporting**: Advanced structured logging and comprehensive reporting system
- **Data Masking**: Role-based data masking with PII protection
- **API Rate Limiting**: Request throttling with Bucket4j and abuse prevention
- **Batch Processing**: Spring Batch for monthly invoice generation and large-scale operations
- **Advanced Analytics**: Business intelligence and performance metrics
- **Export Capabilities**: JSON/CSV export for reports and data

## Tech Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** with JWT
- **Spring Data JPA** with Hibernate
- **PostgreSQL** (H2 for testing)
- **Swagger/OpenAPI 3** for API documentation
- **JaCoCo** for code coverage (>80% target)
- **Maven** for dependency management

## Getting Started

### Prerequisites
- Java 17 or higher
- PostgreSQL database
- Maven 3.6+

### Database Setup
1. Create a PostgreSQL database named `servicenest`
2. Create a user `servicenest_user` with password `servicenest_pass`
3. Grant all privileges on the database to the user

```sql
CREATE DATABASE servicenest;
CREATE USER servicenest_user WITH PASSWORD 'servicenest_pass';
GRANT ALL PRIVILEGES ON DATABASE servicenest TO servicenest_user;
```

### Running the Application

1. Clone the repository
2. Navigate to the project directory
3. Run the application:

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### API Documentation

Once the application is running, access the interactive API documentation at:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register a new user (Customer/Service Provider)
- `POST /api/auth/login` - User login
- `GET /api/auth/health` - Health check

### Service Catalog
- `POST /api/catalog/categories` - Create service category (Admin)
- `GET /api/catalog/categories` - Get all service categories
- `POST /api/catalog/services` - Create service (Admin)
- `GET /api/catalog/services` - Get all services
- `GET /api/catalog/services/search` - Search services by name

### Service Providers
- `POST /api/providers/profile` - Create provider profile
- `GET /api/providers/profile` - Get my provider profile
- `POST /api/providers/services` - Add service to provider
- `GET /api/providers/search` - Search providers
- `GET /api/providers/service/{serviceId}` - Get providers by service

### Bookings
- `POST /api/bookings` - Create booking (Customer)
- `GET /api/bookings/customer` - Get my bookings (Customer)
- `GET /api/bookings/provider` - Get provider bookings (Provider)
- `PUT /api/bookings/{id}/confirm` - Confirm booking (Provider)
- `PUT /api/bookings/{id}/complete` - Complete booking (Provider)
- `PUT /api/bookings/{id}/cancel` - Cancel booking

### Payments
- `POST /api/payments` - Process payment (Customer)
- `GET /api/payments/{id}` - Get payment details
- `GET /api/payments/customer` - Get customer payment history
- `GET /api/payments/provider` - Get provider payment history
- `POST /api/payments/{id}/refund` - Process refund (Admin)

### Reviews
- `POST /api/reviews` - Create review (Customer)
- `GET /api/reviews/provider/{id}` - Get provider reviews
- `GET /api/reviews/customer` - Get my reviews
- `POST /api/reviews/{id}/respond` - Respond to review (Provider)
- `GET /api/reviews/provider/{id}/stats` - Get provider review statistics

### Notifications
- `GET /api/notifications` - Get my notifications
- `GET /api/notifications/unread` - Get unread notifications
- `PUT /api/notifications/{id}/read` - Mark notification as read
- `PUT /api/notifications/read-all` - Mark all notifications as read

### Admin Dashboard
- `GET /api/admin/dashboard` - Get dashboard statistics
- `GET /api/admin/reports/system` - Generate system reports
- `GET /api/admin/users` - Get all users with pagination and sorting
- `PUT /api/admin/users/{id}/block` - Block user account
- `PUT /api/admin/providers/{id}/approve` - Approve service provider
- `GET /api/admin/maintenance/status` - Get system maintenance status

### Audit Trail
- `GET /api/audit` - Get audit logs with pagination and sorting
- `GET /api/audit/user/{id}` - Get audit logs for specific user
- `GET /api/audit/search` - Advanced audit log search
- `GET /api/audit/actions` - Get available audit action types
- `GET /api/audit/stats` - Get audit statistics

### Advanced Reporting
- `GET /api/reports/business` - Generate business performance report
- `GET /api/reports/financial` - Generate financial analysis report
- `GET /api/reports/user-activity` - Generate user activity report
- `GET /api/reports/provider-performance` - Generate provider performance report
- `GET /api/reports/business/export/json` - Export business report as JSON

### Rate Limiting
- `GET /api/rate-limit/status` - Get current rate limit status
- `POST /api/rate-limit/reset/{clientId}` - Reset rate limit for client (Admin)
- `POST /api/rate-limit/block/{clientId}` - Block client temporarily (Admin)
- `GET /api/rate-limit/violations` - Get rate limit violations (Admin)

### Batch Processing
- `POST /api/batch/jobs/monthly-invoice/run` - Run monthly invoice job (Admin)
- `GET /api/batch/jobs/monthly-invoice/history` - Get job execution history (Admin)
- `GET /api/batch/jobs/statistics` - Get batch job statistics (Admin)

### User Roles
- **CUSTOMER**: Can browse services, book appointments, make payments, leave reviews
- **SERVICE_PROVIDER**: Can manage profile, services, availability, and bookings
- **ADMIN**: Full system access including user management and system controls

## Testing

Run tests with:
```bash
mvn test
```

Generate code coverage report:
```bash
mvn jacoco:report
```

View coverage report at `target/site/jacoco/index.html`

## Security Features

- **Password Encryption**: BCrypt with salt
- **JWT Authentication**: Stateless authentication with role-based access
- **Data Masking**: Sensitive information (email, phone) masked in API responses
- **Audit Logging**: All major actions logged with user, timestamp, and details
- **Method-level Security**: Role-based access control on endpoints

## Project Structure

```
src/
├── main/
│   ├── java/com/servicenest/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── exception/      # Custom exceptions
│   │   ├── model/          # JPA entities
│   │   ├── repository/     # Data repositories
│   │   ├── security/       # Security components
│   │   ├── service/        # Business logic
│   │   └── util/           # Utility classes
│   └── resources/
│       └── application.yml # Application configuration
└── test/                   # Test classes
```

## Development Roadmap

## 🎉 Project Complete!
- Simulated payment processing
- Review and rating system
- Notification system

### Milestone 4: Admin Controls & Auditing
- Admin dashboard
- System audit trail
- Pagination and sorting
- Automated data maintenance

### Milestone 5: Advanced Features
- Logging and reporting
- API rate limiting
- Batch processing with Spring Batch

## Contributing

1. Follow Java coding standards
2. Write comprehensive tests (aim for >80% coverage)
3. Update documentation for new features
4. Use meaningful commit messages

## License

This project is licensed under the MIT License.