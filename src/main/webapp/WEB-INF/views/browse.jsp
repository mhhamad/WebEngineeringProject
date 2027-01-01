<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Browse resources">
    <h1>Browse resources</h1>
    <ui:messages/>

    <form class="panel" method="get" action="<c:url value='/resources'/>">
        <div class="fields">
            <label>Name
                <input type="text" name="name" value="<c:out value='${criteria.name}'/>">
            </label>
            <label>Type
                <select name="type">
                    <option value="">Any</option>
                    <ui:enum-options items="${resourceTypes}" selected="${criteria.type}"/>
                </select>
            </label>
            <label>Faculty
                <select name="facultyId">
                    <option value="">Any</option>
                    <ui:entity-options items="${faculties}" selected="${criteria.facultyId}"/>
                </select>
            </label>
            <label>Department
                <select name="departmentId">
                    <option value="">Any</option>
                    <ui:entity-options items="${departments}" selected="${criteria.departmentId}"/>
                </select>
            </label>
            <label>Location
                <input type="text" name="location" value="<c:out value='${criteria.location}'/>">
            </label>
            <label>Minimum capacity
                <input type="number" name="minCapacity" min="1" value="<c:out value='${criteria.minCapacity}'/>">
            </label>
            <label>Status
                <select name="status">
                    <option value="">Any</option>
                    <ui:enum-options items="${resourceStatuses}" selected="${criteria.status}"/>
                </select>
            </label>
            <label>Free from
                <input type="datetime-local" name="start" value="<c:out value='${criteria.start}'/>">
            </label>
            <label>Free until
                <input type="datetime-local" name="end" value="<c:out value='${criteria.end}'/>">
            </label>
            <label class="full">Specifications, software, operating system or equipment model
                <input type="text" name="specifications" value="<c:out value='${criteria.specifications}'/>">
            </label>
        </div>
        <div class="actions">
            <button type="submit">Search</button>
            <a class="button secondary" href="<c:url value='/resources'/>">Clear filters</a>
        </div>
    </form>

    <h2>Results: ${fn:length(resources)}</h2>
    <c:if test="${empty resources}">
        <p class="muted">No resource matches these filters. Remove some of them to see more.</p>
    </c:if>
    <div class="cards">
        <c:forEach items="${resources}" var="resource">
            <article class="panel">
                <c:choose>
                    <c:when test="${not empty resource.imagePath}">
                        <img class="photo" src="<c:url value='/resources/${resource.id}/image'/>" alt="">
                    </c:when>
                    <c:otherwise><div class="photo no-photo">No image</div></c:otherwise>
                </c:choose>
                <div class="row">
                    <h3><c:out value="${resource.name}"/></h3>
                    <ui:badge value="${resource.status}"/>
                </div>
                <p class="muted">
                    <ui:label value="${resource.type}"/><br>
                    <c:out value="${resource.department.name}"/><br>
                    <c:out value="${resource.location}"/><br>
                    Capacity: <c:out value="${resource.capacity}"/>
                    <c:if test="${not empty resource.category}"><br>Category: <c:out value="${resource.category.name}"/></c:if>
                </p>
                <a class="button" href="<c:url value='/resources/${resource.id}'/>">
                    <c:choose>
                        <c:when test="${isReserver and resource.status == 'AVAILABLE'}">View and reserve</c:when>
                        <c:otherwise>View details</c:otherwise>
                    </c:choose>
                </a>
            </article>
        </c:forEach>
    </div>
</ui:page>
