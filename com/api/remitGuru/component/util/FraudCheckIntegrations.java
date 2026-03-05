package com.api.remitGuru.component.util;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class FraudCheckIntegrations {

	SQLRepository repository;

	RGUtil rgUtil = new RGUtil();

	private final String logFileName = "FraudCheckIntegration";
	private final String callerFileName = "FraudCheckIntegration";

	/**
	 * Default no parameter constructor
	 */

	public FraudCheckIntegrations() {
		repository = new SQLRepository();
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public HashMap<String, String> getApiPropDetails(String groupId, String apiName) {
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		HashMap<String, String> propMap = new HashMap<>();

		try {
			query.append(" SELECT                        			");
			query.append("		b.propName,			 				");// 0
			query.append("		b.propVal,			 				");// 1
			query.append("		b.isConnProperty,		         	");// 2
			query.append("		b.isConstant	         			");// 3
			query.append(" FROM							 			");
			query.append("		Integrations a, IntegrationPropDtls b	");
			query.append(" WHERE					     			");
			query.append("		a.groupId = ?	         			");
			query.append("	AND	a.apiName = ?	         			");
			query.append("	AND	a.intgId = b.intgId		         	");
			query.append("	AND	a.isActive = 'Y'	         		");
			query.append("	AND	b.isActive = 'Y'	         		");

			params.add(groupId);
			paramTypes.add(0);
			params.add(apiName.toUpperCase());
			paramTypes.add(0);

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getApiPropDetails", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}

		RGUtil.decryptRowData(result, 1);

		if (null != result && result.size() > 0) {
			for (int i = 0; i < result.size(); i++) {
				String temp[] = (String[]) result.get(i);
				String propName = "", propValue = "";
				propName = (temp[0] == null ? "" : temp[0]);
				propValue = (temp[1] == null ? "" : temp[1]);

				propMap.put(propName, propValue);
			}
		}

		return propMap;
	}

	@SuppressWarnings("rawtypes")
	public int insertFraudCheckData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);

		try {
			insQry.append(" INSERT INTO FraudCheckReqResDtls (		");
			insQry.append("			groupId,						");// 0
			insQry.append("			userId,							");// 1
			insQry.append("			systemTraceAuditNumber,			");// 2
			insQry.append("			apiRequest,						");// 3
			insQry.append("			status,							");// 4
			insQry.append("			operation,						");// 5
			insQry.append("			createdBy,						");// 6
			insQry.append("			createdUlId,					");// 7
			insQry.append("			createdDate						");//8
			
			if(data.size() >8)
			{
				insQry.append("			,recvNickname	");//9
			}
			
			insQry.append("	 )	VALUES	(	");
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,			    			");// 1
			insQry.append("		      ?,			    			");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 6
			insQry.append("		      ?,							");// 7
			insQry.append("		 " + Constants.currentdatetime + "	");// 8
			
			if(data.size() >8)
			{
				insQry.append("	,? 	");// 9  recvnickname
			}
			insQry.append("		)");
			 
			params.add(data.get(0)); // groupId
			paramTypes.add(0);
			params.add(data.get(1)); // userId
			paramTypes.add(0);
			params.add(data.get(2)); // systemTraceAuditNumber
			paramTypes.add(0);
			params.add(data.get(3)); // apiRequest
			paramTypes.add(0);
			params.add(data.get(4)); // status
			paramTypes.add(0);
			params.add(data.get(5)); // operation
			paramTypes.add(0);
			params.add(data.get(6)); // createdBy
			paramTypes.add(0);
			params.add(data.get(7)); // createdUlId
			paramTypes.add(0);
			
			if(data.size() >8)
			{
				params.add(data.get(8)); // recvNickname
				paramTypes.add(0);
			}

			try {
				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
				
				Logger.log("\n\n 136 insertFraudCheckData \n insQry :: " + insQry +" \n params :: "+params+"\n groupId :: "+groupId +"\n insertResult :: "+insertResult, callerFileName, "FraudCheckIntegrations", null, Logger.INFO);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertFraudCheckData inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertFraudCheckData outer catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	@SuppressWarnings("rawtypes")
	public int updateFraudCheckData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);
		
		Logger.log("In updateFraudCheckData data :"+data, callerFileName, "FraudCheckIntegrations", null, Logger.INFO);

		try {
			updQry.append(" UPDATE	FraudCheckReqResDtls SET			");
			updQry.append("			apiResponse			= ? ,		");// 3
			updQry.append("			status				= ? ,		");// 4
			updQry.append("			updatedBy			= ? ,		");// 5
			updQry.append("			updatedUlId			= ?	,		");// 6
			updQry.append("			updatedDate			=" + Constants.currentdatetime);
			if(data.size() > 7) {
				updQry.append("			,EVENT				= ?			");// 7
				updQry.append("			,RGTN				= ?			");// 8
				updQry.append("			,RESULT				= ?			");// 9
			
			if(data.size() > 9) {
				updQry.append("			,recvNickName		= ?			");// 10
				}
			}
			updQry.append(" WHERE	groupId				= ? 		");// 0
			updQry.append(" 	AND	userId				= ? 	    ");// 1
			updQry.append(" 	AND	id					= ? 	    ");// 2

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(data.get(3));// apiResponse
			paramTypes.add(0);
			params.add(data.get(4));// status
			paramTypes.add(0);
			params.add(data.get(5));// updatedBy
			paramTypes.add(0);
			params.add(data.get(6));// updatedUlId
			paramTypes.add(0);
			if(data.size() > 7) {
				params.add(data.get(7));// EVENT
				paramTypes.add(0);
				params.add(data.get(8));// RGTN
				paramTypes.add(0);
				params.add(data.get(9));// fraudCheckResult
				paramTypes.add(0);	
				

				if(data.size() > 9) {
					params.add(data.get(10));// recvnickname
					paramTypes.add(0);
				}
				
			}
			params.add(data.get(0));// groupId
			paramTypes.add(0);
			params.add(data.get(1));// userId
			paramTypes.add(0);
			params.add(data.get(2));// table id
			paramTypes.add(0);
			

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				Logger.log("\n\n 202 updateFraudCheckData \n updQry :: " + updQry +" \n params :: "+params+"\n groupId :: "+groupId +"\n updateResult :: "+updateResult, callerFileName, "FraudCheckIntegrations", null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateFraudCheckData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateFraudCheckData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> transactionCheck(ArrayList<String> requestData) {
		
		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "",recvNickname="",clientType="";
		
		String risk_score ="",  fraudCheckResult = "";
		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		
		if(requestData.size() > 27)
			recvNickname = requestData.get(27) == null ? "" : requestData.get(27);

		String apiName = "FRAUD_CHECK_TRANSACTION_CHECK_SERVICE";
		String methodName = "transactionCheck";

		Logger.log("\n 270 In transactionCheck() requestData : "+requestData + " \\n requestData.size :" + requestData.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
				

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String access_key = "", secret_key = "", type = "", order_is_digital = "", status = "", order_source = "", method = "", payment_status = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				access_key = propMap.get("access_key") == null ? "" : propMap.get("access_key");
				secret_key = propMap.get("secret_key") == null ? "" : propMap.get("secret_key");

				type = propMap.get("type") == null ? "" : propMap.get("type");
				order_is_digital = propMap.get("order_is_digital") == null ? "" : propMap.get("order_is_digital");
				status = propMap.get("status") == null ? "" : propMap.get("status");
				order_source = propMap.get("order_source") == null ? "" : propMap.get("order_source");
				method = propMap.get("method") == null ? "" : propMap.get("method");
				payment_status = propMap.get("payment_status") == null ? "" : propMap.get("payment_status");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				
				clientType = propMap.get("clientType") == null ? "" : propMap.get("clientType");

			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			Base64Coder base64 = new Base64Coder();
			
			String randNo = ""+new SecureRandom().nextInt(10000);
			String userCredentials = access_key + ":" + secret_key;
			String basicAuth = new String(base64.encodeString(userCredentials));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Basic " + basicAuth);
			api.setReqPropertyMap(reqPropertyMap);

			// setting request data
			ArrayList<String> reqValueList = new ArrayList<>();
			// customer
			reqValueList.add(requestData.get(1)); // id = user id	// 0
			reqValueList.add(requestData.get(2)); // address1		// 1
			reqValueList.add(requestData.get(3)); // address2		// 2
			reqValueList.add(requestData.get(4)); // city			// 3
			reqValueList.add(requestData.get(5)); // company		// 4
			reqValueList.add(requestData.get(6)); // country		// 5
			reqValueList.add(requestData.get(7)); // email			// 6
			reqValueList.add(requestData.get(8)); // first_name		// 7
			reqValueList.add(requestData.get(9)); // last_name		// 8
			reqValueList.add(requestData.get(10)); // phone			// 9
			reqValueList.add(requestData.get(11)); // postal_code	// 10
			reqValueList.add(requestData.get(12)); // region		// 11
			// payment
			reqValueList.add(requestData.get(13)); // actual_amt	// 12
			reqValueList.add(requestData.get(14)); // actual_ccy	// 13
			reqValueList.add(method); // method						// 14
			reqValueList.add(payment_status); // payment_status		// 15
			// transaction
			//reqValueList.add(requestData.get(17)+randNo); // order_id - transaction id, booking id

			if(recvNickname != null && !"NA".equals(recvNickname))
			{
				//reqValueList.add(requestData.get(17)+"R"); // order_id - transaction id, booking id //Receiver // 16
				reqValueList.add(requestData.get(17)); // order_id - transaction id, booking id //Receiver // 16
			}
			else
			{
				//reqValueList.add(requestData.get(17)+"S"); // order_id - transaction id, booking id //Sender	// 16
				reqValueList.add(requestData.get(17)); // order_id - transaction id, booking id //Sender	// 16
			}
			reqValueList.add(requestData.get(18)); // order_total		// 17
			reqValueList.add(requestData.get(19)); // order_currency	// 18
			reqValueList.add(requestData.get(20)); // user_id			// 19
			reqValueList.add(requestData.get(21)); // session_id		// 20
			// device
			reqValueList.add(requestData.get(22)); // ip_address		// 21
			// account
			reqValueList.add(requestData.get(23)); // account_id		// 22
			reqValueList.add(requestData.get(24)); // is_fraud			// 23
			
			if(requestData.size()>27)
			{
				reqValueList.add(requestData.get(27)); // recvNickname	// 24
			
			//recv-details start
			reqValueList.add(requestData.get(28)); //28 address1		//25
			reqValueList.add(requestData.get(29)); //29 address2        //26
			reqValueList.add(requestData.get(30)); //30 city            //27
			reqValueList.add(requestData.get(31)); //31 company         //28
			reqValueList.add(requestData.get(32)); //32 country         //29
			reqValueList.add(requestData.get(33)); //33 email           //30
			reqValueList.add(requestData.get(34)); //34 industry        //31
			reqValueList.add(requestData.get(35)); //35 mcc_id          //32
			reqValueList.add(requestData.get(36)); //36 name            //33
			reqValueList.add(requestData.get(37)); //37 phone           //34
			reqValueList.add(requestData.get(38)); //38 postal_code     //35
			reqValueList.add(requestData.get(39)); //39 region	//Two-digit state or province code, according to ISO 3166-1 alpha 2 [<=3]	//36
			reqValueList.add(requestData.get(40)); //40 sector //Two-digit country code	//37
			reqValueList.add(requestData.get(41)); //41 seller_id	//--required		//38
			reqValueList.add(requestData.get(42)); //42 tax_id			//39
			reqValueList.add(requestData.get(43)); //43 account_id		//40
			reqValueList.add(requestData.get(44)); //44 account_type    //41
			reqValueList.add(requestData.get(45)); //45 location        //42	
			
			reqValueList.add(clientType); //43 clientType  
			reqValueList.add(requestData.get(46)); //44 recv Relationship   
			reqValueList.add(requestData.get(47)); //45 recv Nationality  
			}
			
			Logger.log("\n\n 384 reqValueList :" + reqValueList, callerFileName, logFileName, null, Logger.INFO, groupId);
			
			api.setReqValueList(reqValueList);
			Logger.log("\n 387 " + methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData();
			Logger.log("\n 390 " +methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			// insert in to Audit table
			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);
			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBody()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId
			reqRespData.add(recvNickname); // recvNickname
			
			Logger.log("\n 405 " + reqRespData + " " + reqRespData + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			int insertResult = -1;
			try {
				insertResult = insertFraudCheckData(reqRespData);
				api.setReqId("" + insertResult);
			} catch (Throwable t) {
				Logger.log("Error while calling insertFraudCheckData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);
				
				//String risk_score = "", fraudCheckResult = "";
				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.getBoolean("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
							
							JSONObject data = parsedResponse.getJSONObject("data");
							//apiRespMap.put("risk_group", data.getString("risk_group"));
							//apiRespMap.put("risk_score", data.getDouble("risk_score"));
							//risk_score = ""+ data.getDouble("risk_score");

							Logger.log("data.has(tags) : " + data.has("tags"), callerFileName, logFileName, null, Logger.INFO, groupId);

							 if (data.has("tags") && data.get("tags") instanceof JSONArray) {
						            JSONArray tagsArray = data.getJSONArray("tags");

									Logger.log("data.has(tags).length() : " + tagsArray.length(), callerFileName, logFileName, null, Logger.INFO, groupId);

									if(tagsArray.length() > 0)
									 {
										for (int i = 0; i < tagsArray.length(); i++) {
											JSONObject tagObject = tagsArray.getJSONObject(i);
											String action = tagObject.getString("action");
											String source = tagObject.getString("source");

											if ("approved".equalsIgnoreCase(action) && "rule".equalsIgnoreCase(source)) {
												fraudCheckResult = "LOW_RISK";
												break;
											} else if ("queued".equalsIgnoreCase(action) && "rule".equalsIgnoreCase(source)) {
												fraudCheckResult = "HIGH_RISK";
												break;
											}
											else if ("cancelled".equalsIgnoreCase(action) && "rule".equalsIgnoreCase(source)) {
												fraudCheckResult = "HIGH_RISK";
												break;
											}
										}
									 }
									 else
										fraudCheckResult = "LOW_RISK";	
						        }
								else
									fraudCheckResult = "LOW_RISK";							
							
						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";
							apiRespMap.put("message", parsedResponse.getString("message"));
						}
					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						apiStatus = "F";
						apiRespMsg = "FAIL";
					}
				} else {
					apiStatus = "F";
					apiRespMsg = "FAIL";
				}
				Logger.log("parsedResponse :" + parsedResponse + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

				reqRespData = new ArrayList();
				reqRespData.add(groupId); // groupId 0
				reqRespData.add(userId); // userId 1
				reqRespData.add("" + insertResult); // table id 2
				reqRespData.add(apiResp); // response 3
				reqRespData.add(apiStatus);//4
				reqRespData.add(userId); // updatedBy// 5
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId-//6
				
				Logger.log("risk_score :"+risk_score+" :: requestData.size() :" + requestData.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

					
				if(requestData.size() > 25) {					
					
					/*
					if(!"".equals(risk_score) && !"0.0".equals(risk_score) && !"0".equals(risk_score))
					{
						if(Double.parseDouble(risk_score) > 85)
						{
							fraudCheckResult = "HIGH_RISK";
						}
						else if(Double.parseDouble(risk_score) < 40)
						{
							fraudCheckResult = "LOW_RISK";			
						}
						else if(Double.parseDouble(risk_score) > 40 || Double.parseDouble(risk_score) < 84)
						{
							fraudCheckResult = "MEDIUM_RISK";
						}						
					}
					else if("0.0".equals(risk_score))
					{
						fraudCheckResult = "LOW_RISK";	
					} */
						
					
				reqRespData.add(requestData.get(25) == null ? "" : requestData.get(25)); //EVENT 7
				reqRespData.add(requestData.get(26) == null ? "" : requestData.get(26)); //RGTN 8				
				
				reqRespData.add(fraudCheckResult); //fraudCheckResult	9 

				if(requestData.size()>27)
					reqRespData.add(requestData.get(27) == null ? "" : requestData.get(27)); //recvnickname 10
				}
				

				Logger.log("before calling updateFraudCheckData  reqRespData :" + reqRespData, callerFileName, logFileName, null, Logger.INFO, groupId);
			
				
				int updateResult = -1;
				try {
					updateResult = updateFraudCheckData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateFraudCheckData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update FraudCheck Integration data end
				Logger.log("updateFraudCheckData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);
		apiRespMap.put("fraudCheckResult", fraudCheckResult);

		return apiRespMap;
	}

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> transactionUpdate(ArrayList<String> requestData) { 

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "FRAUD_CHECK_TRANSACTION_UPDATE_SERVICE";
		String methodName = "transactionUpdate";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String access_key = "", secret_key = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				access_key = propMap.get("access_key") == null ? "" : propMap.get("access_key");
				secret_key = propMap.get("secret_key") == null ? "" : propMap.get("secret_key");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("PATCH");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			Base64Coder base64 = new Base64Coder();
			String userCredentials = access_key + ":" + secret_key;
			String basicAuth = new String(base64.encodeString(userCredentials));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("X-HTTP-Method-Override", "PATCH");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Basic " + basicAuth);
			api.setReqPropertyMap(reqPropertyMap);

			// setting request data
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestData.get(2)); // order_id
			reqValueList.add(requestData.get(3)); // event
			reqValueList.add(requestData.get(4)); // is_fraud
			reqValueList.add(requestData.get(5)); // is_locked
			reqValueList.add(requestData.get(6)); // order_total
			reqValueList.add(requestData.get(7)); // updated_on
			reqValueList.add(requestData.get(8)); // status
			reqValueList.add(requestData.get(9)); // fraud_type
			reqValueList.add(requestData.get(10)); // note
			reqValueList.add(requestData.get(11)); // is_active
			reqValueList.add(requestData.get(12)); // is_fraud
			reqValueList.add(requestData.get(13)); // Agent_code
			reqValueList.add(requestData.get(14)); // Country

			api.setReqValueList(reqValueList);
			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData();
			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			// insert in to Audit table
			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBody()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertFraudCheckData(reqRespData);
				api.setReqId("" + insertResult);
			} catch (Throwable t) {
				Logger.log("Error while calling insertFraudCheckData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);
						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.getBoolean("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";
							apiRespMap.put("message", parsedResponse.getString("message"));
						}
					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						apiStatus = "F";
						apiRespMsg = "FAIL";
					}
				} else {
					apiStatus = "F";
					apiRespMsg = "FAIL";
				}
				Logger.log("parsedResponse :" + parsedResponse + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

				reqRespData = new ArrayList();
				reqRespData.add(groupId); // groupId
				reqRespData.add(userId); // userId
				reqRespData.add("" + insertResult); // table id
				reqRespData.add(apiResp); // response
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateFraudCheckData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateFraudCheckData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update FraudCheck Integration data end
				Logger.log("updateFraudCheckData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);
		apiRespMap.put("apiResp", apiResp);

		return apiRespMap;
	}

}
