package com.api.remitGuru.component.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import com.api.remitGuru.web.controller.TabapayIntegrationController;
import com.api.remitGuru.web.controller.TabapayIntegrationController;
import org.json.JSONArray;
import org.json.JSONObject;



public class TabapayIntegration 
{
	static String propApiName ="TABAPAY_INTEGRATIONS";

	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	
	TabapayIntegrationController tbCnt =new TabapayIntegrationController();
	
	public HashMap<String, String> TabapayQueryCard(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "TABAPAY_QUERY_CARD";
		String status 				= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String userId						= exData.get(1) == null ? "" : exData.get(1);
		String recvModeCode 				= exData.get(2) == null ? "" : exData.get(2).toString();
		String rgtn 						= exData.get(3) == null ? "" : exData.get(3).toString();
		String sendCountryCode 				= exData.get(4) == null ? "" : exData.get(4).toString();
		String sendCurrencyCode 			= exData.get(5) == null ? "" : exData.get(5).toString();
		String recvCountryCode 				= exData.get(6) == null ? "" : exData.get(6).toString();
		String recvCurrencyCode				= exData.get(7) == null ? "" : exData.get(7).toString();
		String accountID 					= exData.get(8) == null ? "" : exData.get(8).toString();
		String devId 						= exData.get(9) == null ? "" : exData.get(9).toString();
		String devBlob 						= exData.get(10) == null ? "" : exData.get(10).toString();
		String accountNumber 				= exData.get(11) == null ? "" : exData.get(11).toString();
		String expirationDate 				= exData.get(12) == null ? "" :exData.get(12).toString();
		String cryptogram 					= exData.get(13) == null ? "" : exData.get(13).toString();
		String transactionID 				= exData.get(14) == null ? "" :exData.get(14).toString();
		String network 						= exData.get(15) == null ? "" : exData.get(15).toString();
		String nwType 						= exData.get(16) == null ? "" : exData.get(16).toString();
		String keyID 						= exData.get(17) == null ? "" : exData.get(17).toString();
		String data							= exData.get(18) == null ? "" : exData.get(18).toString();
		String token 						= exData.get(19) == null ? "" : exData.get(19).toString();
		String firstName 					= exData.get(20) == null ? "" : exData.get(20).toString();
		String lastName 					= exData.get(21) == null ? "" : exData.get(21).toString();
		String zipcode 						= exData.get(22) == null ? "" : exData.get(22).toString();
	
		String message="",responseCode="",res=""; 	

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",bearerToken="";
			String errorCode="",errorMsg="";
			String card="",bin="",last4="",nameFI="",push="",pull="";
			String pullEnabled="",network1="",type="",regulated="",currency="",country="";
			String pushEnabled="",network2="",type1="",regulated1="",currency1="",country1="",availability1="";

			try
			{
				propMap = tbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "TabapayIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				bearerToken 			= propMap.get("bearerToken") == null ? "" : propMap.get("bearerToken");
			}
			else
			{
				Logger.log("TabapayQueryCard  Api  properties not found  for userId  :", "TabapayIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("authorization: Bearer",bearerToken);
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(accountID);					//0
			reqValueList.add(devId);					//1			
			reqValueList.add(devBlob); //2
			reqValueList.add(accountNumber); //3
			reqValueList.add(expirationDate); // 4
			reqValueList.add(cryptogram); // 5
			reqValueList.add(transactionID); // 6 
			reqValueList.add(network); // 7
			reqValueList.add(nwType);// 8
			reqValueList.add(keyID); // 9
			reqValueList.add(data); //10
			reqValueList.add(token);// 11
			reqValueList.add(firstName);// 12
			reqValueList.add(lastName);// 13
			reqValueList.add(zipcode);// 14
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("TabapayQueryCard getURl() :" + api.getApiUrl()+":", "TabapayIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log("TabapayQueryCard- getRequestBody() :" + api.getRequestBody()+":", "TabapayIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0		    	
			exrateData.add(userId);	//1    		
			exrateData.add(rgtn); //2 				
			exrateData.add(recvModeCode);//3		
			exrateData.add(accountID);//4 --
			exrateData.add(transactionID);//5 --
			exrateData.add(token);//6 --
			exrateData.add(api.getRequestBody());//7
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8
			exrateData.add(api.getReqMethod());//9				
			exrateData.add(api.getApiUrl());//10
						
			int insertResult	= -1;
			
			try
			{
				insertResult = tbCnt.insertTabapayQueryCard(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertTabapayQueryCard- Error in calling insertTabapayQueryCard()", "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertTabapayQueryCard- "+userId+",insertResult:"+insertResult, "TabapayIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("TabapayQueryCard- Daemon is stopped : " + api.toString() , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						
						Logger.log(" parsedResponse : " + resultHM , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);							
						
						responseCode	= resultHM.get("SC") == null ? "" : resultHM.get("SC");
						message 		= resultHM.get("EC") == null ? "" : resultHM.get("EC");
						card 	   		=  resultHM.get("card") == null ? "" : resultHM.get("card") ;
						
						if (null != responseCode && !"".equals(responseCode)  && !"207".equals(responseCode) && "200".equals(responseCode))
						{ 
							status= "S";
						}
						
						if ("207".equals(responseCode))
						{ 
							errorCode 			= responseCode;
							errorMsg 			= message;
						}
						
						Logger.log("Parsed Response  : " + card , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	
						
						if (null != card && !"".equals(card))
						{
							try 
							{
								ArrayList cardReq = new ArrayList();
								HashMap<String,String> resultHMCard = new HashMap<>();	

									cardReq.add(card);
									
									try
									{
										resultHMCard = trjsonp.readJSONRequestData(cardReq);	
									}
									catch(Throwable t)
									{	
										Logger.log( "Error in readJSONRequestData ", "TabapayIntegration.java",apiName, t, Logger.CRITICAL,groupId);
									}
									
									if (null != resultHMCard && resultHMCard.size()>0) 
									{
										pull	=  resultHMCard.get("pull") == null ? "" : resultHMCard.get("pull") ;
										push 	=  resultHMCard.get("push") == null ? "" : resultHMCard.get("push") ;
										bin		=  resultHMCard.get("bin") == null ? "" : resultHMCard.get("bin") ;
										last4 	=  resultHMCard.get("last4") == null ? "" : resultHMCard.get("last4") ;
										nameFI	=  resultHMCard.get("nameFI") == null ? "" : resultHMCard.get("nameFI") ;
									}
									
								Logger.log("Parsed Response (card) : " + bin+","+pull+","+push , "TabapayIntegration.java",apiName, null, Logger.INFO,groupId);	

								//parse pull
								ArrayList pullReq = new ArrayList();
								HashMap<String,String> resultHMPull = new HashMap<>();	
	
								if (null !=pull && !"".equalsIgnoreCase(pull))
								{
									pullReq.add(pull);
									
									try
									{
										resultHMPull = trjsonp.readJSONRequestData(pullReq);	
									}
									catch(Throwable t)
									{	
										Logger.log( "Error in readJSONRequestData ", "TabapayIntegration.java",apiName, t, Logger.CRITICAL,groupId);
									}
									
									if (null != resultHMPull && resultHMPull.size()>0) 
									{
									    pullEnabled =  resultHMPull.get("enabled") == null ? "" : resultHMPull.get("enabled") ;
										network1 	=  resultHMPull.get("network") == null ? "" : resultHMPull.get("network") ;
										type 	    =  resultHMPull.get("type") == null ? "" : resultHMPull.get("type") ;
										regulated 	=  resultHMPull.get("regulated") == null ? "" : resultHMPull.get("regulated") ;
										currency 	=  resultHMPull.get("currency") == null ? "" : resultHMPull.get("currency") ;
										country 	=  resultHMPull.get("country") == null ? "" : resultHMPull.get("country") ;
									}
									
									Logger.log("Parsed Response (pull) : " + pull , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	
								}
								
								//parse availableBalance
								ArrayList pushReq = new ArrayList();
								HashMap<String,String> resultHMPush = new HashMap<>();
								
								if (null !=push && !"".equalsIgnoreCase(push))
								{
									pushReq.add(push);
									
									try
									{
										resultHMPush = trjsonp.readJSONRequestData(pushReq);	
									}
									catch(Throwable t)
									{	
										Logger.log( "Error in readJSONRequestData resultHMPush ", "TabapayIntegration.java",apiName, t, Logger.CRITICAL,groupId);
									}

									if (null != resultHMPush && resultHMPush.size()>0) 
									{
									    pushEnabled =  resultHMPush.get("enabled") == null ? "" : resultHMPush.get("enabled") ;
										network2	=  resultHMPush.get("network") == null ? "" : resultHMPush.get("network") ;
										type1 	    =  resultHMPush.get("type") == null ? "" : resultHMPush.get("type") ;
										regulated1 	=  resultHMPush.get("regulated") == null ? "" : resultHMPush.get("regulated") ;
										currency1 	=  resultHMPush.get("currency") == null ? "" : resultHMPush.get("currency") ;
										country1 	=  resultHMPush.get("country") == null ? "" : resultHMPush.get("country") ;
										availability1 	=  resultHMPush.get("availability") == null ? "" : resultHMPush.get("availability") ;
									}
									
									Logger.log("Parsed Response (push) : " + push , "TabapayIntegration.java",apiName, null, Logger.INFO,groupId);	
								}
							}
							catch (Throwable t) 
							{
								Logger.log("Error while calling parseResponse card", "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
							}
						}
					}
					catch(Throwable t)
					{
						Logger.log("TabapayQueryCard Response- Error in read Error Response", "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					Logger.log("TabapayQueryCard parsedResponse : " + resultHM , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	

					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("cardPull", pullEnabled);
					respResult.put("cardPush", pushEnabled);
					respResult.put("responseCode", responseCode);
					respResult.put("message", message);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("TabapayQueryCard API Response Blank: " + res, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);		//0
					exrateData.add(userId);   		//1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);			//3
					exrateData.add(status);			//4
					exrateData.add(responseCode);	//5
					exrateData.add(message);		//6
					exrateData.add(nameFI);	//7
					exrateData.add(pullEnabled);		//8
					exrateData.add(pushEnabled);		//9
					exrateData.add(errorCode);		//10
					exrateData.add(errorMsg);		//11
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//12
					
					try
					{
						updateResult = tbCnt.updateTabapayQueryCard(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("TabapayQueryCard- Error while calling updateTabapayQueryCard exrateData : " + exrateData, "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("TabapayQueryCard Integration is stopped due to issues " + api.toString() , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		Logger.log("TabapayQueryCard Integration final feeResponse : " + respResult, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}

	public HashMap<String, String> TabapayCreateAccountCard(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "TABAPAY_CREATE_ACCOUNT_CARD";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String recvModeCode 		= exData.get(2) == null ? "" : exData.get(2).toString();
		String rgtn 				= exData.get(3) == null ? "" : exData.get(3).toString();
		String token 				= exData.get(4) == null ? "" : exData.get(4).toString();
		String firstName 			= exData.get(5) == null ? "" : exData.get(5).toString();
		String lastName 			= exData.get(6) == null ? "" : exData.get(6).toString();
		String zipcode				= exData.get(7) == null ? "" : exData.get(7).toString();
		String referenceID 			= exData.get(8) == null ? "" : exData.get(8).toString();
		
		String message="",responseCode="",res=""; 	

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",bearerToken="";
			String errorCode="",errorMsg="";
			String card="",accID="",duplicateAccID="";
			

			try
			{
				propMap = tbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "TabapayIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				bearerToken 			= propMap.get("bearerToken") == null ? "" : propMap.get("bearerToken");
			}
			else
			{
				Logger.log("TabapayCreateAccountCard  Api  properties not found  for userId  :", "TabapayIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("authorization: Bearer",bearerToken);
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(token);// 0
			reqValueList.add(firstName);// 01
			reqValueList.add(lastName);// 02
			reqValueList.add(zipcode);// 03
			reqValueList.add(referenceID);//04
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("TabapayCreateAccountCard getURl() :" + api.getApiUrl()+":", "TabapayIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log("TabapayCreateAccountCard- getRequestBody() :" + api.getRequestBody()+":", "TabapayIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0		    	
			exrateData.add(userId);	//1    		
			exrateData.add(rgtn); //2 				
			exrateData.add(recvModeCode);//3		
			exrateData.add(token);//4 --
			exrateData.add(referenceID);//5--
			exrateData.add(api.getRequestBody());//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
			exrateData.add(api.getReqMethod());//8				
			exrateData.add(api.getApiUrl());//9
						
			int insertResult	= -1;
			
			try
			{
				insertResult = tbCnt.insertTabapayCreateAccountCard(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("TabapayCreateAccountCard- Error in calling insertTabapayCreateAccountCard()", "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("TabapayCreateAccountCard- "+userId+",insertResult:"+insertResult, "TabapayIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("TabapayCreateAccountCard- Daemon is stopped : " + api.toString() , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						
						Logger.log(" parsedResponse : " + resultHM , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);							
						
						responseCode	= resultHM.get("SC") == null ? "" : resultHM.get("SC");
						message 		= resultHM.get("EC") == null ? "" : resultHM.get("EC");
						accID 	   		=  resultHM.get("accountID") == null ? "" : resultHM.get("accountID") ;
						card 	   		=  resultHM.get("card") == null ? "" : resultHM.get("card") ;
						
						
						
						if (null != responseCode && !"".equals(responseCode)  && !"207".equals(responseCode) && !"409".equals(responseCode) && "200".equals(responseCode))
						{ 
							status= "S";
						}
						
						if ("207".equals(responseCode))
						{ 
							errorCode 			= responseCode;
							errorMsg 			= message;
						}
						
						if ("409".equals(responseCode))
						{ 
							errorCode 			= message;
							errorMsg 			= resultHM.get("EM") == null ? "" : resultHM.get("EM");
							
							//parse duplicateAccID
							try 
							{
								
						        JSONObject json = new JSONObject(res);
						        JSONArray duplicates = json.getJSONArray("duplicateAccountIDs");
						        
						        for (int i = 0; i < duplicates.length(); i++) {
						        	duplicateAccID = duplicates.getString(i);
						        }
								
								Logger.log("Parsed duplicateAccID : " + duplicateAccID , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	

							}
							catch(Throwable t)
							{
								Logger.log("ERROR: TabapayCreateAccountCard - in read response", "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
							}
							
						}
						
						Logger.log("Parsed Response: accID " + accID + " apiStatus : " +status, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	
						
					}
					catch(Throwable t)
					{
						Logger.log("TabapayCreateAccountCard Response- Error in read Error Response", "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					Logger.log("TabapayCreateAccountCard parsedResponse : " + resultHM , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	

					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("accountID", accID);
					respResult.put("duplicateAccID", duplicateAccID);
					respResult.put("responseCode", responseCode);
					respResult.put("message", message);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("TabapayCreateAccountCard API Response Blank: " + res, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);		//0
					exrateData.add(userId);   		//1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);			//3
					exrateData.add(status);			//4
					exrateData.add(responseCode);	//5
					exrateData.add(message);		//6
					exrateData.add(accID);	//7
					exrateData.add(duplicateAccID);		//8
					exrateData.add(errorCode);		//9
					exrateData.add(errorMsg);		//10
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//11
					
					try
					{
						updateResult = tbCnt.updateTabapayCreateAccountCard(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("TabapayCreateAccountCard- Error while calling updateTabapayCreateAccountCard exrateData : " + exrateData, "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("TabapayCreateAccountCard Integration is stopped due to issues " + api.toString() , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		Logger.log("TabapayCreateAccountCard Integration final feeResponse : " + respResult, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> TabapaySecureInitialize(ArrayList <String> exData) 
	{

		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "TABAPAY_3D_SECURE_INITIALIZE";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String recvModeCode 		= exData.get(2) == null ? "" : exData.get(2).toString();
		String rgtn 				= exData.get(3) == null ? "" : exData.get(3).toString();
		String accNumber 			= exData.get(4) == null ? "" : exData.get(4).toString();
		String orderID 				= exData.get(5) == null ? "" : exData.get(5).toString();
		String amount 				= exData.get(6) == null ? "" : exData.get(6).toString();
		String sdkVersion			= exData.get(7) == null ? "" : exData.get(7).toString();
		
		String message="",responseCode="",res=""; 	

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",bearerToken="";
			String errorCode="",errorMsg="";
			String dsID="",jwt="",deviceCollectionURL="";
			

			try
			{
				propMap = tbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "TabapayIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				bearerToken 			= propMap.get("bearerToken") == null ? "" : propMap.get("bearerToken");
			}
			else
			{
				Logger.log("TabapaySecureInitialize  Api  properties not found  for userId  :", "TabapayIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("authorization: Bearer",bearerToken);
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(accNumber);// 0
			reqValueList.add(orderID);// 01
			reqValueList.add(amount);// 02
			reqValueList.add(sdkVersion);//03
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("TabapaySecureInitialize getURl() :" + api.getApiUrl()+":", "TabapayIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log("TabapaySecureInitialize- getRequestBody() :" + api.getRequestBody()+":", "TabapayIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0		    	
			exrateData.add(userId);	//1    		
			exrateData.add(rgtn); //2 				
			exrateData.add(recvModeCode);//3		
			exrateData.add(accNumber);//4 --
			exrateData.add(sdkVersion);//5--
			exrateData.add(api.getRequestBody());//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
			exrateData.add(api.getReqMethod());//8				
			exrateData.add(api.getApiUrl());//9
						
			int insertResult	= -1;
			
			try
			{
				insertResult = tbCnt.insertTabapaySecureInitialize(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("TabapaySecureInitialize- Error in calling insertTabapaySecureInitialize()", "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("TabapaySecureInitialize- "+userId+",insertResult:"+insertResult, "TabapayIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("TabapaySecureInitialize- Daemon is stopped : " + api.toString() , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						
						Logger.log(" parsedResponse : " + resultHM , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);							
						
						responseCode		 = resultHM.get("SC") == null ? "" : resultHM.get("SC");
						message 			 = resultHM.get("EC") == null ? "" : resultHM.get("EC");
						dsID 	   			 =  resultHM.get("3dsID") == null ? "" : resultHM.get("3dsID") ;
						jwt 	   		     =  resultHM.get("jwt") == null ? "" : resultHM.get("jwt") ;
						deviceCollectionURL  =  resultHM.get("deviceCollectionURL") == null ? "" : resultHM.get("deviceCollectionURL") ;
						
						if (null != responseCode && !"".equals(responseCode)  && !"207".equals(responseCode) && !"404".equals(responseCode) && "200".equals(responseCode))
						{ 
							status= "S";
						}
						
						if ("207".equals(responseCode))
						{ 
							errorCode 			= responseCode;
							errorMsg 			= message;
						}
						
						if ("404".equals(responseCode))
						{ 
							errorCode 			= message;
							errorMsg 			= resultHM.get("EM") == null ? "" : resultHM.get("EM");
							
						}
						
						Logger.log("Parsed Response: dsID " + dsID + " jwt : " +jwt, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	
						
					}
					catch(Throwable t)
					{
						Logger.log("TabapaySecureInitialize Response- Error in read Error Response", "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					Logger.log("TabapaySecureInitialize parsedResponse : " + resultHM , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	

					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("dsID", dsID);
					respResult.put("jwt", jwt);
					respResult.put("deviceCollectionURL", deviceCollectionURL);
					respResult.put("responseCode", responseCode);
					respResult.put("message", message);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("TabapaySecureInitialize API Response Blank: " + res, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);		//0
					exrateData.add(userId);   		//1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);			//3
					exrateData.add(status);			//4
					exrateData.add(responseCode);	//5
					exrateData.add(message);		//6
					exrateData.add(dsID);			//7
					exrateData.add(jwt);			//8		
					exrateData.add(deviceCollectionURL);//9
					exrateData.add(errorCode);		//10
					exrateData.add(errorMsg);		//11
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//12
					
					try
					{
						updateResult = tbCnt.updateTabapaySecureInitialize(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("TabapaySecureInitialize- Error while calling updateTabapaySecureInitialize exrateData : " + exrateData, "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("TabapaySecureInitialize Integration is stopped due to issues " + api.toString() , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		Logger.log("TabapaySecureInitialize Integration final feeResponse : " + respResult, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	
	}
	
	public HashMap<String, String> TabapaySecureLookup(ArrayList <String> exData) 
	{

		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "TABAPAY_3D_SECURE_LOOKUP";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String recvModeCode 		= exData.get(2) == null ? "" : exData.get(2).toString();
		String rgtn 				= exData.get(3) == null ? "" : exData.get(3).toString();
		String number 				= exData.get(4) == null ? "" : exData.get(4).toString();
		String firstName 			= exData.get(5) == null ? "" : exData.get(5).toString();
		String lastName 			= exData.get(6) == null ? "" : exData.get(6).toString();
		String zipcode				= exData.get(7) == null ? "" : exData.get(7).toString();
		String email 				= exData.get(8) == null ? "" : exData.get(8).toString();
		String accountID 			= exData.get(9) == null ? "" : exData.get(9).toString();
		String orderID 				= exData.get(10) == null ? "" : exData.get(10).toString();
		String amount				= exData.get(11) == null ? "" : exData.get(11).toString();
		String deviceChannel 		= exData.get(12) == null ? "" : exData.get(12).toString();
		String dsID 				= exData.get(13) == null ? "" : exData.get(13).toString();
		String authIndicator 		= exData.get(14) == null ? "" : exData.get(14).toString();
		String transactionType		= exData.get(15) == null ? "" : exData.get(15).toString();
		String productCode			= exData.get(16) == null ? "" : exData.get(16).toString();
		
		String message="",responseCode="",res=""; 	

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",bearerToken="";
			String errorCode="",errorMsg="";
			String dsVersion="",enrolled="",processorTransactionID="",dsTransactionID="",status="",ECI="",UCAF="";
			

			try
			{
				propMap = tbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "TabapayIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				bearerToken 			= propMap.get("bearerToken") == null ? "" : propMap.get("bearerToken");
			}
			else
			{
				Logger.log("TabapaySecureLookup  Api  properties not found  for userId  :", "TabapayIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("authorization: Bearer",bearerToken);
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(number);        	 // 0
			reqValueList.add(firstName);         // 1
			reqValueList.add(lastName);          // 2
			reqValueList.add(zipcode);           // 3
			reqValueList.add(email);             // 4
			reqValueList.add(accountID);         // 5
			reqValueList.add(orderID);           // 6
			reqValueList.add(amount);            // 7
			reqValueList.add(deviceChannel);     // 8
			reqValueList.add(dsID);              // 9
			reqValueList.add(authIndicator);     //10
			reqValueList.add(transactionType);   //11
			reqValueList.add(productCode);       //12
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("TabapaySecureLookup getURl() :" + api.getApiUrl()+":", "TabapayIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log("TabapaySecureLookup- getRequestBody() :" + api.getRequestBody()+":", "TabapayIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0		    	
			exrateData.add(userId);	//1    		
			exrateData.add(rgtn); //2 				
			exrateData.add(recvModeCode);//3		
			exrateData.add(accountID);//4 --
			exrateData.add(deviceChannel);//5--
			exrateData.add(dsID);//6--
			exrateData.add(authIndicator);//7--
			exrateData.add(transactionType);//8--
			exrateData.add(api.getRequestBody());//9
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10
			exrateData.add(api.getReqMethod());//11
			exrateData.add(api.getApiUrl());//12
						
			int insertResult	= -1;
			
			try
			{
				insertResult = tbCnt.insertTabapaySecureLookup(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("TabapaySecureLookup- Error in calling insertTabapaySecureLookup()", "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("TabapaySecureLookup- "+userId+",insertResult:"+insertResult, "TabapayIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("TabapaySecureLookup- Daemon is stopped : " + api.toString() , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						
						Logger.log(" parsedResponse : " + resultHM , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);							

						responseCode		 	= resultHM.get("SC") == null ? "" : resultHM.get("SC");
						message 			 	= resultHM.get("EC") == null ? "" : resultHM.get("EC");
						dsVersion 	   		 	=  resultHM.get("3dsVersion") == null ? "" : resultHM.get("3dsVersion") ;
						enrolled  				=  resultHM.get("enrolled") == null ? "" : resultHM.get("enrolled") ;
						processorTransactionID 	=  resultHM.get("processorTransactionID") == null ? "" : resultHM.get("processorTransactionID") ;
						dsTransactionID 	   	=  resultHM.get("dsTransactionID") == null ? "" : resultHM.get("dsTransactionID") ;
						status  				=  resultHM.get("status") == null ? "" : resultHM.get("status") ;
						ECI 	   		     	=  resultHM.get("ECI") == null ? "" : resultHM.get("ECI") ;
						UCAF  				 	=  resultHM.get("UCAF") == null ? "" : resultHM.get("UCAF") ;
						
						if (null != responseCode && !"".equals(responseCode)  && !"207".equals(responseCode) && !"404".equals(responseCode) && "200".equals(responseCode))
						{ 
							apiStatus= "S";
						}
						
						if ("207".equals(responseCode))
						{ 
							errorCode 			= responseCode;
							errorMsg 			= message;
						}
						
						if ("404".equals(responseCode))
						{ 
							errorCode 			= message;
							errorMsg 			= resultHM.get("EM") == null ? "" : resultHM.get("EM");
						}
						
						Logger.log("Parsed Response: status " + status + " ECI : " +ECI +" UCAF "+UCAF , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	
						
					}
					catch(Throwable t)
					{
						Logger.log("TabapaySecureLookup Response- Error in read Error Response", "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					Logger.log("TabapaySecureLookup parsedResponse : " + resultHM , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	

					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", apiStatus);
					respResult.put("status", status);
					respResult.put("ECI", ECI);
					respResult.put("UCAF", UCAF);
					respResult.put("responseCode", responseCode);
					respResult.put("message", message);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("TabapaySecureLookup API Response Blank: " + res, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);		//0
					exrateData.add(userId);   		//1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);			//3
					exrateData.add(apiStatus);			//4
					exrateData.add(responseCode);	//5
					exrateData.add(message);		//6
					exrateData.add(dsTransactionID);			//7
					exrateData.add(status);			//8		
					exrateData.add(ECI);//9
					exrateData.add(UCAF);//10
					exrateData.add(errorCode);		//11
					exrateData.add(errorMsg);		//12
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//13
					
					try
					{
						updateResult = tbCnt.updateTabapaySecureLookup(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("TabapaySecureLookup- Error while calling updateTabapaySecureLookup exrateData : " + exrateData, "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("TabapaySecureLookup Integration is stopped due to issues " + api.toString() , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		Logger.log("TabapaySecureLookup Integration final feeResponse : " + respResult, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	
	
	}	
	
	public HashMap<String, String> TabapaySecureAuthenticate(ArrayList <String> exData) 
	{

		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "TABAPAY_3D_SECURE_AUTHENTICATE";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String recvModeCode 		= exData.get(2) == null ? "" : exData.get(2).toString();
		String rgtn 				= exData.get(3) == null ? "" : exData.get(3).toString();
		String dsID 				= exData.get(4) == null ? "" : exData.get(4).toString();
		String jwt 					= exData.get(5) == null ? "" : exData.get(5).toString();
		
		
		String message="",responseCode="",res=""; 	

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",bearerToken="";
			String errorCode="",errorMsg="",actionCode="";
			String dsVersion="",enrolled="",processorTransactionID="",status="",ECI="",UCAF="";
			

			try
			{
				propMap = tbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "TabapayIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				bearerToken 			= propMap.get("bearerToken") == null ? "" : propMap.get("bearerToken");
			}
			else
			{
				Logger.log("TabapaySecureAuthenticate  Api  properties not found  for userId  :", "TabapayIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("authorization: Bearer",bearerToken);
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(dsID);        	 // 0
			reqValueList.add(jwt);         // 1
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("TabapaySecureAuthenticate getURl() :" + api.getApiUrl()+":", "TabapayIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log("TabapaySecureAuthenticate- getRequestBody() :" + api.getRequestBody()+":", "TabapayIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0		    	
			exrateData.add(userId);	//1    		
			exrateData.add(rgtn); //2 				
			exrateData.add(recvModeCode);//3		
			exrateData.add(dsID);//4 --
			exrateData.add(jwt);//5--
			exrateData.add(api.getRequestBody());//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
			exrateData.add(api.getReqMethod());//8
			exrateData.add(api.getApiUrl());//9
						
			int insertResult	= -1;
			
			try
			{
				insertResult = tbCnt.insertTabapaySecureAuthenticate(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("TabapaySecureAuthenticate- Error in calling insertTabapaySecureAuthenticate()", "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("TabapaySecureAuthenticate- "+userId+",insertResult:"+insertResult, "TabapayIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("TabapaySecureAuthenticate- Daemon is stopped : " + api.toString() , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						
						Logger.log(" parsedResponse : " + resultHM , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);							

						responseCode		 	= resultHM.get("SC") == null ? "" : resultHM.get("SC");
						message 			 	= resultHM.get("EC") == null ? "" : resultHM.get("EC");
						actionCode  			=  resultHM.get("actionCode") == null ? "" : resultHM.get("actionCode") ;
						errorCode		 		= resultHM.get("errorNumber") == null ? "" : resultHM.get("errorNumber");
						errorMsg 			 	= resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription");
						dsVersion 	   		 	=  resultHM.get("3dsVersion") == null ? "" : resultHM.get("3dsVersion") ;
						processorTransactionID 	=  resultHM.get("processorTransactionID") == null ? "" : resultHM.get("processorTransactionID") ;
						status  				=  resultHM.get("status") == null ? "" : resultHM.get("status") ;
						ECI 	   		     	=  resultHM.get("ECI") == null ? "" : resultHM.get("ECI") ;
						UCAF  				 	=  resultHM.get("UCAF") == null ? "" : resultHM.get("UCAF") ;
						
						if (null != responseCode && !"".equals(responseCode)  && "200".equals(responseCode)  && "SUCCESS".equalsIgnoreCase(actionCode))
						{ 
							apiStatus= "S";
						}
						
						Logger.log("Parsed Response: status " + status + " ECI : " +ECI +" UCAF "+UCAF , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	
						
					}
					catch(Throwable t)
					{
						Logger.log("TabapaySecureAuthenticate Response- Error in read Error Response", "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					Logger.log("TabapaySecureAuthenticate parsedResponse : " + resultHM , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);	

					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", apiStatus);
					respResult.put("status", status);
					respResult.put("ECI", ECI);
					respResult.put("UCAF", UCAF);
					respResult.put("responseCode", responseCode);
					respResult.put("message", message);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("TabapaySecureAuthenticate API Response Blank: " + res, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);		//0
					exrateData.add(userId);   		//1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);			//3
					exrateData.add(apiStatus);			//4
					exrateData.add(responseCode);	//5
					exrateData.add(message);		//6
					exrateData.add(processorTransactionID);			//7
					exrateData.add(status);			//8		
					exrateData.add(ECI);//9
					exrateData.add(UCAF);//10
					exrateData.add(errorCode);		//11
					exrateData.add(errorMsg);		//12
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//13
					
					try
					{
						updateResult = tbCnt.updateTabapaySecureAuthenticate(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("TabapaySecureAuthenticate- Error while calling updateTabapaySecureAuthenticate exrateData : " + exrateData, "TabapayIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("TabapaySecureAuthenticate Integration is stopped due to issues " + api.toString() , "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		Logger.log("TabapaySecureAuthenticate Integration final feeResponse : " + respResult, "TabapayIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	
	
	}
	
}
