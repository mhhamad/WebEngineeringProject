<%-- The options of a list of faculties, departments or categories, with the current id selected --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="items" required="true" type="java.lang.Object" %>
<%@ attribute name="selected" type="java.lang.Object" %>
<c:forEach items="${items}" var="item">
    <option value="${item.id}" ${item.id == selected ? 'selected' : ''}><c:out value="${item.name}"/></option>
</c:forEach>
