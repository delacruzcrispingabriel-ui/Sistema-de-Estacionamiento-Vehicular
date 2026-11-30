<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="value" type="java.lang.Number" required="true" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="es_PE" scope="page"/>
S/ <fmt:formatNumber value="${value}" minFractionDigits="2" maxFractionDigits="2"/>
