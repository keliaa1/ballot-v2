<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <html>

        <head>
            <title>Dashboard - Ballote</title>
        </head>

        <body style="font-family: sans-serif; margin: 2rem;">
            <h2>Welcome, ${user.email}!</h2>
            <a href="<%=request.getContextPath()%>/auth/logout">Logout</a>

            <hr />
            <h3>Your Organizations</h3>
            <ul>
                <c:forEach var="org" items="${organizations}">
                    <li>
                        <strong>${org.name}</strong> (ID: ${org.id})
                        <a href="<%=request.getContextPath()%>/vote/org/${org.id}">View Votes</a>
                    </li>
                </c:forEach>
                <c:if test="${empty organizations}">
                    <p>You haven't joined any organizations yet.</p>
                </c:if>
            </ul>

            <hr />
            <h3>Create Organization</h3>
            <form action="<%=request.getContextPath()%>/dashboard" method="post">
                <input type="hidden" name="action" value="create">
                <input type="number" name="orgId" placeholder="Org ID" required>
                <input type="text" name="name" placeholder="Org Name" required>
                <button type="submit">Create</button>
            </form>

            <hr />
            <h3>Join Organization</h3>
            <form action="<%=request.getContextPath()%>/dashboard" method="post">
                <input type="hidden" name="action" value="join">
                <input type="number" name="orgId" placeholder="Org ID" required>
                <button type="submit">Join</button>
            </form>
        </body>

        </html>