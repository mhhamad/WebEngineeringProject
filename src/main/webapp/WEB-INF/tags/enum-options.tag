<%-- The options of a list of enum values, with the current one selected --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ attribute name="items" required="true" type="java.lang.Object" %>
<%@ attribute name="selected" type="java.lang.Object" %>
<c:forEach items="${items}" var="item">
    <option value="${item}" ${item == selected ? 'selected' : ''}><ui:label value="${item}"/></option>
</c:forEach>
