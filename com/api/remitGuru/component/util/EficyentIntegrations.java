package com.api.remitGuru.component.util;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.api.remitGuru.web.controller.EficyentIntegrationsController;

import org.json.JSONArray;
import org.json.JSONObject;


public class EficyentIntegrations {

	static String propApiName = "EFICYENT_INTEGRATIONS";

	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
	LocalDateTime now = LocalDateTime.now();
	String requestDate = dtf.format(now);

	EficyentIntegrationsController eficyentCnt = new EficyentIntegrationsController();


	// ==================== AUTH TOKEN HELPER ====================

	public String generateAuthToken(String groupId, HashMap<String,String> propMap)
	{
		String apiName		= "EFICYENT_LOGIN";
		String accessToken	= "";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			String readTimeOut = "", connectionTimeOut = "", email = "", password = "", deviceId = "", deviceType = "";

			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				email				= propMap.get("email") == null ? "" : propMap.get("email");
				password			= propMap.get("password") == null ? "" : propMap.get("password");
				deviceId			= propMap.get("device_id") == null ? "" : propMap.get("device_id");
				deviceType			= propMap.get("device_type") == null ? "" : propMap.get("device_type");
			}
			else
			{
				Logger.log("generateAuthToken Api properties not found:", "EficyentIntegrations.java", apiName, null, Logger.DEBUG, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);

			// formdata body for login
			HashMap<String,String> formDataMap = new HashMap<String, String>();
			formDataMap.put("email", email);
			formDataMap.put("password", password);
			formDataMap.put("device_id", deviceId);
			formDataMap.put("device_type", deviceType);

			api.setFormUrlEncodedRequestBodyData(formDataMap);

			String res = "";

			Logger.log("getURl() :" + api.getApiUrl() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("getRequestBody() :"+api.getRequestBody(), "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log(apiName + " api stopped : " + api.toString(), "EficyentIntegrations.java", apiName, null, Logger.INFO, groupId);
			}

			Logger.log("res :" + res, "EficyentIntegrations.java", apiName, null, Logger.INFO, groupId);

			if(null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				HashMap<String, String> resultHM = new HashMap<String, String>();
				ArrayList<String> reqData = new ArrayList<String>();
				String apiResponseStatus="",apiResponseCode="";
				
				reqData.add(res);
				
				try 
				{
					resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
						
					Logger.log("Parsed Response : " + resultHM , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);							
						
					apiResponseStatus	= resultHM.get("success") == null ? "" : resultHM.get("success") ;
					apiResponseCode		= resultHM.get("code") == null ? "" : resultHM.get("code") ;

					Logger.log("apiResponseStatus:" +apiResponseStatus , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);	
					Logger.log("apiResponseCode:" +apiResponseCode , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);	

					if ("true".equalsIgnoreCase(apiResponseStatus))
					{
						String dataBlock= resultHM.get("data") == null ? "" : resultHM.get("data") ;
						
						try 
						{
							reqData = new ArrayList<String>();
							HashMap<String,String> dataMap = new HashMap<>();	
							reqData.add(dataBlock);
									
							try
							{
								dataMap = trjsonp.readJSONRequestData(reqData);	
							}
							catch(Throwable t)
							{	
								Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
							}
									
							if (null != dataMap && dataMap.size()>0) 
							{
								accessToken=  dataMap.get("access_token") == null ? "" : dataMap.get("access_token") ;
							}
						}
						catch (Throwable t) 
						{
							Logger.log("Error while calling parseResponse card", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else 
					{
						//failed status
						String errorDescription 	=  resultHM.get("error") == null ? "" : resultHM.get("error") ;
						String errorCode 			=  resultHM.get("error_code") == null ? "" : resultHM.get("error_code") ;

						Logger.log("errorDescription:" +errorDescription , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);	
						Logger.log("errorCode:" +errorCode , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);	

					}
				}
				catch(Throwable t)
				{
					Logger.log("Error parsing auth token response", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
		}
		else
		{
			Logger.log("generateAuthToken Integration stopped : " + api.toString(), "EficyentIntegrations.java", apiName, null, Logger.INFO, groupId);
		}

		return accessToken;
	}

	public static HashMap<String,String> generateSecurityHeaders(
            String urlPath,
            String bodyObj,
            String saltKey,
            String privateKeyPEM
    ) throws Exception {
		HashMap<String, String> respResult = new HashMap<String, String>();

        // Step 1: Generate Unix timestamp (seconds)
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);

        // Step 2: Build plainText = urlPath + JSON.stringify(bodyObj) + timestamp + saltKey
        String plainText = urlPath + bodyObj + timestamp + saltKey;
        
        // Step 3: HMAC-SHA256 of plainText using saltKey → hex string
        String hmacHash = hmacSHA256Hex(plainText, saltKey);

        // Step 4: RSA Sign (RSASSA-PKCS1-v1_5 / SHA-256) the hmacHash using private key
        String signatureBase64 = rsaSign(hmacHash, privateKeyPEM);

        // Step 5: Generate a random nonce (UUID)
        String nonce = UUID.randomUUID().toString();

        respResult.put("apiSignature", signatureBase64);
        respResult.put("apiTimestamp", timestamp);
        respResult.put("apiNonce", nonce);
        
        return respResult;
    }
	
    private static String hmacSHA256Hex(String data, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(
            key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"
        );
        mac.init(secretKey);
        byte[] hmacBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));

        // Convert to hex string
        StringBuilder hexBuilder = new StringBuilder();
        for (byte b : hmacBytes) {
            hexBuilder.append(String.format("%02x", b));
        }
        return hexBuilder.toString();
    }

    private static String rsaSign(String data, String privateKeyPEM) throws Exception {
        // Strip PEM headers and whitespace
        String pemBody = privateKeyPEM
            .replaceAll("-----[^-]+-----", "")
            .replaceAll("\\s+", "");

        byte[] keyBytes = Base64.getDecoder().decode(pemBody);

        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = keyFactory.generatePrivate(keySpec);

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(data.getBytes(StandardCharsets.UTF_8));

        byte[] signedBytes = signature.sign();
        return Base64.getEncoder().encodeToString(signedBytes);
    }


	// ==================== 3. STEP TWO (Individual KYC) ====================
	public HashMap<String,String> eficyentStepTwo(ArrayList<String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName		= "EFICYENT_STEP_TWO";
		String apiStatus	= "F";
		String groupId		= exData.get(0) == null ? "" : exData.get(0);
		String userId		= exData.get(1) == null ? "" : exData.get(1);
		String eficyentUserId = exData.get(2) == null ? "" : exData.get(2);
		String title		= exData.get(3) == null ? "" : exData.get(3);
		String firstName	= exData.get(4) == null ? "" : exData.get(4);
		String middleName	= exData.get(5) == null ? "" : exData.get(5);
		String lastName		= exData.get(6) == null ? "" : exData.get(6);
		String dob			= exData.get(7) == null ? "" : exData.get(7);
		String address1		= exData.get(8) == null ? "" : exData.get(8);
		String address2		= exData.get(9) == null ? "" : exData.get(9);
		String country		= exData.get(10) == null ? "" : exData.get(10);
		String city			= exData.get(11) == null ? "" : exData.get(11);
		String state		= exData.get(12) == null ? "" : exData.get(12);
		String postalCode	= exData.get(13) == null ? "" : exData.get(13);
		String purposeOfTransactions = exData.get(14) == null ? "" : exData.get(14);
		String idType		= exData.get(15) == null ? "" : exData.get(15);
		String idNumber		= exData.get(16) == null ? "" : exData.get(16);
		String profession	= exData.get(17) == null ? "" : exData.get(17);
		String gender		= exData.get(18) == null ? "" : exData.get(18);
		String sourceOfFund	= exData.get(19) == null ? "" : exData.get(19);

		String res = "";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "", errorCode = "", errorDescription = "";
			String responseCode = "",onboardingStep = "",deviceType="";
			String apiKey="",apiUrl="",saltKey="",privateKeyPEM="",merchantId="";
			String apiSignature="",apiNonce="",apiTimeStamp="";

			//get Api Details
			try
			{
				propMap = eficyentCnt.getApiPropDetails(api.getGroupId(), propApiName);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				deviceType 			= propMap.get("deviceType") == null ? "ios" : propMap.get("deviceType");
				apiKey 				= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiUrl 				= propMap.get(apiName+"_url") == null ? "" : propMap.get(apiName+"_url");
				saltKey 			= propMap.get("saltKey") == null ? "" : propMap.get("saltKey");
				privateKeyPEM 		= propMap.get("privateKeyPEM") == null ? "" : propMap.get("privateKeyPEM");
				merchantId 			= propMap.get("merchantId") == null ? "" : propMap.get("merchantId");
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//generate Auth Token
			String authToken="";
			try
			{
				authToken = generateAuthToken(groupId,propMap);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(title);					//0
			reqValueList.add(firstName);				//1
			reqValueList.add(middleName);				//2
			reqValueList.add(lastName);					//3
			reqValueList.add(dob);						//4
			reqValueList.add(address1);					//5
			reqValueList.add(address2);					//6
			reqValueList.add(country);					//7
			reqValueList.add(city);						//8
			reqValueList.add(state);					//9
			reqValueList.add(postalCode);				//10
			reqValueList.add(purposeOfTransactions);	//11
			reqValueList.add(idType);					//12
			reqValueList.add(idNumber);					//13
			reqValueList.add(profession);				//14
			reqValueList.add(gender);					//15
			reqValueList.add(sourceOfFund);				//16

			api.setReqValueList(reqValueList);
			api.setRequestBodyData();

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//get signature
			Map<String,String> securityHeaders = new HashMap<String, String>();

			try
			{
				securityHeaders = generateSecurityHeaders(apiUrl,api.getRequestBody(),saltKey,privateKeyPEM);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting securityHeaders ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("securityHeaders :"+securityHeaders.size(), "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			if(null != securityHeaders && securityHeaders.size() > 0)
			{
				apiSignature 	= securityHeaders.get("apiSignature") == null ? "" : securityHeaders.get("apiSignature");
				apiTimeStamp 	= securityHeaders.get("apiTimestamp") == null ? "" : securityHeaders.get("apiTimestamp");
				apiNonce 		= securityHeaders.get("apiNonce") == null ? "" : securityHeaders.get("apiNonce");
			}
			Logger.log("apiSignature :" + apiSignature , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiTimeStamp :" + apiTimeStamp , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiNonce :" + apiNonce , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//Headers

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("X-Merchant-Id", merchantId);
			reqPropertyMap.put("X-Api-Key", apiKey);
			reqPropertyMap.put("X-Api-Signature", apiSignature);
			reqPropertyMap.put("X-Api-Timestamp", apiTimeStamp);
			reqPropertyMap.put("X-Api-Nonce", apiNonce);
			reqPropertyMap.put("X-User-Id", eficyentUserId);
			api.setReqPropertyMap(reqPropertyMap);


			// insert request to DB
			ArrayList<String> insertReqData = new ArrayList<String>();
			insertReqData.add(groupId);					//0
			insertReqData.add(userId);					//1
			insertReqData.add(apiName);					//2
			insertReqData.add(api.getReqMethod());		//3
			insertReqData.add(api.getApiUrl());			//4
			insertReqData.add(api.getRequestBody());	//5
			insertReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6

			int insertResult = -1;
			try
			{
				insertResult = eficyentCnt.insertEficyentStepTwo(insertReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in calling insertEficyentStepTwo()", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
			}

			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EficyentIntegrations.java", apiName, null, Logger.INFO, groupId);
				}

				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					String apiResponseStatus="";

					reqData.add(res);

					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap

						Logger.log("Parsed Response : " + resultHM , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						apiResponseStatus	= resultHM.get("success") == null ? "" : resultHM.get("success") ;
						responseCode		= resultHM.get("code") == null ? "" : resultHM.get("code") ;

						respResult.put("apiResponseStatus", apiResponseStatus);
						respResult.put("responseCode", responseCode);

						Logger.log("apiResponseStatus:" +apiResponseStatus , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						if ("true".equalsIgnoreCase(apiResponseStatus))
						{
							String dataBlock= resultHM.get("data") == null ? "" : resultHM.get("data") ;
							apiStatus="S";

							try
							{
								reqData = new ArrayList<String>();
								HashMap<String,String> dataMap = new HashMap<>();
								reqData.add(dataBlock);

								try
								{
									dataMap = trjsonp.readJSONRequestData(reqData);
								}
								catch(Throwable t)
								{
									Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
								}

								if (null != dataMap && dataMap.size()>0)
								{
									String userBlock=  dataMap.get("user") == null ? "" : dataMap.get("user") ;

									if (null != userBlock && !"".equalsIgnoreCase(userBlock))
									{
										reqData = new ArrayList<String>();
										HashMap<String,String> userMap = new HashMap<>();
										reqData.add(userBlock);

										try
										{
											userMap = trjsonp.readJSONRequestData(reqData);
										}
										catch(Throwable t)
										{
											Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
										}
										if (null != userMap && userMap.size()>0)
										{
											onboardingStep =  userMap.get("onboarding_step") == null ? "" : userMap.get("onboarding_step") ;
											apiStatus= "S";
										}
									}
								}
							}
							catch (Throwable t)
							{
								Logger.log("Error while calling parseResponse card", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
							}
							respResult.put("onboardingStep", onboardingStep);
							respResult.put("apiStatus", apiStatus);
						}
						else
						{
							//failed status
							errorDescription 	=  resultHM.get("error") == null ? "" : resultHM.get("error") ;
							errorCode 			=  resultHM.get("error_code") == null ? "" : resultHM.get("error_code") ;

							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Response- Error in read Error Response", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
					}

					respResult.put("apiStatus", apiStatus);
					respResult.put("status", apiResponseStatus);
				}

				ArrayList<String> updateReqData = new ArrayList<String>();
				updateReqData.add(groupId);				//0
				updateReqData.add(userId);				//1
				updateReqData.add("" + insertResult);	//2
				updateReqData.add(res);					//3
				updateReqData.add(apiStatus);			//4
				updateReqData.add(responseCode);		//5
				updateReqData.add(errorCode);			//6
				updateReqData.add(errorDescription);	//7
				updateReqData.add(onboardingStep);		//8

				try
				{
					eficyentCnt.updateEficyentStepTwo(updateReqData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEficyentStepTwo", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
		}

		return respResult;
	}


	// ==================== 5. CREATE QUOTE ====================
	public HashMap<String,String> eficyentCreateQuote(ArrayList<String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName		= "EFICYENT_CREATE_QUOTE";
		String apiStatus	= "F";
		String groupId		= exData.get(0) == null ? "" : exData.get(0);
		String userId		= exData.get(1) == null ? "" : exData.get(1);
		String eficyentUserId = exData.get(2) == null ? "" : exData.get(2);
		String rgtn			= exData.get(3) == null ? "" : exData.get(3);
		String recvNickName	= exData.get(4) == null ? "" : exData.get(4);
		String sendCountry	= exData.get(5) == null ? "" : exData.get(5);
		String sendCurrency	= exData.get(6) == null ? "" : exData.get(6);
		String recvCountry	= exData.get(7) == null ? "" : exData.get(7);
		String recvCurrency	= exData.get(8) == null ? "" : exData.get(8);
		String amount		= exData.get(9) == null ? "" : exData.get(9);
		String recipientType = exData.get(10) == null ? "" : exData.get(10);
		String eficyentRecipientId = exData.get(11) == null ? "" : exData.get(11);
		String enterAmountCurrency = exData.get(12) == null ? "" : exData.get(12);

		// Determine quote type: if enterAmountCurrency == recvCurrency then REVERSE else FORWARD
		String quoteType = recvCurrency.equalsIgnoreCase(enterAmountCurrency) ? "REVERSE" : "FORWARD";

		String res = "";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "", errorCode = "", errorDescription = "";
			String responseCode = "",eficyentQuoteID = "";
			String apiKey="",apiUrl="",saltKey="",privateKeyPEM="",merchantId="";
			String apiSignature="",apiNonce="",apiTimeStamp="";

			//get Api Details
			try
			{
				propMap = eficyentCnt.getApiPropDetails(api.getGroupId(), propApiName);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey 				= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiUrl 				= propMap.get(apiName+"_url") == null ? "" : propMap.get(apiName+"_url");
				saltKey 			= propMap.get("saltKey") == null ? "" : propMap.get("saltKey");
				privateKeyPEM 		= propMap.get("privateKeyPEM") == null ? "" : propMap.get("privateKeyPEM");
				merchantId 			= propMap.get("merchantId") == null ? "" : propMap.get("merchantId");
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//generate Auth Token
			String authToken="";
			try
			{
				authToken = generateAuthToken(groupId,propMap);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			// formdata body
			HashMap<String,String> formDataMap = new HashMap<String, String>();
			formDataMap.put("amount", amount);
			formDataMap.put("recipient_type", recipientType);
			formDataMap.put("recipient_country", recvCountry);
			formDataMap.put("receiving_currency", recvCurrency);
			formDataMap.put("bank_account_id", eficyentRecipientId);
			formDataMap.put("quote_type", quoteType);

			api.setFormUrlEncodedRequestBodyData(formDataMap);

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//get signature
			Map<String,String> securityHeaders = new HashMap<String, String>();

			try
			{
				securityHeaders = generateSecurityHeaders(apiUrl,api.getRequestBody(),saltKey,privateKeyPEM);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting securityHeaders ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("securityHeaders :"+securityHeaders.size(), "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			if(null != securityHeaders && securityHeaders.size() > 0)
			{
				apiSignature 	= securityHeaders.get("apiSignature") == null ? "" : securityHeaders.get("apiSignature");
				apiTimeStamp 	= securityHeaders.get("apiTimestamp") == null ? "" : securityHeaders.get("apiTimestamp");
				apiNonce 		= securityHeaders.get("apiNonce") == null ? "" : securityHeaders.get("apiNonce");
			}
			Logger.log("apiSignature :" + apiSignature , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiTimeStamp :" + apiTimeStamp , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiNonce :" + apiNonce , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//Headers

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("X-Merchant-Id", merchantId);
			reqPropertyMap.put("X-Api-Key", apiKey);
			reqPropertyMap.put("X-Api-Signature", apiSignature);
			reqPropertyMap.put("X-Api-Timestamp", apiTimeStamp);
			reqPropertyMap.put("X-Api-Nonce", apiNonce);
			reqPropertyMap.put("X-User-Id", eficyentUserId);
			api.setReqPropertyMap(reqPropertyMap);


			// insert request to DB
			ArrayList<String> insertReqData = new ArrayList<String>();
			insertReqData.add(groupId);					//0
			insertReqData.add(userId);					//1
			insertReqData.add(apiName);					//2
			insertReqData.add(api.getReqMethod());		//3
			insertReqData.add(api.getApiUrl());			//4
			insertReqData.add(api.getRequestBody());	//5
			insertReqData.add(rgtn);					//6
			insertReqData.add(recvNickName);			//7
			insertReqData.add(recvCountry);				//8
			insertReqData.add(recvCurrency);			//9
			insertReqData.add(amount);					//10
			insertReqData.add(eficyentRecipientId);		//11
			insertReqData.add(quoteType);				//12
			insertReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //13

			int insertResult = -1;
			try
			{
				insertResult = eficyentCnt.insertEficyentCreateQuote(insertReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in calling insertEficyentCreateQuote()", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
			}

			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EficyentIntegrations.java", apiName, null, Logger.INFO, groupId);
				}

				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					String apiResponseStatus="";

					reqData.add(res);

					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);

						Logger.log("Parsed Response : " + resultHM , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						apiResponseStatus	= resultHM.get("success") == null ? "" : resultHM.get("success") ;
						responseCode		= resultHM.get("code") == null ? "" : resultHM.get("code") ;

						respResult.put("apiResponseStatus", apiResponseStatus);
						respResult.put("responseCode", responseCode);

						Logger.log("apiResponseStatus:" +apiResponseStatus , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						if ("true".equalsIgnoreCase(apiResponseStatus))
						{
							String dataBlock= resultHM.get("data") == null ? "" : resultHM.get("data") ;
							apiStatus="S";

							try
							{
								reqData = new ArrayList<String>();
								HashMap<String,String> dataMap = new HashMap<>();
								reqData.add(dataBlock);

								try
								{
									dataMap = trjsonp.readJSONRequestData(reqData);
								}
								catch(Throwable t)
								{
									Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
								}

								if (null != dataMap && dataMap.size()>0)
								{
									String quoteBlock=  dataMap.get("quote") == null ? "" : dataMap.get("quote") ;

									if (null != quoteBlock && !"".equalsIgnoreCase(quoteBlock))
									{
										reqData = new ArrayList<String>();
										HashMap<String,String> quoteMap = new HashMap<>();
										reqData.add(quoteBlock);

										try
										{
											quoteMap = trjsonp.readJSONRequestData(reqData);
										}
										catch(Throwable t)
										{
											Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
										}
										if (null != quoteMap && quoteMap.size()>0)
										{
											eficyentQuoteID =  quoteMap.get("unique_id") == null ? "" : quoteMap.get("unique_id") ;
											apiStatus= "S";
										}
									}
								}
							}
							catch (Throwable t)
							{
								Logger.log("Error while calling parseResponse card", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
							}
							respResult.put("eficyentQuoteID", eficyentQuoteID);
							respResult.put("apiStatus", apiStatus);
						}
						else
						{
							//failed status
							errorDescription 	=  resultHM.get("error") == null ? "" : resultHM.get("error") ;
							errorCode 			=  resultHM.get("error_code") == null ? "" : resultHM.get("error_code") ;

							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Response- Error in read Error Response", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
					}

					respResult.put("apiStatus", apiStatus);
					respResult.put("status", apiResponseStatus);
				}

				ArrayList<String> updateReqData = new ArrayList<String>();
				updateReqData.add(groupId);				//0
				updateReqData.add(userId);				//1
				updateReqData.add("" + insertResult);	//2
				updateReqData.add(res);					//3
				updateReqData.add(apiStatus);			//4
				updateReqData.add(responseCode);		//5
				updateReqData.add(errorCode);			//6
				updateReqData.add(errorDescription);	//7
				updateReqData.add(eficyentQuoteID);		//8

				try
				{
					eficyentCnt.updateEficyentCreateQuote(updateReqData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEficyentCreateQuote", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
		}

		return respResult;
	}


	// ==================== 4. GET USER STATUS ====================
	public HashMap<String,String> eficyentGetUserStatus(ArrayList<String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName		= "EFICYENT_GET_USER_STATUS";
		String apiStatus	= "F";
		String groupId		= exData.get(0) == null ? "" : exData.get(0);
		String userId		= exData.get(1) == null ? "" : exData.get(1);
		String eficyentUserId = exData.get(2) == null ? "" : exData.get(2);

		String res = "";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);

			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "", errorCode = "", errorDescription = "";
			String responseCode = "",idVerification = "";
			String apiKey="",apiUrl="",saltKey="",privateKeyPEM="",merchantId="";
			String apiSignature="",apiNonce="",apiTimeStamp="";

			//get Api Details
			try
			{
				propMap = eficyentCnt.getApiPropDetails(api.getGroupId(), propApiName);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey 				= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiUrl 				= propMap.get(apiName+"_url") == null ? "" : propMap.get(apiName+"_url");
				saltKey 			= propMap.get("saltKey") == null ? "" : propMap.get("saltKey");
				privateKeyPEM 		= propMap.get("privateKeyPEM") == null ? "" : propMap.get("privateKeyPEM");
				merchantId 			= propMap.get("merchantId") == null ? "" : propMap.get("merchantId");
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//generate Auth Token
			String authToken="";
			try
			{
				authToken = generateAuthToken(groupId,propMap);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//get signature
			Map<String,String> securityHeaders = new HashMap<String, String>();

			try
			{
				securityHeaders = generateSecurityHeaders(apiUrl,"",saltKey,privateKeyPEM);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting securityHeaders ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("securityHeaders :"+securityHeaders.size(), "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			if(null != securityHeaders && securityHeaders.size() > 0)
			{
				apiSignature 	= securityHeaders.get("apiSignature") == null ? "" : securityHeaders.get("apiSignature");
				apiTimeStamp 	= securityHeaders.get("apiTimestamp") == null ? "" : securityHeaders.get("apiTimestamp");
				apiNonce 		= securityHeaders.get("apiNonce") == null ? "" : securityHeaders.get("apiNonce");
			}
			Logger.log("apiSignature :" + apiSignature , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiTimeStamp :" + apiTimeStamp , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiNonce :" + apiNonce , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//Headers

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("X-Merchant-Id", merchantId);
			reqPropertyMap.put("X-Api-Key", apiKey);
			reqPropertyMap.put("X-Api-Signature", apiSignature);
			reqPropertyMap.put("X-Api-Timestamp", apiTimeStamp);
			reqPropertyMap.put("X-Api-Nonce", apiNonce);
			reqPropertyMap.put("X-User-Id", eficyentUserId);
			api.setReqPropertyMap(reqPropertyMap);


			// insert request to DB
			ArrayList<String> insertReqData = new ArrayList<String>();
			insertReqData.add(groupId);					//0
			insertReqData.add(userId);					//1
			insertReqData.add(apiName);					//2
			insertReqData.add(api.getReqMethod());		//3
			insertReqData.add(api.getApiUrl());			//4
			insertReqData.add("");						//5 - no request body for GET
			insertReqData.add(eficyentUserId);			//6
			insertReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7

			int insertResult = -1;
			try
			{
				insertResult = eficyentCnt.insertEficyentGetUserStatus(insertReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in calling insertEficyentGetUserStatus()", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
			}

			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EficyentIntegrations.java", apiName, null, Logger.INFO, groupId);
				}

				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					String apiResponseStatus="";

					reqData.add(res);

					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);

						Logger.log("Parsed Response : " + resultHM , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						apiResponseStatus	= resultHM.get("success") == null ? "" : resultHM.get("success") ;
						responseCode		= resultHM.get("code") == null ? "" : resultHM.get("code") ;

						respResult.put("apiResponseStatus", apiResponseStatus);
						respResult.put("responseCode", responseCode);

						Logger.log("apiResponseStatus:" +apiResponseStatus , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						if ("true".equalsIgnoreCase(apiResponseStatus))
						{
							String dataBlock= resultHM.get("data") == null ? "" : resultHM.get("data") ;
							apiStatus="S";

							try
							{
								reqData = new ArrayList<String>();
								HashMap<String,String> dataMap = new HashMap<>();
								reqData.add(dataBlock);

								try
								{
									dataMap = trjsonp.readJSONRequestData(reqData);
								}
								catch(Throwable t)
								{
									Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
								}

								if (null != dataMap && dataMap.size()>0)
								{
									String userBlock=  dataMap.get("user") == null ? "" : dataMap.get("user") ;

									if (null != userBlock && !"".equalsIgnoreCase(userBlock))
									{
										reqData = new ArrayList<String>();
										HashMap<String,String> userMap = new HashMap<>();
										reqData.add(userBlock);

										try
										{
											userMap = trjsonp.readJSONRequestData(reqData);
										}
										catch(Throwable t)
										{
											Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
										}
										if (null != userMap && userMap.size()>0)
										{
											idVerification =  userMap.get("id_verification") == null ? "" : userMap.get("id_verification") ;
											apiStatus= "S";
										}
									}
								}
							}
							catch (Throwable t)
							{
								Logger.log("Error while calling parseResponse card", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
							}
							respResult.put("idVerification", idVerification);
							respResult.put("apiStatus", apiStatus);
						}
						else
						{
							//failed status
							errorDescription 	=  resultHM.get("error") == null ? "" : resultHM.get("error") ;
							errorCode 			=  resultHM.get("error_code") == null ? "" : resultHM.get("error_code") ;

							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Response- Error in read Error Response", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
					}

					respResult.put("apiStatus", apiStatus);
					respResult.put("status", apiResponseStatus);
				}

				ArrayList<String> updateReqData = new ArrayList<String>();
				updateReqData.add(groupId);				//0
				updateReqData.add(userId);				//1
				updateReqData.add("" + insertResult);	//2
				updateReqData.add(res);					//3
				updateReqData.add(apiStatus);			//4
				updateReqData.add(responseCode);		//5
				updateReqData.add(errorCode);			//6
				updateReqData.add(errorDescription);	//7
				updateReqData.add(idVerification);		//8

				try
				{
					eficyentCnt.updateEficyentGetUserStatus(updateReqData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEficyentGetUserStatus", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
		}

		return respResult;
	}


	// ==================== 6. SEND MONEY ====================
	public HashMap<String,String> eficyentSendMoney(ArrayList<String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName		= "EFICYENT_SEND_MONEY";
		String apiStatus	= "F";
		String groupId		= exData.get(0) == null ? "" : exData.get(0);
		String userId		= exData.get(1) == null ? "" : exData.get(1);
		String rgtn			= exData.get(2) == null ? "" : exData.get(2);
		String recvNickName	= exData.get(3) == null ? "" : exData.get(3);
		String recvCountry	= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrency	= exData.get(5) == null ? "" : exData.get(5);
		String eficyentUserId = exData.get(6) == null ? "" : exData.get(6);
		String eficyentRecipientId = exData.get(7) == null ? "" : exData.get(7);
		String eficyentQuoteID = exData.get(8) == null ? "" : exData.get(8);
		String supportDoc	= exData.get(9) == null ? "" : exData.get(9);
		String remark		= exData.get(10) == null ? "" : exData.get(10);

		String res = "";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "", errorCode = "", errorDescription = "";
			String responseCode = "",eficyentRefNo = "";
			String apiKey="",apiUrl="",saltKey="",privateKeyPEM="",merchantId="";
			String apiSignature="",apiNonce="",apiTimeStamp="";

			//get Api Details
			try
			{
				propMap = eficyentCnt.getApiPropDetails(api.getGroupId(), propApiName);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey 				= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiUrl 				= propMap.get(apiName+"_url") == null ? "" : propMap.get(apiName+"_url");
				saltKey 			= propMap.get("saltKey") == null ? "" : propMap.get("saltKey");
				privateKeyPEM 		= propMap.get("privateKeyPEM") == null ? "" : propMap.get("privateKeyPEM");
				merchantId 			= propMap.get("merchantId") == null ? "" : propMap.get("merchantId");
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//generate Auth Token
			String authToken="";
			try
			{
				authToken = generateAuthToken(groupId,propMap);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(eficyentQuoteID);		//0
			reqValueList.add(eficyentRecipientId);	//1
			reqValueList.add(supportDoc);			//2
			reqValueList.add(remark);				//3

			api.setReqValueList(reqValueList);
			api.setRequestBodyData();

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//get signature
			Map<String,String> securityHeaders = new HashMap<String, String>();

			try
			{
				securityHeaders = generateSecurityHeaders(apiUrl,api.getRequestBody(),saltKey,privateKeyPEM);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting securityHeaders ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("securityHeaders :"+securityHeaders.size(), "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			if(null != securityHeaders && securityHeaders.size() > 0)
			{
				apiSignature 	= securityHeaders.get("apiSignature") == null ? "" : securityHeaders.get("apiSignature");
				apiTimeStamp 	= securityHeaders.get("apiTimestamp") == null ? "" : securityHeaders.get("apiTimestamp");
				apiNonce 		= securityHeaders.get("apiNonce") == null ? "" : securityHeaders.get("apiNonce");
			}
			Logger.log("apiSignature :" + apiSignature , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiTimeStamp :" + apiTimeStamp , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiNonce :" + apiNonce , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//Headers

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("X-Merchant-Id", merchantId);
			reqPropertyMap.put("X-Api-Key", apiKey);
			reqPropertyMap.put("X-Api-Signature", apiSignature);
			reqPropertyMap.put("X-Api-Timestamp", apiTimeStamp);
			reqPropertyMap.put("X-Api-Nonce", apiNonce);
			reqPropertyMap.put("X-User-Id", eficyentUserId);
			api.setReqPropertyMap(reqPropertyMap);


			// insert request to DB
			ArrayList<String> insertReqData = new ArrayList<String>();
			insertReqData.add(groupId);					//0
			insertReqData.add(userId);					//1
			insertReqData.add(apiName);					//2
			insertReqData.add(api.getReqMethod());		//3
			insertReqData.add(api.getApiUrl());			//4
			insertReqData.add(api.getRequestBody());	//5
			insertReqData.add(rgtn);					//6
			insertReqData.add(recvNickName);			//7
			insertReqData.add(recvCountry);				//8
			insertReqData.add(recvCurrency);			//9
			insertReqData.add(eficyentUserId);			//10
			insertReqData.add(eficyentRecipientId);		//11
			insertReqData.add(eficyentQuoteID);			//12
			insertReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //13

			int insertResult = -1;
			try
			{
				insertResult = eficyentCnt.insertEficyentSendMoney(insertReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in calling insertEficyentSendMoney()", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
			}

			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EficyentIntegrations.java", apiName, null, Logger.INFO, groupId);
				}

				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					String apiResponseStatus="";

					reqData.add(res);

					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);

						Logger.log("Parsed Response : " + resultHM , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						apiResponseStatus	= resultHM.get("success") == null ? "" : resultHM.get("success") ;
						responseCode		= resultHM.get("code") == null ? "" : resultHM.get("code") ;

						respResult.put("apiResponseStatus", apiResponseStatus);
						respResult.put("responseCode", responseCode);

						Logger.log("apiResponseStatus:" +apiResponseStatus , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						if ("true".equalsIgnoreCase(apiResponseStatus))
						{
							String dataBlock= resultHM.get("data") == null ? "" : resultHM.get("data") ;

							try
							{
								reqData = new ArrayList<String>();
								HashMap<String,String> dataMap = new HashMap<>();
								reqData.add(dataBlock);

								try
								{
									dataMap = trjsonp.readJSONRequestData(reqData);
								}
								catch(Throwable t)
								{
									Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
								}

								if (null != dataMap && dataMap.size()>0)
								{
									String txnBlock=  dataMap.get("beneficiary_transaction") == null ? "" : dataMap.get("beneficiary_transaction") ;

									if (null != txnBlock && !"".equalsIgnoreCase(txnBlock))
									{
										reqData = new ArrayList<String>();
										HashMap<String,String> txnMap = new HashMap<>();
										reqData.add(txnBlock);

										try
										{
											txnMap = trjsonp.readJSONRequestData(reqData);
										}
										catch(Throwable t)
										{
											Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
										}
										if (null != txnMap && txnMap.size()>0)
										{
											eficyentRefNo =  txnMap.get("unique_id") == null ? "" : txnMap.get("unique_id") ;
											if(null != eficyentRefNo && !"".equals(eficyentRefNo))
											{
												apiStatus= "S";
											}
										}
									}
								}
							}
							catch (Throwable t)
							{
								Logger.log("Error while calling parseResponse card", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
							}
							respResult.put("eficyentRefNo", eficyentRefNo);
							respResult.put("apiStatus", apiStatus);
						}
						else
						{
							//failed status
							errorDescription 	=  resultHM.get("error") == null ? "" : resultHM.get("error") ;
							errorCode 			=  resultHM.get("error_code") == null ? "" : resultHM.get("error_code") ;

							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Response- Error in read Error Response", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
					}

					respResult.put("apiStatus", apiStatus);
					respResult.put("status", apiResponseStatus);
				}

				ArrayList<String> updateReqData = new ArrayList<String>();
				updateReqData.add(groupId);				//0
				updateReqData.add(userId);				//1
				updateReqData.add("" + insertResult);	//2
				updateReqData.add(res);					//3
				updateReqData.add(apiStatus);			//4
				updateReqData.add(responseCode);		//5
				updateReqData.add(errorCode);			//6
				updateReqData.add(errorDescription);	//7
				updateReqData.add(eficyentRefNo);		//8

				try
				{
					eficyentCnt.updateEficyentSendMoney(updateReqData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEficyentSendMoney", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
		}

		return respResult;
	}
	// ==================== 7. CHECK TRANSACTION STATUS ====================
	public HashMap<String,String> eficyentCheckTxnStatus(ArrayList<String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName		= "EFICYENT_CHECK_TXN_STATUS";
		String apiStatus	= "F";
		String groupId		= exData.get(0) == null ? "" : exData.get(0);
		String userId		= exData.get(1) == null ? "" : exData.get(1);
		String rgtn			= exData.get(2) == null ? "" : exData.get(2);
		String eficyentRefNo = exData.get(3) == null ? "" : exData.get(3);
		String eficyentUserId = exData.get(4) == null ? "" : exData.get(4);

		String res = "";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);

			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "", errorCode = "", errorDescription = "";
			String responseCode = "",eficyentTxnStatus = "";
			String apiKey="",apiUrl="",saltKey="",privateKeyPEM="",merchantId="";
			String apiSignature="",apiNonce="",apiTimeStamp="";

			//get Api Details
			try
			{
				propMap = eficyentCnt.getApiPropDetails(api.getGroupId(), propApiName);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey 				= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiUrl 				= propMap.get(apiName+"_url") == null ? "" : propMap.get(apiName+"_url");
				saltKey 			= propMap.get("saltKey") == null ? "" : propMap.get("saltKey");
				privateKeyPEM 		= propMap.get("privateKeyPEM") == null ? "" : propMap.get("privateKeyPEM");
				merchantId 			= propMap.get("merchantId") == null ? "" : propMap.get("merchantId");
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//generate Auth Token
			String authToken="";
			try
			{
				authToken = generateAuthToken(groupId,propMap);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			// append query param to URL
			String queryString = "beneficiary_transaction_id=" + eficyentRefNo;
			api.setApiUrl(api.getApiUrl() + "?" + queryString);

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//get signature
			Map<String,String> securityHeaders = new HashMap<String, String>();

			try
			{
				securityHeaders = generateSecurityHeaders(apiUrl,"",saltKey,privateKeyPEM);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting securityHeaders ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("securityHeaders :"+securityHeaders.size(), "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			if(null != securityHeaders && securityHeaders.size() > 0)
			{
				apiSignature 	= securityHeaders.get("apiSignature") == null ? "" : securityHeaders.get("apiSignature");
				apiTimeStamp 	= securityHeaders.get("apiTimestamp") == null ? "" : securityHeaders.get("apiTimestamp");
				apiNonce 		= securityHeaders.get("apiNonce") == null ? "" : securityHeaders.get("apiNonce");
			}
			Logger.log("apiSignature :" + apiSignature , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiTimeStamp :" + apiTimeStamp , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiNonce :" + apiNonce , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//Headers

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("X-Merchant-Id", merchantId);
			reqPropertyMap.put("X-Api-Key", apiKey);
			reqPropertyMap.put("X-Api-Signature", apiSignature);
			reqPropertyMap.put("X-Api-Timestamp", apiTimeStamp);
			reqPropertyMap.put("X-Api-Nonce", apiNonce);
			reqPropertyMap.put("X-User-Id", eficyentUserId);
			api.setReqPropertyMap(reqPropertyMap);


			// insert request to DB
			ArrayList<String> insertReqData = new ArrayList<String>();
			insertReqData.add(groupId);					//0
			insertReqData.add(userId);					//1
			insertReqData.add(apiName);					//2
			insertReqData.add(api.getReqMethod());		//3
			insertReqData.add(api.getApiUrl());			//4
			insertReqData.add("");						//5 - no request body for GET
			insertReqData.add(rgtn);					//6
			insertReqData.add(eficyentRefNo);			//7
			insertReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8

			int insertResult = -1;
			try
			{
				insertResult = eficyentCnt.insertEficyentCheckTxnStatus(insertReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in calling insertEficyentCheckTxnStatus()", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
			}

			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EficyentIntegrations.java", apiName, null, Logger.INFO, groupId);
				}

				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					String apiResponseStatus="";

					reqData.add(res);

					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);

						Logger.log("Parsed Response : " + resultHM , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						apiResponseStatus	= resultHM.get("success") == null ? "" : resultHM.get("success") ;
						responseCode		= resultHM.get("code") == null ? "" : resultHM.get("code") ;

						respResult.put("apiResponseStatus", apiResponseStatus);
						respResult.put("responseCode", responseCode);

						Logger.log("apiResponseStatus:" +apiResponseStatus , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						if ("true".equalsIgnoreCase(apiResponseStatus))
						{
							String dataBlock= resultHM.get("data") == null ? "" : resultHM.get("data") ;
							apiStatus="S";

							try
							{
								reqData = new ArrayList<String>();
								HashMap<String,String> dataMap = new HashMap<>();
								reqData.add(dataBlock);

								try
								{
									dataMap = trjsonp.readJSONRequestData(reqData);
								}
								catch(Throwable t)
								{
									Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
								}

								if (null != dataMap && dataMap.size()>0)
								{
									String txnBlock=  dataMap.get("beneficiary_transaction") == null ? "" : dataMap.get("beneficiary_transaction") ;

									if (null != txnBlock && !"".equalsIgnoreCase(txnBlock))
									{
										reqData = new ArrayList<String>();
										HashMap<String,String> txnMap = new HashMap<>();
										reqData.add(txnBlock);

										try
										{
											txnMap = trjsonp.readJSONRequestData(reqData);
										}
										catch(Throwable t)
										{
											Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
										}
										if (null != txnMap && txnMap.size()>0)
										{
											eficyentTxnStatus =  txnMap.get("status") == null ? "" : txnMap.get("status") ;
											apiStatus= "S";
										}
									}
								}
							}
							catch (Throwable t)
							{
								Logger.log("Error while calling parseResponse card", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
							}
							respResult.put("eficyentTxnStatus", eficyentTxnStatus);
							respResult.put("apiStatus", apiStatus);
						}
						else
						{
							//failed status
							errorDescription 	=  resultHM.get("error") == null ? "" : resultHM.get("error") ;
							errorCode 			=  resultHM.get("error_code") == null ? "" : resultHM.get("error_code") ;

							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Response- Error in read Error Response", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
					}

					respResult.put("apiStatus", apiStatus);
					respResult.put("status", apiResponseStatus);
				}

				ArrayList<String> updateReqData = new ArrayList<String>();
				updateReqData.add(groupId);				//0
				updateReqData.add(userId);				//1
				updateReqData.add("" + insertResult);	//2
				updateReqData.add(res);					//3
				updateReqData.add(apiStatus);			//4
				updateReqData.add(responseCode);		//5
				updateReqData.add(errorCode);			//6
				updateReqData.add(errorDescription);	//7
				updateReqData.add(eficyentTxnStatus);	//8

				try
				{
					eficyentCnt.updateEficyentCheckTxnStatus(updateReqData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEficyentCheckTxnStatus", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
		}

		return respResult;
	}


	// ==================== 8. STEP THREE (Document Upload) ====================
	public HashMap<String,String> eficyentStepThree(ArrayList<String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName		= "EFICYENT_STEP_THREE";
		String apiStatus	= "F";
		String groupId		= exData.get(0) == null ? "" : exData.get(0);
		String userId		= exData.get(1) == null ? "" : exData.get(1);
		String eficyentUserId = exData.get(2) == null ? "" : exData.get(2);
		String rgtn			= exData.get(3) == null ? "" : exData.get(3);
		String addressDocType = exData.get(4) == null ? "" : exData.get(4);
		String addressDocCountry = exData.get(5) == null ? "" : exData.get(5);
		String addressDoc	= exData.get(6) == null ? "" : exData.get(6);
		String idDocType	= exData.get(7) == null ? "" : exData.get(7);
		String idDocCountry	= exData.get(8) == null ? "" : exData.get(8);
		String idDoc		= exData.get(9) == null ? "" : exData.get(9);
		String sourceOfFundDocType = exData.get(10) == null ? "" : exData.get(10);
		String sourceOfFundDoc = exData.get(11) == null ? "" : exData.get(11);

		String res = "";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "", errorCode = "", errorDescription = "";
			String responseCode = "";
			String apiKey="",apiUrl="",saltKey="",privateKeyPEM="",merchantId="";
			String apiSignature="",apiNonce="",apiTimeStamp="";

			//get Api Details
			try
			{
				propMap = eficyentCnt.getApiPropDetails(api.getGroupId(), propApiName);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey 				= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiUrl 				= propMap.get(apiName+"_url") == null ? "" : propMap.get(apiName+"_url");
				saltKey 			= propMap.get("saltKey") == null ? "" : propMap.get("saltKey");
				privateKeyPEM 		= propMap.get("privateKeyPEM") == null ? "" : propMap.get("privateKeyPEM");
				merchantId 			= propMap.get("merchantId") == null ? "" : propMap.get("merchantId");
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//generate Auth Token
			String authToken="";
			try
			{
				authToken = generateAuthToken(groupId,propMap);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(addressDocType);		//0
			reqValueList.add(addressDocCountry);	//1
			reqValueList.add(addressDoc);			//2
			reqValueList.add(idDocType);			//3
			reqValueList.add(idDocCountry);			//4
			reqValueList.add(idDoc);				//5
			reqValueList.add(sourceOfFundDocType);	//6
			reqValueList.add(sourceOfFundDoc);		//7

			api.setReqValueList(reqValueList);
			api.setRequestBodyData();

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//get signature
			Map<String,String> securityHeaders = new HashMap<String, String>();

			try
			{
				securityHeaders = generateSecurityHeaders(apiUrl,api.getRequestBody(),saltKey,privateKeyPEM);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting securityHeaders ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("securityHeaders :"+securityHeaders.size(), "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			if(null != securityHeaders && securityHeaders.size() > 0)
			{
				apiSignature 	= securityHeaders.get("apiSignature") == null ? "" : securityHeaders.get("apiSignature");
				apiTimeStamp 	= securityHeaders.get("apiTimestamp") == null ? "" : securityHeaders.get("apiTimestamp");
				apiNonce 		= securityHeaders.get("apiNonce") == null ? "" : securityHeaders.get("apiNonce");
			}
			Logger.log("apiSignature :" + apiSignature , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiTimeStamp :" + apiTimeStamp , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiNonce :" + apiNonce , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//Headers

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("X-Merchant-Id", merchantId);
			reqPropertyMap.put("X-Api-Key", apiKey);
			reqPropertyMap.put("X-Api-Signature", apiSignature);
			reqPropertyMap.put("X-Api-Timestamp", apiTimeStamp);
			reqPropertyMap.put("X-Api-Nonce", apiNonce);
			reqPropertyMap.put("X-User-Id", eficyentUserId);
			api.setReqPropertyMap(reqPropertyMap);


			// insert request to DB
			ArrayList<String> insertReqData = new ArrayList<String>();
			insertReqData.add(groupId);					//0
			insertReqData.add(userId);					//1
			insertReqData.add(apiName);					//2
			insertReqData.add(api.getReqMethod());		//3
			insertReqData.add(api.getApiUrl());			//4
			insertReqData.add(api.getRequestBody());	//5
			insertReqData.add(rgtn);					//6
			insertReqData.add(eficyentUserId);			//7
			insertReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8

			int insertResult = -1;
			try
			{
				insertResult = eficyentCnt.insertEficyentStepThree(insertReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in calling insertEficyentStepThree()", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
			}

			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EficyentIntegrations.java", apiName, null, Logger.INFO, groupId);
				}

				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					String apiResponseStatus="";

					reqData.add(res);

					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);

						Logger.log("Parsed Response : " + resultHM , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						apiResponseStatus	= resultHM.get("success") == null ? "" : resultHM.get("success") ;
						responseCode		= resultHM.get("code") == null ? "" : resultHM.get("code") ;

						respResult.put("apiResponseStatus", apiResponseStatus);
						respResult.put("responseCode", responseCode);

						Logger.log("apiResponseStatus:" +apiResponseStatus , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						if ("true".equalsIgnoreCase(apiResponseStatus))
						{
							apiStatus="S";
							respResult.put("apiStatus", apiStatus);
						}
						else
						{
							//failed status
							errorDescription 	=  resultHM.get("error") == null ? "" : resultHM.get("error") ;
							errorCode 			=  resultHM.get("error_code") == null ? "" : resultHM.get("error_code") ;

							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Response- Error in read Error Response", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
					}

					respResult.put("apiStatus", apiStatus);
					respResult.put("status", apiResponseStatus);
				}

				ArrayList<String> updateReqData = new ArrayList<String>();
				updateReqData.add(groupId);				//0
				updateReqData.add(userId);				//1
				updateReqData.add("" + insertResult);	//2
				updateReqData.add(res);					//3
				updateReqData.add(apiStatus);			//4
				updateReqData.add(responseCode);		//5
				updateReqData.add(errorCode);			//6
				updateReqData.add(errorDescription);	//7

				try
				{
					eficyentCnt.updateEficyentStepThree(updateReqData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEficyentStepThree", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
		}

		return respResult;
	}


	// ==================== 9. CANCEL TRANSACTION ====================
	public HashMap<String,String> eficyentCancelTxn(ArrayList<String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName		= "EFICYENT_CANCEL_TXN";
		String apiStatus	= "F";
		String groupId		= exData.get(0) == null ? "" : exData.get(0);
		String userId		= exData.get(1) == null ? "" : exData.get(1);
		String rgtn			= exData.get(2) == null ? "" : exData.get(2);
		String eficyentUserId = exData.get(3) == null ? "" : exData.get(3);
		String eficyentRefNo = exData.get(4) == null ? "" : exData.get(4);

		String res = "";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "", errorCode = "", errorDescription = "";
			String responseCode = "",updatedCount="",apiMessage="";
			String apiKey="",apiUrl="",saltKey="",privateKeyPEM="",merchantId="";
			String apiSignature="",apiNonce="",apiTimeStamp="";

			//get Api Details
			try
			{
				propMap = eficyentCnt.getApiPropDetails(api.getGroupId(), propApiName);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey 				= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiUrl 				= propMap.get(apiName+"_url") == null ? "" : propMap.get(apiName+"_url");
				saltKey 			= propMap.get("saltKey") == null ? "" : propMap.get("saltKey");
				privateKeyPEM 		= propMap.get("privateKeyPEM") == null ? "" : propMap.get("privateKeyPEM");
				merchantId 			= propMap.get("merchantId") == null ? "" : propMap.get("merchantId");
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//generate Auth Token
			String authToken="";
			try
			{
				authToken = generateAuthToken(groupId,propMap);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(eficyentRefNo);		//0

			api.setReqValueList(reqValueList);
			api.setRequestBodyData();

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//get signature
			Map<String,String> securityHeaders = new HashMap<String, String>();

			try
			{
				securityHeaders = generateSecurityHeaders(apiUrl,api.getRequestBody(),saltKey,privateKeyPEM);
			}
			catch (Throwable t)
			{
				Logger.log(apiName+"4003 Error getting securityHeaders ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("securityHeaders :"+securityHeaders.size(), "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			if(null != securityHeaders && securityHeaders.size() > 0)
			{
				apiSignature 	= securityHeaders.get("apiSignature") == null ? "" : securityHeaders.get("apiSignature");
				apiTimeStamp 	= securityHeaders.get("apiTimestamp") == null ? "" : securityHeaders.get("apiTimestamp");
				apiNonce 		= securityHeaders.get("apiNonce") == null ? "" : securityHeaders.get("apiNonce");
			}
			Logger.log("apiSignature :" + apiSignature , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiTimeStamp :" + apiTimeStamp , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiNonce :" + apiNonce , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//Headers

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("X-Merchant-Id", merchantId);
			reqPropertyMap.put("X-Api-Key", apiKey);
			reqPropertyMap.put("X-Api-Signature", apiSignature);
			reqPropertyMap.put("X-Api-Timestamp", apiTimeStamp);
			reqPropertyMap.put("X-Api-Nonce", apiNonce);
			reqPropertyMap.put("X-User-Id", eficyentUserId);
			api.setReqPropertyMap(reqPropertyMap);


			// insert request to DB
			ArrayList<String> insertReqData = new ArrayList<String>();
			insertReqData.add(groupId);					//0
			insertReqData.add(userId);					//1
			insertReqData.add(apiName);					//2
			insertReqData.add(api.getReqMethod());		//3
			insertReqData.add(api.getApiUrl());			//4
			insertReqData.add(api.getRequestBody());	//5
			insertReqData.add(rgtn);					//6
			insertReqData.add(eficyentUserId);			//7
			insertReqData.add(eficyentRefNo);			//8
			insertReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9

			int insertResult = -1;
			try
			{
				insertResult = eficyentCnt.insertEficyentCancelTxn(insertReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in calling insertEficyentCancelTxn()", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
			}

			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EficyentIntegrations.java", apiName, null, Logger.INFO, groupId);
				}

				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					String apiResponseStatus="";

					reqData.add(res);

					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);

						Logger.log("Parsed Response : " + resultHM , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						apiResponseStatus	= resultHM.get("success") == null ? "" : resultHM.get("success") ;
						responseCode		= resultHM.get("code") == null ? "" : resultHM.get("code") ;
						apiMessage			= resultHM.get("message") == null ? "" : resultHM.get("message") ;
						updatedCount		= resultHM.get("updated_count") == null ? "" : resultHM.get("updated_count") ;

						respResult.put("apiResponseStatus", apiResponseStatus);
						respResult.put("responseCode", responseCode);
						respResult.put("apiMessage", apiMessage);
						respResult.put("updatedCount", updatedCount);

						Logger.log("apiResponseStatus:" +apiResponseStatus , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

						if ("true".equalsIgnoreCase(apiResponseStatus))
						{
							apiStatus="S";
							respResult.put("apiStatus", apiStatus);
						}
						else
						{
							//failed status
							errorDescription 	=  resultHM.get("error") == null ? "" : resultHM.get("error") ;
							errorCode 			=  resultHM.get("error_code") == null ? "" : resultHM.get("error_code") ;

							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Response- Error in read Error Response", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
					}

					respResult.put("apiStatus", apiStatus);
					respResult.put("status", apiResponseStatus);
				}

				ArrayList<String> updateReqData = new ArrayList<String>();
				updateReqData.add(groupId);				//0
				updateReqData.add(userId);				//1
				updateReqData.add("" + insertResult);	//2
				updateReqData.add(res);					//3
				updateReqData.add(apiStatus);			//4
				updateReqData.add(responseCode);		//5
				updateReqData.add(errorCode);			//6
				updateReqData.add(errorDescription);	//7
				updateReqData.add(updatedCount);		//8
				updateReqData.add(apiMessage);			//9

				try
				{
					eficyentCnt.updateEficyentCancelTxn(updateReqData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEficyentCancelTxn", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
		}

		return respResult;
	}


	// ==================== 2. REGISTER USER ====================
	public HashMap<String,String> eficyentRegisterUser(ArrayList<String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName		= "EFICYENT_REGISTER_USER";
		String apiStatus	= "F";
		String groupId		= exData.get(0) == null ? "" : exData.get(0);
		String userId		= exData.get(1) == null ? "" : exData.get(1);
		String email		= exData.get(2) == null ? "" : exData.get(2);
		String mobileCountryCode = exData.get(3) == null ? "" : exData.get(3);
		String mobile		= exData.get(4) == null ? "" : exData.get(4);
		String userType		= exData.get(5) == null ? "" : exData.get(5);
		
		// remaining exData fields: form fields for registration

		String res = "";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "", errorCode = "", errorDescription = "";
			String responseCode = "",eficyentUserId = "",deviceType="";
			String apiKey="",apiUrl="",saltKey="",privateKeyPEM="",merchantId=""; 
			String apiSignature="",apiNonce="",apiTimeStamp="";
			
			//get Api Details 
			try
			{
				propMap = eficyentCnt.getApiPropDetails(api.getGroupId(), propApiName);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				deviceType 			= propMap.get("deviceType") == null ? "ios" : propMap.get("deviceType");
				apiKey 				= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiUrl 				= propMap.get(apiName+"_url") == null ? "" : propMap.get(apiName+"_url");
				saltKey 			= propMap.get("saltKey") == null ? "" : propMap.get("saltKey");
				privateKeyPEM 		= propMap.get("privateKeyPEM") == null ? "" : propMap.get("privateKeyPEM");
				merchantId 			= propMap.get("merchantId") == null ? "" : propMap.get("merchantId");
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//generate Auth Token
			String authToken="";
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);
			Logger.log("saltKey :"+saltKey, "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);
			Logger.log("privateKeyPEM :"+privateKeyPEM, "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);

			// formdata body from exData (dynamic fields)
			HashMap<String,String> formDataMap = new HashMap<String, String>();
						
			formDataMap.put("email", email);
			formDataMap.put("mobile", mobile);
			formDataMap.put("mobile_country_code", mobileCountryCode);
			formDataMap.put("device_type",deviceType);
			formDataMap.put("user_type",userType);

			api.setFormUrlEncodedRequestBodyData(formDataMap);
			
			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//get signature 
			Map<String,String> securityHeaders = new HashMap<String, String>();

			try
			{
				securityHeaders = generateSecurityHeaders(apiUrl,api.getRequestBody(),saltKey,privateKeyPEM);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("securityHeaders :"+securityHeaders.size(), "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);
			
			if(null != securityHeaders && securityHeaders.size() > 0)
			{
				apiSignature 	= securityHeaders.get("apiSignature") == null ? "" : securityHeaders.get("apiSignature");
				apiTimeStamp 	= securityHeaders.get("apiTimestamp") == null ? "" : securityHeaders.get("apiTimestamp");
				apiNonce 		= securityHeaders.get("apiNonce") == null ? "" : securityHeaders.get("apiNonce");
			}
			Logger.log("apiSignature :" + apiSignature , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiTimeStamp :" + apiTimeStamp , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);
			Logger.log("apiNonce :" + apiNonce , "EficyentIntegrations.java", apiName, null, Logger.CONF, groupId);

			//Headers
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("X-Merchant-Id", merchantId);
			reqPropertyMap.put("X-Api-Key", apiKey);
			reqPropertyMap.put("X-Api-Signature", apiSignature);
			reqPropertyMap.put("X-Api-Timestamp", apiTimeStamp);
			reqPropertyMap.put("X-Api-Nonce", apiNonce);
			//reqPropertyMap.put("X-User-Id", authToken);
			api.setReqPropertyMap(reqPropertyMap);
			
			// insert request to DB (sanitized)
			ArrayList<String> insertReqData = new ArrayList<String>();
			insertReqData.add(groupId);					//0
			insertReqData.add(userId);					//1
			insertReqData.add(apiName);					//2
			insertReqData.add(api.getReqMethod());		//3
			insertReqData.add(api.getApiUrl());			//4
			insertReqData.add(api.getRequestBody());	//5
			insertReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6

			int insertResult = -1;
			try
			{
				insertResult = eficyentCnt.insertEficyentRegisterUser(insertReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName + " Error in calling insertEficyentRegisterUser()", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
			}

			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EficyentIntegrations.java", apiName, null, Logger.INFO, groupId);
				}

				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					String apiResponseStatus="";
					
					reqData.add(res);
					
					try 
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
							
						Logger.log("Parsed Response : " + resultHM , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);							
							
						apiResponseStatus	= resultHM.get("success") == null ? "" : resultHM.get("success") ;
						responseCode		= resultHM.get("code") == null ? "" : resultHM.get("code") ;

						respResult.put("apiResponseStatus", apiResponseStatus);
						respResult.put("responseCode", responseCode);
						
						Logger.log("apiResponseStatus:" +apiResponseStatus , "EficyentIntegrations.java", apiName, null, Logger.INFO,groupId);	
						
						if ("true".equalsIgnoreCase(apiResponseStatus))
						{
							String dataBlock= resultHM.get("data") == null ? "" : resultHM.get("data") ;
							apiStatus="S";
							
							try 
							{
								reqData = new ArrayList<String>();
								HashMap<String,String> dataMap = new HashMap<>();	
								reqData.add(dataBlock);
										
								try
								{
									dataMap = trjsonp.readJSONRequestData(reqData);	
								}
								catch(Throwable t)
								{	
									Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
								}
										
								if (null != dataMap && dataMap.size()>0) 
								{
									String userBlock=  dataMap.get("user") == null ? "" : dataMap.get("user") ;
								
									if (null != userBlock && !"".equalsIgnoreCase(userBlock))
									{
										reqData = new ArrayList<String>();
										HashMap<String,String> userMap = new HashMap<>();	
										reqData.add(userBlock);
										
										try
										{
											userMap = trjsonp.readJSONRequestData(reqData);	
										}
										catch(Throwable t)
										{	
											Logger.log( "Error in readJSONRequestData ", "EficyentIntegrations.java",apiName, t, Logger.CRITICAL,groupId);
										}
										if (null != userMap && userMap.size()>0) 
										{
											eficyentUserId =  userMap.get("unique_id") == null ? "" : userMap.get("unique_id") ;
											apiStatus= "S";
										}
									}
								}
							}
							catch (Throwable t) 
							{
								Logger.log("Error while calling parseResponse card", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
							}
							respResult.put("eficyentUserId", eficyentUserId);
							respResult.put("apiStatus", apiStatus);
						}
						else 
						{
							//failed status
							errorDescription 	=  resultHM.get("error") == null ? "" : resultHM.get("error") ;
							errorCode 			=  resultHM.get("error_code") == null ? "" : resultHM.get("error_code") ;

							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Response- Error in read Error Response", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					respResult.put("apiStatus", apiStatus);
					respResult.put("status", apiResponseStatus);
				}

				ArrayList<String> updateReqData = new ArrayList<String>();
				updateReqData.add(groupId);				//0
				updateReqData.add(userId);				//1
				updateReqData.add("" + insertResult);	//2
				updateReqData.add(res);					//3
				updateReqData.add(apiStatus);			//4
				updateReqData.add(responseCode);		//5
				updateReqData.add(errorCode);			//6
				updateReqData.add(errorDescription);	//7
				updateReqData.add(eficyentUserId);		//8

				try
				{
					eficyentCnt.updateEficyentRegisterUser(updateReqData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateEficyentRegisterUser", "EficyentIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
		}

		return respResult;
	}
}
