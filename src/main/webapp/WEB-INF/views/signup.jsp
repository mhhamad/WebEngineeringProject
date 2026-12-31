<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sign up</title>
    <style>
        body { font-family: Arial, sans-serif; background: #f4f6f8; display: grid; place-items: center; min-height: 100vh; margin: 0; }
        main { background: white; padding: 2rem; border-radius: 8px; box-shadow: 0 3px 18px #0001; width: min(440px, calc(100% - 2rem)); }
        label { display: block; margin-top: .8rem; }
        input, select, button { box-sizing: border-box; width: 100%; padding: .7rem; margin-top: .35rem; }
        button { border: 0; background: #175cd3; color: white; cursor: pointer; }
        #message { min-height: 1.2rem; color: #b42318; margin-top: 1rem; }
    </style>
</head>
<body>
<main>
    <h1>Sign up</h1>
    <form id="signupForm">
        <label>Full name
            <input type="text" name="name" required autocomplete="name">
        </label>
        <label>Email
            <input type="email" name="email" required autocomplete="email">
        </label>
        <label>University ID
            <input type="number" name="University_Id" required>
        </label>
        <label>User type
            <select name="role" required>
                <option value="">Select user type</option>
                <option value="STUDENT">Student</option>
                <option value="FACULTY_MEMBER">Faculty member</option>
            </select>
        </label>
        <label>Faculty
            <select id="faculty" required>
                <option value="">Select a faculty</option>
            </select>
        </label>
        <label>Department
            <select name="Department_Id" id="department" required>
                <option value="">Select a department</option>
            </select>
        </label>
        <label>Password
            <input type="password" name="password" required minlength="6" autocomplete="new-password">
        </label>
        <button type="submit">Create account</button>
    </form>
    <p id="message" role="status"></p>
    <p>Already have an account? <a href="<%= request.getContextPath() %>/login">Sign in</a></p>
</main>
<script>
    const contextPath = "<%= request.getContextPath() %>";
    const facultySelect = document.getElementById("faculty");
    const departmentSelect = document.getElementById("department");

    async function loadFaculties() {
        const response = await fetch(contextPath + "/api/faculties");
        const faculties = await response.json();
        faculties.forEach((faculty) => {
            facultySelect.add(new Option(faculty.name, faculty.id));
        });
    }

    facultySelect.addEventListener("change", async () => {
        departmentSelect.replaceChildren(new Option("Select a department", ""));
        if (!facultySelect.value) return;

        const response = await fetch(contextPath + "/api/faculties/" + facultySelect.value + "/departments");
        const departments = await response.json();
        departments.forEach((department) => {
            departmentSelect.add(new Option(department.name, department.id));
        });
    });

    document.getElementById("signupForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const message = document.getElementById("message");
        message.textContent = "";

        const form = new FormData(event.currentTarget);
        const response = await fetch(contextPath + "/api/Auth/signup", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            credentials: "same-origin",
            body: JSON.stringify({
                name: form.get("name"),
                email: form.get("email"),
                password: form.get("password"),
                Department_Id: Number(form.get("Department_Id")),
                University_Id: Number(form.get("University_Id")),
                role: form.get("role")
            })
        });

        if (response.ok) {
            message.style.color = "#067647";
            message.textContent = "Account created. Redirecting to homepage...";
            setTimeout(() => window.location.href = contextPath + "/home", 800);
            return;
        }

        message.textContent = "Could not create account. Check the details and try again.";
    });

    loadFaculties();
</script>
</body>
</html>
