<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Users">
    <h1>Users</h1>
    <p class="muted">To add an administrator, let them sign up and then change their role here.</p>
    <ui:messages/>

    <c:forEach items="${users}" var="u">
        <article class="panel">
            <div class="row">
                <div>
                    <h3><c:out value="${u.fullName}"/>${u.id == currentUser.id ? ' (you)' : ''}</h3>
                    <span class="muted"><c:out value="${u.email}"/>, ID ${u.universityId}, <c:out value="${u.department.name}"/></span>
                </div>
                <div>
                    <ui:badge value="${u.role}"/>
                    <c:if test="${u.blocked}"><ui:badge value="BLOCKED"/></c:if>
                </div>
            </div>

            <c:if test="${u.id != currentUser.id}">
                <div class="actions">
                    <form method="post" action="<c:url value='/admin/users/${u.id}/role'/>">
                        <select name="role" aria-label="Role" required>
                            <ui:enum-options items="${roles}" selected="${u.role}"/>
                        </select>
                        <button class="secondary" type="submit">Set role</button>
                    </form>
                    <ui:post-button action="/admin/users/${u.id}/${u.blocked ? 'unblock' : 'block'}" label="${u.blocked ? 'Unblock' : 'Block'}" css="${u.blocked ? 'secondary' : 'danger'}"/>
                    <ui:post-button action="/admin/users/${u.id}/delete" label="Delete" css="danger" confirm="Delete this user?"/>
                </div>
            </c:if>
        </article>
    </c:forEach>
</ui:page>
