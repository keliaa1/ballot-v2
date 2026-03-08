<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <html>

        <head>
            <title>Manage Organization: ${organization.name}</title>
            <script>
                var ws;
                function connect() {
                    var wsProtocol = window.location.protocol === "https:" ? "wss://" : "ws://";
                    var wsUrl = wsProtocol + window.location.host + "<%=request.getContextPath()%>/ws/voting/${organization.id}";
                    ws = new WebSocket(wsUrl);
                }
                window.onload = connect;

                function publishResults(eventId, title) {
                    if (ws && ws.readyState === WebSocket.OPEN) {
                        ws.send(JSON.stringify({
                            action: "RELEASE_RESULTS",
                            eventId: eventId,
                            title: title
                        }));
                        alert("Results for " + title + " have been released to all connected voters!");
                    } else {
                        alert("WebSocket connection is not open. Please refresh and try again.");
                    }
                }
            </script>
        </head>

        <body style="font-family: sans-serif; margin: 2rem;">
            <h2>Management Dashboard: ${organization.name} (ID: ${organization.id})</h2>
            <a href="<%=request.getContextPath()%>/dashboard">Back to Main Dashboard</a>
            &nbsp;|&nbsp;
            <a href="<%=request.getContextPath()%>/vote/org/${organization.id}">Go to Voting Page</a>

            <hr />
            <h3>Create a New Vote Event</h3>
            <form action="<%=request.getContextPath()%>/manageOrg" method="post"
                style="border: 1px solid #ccc; padding: 15px; width: 400px;">
                <input type="hidden" name="action" value="createVote">
                <input type="hidden" name="orgId" value="${organization.id}">

                <label>Title:</label><br>
                <input type="text" name="title" required style="width: 100%;"><br><br>

                <label>Description:</label><br>
                <textarea name="description" rows="3" style="width: 100%;"></textarea><br><br>

                <label>Type:</label><br>
                <select name="type" required style="width: 100%;">
                    <option value="SINGLE">Single Choice</option>
                    <option value="MULTI">Multiple Choice</option>
                    <option value="RANKED">Ranked Choice</option>
                </select><br><br>

                <label>Start Date:</label><br>
                <input type="datetime-local" name="startDate" style="width: 100%;"><br><br>

                <label>End Date:</label><br>
                <input type="datetime-local" name="endDate" style="width: 100%;"><br><br>

                <button type="submit">Create Vote Event</button>
            </form>

            <hr />
            <h3>Organization Members (${organization.members.size()})</h3>
            <ul>
                <c:forEach var="member" items="${organization.members}">
                    <li>${member.email} <c:if test="${member.id == organization.owner.id}"><b>(Owner)</b></c:if>
                    </li>
                </c:forEach>
            </ul>

            <hr />
            <h3>Existing Votes & Candidates</h3>
            <c:forEach var="voteEvent" items="${orgVotes}">
                <div style="border: 1px solid #007bff; margin-top: 20px; padding: 15px;">
                    <div style="display:flex; justify-content:space-between; align-items:center;">
                        <h4>${voteEvent.title} [${voteEvent.type}] <span
                                style="color:gray; font-size: 0.8em;">(${voteEvent.status})</span></h4>
                        <div>
                            <button onclick="publishResults(${voteEvent.id}, '${voteEvent.title}')"
                                style="background-color: #28a745; color:white; border:none; padding: 5px; cursor: pointer; margin-right: 5px;">Release
                                Results</button>
                            <form action="<%=request.getContextPath()%>/manageOrg" method="post"
                                style="display:inline;">
                                <input type="hidden" name="action" value="archiveVote">
                                <input type="hidden" name="orgId" value="${organization.id}">
                                <input type="hidden" name="eventId" value="${voteEvent.id}">
                                <button type="submit"
                                    style="background-color: orange; color:white; border:none; padding: 5px;">Archive</button>
                            </form>
                            <form action="<%=request.getContextPath()%>/manageOrg" method="post"
                                style="display:inline;">
                                <input type="hidden" name="action" value="deleteVote">
                                <input type="hidden" name="orgId" value="${organization.id}">
                                <input type="hidden" name="eventId" value="${voteEvent.id}">
                                <button type="submit"
                                    style="background-color: darkred; color:white; border:none; padding: 5px;">Delete</button>
                            </form>
                        </div>
                    </div>
                    <p>${voteEvent.description}</p>
                    <p style="font-size: 0.9em; color: #555;">
                        Start: ${voteEvent.startDate} | End: ${voteEvent.endDate}
                    </p>

                    <h5>Candidates (${voteEvent.candidates.size()})</h5>
                    <ul>
                        <c:forEach var="candidate" items="${voteEvent.candidates}">
                            <li style="margin-bottom: 5px;">
                                ${candidate.name}
                                <form action="<%=request.getContextPath()%>/manageOrg" method="post"
                                    style="display:inline;">
                                    <input type="hidden" name="action" value="removeCandidate">
                                    <input type="hidden" name="orgId" value="${organization.id}">
                                    <input type="hidden" name="candidateId" value="${candidate.id}">
                                    <button type="submit" style="color:red; margin-left:10px;">Remove</button>
                                </form>
                            </li>
                        </c:forEach>
                    </ul>

                    <form action="<%=request.getContextPath()%>/manageOrg" method="post"
                        style="margin-top: 10px; margin-bottom: 20px;">
                        <input type="hidden" name="action" value="addCandidate">
                        <input type="hidden" name="orgId" value="${organization.id}">
                        <input type="hidden" name="eventId" value="${voteEvent.id}">
                        <input type="text" name="candidateName" placeholder="New Candidate Name" required>
                        <button type="submit">Add Candidate</button>
                    </form>

                    <div
                        style="display: flex; justify-content: space-between; background-color: #f9f9f9; padding: 10px;">
                        <div style="width: 45%;">
                            <h5 style="color: green;">Who Voted (${votersMap[voteEvent.id].size()})</h5>
                            <ul>
                                <c:forEach var="record" items="${votersMap[voteEvent.id]}">
                                    <li>${record.user.email} <i>(at ${record.timestamp})</i></li>
                                </c:forEach>
                            </ul>
                        </div>
                        <div style="width: 45%;">
                            <h5 style="color: darkred;">Who Didn't Vote (${nonVotersMap[voteEvent.id].size()})</h5>
                            <ul>
                                <c:forEach var="nonVoter" items="${nonVotersMap[voteEvent.id]}">
                                    <li>${nonVoter.email}</li>
                                </c:forEach>
                            </ul>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </body>

        </html>