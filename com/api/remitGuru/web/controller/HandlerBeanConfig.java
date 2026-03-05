package com.api.remitGuru.web.controller;

import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

import javax.naming.Context;
import javax.naming.InitialContext;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;

public class HandlerBeanConfig {

	  private static final Map<Class<?>, Object> CACHE = new ConcurrentHashMap<>();

	    private HandlerBeanConfig() {}

	    @SuppressWarnings("unchecked")
	    public static <T> T get(Class<T> api) {

	        return (T) CACHE.computeIfAbsent(api, HandlerBeanConfig::create);
	    }
	    
	    final static String strTwoTierArch = EnvProperties.getValue("TWOTIERARCH") == null ? "Y" : EnvProperties.getValue("TWOTIERARCH");
		final static String strContextFactory	= EnvProperties.getValue("EJBCONTEXTFACTORY");
		final static String strProviderUrl		= EnvProperties.getValue("EJBPROVIDERURL");
		final static String strContextUrl = EnvProperties.getValue("EJBCONTEXTURL");
		
		final static String pkgPath = "!com.api.remitGuru.component.controller.";
		final static String handlerName = "Handler";
		final static String beanName = "HandlerBean";
		final static String principal = EnvProperties.getValue("EJBSECPRINCIPAL");
		final static String credentials = EnvProperties.getValue("EJBSECCREDENTIALS");
		
		
		private static Context getContextObject(Object obj) throws Throwable
		{
			Context ctx  	= null;
			
			if("Y".equals(strTwoTierArch))
			{
				Properties props = new Properties();
				props.put(Context.INITIAL_CONTEXT_FACTORY,  strContextFactory);
				props.put(Context.PROVIDER_URL, strProviderUrl);
				
				if(!"".equals(principal))
				{
					props.put(Context.SECURITY_PRINCIPAL, principal);
					props.put(Context.SECURITY_CREDENTIALS, credentials);
				}
					
				ctx = new InitialContext(props);
			}
			else
			{
				ctx = new InitialContext();
			}
			
			return ctx;
		}
		
		private static String getEJBUrl(String className)
		{
			className = className.replace("Handler", "");
			return className+beanName+pkgPath+className+handlerName;
		}

	    private static Object create(Class<?> api) {

	      /*  if (isJBoss()) {
	            return lookupEJB(api);
	        } else {
	            return createTomcatImpl(api);
	        }*/
	    	String serverName =RGUtil.detectApplicationServer();
	    	
			Logger.log("serverNme :"+serverName, "HandlerBeanConfig.java", "HandlerBeanConfig", null, Logger.INFO);

	        if(serverName.equals("JBoss / WildFly"))
	        {
	        	return lookupEJB(api);
	        }
	        else if(serverName.equals("Tomcat"))
	    	{
	        	return lookupOneTier(api);
	    	}
	        else // need to add for different server types
	        {
	        	return lookupEJB(api);
	        }
	    }

	    // -------- Server detection --------
	    
	    private static String detectApplicationServer() {

	        // JBoss / WildFly
	        if (System.getProperty("jboss.home.dir") != null
	                || System.getProperty("wildfly.home.dir") != null) {
	            return "JBoss / WildFly";
	        }

	        // WebLogic
	        if (System.getProperty("weblogic.home") != null
	                || System.getProperty("weblogic.Name") != null
	                || isClassPresent("weblogic.version")) {
	            return "WebLogic";
	        }

	        // WebSphere
	        if (System.getProperty("was.install.root") != null
	                || isClassPresent("com.ibm.websphere.product.VersionInfo")) {
	            return "WebSphere";
	        }

	        // Tomcat
	        if (System.getProperty("catalina.home") != null
	                || System.getProperty("catalina.base") != null) {
	            return "Tomcat";
	        }

	        // GlassFish / Payara
	        if (System.getProperty("com.sun.aas.instanceRoot") != null
	                || isClassPresent("org.glassfish.embeddable.GlassFish")) {
	            return "GlassFish / Payara";
	        }

	        // Jetty
	        if (System.getProperty("jetty.home") != null
	                || isClassPresent("org.eclipse.jetty.server.Server")) {
	            return "Jetty";
	        }

	        return "Unknown";
	    }

	    private static boolean isClassPresent(String className) {
	        try {
	            Class.forName(className, false, Thread.currentThread().getContextClassLoader());
	            return true;
	        } catch (ClassNotFoundException e) {
	            return false;
	        }
	    }

	    // -------- JBoss path --------

	    private static Object lookupEJB(Class<?> api) {
	        try {
	            //String jndiName = buildJndiName(api);
	            //Context ctx = new InitialContext();
	    		Logger.log("lookupEJB : api JBOSS:"+api.getSimpleName(), "HandlerBeanConfig.java", "HandlerBeanConfig", null, Logger.INFO);

	    		Logger.log("ejb url : api :"+strContextUrl + getEJBUrl(api.getSimpleName()), "HandlerBeanConfig.java", "HandlerBeanConfig", null, Logger.INFO);

	            Context ctx = getContextObject(api);
	            return ctx.lookup(strContextUrl + getEJBUrl(api.getSimpleName()));
	        } catch (Throwable t) {
	            throw new RuntimeException(
	                "EJB lookup failed for " + api.getName(), t);
	        }
	    }

	    private static String buildJndiName(Class<?> api) {
	        String simple = api.getSimpleName();           // CountryHandler
	        String bean = simple + "Bean";                 // CountryHandlerBean
	        return "java:global/yourapp/" + bean;
	    }

	    // -------- One tier Tomcat path --------

	    private static Object lookupOneTier(Class<?> api) {
	    	
			Logger.log("lookupEJB : api tomcat:"+api.getSimpleName(), "HandlerBeanConfig.java", "HandlerBeanConfig", null, Logger.INFO);

	        try {
	            String implClass = buildOneTierClassName(api);
	            Class<?> clazz = Class.forName(implClass);
	            return clazz.getDeclaredConstructor().newInstance();
	        } catch (Exception e) {
	            throw new RuntimeException(
	                "Tomcat impl creation failed for " + api.getName(), e);
	        }
	    }

	    private static String buildOneTierClassName(Class<?> api) {
	        return "com.api.remitGuru.component.controller.onetier."
	             + api.getSimpleName()
	             + "Bean";
	    }
}
