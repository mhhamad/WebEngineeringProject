<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Settings">
    <h1>System settings</h1>
    <ui:messages/>

    <%-- Each form sends every setting, so the ones it does not change are hidden fields --%>
    <section class="panel">
        <h2>Registration</h2>
        <c:choose>
            <c:when test="${settings.registrationOpen}">
                <p>Registration is <strong>open</strong>. New users can sign up.</p>
                <form method="post" action="<c:url value='/admin/settings'/>"
                      onsubmit="return confirm('Close registration? New users will not be able to sign up.');">
                    <input type="hidden" name="registrationOpen" value="false">
                    <input type="hidden" name="allowedEmailDomain" value="<c:out value='${settings.allowedEmailDomain}'/>">
                    <input type="hidden" name="maxReservationHours" value="${settings.maxReservationHours}">
                    <button class="solid-red" type="submit">Close registration</button>
                </form>
            </c:when>
            <c:otherwise>
                <p>Registration is <strong>closed</strong>. Nobody can sign up.</p>
                <form method="post" action="<c:url value='/admin/settings'/>">
                    <input type="hidden" name="registrationOpen" value="true">
                    <input type="hidden" name="allowedEmailDomain" value="<c:out value='${settings.allowedEmailDomain}'/>">
                    <input type="hidden" name="maxReservationHours" value="${settings.maxReservationHours}">
                    <button class="solid-green" type="submit">Open registration</button>
                </form>
            </c:otherwise>
        </c:choose>
    </section>

    <form class="panel" method="post" action="<c:url value='/admin/settings'/>">
        <input type="hidden" name="registrationOpen" value="${settings.registrationOpen}">
        <div class="fields">
            <label>Allowed email domain
                <input type="text" name="allowedEmailDomain" value="<c:out value='${settings.allowedEmailDomain}'/>" placeholder="just.edu.jo" maxlength="255">
            </label>
            <label>Longest reservation, in hours
                <input type="number" name="maxReservationHours" min="1" max="24" value="${settings.maxReservationHours}" required>
            </label>
        </div>
        <p class="muted" style="margin-top: .75rem">
            Leave the domain empty to accept any email. Subdomains are accepted, and existing accounts are not affected.
        </p>
        <div class="actions"><button type="submit">Save settings</button></div>
    </form>
</ui:page>
