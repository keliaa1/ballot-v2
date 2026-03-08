<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <html>

        <head>
            <title>Voting - Ballote</title>
            <script>
                var ws;
                function connect() {
                    var orgId = document.getElementById("orgId").value;
                    // The context path
                    var wsProtocol = window.location.protocol === "https:" ? "wss://" : "ws://";
                    var wsUrl = wsProtocol + window.location.host + "<%=request.getContextPath()%>/ws/voting/" + orgId;

                    ws = new WebSocket(wsUrl);

                    ws.onmessage = function (event) {
                        var message = JSON.parse(event.data);
                        if (message.type === 'VOTE_UPDATE') {
                            var countEl = document.getElementById('count-' + message.candidateId);
                            if (countEl) {
                                countEl.innerText = message.count;
                            }
                        } else if (message.type === 'RESULTS_RELEASED') {
                            alert("Results for vote event: " + message.title + " have been released!");
                        }
                    };
                }
                window.onload = connect;
            </script>
        </head>

        <body style="font-family: sans-serif; margin: 2rem;">
            <input type="hidden" id="orgId" value="${orgId}">
            <h2>Active Votes for Organization #${orgId}</h2>
            <a href="<%=request.getContextPath()%>/dashboard">Back to Dashboard</a>

            <c:if test="${empty activeVotes}">
                <p>No active votes right now.</p>
            </c:if>

            <c:if test="${param.error == 'deadline_passed'}">
                <p style="color:red; font-weight:bold;">Sorry, the deadline for this vote has already passed!</p>
            </c:if>
            <c:if test="${param.error == 'not_started'}">
                <p style="color:red; font-weight:bold;">This vote hasn't started yet.</p>
            </c:if>

            <c:forEach var="voteEvent" items="${activeVotes}">
                <c:if test="${voteEvent.status == 'ACTIVE'}">
                    <div style="border: 1px solid #ccc; margin-top: 20px; padding: 15px;">
                        <h3>${voteEvent.title}</h3>
                        <p>${voteEvent.description}</p>
                        <p style="font-size: 0.9em; color: green;">
                            <strong>Timeline:</strong> ${voteEvent.startDate} to ${voteEvent.endDate}
                        </p>
                        <form action="<%=request.getContextPath()%>/vote/" method="post">
                            <input type="hidden" name="action" value="cast">
                            <input type="hidden" name="eventId" value="${voteEvent.id}">
                            <ul>
                                <c:forEach var="candidate" items="${voteEvent.candidates}">
                                    <li style="margin-bottom: 5px;">
                                        <c:if test="${!userVotedMap[voteEvent.id]}">
                                            <input type="radio" name="candidateId" value="${candidate.id}" required>
                                        </c:if>
                                        <strong>${candidate.name}</strong>
                                        <c:if test="${isOwner}">
                                            &nbsp; (Live Votes: <span id="count-${candidate.id}"
                                                style="color: blue; font-weight: bold;">0</span>)
                                        </c:if>
                                    </li>
                                </c:forEach>
                            </ul>

                            <c:choose>
                                <c:when test="${userVotedMap[voteEvent.id]}">
                                    <p style="color: blue; font-weight: bold; margin: 15px 0;">
                                        Thank you for voting. Please wait for your admin to release the results.
                                    </p>
                                </c:when>
                                <c:otherwise>
                                    <button type="submit">Cast Vote</button>
                                </c:otherwise>
                            </c:choose>
                        </form>
                        <c:if test="${isOwner}">
                            <button onclick="publishResults(${voteEvent.id}, '${voteEvent.title}')">Release Results
                                (Admin)</button>
                        </c:if>
                    </div>
                </c:if>
            </c:forEach>

            <script>
                function publishResults(eventId, title) {
                    if (ws && ws.readyState === WebSocket.OPEN) {
                        ws.send(JSON.stringify({
                            action: "RELEASE_RESULTS",
                            eventId: eventId,
                            title: title
                        }));
                    }
                }
            </script>
        </body>

        </html>