<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Reservations">
    <h1>Reservations</h1>
    <ui:messages/>

    <%-- Statistics, which are also the status filter --%>
    <nav class="stats" aria-label="Filter by status">
        <a class="${empty selectedStatus ? 'selected' : ''}" href="<c:url value='/admin/reservations'/>">
            <strong>${total}</strong> All
        </a>
        <c:forEach items="${statistics}" var="entry">
            <a class="${entry.key == selectedStatus ? 'selected' : ''}"
               href="<c:url value='/admin/reservations?status=${entry.key}'/>">
                <strong>${entry.value}</strong>
                <ui:label value="${entry.key}"/>
            </a>
        </c:forEach>
    </nav>

    <section class="panel">
        <c:choose>
            <c:when test="${empty reservations}"><p class="muted">There are no reservations here.</p></c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Resource</th><th>Requested by</th><th>From</th><th>To</th><th>Purpose</th><th>Status</th><th></th></tr></thead>
                        <tbody>
                        <c:forEach items="${reservations}" var="r">
                            <tr>
                                <td><c:out value="${r.resource.name}"/></td>
                                <td><c:out value="${r.user.fullName}"/><br>
                                    <span class="muted"><ui:label value="${r.user.role}"/></span></td>
                                <ui:reservation-cells r="${r}"/>
                                <td><a class="button secondary" href="<c:url value='/admin/reservations/${r.id}'/>">
                                    ${r.status == 'PENDING_APPROVAL' ? 'Review' : 'Open'}</a></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</ui:page>
