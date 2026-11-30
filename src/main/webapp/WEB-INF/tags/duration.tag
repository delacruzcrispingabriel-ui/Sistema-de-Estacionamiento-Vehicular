<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="seconds" type="java.lang.Number" required="true" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="hours" value="${(seconds - seconds mod 3600) div 3600}"/>
<c:set var="minutes" value="${((seconds mod 3600) - seconds mod 60) div 60}"/>
<fmt:formatNumber value="${hours}" maxFractionDigits="0"/> h <fmt:formatNumber value="${minutes}" maxFractionDigits="0"/> min
