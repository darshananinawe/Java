package com.api.remitGuru.component.util;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.api.remitGuru.web.controller.ARPIntegrationController;
import com.api.remitGuru.web.controller.BankController;

public class ARPIntegration {

	static String propApiName ="ARP_INTEGRATION";
	
	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	ARPIntegrationController arpCnt = new ARPIntegrationController();

	  public static String generateHmacSha256(String data, String secret) 
	            throws NoSuchAlgorithmException, InvalidKeyException {
	        
	        if (secret == null || secret.isEmpty()) {
	            throw new IllegalArgumentException("Secret cannot be null or empty");
	        }
	        
	        // IMPORTANT: CryptoJS uses UTF-8 encoding for both data and secret
	        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
	        
	        // CryptoJS converts secret string to UTF-8 bytes
	        SecretKeySpec secretKey = new SecretKeySpec(
	            secret.getBytes(StandardCharsets.UTF_8), 
	            "HmacSHA256"
	        );
	        sha256_HMAC.init(secretKey);
	        
	        // CryptoJS converts data string to UTF-8 bytes
	        byte[] hash = sha256_HMAC.doFinal(data.getBytes(StandardCharsets.UTF_8));
	        
	        // Convert to hex (CryptoJS.enc.Hex)
	        return bytesToHex(hash);
	    }
	    
	    
	    private static String bytesToHex(byte[] bytes) {
	        StringBuilder hexString = new StringBuilder();
	        for (byte b : bytes) {
	            String hex = Integer.toHexString(0xff & b);
	            if (hex.length() == 1) {
	                hexString.append('0');
	            }
	            hexString.append(hex);
	        }
	        return hexString.toString();
	    }
	    
	   
	    public static String getCurrentTimestamp() {
	        long timestampSeconds = System.currentTimeMillis() / 1000;
	        return String.valueOf(timestampSeconds);
	    }
	 
	    public static HashMap<String, String> generatePostmanSignature(
	            String apiKey, String apiSecret, String requestBody) {
	        
	        HashMap<String, String> headers = new HashMap<>();
	        
	        // Generate timestamp (seconds)
	        String timestamp = getCurrentTimestamp();
	        
	        // Postman condition: if body exists and is not null/empty
	        String body = "";
	        if (requestBody != null && !requestBody.isEmpty()) {
	            body = requestBody;
	        }
	        
	        // Create data to sign: apiKey + body + timestamp
	        String dataToSign = apiKey + body + timestamp;
	        
	        // Generate signature
	        String signature = "";
	        try {
	            signature = generateHmacSha256(dataToSign, apiSecret);
	        } catch (Exception e) {
	            System.err.println("Error generating signature: " + e.getMessage());
	            signature = "";
	        }
	        
	        // Populate headers
	        headers.put("x-api-key", apiKey);
	        headers.put("x-timestamp", timestamp);
	        headers.put("x-signature", signature);
	        
	        // Debug logging (equivalent to console.log)
	        System.out.println("API Key: " + apiKey);
	        System.out.println("API Secret: " + apiSecret);
	        System.out.println("Signature: " + signature);
	        System.out.println("Timestamp: " + timestamp);
	        System.out.println("Data to sign: '" + dataToSign + "'");
	        System.out.println("Body: '" + body + "'");
	        
	        return headers;
	    }
	    
	//ARP_CREATE_QUOTE
	public HashMap<String, String>  ArpCreateQuoteFromAmount(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "ARP_QUOTE_FROM_AMOUNT";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn		            = exData.get(2) == null ? "" : exData.get(2);
		String senderId		        = exData.get(3) == null ? "" : exData.get(3);
		String recipientId		    = exData.get(4) == null ? "" : exData.get(4);
		String sendCurrencyCode		= exData.get(5) == null ? "" : exData.get(5);
		String recvCurrencyCode		= exData.get(6) == null ? "" : exData.get(6);
		String amount    		    = exData.get(7) == null ? "" : exData.get(7);
		
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "", responseData="",apiKey="",apiSecret="",apiEnvironment="";
			String rate="", expires="",arpQuoteId="",respfromAmount="",resptoAmount="",errorDesc="",status="";
			
			try
			{
				propMap = arpCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "ARPIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey				    = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiSecret				= propMap.get("apiSecret") == null ? "" : propMap.get("apiSecret");
		        senderId            	= propMap.get("arpQuoteSenderId") == null ? "" : propMap.get("arpQuoteSenderId");
		        recipientId         	= propMap.get("arpQuoteRecipientId") == null ? "" : propMap.get("arpQuoteRecipientId"); 
		        apiEnvironment			= propMap.get("apiEnvironment") == null ? "" : propMap.get("apiEnvironment");
			}
			else
			{
				Logger.log("ArpCreateQuoteFromAmount   Api  properties not found  for userId  :", "ARPIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
		    String timestamp = getCurrentTimestamp();
		    ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(senderId);	//0
			reqValueList.add(recipientId);	//1
			reqValueList.add(sendCurrencyCode);	//2
			reqValueList.add(recvCurrencyCode);	//3
            reqValueList.add(amount);

			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "ArpIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "ArpIntegration.java", apiName, null, Logger.CONF,groupId);
			
            String body = "";
            
            if (api.getRequestBody() != null && !api.getRequestBody().isEmpty()) {
                body = api.getRequestBody();
            } else {
                body = "";
            }
        
	        String dataToSign = apiKey + body + timestamp;
	        HashMap<String, String> signature = new HashMap<String, String>();
	        
	        try
	        {
	           signature = generatePostmanSignature(apiKey, apiSecret, body);
	        } 
	        catch (Exception e) 
	        {
	            Logger.log(apiName + " Error generating signature. Data: " + dataToSign,"ARPIntegration.java", apiName, e, Logger.CRITICAL, groupId);    
	        }

		
	        HashMap<String,String> reqPropertyMap = new HashMap<>();
	        reqPropertyMap.put("Accept", "application/json");
	        reqPropertyMap.put("Content-Type", "application/json");
	        reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
	        reqPropertyMap.put("x-api-key", signature.get("x-api-key"));
	        reqPropertyMap.put("x-timestamp", signature.get("x-timestamp"));
	        reqPropertyMap.put("x-signature", signature.get("x-signature"));
	        reqPropertyMap.put("x-environment", apiEnvironment);
	        
	        api.setReqPropertyMap(reqPropertyMap);
        
	        // Log for debugging
	        Logger.log(apiName + " Headers - API Key: " + apiKey +", Timestamp: " + timestamp +", Signature: " + signature, "ARPIntegration.java", apiName, null, Logger.INFO, groupId);
        
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(rgtn);//2
			exrateData.add(sendCurrencyCode);//3
			exrateData.add(recvCurrencyCode);//4
		    exrateData.add(amount);//5
			exrateData.add(api.getReqMethod());//6
			exrateData.add(api.getApiUrl());//7
			exrateData.add(api.getRequestBody());//8
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
						
			int insertResult	= -1;
			
			try
			{
				insertResult = arpCnt.insertArpCreateQuote(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertArpCreateQuote()", "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "ARPIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "ARPIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("ArpCreateQuoteFromAmount-  stopped : " + api.toString() , "ARPIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
					}
					catch(Throwable t)
					{
						Logger.log(apiName+"Error in calling json parser", "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "ARPIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					status 	= resultHM.get("success") == null ? "" : resultHM.get("success"); 
					responseData 	= resultHM.get("data") == null ? "" : resultHM.get("data"); 
				
					if ("true".equalsIgnoreCase(status))
					{
							apiStatus="S";
							
							try 
							{
								ArrayList respData = new ArrayList();
								HashMap<String,String> resultHm = new HashMap<>();	
								
								respData.add(responseData);
										
								try
								{
									resultHm = trjsonp.readJSONRequestData(respData);	
								}
								catch(Throwable t)
								{	
									Logger.log( "Error in readJSONRequestData ", "ARPPaymentStatus.java",apiName, t, Logger.CRITICAL,groupId);
								}
										
								if (null != resultHm && resultHm.size()>0) 
								{
									arpQuoteId     =  resultHm.get("id") == null ? "" : resultHm.get("id") ;
									rate           =  resultHm.get("rate") == null ? "" : resultHm.get("rate") ;
									respfromAmount =  resultHm.get("fromAmount") == null ? "" : resultHm.get("fromAmount") ;
									resptoAmount   =  resultHm.get("toAmount") == null ? "" : resultHm.get("toAmount") ;
									expires        =  resultHm.get("expiresAt") == null ? "" : resultHm.get("expiresAt") ;
								}		
							}
							catch (Throwable t) 
							{
								Logger.log("Error while calling parseResponse card", "ARPPaymentStatus.java", apiName, t, Logger.CRITICAL, groupId);
							}
						
					}
					else
					{
					   errorDesc = resultHM.get("error") == null ? "" : resultHM.get("error"); 
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", apiStatus);
					respResult.put("status", status);
					respResult.put("quoteId", arpQuoteId);
					respResult.put("rate", rate);
					respResult.put("expires", expires);
					respResult.put("fromAmount", respfromAmount);
					respResult.put("toAmount", resptoAmount);
					respResult.put("errorDescription", errorDesc);
				}
				else
				{
					Logger.log("ArpCreateQuoteFromAmount API Response Blank: " + res, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	
				    exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2//cqId
					exrateData.add(res);				//3
					exrateData.add(apiStatus);			//4
					exrateData.add(status);				//5
					exrateData.add(arpQuoteId);			//6
					exrateData.add(rate);				//7
					exrateData.add(expires);			//8
					exrateData.add(resptoAmount);			//9
					exrateData.add(errorDesc);			//10
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//11
					
					try
					{
						updateResult = arpCnt.updateArpCreateQuote(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateArpCreateQuote- Error while calling updateArpCreateQuote exrateData : " + exrateData, "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("ArpCreateQuoteFromAmount Integration is stopped due to issues " + api.toString() ,"ARPIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("ArpCreateQuoteFromAmount Integration final feeResponse : " + respResult, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	
	}
	
	//ArpCreateQuotToAmount
	public HashMap<String, String>  ArpCreateQuotToAmount(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "ARP_QUOTE_TO_AMOUNT";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn		            = exData.get(2) == null ? "" : exData.get(2);
		String senderId		        = exData.get(3) == null ? "" : exData.get(3);
		String recipientId		    = exData.get(4) == null ? "" : exData.get(4);
		String sendCurrencyCode		= exData.get(5) == null ? "" : exData.get(5);
		String recvCurrencyCode		= exData.get(6) == null ? "" : exData.get(6);
		String amount    		    = exData.get(7) == null ? "" : exData.get(7);
		
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",responseData="",apiKey="",apiSecret="",apiEnvironment="";
			String rate="", expires="",arpQuoteId="",respfromAmount="",resptoAmount="",errorDesc="",status="";
			
			try
			{
				propMap = arpCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "ARPIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey				    = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiSecret				= propMap.get("apiSecret") == null ? "" : propMap.get("apiSecret");
		        senderId            	= propMap.get("arpSenderId") == null ? "" : propMap.get("arpSenderId");
		        apiEnvironment			= propMap.get("apiEnvironment") == null ? "" : propMap.get("apiEnvironment");
			}
			else
			{
				Logger.log("ArpCreateQuotToAmount   Api  properties not found  for userId  :", "ARPIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
		    String timestamp = getCurrentTimestamp();
		    ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(senderId);	//0			
			reqValueList.add(recipientId);	//1
			reqValueList.add(sendCurrencyCode);	//2
			reqValueList.add(recvCurrencyCode);	//3
            reqValueList.add(amount);

			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "ArpIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "ArpIntegration.java", apiName, null, Logger.CONF,groupId);
			
            String body = "";
            if (api.getRequestBody() != null && !api.getRequestBody().isEmpty()) {
                body = api.getRequestBody();
            } else {
                body = "";
            }
        
	        String dataToSign = apiKey + body + timestamp;
	        HashMap<String, String> signature = new HashMap<String, String>();
	        
	        try
	        {
	           signature = generatePostmanSignature(apiKey, apiSecret, body);
	        } 
	        catch (Exception e) 
	        {
	            Logger.log(apiName + " Error generating signature. Data: " + dataToSign,"ARPIntegration.java", apiName, e, Logger.CRITICAL, groupId);    
	        }

		
	        HashMap<String,String> reqPropertyMap = new HashMap<>();
	        reqPropertyMap.put("Accept", "application/json");
	        reqPropertyMap.put("Content-Type", "application/json");
	        reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
	        reqPropertyMap.put("x-api-key", signature.get("x-api-key"));
	        reqPropertyMap.put("x-timestamp", signature.get("x-timestamp"));
	        reqPropertyMap.put("x-signature", signature.get("x-signature"));
	        reqPropertyMap.put("x-environment", apiEnvironment);
	        
	        api.setReqPropertyMap(reqPropertyMap);
	        
	        // Log for debugging
	        Logger.log(apiName + " Headers - API Key: " + apiKey +", Timestamp: " + timestamp +", Signature: " + signature, "ARPIntegration.java", apiName, null, Logger.INFO, groupId);
        
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(rgtn);//2
			exrateData.add(sendCurrencyCode);//3
			exrateData.add(recvCurrencyCode);//4
		    exrateData.add(amount);//5
			exrateData.add(api.getReqMethod());//6
			exrateData.add(api.getApiUrl());//7
			exrateData.add(api.getRequestBody());//8
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
						
			int insertResult	= -1;
			
			try
			{
				insertResult = arpCnt.insertArpCreateQuote(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertArpCreateQuote()", "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "ARPIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "ARPIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("ArpCreateQuotToAmount-  stopped : " + api.toString() , "ARPIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
					}
					catch(Throwable t)
					{
						Logger.log(apiName+"Error in calling json parser", "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "ARPIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					status 	= resultHM.get("success") == null ? "" : resultHM.get("success"); 
					responseData 	= resultHM.get("data") == null ? "" : resultHM.get("data"); 
				
					if ("true".equalsIgnoreCase(status))
					{
						apiStatus="S";
							
						try 
						{
							ArrayList respData = new ArrayList();
							HashMap<String,String> resultHm = new HashMap<>();	
								
							respData.add(responseData);
										
							try
							{
								resultHm = trjsonp.readJSONRequestData(respData);	
							}
							catch(Throwable t)
							{	
								Logger.log( "Error in readJSONRequestData ", "ARPPaymentStatus.java",apiName, t, Logger.CRITICAL,groupId);
							}
										
							if (null != resultHm && resultHm.size()>0) 
							{
								arpQuoteId     =  resultHm.get("id") == null ? "" : resultHm.get("id") ;
								rate           =  resultHm.get("rate") == null ? "" : resultHm.get("rate") ;
								respfromAmount =  resultHm.get("fromAmount") == null ? "" : resultHm.get("fromAmount") ;
								resptoAmount   =  resultHm.get("toAmount") == null ? "" : resultHm.get("toAmount") ;
								expires        =  resultHm.get("expiresAt") == null ? "" : resultHm.get("expiresAt") ;
							}		
						}
						catch (Throwable t) 
						{
							Logger.log("Error while calling parseResponse card", "ARPPaymentStatus.java", apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else
					{
					   errorDesc = resultHM.get("error") == null ? "" : resultHM.get("error"); 
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", apiStatus);
					respResult.put("status", status);
					respResult.put("quoteId", arpQuoteId);
					respResult.put("rate", rate);
					respResult.put("expires", expires);
					respResult.put("fromAmount", respfromAmount);
					respResult.put("toAmount", resptoAmount);
					respResult.put("errorDescription", errorDesc);
				}
				else
				{
					Logger.log("ArpCreateQuotToAmount API Response Blank: " + res, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	
				    exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2//cqId
					exrateData.add(res);				//3
					exrateData.add(apiStatus);			//4
					exrateData.add(status);				//5
					exrateData.add(arpQuoteId);			//6
					exrateData.add(rate);				//7
					exrateData.add(expires);			//8
					exrateData.add(resptoAmount);			//9
					exrateData.add(errorDesc);			//10
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//11
					
					try
					{
						updateResult = arpCnt.updateArpCreateQuote(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateArpCreateQuote- Error while calling updateArpCreateQuote exrateData : " + exrateData, "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("ArpCreateQuotToAmount Integration is stopped due to issues " + api.toString() ,"ARPIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("ArpCreateQuotToAmount Integration final feeResponse : " + respResult, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	//ArpCreateTransaction
	public HashMap<String, String>  ArpCreateTransaction(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "ARP_TRANSACTION";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn		            = exData.get(2) == null ? "" : exData.get(2);
		String senderId		        = exData.get(3) == null ? "" : exData.get(3);
		String recipientId		    = exData.get(4) == null ? "" : exData.get(4);
		String quoteId		        = exData.get(5) == null ? "" : exData.get(5);
		String Purpose		        = exData.get(6) == null ? "" : exData.get(6);
		
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "", txnNotes="",responseData="",apiKey="",apiSecret="",apiEnvironment="";
			String respMsg="",respDataStatus="",transactionId="",errorDesc="",status="";
			
			try
			{
				propMap = arpCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "ARPIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey				    = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiSecret				= propMap.get("apiSecret") == null ? "" : propMap.get("apiSecret");
				txnNotes                = propMap.get("arpTxnNotes") == null ? "" : propMap.get("arpTxnNotes");
		        senderId            	= propMap.get("arpSenderId") == null ? "" : propMap.get("arpSenderId");
		        apiEnvironment			= propMap.get("apiEnvironment") == null ? "" : propMap.get("apiEnvironment");
			}
			else
			{
				Logger.log("ArpCreateTransaction   Api  properties not found  for userId  :", "ARPIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
		    String timestamp = getCurrentTimestamp();
		    ArrayList<String> reqValueList = new ArrayList<String>();
			
		    reqValueList.add(quoteId);
		    reqValueList.add(senderId);	//0
			reqValueList.add(recipientId);	//1
			reqValueList.add(txnNotes);	//2
			reqValueList.add(Purpose);	//3

			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "ArpIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "ArpIntegration.java", apiName, null, Logger.CONF,groupId);
			
            String body = "";
            if (api.getRequestBody() != null && !api.getRequestBody().isEmpty())
            {
	            body = api.getRequestBody();
            }
            else
            {
            	body = "";
            }
        
	        HashMap<String, String> signature = new HashMap<String, String>();
	        
	        try
	        {
	           signature = generatePostmanSignature(apiKey, apiSecret, body);
	        } 
	        catch (Exception e) 
	        {
	            Logger.log(apiName + " Error generating signature" + apiKey + body + timestamp,"ARPIntegration.java", apiName, e, Logger.CRITICAL, groupId);    
	        }

	        //set Property
	        HashMap<String,String> reqPropertyMap = new HashMap<>();
	        reqPropertyMap.put("Accept", "application/json");
	        reqPropertyMap.put("Content-Type", "application/json");
	        reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
	        reqPropertyMap.put("x-api-key", signature.get("x-api-key"));
	        reqPropertyMap.put("x-timestamp", signature.get("x-timestamp"));
	        reqPropertyMap.put("x-signature", signature.get("x-signature"));
	        reqPropertyMap.put("x-environment", apiEnvironment);
        
	        api.setReqPropertyMap(reqPropertyMap);
        
	        // Log for debugging
	        Logger.log(apiName + " Headers - API Key: " + apiKey +", Timestamp: " + timestamp +", Signature: " + signature, "ARPIntegration.java", apiName, null, Logger.INFO, groupId);
			
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(rgtn);//2
			exrateData.add(quoteId);//3
			exrateData.add(recipientId);//4
			exrateData.add(api.getReqMethod());//5
			exrateData.add(api.getApiUrl());//6
			exrateData.add(api.getRequestBody());//7
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
						
			int insertResult	= -1;
			
			try
			{
				insertResult = arpCnt.insertArpTransaction(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertArpTransaction()", "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "ARPIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "ARPIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("ArpCreateTransaction -  stopped : " + api.toString() , "ARPIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
					}
					catch(Throwable t)
					{
						Logger.log(apiName+"Error in calling json parser", "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "ARPIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					status      	= resultHM.get("success") == null ? "" : resultHM.get("success"); 
					responseData 	= resultHM.get("data") == null ? "" : resultHM.get("data"); 
				
					if ("true".equalsIgnoreCase(status))
					{
						apiStatus="S";
							
						try 
						{
							ArrayList respData = new ArrayList();
							HashMap<String,String> resultHm = new HashMap<>();	
								
							respData.add(responseData);
										
							try
							{
								resultHm = trjsonp.readJSONRequestData(respData);	
							}
							catch(Throwable t)
							{	
								Logger.log( "Error in readJSONRequestData ", "ARPPaymentStatus.java",apiName, t, Logger.CRITICAL,groupId);
							}
							
							if (null != resultHm && resultHm.size()>0) 
							{
									transactionId        =  resultHm.get("transactionId") == null ? "" : resultHm.get("transactionId") ;
									respDataStatus       =  resultHm.get("status") == null ? "" : resultHm.get("status") ;
									respMsg              =  resultHm.get("message") == null ? "" : resultHm.get("message") ;
							}	
						}
						catch (Throwable t) 
						{
							Logger.log("Error while calling parseResponse card", "ARPPaymentStatus.java", apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else
					{
					   errorDesc = resultHM.get("error") == null ? "" : resultHM.get("error"); 
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", apiStatus);
					respResult.put("status", status);
					respResult.put("transactionId", transactionId);
					respResult.put("respDataStatus", respDataStatus);
					respResult.put("respMsg", respMsg);
					respResult.put("errorDescription", errorDesc);
				}
				else
				{
					Logger.log("ArpCreateTransaction API Response Blank: " + res, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	
				    exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2//cqId
					exrateData.add(res);				//3
					exrateData.add(apiStatus);			//4
					exrateData.add(status);				//5
					exrateData.add(transactionId);		//6
					exrateData.add(respMsg);			//7
					exrateData.add(respDataStatus);		//8
					exrateData.add(errorDesc);			//9
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//10
					
					try
					{
						updateResult = arpCnt.updateArpTransaction(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateArpCreateQuote- Error while calling updateArpTransaction exrateData : " + exrateData, "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("ArpCreateTransaction Integration is stopped due to issues " + api.toString() ,"ARPIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("ArpCreateTransaction Integration final feeResponse : " + respResult, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	//ArpTransactionStatus
	public HashMap<String, String>  ArpTransactionStatus(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "ARP_TRANSACTION_STATUS";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn		            = exData.get(2) == null ? "" : exData.get(2);
		String arpRefNo		        = exData.get(3) == null ? "" : exData.get(3);
		
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",responseData="",apiKey="",apiSecret="",apiEnvironment="";
			String txnStatus="",errorDesc="",status="";
			
			try
			{
				propMap = arpCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "ARPIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey				    = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiSecret				= propMap.get("apiSecret") == null ? "" : propMap.get("apiSecret");
		        apiEnvironment			= propMap.get("apiEnvironment") == null ? "" : propMap.get("apiEnvironment");
			}
			else
			{
				Logger.log("ArpTransactionStatus   Api  properties not found  for userId  :", "ARPIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
		    String timestamp = getCurrentTimestamp();
		    ArrayList<String> reqValueList = new ArrayList<String>();
			
		    reqValueList.add(arpRefNo);

			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "ArpIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "ArpIntegration.java", apiName, null, Logger.CONF,groupId);
            
	        HashMap<String, String> signature = new HashMap<String, String>();
        
	        try
	        {
	           signature = generatePostmanSignature(apiKey, apiSecret, "");
	        } 
	        catch (Exception e) 
	        {
	            Logger.log(apiName + " Error generating signature. Data: " + apiKey + timestamp,"ARPIntegration.java", apiName, e, Logger.CRITICAL, groupId);    
	        }

		
	        HashMap<String,String> reqPropertyMap = new HashMap<>();
	        reqPropertyMap.put("Accept", "application/json");
	        reqPropertyMap.put("Content-Type", "application/json");
	        reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
	        reqPropertyMap.put("x-api-key", signature.get("x-api-key"));
	        reqPropertyMap.put("x-timestamp", signature.get("x-timestamp"));
	        reqPropertyMap.put("x-signature", signature.get("x-signature"));
	        reqPropertyMap.put("x-environment", apiEnvironment);
	        
	        api.setReqPropertyMap(reqPropertyMap);
	        
	        // Log for debugging
	        Logger.log(apiName + " Headers - API Key: " + apiKey +", Timestamp: " + timestamp +", Signature: " + signature, "ARPIntegration.java", apiName, null, Logger.INFO, groupId);
        
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(rgtn);//2
			exrateData.add(arpRefNo);//3
			exrateData.add(api.getReqMethod());//4
			exrateData.add(api.getApiUrl());//5
			exrateData.add(api.getRequestBody());//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
						
			int insertResult	= -1;
			
			try
			{
				insertResult = arpCnt.insertArpTransactionStatus(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertArpTransactionStatus()", "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "ARPIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "ARPIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("ArpTransactionStatus -  stopped : " + api.toString() , "ARPIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
					}
					catch(Throwable t)
					{
						Logger.log(apiName+"Error in calling json parser", "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "ARPIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					status      	= resultHM.get("success") == null ? "" : resultHM.get("success"); 
					responseData 	= resultHM.get("data") == null ? "" : resultHM.get("data"); 
				
					if ("true".equalsIgnoreCase(status))
					{
						apiStatus="S";
							
						try 
						{
							ArrayList respData = new ArrayList();
							HashMap<String,String> resultHm = new HashMap<>();	
								
							respData.add(responseData);
										
							try
							{
								resultHm = trjsonp.readJSONRequestData(respData);	
							}
							catch(Throwable t)
							{	
								Logger.log( "Error in readJSONRequestData ", "ARPPaymentStatus.java",apiName, t, Logger.CRITICAL,groupId);
							}
										
							if (null != resultHm && resultHm.size()>0) 
							{
									txnStatus       =  resultHm.get("status") == null ? "" : resultHm.get("status") ;
							}
						}
						catch (Throwable t) 
						{
							Logger.log("Error while calling parseResponse card", "ARPPaymentStatus.java", apiName, t, Logger.CRITICAL, groupId);
						}	
					}
					else
					{
					   errorDesc = resultHM.get("error") == null ? "" : resultHM.get("error"); 
					}
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", apiStatus);
					respResult.put("status", status);
					respResult.put("txnStatus", txnStatus);
					respResult.put("errorDescription", errorDesc);
				}
				else
				{
					Logger.log("ARPCreateQuote API Response Blank: " + res, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	
				    exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2//cqId
					exrateData.add(res);				//3
					exrateData.add(apiStatus);			//4
					exrateData.add(status);				//5
					exrateData.add(txnStatus);		    //6
					exrateData.add(errorDesc);			//7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = arpCnt.updateArpTransactionStatus(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateArpTransactionStatus- Error while calling updateArpTransactionStatus exrateData : " + exrateData, "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("ArpTransactionStatus Integration is stopped due to issues " + api.toString() ,"ARPIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("ArpTransactionStatus Integration final feeResponse : " + respResult, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String>  ArpCreateRecipient(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn		            = exData.get(2) == null ? "" : exData.get(2);
		String senderId		        = exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode		= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrencyCode		= exData.get(5) == null ? "" : exData.get(5);
		String recvNickName	        = exData.get(6) == null ? "" : exData.get(6);
		String recvFirstName		= exData.get(7) == null ? "" : exData.get(7);
		String recvMiddleName		= exData.get(8) == null ? "" : exData.get(8);
		String recvLastName	        = exData.get(9) == null ? "" : exData.get(9);
		String recvGender		    = exData.get(10) == null ? "" : exData.get(10);
		String recvDob		        = exData.get(11) == null ? "" : exData.get(11);
		String recvAdd              = exData.get(12) == null ? "" : exData.get(12);
		String recvCountry		    = exData.get(13) == null ? "" : exData.get(13);
		String recvState	        = exData.get(14) == null ? "" : exData.get(14);
		String recvCity		        = exData.get(15) == null ? "" : exData.get(15);
		String recvPincode		    = exData.get(16) == null ? "" : exData.get(16);
		String recvMobileNo		    = exData.get(17) == null ? "" : exData.get(17);
		String recvModeCode		    = exData.get(18) == null ? "" : exData.get(18);
		String recvAccHolderName    = exData.get(19) == null ? "" : exData.get(19);
		String recvAccNo	        = exData.get(20) == null ? "" : exData.get(20);
		String recvAccType		    = exData.get(21) == null ? "" : exData.get(21);
		String recvMicr		        = exData.get(22) == null ? "" : exData.get(22);
		String recvBankName		    = exData.get(23) == null ? "" : exData.get(23);
		String recvBankBranch       = exData.get(24) == null ? "" : exData.get(24);
		String recvBankState        = exData.get(25) == null ? "" : exData.get(25);
		String recvBankCity	        = exData.get(26) == null ? "" : exData.get(26);
		String recvIdType		    = exData.get(27) == null ? "" : exData.get(27);
		String recvIdValue	        = exData.get(28) == null ? "" : exData.get(28);
		String recvRelationship		= exData.get(29) == null ? "" : exData.get(29);
		String recvBranchId         = exData.get(30) == null ? "" : exData.get(30);
		String recvEmail            = exData.get(31) == null ? "" : exData.get(31);
		String recvType             = exData.get(32) == null ? "" : exData.get(32);
		String amount               = exData.get(33) == null ? "" : exData.get(33);
		
		String apiName				= "ARP_CREATE_RECIPIENT_"+recvCountryCode;
		String res 					= "";
		String recvIsoCountryCode	= "",arpPaymentType="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		//get receiver ISO Country Code
		com.api.remitGuru.web.controller.CountryController countryCnt= new com.api.remitGuru.web.controller.CountryController();
		ArrayList countryDtls = new ArrayList();
		
		try
		{
			countryDtls = countryCnt.getCountryDetails(recvCountryCode,groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "getCountryDetails()", "ARPIntegration.java",apiName, t, Logger.CRITICAL, groupId);
		}
		if(countryDtls != null && countryDtls.size() > 0)
		{
			String [] temp	= (String [])countryDtls.get(0);
			recvIsoCountryCode		= temp[2];
		}
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			ArrayList<String> exrateData = new ArrayList<String>();
			
			String readTimeOut = "", connectionTimeOut = "",arpBankCode="",arpBankName="",  responseData="",apiKey="",apiSecret="";
			String  thresholdAmount="",responseMsg="",receipentId="",errorDesc="",status="",apiEnvironment="";
			int insertResult	= -1;
			
			try
			{
				propMap = arpCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "ARPIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey				    = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiSecret				= propMap.get("apiSecret") == null ? "" : propMap.get("apiSecret");
				thresholdAmount         = propMap.get("arpThresholdAmount") == null ? "" : propMap.get("arpThresholdAmount");
		        senderId            	= propMap.get("arpSenderId") == null ? "" : propMap.get("arpSenderId");
		        apiEnvironment			= propMap.get("apiEnvironment") == null ? "" : propMap.get("apiEnvironment");
			}
			else
			{
				Logger.log("ArpCreateRecipient   Api  properties not found  for userId  :", "ARPIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
		    String timestamp = getCurrentTimestamp();
		    
		    if ("DC".equalsIgnoreCase(recvModeCode))
			{
				BankController bankCnt=new BankController();
				ArrayList mgBankReqData = new ArrayList();
				ArrayList mgBankResult= new ArrayList();
				
				mgBankReqData.add(groupId);
				mgBankReqData.add(recvCountryCode);
				mgBankReqData.add(recvBankName);
				mgBankReqData.add(recvMicr);
				
				try
				{
					mgBankResult  = bankCnt.getMoneygramBankDtls(mgBankReqData);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getMoneygramBankDtls ()  ", "ARPIntegration.java", apiName, t, Logger.CRITICAL,groupId);
				}
				
				Logger.log("INFO: IME BANK DETAILS for userId : "+userId+":"+mgBankResult.size(), "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
				
				if(mgBankResult != null && mgBankResult.size() > 0)
				{
					String [] temp1	= (String []) mgBankResult.get(0);
					arpBankName  	= temp1[5] == null ? "" : temp1[5];
					arpBankCode		= temp1[6]   == null ? "" : temp1[6];
				}
				else
				{
					Logger.log("INFO: IME BANK DETAILS BLANK for rgtn : "+rgtn, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
				}
			
		    	if("IND".equalsIgnoreCase(recvIsoCountryCode))
		    	{
		    		arpPaymentType="BANK_ACCOUNT";
		    	}
		    	else if("PHL".equalsIgnoreCase(recvIsoCountryCode))
		    	{
		    		double txnAmounts 		= Double.parseDouble(amount);
					double thresholdAmounts = Double.parseDouble(thresholdAmount);
					 
		    		if(txnAmounts<=thresholdAmounts)
		    		{
		    			arpPaymentType="INSTAPAY";
		    		}
		    		else
		    		{
		    			arpPaymentType="PESONet";
		    		}
		    	}
			}
			
		    if (null != arpBankCode && !"".equalsIgnoreCase(arpBankCode))
		    {
		    	ArrayList<String> reqValueList = new ArrayList<String>();
		    	reqValueList.add(senderId);	        //0
				reqValueList.add(recvCountryCode);	//1
				reqValueList.add(recvCurrencyCode);	//2
				reqValueList.add(recvNickName);     //3
				reqValueList.add(recvFirstName);	//4
				reqValueList.add(recvMiddleName);	//5
				reqValueList.add(recvLastName);	    //6
				reqValueList.add(recvGender);       //7
				reqValueList.add(recvDob);	        //8
				reqValueList.add(recvAdd);	        //9
				reqValueList.add(recvCountry);	    //10
				reqValueList.add(recvState);        //11
				reqValueList.add(recvCity);     	//12
				reqValueList.add(recvPincode);  	//13
				reqValueList.add(recvMobileNo);	    //14
				reqValueList.add(recvModeCode);     //15
				reqValueList.add(recvAccHolderName);//16
				reqValueList.add(recvAccNo);	    //17
				reqValueList.add(recvAccType);	    //18
				reqValueList.add(recvMicr);         //19
				reqValueList.add(recvBankName);	    //20
				reqValueList.add(recvBankBranch);	//21
				reqValueList.add(recvBankState);	//22
				reqValueList.add(recvBankCity);     //23
				reqValueList.add(recvIdType);	    //24
				reqValueList.add(recvIdValue);	    //25
				reqValueList.add(recvRelationship);	//26
				reqValueList.add(recvBranchId);     //27
				reqValueList.add(recvEmail);	    //28
				reqValueList.add(recvType);     	//29
				reqValueList.add(amount);	        //30
				reqValueList.add(recvIsoCountryCode);//31
				reqValueList.add(arpPaymentType);   //32
				reqValueList.add(arpBankName);      //33
				reqValueList.add(arpBankCode);      //34

				api.setReqValueList(reqValueList);			
										
				api.setRequestBodyData();
					
				Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "ArpIntegration.java", apiName, null, Logger.CONF,groupId);
					
				Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "ArpIntegration.java", apiName, null, Logger.CONF,groupId);
				
				String body = "";

				if (api.getRequestBody() != null && !api.getRequestBody().isEmpty())
				{
					body = api.getRequestBody();
				}
				else
				{
					body = "";
				}
				
				String dataToSign = apiKey + body + timestamp;
				HashMap<String, String> signature = new HashMap<String, String>();
				try
				{
					signature = generatePostmanSignature(apiKey, apiSecret, body);
			    }
				catch (Exception e)
				{
					Logger.log(apiName + " Error generating signature. Data: " + dataToSign,"ARPIntegration.java", apiName, e, Logger.CRITICAL, groupId);    
			    }

					
			    HashMap<String,String> reqPropertyMap = new HashMap<>();
			    reqPropertyMap.put("Accept", "application/json");
			    reqPropertyMap.put("Content-Type", "application/json");
			    reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			    reqPropertyMap.put("x-api-key", signature.get("x-api-key"));
			    reqPropertyMap.put("x-timestamp", signature.get("x-timestamp"));
			    reqPropertyMap.put("x-signature", signature.get("x-signature"));
			    reqPropertyMap.put("x-environment", apiEnvironment);
			        
			    api.setReqPropertyMap(reqPropertyMap);
			        
			    // Log for debugging
			    Logger.log(apiName + " Headers - API Key: " + apiKey +", Timestamp: " + timestamp +", Signature: " + signature, "ARPIntegration.java", apiName, null, Logger.INFO, groupId);
				
				exrateData.add(groupId);//0			
				exrateData.add(userId);	//1
				exrateData.add(rgtn);//2
				exrateData.add(senderId);//3
				exrateData.add(arpPaymentType);//4
				exrateData.add(recvIsoCountryCode);//5
				exrateData.add(api.getReqMethod());//6
				exrateData.add(api.getApiUrl());//7
				exrateData.add(api.getRequestBody());//8
				exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9

				try
				{
					insertResult = arpCnt.insertCreateRecipientDtls(exrateData);
				}
				catch(Throwable t)
				{
					Logger.log(apiName+ "Error in calling insertCreateRecipientDtls()", "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "ARPIntegration.java", apiName, null, Logger.INFO, groupId);
		    }
					
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "ARPIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("ArpCreateRecipient -  stopped : " + api.toString() , "ARPIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
					}
					catch(Throwable t)
					{
						Logger.log(apiName+"Error in calling json parser", "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "ARPIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					status      	= resultHM.get("success") == null ? "" : resultHM.get("success"); 
					responseMsg 	= resultHM.get("message") == null ? "" : resultHM.get("message");
					responseData 	= resultHM.get("data") == null ? "" : resultHM.get("data"); 
				
					if ("true".equalsIgnoreCase(status))
					{
						apiStatus="S";
						try 
						{
							ArrayList respData = new ArrayList();
							HashMap<String,String> resultHm = new HashMap<>();	
								
							respData.add(responseData);
										
							try
							{
								resultHm = trjsonp.readJSONRequestData(respData);	
							}
							catch(Throwable t)
							{	
								Logger.log( "Error in readJSONRequestData ", "ARPPaymentStatus.java",apiName, t, Logger.CRITICAL,groupId);
							}
										
							if (null != resultHm && resultHm.size()>0) 
							{
								receipentId        =  resultHm.get("id") == null ? "" : resultHm.get("id") ;
							}	
						}
						catch (Throwable t) 
						{
								Logger.log("Error while calling parseResponse card", "ARPPaymentStatus.java", apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else
					{
					   errorDesc = resultHM.get("message") == null ? "" : resultHM.get("message"); 
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", apiStatus);
					respResult.put("status", status);
					respResult.put("receipentId", receipentId);
					respResult.put("responseMsg", responseMsg);
					respResult.put("errorDescription", errorDesc);
				}
				else
				{
					Logger.log("ArpCreateRecipient API Response Blank: " + res, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	
				    exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2//cqId
					exrateData.add(res);				//3
					exrateData.add(apiStatus);			//4
					exrateData.add(status);				//5
					exrateData.add(receipentId);		//6
					exrateData.add(responseMsg);		//7
					exrateData.add(errorDesc);			//8
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = arpCnt.updateArpCreateRecipient(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateArpCreateRecipient- Error while calling updateArpCreateRecipient exrateData : " + exrateData, "ARPIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("ArpCreateRecipient Integration is stopped due to issues " + api.toString() ,"ARPIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("ArpCreateRecipient Integration final Response : " + respResult, "ARPIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
}
