<%-- The cells that every table of reservations has: from, to, purpose and status --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ attribute name="r" required="true" type="java.lang.Object" %>
<td class="nowrap"><ui:time value="${r.startTime}"/></td>
<td class="nowrap"><ui:time value="${r.endTime}"/></td>
<td><c:out value="${r.purpose}"/></td>
<td><ui:badge value="${r.status}"/></td>
