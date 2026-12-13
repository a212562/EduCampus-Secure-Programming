# Secure App

## Overview

The Secure App is the improved and secured version of the EduCampus Integrated Student Portal and Grade Roster Engine.

It is developed to address the security vulnerabilities identified in the Vulnerable App by implementing secure coding practices and appropriate security controls.

The application demonstrates how common web application vulnerabilities can be mitigated through secure development techniques.

## Objectives

The main objectives of the Secure App are to:

- Implement security controls to address identified vulnerabilities.
- Apply secure coding practices in Java-based web applications.
- Protect sensitive student information and academic records.
- Improve application input validation and error handling.
- Prevent common web application attacks.
- Provide a comparison with the Vulnerable App implementation.

## Security Improvements

The Secure App implements mitigation techniques for the following vulnerabilities:

| No. | Vulnerability | Security Mitigation |
|---|---|---|
| 1 | Stored Cross-Site Scripting (Stored XSS) | Input validation, output encoding and security headers |
| 2 | Session Fixation | Secure session management |
| 3 | Insecure File Upload and Path Traversal | File validation and secure file storage |
| 4 | Stack Trace Exposure and Log Forging | Generic error responses and log sanitization |
| 5 | SQL Injection | Input validation and parameterized SQL queries using PreparedStatement |
| 6 | Hardcoded Database Credentials | Environment-based credential configuration |

## Technologies Used

- Java
- Java Servlets
- Apache Tomcat 9
- Maven
- MySQL / MariaDB
- HTML
- CSS
- JavaScript
- OWASP Java Encoder

## Security Testing

The Secure App is tested using controlled scenarios to verify whether the implemented security controls effectively mitigate the identified vulnerabilities.

Testing includes:

1. Submitting valid user inputs.
2. Testing potentially malicious inputs.
3. Verifying application responses.
4. Checking that unauthorized or invalid requests are handled securely.
5. Comparing the results with the Vulnerable App.

## Vulnerable App Comparison

The Secure App serves as the secured implementation of the EduCampus project.

It is compared with the Vulnerable App to demonstrate the effectiveness of secure coding practices and security mitigation techniques.

## Disclaimer

This application is developed for academic and educational purposes as part of the EduCampus Secure Programming project.

Security testing is performed within a controlled environment.

---

**Project:** EduCampus Secure Programming  
**Course:** TTTN3133 – Secure Programming  
**Group:** 2
