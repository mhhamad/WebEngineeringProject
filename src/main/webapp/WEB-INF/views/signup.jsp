<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Sign up" mainClass="auth">
    <section class="panel">
        <h1>Sign up</h1>
        <ui:messages/>
        <c:choose>
            <c:when test="${not registrationOpen}">
                <p>Registration is closed. Contact the system administrator to get an account.</p>
            </c:when>
            <c:otherwise>
                <form class="fields" method="post" action="<c:url value='/signup'/>">
                    <label class="full">Full name
                        <input type="text" name="name" value="<c:out value='${param.name}'/>" required maxlength="255" autocomplete="name">
                    </label>
                    <label class="full">University email
                        <input type="email" name="email" value="<c:out value='${param.email}'/>" required maxlength="255" autocomplete="email">
                    </label>
                    <label class="full">University ID
                        <input type="text" name="universityId" value="<c:out value='${param.universityId}'/>" inputmode="numeric" pattern="[0-9]*" maxlength="18" title="Numbers only" required>
                    </label>
                    <label class="full">User type
                        <select name="role" required>
                            <option value="">Select user type</option>
                            <option value="STUDENT" ${param.role == 'STUDENT' ? 'selected' : ''}>Student</option>
                            <option value="FACULTY_MEMBER" ${param.role == 'FACULTY_MEMBER' ? 'selected' : ''}>Faculty member</option>
                        </select>
                    </label>
                    <label class="full">Faculty
                        <select id="faculty" name="facultyId" required>
                            <option value="">Select a faculty</option>
                            <ui:entity-options items="${faculties}" selected="${param.facultyId}"/>
                        </select>
                    </label>
                    <label class="full">Department
                        <select id="department" name="departmentId" required>
                            <option value="">Select a department</option>
                            <c:forEach items="${departments}" var="department">
                                <option value="${department.id}" data-faculty="${department.faculty.id}" ${department.id == param.departmentId ? 'selected' : ''}>
                                    <c:out value="${department.name}"/></option>
                            </c:forEach>
                        </select>
                    </label>
                    <label class="full">Password (at least 8 characters)
                        <input type="password" name="password" required minlength="8" maxlength="72" autocomplete="new-password">
                    </label>
                    <button class="full" type="submit">Create account</button>
                </form>
                <script>
                    // Only the departments of the selected faculty can be chosen
                    const faculty = document.getElementById("faculty");
                    const department = document.getElementById("department");
                    const [placeholder, ...departments] = department.options;

                    function showDepartments(selected) {
                        department.replaceChildren(placeholder,
                            ...departments.filter((option) => option.dataset.faculty === faculty.value));
                        department.value = selected;
                    }

                    faculty.addEventListener("change", () => showDepartments(""));
                    showDepartments(department.value);
                </script>
            </c:otherwise>
        </c:choose>
        <p style="margin-top: 1rem">Already have an account? <a href="<c:url value='/login'/>">Sign in</a></p>
    </section>
</ui:page>
