<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="My reservations">
    <h1>My reservations</h1>
    <ui:messages/>

    <section class="panel">
        <h2>Upcoming</h2>
        <c:choose>
            <c:when test="${empty upcoming}">
                <p class="muted">You have no upcoming reservations.</p>
                <a class="button" href="<c:url value='/resources'/>">Find a resource</a>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Resource</th><th>From</th><th>To</th><th>Purpose</th><th>Status</th><th></th></tr></thead>
                        <tbody>
                        <c:forEach items="${upcoming}" var="r">
                            <tr>
                                <td><a href="<c:url value='/resources/${r.resource.id}'/>">
                                <c:out value="${r.resource.name}"/></a></td>
                                <ui:reservation-cells r="${r}"/>
                                <td>
                                    <c:if test="${r.startTime gt now}">
                                        <ui:post-button action="/reservations/${r.id}/cancel" label="Cancel" css="danger" confirm="Cancel this reservation?"/>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="panel">
        <h2>History</h2>
        <c:choose>
            <c:when test="${empty past}"><p class="muted">Finished, rejected and cancelled reservations appear here.</p></c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Resource</th><th>From</th><th>To</th><th>Purpose</th><th>Status</th><th>Rejection reason</th></tr></thead>
                        <tbody>
                        <c:forEach items="${past}" var="r">
                            <tr>
                                <td><c:out value="${r.resource.name}"/></td>
                                <ui:reservation-cells r="${r}"/>
                                <td><c:out value="${r.rejectionReason}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</ui:page>
