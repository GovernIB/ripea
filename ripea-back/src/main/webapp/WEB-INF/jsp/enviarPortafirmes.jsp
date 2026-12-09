<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib tagdir="/WEB-INF/tags/ripea" prefix="rip"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form"%>

<c:set var="titol"><spring:message code="accio.massiva.portafirmes.titol"/></c:set>
<html>
<head>
	<title>${titol}</title>
	<link href="<c:url value="/webjars/select2/4.0.6-rc.1/dist/css/select2.min.css"/>" rel="stylesheet"/>
	<link href="<c:url value="/webjars/select2-bootstrap-theme/0.1.0-beta.4/dist/select2-bootstrap.min.css"/>" rel="stylesheet"/>
	<script src="<c:url value="/webjars/select2/4.0.6-rc.1/dist/js/select2.min.js"/>"></script>
	<script src="<c:url value="/webjars/select2/4.0.6-rc.1/dist/js/i18n/${requestLocale}.js"/>"></script>
	<link href="<c:url value="/webjars/bootstrap-datepicker/1.6.1/dist/css/bootstrap-datepicker.min.css"/>" rel="stylesheet"/>
	<script src="<c:url value="/webjars/bootstrap-datepicker/1.6.1/dist/js/bootstrap-datepicker.min.js"/>"></script>
	<script src="<c:url value="/webjars/bootstrap-datepicker/1.6.1/dist/locales/bootstrap-datepicker.${requestLocale}.min.js"/>"></script>
	<script src="<c:url value="/js/webutil.common.js"/>"></script>
	<rip:modalHead/>
	<style type="text/css">
		.rmodal {
			display:    none;
			position:   fixed;
			z-index:    1000;
			top:        0;
			left:       0;
			height:     100%;
			width:      100%;
			background: rgba( 255, 255, 255, .8 )
			url('<c:url value="/img/loading.gif"/>')
			50% 50%
			no-repeat;
		}
		.rmodal_carrecs {
			display:    none;
			position:   absolute;
			z-index:    1000;
			top:        0;
			left:       0;
			height:     100%;
			width:      100%;
			background: rgba( 255, 255, 255, .8 )
			url('<c:url value="/img/loading.gif"/>')
			50% 50%
			no-repeat;
		}
		body.loading {
			overflow: hidden;
		}
		body.loading .rmodal {
			display: block;
		}
		.modal-lg {
			width: 100%;
		}
		.modal-dialog {
			width: 95%;
			height: 100%;
			margin: 5% auto;
			padding: 0;
		}

		.modal-content {
			height: auto;
		}

		.iframe_container {
			position: relative;
			width: 100%;
			height: 97vh;
			padding-bottom: 0;
		}

		.iframe_content {
			position: absolute;
			top: 0;
			left: 0;
			width: 100%;
		}
		#fluxModal {
			margin: 1%;
		}
		.portafirmesEnviarFluxId_btn:hover {
			cursor: pointer;
		}
		.btn-flux {
			color: #fff;
			background-color: #bfbfbf;
			border-color: #bfbfbf;
		}

		.btn-flux:hover {
			color: #fff;
		}
		.disabled {
			pointer-events: none;
			cursor: not-allowed;
			opacity: .65;
			box-shadow: none;
		}
		.flux_container {
			margin-top: 7%;
		}
		.espai {
			height: 20px;
		}
		.carrec-selected {
			font-weight: bold;
			background-color: #1a3d5c;
			border-radius: 2px;
		}
		div[class^="carrec_"] > a {
			color: black;
		}
		.carrec-selected > a {
			color: #FFF !important;
		}
		div[class^="carrec_"] {
			padding: 1%;
			margin: 2px;
		}
		div[class^="carrec_"]:hover{
			background-color: #4b80af;
		}
		div[class^="carrec_"]:hover {
			background-color: #1a3d5c;;
		}
		div[class^="carrec_"]:hover a{
			color: #FFF;
		}
		div[class^="carrec_"] > a:hover {
			text-decoration: none;
			cursor: pointer;
		}
		div.dropdown-menu {
			left: auto;
			right: 0;
			padding: 1%;
			width: 70%;
		}
		div.dropdown-menu.loading {
			overflow: hidden;
			height: 100px;
		}
		div.dropdown-menu.loading .rmodal_carrecs {
			display: block;
		}
		a.btn.input-group-addon.portafirmesResponsables_btn {
			background-color: #fff;
		}
		.select2-container--bootstrap .select2-results__group {
		    font-size: 1.5rem;
		    background: #dadada;
		}
	</style>

	<script type="text/javascript">
	
		$(document).ready(function() {

			var parentIframe = window.frameElement;
			var idModal = $(parentIframe.closest("[id^='modal_']")).attr('id');
			var currentHeight = window.frameElement.contentWindow.document.body.scrollHeight;
			localStorage.setItem("currentIframeHeight", currentHeight);

			// window.parent.removeLoading(idModal);
			$('form').on('submit', function(){
				window.parent.addLoading(idModal);
			});
			
			// Tancar transacció i esborrar localstorage
			window.parent.removeTransactionId(idModal);
			
			// Flux de firma simple - Responsables
			$(".portafirmesResponsables_btn").attr("title", "<spring:message code="metadocument.form.camp.portafirmes.carrecs"/>");

			$("#portafirmesResponsables").on('select2:unselecting', function (e) {
				var optionRemoved = e.params.args.data.id;
				$("#portafirmesResponsables option[value='" + optionRemoved + "']").remove();
			});

			// Flux de firma
			$("#portafirmesEnviarFluxId").on('change', function () {
				var portafirmesEnviarFluxId = $(this).val();
				if(portafirmesEnviarFluxId != null && portafirmesEnviarFluxId != '') {
					recuperarFluxSeleccionat(portafirmesEnviarFluxId);
					$(".portafirmesEnviarFluxId_btn_addicional").removeClass('disabled');
					$(".portafirmesEnviarFluxId_btn_addicional").attr("title", "<spring:message code="contenidor.document.portafirmes.boto.hide"/>");
				} else {
					$(".portafirmesEnviarFluxId_btn_addicional").addClass('disabled');
					$(".portafirmesEnviarFluxId_btn_edicio").attr("title", "<spring:message code="metadocument.form.camp.portafirmes.flux.iniciar"/>");
				}
			});

			// mostrar flux actual
			$(".portafirmesEnviarFluxId_btn_addicional").on('click', function() {
				$(this).find('i').toggleClass('fa-eye fa-eye-slash');
				if ($(this).find('i').hasClass('fa-eye-slash')) {
					var portafirmesEnviarFluxId = $("#portafirmesEnviarFluxId").val();
					$(".portafirmesEnviarFluxId_btn_addicional").attr("title", "<spring:message code="contenidor.document.portafirmes.boto.hide"/>");
					recuperarFluxSeleccionat(portafirmesEnviarFluxId);
				} else {
					$(".portafirmesEnviarFluxId_btn_addicional").attr("title", "<spring:message code="contenidor.document.portafirmes.boto.show"/>");
					amagarFluxSeleccionat(portafirmesEnviarFluxId);
				}
			});

			// //crear nou flux
			$(".portafirmesEnviarFluxId_btn_edicio").on('click', function() {
				let documentNom = "${fn:replace(document.nom, charSearch, charReplace)}";
				crearFlux(documentNom);
			});

			// Obtenir plantilles
			obtenirPlantilles();

			$("#portafirmesEnviarFluxId").trigger('change');
		});

		<c:if test="${isWsUsuariEntitatActiu}">
		
		<c:set var="carrecsIcon">fa fa-sar</c:set>
		
		function toggleCarrecs() {
			var dropdown = $(".portafirmesResponsables_btn").parent().find('.dropdown-menu');
			if (dropdown.length === 0) {
				$(".portafirmesResponsables_btn").parent().append(recuperarCarrecs());
				$(".portafirmesResponsables_btn").parent().find('.dropdown-menu').toggle();
			} else {
				dropdown.toggle();
			}
		}

		function recuperarCarrecs() {
			var llistatCarrecs = "<div class='loading dropdown-menu'>";
			$.ajax({
				type: 'GET',
				dataType: "json",
				url: "<c:url value="/metaExpedient/metaDocument/carrecs"/>",
				success: function(carrecs) {
					var dropdown = $(".portafirmesResponsables_btn").parent().find('.dropdown-menu');
					dropdown.removeClass('loading');
					if (carrecs) {
						llistatCarrecs += '<div class="carrecsList">';
						$.each(carrecs, function(i, carrec) {
							var persona = '';
							if (carrec.usuariPersonaNom) {
								persona = ' (' + carrec.usuariPersonaNom + ' - ' + carrec.usuariPersonaNif + ' - ' + carrec.usuariPersonaId + ')';
							}
							var nomCarrec = carrec.carrecName + persona;
							llistatCarrecs += "<div class='carrec_" + carrec.carrecId + "'><a onclick='seleccionarCarrec(" + JSON.stringify(carrec) + ")'>" + nomCarrec + "</a></div>";

							$('#portafirmesResponsables option').each(function(i, responsable) {
								if (responsable.value === carrec.carrecId) {
									llistatCarrecs = llistatCarrecs.replace('carrec_' + carrec.carrecId, 'carrec_' + carrec.carrecId + ' carrec-selected');
								}
							});
						});
					}
					dropdown.append(llistatCarrecs);
				},
				error: function (error) {
					var dropdown = $(".portafirmesResponsables_btn").parent().find('.dropdown-menu');
					dropdown.removeClass('loading');
					dropdown.empty();
					dropdown.append("Hi ha hagut un problema recuperant els càrrecs " + error.statusText);
				},
				statusCode: {
					500: function(error) {
						var dropdown = $(".portafirmesResponsables_btn").parent().find('.dropdown-menu');
						dropdown.removeClass('loading');
						dropdown.empty();
						dropdown.append("Hi ha hagut un problema recuperant els càrrecs: " + error.statusText);
					}
				}
			});
			llistatCarrecs += "<div class='rmodal_carrecs'></div></div>";
			return llistatCarrecs;
		}

		function seleccionarCarrec(carrec) {
			if ($('.carrec_' + carrec.carrecId).hasClass('carrec-selected')) {
				$("#portafirmesResponsables option[value='" + carrec.carrecId + "']").remove();
				$('.carrec_' + carrec.carrecId).removeClass('carrec-selected');
			} else {
				var persona = '';
				if (carrec.usuariPersonaNif) {
					persona = ' (' + carrec.usuariPersonaNif + ')';
				}
				var nomCarrec = carrec.carrecName + persona;
				var items = [];
				items.push({
					"id": "CARREC[" + carrec.carrecId + "]",
					"text": nomCarrec
				});
				var newOption = new Option(items[0].text, items[0].id, true, true);
				$("#portafirmesResponsables").append(newOption).trigger('change');
				$('.carrec_' + carrec.carrecId).addClass('carrec-selected');
			}
		}

		</c:if>
		
		function mostrarFluxSeleccionat(urlPlantilla) {
			adjustModalPerFlux(false);
			var plantilla = '<hr>' +
					'<div class="iframe_container">' +
					'<iframe onload="removeLoading()" id="fluxIframe" class="iframe_content" width="100%" height="100%" frameborder="0" allowtransparency="true" src="' + urlPlantilla + '"></iframe>' +
					'</div>';
			$('.flux_container').html(plantilla);
		}

		function amagarFluxSeleccionat() {
			$('.flux_container').empty();
			let $iframe = $(window.frameElement);
			$iframe.removeAttr('style').css('height', "375px");
			$iframe.parent().removeAttr('style').css('height', "375px");
			$iframe.find('body').removeAttr('style').css('height', "375px");
		}

		function adjustModalWithoutFlux(currentHeight) {
			let $iframe = $(window.frameElement);
			$iframe.removeAttr('style').css('height', 'auto');
			$iframe.parent().removeAttr('style').css('height', currentHeight);
		}

		function adjustModalPerFlux(amagar) {
			let $iframe = $(window.frameElement);
			// El '.modal-body' del document pare té "height: auto !important", de manera que
			// les alçades en percentatge d'aquest iframe no es poden resoldre contra un pare
			// d'alçada automàtica i l'iframe col·lapsa a l'alçada per defecte (150px), amagant
			// el flux. Cal fixar una alçada concreta en píxels perquè la modal creixi.
			var alcada = Math.max(600, Math.round($(window.top).height() * 0.9));
			$iframe.css('height', alcada + 'px');
			$iframe.css('min-height', alcada + 'px');
			$iframe.parent().css('height', alcada + 'px');
			$iframe.closest('div.modal-content').css('height',  'auto');
			$iframe.closest('div.modal-dialog').css({
				//'height':'auto',
				'height': '100%',
				'margin': '3% auto',
				'padding': '0'
			});
			if (amagar) {
				$iframe.closest('div.modal-lg').css('width', '95%');
				$iframe.parent().next().addClass('hidden');
			}
		}

		function removeLoading() {
			$body = $("body");
			$body.removeClass("loading");
		}

		function recuperarFluxSeleccionat(portafirmesEnviarFluxId) {
			if (portafirmesEnviarFluxId != null && portafirmesEnviarFluxId != '') {
				$.ajax({
					type: 'GET',
					contentType: "application/json; charset=utf-8",
					dataType: "json",
					data: {plantillaId: portafirmesEnviarFluxId},
					url: "<c:url value="/modal/document/portafirmes/flux/mostrar"/>",
					success: function(transaccioResponse, textStatus, XmlHttpRequest) {
						if (transaccioResponse != null && !transaccioResponse.error) {
							mostrarFluxSeleccionat(transaccioResponse.urlRedireccio);
						} else if (transaccioResponse != null && transaccioResponse.error) {
							let currentIframe = window.frameElement;
							var alertDiv = '<div class="alert alert-danger" role="alert">' +
									'<a class="close" data-dismiss="alert">×</a><span>' + transaccioResponse.errorDescripcio + '</span>' +
									'</div>';
							$('form').prev().find('.alert').remove();
							$('form').prev().prepend(alertDiv);
							webutilModalAdjustHeight();
						}
						$body = $("body");
						$body.addClass("loading");
					},
					error: function(error) {
						if (error != null && error.responseText != null) {
							let currentIframe = window.frameElement;
							var alertDiv = '<div class="alert alert-danger" role="alert">' +
									'<a class="close" data-dismiss="alert">×</a><span>' + error.responseText + '</span>' +
									'</div>';
							$('form').prev().find('.alert').remove();
							$('form').prev().prepend(alertDiv);
							webutilModalAdjustHeight();
						}
					}
				});
			} else {
				alert("No s'ha seleccionat cap flux");
			}
		}

		function crearFlux(documentNom) {
			$.ajax({
				type: 'GET',
				contentType: "application/json; charset=utf-8",
				dataType: "json",
				data: {nom: documentNom},
				url: "<c:url value="/modal/document/portafirmes/iniciarTransaccio"/>",
				success: function(transaccioResponse, textStatus, XmlHttpRequest) {
					if (transaccioResponse != null && !transaccioResponse.error) {
						var idTransaccio = transaccioResponse.idTransaccio;
						if (idTransaccio) {
							// Tancar transacció en tancar navegador
							const beforeUnloadHandler = function (event) {
						        if (window._isSubmittingForm) return;

						        event.preventDefault();
						        event.returnValue = '';

						        console.log("Tancant transacció abans de sortir...");

						        const url = "<c:url value='/document/portafirmes/tancarTransaccio/" + idTransaccio + "'/>";
							    const data = JSON.stringify({ idTransaccio: idTransaccio });
							    
							    navigator.sendBeacon(url, data);
							    
							    localStorage.removeItem('tmpTransaccioId');
						    };
						    
						    window.addEventListener('beforeunload', beforeUnloadHandler);
						    
						    document.addEventListener('submit', function () {
						        window._isSubmittingForm = true;
						        window.removeEventListener('beforeunload', beforeUnloadHandler);
						    }, true);
						}
						localStorage.setItem('tmpTransaccioId', idTransaccio);
						$('.content').addClass("hidden");
						var fluxIframe = '<div class="iframe_container">' +
								'<iframe onload="removeLoading()" id="fluxIframe" class="iframe_content" width="100%" height="100%" frameborder="0" allowtransparency="true" src="' + transaccioResponse.urlRedireccio + '"></iframe>' +
								'</div>';
						$('.flux_container').html(fluxIframe);
						adjustModalPerFlux(true);
						$body = $("body");
						$body.addClass("loading");
					} else if (transaccioResponse != null && transaccioResponse.error) {
						let currentIframe = window.frameElement;
						var alertDiv = '<div class="alert alert-danger" role="alert">' +
								'<a class="close" data-dismiss="alert">×</a><span>' + transaccioResponse.errorDescripcio + '</span>' +
								'</div>';
						$('form').prev().find('.alert').remove();
						$('form').prev().prepend(alertDiv);
						webutilModalAdjustHeight();
					}
				},
				error: function(error) {
					if (error != null && error.responseText != null) {
						let currentIframe = window.frameElement;
						var alertDiv = '<div class="alert alert-danger" role="alert">' +
								'<a class="close" data-dismiss="alert">×</a><span>' + error.responseText + '</span>' +
								'</div>';
						$('form').prev().find('.alert').remove();
						$('form').prev().prepend(alertDiv);
						webutilModalAdjustHeight();
					}
				}
			});
		}

		function obtenirPlantilles() {
			$.ajax({
				type: 'GET',
				dataType: "json",
				async: false,
				url: "<c:url value="/massiu/portafirmes/${metadocumentId}/portafirmes/flux/plantilles"/>",
				success: function(data) {

					var defaultPortafirmesFluxId = "${portafirmesFluxId}";
					var plantillaActual = "${portafirmesFluxSeleccionat}";
					var selPlantilles = $("#portafirmesEnviarFluxId");
					selPlantilles.empty();
					selPlantilles.append("<option value=\"\"></option>");
					
					if (data) {

	                    var itemsProcediment = [];
	                    var itemsUsuari = [];
	                    var itemsComuns = [];

	                    $.each(data, function(i, val) {
	                        if (val.usuariActual) {
	                            itemsUsuari.push({"id": val.fluxId, "text": val.nom});
	                        } else if (val.procedimentDefault) {
	                            itemsProcediment.push({"id": val.fluxId, "text": val.nom});
	                        } else {
	                            itemsComuns.push({"id": val.fluxId, "text": val.nom});
	                        }
	                    });
	                    
	                    //Si el tipus de document només té definit un únic flux de firma, aquest queda seleccionat per defecte
	                    if (plantillaActual == '' && itemsProcediment.length == 1) {
	                        plantillaActual = itemsProcediment[0].id;
	                    }
	                    
	                    if (itemsProcediment.length > 0) {
	                        selPlantilles.append("<optgroup label='<spring:message code='metadocument.form.camp.portafirmes.flux.group.proc'/>'>");
	                        $.each(itemsProcediment, function(i, val) {
	                            selPlantilles.append("<option value=\"" + val.id + "\">" + val.text + "</option>");
	                        });
	                        selPlantilles.append("</optgroup>");
	                    }
	                    
	                   if (itemsUsuari.length > 0) {
	                        selPlantilles.append("<optgroup label='<spring:message code='metadocument.form.camp.portafirmes.flux.group.usuari'/>'>");
	                        $.each(itemsUsuari, function(i, val) {
	                            selPlantilles.append("<option value=\"" + val.id + "\">" + val.text + "</option>");
	                        });
	                        selPlantilles.append("</optgroup>");
	                    }
	                   
	                   if (itemsComuns.length > 0) {
	                       selPlantilles.append("<optgroup label='<spring:message code='metadocument.form.camp.portafirmes.flux.group.comun'/>'>");
	                       $.each(itemsComuns, function(i, val) {
	                           selPlantilles.append("<option value=\"" + val.id + "\">" + val.text + "</option>");
	                       });
	                       selPlantilles.append("</optgroup>");
	                   }

					}
					
					var select2Options = {
						theme: 'bootstrap',
						minimumResultsForSearch: "4"
					};
					
					selPlantilles.select2(select2Options);
					if (plantillaActual != '') {
						selPlantilles.val(plantillaActual);
						//El trigger('change') final sobre el select ja notifica select2 i carrega la previsualització del flux
						$(".portafirmesEnviarFluxId_btn_edicio").attr("title", "<spring:message code="metadocument.form.camp.portafirmes.flux.editar"/>");
					}
				},
				error: function (error) {
					var selPlantilles = $("#portafirmesEnviarFluxId");
					selPlantilles.empty();
					selPlantilles.append("<option value=\"\"></option>");
					var select2Options = {theme: 'bootstrap', minimumResultsForSearch: "6"};
					selPlantilles.select2(select2Options);
				}
			});
		}

	</script>
</head>
<body>
	<c:set var="formAction"><rip:modalUrl value="/massiu/portafirmes/crear"/></c:set>
	<form:form action="${formAction}" method="post" cssClass="form-horizontal" modelAttribute="portafirmesEnviarCommand" role="form">
		<rip:inputDate name="dataInici" textKey="accio.massiva.general.data.inici" required="false"/>
<%-- 		<rip:inputCheckbox name="enviarCorreu" textKey="accio.massiva.general.enviar.correu"/> --%>
		<rip:inputText name="motiu" textKey="contenidor.document.portafirmes.camp.motiu" required="true"/>
		<rip:inputSelect name="prioritat" textKey="contenidor.document.portafirmes.camp.prioritat" optionEnum="PortafirmesPrioritatEnumDto" required="true"/>
		<c:if test="${isHabilitarAvisFirmaParcialActiu}">
			<rip:inputCheckbox name="avisFirmaParcial" textKey="contenidor.document.portafirmes.camp.avis"/>
		</c:if>
		<form:hidden name="portafirmesFluxTipus" path="portafirmesFluxTipus"/>
		<c:choose>
		<c:when test="${fluxTipus == 'SIMPLE'}">
			<c:url value="/userajax/usuariDades" var="urlConsultaInicial"/>
			<c:url value="/userajax/usuarisDades" var="urlConsultaLlistat"/>
			<rip:inputSuggest
					name="portafirmesResponsables"
					urlConsultaInicial="${urlConsultaInicial}"
					urlConsultaLlistat="${urlConsultaLlistat}"
					textKey="metadocument.form.camp.portafirmes.responsables"
					suggestValue="nif"
					suggestText="codiAndNom"
					suggestTextAddicional="nifOfuscat"
					required="true"
					icon="${carrecsIcon}"/>
			<rip:inputSelect name="portafirmesSequenciaTipus" textKey="metadocument.form.camp.portafirmes.seqtip" optionItems="${metadocumentSeqtipEnumOptions}" optionValueAttribute="value" optionTextKeyAttribute="text"/>
		</c:when>
			<c:when test="${fluxTipus == 'PORTAFIB'}">
<%--				<rip:inputSelect name="annexos" textKey="metadocument.form.camp.portafirmes.annexos" optionValueAttribute="id" optionTextAttribute="nom" optionItems="${annexos}" multiple="true"/>--%>
				<label class="control-label success-label hidden col-xs-4"></label>
				<rip:inputSelect name="portafirmesEnviarFluxId" textKey="metadocument.form.camp.portafirmes.flux" emptyOption="true" botons="true" icon="fa fa-external-link" iconAddicional="fa fa-eye-slash"/>
				<c:if test="${!nouFluxDeFirma}">
					<div class="clearfix fluxComentari">
						<label class="control-label col-xs-4"></label>
						<p class="comentari col-xs-8"><spring:message code="metadocument.form.camp.portafirmes.flux.comment" /></p>
					</div>
				</c:if>
			</c:when>
		</c:choose>
		<c:if test="${isFirmaParcialHabilitada}">
			<rip:inputCheckbox name="firmaParcial" textKey="contenidor.document.portafirmes.camp.parcial" comment="contenidor.document.portafirmes.camp.parcial.comentari"/>
		</c:if>
		<div id="modal-botons" class="well">
			<button type="submit" class="btn btn-success"><span class="fa fa-send"></span> <spring:message code="contenidor.document.portafirmes.enviar"/></button>
			<a href="<c:url value="/massiu/portafirmes"/>" class="btn btn-default" data-modal-cancel="true"><spring:message code="comu.boto.cancelar"/></a>
		</div>

		<div class="espai"></div>
	</form:form>
	<div class="flux_container"></div>
	<div class="rmodal"></div>
</body>
</html>

