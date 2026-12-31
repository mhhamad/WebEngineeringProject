<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sign in</title>
    <style>
        body { font-family: Arial, sans-serif; background: #f4f6f8; display: grid; place-items: center; min-height: 100vh; margin: 0; }
        main { background: white; padding: 2rem; border-radius: 8px; box-shadow: 0 3px 18px #0001; width: min(380px, calc(100% - 2rem)); }
        label { display: block; margin-top: 1rem; }
        input, button { box-sizing: border-box; width: 100%; padding: .7rem; margin-top: .35rem; }
        button { border: 0; background: #175cd3; color: white; cursor: pointer; }
        #message { min-height: 1.2rem; color: #b42318; margin-top: 1rem; }
    </style>
</head>
<body>
<main>
    <h1>Sign in</h1>
    <form id="loginForm">
        <label>Email
            <input type="email" name="email" required autocomplete="email">
        </label>
        <label>Password
            <input type="password" name="password" required autocomplete="current-password">
        </label>
        <button type="submit">Sign in</button>
    </form>
    <p id="message" role="status"></p>
    <p>No account? <a href="<%= request.getContextPath() %>/signup">Sign up</a></p>
</main>
<script>
    document.getElementById("loginForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const message = document.getElementById("message");
        message.textContent = "";

        const form = new FormData(event.currentTarget);
        const response = await fetch("<%= request.getContextPath() %>/api/Auth/signin", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            credentials: "same-origin",
            body: JSON.stringify({
                email: form.get("email"),
                password: form.get("password")
            })
        });

        if (response.ok) {
            message.style.color = "#067647";
            message.textContent = "Signed in successfully.";
            window.location.href = "<%= request.getContextPath() %>/home";
            return;
        }

        message.textContent = "Sign in failed. Check your email and password.";
    });
</script>
</body>
</html>
