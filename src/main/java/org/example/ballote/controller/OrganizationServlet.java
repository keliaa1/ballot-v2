package org.example.ballote.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.ballote.dao.OrganizationDao;
import org.example.ballote.model.Organization;
import org.example.ballote.model.User;

import java.io.IOException;
import java.util.List;

@WebServlet("/dashboard")
public class OrganizationServlet extends HttpServlet {
    private OrganizationDao orgDao = new OrganizationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        List<Organization> orgs = orgDao.getOrganizationsForUser(user.getId());
        req.setAttribute("organizations", orgs);
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String action = req.getParameter("action");
        if ("create".equals(action)) {
            Long orgId = Long.parseLong(req.getParameter("orgId"));
            String name = req.getParameter("name");
            orgDao.createOrganization(orgId, name, user.getId());
            resp.sendRedirect(req.getContextPath() + "/manageOrg/" + orgId);
            return;
        } else if ("join".equals(action)) {
            Long orgId = Long.parseLong(req.getParameter("orgId"));
            orgDao.joinOrganization(orgId, user.getId());
            resp.sendRedirect(req.getContextPath() + "/vote/org/" + orgId);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }
}
