<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="../layout/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h4 class="mb-0">Tableau de bord</h4>
    <a href="${pageContext.request.contextPath}/depenses/ajouter" class="btn btn-primary">
        + Nouvelle dépense
    </a>
</div>

<c:if test="${param.nouveau eq '1'}">
    <div class="alert alert-success">
        Bienvenue <strong>${sessionScope.user.nomAffichage}</strong> !
        Vos 7 catégories par défaut ont été créées. Commencez à saisir vos dépenses.
    </div>
</c:if>

<!-- Indicateurs clés -->
<div class="row g-3 mb-4">
    <div class="col-md-4">
        <div class="card h-100 border-primary">
            <div class="card-body">
                <div class="text-muted small mb-1">Total ce mois</div>
                <div class="fs-3 fw-bold text-primary">
                    <fmt:formatNumber value="${totalMois}" maxFractionDigits="0"/>
                    ${sessionScope.user.devise}
                </div>
                <div class="text-muted small">${debutMois} → ${finMois}</div>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card h-100">
            <div class="card-body">
                <div class="text-muted small mb-1">Raccourcis</div>
                <a href="${pageContext.request.contextPath}/depenses/ajouter"
                   class="btn btn-outline-primary btn-sm me-2">+ Dépense</a>
                <a href="${pageContext.request.contextPath}/categories"
                   class="btn btn-outline-secondary btn-sm">Catégories</a>
            </div>
        </div>
    </div>
</div>

<!-- Graphique camembert -->
<div class="row">
    <div class="col-md-6">
        <div class="card">
            <div class="card-header">Répartition par catégorie — ce mois</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${not empty chartData and chartData ne '[]'}">
                        <canvas id="chartCategories" height="250"></canvas>
                    </c:when>
                    <c:otherwise>
                        <p class="text-muted text-center py-4">
                            Aucune dépense ce mois. <a href="${pageContext.request.contextPath}/depenses/ajouter">Ajouter la première</a>
                        </p>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
    <div class="col-md-6">
        <div class="card">
            <div class="card-header">Dernières dépenses</div>
            <div class="card-body p-0">
                <a href="${pageContext.request.contextPath}/depenses"
                   class="btn btn-link w-100 text-start px-3 py-2">
                   Voir toutes les dépenses →
                </a>
            </div>
        </div>
    </div>
</div>

<script>
    const labels = ${chartLabels};
    const data   = ${chartData};
    const colors = ${chartColors};

    if (labels && labels.length > 0) {
        const ctx = document.getElementById('chartCategories');
        if (ctx) {
            new Chart(ctx, {
                type: 'doughnut',
                data: {
                    labels: labels,
                    datasets: [{ data: data, backgroundColor: colors, borderWidth: 2 }]
                },
                options: {
                    responsive: true,
                    plugins: {
                        legend: { position: 'bottom' },
                        tooltip: {
                            callbacks: {
                                label: ctx => ctx.label + ': ' +
                                    new Intl.NumberFormat('fr-FR').format(ctx.raw) +
                                    ' ${sessionScope.user.devise}'
                            }
                        }
                    }
                }
            });
        }
    }
</script>

<jsp:include page="../layout/footer.jsp"/>
