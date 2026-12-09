# Member 2 - Web & DB Auditor (Flaw 1 Stored XSS, Flaw 5 SQLi)

## Files owned
| Flaw | vulnerable-app (demo) | secure-app (fix) |
|------|-----------------------|------------------|
| 1 Stored XSS | forum/ForumServlet.java | forum/ForumServlet.java |
| 5 SQLi | analytics/AnalyticsServlet.java | analytics/AnalyticsServlet.java |

secure-app/pom.xml only differs from the base skeleton by the OWASP Encoder dependency
(`org.owasp.encoder:encoder:1.2.3`) that ForumServlet needs.

## Fix summary
- Flaw 1: server-side length + character whitelist, `Encode.forHtml()` on every dynamic value (primary defence), CSP + nosniff headers.
- Flaw 5: `course_id` whitelist (1-9 digits) -> `Integer.parseInt` -> `PreparedStatement` (`WHERE course = ?`), explicit column list, generic error message.

## Test matrix (fill in with your own results + screenshots)
| Test | vulnerable-app (8080) | secure-app (8081) |
|------|-----------------------|-------------------|
| Post `<script>alert(document.cookie)</script>` | alert shown | HTTP 400 |
| Post normal comment | shown | shown |
| `course_id=101` | rows for course 101 | rows for course 101 |
| `course_id=101 OR 1=1` | ALL rows | HTTP 400 |
| `course_id=0 UNION SELECT id,username,id,password FROM users` | usernames + hashes | HTTP 400 |

## Report mapping
OWASP Top 10 2021: A03 Injection (both). Seven Pernicious Kingdoms: Input Validation and Representation (both).
