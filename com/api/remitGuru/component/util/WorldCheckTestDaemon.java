package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.zip.GZIPInputStream;
import javax.net.ssl.HttpsURLConnection;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.DTBIntegrationController;




public class WorldCheckTestDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	 private static void trustAllHosts(HttpsURLConnection httpsConn) throws Exception {
	        javax.net.ssl.TrustManager[] trustAllCerts = new javax.net.ssl.TrustManager[]{
	            new javax.net.ssl.X509TrustManager() {
	                public java.security.cert.X509Certificate[] getAcceptedIssuers() { return null; }
	                public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {}
	                public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {}
	            }
	        };

	        /*javax.net.ssl.SSLContext sc = javax.net.ssl.SSLContext.getInstance("TLS");
	        sc.init(null, trustAllCerts, new java.security.SecureRandom());
	        httpsConn.setSSLSocketFactory(sc.getSocketFactory());
	        httpsConn.setHostnameVerifier((hostname, session) -> true);*/
	    }
	
	public String callWorldCheckTest(String groupId,String strUrl,String jsonBody) throws Exception
	{
		URL url = new URL(strUrl);
		Logger.log( "strUrl:"+ strUrl, "DTBIntegration.java", "DTB_INTEGRATIONS", null, Logger.INFO, "DTBK");
		Logger.log( "url:"+ url, "DTBIntegration.java", "DTB_INTEGRATIONS", null, Logger.INFO, "DTBK");
		Logger.log( "jsonBody:"+ jsonBody, "DTBIntegration.java", "DTB_INTEGRATIONS", null, Logger.INFO, "DTBK");

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
		HashMap<String,String> propMap = new HashMap<String,String>();
		DTBIntegrationController dtbCnt= new DTBIntegrationController();
		DTBIntegration dtbInt= new DTBIntegration();


        // Disable SSL certificate validation (for testing only!)
        if (conn instanceof HttpsURLConnection) 
        {
            trustAllHosts((HttpsURLConnection) conn);
        } 

        try
		{
			propMap = dtbCnt.getApiPropDetails("DTBK","DTB_INTEGRATIONS");
		}
		catch(Throwable t)
		{	
			Logger.log( "DTB_INTEGRATIONS"+ " Error in getApiPropDetails() ", "DTBIntegration.java", "DTB_INTEGRATIONS", t, Logger.CRITICAL, "DTBK");
		}
	
	
		//generate Auth Token
        String authToken="";
		try
		{
			authToken = dtbInt.generateAuthToken("DTBK",propMap);				
		}
		catch (Throwable t) 
		{
			Logger.log(""+"4003 Error getting authToken ()  ", "DTBIntegration.java","DTB_INTEGRATIONS", t, Logger.CRITICAL, "DTBK");
		}
        
		Logger.log( "authToken"+ authToken, "DTBIntegration.java", "DTB_INTEGRATIONS", null, Logger.INFO, "DTBK");

        // Set headers
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept-Encoding", "gzip,deflate");
        conn.setRequestProperty("Authorization", "Bearer "+authToken);
        conn.setRequestProperty("User-Agent", "Apache-HttpClient/4.1.1 (java 1.5)");
        conn.setDoOutput(true);

        // JSON body
        /*String jsonBody = "{"
                + "\"groupId\": \"5jb6fjsgqx3s1jm6jb4ufhd7w\","
                + "\"entityType\": \"INDIVIDUAL\","
                + "\"caseId\": \"\","
                + "\"providerTypes\": ["
                + "    \"WATCHLIST\","
                + "    \"CLIENT_WATCHLIST\""
                + "],"
                + "\"caseScreeningState\": {"
                + "    \"WATCHLIST\": \"INITIAL\""
                + "},"
                + "\"name\": \"Aden Duale\","
                + "\"nameTransposition\": true,"
                + "\"secondaryFields\": ["
                + "    {"
                + "        \"value\": \"KEN\","
                + "        \"typeId\": \"SFCT_5\","
                + "        \"dateTimeValue\": null"
                + "    },"
                + "    {"
                + "        \"value\": \"26470054\","
                + "        \"typeId\": \"SFCT_191\","
                + "        \"dateTimeValue\": null"
                + "    },"
                + "    {"
                + "        \"value\": null,"
                + "        \"typeId\": \"SFCT_2\","
                + "        \"dateTimeValue\": \"1988-08-25\""
                + "    },"
                + "    {"
                + "        \"value\": \"FEMALE\","
                + "        \"typeId\": \"SFCT_1\","
                + "        \"dateTimeValue\": null"
                + "    }"
                + "],"
                + "\"customFields\": []"
                + "}";*/

        // Send request
        try (OutputStream os = conn.getOutputStream()) 
        {
            byte[] input = jsonBody.getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        // Handle response
        int statusCode = conn.getResponseCode();
        InputStream is = statusCode >= 400 ? conn.getErrorStream() : conn.getInputStream();

        String encoding = conn.getContentEncoding();
        if ("gzip".equalsIgnoreCase(encoding)) {
            is = new GZIPInputStream(is);
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(is, "utf-8"));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            response.append(line.trim());
        }
		Logger.log( "statusCode:"+ statusCode, "DTBIntegration.java", "DTB_INTEGRATIONS", null, Logger.INFO, "DTBK");
		Logger.log( "response.toString():"+ response.toString(), "DTBIntegration.java", "DTB_INTEGRATIONS", null, Logger.INFO, "DTBK");
		
		String finalResponse=response.toString();
		
		return finalResponse;
		
	}
	
	
	public static void main(String[] args) 
	{
		WorldCheckTestDaemon daemon = new WorldCheckTestDaemon();
		daemon.processDaemon();
	}
	
	public void processDaemon()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				
				for(int i=1 ; i < grpArr.length; i++)
				{			
					if("DTBK".equals(((String)grpArr[i])) || "DTBU".equals(((String)grpArr[i])) || "DTBT".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "DTBRateDaemon.java","DTBRateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						WorldCheckTestDaemon DTBRateDaemon = new WorldCheckTestDaemon();
					
						DTBRateDaemon.callWorldCheckTest((String)grpArr[i],"","");
					}
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "DTBRateDaemon.java","DTBRateDaemon", t, Logger.CRITICAL);
		}
	}
}
