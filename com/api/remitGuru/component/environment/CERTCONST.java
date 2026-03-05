package com.api.remitGuru.component.environment;

import com.api.remitGuru.component.util.EnvProperties;

public class CERTCONST 
{
	private static String publiccertstr_UAT = EnvProperties.getPropertyValue("publiccertstr_UAT") == null ? "" : EnvProperties.getPropertyValue("publiccertstr_UAT");
    
    private static String publiccertstr_PROD = EnvProperties.getPropertyValue("publiccertstr_PROD") == null ? "" : EnvProperties.getPropertyValue("publiccertstr_PROD");

    private static String publiccertstrNTB_UAT = EnvProperties.getPropertyValue("publiccertstr_NTB_UAT") == null ? "" : EnvProperties.getPropertyValue("publiccertstr_NTB_UAT");
    
    private static String publiccertstrNTB_PROD = EnvProperties.getPropertyValue("publiccertstr_NTB_PROD") == null ? "" : EnvProperties.getPropertyValue("publiccertstr_NTB_PROD");

    
    public static String getCert(String env) throws Exception 
    {
    	if (env.equalsIgnoreCase("UAT")) 
    	{
    		return publiccertstr_UAT;
    	}
    	else if (env.equalsIgnoreCase("NTB_UAT")) 
    	{
    		return publiccertstrNTB_UAT;
    	}
    	if (env.equalsIgnoreCase("NTB_PROD")) 
    	{
    		return publiccertstrNTB_PROD;
    	}
    	else if(env.equalsIgnoreCase("PROD"))
    	{
    		return publiccertstr_PROD;
    	}
    	else 
    	{
    		throw new Exception ("INVALID ENVIRONMENT VARIABLE");
    	}    	
    }
}
