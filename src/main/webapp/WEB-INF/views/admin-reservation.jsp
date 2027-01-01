<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Reservation ${reservation.id}">
    <p><a href="<c:url value='/admin/reservations'/>">Back to reservations</a></p>
    <ui:messages/>

    <section class="panel">
        <div class="row">
            <h1>Reservation ${reservation.id}</h1>
            <ui:badge value="${reservation.status}"/>
        </div>
        <dl>
            <dt>Resource</dt>
            <dd><a href="<c:url value='/admin/resources/${reservation.resource.id}'/>"><c:out value="${reservation.resource.name}"/></a>,
                <c:out value="${reservation.resource.department.name}"/></dd>
            <dt>Requested by</dt>
            <dd><c:out value="${reservation.user.fullName}"/> (<c:out value="${reservation.user.email}"/>)</dd>
            <dt>From</dt><dd><ui:time value="${reservation.startTime}"/></dd>
            <dt>To</dt><dd><ui:time value="${reservation.endTime}"/></dd>
            <dt>Purpose</dt><dd><c:out value="${reservation.purpose}"/></dd>
            <c:if test="${not empty reservation.rejectionReason}">
                <dt>Rejection reason</dt><dd><c:out value="${reservation.rejectionReason}"/></dd>
            </c:if>
        </dl>

        <c:if test="${reservation.status == 'PENDING_APPROVAL'}">
            <div class="actions">
                <ui:post-button action="/admin/reservations/${reservation.id}/approve" label="Approve"/>
                <form method="post" action="<c:url value='/admin/reservations/${reservation.id}/reject'/>">
                    <label>Rejection reason <input type="text" name="reason" required maxlength="255"></label>
                    <button class="danger" type="submit">Reject</button>
                </form>
            </div>
        </c:if>
        <c:if test="${reservation.status == 'APPROVED'}">
            <div class="actions">
                <ui:post-button action="/admin/reservations/${reservation.id}/complete" label="Mark as completed"/>
            </div>
        </c:if>
        <c:if test="${reservation.status == 'PENDING_APPROVAL' or reservation.status == 'APPROVED'}">
            <div class="actions"><ui:post-button action="/admin/reservations/${reservation.id}/cancel" label="Cancel reservation" css="danger" confirm="Cancel this reservation?"/></div>
        </c:if>
    </section>

    <section class="panel">
        <h2>Approval history</h2>
        <div class="table-wrap">
            <table>
                <thead><tr><th>When</th><th>Status</th><th>By</th><th>Reason</th></tr></thead>
                <tbody>
                <c:forEach items="${history}" var="h">
                    <tr>
                        <td class="nowrap"><ui:time value="${h.actedAt}"/></td>
                        <td><ui:badge value="${h.action}"/></td>
                        <td><c:out value="${h.actedBy.fullName}"/></td>
                        <td><c:out value="${h.reason}"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>
</ui:page>
