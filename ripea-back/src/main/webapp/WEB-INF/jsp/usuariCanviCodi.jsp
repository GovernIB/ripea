<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%-- Pàgina per a l'usuari a qui s'està canviant el codi (SessioHelper.URL_USUARI_CANVI_CODI). Pàgina pública i sense decorar:
     no depèn de cap dada de sessió. --%>
<!DOCTYPE html>
<html lang="${pageContext.response.locale.language}">
<head>
	<meta charset="utf-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0"/>
	<title><spring:message code="usuari.canvi.codi.titol"/></title>
	<link rel="icon" type="image/svg+xml" href="<c:url value="/img/favicon.svg"/>"/>
	<link rel="icon" type="image/png" sizes="32x32" href="<c:url value="/img/favicon.png"/>"/>
	<link href="<c:url value="/webjars/bootstrap/3.3.6/dist/css/bootstrap.min.css"/>" rel="stylesheet"/>
	<link href="<c:url value="/webjars/font-awesome/4.7.0/css/font-awesome.min.css"/>" rel="stylesheet"/>
</head>
<body>
	<main class="container" style="margin-top: 80px; max-width: 640px;">
		<div class="alert alert-info" role="alert">
			<h1 class="h4"><span class="fa fa-refresh" aria-hidden="true"></span> <spring:message code="usuari.canvi.codi.titol"/></h1>
			<p><spring:message code="usuari.canvi.codi.missatge"/></p>
		</div>
		<%-- Torna a l'aplicació: si el canvi encara no ha acabat, es torna a mostrar aquesta pàgina --%>
		<a class="btn btn-primary" href="<c:url value="/"/>">
			<span class="fa fa-sign-in" aria-hidden="true"></span> <spring:message code="usuari.canvi.codi.tornar"/>
		</a>
	</main>
</body>
</html>
