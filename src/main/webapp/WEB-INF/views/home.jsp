<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Dashboard | University Resource System</title>
    <style>
        :root {
            font-family: Inter, Segoe UI, Arial, sans-serif;
            color: #172b4d;
            background: #f4f7fb;
        }
        * { box-sizing: border-box; }
        body { margin: 0; min-height: 100vh; }
        header {
            background: linear-gradient(120deg, #172b4d, #1d4ed8);
            color: white;
            padding: 1rem clamp(1rem, 4vw, 3rem);
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 1rem;
            box-shadow: 0 3px 16px #172b4d33;
        }
        .brand { display: flex; align-items: center; gap: .75rem; }
        .brand-mark {
            width: 42px;
            height: 42px;
            border-radius: 12px;
            display: grid;
            place-items: center;
            background: #ffffff22;
            font-size: 1.25rem;
        }
        .user-menu { display: flex; align-items: center; gap: .75rem; }
        .user-name { font-weight: 600; }
        .logout-button {
            border: 1px solid #ffffff55;
            background: #ffffff18;
            color: white;
            padding: .55rem .85rem;
            border-radius: 8px;
            cursor: pointer;
        }
        .logout-button:hover { background: #ffffff28; }
        main { max-width: 1120px; margin: 2rem auto; padding: 0 1rem 3rem; }
        .welcome {
            background: white;
            border-radius: 16px;
            box-shadow: 0 8px 28px #172b4d12;
            padding: clamp(1.25rem, 4vw, 2.25rem);
            margin-bottom: 1.5rem;
            border-left: 5px solid #2563eb;
        }
        .welcome h1 { margin: 0 0 .5rem; font-size: clamp(1.55rem, 4vw, 2.25rem); }
        .welcome p { margin: 0; color: #526581; }
        .section-title { display: flex; align-items: end; justify-content: space-between; gap: 1rem; margin-bottom: 1rem; }
        .section-title h2 { margin: 0; }
        .section-title p { margin: 0; color: #667085; }
        .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(245px, 1fr)); gap: 1rem; }
        .card {
            background: white;
            border: 1px solid #e7edf5;
            border-radius: 14px;
            box-shadow: 0 6px 20px #172b4d0d;
            padding: 1.25rem;
            display: flex;
            flex-direction: column;
            min-height: 190px;
            transition: transform .15s ease, box-shadow .15s ease;
        }
        .card:hover { transform: translateY(-2px); box-shadow: 0 10px 26px #172b4d16; }
        .card h3 { margin: .4rem 0 .45rem; }
        .card p { color: #667085; line-height: 1.45; flex: 1; }
        .icon {
            width: 38px;
            height: 38px;
            border-radius: 10px;
            display: grid;
            place-items: center;
            background: #eaf2ff;
            color: #175cd3;
            font-weight: bold;
        }
        .card-links { display: flex; flex-wrap: wrap; gap: .55rem; margin-top: .85rem; }
        .card a {
            color: #175cd3;
            text-decoration: none;
            background: #eef5ff;
            border-radius: 7px;
            padding: .45rem .65rem;
            font-weight: 600;
            font-size: .92rem;
        }
        .card a:hover { background: #dbeafe; }
        .badge {
            display: inline-block;
            background: #dbeafe;
            color: #1e40af;
            border-radius: 999px;
            padding: .25rem .65rem;
            font-weight: 700;
        }
        .empty-note { color: #667085; font-size: .95rem; }
        @media (max-width: 620px) {
            header { align-items: flex-start; }
            .brand strong { max-width: 160px; }
            .user-name { display: none; }
            main { margin-top: 1.25rem; }
            .section-title { align-items: flex-start; flex-direction: column; }
        }
    </style>
</head>
<body>
<header>
    <div class="brand">
        <span class="brand-mark" aria-hidden="true">UR</span>
        <strong>University Resource System</strong>
    </div>
    <div class="user-menu">
        <span class="user-name"><c:out value="${user.fullName}"/></span>
        <form id="logoutForm" method="post" action="<c:url value='/api/Auth/Logout'/>" style="display:inline">
            <button class="logout-button" type="submit">Logout</button>
        </form>
    </div>
</header>

<main>
    <section class="welcome">
        <h1>Welcome, <c:out value="${user.fullName}"/></h1>
        <p>
            Role: <span class="badge"><c:out value="${role}"/></span>
            | Department: <c:out value="${user.department.name}"/>
        </p>
    </section>

    <%-- Shared functionality: add links here that every authenticated role may use. --%>
    <section>
        <div class="section-title">
            <h2>Available actions</h2>
            <p>Actions are shown according to your account role.</p>
        </div>
        <div class="grid">
            <article class="card">
                <div class="icon" aria-hidden="true">R</div>
                <h3>Browse resources</h3>
                <p>Search and view available university resources.</p>
                <div class="card-links">
                    <a href="<c:url value='/api/resources/search'/>">Open resource search API</a>
                </div>
            </article>

            <%-- STUDENT: add student-only reservation and history features here. --%>
            <c:if test="${isStudent}">
                <article class="card">
                    <div class="icon" aria-hidden="true">S</div>
                    <h3>Student tools</h3>
                    <p>Reserve resources and manage your own reservations.</p>
                    <div class="card-links">
                        <a href="<c:url value='/api/reservations/mine'/>">My reservations</a>
                    </div>
                </article>
            </c:if>

            <%-- FACULTY_MEMBER: add faculty research and teaching reservation tools here. --%>
            <c:if test="${isFacultyMember}">
                <article class="card">
                    <div class="icon" aria-hidden="true">F</div>
                    <h3>Faculty tools</h3>
                    <p>Manage research and teaching resource reservations.</p>
                    <div class="card-links">
                        <a href="<c:url value='/api/reservations/mine'/>">My reservations</a>
                    </div>
                </article>
            </c:if>

            <%-- LAB_ADMIN: add approval, maintenance and resource-management tools here. --%>
            <c:if test="${isLabAdmin}">
                <article class="card">
                    <div class="icon" aria-hidden="true">L</div>
                    <h3>Lab administration</h3>
                    <p>Review reservations, manage maintenance, and monitor resources.</p>
                    <div class="card-links">
                        <a href="<c:url value='/api/lab-admin/reservations'/>">Reservation requests</a>
                        <a href="<c:url value='/admin/resources'/>">Manage resources</a>
                    </div>
                </article>
            </c:if>

            <%-- SYSTEM_ADMIN: add user, reference-data and system-wide management tools here. --%>
            <c:if test="${isSystemAdmin}">
                <article class="card">
                    <div class="icon" aria-hidden="true">A</div>
                    <h3>System administration</h3>
                    <p>Manage users, faculties, departments, resources, and reservations.</p>
                    <div class="card-links">
                        <a href="<c:url value='/admin/reference/faculties'/>">Manage faculties</a>
                        <a href="<c:url value='/admin/reference/departments'/>">Manage departments</a>
                        <a href="<c:url value='/admin/resources'/>">Manage resources</a>
                    </div>
                </article>
            </c:if>
        </div>
    </section>
</main>
</body>
</html>
