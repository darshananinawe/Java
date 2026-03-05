package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.json.JSONObject;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser;
//import com.avenues.pgp.PGPSecurityUtil;

public class UPIIntegrations {

	SQLRepository repository;

	RGUtil rgUtil = new RGUtil();

	private final String logFileName = "UpiIntegration";
	private final String callerFileName = "UpiIntegration";

	/**
	 * Default no parameter constructor
	 */

	public UPIIntegrations() {
		repository = new SQLRepository();
	}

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

	public int insertUPIData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);

		try {
			insQry.append(" INSERT INTO UPIReqResDtls (		");
			insQry.append("			groupId,						");// 0
			insQry.append("			userId,							");// 1
			insQry.append("			systemTraceAuditNumber,			");// 2
			insQry.append("			apiRequest,						");// 3
			insQry.append("			encryptedApiRequest,			");// 4
			insQry.append("			status,							");// 5
			insQry.append("			operation,						");// 6
			insQry.append("			createdBy,						");// 7
			insQry.append("			createdUlId,					");// 8
			insQry.append("			createdDate  )	VALUES	(		");
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,			    			");// 1
			insQry.append("		      ?,			    			");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 6
			insQry.append("		      ?,							");// 7
			insQry.append("		      ?,							");// 8
			insQry.append("		 " + Constants.currentdatetime + " )	");// createdDate

			params.add(data.get(0)); // groupId
			paramTypes.add(0);
			params.add(data.get(1)); // userId
			paramTypes.add(0);
			params.add(data.get(2)); // systemTraceAuditNumber
			paramTypes.add(0);
			params.add(data.get(3)); // apiRequest
			paramTypes.add(0);
			params.add(data.get(4)); // encryptedApiRequest
			paramTypes.add(0);
			params.add(data.get(5)); // status
			paramTypes.add(0);
			params.add(data.get(6)); // operation
			paramTypes.add(0);
			params.add(data.get(7)); // createdBy
			paramTypes.add(0);
			params.add(data.get(8)); // createdUlId
			paramTypes.add(0);

			try {
				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertUPIData inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertUPIData outer catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	public int updateUPIData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);

		try {
			updQry.append(" UPDATE	UPIReqResDtls SET			");
			updQry.append("			apiResponse			= ? ,		");// 3
			updQry.append("			encryptedApiResponse= ? ,		");// 4
			updQry.append("			status				= ? ,		");// 5
			updQry.append("			updatedBy			= ? ,		");// 6
			updQry.append("			updatedUlId			= ?	,		");// 7
			updQry.append("			updatedDate			=" + Constants.currentdatetime);
			updQry.append(" WHERE	groupId				= ? 		");// 0
			updQry.append(" 	AND	userId				= ? 	    ");// 1
			updQry.append(" 	AND	id					= ? 	    ");// 2

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(data.get(3));// apiResponse
			paramTypes.add(0);
			params.add(data.get(4));// encryptedApiResponse
			paramTypes.add(0);
			params.add(data.get(5));// status
			paramTypes.add(0);
			params.add(data.get(6));// updatedBy
			paramTypes.add(0);
			params.add(data.get(7));// updatedUlId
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
				Logger.log("Error in updateUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}

	@SuppressWarnings("unchecked")
	public Map<String, Object> oauth2ClientHandshake(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "OAUTH2_CLIENT_HANDSHAKE";
		String methodName = "oauth2ClientHandshake";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {

			String apiKey = "", apiKeyID = "", readTimeOut = "", connectionTimeOut = "", pspRefNo = "", userName = "", oldPassword = "", newPassword = "", capability = "", deviceType = "", appName = "", os = "", geoCode = "", location = "", ip = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {

				apiKey = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiKeyID = propMap.get("apiKeyID") == null ? "" : propMap.get("apiKeyID");

				pspRefNo = propMap.get("pspRefNo") == null ? "" : propMap.get("pspRefNo");
				userName = propMap.get("userName") == null ? "" : propMap.get("userName");
				oldPassword = propMap.get("oldPassword") == null ? "" : propMap.get("oldPassword");
				newPassword = propMap.get("newPassword") == null ? "" : propMap.get("newPassword");

				capability = propMap.get("capability") == null ? "" : propMap.get("capability");
				deviceType = propMap.get("deviceType") == null ? "" : propMap.get("deviceType");
				appName = propMap.get("appName") == null ? "" : propMap.get("appName");
				os = propMap.get("os") == null ? "" : propMap.get("os");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
//			reqPropertyMap.put("Accept", "application/json");
//			reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("apiKey", apiKey);
			reqPropertyMap.put("apiKeyID", apiKeyID);
			api.setReqPropertyMap(reqPropertyMap);

			geoCode = requestData.get(2);
			location = requestData.get(3);
			ip = requestData.get(4);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(pspRefNo); // pspRefNo
			reqValueList.add(userName); // userName
			reqValueList.add(oldPassword); // oldPassword
			reqValueList.add(newPassword); // newPassword

			reqValueList.add(userId); // deviceId -- random no/userId
			reqValueList.add(userId); // simId -- user id
			reqValueList.add(geoCode != null ? geoCode : ""); // geoCode - lat, long
			reqValueList.add(location != null ? location : ""); // location - city
			reqValueList.add(ip != null ? ip : ""); // ip
			reqValueList.add(os); // os
			reqValueList.add(deviceType); // deviceType
			reqValueList.add(appName); // appName
			reqValueList.add(capability); // capability
			reqValueList.add(userId); // androidId
			reqValueList.add(""); // bluetoothMac
			reqValueList.add(""); // wifiMac

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData();

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add(null); // encryptedApiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertUPIData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				Logger.log("resposne  requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response

				HashMap<String, String> parsedResponse = new HashMap<>();
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						ArrayList<String> responseData = new ArrayList<>();
						responseData.add(apiResp);
						parsedResponse = new TransferRequestJSONParser().readJSONRequestData(responseData);
					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					}
				}

				Logger.log("parsedResponse : " + parsedResponse + " length :" + parsedResponse.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

				String resultCode = "", resultDesc = "", clientSecret = "";
				String error = "", error_description = "";

				if (null != parsedResponse && parsedResponse.size() > 0) {
					resultCode = parsedResponse.get("resultCode") == null ? "" : parsedResponse.get("resultCode").trim();
					resultDesc = parsedResponse.get("resultDesc") == null ? "" : parsedResponse.get("resultDesc").trim();
					clientSecret = parsedResponse.get("clientSecret") == null ? "" : parsedResponse.get("clientSecret").trim();

					error = parsedResponse.get("error") == null ? "" : parsedResponse.get("error").trim();
					error_description = parsedResponse.get("error_description") == null ? "" : parsedResponse.get("error_description").trim();
				}

				Logger.log("parsedResponse :" + parsedResponse + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
				// parse response end

				if (null != apiResp && !"".equals(apiResp)) {
					try {
						if ("S".equals(resultCode) && clientSecret != null && !clientSecret.isEmpty()) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
						} else {
							apiRespMsg = "FAIL";
							apiStatus = "F";
						}

						apiRespMap.put("resultCode", resultCode);
						apiRespMap.put("resultDesc", resultDesc);
						apiRespMap.put("clientId", userId);
						apiRespMap.put("clientSecret", clientSecret);

						apiRespMap.put("error", error);
						apiRespMap.put("error_description", error_description);

					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					}
				} else {
					apiStatus = "F";
					apiRespMsg = "FAIL";
				}

				reqRespData = new ArrayList<>();

				reqRespData.add(groupId); // groupId
				reqRespData.add(userId); // userId
				reqRespData.add("" + insertResult); // table id

				reqRespData.add(apiResp); // response
				reqRespData.add(null); // encryptedResponse
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateUPIData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update UPI Integration data end
				Logger.log("updateUPIData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	public Map<String, Object> getAccessToken(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "GET_ACCESS_TOKEN";
		String methodName = "getAccessToken";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String apiKey = "", apiKeyID = "", readTimeOut = "", connectionTimeOut = "", pspRefNo = "", userName = "", newPassword = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {

				apiKey = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiKeyID = propMap.get("apiKeyID") == null ? "" : propMap.get("apiKeyID");

				pspRefNo = propMap.get("pspRefNo") == null ? "" : propMap.get("pspRefNo");
				userName = propMap.get("userName") == null ? "" : propMap.get("userName");
				newPassword = propMap.get("newPassword") == null ? "" : propMap.get("newPassword");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("GET");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
//			reqPropertyMap.put("Accept", "application/json");
//			reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("apiKey", apiKey);
			reqPropertyMap.put("apiKeyID", apiKeyID);
			api.setReqPropertyMap(reqPropertyMap);

			String client_id = userId;// unique id shared with handshake(Android Id)
			String client_secret = requestData.get(2);// This would have been accessed from hand shake and stored.
//			String username = "";// psp id will be provided by mindgate
//			String password = "";// static value will be provided by mindgate

			// /oauth/token?grant_type=password&client_id={0}&client_secret={1}&username={2}&password={3}
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), client_id, client_secret, userName, newPassword));

//			ArrayList<String> reqValueList = new ArrayList<>();
//			reqValueList.add(userId);
//			reqValueList.add(groupId);
//			reqValueList.add(apiKey);
//			api.setReqValueList(reqValueList);
//			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
//			api.setRequestBodyData();
//			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add(null); // encryptedApiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertUPIData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				Logger.log("resposne  requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response

				HashMap<String, String> parsedResponse = new HashMap<>();

				if (null != apiResp && !"".equals(apiResp)) {
					try {
						ArrayList<String> responseData = new ArrayList<>();
						responseData.add(apiResp);
						parsedResponse = new TransferRequestJSONParser().readJSONRequestData(responseData);

					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					}
				}

				Logger.log("parsedResponse : " + parsedResponse + " length :" + parsedResponse.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

				String access_token = "", token_type = "", refresh_token = "", expires_in = "";
				String error = "", error_description = "";

				if (null != parsedResponse && parsedResponse.size() > 0) {
					access_token = parsedResponse.get("access_token") == null ? "" : parsedResponse.get("access_token").trim();
					token_type = parsedResponse.get("token_type") == null ? "" : parsedResponse.get("token_type").trim();
					refresh_token = parsedResponse.get("refresh_token") == null ? "" : parsedResponse.get("refresh_token").trim();
					expires_in = parsedResponse.get("expires_in") == null ? "" : parsedResponse.get("expires_in").trim();

					error = parsedResponse.get("error") == null ? "" : parsedResponse.get("error").trim();
					error_description = parsedResponse.get("error_description") == null ? "" : parsedResponse.get("error_description").trim();
				}

				Logger.log("parsedResponse :" + parsedResponse + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

				if (null != apiResp && !"".equals(apiResp)) {
					try {
						if (access_token != null && !access_token.isEmpty()) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
						} else {
							apiRespMsg = "FAIL";
							apiStatus = "F";
						}

						apiRespMap.put("access_token", access_token);
						apiRespMap.put("token_type", token_type);
						apiRespMap.put("refresh_token", refresh_token);
						apiRespMap.put("expires_in", expires_in);

						apiRespMap.put("error", error);
						apiRespMap.put("error_description", error_description);

					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					}
				} else {
					apiStatus = "F";
					apiRespMsg = "FAIL";
				}

				reqRespData = new ArrayList();

				reqRespData.add(groupId); // groupId
				reqRespData.add(userId); // userId
				reqRespData.add("" + insertResult); // table id

				reqRespData.add(apiResp); // response
				reqRespData.add(apiResp); // encrypted response
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateUPIData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update UPI Integration data end
				Logger.log("updateUPIData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	public Map<String, Object> refreshToken(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "REFRESH_TOKEN";
		String methodName = "refreshToken";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String apiKey = "", apiKeyID = "", readTimeOut = "", connectionTimeOut = "", pspRefNo = "", userName = "", oldPassword = "", newPassword = "", capability = "", deviceType = "", appName = "", os = "", geoCode = "", location = "", ip = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {

				apiKey = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiKeyID = propMap.get("apiKeyID") == null ? "" : propMap.get("apiKeyID");

				pspRefNo = propMap.get("pspRefNo") == null ? "" : propMap.get("pspRefNo");
				userName = propMap.get("userName") == null ? "" : propMap.get("userName");
				oldPassword = propMap.get("oldPassword") == null ? "" : propMap.get("oldPassword");
				newPassword = propMap.get("newPassword") == null ? "" : propMap.get("newPassword");

				capability = propMap.get("capability") == null ? "" : propMap.get("capability");
				deviceType = propMap.get("deviceType") == null ? "" : propMap.get("deviceType");
				appName = propMap.get("appName") == null ? "" : propMap.get("appName");
				os = propMap.get("os") == null ? "" : propMap.get("os");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("GET");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
//			reqPropertyMap.put("Accept", "application/json");
//			reqPropertyMap.put("Content-Type", "application/json");
//			reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("apiKey", apiKey);
			reqPropertyMap.put("apiKeyID", apiKeyID);
			api.setReqPropertyMap(reqPropertyMap);

			String client_id = userId;// unique id shared with handshake(Android Id)
			String client_secret = requestData.get(2);// This would have been accessed from hand shake and stored.
			String user_refresh_token = ""; // TODO get this from DB

			// oauth/token?grant_type=refresh_token&client_id=unique_id&client_secret=hand_shake_res&refresh_token=stored_refersh_token
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), client_id, client_secret, user_refresh_token));

//			ArrayList<String> reqValueList = new ArrayList<>();
//			reqValueList.add(userId);
//			reqValueList.add(groupId);
//			reqValueList.add(apiKey);
//			api.setReqValueList(reqValueList);
//			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
//			api.setRequestBodyData();
//			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add(null); // encryptedApiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertUPIData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				Logger.log("resposne  requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response

				HashMap<String, String> parsedResponse = new HashMap<>();

				if (null != apiResp && !"".equals(apiResp)) {
					try {
						ArrayList<String> responseData = new ArrayList<>();
						responseData.add(apiResp);
						parsedResponse = new TransferRequestJSONParser().readJSONRequestData(responseData);

					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					}
				}

				Logger.log("parsedResponse : " + parsedResponse + " length :" + parsedResponse.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

				String access_token = "", token_type = "", refresh_token = "", expires_in = "";
				String Bearerrealm = "", error = "", error_description = "";

				if (null != parsedResponse && parsedResponse.size() > 0) {

					access_token = parsedResponse.get("access_token") == null ? "" : parsedResponse.get("access_token").trim();
					token_type = parsedResponse.get("token_type") == null ? "" : parsedResponse.get("token_type").trim();
					refresh_token = parsedResponse.get("refresh_token") == null ? "" : parsedResponse.get("refresh_token").trim();
					expires_in = parsedResponse.get("expires_in") == null ? "" : parsedResponse.get("expires_in").trim();

					Bearerrealm = parsedResponse.get("Bearerrealm") == null ? "" : parsedResponse.get("Bearerrealm").trim();
					error = parsedResponse.get("error") == null ? "" : parsedResponse.get("error").trim();
					error_description = parsedResponse.get("error_description") == null ? "" : parsedResponse.get("error_description").trim();
				}

				Logger.log("parsedResponse :" + parsedResponse + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
				// parse response end

				if (null != apiResp && !"".equals(apiResp)) {
					try {
						if (access_token != null && !access_token.isEmpty()) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
						} else {
							apiRespMsg = "FAIL";
							apiStatus = "F";
						}

						apiRespMap.put("access_token", access_token);
						apiRespMap.put("token_type", token_type);
						apiRespMap.put("refresh_token", refresh_token);
						apiRespMap.put("expires_in", expires_in);

						apiRespMap.put("error", error);
						apiRespMap.put("error_description", error_description);

					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					}
				} else {
					apiStatus = "F";
					apiRespMsg = "FAIL";
				}

				reqRespData = new ArrayList();

				reqRespData.add(groupId); // groupId
				reqRespData.add(userId); // userId
				reqRespData.add("" + insertResult); // table id

				reqRespData.add(apiResp); // response
				reqRespData.add(apiResp); // encrypted response
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateUPIData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update UPI Integration data end
				Logger.log("updateUPIData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	public Map<String, Object> checkVPA(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";
		String encryptedResponse = "", pgmerchant_Id = "", key_id = "", seq_number = "";
		String customerName = "", ifsc = "", iin = "", acc_type = "", maskName = "", type = "";
		String error_code = "", message = "";
		String decryptedResponse = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "CHECK_VPA";
		String methodName = "checkVPA";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String apiKey = "", apiKeyID = "", readTimeOut = "", connectionTimeOut = "", pgmerchantId = "", status = "";
			String upiPublicKey = "", upiPrivateKey = "", upiPrivateKeyPass = "", keyId = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {

				apiKey = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiKeyID = propMap.get("apiKeyID") == null ? "" : propMap.get("apiKeyID");

				pgmerchantId = propMap.get("pgmerchantId") == null ? "" : propMap.get("pgmerchantId");
				status = propMap.get("status") == null ? "" : propMap.get("status");

				keyId = propMap.get("keyId") == null ? "" : propMap.get("keyId");
				upiPublicKey = propMap.get("upiPublicKey") == null ? "" : propMap.get("upiPublicKey");
				upiPrivateKey = propMap.get("upiPrivateKey") == null ? "" : propMap.get("upiPrivateKey");
				upiPrivateKeyPass = propMap.get("upiPrivateKeyPass") == null ? "" : propMap.get("upiPrivateKeyPass");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
//			reqPropertyMap.put("Accept", "application/json");
//			reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("apiKey", apiKey);
			reqPropertyMap.put("apiKeyID", apiKeyID);
			api.setReqPropertyMap(reqPropertyMap);

			String access_token = requestData.get(2) == null ? "" : requestData.get(2);

			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), access_token));

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(pgmerchantId); // pgmerchant_Id
			reqValueList.add(systemTraceAuditNumber);// seq_number
			reqValueList.add(requestData.get(3)); // vpa
			reqValueList.add(status); // status

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			// All the post request data should be encrypted and signed with PGP 2048 bit.
			String plainTextRequest = api.getRequestBody();

			// call encryption method
			String encryptedRequest = getEncypedRequest(groupId, upiPublicKey, upiPrivateKey, upiPrivateKeyPass, plainTextRequest, systemTraceAuditNumber, pgmerchantId, keyId);
			api.setRequestBody(encryptedRequest);

			Logger.log(methodName + " requestBody encrypted :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(plainTextRequest); // apiRequest
			reqRespData.add(encryptedRequest); // encryptedRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertUPIData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				Logger.log("resposne  requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0) {
							// JSONObject responseString = parsedResponse.getJSONObject("responseString");

							if (parsedResponse.has("data") && !parsedResponse.isNull("data")) {
								encryptedResponse = parsedResponse.getString("data") == null ? "" : parsedResponse.getString("data");
							}

							if (parsedResponse.has("pgmerchant_Id") && !parsedResponse.isNull("pgmerchant_Id")) {
								pgmerchant_Id = parsedResponse.getString("pgmerchant_Id") == null ? "" : parsedResponse.getString("pgmerchant_Id");
							}

							if (parsedResponse.has("key_id") && !parsedResponse.isNull("key_id")) {
								key_id = parsedResponse.getString("key_id") == null ? "" : parsedResponse.getString("key_id");
							}

							if (parsedResponse.has("seq_number") && !parsedResponse.isNull("seq_number")) {
								seq_number = parsedResponse.getString("seq_number") == null ? "" : parsedResponse.getString("seq_number");
							}
						}

						decryptedResponse = getDecryptedResponse(groupId, upiPublicKey, upiPrivateKey, upiPrivateKeyPass, encryptedResponse);

						if (decryptedResponse != null && !decryptedResponse.isEmpty()) {
							JSONObject decryptedResponseJson = new JSONObject(apiResp);
							if (decryptedResponseJson.has("customerName") && !decryptedResponseJson.isNull("customerName")) {
								customerName = decryptedResponseJson.getString("customerName") == null ? "" : decryptedResponseJson.getString("customerName");
							}

							if (decryptedResponseJson.has("error_code") && !decryptedResponseJson.isNull("error_code")) {
								error_code = decryptedResponseJson.getString("error_code") == null ? "" : decryptedResponseJson.getString("error_code");
							}

							if (decryptedResponseJson.has("message") && !decryptedResponseJson.isNull("message")) {
								message = decryptedResponseJson.getString("message") == null ? "" : decryptedResponseJson.getString("message");
							}

							if (decryptedResponseJson.has("ifsc") && !decryptedResponseJson.isNull("ifsc")) {
								ifsc = decryptedResponseJson.getString("ifsc") == null ? "" : decryptedResponseJson.getString("ifsc");
							}

							if (decryptedResponseJson.has("iin") && !decryptedResponseJson.isNull("iin")) {
								iin = decryptedResponseJson.getString("iin") == null ? "" : decryptedResponseJson.getString("iin");
							}

							if (decryptedResponseJson.has("acc_type") && !decryptedResponseJson.isNull("acc_type")) {
								acc_type = decryptedResponseJson.getString("acc_type") == null ? "" : decryptedResponseJson.getString("acc_type");
							}

							if (decryptedResponseJson.has("maskName") && !decryptedResponseJson.isNull("maskName")) {
								maskName = decryptedResponseJson.getString("maskName") == null ? "" : decryptedResponseJson.getString("maskName");
							}

							if (decryptedResponseJson.has("type") && !decryptedResponseJson.isNull("type")) {
								type = decryptedResponseJson.getString("type") == null ? "" : decryptedResponseJson.getString("type");
							}

							if (customerName != null && !customerName.isEmpty()) {
								apiRespMsg = "SUCCESS";
								apiStatus = "S";
							} else {
								apiRespMsg = "FAIL";
								apiStatus = "F";
							}

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";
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
				reqRespData.add(decryptedResponse); // response
				reqRespData.add(apiResp); // encrypted response
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateUPIData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update UPI Integration data end
				Logger.log("updateUPIData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);
		// apiRespMap.put("apiResp", apiResp);
		apiRespMap.put("pgmerchant_Id", pgmerchant_Id);
		apiRespMap.put("key_id", key_id);
		apiRespMap.put("seq_number", seq_number);
		apiRespMap.put("customerName", customerName);
		apiRespMap.put("ifsc", ifsc);
		apiRespMap.put("iin", iin);
		apiRespMap.put("acc_type", acc_type);
		apiRespMap.put("maskName", maskName);
		apiRespMap.put("type", type);
		apiRespMap.put("error_code", error_code);
		apiRespMap.put("message", message);

		return apiRespMap;
	}

	private String getDecryptedResponse(String groupId, String upiPublicKey, String upiPrivateKey, String upiPrivateKeyPass, String encryptedResponse) {
		try {
			// PGPSecurityUtil pgpSecurityItil = new PGPSecurityUtil();
			// return pgpSecurityItil.decryptPGPMsg(encryptedResponse, path +
			// upiPrivateKeyPath, upiPrivateKeyPass, path + upiPublicKeyPath);

			return null; //PGPSecurityUtil.decryptPGPMsg(encryptedResponse, upiPrivateKey, upiPrivateKeyPass, upiPublicKey);
		} catch (Exception e) {
			Logger.log("Error in getDecryptedRequest .. ", callerFileName, logFileName, e, Logger.CRITICAL, groupId);
			return null;
		}
	}

	private String getEncypedRequest(String groupId, String upiPublicKey, String upiPrivateKey, String upiPrivateKeyPass, String plainTextRequest, String seqNumber, String pgmerchantId, String keyId) {

		Logger.log("groupId" + groupId + " getEncypedRequest" + plainTextRequest + " seqNumber:" + seqNumber , callerFileName, logFileName, null, Logger.INFO, groupId);

		try {
			// PGPSecurityUtil pgpSecurityItil = new PGPSecurityUtil();
			// pgpSecurityItil.encryptPGPMsg(request,
			// path+upiPrivateKeyPath,upiPrivateKeyPass, path+upiPublicKeyPath);

			String data = ""; //PGPSecurityUtil.encryptPGPMsg(plainTextRequest, upiPrivateKey, upiPrivateKeyPass, upiPublicKey);

			JSONObject jsonObject = new JSONObject();
			jsonObject.put("seq_number", seqNumber);
			jsonObject.put("pgmerchant_Id", pgmerchantId);
			jsonObject.put("key_id", keyId);
			jsonObject.put("data", data);

			return jsonObject.toString();
		} catch (Exception e) {
			Logger.log("Error in getEncypedRequest", callerFileName, logFileName, e, Logger.CRITICAL, groupId);
			return null;
		}
	}

	public Map<String, Object> getBankList(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "GET_BANK_LIST";
		String methodName = "getBankList";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String apiKey = "", apiKeyID = "", readTimeOut = "", connectionTimeOut = "", pspRefNo = "";
			String upiPublicKey = "", upiPrivateKey = "", upiPrivateKeyPass = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {

				apiKey = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				apiKeyID = propMap.get("apiKeyID") == null ? "" : propMap.get("apiKeyID");

				pspRefNo = propMap.get("pspRefNo") == null ? "" : propMap.get("pspRefNo");

				upiPublicKey = propMap.get("upiPublicKey") == null ? "" : propMap.get("upiPublicKey");
				upiPrivateKey = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				upiPrivateKeyPass = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
//			reqPropertyMap.put("Accept", "application/json");
//			reqPropertyMap.put("Content-Type", "application/json");
//			reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("apiKey", apiKey);
			reqPropertyMap.put("apiKeyID", apiKeyID);
			api.setReqPropertyMap(reqPropertyMap);

			String access_token = requestData.get(2) == null ? "" : requestData.get(2);

			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), access_token));

			// All the post request data should be encrypted and signed with PGP 2048 bit.
			String data = ""; // TODO encrypted request data

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(systemTraceAuditNumber);// seq_number
			reqValueList.add(pspRefNo); // pgmerchant_Id
			reqValueList.add(data); // data
			reqValueList.add(userId); // key_id

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData();

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add(null); // encryptedApiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId
			// TODO - provision for unencrypted request body and response
			// reqRespData.add(data); // apiRequest - unencrypted

			int insertResult = -1;
			try {
				insertResult = insertUPIData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				Logger.log("resposne  requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response

				HashMap<String, String> parsedResponse = new HashMap<>();

				if (null != apiResp && !"".equals(apiResp)) {
					try {
						ArrayList<String> responseData = new ArrayList<>();
						responseData.add(apiResp);
						parsedResponse = new TransferRequestJSONParser().readJSONRequestData(responseData);

					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					}
				}

				Logger.log("parsedResponse : " + parsedResponse + " length :" + parsedResponse.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

				String encryptedResponse = "", pgmerchant_Id = "", key_id = "", seq_number = "";
				String error_code = "", message = "";

				if (null != parsedResponse && parsedResponse.size() > 0) {
					encryptedResponse = parsedResponse.get("data") == null ? "" : parsedResponse.get("data").trim();
					pgmerchant_Id = parsedResponse.get("pgmerchant_Id") == null ? "" : parsedResponse.get("pgmerchant_Id").trim();
					key_id = parsedResponse.get("key_id") == null ? "" : parsedResponse.get("key_id").trim();
					seq_number = parsedResponse.get("seq_number") == null ? "" : parsedResponse.get("seq_number").trim();
				}

				Logger.log("parsedResponse :" + parsedResponse + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
				// parse response end

				if (null != apiResp && !"".equals(apiResp) && encryptedResponse != null) {
					try {
						// TODO decrypt the response
						// TAKe this from decrypted response data
						error_code = parsedResponse.get("error_code") == null ? "" : parsedResponse.get("error_code").trim();
						message = parsedResponse.get("Message") == null ? "" : parsedResponse.get("Message").trim();

						if (error_code != null && !"F".equals(error_code)) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
						} else {
							apiRespMsg = "FAIL";
							apiStatus = "F";
						}
					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					}
				} else {
					apiStatus = "F";
					apiRespMsg = "FAIL";
				}

				reqRespData = new ArrayList();

				reqRespData.add(groupId); // groupId
				reqRespData.add(userId); // userId
				reqRespData.add("" + insertResult); // table id

				reqRespData.add(apiResp); // response
				reqRespData.add(apiResp); // encrypted response
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateUPIData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update UPI Integration data end
				Logger.log("updateUPIData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	public Map<String, Object> verifyVPAUsingLastMilesAPI(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		String error_code = "", message = "";

		String name = "", vpa = "", errorMessage = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "CHECK_VPA_LM";
		String methodName = "checkVPA";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String apiKey = "", apiKeyID = "", readTimeOut = "", connectionTimeOut = "", pgmerchantId = "", status = "";
			String upiPublicKey = "", upiPrivateKey = "", upiPrivateKeyPass = "", keyId = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {

//				apiKey = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
//				apiKeyID = propMap.get("apiKeyID") == null ? "" : propMap.get("apiKeyID");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
//			reqPropertyMap.put("Accept", "application/json");
//			reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("Content-Type", "application/json");
			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestData.get(2)); // vpa

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			// All the post request data should be encrypted and signed with PGP 2048 bit.
			String plainTextRequest = api.getRequestBody();

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(plainTextRequest); // apiRequest
			reqRespData.add(""); // encryptedRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertUPIData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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
							// JSONObject responseString = parsedResponse.getJSONObject("responseString");

							if (parsedResponse.has("data") && !parsedResponse.isNull("data")) {
								JSONObject data = parsedResponse.getJSONObject("data");
								if(data.has("name")) {									
									name = data.getString("name");
								}
								// String handleAvailable = data.getString("handle_available");
							}

							if (parsedResponse.has("ErrorMessage") && !parsedResponse.isNull("ErrorMessage")) {
								errorMessage = parsedResponse.getString("ErrorMessage");
							}

							vpa = parsedResponse.getString("vpa");
							error_code = parsedResponse.getString("error_code");
							message = parsedResponse.getString("message");
							
							if (name != null && !name.isEmpty()) {
								apiRespMsg = "SUCCESS";
								apiStatus = "S";
							} else {
								apiRespMsg = "FAIL";
								apiStatus = "F";
							}

						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";
						}
					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						apiStatus = "F";
						apiRespMsg = "FAIL";
						
						apiRespMap.put("error_code", error_code);
						apiRespMap.put("errorMessage", "Error occurred while calling UPI system");
					}
				} else {
					apiStatus = "F";
					apiRespMsg = "FAIL";
					
					apiRespMap.put("error_code", error_code);
					apiRespMap.put("errorMessage", "No Response From UPI System");
				}
				

				reqRespData = new ArrayList();
				reqRespData.add(groupId); // groupId
				reqRespData.add(userId); // userId
				reqRespData.add("" + insertResult); // table id
				reqRespData.add(apiResp); // response
				reqRespData.add(""); // encrypted response
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateUPIData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateUPIData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update UPI Integration data end
				Logger.log("updateUPIData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);

		apiRespMap.put("vpa", vpa);
		apiRespMap.put("name", name);
		apiRespMap.put("error_code", error_code);
		apiRespMap.put("errorMessage", errorMessage);
		apiRespMap.put("message", message);

		return apiRespMap;
	}

}
