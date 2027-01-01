<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Manage resources">
    <h1>Manage resources</h1>
    <ui:messages/>

    <section class="panel">
        <h2>Create a resource</h2>
        <form method="post" action="<c:url value='/admin/resources'/>" id="createResourceForm" enctype="multipart/form-data">
            <div class="fields">
                <label>Type
                    <select id="createType" name="type" required>
                        <option value="">Select type</option>
                        <ui:enum-options items="${resourceTypes}"/>
                    </select>
                </label>
                <ui:resource-fields/>
                <label class="full">Image (optional, JPEG or PNG, up to 5 MB)
                    <input type="file" name="image" accept="image/jpeg,image/png">
                </label>
            </div>
            <p class="muted" style="margin-top: .75rem">Without opening hours, 08:00 to 17:00 is used.</p>

            <c:forEach items="${resourceTypes}" var="type">
                <div class="fields" data-type="${type}" hidden><ui:type-fields type="${type}"/></div>
            </c:forEach>
            <div class="actions"><button type="submit">Create resource</button></div>
        </form>
    </section>

    <h2>Existing resources</h2>
    <c:if test="${empty resources}"><p class="muted">There are no resources yet.</p></c:if>
    <c:forEach items="${resources}" var="resource">
        <article class="panel">
            <div class="row">
                <div class="actions" style="margin: 0; align-items: flex-start; flex-wrap: nowrap">
                    <c:choose>
                        <c:when test="${not empty resource.imagePath}">
                            <img class="thumb" src="<c:url value='/resources/${resource.id}/image'/>" alt="">
                        </c:when>
                        <c:otherwise><div class="thumb no-photo">No image</div></c:otherwise>
                    </c:choose>
                    <div>
                        <h3><c:out value="${resource.name}"/></h3>
                        <span class="muted">
                            <ui:label value="${resource.type}"/>,
                            <c:out value="${resource.department.name}"/>,
                            <c:out value="${resource.location}"/>, capacity <c:out value="${resource.capacity}"/>
                            <c:if test="${not resource.studentAccessible}">, faculty members only</c:if>
                        </span>
                    </div>
                </div>
                <ui:badge value="${resource.status}"/>
            </div>

            <div class="actions">
                <a class="button secondary" href="<c:url value='/admin/resources/${resource.id}'/>">Usage, history and maintenance</a>
                <form method="post" action="<c:url value='/admin/resources/${resource.id}/status'/>">
                    <select name="status" aria-label="Status" required>
                        <ui:enum-options items="${resourceStatuses}" selected="${resource.status}"/>
                    </select>
                    <button class="secondary" type="submit">Set status</button>
                </form>
                <ui:post-button action="/admin/resources/${resource.id}/delete" label="Delete" css="danger" confirm="Delete this resource? If it has reservations it will only be set to inactive."/>
            </div>

            <details>
                <summary>Edit</summary>
                <form method="post" action="<c:url value='/admin/resources/${resource.id}/update'/>">
                    <div class="fields">
                        <ui:resource-fields resource="${resource}"/>
                        <ui:type-fields type="${resource.type}" resource="${resource}"/>
                    </div>
                    <div class="actions"><button type="submit">Save changes</button></div>
                </form>
                <form class="actions" method="post" action="<c:url value='/admin/resources/${resource.id}/image'/>" enctype="multipart/form-data">
                    <label>New image (JPEG or PNG, up to 5 MB)
                        <input type="file" name="file" accept="image/jpeg,image/png" required>
                    </label>
                    <button class="secondary" type="submit">Upload image</button>
                </form>
            </details>
        </article>
    </c:forEach>
<script>
    // Only the fields of the selected type are shown and sent
    const typeSelect = document.getElementById("createType");

    function updateTypeFields() {
        document.querySelectorAll("#createResourceForm [data-type]").forEach((section) => {
            const active = section.dataset.type === typeSelect.value;
            section.hidden = !active;
            section.querySelectorAll("input").forEach((input) => input.disabled = !active);
        });
    }

    typeSelect.addEventListener("change", updateTypeFields);
    updateTypeFields();
</script>
</ui:page>
