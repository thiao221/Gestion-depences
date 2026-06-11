<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title> Gestion Dépenses</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>

<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/dashboard">
            💰 MesDépenses
        </a>
        <div class="navbar-nav ms-auto d-flex flex-row gap-2 align-items-center">
            <a class="nav-link text-white" href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
            <a class="nav-link text-white" href="${pageContext.request.contextPath}/depenses">Dépenses</a>
            <a class="nav-link text-white" href="${pageContext.request.contextPath}/categories">Catégories</a>
            <span class="text-white-50 ms-2">|</span>
            <span class="text-white ms-2 small">${sessionScope.user.nomAffichage}</span>
            <a class="btn btn-outline-light btn-sm ms-2" href="${pageContext.request.contextPath}/logout">Déconnexion</a>
        </div>
    </div>
</nav>

<div class="container mt-4">

    <%-- Messages flash (succès / erreur globaux) --%>
    <c:if test="${not empty sessionScope.successFlash}">
        <div class="alert alert-success alert-dismissible fade show">
            ${sessionScope.successFlash}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="successFlash" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.erreurFlash}">
        <div class="alert alert-danger alert-dismissible fade show">
            ${sessionScope.erreurFlash}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="erreurFlash" scope="session"/>
    </c:if>
