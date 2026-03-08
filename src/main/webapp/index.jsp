<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <html>

    <head>
        <title>Welcome to Ballote</title>
        <style>
            body {
                font-family: sans-serif;
                margin: 0;
                padding: 0;
                background-color: #f4f4f9;
                display: flex;
                flex-direction: column;
                align-items: center;
                justify-content: center;
                height: 100vh;
            }

            h1 {
                color: #333;
            }

            p {
                color: #666;
                margin-bottom: 2rem;
            }

            .btn {
                display: inline-block;
                padding: 10px 20px;
                margin: 0 10px;
                background-color: #007bff;
                color: white;
                text-decoration: none;
                border-radius: 5px;
                font-weight: bold;
            }

            .btn-outline {
                background-color: transparent;
                border: 2px solid #007bff;
                color: #007bff;
            }

            .btn:hover {
                background-color: #0056b3;
                color: white;
            }

            .btn-outline:hover {
                background-color: #007bff;
                color: white;
            }
        </style>
    </head>

    <body>
        <h1>Welcome to Ballote Voting System</h1>
        <p>Secure, real-time, multi-portal voting for your organizations.</p>

        <div>
            <a href="<%=request.getContextPath()%>/auth/login" class="btn">Login</a>
            <a href="<%=request.getContextPath()%>/auth/signup" class="btn btn-outline">Sign Up</a>
        </div>

        <div style="margin-top: 30px; font-size: 0.9em; color: #888;">
            <p>If you meant to access the application, please use the buttons above.<br>
                <em>Note: Direct access to .jsp files is restricted in this MVC architecture.</em>
            </p>
        </div>
    </body>

    </html>
