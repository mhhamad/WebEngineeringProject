<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Categories">
    <h1>Resource categories</h1>
    <p class="muted">Categories are optional. They group resources of any type.</p>
    <ui:messages/>
    <ui:name-list items="${categories}" url="/admin/categories" singular="category" plural="categories"/>
</ui:page>
