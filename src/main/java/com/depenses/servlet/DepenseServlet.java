package com.depenses.servlet;

import com.depenses.exception.AccesInterditException;
import com.depenses.exception.ValidationException;
import com.depenses.model.Categorie;
import com.depenses.model.Depense;
import com.depenses.model.Utilisateur;
import com.depenses.service.CategorieService;
import com.depenses.service.DepenseService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/depenses/*")
public class DepenseServlet extends HttpServlet {

    private final DepenseService  depenseService  = new DepenseService();
    private final CategorieService categorieService = new CategorieService();
    private static final int PAGE_SIZE = 10;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Utilisateur user = (Utilisateur) req.getSession().getAttribute("user");
        String pathInfo = req.getPathInfo(); // null, /ajouter, /modifier, /supprimer

        if (pathInfo == null || "/".equals(pathInfo)) {
            afficherListe(req, resp, user);
        } else if ("/ajouter".equals(pathInfo)) {
            afficherFormulaireAjout(req, resp, user);
        } else if (pathInfo.startsWith("/modifier/")) {
            afficherFormulaireModification(req, resp, user, pathInfo);
        } else if (pathInfo.startsWith("/supprimer/")) {
            supprimer(req, resp, user, pathInfo);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Utilisateur user = (Utilisateur) req.getSession().getAttribute("user");
        String pathInfo = req.getPathInfo();

        if ("/ajouter".equals(pathInfo)) {
            traiterAjout(req, resp, user);
        } else if (pathInfo != null && pathInfo.startsWith("/modifier/")) {
            traiterModification(req, resp, user, pathInfo);
        }
    }

    private void afficherListe(HttpServletRequest req, HttpServletResponse resp,
                                 Utilisateur user) throws ServletException, IOException {
        int page = parseIntOrDefault(req.getParameter("page"), 1);
        Long categorieId  = parseLongOrNull(req.getParameter("categorie"));
        String motCle     = req.getParameter("q");
        String tri        = req.getParameter("tri");
        String dateDebutS = req.getParameter("debut");
        String dateFinS   = req.getParameter("fin");
        String mminS      = req.getParameter("mmin");
        String mmaxS      = req.getParameter("mmax");

        LocalDate dateDebut = dateDebutS != null && !dateDebutS.isBlank() ? LocalDate.parse(dateDebutS) : null;
        LocalDate dateFin   = dateFinS   != null && !dateFinS.isBlank()   ? LocalDate.parse(dateFinS)   : null;
        Double montantMin   = mminS != null && !mminS.isBlank() ? Double.parseDouble(mminS) : null;
        Double montantMax   = mmaxS != null && !mmaxS.isBlank() ? Double.parseDouble(mmaxS) : null;

        List<Depense> depenses = depenseService.lister(
            user.getId(), categorieId, dateDebut, dateFin,
            montantMin, montantMax, motCle, tri, page, PAGE_SIZE);

        long total = depenseService.compter(user.getId(), categorieId, dateDebut, dateFin, motCle);
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);

        List<Categorie> categories = categorieService.lister(user.getId());

        req.setAttribute("depenses",   depenses);
        req.setAttribute("categories", categories);
        req.setAttribute("page",       page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("total",      total);
        req.getRequestDispatcher("/WEB-INF/views/depenses/liste.jsp").forward(req, resp);
    }

    private void afficherFormulaireAjout(HttpServletRequest req, HttpServletResponse resp,
                                          Utilisateur user) throws ServletException, IOException {
        req.setAttribute("categories", categorieService.lister(user.getId()));
        req.setAttribute("today", LocalDate.now().toString());
        req.getRequestDispatcher("/WEB-INF/views/depenses/formulaire.jsp").forward(req, resp);
    }

    private void afficherFormulaireModification(HttpServletRequest req, HttpServletResponse resp,
                                                  Utilisateur user, String pathInfo)
            throws ServletException, IOException {
        try {
            Long id = Long.parseLong(pathInfo.substring("/modifier/".length()));
            Depense d = depenseService.trouverParId(id, user.getId());
            req.setAttribute("depense",    d);
            req.setAttribute("categories", categorieService.lister(user.getId()));
            req.getRequestDispatcher("/WEB-INF/views/depenses/formulaire.jsp").forward(req, resp);
        } catch (ValidationException | AccesInterditException e) {
            req.getSession().setAttribute("erreurFlash", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/depenses");
        }
    }

    private void traiterAjout(HttpServletRequest req, HttpServletResponse resp,
                                Utilisateur user) throws IOException, ServletException {
        try {
            double montant      = Double.parseDouble(req.getParameter("montant"));
            LocalDate date      = LocalDate.parse(req.getParameter("date"));
            String description  = req.getParameter("description");
            Long categorieId    = Long.parseLong(req.getParameter("categorieId"));
            String lieu         = req.getParameter("lieu");
            String moyen        = req.getParameter("moyenPaiement");

            depenseService.ajouter(user.getId(), montant, date, description, categorieId, lieu, moyen);
            req.getSession().setAttribute("successFlash", "Dépense ajoutée avec succès.");
            resp.sendRedirect(req.getContextPath() + "/depenses");

        } catch (ValidationException | AccesInterditException | NumberFormatException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("categories", categorieService.lister(user.getId()));
            req.setAttribute("today", LocalDate.now().toString());
            req.getRequestDispatcher("/WEB-INF/views/depenses/formulaire.jsp").forward(req, resp);
        }
    }

    private void traiterModification(HttpServletRequest req, HttpServletResponse resp,
                                      Utilisateur user, String pathInfo)
            throws IOException, ServletException {
        try {
            Long id            = Long.parseLong(pathInfo.substring("/modifier/".length()));
            double montant     = Double.parseDouble(req.getParameter("montant"));
            LocalDate date     = LocalDate.parse(req.getParameter("date"));
            String description = req.getParameter("description");
            Long categorieId   = Long.parseLong(req.getParameter("categorieId"));
            String lieu        = req.getParameter("lieu");
            String moyen       = req.getParameter("moyenPaiement");

            depenseService.modifier(id, user.getId(), montant, date, description, categorieId, lieu, moyen);
            req.getSession().setAttribute("successFlash", "Dépense modifiée avec succès.");
            resp.sendRedirect(req.getContextPath() + "/depenses");

        } catch (ValidationException | AccesInterditException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("categories", categorieService.lister(user.getId()));
            req.getRequestDispatcher("/WEB-INF/views/depenses/formulaire.jsp").forward(req, resp);
        }
    }

    private void supprimer(HttpServletRequest req, HttpServletResponse resp,
                             Utilisateur user, String pathInfo) throws IOException {
        try {
            Long id = Long.parseLong(pathInfo.substring("/supprimer/".length()));
            depenseService.supprimer(id, user.getId());
            req.getSession().setAttribute("successFlash", "Dépense supprimée.");
        } catch (ValidationException | AccesInterditException e) {
            req.getSession().setAttribute("erreurFlash", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/depenses");
    }

    private int parseIntOrDefault(String val, int def) {
        try { return val != null ? Integer.parseInt(val) : def; }
        catch (NumberFormatException e) { return def; }
    }

    private Long parseLongOrNull(String val) {
        try { return val != null && !val.isBlank() ? Long.parseLong(val) : null; }
        catch (NumberFormatException e) { return null; }
    }
}
