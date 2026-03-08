<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <html>

    <head>
        <title>Sign Up - Ballote</title>
    </head>

    <body style="font-family: sans-serif; margin: 2rem;">
        <h2>Sign Up for Ballote</h2>
        <% if (request.getAttribute("error") !=null) { %>
            <p style="color:red">
                <%= request.getAttribute("error") %>
            </p>
            <% } %>
                <form action="<%=request.getContextPath()%>/auth/signup" method="post">
                    <label>Email:</label>
                    <input type="email" name="email" required><br><br>
                    <label>Password:</label>
                    <input type="password" name="password" required><br><br>

                    <label>What do you want to do today?</label><br>
                    <select name="actionIntent" required style="width: 200px; margin-bottom: 10px;">
                        <option value="voter">Vote in an Organization</option>
                        <option value="owner">Create/Manage an Organization</option>
                    </select><br><br>

                    <button type="submit">Sign Up</button>
                </form>
                <p>Already have an account? <a href="<%=request.getContextPath()%>/auth/login">Login</a></p>
    </body>

    </html>