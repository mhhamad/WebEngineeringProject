<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Settings">
    <h1>System settings</h1>
    <ui:messages/>
    <form class="panel" method="post" action="<c:url value='/admin/settings'/>">
        <div class="fields">
            <%-- An unticked checkbox sends nothing. With this field, Spring reads that as false --%>
            <input type="hidden" name="_registrationOpen" value="on">
            <label class="full">
                <input type="checkbox" name="registrationOpen" value="true" ${settings.registrationOpen ? 'checked' : ''}>New users can sign up
            </label>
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
