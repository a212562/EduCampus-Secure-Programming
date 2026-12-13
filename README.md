# EduCampus Secure Programming

**TTTN3133 – Group 2 Project | Case Study 3**

## Project Overview

EduCampus is an Integrated Student Portal and Grade Roster Engine designed to support academic activities within a university environment.

This project focuses on identifying, demonstrating, and mitigating common web application security vulnerabilities in a Java-based web application.

The project consists of two application versions:

- **Vulnerable Application:** Demonstrates common security vulnerabilities and their potential impact.
- **Secure Application:** Implements security controls and mitigation techniques to address the identified vulnerabilities.

## Project Objectives

- Identify common security vulnerabilities in web applications.
- Demonstrate how vulnerabilities can be exploited in a controlled environment.
- Implement secure coding practices to mitigate identified vulnerabilities.
- Compare vulnerable and secure application implementations.
- Improve application security through appropriate validation, encoding, and secure database handling.

## Security Vulnerabilities

The project covers the following security flaws:

| No. | Vulnerability | Security Focus |
|---|---|---|
| 1 | Stored Cross-Site Scripting (Stored XSS) | Input validation and output encoding |
| 2 | Session Fixation | Secure session management |
| 3 | Insecure File Upload and Path Traversal | File validation and secure file handling |
| 4 | Stack Trace Exposure and Log Forging | Secure error handling and log sanitization |
| 5 | SQL Injection | Input validation and parameterized queries |
| 6 | Hardcoded Database Credentials | Secure credential management |

## Technologies Used

- Java
- Java Servlets
- Apache Tomcat
- Maven
- MySQL / MariaDB
- HTML, CSS and JavaScript
- GitHub

## Application Comparison

| Vulnerable Application | Secure Application |
|---|---|
| Contains intentionally introduced security weaknesses | Implements security mitigation techniques |
| Used to demonstrate vulnerability exploitation | Used to demonstrate secure coding practices |
| Helps identify potential security risks | Helps evaluate the effectiveness of security controls |

## Testing and Security Analysis

Security testing is conducted to demonstrate the identified vulnerabilities and verify the corresponding mitigation techniques.

The project also includes supporting documentation and security testing scripts.

Static Application Security Testing (SAST) may be performed using GitHub CodeQL to identify potential security issues in the source code.

## Project Scope

This project is developed for academic purposes under TTTN3133. All vulnerability demonstrations and security testing are conducted within the controlled EduCampus project environment.

## Disclaimer

The vulnerable application is intentionally designed with security weaknesses for educational and demonstration purposes only.

Do not deploy the vulnerable application in a production environment or expose it to public networks.

---

**Course:** TTTN3133 – Secure Programming  
**Project:** Case Study 3 – EduCampus  
**Group:** Group 2
