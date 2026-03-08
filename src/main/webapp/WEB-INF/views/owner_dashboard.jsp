<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <html>

        <head>
            <title>Owner Dashboard - Ballote</title>
        </head>

        <body style="font-family: sans-serif; margin: 2rem;">
            <h2>Welcome, ${user.email}! (Organization Owner)</h2>
            <a href="<%=request.getContextPath()%>/auth/logout">Logout</a>

            <hr />
            <h3>Your Organizations</h3>
            <ul>
                <c:forEach var="org" items="${ownedOrgs}">
                    <li>
                        <strong>${org.name}</strong> (ID: ${org.id})
                        <a href="<%=request.getContextPath()%>/manageOrg/${org.id}"
                            style="margin-left:10px; color:blue;">Manage Platform</a>
                    </li>
                </c:forEach>
                <c:if test="${empty ownedOrgs}">
                    <p>You haven't created any organizations yet.</p>
                </c:if>
            </ul>

            <hr />
            <h3>Create New Organization</h3>
            <form action="<%=request.getContextPath()%>/owner/dashboard" method="post"
                style="border: 1px solid #ccc; padding: 15px; width: 400px;">
                <input type="hidden" name="action" value="create">

                <label>Organization ID</label><br>
                <input type="number" name="orgId" placeholder="Unique ID (e.g. 101)" required
                    style="width: 100%;"><br><br>

                <label>Organization Name</label><br>
                <input type="text" name="name" placeholder="Org Name" required style="width: 100%;"><br><br>

                <label>Description (Optional)</label><br>
                <textarea name="description" rows="3" style="width: 100%;"></textarea><br><br>

                <button type="submit">Create Organization</button>
            </form>
        </body>

        </html>