package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPatch;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.client.HttpClients;

public class APIHandler_ApacheClient
{
	public String excuteApiRequestApacheHttpClient(APIHandler handler) 
	{
		String groupId 				= handler.getGroupId();
		String apiName 				= handler.getApiName();
		String logName				= apiName + "_APIHandler.java";
		String responseType			= handler.getResponseType();
		String apiUrl				= handler.getApiUrl();
		String reqMethod			= handler.getReqMethod();
		boolean postQueryParamFlag	= handler.isPostQueryParamFlag();
		String requestBody			= handler.getRequestBody();

		HashMap<String, String> reqPropertyMap	= handler.getReqPropertyMap();
		
		StringBuffer response = new StringBuffer();
		String url = "";
		DefaultHttpClient httpClient = new DefaultHttpClient();
		HttpResponse httpResponse = null;
		
		Logger.log("excuteApiRequestApacheHttpClient : Api call started :"+apiName+":", logName, "ApiHandler", null, Logger.INFO, groupId);
		
		responseType = "S";
		
		try
		{
			//in this case we need to url encode requestBody
			if("GET".equals(reqMethod))
			{
				url = apiUrl+requestBody;
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = apiUrl+requestBody;
				}
				else
				{
					url = apiUrl;
				}
			}

			HttpPost postRequest = new HttpPost(url);
			
			StringEntity input = new StringEntity(requestBody);

			postRequest.setEntity(input);
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{					
					if("Content-Type".equalsIgnoreCase(m.getKey()))
						input.setContentType(m.getValue());
					
					postRequest.addHeader(m.getKey(), m.getValue());
				}
			}
						
			httpResponse = httpClient.execute(postRequest);

			Logger.log(" response.getStatusLine().getStatusCode() : " + httpResponse.getStatusLine().getStatusCode(), logName, "ApiHandler", null, Logger.INFO,groupId);

			if(httpResponse.getStatusLine().getStatusCode() != 201) 
			{				
				Logger.log("Failed : HTTP error code : " + httpResponse.getStatusLine().getStatusCode(), logName, "ApiHandler", null, Logger.INFO,groupId);
			}

			BufferedReader br = new BufferedReader(new InputStreamReader((httpResponse.getEntity().getContent())));

			String output;
			while(null != (output = br.readLine()))
			{
				response.append(output);
				response.append("\n");
			}
			
			Logger.log("api response : " + response.toString(), logName, "ApiHandler", null, Logger.INFO,groupId);	
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			responseType = "E";
		}
		finally
		{
			if(null != httpClient)
				httpClient.getConnectionManager().shutdown();
			
			if(null != httpResponse)
				httpResponse = null;
		}

		return response.toString();
	}
	
	public String excuteApiRequestApacheHttpClientForPATCH(APIHandler handler) 
	{
		String groupId 				= handler.getGroupId();
		String apiName 				= handler.getApiName();
		String logName				= apiName + "_APIHandler.java";
		String responseType			= handler.getResponseType();
		String apiUrl				= handler.getApiUrl();
		String reqMethod			= handler.getReqMethod();
		boolean postQueryParamFlag	= handler.isPostQueryParamFlag();
		String requestBody			= handler.getRequestBody();

		HashMap<String, String> reqPropertyMap	= handler.getReqPropertyMap();
		
		StringBuffer response = new StringBuffer();
		String url = "";
		DefaultHttpClient httpClient = new DefaultHttpClient();
		HttpResponse httpResponse = null;
		
		Logger.log("excuteApiRequestApacheHttpClient : Api call started :"+apiName+":", logName, "ApiHandler", null, Logger.INFO, groupId);
		
		responseType = "S";
		
		try
		{
			//in this case we need to url encode requestBody
			if("GET".equals(reqMethod))
			{
				url = apiUrl+requestBody;
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = apiUrl+requestBody;
				}
				else
				{
					url = apiUrl;
				}
			}

			HttpPatch postRequest = new HttpPatch(url);
			
			StringEntity input = new StringEntity(requestBody);

			postRequest.setEntity(input);
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{					
					if("Content-Type".equalsIgnoreCase(m.getKey()))
						input.setContentType(m.getValue());
					
					postRequest.addHeader(m.getKey(), m.getValue());
				}
			}
						
			httpResponse = httpClient.execute(postRequest);

			Logger.log(" response.getStatusLine().getStatusCode() : " + httpResponse.getStatusLine().getStatusCode(), logName, "ApiHandler", null, Logger.INFO,groupId);

			if(httpResponse.getStatusLine().getStatusCode() != 201) 
			{				
				Logger.log("Failed : HTTP error code : " + httpResponse.getStatusLine().getStatusCode(), logName, "ApiHandler", null, Logger.INFO,groupId);
			}

			BufferedReader br = new BufferedReader(new InputStreamReader((httpResponse.getEntity().getContent())));

			String output;
			while(null != (output = br.readLine()))
			{
				response.append(output);
				response.append("\n");
			}
			
			Logger.log("api response : " + response.toString(), logName, "ApiHandler", null, Logger.INFO,groupId);	
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			responseType = "E";
		}
		finally
		{
			if(null != httpClient)
				httpClient.getConnectionManager().shutdown();
			
			if(null != httpResponse)
				httpResponse = null;
		}

		return response.toString();
	}

	public String excuteApiRequestApacheHttpClientForDownloadPdf(APIHandler handler) 
	{
		String groupId 				= handler.getGroupId();
		String apiName 				= handler.getApiName();
		String logName				= apiName + "_APIHandler.java";
		String apiUrl				= handler.getApiUrl();
		String outputFilePath 		= handler.getKeyStorePath();
		HashMap<String, String> reqPropertyMap	= handler.getReqPropertyMap();
		
		String res = "Failed";
		
		try (CloseableHttpClient httpClient = HttpClients.createDefault()) 
		{
            HttpGet request = new HttpGet(apiUrl);
            // Optional: add headers if needed
            
            if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{	
					request.setHeader(m.getKey(), m.getValue());
				}
			}
            
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                HttpEntity entity = response.getEntity();
                if (entity != null) 
				{
                    try (InputStream inputStream = entity.getContent();
                         FileOutputStream outputStream = new FileOutputStream(outputFilePath)) 
						 {
							// Buffer for reading and writing data
							byte[] buffer = new byte[4096];
							int bytesRead;
				
							// Read the input stream and write to the output file
							while ((bytesRead = inputStream.read(buffer)) != -1) 
							{
								outputStream.write(buffer, 0, bytesRead);
							}
				
							res = "Success";
                        Logger.log("PDF saved to: " + outputFilePath, logName, "ApiHandler", null, Logger.INFO, groupId);
                    }
                } else {
                	res = "Failed";
                    Logger.log("No PDF content returned.", logName, "ApiHandler", null, Logger.INFO, groupId);
                }
            }
        } 
		catch (Throwable e) 
		{
           Logger.log("E001 : Error in getting Response for API : ", logName, "ApiHandler", e, Logger.CRITICAL, groupId);
        }
		
		return res;
	}
}
