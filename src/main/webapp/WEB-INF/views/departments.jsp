<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Departments">
    <h1>Departments</h1>
    <ui:messages/>

    <section class="panel">
        <h2>Create a department</h2>
        <form class="actions" method="post" action="<c:url value='/admin/reference/departments'/>">
            <label>Name <input type="text" name="name" required maxlength="255"></label>
            <label>Faculty
                <select name="facultyId" required>
                    <option value="">Select faculty</option>
                    <ui:entity-options items="${faculties}"/>
                </select>
            </label>
            <button type="submit">Create</button>
        </form>
    </section>

    <section class="panel table-wrap">
        <table>
            <thead><tr><th>Name and faculty</th><th></th></tr></thead>
            <tbody>
            <c:forEach items="${departments}" var="department">
                <tr>
                    <td>
                        <form class="actions" method="post" action="<c:url value='/admin/reference/departments/${department.id}/update'/>">
                            <input type="text" name="name" aria-label="Name" value="<c:out value='${department.name}'/>" required maxlength="255">
                            <select name="facultyId" aria-label="Faculty" required>
                                <ui:entity-options items="${faculties}" selected="${department.faculty.id}"/>
                            </select>
                            <button class="secondary" type="submit">Save</button>
                        </form>
                    </td>
                    <td>
                        <ui:post-button action="/admin/reference/departments/${department.id}/delete" label="Delete" css="danger" confirm="Delete this department?"/>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </section>
</ui:page>
