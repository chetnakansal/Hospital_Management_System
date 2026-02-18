# 🏥 Hospital Management System

[![Java](https://img.shields.io/badge/Java-11+-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.2.4-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.0-green.svg)](https://www.thymeleaf.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A comprehensive **Hospital Management System** built with Spring Boot, featuring appointment scheduling, patient management, prescription handling, and an interactive calendar system.

## ✨ Features

### 🔐 **Authentication & Security**
- **Multi-role User Management**: Admin, Doctor, Receptionist, Patient
- **Spring Security Integration**: Secure login/logout with role-based access control
- **Session Management**: Configurable session timeout and JDBC session storage

### 📅 **Appointment Management**
- **Interactive Calendar**: FullCalendar.js integration for appointment scheduling
- **Appointment CRUD**: Create, read, update, and cancel appointments
- **Multi-view Calendar**: Static, dynamic, and JSON-based calendar views
- **Schedule Management**: Doctor and receptionist schedule views

### 👥 **User Management**
- **Patient Registration**: Complete patient profile management
- **Doctor Management**: Doctor profiles and specializations
- **Receptionist Dashboard**: Appointment coordination and patient assistance
- **Admin Panel**: System-wide user and role management

### 💊 **Medical Records**
- **Prescription Management**: Create and view patient prescriptions
- **Invoice Generation**: Automated billing and invoice creation
- **Patient History**: Comprehensive medical record tracking

### 🎨 **User Interface**
- **Responsive Design**: Modern, mobile-friendly interface
- **Thymeleaf Templates**: Server-side rendering with dynamic content
- **Interactive Elements**: AJAX-powered forms and real-time updates

## 🚀 Quick Start

### Prerequisites
- **Java 11+** (OpenJDK or Oracle JDK)
- **Maven 3.6+**
- **MySQL 8.0+**
- **Git**

### 🛠️ Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/hospital-management-system.git
   cd hospital-management-system/HospitalManagementSystem
   ```

2. **Database Setup**
   ```sql
   CREATE DATABASE hospital;
   CREATE USER 'hospital_user'@'localhost' IDENTIFIED BY 'your_password';
   GRANT ALL PRIVILEGES ON hospital.* TO 'hospital_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. **Configure Database**
   ```properties
   # Edit src/main/resources/application.properties
   spring.datasource.url=jdbc:mysql://localhost:3306/hospital
   spring.datasource.username=hospital_user
   spring.datasource.password=your_password
   ```

4. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

5. **Access the Application**
   - **Main Application**: http://localhost:8080
   - **Admin Login**: Username: `admin`, Password: `admin123`

## 📁 Project Structure

```
HospitalManagementSystem/
├── src/
│   ├── main/
│   │   ├── java/com/company/varnaa/
│   │   │   ├── Controllers/           # REST and MVC controllers
│   │   │   ├── Models/                # Entity classes
│   │   │   ├── Repositories/          # Data access layer
│   │   │   ├── Services/              # Business logic
│   │   │   ├── Security/              # Authentication & authorization
│   │   │   └── CalendarApplication.java
│   │   ├── resources/
│   │   │   ├── templates/             # Thymeleaf HTML templates
│   │   │   ├── static/                # CSS, JS, images
│   │   │   └── application.properties # Configuration
│   │   └── webapp/                    # Web resources
│   └── test/                          # Unit tests
├── pom.xml                            # Maven dependencies
└── README.md                          # This file
```

## 🔧 Configuration

### Environment Variables
```bash
# Database
DB_HOST=localhost
DB_PORT=3306
DB_NAME=hospital
DB_USERNAME=hospital_user
DB_PASSWORD=your_password

# Server
SERVER_PORT=8080
SERVER_CONTEXT_PATH=/

# Security
ADMIN_USERNAME=admin
ADMIN_PASSWORD=admin123
```

### Application Properties
```properties
# Logging
logging.level.com.company.varnaa=DEBUG
logging.level.root=WARN

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Session
spring.session.timeout=30m
spring.session.jdbc.initialize-schema=always
```

## 🎯 API Endpoints

### Authentication
- `POST /login` - User authentication
- `POST /signup` - User registration
- `POST /logout` - User logout

### Appointments
- `GET /appointments` - List all appointments
- `POST /appointments` - Create new appointment
- `PUT /appointments/{id}` - Update appointment
- `DELETE /appointments/{id}` - Cancel appointment
- `GET /appointments/calendar` - Calendar view

### Patients
- `GET /patients` - List all patients
- `POST /patients` - Add new patient
- `GET /patients/{id}` - Get patient details
- `PUT /patients/{id}` - Update patient

### Prescriptions
- `GET /prescriptions` - List prescriptions
- `POST /prescriptions` - Create prescription
- `GET /prescriptions/{id}` - View prescription

## 🎨 Frontend Features

### Calendar Integration
- **FullCalendar.js**: Interactive appointment scheduling
- **Multiple Views**: Month, week, day, and list views
- **Drag & Drop**: Easy appointment rescheduling
- **Color Coding**: Different colors for appointment types

### Responsive Design
- **Mobile-First**: Optimized for all device sizes
- **Bootstrap**: Modern UI components
- **Thymeleaf**: Dynamic content rendering
- **AJAX**: Smooth user interactions

## 🧪 Testing

### Run Tests
```bash
# Unit tests
mvn test

# Integration tests
mvn verify

# Test coverage
mvn jacoco:report
```

### Test Structure
- **Unit Tests**: Service and repository layer testing
- **Integration Tests**: Controller and database integration
- **Security Tests**: Authentication and authorization

## 🚀 Deployment

### Local Development
```bash
mvn spring-boot:run
```

### Production Build
```bash
mvn clean package -Pprod
java -jar target/HospitalManagementSystem-0.0.1-SNAPSHOT.war
```

### Docker Deployment
```dockerfile
FROM openjdk:11-jre-slim
COPY target/HospitalManagementSystem-0.0.1-SNAPSHOT.war app.war
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.war"]
```

## 🔒 Security Features

- **Spring Security**: Comprehensive security framework
- **Role-Based Access Control**: Granular permission management
- **Session Management**: Secure session handling
- **Password Encryption**: BCrypt password hashing
- **CSRF Protection**: Cross-site request forgery prevention

## 📊 Database Schema

### Core Entities
- **Users**: Authentication and role management
- **Patients**: Patient information and medical history
- **Doctors**: Medical staff profiles and specializations
- **Appointments**: Scheduling and appointment details
- **Prescriptions**: Medical prescriptions and dosages
- **Invoices**: Billing and payment records

## 🤝 Contributing

We welcome contributions! Please follow these steps:

1. **Fork the repository**
2. **Create a feature branch**: `git checkout -b feature/amazing-feature`
3. **Commit your changes**: `git commit -m 'Add amazing feature'`
4. **Push to the branch**: `git push origin feature/amazing-feature`
5. **Open a Pull Request**

### Development Guidelines
- Follow Java coding conventions
- Write comprehensive tests
- Update documentation
- Use meaningful commit messages

## 🐛 Troubleshooting

### Common Issues

#### Database Connection Error
```bash
# Check MySQL service
sudo systemctl status mysql

# Verify database credentials
mysql -u hospital_user -p hospital
```

#### Port Already in Use
```bash
# Find process using port 8080
netstat -tulpn | grep :8080

# Kill the process
kill -9 <PID>
```

#### Maven Build Issues
```bash
# Clean and rebuild
mvn clean install -U

# Check Java version
java -version
```

## 📈 Performance Optimization

### Database Optimization
- **Connection Pooling**: HikariCP for efficient database connections
- **Query Optimization**: Indexed database queries
- **Caching**: Redis integration for session storage

### Application Optimization
- **Lazy Loading**: Efficient entity loading
- **Pagination**: Large dataset handling
- **Async Processing**: Non-blocking operations

## 🔮 Future Enhancements

- [ ] **Telemedicine Integration**: Video consultation features
- [ ] **AI-Powered Diagnosis**: Machine learning assistance
- [ ] **Mobile App**: React Native mobile application
- [ ] **Payment Gateway**: Online payment integration
- [ ] **Reporting Dashboard**: Advanced analytics and reporting
- [ ] **Multi-language Support**: Internationalization
- [ ] **API Documentation**: Swagger/OpenAPI integration

## 📚 Learning Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security Reference](https://docs.spring.io/spring-security/site/docs/current/reference/html5/)
- [Thymeleaf Tutorial](https://www.thymeleaf.org/documentation.html)
- [MySQL Documentation](https://dev.mysql.com/doc/)
- [FullCalendar.js Documentation](https://fullcalendar.io/docs)

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Team

- **Lead Developer**: [Your Name]
- **Contributors**: [Team Members]
- **Project Manager**: [PM Name]

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- FullCalendar.js for the calendar component
- Bootstrap team for the UI framework
- Open source community for inspiration

## 📞 Support

- **Email**: support@hospitalmanagement.com
- **Issues**: [GitHub Issues](https://github.com/yourusername/hospital-management-system/issues)
- **Documentation**: [Wiki](https://github.com/yourusername/hospital-management-system/wiki)

---

<div align="center">
  <p>Made with ❤️ for better healthcare management</p>
  <p>⭐ Star this repository if you find it helpful!</p>
</div>
