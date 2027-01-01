<%-- The result of the last form --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty success}">
    <div class="message success" role="status"><c:out value="${success}"/></div>
</c:if>
<c:if test="${not empty error}">
    <div class="message error" role="alert"><c:out value="${error}"/></div>
</c:if>
