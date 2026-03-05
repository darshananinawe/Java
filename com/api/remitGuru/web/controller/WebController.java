package com.api.remitGuru.web.controller;

import java.util.Properties;

import javax.naming.Context;
import javax.naming.InitialContext;

import com.api.remitGuru.component.util.EnvProperties;
//import com.api.remitGuru.component.util.Logger;

public interface WebController {

	final String strTwoTierArch = EnvProperties.getValue("TWOTIERARCH") == null ? "Y" : EnvProperties.getValue("TWOTIERARCH");
	final String strContextFactory	= EnvProperties.getValue("EJBCONTEXTFACTORY");
	final String strProviderUrl		= EnvProperties.getValue("EJBPROVIDERURL");
	final String strContextUrl = EnvProperties.getValue("EJBCONTEXTURL");
	
	final String pkgPath = "!com.api.remitGuru.component.controller.";
	final String handlerName = "Handler";
	final String beanName = "HandlerBean";
	final String principal = EnvProperties.getValue("EJBSECPRINCIPAL");
	final String credentials = EnvProperties.getValue("EJBSECCREDENTIALS");
	
	
	public default Context getContextObject(Object obj) throws Throwable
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
	
	public default String getEJBUrl(String className)
	{
		className = className.replace("Controller", "");
		return className+beanName+pkgPath+className+handlerName;
	}
}
