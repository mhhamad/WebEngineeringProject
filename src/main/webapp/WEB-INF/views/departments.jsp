<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Department management</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 0; background: #f4f6f8; color: #172b4d; }
        nav { background: #172b4d; padding: 1rem; }
        nav a { color: white; margin-right: 1rem; text-decoration: none; }
        main { max-width: 1000px; margin: 2rem auto; padding: 0 1rem; }
        section, table { background: white; border-radius: 8px; box-shadow: 0 2px 10px #0001; }
        section { padding: 1.2rem; margin-bottom: 1.5rem; }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: .75rem; text-align: left; border-bottom: 1px solid #ddd; }
        input, select { padding: .55rem; }
        button { padding: .55rem .8rem; border: 0; border-radius: 4px; cursor: pointer; }
        .create, .update { background: #175cd3; color: white; }
        .delete { background: #d92d20; color: white; }
        .message { padding: .75rem; border-radius: 4px; margin-bottom: 1rem; }
        .success { background: #d1fadf; color: #067647; }
        .error { background: #fee4e2; color: #b42318; }
    </style>
</head>
<body>
<nav>
    <a href="<c:url value='/admin/reference/faculties'/>">Faculties</a>
    <a href="<c:url value='/admin/reference/departments'/>">Departments</a>
</nav>
<main>
    <h1>Department management</h1>

    <c:if test="${not empty success}">
        <div class="message success"><c:out value="${success}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="message error"><c:out value="${error}"/></div>
    </c:if>

    <section>
        <h2>Create department</h2>
        <form method="post" action="<c:url value='/admin/reference/departments'/>">
            <input type="text" name="name" placeholder="Department name" required>
            <select name="facultyId" required>
                <option value="">Select faculty</option>
                <c:forEach items="${faculties}" var="faculty">
                    <option value="${faculty.id}">
                        <c:out value="${faculty.name}"/>
                    </option>
                </c:forEach>
            </select>
            <button class="create" type="submit">Create</button>
        </form>
    </section>

    <table>
        <thead>
        <tr><th>ID</th><th>Name</th><th>Faculty</th><th>Edit and delete</th></tr>
        </thead>
        <tbody>
        <c:forEach items="${departments}" var="department">
            <tr>
                <td><c:out value="${department.id}"/></td>
                <td><c:out value="${department.name}"/></td>
                <td><c:out value="${department.faculty.name}"/></td>
                <td>
                    <form method="post" action="<c:url value='/admin/reference/departments/${department.id}/update'/>">
                        <input type="text" name="name" value="<c:out value='${department.name}'/>" required>
                        <select name="facultyId" required>
                            <c:forEach items="${faculties}" var="faculty">
                                <option value="${faculty.id}"
                                        <c:if test="${faculty.id == department.faculty.id}">selected</c:if>>
                                    <c:out value="${faculty.name}"/>
                                </option>
                            </c:forEach>
                        </select>
                        <button class="update" type="submit">Update</button>
                    </form>
                    <form method="post" action="<c:url value='/admin/reference/departments/${department.id}/delete'/>"
                          onsubmit="return confirm('Delete this department?');">
                        <button class="delete" type="submit">Delete</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</main>
</body>
</html>
