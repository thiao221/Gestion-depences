<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="../layout/header.jsp"/>

<div class="row justify-content-center">
    <div class="col-md-6">

        <h4 class="mb-3">
            <c:choose>
                <c:when test="${not empty depense}">Modifier la dépense</c:when>
                <c:otherwise>Nouvelle dépense</c:otherwise>
            </c:choose>
        </h4>

        <c:if test="${not empty erreur}">
            <div class="alert alert-danger">${erreur}</div>
        </c:if>

        <div class="card">
            <div class="card-body">
                <c:set var="action" value="${not empty depense
                    ? pageContext.request.contextPath.concat('/depenses/modifier/').concat(depense.id)
                    : pageContext.request.contextPath.concat('/depenses/ajouter')}"/>

                <form method="post" action="${action}">

                    <div class="mb-3">
                        <label class="form-label fw-semibold">
                            Montant <span class="text-danger">*</span>
                        </label>
                        <div class="input-group">
                            <input type="number" name="montant" class="form-control"
                                   step="0.01" min="0.01" required
                                   value="${not empty depense ? depense.montant : ''}">
                            <span class="input-group-text">${sessionScope.user.devise}</span>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-semibold">
                            Date <span class="text-danger">*</span>
                        </label>
                        <input type="date" name="date" class="form-control" required
                               value="${not empty depense ? depense.dateDepense : today}">
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-semibold">
                            Description <span class="text-danger">*</span>
                        </label>
                        <input type="text" name="description" class="form-control"
                               placeholder="Ex: Déjeuner au restaurant" required
                               value="${not empty depense ? depense.description : ''}">
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-semibold">
                            Catégorie <span class="text-danger">*</span>
                        </label>
                        <select name="categorieId" class="form-select" required>
                            <option value="">-- Choisir une catégorie --</option>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat.id}"
                                    <c:if test="${not empty depense and depense.categorie.id eq cat.id}">selected</c:if>>
                                    ${cat.nom}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="mb-3">
                        <label class="form-label">Lieu <small class="text-muted">(optionnel)</small></label>
                        <input type="text" name="lieu" class="form-control"
                               placeholder="Ex: Marché HLM"
                               value="${not empty depense ? depense.lieu : ''}">
                    </div>

                    <div class="mb-3">
                        <label class="form-label">Moyen de paiement <small class="text-muted">(optionnel)</small></label>
                        <select name="moyenPaiement" class="form-select">
                            <option value="">-- Choisir --</option>
                            <option value="Espèces"      <c:if test="${depense.moyenPaiement eq 'Espèces'}">selected</c:if>>Espèces</option>
                            <option value="Carte"        <c:if test="${depense.moyenPaiement eq 'Carte'}">selected</c:if>>Carte bancaire</option>
                            <option value="Mobile Money" <c:if test="${depense.moyenPaiement eq 'Mobile Money'}">selected</c:if>>Mobile Money</option>
                            <option value="Virement"     <c:if test="${depense.moyenPaiement eq 'Virement'}">selected</c:if>>Virement</option>
                        </select>
                    </div>

                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary">
                            <c:choose>
                                <c:when test="${not empty depense}">Enregistrer les modifications</c:when>
                                <c:otherwise>Ajouter la dépense</c:otherwise>
                            </c:choose>
                        </button>
                        <a href="${pageContext.request.contextPath}/depenses"
                           class="btn btn-outline-secondary">Annuler</a>
                    </div>

                </form>
            </div>
        </div>

    </div>
</div>

<jsp:include page="../layout/footer.jsp"/>
