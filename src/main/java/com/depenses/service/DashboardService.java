package com.depenses.service;

import com.depenses.dao.DepenseDAO;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public class DashboardService {

    private final DepenseDAO depenseDAO = new DepenseDAO();

    /** Total du mois en cours */
    public double totalMoisCourant(Long userId) {
        LocalDate debut = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth());
        LocalDate fin   = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());
        return depenseDAO.totalParPeriode(userId, debut, fin);
    }

    /** Total sur une période personnalisée */
    public double totalParPeriode(Long userId, LocalDate debut, LocalDate fin) {
        return depenseDAO.totalParPeriode(userId, debut, fin);
    }

    /**
     * Données pour le graphique "répartition par catégorie".
     * Retourne une liste de tableaux [nomCategorie, couleur, total].
     */
    public List<Object[]> repartitionParCategorie(Long userId, LocalDate debut, LocalDate fin) {
        return depenseDAO.totalParCategorie(userId, debut, fin);
    }

    /** Période du mois courant */
    public LocalDate[] periodesMoisCourant() {
        return new LocalDate[]{
            LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()),
            LocalDate.now().with(TemporalAdjusters.lastDayOfMonth())
        };
    }
}
