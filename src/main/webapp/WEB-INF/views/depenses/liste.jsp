<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="../layout/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="mb-0">Mes dépenses <span class="badge bg-secondary">${total}</span></h4>
    <a href="${pageContext.request.contextPath}/depenses/ajouter" class="btn btn-primary btn-sm">
        + Nouvelle dépense
    </a>
</div>

<!-- Filtres -->
<div class="card mb-3">
    <div class="card-body">
        <form method="get" action="${pageContext.request.contextPath}/depenses" class="row g-2">
            <div class="col-md-3">
                <input type="text" name="q" class="form-control form-control-sm"
                       placeholder="Rechercher..." value="${param.q}">
            </div>
            <div class="col-md-2">
                <select name="categorie" class="form-select form-select-sm">
                    <option value="">Toutes catégories</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.id}"
                            <c:if test="${param.categorie eq cat.id}">selected</c:if>>
                            ${cat.nom}
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2">
                <input type="date" name="debut" class="form-control form-control-sm"
                       value="${param.debut}">
            </div>
            <div class="col-md-2">
                <input type="date" name="fin" class="form-control form-control-sm"
                       value="${param.fin}">
            </div>
            <div class="col-md-1">
                <input type="number" name="mmin" class="form-control form-control-sm"
                       placeholder="Min" value="${param.mmin}">
            </div>
            <div class="col-md-1">
                <input type="number" name="mmax" class="form-control form-control-sm"
                       placeholder="Max" value="${param.mmax}">
            </div>
            <div class="col-md-1">
                <button type="submit" class="btn btn-outline-primary btn-sm w-100">Filtrer</button>
            </div>
            <div class="col-md-auto">
                <a href="${pageContext.request.contextPath}/depenses"
                   class="btn btn-outline-secondary btn-sm">Réinitialiser</a>
            </div>
        </form>
    </div>
</div>

<!-- Tableau -->
<div class="card">
    <div class="table-responsive">
        <table class="table table-hover mb-0">
            <thead class="table-light">
                <tr>
                    <th><a href="?tri=date">Date ↕</a></th>
                    <th>Description</th>
                    <th>Catégorie</th>
                    <th>Lieu</th>
                    <th>Moyen</th>
                    <th class="text-end"><a href="?tri=montant">Montant ↕</a></th>
                    <th></th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty depenses}">
                        <tr>
                            <td colspan="7" class="text-center text-muted py-4">
                                Aucune dépense trouvée.
                                <a href="${pageContext.request.contextPath}/depenses/ajouter">Ajouter la première</a>
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="d" items="${depenses}">
                            <tr>
                                <td class="text-nowrap">${d.dateDepense}</td>
                                <td>${d.description}</td>
                                <td>
                                    <span class="badge"
                                          style="background-color:${d.categorie.couleur}">
                                        ${d.categorie.nom}
                                    </span>
                                </td>
                                <td class="text-muted small">${d.lieu}</td>
                                <td class="text-muted small">${d.moyenPaiement}</td>
                                <td class="text-end fw-bold">
                                    <fmt:formatNumber value="${d.montant}" maxFractionDigits="0"/>
                                    ${sessionScope.user.devise}
                                </td>
                                <td class="text-nowrap">
                                    <a href="${pageContext.request.contextPath}/depenses/modifier/${d.id}"
                                       class="btn btn-outline-secondary btn-sm">✏️</a>
                                    <a href="${pageContext.request.contextPath}/depenses/supprimer/${d.id}"
                                       class="btn btn-outline-danger btn-sm"
                                       onclick="return confirm('Supprimer cette dépense ?')">🗑️</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<!-- Pagination -->
<c:if test="${totalPages > 1}">
    <nav class="mt-3">
        <ul class="pagination pagination-sm justify-content-center">
            <c:forEach begin="1" end="${totalPages}" var="p">
                <li class="page-item <c:if test="${p eq page}">active</c:if>">
                    <a class="page-link" href="?page=${p}&q=${param.q}&categorie=${param.categorie}&debut=${param.debut}&fin=${param.fin}">${p}</a>
                </li>
            </c:forEach>
        </ul>
    </nav>
</c:if>

<jsp:include page="../layout/footer.jsp"/>
