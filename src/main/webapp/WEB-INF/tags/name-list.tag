<%-- Create, rename and delete things that only have a name (faculties and categories) --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ attribute name="items" required="true" type="java.lang.Object" %>
<%@ attribute name="url" required="true" %>
<%@ attribute name="singular" required="true" %>
<%@ attribute name="plural" required="true" %>
<section class="panel">
    <h2>Create a ${singular}</h2>
    <form class="actions" method="post" action="<c:url value='${url}'/>">
        <label>Name <input type="text" name="name" required maxlength="255"></label>
        <button type="submit">Create</button>
    </form>
</section>

<section class="panel table-wrap">
    <c:if test="${empty items}"><p class="muted">There are no ${plural} yet.</p></c:if>
    <c:if test="${not empty items}">
        <table>
            <thead><tr><th>Name</th><th></th></tr></thead>
            <tbody>
            <c:forEach items="${items}" var="item">
                <tr>
                    <td>
                        <form class="actions" method="post" action="<c:url value='${url}/${item.id}/update'/>">
                            <input type="text" name="name" aria-label="Name" value="<c:out value='${item.name}'/>" required maxlength="255">
                            <button class="secondary" type="submit">Save</button>
                        </form>
                    </td>
                    <td><ui:post-button action="${url}/${item.id}/delete" label="Delete" css="danger" confirm="Delete this ${singular}?"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:if>
</section>
