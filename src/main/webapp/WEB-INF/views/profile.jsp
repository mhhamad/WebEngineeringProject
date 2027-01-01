<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="My profile">
    <h1>My profile</h1>
    <ui:messages/>
    <div class="columns">
        <form class="panel" method="post" action="<c:url value='/profile'/>">
            <h2>Edit</h2>
            <div class="fields">
                <label class="full">Full name
                    <input type="text" name="name" value="<c:out value='${currentUser.fullName}'/>" required maxlength="255" autocomplete="name">
                </label>
                <label class="full">Email
                    <input type="email" name="email" value="<c:out value='${currentUser.email}'/>" required maxlength="255" autocomplete="email">
                </label>
            </div>
            <p class="muted" style="margin-top: .75rem">You sign in with this email.</p>
            <div class="actions"><button type="submit">Save changes</button></div>
        </form>
        <section class="panel">
            <h2>University details</h2>
            <dl>
                <dt>University ID</dt><dd><c:out value="${currentUser.universityId}"/></dd>
                <dt>Role</dt><dd><ui:label value="${currentUser.role}"/></dd>
                <dt>Faculty</dt><dd><c:out value="${currentUser.department.faculty.name}"/></dd>
                <dt>Department</dt><dd><c:out value="${currentUser.department.name}"/></dd>
            </dl>
            <p class="muted" style="margin-top: 1rem">A system administrator can change your role.</p>
        </section>
    </div>
</ui:page>
