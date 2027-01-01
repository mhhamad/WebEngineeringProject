<%-- The fields of one type of resource. Without a resource they are empty (a new one). --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="type" required="true" %>
<%@ attribute name="resource" type="java.lang.Object" %>
<c:choose>
    <c:when test="${type == 'LABORATORY'}">
        <label>Laboratory number <input type="text" name="labNumber" value="<c:out value='${resource.labNumber}'/>" required></label>
        <label>Supervisor <input type="text" name="supervisor" value="<c:out value='${resource.supervisor}'/>" required></label>
        <label>Available workstations <input type="number" name="availableWorkstations" min="0" value="${resource.availableWorkstations}" required></label>
        <label>Supported activities <input type="text" name="supportedActivities" value="<c:out value='${resource.supportedActivities}'/>"></label>
    </c:when>
    <c:when test="${type == 'WORKSTATION'}">
        <label>Specifications <input type="text" name="specifications" value="<c:out value='${resource.specifications}'/>" required></label>
        <label>Installed software <input type="text" name="installedSoftware" value="<c:out value='${resource.installedSoftware}'/>"></label>
        <label>Operating system <input type="text" name="operatingSystem" value="<c:out value='${resource.operatingSystem}'/>" required></label>
    </c:when>
    <c:when test="${type == 'EQUIPMENT'}">
        <label>Model <input type="text" name="model" value="<c:out value='${resource.model}'/>" required></label>
        <label>Serial number <input type="text" name="serialNumber" value="<c:out value='${resource.serialNumber}'/>" required></label>
        <label>Usage instructions <input type="text" name="usageInstructions" value="<c:out value='${resource.usageInstructions}'/>"></label>
        <label>Required training <input type="text" name="requiredTraining" value="<c:out value='${resource.requiredTraining}'/>" maxlength="255"></label>
    </c:when>
    <c:when test="${type == 'MEETING_ROOM'}">
        <label>Room number <input type="text" name="roomNumber" value="<c:out value='${resource.roomNumber}'/>" required></label>
        <label>Seating capacity <input type="number" name="seatingCapacity" min="1" value="${resource.seatingCapacity}" required></label>
        <label>Facilities <input type="text" name="facilities" value="<c:out value='${resource.facilities}'/>"></label>
    </c:when>
</c:choose>
