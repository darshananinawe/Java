package com.api.remitGuru.component.util;

import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

import org.json.JSONObject;

import com.api.remitGuru.web.controller.IntegrationsController;
import com.mastercard.developer.encryption.JweConfig;
import com.mastercard.developer.encryption.JweConfigBuilder;
import com.mastercard.developer.encryption.JweEncryption;
import com.mastercard.developer.signers.OkHttpSigner;
import com.mastercard.developer.utils.AuthenticationUtils;
import com.mastercard.developer.utils.EncryptionUtils;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MCBPaymentApiClient {

	Certificate encryptionCertificate;
    PrivateKey decryptionKey;
    JweConfig config;
    String encryptedPayload = "";
    String path = EnvProperties.getValue("MCB_CONFIG_FILE_PATH"); // PATH/

	public JweConfig getConfigObject(String groupId, String decryptionUserId,String decryptionPassword)
	{
		try
		{
			if(groupId.equalsIgnoreCase("MCPP"))
			{
				encryptionCertificate = EncryptionUtils.loadEncryptionCertificate(path + groupId.toUpperCase() + "/" +"MastercardSendCrossBorderClientEnc1660636103488.pem");
				decryptionKey = EncryptionUtils.loadDecryptionKey(path + groupId.toUpperCase() + "/" + "fableremit-encryption-mc.p12",decryptionUserId,decryptionPassword);
			}
			else if(groupId.equalsIgnoreCase("FDB"))
			{
				encryptionCertificate = EncryptionUtils.loadEncryptionCertificate(path + groupId.toUpperCase() + "/" +"MastercardSendCrossBorderClientEnc1674112537.pem");
				decryptionKey = EncryptionUtils.loadDecryptionKey(path + groupId.toUpperCase() + "/" + "fableFidelity-encryption-mc.p12",decryptionUserId,decryptionPassword);
			}
			else if(groupId.equalsIgnoreCase("BCP"))
			{
				encryptionCertificate = EncryptionUtils.loadEncryptionCertificate(path + groupId.toUpperCase() + "/" +"MastercardSendCrossBorderClientEnc1660636103488.pem");
				decryptionKey = EncryptionUtils.loadDecryptionKey(path + groupId.toUpperCase() + "/" + "fableFidelity-encryption-mc.p12",decryptionUserId,decryptionPassword);
			}
			else if(groupId.equalsIgnoreCase("BT"))
			{
				encryptionCertificate = EncryptionUtils.loadEncryptionCertificate(path + groupId.toUpperCase() + "/" +"MastercardSendCrossBorderClientEnc1660636103488.pem");
				decryptionKey = EncryptionUtils.loadDecryptionKey(path + groupId.toUpperCase() + "/" + "fableremit-encryption-mc.p12",decryptionUserId,decryptionPassword);
			}
			else
			{
				encryptionCertificate = EncryptionUtils.loadEncryptionCertificate(path + "MastercardSendCrossBorderClientEnc1660636103488.pem");
				decryptionKey = EncryptionUtils.loadDecryptionKey(path + "fableremit-encryption-mc.p12",decryptionUserId,decryptionPassword);
			}

	        config=JweConfigBuilder.aJweEncryptionConfig()
	                    .withEncryptionCertificate(encryptionCertificate)
	                    .withDecryptionKey(decryptionKey)
	                    .withEncryptionPath("$", "$.encrypted_payload")
	                    .withDecryptionPath("$.body.encrypted_payload.data", "$")
	                    .withEncryptedValueFieldName("data")
	                    .build();

		 }
		 catch(Throwable t)
		 {
			 Logger.log( "4003 Error in getConfigObject() for GroupId:"+groupId, "MCBPaymentApiClient.java","MCBPaymentApiClient", t, Logger.CRITICAL, groupId);
		 }
		return config;
	}

	public String executeAPI(String groupId, String requestString, String serviceUrl, String method,String headers,boolean encryptedPayLoadFlag)
	{
		Logger.log("Inside executeAPI() groupId:"+groupId+" serviceUrl:"+serviceUrl+" method:"+method, "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);

		String response = "", keyStorePath = "";

		try
		{

			String partnerId = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "";
			encryptedPayload = "";

			if(groupId.equalsIgnoreCase("MCPP"))
			{
				keyStorePath = path + groupId.toUpperCase() + "/" + "Fable_Fintech-sandbox.p12";
			}
			else if(groupId.equalsIgnoreCase("FDB"))
			{
				keyStorePath = path + groupId.toUpperCase() + "/" + "Fidelity_Bank-sandbox.p12";
			}
			else if(groupId.equalsIgnoreCase("BCP"))
			{
				keyStorePath = path + groupId.toUpperCase() + "/" + "Fable_Fintech-sandbox.p12";
			}
			else if(groupId.equalsIgnoreCase("BT"))
			{
				keyStorePath = path + groupId.toUpperCase() + "/" + "Fable_Fintech-sandbox.p12";
			}
			else
			{
				keyStorePath = path + "Fable_Fintech-sandbox.p12";
			}

			Logger.log("keyStorePath:"+keyStorePath+ " for GroupId:" +groupId, "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);

			PrivateKey signingKey = null;

			HashMap<String,String> propMap = new HashMap<String,String>();

			IntegrationsController intgCntrl = new IntegrationsController();

			try
			{
				propMap = intgCntrl.getApiPropDetails(groupId,"MCB_PAYMENT");
			}
			catch(Throwable t)
			{
				Logger.log( "4003 Error in executeAPI() ", "MCBPaymentApiClient.java","MCBPaymentApiClient", t, Logger.CRITICAL, groupId);
			}

			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");
				consumerKey 		= propMap.get("consumerKey") == null ? "" :  propMap.get("consumerKey");
				keyAlias 			= propMap.get("keyAlias") == null ? "" :  propMap.get("keyAlias");
				keyStorePassword 	= propMap.get("keyStorePassword") == null ? "" :  propMap.get("keyStorePassword");
				decryptionKeyUserId = propMap.get("decryptionKeyUserId") == null ? "" :  propMap.get("decryptionKeyUserId");
				decryptionKeyPassword = propMap.get("decryptionKeyPassword") == null ? "" :  propMap.get("decryptionKeyPassword");

				Logger.log("partnerId:"+partnerId+" consumerKey:"+consumerKey+" keyAlias:"+keyAlias+" decryptionKeyUserId:"+decryptionKeyUserId, "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);
			}
			else
			{
				Logger.log(" Api  properties not found : " , "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);
			}

			try
			{
				if(!keyStorePath.equals("") && !keyAlias.equals("")  && !keyStorePassword.equals(""))
				{
					signingKey = getSigningKey(groupId,keyStorePath,keyAlias, keyStorePassword);
				}
				else
				{
					Logger.log("GetSigningKey configuration values are blank : " , "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while Creating signing Key for MasterCard " , "MCBPaymentApiClient.java","MCBPaymentApiClient", t, Logger.CRITICAL, groupId);
			}

			try
			{
				if(!"".equals(decryptionKeyUserId) && !"".equals(decryptionKeyPassword) )
				{
					config = getConfigObject(groupId, decryptionKeyUserId, decryptionKeyPassword);
				}
				else
				{
					Logger.log("either decryptionKeyUserId or decryptionKeyPassword values are blank : " , "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while Creating Configuration Object for MasterCard " , "MCBPaymentApiClient.java","MCBPaymentApiClient", t, Logger.CRITICAL, groupId);
			}

			try
			{

				if(config != null && !"".equals(requestString) && null !=requestString)
				{
					if(encryptedPayLoadFlag)
					{
						encryptedPayload = JweEncryption.encryptPayload(requestString, config);
						Logger.log("encryptedPayload generated successfully  encryptedPayload :"+encryptedPayload , "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);
					}
					else
					{
						encryptedPayload = requestString;
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while Creating Encryption Payload for MasterCard " , "MCBPaymentApiClient.java","MCBPaymentApiClient", t, Logger.CRITICAL, groupId);
			}

			try
			{
				if(signingKey != null)
				{
					response = executeAPI3(groupId, serviceUrl, method, headers, encryptedPayload, consumerKey, signingKey);

					Logger.log("encryptedResponse :"+ response, "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);

					if(response != null && !response.equals(""))
					{
						String payload = JweEncryption.decryptPayload(response, config);
						response = payload;
						
						Logger.log("decrypted response :"+ response, "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in executing executeAPI3() for MasterCard " , "MCBPaymentApiClient.java","MCBPaymentApiClient", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in executing executeAPI() for MasterCard " , "MCBPaymentApiClient.java","MCBPaymentApiClient", t, Logger.CRITICAL, groupId);
		}
		return response;
	}

	public String executeAPI3(String groupId, String serviceUrl, String method, String headers, String payload, String consumerKey , PrivateKey signingKey)
    {
		Logger.log("Inside executeAPI3 Started for groupId :"+groupId+": serviceUrl :"+serviceUrl+": method :"+method+":headers:"+headers+":consumerKey:"+consumerKey, "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO, groupId);

		try
        {
			OkHttpClient client = new OkHttpClient.Builder()
					.connectTimeout(30, TimeUnit.SECONDS)
					.readTimeout(60, TimeUnit.SECONDS)
					.writeTimeout(30, TimeUnit.SECONDS)
					.build();

			MediaType JSON = MediaType.parse("application/json; charset=utf-8");

            if("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method))
            {
            	RequestBody body = RequestBody.create(payload, JSON);
            	
                Request.Builder requestBuilder = new Request.Builder()
                        .url(serviceUrl)
                        .post(body);
                
                if("PUT".equalsIgnoreCase(method))
                {
                	requestBuilder = new Request.Builder()
                            .url(serviceUrl)
                            .put(body);
                }

                JSONObject jsonHeaders = new JSONObject(headers);

                Iterator<String> iterator = jsonHeaders.keys();

                while(iterator.hasNext())
                {
                	   String key = iterator.next();
                	   requestBuilder.addHeader(key, jsonHeaders.getString(key));
                }

                OkHttpSigner signer = new OkHttpSigner(consumerKey, signingKey);
                signer.sign(requestBuilder);

                Request request = requestBuilder.build();

               try (Response response = client.newCall(request).execute()) {
                    Logger.log("HTTP STATUS CODE: " + response.code() , "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);
                    String responseBody = response.body() != null ? response.body().string() : "";
                    
                    String finalResponse = "{\"code\": \""+ response.code() +"\", \"X-Src-Cx-Flow-Id\":\""+ response.headers("X-Src-Cx-Flow-Id") +"\",\"body\":"+ responseBody +"}";
                    
                    Logger.log("finalResponse: " + finalResponse , "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);

                    return finalResponse;
                    
                    //return "{\"code\": \""+ response.code() +"\", \"X-Src-Cx-Flow-Id\":\""+ response.headers("X-Src-Cx-Flow-Id") +"\",\"body\":"+ responseBody +"}";
                }
                catch(Throwable t)
        		{
        			Logger.log("Error in POST method while parsing response for MasterCard " , "MCBPaymentApiClient.java","MCBPaymentApiClient", t, Logger.CRITICAL, groupId);
        		}
            }
            else
            {
            	if(null != payload && !"".equals(payload))
            	{
            		serviceUrl = serviceUrl+payload; 
            	}
            	
                Request.Builder requestBuilder = new Request.Builder()
                        .url(serviceUrl)
                        .get();

                JSONObject jsonHeaders = new JSONObject(headers);

                Iterator<String> iterator = jsonHeaders.keys();

                while(iterator.hasNext())
                {
                	   String key = iterator.next();
                	   requestBuilder.addHeader(key, jsonHeaders.getString(key));
                }

                OkHttpSigner signer = new OkHttpSigner(consumerKey, signingKey);
                signer.sign(requestBuilder);

                Request request = requestBuilder.build();

                try (Response response = client.newCall(request).execute()) {
                    Logger.log("HTTP STATUS CODE: " + response.code() , "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);
                    String responseBody = response.body() != null ? response.body().string() : "";
                    
                    String finalResponse = "{\"code\": \""+ response.code() +"\", \"X-Src-Cx-Flow-Id\":\""+ response.headers("X-Src-Cx-Flow-Id") +"\",\"body\":"+ responseBody +"}";
                    
                    Logger.log("finalResponse: " + finalResponse , "MCBPaymentApiClient.java", "MCBPaymentApiClient", null, Logger.INFO,groupId);

                    return finalResponse;
                }
                catch(Throwable t)
        		{
        			Logger.log("Error in GET method while parsing response for MasterCard " , "MCBPaymentApiClient.java","MCBPaymentApiClient", t, Logger.CRITICAL, groupId);
        		}
            }

        }
		catch(Throwable t)
		{
			Logger.log("Error in executeAPI3() method for MasterCard " , "MCBPaymentApiClient.java","MCBPaymentApiClient", t, Logger.CRITICAL, groupId);
			 return  null;
		}
        return  null;
    }

	public PrivateKey getSigningKey(String groupId,String p12filepath, String keyAlias, String keyStorePassword)
    {
        try
        {
            PrivateKey signingKey = AuthenticationUtils.loadSigningKey(p12filepath,keyAlias,keyStorePassword);
            return  signingKey;
        }
        catch(Throwable t)
		{
			Logger.log("Error in getSigningKey() method for MasterCard " , "MCBPaymentApiClient.java","MCBPaymentApiClient", t, Logger.CRITICAL, groupId);
			 return  null;
		}
    }
}
