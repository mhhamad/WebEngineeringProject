<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="${resource.name} usage">
    <p><a href="<c:url value='/admin/resources'/>">Back to resources</a></p>
    <ui:messages/>
    <div class="row">
        <h1><c:out value="${resource.name}"/></h1>
        <ui:badge value="${resource.status}"/>
    </div>

    <div class="stats">
        <div><strong>${reservedHours}</strong> Hours reserved</div>
        <div><strong>${reservations.size()}</strong> Reservations</div>
        <c:forEach items="${statistics}" var="entry">
            <div><strong>${entry.value}</strong>
                <ui:label value="${entry.key}"/></div>
        </c:forEach>
    </div>

    <section class="panel">
        <h2>Maintenance</h2>
        <c:choose>
            <c:when test="${empty maintenance}"><p class="muted">No maintenance is scheduled.</p></c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>From</th><th>To</th><th>Reason</th></tr></thead>
                        <tbody>
                        <c:forEach items="${maintenance}" var="m">
                            <tr>
                                <td class="nowrap"><ui:time value="${m.startTime}"/></td>
                                <td class="nowrap"><ui:time value="${m.endTime}"/></td>
                                <td><c:out value="${m.reason}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
        <details>
            <summary>Schedule maintenance</summary>
            <form method="post" action="<c:url value='/admin/resources/${resource.id}/maintenance'/>">
                <div class="fields">
                    <label>From <input type="datetime-local" name="startTime" required></label>
                    <label>To <input type="datetime-local" name="endTime" required></label>
                    <label class="full">Reason <input type="text" name="reason" required maxlength="255"></label>
                </div>
                <div class="actions"><button type="submit">Schedule</button></div>
            </form>
        </details>
    </section>

    <section class="panel">
        <h2>Reservation history</h2>
        <c:choose>
            <c:when test="${empty reservations}"><p class="muted">This resource was never reserved.</p></c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Requested by</th><th>From</th><th>To</th><th>Purpose</th><th>Status</th><th></th></tr></thead>
                        <tbody>
                        <c:forEach items="${reservations}" var="r">
                            <tr>
                                <td><c:out value="${r.user.fullName}"/></td>
                                <ui:reservation-cells r="${r}"/>
                                <td><a href="<c:url value='/admin/reservations/${r.id}'/>">Open</a></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</ui:page>
