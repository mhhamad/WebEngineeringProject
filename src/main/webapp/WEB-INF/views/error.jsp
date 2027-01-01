<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Error">
    <section class="panel">
        <h1>
            <c:choose>
                <c:when test="${status == 403}">You do not have access to this page</c:when>
                <c:when test="${status == 404}">This page does not exist</c:when>
                <c:when test="${status == 413}">The image must not be larger than 5MB</c:when>
                <c:when test="${status >= 500}">Something went wrong</c:when>
                <c:otherwise>The request is not valid</c:otherwise>
            </c:choose>
        </h1>
        <a class="button" href="<c:url value='/home'/>">Go to the dashboard</a>
    </section>
</ui:page>
