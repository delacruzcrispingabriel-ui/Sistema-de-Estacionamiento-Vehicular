<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="value" type="java.lang.Object" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:out value="${empty value ? '—' : fn:substring(fn:replace(value,'T',' '),0,16)}"/>
