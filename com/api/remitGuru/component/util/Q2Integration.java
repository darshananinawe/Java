package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class Q2Integration {

	SQLRepository repository;

	RGUtil rgUtil = new RGUtil();

	private final String logFileName = "Q2Integration";
	private final String callerFileName = "Q2Integration";

	/**
	 * Default no parameter constructor
	 */

	public Q2Integration() {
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
	public int insertQ2Data(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);

		try {
			insQry.append(" INSERT INTO Q2ReqResDtls (		");
			insQry.append("			groupId,						");// 0
			insQry.append("			userId,							");// 1
			insQry.append("			apiRequest,						");// 2
			insQry.append("			status,							");// 3
			insQry.append("			operation,						");// 4
			insQry.append("			createdBy,						");// 5
			insQry.append("			createdUlId,					");// 6
			insQry.append("			createdDate  )	VALUES	(		");
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,			    			");// 1
			insQry.append("		      ?,			    			");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 6
			insQry.append("		 " + Constants.currentdatetime + " )	");// createdDate

			params.add(data.get(0)); // groupId
			paramTypes.add(0);
			params.add(data.get(1)); // userId
			paramTypes.add(0);
			params.add(data.get(2)); // apiRequest
			paramTypes.add(0);
			params.add(data.get(3)); // status
			paramTypes.add(0);
			params.add(data.get(4)); // operation
			paramTypes.add(0);
			params.add(data.get(5)); // createdBy
			paramTypes.add(0);
			params.add(data.get(6)); // createdUlId
			paramTypes.add(0);

			try {
				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertQ2Data inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertQ2Data outer catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	@SuppressWarnings("rawtypes")
	public int updateQ2Data(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);

		try {
			updQry.append(" UPDATE	Q2ReqResDtls SET			");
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
				Logger.log("Error in updateQ2Data", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateQ2Data", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}

		return updateResult;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public int updateAccessTokenInDB(ArrayList updData) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		String groupId = (String) updData.get(0);

		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try {
			// consider token valid before 10 mins
			updQry.append(" UPDATE	APIAccessTokens  SET						");
			updQry.append("			accessToken		= ? ,						");// 2
			updQry.append("			accessTokenValidTill =  					");
			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
				updQry.append("	(localtimestamp  + interval '").append((String) updData.get(3)).append("' second) ,	");// 3 -- adding seconds to timestamp = accessTokenValidTill
			} else {
				updQry.append("	DATEADD(second, ").append((String) updData.get(3)).append(", GETDATE()) ,	");// 3 -- adding seconds to timestamp = accessTokenValidTill
			}
			updQry.append("			updatedBy			= ? ,					");// 1
			updQry.append("			updatedDate			= " + currentdatetime + " ");
			updQry.append(" WHERE	groupId				= ? 					");// 0
			updQry.append(" 	AND	apiName				= ? 	   				");// 1

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add((String) updData.get(2)); // accessToken
			paramTypes.add(0);
			params.add((String) updData.get(4)); // updatedBy
			paramTypes.add(0);
			params.add(groupId); // groupId
			paramTypes.add(0);
			params.add((String) updData.get(1)); // apiName
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateAccessTokenInDB", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}

			if (updateResult <= 0) {
				// insert the first record
				updData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				insertAccessTokenInDB(updData);
			}

		} catch (Throwable t) {
			Logger.log("Error in updateAccessTokenInDB", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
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
			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
				insQry.append("	(localtimestamp  + interval '").append(data.get(3)).append("' second) ,	");// 3 -- adding seconds to timestamp = accessTokenValidTill
			} else {
				insQry.append("	DATEADD(second, ").append((String) data.get(3)).append(", GETDATE()) ,	");// 3 -- adding seconds to timestamp = accessTokenValidTill
			}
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

		StringBuffer selectRecordQry = new StringBuffer();

		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			selectRecordQry.append("select accessToken from APIAccessTokens where groupId=? and apiName=? AND localtimestamp < (accessTokenValidTill - interval '200' second)");
		} else {
			selectRecordQry.append("select accessToken from APIAccessTokens where groupId=? and apiName=? AND GETDATE() < DATEADD(second, -200, accessTokenValidTill)");
		}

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
		}

		return result;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Map<String, Object> getAccessToken(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = (requestData.get(1) == null || requestData.get(1).isEmpty()) ? "-7" : requestData.get(1);

		String apiName = "Q2_GET_ACCESS_TOKEN";
		String methodName = "getAccessToken";

		Map<String, Object> apiRespMap = new HashMap<>();

		try {
			// check if access token is already available and is valid then return the same
			String userAccessToken = getAccessTokenFromDB(groupId, "Q2");

			Logger.log("Check for existing token ", callerFileName, logFileName, null, Logger.INFO, groupId);

			if (userAccessToken != null && !userAccessToken.isEmpty()) {
				apiRespMap.put("access_token", userAccessToken);
				apiRespMap.put("apiStatus", "S");
				apiRespMap.put("apiRespMsg", "SUCCESS");
				return apiRespMap;
			}

		} catch (Throwable t) {
			Logger.log("4003 Error in getAccessToken() ", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		}

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			@SuppressWarnings("unused")
			String scope = "", grant_type = "", client_id = "", client_secret = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {

				scope = propMap.get("scope") == null ? "" : propMap.get("scope");
				grant_type = propMap.get("grant_type") == null ? "" : propMap.get("grant_type");
				client_id = propMap.get("client_id") == null ? "" : propMap.get("client_id");
				client_secret = propMap.get("client_secret") == null ? "" : propMap.get("client_secret");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "20000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "20000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			api.setReqPropertyMap(reqPropertyMap);

			// set form-url-encoded request body data
			HashMap<String, String> urlEncodedBodyParamsMap = new HashMap<>();
			urlEncodedBodyParamsMap.put("scope", scope);
			urlEncodedBodyParamsMap.put("grant_type", grant_type);
			urlEncodedBodyParamsMap.put("client_id", client_id);
			urlEncodedBodyParamsMap.put("client_secret", client_secret);
			api.setFormUrlEncodedRequestBodyData(urlEncodedBodyParamsMap);
			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertQ2Data(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertQ2Data", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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
							apiRespMap.put("expires_in", expiresIn);
							// apiRespMap.put("scope", parsedResponse.getString("scope"));
							// apiRespMap.put("ext_expires_in", parsedResponse.getLong("ext_expires_in"));

							// new access token generated then save it for future use
							if (accessToken != null && !accessToken.isEmpty()) {
								try {
									ArrayList<String> updData = new ArrayList<>();
									updData.add(groupId);
									updData.add("Q2");
									updData.add(accessToken);
									updData.add(expiresIn + "");
									updData.add(userId);

									int updated = updateAccessTokenInDB(updData);

									Logger.log("New token updated in DB for user updateSenderAccessToken : " + updated, callerFileName, logFileName, null, Logger.INFO, groupId);
								} catch (Throwable t) {
									Logger.log("4003 Error in  getAccessToken()  ", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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
					updateResult = updateQ2Data(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateQ2Data", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Q2 Integration data end
				Logger.log("updateQ2Data updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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
	public Map<String, Object> getAccountList(ArrayList<String> requestData) {

		String groupId = "", userId = "", userName = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);
		userName = requestData.get(3) == null ? "" : requestData.get(3);

		String apiName = "Q2_GET_ACCOUNT_LIST";
		String methodName = "getAccountList";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("GET");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "20000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "20000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			api.setReqPropertyMap(reqPropertyMap);

			// /v2/GetAccountList?username={0}
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), userName));

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertQ2Data(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertQ2Data", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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

						if (null != parsedResponse && parsedResponse.length() > 0) {

							// "success":false
							if (parsedResponse.has("status") && (parsedResponse.getInt("status") + "").equals("200") && parsedResponse.has("success") && parsedResponse.getBoolean("success")) {
								apiRespMsg = "SUCCESS";
								apiStatus = "S";

								JSONArray data = parsedResponse.getJSONArray("data");
								apiRespMap.put("data", data.toString());

							} else {
								apiStatus = "F";
								apiRespMsg = "FAIL";

								if (parsedResponse.has("status"))
									apiRespMap.put("status", parsedResponse.getInt("status") + "");

								if (parsedResponse.has("error"))
									apiRespMap.put("error", parsedResponse.getString("error"));
								if (parsedResponse.has("error_code"))
									apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
								if (parsedResponse.has("error_description"))
									apiRespMap.put("error_description", parsedResponse.getString("error_description"));
								if (parsedResponse.has("message"))
									apiRespMap.put("message", parsedResponse.getString("message"));
							}

							if (parsedResponse.has("status"))
								apiRespMap.put("status", parsedResponse.getInt("status") + "");
							if (parsedResponse.has("requestid"))
								apiRespMap.put("requestid", parsedResponse.getString("requestid"));
							if (parsedResponse.has("log_ref_id"))
								apiRespMap.put("log_ref_id", parsedResponse.getString("log_ref_id"));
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
					updateResult = updateQ2Data(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateQ2Data", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Q2 Integration data end
				Logger.log("updateQ2Data updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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
	public Map<String, Object> addFundsTransfer(ArrayList<String> requestData) {

		String groupId = "", userId = "", accessToken = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		accessToken = requestData.get(2) == null ? "" : requestData.get(2);

		String apiName = "Q2_ADD_FUNDS_TRANSFER";
		String methodName = "addFundsTransfer";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "20000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "20000" : readTimeOut));

			// set header
			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);

			api.setReqPropertyMap(reqPropertyMap);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestData.get(3)); // LoginName
			reqValueList.add(requestData.get(4)); // ToAccount
			reqValueList.add(requestData.get(5)); // FromAccount
			reqValueList.add(requestData.get(6)); // Amount
			reqValueList.add(requestData.get(7)); // Authorize
			reqValueList.add(requestData.get(8)); // Description

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(api.getRequestBody()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertQ2Data(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertQ2Data", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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

						if (null != parsedResponse && parsedResponse.length() > 0) {

							if (parsedResponse.has("status") && (parsedResponse.getInt("status") + "").equals("200") && parsedResponse.has("success") && parsedResponse.getBoolean("success")) {
								apiRespMsg = "SUCCESS";
								apiStatus = "S";

								JSONObject data = parsedResponse.getJSONObject("data");
								apiRespMap.put("data", data.toString());
								apiRespMap.put("transactionId", data.getLong("TransactionID"));

							} else {
								apiStatus = "F";
								apiRespMsg = "FAIL";

								if (parsedResponse.has("error"))
									apiRespMap.put("error", parsedResponse.getString("error"));

								if (parsedResponse.has("errors")) {
									apiRespMap.put("error", parsedResponse.getJSONArray("errors").toString());
								}

								if (parsedResponse.has("error_code"))
									apiRespMap.put("error_code", parsedResponse.getInt("error_code") + "");
								if (parsedResponse.has("error_description"))
									apiRespMap.put("error_description", parsedResponse.getString("error_description"));
								if (parsedResponse.has("status_code"))
									apiRespMap.put("status_code", parsedResponse.getInt("status_code") + "");
								if (parsedResponse.has("message"))
									apiRespMap.put("message", parsedResponse.getString("message"));

							}

							if (parsedResponse.has("status"))
								apiRespMap.put("status", parsedResponse.getInt("status") + "");
							if (parsedResponse.has("requestid"))
								apiRespMap.put("requestid", parsedResponse.getString("requestid"));
							if (parsedResponse.has("log_ref_id"))
								apiRespMap.put("log_ref_id", parsedResponse.getString("log_ref_id"));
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
					updateResult = updateQ2Data(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateQ2Data", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Q2 Integration data end
				Logger.log("updateQ2Data updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	public int updateQ2TransactionDetails(ArrayList<String> requestData) {

		String groupId = requestData.get(0) == null ? "" : requestData.get(0);
		String userId = requestData.get(1) == null ? "" : requestData.get(1);
		String rgtn = requestData.get(2) == null ? "" : requestData.get(2);
		String q2ReqAndLogRefId = requestData.get(3) == null ? "" : requestData.get(3);
		String q2TransactionId = requestData.get(4) == null ? "" : requestData.get(4);

		String txnStatus = requestData.get(5) == null ? "" : requestData.get(5);
		String txnSubStatus = requestData.get(6) == null ? "" : requestData.get(6);

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		try {
			updQry.append(" UPDATE	Transactions  SET			");
			updQry.append("			partnerRefData	 	= ?, 	");// 3
			updQry.append("			partnerTransactionId= ? 	");// 4
			updQry.append(" WHERE	sendgroupId			= ? 	");// 0
			updQry.append(" 	AND	senduserId			= ? 	");// 1
			updQry.append(" 	AND	rgtn				= ? 	");// 2

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();
			params.add(q2ReqAndLogRefId); // q2ReqAndLogRefId
			paramTypes.add(0);
			params.add(q2TransactionId); // transactionId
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
				Logger.log("Error in updateQ2TransactionDetails - partnerTransactionId", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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
					Logger.log("Error in updateQ2TransactionDetails - statusCode", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					updateResult = -1;
				}
			}
		} catch (Throwable t) {
			Logger.log("Error in updateQ2TransactionDetails", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}

		return updateResult;
	}

}
