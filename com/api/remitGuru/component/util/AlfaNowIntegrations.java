package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.apache.commons.codec.digest.DigestUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.webapi.entity.AlfaNowPayoutAgentBranchDTO;
import com.api.remitGuru.webapi.entity.AlfaNowPayoutAgentDTO;
import com.api.remitGuru.webapi.entity.AlfaNowResponseDTO;

public class AlfaNowIntegrations {

	SQLRepository repository;

	RGUtil rgUtil = new RGUtil();

	private static final String logFileName = "AlfaNowIntegration";
	private static final String callerFileName = "AlfaNowIntegration";

	// API has common header parameters to avoid duplicate entries all the proprties are saved under one API name,
	// this is used only for getting properties from DB,
	private static final String API_NAME_FOR_PROPERTIES = "ALFANOW_PROPERTIES";

	public AlfaNowIntegrations() {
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
	public int insertAlfaNowData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);

		try {
			insQry.append(" INSERT INTO AlfaNowReqResDtls (		");
			insQry.append("			groupId,						");// 0
			insQry.append("			userId,							");// 1
			insQry.append("			systemTraceAuditNumber,			");// 2
			insQry.append("			apiRequest,						");// 3
			insQry.append("			status,							");// 4
			insQry.append("			operation,						");// 5
			insQry.append("			requestUrl,						");// 6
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
			params.add(data.get(4)); // status
			paramTypes.add(0);
			params.add(data.get(5)); // operation
			paramTypes.add(0);
			params.add(data.get(6)); // requestUrl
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
				Logger.log("Error in insertAlfaNowData inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertAlfaNowData outer catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	@SuppressWarnings("rawtypes")
	public int updateAlfaNowData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);

		try {
			updQry.append(" UPDATE	AlfaNowReqResDtls SET			");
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
				Logger.log("Error in updateAlfaNowData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateAlfaNowData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> getPayoutAgents(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "ALFANOW_GET_PAYOUT_AGENTS";
		String methodName = "getPayoutAgents";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String acquirerid = "", sharedKey = "", channel = "", mti = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, API_NAME_FOR_PROPERTIES);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				acquirerid = propMap.get("acquirerid") == null ? "" : propMap.get("acquirerid");
				sharedKey = propMap.get("sharedKey") == null ? "" : propMap.get("sharedKey");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				mti = propMap.get("mti") == null ? "" : propMap.get("mti");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			SecureRandom random = new SecureRandom();

			// agenttype + countrycode + currencycode + deliverymode + transfertype ;
			String reqPacket = requestData.get(2) + requestData.get(3) + requestData.get(4) + requestData.get(5) + requestData.get(6);

			String rrn = (random.nextLong() + "").replace("-", "");
			String stan = (random.nextLong() + "").replace("-", "");

			String digestStr = reqPacket + rrn + stan + sharedKey;
			String authDigest = Base64.getEncoder().encodeToString(DigestUtils.sha256(digestStr));

			api.setReqMethod("GET");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("acquirerid", acquirerid);
			reqPropertyMap.put("rrn", rrn);
			reqPropertyMap.put("stan", stan);
			reqPropertyMap.put("mti", mti);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("authDigest", authDigest);
			api.setReqPropertyMap(reqPropertyMap);

			String limit = requestData.get(7);
			String offset = requestData.get(8);

			// payout/agents?agenttype={0}&countrycode={1}&currencycode={2}&deliverymode={3}&transfertype={4}
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), requestData.get(2), requestData.get(3), requestData.get(4), requestData.get(5), requestData.get(6)));

			if (limit != null && offset != null && !limit.isEmpty() && !offset.isEmpty()) {
				api.setApiUrl(new StringBuilder(api.getApiUrl()).append("&limit=").append(limit).append("&offset=").append(offset).toString());
			}

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBody()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(api.getApiUrl()); // requestUrl
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				Logger.log("\n 304 api.getApiUrl() : " + api.getApiUrl()+"\n api.getRequestBody():"+api.getRequestBody() + "\n reqRespData: " + reqRespData, callerFileName, logFileName, null, Logger.DEBUG, groupId);
				insertResult = insertAlfaNowData(reqRespData);
				api.setReqId("" + insertResult);
			} catch (Throwable t) {
				Logger.log("Error while calling insertAlfaNowData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("API is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("\n 319 resposne  apiResp :" + apiResp, callerFileName, logFileName, null, Logger.DEBUG, groupId);

				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
							Logger.log("\n 330 groupId :" + groupId + " userId: " + userId + "\n parsedResponse: " + parsedResponse , callerFileName, logFileName, null, Logger.DEBUG, groupId);
							updatePayoutAgentsInTable(groupId, userId, parsedResponse);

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
				Logger.log("\n 346 parsedResponse :" + parsedResponse + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
					updateResult = updateAlfaNowData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateAlfaNowData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update AlfaNow Integration data end
				Logger.log("\n 365 updateAlfaNowData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	public Map<String, Object> getPayoutAgentBranches(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "ALFANOW_GET_PAYOUT_AGENT_BRANCHES";
		String methodName = "getPayoutAgentBranches";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String acquirerid = "", sharedKey = "", channel = "", mti = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, API_NAME_FOR_PROPERTIES);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				acquirerid = propMap.get("acquirerid") == null ? "" : propMap.get("acquirerid");
				sharedKey = propMap.get("sharedKey") == null ? "" : propMap.get("sharedKey");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				mti = propMap.get("mti") == null ? "" : propMap.get("mti");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			SecureRandom random = new SecureRandom();

			// deliverymode + payout_agent_id
			String reqPacket = requestData.get(2) + requestData.get(3);

			String rrn = (random.nextLong() + "").replace("-", "");
			String stan = (random.nextLong() + "").replace("-", "");

			String digestStr = reqPacket + rrn + stan + sharedKey;
			String authDigest = Base64.getEncoder().encodeToString(DigestUtils.sha256(digestStr));

			api.setReqMethod("GET");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("acquirerid", acquirerid);
			reqPropertyMap.put("rrn", rrn);
			reqPropertyMap.put("stan", stan);
			reqPropertyMap.put("mti", mti);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("authDigest", authDigest);
			api.setReqPropertyMap(reqPropertyMap);

			String limit = requestData.get(4);
			String offset = requestData.get(5);
			String payoutagentid = requestData.get(3);
			// payout/agent/branches?deliverymode=BT&payoutagentid=1&limit=100000
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), requestData.get(2), payoutagentid));

			if (limit != null && offset != null && !limit.isEmpty() && !offset.isEmpty()) {
				api.setApiUrl(new StringBuilder(api.getApiUrl()).append("&limit=").append(limit).append("&offset=").append(offset).toString());
			}

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBody()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(api.getApiUrl()); // requestUrl
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				Logger.log("\n 468 api.getApiUrl() Branch : " + api.getApiUrl()+"\napi.getRequestBody():"+api.getRequestBody(), callerFileName, logFileName, null, Logger.DEBUG, groupId);
				insertResult = insertAlfaNowData(reqRespData);
				api.setReqId("" + insertResult);
			} catch (Throwable t) {
				Logger.log("Error while calling insertAlfaNowData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("\n 474 insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}
				Logger.log("\n 482  apiResp : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);
				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
							Logger.log("\n 492  parsedResponse : " + parsedResponse + " payoutagentid: " + payoutagentid, callerFileName, logFileName, null, Logger.INFO, groupId);
							updatePayoutAgentsBranchesInTable(groupId, userId, parsedResponse, payoutagentid);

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
				reqRespData.add(apiResp); // response
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateAlfaNowData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateAlfaNowData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update AlfaNow Integration data end
				Logger.log("\n 527 updateAlfaNowData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("\n 533 final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);
		apiRespMap.put("apiResp", apiResp);

		return apiRespMap;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public Map<String, Object> transactionInitialize(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "ALFANOW_TRANSACTION_INITIALIZE";
		String methodName = "transactionInitialize";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String acquirerid = "", sharedKey = "", channel = "", mti = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, API_NAME_FOR_PROPERTIES);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				acquirerid = propMap.get("acquirerid") == null ? "" : propMap.get("acquirerid");
				sharedKey = propMap.get("sharedKey") == null ? "" : propMap.get("sharedKey");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				mti = propMap.get("mti") == null ? "" : propMap.get("mti");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			SecureRandom random = new SecureRandom();

			String sendtoken = (random.nextLong() + "").replace("-", "");
			String rrn = (random.nextLong() + "").replace("-", "");
			String stan = (random.nextLong() + "").replace("-", "");

			String digestStr = sendtoken + rrn + stan + sharedKey;
			String authDigest = Base64.getEncoder().encodeToString(DigestUtils.sha256(digestStr));

			api.setReqMethod("GET");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("acquirerid", acquirerid);
			reqPropertyMap.put("rrn", rrn);
			reqPropertyMap.put("stan", stan);
			reqPropertyMap.put("mti", mti);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("authDigest", authDigest);
			api.setReqPropertyMap(reqPropertyMap);

			// transactions/initialize?payout_agent_id={0}&deliverymode={1}
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), requestData.get(2), requestData.get(3)));

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBody()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(api.getApiUrl()); // requestUrl
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertAlfaNowData(reqRespData);
				api.setReqId("" + insertResult);
			} catch (Throwable t) {
				Logger.log("Error while calling insertAlfaNowData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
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
				reqRespData.add(apiResp); // response
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateAlfaNowData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateAlfaNowData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update AlfaNow Integration data end
				Logger.log("updateAlfaNowData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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
	public Map<String, Object> transactionValidation(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		Logger.log("In transactionValidation  : for requestData :" + requestData, callerFileName, logFileName, null, Logger.INFO, groupId);

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "ALFANOW_TRANSACTION_VALIDATION";
		String methodName = "transactionValidation";
		
		Logger.log("In transactionValidation  :" + apiName + ": methodName :"+methodName+"\nrequestData :"+requestData, callerFileName, logFileName, null, Logger.INFO, groupId);

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		

		if ("Y".equals(api.getIntgCallFlag())) {
			String acquirerid = "", sharedKey = "", channel = "", mti = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, API_NAME_FOR_PROPERTIES);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("In transactionValidation  :propMap = " + propMap, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (null != propMap && propMap.size() > 0) {
				acquirerid = propMap.get("acquirerid") == null ? "" : propMap.get("acquirerid");
				sharedKey = propMap.get("sharedKey") == null ? "" : propMap.get("sharedKey");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				mti = propMap.get("mti") == null ? "" : propMap.get("mti");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			SecureRandom random = new SecureRandom();

			// destinationamount+ sourceamount+ totalpayinamount
			String reqPacket = requestData.get(41) + requestData.get(40) + requestData.get(42);

			String rrn = (random.nextLong() + "").replace("-", "");
			String stan = (random.nextLong() + "").replace("-", "");
			
			Logger.log("reqPacket :" + reqPacket + ":rrn = "+rrn+" :stan = "+stan, callerFileName, logFileName, null, Logger.INFO, groupId);

			String digestStr = reqPacket + rrn + stan + sharedKey;
			String authDigest = Base64.getEncoder().encodeToString(DigestUtils.sha256(digestStr));
			
			Logger.log("digestStr :" + digestStr + ":authDigest = "+authDigest, callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setReqMethod("GET");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("acquirerid", acquirerid);
			reqPropertyMap.put("rrn", rrn);
			reqPropertyMap.put("stan", stan);
			reqPropertyMap.put("mti", mti);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("authDigest", authDigest);
			api.setReqPropertyMap(reqPropertyMap);

			String acctype = "SA"; // requestData.get(35); // for now we will keep this as savings
			String deliveryMode = requestData.get(36);
			if (deliveryMode != null && !deliveryMode.isEmpty()) {
				// BT: Direct bank Transfer -- check if its DC then send BT, CP/CIP then send CP
				if (deliveryMode.equals("DC")) {
					deliveryMode = "BT";
				} else if (deliveryMode.equals("CP")) {
					deliveryMode = "CP";
				}
			}
			
			Logger.log("deliveryMode :" + deliveryMode, callerFileName, logFileName, null, Logger.INFO, groupId);

			try {
				String utf8 = "UTF-8";

				String urlWithData = java.text.MessageFormat.format(api.getApiUrl(), URLEncoder.encode(requestData.get(2), utf8), // SenEnglishName
						URLEncoder.encode(requestData.get(3), utf8), // SenArabicName
						requestData.get(4), // SenCountryOfBirth
						requestData.get(5), // SenDateOfBirth
						requestData.get(6), // SenIdDateOfExpiry
						requestData.get(7), // SenIdDateOfIssue
						requestData.get(8), // SenEmailId
						URLEncoder.encode(requestData.get(9), utf8), // SenEmployerName
						URLEncoder.encode(requestData.get(10), utf8), // SenEngAddress
						URLEncoder.encode(requestData.get(11), utf8), // SenEngCity
						requestData.get(12), // SenEngPoBox
						requestData.get(13), // SenGender
						requestData.get(14), // SenIddCode
						requestData.get(15), // SenIdNo
						requestData.get(16), // SenIdType
						requestData.get(17), // SenMobilePhone
						requestData.get(18), // SenNationality
						URLEncoder.encode(requestData.get(19), utf8), // SenOccupation
						requestData.get(20), // SenPlaceOfIssue
						requestData.get(21), // BenAccountNo
						URLEncoder.encode(requestData.get(22), utf8), // BenAddress
						URLEncoder.encode(requestData.get(23), utf8), // BenArabicName
						requestData.get(24), // BenCity
						requestData.get(25), // BenContactNo
						requestData.get(26), // BenDob
						requestData.get(27), // BenEmail
						URLEncoder.encode(requestData.get(28), utf8), // BenEnglishName
						requestData.get(29), // BenGender
						requestData.get(30), // BenIdno
						requestData.get(31), // BenIdType
						requestData.get(32), // BenNationality
						requestData.get(33), // BenRelation
						requestData.get(34), // Bentype
						acctype, // AccType
						deliveryMode, // DeliveryMode
						requestData.get(37), // PayoutAgentId
						requestData.get(38), // PayoutAgentBranchId = payoutbranchid {use this while calling API}
						requestData.get(39), // Rate
						requestData.get(40), // SourceAmount
						requestData.get(41), // DestinationAmount
						requestData.get(42), // TotalPayinAmount
						requestData.get(43), // TransactionPurpose
						requestData.get(44), // FundSource
						requestData.get(45) // TrxownerType

						
						

				);

				Logger.log("urlWithData :" + urlWithData, callerFileName, logFileName, null, Logger.INFO, groupId);
				
				// API data may contain space, so encoding is required
				api.setApiUrl(urlWithData.replace("+", "%20"));
			} catch (Throwable t) {
				Logger.log("Error occurred while encoding URL" + api.getApiUrl(), callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);
			
			Logger.log("systemTraceAuditNumber :" + systemTraceAuditNumber, callerFileName, logFileName, null, Logger.INFO, groupId);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBody()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(api.getApiUrl()); // requestUrl
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId
			
			Logger.log("reqRespData :" + reqRespData, callerFileName, logFileName, null, Logger.INFO, groupId);

			int insertResult = -1;
			try {
				insertResult = insertAlfaNowData(reqRespData);
				api.setReqId("" + insertResult);
			} catch (Throwable t) {
				Logger.log("Error while calling insertAlfaNowData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("API is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("resposne :"+apiResp+" requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							apiRespMap.put("responsecode", parsedResponse.has("responsecode") ? parsedResponse.getString("responsecode") : "");
							apiRespMap.put("responsedata", parsedResponse.has("responsedata") ? parsedResponse.getString("responsedata") : "");
							apiRespMap.put("tokenexpiry", parsedResponse.has("tokenexpiry") ? parsedResponse.getString("tokenexpiry") : "");
							apiRespMap.put("transactiontokenno", parsedResponse.has("transactiontokenno") ? parsedResponse.getString("transactiontokenno") : "");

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
				reqRespData.add(apiResp); // response
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateAlfaNowData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateAlfaNowData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update AlfaNow Integration data end
				Logger.log("updateAlfaNowData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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
	public Map<String, Object> transactionConfirmation(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "ALFANOW_TRANSACTION_CONFIRMATION";
		String methodName = "transactionConfirmation";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String acquirerid = "", sharedKey = "", channel = "", mti = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, API_NAME_FOR_PROPERTIES);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				acquirerid = propMap.get("acquirerid") == null ? "" : propMap.get("acquirerid");
				sharedKey = propMap.get("sharedKey") == null ? "" : propMap.get("sharedKey");
				channel = propMap.get("channel") == null ? "" : propMap.get("channel");
				mti = propMap.get("mti") == null ? "" : propMap.get("mti");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			SecureRandom random = new SecureRandom();

			String transactionTokenNo = requestData.get(2);
			String rrn = (random.nextLong() + "").replace("-", "");
			String stan = (random.nextLong() + "").replace("-", "");

			String digestStr = transactionTokenNo + rrn + stan + sharedKey;
			String authDigest = Base64.getEncoder().encodeToString(DigestUtils.sha256(digestStr));

			api.setReqMethod("GET");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("acquirerid", acquirerid);
			reqPropertyMap.put("rrn", rrn);
			reqPropertyMap.put("stan", stan);
			reqPropertyMap.put("mti", mti);
			reqPropertyMap.put("channel", channel);
			reqPropertyMap.put("authDigest", authDigest);
			api.setReqPropertyMap(reqPropertyMap);

			// transaction/confirm?transactiontokenno={0}
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), requestData.get(2)));

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBody()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(api.getApiUrl()); // requestUrl
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertAlfaNowData(reqRespData);
				api.setReqId("" + insertResult);
			} catch (Throwable t) {
				Logger.log("Error while calling insertAlfaNowData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				// parse the response
				JSONObject parsedResponse = null;
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						parsedResponse = new JSONObject(apiResp);

						if (null != parsedResponse && parsedResponse.length() > 0) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";

							apiRespMap.put("responsecode", parsedResponse.has("responsecode") ? parsedResponse.getString("responsecode") : "");
							apiRespMap.put("responsedata", parsedResponse.has("responsedata") ? parsedResponse.getString("responsedata") : "");
							apiRespMap.put("tranasctionreferenceno", parsedResponse.has("tranasctionreferenceno") ? parsedResponse.getString("tranasctionreferenceno") : "");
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
				reqRespData.add(apiResp); // response
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateAlfaNowData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateAlfaNowData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update AlfaNow Integration data end
				Logger.log("updateAlfaNowData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

	private void updatePayoutAgentsInTable(String groupId, String userId, JSONObject parsedResponse) {
		Logger.log("updatePayoutAgentsInTable started.", callerFileName, logFileName, null, Logger.INFO, groupId);
		try {
			JSONArray dataArray = parsedResponse.getJSONArray("items");

			if (dataArray.length() > 0) {

				Map<String, AlfaNowPayoutAgentDTO> payoutAgentsMap = new HashMap<>();
				for (int i = 0; i < dataArray.length(); i++) {
					JSONObject object = dataArray.getJSONObject(i);
					String payout_agent_id = object.has("payout_agent_id") && !object.isNull("payout_agent_id") ? object.getLong("payout_agent_id") + "" : "";
					String agent_name = object.has("agent_name") && !object.isNull("agent_name") ? object.getString("agent_name") : "";
					String country_code = object.has("country_code") && !object.isNull("country_code") ? object.getString("country_code") : "";
					String payout_currency = object.has("payout_currency") && !object.isNull("payout_currency") ? object.getString("payout_currency") : "";
					String agent_type_code = object.has("agent_type_code") && !object.isNull("agent_type_code") ? object.getString("agent_type_code") : "";
					String agent_type = object.has("agent_type") && !object.isNull("agent_type") ? object.getString("agent_type") : "";
					String transfer_type = object.has("transfer_type") && !object.isNull("transfer_type") ? object.getString("transfer_type") : "";
					String swift_identifier = object.has("swift_identifier") && !object.isNull("swift_identifier") ? object.getString("swift_identifier") : "";
					String authority_identifier = object.has("authority_identifier") && !object.isNull("authority_identifier") ? object.getString("authority_identifier") : "";
					String alt_code_1 = object.has("alt_code_1") && !object.isNull("alt_code_1") ? object.getString("alt_code_1") : "";
					String last_updated = object.has("last_updated") && !object.isNull("last_updated") ? object.getString("last_updated") : "";
					String cashpickup_status = object.has("cashpickup_status") && !object.isNull("cashpickup_status") ? object.getString("cashpickup_status") : "";
					String banktransfer_status = object.has("banktransfer_status") && !object.isNull("banktransfer_status") ? object.getString("banktransfer_status") : "";
					String instanttransfer_status = object.has("instanttransfer_status") && !object.isNull("instanttransfer_status") ? object.getString("instanttransfer_status") : "";
					String billpayment_status = object.has("billpayment_status") && !object.isNull("billpayment_status") ? object.getString("billpayment_status") : "";
					String wallettransfer_status = object.has("wallettransfer_status") && !object.isNull("wallettransfer_status") ? object.getString("wallettransfer_status") : "";
					String cardpayment_status = object.has("cardpayment_status") && !object.isNull("cardpayment_status") ? object.getString("cardpayment_status") : "";
					String doortodoor_status = object.has("doortodoor_status") && !object.isNull("doortodoor_status") ? object.getString("doortodoor_status") : "";
					String bill_enquiry_available = object.has("bill_enquiry_available") && !object.isNull("bill_enquiry_available") ? object.getString("bill_enquiry_available") : "";
					String account_enquiry_available = object.has("account_enquiry_available") && !object.isNull("account_enquiry_available") ? object.getString("account_enquiry_available") : "";
					String filter = object.has("filter") && !object.isNull("filter") ? object.getString("filter") : "";

					payoutAgentsMap.put(payout_agent_id, new AlfaNowPayoutAgentDTO(payout_agent_id, agent_name, country_code, payout_currency, agent_type_code, agent_type, transfer_type, swift_identifier, authority_identifier, alt_code_1, last_updated, cashpickup_status, banktransfer_status, instanttransfer_status, billpayment_status,
							wallettransfer_status, cardpayment_status, doortodoor_status, bill_enquiry_available, account_enquiry_available, filter));
				}

				if (payoutAgentsMap.isEmpty()) {
					Logger.log("payoutAgentsMap is null, nothing saved in rates table.", callerFileName, logFileName, null, Logger.INFO, groupId);
					return;
				}

				ArrayList<String> quries = new ArrayList<>();
				ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
				ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();

				ArrayList<Object> params = new ArrayList<>();
				ArrayList<Integer> paramTypes = new ArrayList<>();
				
				// delete all query
				/*
				quries.add("DELETE FROM PayoutAgents");
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				*/

				// insert all bulk queries
				for (Map.Entry<String, AlfaNowPayoutAgentDTO> entry : payoutAgentsMap.entrySet()) {

					AlfaNowPayoutAgentDTO payoutAgent = entry.getValue();

					params = new ArrayList<>();
					paramTypes = new ArrayList<>();

					StringBuffer insQry = new StringBuffer();
					insQry.append(" INSERT INTO	PayoutAgents (		");
					insQry.append("payout_agent_id				 ,		");
					insQry.append("agent_name					 ,		");
					insQry.append("country_code					 ,		");
					insQry.append("payout_currency				 ,		");
					insQry.append("agent_type_code				 ,		");
					insQry.append("agent_type					 ,		");
					insQry.append("transfer_type				 ,		");
					insQry.append("swift_identifier				 ,		");
					insQry.append("authority_identifier			 ,		");
					insQry.append("alt_code_1					 ,		");
					insQry.append("last_updated					 ,		");
					insQry.append("cashpickup_status			 ,		");
					insQry.append("banktransfer_status			 ,		");
					insQry.append("instanttransfer_status		 ,		");
					insQry.append("billpayment_status			 ,		");
					insQry.append("wallettransfer_status		 ,		");
					insQry.append("cardpayment_status			 ,		");
					insQry.append("doortodoor_status			 ,		");
					insQry.append("bill_enquiry_available		 ,		");
					insQry.append("account_enquiry_available	 ,		");
					insQry.append("filter						 )		");
					insQry.append(" VALUES								");
					insQry.append("(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");

					params.add(payoutAgent.getPayout_agent_id());
					paramTypes.add(0); // double type
					params.add(payoutAgent.getAgent_name());
					paramTypes.add(0);
					params.add(payoutAgent.getCountry_code());
					paramTypes.add(0);
					params.add(payoutAgent.getPayout_currency());
					paramTypes.add(0);
					params.add(payoutAgent.getAgent_type_code());
					paramTypes.add(0);
					params.add(payoutAgent.getAgent_type());
					paramTypes.add(0);
					params.add(payoutAgent.getTransfer_type());
					paramTypes.add(0);
					params.add(payoutAgent.getSwift_identifier());
					paramTypes.add(0);
					params.add(payoutAgent.getAuthority_identifier());
					paramTypes.add(0);
					params.add(payoutAgent.getAlt_code_1());
					paramTypes.add(0);
					params.add(payoutAgent.getLast_updated());
					paramTypes.add(0);
					params.add(payoutAgent.getCashpickup_status());
					paramTypes.add(0);
					params.add(payoutAgent.getBanktransfer_status());
					paramTypes.add(0);
					params.add(payoutAgent.getInstanttransfer_status());
					paramTypes.add(0);
					params.add(payoutAgent.getBillpayment_status());
					paramTypes.add(0);
					params.add(payoutAgent.getWallettransfer_status());
					paramTypes.add(0);
					params.add(payoutAgent.getCardpayment_status());
					paramTypes.add(0);
					params.add(payoutAgent.getDoortodoor_status());
					paramTypes.add(0);
					params.add(payoutAgent.getBill_enquiry_available());
					paramTypes.add(0);
					params.add(payoutAgent.getAccount_enquiry_available());
					paramTypes.add(0);
					params.add(payoutAgent.getFilter());
					paramTypes.add(0);

					// add bulk add queries
					quries.add(insQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}

				try {
					Logger.log("\n 1227 quries :" + quries + " paramsList: " + paramsList , callerFileName, logFileName, null, Logger.INFO, groupId);
					repository.executeBatch(quries, paramsList, paramTypesList, groupId);
				} catch (Throwable t) {
					Logger.log("Error in updatePayoutAgentsInTable", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}
			} else {
				Logger.log("No result to found, nothing saved in rates table.", callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in updatePayoutAgentsInTable", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		}
	}

	private void updatePayoutAgentsBranchesInTable(String groupId, String userId, JSONObject parsedResponse, String payoutagentid) {
		 Logger.log("updatePayoutAgentsBranchesInTable started:"+payoutagentid, callerFileName, logFileName, null, Logger.DEBUG, groupId);
		try {
			JSONArray dataArray = parsedResponse.getJSONArray("items");

			if (dataArray.length() > 0) {

				Map<String, AlfaNowPayoutAgentBranchDTO> payoutAgentBranchesMap = new HashMap<>();
				for (int i = 0; i < dataArray.length(); i++) {
					JSONObject object = dataArray.getJSONObject(i);
					String payout_agent_id = object.has("payout_agent_id") && !object.isNull("payout_agent_id") ? object.getLong("payout_agent_id") + "" : "";
					String payout_agent_branch_id = object.has("payout_agent_branch_id") && !object.isNull("payout_agent_branch_id") ? object.getLong("payout_agent_branch_id") + "" : "";
					String branch_name = object.has("branch_name") && !object.isNull("branch_name") ? object.getString("branch_name") : "";
					String branch_address = object.has("branch_address") && !object.isNull("branch_address") ? object.getString("branch_address") : "";
					String branch_city = object.has("branch_city") && !object.isNull("branch_city") ? object.getString("branch_city") : "";
					String branch_district = object.has("branch_district") && !object.isNull("branch_district") ? object.getString("branch_district") : "";
					String branch_state = object.has("branch_state") && !object.isNull("branch_state") ? object.getString("branch_state") : "";
					String contact_no = object.has("contact_no") && !object.isNull("contact_no") ? object.getString("contact_no") : "";
					String status = object.has("status") && !object.isNull("status") ? object.getString("status") : "";
					String bank_identifier = object.has("bank_identifier") && !object.isNull("bank_identifier") ? object.getString("bank_identifier") : "";
					String swift_identifier = object.has("swift_identifier") && !object.isNull("swift_identifier") ? object.getString("swift_identifier") : "";
					String authority_identifier = object.has("authority_identifier") && !object.isNull("authority_identifier") ? object.getString("authority_identifier") : "";
					String cashpickup_available = object.has("cashpickup_available") && !object.isNull("cashpickup_available") ? object.getString("cashpickup_available") : "";
					String banktransfer_available = object.has("banktransfer_available") && !object.isNull("banktransfer_available") ? object.getString("banktransfer_available") : "";
					String wallettransfer_available = object.has("wallettransfer_available") && !object.isNull("wallettransfer_available") ? object.getString("wallettransfer_available") : "";
					String doortodoor_available = object.has("doortodoor_available") && !object.isNull("doortodoor_available") ? object.getString("doortodoor_available") : "";
					String billpayment_available = object.has("billpayment_available") && !object.isNull("billpayment_available") ? object.getString("billpayment_available") : "";
					String cardpayment_available = object.has("cardpayment_available") && !object.isNull("cardpayment_available") ? object.getString("cardpayment_available") : "";
					String last_update = object.has("last_update") && !object.isNull("last_update") ? object.getString("last_update") : "";
					String filter = object.has("filter") && !object.isNull("filter") ? object.getString("filter") : "";

					if(!"".equals(authority_identifier))
						 Logger.log("\n 1272 authority_identifier:"+authority_identifier+"\n payout_agent_id:"+payout_agent_id+"\npayout_agent_branch_id:"+payout_agent_branch_id, callerFileName, "payBranch", null, Logger.DEBUG, groupId);
					
					Logger.log("\n 1274 authority_identifier:"+authority_identifier+"\n payout_agent_id:"+payout_agent_id+"\npayout_agent_branch_id:"+payout_agent_branch_id, callerFileName, logFileName, null, Logger.DEBUG, groupId);
					
					payoutAgentBranchesMap.put(payout_agent_branch_id, new AlfaNowPayoutAgentBranchDTO(payout_agent_id, payout_agent_branch_id, branch_name, branch_address, branch_city, branch_district, branch_state, contact_no, status, bank_identifier, swift_identifier, authority_identifier, cashpickup_available, banktransfer_available,
							wallettransfer_available, doortodoor_available, billpayment_available, cardpayment_available, last_update, filter));
				}

				if (payoutAgentBranchesMap.isEmpty()) {
					Logger.log("payoutAgentsMap is null, nothing saved in rates table.", callerFileName, logFileName, null, Logger.INFO, groupId);
					return;
				}

				ArrayList<String> quries = new ArrayList<>();
				ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
				ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();

				ArrayList<Object> params = new ArrayList<>();
				ArrayList<Integer> paramTypes = new ArrayList<>();

				// delete all query
				/*quries.add("DELETE FROM PayoutAgentBranches WHERE payout_agent_id = ? ");

				params.add(payoutagentid);
				paramTypes.add(0); // double type

				paramsList.add(params);
				paramTypesList.add(paramTypes);
				*/

				for (Map.Entry<String, AlfaNowPayoutAgentBranchDTO> entry : payoutAgentBranchesMap.entrySet()) {

					AlfaNowPayoutAgentBranchDTO payoutAgent = entry.getValue();

					params = new ArrayList<>();
					paramTypes = new ArrayList<>();

					StringBuffer insQry = new StringBuffer();
					insQry.append(" INSERT INTO	PayoutAgentBranches (		");
					insQry.append("payout_agent_id				,		");
					insQry.append("payout_agent_branch_id		,		");
					insQry.append("branch_name					,		");
					insQry.append("branch_address				,		");
					insQry.append("branch_city					,		");
					insQry.append("branch_district				,		");
					insQry.append("branch_state					,		");
					insQry.append("contact_no					,		");
					insQry.append("status						,		");
					insQry.append("bank_identifier				,		");
					insQry.append("swift_identifier				,		");
					insQry.append("authority_identifier			,		");
					insQry.append("cashpickup_available			,		");
					insQry.append("banktransfer_available		,		");
					insQry.append("wallettransfer_available		,		");
					insQry.append("doortodoor_available			,		");
					insQry.append("billpayment_available		,		");
					insQry.append("cardpayment_available		,		");
					insQry.append("last_update					,		");
					insQry.append("filter						)		");
					insQry.append(" VALUES								");
					insQry.append("(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");

					params.add(payoutAgent.getPayout_agent_id());
					paramTypes.add(0); // double type
					params.add(payoutAgent.getPayout_agent_branch_id());
					paramTypes.add(0); // double type
					params.add(payoutAgent.getBranch_name());
					paramTypes.add(0);
					params.add(payoutAgent.getBranch_address());
					paramTypes.add(0);
					params.add(payoutAgent.getBranch_city());
					paramTypes.add(0);
					params.add(payoutAgent.getBranch_district());
					paramTypes.add(0);
					params.add(payoutAgent.getBranch_state());
					paramTypes.add(0);
					params.add(payoutAgent.getContact_no());
					paramTypes.add(0);
					params.add(payoutAgent.getStatus());
					paramTypes.add(0);
					params.add(payoutAgent.getBank_identifier());
					paramTypes.add(0);
					params.add(payoutAgent.getSwift_identifier());
					paramTypes.add(0);
					params.add(payoutAgent.getAuthority_identifier());
					paramTypes.add(0);
					params.add(payoutAgent.getCashpickup_available());
					paramTypes.add(0);
					params.add(payoutAgent.getBanktransfer_available());
					paramTypes.add(0);
					params.add(payoutAgent.getWallettransfer_available());
					paramTypes.add(0);
					params.add(payoutAgent.getDoortodoor_available());
					paramTypes.add(0);
					params.add(payoutAgent.getBillpayment_available());
					paramTypes.add(0);
					params.add(payoutAgent.getCardpayment_available());
					paramTypes.add(0);
					params.add(payoutAgent.getLast_update());
					paramTypes.add(0);
					params.add(payoutAgent.getFilter());
					paramTypes.add(0);

					// add bulk add queries
					quries.add(insQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					Logger.log("In payoutAgent.getPayout_agent_branch_id :" + payoutAgent.getPayout_agent_branch_id() + " :: payoutAgent.getAuthority_identifier() :" + payoutAgent.getAuthority_identifier(), callerFileName, "payAgBch", null, Logger.DEBUG, groupId);
					Logger.log("\n 1380 In payoutAgent.getPayout_agent_branch_id :" + payoutAgent.getPayout_agent_branch_id() + " :: payoutAgent.getAuthority_identifier() :" + payoutAgent.getAuthority_identifier(), callerFileName, logFileName, null, Logger.DEBUG, groupId);
					// Logger.log("In updatePayoutAgentsBranchesInTable updQry :" + insQry + " :: params :" + params, callerFileName, logFileName, null, Logger.DEBUG, groupId);
				}

				try {
					Logger.log("\n 1385  In quries :" + quries + " paramsList: " + paramsList , callerFileName, logFileName, null, Logger.DEBUG, groupId);
					repository.executeBatch(quries, paramsList, paramTypesList, groupId);
				} catch (Throwable t) {
					Logger.log("Error in updatePayoutAgentsBranchesInTable", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}
			} else {
				Logger.log("No result to found, nothing saved in rates table.", callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in updatePayoutAgentsBranchesInTable", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		}
	}

	public ArrayList getDisbursementPayoutDetails(String groupId, String txnRefNo) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT                                         ");
		query.append("		t.txnRefNo, 			                    "); // 0
		query.append("		st.description,		                        "); // 1
		query.append("		t.bookingDate,	                            "); // 2
		query.append("		t.sendCurrencyCode,	                        "); // 3
		query.append("		t.sendAmount,                               "); // 4
		query.append("		t.recvCurrencyCode,		                    "); // 5
		query.append("		t.recvAmount,				                "); // 6
		query.append("		t.netRateApplied,				            "); // 7
		query.append("		t.purposeDesc,				                "); // 8
		query.append("		t.recvFirstName,				            "); // 9
		query.append("		t.recvMobileNo,				                "); // 10
		query.append("		t.recvAddress,				                "); // 11
		query.append("		t.recvCountry,				                "); // 12
		query.append("		t.recvMobileNo,				                "); // 13
		query.append("		t.txnAmtPayable,				            "); // 14
		query.append("		t. payModeType1,				            "); // 15
		query.append("		rc.receiveModeDesc,				            "); // 16
		query.append("		um.firstName,				                "); // 17
		query.append("		s.address1,				                    "); // 18
		query.append("		s.mobile,				                    "); // 19
		query.append("		s.countryCode,				                "); // 20
		query.append("		r.relationship,				                "); // 21
		query.append("		r.uniqueIdentifierType,			            "); // 22
		query.append("		r.uniqueIdentifierValue,				    "); // 23
		query.append("		r.recvCountryCode,				            "); // 24
		query.append("		t.agencyid,				                    "); // 25
		query.append("		b.BRANCHNAME,				                "); // 26
		query.append("		b.PARENTBRANCHID,			                "); // 27
		query.append("		t.expDeliveryDate,				            "); // 28
		query.append("		tsd.rgtn,				                    "); // 29
		query.append("		tsd.statusRemarks,				            "); // 30
		query.append("		tsd.statusCode,				                "); // 31
		query.append("		t.recvNickName				                "); // 32
		query.append(" FROM							                    ");
		query.append("		 Transactions t , TransactionStatusDetails tsd ,ReceiveMode rc, Sender s, Receiver r, ");
		query.append("       BRANCHMASTER b, Status st, usermaster um				        ");
		query.append("  WHERE t.rgtn = tsd.rgtn					                  ");
		query.append("	and tsd.statusCode IN ('202', '205')	            ");
		query.append("	and	t.txnRefNo = ?                      ");
		query.append("	and	t.recvGroupid = ?                      ");
		query.append("      and t.sendUserId = s.userId                 ");
		query.append(" and t.sendGroupId = s.groupId ");
		query.append("    and t.receiveModeCode = rc.receiveModeCode             ");
		query.append("     and t.branchid = b.BRANCHID                  ");
		query.append("    and t.agencyId = b.AGENCYID                   ");
		query.append("    and tsd.statusCode = st.statusCode             ");
		query.append("       AND t.recvGroupId = r.groupId            ");
		query.append("     AND t.recvUserId = r.userid                         ");
		query.append(" AND t.recvLoginId = r.loginId             ");
		query.append("     AND t.recvNickName = r.nickName          ");
		query.append("      and st.isActive='Y'          ");
		query.append("      and um.userId = s.userId        ");
		query.append("       and um.groupId = s.groupId         ");
		query.append("       AND tsd.recordStatus = 'A'        ");

		params.add(txnRefNo);
		paramTypes.add(0);

		params.add(groupId);
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getDisbursementPayoutDetails" + query + "\n Params : " + params, "disbursementPayout.jsp", "disbursementPayout", null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error in getDisbursementPayoutDetails" + query + "\n Params : " + params, "disbursementPayout.jsp", "disbursementPayout", t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}
		RGUtil.decryptRowData(result, 9, 10, 11, 17, 18, 19);

		return result;
	}

	public Map<String, String> updateDisbursementPayoutStatus(String groupId, String updatedBy, String rgtn, String statusCode, String statusRemarks, ArrayList RecvRequestAltDtlsData) {
		
		AlfaNowResponseDTO responseDTO = new AlfaNowResponseDTO();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		Map<String, String> apiRespMap = new HashMap<>();
		Logger.log( "\n 1489 In updateDisbursementPayoutStatus() \n groupId: " + groupId + " updatedBy : " + updatedBy + " rgtn : " + rgtn + " statusCode: " + statusCode + " statusRemarks: " + statusRemarks, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

		try {

			if (!"ALN".equalsIgnoreCase(groupId) || ( "ALN".equalsIgnoreCase(groupId) && "309".equalsIgnoreCase(statusCode) )) {

				updQry.append(" UPDATE	TransactionStatusDetails  SET 		");
				updQry.append("		statusCode			= ?,	        	");
				if (statusRemarks != null && !statusRemarks.isEmpty()) {
					updQry.append("		statusRemarks = statusRemarks + '-'+ ? ,");
				}
				updQry.append("		updatedBy			= ?,		        ");
				updQry.append("		updatedDate			= GETDATE()		    ");
				updQry.append("     WHERE  rgtn = ?                         ");
				updQry.append("  	AND recordStatus = 'A'					");

				params.add(statusCode);
				paramTypes.add(0);

				if (statusRemarks != null && !statusRemarks.isEmpty()) {
					params.add(statusRemarks);
					paramTypes.add(0);
				}

				params.add(updatedBy);
				paramTypes.add(0);
				if ("ALN".equalsIgnoreCase(groupId)) {					
					params.add(getRgtnFromTxnRefNo(groupId, rgtn));
					paramTypes.add(0);
				}else {
					params.add(rgtn);
					paramTypes.add(0);
				}
				
				if ("ALN".equalsIgnoreCase(groupId)) {	
					//AC - 1911
					updQry.append(" UPDATE Receiver SET 			");
					updQry.append(" 	dob = ?, gender = ?  		");
					updQry.append(" WHERE							");
					updQry.append(" 	userId = (select RecvUserId from transaction where sendGroupId = ? and rgtn = ? ) 			");
					updQry.append(" 	AND nickName = (select recvNickName from transaction where sendGroupId = ? and rgtn = ? ) 	");
					updQry.append("		AND groupId = ?				");
					
					params.add((String)RecvRequestAltDtlsData.get(5));
					paramTypes.add(0);
					params.add((String)RecvRequestAltDtlsData.get(9));
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);			
					params.add(rgtn);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);			
					params.add(rgtn);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);
				}
				
				
				try {

					// Logger.log("updateDisbursementPayoutStatus : " + updQry.toString() + "\n params " + params, "disbursementPayoutAction.jsp",  "disbursementPayoutAction", null, Logger.INFO);
					updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);

					Logger.log( "\n 1530 updateDisbursementPayoutStatus updQry " + updQry + "\n" + params + "\n updateResult: " + updateResult, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

					AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon = new AutoDisbFileTransmissionDaemon();

					if (updateResult > 0) {
						
						Logger.log( "\n 1547 updateRiskLimits rgtn " + rgtn , "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO, groupId);
						int updateRes = updateRiskLimits(groupId,rgtn);
						Logger.log( "\n 1546 updateRiskLimits rgtn " + rgtn + " updateRes: " + updateRes, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO, groupId);	
						
						if ("202".equalsIgnoreCase(statusCode))
							autoDisbFileTransmissionDaemon.sendTransactionApi(groupId, rgtn);

						if ("203".equalsIgnoreCase(statusCode))
							autoDisbFileTransmissionDaemon.receiveTransactionApi(groupId, rgtn);
						Logger.log("\n 1541 updateDisbursementPayoutStatus  ", "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);					
						apiRespMap.put("apiRespMsg", "Payout status updated successfully.");
						apiRespMap.put("apiRespStatus", "S");

						return apiRespMap;
					}
				} catch (Throwable t) {
					Logger.log("Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp",
							"disbursementPayoutAction", t, Logger.CRITICAL);

					updateResult = -1;
					Logger.log("\n 2460 updateDisbursementPayoutStatus  ", "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
					apiRespMap.put("apiRespMsg", "Failed to update payout status.");
					apiRespMap.put("apiRespStatus", "F");

					return apiRespMap;
				}

			} else {
				String txnRefNo = "";
				String msg = "";
				

				try {
					if ("ALN".equalsIgnoreCase(groupId)) {
						txnRefNo = getTxnRefNoFromRgtn(groupId, rgtn);
					}
					Logger.log("\n 1496 txnRefNo : "+txnRefNo+" :: rgtn : " + rgtn, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
				} catch (Throwable t) {
					Logger.log("Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
				}
				
				ArrayList getTxnDetailsLst = new ArrayList();
				int txnStatus = 0;
				try {
					getTxnDetailsLst = getDisbursementPayoutDetails4(txnRefNo, groupId);
					Logger.log( "\n 1563 getDisbursementPayoutDetails3  \n getTxnDetailsLst : " + getTxnDetailsLst.size(), "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);

					if (getTxnDetailsLst != null && getTxnDetailsLst.size() > 0) {
						String[] temp3 = (String[]) getTxnDetailsLst.get(0);
						txnStatus = temp3[0] == null ? 0 : Integer.parseInt(temp3[0]);
					}
				} catch (Throwable t) {
					Logger.log("Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
				}
				
				Logger.log("\n 1574 getTxnDetailsLst.size() : "+ getTxnDetailsLst.size() +" txnStatus : " + txnStatus , "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);	
				
				if (getTxnDetailsLst != null && getTxnDetailsLst.size() > 0 && txnStatus != 0) {
					if(203 == txnStatus && "ALN".equalsIgnoreCase(groupId)){
						// 203 Transaction is already Paid
						msg = "TRANSACTION IS ALREADY PAID";
						updateResult = -1;
						Logger.log("\n 1590 updateDisbursementPayoutStatus  msg : " + msg, "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
						apiRespMap.put("apiRespMsg", "" + msg);
						apiRespMap.put("apiRespStatus", "F");
						apiRespMap.put("rtrnErrorCode", "40346");

						return apiRespMap; 
					}else if((303 == txnStatus || 307 == txnStatus || 309 == txnStatus)  && "ALN".equalsIgnoreCase(groupId) ){
						// Transaction is already cancelled
						msg = "TRANSACTION IS ALREADY CANCELLED";
						updateResult = -1;
						Logger.log("\n 1598 updateDisbursementPayoutStatus msg: " + msg , "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
						apiRespMap.put("apiRespMsg", "" + msg);
						apiRespMap.put("apiRespStatus", "F");
						apiRespMap.put("rtrnErrorCode", "40346");

						return apiRespMap;
					}else{
						// OLD logic 						
					Logger.log("\n 1608 txnStatus : " + txnStatus , "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);	
					}
				}else {
					Logger.log("\n 2835 " , "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO); 
					msg = "No record found for given ATN, please contact Alfanow Support.";
					updateResult = -1;
					Logger.log("\n 1610 updateDisbursementPayoutStatus msg: " + msg, "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
					apiRespMap.put("apiRespMsg", "" + msg);
					apiRespMap.put("apiRespStatus", "F");
					apiRespMap.put("rtrnErrorCode", "40346");

					return apiRespMap;
				}
				
				ArrayList getRgtnData = new ArrayList();
				ArrayList commissionInputData = new ArrayList();
				String isAnywherePayout="",branchId="",resBranchId="",txnRecvAgencyId="", recvAgencyId="", tellerBranchCountry = "", txnRecvCountryCode = "",receiveModeCode="",recvBranchId="";
				String agencyIdP="",sendCountryCodeP="",sendCurrencyCodeP="",recvCountryCodeP="",recvCurrencyCodeP="",processingPartnerP="",sendRoleIdP		="",receiveModeCodeP="",rgtnP="",sendAmountP = "", recvAmountP = "",sendUserIdP = "", remUserId = "";

				try
				{
					
					if(!"".equals(txnRefNo))
						getRgtnData = getRGTN2(txnRefNo, groupId);
					
					Logger.log("\n 1789 getRgtnData  : " + getRgtnData.size() , "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
					if(getRgtnData != null && getRgtnData.size() > 0)
					{
						for(int i=0;i<getRgtnData.size();i++)
						{
							String [] temp1	= (String [])getRgtnData.get(i);
										
							agencyIdP				= (temp1[0]  == null) ? ""  :temp1[0];
							sendCountryCodeP		= (temp1[1]  == null) ? ""  :temp1[1];
							sendCurrencyCodeP		= (temp1[2]  == null) ? ""  :temp1[2];
							recvCountryCodeP		= (temp1[3]  == null) ? ""  :temp1[3];
							recvCurrencyCodeP		= (temp1[4]  == null) ? ""  :temp1[4];
							processingPartnerP		= (temp1[5]  == null) ? ""  :temp1[5];
							sendRoleIdP				= (temp1[6]  == null) ? ""  :temp1[6];
							receiveModeCodeP		= (temp1[7]  == null) ? ""  :temp1[7];
							rgtnP					= (temp1[8]  == null) ? ""  :temp1[8];
							sendAmountP				= (temp1[9]  == null) ? ""  :temp1[9];
							recvAmountP				= (temp1[10]  == null) ? ""  :temp1[10];
							remUserId				= (temp1[11]  == null) ? ""  :temp1[11]; 
							
							Logger.log("\n 1655 2021 agencyIdP : " + agencyIdP + "\n sendCountryCodeP : " + sendCountryCodeP + "\n sendCurrencyCodeP : " + sendCurrencyCodeP + "\n recvCountryCodeP : " + recvCountryCodeP + "\n recvCurrencyCodeP : " + recvCurrencyCodeP + "\n processingPartnerP : " + processingPartnerP + "\n sendRoleIdP : " + sendRoleIdP + "\n receiveModeCodeP : " + receiveModeCodeP + "\n rgtnP : " + rgtnP + "\n sendAmountP : " + sendAmountP + "\n recvAmountP : " + recvAmountP + "\n remUserId : " + remUserId + "\n getEntityId :" + agencyIdP, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
							
							commissionInputData.add(agencyIdP);
							commissionInputData.add(sendCountryCodeP);
							commissionInputData.add(sendCurrencyCodeP);
							commissionInputData.add(recvCountryCodeP);
							commissionInputData.add(recvCurrencyCodeP);
							commissionInputData.add(processingPartnerP);
							//commissionInputData.add(user_info.getEntityId());
							//commissionInputData.add(agencyIdP);
							commissionInputData.add(receiveModeCodeP);
							commissionInputData.add(groupId);
							commissionInputData.add(remUserId);
							commissionInputData.add(sendAmountP);
							commissionInputData.add(recvAmountP);
							commissionInputData.add(rgtnP);
							
							
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in getRgtnData ", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
				}

				String checkCommissionRes = "", checkAmountAndCountDef = "",checkAmountAndCountDefRecv = "";
				
				Logger.log("\n 1837 txnRefNo : " + txnRefNo + " msg: " + msg, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);	
				try{
					if(!"".equals(txnRefNo))
					{
						Logger.log("\n 1687 2021 commissionReqData : " + commissionInputData, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
						com.api.remitGuru.webapi.service.ComissionManagemrntThreadExecution comissionManagemrntThreadExecution = new com.api.remitGuru.webapi.service.ComissionManagemrntThreadExecution();
						com.api.remitGuru.webapi.entity.ExchangeRateRequestDTO exRateAPIReqDto = new com.api.remitGuru.webapi.entity.ExchangeRateRequestDTO();
						
						Logger.log("\n 1845 txnRefNo : " + txnRefNo + " msg: " + msg, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);	
						checkCommissionRes = comissionManagemrntThreadExecution.checkForCommissionDefination(commissionInputData, exRateAPIReqDto);
						
						Logger.log("checkCommissionRes :"+checkCommissionRes, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
						
						Logger.log("\n 1849 txnRefNo : " + txnRefNo + " msg: " + msg, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);	
						if("NO_DEFINATION_FOUND".equalsIgnoreCase(checkCommissionRes))
						{
							checkAmountAndCountDef = comissionManagemrntThreadExecution.checkAmountAndCountDef(commissionInputData, exRateAPIReqDto);
							
							Logger.log("checkAmountAndCountDef :"+checkAmountAndCountDef, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
									
								Logger.log("checkAmountAndCountDef :"+checkAmountAndCountDef+"\n checkCommissionRes : "+checkCommissionRes, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
								checkAmountAndCountDefRecv = comissionManagemrntThreadExecution.checkAmountAndCountDefForRecvMoney(commissionInputData);
								Logger.log("checkAmountAndCountDef :"+checkAmountAndCountDef+"\n checkCommissionRes : "+checkCommissionRes + "\n checkAmountAndCountDefRecv : " + checkAmountAndCountDefRecv, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
						}
						Logger.log("\n 1860 txnRefNo : " + txnRefNo + " checkCommissionRes: " + checkCommissionRes + " checkAmountAndCountDefRecv: " + checkAmountAndCountDefRecv + " msg: " + msg, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);	
						
						if("NO_DEFINATION_FOUND".equalsIgnoreCase(checkCommissionRes) && "NO_DEFINATION_FOUND".equalsIgnoreCase(checkAmountAndCountDefRecv))
						{
							Logger.log("1692 ", "disbursementPayout.jsp", "disbursementPayout", null, Logger.INFO);
							msg="NO_DEFINATION_FOUND";
						}
					}
					Logger.log("\n 1865 txnRefNo : " + txnRefNo + " msg: " + msg, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);	
				}
				catch(Throwable t)
				{
					Logger.log("Error in comissionManagemrntThreadExecution.checkAmountAndCountDef ", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL); 
				}
			 
				Logger.log("\n 1693 txnRefNo : " + txnRefNo + " msg: " + msg, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);

				if (!"".equals(txnRefNo) && "".equals(msg)) {

				} else {
					if ("NO_DEFINATION_FOUND".equalsIgnoreCase(checkCommissionRes) && "NO_DEFINATION_FOUND".equalsIgnoreCase(checkAmountAndCountDefRecv)) {
						msg = "102- Transaction cannot be processed, please contact Alfanow Support.";
						Logger.log("\n 1721 updateDisbursementPayoutStatus  msg :" + msg, "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
						apiRespMap.put("apiRespMsg", "" + msg);
						apiRespMap.put("apiRespStatus", "F");
						apiRespMap.put("rtrnErrorCode", "40346");
						return apiRespMap;
					}
				}
				
				ArrayList hasBothStatusesLst = new ArrayList();
				try {
					// check if txn has 402-U and 402-A baoth entries , it means already gone through amendment once
					hasBothStatusesLst = getDisbursementPayoutDetails3(txnRefNo, groupId, "");
					Logger.log( "\n 1707 getDisbursementPayoutDetails3  \n hasBothStatusesLst : " + hasBothStatusesLst.size(), "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
				} catch (Throwable t) {
					Logger.log("\n 1709 ERROR: Could Not Get Records By getDisbursementPayoutDetails()  : " + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
				}
				int hasBothStatuses = 0;
				if (hasBothStatusesLst != null && hasBothStatusesLst.size() > 0) {
					String[] temp3 = (String[]) hasBothStatusesLst.get(0);
					hasBothStatuses = temp3[0] == null ? 0 : Integer.parseInt(temp3[0]);
				}
				Logger.log("\n 1716 hasBothStatuses " + hasBothStatuses, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
				
				if(hasBothStatuses == 0)
				{
					
				}else {
					msg = "Pending for Amendment Authorization, please contact Alfanow Support.";	
					Logger.log("\n 1748 updateDisbursementPayoutStatus  msg :" + msg, "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
					apiRespMap.put("apiRespMsg", "" + msg);
					apiRespMap.put("apiRespStatus", "F");
					apiRespMap.put("rtrnErrorCode", "40346");

					return apiRespMap;
				}

											
				ArrayList txnRefInfo = new ArrayList();
				try {

					txnRefInfo = getDisbursementPayoutDetails(txnRefNo, groupId, "");

					Logger.log("\n 1565 rgtn : " + rgtn, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
				} catch (Throwable t) {
					Logger.log("Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
				}

				try {

					Logger.log("\n 1559 rgtn : " + rgtn, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

					String dateDiff = "", statusCode1 = "";
					String actPaidAgencyId = "", actPaidBranchId = recvBranchId;
					String mobileCountryCode = "", recvMobileNo_verf_minLen = "", recvMobileNo_verf_maxLen = "",
							recvMobileNo_verf = "";

					Logger.log("\n 1911 txnRefInfo.size() " + txnRefInfo.size(), "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
					if (txnRefInfo != null && txnRefInfo.size() > 0) {
						String[] temp = (String[]) txnRefInfo.get(0);

						dateDiff = temp[40] == null ? "" : temp[40];
						actPaidAgencyId = temp[52] == null ? "" : temp[52];
						txnRecvAgencyId		= temp[52] == null ? "" : temp[52];
						mobileCountryCode = temp[10] == null ? "" : temp[10];
						// rgtn = temp[29] == null ? "" : temp[29];
						statusCode1 = temp[31] == null ? "" : temp[31];
						txnRecvCountryCode	= temp[24] == null ? "" : temp[24];
						
						isAnywherePayout = ""; branchId = ""; resBranchId = ""; recvAgencyId = ""; tellerBranchCountry = ""; receiveModeCode = "";

						try {
							ArrayList alRecvResult = new ArrayList();
							alRecvResult = getTellerBranchDtls(groupId, updatedBy);
							Logger.log("\n 1577 alRecvResult " + alRecvResult.size(), "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);

							if (null != alRecvResult && alRecvResult.size() > 0) {
								String temp1[] = (String[]) alRecvResult.get(0);
								recvAgencyId = temp1[0] == null ? "" : temp1[0];
								recvBranchId = temp1[1] == null ? "" : temp1[1];
								tellerBranchCountry = temp1[4] == null ? "" : temp1[4];
								isAnywherePayout = temp1[7] == null ? "" : temp1[7];
							}

							Logger.log("\n 1588 recvAgencyId :" + recvAgencyId + " recvBranchId : " + recvBranchId + " isAnywherePayout: " + isAnywherePayout + " txnRecvAgencyId: " + txnRecvAgencyId + " recvAgencyId: " + recvAgencyId + " tellerBranchCountry " + tellerBranchCountry + " txnRecvCountryCode: " + txnRecvCountryCode  , "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
						} catch (Throwable t) {
							// respMsg = "Error: Record Not Added. " + t;
							Logger.log("Error while getTellerBranchDtls", "disbursementPayout.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
						}
						
						Logger.log("\n 17502 txnRecvAgencyId : "+txnRecvAgencyId+" :: recvAgencyId :"+recvAgencyId , "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
			
						//if(("N".equals(isAnywherePayout) && (txnRecvAgencyId).equals(recvAgencyId)) || ("Y".equals(isAnywherePayout)) && tellerBranchCountry.equals(txnRecvCountryCode))
						if(("N".equals(isAnywherePayout) && (txnRecvAgencyId).equals(recvAgencyId)) || ("Y".equals(isAnywherePayout)))
						{
							Logger.log("\n 1750 " , "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);					
						}else {
							msg = "You are not authorized to confirm the transaction, please contact AlfaNow Support.";
							Logger.log("\n 1781 updateDisbursementPayoutStatus msg : " + msg, "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
							apiRespMap.put("apiRespMsg", "" + msg);
							apiRespMap.put("apiRespStatus", "F");
							apiRespMap.put("rtrnErrorCode", "40346");

							return apiRespMap;
						}
						
						
						Logger.log("\n 2603 " , "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
						
					}else {
						// check status is 402 and U
						ArrayList txnRefInfo2 = new ArrayList();
						try 
						{
							txnRefInfo2 = getDisbursementPayoutDetails2(txnRefNo, groupId,"");
						} 
						catch (Throwable t) {
							Logger.log("\n 1793 ERROR: Could Not Get Records By getDisbursementPayoutDetails(): " + t , "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
						}
						
						Logger.log("\n 1796 txnRefInfo2.size() : " + txnRefInfo2.size() , "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
						
						String exist = "";
						if (txnRefInfo2 != null && txnRefInfo2.size() > 0) {
							String[] temp2		= (String[]) txnRefInfo2.get(0);						
							exist		= temp2[0] == null ? "" : temp2[0];	
						}
						Logger.log("\n 1802 exist: " + exist , "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
						
						if(!"".equals(exist)){
							msg = "Pending for Amendment Authorization, please contact Alfanow Support.";	
							Logger.log("\n 1839 updateDisbursementPayoutStatus  msg : " + msg, "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
							apiRespMap.put("apiRespMsg", "" + msg);
							apiRespMap.put("apiRespStatus", "F");
							apiRespMap.put("rtrnErrorCode", "40346");
							
							return apiRespMap;
						}else{
							msg = "TRANSACTION IS UNDER VERIFICATION, PLEASE CONTACT ALFANOW SUPPORT";	
							Logger.log("\n 1845 updateDisbursementPayoutStatus msg: " + msg, "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
							apiRespMap.put("apiRespMsg", "" + msg);
							apiRespMap.put("apiRespStatus", "F");
							apiRespMap.put("rtrnErrorCode", "40346");
							
							return apiRespMap;
						}
					}

					if (!"".equals(mobileCountryCode)) {
						try {
							String[] splitStr = mobileCountryCode.split("-");
							mobileCountryCode = splitStr[0];
							Logger.log("\n 1619 mobileCountryCode : " + mobileCountryCode, "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
						} catch (Throwable t) {
							Logger.log("Error while splitting and set value", "disbursementPayout.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
						}
					}

					boolean isPaymentAllowed = true;
					String getDate = "";
					int dateDiffValue = 0;
					dateDiffValue = Integer.parseInt(dateDiff);
					Logger.log("\n 1634 dateDiff :::" + dateDiff + "dateDiffValue :: " + dateDiffValue, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

					if (dateDiffValue == 0) {
						isPaymentAllowed = true;
						Logger.log("\n 1638 In If isPaymentAllowed::::" + isPaymentAllowed, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

					} else if (dateDiffValue < 0) {

						isPaymentAllowed = true;
						Logger.log("\n 1643 In If else isPaymentAllowed::::" + isPaymentAllowed, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

					} else {
						isPaymentAllowed = false;
						Logger.log("\n 1647 In else isPaymentAllowed::::" + isPaymentAllowed, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

					}

					int result = 0;
					int result1 = 0;
					int result2 = 0;
					int result3 = 0;

					ArrayList disbursementPayoutInfo = new ArrayList();
					// disbursementPayoutInfo.add(statusCode);//0
					disbursementPayoutInfo.add(groupId);// 0
					// disbursementPayoutInfo.add(user_info.getUserId());//disbursementPayoutInfo.add("updatedDate()"); // //1
					disbursementPayoutInfo.add(updatedBy);// disbursementPayoutInfo.add("updatedDate()"); //1
					disbursementPayoutInfo.add(rgtn);// 2
					disbursementPayoutInfo.add(actPaidAgencyId);// 3
					disbursementPayoutInfo.add(actPaidBranchId);// 4

					disbursementPayoutInfo.add(mobileCountryCode + "-" + recvMobileNo_verf); // 5 recvMobileNo_verf adnFromRequest *************

					ArrayList statusRemarksInfo = new ArrayList();
					statusRemarksInfo.add(statusRemarks);// 0
					statusRemarksInfo.add(updatedBy);// 1
					statusRemarksInfo.add("");// statusRemarksInfo.add("updatedDate()");//2
					statusRemarksInfo.add(rgtn);// 3
					statusRemarksInfo.add(statusCode1);// 4

					Logger.log("\n 1679 disbursementPayoutInfo :" + disbursementPayoutInfo + "\n crgtn:" + rgtn, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
					Logger.log("\n 1680 statusRemarksInfo :" + statusRemarksInfo, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
					Logger.log("\n 1681 actPaidAgencyId :" + actPaidAgencyId, "disbursementPayoutAction.jsp",  "disbursementPayoutAction", null, Logger.INFO);

					ArrayList stsResult = new ArrayList();
					String resulStatusCode = "", sendUserId = "", sendLoginId = "", resulSubStatusCode = "";

					// adnstart
					stsResult = new ArrayList();
					resulStatusCode = "";
					stsResult = getTxnStatus(groupId, rgtn);

					if (stsResult != null && stsResult.size() > 0) {
						for (int i = 0; i < stsResult.size(); i++) {
							String temp[] = (String[]) stsResult.get(i);
							resulStatusCode = temp[0];
						}
					}
					Logger.log("\n 1697 resulStatusCode : " + resulStatusCode, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
					// adnEnd

					
					 getRgtnData = new ArrayList();
					 commissionInputData = new ArrayList();
					String agencyId = "", processingPartner = "", enteredAmount = "", sendRoleId = "", groupTxnFee = "",
							custTxnFee = "", totalspread = "", feeFlatPercFlag = "", amountToChargedOn = "0",
							remitType = "RECV", recvNickName = "";
					String sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "";
					//String loginUserRecvAgencyId = recvBranchId; 
					String loginUserRecvAgencyId = recvAgencyId; 
					try {
						getRgtnData = getRGTN(rgtn, groupId);
						Logger.log("\n 1705 loginUserRecvAgencyId : "+loginUserRecvAgencyId+" for rgtn : "+rgtn + " ::: getRgtnData.size() : " + getRgtnData.size(), "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

						if (getRgtnData != null && getRgtnData.size() > 0) {
							for (int i = 0; i < getRgtnData.size(); i++) {
								String[] temp1 = (String[]) getRgtnData.get(i);

								agencyId = "";
								agencyId = (temp1[0] == null) ? "" : temp1[0];
								sendCountryCode = (temp1[1] == null) ? "" : temp1[1];
								sendCurrencyCode = (temp1[2] == null) ? "" : temp1[2];
								recvCountryCode = (temp1[3] == null) ? "" : temp1[3];
								recvCurrencyCode = (temp1[4] == null) ? "" : temp1[4];
								processingPartner = (temp1[5] == null) ? "" : temp1[5];
								sendRoleId = (temp1[6] == null) ? "" : temp1[6];
								receiveModeCode = (temp1[7] == null) ? "" : temp1[7];
								rgtn = (temp1[8] == null) ? "" : temp1[8];
								recvNickName = (temp1[9] == null) ? "" : temp1[9];

								commissionInputData.add(groupId);
								commissionInputData.add(receiveModeCode);
								commissionInputData.add(agencyId);
								commissionInputData.add(recvCountryCode);
								commissionInputData.add(recvCurrencyCode);
								commissionInputData.add(sendCountryCode);
								commissionInputData.add(sendCurrencyCode);
								commissionInputData.add(sendRoleId);
								// commissionInputData.add(processingPartner);
								commissionInputData.add(loginUserRecvAgencyId);
								commissionInputData.add(rgtn);
							}
						}
					} catch (Throwable t) {
						Logger.log("Error in getRgtnData ", logFileName, "disbursementPayoutAction", t,
								Logger.CRITICAL);
					}
					
					Logger.log( "\n 1746 commissionInputData :" + commissionInputData + "\ncommissionInputData.size():" + commissionInputData.size(), "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

					 checkCommissionRes = checkForCommissionDefination(commissionInputData);
					Logger.log( "\n 1930 checkCommissionRes :" + checkCommissionRes + "\ngetRgtnData.size():" + getRgtnData.size(), "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

					if ("NO_DEFINATION_FOUND".equalsIgnoreCase(checkCommissionRes)) {
						msg = "NO_DEFINATION_FOUND";
					}

					try {
						if (isPaymentAllowed == true && !"NO_DEFINATION_FOUND".equalsIgnoreCase(checkCommissionRes)) {
							// if("Y".equals(isAnywherePayout) && ( "CP".equals(receiveModeCode) ||
							// "DTD".equals(receiveModeCode) ) && !"".equals(loginUserRecvAgencyId))
							if (("CP".equals(receiveModeCode) || "DTD".equals(receiveModeCode)) && !"".equals(loginUserRecvAgencyId)) {
								com.api.remitGuru.component.util.AutoDisbFileDowloadDaemon autoDisbFileDowloadDaemon = new com.api.remitGuru.component.util.AutoDisbFileDowloadDaemon();
								// autoDisbFileDowloadDaemon.autoDisbFileDaemon(user_info.getGroupId(),loginUserRecvAgencyId,
								// "1", "Y", rgtn,user_info.getUserId());

								boolean balanceExistFlag = false;

								try {
									balanceExistFlag = checkRecvAgentExistInDealBalance(groupId, loginUserRecvAgencyId);
									Logger.log("\n 1769 balanceExistFlag : " + balanceExistFlag, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in balanceExistFlag:" + balanceExistFlag, "disbursementPayoutAction.sp", "disbursementPayoutAction", t, Logger.CRITICAL, groupId);
								}

								String agentFundingType = getCheckAgencyFundingType(groupId, loginUserRecvAgencyId);

								if ("RATE_AGENT".equals(agentFundingType))
									balanceExistFlag = true;

								// adnstart
								stsResult = new ArrayList();
								resulStatusCode = "";
								sendUserId = "";
								sendLoginId = "";
								resulSubStatusCode = "";
								stsResult = getTxnStatus(groupId, rgtn);

								if (stsResult != null && stsResult.size() > 0) {
									for (int i = 0; i < stsResult.size(); i++) {
										String temp[] = (String[]) stsResult.get(i);
										resulStatusCode = temp[0];
										sendUserId = temp[1];
										sendLoginId = temp[2];
										resulSubStatusCode = temp[3];
										getDate = temp[4];
									}
								}
								Logger.log( "\n 1982 resulStatusCode : " + resulStatusCode + "\nresulSubStatusCode:" + resulSubStatusCode, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

								// adnEnd

								Logger.log("\n 1990 balanceExistFlag : " + balanceExistFlag, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
								
								if (balanceExistFlag) {
									autoDisbFileDowloadDaemon.autoDisbFileDaemon(groupId, loginUserRecvAgencyId, "1", "Y", rgtn, "-7");
								} else {

									// ******************adn******
									
									  msg = "NO DEAL BALANCE"; 
									 // String confURL = httpsecure+"secure/admin/disbursementPayoutConfirmation.jsp?rgtn="+txnRefNo1+ "&msg="+msg; siteValidation.setActionMessage(msg);
									 // Logger.log("\n 2020 msg : "+ msg, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
									 //response.sendRedirect(confURL); 
									  Logger.log("\n 2022 msg : "+ msg, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO); 
									  //return;
									 
									//return updateResult = -1;
									Logger.log("\n 2041 updateDisbursementPayoutStatus  msg:" + msg, "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
									apiRespMap.put("apiRespMsg", "" + msg);
									apiRespMap.put("apiRespStatus", "F");
									apiRespMap.put("rtrnErrorCode", "40346");

									return apiRespMap;
									// *******************adn
								}
								Logger.log("\n 2023 msg : " + msg, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

								resulStatusCode = "";
								sendUserId = "";
								sendLoginId = "";
								resulSubStatusCode = "";

								try {
									stsResult = getTxnStatus(groupId, rgtn);

									if (stsResult != null && stsResult.size() > 0) {
										for (int i = 0; i < stsResult.size(); i++) {
											String temp[] = (String[]) stsResult.get(i);
											resulStatusCode = temp[0];
											sendUserId = temp[1];
											sendLoginId = temp[2];
											resulSubStatusCode = temp[3];
											getDate = temp[4];
										}
									}

									Logger.log( "\n 1997 resulStatusCode : " + resulStatusCode + "\nresulSubStatusCode:" + resulSubStatusCode, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

									if ("402".equals(resulStatusCode) && "402001".equals(resulSubStatusCode)) {
										msg = "NO DEAL BALANCE";
										// ******************adn******
										/*
										 * String confURL =
										 * httpsecure+"secure/admin/disbursementPayoutConfirmation.jsp?rgtn="+txnRefNo1+
										 * "&msg="+msg; siteValidation.setActionMessage(msg);
										 * response.sendRedirect(confURL); return;
										 */
										 //Logger.log("\n 1842 msg : "+ msg, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO); 
										//return updateResult = -1;
										Logger.log("\n 2081 updateDisbursementPayoutStatus msg :" + msg, "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
										apiRespMap.put("apiRespMsg", "" + msg);
										apiRespMap.put("apiRespStatus", "F");
										apiRespMap.put("rtrnErrorCode", "40346");

										return apiRespMap;
										// ******************adn******
									}
									Logger.log("\n 2007 resulStatusCode : " + resulStatusCode, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

									if ("152".equals(resulStatusCode)) {
										// do stuff heere
										com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();

										int resultDisbProc = -1;

										// resultDisbProc = autoDisbFileTransmissionDaemon.getDisbProcessingQuery(groupId,sendUserId,rgtn,"P",loginUserRecvAgencyId,user_info.getUserId());
										// Logger.log(" resultDisbProc scheduleFlag : "+resultDisbProc, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

										// if( resultDisbProc != -1 ) /// to update status 202
										resultDisbProc = updateTxnStatus(rgtn, "202", groupId, "-7");

										Logger.log("\n 2021 resultDisbProc11 : " + resultDisbProc, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

										if (resultDisbProc > 0) {

											try {
												com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon1 = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();
												// autoDisbFileTransmissionDaemon1.sendTransactionApi(user_info.getGroupId(),rgtn);
											} catch (Throwable t) {
												Logger.log("Error while calling sendTxnApi:" + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
											}

											/*** SMS START **/
											/*
											 * com.api.remitGuru.component.util.EventHandler eh = new
											 * com.api.remitGuru.component.util.EventHandler();
											 * 
											 * eh.setGroupId(groupId); eh.setUserId(sendUserId);
											 * eh.setLoginId(sendLoginId); eh.setRgtn(rgtn); //RGTN
											 * eh.setEventName("ALN_TXN_203_SMS"); eh.raiseEvent();
											 */
											/**** SMS End **/
										}
									}
								} catch (Exception e) {
									Logger.log("autoDisbFileDaemon() >> Exception in checking stsResult : " + groupId, "disbursementPayoutAction.jsp", "disbursementPayoutAction", e, Logger.CRITICAL, groupId);
								}

								Logger.log( "\n 2055 loginUserRecvAgencyId :" + loginUserRecvAgencyId + "\n resulStatusCode : " + resulStatusCode + "\nisAnywherePayout:" + isAnywherePayout, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
							}
						}
						else
						{
							Logger.log( "\n 2172 Comission not defined for the above transaction", "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
						}
					} catch (Exception e) {
						Logger.log("Error while calling deal calc:" + e, "disbursementPayoutAction.jsp", "disbursementPayoutAction", e, Logger.CRITICAL);
					}

					try {
						stsResult = new ArrayList();
						resulStatusCode = "";
						sendUserId = "";
						sendLoginId = "";

						stsResult = getTxnStatus(groupId, rgtn);

						if (stsResult != null && stsResult.size() > 0) {
							for (int i = 0; i < stsResult.size(); i++) {
								String temp[] = (String[]) stsResult.get(i);
								resulStatusCode = temp[0];
								sendUserId = temp[1];
								sendLoginId = temp[2];
							}
						}

						Logger.log( "\n 2080 disbursementPayoutInfo:" + disbursementPayoutInfo + "\n resulStatusCode :" + resulStatusCode + "\n isPaymentAllowed: " + isPaymentAllowed + "\ncheckCommissionRes:" + checkCommissionRes, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

						// String checkCommissionRes =
						// checkForCommissionDefination(commissionInputData);
						Logger.log("\n\n 2064 " + checkCommissionRes, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

						if ("NO_DEFINATION_FOUND".equalsIgnoreCase(checkCommissionRes)) {
							msg = "NO_DEFINATION_FOUND";
						} else {
							Logger.log("\n\n disbursementPayoutInfo ::: "+disbursementPayoutInfo+" :: isAnywherePayout :"+isAnywherePayout+" :: loginUserRecvAgencyId :"+loginUserRecvAgencyId+" 2072 " + msg + "resulStatusCode " + resulStatusCode, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

							if (isPaymentAllowed == true && "202".equals(resulStatusCode)) {

								Logger.log("\n\n 2076 Enter " + resulStatusCode, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
								try {

									result = updateDisbursementPayoutDetails(disbursementPayoutInfo, statusCode, groupId, isAnywherePayout, loginUserRecvAgencyId, recvCountryCode, getDate);

								} catch (Throwable t) {
									Logger.log("Error while calling updateDisbursementPayoutDetails:" + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
								}
								Logger.log( "\n\n 2107 statusRemarks " + statusRemarks + "tatusRemarksInfo.size()" + statusRemarksInfo.size(), "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

								if (statusRemarks != null && !"".equals(statusRemarks) && statusRemarksInfo.size() > 0) {
									try {
										result1 = updateStatusRemarks(statusRemarksInfo, groupId);
									} catch (Throwable t) {
										Logger.log("Error while calling updateStatusRemarks:" + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
									}
								}
								
								if (RecvRequestAltDtlsData != null && RecvRequestAltDtlsData.size() > 0) {
									try {
										result2 = updateRecvRequestAltDtls(groupId, rgtn, updatedBy, RecvRequestAltDtlsData);
									} catch (Throwable t) {
										Logger.log("Error while calling updateStatusRemarks:" + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
									}
								}
								
								if (result > 0 && RecvRequestAltDtlsData != null && RecvRequestAltDtlsData.size() > 0) {
									try {
										ArrayList addData = new ArrayList();
										addData.add(groupId);       	//0
										addData.add(sendUserId);			//1
										addData.add(sendUserId);	    	//2
										addData.add((String) RecvRequestAltDtlsData.get(1));		//3 docType
										addData.add("U");						    //4
										addData.add("N");						    //5	- Mail to Sender
										addData.add("N");						    //6	- Mail to CS
										addData.add("document");					//7
										addData.add(updatedBy);						//8 - Added for same uploadBy
										addData.add(recvNickName);					//9 - RecvNickName
										addData.add("");							//10
										addData.add("");							//11
										addData.add("D");							//12 save file type
										addData.add(""); 							//13 file byte array
										addData.add(""); 							//14 mimeType
										addData.add((String) RecvRequestAltDtlsData.get(3));				//15 DocIssueDate
										addData.add((String) RecvRequestAltDtlsData.get(4)); 				//16 DocExpiryDate
										addData.add(""); 										//17 DocIdOrigin
										addData.add((String) RecvRequestAltDtlsData.get(2)); 	//18 DocIdNumber
										addData.add(""); 							//19 original file name
										addData.add(rgtn); 							//20 original file name
										addData.add("RCV_MONEY"); 					//21

										if((String) RecvRequestAltDtlsData.get(1) != null && !"".equals((String) RecvRequestAltDtlsData.get(1))){
											result3 = insertRecvDocumentDataDisbursementPayout(addData);
										}
									} catch (Throwable t) {
										Logger.log("Error while calling updateStatusRemarks:" + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
									}
								}

								Logger.log("\n\n 2091 SMSSS " + result + "result2 : " + result2  + "result3 : " + result3, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
								if (result > 0) {

									/*** SMS START **/
									com.api.remitGuru.component.util.EventHandler eh = new com.api.remitGuru.component.util.EventHandler();

									eh.setGroupId(groupId);
									eh.setUserId(sendUserId);
									eh.setLoginId(sendLoginId);
									eh.setRgtn(rgtn); // RGTN
									eh.setEventName("ALN_TXN_203_SMS");
									eh.raiseEvent();
									/**** SMS End **/
								}
								Logger.log("\n\n 1091 result :" + result + " result1 : " + result1, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
							}
							Logger.log("\n\n 1093 result :" + result + " result1 : " + result1, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

							try {
								if ("ALN".equals(groupId)) {
									if (result > 0) {
										int insResult43 = -1;
										insResult43 = insertTxnAccStatementDtls(groupId, rgtn, "Receive"); // groupId RGTN event
										Logger.log( "\n\n 1099 insertTxnAccStatementDtls insResult43 : " + insResult43 + " rgtn : " + rgtn, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
									}
								}
							} catch (Throwable t) {
								Logger.log("\n 1236 Error while insertTxnAccStatementDtlsa rgtn :" + rgtn + ":", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
							}
						}
					} catch (Exception e) {
						// Logger.log("Error while calling addBankIdentifierDetails() : for  CountryCode:"+al2, "rationalFxDetailsForm.jsp", "rationalFxDetailsForm", e, Logger.CRITICAL);
					}

					Logger.log( "\n\n 2163  result :" + result + " result1 : " + result1 + " checkCommissionRes: " + checkCommissionRes, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

					String respMsgPerTxn = "", respMsgForWeeklyTxnAmt = "", respMsgForMonthlyTxnAmt = "",
							respMsgForWeeklyCountTxn = "", respMsgForMonthlyCountTxn = "", selectedGroupId = "ALN";
					String logName = "disbursementPayoutAction";
					// if(result == 1)
					if ((result == 1 || result1 == 1) && !"NO_DEFINATION_FOUND".equalsIgnoreCase(checkCommissionRes)) {
						msg = "success";

						try {
							com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon2 = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();
							// autoDisbFileTransmissionDaemon2.sendTransactionApi(user_info.getGroupId(),rgtn);
						} catch (Throwable t) {
							Logger.log("Error while calling sendTxnApi:" + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
						}

						if (getRgtnData != null && getRgtnData.size() > 0) {
							for (int i = 0; i < getRgtnData.size(); i++) {

								String commissionStructure = "", commissionPeriod = "";

								if ("RECV".equalsIgnoreCase(remitType)) {
									// For Specific AGENCYID and CountryCurrency
									ArrayList getAgentCommissionDefinationTableDataResult = new ArrayList();

									try {
										getAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableData( commissionInputData, "Both");
										Logger.log( "\n 2238 getAgentCommissionDefinationTableDataResult :Both:  " + getAgentCommissionDefinationTableDataResult.size(), logFileName, "disbursementPayoutAction", null, Logger.INFO);

										if (getAgentCommissionDefinationTableDataResult != null && getAgentCommissionDefinationTableDataResult.size() > 0) {
											for (int n = 0; n < getAgentCommissionDefinationTableDataResult.size(); n++) {
												String[] temp4 = (String[]) getAgentCommissionDefinationTableDataResult.get(n);
												commissionStructure = (temp4[0] == null) ? "" : temp4[0];
												commissionPeriod = (temp4[1] == null) ? "" : temp4[1];
												Logger.log(
														"\n\n 2247  commissionStructure :" + commissionStructure + " commissionPeriod : " + commissionPeriod + " checkCommissionRes: " + checkCommissionRes, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

												if ("PER_TRANSACTION".equalsIgnoreCase(commissionStructure)) {
													com.api.remitGuru.webapi.service.CommissionMgmtPerTxnCalculation commissionMgmtPerTxnCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtPerTxnCalculation();
													respMsgPerTxn = commissionMgmtPerTxnCalculation.callCommissionPerTxn(groupId, rgtn, remitType);
												}
												if ("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure)
														&& "W".equalsIgnoreCase(commissionPeriod)) {
													com.api.remitGuru.webapi.service.CommissionMgmtWeeklyTxnAmountCalculation commissionMgmtWeeklyTxnAmountCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtWeeklyTxnAmountCalculation();
													respMsgForWeeklyTxnAmt = commissionMgmtWeeklyTxnAmountCalculation.callCommissionWeeklyTxnAmount(selectedGroupId, rgtn,remitType);
												}
												if ("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure)&& "M".equalsIgnoreCase(commissionPeriod)) {
													com.api.remitGuru.webapi.service.CommissionMgmtMonthlyTxnAmountCalculation commissionMgmtMonthlyTxnAmountCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtMonthlyTxnAmountCalculation();
													respMsgForMonthlyTxnAmt = commissionMgmtMonthlyTxnAmountCalculation.callCommissionMonthlyTxnAmount(selectedGroupId, rgtn,remitType);
												}
												if ("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure)&& "W".equalsIgnoreCase(commissionPeriod)) {
													com.api.remitGuru.webapi.service.CommissionMgmtWeeklyCountTxnCalculation commissionMgmtWeeklyCountTxnCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtWeeklyCountTxnCalculation();
													respMsgForWeeklyCountTxn = commissionMgmtWeeklyCountTxnCalculation.callCommissionWeeklyCountTxn(selectedGroupId, rgtn,remitType);
												}
												if ("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure)
														&& "M".equalsIgnoreCase(commissionPeriod)) {
													com.api.remitGuru.webapi.service.CommissionMgmtMonthlyCountTxnCalculation commissionMgmtMonthlyCountTxnCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtMonthlyCountTxnCalculation();
													respMsgForMonthlyCountTxn = commissionMgmtMonthlyCountTxnCalculation.callCommissionMonthlyCountTxn(selectedGroupId, rgtn,remitType);
												}
											}
										} else {
											// For Specific AGENCYID and All CountryCurrency
											ArrayList getAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

											try {
												getAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableData( commissionInputData, "SpecificAgency");
												Logger.log( "\n 2284 getAgentCommissionDefinationForSpecificAgencyRes : SpecificAgency :  " + getAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);

												if (getAgentCommissionDefinationForSpecificAgencyRes != null && getAgentCommissionDefinationForSpecificAgencyRes.size() > 0) {
													for (int p = 0; p < getAgentCommissionDefinationForSpecificAgencyRes.size(); p++) {
														String[] temp5 = (String[]) getAgentCommissionDefinationForSpecificAgencyRes.get(p);
														commissionStructure = (temp5[0] == null) ? "" : temp5[0];
														commissionPeriod = (temp5[1] == null) ? "" : temp5[1];

														Logger.log("\n 2295 commissionStructure " + commissionStructure + " commissionPeriod: " + commissionPeriod + " respMsgPerTxn: " + respMsgPerTxn + " rgtn: " + rgtn + " remitType: " + remitType, logFileName, logName, null, Logger.INFO);

														if ("PER_TRANSACTION".equalsIgnoreCase(commissionStructure)) {
															com.api.remitGuru.webapi.service.CommissionMgmtPerTxnCalculation commissionMgmtPerTxnCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtPerTxnCalculation();
															respMsgPerTxn = commissionMgmtPerTxnCalculation.callCommissionPerTxn(selectedGroupId, rgtn, remitType);

															Logger.log("\n 2302 commissionStructure " + commissionStructure + " commissionPeriod: " + commissionPeriod + " respMsgPerTxn: " + respMsgPerTxn, logFileName, logName, null, Logger.INFO);
														}

														if ("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod)) {
															com.api.remitGuru.webapi.service.CommissionMgmtWeeklyTxnAmountCalculation commissionMgmtWeeklyTxnAmountCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtWeeklyTxnAmountCalculation();
															respMsgForWeeklyTxnAmt = commissionMgmtWeeklyTxnAmountCalculation.callCommissionWeeklyTxnAmount(selectedGroupId, rgtn, remitType);
														}
														if ("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure)
																&& "M".equalsIgnoreCase(commissionPeriod)) {
															com.api.remitGuru.webapi.service.CommissionMgmtMonthlyTxnAmountCalculation commissionMgmtMonthlyTxnAmountCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtMonthlyTxnAmountCalculation();
															respMsgForMonthlyTxnAmt = commissionMgmtMonthlyTxnAmountCalculation.callCommissionMonthlyTxnAmount(selectedGroupId, rgtn, remitType);
														}
														if ("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod)) {
															com.api.remitGuru.webapi.service.CommissionMgmtWeeklyCountTxnCalculation commissionMgmtWeeklyCountTxnCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtWeeklyCountTxnCalculation();
															respMsgForWeeklyCountTxn = commissionMgmtWeeklyCountTxnCalculation.callCommissionWeeklyCountTxn(selectedGroupId, rgtn, remitType);
														}
														if ("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod)) {
															com.api.remitGuru.webapi.service.CommissionMgmtMonthlyCountTxnCalculation commissionMgmtMonthlyCountTxnCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtMonthlyCountTxnCalculation();
															respMsgForMonthlyCountTxn = commissionMgmtMonthlyCountTxnCalculation.callCommissionMonthlyCountTxn(selectedGroupId, rgtn, remitType);
														}
													}
												} else {
													// For All AGENCYID and Specific CountryCurrency
													ArrayList getAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

													try {
														getAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableData( commissionInputData, "SpecificCountryCurrency");
														Logger.log( "\n 2329 getAgentCommissionDefinationForSpecificCntCurrRes :  " + getAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);

														if (getAgentCommissionDefinationForSpecificCntCurrRes != null && getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0) {
															for (int r = 0; r < getAgentCommissionDefinationForSpecificCntCurrRes.size(); r++) {
																String[] temp6 = (String[]) getAgentCommissionDefinationForSpecificCntCurrRes.get(r);
																commissionStructure = (temp6[0] == null) ? "" : temp6[0];
																commissionPeriod = (temp6[1] == null) ? "" : temp6[1];

																if ("PER_TRANSACTION".equalsIgnoreCase(commissionStructure)) {
																	com.api.remitGuru.webapi.service.CommissionMgmtPerTxnCalculation commissionMgmtPerTxnCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtPerTxnCalculation();
																	respMsgPerTxn = commissionMgmtPerTxnCalculation.callCommissionPerTxn(selectedGroupId, rgtn, remitType);
																}
																if ("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod)) {
																	com.api.remitGuru.webapi.service.CommissionMgmtWeeklyTxnAmountCalculation commissionMgmtWeeklyTxnAmountCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtWeeklyTxnAmountCalculation();
																	respMsgForWeeklyTxnAmt = commissionMgmtWeeklyTxnAmountCalculation.callCommissionWeeklyTxnAmount( selectedGroupId, rgtn, remitType);
																}
																if ("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod)) {
																	com.api.remitGuru.webapi.service.CommissionMgmtMonthlyTxnAmountCalculation commissionMgmtMonthlyTxnAmountCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtMonthlyTxnAmountCalculation();
																	respMsgForMonthlyTxnAmt = commissionMgmtMonthlyTxnAmountCalculation.callCommissionMonthlyTxnAmount( selectedGroupId, rgtn, remitType);
																}
																if ("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod)) {
																	com.api.remitGuru.webapi.service.CommissionMgmtWeeklyCountTxnCalculation commissionMgmtWeeklyCountTxnCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtWeeklyCountTxnCalculation();
																	respMsgForWeeklyCountTxn = commissionMgmtWeeklyCountTxnCalculation.callCommissionWeeklyCountTxn( selectedGroupId, rgtn, remitType);
																}
																if ("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod)) {
																	com.api.remitGuru.webapi.service.CommissionMgmtMonthlyCountTxnCalculation commissionMgmtMonthlyCountTxnCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtMonthlyCountTxnCalculation();
																	respMsgForMonthlyCountTxn = commissionMgmtMonthlyCountTxnCalculation.callCommissionMonthlyCountTxn( selectedGroupId, rgtn, remitType);
																}
															}
														} else {
															// For All AGENCYID and All CountryCurrency
															ArrayList getAgentCommissionDefinationForAllRes = new ArrayList();

															try {
																getAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableData( commissionInputData, "All");
																Logger.log( "\n 2374 getAgentCommissionDefinationForAllRes :  " + getAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
															} catch (Throwable t) {
																Logger.log( "Error in getAgentCommissionDefinationForAllRes ", logFileName, logName, t, Logger.CRITICAL);
															}

															if (getAgentCommissionDefinationForAllRes != null && getAgentCommissionDefinationForAllRes.size() > 0) {
																for (int a = 0; a < getAgentCommissionDefinationForAllRes.size(); a++) {
																	String[] temp7 = (String[]) getAgentCommissionDefinationForAllRes.get(a);
																	commissionStructure = (temp7[0] == null) ? "" : temp7[0];
																	commissionPeriod = (temp7[1] == null) ? "" : temp7[1];

																	if ("PER_TRANSACTION".equalsIgnoreCase(commissionStructure)) {
																		com.api.remitGuru.webapi.service.CommissionMgmtPerTxnCalculation commissionMgmtPerTxnCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtPerTxnCalculation();
																		respMsgPerTxn = commissionMgmtPerTxnCalculation.callCommissionPerTxn(selectedGroupId, rgtn, remitType);
																	}
																	if ("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod)) {
																		com.api.remitGuru.webapi.service.CommissionMgmtWeeklyTxnAmountCalculation commissionMgmtWeeklyTxnAmountCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtWeeklyTxnAmountCalculation();
																		respMsgForWeeklyTxnAmt = commissionMgmtWeeklyTxnAmountCalculation.callCommissionWeeklyTxnAmount( selectedGroupId, rgtn, remitType);
																	}
																	if ("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod)) {
																		com.api.remitGuru.webapi.service.CommissionMgmtMonthlyTxnAmountCalculation commissionMgmtMonthlyTxnAmountCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtMonthlyTxnAmountCalculation();
																		respMsgForMonthlyTxnAmt = commissionMgmtMonthlyTxnAmountCalculation.callCommissionMonthlyTxnAmount( selectedGroupId, rgtn, remitType);
																	}
																	if ("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure)&& "W".equalsIgnoreCase(commissionPeriod)) {
																		com.api.remitGuru.webapi.service.CommissionMgmtWeeklyCountTxnCalculation commissionMgmtWeeklyCountTxnCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtWeeklyCountTxnCalculation();
																		respMsgForWeeklyCountTxn = commissionMgmtWeeklyCountTxnCalculation.callCommissionWeeklyCountTxn( selectedGroupId, rgtn, remitType);
																	}
																	if ("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod)) {
																		com.api.remitGuru.webapi.service.CommissionMgmtMonthlyCountTxnCalculation commissionMgmtMonthlyCountTxnCalculation = new com.api.remitGuru.webapi.service.CommissionMgmtMonthlyCountTxnCalculation();
																		respMsgForMonthlyCountTxn = commissionMgmtMonthlyCountTxnCalculation .callCommissionMonthlyCountTxn( selectedGroupId, rgtn, remitType);
																	}
																}
															} else {
																Logger.log("\n 2418 No Defination found Recv :  ", logFileName, logName, null, Logger.INFO);
															}
														}
													} catch (Throwable t) {
														Logger.log( "\n 2424 Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName, logName, t, Logger.CRITICAL);
													}
												}
											} catch (Throwable t) {
												Logger.log( "\n 2430 Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName, logName, t, Logger.CRITICAL);
											}
										}
									} catch (Throwable t) {
										Logger.log("\n 2436 Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t, Logger.CRITICAL);
									}
								} else {
									Logger.log("\n 2441 No Records found :  ", logFileName, logName, null, Logger.INFO);
								}
							}
						} else {
							Logger.log("\n 2447 No RGTN found", "commissionMgmtRecvToolAction.jsp", "commissionMgmtRecvToolAction", null, Logger.INFO);
						}

						try {
							Logger.log("\n\n 2452  rgtn :" + rgtn, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

							com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();
							autoDisbFileTransmissionDaemon.receiveTransactionApi(groupId, rgtn);
						} catch (Throwable t) {
							Logger.log("Error while calling receiveTransactionApi:" + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
						}

						ArrayList getTxnCommData = new ArrayList();
						com.api.remitGuru.webapi.service.ComissionManagemrntThreadExecution comissionManagemrntThreadExecution = new com.api.remitGuru.webapi.service.ComissionManagemrntThreadExecution();

						try {
							getTxnCommData = new ArrayList();
							getTxnCommData = comissionManagemrntThreadExecution.getCommissionDtls(groupId, rgtn);
							Logger.log("\n 2469 getTxnCommData recv :  " + getTxnCommData.size(), "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

							if (getTxnCommData.size() > 0) {

								String calSendShareAmnt = "", calSendShareAmntInShareCurncy = "",
										sendSareCurrencyCode = "", sendTreasuryRate = "", calRecvShareAmnt = "",
										recvTreasuryRate = "", fxRateRecvAgent = "", fxRateRecvAgentRecvAmount = "",
										recvfeeTax = "", recvAmountTaxInRecvCurrency = "",
										recvAmountTaxInRecvInUSD = "";
								for (int z = 0; z < getTxnCommData.size(); z++) {
									String[] temp8 = (String[]) getTxnCommData.get(z);
									calSendShareAmnt = (temp8[0] == null) ? "0" : temp8[0];
									calSendShareAmntInShareCurncy = (temp8[1] == null) ? "0" : temp8[1];
									sendSareCurrencyCode = (temp8[2] == null) ? "" : temp8[2];
									sendTreasuryRate = (temp8[3] == null) ? "0" : temp8[3];
									calRecvShareAmnt = (temp8[4] == null) ? "0" : temp8[4];
									recvTreasuryRate = (temp8[5] == null) ? "0" : temp8[5];
									fxRateRecvAgent = (temp8[6] == null) ? "0" : temp8[6];
									fxRateRecvAgentRecvAmount = (temp8[7] == null) ? "0" : temp8[7];
									recvfeeTax = (temp8[8] == null) ? "0" : temp8[8];
									recvAmountTaxInRecvCurrency = (temp8[9] == null) ? "0" : temp8[9];
									recvAmountTaxInRecvInUSD = (temp8[10] == null) ? "0" : temp8[10];
									Logger.log( "calRecvShareAmnt recv :  " + calRecvShareAmnt + "\nfxRateRecvAgent:" + fxRateRecvAgent + "\nfxRateRecvAgentRecvAmount:" + fxRateRecvAgentRecvAmount + "\nrecvfeeTax:" + recvfeeTax + "\nrecvAmountTaxInRecvCurrency:" + recvAmountTaxInRecvCurrency + "\nrecvAmountTaxInRecvInUSD:" + recvAmountTaxInRecvInUSD, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
								}

								int resultTax = comissionManagemrntThreadExecution.updateTxnTaxCommData(groupId, rgtn, "RECV", calRecvShareAmnt, calSendShareAmntInShareCurncy, "0", "0", recvCurrencyCode, "", recvTreasuryRate, recvAmountTaxInRecvCurrency, recvAmountTaxInRecvInUSD);

								Logger.log("\n 2494 recv getTxnCommData " + resultTax, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

							}
						} catch (Throwable t) {
							Logger.log("Error in recv getTxnCommData ", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
						}
					} else {
						Logger.log("\n 2504 msg " + msg, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

						if (!"".equals(msg)) {
							if ("NO_DEFINATION_FOUND".equalsIgnoreCase(checkCommissionRes))
								msg = "NO_DEFINATION_FOUND";
							else
								msg = "fail";
						}
					}

					// ***********Adn
					/*
					 * siteValidation.setActionMessage(msg);
					 * 
					 * siteValidation.setParameter("msg",msg);
					 */
					String confURL = "";
					Logger.log("\n 2336 msg " + msg, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

					if ("success".equals(msg)) {
						// confURL = httpsecure+"secure/admin/ReceiptALNNewSendAndReceive.jsp?rgtn="+txnRefNo1+"&strGroupId="+user_info.getGroupId()+"&receiptId=rcvReceipt&pageName=disbursementPayout";
						updateResult = 1;
						Logger.log("\n 2487 updateDisbursementPayoutStatus  ", "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
						apiRespMap.put("apiRespMsg", "Payout status updated successfully.");
						apiRespMap.put("apiRespStatus", "S");

						return apiRespMap;
					} else if("NO_DEFINATION_FOUND".equals(msg))
						{
							updateResult = -1;
							Logger.log("\n 2548 updateDisbursementPayoutStatus  ", "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
							apiRespMap.put("apiRespMsg", "Transaction cannot be processed, please contact Alfanow Support");
							apiRespMap.put("apiRespStatus", "F");
							apiRespMap.put("rtrnErrorCode", "102");

							return apiRespMap;
						}
						else {
						// confURL = httpsecure+"secure/admin/disbursementPayoutConfirmation.jsp?rgtn="+txnRefNo1+"&msg="+msg; 
						updateResult = -1;
						Logger.log("\n 2496 updateDisbursementPayoutStatus  ", "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
						apiRespMap.put("apiRespMsg", "Failed to update payout status.");
						apiRespMap.put("apiRespStatus", "F");
						apiRespMap.put("rtrnErrorCode", "40346");

						return apiRespMap;
					}
					// ***********Adn

				} catch (Throwable t) {
					Logger.log("Error in updateDisbursementPayoutStatus", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
				}
			}

		} catch (Throwable t) {
			updateResult = -1;
			Logger.log("Error in catch updateDisbursementPayoutStatus : " + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
		}

		//return updateResult;
		Logger.log("\n 2460 updateDisbursementPayoutStatus  ", "AlfaNowService.java", "disbursementPayoutAction", null , Logger.INFO, groupId);
		return apiRespMap;
	}

	public String getRgtnFromTxnRefNo(String groupId, String txnrefno) {
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		String RGTN = "";

		try {
			query.append(" SELECT                        			");
			query.append("		t.rgtn			 					");// 0
			query.append(" FROM							 			");
			query.append("		transactions t						");
			query.append(" WHERE					     			");
			query.append("		t.sendGroupId = ?	         		");
			query.append("	AND	t.txnRefNo = ?	         			");

			params.add(groupId);
			paramTypes.add(0);
			params.add(txnrefno);
			paramTypes.add(0);

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
		} catch (Throwable t) {
			Logger.log("Error in getRgtnFromTxnRefNo", callerFileName, "disbursementPayoutAction", t, Logger.CRITICAL,
					groupId);
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}

		if (null != result && result.size() > 0) {
			for (int i = 0; i < result.size(); i++) {
				String temp[] = (String[]) result.get(i);
				RGTN = (temp[0] == null ? "" : temp[0]);
			}
		}

		return RGTN;
	}


	public String getTxnRefNoFromRgtn(String groupId, String rgtn) {
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		String txnRefNo = "";

		try {
			query.append(" SELECT                        			");
			query.append("		t.txnRefNo			 					");// 0
			query.append(" FROM							 			");
			query.append("		transactions t						");
			query.append(" WHERE					     			");
			query.append("		t.sendGroupId = ?	         		");
			query.append("	AND	t.rgtn = ?	         			");

			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getRgtnFromTxnRefNo", callerFileName, "disbursementPayoutAction", t, Logger.CRITICAL,
					groupId);
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}

		if (null != result && result.size() > 0) {
			for (int i = 0; i < result.size(); i++) {
				String temp[] = (String[]) result.get(i);
				txnRefNo = (temp[0] == null ? "" : temp[0]);
			}
		}

		return txnRefNo;
	}

	public ArrayList getDisbursementPayoutDetails(String txnRefNo, String groupId, String roleId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT                                         ");
		query.append("		t.txnRefNo, 			                    "); // 0
		query.append("		st.description,		                        "); // 1
		query.append("		t.bookingDate,	                            "); // 2
		query.append("		t.sendCurrencyCode,	                        "); // 3
		query.append("		t.sendAmount,                               "); // 4
		query.append("		t.recvCurrencyCode,		                    "); // 5
		query.append("		t.recvAmount,				                "); // 6
		query.append("		t.netRateApplied,				            "); // 7
		query.append("		t.purposeDesc,				                "); // 8
		query.append("		t.recvFirstName,							"); // 9
		query.append("		t.recvMobileNo,				                "); // 10
		query.append("		t.recvAddress,				                "); // 11
		query.append("		t.recvCountry,				                "); // 12
		query.append("		t.recvMobileNo,				                "); // 13
		query.append("		t.txnAmtPayable,				            "); // 14
		query.append("		rc.receiveModeDesc,				            "); // 15
		query.append("		rc.receiveModeDesc,				            "); // 16
		query.append("		um.firstName,						    	"); // 17
		query.append("		s.address1,				                    "); // 18
		query.append("		s.mobile,				                    "); // 19
		query.append("		s.countryCode,				           		 "); // 20
		query.append("		r.relationship,				                "); // 21
		query.append("		r.uniqueIdentifierType,			            "); // 22
		query.append("		r.uniqueIdentifierValue,				    "); // 23
		query.append("		r.recvCountryCode,				            "); // 24
		query.append("		ag.AGENCYNAME,				                "); // 25
		query.append("		b.BRANCHNAME,				                "); // 26
		query.append("		b.PARENTBRANCHID,			                "); // 27
		query.append("		t.expDeliveryDate,				            "); // 28
		query.append("		tsd.rgtn,				                    "); // 29
		query.append("		t.personalMsg,				            	"); // 30
		query.append("		tsd.statusCode,				                "); // 31
		query.append("		t.recvNickName,				                "); // 32
		query.append("		t.convSendAmount,				           	"); // 33
		query.append("		um.middleName,				                "); // 34
		query.append("		um.lastName,				                "); // 35
		query.append("		t.recvMiddleName,				            "); // 36
		query.append("		t.recvLastName,				                "); // 37
		query.append(
				"		(select agencyname from agencymaster agm where agm.groupid = 'ALN' and t.processingpartner = Cast(agm.agencyid AS VARCHAR))	,				                	"); // 38
		query.append(
				"		(t.convSendAmount+t.payModeTypeFee1+t.payModeTypeFee2+t.payModeTypeFee3+t.payModeTypeFee4) as amount,					                	"); // 39
		query.append("		DATEDIFF(DAY,GETDATE(), t.expDeliveryDate) as datediff,			                	"); // 40
		query.append("		rel.relationship			                	"); // 41
		query.append("		,CASE WHEN t.backendChargesOn = 'RECV' THEN 'Receiver' ELSE 'Sender' END			"); // 42
		query.append("		, t.backendChargesCalculated														"); // 43
		query.append("		,(select top 1 country from Country where countryCode = s.countryCode) "); // 44 SendCountry
		query.append("		,(select top 1 country from Country where countryCode = r.recvCountryCode) "); // 45
																											// RecvCountry
		query.append("		,(select top 1 Country from Country where countryCode = s.citizenship) "); // 46
																										// SenderNationality
		query.append("      	,(select cc1.country from Country cc1 where k.field1 = cc1.countryCode) "); // 47
																											// RecvNationality
		query.append("		,tsd.payAmount 								"); // 48 payAmount = t.recvAmount -
																			// t.backendChargesCalculated
		query.append("		,ag.isAnywherePayout 								"); // 49 isAnyWherePayout
		query.append("		,t.recvBranchId 								"); // 50 recvbranchid
		query.append("		,b.BRANCHID 								"); // 51 branchid
		query.append("		,t.processingpartner 								"); // 52 agencyid
		query.append(
				"		,(select isAnywherePayout from agencymaster agm where agm.groupid = 'ALN' and t.processingpartner = Cast(agm.agencyid AS VARCHAR))"); // 53
																																								// agencyid
		// query.append(" ,rm.roleType "); // roleType
		query.append("		,FORMAT(t.bookingDate , 'dd-MM-yyyy HH:mm:ss') "); // 54
		query.append("		,t.receiveModeCode "); // 55
		query.append(" 		,CASE WHEN k.relationship = 'SELF' THEN 'SELF' ELSE rel.relationship END ");// 56
		query.append(
				" 		,(select top 1 minMobileNo from Country where countryCode = r.recvCountryCode) as 'minMobileNo' ");// 57
		query.append(
				" 		,(select top 1 maxMobileNo from Country where countryCode = r.recvCountryCode) as 'maxMobileNo' ");// 58

		query.append(" FROM							                    ");
		query.append("		 Transactions t ");
		query.append(
				"		LEFT JOIN Receiver k ON t.sendUserId = k.userId AND t.sendGroupId = k.groupId  AND  t.recvNickName = k.nickName, ");
		query.append("		TransactionStatusDetails tsd ,ReceiveMode rc, Sender s ");
		query.append("		, Receiver r LEFT JOIN Relationship rel  ON r.relationship = rel.relationshipValue 	"); 
		query.append("      , BRANCHMASTER b, Status st, usermaster um, AGENCYMASTER ag 		");
		query.append("  WHERE t.rgtn = tsd.rgtn					                  ");
		// query.append(" and tsd.statusCode IN ('202','402') ");
		query.append("	and tsd.statusCode IN ('402')	          						");
		// query.append(" and tsd.statusCode IN ('152','402','202', '205') ");
		// query.append(" and tsd.statusCode NOT IN ('401','402','501') ");
		query.append("	and t.receiveModeCode in ('CP','DTD')	            ");
		query.append("	and	t.txnRefNo = ?                      ");
		query.append("	and	t.recvGroupid = ?                      ");
		query.append("      and t.sendUserId = s.userId                 ");
		query.append(" and t.sendGroupId = s.groupId ");
		query.append("    and t.receiveModeCode = rc.receiveModeCode             ");
		query.append("     and t.branchid = b.BRANCHID                  ");
		query.append("    and t.agencyId = b.AGENCYID                   ");
		query.append("    and tsd.statusCode = st.statusCode             ");
		query.append("       AND t.recvGroupId = r.groupId            ");
		query.append("     AND t.recvUserId = r.userid                         ");
		query.append(" AND t.recvLoginId = r.loginId             ");
		query.append("     AND t.recvNickName = r.nickName          ");
		query.append("      and st.isActive='Y'          ");
		query.append("      and um.userId = s.userId        ");
		query.append("       and um.groupId = s.groupId         ");
		query.append("       AND tsd.recordStatus = 'A'        ");
		query.append("       AND b.AGENCYID = ag.agencyid        ");
		//query.append("       AND r.relationship = rel.relationshipValue        ");
		// query.append(" AND um.roleId = rm.roleId ");

		query.append(
				"       AND (       																																				");
		query.append(
				"       		NOT EXISTS (  SELECT 1 FROM TxnReceiverChangeDetail trcd WHERE trcd.rgtn = t.rgtn )       															");
		query.append(
				"       		OR       																																			");
		query.append(
				"       		EXISTS (  SELECT 1 FROM TxnReceiverChangeDetail trcd WHERE trcd.rgtn = t.rgtn AND trcd.prevStatusCode IN ('402') AND trcd.recordStatus = 'A' )		");
		query.append(
				"       )       																																					");

		params.add(txnRefNo);
		paramTypes.add(0);

		params.add(groupId);
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n 2457 getDisbursementPayoutDetails" + query + "\n Params : " + params + "\n result : "
					+ result.size(), "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error in getDisbursementPayoutDetails" + query + "\n Params : " + params,
					"disbursementPayout.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}
		RGUtil.decryptRowData(result, 9, 10, 11, 17, 18, 19, 34, 35, 36, 37);

		return result;
	}

	public ArrayList getTellerBranchDtls(String groupId, String userId) {
		ArrayList result = new ArrayList();
		StringBuffer query = new StringBuffer();
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		// String recvAgencyId = "";

		query.append(" select									");
		query.append(" 	a.agencyid,								"); // 0
		query.append(" 	a.branchid,								"); // 1
		query.append(" 	userid,									"); // 2
		query.append(" 	loginid,								"); // 3
		query.append(" 	isActive,								"); // 4
		//query.append("	b.recvCountryCode,						"); // 4
		//query.append("	b.COUNTRYCODE,							"); // 5
		query.append("	'',										"); // 5
		query.append("	'',										"); // 6
		query.append("	c.isAnywherePayout,						"); // 7
		query.append(" (Select top 1 isActive from userMaster um where um.userId=a.userid ) as userIsActive						"); // 8

		//query.append(" from AgencyUser a, BranchMaster b,agencymaster c		");
		query.append(" from AgencyUser a, agencymaster c		");
		query.append(" where									");
		query.append("  a.groupid=?								");
		query.append(" and a.userid=?							");
		//query.append(" and a.groupid = b.groupid				");
		//query.append(" and a.agencyid = b.agencyid				");
		//query.append(" and a.branchid = b.branchid				");
		query.append(" and a.groupid = c.groupid				");
		query.append(" and a.agencyid = c.agencyid				");

		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);

		try {

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log(
					"\n 2563 getTellerBranchDtls: query:  " + query + "params :" + params + "\n result: " + result.size(),
					"disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
		}
		catch (Throwable t) {
			Logger.log("Error in getTellerBranchDtls", "disbursementPayout.jsp", "disbursementPayoutAction", t,
					Logger.CRITICAL, groupId);
		}

		return result;
	}

	public ArrayList getTxnStatus(String groupId, String rgtn) {
		ArrayList result = new ArrayList();
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		statuscode,		");
		query.append("		a.sendUserId,		");
		query.append("		a.sendLoginId,		");
		query.append("		subStatusCode,		");
		query.append("		getDate()			");
		query.append(" FROM														");
		query.append("		transactions a,TransactionStatusDetails b			");

		if (!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");

		query.append(" WHERE				");
		query.append(" 		a.rgtn=b.rgtn		");
		query.append(" 	AND	a.sendgroupId = ?		");
		query.append(" 	AND	a.rgtn = ?				");

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n 2613 getTxnStatus: query:  " + query + "params :" + params + " result: " + result.size(),
					"disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error in getTxnStatus:", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t,
					Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getRGTN(String txnRefNo, String groupId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT TOP 1																");
		query.append("		a.agencyId,															");// 0
		query.append("		a.sendCountryCode,													");// 1
		query.append("		a.sendCurrencyCode,													");// 2
		query.append("		a.recvCountryCode,													");// 3
		query.append("		a.recvCurrencyCode,													");// 4
		query.append("		isNULL(b.PAYOUTPROCESSINGPARTNER,a.PROCESSINGPARTNER),				");// 5
		query.append("		a.sendRoleId,														");// 6
		query.append("		a.receiveModeCode,													");// 7
		query.append("		a.rgtn																");// 8
		query.append("		, a.recvNickName														");// 9
		query.append(" FROM																		");
		query.append(" 	 	transactions a,														");
		query.append(" 	 	TransactionStatusDetails b											");
		query.append(" WHERE  																	");
		query.append("		a.sendGroupId = ?													");
		query.append("	AND	a.rgtn = ?															");
		query.append("	AND	a.rgtn = b.rgtn														");

		params.add(groupId);
		paramTypes.add(0);
		params.add(txnRefNo);
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n 2661 getRGTN:  query :" + query + ": params :" + params + " result : " + result.size(),
					logFileName, "disbursementPayoutAction", null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error in getRGTNFromRefNo", logFileName, "disbursementPayoutAction", t, Logger.CRITICAL);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}

	public String checkForCommissionDefination(ArrayList commissionReqData) {
		String msgForNoDefFound = "";
		String groupId = "", agencyId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "",
				recvCurrencyCode = "", processingPartner = "", sendRoleId = "", receiveModeCode = "", sendRoleType = "",
				sendRoleName = "";
		
		Logger.log( "\n 2815 commissionReqData :  " + commissionReqData +"\n commissionReqData.size : " + commissionReqData.size(), logFileName, "disbursementPayoutAction", null, Logger.INFO);
		
		String logName = "disbursementPayoutAction";
		groupId = (String) commissionReqData.get(0);
		receiveModeCode = (String) commissionReqData.get(1);
		agencyId = (String) commissionReqData.get(2);
		recvCountryCode = (String) commissionReqData.get(3);
		recvCurrencyCode = (String) commissionReqData.get(4);
		sendCountryCode = (String) commissionReqData.get(5);
		sendCurrencyCode = (String) commissionReqData.get(6);
		sendRoleId = (String) commissionReqData.get(7);
		processingPartner = (String) commissionReqData.get(8);

		ArrayList commissionInputData = new ArrayList();
		commissionInputData.add(groupId);
		commissionInputData.add(receiveModeCode);
		commissionInputData.add(agencyId);
		commissionInputData.add(recvCountryCode);
		commissionInputData.add(recvCurrencyCode);
		commissionInputData.add(sendCountryCode);
		commissionInputData.add(sendCurrencyCode);
		commissionInputData.add(sendRoleId);
		commissionInputData.add(processingPartner);

		Logger.log( "\n 2837 commissionInputData :  " + commissionInputData +"\n commissionInputData.size : " + commissionInputData.size(), logFileName, logName, null, Logger.INFO);
		
		// For Specific AGENCYID and CountryCurrency
		ArrayList getAgentCommissionDefinationTableDataResult = new ArrayList();

		try {
			getAgentCommissionDefinationTableDataResult = getAgentCommissionDefinationTableData(commissionInputData, "Both");
			Logger.log( "\n 2846 While Transaction booking process Send Section getAgentCommissionDefinationTableDataResult :  " + getAgentCommissionDefinationTableDataResult.size(), logFileName, logName, null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("While Transaction booking process Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t, Logger.CRITICAL);
		}

		if (getAgentCommissionDefinationTableDataResult != null && getAgentCommissionDefinationTableDataResult.size() > 0) {
			String getIsAnyWherePayoutRes = "";
			getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);

			if (getIsAnyWherePayoutRes.contains("ANYWHERE PAYOUT")) {
				msgForNoDefFound = "DEFINATION_FOUND";
				return msgForNoDefFound;
			} else {
				// For Specific AGENCYID and CountryCurrency
				ArrayList getRecvAgentCommissionDefinationTableDataResult = new ArrayList();

				try {
					getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableData(commissionInputData, "Both");
					Logger.log( "getAgentCommissionDefinationTableDataResult :  " + getRecvAgentCommissionDefinationTableDataResult.size(), logFileName, logName, null, Logger.INFO);
				} catch (Throwable t) {
					Logger.log("Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t,
							Logger.CRITICAL);
				}

				if (getRecvAgentCommissionDefinationTableDataResult != null && getRecvAgentCommissionDefinationTableDataResult.size() > 0) {
					msgForNoDefFound = "DEFINATION_FOUND";
					return msgForNoDefFound;
				} else {
					// For Specific AGENCYID and All CountryCurrency
					ArrayList getRecvAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

					try {
						getRecvAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableData(
								commissionInputData, "SpecificAgency");
						Logger.log(
								"getAgentCommissionDefinationForSpecificAgencyRes :  "
										+ getRecvAgentCommissionDefinationForSpecificAgencyRes.size(),
								logFileName, logName, null, Logger.INFO);
					} catch (Throwable t) {
						Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName, logName,
								t, Logger.CRITICAL);
					}

					if (getRecvAgentCommissionDefinationForSpecificAgencyRes != null
							&& getRecvAgentCommissionDefinationForSpecificAgencyRes.size() > 0) {
						msgForNoDefFound = "DEFINATION_FOUND";
						return msgForNoDefFound;
					} else {
						// For All AGENCYID and Specific CountryCurrency
						ArrayList getRecvAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

						try {
							getRecvAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableData(
									commissionInputData, "SpecificCountryCurrency");
							Logger.log(
									"getAgentCommissionDefinationForSpecificCntCurrRes :  "
											+ getRecvAgentCommissionDefinationForSpecificCntCurrRes.size(),
									logFileName, logName, null, Logger.INFO);
						} catch (Throwable t) {
							Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName,
									logName, t, Logger.CRITICAL);
						}

						if (getRecvAgentCommissionDefinationForSpecificCntCurrRes != null
								&& getRecvAgentCommissionDefinationForSpecificCntCurrRes.size() > 0) {
							msgForNoDefFound = "DEFINATION_FOUND";
							return msgForNoDefFound;
						} else {
							// For All AGENCYID and All CountryCurrency
							ArrayList getRecvAgentCommissionDefinationForAllRes = new ArrayList();

							try {
								getRecvAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableData(
										commissionInputData, "All");
								Logger.log(
										"getAgentCommissionDefinationForAllRes :  "
												+ getRecvAgentCommissionDefinationForAllRes.size(),
										logFileName, logName, null, Logger.INFO);
							} catch (Throwable t) {
								Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName, logName, t,
										Logger.CRITICAL);
							}

							if (getRecvAgentCommissionDefinationForAllRes != null
									&& getRecvAgentCommissionDefinationForAllRes.size() > 0) {
								msgForNoDefFound = "DEFINATION_FOUND";
								return msgForNoDefFound;
							} else {
								msgForNoDefFound = "NO_DEFINATION_FOUND";
								Logger.log("While Transaction booking process No Defination found Recv :  ",
										logFileName, logName, null, Logger.INFO);
								return msgForNoDefFound;

							}
						}

					}
				}
			}
		} else {
			// For Specific AGENCYID and All CountryCurrency
			ArrayList getAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

			try {
				getAgentCommissionDefinationForSpecificAgencyRes = getAgentCommissionDefinationTableData(
						commissionInputData, "SpecificAgency");
				Logger.log(
						"While Transaction booking process  getAgentCommissionDefinationForSpecificAgencyRes :  "
								+ getAgentCommissionDefinationForSpecificAgencyRes.size(),
						logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log(
						"While Transaction booking process Error in getAgentCommissionDefinationForSpecificAgencyRes ",
						logFileName, logName, t, Logger.CRITICAL);
			}

			if (getAgentCommissionDefinationForSpecificAgencyRes != null
					&& getAgentCommissionDefinationForSpecificAgencyRes.size() > 0) {
				String getIsAnyWherePayoutRes = "";
				getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);

				if (getIsAnyWherePayoutRes.contains("ANYWHERE PAYOUT")) {
					msgForNoDefFound = "DEFINATION_FOUND";
					return msgForNoDefFound;
				} else {
					// For Specific AGENCYID and CountryCurrency
					ArrayList getRecvAgentCommissionDefinationTableDataResult = new ArrayList();

					try {
						getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableData(
								commissionInputData, "Both");
						Logger.log(
								"getAgentCommissionDefinationTableDataResult :  "
										+ getRecvAgentCommissionDefinationTableDataResult.size(),
								logFileName, logName, null, Logger.INFO);
					} catch (Throwable t) {
						Logger.log("Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t,
								Logger.CRITICAL);
					}

					if (getRecvAgentCommissionDefinationTableDataResult != null
							&& getRecvAgentCommissionDefinationTableDataResult.size() > 0) {
						msgForNoDefFound = "DEFINATION_FOUND";
						return msgForNoDefFound;
					} else {
						// For Specific AGENCYID and All CountryCurrency
						ArrayList getRecvAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

						try {
							getRecvAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableData(
									commissionInputData, "SpecificAgency");
							Logger.log(
									"getAgentCommissionDefinationForSpecificAgencyRes :  "
											+ getRecvAgentCommissionDefinationForSpecificAgencyRes.size(),
									logFileName, logName, null, Logger.INFO);
						} catch (Throwable t) {
							Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName,
									logName, t, Logger.CRITICAL);
						}

						if (getRecvAgentCommissionDefinationForSpecificAgencyRes != null
								&& getRecvAgentCommissionDefinationForSpecificAgencyRes.size() > 0) {
							msgForNoDefFound = "DEFINATION_FOUND";
							return msgForNoDefFound;
						} else {
							// For All AGENCYID and Specific CountryCurrency
							ArrayList getRecvAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

							try {
								getRecvAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableData(
										commissionInputData, "SpecificCountryCurrency");
								Logger.log(
										"getAgentCommissionDefinationForSpecificCntCurrRes :  "
												+ getRecvAgentCommissionDefinationForSpecificCntCurrRes.size(),
										logFileName, logName, null, Logger.INFO);
							} catch (Throwable t) {
								Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName,
										logName, t, Logger.CRITICAL);
							}

							if (getRecvAgentCommissionDefinationForSpecificCntCurrRes != null
									&& getRecvAgentCommissionDefinationForSpecificCntCurrRes.size() > 0) {
								msgForNoDefFound = "DEFINATION_FOUND";
								return msgForNoDefFound;
							} else {
								// For All AGENCYID and All CountryCurrency
								ArrayList getRecvAgentCommissionDefinationForAllRes = new ArrayList();

								try {
									getRecvAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableData(
											commissionInputData, "All");
									Logger.log(
											"getAgentCommissionDefinationForAllRes :  "
													+ getRecvAgentCommissionDefinationForAllRes.size(),
											logFileName, logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName, logName,
											t, Logger.CRITICAL);
								}

								if (getRecvAgentCommissionDefinationForAllRes != null
										&& getRecvAgentCommissionDefinationForAllRes.size() > 0) {
									msgForNoDefFound = "DEFINATION_FOUND";
									return msgForNoDefFound;
								} else {
									msgForNoDefFound = "NO_DEFINATION_FOUND";
									Logger.log("While Transaction booking process No Defination found Recv :  ",
											logFileName, logName, null, Logger.INFO);
									return msgForNoDefFound;

								}
							}

						}
					}
				}
			} else {
				// For All AGENCYID and Specific CountryCurrency
				ArrayList getAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

				try {
					getAgentCommissionDefinationForSpecificCntCurrRes = getAgentCommissionDefinationTableData(
							commissionInputData, "SpecificCountryCurrency");
					Logger.log(
							"While Transaction booking process getAgentCommissionDefinationForSpecificCntCurrRes :  "
									+ getAgentCommissionDefinationForSpecificCntCurrRes.size(),
							logFileName, logName, null, Logger.INFO);
				} catch (Throwable t) {
					Logger.log(
							"While Transaction booking process Error in getAgentCommissionDefinationForSpecificCntCurrRes ",
							logFileName, logName, t, Logger.CRITICAL);
				}

				if (getAgentCommissionDefinationForSpecificCntCurrRes != null
						&& getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0) {
					String getIsAnyWherePayoutRes = "";
					getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);

					if (getIsAnyWherePayoutRes.contains("ANYWHERE PAYOUT")) {
						msgForNoDefFound = "DEFINATION_FOUND";
						return msgForNoDefFound;
					} else {
						// For Specific AGENCYID and CountryCurrency
						ArrayList getRecvAgentCommissionDefinationTableDataResult = new ArrayList();

						try {
							getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableData(
									commissionInputData, "Both");
							Logger.log(
									"getAgentCommissionDefinationTableDataResult :  "
											+ getRecvAgentCommissionDefinationTableDataResult.size(),
									logFileName, logName, null, Logger.INFO);
						} catch (Throwable t) {
							Logger.log("Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t,
									Logger.CRITICAL);
						}

						if (getRecvAgentCommissionDefinationTableDataResult != null
								&& getRecvAgentCommissionDefinationTableDataResult.size() > 0) {
							msgForNoDefFound = "DEFINATION_FOUND";
							return msgForNoDefFound;
						} else {
							// For Specific AGENCYID and All CountryCurrency
							ArrayList getRecvAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

							try {
								getRecvAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableData(
										commissionInputData, "SpecificAgency");
								Logger.log(
										"getAgentCommissionDefinationForSpecificAgencyRes :  "
												+ getRecvAgentCommissionDefinationForSpecificAgencyRes.size(),
										logFileName, logName, null, Logger.INFO);
							} catch (Throwable t) {
								Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName,
										logName, t, Logger.CRITICAL);
							}

							if (getRecvAgentCommissionDefinationForSpecificAgencyRes != null
									&& getRecvAgentCommissionDefinationForSpecificAgencyRes.size() > 0) {
								msgForNoDefFound = "DEFINATION_FOUND";
								return msgForNoDefFound;
							} else {
								// For All AGENCYID and Specific CountryCurrency
								ArrayList getRecvAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

								try {
									getRecvAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableData(
											commissionInputData, "SpecificCountryCurrency");
									Logger.log(
											"getAgentCommissionDefinationForSpecificCntCurrRes :  "
													+ getRecvAgentCommissionDefinationForSpecificCntCurrRes.size(),
											logFileName, logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ",
											logFileName, logName, t, Logger.CRITICAL);
								}

								if (getRecvAgentCommissionDefinationForSpecificCntCurrRes != null
										&& getRecvAgentCommissionDefinationForSpecificCntCurrRes.size() > 0) {
									msgForNoDefFound = "DEFINATION_FOUND";
									return msgForNoDefFound;
								} else {
									// For All AGENCYID and All CountryCurrency
									ArrayList getRecvAgentCommissionDefinationForAllRes = new ArrayList();

									try {
										getRecvAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableData(
												commissionInputData, "All");
										Logger.log(
												"getAgentCommissionDefinationForAllRes :  "
														+ getRecvAgentCommissionDefinationForAllRes.size(),
												logFileName, logName, null, Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName,
												logName, t, Logger.CRITICAL);
									}

									if (getRecvAgentCommissionDefinationForAllRes != null
											&& getRecvAgentCommissionDefinationForAllRes.size() > 0) {
										msgForNoDefFound = "DEFINATION_FOUND";
										return msgForNoDefFound;
									} else {
										msgForNoDefFound = "NO_DEFINATION_FOUND";
										Logger.log("While Transaction booking process No Defination found Recv :  ",
												logFileName, logName, null, Logger.INFO);
										return msgForNoDefFound;

									}
								}

							}
						}
					}
				} else {
					// For All AGENCYID and All CountryCurrency
					ArrayList getAgentCommissionDefinationForAllRes = new ArrayList();

					try {
						getAgentCommissionDefinationForAllRes = getAgentCommissionDefinationTableData(
								commissionInputData, "All");
						Logger.log(
								"While Transaction booking process getAgentCommissionDefinationForAllRes :  "
										+ getAgentCommissionDefinationForAllRes.size(),
								logFileName, logName, null, Logger.INFO);
					} catch (Throwable t) {
						Logger.log("While Transaction booking process Error in getAgentCommissionDefinationForAllRes ",
								logFileName, logName, t, Logger.CRITICAL);
					}

					if (getAgentCommissionDefinationForAllRes != null
							&& getAgentCommissionDefinationForAllRes.size() > 0) {
						String getIsAnyWherePayoutRes = "";
						getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);

						if (getIsAnyWherePayoutRes.contains("ANYWHERE PAYOUT")) {
							msgForNoDefFound = "DEFINATION_FOUND";
							return msgForNoDefFound;
						} else {
							// For Specific AGENCYID and CountryCurrency
							ArrayList getRecvAgentCommissionDefinationTableDataResult = new ArrayList();

							try {
								getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableData(
										commissionInputData, "Both");
								Logger.log(
										"getAgentCommissionDefinationTableDataResult :  "
												+ getRecvAgentCommissionDefinationTableDataResult.size(),
										logFileName, logName, null, Logger.INFO);
							} catch (Throwable t) {
								Logger.log("Error in getAgentCommissionDefinationTableDataResult ", logFileName,
										logName, t, Logger.CRITICAL);
							}

							if (getRecvAgentCommissionDefinationTableDataResult != null
									&& getRecvAgentCommissionDefinationTableDataResult.size() > 0) {
								msgForNoDefFound = "DEFINATION_FOUND";
								return msgForNoDefFound;
							} else {
								// For Specific AGENCYID and All CountryCurrency
								ArrayList getRecvAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

								try {
									getRecvAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableData(
											commissionInputData, "SpecificAgency");
									Logger.log(
											"getAgentCommissionDefinationForSpecificAgencyRes :  "
													+ getRecvAgentCommissionDefinationForSpecificAgencyRes.size(),
											logFileName, logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ",
											logFileName, logName, t, Logger.CRITICAL);
								}

								if (getRecvAgentCommissionDefinationForSpecificAgencyRes != null
										&& getRecvAgentCommissionDefinationForSpecificAgencyRes.size() > 0) {
									msgForNoDefFound = "DEFINATION_FOUND";
									return msgForNoDefFound;
								} else {
									// For All AGENCYID and Specific CountryCurrency
									ArrayList getRecvAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

									try {
										getRecvAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableData(
												commissionInputData, "SpecificCountryCurrency");
										Logger.log(
												"getAgentCommissionDefinationForSpecificCntCurrRes :  "
														+ getRecvAgentCommissionDefinationForSpecificCntCurrRes.size(),
												logFileName, logName, null, Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ",
												logFileName, logName, t, Logger.CRITICAL);
									}

									if (getRecvAgentCommissionDefinationForSpecificCntCurrRes != null
											&& getRecvAgentCommissionDefinationForSpecificCntCurrRes.size() > 0) {
										msgForNoDefFound = "DEFINATION_FOUND";
										return msgForNoDefFound;
									} else {
										// For All AGENCYID and All CountryCurrency
										ArrayList getRecvAgentCommissionDefinationForAllRes = new ArrayList();

										try {
											getRecvAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableData(
													commissionInputData, "All");
											Logger.log(
													"getAgentCommissionDefinationForAllRes :  "
															+ getRecvAgentCommissionDefinationForAllRes.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName,
													logName, t, Logger.CRITICAL);
										}

										if (getRecvAgentCommissionDefinationForAllRes != null
												&& getRecvAgentCommissionDefinationForAllRes.size() > 0) {
											msgForNoDefFound = "DEFINATION_FOUND";
											return msgForNoDefFound;
										} else {
											msgForNoDefFound = "NO_DEFINATION_FOUND";
											Logger.log("While Transaction booking process No Defination found Recv :  ",
													logFileName, logName, null, Logger.INFO);
											return msgForNoDefFound;

										}
									}

								}
							}
						}
					} else {
						msgForNoDefFound = "NO_DEFINATION_FOUND";
						Logger.log("While Transaction booking process No Defination found :  ", logFileName, logName,
								null, Logger.INFO);
						return msgForNoDefFound;
					}
				}
			}
		}
	}

	public ArrayList getAgentCommissionDefinationTableData(ArrayList commissionInputData, String definationRule) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();
		String logName = "disbursementPayoutAction";

		Logger.log( "\n 3313 commissionInputData :  " + commissionInputData +"\n commissionInputData.size : " + commissionInputData.size(), logFileName, logName, null, Logger.INFO);
		
		try {
			selectQry.append(" SELECT TOP 1																	");
			selectQry.append("		commissionStructure,													");// 0
			selectQry.append("		commissionPeriod														");// 1
			selectQry.append(" FROM																			");
			selectQry.append(" 	 	AgentCommissionShareRuleDtls											");
			selectQry.append(" WHERE  																		");
			selectQry.append("		groupid = ?																");
			selectQry.append(" AND ISACTIVE='Y'																");
			selectQry.append(" AND remitType = 'SEND'														");
			selectQry.append(" AND receiveModeCode = ?														");
			selectQry.append(" AND agencyId = ?																");
			selectQry.append(" AND recvCountryCode = ?														");
			selectQry.append(" AND recvCurrencyCode = ?														");
			selectQry.append(" AND sendCountryCode = ?														");
			selectQry.append(" AND sendCurrencyCode = ?														");
			selectQry.append(" AND roleid = ?																");

			params.add((String) commissionInputData.get(0));
			paramTypes.add(0);
			params.add((String) commissionInputData.get(1));
			paramTypes.add(0);
			if ("Both".equalsIgnoreCase(definationRule)) {
				params.add((String) commissionInputData.get(2));
				paramTypes.add(0);
				params.add((String) commissionInputData.get(3));
				paramTypes.add(0);
				params.add((String) commissionInputData.get(4));
				paramTypes.add(0);
			} else if ("SpecificAgency".equalsIgnoreCase(definationRule)) {
				params.add((String) commissionInputData.get(2));
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
			} else if ("SpecificCountryCurrency".equalsIgnoreCase(definationRule)) {
				params.add("0");
				paramTypes.add(0);
				params.add((String) commissionInputData.get(3));
				paramTypes.add(0);
				params.add((String) commissionInputData.get(4));
				paramTypes.add(0);
			} else if ("All".equalsIgnoreCase(definationRule)) {
				params.add("0");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
			}

			params.add((String) commissionInputData.get(5));
			paramTypes.add(0);
			params.add((String) commissionInputData.get(6));
			paramTypes.add(0);
			params.add((String) commissionInputData.get(7));
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes,
						(String) commissionInputData.get(0));
				Logger.log(" getAgentCommissionDefinationTableData selectQry : " + selectQry + "\n params : " + params
						+ "\n result : " + result.size(), logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in getAgentCommissionDefinationTableData inner", logFileName, logName, t,
						Logger.CRITICAL);
			}
		} catch (Throwable t) {
			Logger.log("Error in getAgentCommissionDefinationTableData outer", logFileName, logName, t,
					Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public String getCheckIsAnyWherePayoutAgency(ArrayList commissionInputData) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();
		String agencyNameForAnywereCheck = "N";
		String logName = "disbursementPayoutAction";

		try {
			selectQry.append(" SELECT TOP 1																	");
			selectQry.append("		AGENCYNAME																");// 0
			selectQry.append(" FROM																			");
			selectQry.append(" 	 	AGENCYMASTER															");
			selectQry.append(" WHERE  																		");
			selectQry.append("		groupid = ?																");
			selectQry.append(" AND ISACTIVE='Y'																");
			selectQry.append(" AND agencyId = ?																");

			params.add((String) commissionInputData.get(0));
			paramTypes.add(0);
			params.add((String) commissionInputData.get(8));
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes,
						(String) commissionInputData.get(0));
				Logger.log(" getCheckIsAnyWherePayoutAgency selectQry : " + selectQry + "\n params : " + params
						+ "\n result : " + result.size(), logFileName, logName, null, Logger.INFO);

				if (result != null && result.size() > 0) {
					for (int i = 0; i < result.size(); i++) {
						String[] temp21 = (String[]) result.get(i);
						agencyNameForAnywereCheck = temp21[0] == null ? "N" : temp21[0];
					}
				}
			} catch (Throwable t) {
				Logger.log("Error in getCheckIsAnyWherePayoutAgency inner", logFileName, logName, t, Logger.CRITICAL);
			}
		} catch (Throwable t) {
			Logger.log("Error in getCheckIsAnyWherePayoutAgency outer", logFileName, logName, t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return agencyNameForAnywereCheck.toUpperCase();
	}

	public ArrayList getRecvAgentCommissionDefinationTableData(ArrayList commissionInputData, String definationRule) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();
		String logName = "disbursementPayoutAction";

		try {
			selectQry.append(" SELECT TOP 1											");
			selectQry.append("		commissionStructure,							");// 0
			selectQry.append("		commissionPeriod								");// 1
			selectQry.append(" FROM													");
			selectQry.append(" 	 	AgentCommissionShareRuleDtls					");
			selectQry.append(" WHERE  												");
			selectQry.append("		groupid = ?										");
			selectQry.append(" AND ISACTIVE='Y'										");
			selectQry.append(" AND remitType = 'RECV'								");
			selectQry.append(" AND receiveModeCode = ?								");
			selectQry.append(" AND agencyId = ?										");
			selectQry.append(" AND sendCountryCode = ?								");
			selectQry.append(" AND sendCurrencyCode = ?								");
			selectQry.append(" AND recvCountryCode = ?								");
			selectQry.append(" AND recvCurrencyCode = ?								");
			selectQry.append(" AND roleid = ?										");

			params.add((String) commissionInputData.get(0));
			paramTypes.add(0);
			params.add((String) commissionInputData.get(1));
			paramTypes.add(0);
			if ("Both".equalsIgnoreCase(definationRule)) {
				params.add((String) commissionInputData.get(8));
				paramTypes.add(0);
				params.add((String) commissionInputData.get(5));
				paramTypes.add(0);
				params.add((String) commissionInputData.get(6));
				paramTypes.add(0);
			} else if ("SpecificAgency".equalsIgnoreCase(definationRule)) {
				params.add((String) commissionInputData.get(8));
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
			} else if ("SpecificCountryCurrency".equalsIgnoreCase(definationRule)) {
				params.add("0");
				paramTypes.add(0);
				params.add((String) commissionInputData.get(5));
				paramTypes.add(0);
				params.add((String) commissionInputData.get(6));
				paramTypes.add(0);
			} else if ("All".equalsIgnoreCase(definationRule)) {
				params.add("0");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
			}

			params.add((String) commissionInputData.get(3));
			paramTypes.add(0);
			params.add((String) commissionInputData.get(4));
			paramTypes.add(0);
			params.add((String) commissionInputData.get(7));
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes,
						(String) commissionInputData.get(0));
				Logger.log("\n 1090 getRecvAgentCommissionDefinationTableData selectQry : " + selectQry + "\n params : "
						+ params + "\n result : " + result.size(), logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in getRecvAgentCommissionDefinationTableData inner", logFileName, logName, t,
						Logger.CRITICAL);
			}
		} catch (Throwable t) {
			Logger.log("Error in getRecvAgentCommissionDefinationTableData outer", logFileName, logName, t,
					Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public boolean checkRecvAgentExistInDealBalance(String groupId, String agencyId) {
		ArrayList result = new ArrayList();
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		boolean rateAgentBalanceflag = false;
		String logName = "disbursementPayoutAction";

		query.append("  select 												");
		query.append("  	a.agencyId,                                     ");// 0
		query.append("  	a.prefundBalance,                               ");// 1
		query.append("  	a.USDBalance,                                   ");// 2
		query.append("  	a.recvBalance,                                  ");// 3
		query.append("  	b.FUNDING_TYPE                                  ");// 4
		query.append("  from GroupBankDealBalance a,                        ");
		query.append("  	AGENCYMASTER b                                  ");
		query.append("  where                                               ");
		query.append("  	 a.groupId=b.GROUPID                            ");
		query.append("  	 and a.groupId= ?	                            ");
		query.append("  	 and a.agencyId= ?	                            ");
		query.append("  	 and a.agencyId=b.AGENCYID                      ");
		query.append("  	 and b.ISACTIVE='Y'                             ");
		query.append("  	 and b.remitType in('BOTH','RECV-RECEIVER')     ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);

		try {

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log(
					"\n 3476 exist result : " + result.size() + "\nparams :" + params
							+ "\n checkRecvAgentExistInDealBalance query: " + query,
					"disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO, groupId);
			if (result != null && result.size() > 0) {
				rateAgentBalanceflag = true;
			}
		} catch (Throwable t) {
			Logger.log("Error in checkRecvAgentExistInDealBalance", "disbursementPayoutAction.jsp",
					"disbursementPayoutAction", t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return rateAgentBalanceflag;
	}

	public String getCheckAgencyFundingType(String groupId, String agencyId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();
		String agentFundingType = "";
		String logName = "disbursementPayoutAction";

		try {
			selectQry.append(" SELECT TOP 1																	");
			selectQry.append("		AGENCYNAME,																");// 0
			selectQry.append("		FUNDING_TYPE																");// 1
			selectQry.append(" FROM																			");
			selectQry.append(" 	 	AGENCYMASTER															");
			selectQry.append(" WHERE  																		");
			selectQry.append("		groupid = ?																");
			selectQry.append(" AND ISACTIVE='Y'																");
			selectQry.append(" AND agencyId = ?																");

			params.add(groupId);
			paramTypes.add(0);
			params.add(agencyId);
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log("\n 3525 getCheckAgencyFundingType selectQry : " + selectQry + "\n params : " + params
						+ "\n result : " + result.size(), logFileName, logName, null, Logger.INFO);

				if (result != null && result.size() > 0) {
					for (int i = 0; i < result.size(); i++) {
						String[] temp21 = (String[]) result.get(i);
						agentFundingType = temp21[1] == null ? "" : temp21[1];
					}
				}

			} catch (Throwable t) {
				Logger.log("Error in getCheckAgencyFundingType inner", logFileName, logName, t, Logger.CRITICAL);
			}
		} catch (Throwable t) {
			Logger.log("Error in getCheckAgencyFundingType outer", logFileName, logName, t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return agentFundingType.toUpperCase();
	}

	public int updateTxnStatus(String rgtn, String statusCode, String groupId, String updatedBy) {
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params = null;

		ArrayList<Integer> paramTypes = null;
		int insertResult = -1;

		try {
			updQry = new StringBuffer();

			updQry.append(" UPDATE  TransactionStatusDetails SET	");
			updQry.append("		statusCode			= ? ,		");

			if ("202".equals(statusCode))
				updQry.append("		substatusCode			= '' ,		");

			updQry.append("		updatedBy			= ? ,		");
			updQry.append("		updatedDate			= GETDATE() ");
			updQry.append("	WHERE 								");
			updQry.append("		rgtn				= ?			");
			updQry.append("	AND	recordStatus		= 'A'		");

			params = new ArrayList<Object>();
			paramTypes = new ArrayList<Integer>();

			params.add(statusCode);
			paramTypes.add(0);
			params.add(updatedBy);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			insertResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			Logger.log("\n 1190 insertResult2 " + insertResult + "updQry :" + updQry + "params: " + params,
					"disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

		} catch (Throwable t) {
			Logger.log("Error in updateTxnStatus" + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", t,
					Logger.CRITICAL, groupId);
			insertResult = -1;
		}

		return insertResult;
	}

	public int updateDisbursementPayoutDetails(ArrayList disbursementPayoutInfo, String statusCode, String groupId,
			String isAnywherePayout, String loginUserRecvAgencyId, String recvCountryCode, String getDate) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		com.api.remitGuru.component.util.RGUtil RGUtil = new com.api.remitGuru.component.util.RGUtil();

		String PayDate_tzTime = "";
		try {
			SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			PayDate_tzTime = outputFormat.format(new Date());

		} catch (Exception t) {
			Logger.log("In updateDisbursementPayoutDetails() Error in formatting timezone getFormatedDatetimeTz", "disbursementPayoutAction.java",
					"disbursementPayoutAction", t, Logger.CRITICAL, "ALN");

		}
		String payDate_Tz = RGUtil.getTzFormatedDatetime(recvCountryCode, PayDate_tzTime, "ALN");

		try {
			updQry.append(" UPDATE	TransactionStatusDetails  SET 		");
			updQry.append("		statusCode			= ?,	        	");
			updQry.append("		updatedBy			= ?,		        ");// 0
			updQry.append("		updatedDate			= GETDATE(),	    ");// 1
			updQry.append("		PAYOUTPROCESSINGPARTNER	= ?,	    	");// 3
			updQry.append("		PAYOUTPROCESSINGBRANCH	= ?	,	    	");// 4
			updQry.append("		payDate = getdate(),					");
			updQry.append("	    PayDate_tz = ?							 ");
			updQry.append("     WHERE  rgtn = ?                         ");// 2

			params.add("203"); // statusCode
			paramTypes.add(0);
			params.add((String) disbursementPayoutInfo.get(1)); // updatedBy
			// params.add("-7"); //updatedBy
			paramTypes.add(0);

			if ("Y".equals(isAnywherePayout)) {
				params.add(loginUserRecvAgencyId); // PAYOUTPROCESSINGPARTNER
				paramTypes.add(0);
			} else {
				params.add((String) disbursementPayoutInfo.get(3)); // PAYOUTPROCESSINGPARTNER
				paramTypes.add(0);
			}

			params.add((String) disbursementPayoutInfo.get(4)); // PAYOUTPROCESSINGBRANCH
			paramTypes.add(0);
			params.add(payDate_Tz);
			paramTypes.add(0);
			params.add((String) disbursementPayoutInfo.get(2)); // rgtn
			paramTypes.add(0);

			updQry.append(" UPDATE	Transactions  SET 		");
			updQry.append("		recvMobileNo = ?	       	");// 6
			updQry.append("     WHERE  rgtn = ?             ");// 2

			// EncryptionDecryption ed = EncryptionDecryption.getEncryptionDecryption();
			com.api.remitGuru.component.util.EncryptionDecryption2 encDec = com.api.remitGuru.component.util.EncryptionDecryption2.getEncryptionDecryption();

			params.add(encDec.encryptString((String) disbursementPayoutInfo.get(5))); // recvMobileNo_verf
			paramTypes.add(0);

			params.add((String) disbursementPayoutInfo.get(2)); // rgtn
			paramTypes.add(0);

			try {
				// System.out.println("Query:: "+updQry);
				Logger.log("\n 1275 updateDisbursementPayoutDetails : " + updQry.toString() + "\n params " + params, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateDisbursementPayoutDetails", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);

				updateResult = -1;
			}

		} catch (Throwable t) {
			updateResult = -1;
			Logger.log("Error in catch updateDisbursementPayoutDetails : " + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}

		if("ALN".equals(groupId) && updateResult > 0)
		{
			//START - Added by Yashashree to update the intrm conv rate at payout :: 
			try
			{
				//Logger.log("Before calling getUpdateRecvExchangeRateAtPayout() for RGTN :"+(String) disbursementPayoutInfo.get(2), "AlfaNowPartnerDisbProcessingDaemon.java", "disbursementPayoutAction", null, Logger.INFO,groupId);

				com.api.remitGuru.web.controller.GroupCurrencyRateController grpCnt = new com.api.remitGuru.web.controller.GroupCurrencyRateController();
				int updtRes = grpCnt.getUpdateRecvExchangeRateAtPayout(groupId, (String) disbursementPayoutInfo.get(2));
			}
			catch(Throwable e)
			{
				Logger.log("Error while updating In updateDisbursementPayoutDetails() for RGTN :"+(String) disbursementPayoutInfo.get(2), "AlfaNowPartnerDisbProcessingDaemon.java", "disbursementPayoutAction", null, Logger.CRITICAL,groupId);
			}
			//END - Added by Yashashree to update the intrm conv rate at payout ::
		}

		return updateResult;
	}

	public int updateStatusRemarks(ArrayList statusRemarksInfo, String groupId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		Logger.log("In updateStatusRemarks() ", "disbursementPayoutAction.jsp", "disbursementPayoutAction", null,
				Logger.INFO);

		try {
			updQry.append(" UPDATE	TransactionStatusDetails  SET 		");
			updQry.append("		statusRemarks = statusRemarks + '-'+ ? ,");// 0
			// updQry.append(" statusRemarks = isnull(StatusRemarks,'') ,");//0
			// isnull(StatusRemarks,'')
			updQry.append("		updatedBy			= ?,		        ");// 1
			updQry.append("		updatedDate			= GETDATE()		    ");// 2
			updQry.append("     WHERE  rgtn = ?                         ");// 3
			updQry.append("     and  statusCode = '203'                 ");// 4

			params.add((String) statusRemarksInfo.get(0)); // statusRemarks
			paramTypes.add(0);
			params.add((String) statusRemarksInfo.get(1)); // updatedBy
			paramTypes.add(0);
			params.add((String) statusRemarksInfo.get(3)); // rgtn
			paramTypes.add(0);
			// params.add((String)statusRemarksInfo.get(4)); //statusCode = '205'
			// paramTypes.add(0);

			try {
				// System.out.println("Query:: "+updQry);
				Logger.log("updateStatusRemarks : " + updQry.toString() + "\n params " + params, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);

				Logger.log("\n 2691 updateStatusRemarks updQry " + updQry + "\n" + params, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateStatusRemarks", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
				updateResult = -1;
			}

		} catch (Throwable t) {
			updateResult = -1;
			Logger.log("Error in catch updateStatusRemarks : " + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}

		return updateResult;
	}
	
	public int updateRecvRequestAltDtls(String groupId, String rgtn, String updatedBy, ArrayList RecvRequestAltDtlsData) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		Logger.log("\n 3894 In updateRecvRequestAltDtls " + RecvRequestAltDtlsData, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);

		try {
			updQry.append(" UPDATE	TransactionsAltDetails  SET 		"); 
			updQry.append("		payoutLocation			= ?,		        ");// 0
			updQry.append("		docType					= ?,		        ");// 1
			updQry.append("		docIdNumber				= ?,		        ");// 2
			updQry.append("		docIssueDate			= ?,		        ");// 3
			updQry.append("		docExpiryDate			= ?,		        ");// 4
			updQry.append("		dob						= ?,		        ");// 5
			updQry.append("		address					= ?,		        ");// 6
			updQry.append("		mobileCountryCode		= ?,		        ");// 7
			updQry.append("		mobileNo				= ?,		        ");// 8
			updQry.append("		updatedBy				= ?,		        ");// 9
			updQry.append("		updatedDate				= GETDATE()		    ");// 
			updQry.append("     WHERE  rgtn = ?                         	");// 10

			params.add((String) RecvRequestAltDtlsData.get(0)); // payoutLocation 0 
			paramTypes.add(0);
			params.add((String) RecvRequestAltDtlsData.get(1)); // docType 1 
			paramTypes.add(0);
			params.add((String) RecvRequestAltDtlsData.get(2)); // docIdNumber 2
			paramTypes.add(0);
			params.add((String) RecvRequestAltDtlsData.get(3)); // docIssueDate 3 
			paramTypes.add(0);
			params.add((String) RecvRequestAltDtlsData.get(4)); // docExpiryDate 4
			paramTypes.add(0);
			params.add((String) RecvRequestAltDtlsData.get(5)); // dob 5
			paramTypes.add(0);
			params.add((String) RecvRequestAltDtlsData.get(6)); // address 6 
			paramTypes.add(0);
			params.add((String) RecvRequestAltDtlsData.get(7)); // mobileCountryCode 7 
			paramTypes.add(0);
			params.add((String) RecvRequestAltDtlsData.get(8)); // mobileNo 8 
			paramTypes.add(0);			
			params.add(updatedBy); // updatedBy 9
			paramTypes.add(0);
			
			params.add(rgtn); // rgtn 10
			paramTypes.add(0); 

			try { 
				Logger.log("\n 3936 updateStatusRemarks : " + updQry.toString() + "\n params " + params, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);

				Logger.log("\n 3939 updateStatusRemarks updQry " + updQry + "\n" + params + " updateResult: " + updateResult, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateStatusRemarks", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
				updateResult = -1;
			}

		} catch (Throwable t) {
			updateResult = -1;
			Logger.log("Error in catch updateStatusRemarks : " + t, "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}

		return updateResult;
	}
	
	public int insertRecvDocumentDataDisbursementPayout(ArrayList uploadData)
	{
		ArrayList result							= new ArrayList();
		ArrayList<Object> params	  = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry			  = new StringBuffer();
		int insResult				  = -1;
		int docInsResult			  = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)uploadData.get(0));
 
		Logger.log("\n 4075" , "disbursementPayoutAction.java", "disbursementPayoutAction", null, Logger.INFO, (String)uploadData.get(0));
		try
		{
			insQry		= new StringBuffer();
 
			insQry.append("	INSERT INTO ReceiverRiskDocUploadDetails	");
			insQry.append("		( groupId,							");
			insQry.append("		  sendUserId,						");
			insQry.append("		  recvUserId,						");
			insQry.append("		  recvloginId,						");
			insQry.append("		  recvNickName,						");
			insQry.append("		  docType,							");
			insQry.append("		  recordStatus,						");
			insQry.append("		  createdBy,						");
			insQry.append("		  createdDate,						");
			insQry.append("		  fileName,							");
			insQry.append("		  fileloc,							");	
			insQry.append("		  issueDate,						");	
			insQry.append("		  expiryDate,						");	
			insQry.append("		  idDocOrigin,						");
			insQry.append("		  docIdNumber,						");
			insQry.append("		  uploadedBy,						");
			insQry.append("		  uploadDate,						");
			insQry.append("		  originalFileName,					");
			insQry.append("		  rgtn 	,			 				");
			insQry.append("		  uploadsrc)						");
			insQry.append("	VALUES									");
			insQry.append("		( 									");
			insQry.append("		  ?,								");//groupId
			insQry.append("		  ?,								");//sendUserId
			insQry.append("		  ?,								");//recvUserId
			insQry.append("		  ?,								");//recvLoginId
			insQry.append("		  ?,								");//recvNickName
			insQry.append("		  ?,								");//docType
			insQry.append("		  ?,								");//recordStatus
			insQry.append("		  ?,								");//createdBy
			insQry.append("	" + currentdatetime + ",		");//createdDate
			insQry.append("		  ?,								");//fileName
			insQry.append("		  ?,								");//fileloc
			insQry.append("		  ?,								");//issueDate
			insQry.append("		  ?,								");//expiryDate
			insQry.append("		  ?,								");//idDocOrigin
			insQry.append("		  ?,								");//docIdNumber
			insQry.append("		  ?,								");//uploadedBy
			insQry.append(" " + currentdatetime + " ,				");
			insQry.append(" 	  ? ,								");//originalFileName
			insQry.append(" 	  ? ,								");//rgtn
			insQry.append(" 	  ? )								");//uploadSrc
		
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)uploadData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)uploadData.get(1));//sendUserId
			paramTypes.add(0);
			params.add((String)uploadData.get(1));//recvUserId
			paramTypes.add(0);
			params.add((String)uploadData.get(1));//recvLoginId
			paramTypes.add(0);
			params.add(((String)uploadData.get(9)).toUpperCase());//recvNickName
			paramTypes.add(0);
			params.add((String)uploadData.get(3));//docType
			paramTypes.add(0);
			params.add((String)uploadData.get(4));//recordStatus
			paramTypes.add(0);
			params.add((String)uploadData.get(2));//createdBy
			paramTypes.add(0);
			params.add((String)uploadData.get(11));//fileName
			paramTypes.add(0);
			params.add((String)uploadData.get(12));//fileloc
			paramTypes.add(0);
			params.add((String)uploadData.get(15));//issueDate
			paramTypes.add(0);
			params.add((String)uploadData.get(16));//expiryDate
			paramTypes.add(0);
			params.add((String)uploadData.get(17));//idDocOrigin
			paramTypes.add(0);
			params.add((String)uploadData.get(18));//docIdNumber
			paramTypes.add(0);
			params.add((String)uploadData.get(8));//uploadedBy
			paramTypes.add(0);
			params.add((String)uploadData.get(19));//originalFileName
			paramTypes.add(0);
			params.add((String)uploadData.get(20));//rgtn
			paramTypes.add(0);
			params.add((String)uploadData.get(21));//rgtn
			paramTypes.add(0);
 
				
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)uploadData.get(0))))
				insResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)uploadData.get(0), new String [] { "SRDUID" });
			else
				insResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)uploadData.get(0));
			
			Logger.log("\n 4169 Result of Add document data insertDocumentData :"+insResult+": insQry : "+ insQry + " params : "  + params , "disbursementPayoutAction.java", "disbursementPayoutAction", null, Logger.INFO, (String)uploadData.get(0));
			
 
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertDocumentData inner catch", "disbursementPayoutAction.java", "disbursementPayoutAction", t, Logger.CRITICAL, (String)uploadData.get(0));
			insResult = -1;
		}
		
		Logger.log("Result of Add document data insertDocumentData :"+insResult+":", "disbursementPayoutAction.java", "disbursementPayoutAction", null, Logger.INFO, (String)uploadData.get(0));

		/*try
		{
			if(insResult >= 0)
			{
				EventHandler eh = new EventHandler();
				eh.setGroupId((String)uploadData.get(0));
				eh.setUserId((String)uploadData.get(1));
				//eh.setLoginId((String)uploadData.get(2));
				eh.setMailBody((String)uploadData.get(7));

				if(((String)uploadData.get(5)).equals("Y"))
				{
					eh.setEventName(Constants.SENDER_KYCDOC_UPLOAD_MAIL);
					eh.raiseEvent();
				}
				
				if(((String)uploadData.get(6)).equals("Y"))
				{
					eh.setSubject("KYC Document - " + ((String)uploadData.get(2)).toUpperCase());
					eh.setEventName(Constants.ADMIN_KYCDOC_UPLOAD_MAIL);
					eh.raiseEvent();
				}
				
				String docSaveType = uploadData.get(12) == null ? "" : (String)uploadData.get(12);
				if("F".equals(docSaveType)) {
					//save doc in folder
					//code later
				}
				else if("D".equals(docSaveType)) {
					//save doc in DataBase
					try
					{
						if(null != uploadData.get(13))
						{
							insQry		= new StringBuffer();
							
							insQry.append(" INSERT INTO RecvFileUploadDetails ( ");
							insQry.append("            rrduId,    			");//0
							insQry.append("            fileName,    		");//1
							insQry.append("            fileData,    		");//1
							insQry.append("            createdBy, 			");//2
							insQry.append("            mimeType,   			");//14
							insQry.append("            createdDate   		");//17
							insQry.append("           ) VALUES (   			");//17
							insQry.append("              ?, 				");//srduId
							insQry.append("              ?, 				");//fileName
							insQry.append("              ?, 				");//fileData
							insQry.append("              ?,    				");//createdBy
							insQry.append("              ?,    				");//mimeType
							insQry.append(" " + currentdatetime +"");//createdDate
							insQry.append("              )    				");

							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							
							params.add(""+insResult); //srduId
							paramTypes.add(0);
							params.add((String)uploadData.get(11)); //fileName
							paramTypes.add(0);
							params.add(uploadData.get(13)); //fileData
							paramTypes.add(5);
							params.add((String)uploadData.get(2)); //createdBy
							paramTypes.add(0);
							params.add(uploadData.get(14)); //mimeType
							paramTypes.add(0);
							
							if("ORACLE".equals(SQLRepository.getDatabaseType((String)uploadData.get(0))))
								docInsResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)uploadData.get(0), new String [] { "FUDID" });
							else
								docInsResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)uploadData.get(0));
 
						}						
					}
					catch(Throwable t)
					{
						Logger.log("Error while adding document data in DB", "disbursementPayoutAction.java", "disbursementPayoutAction", t, Logger.CRITICAL, (String)uploadData.get(0));
						docInsResult = -1;
					}				
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while raising event or adding doc to file/db", "disbursementPayoutAction.java", "disbursementPayoutAction", t, Logger.CRITICAL, (String)uploadData.get(0));
			insResult = -1;
		}
		finally
		{
			insQry         = null;
			result		   = null;
			params         = null;
			paramTypes     = null;
		}
*/
		return insResult;
	}

	public int insertTxnAccStatementDtls(String groupId, String RGTN, String t_event) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		ArrayList recordData = new ArrayList();
		ArrayList insertTxnAccStatementDtlsLst = new ArrayList();
		StringBuffer selQry = new StringBuffer();
		int insResult = -1;
		try {
			selQry.append(" SELECT																					");
			selQry.append(" 	t.rgtn ,																			"); // 0
			selQry.append(" 	am.settlementCurrency ,																"); // 1
			selQry.append(" 	t.groupTxnFee ,																		"); // 2
			selQry.append(" 	t.custTxnFee ,																		"); // 3
			selQry.append(" 	t.LIMITCONVERSIONRATE,																"); // 4
			selQry.append(" 	am.settlementCurrency																"); // 5
			selQry.append(" 	,t.sendAmount																		"); // 6
			selQry.append(" 	,?																					"); // 7
			selQry.append(" FROM																					");
			selQry.append(" 	 Transactions t																		");
			selQry.append(" 	 LEFT JOIN AGENCYMASTER am ON am.AGENCYID = t.agencyId								");
			selQry.append(" 	WHERE 																				");
			selQry.append(" 	t.sendGroupId = ?																	");
			selQry.append(" 	AND t.rgtn = ?																		");
			selQry.append(" 	order by t.bookingDate desc															");

			params.add(t_event);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(RGTN);
			paramTypes.add(0);

			try {

				recordData = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
				Logger.log(
						"\n\n 40 getTxnDetailsLst : " + selQry.toString() + "\n params : " + params + "\n recordData : "
								+ recordData.size(),
						"txnAccountstatementReportProcedure.jsp", "disbursementPayoutAction", null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in getTxnDetailsLst", "txnAccountstatementReportProcedure.jsp",
						"disbursementPayoutAction", t, Logger.CRITICAL, groupId);
				recordData = null;
			}

			if (recordData != null && recordData.size() > 0) {
				for (int x = 0; x < recordData.size(); x++) {
					String t_sendAmount = "", t_rgtn = "", agnSettlementCurr = "", t_groupTxnFee = "",
							t_custTxnFee = "", t_LIMITCONVERSIONRATE = "";
					Double D_sendAmount = 0.0, D_agnSettlementCurr = 0.0, D_groupTxnFee = 0.0, D_custTxnFee = 0.0,
							D_LIMITCONVERSIONRATE = 0.0;

					String t_Event = "";

					try {
						String[] temp = (String[]) recordData.get(x);

						t_rgtn = temp[0] == null ? "" : temp[0];
						agnSettlementCurr = temp[1] == null ? "" : temp[1];
						t_groupTxnFee = temp[2] == null ? "" : temp[2];
						t_custTxnFee = temp[3] == null ? "" : temp[3];
						t_LIMITCONVERSIONRATE = temp[4] == null ? "" : temp[4];
						t_sendAmount = temp[6] == null ? "" : temp[6];
						t_Event = temp[7] == null ? "" : temp[7];

						if (!"".equals(t_groupTxnFee))
							D_groupTxnFee = Double.parseDouble(t_groupTxnFee);

						if (!"".equals(t_custTxnFee))
							D_custTxnFee = Double.parseDouble(t_custTxnFee);

						if (!"".equals(t_LIMITCONVERSIONRATE))
							D_LIMITCONVERSIONRATE = Double.parseDouble(t_LIMITCONVERSIONRATE);

						if (!"".equals(t_sendAmount))
							D_sendAmount = Double.parseDouble(t_sendAmount);

						try {
							D_groupTxnFee = ((D_groupTxnFee * D_LIMITCONVERSIONRATE));
							D_custTxnFee = ((D_custTxnFee * D_LIMITCONVERSIONRATE));
						} catch (Throwable t) {
							Logger.log("\n\n 350 Error in singleTxnRbt cal inner", "AccStatementManagementDaemon.jsp",
									"disbursementPayoutAction", t, Logger.CRITICAL);
						}

						insertTxnAccStatementDtlsLst = new ArrayList();
						insertTxnAccStatementDtlsLst.add("SYSTEM"); // 0 SYSTEM
						insertTxnAccStatementDtlsLst.add("" + groupId); // 1 groupId
						insertTxnAccStatementDtlsLst.add("" + t_rgtn); // 2 RGTN
						insertTxnAccStatementDtlsLst.add("" + D_groupTxnFee); // 3
						insertTxnAccStatementDtlsLst.add("" + D_custTxnFee); // 4
						insertTxnAccStatementDtlsLst.add("" + agnSettlementCurr); // 5
						insertTxnAccStatementDtlsLst.add("" + D_sendAmount); // 6
						insertTxnAccStatementDtlsLst.add("" + t_Event); // 7 Event

						insResult = insertGroupTxnAccStatementDtls(insertTxnAccStatementDtlsLst, groupId);

					} catch (Throwable t) {
						Logger.log("\n\n 376 Error in iteration.", "txnAccountstatementReportProcedure.jsp",
								"disbursementPayoutAction", t, Logger.CRITICAL);
					}

				}

			}
		} catch (Throwable t) {
			Logger.log("Error in getTxnDetailsLst", "txnAccountstatementReportProcedure.jsp",
					"disbursementPayoutAction", t, Logger.CRITICAL, groupId);
		} finally {
			selQry = null;
			params = null;
			paramTypes = null;
		}

		return insResult;
	}

	public int insertGroupTxnAccStatementDtls(ArrayList grpCtryCurrencyInfo, String l_GroupId) {
		ArrayList quries = new ArrayList();
		ArrayList<Object> params = null;
		ArrayList<Integer> paramTypes = null;
		StringBuffer insUpdQry = new StringBuffer();
		int insertResult = -1;

		try {
			insUpdQry = new StringBuffer();
			params = new ArrayList<Object>();
			paramTypes = new ArrayList<Integer>();

			insUpdQry.append(" INSERT INTO  txnAccountStatementDtls 	(						"); // 0 SYSTEM
			insUpdQry.append("   	groupId       		,										"); // 1 //1 l_GroupId
			insUpdQry.append("   	RGTN  				,										"); // 2 //2 RGTN
			insUpdQry.append("   	groupTxnFee_USD 	,										"); // 3 //3
			insUpdQry.append("   	custTxnFee_USD 		,										"); // 3 //3
			insUpdQry.append("   	Settlement_Currency ,										"); // 3 //3
			insUpdQry.append("   	SendAmount_USD 		,										"); // 3 //3
			insUpdQry.append("   	Event 				,										"); // 3 //3
			insUpdQry.append("   	createdBy       			,								"); // 16
			insUpdQry.append("   	createdDate       			,								"); // 17
			insUpdQry.append("   	updatedBy        			,								"); // 18
			insUpdQry.append("   	updatedDate ) VALUES(      									"); // 19

			insUpdQry.append("   	?, 															"); // 1
			insUpdQry.append("   	?, 															"); // 1
			insUpdQry.append("   	?, 															");
			insUpdQry.append("   	?, 															");
			insUpdQry.append("   	?, 															");
			insUpdQry.append("   	?, 															");
			insUpdQry.append("   	?, 															");
			insUpdQry.append("   	?, 															");
			insUpdQry.append("   	GETDATE(),													");
			insUpdQry.append("   	?,															"); // 19
			insUpdQry.append("   	GETDATE() )													"); // 21

			params.add((String) grpCtryCurrencyInfo.get(1));
			paramTypes.add(0);
			params.add((String) grpCtryCurrencyInfo.get(2));
			paramTypes.add(0);
			params.add((String) grpCtryCurrencyInfo.get(3));
			paramTypes.add(0);
			params.add((String) grpCtryCurrencyInfo.get(4));
			paramTypes.add(0);
			params.add((String) grpCtryCurrencyInfo.get(5));
			paramTypes.add(0);
			params.add((String) grpCtryCurrencyInfo.get(6));
			paramTypes.add(0);
			params.add((String) grpCtryCurrencyInfo.get(7));
			paramTypes.add(0);
			params.add((String) grpCtryCurrencyInfo.get(0));
			paramTypes.add(0);
			params.add((String) grpCtryCurrencyInfo.get(0));
			paramTypes.add(0);

			try {
				insertResult = repository.executeQuery(insUpdQry, params, paramTypes, l_GroupId);
				Logger.log(
						"\n\n 137 AccStatementDataSetup :" + insUpdQry + "  \n  params : " + params + "\n insertResult "
								+ insertResult,
						"txnAccountstatementReportProcedure.jsp", "disbursementPayoutAction", null, Logger.INFO);

			} catch (Throwable t) {
				Logger.log("Error in AccStatementDataSetup inner", "txnAccountstatementReportProcedure.jsp",
						"disbursementPayoutAction", t, Logger.CRITICAL);
			}

		} catch (Throwable t) {
			Logger.log("Error in AccStatementDataSetup outer", "txnAccountstatementReportProcedure.jsp",
					"disbursementPayoutAction", t, Logger.CRITICAL);
		} finally {
			insUpdQry = null;
			params = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public ArrayList getDisbursementPayoutDetails4(String txnRefNo,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT								");
		query.append("		tsd.statusCode					"); //0
		query.append("		,t.receiveModeCode				"); //1
		query.append(" FROM									");
		query.append("		 Transactions t					");
		query.append("		,TransactionStatusDetails tsd   	");
		query.append("  WHERE  								");
		query.append("     t.rgtn = tsd.rgtn				");
		query.append("    AND t.sendGroupId = ?				");
		query.append("    AND t.txnrefno = ?				");
		// query.append("	and tsd.statusCode IN ('402')		"); 
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(txnRefNo);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
			Logger.log("\n 370 getDisbursementPayoutDetails4 query: " + query+ "\n Params : "+params + "\n result : " + result.size(), "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO); 
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbursementPayoutDetails4 " + query+ "\n Params : "+params, "disbursementPayout.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getCheckReqAgencyCountryCodeAndTxnRecvCountryCode(String txnRefNo,String groupId, String ReqAgencyId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT										");
		query.append("		t.recvCountryCode						"); //0
		query.append(" FROM											");
		query.append("		 Transactions t							");
		query.append("  WHERE  										"); 
		query.append("		 t.sendGroupId  = ?						"); 
		query.append("	AND t.txnRefNo  = ?							"); 
		//query.append("	AND t.recvCountryCode = (SELECT TOP 1 am.COUNTRYCODE FROM AGENCYMASTER am		");  
		//query.append("	where t.sendGroupId = am.GROUPID AND am.ISACTIVE = 'Y' AND AGENCYID = ? ) 		"); 
		
		query.append("	AND t.recvCountryCode in (SELECT garcc.COUNTRYCODE FROM GroupAgencyRecvCountryCurrency garcc							");  
		query.append("	where t.sendGroupId = garcc.GROUPID AND garcc.ISACTIVE = 'Y' AND garcc.Recordstatus = 'A' AND garcc.AGENCYID = ? ) 		");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(txnRefNo);
		paramTypes.add(0);
		params.add(ReqAgencyId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
			Logger.log("\n 4241 getCheckReqAgencyCountryCodeAndTxnRecvCountryCode query: " + query+ "\n Params : "+params + "\n result : " + result.size(), "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO); 
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbursementPayoutDetails4 " + query+ "\n Params : "+params, "disbursementPayout.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getCheckReqRecvNickNameAndTxnRecvNickName(String txnRefNo,String groupId, String ReqNickName) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT										");
		query.append("		t.recvNickName							"); //0
		query.append(" FROM											");
		query.append("		 Transactions t							");
		query.append("  WHERE  										"); 
		query.append("	 	t.sendGroupId  = ?						"); 
		query.append("	AND t.txnRefNo  = ?							"); 
		query.append("	AND t.recvNickName = ?  					");  
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(txnRefNo);
		paramTypes.add(0);
		params.add(ReqNickName);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
			Logger.log("\n 4279 getCheckReqAgencyCountryCodeAndTxnRecvCountryCode query: " + query+ "\n Params : "+params + "\n result : " + result.size(), "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO); 
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbursementPayoutDetails4 " + query+ "\n Params : "+params, "disbursementPayout.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getRGTN2(String txnRefNo, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT TOP 1																");
		query.append("		a.agencyId,															");//0
		query.append("		a.sendCountryCode,													");//1
		query.append("		a.sendCurrencyCode,													");//2
		query.append("		a.recvCountryCode,													");//3
		query.append("		a.recvCurrencyCode,													");//4
		query.append("		isNULL(b.PAYOUTPROCESSINGPARTNER,a.PROCESSINGPARTNER),				");//5
		query.append("		a.sendRoleId,														");//6
		query.append("		a.receiveModeCode,													");//7
		query.append("		a.rgtn,																");//8
		query.append("		a.convSendAmount,													");//9
		query.append("		a.recvAmount,														");//10
		query.append("		a.sendUserId														");//11
		query.append(" FROM																		");
		query.append(" 	 	transactions a,														");
		query.append(" 	 	TransactionStatusDetails b											");
		query.append(" WHERE  																	");
		query.append("		a.sendGroupId = ?													");
		query.append("	AND	a.txnRefNo = ?														");
		query.append("	AND	a.rgtn = b.rgtn														");

		params.add(groupId);
		paramTypes.add(0);
		params.add(txnRefNo);
		paramTypes.add(0);
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n 4017 qqq :"+query+": params :"+params+ "\n result : " + result.size(), logFileName, "disbursementPayoutAction", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRGTNFromRefNo", logFileName, "disbursementPayoutAction", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	} 
	
	public ArrayList getDisbursementPayoutDetails3(String txnRefNo,String groupId,String roleId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT CASE							");
		query.append(" 	WHEN EXISTS (						");
		query.append(" 	 	SELECT 1																			");
		query.append(" 	 	FROM TxnReceiverChangeDetail trcd													");
		query.append(" 	 	LEFT JOIN Transactions t ON trcd.rgtn = t.rgtn 										");
		query.append(" 	 	WHERE trcd.prevStatusCode = '402' AND trcd.recordStatus = 'A' AND t.txnRefNo = ?	");
		query.append(" 	 )																						");
		query.append(" 	  AND EXISTS (																			");
		query.append(" 	  	SELECT 1																			");
		query.append(" 	  	FROM TxnReceiverChangeDetail trcd													");
		query.append(" 	  	LEFT JOIN Transactions t ON trcd.rgtn = t.rgtn 										");
		query.append(" 	  	WHERE trcd.prevStatusCode = '402' AND trcd.recordStatus = 'U' AND t.txnRefNo = ?	");
		query.append(" 	  )																						");
		query.append(" 	  THEN 1																				");
		query.append(" 	  ELSE 0																				");
		query.append("   END AS HasBothStatuses																	");
		 
		params.add(txnRefNo);
		paramTypes.add(0);
		params.add(txnRefNo);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
			Logger.log("\n 326 getDisbursementPayoutDetails2" + query+ "\n Params : "+params + "\n result : " + result.size(), "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO); 
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbursementPayoutDetails2" + query+ "\n Params : "+params, "disbursementPayout.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	 public ArrayList getDisbursementPayoutDetails2(String txnRefNo,String groupId,String roleId)
	 {
	 	ArrayList<Object> params		= new ArrayList<Object>();
	 	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	 	StringBuffer query              = new StringBuffer();
	 	ArrayList result                = new ArrayList();		

	 	query.append(" SELECT 1 FROM TxnReceiverChangeDetail trcd							");
	 	query.append("  LEFT JOIN Transactions t ON trcd.rgtn = t.rgtn						");
	 	query.append("  WHERE trcd.prevStatusCode = '402'  AND trcd.recordStatus = 'U'		");
	 	query.append("  AND t.txnRefNo = ?													");
	 	 
	 	params.add(txnRefNo);
	 	paramTypes.add(0);

	 	try
	 	{
	 		result = repository.getRepositoryItems(query,params, paramTypes, groupId);
	 		Logger.log("\n 4195  getDisbursementPayoutDetails2" + query+ "\n Params : "+params + "\n result : " + result.size(), "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO);
	 	}
	 	catch(Throwable t)
	 	{
	 		Logger.log("Error in getDisbursementPayoutDetails2" + query+ "\n Params : "+params, "disbursementPayout.jsp", "disbursementPayoutAction", t, Logger.CRITICAL);
	 	}
	 	finally
	 	{
	 		params     = null;
	 		paramTypes = null;
	 		query      = null;
	 	}

	 	return result;
	 }
	 
	 
	 public int updateRiskLimits(String groupId,String rgtn)
	 {
	 	ArrayList<Object> params		= new ArrayList<Object>();
	 	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	 	StringBuffer query              = new StringBuffer();
	 	int updateResult         		= -1;	
	 	ArrayList result          		= new ArrayList();	
	 	String sendUserId = "", recvNickName = "", LIMITSENDAMOUNT = "", interimConversionRate = "", totalspread = "", recvAmount = "" ;

	 	Logger.log("\n 4511  updateRiskLimits rgtn: " + rgtn , "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO, groupId);
	 	
	 	try
	 	{
	 	query.append(" 	SELECT sendUserId, recvNickName, LIMITSENDAMOUNT, interimConversionRate, totalspread, recvAmount "
	 			+ " FROM Transactions t													"); 
	 	query.append("  WHERE t.sendGroupId = ?											");
	 	query.append("  AND t.txnRefNo = ?												");
	 	 
	 	params.add(groupId);
	 	paramTypes.add(0);
	 	params.add(rgtn);
	 	paramTypes.add(0);

	 	
	 		result = repository.getRepositoryItems(query,params, paramTypes, groupId);
	 		Logger.log("\n 4519  updateRiskLimits query: " + query+ "\n Params : "+params + "\n result : " + result.size(), "disbursementPayout.jsp", "disbursementPayoutAction", null, Logger.INFO, groupId);
	 	}
	 	catch(Throwable t)
	 	{
	 		Logger.log("\n 4523 Error in updateRiskLimits " + query+ "\n Params : "+params, "disbursementPayout.jsp", "disbursementPayoutAction", t, Logger.CRITICAL, groupId);
	 	} 
	 	
	 	if(result != null && result.size() > 0) {
	 		
	 		BigDecimal LIMITSENDAMOUNTBD = BigDecimal.ZERO;
	 		BigDecimal recvAmountInUSD = BigDecimal.ZERO;
	 		
	 	try {
	 		
	 		for(int i=0; i < result.size(); i++)
			{
				String temp[] = (String [])result.get(i);
				sendUserId = temp[0]==null?"":temp[0];
				recvNickName = temp[1]==null?"":temp[1];
				LIMITSENDAMOUNT = temp[2]==null?"":temp[2];
				interimConversionRate = temp[3]==null?"":temp[3];
				totalspread = temp[4]==null?"":temp[4];
				recvAmount = temp[5]==null?"":temp[5];
			}
	 		
	 		 LIMITSENDAMOUNTBD = new BigDecimal(LIMITSENDAMOUNT).setScale(8, RoundingMode.HALF_UP);
	 		 
	 		BigDecimal interimRecvconvRateBD = new BigDecimal(interimConversionRate).setScale(8, RoundingMode.HALF_UP);
            BigDecimal totalSpreadBD = new BigDecimal(totalspread).setScale(8, RoundingMode.HALF_UP);

            Logger.log("\n 4552 interimRecvconvRateStr: " + interimConversionRate + " totalSpread: " + totalspread + " interimRecvconvRateBD: " + interimRecvconvRateBD + " totalSpreadBD:"+ totalSpreadBD , "disbursementPayoutAction.java", "disbursementPayoutAction", null, Logger.INFO,groupId);
            
            // Subtract totalSpread from interimRecvconvRate
            BigDecimal adjustedRate = interimRecvconvRateBD.subtract(totalSpreadBD).setScale(8, RoundingMode.HALF_UP);
            Logger.log("\n 4556 adjustedRate: " + adjustedRate, "disbursementPayoutAction.java", "disbursementPayoutAction", null, Logger.INFO, groupId);
            
            // Calculate transaction amount in USD
            BigDecimal txnDestinationAmountBD = new BigDecimal(recvAmount).setScale(8, RoundingMode.HALF_UP);
            recvAmountInUSD = txnDestinationAmountBD.divide(adjustedRate, 8, RoundingMode.HALF_UP);
            Logger.log("\n 2987 adjustedRate: " + adjustedRate + " txnDestinationAmountBD: "+ txnDestinationAmountBD, "disbursementPayoutAction.java", "disbursementPayoutAction", null, Logger.INFO, groupId);

	 	
	 	}
	 	catch(Throwable t)
	 	{
	 		Logger.log("\n 4523 Error in updateRiskLimits " + query+ "\n Params : "+params, "disbursementPayout.jsp", "disbursementPayoutAction", t, Logger.CRITICAL, groupId);
	 	} 
	 	
		try
		{
			params		= new ArrayList<Object>();
		 	paramTypes	= new ArrayList<Integer>();
		 	query       = new StringBuffer();

			query.append(" UPDATE SenderTransactionDetails SET													");  
			query.append(" 	pendingAmt				= pendingAmt			- "+ LIMITSENDAMOUNTBD +",			");
			query.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
			query.append(" WHERE							");
			query.append("		groupId				= ?		"); 
			query.append(" AND	userId				= ?		"); 
			query.append(" AND	pendingTxns > 0				");
			

			params.add(groupId); //Group Id
			paramTypes.add(0);
			params.add(sendUserId);  //sendUserId
			paramTypes.add(0); 
			
			updateResult = repository.executeQuery(query, params, paramTypes, groupId);
			Logger.log("\n 4544 update SenderTransactionDetails query : "+query+"\n params "+ params + " updateResult: " + updateResult, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("\n 4592 Error in SenderTransactionDetails update", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		
		try
		{
			params		= new ArrayList<Object>();
		 	paramTypes	= new ArrayList<Integer>();
		 	query       = new StringBuffer();

			query.append(" UPDATE ReceiverTransactionDetails SET										");  
			query.append(" 	pendingAmt				= pendingAmt			- "+ recvAmountInUSD +",	");
			query.append(" 	pendingTxns				= pendingTxns			- 1							"); 	
			query.append(" WHERE							");
			query.append("		groupId				= ?		"); 
			query.append(" AND	recvNickName		= ?		"); 
			query.append(" AND	pendingTxns > 0				");
			

			params.add(groupId); //Group Id
			paramTypes.add(0);
			params.add(recvNickName);  //sendUserId
			paramTypes.add(0); 
			
			updateResult = repository.executeQuery(query, params, paramTypes, groupId);
			Logger.log("\n 4614 ReceiverTransactionDetails update query " + query+"\n params "+params + " updateResult: "+ updateResult, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("\n 4618 Error in ReceiverTransactionDetails update", "disbursementPayoutAction.jsp", "disbursementPayoutAction", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}finally
	 	{
	 		params     = null;
	 		paramTypes = null;
	 		query      = null;
	 	}
		
	 	}

	 	Logger.log("\n 4624 Final updateResult: "+ updateResult, "disbursementPayoutAction.jsp", "disbursementPayoutAction", null, Logger.INFO, groupId);
	 	return updateResult;
	 }
	 
	 public boolean isAccessAllowed(String groupId , String userId, String requestAgencyId,String reqIdentifier)
	 {
	 	ArrayList<Object> params		= new ArrayList<Object>();
	 	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	 	StringBuffer query              = new StringBuffer();
	 	ArrayList result                = new ArrayList();		
	 	String userAgencyId 			= "", roleName = "", agentId = "";
	 	boolean isDiffAgency 			= false; 
	 	boolean returnAccessAllowed 	= false;
	 	
	 	Logger.log("\n 4656  userId : " + userId+ " requestAgencyId : "+ requestAgencyId + " reqIdentifier : " + reqIdentifier , "AlfaNowIntegration.jsp", "AlfaNowIntegration", null, Logger.INFO);
	 	 if(!"".equals(userId) && !"".equals(requestAgencyId) && !"".equals(reqIdentifier)) {
	 		 	 	 
	 		query.append(" SELECT TOP 1   							");
	 		query.append(" 	s.agentid	  							");
	 		query.append("  , r.roleName 							");
	 		query.append("  , au.AGENCYID 							");
	 		query.append(" FROM sender s 				            ");
	 		query.append("  , agencyuser au  				        ");
	 		query.append("  , role_mst r 				            ");
	 		query.append("  , agencyMaster am 				        ");
	 		query.append(" WHERE      								");
	 		query.append("   s.groupid = ? AND s.roleId = r.roleId AND am.countryCode = s.countryCode ");
	 		query.append(" AND au.userid = s.agentId AND s.userId = ? AND am.agencyId = ? ");
		 	 
		 	params.add(groupId);
		 	paramTypes.add(0);
		 	params.add(userId);
		 	paramTypes.add(0); 
		 	params.add(requestAgencyId);
		 	paramTypes.add(0);
		 	
		 	try
		 	{
		 		result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		 		Logger.log("\n 4675  getAgentID query : " + query+ "\n Params : "+params + "\n result : " + result.size(), "AlfaNowIntegration.jsp", "AlfaNowIntegration", null, Logger.INFO);
		 	}
		 	catch(Throwable t)
		 	{
		 		Logger.log("\n 4679 Error in isAccessAllowed" + query+ "\n Params : "+params, "AlfaNowIntegration.jsp", "AlfaNowIntegration", t, Logger.CRITICAL);
		 	}
		 	finally
		 	{
		 		params     = null;
		 		paramTypes = null;
		 		query      = null;
		 	}
		 	
			if(result != null && result.size() > 0) {
		 		 
		 		for(int i=0; i < result.size(); i++)
				{
					String row[] = (String [])result.get(i);
					agentId 	= row[0] == null ? "" : row[0];
					roleName 	= row[1] == null ? "" : row[1];
					userAgencyId = row[2] == null ? "" : row[2];
				}
			} 
	 	 }
	 	
			Logger.log("\n 4701 agentId : " + agentId + " roleName : " + roleName + " userAgencyId : " + userAgencyId + " requestAgencyId: "+ requestAgencyId, "AlfaNowIntegration.jsp", "AlfaNowIntegration", null, Logger.INFO);
			
			if (userAgencyId.equals(requestAgencyId)) {		        
		        returnAccessAllowed = true;
		    }else {
		    	isDiffAgency = true; 
		    }
		
		 		 
		
			Logger.log("\n 4711 isDiffAgency : " + isDiffAgency + " roleName : " + roleName + " reqIdentifier : " + reqIdentifier + " returnAccessAllowed: "+ returnAccessAllowed, "AlfaNowIntegration.jsp", "AlfaNowIntegration", null, Logger.INFO);
			//ReqIdentifierForCorporate = ADDPROFILE||VIEWPROFILE||EDITPROFILE||BOOKTRANACTION||BOOKONETRANACTION||VIEWTRANSACTION||SEARCHPROFILE
			if ("CORPORATE".equalsIgnoreCase(roleName) && isDiffAgency && isCorporateAllowed(reqIdentifier)) {
				returnAccessAllowed =  true;
		    } else if (( "INDIVIDUAL".equalsIgnoreCase(roleName) || "SENDER".equalsIgnoreCase(roleName)) && isDiffAgency && isIndividualAllowed(reqIdentifier)) { // ReqIdentifierForIndividual = EDITPROFILE||VIEWTRANSACTION
		    	returnAccessAllowed = true;
		    }

			Logger.log("\n 4719  returnAccessAllowed: "+ returnAccessAllowed, "AlfaNowIntegration.jsp", "AlfaNowIntegration", null, Logger.INFO);
	 	return returnAccessAllowed;
	 } 
	 
	 private boolean isCorporateAllowed(String reqIdentifier) { // Allowed operations for corporate on diff agency
		    return Arrays.asList("")
		                 .contains(reqIdentifier.toUpperCase());
	}

	private boolean isIndividualAllowed(String reqIdentifier) { // Allowed operations for individual on diff agency
		    return Arrays.asList("ADDPROFILE", "VIEWPROFILE", "EDITPROFILE", "BOOKTRANSACTION", "BOOKONETRANACTION", "VIEWTRANSACTION", "SEARCHPROFILE")
		                 .contains(reqIdentifier.toUpperCase());
	}
		
}