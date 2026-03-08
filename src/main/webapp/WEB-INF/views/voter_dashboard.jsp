<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <html>

        <head>
            <title>Voter Dashboard - Ballote</title>
        </head>

        <body style="font-family: sans-serif; margin: 2rem;">
            <h2>Welcome, ${user.email}! (Voter Portal)</h2>
            <a href="<%=request.getContextPath()%>/auth/logout">Logout</a>

            <hr />
            <h3>Organizations You've Joined</h3>
            <ul>
                <c:forEach var="org" items="${organizations}">
                    <li>
                        <strong>${org.name}</strong>
                        <a href="<%=request.getContextPath()%>/vote/org/${org.id}"
                            style="margin-left:10px; color:green;">Enter Voting Booth</a>
                    </li>
                </c:forEach>
                <c:if test="${empty organizations}">
                    <p>You haven't joined any organizations yet.</p>
                </c:if>
            </ul>

            <hr />
            <h3>Join an Organization</h3>
            <form action="<%=request.getContextPath()%>/voter/dashboard" method="post"
                style="border: 1px solid #ccc; padding: 15px; width: 400px;">
                <input type="hidden" name="action" value="join">
                <label>Organization ID</label><br>
                <input type="number" name="orgId" placeholder="Ask your Owner for the ID" required
                    style="width: 100%;"><br><br>
                <button type="submit">Join</button>
            </form>
        </body>

        </html>