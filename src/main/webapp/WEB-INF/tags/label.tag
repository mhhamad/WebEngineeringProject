<%-- An enum value as text: PENDING_APPROVAL becomes "Pending approval" --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ attribute name="value" required="true" %>
<c:out value="${fn:substring(value, 0, 1)}${fn:toLowerCase(fn:replace(fn:substring(value, 1, -1), '_', ' '))}"/>
