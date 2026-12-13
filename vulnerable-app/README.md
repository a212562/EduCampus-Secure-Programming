# Vulnerable App

## Overview

The Vulnerable App is an intentionally insecure version of the EduCampus Integrated Student Portal and Grade Roster Engine.

This application is developed for educational purposes to demonstrate common web application security vulnerabilities in a controlled environment.

It allows users to explore how security weaknesses can affect application functionality, data confidentiality, and system integrity.

## Purpose

The main purposes of this application are to:

- Demonstrate common web application security vulnerabilities.
- Understand how attackers may exploit insecure coding practices.
- Identify weaknesses in application implementation.
- Provide a baseline for comparison with the Secure App.
- Support security testing and vulnerability demonstrations.

## Security Vulnerabilities

The application contains the following intentionally introduced vulnerabilities:

| No. | Vulnerability | Description |
|---|---|---|
| 1 | Stored Cross-Site Scripting (Stored XSS) | Allows malicious scripts to be stored and executed when displayed. |
| 2 | Session Fixation | Demonstrates weaknesses in session management. |
| 3 | Insecure File Upload and Path Traversal | Demonstrates risks associated with unsafe file handling and file paths. |
| 4 | Stack Trace Exposure and Log Forging | Demonstrates information leakage and unsafe logging practices. |
| 5 | SQL Injection | Allows manipulation of SQL queries through unsanitized user input. |
| 6 | Hardcoded Database Credentials | Demonstrates the risks of storing database credentials directly in source code. |

## Technologies Used

- Java
- Java Servlets
- Apache Tomcat 9
- Maven
- MySQL / MariaDB
- HTML
- CSS
- JavaScript

## Testing and Demonstration

Each vulnerability is demonstrated using controlled test scenarios to observe its potential impact.

The testing process includes:

1. Accessing the relevant application feature.
2. Performing a security test using a controlled test input.
3. Observing the application response.
4. Identifying the vulnerable implementation.
5. Comparing the results with the Secure App.

## Relationship with Secure App

The Vulnerable App serves as the baseline implementation for the EduCampus project.

Its implementation is compared with the Secure App, which introduces security controls and secure coding practices to mitigate the identified vulnerabilities.

## Disclaimer

This application intentionally contains security vulnerabilities for academic and educational purposes only.

It must only be deployed and tested in a controlled environment.

**Do not use this application in production or expose it to public networks.**

---

**Project:** EduCampus Secure Programming  
**Course:** TTTN3133 – Secure Programming  
**Group:** 2
