package com.api.remitGuru.web.controller.transferWebServices;

import java.util.HashSet;
import java.util.Set;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

import org.jboss.resteasy.plugins.interceptors.CorsFilter;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

@ApplicationPath("/gtwservices")
public class TransferServicesRESTApplication extends Application
{
    private Set<Object> singletons = new HashSet();
    private Set<Class<?>> empty = new HashSet();
 
    public TransferServicesRESTApplication() {
        // ADD YOUR RESTFUL RESOURCES HERE
        //this.singletons.add(new TransferServicesRESTImpl());
        this.singletons.add(new SofortServicesRESTImpl());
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
			Logger.log("Allowed origins not defined in properties", "TransferServicesRESTApplication.java", "TransferServicesRESTApplication", null, Logger.CRITICAL);
		}
		return filter;
	}	
 
    public Set<Class<?>> getClasses()
    {
        return this.empty;
    }
 
    public Set<Object> getSingletons()
    {
        return this.singletons;
    }
}

