package com.depenses.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Filtre qui intercepte TOUTES les requêtes.
 * Si l'utilisateur n'est pas connecté et tente d'accéder à une page protégée,
 * il est redirigé vers /login.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    // URLs accessibles sans être connecté
    private static final String[] URLS_PUBLIQUES = {
        "/login", "/register", "/assets/"
    };

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String ctx = req.getContextPath();
        String chemin = uri.substring(ctx.length());

        // Laisser passer les URLs publiques
        for (String pub : URLS_PUBLIQUES) {
            if (chemin.startsWith(pub)) {
                chain.doFilter(request, response);
                return;
            }
        }

        // Vérifier la session
        HttpSession session = req.getSession(false);
        boolean connecte = session != null && session.getAttribute("user") != null;

        if (!connecte) {
            resp.sendRedirect(ctx + "/login");
        } else {
            chain.doFilter(request, response);
        }
    }
}
