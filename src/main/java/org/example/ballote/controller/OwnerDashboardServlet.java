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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/owner/dashboard")
public class OwnerDashboardServlet extends HttpServlet {
    private OrganizationDao orgDao = new OrganizationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        String roleIntent = (String) req.getSession().getAttribute("roleIntent");

        if (user == null || !"owner".equals(roleIntent)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        // Fetch all organizations owned by the user
        // We need a specific DAO method for getOwnedOrganizations (or we filter list)
        List<Organization> allOrgs = orgDao.getOrganizationsForUser(user.getId());
        List<Organization> ownedOrgs = new ArrayList<>();
        for (Organization o : allOrgs) {
            if (o.getOwner().getId().equals(user.getId()) && !o.isDeleted()) {
                ownedOrgs.add(o);
            }
        }

        req.setAttribute("ownedOrgs", ownedOrgs);
        req.getRequestDispatcher("/WEB-INF/views/owner_dashboard.jsp").forward(req, resp);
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
            String description = req.getParameter("description");

            // Note: need to update orgDao.createOrganization to take description & logoUrl if necessary.
            // Using standard method for now, we can add a setter.
            Organization org = orgDao.createOrganization(orgId, name, user.getId());
            if (org != null && description != null) {
                // Should ideally update DAO signature. Assuming we do this later or here:
                // org.setDescription(description);
                // orgDao.updateOrganization(org);
            }
            resp.sendRedirect(req.getContextPath() + "/manageOrg/" + orgId);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/owner/dashboard");
    }
}
