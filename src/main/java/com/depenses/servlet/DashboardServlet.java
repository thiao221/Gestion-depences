package com.depenses.servlet;

import com.depenses.model.Utilisateur;
import com.depenses.service.DashboardService;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final DashboardService dashboardService = new DashboardService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Utilisateur user = (Utilisateur) req.getSession().getAttribute("user");

        // Période du mois courant par défaut
        LocalDate[] periode = dashboardService.periodesMoisCourant();
        LocalDate debut = periode[0];
        LocalDate fin   = periode[1];

        // Indicateurs clés
        double totalMois = dashboardService.totalMoisCourant(user.getId());

        // Données pour le graphique camembert (JSON pour Chart.js)
        List<Object[]> repartition = dashboardService.repartitionParCategorie(
            user.getId(), debut, fin);

        // Construire les tableaux JSON pour Chart.js
        StringBuilder labels  = new StringBuilder("[");
        StringBuilder data    = new StringBuilder("[");
        StringBuilder colors  = new StringBuilder("[");

        for (int i = 0; i < repartition.size(); i++) {
            Object[] row = repartition.get(i);
            labels.append("\"").append(row[0]).append("\"");
            data.append(row[2]);
            colors.append("\"").append(row[1]).append("\"");
            if (i < repartition.size() - 1) {
                labels.append(","); data.append(","); colors.append(",");
            }
        }
        labels.append("]"); data.append("]"); colors.append("]");

        req.setAttribute("totalMois",      totalMois);
        req.setAttribute("chartLabels",    labels.toString());
        req.setAttribute("chartData",      data.toString());
        req.setAttribute("chartColors",    colors.toString());
        req.setAttribute("debutMois",      debut.toString());
        req.setAttribute("finMois",        fin.toString());

        req.getRequestDispatcher("/WEB-INF/views/dashboard/index.jsp").forward(req, resp);
    }
}
