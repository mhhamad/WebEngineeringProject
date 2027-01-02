<%-- The layout of every page. The navigation depends on the role; the pages are protected in SecurityConfig, not here. --%>
<%@ tag pageEncoding="UTF-8" body-content="scriptless" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="mainClass" %>
<c:set var="currentUser" value="${pageContext.request.userPrincipal.principal.user}" scope="request"/>
<c:set var="isSystem" value="${currentUser.role == 'SYSTEM_ADMIN'}" scope="request"/>
<c:set var="isAdmin" value="${currentUser.role.admin}" scope="request"/>
<c:set var="isReserver" value="${not empty currentUser and not isAdmin}" scope="request"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> | University Resource System</title>
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
</head>
<body>
<header class="site-header">
    <a class="brand" href="<c:url value='/home'/>">University Resource System</a>
    <c:choose>
        <c:when test="${not empty currentUser}">
            <nav aria-label="Main">
                <c:if test="${isReserver}">
                    <a href="<c:url value='/resources'/>">Browse</a>
                    <a href="<c:url value='/reservations'/>">My reservations</a>
                </c:if>
                <c:if test="${isAdmin}">
                    <a href="<c:url value='/admin/reservations'/>">Reservations</a>
                    <a href="<c:url value='/admin/resources'/>">Resources</a>
                </c:if>
                <c:if test="${isSystem}">
                    <a href="<c:url value='/admin/users'/>">Users</a>
                    <a href="<c:url value='/admin/reference/faculties'/>">Faculties</a>
                    <a href="<c:url value='/admin/reference/departments'/>">Departments</a>
                    <a href="<c:url value='/admin/categories'/>">Categories</a>
                    <a href="<c:url value='/admin/settings'/>">Settings</a>
                </c:if>
            </nav>
            <form method="post" action="<c:url value='/logout'/>">
                <a href="<c:url value='/profile'/>"><c:out value="${currentUser.fullName}"/></a>
                <button type="submit">Log out</button>
            </form>
        </c:when>
        <c:otherwise>
            <nav aria-label="Main">
                <a href="<c:url value='/login'/>">Sign in</a>
                <a href="<c:url value='/signup'/>">Sign up</a>
            </nav>
        </c:otherwise>
    </c:choose>
</header>
<main class="${mainClass}">
    <jsp:doBody/>
</main>
</body>
</html>
