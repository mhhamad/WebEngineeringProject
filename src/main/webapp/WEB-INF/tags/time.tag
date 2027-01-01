<%-- A date and time without seconds: 2027-01-31 10:00 --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ attribute name="value" required="true" %>
${fn:replace(fn:substring(value, 0, 16), 'T', ' ')}
