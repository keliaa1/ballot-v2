<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <html>

        <head>
            <title>Admin Dashboard - Ballote</title>
        </head>

        <body style="font-family: sans-serif; margin: 2rem;">
            <h2>Admin Dashboard</h2>
            <a href="<%=request.getContextPath()%>/dashboard">Back to User Dashboard</a>

            <hr />
            <h3>System Statistics</h3>
            <ul>
                <li>Total Users: <strong>${stats['totalUsers']}</strong></li>
                <li>Total Organizations: <strong>${stats['totalOrganizations']}</strong></li>
                <li>Total Vote Events: <strong>${stats['totalVoteEvents']}</strong></li>
                <li>Total Votes Cast: <strong>${stats['totalVotesCast']}</strong></li>
            </ul>
        </body>

        </html>
