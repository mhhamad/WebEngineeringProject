<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %> <!-- JSTL -->
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:page title="Sign in" mainClass="auth">
    <section class="panel">
        <h1>Sign in</h1>

        <ui:messages/>
        <form class="fields" method="post" action="<c:url value='/login'/>">
            <label class="full">Email
                <input type="email" name="email" value="<c:out value='${param.email}'/>" required autocomplete="email">
            </label>
            <label class="full">Password
                <input type="password" name="password" required autocomplete="current-password">
            </label>
            <label class="full">
                <input type="checkbox" onclick="this.form.password.type = this.checked ? 'text' : 'password'">Show password
            </label>
            <button class="full" type="submit">Sign in</button>
        </form>
        <p style="margin-top: 1rem">No account? <a href="<c:url value='/signup'/>">Sign up</a></p>
    </section>
</ui:page>
