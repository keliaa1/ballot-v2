package org.example.ballote.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.ballote.dao.UserDao;
import org.example.ballote.model.User;

import java.io.IOException;

@WebServlet("/auth/*")
public class AuthServlet extends HttpServlet {
    private UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if ("/login".equals(pathInfo)) {
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        } else if ("/signup".equals(pathInfo)) {
            req.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(req, resp);
        } else if ("/logout".equals(pathInfo)) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/auth/login");
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String actionIntent = req.getParameter("actionIntent");

        if ("/login".equals(pathInfo)) {
            User user = userDao.authenticateUser(email, password);
            if (user != null) {
                req.getSession().setAttribute("user", user);
                req.getSession().setAttribute("roleIntent", actionIntent);
                if ("owner".equals(actionIntent)) {
                    resp.sendRedirect(req.getContextPath() + "/owner/dashboard");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/voter/dashboard");
                }
            } else {
                req.setAttribute("error", "Invalid email or password");
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            }
        } else if ("/signup".equals(pathInfo)) {
            User user = userDao.registerUser(email, password);
            if (user != null) {
                req.getSession().setAttribute("user", user);
                req.getSession().setAttribute("roleIntent", actionIntent);
                if ("owner".equals(actionIntent)) {
                    resp.sendRedirect(req.getContextPath() + "/owner/dashboard");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/voter/dashboard");
                }
            } else {
                req.setAttribute("error", "Registration failed");
                req.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(req, resp);
            }
        }
    }
}
