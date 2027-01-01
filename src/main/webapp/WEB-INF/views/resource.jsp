<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="${resource.name}">
    <p><a href="<c:url value='/resources'/>">Back to all resources</a></p>
    <ui:messages/>

    <div class="columns">
        <section class="panel">
            <c:if test="${not empty resource.imagePath}">
                <img class="photo large" src="<c:url value='/resources/${resource.id}/image'/>" alt="<c:out value='${resource.name}'/>">
            </c:if>
            <div class="row">
                <h1><c:out value="${resource.name}"/></h1>
                <ui:badge value="${resource.status}"/>
            </div>
            <c:if test="${not empty resource.description}"><p><c:out value="${resource.description}"/></p></c:if>
            <dl>
                <dt>Type</dt><dd><ui:label value="${resource.type}"/></dd>
                <dt>Faculty</dt><dd><c:out value="${resource.department.faculty.name}"/></dd>
                <dt>Department</dt><dd><c:out value="${resource.department.name}"/></dd>
                <c:if test="${not empty resource.category.name}"><dt>Category</dt><dd><c:out value="${resource.category.name}"/></dd></c:if>
                <dt>Location</dt><dd><c:out value="${resource.location}"/></dd>
                <dt>Capacity</dt><dd><c:out value="${resource.capacity}"/></dd>
                <dt>Operating hours</dt><dd>${resource.effectiveOpenTime()} to ${resource.effectiveCloseTime()}</dd>
                <c:choose>
                    <c:when test="${resource.type == 'LABORATORY'}">
                        <dt>Laboratory number</dt><dd><c:out value="${resource.labNumber}"/></dd>
                        <dt>Supervisor</dt><dd><c:out value="${resource.supervisor}"/></dd>
                        <dt>Workstations</dt><dd>${resource.availableWorkstations}</dd>
                        <dt>Activities</dt><dd><c:out value="${resource.supportedActivities}"/></dd>
                    </c:when>
                    <c:when test="${resource.type == 'WORKSTATION'}">
                        <dt>Specifications</dt><dd><c:out value="${resource.specifications}"/></dd>
                        <dt>Software</dt><dd><c:out value="${resource.installedSoftware}"/></dd>
                        <dt>Operating system</dt><dd><c:out value="${resource.operatingSystem}"/></dd>
                    </c:when>
                    <c:when test="${resource.type == 'EQUIPMENT'}">
                        <dt>Model</dt><dd><c:out value="${resource.model}"/></dd>
                        <dt>Serial number</dt><dd><c:out value="${resource.serialNumber}"/></dd>
                        <dt>Usage instructions</dt><dd><c:out value="${resource.usageInstructions}"/></dd>
                        <dt>Required training</dt><dd><c:out value="${resource.requiredTraining}"/></dd>
                    </c:when>
                    <c:when test="${resource.type == 'MEETING_ROOM'}">
                        <dt>Room number</dt><dd><c:out value="${resource.roomNumber}"/></dd>
                        <dt>Seats</dt><dd>${resource.seatingCapacity}</dd>
                        <dt>Facilities</dt><dd><c:out value="${resource.facilities}"/></dd>
                    </c:when>
                </c:choose>
            </dl>
        </section>

        <div>
            <c:if test="${isReserver}">
                <section class="panel">
                    <h2>Reserve</h2>
                    <c:choose>
                        <c:when test="${resource.status == 'AVAILABLE'}">
                            <form method="post" action="<c:url value='/reservations'/>">
                                <input type="hidden" name="resourceId" value="${resource.id}">
                                <div class="fields">
                                    <label class="full">Date
                                        <input type="date" name="date" min="${today}" required>
                                    </label>
                                    <label>Start time
                                        <input type="time" name="startTime" min="${resource.effectiveOpenTime()}" max="${resource.effectiveCloseTime()}" required>
                                    </label>
                                    <label>End time
                                        <input type="time" name="endTime" min="${resource.effectiveOpenTime()}" max="${resource.effectiveCloseTime()}" required>
                                    </label>
                                    <label class="full">Purpose
                                        <input type="text" name="purpose" list="purposes" maxlength="255" required>
                                    </label>
                                    <datalist id="purposes">
                                        <option value="Study"></option>
                                        <option value="Research"></option>
                                        <option value="Teaching"></option>
                                    </datalist>
                                </div>
                                <c:if test="${maxHours < 24}">
                                    <p class="muted" style="margin-top: .75rem">A reservation can last up to ${maxHours} hours.</p>
                                </c:if>
                                <div class="actions"><button type="submit">Send request</button></div>
                            </form>
                        </c:when>
                        <c:otherwise><p>This resource cannot be reserved at the moment.</p></c:otherwise>
                    </c:choose>
                </section>
            </c:if>

            <section class="panel">
                <h2>Times already taken</h2>
                <c:choose>
                    <c:when test="${empty busyPeriods}"><p class="muted">Nothing is scheduled.</p></c:when>
                    <c:otherwise>
                        <div class="table-wrap">
                            <table>
                                <thead><tr><th>From</th><th>To</th><th>Reason</th></tr></thead>
                                <tbody>
                                <c:forEach items="${busyPeriods}" var="period">
                                    <tr>
                                        <td class="nowrap"><ui:time value="${period.startTime}"/></td>
                                        <td class="nowrap"><ui:time value="${period.endTime}"/></td>
                                        <td><c:out value="${period.kind}"/></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>
    </div>
</ui:page>
