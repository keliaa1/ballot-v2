package org.example.ballote.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.ballote.dao.VoteDao;
import org.example.ballote.model.User;
import org.example.ballote.model.VoteEvent;

import java.io.IOException;
import java.util.List;

@WebServlet("/vote/*")
public class VotingServlet extends HttpServlet {
    private VoteDao voteDao = new VoteDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        String pathInfo = req.getPathInfo();
        if (pathInfo != null && pathInfo.startsWith("/org/")) {
            Long orgId = Long.parseLong(pathInfo.substring(5));
            List<VoteEvent> activeVotes = voteDao.getActiveVotesForOrganization(orgId);

            java.util.Map<Long, Boolean> userVotedMap = new java.util.HashMap<>();
            for (VoteEvent ev : activeVotes) {
                userVotedMap.put(ev.getId(), voteDao.hasUserVoted(ev.getId(), user.getId()));
            }

            // Assume orgDao is available. If not, we have to inject or instantiate it.
            // Better to instantiate an OrganizationDao inline just to check ownership securely.
            org.example.ballote.dao.OrganizationDao orgDao = new org.example.ballote.dao.OrganizationDao();
            org.example.ballote.model.Organization org = orgDao.getOrganization(orgId);
            boolean isOwner = (org != null && org.getOwner().getId().equals(user.getId()));

            req.setAttribute("activeVotes", activeVotes);
            req.setAttribute("userVotedMap", userVotedMap);
            req.setAttribute("orgId", orgId);
            req.setAttribute("isOwner", isOwner);
            req.getRequestDispatcher("/WEB-INF/views/vote.jsp").forward(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String action = req.getParameter("action");
        if ("cast".equals(action)) {
            Long eventId = Long.parseLong(req.getParameter("eventId"));
            Long candidateId = req.getParameter("candidateId") != null ? Long.parseLong(req.getParameter("candidateId")) : null;

            VoteEvent event = voteDao.getVoteEvent(eventId);
            if(event == null || "DELETED".equals(event.getStatus()) || "ARCHIVED".equals(event.getStatus())) {
                 resp.sendError(HttpServletResponse.SC_FORBIDDEN, "This vote is unavailable.");
                 return;
            }

            java.util.Date now = new java.util.Date();
            if(event.getEndDate() != null && now.after(event.getEndDate())) {
                 resp.sendRedirect(req.getContextPath() + "/vote/org/" + event.getOrganization().getId() + "?error=deadline_passed");
                 return;
            }
            if(event.getStartDate() != null && now.before(event.getStartDate())) {
                 resp.sendRedirect(req.getContextPath() + "/vote/org/" + event.getOrganization().getId() + "?error=not_started");
                 return;
            }

            boolean success = voteDao.castVote(eventId, user.getId(), candidateId);
            if (success && candidateId != null) {
                Long newCount = voteDao.getCandidateVoteCount(candidateId);
                VoteEvent e = voteDao.getVoteEvent(eventId);
                VotingWebSocketEndpoint.broadcastVoteUpdate(event.getOrganization().getId().toString(), candidateId, newCount);
            }
            resp.sendRedirect(req.getHeader("Referer")); // Redirect back
        }
    }
}
