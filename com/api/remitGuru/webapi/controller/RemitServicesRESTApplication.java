package com.api.remitGuru.webapi.controller;

import java.util.HashSet;
import java.util.Set;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

import org.jboss.resteasy.plugins.interceptors.CorsFilter;

import com.api.oneRemit.benefit.BenefitPayController;
import com.api.oneRemit.webapi.controller.CallbackAPIController;
import com.api.oneRemit.webapi.controller.TenantConfigurationController;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.filter.CSRFFilter;
import com.api.remitGuru.webapi.filter.CustomMessageBodyReader;
import com.api.remitGuru.webapi.filter.CustomMessageBodyWriter;
import com.api.remitGuru.webapi.filter.RemitAPIRequestFilter;
import com.api.remitGuru.webapi.filter.SecurityJWTTokenFilter;
import com.api.remitGuru.webapi.validation.constraints.GlobalExceptionMapper;
import com.api.remitGuru.webapi.validation.constraints.MethodNotAllowedExceptionMapper;
import com.api.remitGuru.webapi.validation.constraints.OriginNotAllowedExceptionMapper;
import com.api.remitGuru.webapi.validation.constraints.ResourceNotFoundExceptionMapper;
import com.api.remitGuru.webapi.validation.constraints.ValidationsExceptionMapper;
import com.api.remitGuru.webapi.validation.validator.IPAddressValidator;
import com.api.remitGuru.webapi.validation.validator.SiteValidationExceptionMapper;
import com.api.remitGuru.webapi.validation.validator.XSSValidator;

@ApplicationPath("/services")
public class RemitServicesRESTApplication  extends Application{

	private Set<Object> singletons = new HashSet<Object>();
	//private Set<Class<?>> empty = new HashSet<Class<?>>();
	 
	public RemitServicesRESTApplication() {
		
//		swaggerBeanConfig();
		
	    // ADD YOUR RESTFUL RESOURCES HERE
	    this.singletons.add(new RemitTransactionServicesRESTImpl());
	    this.singletons.add(new RemitUserServicesRESTImpl());
	    this.singletons.add(new RemitReceiverServicesRESTImpl());
	    this.singletons.add(new RemitAccountServicesRESTImpl());
	    this.singletons.add(new RemitGroupServicesRESTImpl());	        
	    this.singletons.add(new RemitVerificationServicesRESTImpl());
	    this.singletons.add(new CallbackAPIController());
	    this.singletons.add(new ViaNexServicesRESTImpl());
	    this.singletons.add(new UPIIntegrationServicesRESTImpl());
	    this.singletons.add(new KiaServicesRESTImpl());
	    this.singletons.add(new TreasuryRateServicesRESTImpl());
	    this.singletons.add(new FraudCheckServicesRESTImpl());
	    this.singletons.add(new LuluIntegrationServicesRESTImpl());
	    this.singletons.add(new RexRemittanceServicesRESTImpl());
	    this.singletons.add(new AlfaNowServicesRESTImpl());
	    this.singletons.add(new OFACServicesRESTImpl());
	    this.singletons.add(new TxnBulkUploadServicesRESTImpl());
	    this.singletons.add(new SingXServicesRESTImpl());
	    this.singletons.add(new AUBankIntegrationsServiceRESTImpl());
	    
	    this.singletons.add(new BenefitPayController());
	    this.singletons.add(new Q2IntegrationServicesRESTImpl());

	    this.singletons.add(new RemitValidationServicesRESTImpl());
//	    this.singletons.add(new ValidationsExceptionMapper());
	    this.singletons.add(new SiteValidationExceptionMapper());
	    this.singletons.add(new GlobalExceptionMapper());
	    
	    this.singletons.add(new XSSValidator());
	    this.singletons.add(new IPAddressValidator());
	    this.singletons.add(new RemitAPIRequestFilter());
	    
		this.singletons.add(new CustomMessageBodyWriter());
		this.singletons.add(new CustomMessageBodyReader());
	    //this.singletons.add(new SecurityJWTTokenFilter());
		
		this.singletons.add(new MethodNotAllowedExceptionMapper());
		this.singletons.add(new ResourceNotFoundExceptionMapper());
		this.singletons.add(new OriginNotAllowedExceptionMapper());
		
		this.singletons.add(new RemitUAMUserController());
		this.singletons.add(new KubernetesProbes());
		this.singletons.add(new TenantConfigurationController());
		this.singletons.add(new CrossPayIntegrationServicesRESTImpl());
		this.singletons.add(new EquitasIntegrationsServiceRESTImpl());
		this.singletons.add(new WizzFinIntegrationServicesRESTImpl()); 
		this.singletons.add(new HelloPaisaServicesRESTImpl()); 
		this.singletons.add(new IntegrationServicesRESTImpl());
		this.singletons.add(corsFilter());
	    
	}
	 
	private CorsFilter corsFilter() {
		CorsFilter filter = new CorsFilter();
		String allowedOrigins = EnvProperties.getPropertyValue("allowedOrigins");
		if(null != allowedOrigins) {	
			String[] origins = allowedOrigins.split(",");
			for(int i=0;i< origins.length;i++) {
				filter.getAllowedOrigins().add(origins[i]);
			}
		}else {
			Logger.log("Allowed origins not defined in properties", "RemitServiceRestApplication.java", "RemitServiceRestApplication", null, Logger.CRITICAL);
		}
		return filter;
	}
		@Override
		public Set<Class<?>> getClasses() {

			//CDI Managed beans
			Set<Class<?>> s = new HashSet<>();
			s.add(ValidationsExceptionMapper.class);
			s.add(CSRFFilter.class);
			s.add(CSRFTokenController.class);
			s.add(SecurityJWTTokenFilter.class);
			s.add(EncryptionController.class);
			
//			s.add(io.swagger.jaxrs.listing.ApiListingResource.class);
//			s.add(io.swagger.jaxrs.listing.SwaggerSerializers.class);
			
			return s;
		}
	 
	    public Set<Object> getSingletons()
	    {
	        return this.singletons;
	    }
	    
//		private void swaggerBeanConfig() {
//			try {
//				io.swagger.jaxrs.config.BeanConfig beanConfig = new io.swagger.jaxrs.config.BeanConfig();
//				beanConfig.setVersion("1.0");
//				beanConfig.setSchemes(new String[] { "http", "https" });
//				beanConfig.setHost("localhost:8080");
//				beanConfig.setBasePath("/remitGuruClient/services");
//				beanConfig.setTitle("OneRemit Swagger API Documentation");
//				beanConfig.setResourcePackage("com.api.remitGuru.webapi.controller");
//				beanConfig.setPrettyPrint(true);
//				beanConfig.setScan(true);
//			} catch (Exception e) {
//				Logger.log("Error occured while setting swaggerBeanConfig", "RemitServiceRestApplication.java", "RemitServiceRestApplication", null, Logger.CRITICAL);
//			}
//		} 
		
}
