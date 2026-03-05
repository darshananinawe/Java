package com.api.oneRemit.msad.auth;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.io.Charsets;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.NameValuePair;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.ResponseHandler;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.fasterxml.jackson.databind.ObjectMapper;

public class AzureADAuth {

	private ADResponse adResponse;
	CloseableHttpClient client = HttpClients.createDefault();
	
	public ADResponse authorize(Auth auth) {

		 String path = "/" + auth.getTenant() + "/oauth2/v2.0/token";
		 
		 String username = "" , password = "";
		 String host =  EnvProperties.getPropertyValue("azureproxy_host") == null ? "" : EnvProperties.getPropertyValue("azureproxy_host") ;
		 String azureUrl =  EnvProperties.getPropertyValue("azure_url") == null ? "" : EnvProperties.getPropertyValue("azure_url") ;
		 int port =  Integer.parseInt(EnvProperties.getPropertyValue("azureproxy_port") == null ? "0" : EnvProperties.getPropertyValue("azureproxy_port"));
		 String nonProxyhost =  EnvProperties.getPropertyValue("nonProxyhost") == null ? "" : EnvProperties.getPropertyValue("nonProxyhost");

		/*Logger.log("auth.getGroupId():"+auth.getGroupId()+":", "AzureADAuth.java","AzureADAuth", null, Logger.INFO);
			
		String  apiName ="AZURE_AD",host="";
		int  port = 0;
		HashMap<String,String> propMap = new HashMap<String,String>();
		
		try
		{
			IntegrationsController intgCntrl = new IntegrationsController();
			propMap = intgCntrl.getApiPropDetails(auth.getGroupId(),apiName);
		}
		catch(Throwable t)
		{	
			Logger.log(" Error while calling Azure Property Api AzureADAuth() : " , "AzureADAuth.java","AzureADAuth", t, Logger.CRITICAL);
		}
		
		Logger.log("Integration Property details :"+propMap+":", "AzureADAuth.java","AzureADAuth", null, Logger.INFO);
		
		if(null != propMap && propMap.size() > 0)
		{
			host = propMap.get("azureproxy_host") == null ? "" : propMap.get("azureproxy_host");
			port = Integer.parseInt(propMap.get("azureproxy_port") == null ? "0" : propMap.get("azureproxy_port"));
		}	*/
		
		 CredentialsProvider credentialsProvider = new BasicCredentialsProvider();   
		 
		 Logger.log("Log 1 host :"+host+": port :"+port +": username :"+username, "AzureADAuth.java", "AzureADAuth", null, Logger.INFO);

		 credentialsProvider.setCredentials(new AuthScope(host, port),new UsernamePasswordCredentials(username, password));

		 Logger.log("Log 2 host :"+host+": port :"+port +": username :"+username, "AzureADAuth.java", "AzureADAuth", null, Logger.INFO);
		 
		 HttpHost proxyHost = new HttpHost(host, port, "http");
		 
		 Logger.log("Log 3 host :"+host+": port :"+port +": username :"+username, "AzureADAuth.java", "AzureADAuth", null, Logger.INFO);
		   
		 HttpClientBuilder clientBuilder = HttpClients.custom();
		 clientBuilder= clientBuilder.setDefaultCredentialsProvider(credentialsProvider).setProxy(proxyHost);
		 client = clientBuilder.build();

		 //Setting the proxy
		 RequestConfig.Builder reqconfigconbuilder= RequestConfig.custom();
		 reqconfigconbuilder = reqconfigconbuilder.setProxy(proxyHost);
		 RequestConfig config = reqconfigconbuilder.build();
		
		 List<NameValuePair> form = new ArrayList<>();
		 form.add(new BasicNameValuePair("client_id", auth.getClientId()));
		 form.add(new BasicNameValuePair("client_secret", auth.getSecret()));
		 form.add(new BasicNameValuePair("grant_type", auth.getGrantType()));
		 form.add(new BasicNameValuePair("scope", auth.getScope()));
		 form.add(new BasicNameValuePair("username", auth.getUsername()));
		 form.add(new BasicNameValuePair("password", auth.getPassword()));
			
		 Logger.log("host :"+host+": port :"+port, "AzureADAuth.java", "AzureADAuth", null, Logger.INFO);
		
		 UrlEncodedFormEntity entity = new UrlEncodedFormEntity(form, Charsets.UTF_8);
		 
		 HttpPost httpPost = new HttpPost(azureUrl + path);//"https://login.microsoftonline.com"
		 httpPost.setEntity(entity);
		 httpPost.setConfig(config);
		 
		ResponseHandler<String> responseHandler = response -> {
			int statusCode = response.getStatusLine().getStatusCode();
			
			Logger.log("statusCode :"+statusCode+": response :"+response+" for user"+auth.getUsername(), "AzureADAuth.java", "AzureADAuth", null, Logger.INFO);

			if(statusCode == 200) {
				HttpEntity responseEntity = response.getEntity();
				String res = EntityUtils.toString(responseEntity);
				ObjectMapper mapper = new ObjectMapper();
				ADResponse adResponse = mapper
						.readValue(res, SuccessResponse.class);

				this.adResponse = adResponse;
				//getUserDetails(((SuccessResponse) adResponse).getAccess_token());
				Logger.log("Success for : "+auth.getUsername()+". Status code is 200.", "AzureADAuth.java", "AzureADAuth", null, Logger.INFO);
				Logger.log("response.getEntity() : "+response.getEntity()+" in Status code is 200.", "AzureADAuth.java", "AzureADAuth", null, Logger.INFO);

				return res;

			}else if(statusCode == 400) {

				HttpEntity responseEntity = response.getEntity();
				String res = EntityUtils.toString(responseEntity);
				ObjectMapper mapper = new ObjectMapper();
				ADResponse adResponse = mapper.readValue(res, ErrorResponse.class);
				this.adResponse = adResponse;

				Logger.log("Status code is 400 for "+auth.getUsername()+"\n. Response : "+ res, "AzureADAuth.java", "AzureADAuth", null, Logger.INFO);
				Logger.log("response.getEntity() : "+response.getEntity()+" in Status code is 200.", "AzureADAuth.java", "AzureADAuth", null, Logger.INFO);

				return res;
			}
			else {
				
				HttpEntity responseEntity = response.getEntity();
				String res = EntityUtils.toString(responseEntity);
				Logger.log("Status code is not 200 for "+auth.getUsername()+"\n. Response : "+ res +":statusCode:"+statusCode, "AzureADAuth.java", "AzureADAuth", null, Logger.INFO);
				Logger.log("response.getEntity() : "+response.getEntity()+" in Status code is not 400 or 200", "AzureADAuth.java", "AzureADAuth", null, Logger.INFO);


				throw new RuntimeException("Error logging in user :"+auth.getUsername()+"\n. Cause: AD return non-success response code");
			}
		};
		
		
		try {
			client.execute(httpPost,responseHandler);
			return this.adResponse;
						
		} catch (IOException e) {
			Logger.log("Exception ", "AzureADAuth.java", "AzureADAuth", e, Logger.CRITICAL);
			throw new RuntimeException("Error logging in user",e);
		}
		
	}

	private void getUserDetails(String access_token) {
		HttpGet httpGet = new HttpGet("https://graph.microsoft.com/v1.0/me");
		httpGet.setHeader("Authorization", "Bearer "+access_token);

		ResponseHandler<String> responseHandler = response -> {
			int statusCode = response.getStatusLine().getStatusCode();
			if(statusCode == 200) {
				HttpEntity responseEntity = response.getEntity();
				String res = EntityUtils.toString(responseEntity);
				
				ObjectMapper mapper = new ObjectMapper();
				
				ADUserInfo userInfo = mapper.readValue(res, ADUserInfo.class);
				updateUserInfo(userInfo);
				return res;

			}
			else {
				
				HttpEntity responseEntity = response.getEntity();
				String res = EntityUtils.toString(responseEntity);
				Logger.log("Status code is not 200. Response : "+ res, "AzureADAuth.java", "AzureADAuth", null, Logger.INFO);
				throw new RuntimeException("Error getting user info");
			}
		};
		try {
			client.execute(httpGet,responseHandler);		
		} catch (IOException e) {
			Logger.log("Error loging in. : ", "AzureADAuth.java", "AzureADAuth", e, Logger.CRITICAL);

			throw new RuntimeException("Error getting user info");
		}
		
	}


	private void updateUserInfo(ADUserInfo userInfo) {
		// TODO update user table 
		
	}

	/*-
	 * Auth auth = AzureADAuth.builder()
	 * .clientId("***-aaa1-47****3-a07***a-*******d0f") 
	 * .scope("User.read")
	 * .tenant("***-1d64-4a***7-a3******d-********1971")
	 * .username("B*N26****@ext.*****bank.com")
	 * .password("******")
	 * .clientSecret("****-S_I-KC**7~Q9S.~*******60k") 
	 * .build();
	 * 
	 */
	public static AuthBuilder builder() {
		return new AuthBuilder();
	}

}
