
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>EduCampus Dashboard</title>
</head>
<body>

    <h1>EduCampus Secure Programming</h1>

    <!-- Logout -->
    <form action="${pageContext.request.contextPath}/logout" method="POST">
        <button type="submit">Logout</button>
    </form>

    <hr>

    <!-- Grade Update -->
    <h2>Grade Update</h2>

    <form action="${pageContext.request.contextPath}/updateGrade" method="POST">

        <label>Student ID:</label><br>
        <input type="text" name="studentId" required><br><br>

        <label>Course Code:</label><br>
        <input type="text" name="courseCode" required><br><br>

        <label>Grade:</label><br>
        <input type="number" name="grade" min="0" max="100" required><br><br>

        <label>Remarks:</label><br>
        <textarea name="remarks"></textarea><br><br>

        <button type="submit">Update Grade</button>

    </form>

    <hr>

    <!-- Assignment Upload -->
    <h2>Assignment Upload</h2>

    <form action="${pageContext.request.contextPath}/uploadAssignment"
          method="POST"
          enctype="multipart/form-data">

        <label>Select Assignment:</label><br>
        <input type="file"
               name="assignmentFile"
               accept=".pdf,.doc,.docx"
               required><br><br>

        <button type="submit">Upload Assignment</button>

    </form>

</body>
</html>
