<%-- A form with only a button. With "confirm", the browser asks this question first --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="action" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="css" %>
<%@ attribute name="confirm" %>
<form method="post" action="<c:url value='${action}'/>" <c:if test="${not empty confirm}">onsubmit="return confirm('${confirm}');"</c:if>>
    <button class="${css}" type="submit">${label}</button>
</form>
