<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Resource Management</title>
    <style>
        :root { font-family: Inter, Segoe UI, Arial, sans-serif; color: #172b4d; background: #f4f7fb; }
        * { box-sizing: border-box; }
        body { margin: 0; }
        header { background: linear-gradient(120deg, #172b4d, #1d4ed8); color: white; padding: 1rem clamp(1rem, 4vw, 3rem); display: flex; justify-content: space-between; align-items: center; gap: 1rem; }
        header a { color: white; text-decoration: none; }
        main { max-width: 1250px; margin: 2rem auto; padding: 0 1rem 3rem; }
        h1, h2, h3 { margin-top: 0; }
        .message { padding: .8rem 1rem; border-radius: 8px; margin-bottom: 1rem; }
        .success { background: #dcfce7; color: #166534; }
        .error { background: #fee2e2; color: #991b1b; }
        .panel, .resource-card { background: white; border: 1px solid #e5eaf2; border-radius: 14px; box-shadow: 0 6px 24px #172b4d10; }
        .panel { padding: 1.25rem; margin-bottom: 1.5rem; }
        .grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: .85rem 1rem; }
        .field { display: flex; flex-direction: column; gap: .35rem; }
        .field.full { grid-column: 1 / -1; }
        label { font-size: .88rem; font-weight: 700; color: #344054; }
        input, select, textarea { width: 100%; border: 1px solid #cfd7e6; border-radius: 8px; padding: .65rem; background: white; font: inherit; }
        textarea { min-height: 72px; resize: vertical; }
        input:focus, select:focus, textarea:focus { outline: 3px solid #dbeafe; border-color: #2563eb; }
        .check { display: flex; align-items: center; gap: .5rem; }
        .check input { width: auto; }
        .actions { display: flex; gap: .55rem; flex-wrap: wrap; margin-top: 1rem; }
        button, .button { border: 0; border-radius: 8px; padding: .62rem .85rem; cursor: pointer; text-decoration: none; font: inherit; font-weight: 700; }
        .primary { background: #2563eb; color: white; }
        .secondary { background: #eef2f7; color: #344054; }
        .danger { background: #dc2626; color: white; }
        .resource-card { padding: 1.15rem; margin-bottom: 1rem; }
        .resource-top { display: flex; justify-content: space-between; gap: 1rem; align-items: flex-start; }
        .resource-summary { display: flex; gap: 1rem; align-items: flex-start; }
        .resource-thumbnail {
            width: 86px;
            height: 86px;
            object-fit: cover;
            border-radius: 10px;
            border: 1px solid #dbe2ec;
            background: #eef2f7;
            flex: 0 0 auto;
        }
        .resource-placeholder {
            width: 86px;
            height: 86px;
            border-radius: 10px;
            background: #eef2f7;
            color: #667085;
            display: grid;
            place-items: center;
            text-align: center;
            font-size: .78rem;
            flex: 0 0 auto;
        }
        .resource-meta { color: #667085; margin: .25rem 0; }
        .badge { display: inline-block; border-radius: 999px; padding: .25rem .65rem; font-size: .78rem; font-weight: 800; background: #dbeafe; color: #1e40af; }
        details { margin-top: 1rem; border-top: 1px solid #edf0f5; padding-top: 1rem; }
        summary { cursor: pointer; font-weight: 700; color: #175cd3; }
        .type-fields { display: none; }
        .type-fields.active { display: grid; }
        .resource-actions { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: .85rem; margin-top: 1rem; }
        .resource-actions form { background: #f8fafc; padding: .75rem; border-radius: 9px; }
        .resource-actions h4 { margin: 0 0 .65rem; }
        .inline { display: flex; gap: .5rem; }
        .inline > * { min-width: 0; }
        .empty { text-align: center; padding: 3rem; color: #667085; }
        @media (max-width: 800px) {
            .grid, .resource-actions { grid-template-columns: 1fr; }
            .resource-top { flex-direction: column; }
            .inline { flex-direction: column; }
        }
    </style>
</head>
<body>
<header>
    <strong>Resource Management</strong>
    <a href="<c:url value='/home'/>">Back to dashboard</a>
</header>
<main>
    <h1>Resources</h1>
    <c:if test="${not empty success}">
        <div class="message success"><c:out value="${success}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="message error"><c:out value="${error}"/></div>
    </c:if>

    <section class="panel">
        <h2>Create resource</h2>
        <form method="post" action="<c:url value='/admin/resources'/>" id="createResourceForm" enctype="multipart/form-data">
            <div class="grid">
                <div class="field">
                    <label for="createType">Resource type</label>
                    <select id="createType" name="type" required>
                        <option value="">Select type</option>
                        <c:forEach items="${resourceTypes}" var="type">
                            <option value="${type}"><c:out value="${type}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label for="createName">Name</label>
                    <input id="createName" name="name" required maxlength="255">
                </div>
                <div class="field">
                    <label for="createDepartment">Department</label>
                    <select id="createDepartment" name="departmentId" required>
                        <option value="">Select department</option>
                        <c:forEach items="${departments}" var="department">
                            <option value="${department.id}"><c:out value="${department.name}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label for="createLocation">Location</label>
                    <input id="createLocation" name="location" required>
                </div>
                <div class="field">
                    <label for="createCapacity">Capacity</label>
                    <input id="createCapacity" name="capacity" type="number" min="1" required>
                </div>
                <div class="field">
                    <label for="createOpenTime">Open time</label>
                    <input id="createOpenTime" name="openTime" type="time">
                </div>
                <div class="field">
                    <label for="createCloseTime">Close time</label>
                    <input id="createCloseTime" name="closeTime" type="time">
                </div>
                <div class="field full">
                    <label for="createDescription">Description</label>
                    <textarea id="createDescription" name="description"></textarea>
                </div>
                <div class="field full">
                    <label for="createImage">Resource image (optional, JPEG or PNG, max 5 MB)</label>
                    <input id="createImage" name="image" type="file" accept="image/jpeg,image/png">
                </div>
                <div class="field full check">
                    <input id="createAccessible" name="studentAccessible" type="checkbox" value="true" checked>
                    <label for="createAccessible">Accessible to students</label>
                </div>

                <div id="laboratoryFields" class="field full type-fields grid">
                    <div class="field"><label>Lab number</label><input name="labNumber"></div>
                    <div class="field"><label>Supervisor</label><input name="supervisor"></div>
                    <div class="field"><label>Available workstations</label><input name="availableWorkstations" type="number" min="0"></div>
                    <div class="field"><label>Supported activities</label><input name="supportedActivities"></div>
                </div>
                <div id="workstationFields" class="field full type-fields grid">
                    <div class="field"><label>Specifications</label><input name="specifications"></div>
                    <div class="field"><label>Installed software</label><input name="installedSoftware"></div>
                    <div class="field"><label>Operating system</label><input name="operatingSystem"></div>
                </div>
                <div id="equipmentFields" class="field full type-fields grid">
                    <div class="field"><label>Model</label><input name="model"></div>
                    <div class="field"><label>Serial number</label><input name="serialNumber"></div>
                    <div class="field"><label>Usage instructions</label><input name="usageInstructions"></div>
                    <div class="field"><label>Required training</label><input name="requiredTraining"></div>
                </div>
                <div id="meetingRoomFields" class="field full type-fields grid">
                    <div class="field"><label>Room number</label><input name="roomNumber"></div>
                    <div class="field"><label>Seating capacity</label><input name="seatingCapacity" type="number" min="1"></div>
                    <div class="field"><label>Facilities</label><input name="facilities"></div>
                </div>
            </div>
            <div class="actions">
                <button class="primary" type="submit">Create resource</button>
            </div>
        </form>
    </section>

    <h2>Existing resources</h2>
    <c:choose>
        <c:when test="${empty resources}">
            <div class="panel empty">No resources found.</div>
        </c:when>
        <c:otherwise>
            <c:forEach items="${resources}" var="resource">
                <article class="resource-card">
                    <div class="resource-top">
                        <div class="resource-summary">
                            <c:choose>
                                <c:when test="${not empty resource.imagePath}">
                                    <img class="resource-thumbnail"
                                         src="<c:url value='/api/resources/${resource.id}/image'/>"
                                         alt="<c:out value='${resource.name}'/>">
                                </c:when>
                                <c:otherwise>
                                    <div class="resource-placeholder">No image</div>
                                </c:otherwise>
                            </c:choose>
                            <div>
                                <h3><c:out value="${resource.name}"/></h3>
                                <p class="resource-meta">
                                    <c:out value="${resource.type}"/> | <c:out value="${resource.department.name}"/> |
                                    <c:out value="${resource.location}"/> | Capacity: <c:out value="${resource.capacity}"/>
                                </p>
                            </div>
                        </div>
                        <span class="badge"><c:out value="${resource.status}"/></span>
                    </div>
                    <details>
                        <summary>Edit resource</summary>
                        <form method="post" action="<c:url value='/admin/resources/${resource.id}/update'/>">
                            <div class="grid">
                                <div class="field"><label>Name</label><input name="name" value="<c:out value='${resource.name}'/>" required></div>
                                <div class="field"><label>Location</label><input name="location" value="<c:out value='${resource.location}'/>" required></div>
                                <div class="field"><label>Capacity</label><input name="capacity" type="number" min="1" value="${resource.capacity}" required></div>
                                <div class="field"><label>Department</label>
                                    <select name="departmentId" required>
                                        <c:forEach items="${departments}" var="department">
                                            <option value="${department.id}" <c:if test="${department.id == resource.department.id}">selected</c:if>>
                                                <c:out value="${department.name}"/>
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="field"><label>Open time</label><input name="openTime" type="time" value="${resource.openTime}"></div>
                                <div class="field"><label>Close time</label><input name="closeTime" type="time" value="${resource.closeTime}"></div>
                                <div class="field full"><label>Description</label><textarea name="description"><c:out value="${resource.description}"/></textarea></div>
                                <div class="field full check">
                                    <input name="studentAccessible" type="checkbox" value="true" <c:if test="${resource.studentAccessible}">checked</c:if>>
                                    <label>Accessible to students</label>
                                </div>
                            </div>
                            <div class="actions"><button class="primary" type="submit">Save changes</button></div>
                        </form>
                    </details>

                    <div class="resource-actions">
                        <form method="post" action="<c:url value='/admin/resources/${resource.id}/status'/>">
                            <h4>Change status</h4>
                            <div class="inline">
                                <select name="status" required>
                                    <c:forEach items="${resourceStatuses}" var="status">
                                        <option value="${status}" <c:if test="${status == resource.status}">selected</c:if>>
                                            <c:out value="${status}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                                <button class="secondary" type="submit">Update</button>
                            </div>
                        </form>
                        <form method="post" action="<c:url value='/admin/resources/${resource.id}/image'/>" enctype="multipart/form-data">
                            <h4>Resource image</h4>
                            <input name="file" type="file" accept="image/jpeg,image/png" required>
                            <button class="secondary" type="submit">Upload</button>
                        </form>
                        <form method="post" action="<c:url value='/admin/resources/${resource.id}/delete'/>" onsubmit="return confirm('Delete or deactivate this resource?');">
                            <h4>Delete / deactivate</h4>
                            <button class="danger" type="submit">Delete resource</button>
                        </form>
                    </div>

                    <details>
                        <summary>Schedule maintenance</summary>
                        <form method="post" action="<c:url value='/admin/resources/${resource.id}/maintenance'/>" class="grid">
                            <div class="field"><label>Start</label><input name="startTime" type="datetime-local" required></div>
                            <div class="field"><label>End</label><input name="endTime" type="datetime-local" required></div>
                            <div class="field full"><label>Reason</label><input name="reason" required></div>
                            <div class="field full"><button class="primary" type="submit">Schedule</button></div>
                        </form>
                        <p><a href="<c:url value='/api/resources/admin/${resource.id}/utilization'/>">View utilization API</a></p>
                    </details>
                </article>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</main>
<script>
    const typeSelect = document.getElementById("createType");
    const typeFieldIds = {
        LABORATORY: "laboratoryFields",
        WORKSTATION: "workstationFields",
        EQUIPMENT: "equipmentFields",
        MEETING_ROOM: "meetingRoomFields"
    };

    function updateTypeFields() {
        document.querySelectorAll(".type-fields").forEach((section) => {
            section.classList.remove("active");
            section.querySelectorAll("input").forEach((input) => input.disabled = true);
        });
        const selected = typeFieldIds[typeSelect.value];
        if (!selected) return;
        const section = document.getElementById(selected);
        section.classList.add("active");
        section.querySelectorAll("input").forEach((input) => input.disabled = false);
    }

    typeSelect.addEventListener("change", updateTypeFields);
    updateTypeFields();
</script>
</body>
</html>
