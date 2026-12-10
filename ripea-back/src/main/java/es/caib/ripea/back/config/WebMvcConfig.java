package es.caib.ripea.back.config;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.servlet.http.HttpSession;

import es.caib.ripea.back.diag.TempsTracaInterceptor;
import es.caib.ripea.back.helper.RolHelper;
import es.caib.ripea.back.interceptor.*;
import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.historic.AccesHistoricDto;
import es.caib.ripea.service.intf.service.HistoricService;
import es.caib.ripea.service.intf.utils.RegistreAccesHistoricFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableArgumentResolver;
import org.springframework.data.web.PageableHandlerMethodArgumentResolverSupport;
import org.springframework.data.web.SortArgumentResolver;
import org.springframework.data.web.SortHandlerMethodArgumentResolver;
import org.springframework.lang.Nullable;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.firewall.StrictHttpFirewall;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewResolverRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.opensymphony.sitemesh.webapp.SiteMeshFilter;

import es.caib.ripea.service.intf.base.model.UnpagedButSorted;

/**
 * Configuració de Spring MVC.
 *
 * @author Limit Tecnologies
 */
@Configuration("webMvcConfig")
public class WebMvcConfig implements WebMvcConfigurer {

	@Autowired private MetaExpedientInterceptor metaExpedientInterceptor;
	@Autowired private AplicacioInterceptor aplicacioInterceptor;
	@Autowired private SessioInterceptor sessioInterceptor;
	@Autowired private LlistaEntitatsInterceptor llistaEntitatsInterceptor;
	@Autowired private LlistaRolsInterceptor llistaRolsInterceptor;
	@Autowired private ModalInterceptor modalInterceptor;
	@Autowired private NodecoInterceptor nodecoInterceptor;
	@Autowired private AjaxInterceptor ajaxInterceptor;
	@Autowired private ExpedientsInterceptor expedientsInterceptor;
	@Autowired private TasquesPendentsInterceptor tasquesPendentsInterceptor;
	@Autowired private AnotacionsPendentsInterceptor anotacionsPendentsInterceptor;
	@Autowired private SeguimentEnviamentsUsuariInterceptor seguimentEnviamentsUsuariInterceptor;
	@Autowired private AvisosInterceptor avisosInterceptor;
	@Autowired private FluxFirmaInterceptor fluxFirmaInterceptor;
	@Autowired private AccesAdminEntitatInterceptor accesAdminEntitatInterceptor;
	@Autowired private AccesAdminEntitatOAdminOrganORevisorInterceptor accesAdminEntitatOAdminOrganORevisorInterceptor;
	@Autowired private AccesAdminEntitatORevisorInterceptor accesAdminEntitatORevisorInterceptor;
	@Autowired private AccesAdminEntitatOrUsuariInterceptor accesAdminEntitatOrUsuariInterceptor;
	@Autowired private AccesURLsInstruccioInterceptor accesURLsInstruccioInterceptor;
	@Autowired private AccesFluxosFirmaUsuariInterceptor accesFluxosFirmaUsuariInterceptor;
	@Autowired private AccesSuperInterceptor accesSuperInterceptor;
	@Autowired private CurrentUserHandlerInterceptor currentUserHandlerInterceptor;

	@Value("${es.caib.ripea.maxUploadSize:1000000000}")
	public long MAX_UPLOAD_SIZE;

	public long getMAX_UPLOAD_SIZE() {
		return MAX_UPLOAD_SIZE;
	}

	@Bean
	public FilterRegistrationBean<SiteMeshFilter> sitemeshFilter() {
		FilterRegistrationBean<SiteMeshFilter> registrationBean = new FilterRegistrationBean<>();
		registrationBean.setFilter(new SiteMeshFilter());
		registrationBean.addUrlPatterns("/*");
		registrationBean.setOrder(2);
		return registrationBean;
	}

	/**
	 * Registre d'accessos a la pantalla de dades estadístiques (històrics), per saber si algú la fa servir. Es
	 * desa només si la propietat {@value PropertyConfig#HISTORIC_REGISTRE_ACCES_ACTIU} és activa. Ordre per defecte:
	 * darrere de Spring Security, amb l'usuari ja autenticat.
	 */
	@Bean
	public FilterRegistrationBean<RegistreAccesHistoricFilter> registreAccesHistoricFilter(HistoricService historicService) {
		FilterRegistrationBean<RegistreAccesHistoricFilter> registrationBean = new FilterRegistrationBean<>();
		registrationBean.setFilter(new RegistreAccesHistoricFilter(
				historicService,
				AccesHistoricDto.APLICACIO_JSP,
				request -> {
					// Sense RolHelper.getRolActual: no ha de crear la sessió ni canviar-hi el rol
					HttpSession session = request.getSession(false);
					return session != null ? (String) session.getAttribute(RolHelper.SESSION_ATTRIBUTE_ROL_ACTUAL) : null;
				}));
		registrationBean.addUrlPatterns("/historic", "/historic/*");
		return registrationBean;
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry
				.addResourceHandler("/reactapp/**")
				.addResourceLocations("/reactapp/");
	}

	@Override
	public void configureViewResolvers(ViewResolverRegistry registry) {
		// Evita que el ViewResolver interpreti HTMLs com JSPs
		registry.jsp("/WEB-INF/jsp/", ".jsp");
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/**").allowedOrigins("*").allowedMethods("*");
	}

	@Bean(name = "multipartResolver")
	public CommonsMultipartResolver multipartResolver() {
		CommonsMultipartResolver multipartResolver = new CommonsMultipartResolver();
		multipartResolver.setMaxUploadSize(MAX_UPLOAD_SIZE);
		return multipartResolver;
	}

	@Override
	public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
		CustomPageableHandlerMethodArgumentResolver resolver = new CustomPageableHandlerMethodArgumentResolver();
		resolver.setFallbackPageable(Pageable.unpaged());
		resolvers.add(resolver);
		WebMvcConfigurer.super.addArgumentResolvers(resolvers);
	}

	private static final List<String> COMMON_EXCLUDED_PATHS = List.of(
			"/js/**",
			"/css/**",
			"/fonts/**",
			"/img/**",
			"/images/**",
			"/extensions/**",
			"/webjars/**",
			"/**/datatable/**",
			"/**/selection/**",
			"/**/rest/notib**",
			"/**/rest/notib/**",
			"/**/rest/portafib**",
			"/**/rest/portafib/**",
			"/api/historic**",
			"/api/historic/**",
			"/api-docs/**",
			"/**/api-docs/",
			"/public/**",
			"/reactapp/**",
			"/**/artifacts",
			"/**/enumOptions",
			"/error",
			"/sysenv",
			"/manifest"
	);

	private static final List<String> ADDITIONAL_EXCLUDED_PATHS = List.of(
			"/api/**"
	);


	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		List<String> excludedSessionPathPatterns = COMMON_EXCLUDED_PATHS;
		List<String> excludedPathPatterns = Stream.concat(
				COMMON_EXCLUDED_PATHS.stream(),
				ADDITIONAL_EXCLUDED_PATHS.stream()
		).collect(Collectors.toList());

		registry.addInterceptor(metaExpedientInterceptor).excludePathPatterns(excludedPathPatterns);
		registry.addInterceptor(aplicacioInterceptor).excludePathPatterns(excludedPathPatterns);
		// Per processar autenticacio, no excloem /api/**
		// Embolcallat per la traça de temps (TempsTraca): només mesura el temps, el comportament és el mateix.
		registry.addInterceptor(TempsTracaInterceptor.cronometrat("SessioInterceptor", sessioInterceptor)).excludePathPatterns(excludedSessionPathPatterns);
		// Per actualitzar entitat i organ gestor al threadLocal, no excloem /api/**
		registry.addInterceptor(TempsTracaInterceptor.cronometrat("LlistaEntitatsInterceptor", llistaEntitatsInterceptor)).excludePathPatterns(excludedSessionPathPatterns);
		// Per a configurar el ResourceServiceLocator al threadLocal, no excloem /api/**
		registry.addInterceptor(llistaRolsInterceptor).excludePathPatterns(excludedPathPatterns);
		registry.addInterceptor(modalInterceptor).excludePathPatterns(excludedPathPatterns);
		registry.addInterceptor(nodecoInterceptor).excludePathPatterns(excludedPathPatterns);
		registry.addInterceptor(ajaxInterceptor).excludePathPatterns(excludedPathPatterns);
		registry.addInterceptor(expedientsInterceptor).excludePathPatterns(excludedPathPatterns);
		registry.addInterceptor(tasquesPendentsInterceptor).excludePathPatterns(excludedPathPatterns);
		registry.addInterceptor(anotacionsPendentsInterceptor).excludePathPatterns(excludedPathPatterns);
		registry.addInterceptor(seguimentEnviamentsUsuariInterceptor).excludePathPatterns(excludedPathPatterns);
		registry.addInterceptor(avisosInterceptor).excludePathPatterns(excludedPathPatterns);
		registry.addInterceptor(fluxFirmaInterceptor).excludePathPatterns(excludedPathPatterns);
		registry.addInterceptor(currentUserHandlerInterceptor).excludePathPatterns(excludedSessionPathPatterns);

		registry.addInterceptor(accesAdminEntitatOAdminOrganORevisorInterceptor).
				addPathPatterns(
						"/metaExpedient**",
						"/metaExpedient/**",
						"/grup**",
						"/grup/**").
				excludePathPatterns(
						"/metaExpedient/findPerLectura/**",
						"/metaExpedient/metaDadaPermisLectura/domini",
						"/metaExpedient/**/meta**",
						"/metaExpedient/**/meta**/**",
						"/metaExpedient/**/tasca**",
						"/metaExpedient/**/tasca**/**",
						"/metaExpedient/**/grup**",
						"/metaExpedient/**/grup**/**",
						"/metaExpedient/**/permis**",
						"/metaExpedient/**/permis**/**",
						"/metaExpedientRevisio**",
						"/metaExpedientRevisio/**");
		registry.addInterceptor(accesAdminEntitatInterceptor).
				addPathPatterns(
						"/domini**",
						"/domini/**",
						"/organgestor**",
						"/organgestor/**",
						"/permis**",
						"/permis/**",
						"/contingutAdmin**",
						"/contingutAdmin/**",
						"/seguimentTasques**",
						"/seguimentTasques/**",
						"/seguimentExpedientsPendents**",
						"/seguimentExpedientsPendents/**",
						"/urlInstruccio**",
						"/urlInstruccio/**").
				excludePathPatterns(
						"/urlInstruccio/list**",
						"/urlInstruccio/list/",
						"/metaExpedientRevisio**",
						"/metaExpedientRevisio/**");
		registry.addInterceptor(accesAdminEntitatOrUsuariInterceptor).
				addPathPatterns(
						"/seguimentPortafirmes**",
						"/seguimentPortafirmes/**",
						"/seguimentNotificacions**",
						"/seguimentNotificacions/**");
		registry.addInterceptor(accesAdminEntitatORevisorInterceptor).
				addPathPatterns(
						"/metaExpedientRevisio**",
						"/metaExpedientRevisio/**");
		registry.addInterceptor(accesURLsInstruccioInterceptor).
				addPathPatterns(
						"/urlInstruccio**",
						"/urlInstruccio/**");
		registry.addInterceptor(accesFluxosFirmaUsuariInterceptor).
				addPathPatterns(
						"/fluxusuari**",
						"/fluxusuari/**");
		registry.addInterceptor(accesSuperInterceptor).
				addPathPatterns(
						"/entitat**",
						"/entitat/**",
						"/integracio**",
						"/integracio/**",
						"/excepcio**",
						"/excepcio/**",
						"/config**",
						"/config/**",
						"/avis**",
						"/avis/**").
				excludePathPatterns(
						"/entitat/getEntitatLogo");
		// Traça de temps (TempsTraca): ha de ser el darrer interceptor, perquè el seu postHandle és el primer que
		// s'executa després d'escriure la resposta i tanca el pas de serialització.
		registry.addInterceptor(new TempsTracaInterceptor()).addPathPatterns(BaseConfig.API_PATH + "/**");
	}


	/**
	 * Configura el firewall per permetre caràcters codificats com el % ja que aquests s'usen en la codificació
	 * dels identificadors en els enllaços públics de descàrrega de documents.
	 *
	 * @return
	 */
	@Bean
	public HttpFirewall getHttpFirewall() {
		StrictHttpFirewall firewall = new StrictHttpFirewall();
		firewall.setAllowSemicolon(true);
		firewall.setAllowUrlEncodedSlash(true);
		firewall.setAllowBackSlash(true);
		firewall.setAllowUrlEncodedPercent(true);
		firewall.setAllowUrlEncodedPeriod(true);
		return firewall;
	}

	public static class CustomPageableHandlerMethodArgumentResolver extends PageableHandlerMethodArgumentResolverSupport implements PageableArgumentResolver {
		private final SortArgumentResolver sortResolver = new SortHandlerMethodArgumentResolver();
		@Override
		public boolean supportsParameter(MethodParameter parameter) {
			return Pageable.class.equals(parameter.getParameterType());
		}
		@Override
		public Pageable resolveArgument(
				MethodParameter methodParameter,
				@Nullable ModelAndViewContainer mavContainer,
				NativeWebRequest webRequest,
				@Nullable WebDataBinderFactory binderFactory) {
			String page = webRequest.getParameter(getParameterNameToUse(getPageParameterName(), methodParameter));
			String pageSize = webRequest.getParameter(getParameterNameToUse(getSizeParameterName(), methodParameter));
			Sort sort = sortResolver.resolveArgument(methodParameter, mavContainer, webRequest, binderFactory);
			boolean withPageOrSort = page != null || pageSize != null || sort.isSorted();
			if (!withPageOrSort) {
				return null;
			} else if (page != null && page.equals("UNPAGED")) {
				return new UnpagedButSorted(sort);
			} else {
				Pageable pageable = getPageable(
						methodParameter,
						page == null ? "0" : page,
						pageSize == null || "0".equals(pageSize) ? "10" : pageSize);
				if (sort.isSorted()) {
					return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
				}
				return pageable;
			}
		}
	}

}
