<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Faculties">
    <h1>Faculties</h1>
    <ui:messages/>
    <ui:name-list items="${faculties}" url="/admin/reference/faculties" singular="faculty" plural="faculties"/>
</ui:page>
