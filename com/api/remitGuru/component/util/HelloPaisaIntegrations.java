package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.webapi.entity.HelloPaisaRequestDTO;

/**
 * This class handles HelloPaisa API Integrations.
 *
 * @author Shubham Mali
 * @since 2025-11-13
 */
public class HelloPaisaIntegrations {
	
	SQLRepository repository = new SQLRepository();
	private final String logFileName = "HelloPaisaIntegrations";
	static String readTimedOut = "readTimeOut";
	static String connectionTimedOut = "connectionTimeOut";

	/**
	 * This Method handles HelloPaisa postTransaction API
	 * Integrations. postTransaction
	 */
	
	public HashMap<String, String> postTransaction(HelloPaisaRequestDTO reqDto) {
		
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ;
		String apiName = "POST_TRANSACTION";
		String status 	= "F";
		String res 		= "";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String requestType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_HelloPaisaPostTransactionIntegrations";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String  username="", password="",helloPaisaUserId="";
			IntegrationsController mgCnt =new IntegrationsController();
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0){
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("Username") == null ? "" : propMap.get("Username");
				password				= propMap.get("Password") == null ? "" : propMap.get("Password");
				helloPaisaUserId		= propMap.get("userId") == null ? "" : propMap.get("userId");
			}else{
				Logger.log("postTransaction  Api  properties not found  for userId  :", "HelloPaisaIntegrations.java", logname, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			Logger.log("after header set :"+api.getReqPropertyMap(), "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(reqDto.getPayoutType() == null ? "" : reqDto.getPayoutType());                            //0 PayoutType
			reqValueList.add(reqDto.getReferenceNo() == null ? "" : reqDto.getReferenceNo());                          // 1 TxnRefNum
			reqValueList.add(reqDto.getForeignCurrency() == null ? "" : reqDto.getForeignCurrency());                  // 2 RecvCurrencyCode
			reqValueList.add(reqDto.getForeignAmount() == null ? "" : reqDto.getForeignAmount());                      // 3 RecvAmount
			reqValueList.add(reqDto.getRemitPurpose() == null ? "" : reqDto.getRemitPurpose());                        // 4 TxnPurpose
			reqValueList.add(reqDto.getBeneficiaryFirstName() == null ? "" : reqDto.getBeneficiaryFirstName());        //5 RecvFirstName
			reqValueList.add(reqDto.getBeneficiaryLastName() == null ? "" : reqDto.getBeneficiaryLastName());          // 6 RecvLastName
			reqValueList.add(reqDto.getBeneficiaryMSISDN() == null ? "" : reqDto.getBeneficiaryMSISDN());              //7
			reqValueList.add(reqDto.getBeneficiaryNationalityCountryISOCode() == null ? "" : reqDto.getBeneficiaryNationalityCountryISOCode()); //8
			reqValueList.add(reqDto.getBeneficiaryAccountNo() == null ? "" : reqDto.getBeneficiaryAccountNo());        //9
			reqValueList.add(reqDto.getBeneficiaryBranchCode() == null ? "" : reqDto.getBeneficiaryBranchCode());      //10
			reqValueList.add(reqDto.getBranchCode() == null ? "" : reqDto.getBranchCode());      //10
			reqValueList.add(reqDto.getBeneficiaryBranchName() == null ? "" : reqDto.getBeneficiaryBranchName());      //11
			reqValueList.add(reqDto.getBeneficiaryAddress() == null ? "" : reqDto.getBeneficiaryAddress());            //12
			reqValueList.add(reqDto.getSenderFirstName() == null ? "" : reqDto.getSenderFirstName());                  //13
			reqValueList.add(reqDto.getSenderLastName() == null ? "" : reqDto.getSenderLastName());                    //14
			reqValueList.add(reqDto.getSenderMSISDN() == null ? "" : reqDto.getSenderMSISDN());                        //15
			reqValueList.add(reqDto.getSenderAddress() == null ? "" : reqDto.getSenderAddress());                      //16
			reqValueList.add(reqDto.getSenderAddressStreet() == null ? "" : reqDto.getSenderAddressStreet());          //17
			reqValueList.add(reqDto.getSenderCountryCode() == null ? "" : reqDto.getSenderCountryCode());              //18
			reqValueList.add(reqDto.getSenderAddressCity() == null ? "" : reqDto.getSenderAddressCity());                            //19
			reqValueList.add(reqDto.getSenderNationalityCountryISOCode() == null ? "" : reqDto.getSenderNationalityCountryISOCode());//20
			reqValueList.add(reqDto.getSenderAddressCountry() == null ? "" : reqDto.getSenderAddressCountry());        //21
			reqValueList.add(reqDto.getSenderCurrency() == null ? "" : reqDto.getSenderCurrency());                    //22
			reqValueList.add(reqDto.getSenderCountry() == null ? "" : reqDto.getSenderCountry());                      //23
			reqValueList.add(reqDto.getSenderCity() == null ? "" : reqDto.getSenderCity());                            //24
			reqValueList.add(reqDto.getSenderAddressZIP() == null ? "" : reqDto.getSenderAddressZIP());                //25
			reqValueList.add(reqDto.getSenderGender() == null ? "" : reqDto.getSenderGender());                        //26
			reqValueList.add(reqDto.getSenderProvinceState() == null ? "" : reqDto.getSenderProvinceState());          //27
			reqValueList.add(reqDto.getSuburb() == null ? "" : reqDto.getSuburb());                                    //28
			reqValueList.add(reqDto.getStreetNo() == null ? "" : reqDto.getStreetNo());                                //29 StreetNo
			reqValueList.add(reqDto.getBuildingNo() == null ? "" : reqDto.getBuildingNo());                            //30 BuildingNo
			reqValueList.add(reqDto.getSenderIdCountryISOCode() == null ? "" : reqDto.getSenderIdCountryISOCode());    //31
			reqValueList.add(reqDto.getSenderId() == null ? "" : reqDto.getSenderId());                                //32
			reqValueList.add(reqDto.getCustomerDateOfBirth() == null ? "" : reqDto.getCustomerDateOfBirth());          //33
			reqValueList.add(reqDto.getCustomerIdExpiryDate() == null ? "" : reqDto.getCustomerIdExpiryDate());        //34
			reqValueList.add(reqDto.getCustomerNationalityCode() == null ? "" : reqDto.getCustomerNationalityCode());  //35
			reqValueList.add(reqDto.getCustomerIdIssueDate() == null ? "" : reqDto.getCustomerIdIssueDate());          //36
			reqValueList.add(reqDto.getCustomerIDType() == null ? "" : reqDto.getCustomerIDType());                    //37
			reqValueList.add(reqDto.getCustomerAddressCity() == null ? "" : reqDto.getCustomerAddressCity());          //38
			reqValueList.add(reqDto.getCustomerIdIssuedAt() == null ? "" : reqDto.getCustomerIdIssuedAt());            //39
			reqValueList.add(reqDto.getCustomerAddressCountryCode() == null ? "" : reqDto.getCustomerAddressCountryCode());//40
			reqValueList.add(reqDto.getIdType() == null ? "" : reqDto.getIdType());                                    //41
			reqValueList.add(reqDto.getPayoutCountry() == null ? "" : reqDto.getPayoutCountry());                      //42
			reqValueList.add(reqDto.getBranchName() == null ? "" : reqDto.getBranchName());                            //43
			reqValueList.add(reqDto.getAccountTtile() == null ? "" : reqDto.getAccountTtile());                        //44
			reqValueList.add(reqDto.getRoutingCode() == null ? "" : reqDto.getRoutingCode());                          //45
			reqValueList.add(reqDto.getBankRoute() == null ? "" : reqDto.getBankRoute());                              //46
			reqValueList.add(reqDto.getSubAgent() == null ? "" : reqDto.getSubAgent());                                //47
			reqValueList.add(helloPaisaUserId);                                    //48 UserId
			
			api.setReqValueList(reqValueList);			
			api.setRequestBodyData();
			
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				  //0
			exrateData.add(user_Id);		          //1 
			exrateData.add(requestType);	          //2
			exrateData.add(api.getApiUrl());		  //3
			exrateData.add(api.getRequestBody());     //4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
						
			int insertResult	= -1;
			try{
				insertResult = mgCnt.insertHelloPaisaApiDetails(exrateData);
			}catch(Throwable t){
				Logger.log("insertHelloPaisaPostTransaction- Error in calling insertHelloPaisaPostTransaction()", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHelloPaisaPostTransaction- "+reqDto.getUserId()+",insertResult:"+insertResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO, groupId);
						
			if(insertResult>0){
				if("N".equals(api.getStopFlag())){
					res = api.executeApi();
					Logger.log("res :" + res, "insertHelloPaisaPostTransaction.java", logname, null, Logger.INFO,groupId);
				}else{
					Logger.log("insertHelloPaisaPostTransaction- Daemon is stopped : " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);	
				}
				
				if (res != null && !res.isEmpty()) {
				    try {
				        JSONObject parsedResponse = new JSONObject(res);
				        JSONObject dcmResp = parsedResponse.optJSONObject("DcmResponse");

				        if (dcmResp != null) {
				            int responseCode = dcmResp.optInt("responseCode", 0);
				            if (responseCode == 200) {
				                apiRespMsg = "SUCCESS";
				                status = "S";

				                respResult.put("statusCode", String.valueOf(dcmResp.optInt("responseCode")));
				                respResult.put("status", "true");
				                respResult.put("payoutPartnerRef", dcmResp.optString("payoutPartnerRef"));
				                respResult.put("DCode", dcmResp.optString("DCode"));
				                respResult.put("payOutPartnerRefName", dcmResp.optString("payOutPartnerRefName"));
				                respResult.put("DcmTransactionFee", dcmResp.optString("DcmTransactionFee"));
				                respResult.put("Rate", dcmResp.optString("Rate"));
				                respResult.put("payInPartnerRef", dcmResp.optString("payInPartnerRef"));

				                Logger.log("DCM Post Txn Final Response : " + respResult,"HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				            } else {
				                apiRespMsg = "FAILED";
				                status = "F";

				                respResult.put("statusCode", String.valueOf(responseCode));
				                respResult.put("status", "false");
				                respResult.put("responseMessage", dcmResp.optString("responseMessage"));
				                respResult.put("rawResponse", res);

				                Logger.log("DCM Post Txn Error Response : " + respResult, "HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				            }
				        } else {
				            apiRespMsg = "FAILED";
				            status = "F";
				            respResult.put("rawResponse", res);

				            Logger.log("DCM Post Txn Missing DcmResponse", "HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				        }
				    } catch (Exception ex) {
				        Logger.log("Error parsing DCM Post Txn response", "HelloPaisaIntegrations.java", logname, ex, Logger.CRITICAL, groupId);
				    }
				} else {
				    Logger.log("Insert into helloPaisaApiDetails failed. Skipping API call.",  "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				}

				int updateResult = -1;
				ArrayList<String> updateData = new ArrayList<String>();
				if(null != res && !"".equals(res)){	 
					updateData = new ArrayList<String>();
					updateData.add(groupId);			//0
					updateData.add(""+insertResult);	//2
					updateData.add(res.trim());				//3
					updateData.add(status);				//4
					updateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try{
						updateResult = mgCnt.updateHelloPaisaApiDetails(updateData);
						Logger.log("After updateResult: " + updateResult, "HelloPaisaIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
					}catch(Throwable t){
						Logger.log("updateHelloPaisaPostTransaction- Error while calling exrateData : " + exrateData, "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
			}
		}else{
			Logger.log("updateHelloPaisaPostTransaction Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		}	
		Logger.log("updateHelloPaisaPostTransaction Integration final feeResponse : " + respResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	/**
	 * This Method handles HelloPaisa  CheckStatus API
	 * Integrations.  CheckStatus
	 */
	
	public HashMap<String, String>  checkStatus(HelloPaisaRequestDTO reqDto) {
		
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ;
		String apiName = "CHECK_STATUS";
		String status 	= "F";
		String res 		= "";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String requestType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_HelloPaisaCheckStatusIntegrations";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String  username="", password="",helloPaisaUserId="";
			IntegrationsController mgCnt =new IntegrationsController();
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0){
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("Username") == null ? "" : propMap.get("Username");
				password				= propMap.get("Password") == null ? "" : propMap.get("Password");
				helloPaisaUserId		= propMap.get("userId") == null ? "" : propMap.get("userId");
			}else{
				Logger.log("CheckStatus  Api  properties not found  for userId  :", "HelloPaisaIntegrations.java", logname, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			Logger.log("after header set :"+api.getReqPropertyMap(), "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(reqDto.getReferenceNo() == null ? "" : reqDto.getReferenceNo());        // 1 TxnRefNum
			reqValueList.add(reqDto.getDcCode() == null ? "" : reqDto.getDcCode());                  // 2 DcCode
			reqValueList.add(reqDto.getRoutingCode() == null ? "" : reqDto.getRoutingCode());        // 2 RoutingCode
			reqValueList.add(reqDto.getBankRoute() == null ? "" : reqDto.getBankRoute());            // 2 BankRoute
			reqValueList.add(helloPaisaUserId);                                                      //0 UserId
			api.setReqValueList(reqValueList);			  
			api.setRequestBodyData();
			
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				  //0
			exrateData.add(user_Id);		          //1 
			exrateData.add(requestType);	          //2
			exrateData.add(api.getApiUrl());		  //3
			exrateData.add(api.getRequestBody());     //4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
						
			int insertResult	= -1;
			try{
				insertResult = mgCnt.insertHelloPaisaApiDetails(exrateData);
			}catch(Throwable t){
				Logger.log("insertHelloPaisaCheckStatus- Error in calling insertHelloPaisaCheckAgentBalance()", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHelloPaisaCheckStatus- "+reqDto.getUserId()+",insertResult:"+insertResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO, groupId);
						
			if(insertResult>0){
				if("N".equals(api.getStopFlag())){ 
					res = api.executeApi();
					Logger.log("res :" + res, "HelloPaisaIntegration.java", logname, null, Logger.INFO,groupId);
				}else{
					Logger.log("insertHelloPaisaCheckStatus- Daemon is stopped : " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);	
				}
				
				if (res != null && !res.isEmpty()) {
				    try {
				        JSONObject parsedResponse = new JSONObject(res);
				        JSONObject dcmResp = parsedResponse.optJSONObject("DcmResponse");

				        if (dcmResp != null) {
				            int responseCode = dcmResp.optInt("responseCode", 0);
				            if (responseCode == 200) {
				                apiRespMsg = "SUCCESS";
				                status = "S";

				                respResult.put("statusCode", String.valueOf(dcmResp.optInt("responseCode")));
				                respResult.put("status", "true");
				                respResult.put("payoutPartnerRef", dcmResp.optString("payoutPartnerRef"));
				                respResult.put("DCode", dcmResp.optString("DCode"));
				                respResult.put("localCurrency", dcmResp.optString("localCurrency"));
				                respResult.put("countryCode", dcmResp.optString("countryCode"));
				                respResult.put("foreignBalance", dcmResp.optString("foreignBalance"));
				                respResult.put("usdBalance", dcmResp.optString("usdBalance"));
				                respResult.put("payOutPartnerRefName", dcmResp.optString("payOutPartnerRefName"));
				                respResult.put("payInPartnerRef", dcmResp.optString("payInPartnerRef"));

				                Logger.log("DCM CheckStatus Txn Final Response : " + respResult,"HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				            } else {
				                apiRespMsg = "FAILED";
				                status = "F";

				                respResult.put("statusCode", String.valueOf(responseCode));
				                respResult.put("status", "false");
				                respResult.put("responseMessage", dcmResp.optString("responseMessage"));
				                respResult.put("rawResponse", res);

				                Logger.log("DCM CheckStatus Txn Error Response : " + respResult, "HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				            }
				        } else {
				            apiRespMsg = "FAILED";
				            status = "F";
				            respResult.put("rawResponse", res);

				            Logger.log("DCM CheckStatus Txn Missing DcmResponse", "HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				        }
				    } catch (Exception ex) {
				        Logger.log("Error parsing DCM CheckStatus Txn response", "HelloPaisaIntegrations.java", logname, ex, Logger.CRITICAL, groupId);
				    }
				} else {
				    Logger.log("Insert into helloPaisaApiDetails failed. Skipping API call.",  "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				}

				int updateResult = -1;
				ArrayList<String> updateData = new ArrayList<String>();
				if(null != res && !"".equals(res)){	 
					updateData = new ArrayList<String>();
					updateData.add(groupId);			//0
					updateData.add(""+insertResult);	//2
					updateData.add(res.trim());				//3
					updateData.add(status);				//4
					updateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try{
						updateResult = mgCnt.updateHelloPaisaApiDetails(updateData);
						Logger.log("After updateResult: " + updateResult, "HelloPaisaIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
					}catch(Throwable t){
						Logger.log("updateHelloPaisaCheckStatus- Error while calling exrateData : " + exrateData, "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HelloPaisaIntegration.java", logname, null, Logger.INFO,groupId);
			}
		}else{
			Logger.log("updateHelloPaisaCheckStatus Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		}	
		Logger.log("updateHelloPaisaCheckStatus Integration final feeResponse : " + respResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	/**
	 * This Method handles HelloPaisa checkAgentBalance API
	 * Integrations. checkAgentBalance
	 */
	
	public HashMap<String, String> checkAgentBalance(HelloPaisaRequestDTO reqDto) {
		
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ;
		String apiName = "CHECK_AGENT_BALANCE";
		String status 	= "F";
		String res 		= "";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String requestType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_HelloPaisaCheckAgentBalanceIntegrations";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String  username="", password="",helloPaisaUserId="";
			IntegrationsController mgCnt =new IntegrationsController();
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0){
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("Username") == null ? "" : propMap.get("Username");
				password				= propMap.get("Password") == null ? "" : propMap.get("Password");
				helloPaisaUserId		= propMap.get("userId") == null ? "" : propMap.get("userId");
			}else{
				Logger.log("checkAgentBalance  Api  properties not found  for userId  :", "HelloPaisaIntegrations.java", logname, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			Logger.log("after header set :"+api.getReqPropertyMap(), "HelloPaisaIntegration.java", logname, null, Logger.CRITICAL, groupId);
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(helloPaisaUserId);                            //0 UserId
			api.setReqValueList(reqValueList);			
			api.setRequestBodyData();
			
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				  //0
			exrateData.add(user_Id);		          //1 
			exrateData.add(requestType);	          //2
			exrateData.add(api.getApiUrl());		  //3
			exrateData.add(api.getRequestBody());     //4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
						
			int insertResult	= -1;
			try{
				insertResult = mgCnt.insertHelloPaisaApiDetails(exrateData);
			}catch(Throwable t){
				Logger.log("insertHelloPaisaCheckAgentBalance- Error in calling insertHelloPaisaCheckAgentBalance()", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHelloPaisaCheckAgentBalance- "+reqDto.getUserId()+",insertResult:"+insertResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO, groupId);
						
			if(insertResult>0){
				if("N".equals(api.getStopFlag())){ 
					res = api.executeApi();
					Logger.log("res :" + res, "HelloPaisaIntegration.java", logname, null, Logger.INFO,groupId);
				}else{
					Logger.log("insertHelloPaisaCheckAgentBalance- Daemon is stopped : " + api.toString() , "HelloPaisaIntegration.java", logname, null, Logger.INFO,groupId);	
				}
				
				if (res != null && !res.isEmpty()) {
				    try {
				        JSONObject parsedResponse = new JSONObject(res);
				        JSONObject dcmResp = parsedResponse.optJSONObject("DcmResponse");

				        if (dcmResp != null) {
				            int responseCode = dcmResp.optInt("responseCode", 0);
				            if (responseCode == 200) {
				                apiRespMsg = "SUCCESS";
				                status = "S";

				                respResult.put("statusCode", String.valueOf(dcmResp.optInt("responseCode")));
				                respResult.put("status", "true");
				                respResult.put("payoutPartnerRef", dcmResp.optString("payoutPartnerRef"));
				                respResult.put("DCode", dcmResp.optString("DCode"));
				                respResult.put("localCurrency", dcmResp.optString("localCurrency"));
				                respResult.put("countryCode", dcmResp.optString("countryCode"));
				                respResult.put("foreignBalance", dcmResp.optString("foreignBalance"));
				                respResult.put("usdBalance", dcmResp.optString("usdBalance"));
				                respResult.put("payOutPartnerRefName", dcmResp.optString("payOutPartnerRefName"));
				                respResult.put("payInPartnerRef", dcmResp.optString("payInPartnerRef"));

				                Logger.log("DCM CheckAgentBalance Txn Final Response : " + respResult,"HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				            } else {
				                apiRespMsg = "FAILED";
				                status = "F";

				                respResult.put("statusCode", String.valueOf(responseCode));
				                respResult.put("status", "false");
				                respResult.put("responseMessage", dcmResp.optString("responseMessage"));
				                respResult.put("rawResponse", res);

				                Logger.log("DCM CheckAgentBalance Txn Error Response : " + respResult, "HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				            }
				        } else {
				            apiRespMsg = "FAILED";
				            status = "F";
				            respResult.put("rawResponse", res);

				            Logger.log("DCM CheckAgentBalance Txn Missing DcmResponse", "HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				        }
				    } catch (Exception ex) {
				        Logger.log("Error parsing DCM CheckAgentBalance Txn response", "HelloPaisaIntegrations.java", logname, ex, Logger.CRITICAL, groupId);
				    }
				} else {
				    Logger.log("Insert into helloPaisaApiDetails failed. Skipping API call.",  "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				}

				int updateResult = -1;
				ArrayList<String> updateData = new ArrayList<String>();
				if(null != res && !"".equals(res)){	 
					updateData = new ArrayList<String>();
					updateData.add(groupId);			//0
					updateData.add(""+insertResult);	//2
					updateData.add(res.trim());				//3
					updateData.add(status);				//4
					updateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try{
						updateResult = mgCnt.updateHelloPaisaApiDetails(updateData);
						Logger.log("After updateResult: " + updateResult, "HelloPaisaIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
					}catch(Throwable t){
						Logger.log("updateHelloPaisaCheckAgentBalance- Error while calling exrateData : " + exrateData, "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
			}
		}else{
			Logger.log("updateHelloPaisaCheckAgentBalance Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		}	
		Logger.log("updateHelloPaisaCheckAgentBalance Integration final feeResponse : " + respResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	
	/**
	 * This Method handles HelloPaisa AgentRates API
	 * Integrations. AgentRates
	 */
	
	public HashMap<String, String> getAgentRates(HelloPaisaRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ;
		String apiName = "GET_AGENT_RATE";
		String status 	= "F";
		String res 		= "";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String requestType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_HelloPaisaGetAgentRatesIntegrations";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(true);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String  username="", password="", helloPaisaUserId="";
			IntegrationsController mgCnt =new IntegrationsController();
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0){
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("Username") == null ? "" : propMap.get("Username");
				password				= propMap.get("Password") == null ? "" : propMap.get("Password");
				helloPaisaUserId		= propMap.get("userId") == null ? "" : propMap.get("userId");
			}else{
				Logger.log("GetAgentRates  Api  properties not found  for userId  :", "HelloPaisaIntegrations.java", logname, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			Logger.log("after header set :"+api.getReqPropertyMap(), "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(helloPaisaUserId);                            //0 UserId
			api.setReqValueList(reqValueList);			
			api.setRequestBodyData();
			
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				  //0
			exrateData.add(user_Id);		          //1 
			exrateData.add(requestType);	          //2
			exrateData.add(api.getApiUrl());		  //3
			exrateData.add(api.getRequestBody());     //4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
						
			int insertResult	= -1;
			try{
				insertResult = mgCnt.insertHelloPaisaApiDetails(exrateData);
			}catch(Throwable t){
				Logger.log("insertHelloPaisaGetAgentRates- Error in calling insertHelloPaisaGetAgentRates()", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHelloPaisaGetAgentRates- "+reqDto.getUserId()+",insertResult:"+insertResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO, groupId);
						
			if(insertResult>0){
				if("N".equals(api.getStopFlag())){ 
					res = api.executeApi();
					Logger.log("res :" + res, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
				}else{
					Logger.log("insertHelloPaisaGetAgentRates- Daemon is stopped : " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);	
				}
				
				if (res != null && !res.isEmpty()) {
				    try {
				        JSONObject parsedResponse = new JSONObject(res);
				        int responseCode = parsedResponse.optInt("responseCode", 0);
				        if (responseCode == 200) {
				            apiRespMsg = "SUCCESS";
				            status = "S";

				            JSONArray dcmResponseArr = parsedResponse.optJSONArray("DcmResponse");

				            respResult.put("statusCode", String.valueOf(responseCode));
				            respResult.put("status", "true");
				            respResult.put("DcmResponse", dcmResponseArr != null ? dcmResponseArr.toString() : "[]");
				            Logger.log("DCM GetAgentRates Final Response : " + respResult, "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				        } else {

				            apiRespMsg = "FAILED";
				            status = "F";

				            respResult.put("statusCode", String.valueOf(responseCode));
				            respResult.put("status", "false");
				            respResult.put("rawResponse", res);

				            Logger.log("DCM GetAgentRates Error Response : " + respResult,"HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				        }

				    } catch (Exception ex) {
				        Logger.log("Error parsing DCM GetAgentRates response", "HelloPaisaIntegrations.java", logname, ex, Logger.CRITICAL, groupId);
				    }

				} else {
				    Logger.log("Insert into helloPaisaApiDetails failed. Skipping API call.", "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				}

				int updateResult = -1;
				ArrayList<String> updateData = new ArrayList<String>();
				if(null != res && !"".equals(res)){	 
					updateData = new ArrayList<String>();
					updateData.add(groupId);			//0
					updateData.add(""+insertResult);	//2
					updateData.add(res.trim());				//3
					updateData.add(status);				//4
					updateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try{
						updateResult = mgCnt.updateHelloPaisaApiDetails(updateData);
						Logger.log("After updateResult: " + updateResult, "HelloPaisaIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
					}catch(Throwable t){
						Logger.log("updateHelloPaisaGetAgentRates- Error while calling exrateData : " + exrateData, "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
			}
		}else{
			Logger.log("updateHelloPaisaGetAgentRates Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		}	
		Logger.log("updateHelloPaisaGetAgentRates Integration final feeResponse : " + respResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	/**
	 * This Method handles HelloPaisa GetAgentRatesV3 API
	 * Integrations. GetAgentRatesV3
	 */
	
	public HashMap<String, String> getAgentRatesV3(HelloPaisaRequestDTO reqDto) {
		
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ;
		String apiName = "GET_AGENT_RATES_V3";
		String status 	= "F";
		String res 		= "";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String requestType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_HelloPaisaGetAgentRatesV3Integrations";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String  username="", password="", helloPaisaUserId="";
			IntegrationsController mgCnt =new IntegrationsController();
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0){
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("Username") == null ? "" : propMap.get("Username");
				password				= propMap.get("Password") == null ? "" : propMap.get("Password");
				helloPaisaUserId		= propMap.get("userId") == null ? "" : propMap.get("userId");
			}else{
				Logger.log("GetAgentRatesV3  Api  properties not found  for userId  :", "HelloPaisaIntegrations.java", logname, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			Logger.log("after header set :"+api.getReqPropertyMap(), "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(helloPaisaUserId);                            //0 UserId
			api.setReqValueList(reqValueList);			
			api.setRequestBodyData();
			
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				  //0
			exrateData.add(user_Id);		          //1 
			exrateData.add(requestType);	          //2
			exrateData.add(api.getApiUrl());		  //3
			exrateData.add(api.getRequestBody());     //4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
						
			int insertResult	= -1;
			try{
				insertResult = mgCnt.insertHelloPaisaApiDetails(exrateData);
			}catch(Throwable t){
				Logger.log("insertHelloPaisaGetAgentRatesV3- Error in calling insertHelloPaisaGetAgentRatesV3()", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHelloPaisaGetAgentRatesV3- "+reqDto.getUserId()+",insertResult:"+insertResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO, groupId);
						
			if(insertResult>0){
				if("N".equals(api.getStopFlag())){ 
					res = api.executeApi();
					Logger.log("res :" + res, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
				}else{
					Logger.log("insertHelloPaisaGetAgentRatesV3- Daemon is stopped : " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);	
				}
				
				if (res != null && !res.isEmpty()) {
				    try {
				        JSONObject parsedResponse = new JSONObject(res);
				        int responseCode = parsedResponse.optInt("responseCode", 0);
				        if (responseCode == 200) {
				            apiRespMsg = "SUCCESS";
				            status = "S";

				            JSONArray dcmResponseArr = parsedResponse.optJSONArray("DcmResponse");
				            if (dcmResponseArr != null) {
				            	respResult.put("responseCode",  String.valueOf(responseCode)); // pretty JSON
				            	respResult.put("DcmResponse", dcmResponseArr.toString(2));
				            	
				            } else {
				                respResult.put("DcmResponse", "[]");
				            }

				            Logger.log("DCM GetAgentRatesV3 Final Response : " + respResult, "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				        } else {

				            apiRespMsg = "FAILED";
				            status = "F";

				            respResult.put("responseCode", String.valueOf(responseCode));
				            respResult.put("status", "false");
				            respResult.put("rawResponse", res);

				            Logger.log("DCM GetAgentRatesV3 Error Response : " + respResult,"HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				        }

				    } catch (Exception ex) {
				        Logger.log("Error parsing DCM GetAgentRatesV3 response", "HelloPaisaIntegrations.java", logname, ex, Logger.CRITICAL, groupId);
				    }

				} else {
				    Logger.log("Insert into helloPaisaApiDetails failed. Skipping API call.", "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				}

				int updateResult = -1;
				ArrayList<String> updateData = new ArrayList<String>();
				if(null != res && !"".equals(res)){	 
					updateData = new ArrayList<String>();
					updateData.add(groupId);			//0
					updateData.add(""+insertResult);	//2
					updateData.add(res.trim());				//3
					updateData.add(status);				//4
					updateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try{
						updateResult = mgCnt.updateHelloPaisaApiDetails(updateData);
						Logger.log("After updateResult: " + updateResult, "HelloPaisaIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
					}catch(Throwable t){
						Logger.log("updateHelloPaisaGetAgentRatesV3- Error while calling exrateData : " + exrateData, "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
			}
		}else{
			Logger.log("updateHelloPaisaGetAgentRatesV3 Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		}	
		Logger.log("updateHelloPaisaGetAgentRatesV3 Integration final feeResponse : " + respResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		
		return respResult;
	}

	
	/**
	 * This Method handles HelloPaisa GetAgentBanks API
	 * Integrations. GetAgentBanks
	 */
	
	public HashMap<String, String> getAgentBanks(HelloPaisaRequestDTO reqDto) {
		
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ;
		String apiName = "GET_AGENT_BANK";
		String status 	= "F";
		String res 		= "";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String requestType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_HelloPaisaGetAgentBankIntegrations";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(true);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String  username="", password="", helloPaisaUserId="";
			IntegrationsController mgCnt =new IntegrationsController();
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0){
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("Username") == null ? "" : propMap.get("Username");
				password				= propMap.get("Password") == null ? "" : propMap.get("Password");
				helloPaisaUserId		= propMap.get("userId") == null ? "" : propMap.get("userId");
			}else{
				Logger.log("GetAgentBanks  Api  properties not found  for userId  :", "HelloPaisaIntegrations.java", logname, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			Logger.log("after header set :"+api.getReqPropertyMap(), "HelloPaisaIntegration.java", logname, null, Logger.CRITICAL, groupId);
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(helloPaisaUserId);                            //0 UserId
			api.setReqValueList(reqValueList);			
			api.setRequestBodyData();
			
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				  //0
			exrateData.add(user_Id);		          //1 
			exrateData.add(requestType);	          //2
			exrateData.add(api.getApiUrl());		  //3
			exrateData.add(api.getRequestBody());     //4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
						
			int insertResult	= -1;
			try{
				insertResult = mgCnt.insertHelloPaisaApiDetails(exrateData);
			}catch(Throwable t){
				Logger.log("insertHelloPaisaGetAgentBanks- Error in calling insertHelloPaisaGetAgentBanks()", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHelloPaisaGetAgentBanks- "+reqDto.getUserId()+",insertResult:"+insertResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO, groupId);
						
			if(insertResult>0){
				if("N".equals(api.getStopFlag())){ 
					res = api.executeApi();
					Logger.log("res :" + res, "HelloPaisaIntegration.java", logname, null, Logger.INFO,groupId);
				}else{
					Logger.log("insertHelloPaisaGetAgentBanks- Daemon is stopped : " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);	
				}
				
				if (res != null && !res.isEmpty()) {
				    try {
				        JSONObject parsedResponse = new JSONObject(res);
				        int responseCode = parsedResponse.optInt("responseCode", 0);
				        if (responseCode == 200) {
				            apiRespMsg = "SUCCESS";
				            status = "S";

				            JSONArray dcmResponseArr = parsedResponse.optJSONArray("DcmResponse");

				            respResult.put("responseCode", String.valueOf(responseCode));
				            respResult.put("status", "true");
				            respResult.put("DcmResponse", dcmResponseArr != null ? dcmResponseArr.toString() : "[]");
				            Logger.log("DCM GetAgentBanks Final Response : " + respResult, "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				        } else {

				            apiRespMsg = "FAILED";
				            status = "F";
				            respResult.put("rawResponse", res);
				            respResult.put("statusCode", String.valueOf(responseCode));
				            respResult.put("status", "false");
				        }

				    } catch (Exception ex) {
				        Logger.log("Error parsing DCM GetAgentBanks response", "HelloPaisaIntegrations.java", logname, ex, Logger.CRITICAL, groupId);
				    }

				} else {
				    Logger.log("Insert into helloPaisaApiDetails failed. Skipping API call.", "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				}

				int updateResult = -1;
				ArrayList<String> updateData = new ArrayList<String>();
				if(null != res && !"".equals(res)){	 
					updateData = new ArrayList<String>();
					updateData.add(groupId);			//0
					updateData.add(""+insertResult);	//2
					updateData.add(res.trim());				//3
					updateData.add(status);				//4
					updateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try{
						updateResult = mgCnt.updateHelloPaisaApiDetails(updateData);
						Logger.log("After updateResult: " + updateResult, "HelloPaisaIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
					}catch(Throwable t){
						Logger.log("updateHelloPaisaGetAgentBanks- Error while calling exrateData : " + exrateData, "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
			}
		}else{
			Logger.log("updateHelloPaisaGetAgentBanks Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		}	
		Logger.log("updateHelloPaisaGetAgentBanks Integration final feeResponse : " + respResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	
	/**
	 * This Method handles HelloPaisa GetQuote API
	 * Integrations. GetQuote
	 */
	
	public HashMap<String, String> getQuote(HelloPaisaRequestDTO reqDto) {
		
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ;
		String apiName = "GET_QUOTE";
		String status 	= "F";
		String res 		= "";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String requestType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_HelloPaisaGetQuoteIntegrations";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String  username="", password="",helloPaisaUserId="";
			IntegrationsController mgCnt =new IntegrationsController();
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0){
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("Username") == null ? "" : propMap.get("Username");
				password				= propMap.get("Password") == null ? "" : propMap.get("Password");
				helloPaisaUserId		= propMap.get("userId") == null ? "" : propMap.get("userId");
			}else{
				Logger.log("GetQuote  Api  properties not found  for userId  :", "HelloPaisaIntegrations.java", logname, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			Logger.log("after header set :"+api.getReqPropertyMap(), "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(reqDto.getPayoutType() == null ? "" : reqDto.getPayoutType());                            //0 PayoutType
			reqValueList.add(reqDto.getSecondaryAction() == null ? "" : reqDto.getSecondaryAction());                  //0 SecondaryAction
			reqValueList.add(reqDto.getReferenceNo() == null ? "" : reqDto.getReferenceNo());                          // 1 TxnRefNum
			reqValueList.add(reqDto.getForeignCurrency() == null ? "" : reqDto.getForeignCurrency());                  // 2 RecvCurrencyCode
			reqValueList.add(reqDto.getForeignAmount() == null ? "" : reqDto.getForeignAmount());                      // 3 RecvAmount
			reqValueList.add(reqDto.getRemitPurpose() == null ? "" : reqDto.getRemitPurpose());                        // 4 TxnPurpose
			reqValueList.add(reqDto.getBeneficiaryFirstName() == null ? "" : reqDto.getBeneficiaryFirstName());        //5 RecvFirstName
			reqValueList.add(reqDto.getBeneficiaryLastName() == null ? "" : reqDto.getBeneficiaryLastName());          // 6 RecvLastName
			reqValueList.add(reqDto.getBeneficiaryMSISDN() == null ? "" : reqDto.getBeneficiaryMSISDN());              //7
			reqValueList.add(reqDto.getBeneficiaryNationalityCountryISOCode() == null ? "" : reqDto.getBeneficiaryNationalityCountryISOCode()); //8
			reqValueList.add(reqDto.getBeneficiaryAccountNo() == null ? "" : reqDto.getBeneficiaryAccountNo());        //9
			reqValueList.add(reqDto.getBeneficiaryBranchCode() == null ? "" : reqDto.getBeneficiaryBranchCode());      //10
			reqValueList.add(reqDto.getBeneficiaryBranchName() == null ? "" : reqDto.getBeneficiaryBranchName());      //11
			reqValueList.add(reqDto.getBeneficiaryAddress() == null ? "" : reqDto.getBeneficiaryAddress());            //12
			reqValueList.add(reqDto.getSenderFirstName() == null ? "" : reqDto.getSenderFirstName());                  //13
			reqValueList.add(reqDto.getSenderLastName() == null ? "" : reqDto.getSenderLastName());                    //14
			reqValueList.add(reqDto.getSenderMSISDN() == null ? "" : reqDto.getSenderMSISDN());                        //15
			reqValueList.add(reqDto.getSenderAddress() == null ? "" : reqDto.getSenderAddress());                      //16
			reqValueList.add(reqDto.getSenderAddressStreet() == null ? "" : reqDto.getSenderAddressStreet());          //17
			reqValueList.add(reqDto.getSenderCountryCode() == null ? "" : reqDto.getSenderCountryCode());              //18
			reqValueList.add(reqDto.getSenderCity() == null ? "" : reqDto.getSenderCity());                            //19
			reqValueList.add(reqDto.getSenderNationalityCountryISOCode() == null ? "" : reqDto.getSenderNationalityCountryISOCode());//20
			reqValueList.add(reqDto.getSenderAddressCountry() == null ? "" : reqDto.getSenderAddressCountry());        //21
			reqValueList.add(reqDto.getSenderCurrency() == null ? "" : reqDto.getSenderCurrency());                    //22
			reqValueList.add(reqDto.getSenderCountry() == null ? "" : reqDto.getSenderCountry());                      //23
			reqValueList.add(reqDto.getSenderCity() == null ? "" : reqDto.getSenderCity());                            //24
			reqValueList.add(reqDto.getSenderAddressZIP() == null ? "" : reqDto.getSenderAddressZIP());                //25
			reqValueList.add(reqDto.getSenderGender() == null ? "" : reqDto.getSenderGender());                        //26
			reqValueList.add(reqDto.getSenderProvinceState() == null ? "" : reqDto.getSenderProvinceState());          //27
			reqValueList.add(reqDto.getSuburb() == null ? "" : reqDto.getSuburb());                                    //28
			reqValueList.add(reqDto.getStreetNo() == null ? "" : reqDto.getStreetNo());                                //29 StreetNo
			reqValueList.add(reqDto.getBuildingNo() == null ? "" : reqDto.getBuildingNo());                            //30 BuildingNo
			reqValueList.add(reqDto.getSenderIdCountryISOCode() == null ? "" : reqDto.getSenderIdCountryISOCode());    //31
			reqValueList.add(reqDto.getSenderId() == null ? "" : reqDto.getSenderId());                                //32
			reqValueList.add(reqDto.getCustomerDateOfBirth() == null ? "" : reqDto.getCustomerDateOfBirth());          //33
			reqValueList.add(reqDto.getCustomerIdExpiryDate() == null ? "" : reqDto.getCustomerIdExpiryDate());        //34
			reqValueList.add(reqDto.getCustomerNationalityCode() == null ? "" : reqDto.getCustomerNationalityCode());  //35
			reqValueList.add(reqDto.getCustomerIdIssueDate() == null ? "" : reqDto.getCustomerIdIssueDate());          //36
			reqValueList.add(reqDto.getCustomerIDType() == null ? "" : reqDto.getCustomerIDType());                    //37
			reqValueList.add(reqDto.getCustomerAddressCity() == null ? "" : reqDto.getCustomerAddressCity());          //38
			reqValueList.add(reqDto.getCustomerIdIssuedAt() == null ? "" : reqDto.getCustomerIdIssuedAt());            //39
			reqValueList.add(reqDto.getCustomerAddressCountryCode() == null ? "" : reqDto.getCustomerAddressCountryCode());//40
			reqValueList.add(reqDto.getIdType() == null ? "" : reqDto.getIdType());                                    //41
			reqValueList.add(reqDto.getPayoutCountry() == null ? "" : reqDto.getPayoutCountry());                      //42
			reqValueList.add(reqDto.getBranchCode() == null ? "" : reqDto.getBranchCode());   
			reqValueList.add(reqDto.getBranchName() == null ? "" : reqDto.getBranchName());                            //43
			reqValueList.add(reqDto.getAccountTtile() == null ? "" : reqDto.getAccountTtile());                        //44
			reqValueList.add(reqDto.getRoutingCode() == null ? "" : reqDto.getRoutingCode());                          //45
			reqValueList.add(reqDto.getBankRoute() == null ? "" : reqDto.getBankRoute());                              //46
			reqValueList.add(reqDto.getSubAgent() == null ? "" : reqDto.getSubAgent());                                //47
			reqValueList.add(helloPaisaUserId);                                                                        //48 UserId
			
			api.setReqValueList(reqValueList);			
			api.setRequestBodyData();
			
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				  //0
			exrateData.add(user_Id);		          //1 
			exrateData.add(requestType);	          //2
			exrateData.add(api.getApiUrl());		  //3
			exrateData.add(api.getRequestBody());     //4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
						
			int insertResult	= -1;
			try{
				insertResult = mgCnt.insertHelloPaisaApiDetails(exrateData);
			}catch(Throwable t){
				Logger.log("insertHelloPaisaGetQuote- Error in calling insertHelloPaisaGetQuote()", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHelloPaisaGetQuote- "+reqDto.getUserId()+",insertResult:"+insertResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO, groupId);
						
			if(insertResult>0){
				if("N".equals(api.getStopFlag())){
					res = api.executeApi();
					Logger.log("res :" + res, "HelloPaisaIntegration.java", logname, null, Logger.INFO,groupId);
				}else{
					Logger.log("insertHelloPaisaGetQuote- Daemon is stopped : " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);	
				}
				
				if (res != null && !res.isEmpty()) {
				    try {
				        JSONObject parsedResponse = new JSONObject(res);
				        JSONObject dcmResp = parsedResponse.optJSONObject("DcmResponse");

				        if (dcmResp != null) {
				            int responseCode = dcmResp.optInt("responseCode", 0);
				            if (responseCode == 200) {
				                apiRespMsg = "SUCCESS";
				                status = "S";

				                respResult.put("statusCode", String.valueOf(dcmResp.optInt("responseCode")));
				                respResult.put("status", "true");
				                respResult.put("payoutPartnerRef", dcmResp.optString("payoutPartnerRef"));
				                respResult.put("DCode", dcmResp.optString("DCode"));
				                respResult.put("payOutPartnerRefName", dcmResp.optString("payOutPartnerRefName"));
				                respResult.put("DcmTransactionFee", dcmResp.optString("DcmTransactionFee"));
				                respResult.put("Rate", dcmResp.optString("Rate"));
				                respResult.put("payInPartnerRef", dcmResp.optString("payInPartnerRef"));

				                Logger.log("DCM GetQuote Txn Final Response : " + respResult,"HelloPaisaIntegration.java", logname,  null, Logger.CRITICAL, groupId);
				            } else {
				                apiRespMsg = "FAILED";
				                status = "F";

				                respResult.put("statusCode", String.valueOf(responseCode));
				                respResult.put("status", "false");
				                respResult.put("responseMessage", dcmResp.optString("responseMessage"));
				                respResult.put("rawResponse", res);

				                Logger.log("DCM GetQuote Txn Error Response : " + respResult, "HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				            }
				        } else {
				            apiRespMsg = "FAILED";
				            status = "F";
				            respResult.put("rawResponse", res);

				            Logger.log("DCM GetQuote Txn Missing DcmResponse", "HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				        }
				    } catch (Exception ex) {
				        Logger.log("Error parsing DCM GetQuote Txn response", "HelloPaisaIntegrations.java", logname, ex, Logger.CRITICAL, groupId);
				    }
				} else {
				    Logger.log("Insert into helloPaisaApiDetails failed. Skipping API call.",  "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				}

				int updateResult = -1;
				ArrayList<String> updateData = new ArrayList<String>();
				if(null != res && !"".equals(res)){	 
					updateData = new ArrayList<String>();
					updateData.add(groupId);			//0
					updateData.add(""+insertResult);	//2
					updateData.add(res.trim());				//3
					updateData.add(status);				//4
					updateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try{
						updateResult = mgCnt.updateHelloPaisaApiDetails(updateData);
						Logger.log("After updateResult: " + updateResult, "HelloPaisaIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
					}catch(Throwable t){
						Logger.log("updateHelloPaisaGetQuote- Error while calling exrateData : " + exrateData, "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HelloPaisaIntegration.java", logname, null, Logger.INFO,groupId);
			}
		}else{
			Logger.log("updateHelloPaisaGetQuote Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		}	
		Logger.log("updateHelloPaisaGetQuote Integration final feeResponse : " + respResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	
	/**
	 * This Method handles HelloPaisa ConfirmQuote API
	 * Integrations. ConfirmQuote
	 */
	
	public HashMap<String, String> confirmQuote(HelloPaisaRequestDTO reqDto) {
		
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ;
		String apiName = "CONFIRM_QUOTE";
		String status 	= "F";
		String res 		= "";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String requestType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_HelloPaisaconfirmQuoteIntegrations";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String  username="", password="",helloPaisaUserId="";
			IntegrationsController mgCnt =new IntegrationsController();
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0){
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("Username") == null ? "" : propMap.get("Username");
				password				= propMap.get("Password") == null ? "" : propMap.get("Password");
				helloPaisaUserId		= propMap.get("userId") == null ? "" : propMap.get("userId");
			}else{
				Logger.log("ConfirmQuote  Api  properties not found  for userId  :", "HelloPaisaIntegrations.java", logname, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			Logger.log("after header set :"+api.getReqPropertyMap(), "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(reqDto.getPayoutType() == null ? "" : reqDto.getPayoutType());                            //0 PayoutType
			reqValueList.add(reqDto.getSecondaryAction() == null ? "" : reqDto.getSecondaryAction());                  //0 SecondaryAction
			reqValueList.add(reqDto.getReferenceNo() == null ? "" : reqDto.getReferenceNo());                          // 1 TxnRefNum
			reqValueList.add(reqDto.getForeignCurrency() == null ? "" : reqDto.getForeignCurrency());                  // 2 RecvCurrencyCode
			reqValueList.add(reqDto.getForeignAmount() == null ? "" : reqDto.getForeignAmount());                      // 3 RecvAmount
			reqValueList.add(reqDto.getRemitPurpose() == null ? "" : reqDto.getRemitPurpose());                        // 4 TxnPurpose
			reqValueList.add(reqDto.getBeneficiaryFirstName() == null ? "" : reqDto.getBeneficiaryFirstName());        //5 RecvFirstName
			reqValueList.add(reqDto.getBeneficiaryLastName() == null ? "" : reqDto.getBeneficiaryLastName());          // 6 RecvLastName
			reqValueList.add(reqDto.getBeneficiaryMSISDN() == null ? "" : reqDto.getBeneficiaryMSISDN());              //7
			reqValueList.add(reqDto.getBeneficiaryNationalityCountryISOCode() == null ? "" : reqDto.getBeneficiaryNationalityCountryISOCode()); //8
			reqValueList.add(reqDto.getBeneficiaryAccountNo() == null ? "" : reqDto.getBeneficiaryAccountNo());        //9
			reqValueList.add(reqDto.getBeneficiaryBranchCode() == null ? "" : reqDto.getBeneficiaryBranchCode());      //10
			reqValueList.add(reqDto.getBeneficiaryBranchName() == null ? "" : reqDto.getBeneficiaryBranchName());      //11
			reqValueList.add(reqDto.getBeneficiaryAddress() == null ? "" : reqDto.getBeneficiaryAddress());            //12
			reqValueList.add(reqDto.getSenderFirstName() == null ? "" : reqDto.getSenderFirstName());                  //13
			reqValueList.add(reqDto.getSenderLastName() == null ? "" : reqDto.getSenderLastName());                    //14
			reqValueList.add(reqDto.getSenderMSISDN() == null ? "" : reqDto.getSenderMSISDN());                        //15
			reqValueList.add(reqDto.getSenderAddress() == null ? "" : reqDto.getSenderAddress());                      //16
			reqValueList.add(reqDto.getSenderAddressStreet() == null ? "" : reqDto.getSenderAddressStreet());          //17
			reqValueList.add(reqDto.getSenderCountryCode() == null ? "" : reqDto.getSenderCountryCode());              //18
			reqValueList.add(reqDto.getSenderCity() == null ? "" : reqDto.getSenderCity());                            //19
			reqValueList.add(reqDto.getSenderNationalityCountryISOCode() == null ? "" : reqDto.getSenderNationalityCountryISOCode());//20
			reqValueList.add(reqDto.getSenderAddressCountry() == null ? "" : reqDto.getSenderAddressCountry());        //21
			reqValueList.add(reqDto.getSenderCurrency() == null ? "" : reqDto.getSenderCurrency());                    //22
			reqValueList.add(reqDto.getSenderCountry() == null ? "" : reqDto.getSenderCountry());                      //23
			reqValueList.add(reqDto.getSenderCity() == null ? "" : reqDto.getSenderCity());                            //24
			reqValueList.add(reqDto.getSenderAddressZIP() == null ? "" : reqDto.getSenderAddressZIP());                //25
			reqValueList.add(reqDto.getSenderGender() == null ? "" : reqDto.getSenderGender());                        //26
			reqValueList.add(reqDto.getSenderProvinceState() == null ? "" : reqDto.getSenderProvinceState());          //27
			reqValueList.add(reqDto.getSuburb() == null ? "" : reqDto.getSuburb());                                    //28
			reqValueList.add(reqDto.getStreetNo() == null ? "" : reqDto.getStreetNo());                                //29 StreetNo
			reqValueList.add(reqDto.getBuildingNo() == null ? "" : reqDto.getBuildingNo());                            //30 BuildingNo
			reqValueList.add(reqDto.getSenderIdCountryISOCode() == null ? "" : reqDto.getSenderIdCountryISOCode());    //31
			reqValueList.add(reqDto.getSenderId() == null ? "" : reqDto.getSenderId());                                //32
			reqValueList.add(reqDto.getCustomerDateOfBirth() == null ? "" : reqDto.getCustomerDateOfBirth());          //33
			reqValueList.add(reqDto.getCustomerIdExpiryDate() == null ? "" : reqDto.getCustomerIdExpiryDate());        //34
			reqValueList.add(reqDto.getCustomerNationalityCode() == null ? "" : reqDto.getCustomerNationalityCode());  //35
			reqValueList.add(reqDto.getCustomerIdIssueDate() == null ? "" : reqDto.getCustomerIdIssueDate());          //36
			reqValueList.add(reqDto.getCustomerIDType() == null ? "" : reqDto.getCustomerIDType());                    //37
			reqValueList.add(reqDto.getCustomerAddressCity() == null ? "" : reqDto.getCustomerAddressCity());          //38
			reqValueList.add(reqDto.getCustomerIdIssuedAt() == null ? "" : reqDto.getCustomerIdIssuedAt());            //39
			reqValueList.add(reqDto.getCustomerAddressCountryCode() == null ? "" : reqDto.getCustomerAddressCountryCode());//40
			reqValueList.add(reqDto.getIdType() == null ? "" : reqDto.getIdType());                                    //41
			reqValueList.add(reqDto.getPayoutCountry() == null ? "" : reqDto.getPayoutCountry());                      //42
			reqValueList.add(reqDto.getBranchCode() == null ? "" : reqDto.getBranchCode());   
			reqValueList.add(reqDto.getBranchName() == null ? "" : reqDto.getBranchName());                            //43
			reqValueList.add(reqDto.getAccountTtile() == null ? "" : reqDto.getAccountTtile());                        //44
			reqValueList.add(reqDto.getRoutingCode() == null ? "" : reqDto.getRoutingCode());                          //45
			reqValueList.add(reqDto.getBankRoute() == null ? "" : reqDto.getBankRoute());                              //46
			reqValueList.add(reqDto.getSubAgent() == null ? "" : reqDto.getSubAgent());                                //47
			reqValueList.add(helloPaisaUserId);                                                                        //48 UserId
			
			api.setReqValueList(reqValueList);			
			api.setRequestBodyData();
			
			Logger.log("ConfirmQuote getURl(): " + api, "HelloPaisaIntegrations.java", logname, null, Logger.CONF,groupId);
			Logger.log("ConfirmQuote- getRequestBody() :" + api.getRequestBody()+":", "HelloPaisaIntegrations.java", logname, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				  //0
			exrateData.add(user_Id);		          //1 
			exrateData.add(requestType);	          //2
			exrateData.add(api.getApiUrl());		  //3
			exrateData.add(api.getRequestBody());     //4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
						
			int insertResult	= -1;
			try{
				insertResult = mgCnt.insertHelloPaisaApiDetails(exrateData);
			}catch(Throwable t){
				Logger.log("insertHelloPaisaConfirmQuote- Error in calling insertHelloPaisaConfirmQuote()", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHelloPaisaConfirmQuote- "+reqDto.getUserId()+",insertResult:"+insertResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO, groupId);
						
			if(insertResult>0){
				if("N".equals(api.getStopFlag())){
					res = api.executeApi();
					Logger.log("res :" + res, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
				}else{
					Logger.log("insertHelloPaisaConfirmQuote- Daemon is stopped : " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);	
				}
				
				if (res != null && !res.isEmpty()) {
				    try {
				        JSONObject parsedResponse = new JSONObject(res);
				        JSONObject dcmResp = parsedResponse.optJSONObject("DcmResponse");

				        if (dcmResp != null) {
				            int responseCode = dcmResp.optInt("responseCode", 0);
				            if (responseCode == 200) {
				                apiRespMsg = "SUCCESS";
				                status = "S";

				                respResult.put("statusCode", String.valueOf(dcmResp.optInt("responseCode")));
				                respResult.put("status", "true");
				                respResult.put("payoutPartnerRef", dcmResp.optString("payoutPartnerRef"));
				                respResult.put("DCode", dcmResp.optString("DCode"));
				                respResult.put("payOutPartnerRefName", dcmResp.optString("payOutPartnerRefName"));
				                respResult.put("DcmTransactionFee", dcmResp.optString("DcmTransactionFee"));
				                respResult.put("Rate", dcmResp.optString("Rate"));
				                respResult.put("payInPartnerRef", dcmResp.optString("payInPartnerRef"));

				                Logger.log("DCM ConfirmQuote Txn Final Response : " + respResult,"HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				            } else {
				                apiRespMsg = "FAILED";
				                status = "F";

				                respResult.put("statusCode", String.valueOf(responseCode));
				                respResult.put("status", "false");
				                respResult.put("responseMessage", dcmResp.optString("responseMessage"));
				                respResult.put("rawResponse", res);

				                Logger.log("DCM ConfirmQuote Txn Error Response : " + respResult, "HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				            }
				        } else {
				            apiRespMsg = "FAILED";
				            status = "F";
				            respResult.put("rawResponse", res);

				            Logger.log("DCM ConfirmQuote Txn Missing DcmResponse", "HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				        }
				    } catch (Exception ex) {
				        Logger.log("Error parsing DCM ConfirmQuote Txn response", "HelloPaisaIntegrations.java", logname, ex, Logger.CRITICAL, groupId);
				    }
				} else {
				    Logger.log("Insert into helloPaisaApiDetails failed. Skipping API call.",  "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				}

				int updateResult = -1;
				ArrayList<String> updateData = new ArrayList<String>();
				if(null != res && !"".equals(res)){	 
					updateData = new ArrayList<String>();
					updateData.add(groupId);			//0
					updateData.add(""+insertResult);	//2
					updateData.add(res.trim());				//3
					updateData.add(status);				//4
					updateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try{
						updateResult = mgCnt.updateHelloPaisaApiDetails(updateData);
						Logger.log("After updateResult: " + updateResult, "HelloPaisaIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
					}catch(Throwable t){
						Logger.log("updateHelloPaisaConfirmQuote- Error while calling exrateData : " + exrateData, "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
			}
		}else{
			Logger.log("updateHelloPaisaConfirmQuote Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		}	
		Logger.log("updateHelloPaisaConfirmQuote Integration final feeResponse : " + respResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	
	/**
	 * This Method handles HelloPaisa CancelQuote API
	 * Integrations. CancelQuote
	 */
	
	public HashMap<String, String> cancelQuote(HelloPaisaRequestDTO reqDto) {
		
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ;
		String apiName = "CANCEL_QUOTE";
		String status 	= "F";
		String res 		= "";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String requestType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_HelloPaisaCancelQuoteIntegrations";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String  username="", password="",helloPaisaUserId="";
			IntegrationsController mgCnt =new IntegrationsController();
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegrations.java",logname, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0){
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("Username") == null ? "" : propMap.get("Username");
				password				= propMap.get("Password") == null ? "" : propMap.get("Password");
				helloPaisaUserId		= propMap.get("userId") == null ? "" : propMap.get("userId");
			}else{
				Logger.log("CancelQuote  Api  properties not found  for userId  :", "HelloPaisaIntegrations.java", logname, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			Logger.log("after header set :"+api.getReqPropertyMap(), "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(reqDto.getPayoutType() == null ? "" : reqDto.getPayoutType());                            //PayoutType
			reqValueList.add(reqDto.getSecondaryAction() == null ? "" : reqDto.getSecondaryAction());                  //SecondaryAction
			reqValueList.add(reqDto.getReferenceNo() == null ? "" : reqDto.getReferenceNo());                          //RefNum
			reqValueList.add(reqDto.getRoutingCode() == null ? "" : reqDto.getRoutingCode());                          //RoutingCode
			reqValueList.add(helloPaisaUserId);                                                                        //UserId
			
			api.setReqValueList(reqValueList);			
			api.setRequestBodyData();
			
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				  //0
			exrateData.add(user_Id);		          //1 
			exrateData.add(requestType);	          //2
			exrateData.add(api.getApiUrl());		  //3
			exrateData.add(api.getRequestBody());     //4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
						
			int insertResult	= -1;
			try{
				insertResult = mgCnt.insertHelloPaisaApiDetails(exrateData);
			}catch(Throwable t){
				Logger.log("insertHelloPaisaCancelQuote- Error in calling insertHelloPaisaCancelQuote()", "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHelloPaisaCancelQuote- "+reqDto.getUserId()+",insertResult:"+insertResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO, groupId);
						
			if(insertResult>0){
				if("N".equals(api.getStopFlag())){
					res = api.executeApi();
					Logger.log("res :" + res, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
				}else{
					Logger.log("insertHelloPaisaCancelQuote- Daemon is stopped : " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);	
				}
				
				if (res != null && !res.isEmpty()) {
				    try {
				        JSONObject parsedResponse = new JSONObject(res);
				        JSONObject dcmResp = parsedResponse.optJSONObject("DcmResponse");

				        if (dcmResp != null) {
				            int responseCode = dcmResp.optInt("responseCode", 0);
				            if (responseCode == 200) {
				                apiRespMsg = "SUCCESS";
				                status = "S";

				                respResult.put("statusCode", String.valueOf(dcmResp.optInt("responseCode")));
				                respResult.put("status", "true");
				                respResult.put("payoutPartnerRef", dcmResp.optString("payoutPartnerRef"));
				                respResult.put("DCode", dcmResp.optString("DCode"));
				                respResult.put("payOutPartnerRefName", dcmResp.optString("payOutPartnerRefName"));
				                respResult.put("DcmTransactionFee", dcmResp.optString("DcmTransactionFee"));
				                respResult.put("Rate", dcmResp.optString("Rate"));
				                respResult.put("payInPartnerRef", dcmResp.optString("payInPartnerRef"));

				            } else {
				                apiRespMsg = "FAILED";
				                status = "F";

				                respResult.put("rawResponse", res);
				                respResult.put("statusCode", String.valueOf(responseCode));
				                respResult.put("status", "false");
				            }
				        } else {
				            apiRespMsg = "FAILED";
				            status = "F";
				            respResult.put("rawResponse", res);

				            Logger.log("DCM CancelQuote Txn Missing DcmResponse", "HelloPaisaIntegrations.java", logname,  null, Logger.CRITICAL, groupId);
				        }
				    } catch (Exception ex) {
				        Logger.log("Error parsing DCM CancelQuote Txn response", "HelloPaisaIntegrations.java", logname, ex, Logger.CRITICAL, groupId);
				    }
				} else {
				    Logger.log("Insert into helloPaisaApiDetails failed. Skipping API call.",  "HelloPaisaIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				}

				int updateResult = -1;
				ArrayList<String> updateData = new ArrayList<String>();
				if(null != res && !"".equals(res)){	 
					updateData = new ArrayList<String>();
					updateData.add(groupId);			//0
					updateData.add(""+insertResult);	//2
					updateData.add(res.trim());				//3
					updateData.add(status);				//4
					updateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try{
						updateResult = mgCnt.updateHelloPaisaApiDetails(updateData);
						Logger.log("After updateResult: " + updateResult, "HelloPaisaIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
					}catch(Throwable t){
						Logger.log("updateHelloPaisaCancelQuote- Error while calling exrateData : " + exrateData, "HelloPaisaIntegrations.java", logname, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
			}
		}else{
			Logger.log("updateHelloPaisaCancelQuote Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		}	
		Logger.log("updateHelloPaisaCancelQuote Integration final feeResponse : " + respResult, "HelloPaisaIntegrations.java", logname, null, Logger.INFO,groupId);
		
		return respResult;
	}

}
