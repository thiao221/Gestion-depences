<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="../layout/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="mb-0">Mes catégories</h4>
</div>

<div class="row g-3">
    <!-- Formulaire ajout -->
    <div class="col-md-4">
        <div class="card">
            <div class="card-header">Ajouter une catégorie</div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/categories/ajouter">
                    <div class="mb-2">
                        <input type="text" name="nom" class="form-control form-control-sm"
                               placeholder="Nom de la catégorie" required>
                    </div>
                    <div class="mb-2">
                        <label class="form-label small text-muted">Couleur</label>
                        <input type="color" name="couleur" class="form-control form-control-color"
                               value="#0d6efd">
                    </div>
                    <button type="submit" class="btn btn-primary btn-sm w-100">Ajouter</button>
                </form>
            </div>
        </div>
    </div>

    <!-- Liste -->
    <div class="col-md-8">
        <div class="card">
            <div class="card-body p-0">
                <c:choose>
                    <c:when test="${empty categories}">
                        <p class="text-muted text-center py-4">Aucune catégorie.</p>
                    </c:when>
                    <c:otherwise>
                        <table class="table table-hover mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>Catégorie</th>
                                    <th>Type</th>
                                    <th></th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="cat" items="${categories}">
                                    <tr>
                                        <td>
                                            <span class="badge me-2"
                                                  style="background-color:${cat.couleur}">●</span>
                                            <strong>${cat.nom}</strong>
                                        </td>
                                        <td>
                                            <c:if test="${cat.estDefaut}">
                                                <span class="badge bg-light text-muted border">Par défaut</span>
                                            </c:if>
                                        </td>
                                        <td class="text-end">
                                            <!-- Formulaire de renommage inline -->
                                            <button class="btn btn-outline-secondary btn-sm"
                                                    data-bs-toggle="collapse"
                                                    data-bs-target="#edit-${cat.id}">
                                                ✏️
                                            </button>
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/categories/supprimer/${cat.id}"
                                                  class="d-inline"
                                                  onsubmit="return confirm('Supprimer ${cat.nom} ?')">
                                                <button type="submit" class="btn btn-outline-danger btn-sm">🗑️</button>
                                            </form>
                                        </td>
                                    </tr>
                                    <tr class="collapse" id="edit-${cat.id}">
                                        <td colspan="3" class="bg-light">
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/categories/modifier/${cat.id}"
                                                  class="d-flex gap-2 align-items-center p-1">
                                                <input type="text" name="nom" class="form-control form-control-sm"
                                                       value="${cat.nom}" required>
                                                <input type="color" name="couleur"
                                                       class="form-control form-control-color form-control-sm"
                                                       value="${cat.couleur}">
                                                <button type="submit" class="btn btn-success btn-sm">✓</button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../layout/footer.jsp"/>
