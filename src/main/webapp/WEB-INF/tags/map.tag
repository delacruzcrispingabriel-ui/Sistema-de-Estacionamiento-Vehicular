<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="spots" type="java.util.List" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="yard" aria-label="Croquis de 24 plazas">
    <c:forEach var="spot" items="${spots}" varStatus="row">
        <c:if test="${row.index mod 6 eq 0}"><div class="slots"></c:if>
        <c:url var="destination" value="${empty spot.stay_id ? '/mapa' : '/cobros'}">
            <c:param name="${empty spot.stay_id ? 'plaza' : 'estadia'}" value="${empty spot.stay_id ? spot.code : spot.stay_id}"/>
        </c:url>
        <c:choose>
            <c:when test="${not spot.enabled}"><span class="slot blocked"><strong><c:out value="${spot.code}"/></strong><small>Fuera de servicio</small></span></c:when>
            <c:otherwise>
                <a class="slot ${empty spot.stay_id ? 'free' : 'occupied'}" href="${destination}">
                    <strong><c:out value="${spot.code}"/></strong>
                    <small><c:out value="${empty spot.stay_id ? spot.size : spot.plate}"/></small>
                </a>
            </c:otherwise>
        </c:choose>
        <c:if test="${row.index mod 6 eq 5 or row.last}"></div></c:if>
        <c:if test="${row.index eq 5}"><div class="lane">ENTRADA · PASILLO A–B</div></c:if>
        <c:if test="${row.index eq 17}"><div class="lane">PASILLO C–D · SALIDA</div></c:if>
    </c:forEach>
</div>
<div class="legend"><span class="free">Libre</span><span class="occupied">Ocupada</span><span class="blocked">Fuera de servicio</span></div>
