<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="bp" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="es">
<head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title><c:out value="${title}"/> · BoxPark</title>
<link rel="stylesheet" href="<c:url value='/assets/boxpark.css'/>">
<script defer src="<c:url value='/assets/boxpark.js'/>"></script>
</head>
<body class="application">
<aside class="sidebar">
    <a class="brand" href="<c:url value='/panel'/>"><span class="brand-mark" aria-hidden="true">P</span><span>Box<span>Park</span></span></a>
    <nav aria-label="Menú principal">
        <a href="<c:url value='/panel'/>" class="${section eq 'panel' ? 'active' : ''}"><span aria-hidden="true">⌂</span> Inicio</a>
        <a href="<c:url value='/mapa'/>" class="${section eq 'mapa' ? 'active' : ''}"><span aria-hidden="true">▦</span> Mapa y estadías</a>
        <a href="<c:url value='/vehiculos'/>" class="${section eq 'vehiculos' ? 'active' : ''}"><span aria-hidden="true">▣</span> Vehículos</a>
        <a href="<c:url value='/tarifario'/>" class="${section eq 'tarifario' ? 'active' : ''}"><span aria-hidden="true">≋</span> Tarifario</a>
        <a href="<c:url value='/cobros'/>" class="${section eq 'cobros' or section eq 'boleta' ? 'active' : ''}"><span aria-hidden="true">▤</span> Cobros y boletas</a>
        <a href="<c:url value='/asistencia'/>" class="${section eq 'asistencia' ? 'active' : ''}"><span aria-hidden="true">◷</span> Asistencia</a>
        <a href="<c:url value='/historial'/>" class="${section eq 'historial' ? 'active' : ''}"><span aria-hidden="true">◫</span> Historial</a>
        <c:if test="${requestScope.admin}"><a href="<c:url value='/empleados'/>" class="${section eq 'empleados' ? 'active' : ''}"><span aria-hidden="true">◎</span> Empleados</a></c:if>
    </nav>
    <form class="signout" method="post" action="<c:url value='/salir'/>">
        <bp:csrf/><button class="button secondary">Cerrar sesión</button>
    </form>
</aside>
<div class="workspace">
    <header class="topbar"><span>BoxPark / <c:out value="${title}"/></span><div><strong><c:out value="${requestScope.employee.display_name}"/></strong><small>${requestScope.admin ? 'Administración' : 'Operador'}</small></div></header>
    <main class="content">
        <c:if test="${section ne 'panel'}"><h1 class="page-title"><c:out value="${title}"/></h1></c:if>
        <c:if test="${not empty success}"><div class="alert success" role="status"><c:out value="${success}"/></div></c:if>
        <c:if test="${not empty error}"><div class="alert error" role="alert"><c:out value="${error}"/></div></c:if>
        <c:choose>
            <c:when test="${section eq 'panel'}"><%@ include file="secciones/panel.jspf" %></c:when>
            <c:when test="${section eq 'mapa'}"><%@ include file="secciones/mapa.jspf" %></c:when>
            <c:when test="${section eq 'vehiculos'}"><%@ include file="secciones/vehiculos.jspf" %></c:when>
            <c:when test="${section eq 'tarifario'}"><%@ include file="secciones/tarifario.jspf" %></c:when>
            <c:when test="${section eq 'cobros'}"><%@ include file="secciones/cobros.jspf" %></c:when>
            <c:when test="${section eq 'boleta'}"><%@ include file="secciones/boleta.jspf" %></c:when>
            <c:when test="${section eq 'asistencia'}"><%@ include file="secciones/asistencia.jspf" %></c:when>
            <c:when test="${section eq 'empleados'}"><%@ include file="secciones/empleados.jspf" %></c:when>
            <c:when test="${section eq 'historial'}"><%@ include file="secciones/historial.jspf" %></c:when>
        </c:choose>
    </main>
</div>
</body>
</html>
