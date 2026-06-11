<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Inscription — MesDépenses</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
</head>
<body class="bg-light d-flex align-items-center min-vh-100">
<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-4">
            <div class="text-center mb-4">
                <h1 class="display-6 fw-bold text-primary">MesDépenses</h1>
            </div>
            <div class="card shadow-sm">
                <div class="card-body p-4">
                    <h5 class="card-title mb-3">Créer un compte</h5>

                    <c:if test="${not empty erreur}">
                        <div class="alert alert-danger">${erreur}</div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/register">
                        <div class="mb-3">
                            <label class="form-label">Prénom / Nom d'affichage</label>
                            <input type="text" name="nomAffichage" class="form-control"
                                   value="${nomAffichage}" placeholder="Ex: Abdulahi" required autofocus>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Email</label>
                            <input type="email" name="email" class="form-control"
                                   value="${email}" placeholder="vous@email.com" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Mot de passe <small class="text-muted">(min. 6 caractères)</small></label>
                            <input type="password" name="motDePasse" class="form-control"
                                   placeholder="••••••••" required minlength="6">
                        </div>
                        <button type="submit" class="btn btn-success w-100">Créer mon compte</button>
                    </form>

                    <hr>
                    <p class="text-center text-muted small mb-0">
                        Déjà inscrit ?
                        <a href="${pageContext.request.contextPath}/login">Se connecter</a>
                    </p>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>
