<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="es">
<head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>BoxPark · Acceso</title>
<link rel="stylesheet" href="<c:url value='/assets/boxpark.css'/>">
</head>
<body class="login">
<section class="hero">
    <div class="brand"><span class="brand-mark" aria-hidden="true">P</span><span>Box<span>Park</span></span></div>
    <div><p class="eyebrow">CONTROL DE ESTACIONAMIENTO</p><h1>Cada vehículo<br>en su lugar.</h1><p>Entradas, plazas y cobros desde un solo panel.</p></div>
</section>
<main class="login-box">
    <p class="eyebrow">Acceso del personal</p>
    <h2>Bienvenido</h2>
    <p class="muted">Ingresa a BoxPark para gestionar tu jornada y el estacionamiento.</p>
    <c:if test="${not empty error}"><div class="alert error" role="alert"><c:out value="${error}"/></div></c:if>
    <form class="fields" method="post" action="<c:url value='/login'/>">
        <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
        <label>Usuario<input name="username" autocomplete="username" maxlength="32" required></label>
        <label>Contraseña<input name="password" type="password" autocomplete="current-password" maxlength="128" required></label>
        <button class="button">Ingresar a BoxPark</button>
    </form>
</main>
</body>
</html>
