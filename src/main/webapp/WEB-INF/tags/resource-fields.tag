<%-- The fields that every type of resource has. Without a resource they are empty (a new one). --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ attribute name="resource" type="java.lang.Object" %>
<label>Name <input type="text" name="name" value="<c:out value='${resource.name}'/>" required maxlength="255"></label>
<label>Department
    <select name="departmentId" required>
        <c:if test="${empty resource}"><option value="">Select department</option></c:if>
        <ui:entity-options items="${departments}" selected="${resource.department.id}"/>
    </select>
</label>
<label>Category
    <select name="categoryId">
        <option value="">None</option>
        <ui:entity-options items="${categories}" selected="${resource.category.id}"/>
    </select>
</label>
<label>Location <input type="text" name="location" value="<c:out value='${resource.location}'/>" required maxlength="255"></label>
<label>Capacity <input type="number" name="capacity" min="1" value="${resource.capacity}" required></label>
<label>Opens at <input type="time" name="openTime" value="${resource.openTime}"></label>
<label>Closes at <input type="time" name="closeTime" value="${resource.closeTime}"></label>
<label class="full">Description <textarea name="description" rows="2"><c:out value="${resource.description}"/></textarea></label>
<label class="full">
    <input type="checkbox" name="studentAccessible" value="true" ${empty resource or resource.studentAccessible ? 'checked' : ''}>Students can see and reserve it
</label>
