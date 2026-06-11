package com.depenses.servlet;

import com.depenses.exception.AccesInterditException;
import com.depenses.exception.ValidationException;
import com.depenses.model.Utilisateur;
import com.depenses.service.CategorieService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/categories/*")
public class CategorieServlet extends HttpServlet {

    private final CategorieService categorieService = new CategorieService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Utilisateur user = (Utilisateur) req.getSession().getAttribute("user");
        req.setAttribute("categories", categorieService.lister(user.getId()));
        req.getRequestDispatcher("/WEB-INF/views/categories/liste.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Utilisateur user = (Utilisateur) req.getSession().getAttribute("user");
        String pathInfo = req.getPathInfo();

        try {
            if ("/ajouter".equals(pathInfo)) {
                String nom     = req.getParameter("nom");
                String couleur = req.getParameter("couleur");
                categorieService.ajouter(user.getId(), nom, couleur);
                req.getSession().setAttribute("successFlash", "Catégorie ajoutée.");

            } else if (pathInfo != null && pathInfo.startsWith("/modifier/")) {
                Long id    = Long.parseLong(pathInfo.substring("/modifier/".length()));
                String nom = req.getParameter("nom");
                String col = req.getParameter("couleur");
                categorieService.renommer(id, user.getId(), nom, col);
                req.getSession().setAttribute("successFlash", "Catégorie modifiée.");

            } else if (pathInfo != null && pathInfo.startsWith("/supprimer/")) {
                Long id = Long.parseLong(pathInfo.substring("/supprimer/".length()));
                categorieService.supprimer(id, user.getId());
                req.getSession().setAttribute("successFlash", "Catégorie supprimée.");
            }

        } catch (ValidationException | AccesInterditException e) {
            req.getSession().setAttribute("erreurFlash", e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/categories");
    }
}
