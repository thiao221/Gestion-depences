package com.depenses.servlet;

import com.depenses.exception.ValidationException;
import com.depenses.model.Utilisateur;
import com.depenses.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet({"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String uri = req.getServletPath();

        if ("/logout".equals(uri)) {
            HttpSession session = req.getSession(false);
            if (session != null) session.invalidate();
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Déjà connecté ? → rediriger vers le dashboard
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        String vue = "/login".equals(uri) ? "/WEB-INF/views/auth/login.jsp"
                                          : "/WEB-INF/views/auth/register.jsp";
        req.getRequestDispatcher(vue).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String uri = req.getServletPath();

        if ("/login".equals(uri)) {
            gererConnexion(req, resp);
        } else if ("/register".equals(uri)) {
            gererInscription(req, resp);
        }
    }

    private void gererConnexion(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String email = req.getParameter("email");
        String mdp   = req.getParameter("motDePasse");

        try {
            Utilisateur user = authService.connecter(email, mdp);

            // Créer la session
            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);
            session.setMaxInactiveInterval(30 * 60); // 30 min

            resp.sendRedirect(req.getContextPath() + "/dashboard");

        } catch (ValidationException e) {
            req.setAttribute("erreur", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        }
    }

    private void gererInscription(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String email       = req.getParameter("email");
        String mdp         = req.getParameter("motDePasse");
        String nomAffichage = req.getParameter("nomAffichage");

        try {
            Utilisateur user = authService.inscrire(email, mdp, nomAffichage);

            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);
            session.setMaxInactiveInterval(30 * 60);

            // Rediriger vers le dashboard avec message de bienvenue
            resp.sendRedirect(req.getContextPath() + "/dashboard?nouveau=1");

        } catch (ValidationException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("email", email);
            req.setAttribute("nomAffichage", nomAffichage);
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
        }
    }
}
