<%-- A status or role in a coloured badge --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ attribute name="value" required="true" %>
<span class="badge ${value}"><ui:label value="${value}"/></span>
