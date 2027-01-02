<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Dashboard">
    <h1>Welcome, <c:out value="${currentUser.fullName}"/></h1>
    <p class="muted">
        <ui:badge value="${currentUser.role}"/>
           
        <c:if test="${!isSystem}">
        <c:out value="${currentUser.department.name}"/>, <c:out value="${currentUser.department.faculty.name}"/>
        </c:if>
    </p>

    <div class="cards">

        <c:if test="${isReserver}">
            <section class="panel">
                <h2>Browse resources</h2>
                <p>Search laboratories, workstations, equipment and meeting rooms.</p>
                <a class="button" href="<c:url value='/resources'/>">Find a resource</a>
            </section>
            <section class="panel">
                <h2>My reservations</h2>
                <p>Follow your requests, cancel them, and see your history.</p>
                <a class="button" href="<c:url value='/reservations'/>">Open my reservations</a>
            </section>
        </c:if>

        <c:if test="${isAdmin}">
            <section class="panel">
                <h2>Reservation requests</h2>
                <p>Approve, reject, cancel or complete reservations, and see the statistics.</p>
                <a class="button" href="<c:url value='/admin/reservations?status=PENDING_APPROVAL'/>">Review requests</a>
            </section>
            <section class="panel">
                <h2>Manage resources</h2>
                <p>Create and edit resources, change their status and schedule maintenance.</p>
                <a class="button" href="<c:url value='/admin/resources'/>">Open resources</a>
            </section>
        </c:if>

        <c:if test="${isSystem}">
            <section class="panel">
                <h2>Users</h2>
                <p>Change roles, and block, unblock or delete users.</p>
                <a class="button" href="<c:url value='/admin/users'/>">Manage users</a>
            </section>
            <section class="panel">
                <h2>Faculties and departments</h2>
                <p>Manage departments and faculties.</p>
                <div class="actions">
                    <a class="button" href="<c:url value='/admin/reference/faculties'/>">Faculties</a>
                    <a class="button" href="<c:url value='/admin/reference/departments'/>">Departments</a>
                </div>
            </section>
            <section class="panel">
                <h2>System</h2>
                <p>Resource categories, registration rules and reservation length.</p>
                <div class="actions">
                    <a class="button" href="<c:url value='/admin/categories'/>">Categories</a>
                    <a class="button" href="<c:url value='/admin/settings'/>">Settings</a>
                </div>
            </section>
        </c:if>

        <%-- <section class="panel">
        <h2>Profile</h2>
        <p>View your details and change your name or email.</p>
        <a class="button" href="<c:url value='/profile'/>">Open my profile</a>
        </section>  --%>
    </div>
</ui:page>
