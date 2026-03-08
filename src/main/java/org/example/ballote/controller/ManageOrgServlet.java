package org.example.ballote.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.ballote.dao.OrganizationDao;
import org.example.ballote.dao.VoteDao;
import org.example.ballote.model.Organization;
import org.example.ballote.model.User;
import org.example.ballote.model.VoteEvent;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.example.ballote.model.VoteRecord;

@WebServlet("/manageOrg/*")
public class ManageOrgServlet extends HttpServlet {
    private OrganizationDao orgDao = new OrganizationDao();
    private VoteDao voteDao = new VoteDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        String pathInfo = req.getPathInfo();
        if (pathInfo != null && pathInfo.length() > 1) {
            Long orgId = Long.parseLong(pathInfo.substring(1));
            Organization org = orgDao.getOrganization(orgId);

            System.out.println("Debug ManageOrgServlet GET. PathInfo orgId: " + orgId);
            System.out.println("Debug org: " + (org != null ? "Found" : "NULL"));

            if (org != null) {
                System.out.println("Debug org owner id: " + (org.getOwner() != null ? org.getOwner().getId() : "owner is null"));
                System.out.println("Debug user id session: " + user.getId());
            }

            // Access validation: Only allow if the user is the owner
            if (org == null || !org.getOwner().getId().equals(user.getId())) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Only the owner can manage this organization.");
                return;
            }

            List<VoteEvent> orgVotes = voteDao.getActiveVotesForOrganization(orgId);

            // Generate analytics for each vote event
            Map<Long, List<VoteRecord>> votersMap = new HashMap<>();
            Map<Long, List<User>> nonVotersMap = new HashMap<>();
            for(VoteEvent event : orgVotes) {
                votersMap.put(event.getId(), voteDao.getVoteRecordsForEvent(event.getId()));
                nonVotersMap.put(event.getId(), voteDao.getNonVotersForEvent(event.getId(), orgId));
            }

            req.setAttribute("organization", org);
            req.setAttribute("orgVotes", orgVotes);
            req.setAttribute("votersMap", votersMap);
            req.setAttribute("nonVotersMap", nonVotersMap);
            req.getRequestDispatcher("/WEB-INF/views/manageOrg.jsp").forward(req, resp);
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
        Long orgId = Long.parseLong(req.getParameter("orgId"));

        Organization org = orgDao.getOrganization(orgId);

        System.out.println("Debug ManageOrgServlet POST. orgId: " + orgId);
        System.out.println("Debug POST org: " + (org != null ? "Found" : "NULL"));
        if (org != null) {
            System.out.println("Debug POST org owner id: " + (org.getOwner() != null ? org.getOwner().getId() : "owner is null"));
            System.out.println("Debug POST user id session: " + user.getId());
        }

        if (org == null || !org.getOwner().getId().equals(user.getId())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Only the owner can perform these actions.");
            return;
        }

        if ("createVote".equals(action)) {
            String title = req.getParameter("title");
            String description = req.getParameter("description");
            String type = req.getParameter("type");

            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
            Date startDate = null;
            Date endDate = null;
            try {
                if (req.getParameter("startDate") != null && !req.getParameter("startDate").isEmpty()) {
                    startDate = format.parse(req.getParameter("startDate"));
                }
                if (req.getParameter("endDate") != null && !req.getParameter("endDate").isEmpty()) {
                    endDate = format.parse(req.getParameter("endDate"));
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }

            voteDao.createVoteEvent(orgId, title, description, type, startDate, endDate);
        } else if ("addCandidate".equals(action)) {
            Long eventId = Long.parseLong(req.getParameter("eventId"));
            String candidateName = req.getParameter("candidateName");
            voteDao.addCandidate(eventId, candidateName);
        } else if ("removeCandidate".equals(action)) {
            Long candidateId = Long.parseLong(req.getParameter("candidateId"));
            voteDao.removeCandidate(candidateId);
        } else if ("archiveVote".equals(action)) {
            Long eventId = Long.parseLong(req.getParameter("eventId"));
            VoteEvent event = voteDao.getVoteEvent(eventId);
            if(event != null && event.getOrganization().getId().equals(orgId)){
                event.setStatus("ARCHIVED");
                voteDao.updateVoteEvent(event);
            }
        } else if ("deleteVote".equals(action)) {
            Long eventId = Long.parseLong(req.getParameter("eventId"));
            VoteEvent event = voteDao.getVoteEvent(eventId);
            if(event != null && event.getOrganization().getId().equals(orgId)){
                event.setStatus("DELETED");
                voteDao.updateVoteEvent(event);
            }
        }

        resp.sendRedirect(req.getContextPath() + "/manageOrg/" + orgId);
    }
}
