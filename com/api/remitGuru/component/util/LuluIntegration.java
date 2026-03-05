package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.LuluIntegrationController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;

public class LuluIntegration {

	SQLRepository repository;

	RGUtil rgUtil = new RGUtil();

	private final String logFileName = "LuluIntegration";
	private final String callerFileName = "LuluIntegration";

	/**
	 * Default no parameter constructor
	 */

	public LuluIntegration() {
		repository = new SQLRepository();
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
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
	public int insertLuluData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);

		try {
			insQry.append(" INSERT INTO LuluReqResDtls (		");
			insQry.append("			groupId,						");// 0
			insQry.append("			userId,							");// 1
			insQry.append("			systemTraceAuditNumber,			");// 2
			insQry.append("			apiRequest,						");// 3
			insQry.append("			status,							");// 4
			insQry.append("			operation,						");// 5
			insQry.append("			createdBy,						");// 6
			insQry.append("			createdUlId,					");// 7
			insQry.append("			createdDate  )	VALUES	(		");
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,			    			");// 1
			insQry.append("		      ?,			    			");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 6
			insQry.append("		      ?,							");// 7
			insQry.append("		 " + Constants.currentdatetime + " )	");// createdDate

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

			try {
				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertLuluData inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertLuluData outer catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	@SuppressWarnings("rawtypes")
	public int updateLuluData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);

		try {
			updQry.append(" UPDATE	LuluReqResDtls SET			");
			updQry.append("			apiResponse			= ? ,		");// 3
			updQry.append("			status				= ? ,		");// 4
			updQry.append("			updatedBy			= ? ,		");// 5
			updQry.append("			updatedUlId			= ?	,		");// 6
			updQry.append("			updatedDate			=" + Constants.currentdatetime);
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
			params.add(data.get(0));// groupId
			paramTypes.add(0);
			params.add(data.get(1));// userId
			paramTypes.add(0);
			params.add(data.get(2));// table id
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public int updateAccessTokenInDB(ArrayList updData) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) updData.get(0));

		try {
			// consider token valid before 10 mins
			updQry.append(" UPDATE	APIAccessTokens  SET						");
			updQry.append("			accessToken		= ? ,						");// 2
//			updQry.append("			accessTokenValidTill = (sysdate + ?/86400),	");// 3 -- adding seconds to timestamp
			updQry.append("			accessTokenValidTill =  					");
			updQry.append("	(localtimestamp  + interval '").append((String) updData.get(3)).append("' second) ,	");// 3 -- adding seconds to timestamp = accessTokenValidTill
			updQry.append("			updatedBy			= ? ,					");// 1
			updQry.append("			updatedDate			= " + currentdatetime + " ");
			updQry.append(" WHERE	groupId				= ? 					");// 0
			updQry.append(" 	AND	apiName				= ? 	   				");// 1

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add((String) updData.get(2)); // accessToken
			paramTypes.add(0);
//			params.add((String) updData.get(3)); // accessTokenValidTill
//			paramTypes.add(1);
			params.add((String) updData.get(4)); // updatedBy
			paramTypes.add(0);
			params.add((String) updData.get(0)); // groupId
			paramTypes.add(0);
			params.add((String) updData.get(1)); // apiName
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) updData.get(0));
			} catch (Throwable t) {
				Logger.log("Error in updateAccessTokenInDB", callerFileName, logFileName, t, Logger.CRITICAL, (String) updData.get(0));
				updateResult = -1;
			}

			if (updateResult <= 0) {
				// insert the first record
				updData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				insertAccessTokenInDB(updData);
			}

		} catch (Throwable t) {
			Logger.log("Error in updateAccessTokenInDB", callerFileName, logFileName, t, Logger.CRITICAL, (String) updData.get(0));
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}

	@SuppressWarnings("rawtypes")
	public int insertAccessTokenInDB(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);

		try {
			insQry.append(" INSERT INTO APIAccessTokens (			");
			insQry.append("			groupId,						");// 0
			insQry.append("			apiName,						");// 1
			insQry.append("			accessToken,					");// 2
			insQry.append("			accessTokenValidTill,			");// 3
			insQry.append("			createdBy,						");// 4
			insQry.append("			createdUlId,					");// 5
			insQry.append("			createdDate  )	VALUES	(		");
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,			    			");// 1
			insQry.append("		      ?,			    			");// 2
//			insQry.append("		      (sysdate + ?/86400),			");// 3 -- adding seconds to time-stamp
			insQry.append("	(localtimestamp  + interval '").append(data.get(3)).append("' second) ,	");// 3 -- adding seconds to timestamp = accessTokenValidTill
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		 " + Constants.currentdatetime + " )	");// createdDate

			params.add(data.get(0)); // groupId
			paramTypes.add(0);
			params.add(data.get(1)); // apiName
			paramTypes.add(0);
			params.add(data.get(2)); // accessToken
			paramTypes.add(0);
//			params.add(data.get(3)); // accessTokenValidTill
//			paramTypes.add(1);
			params.add(data.get(4)); // createdBy
			paramTypes.add(0);
			params.add(data.get(5)); // createdUlId
			paramTypes.add(0);

			try {
				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertAccessTokenInDB inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertAccessTokenInDB outer catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	public String getAccessTokenFromDB(String groupId, String apiName) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();

		String result = "";

		StringBuffer selectRecordQry = new StringBuffer("select accessToken from APIAccessTokens where groupId=? and apiName=? AND localtimestamp < (accessTokenValidTill - interval '200' second)");
		// StringBuffer selectRecordQry = new StringBuffer("select accessToken from APIAccessTokens where groupId=? and apiName=? AND localtimestamp between accessTokenValidTill and (accessTokenValidTill + interval '600' second)");

		params.add(groupId);
		paramTypes.add(0);

		params.add(apiName);
		paramTypes.add(0);

		try {
			ArrayList<String[]> recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);

			if (recordData != null && !recordData.isEmpty()) {
				result = ((String[]) recordData.get(0))[0];
			}
		} catch (Throwable t) {
			Logger.log("Error in getAccessTokenFromDB", callerFileName, logFileName, t, Logger.CRITICAL);

		} finally {
			params = null;
			paramTypes = null;
			selectRecordQry = null;
		}

		return result;
	}

	public String getLuluCustomerNumber(ArrayList<String> requestData) {

		String groupId = requestData.get(0) == null ? "" : requestData.get(0);
		String userId = requestData.get(1) == null ? "" : requestData.get(1);

		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		ArrayList<String[]> recordData = new ArrayList<String[]>();
		String result = "";

		StringBuffer selectRecordQry = new StringBuffer("SELECT luluCustomerNumber FROM SENDER WHERE groupId=? AND  userId=?");

		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);

		try {
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);

			if (recordData != null && !recordData.isEmpty()) {
				result = recordData.get(0)[0];
			}
		} catch (Throwable t) {
			Logger.log("Error in getUserWiseProfile", callerFileName, logFileName, t, Logger.CRITICAL);
		}

		return result;
	}

	public int updateLuluTransactionDetails(ArrayList<String> requestData) {

		String groupId = requestData.get(0) == null ? "" : requestData.get(0);
		String userId = requestData.get(1) == null ? "" : requestData.get(1);
		String rgtn = requestData.get(2) == null ? "" : requestData.get(2);
		String quoteId = requestData.get(3) == null ? "" : requestData.get(3);

		String transactionId = requestData.get(4) == null ? "" : requestData.get(4);
		String expiresAt = requestData.get(5) == null ? "" : requestData.get(5);
		String txnStatus = requestData.get(6) == null ? "" : requestData.get(6);
		String txnSubStatus = requestData.get(7) == null ? "" : requestData.get(7);
		String luluTransactionDate = requestData.get(8) == null ? "" : requestData.get(8);

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		try {
			updQry.append(" UPDATE	Transactions  SET			");
			updQry.append("			quoteId				= ?, 	");
			updQry.append("			luluTransactionId	= ?, 	");
			updQry.append("			RATEEXPIRATIONTIME	= ?, 	");
			updQry.append("			BOOKINGDATE_TZ		= TO_TIMESTAMP_TZ(?, 'yyyy-MM-dd\"T\"HH24:MI:SS.FFTZH:TZM') ,	");
			updQry.append("			noOfAttempts		= 3 	");
			updQry.append(" WHERE	sendgroupId			= ? 	");// 0
			updQry.append(" 	AND	senduserId			= ? 	");// 1
			updQry.append(" 	AND	rgtn				= ? 	");// 2

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(quoteId); // quoteId
			paramTypes.add(0);
			params.add(transactionId); // transactionId
			paramTypes.add(0);
			params.add(expiresAt); // expiresAt
			paramTypes.add(0);
			params.add(luluTransactionDate); // luluTransactionDate
			paramTypes.add(0);
			params.add(groupId); // sendgroupId
			paramTypes.add(0);
			params.add(userId); // senduserId
			paramTypes.add(0);
			params.add(rgtn); // rgtn
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateLuluTransactionDetails - luluTransactionId", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}

			// if transaction failed, then update the status as well
			if (!txnStatus.isEmpty() && !txnSubStatus.isEmpty()) {
				updQry = new StringBuffer();
				updQry.append(" UPDATE transactionstatusdetails 	");
				updQry.append("		set statusCode=?,				"); // 0
				updQry.append("		subStatusCode=?,				"); // 1
				updQry.append("		updatedDate=GETDATE(),			"); // 2
				updQry.append("		updatedBy='-7'				"); // 3
				updQry.append("		where rgtn=?					"); // 4

				params = new ArrayList<>();
				paramTypes = new ArrayList<>();

				params.add(txnStatus); // txnStatus
				paramTypes.add(0);
				params.add(txnSubStatus); // txnSubStatus
				paramTypes.add(0);
				params.add(rgtn); // rgtn
				paramTypes.add(0);

				try {
					updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				} catch (Throwable t) {
					Logger.log("Error in updateLuluTransactionDetails - statusCode", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					updateResult = -1;
				}
			}
		} catch (Throwable t) {
			Logger.log("Error in updateLuluTransactionDetails", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}

		return updateResult;
	}

	public int updateBankReferenceNumber(ArrayList<String> requestData) {

		String groupId = requestData.get(0) == null ? "" : requestData.get(0);
		String userId = requestData.get(1) == null ? "" : requestData.get(1);
		// String accessToken = requestData.get(2) == null ? "" : requestData.get(2);
		String transactionRefNumber = requestData.get(3) == null ? "" : requestData.get(3);
		String bankRefNumber = requestData.get(4) == null ? "" : requestData.get(4);

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		try {
			updQry.append(" UPDATE	Transactions  SET			");
			updQry.append("			bankRefNo			= ? ,	");
			updQry.append("			noOfAttempts		= noOfAttempts - 1	");
			updQry.append(" WHERE	sendgroupId			= ? 	");// 0
			updQry.append(" 	AND	senduserId			= ? 	");// 1
			updQry.append(" 	AND	LULUTRANSACTIONID 	= ? 	");// 3

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(bankRefNumber); // bankRefNo
			paramTypes.add(0);
			params.add(groupId); // sendgroupId
			paramTypes.add(0);
			params.add(userId); // senduserId
			paramTypes.add(0);
			params.add(transactionRefNumber); // transactionRefNumber
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);

		} catch (Throwable t) {
			Logger.log("Error in updateBankReferenceNumber", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}

		return updateResult;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Map<String, Object> getAccessToken(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = (requestData.get(1) == null || requestData.get(1).isEmpty()) ? "-7" : requestData.get(1);

		String apiName = "LULU_GET_ACCESS_TOKEN";
		String methodName = "getAccessToken";

		Map<String, Object> apiRespMap = new HashMap<>();

		try {
			// check if access token is already available for the user and is valid then return the same
			String userAccessToken = getAccessTokenFromDB(groupId, "LULU");

			Logger.log("Check for existing token ", callerFileName, logFileName, null, Logger.INFO, groupId);

			if (userAccessToken != null && !userAccessToken.isEmpty()) {
				apiRespMap.put("access_token", userAccessToken);
				apiRespMap.put("apiStatus", "S");
				apiRespMap.put("apiRespMsg", "SUCCESS");
				return apiRespMap;
			}

		} catch (Throwable t) {
			Logger.log("4003 Error in WISE_INTEGRATIONS getAccessToken()  ", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		}

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			@SuppressWarnings("unused")
			String scope = "", username = "", password = "", grant_type = "", client_id = "", client_secret = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {

				scope = propMap.get("scope") == null ? "" : propMap.get("scope");
				username = propMap.get("username") == null ? "" : propMap.get("username");
				password = propMap.get("password") == null ? "" : propMap.get("password");
				grant_type = propMap.get("grant_type") == null ? "" : propMap.get("grant_type");
				client_id = propMap.get("client_id") == null ? "" : propMap.get("client_id");
				client_secret = propMap.get("client_secret") == null ? "" : propMap.get("client_secret");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			api.setReqPropertyMap(reqPropertyMap);

			// set form-url-encoded request body data
			HashMap<String, String> urlEncodedBodyParamsMap = new HashMap<>();
			// urlEncodedBodyParamsMap.put("scope", scope);
			urlEncodedBodyParamsMap.put("username", username);
			urlEncodedBodyParamsMap.put("password", password);
			urlEncodedBodyParamsMap.put("grant_type", grant_type);
			urlEncodedBodyParamsMap.put("client_id", client_id);
			urlEncodedBodyParamsMap.put("client_secret", client_secret);
			api.setFormUrlEncodedRequestBodyData(urlEncodedBodyParamsMap);
			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("getStopFlag N ", callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("access_token")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							String accessToken = parsedResponse.getString("access_token");
							Long expiresIn = parsedResponse.getLong("expires_in");
							apiRespMap.put("access_token", accessToken);
							apiRespMap.put("token_type", parsedResponse.getString("token_type"));
							apiRespMap.put("scope", parsedResponse.getString("scope"));
							apiRespMap.put("expires_in", expiresIn);
							// apiRespMap.put("ext_expires_in", parsedResponse.getLong("ext_expires_in"));

							// new access token generated then save it for future use
							if (accessToken != null && !accessToken.isEmpty()) {
								try {
									ArrayList<String> updData = new ArrayList<>();
									updData.add(groupId);
									updData.add("LULU");
									updData.add(accessToken);
									updData.add(expiresIn + "");
									updData.add(userId);

									int updated = updateAccessTokenInDB(updData);

									Logger.log("New token updated in DB for user updateSenderAccessToken : " + updated, callerFileName, logFileName, null, Logger.INFO, groupId);
								} catch (Throwable t) {
									Logger.log("4003 Error in WISE_INTEGRATIONS getAccessToken()  ", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
								}
							}
						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);

		return apiRespMap;
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public String luluCustomerInfoIntegration(String groupId,String custUserId) 
	{
		String apiName	= "LULU_CUST_INFO";
		
		String res = "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		Logger.log( "luluCustomerInfoIntegration() After getting api integration deails for custUserId :"+custUserId, callerFileName, logFileName, null, Logger.INFO, api.getGroupId());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			String luluCustomerId = "";

			String readTimeOut = "", connectionTimeOut = "", authToken="", contentType = "", acceptVal = "", acceptEncodeVal = "", connVal = "";
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in LULU_CUST_INFO getApiPropDetails()  ", callerFileName,logFileName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			try
			{
				luluCustomerId = transIntCntrl.getLuluCustDetails(api.getGroupId(),custUserId);
			}
			catch(Throwable t)
			{	
				Logger.log( "luluCustomerInfoIntegration() 4003 Error in LULU_CUST_INFO getApiPropDetails()  ", callerFileName,logFileName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("luluCustomerInfoIntegration() PROPERTIES : " + propMap , callerFileName, logFileName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				contentType  = propMap.get("Content-Type") == null ? "" : propMap.get("Content-Type");
				acceptVal 	= propMap.get("Accept") == null ? "" : propMap.get("Accept");
				acceptEncodeVal = propMap.get("Accept-Encoding") == null ? "" : propMap.get("Accept-Encoding");
				connVal 	= propMap.get("Connection") == null ? "" : propMap.get("Connection");
			}
			else
			{
				Logger.log("LULU_CUST_INFO  Api  properties not found  for userId  :", callerFileName, logFileName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			Logger.log("luluCustomerInfoIntegration() AFTER SETTING connectionTimeOut & readTimeOut: " + connectionTimeOut+"::"+readTimeOut , callerFileName, logFileName, null, Logger.INFO,groupId);

			LuluIntegrationController controller = new LuluIntegrationController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(api.getGroupId());
			userData.add(custUserId);
			Map<String, Object> resultData = null;
			try 
			{
				resultData = controller.getAccessToken(userData);

				authToken = (String)resultData.get("access_token");
			} 
			catch (Throwable t)
			{
				Logger.log("luluCustomerInfoIntegration() ErroR while getting authtoken for LULU_CUST_INFO :", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", contentType);
			reqPropertyMap.put("Authorization", "Bearer "+ authToken);
			reqPropertyMap.put("Accept", acceptVal);
			reqPropertyMap.put("Accept-Encoding", acceptEncodeVal);
			reqPropertyMap.put("Connection",connVal);

			//reqPropertyMap.put("Authorization", "Bearer " + accessToken);

			Logger.log("luluCustomerInfoIntegration() After setting reqPropertyMap :"+reqPropertyMap, callerFileName, logFileName, null, Logger.INFO, groupId);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(luluCustomerId);	
			
			api.setReqValueList(reqValueList);

			Logger.log("luluCustomerInfoIntegration() After setting reqValueList :"+reqValueList, callerFileName, logFileName, null, Logger.INFO, groupId);
			
			api.setRequestBodyData();

			Logger.log("luluCustomerInfoIntegration() getApiUrl() :" + api.getApiUrl(), callerFileName, logFileName, null, Logger.INFO,groupId);
			Logger.log("luluCustomerInfoIntegration() getRequestBody() :" + api.getRequestBody(), callerFileName, logFileName, null, Logger.INFO,groupId);
			Logger.log("luluCustomerInfoIntegration() getRequestBodyEncrypted() :" + api.getRequestBodyEncrypted(), callerFileName, logFileName, null, Logger.INFO,groupId);
			
			Logger.log("luluCustomerInfoIntegration() before executeApi() :" + api.toString(), callerFileName, logFileName, null, Logger.INFO,groupId);
				
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , callerFileName, logFileName, null, Logger.INFO,groupId);	
			}
			
			String apiRespMsg = "FAIL", apiStatus = "F", sendNationality = "";
			Map<String, Object> apiRespMap = new HashMap<>();
					
			Logger.log("luluCustomerInfoIntegration() after executeApi() res:" + res, callerFileName, logFileName, null, Logger.INFO,groupId);
			
			// parse the response
			JSONObject parsedResponse = null;
			if (null != res && !"".equals(res)) {
				try {
					parsedResponse = new JSONObject(res);
					JSONArray dataJArry = null;
					ArrayList dataAlList = new ArrayList();
					
					Logger.log("luluCustomerInfoIntegration() parsedResponse :" + parsedResponse, callerFileName, logFileName, null, Logger.INFO,groupId);

					if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
						apiRespMsg = "SUCCESS";
						apiStatus = "S";

						JSONObject data = parsedResponse.getJSONObject("data");
						
						Logger.log("luluCustomerInfoIntegration() data :" + data, callerFileName, logFileName, null, Logger.INFO,groupId);
						
						apiRespMap.put("statusCode", parsedResponse.getInt("statusCode") + "");
						apiRespMap.put("status", parsedResponse.getString("status"));
						//apiRespMap.put("data", data.toString());
						
						if (data.has("nationality"))
						{
							apiRespMap.put("nationality", data.getString("nationality"));
							sendNationality = data.getString("nationality");
						}
						
						Logger.log("luluCustomerInfoIntegration() sendNationality :" + sendNationality, callerFileName, logFileName, null, Logger.INFO,groupId);
						
						java.util.ArrayList alDocDtls = new java.util.ArrayList();
						java.util.ArrayList alDocMst = new java.util.ArrayList();

						dataJArry = (JSONArray) data.get("id_details");
						

						Logger.log("luluCustomerInfoIntegration() dataJArry.length() :" + dataJArry.length(), callerFileName, logFileName, null, Logger.INFO,groupId);
						
						
						if(dataJArry != null && dataJArry.length() >0 )
						{	
							for (int i = 0; i < dataJArry.length(); i++) {
									
									JSONObject object = dataJArry.getJSONObject(i);
									alDocDtls = new java.util.ArrayList();
									
									
									
								if ((object.getLong("id_type") + "").equals("4")) {
									
									alDocDtls.add(object.getString("id_number"));

									// if(object.get("issued_on") == null)
									//// alDocDtls.add("1900-01-01");
									// else if(object.get("issued_on") != null)
									// alDocDtls.add(object.getString("issued_on"));

									try {
										Logger.log(
												"luluCustomerInfoIntegration() object.toString()" + object.toString(),
												"API_TransFastIntegrations.java", logFileName, null, Logger.INFO,
												groupId);

										 if(object.get("issued_on") == null)
												alDocDtls.add("1900-01-01");
										 else if(object.get("issued_on") != null)
												alDocDtls.add(object.getString("issued_on"));


										/*String issuedOn = object.getString("issued_on");

										if (issuedOn == null || issuedOn.isEmpty()) {
											issuedOn = object.get("issued_on") + "";
											
											Logger.log("luluCustomerInfoIntegration() issued_on using object.get",
													callerFileName, logFileName, null, Logger.INFO,
													groupId);
										}

										alDocDtls.add(issuedOn);*/
										
										//Logger.log("luluCustomerInfoIntegration() issuedOn : " + issuedOn,												callerFileName, logFileName, null, Logger.INFO, 												groupId);

									} catch (Exception e) {
										alDocDtls.add("1900-01-01");
										Logger.log("luluCustomerInfoIntegration() error in getting issues on",
												callerFileName, logFileName, e, Logger.CRITICAL,
												groupId);
									}

									alDocDtls.add(object.getString("date_of_expiry"));
									alDocDtls.add(object.getString("issued_country"));

									if (object.getString("issued_by") != null
											&& !"".equals(object.getString("issued_by")))
										alDocDtls.add(object.getString("issued_by"));
									else
										alDocDtls.add("NA");

									alDocDtls.add(object.getBoolean("active_status") + "");

									try {
										alDocDtls.add(Integer.parseInt(object.getLong("id_type") + ""));
										Logger.log(
												"luluCustomerInfoIntegration() issued on  :"
														+ (object.get("issued_on")).getClass(),
												callerFileName, logFileName, null, Logger.INFO,
												groupId);
										Logger.log(
												"luluCustomerInfoIntegration() issued on  :"
														+ object.getString("issued_on"),
												callerFileName, logFileName, null, Logger.INFO,
												groupId);

									} catch (Exception e) {
										Logger.log("luluCustomerInfoIntegration() error in getting issues on",
												callerFileName, logFileName, e, Logger.CRITICAL,
												groupId);
									}

									alDocMst.add(alDocDtls);
								}
							}
							apiRespMap.put("idDetails", alDocMst);
							
							dataAlList.add(groupId); //0
							dataAlList.add(custUserId); //1
							dataAlList.add(sendNationality); //2
							dataAlList.add("-7"); //3
							dataAlList.add("7"); //4
							dataAlList.add(alDocMst);//5
							dataAlList.add(luluCustomerId); //6
							

							Logger.log("luluCustomerInfoIntegration() before calling the method - updateSenderNatioanlity_IDDetails() dataAlList :" + dataAlList,callerFileName, logFileName, null, Logger.INFO,groupId);
							
							
						}
						else
							apiRespMap.put("idDetails", null);
						
						try
						{
							int updateREsult = updateSenderNatioanlity_IDDetails(dataAlList);
						}
						catch(Exception e)
						{
							Logger.log("Error while updating updateSenderNatioanlity_IDDetails : dataAlList - "+dataAlList, callerFileName, logFileName, e, Logger.CRITICAL, groupId);
						}

					} else {
						apiStatus = "F";
						apiRespMsg = "FAIL";

						if (parsedResponse.has("error"))
							apiRespMap.put("error", parsedResponse.getString("error"));
						if (parsedResponse.has("error_code"))
							apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
						if (parsedResponse.has("error_description"))
							apiRespMap.put("error_description", parsedResponse.getString("error_description"));
						if (parsedResponse.has("status_code"))
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
						if (parsedResponse.has("message"))
							apiRespMap.put("message", parsedResponse.getString("message"));

						// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
						// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
		}	
		
		return res;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Map<String, Object> getCodes(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "LULU_GET_CODES";
		String methodName = "getCodes";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("GET");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("getStopFlag N ", callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONObject data = parsedResponse.getJSONObject("data");
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);

		return apiRespMap;
	}

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> onBoarding(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "LULU_ONBOARDING";
		String methodName = "onBoarding";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestData.get(3)); // getSalutation
			reqValueList.add(requestData.get(4)); // getFirstName
			reqValueList.add(requestData.get(5)); // getMiddleName
			reqValueList.add(requestData.get(6)); // getLastName
			reqValueList.add(requestData.get(7)); // getNationality

			reqValueList.add(requestData.get(8)); // getDateOfBirth

			reqValueList.add(requestData.get(9)); // getCountryOfBirth
			reqValueList.add(requestData.get(10)); // getVisaTypeCode
			reqValueList.add(requestData.get(11)); // getGender
			reqValueList.add(requestData.get(12)); // getMobileNumber
			reqValueList.add(requestData.get(13)); // getEmail
			reqValueList.add(requestData.get(14)); // getProfessionCode
			reqValueList.add(requestData.get(15)); // getCountryCode
			reqValueList.add(requestData.get(16)); // getCountryOfResidence
			reqValueList.add(requestData.get(17)); // getIdCode
			reqValueList.add(requestData.get(18)); // getId
			reqValueList.add(requestData.get(19)); // getIssuedCountryCode
			// for first address type
			// reqValueList.add(requestData.get(20)); // getAddressType - PERMANENT
			reqValueList.add(requestData.get(21)); // getBuildingNumber
			reqValueList.add(requestData.get(22)); // getStreetName
			reqValueList.add(requestData.get(23)); // getAddressLine
			reqValueList.add(requestData.get(24)); // getAddressCountryCode
			reqValueList.add(requestData.get(25)); // getCountrySubdivision
			reqValueList.add(requestData.get(26)); // getTownName
			reqValueList.add(requestData.get(27)); // getPostCode
			// for second address type
			// reqValueList.add(requestData.get(28)); // getAddressType2 - PRESENT
			reqValueList.add(requestData.get(29)); // getBuildingNumber2
			reqValueList.add(requestData.get(30)); // getStreetName2
			reqValueList.add(requestData.get(31)); // getAddressLine2
			reqValueList.add(requestData.get(32)); // getAddressCountryCode2
			reqValueList.add(requestData.get(33)); // getCountrySubdivision2
			reqValueList.add(requestData.get(34)); // getTownName2
			reqValueList.add(requestData.get(35)); // getPostCode2

			reqValueList.add(requestData.get(36)); // getAnnualIncomeRangeId
			reqValueList.add(requestData.get(37)); // getEmployerName
			reqValueList.add(requestData.get(38)); // getIncomeType
			reqValueList.add(requestData.get(39)); // getTxVolMonth
			reqValueList.add(requestData.get(40)); // getTxnCountMonth

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONObject data = parsedResponse.getJSONObject("data");
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

							// data for front-end
							if (data.has("customer_number"))
								apiRespMap.put("customer_number", data.getString("customer_number"));
							if (data.has("customer_status"))
								apiRespMap.put("customer_status", data.getString("customer_status"));

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Map<String, Object> getServiceCorridor(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "LULU_GET_SERVICE_CORRIDOR";
		String methodName = "getServiceCorridor";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("GET");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("getStopFlag N ", callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONArray data = parsedResponse.getJSONArray("data");
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

							// data for front-end
							for (int i = 0; i < data.length(); i++) {
								JSONObject coridor = data.getJSONObject(i);
								if (coridor.get("sending_country_code").equals("AE") && coridor.get("receiving_country_code").equals("IN") && coridor.get("receiving_mode").equals("BANK")) {
									apiRespMap.put("service_corridor", coridor.toString());
									break;
								}
							}

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);

		return apiRespMap;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Map<String, Object> getRates(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "LULU_GET_RATES";
		String methodName = "getRates";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("GET");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("getStopFlag N ", callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONObject data = parsedResponse.getJSONObject("data");
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);

		return apiRespMap;
	}

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> getMasterBanks(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "", recvCountryCode = "", receivingMode = "";
		String userAgent = "", acceptVal = "", acceptEncodeVal = "", acceptLang = "", connVal = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);
		recvCountryCode = requestData.get(3) == null ? "" : requestData.get(3);
		receivingMode = requestData.get(4) == null ? "" : requestData.get(4);

		String apiName = "LULU_MASTER_BANKS";
		String methodName = "getMasterBanks";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			
			if (null != propMap && propMap.size() > 0) {
				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				
				userAgent 	= propMap.get("User-Agent") == null ? "" : propMap.get("User-Agent");
				acceptVal 	= propMap.get("Accept") == null ? "" : propMap.get("Accept");
				acceptEncodeVal = propMap.get("Accept-Encoding") == null ? "" : propMap.get("Accept-Encoding");
				acceptLang 	= propMap.get("Accept-Language") == null ? "" : propMap.get("Accept-Language");
				connVal 	= propMap.get("Connection") == null ? "" : propMap.get("Connection");

				if (recvCountryCode.isEmpty())
					recvCountryCode = propMap.get("receiving_country_code") == null ? "" : propMap.get("receiving_country_code");

				if (receivingMode.isEmpty())
					receivingMode = propMap.get("receiving_mode") == null ? "" : propMap.get("receiving_mode");

			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);
			
			reqPropertyMap.put("User-Agent", userAgent);
			reqPropertyMap.put("Accept", acceptVal);
			reqPropertyMap.put("Accept-Encoding", acceptEncodeVal);
			reqPropertyMap.put("Accept-Language", acceptLang);
			reqPropertyMap.put("Connection", connVal);			

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(recvCountryCode); // recvCountryCode
			//reqValueList.add(receivingMode);// receivingMode

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONArray data = parsedResponse.getJSONArray("data");
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> getMasterBranches(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "", recvCountryCode = "", bankId = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);
		bankId = requestData.get(3) == null ? "" : requestData.get(3);
		recvCountryCode = requestData.get(4) == null ? "" : requestData.get(4);

		String apiName = "LULU_MASTER_BRANCHES";
		String methodName = "getMasterBranches";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");

				if (recvCountryCode.isEmpty())
					recvCountryCode = propMap.get("receiving_country_code") == null ? "" : propMap.get("receiving_country_code");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestData.get(3)); // bankId
			reqValueList.add(recvCountryCode);// recvCountryCode

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONArray data = parsedResponse.getJSONArray("data");
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> createTransaction(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "LULU_CREATE_TRANSACTION";
		String methodName = "createTransaction";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			// reqValueList.add(requestData.get(3));// getType -- SEND
			reqValueList.add(requestData.get(4));// getSourceOfIncome
			reqValueList.add(requestData.get(5));// getPurposeOfTxn
			// reqValueList.add(requestData.get(6));// getInstrument -- REMITTANCE
			reqValueList.add(requestData.get(7));// getMessage
			reqValueList.add(requestData.get(8));// getCustomerNumber
			reqValueList.add(requestData.get(9));// mobileNumber
			reqValueList.add(requestData.get(10));// getFirstName
			reqValueList.add(requestData.get(11));// getLastName
			reqValueList.add(requestData.get(12));// getDateOfBirth
			reqValueList.add(requestData.get(13));// getGender
			reqValueList.add(requestData.get(14));// getAddressType -- PRESENT
			reqValueList.add(requestData.get(15));// getAddressLine
			reqValueList.add(requestData.get(16));// getStreetName
			reqValueList.add(requestData.get(17));// getBuildingNumber
			reqValueList.add(requestData.get(18));// getPostCode
			reqValueList.add(requestData.get(19));// getTownName
			reqValueList.add(requestData.get(20));// getCountrySubdivision
			reqValueList.add(requestData.get(21));// getCountryCode
			reqValueList.add(requestData.get(22));// getNationality
			reqValueList.add(requestData.get(23));// getRelationCode
			reqValueList.add(requestData.get(24));// getAccountTypeCode
			reqValueList.add(requestData.get(25));// getAccountNumber
			reqValueList.add(requestData.get(26));// getRoutingCode
			reqValueList.add(requestData.get(27));// getQuoteId

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONObject data = parsedResponse.getJSONObject("data");
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

							// data for front-end
							apiRespMap.put("transaction_ref_number", data.getString("transaction_ref_number"));
							apiRespMap.put("transaction_date", data.getString("transaction_date"));
							apiRespMap.put("expires_at", data.getString("expires_at"));
							apiRespMap.put("expires_at_gmt", data.getString("expires_at_gmt"));
							apiRespMap.put("transaction_gmt_date", data.getString("transaction_gmt_date"));

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> createQuote(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";
		String sendingCountryCode = "", sendingCurrencyCode = "", receivingCountryCode = "", receivingCurrencyCode = "", sendingAmount = "", receivingMode = "", paymentMode = "", type = "", instrument = "", isReverse = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		sendingCountryCode = requestData.get(3) == null ? "" : requestData.get(3); // sendingCountryCode
		sendingCurrencyCode = requestData.get(4) == null ? "" : requestData.get(4);// sendingCurrencyCode
		receivingCountryCode = requestData.get(5) == null ? "" : requestData.get(5);// receivingCountryCode
		receivingCurrencyCode = requestData.get(6) == null ? "" : requestData.get(6);// receivingCurrencyCode
		receivingMode = requestData.get(7) == null ? "" : requestData.get(7);// receivingMode
		paymentMode = requestData.get(8) == null ? "" : requestData.get(8);// paymentMode
		type = requestData.get(9) == null ? "" : requestData.get(9);// type
		instrument = requestData.get(10) == null ? "" : requestData.get(10);// instrument
		isReverse = requestData.get(11) == null ? "" : requestData.get(11);// isReverse
		sendingAmount = requestData.get(12) == null ? "" : requestData.get(12);// sendingAmount

		String apiName = "LULU_CREATE_QUOTE";
		String methodName = "createQuote";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "", sendingAmountFieldName = "", receivingAmountFieldName = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");

				if (sendingCountryCode.isEmpty())
					sendingCountryCode = propMap.get("sending_country_code") == null ? "" : propMap.get("sending_country_code");

				if (sendingCurrencyCode.isEmpty())
					sendingCurrencyCode = propMap.get("sending_currency_code") == null ? "" : propMap.get("sending_currency_code");

				if (receivingCountryCode.isEmpty())
					receivingCountryCode = propMap.get("receiving_country_code") == null ? "" : propMap.get("receiving_country_code");

				if (receivingCurrencyCode.isEmpty())
					receivingCurrencyCode = propMap.get("receiving_currency_code") == null ? "" : propMap.get("receiving_currency_code");

				if (receivingMode.isEmpty())
					receivingMode = propMap.get("receiving_mode") == null ? "" : propMap.get("receiving_mode");

				if (paymentMode.isEmpty())
					paymentMode = propMap.get("payment_mode") == null ? "" : propMap.get("payment_mode");

				if (type.isEmpty())
					type = propMap.get("type") == null ? "" : propMap.get("type");

				if (instrument.isEmpty())
					instrument = propMap.get("instrument") == null ? "" : propMap.get("instrument");

				sendingAmountFieldName = propMap.get("sending_amount_field_name") == null ? "" : propMap.get("sending_amount_field_name");
				receivingAmountFieldName = propMap.get("receiving_amount_field_name") == null ? "" : propMap.get("receiving_amount_field_name");

			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(sendingCountryCode); // sendingCountryCode
			reqValueList.add(sendingCurrencyCode);// sendingCurrencyCode
			reqValueList.add(receivingCountryCode);// receivingCountryCode
			reqValueList.add(receivingCurrencyCode);// receivingCurrencyCode
			reqValueList.add(receivingMode);// receivingMode
			reqValueList.add(paymentMode);// payment_mode
			reqValueList.add(type);// type
			reqValueList.add(instrument);// instrument
			if (isReverse != null && !isReverse.isEmpty() && isReverse.equalsIgnoreCase("Y")) {
				reqValueList.add(receivingAmountFieldName);
			} else {
				reqValueList.add(sendingAmountFieldName);
			}
			reqValueList.add(sendingAmount);// sendingAmount

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONObject data = parsedResponse.getJSONObject("data");
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> confirmTransaction(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "LULU_CONFIRM_TRANSACTION";
		String methodName = "confirmTransaction";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestData.get(3)); // transactionRefNumber
			reqValueList.add(requestData.get(4)); // bankRefNumber

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONObject data = parsedResponse.getJSONObject("data");
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

							// save bankRefNo to DB
							updateBankReferenceNumber(requestData);

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> uaepassPresentation(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "LULU_UAE_PASS_PRESENTATION";
		String methodName = "uaepassPresentation";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestData.get(3)); // mobileNumber
			reqValueList.add(requestData.get(4)); // LuluCustomerNumber
			reqValueList.add(requestData.get(5)); // Email

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONObject data = parsedResponse.getJSONObject("data");
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("statusCode"))
								apiRespMap.put("status_code", parsedResponse.getInt("statusCode") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> lookup(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "LULU_LOOKUP";
		String methodName = "lookup";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestData.get(3)); // mobileNumber
			reqValueList.add(requestData.get(4)); // idCode
			reqValueList.add(requestData.get(5)); // Id

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONObject data = parsedResponse.getJSONObject("data");
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	public Map<String, Object> checkAvailablity(ArrayList<String> requestData) {

		String apiStatus = "F", apiRespMsg = "FAIL";

		String groupId = requestData.get(0) == null ? "" : requestData.get(0);
		// String userId = requestData.get(1) == null ? "" : requestData.get(1);
		String id = requestData.get(2) == null ? "" : requestData.get(2);

		Map<String, Object> apiRespMap = new HashMap<>();

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();

		StringBuffer selectRecordQry = new StringBuffer("SELECT luluCustomerNumber, UNIQUEIDENTIFIERVALUE FROM SENDER WHERE groupId = ? AND UNIQUEIDENTIFIERVALUE = ? AND luluCustomerNumber IS NOT NULL");

		params.add(groupId);
		paramTypes.add(0);

		params.add(id);
		paramTypes.add(0);

		try {
			ArrayList<String[]> recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);

			if (recordData != null && !recordData.isEmpty()) {
				// user exists
				apiStatus = "F";
				apiRespMsg = "FAIL";
			} else {
				// no user exists with this Emirates ID
				apiRespMsg = "SUCCESS";
				apiStatus = "S";
			}
		} catch (Throwable t) {
			Logger.log("Error in getAccessTokenFromDB", callerFileName, logFileName, t, Logger.CRITICAL);
			apiStatus = "F";
			apiRespMsg = "FAIL";
		}

		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);

		return apiRespMap;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Map<String, Object> enquireTransaction(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "LULU_ENQUIRE_TRANSACTION";
		String methodName = "enquireTransaction";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("GET");
			api.setPostQueryParamFlag(true);
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);
			api.setReqPropertyMap(reqPropertyMap);

			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), requestData.get(3))); // transactionRefNumber

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("getStopFlag N ", callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONObject data = parsedResponse.getJSONObject("data");
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

							// data for front-end
							if (data.has("state"))
								apiRespMap.put("state", data.getString("state"));
							if (data.has("sub_state"))
								apiRespMap.put("sub_state", data.getString("sub_state"));

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);

		return apiRespMap;
	}

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> requestEkyc(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "LULU_REQUEST_EKYC";
		String methodName = "requestEkyc";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", agentLocationId = "", ekycProvider = "", ecrn = "", readTimeOut = "", connectionTimeOut = "", ekyc_model = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
//				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
//				company = propMap.get("company") == null ? "" : propMap.get("company");
//				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
//				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				agentLocationId = propMap.get("agentLocationId") == null ? "" : propMap.get("agentLocationId");
				ekycProvider = propMap.get("ekycProvider") == null ? "" : propMap.get("ekycProvider");
				ecrn = propMap.get("ecrn") == null ? "" : propMap.get("ecrn");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				ekyc_model = propMap.get("ekyc_model") == null ? "" : propMap.get("ekyc_model");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
//			reqPropertyMap.put("sender", sender);
//			reqPropertyMap.put("channel", channel);
//			reqPropertyMap.put("company", company);
//			reqPropertyMap.put("branch", branch);
//			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(channel); // channel -0
			reqValueList.add(agentLocationId); // agentLocationId -1
			reqValueList.add(ekycProvider); // ekycProvider -2
			reqValueList.add(ecrn); // ecrn -3
			reqValueList.add(requestData.get(3)); // primaryMobileNumber -4
			reqValueList.add(requestData.get(4)); // emailId -5
			reqValueList.add(ekyc_model); // ekyc_model -6

			Logger.log(methodName + " :: reqValueList : " + reqValueList + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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
				JSONArray dataJArry = null;

				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONObject data = parsedResponse.getJSONObject("data");
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("statusCode"))
								apiRespMap.put("status_code", parsedResponse.getInt("statusCode") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("ekyc_request_id", data.getString("ekyc_request_id"));
							//apiRespMap.put("ekyc_portal_html", data.getJSONObject("ekyc_request_data").getString("ekyc_portal_html"));

							JSONObject ekyc_data = data.getJSONObject("ekyc_request_data");
							dataJArry = (JSONArray) ekyc_data.get("ekyc_portal_header");
							apiRespMap.put("ekyc_portal_html", dataJArry.toString());

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);
		// apiRespMap.put("apiResp", apiResp);

		return apiRespMap;
	}

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> lookupV2(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "LULU_LOOKUP_V2";
		String methodName = "lookupV2";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String ocpApiKey = "", idType = "", readTimeOut = "", connectionTimeOut = ""; // sender = "", channel = "", company = "", branch = "",

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
//				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
//				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
//				company = propMap.get("company") == null ? "" : propMap.get("company");
//				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				idType = propMap.get("idType") == null ? "" : propMap.get("idType");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
//			reqPropertyMap.put("sender", sender);
//			reqPropertyMap.put("channel", channel);
//			reqPropertyMap.put("company", company);
//			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestData.get(3)); // IdNumber
			reqValueList.add(requestData.get(4) != null && !requestData.get(4).isEmpty() ? requestData.get(4) : idType); // IdType

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONObject data = parsedResponse.getJSONObject("data");
							apiRespMap.put("statusCode", parsedResponse.getInt("statusCode") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("errorCode"))
								apiRespMap.put("errorCode", parsedResponse.getInt("errorCode") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("statusCode"))
								apiRespMap.put("statusCode", parsedResponse.getInt("statusCode") + "");
							if (parsedResponse.has("message"))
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> onBoardingV2(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "LULU_ONBOARDING_V2";
		String methodName = "onBoardingV2";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", agentLocationId = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
//				sender = propMap.get("sender") == null ? "" : propMap.get("sender");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
//				company = propMap.get("company") == null ? "" : propMap.get("company");
				branch = propMap.get("branch") == null ? "" : propMap.get("branch");
				agentLocationId = propMap.get("agentLocationId") == null ? "" : propMap.get("agentLocationId");
//				ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
//			reqPropertyMap.put("sender", sender);
//			reqPropertyMap.put("channel", channel);
//			reqPropertyMap.put("company", company);
//			reqPropertyMap.put("branch", branch);
//			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);

			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestData.get(3)); // getSalutation
			reqValueList.add(requestData.get(4)); // getFirstName
			reqValueList.add(requestData.get(5)); // getMiddleName
			reqValueList.add(requestData.get(6)); // getLastName
			reqValueList.add(requestData.get(7)); // getNationality

			reqValueList.add(requestData.get(8)); // getDateOfBirth -5

			reqValueList.add(requestData.get(9)); // getCountryOfBirth
			reqValueList.add(requestData.get(10)); // getVisaTypeCode
			String gender = requestData.get(11).trim();
			if (gender.equalsIgnoreCase("M")) {
				reqValueList.add("Male"); // getGender
			} else if (gender.equalsIgnoreCase("F")) {
				reqValueList.add("Female"); // getGender
			} else {
				reqValueList.add("Other"); // getGender
			}
			
			reqValueList.add(requestData.get(12)); // getMobileNumber
			reqValueList.add(requestData.get(13)); // getEmail -10
			reqValueList.add(requestData.get(14)); // getProfessionCode
			reqValueList.add(requestData.get(15)); // getCountryCode
			reqValueList.add(requestData.get(16)); // getCountryOfResidence
			reqValueList.add(requestData.get(17)); // getIdCode
			reqValueList.add(requestData.get(18)); // getId - 15
			reqValueList.add(requestData.get(19)); // getIssuedCountryCode
			// for first address type
			// reqValueList.add(requestData.get(20)); // getAddressType - PERMANENT
			reqValueList.add(requestData.get(21)); // getBuildingNumber
			reqValueList.add(requestData.get(22)); // getStreetName
			reqValueList.add(requestData.get(23)); // getAddressLine
			reqValueList.add(requestData.get(24)); // getAddressCountryCode - 20
			reqValueList.add(requestData.get(25)); // getCountrySubdivision
			reqValueList.add(requestData.get(26)); // getTownName
			reqValueList.add(requestData.get(27)); // getPostCode
			// for second address type
			// reqValueList.add(requestData.get(28)); // getAddressType2 - PRESENT
			reqValueList.add(requestData.get(29)); // getBuildingNumber2
			reqValueList.add(requestData.get(30)); // getStreetName2 -25
			reqValueList.add(requestData.get(31)); // getAddressLine2
			reqValueList.add(requestData.get(32)); // getAddressCountryCode2
			reqValueList.add(requestData.get(33)); // getCountrySubdivision2
			reqValueList.add(requestData.get(34)); // getTownName2
			reqValueList.add(requestData.get(35)); // getPostCode2 -30

			reqValueList.add(requestData.get(36)); // getAnnualIncomeRangeId-31
			reqValueList.add(requestData.get(37)); // getEmployerName-32
			reqValueList.add(requestData.get(38)); // getIncomeType-33
			reqValueList.add(requestData.get(39)); // getTxVolMonth-34
			reqValueList.add(requestData.get(40)); // getTxnCountMonth -35
			
			reqValueList.add(channel); // channel -36
			reqValueList.add(agentLocationId); // agentLocationId -37
			reqValueList.add(requestData.get(41)); // occupationId -38

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + " :\nrequestData.get(41) :"+requestData.get(41)+"\nreqValueList :" + reqValueList, callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							JSONObject data = parsedResponse.getJSONObject("data");
							try {
								apiRespMap.put("status_code", parsedResponse.getString("status_code") );
							}catch(Exception e) {
								Logger.log("JSON data exception for status_code : " + parsedResponse, callerFileName, logFileName, e, Logger.INFO, groupId);
							}
							
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", data.toString());

							// data for front-end
							if (data.has("aml_scan_status"))
								apiRespMap.put("aml_scan_status", data.getString("aml_scan_status"));
							if (data.has("ecrn"))
								apiRespMap.put("ecrn", data.getString("ecrn"));
							if (data.has("customer_status"))
								apiRespMap.put("customer_status", data.getString("customer_status"));

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code")) {
								try {
									apiRespMap.put("status_code", parsedResponse.getString("status_code"));
								} catch (Exception e) {
									Logger.log("JSON data exception for status_code : " + parsedResponse, callerFileName, logFileName, e, Logger.INFO, groupId);
								}
							}
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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
	
	@SuppressWarnings("rawtypes")
	public int updateSenderNatioanlity_IDDetails(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		
		int updateResult = -1;
		
		String groupId = (String) data.get(0); //groupid
		String userId = (String) data.get(1); //userid
		String nationality = (String) data.get(2); //nationality
		String updatedBy = (String) data.get(3); //updatedBy
		String updatedUlId = (String) data.get(4); //updatedBy
		ArrayList alDocDtls = (ArrayList) data.get(5); //Id Details
		String luluCustomerId = (String) data.get(6); //luluCustomerId
		
				
		//Code to update sender nationality - START

		try {
			updQry.append(" UPDATE	SENDER SET			");
			updQry.append("			nationality			= ? ,		");// 0
			updQry.append("			updatedBy			= ? ,		");// 1
			updQry.append("			updatedUlId			= ?	,		");// 2
			updQry.append("			updatedDate			=" + Constants.currentdatetime);
			updQry.append(" WHERE	groupId				= ? 		");// 3
			updQry.append(" 	AND	userId				= ? 	    ");// 4

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(nationality);// nationality
			paramTypes.add(0);
			params.add(updatedBy);// updatedBy
			paramTypes.add(0);
			params.add(updatedUlId);// updatedUlId
			paramTypes.add(0);
			params.add(groupId);// groupId
			paramTypes.add(0);
			params.add(userId);// userId
			paramTypes.add(0);

			try {
				Logger.log("in updateSenderNatioanlity_IDDetails() updQry : "+updQry+" :: params :"+params+" :: paramTypes :"+paramTypes, callerFileName, logFileName, null, Logger.INFO, groupId);
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateSenderNatioanlity_IDDetails() in executing sender details 0:", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateSenderNatioanlity_IDDetails in executing sender details 1:", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}
		
		Logger.log("updateSenderNatioanlity_IDDetails after sender table update :"+updateResult, callerFileName, logFileName, null, Logger.INFO, groupId);
		
		//CODE to UPDATE sender id details - START
		if(updateResult > 0)
		{		
			try
			{
				Logger.log("updateSenderNatioanlity_IDDetails alDocDtls :"+alDocDtls, callerFileName, logFileName, null, Logger.INFO, groupId);
				
				ArrayList alDocInnsertDtls = null;
				String docNum = "";
				StringBuffer strSelQry = new StringBuffer();
				StringBuffer insQry		= new StringBuffer();
				ArrayList recordData 			= new ArrayList();
				boolean isIdDtksPresent 					= false;
				
				for(int x=0; x < alDocDtls.size(); x++)
				{
					params = new ArrayList<>();
					paramTypes = new ArrayList<>();

					alDocInnsertDtls = (ArrayList) alDocDtls.get(x);
					
					Logger.log("updateSenderNatioanlity_IDDetails x :"+x+" :alDocInnsertDtls :"+alDocInnsertDtls, callerFileName, logFileName, null, Logger.INFO, groupId);

					Logger.log("updateSenderNatioanlity_IDDetails groupId :"+groupId+" :userId :"+userId+" :: (String)alDocInnsertDtls.get(0) :"+(String)alDocInnsertDtls.get(0), callerFileName, logFileName, null, Logger.INFO, groupId);
					
					StringBuffer selectRecordQry = new StringBuffer("SELECT groupId FROM LULUCUSTOMERDETAILS WHERE groupId = ? and sendUserId = ? and idNumber = ? ");    

					params.add(groupId.toUpperCase());
					paramTypes.add(0);
					params.add(userId);
					paramTypes.add(0);
					params.add((String)alDocInnsertDtls.get(0));
					paramTypes.add(0);

					try
					{
						Logger.log("updateSenderNatioanlity_IDDetails selectRecordQry :"+selectRecordQry+" :params :"+params+" :: paramTypes :"+paramTypes, callerFileName, logFileName, null, Logger.INFO, groupId);

						recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
						
						Logger.log("updateSenderNatioanlity_IDDetails recordData :"+recordData, callerFileName, logFileName, null, Logger.INFO, groupId);

						if(recordData != null && recordData.size() > 0)
						{	
							isIdDtksPresent = true;
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in isUserExists", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						recordData = null;
					}
					finally
					{
						params          = null;
						paramTypes      = null;
						recordData      = null;
						selectRecordQry = null;
					}

					Logger.log("updateSenderNatioanlity_IDDetails isIdDtksPresent :"+isIdDtksPresent, callerFileName, logFileName, null, Logger.INFO, groupId);
					
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					updQry		= new StringBuffer();

					//Logger.log("isIdDtksPresent : "+isIdDtksPresent, "RGUser.java", "User", null, Logger.INFO);
					
					if(isIdDtksPresent) //if data is already present
					{		
						Logger.log("updateSenderNatioanlity_IDDetails in if", callerFileName, logFileName, null, Logger.INFO, groupId);

						updQry.append(" UPDATE LULUCUSTOMERDETAILS SET		");						
						updQry.append("		issueCountry 	= ?,			");
						updQry.append("		issueBy			= ?,			");
						//updQry.append("		issueDate		= ?,			");
						updQry.append("		expiryDate		= ?,			");
						updQry.append("		activeStatus	= ?,			");
						updQry.append("		updatedBy		= ?,		");
						updQry.append("		updatedUlId		= ?,		");
						updQry.append("		updatedDate	= " + Constants.currentdatetime + "			");
						updQry.append("	WHERE 							");
						updQry.append("		groupId				= ?		");
						updQry.append("	AND	sendUserId			= ?		");
						updQry.append("	AND	idNumber			= ?		");
						
						Logger.log("updateSenderNatioanlity_IDDetails updQry.toString() :"+updQry.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		
		
						params.add((String)alDocInnsertDtls.get(3));//issueCountry
						paramTypes.add(0);
						params.add((String)alDocInnsertDtls.get(4));//issueBy
						paramTypes.add(0);
						//params.add((String)alDocInnsertDtls.get(1));//issueDate
						//paramTypes.add(0);
						params.add((String)alDocInnsertDtls.get(2));//expirydate
						paramTypes.add(0);
						params.add((String)alDocInnsertDtls.get(5));//activeStatus
						paramTypes.add(0);
						params.add(updatedBy);//updatedBy
						paramTypes.add(0);
						params.add(updatedUlId);//updatedUlId
						paramTypes.add(0);
						params.add(groupId);//groupId
						paramTypes.add(0);
						params.add(userId);//userId
						paramTypes.add(0);
						params.add((String)alDocInnsertDtls.get(0));//docidnumber
						paramTypes.add(0);
					}				
					else
					{
						//Data is not exist so insert
					
						updQry.append(" INSERT INTO LULUCUSTOMERDETAILS	");
						updQry.append(" (    					");
						updQry.append(" 	groupId,    		");
						updQry.append(" 	sendUserId,    		");
						updQry.append(" 	luluCustomerId,		");
						updQry.append(" 	idType,				");
						updQry.append(" 	idNumber,    		");
						updQry.append(" 	issueCountry,    	");
						updQry.append(" 	issueBy,    		");
						updQry.append(" 	issueDate,    		");
						updQry.append(" 	expiryDate,    		");
						updQry.append(" 	activeStatus,   	");
						updQry.append(" 	createdBy,    		");
						updQry.append(" 	createdUlId, createdDate   		");
						updQry.append(" ) VALUES (  ");
						updQry.append(" 	?    ");//groupId-0
						updQry.append(" 	,?    ");//sendUserId-1
						updQry.append(" 	,?    ");//luluCustomerId-2
						updQry.append(" 	,?    ");///idType-3
						updQry.append(" 	,?    ");//idNumber-4
						updQry.append(" 	,?    ");//issueCountry-5
						updQry.append(" 	,?    ");//issueBy-6
						updQry.append(" 	,?    ");//issueDate-7
						updQry.append(" 	,?    ");//expiryDate-8
						updQry.append(" 	,?    ");//activeStatus-9
						updQry.append(" 	,?    ");//createdBy
						updQry.append(" 	,?    ");//createdUlId
						updQry.append(" 	," + Constants.currentdatetime + "    ");
						updQry.append(" )	     ");


						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
					
						params.add(groupId);
						paramTypes.add(0);
						params.add(userId);
						paramTypes.add(0);
						params.add(luluCustomerId); //luluCustomerId
						paramTypes.add(0);
						params.add((int)alDocInnsertDtls.get(6));//idType
						paramTypes.add(1);
						params.add((String)alDocInnsertDtls.get(0));//idNumber
						paramTypes.add(0);
						params.add((String)alDocInnsertDtls.get(3));//issueCountry
						paramTypes.add(0);
						params.add((String)alDocInnsertDtls.get(4));//issueBy
						paramTypes.add(0);
						params.add((String)alDocInnsertDtls.get(1));//issueDate
						paramTypes.add(0);
						params.add((String)alDocInnsertDtls.get(2));//expiryDate
						paramTypes.add(0);
						params.add((String)alDocInnsertDtls.get(5));//activeStatus
						paramTypes.add(0);
						params.add(updatedBy);//createdBy
						paramTypes.add(0);
						params.add(updatedUlId);//createdUlId
						paramTypes.add(0);
					}
	
					try 
					{
						Logger.log("Error in updateSenderNatioanlity_IDDetails quries :"+updQry +"\nparamsList :"+params+"\nparamTypesList :"+paramTypes, callerFileName, logFileName, null, Logger.INFO);
						updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
					}
					catch (Throwable t) 
					{
						Logger.log("Error in updateSenderNatioanlity_IDDetails in executing multiple documents0 :", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						updateResult = -1;
					}
					finally
					{
						updQry 			= null;
						params 			= null;
						paramTypes 		= null;
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateSenderNatioanlity_IDDetails in executing multiple documents1 :", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
			finally
			{
				updQry 			= null;
				params 			= null;
				paramTypes 		= null;
			}
		}

		return updateResult;
	}
	
	@SuppressWarnings("rawtypes")
	public int insertUpdateLuluTxnDetails(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		
		int updateResult = -1;
		
		String groupId = (String) data.get(0); //groupid
		String userId = (String) data.get(1); //userid
		String luluTxnRefNo = (String) data.get(2); //LuluTxnRefno
		
		String commission = (String) data.get(3); //commission
		String tax = (String) data.get(4); //tax
		String updatedBy = (String) data.get(5); //userid
		
		Logger.log("insertUpdateLuluTxnDetails() after sender table data :"+data, callerFileName, logFileName, null, Logger.INFO, groupId);
		
		//CODE to UPDATE sender id details - START
				
			try
			{
				//Logger.log("updateSenderNatioanlity_IDDetails alDocDtls :"+alDocDtls, callerFileName, logFileName, null, Logger.INFO, groupId);
				
				String docNum = "";
				StringBuffer strSelQry = new StringBuffer();
				StringBuffer insQry		= new StringBuffer();
				ArrayList recordData 			= new ArrayList();
				boolean isIdDtksPresent 					= false;
				StringBuffer selectRecordQry = new StringBuffer("SELECT lulutransactionid  FROM luluTxnDetails  WHERE groupId = ? and sendUserId = ? and lulutransactionid  = ? ");    

				params.add(groupId.toUpperCase());
				paramTypes.add(0);
				params.add(userId);
				paramTypes.add(0);
				params.add(luluTxnRefNo);
				paramTypes.add(0);

				try
				{
					Logger.log("insertUpdateLuluTxnDetails() selectRecordQry : "+selectRecordQry.toString()+" params :"+params, callerFileName, logFileName, null, Logger.INFO, groupId);
					recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		

					if(recordData != null && recordData.size() > 0)
					{	
						isIdDtksPresent = true;
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in isUserExists", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					recordData = null;
				}
				finally
				{
					params          = null;
					paramTypes      = null;
					recordData      = null;
					selectRecordQry = null;
				}
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				updQry		= new StringBuffer();
				
				if(isIdDtksPresent) //if data is already present
				{		
					updQry.append(" UPDATE luluTxnDetails SET		");						
					updQry.append("		commission  	= ?,			");
					updQry.append("		tax 			= ?,			");
					updQry.append("		updatedBy		= ?,		");
					updQry.append("		updatedDate	= " + Constants.currentdatetime + "			");
					updQry.append("	WHERE 							");
					updQry.append("		groupId				= ?		");
					updQry.append("	AND	sendUserId			= ?		");
					updQry.append("	AND	lulutransactionid			= ?		");
					
					Logger.log("insertUpdateLuluTxnDetails() updQry.toString() :"+updQry.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
	
	
					params.add(commission);//commission
					paramTypes.add(0);
					params.add(tax);//tax
					paramTypes.add(0);					
					params.add(updatedBy);//updatedBy
					paramTypes.add(0);
					params.add(groupId.toUpperCase());
					paramTypes.add(0);
					params.add(userId);
					paramTypes.add(0);
					params.add(luluTxnRefNo);
					paramTypes.add(0);
				}				
				else
				{
					//Data is not exist so insert
					
					updQry.append(" INSERT INTO luluTxnDetails	");
					updQry.append(" (    					");
					updQry.append(" 	groupId,    		");
					updQry.append(" 	sendUserId,    		");
					updQry.append(" 	lulutransactionid,	");
					updQry.append(" 	commission,			");
					updQry.append(" 	tax,    			");
					updQry.append(" 	createdBy,    		");
					updQry.append(" 	createdDate   		");
					updQry.append(" ) VALUES (  ");
					updQry.append(" 	?    ");//groupId-0
					updQry.append(" 	,?    ");//sendUserId-1
					updQry.append(" 	,?    ");//lulutransactionid-2
					updQry.append(" 	,?    ");///commission-3
					updQry.append(" 	,?    ");//tax-4
					updQry.append(" 	,?    ");//createdBy-5
					updQry.append(" 	," + Constants.currentdatetime + "    ");
					updQry.append(" )	     ");


					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add(groupId);
					paramTypes.add(0);
					params.add(userId);
					paramTypes.add(0);
					params.add(luluTxnRefNo); //luluCustomerId
					paramTypes.add(0);
					params.add(commission);//idType
					paramTypes.add(0);
					params.add(tax);//idNumber
					paramTypes.add(0);
					params.add(updatedBy);//issueCountry
					paramTypes.add(0);
				}
	
				try 
				{
					Logger.log("in insertUpdateLuluTxnDetails() quries :"+updQry +"\nparamsList :"+params+"\nparamTypesList :"+paramTypes, callerFileName, logFileName, null, Logger.INFO);
					updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in insertUpdateLuluTxnDetails() in executing multiple documents0 :", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					updateResult = -1;
				}
				finally
				{
					updQry 			= null;
					params 			= null;
					paramTypes 		= null;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertUpdateLuluTxnDetails() in executing multiple documents1 :", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
			finally
			{
				updQry 			= null;
				params 			= null;
				paramTypes 		= null;
			}
		return updateResult;
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Map<String, Object> getLuluAPIDetails(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL" , apiName = "", txnRefNo = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);
		txnRefNo = requestData.get(3) == null ? "" : requestData.get(3); 
		
		Logger.log("iN getLuluAPIDetails() " + requestData, callerFileName, logFileName, null, Logger.INFO, groupId);
		
		String methodName = "getLuluAPIDetails";
		apiName = "LULU_TXN_RECEIPT";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		//api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), requestData.get(3))); // transactionRefNumber
		
		Logger.log("iN getLuluAPIDetails() getIntgCallFlag - " + api.getIntgCallFlag(), callerFileName, logFileName, null, Logger.INFO, groupId);

		if ("Y".equals(api.getIntgCallFlag())) {
			String sender = "", channel = "", company = "", branch = "", ocpApiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("iN getLuluAPIDetails() propMap - " + propMap, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (null != propMap && propMap.size() > 0) {
				String apiHeader = "";
				
				 /*for (Map.Entry<String, String> entry : propMap.entrySet()) {
			            String key = entry.getKey();
			            String value = entry.getValue();
			            
			            if("".equals(apiHeader))
			            	apiHeader = key + "=" + value;
			            else
			            	apiHeader = apiHeader +","+ key + "=" + value;


			        }
				 apiRespMap.put("header", apiHeader);*/

					sender = propMap.get("sender") == null ? "" : propMap.get("sender");
					channel = propMap.get("channel") == null ? "" : propMap.get("channel");
					company = propMap.get("company") == null ? "" : propMap.get("company");
					branch = propMap.get("branch") == null ? "" : propMap.get("branch");
					ocpApiKey = propMap.get("ocpApiKey") == null ? "" : propMap.get("ocpApiKey");

					readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");

				} else {
					Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
				}
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(true);
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//apiRespMap.put("apiURL",api.getApiUrl());
			//apiRespMap.put("luluAccessToken",accessToken);


			
			Logger.log("iN getLuluAPIDetails() api.getApiUrl() - " + api.getApiUrl(), callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("iN getLuluAPIDetails() accessToken - " + accessToken, callerFileName, logFileName, null, Logger.INFO, groupId);
			
			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			reqPropertyMap.put("sender", sender);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("company", company);
			reqPropertyMap.put("branch", branch);
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApiKey);
			api.setReqPropertyMap(reqPropertyMap);

			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), txnRefNo)); // transactionRefNumber

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertLuluData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("iN getLuluAPIDetails() insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("getStopFlag N ", callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("iN getLuluAPIDetails() executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("status") && parsedResponse.getString("status").equals("success")) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							//JSONObject data = parsedResponse.getJSONObject("data");
							apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							apiRespMap.put("status", parsedResponse.getString("status"));
							apiRespMap.put("data", parsedResponse.getString("data"));

							// data for front-end
							/*if (data.has("state"))
								apiRespMap.put("state", data.getString("state"));
							if (data.has("sub_state"))
								apiRespMap.put("sub_state", data.getString("sub_state"));*/

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";

							if (parsedResponse.has("error"))
								apiRespMap.put("error", parsedResponse.getString("error"));
							if (parsedResponse.has("error_code"))
								apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
							if (parsedResponse.has("error_description"))
								apiRespMap.put("error_description", parsedResponse.getString("error_description"));
							if (parsedResponse.has("status_code"))
								apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
							if (parsedResponse.has("message"))
								apiRespMap.put("message", parsedResponse.getString("message"));

							// apiRespMap.put("trace_id", parsedResponse.getString("trace_id"));
							// apiRespMap.put("timestamp", parsedResponse.getString("timestamp"));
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
					updateResult = updateLuluData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateLuluData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Lulu Integration data end
				Logger.log("updateLuluData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		}
		//Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);

		return apiRespMap;
	}
}
