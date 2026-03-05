package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class RexIntegration {

	SQLRepository repository;

	RGUtil rgUtil = new RGUtil();

	private final String logFileName = "RexIntegration";
	private final String callerFileName = "RexIntegration";

	/**
	 * Default no parameter constructor
	 */

	public RexIntegration() {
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
	public int insertRexData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);

		try {
			insQry.append(" INSERT INTO RexReqResDtls (		");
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
				Logger.log("Error in insertRexData inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertRexData outer catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	@SuppressWarnings("rawtypes")
	public int updateRexData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);

		try {
			updQry.append(" UPDATE	RexReqResDtls SET			");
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
				Logger.log("Error in updateRexData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateRexData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Map<String, Object> statusCheck(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "REX_RM_STATUS_CHECK";
		String methodName = "statusCheck";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {

			String soapAction = "", loginCode = "", password = "", userCode = "", agentCode = "", client_secret = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				soapAction = propMap.get("SOAPAction") == null ? "" : propMap.get("SOAPAction");

				loginCode = propMap.get("LoginCode") == null ? "" : propMap.get("LoginCode");
				agentCode = propMap.get("AgentCode") == null ? "" : propMap.get("AgentCode");
				userCode = propMap.get("UserCode") == null ? "" : propMap.get("UserCode");
				password = propMap.get("Password") == null ? "" : propMap.get("Password");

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
			reqPropertyMap.put("Content-Type", "application/soap+xml;charset=UTF-8");
			reqPropertyMap.put("SOAPAction", soapAction);
			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(loginCode);
			reqValueList.add(agentCode);
			reqValueList.add(userCode);
			reqValueList.add(password);
			reqValueList.add(requestData.get(2)); // PartnerTransactionNo
			reqValueList.add(requestData.get(3)); // ProductID

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertRexData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertRexData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						HashMap<String, Object> xmlMap = new XmlParser().parseXML(apiResp);
						HashMap<String, Object> envEnvelope = (HashMap<String, Object>) xmlMap.get("soap:Envelope");
						HashMap<String, Object> envBody = (HashMap<String, Object>) envEnvelope.get("soap:Body");
						HashMap<String, Object> RMStatusCheckResponse = (HashMap<String, Object>) envBody.get("RMStatusCheckResponse");
						HashMap<String, Object> RMStatusCheckResult = (HashMap<String, Object>) RMStatusCheckResponse.get("RMStatusCheckResult");

						String Status = (String) RMStatusCheckResult.get("Status") == null ? "" : (String) RMStatusCheckResult.get("Status");
						String Message = (String) RMStatusCheckResult.get("Message") == null ? "" : (String) RMStatusCheckResult.get("Message");

						if (null != Status) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
							apiRespMap.put("Status", Status);
							apiRespMap.put("Message", Message);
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
					updateResult = updateRexData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateRexData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Rex Integration data end
				Logger.log("updateRexData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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
	public Map<String, Object> getExchangeRates(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "REX_RM_GET_EXCHANGE_RATES";
		String methodName = "getExchangeRates";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {

			String soapAction = "", loginCode = "", password = "", userCode = "", agentCode = "", client_secret = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				soapAction = propMap.get("SOAPAction") == null ? "" : propMap.get("SOAPAction");

				loginCode = propMap.get("LoginCode") == null ? "" : propMap.get("LoginCode");
				agentCode = propMap.get("AgentCode") == null ? "" : propMap.get("AgentCode");
				userCode = propMap.get("UserCode") == null ? "" : propMap.get("UserCode");
				password = propMap.get("Password") == null ? "" : propMap.get("Password");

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
			reqPropertyMap.put("Content-Type", "application/soap+xml;charset=UTF-8");
			reqPropertyMap.put("SOAPAction", soapAction);
			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(loginCode);
			reqValueList.add(agentCode);
			reqValueList.add(userCode);
			reqValueList.add(password);
			reqValueList.add(requestData.get(2)); // getSourceCurrency
			reqValueList.add(requestData.get(3)); // getDestinationCurrency
			reqValueList.add(requestData.get(4)); // ProductID

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertRexData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertRexData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						HashMap<String, Object> xmlMap = new XmlParser().parseXML(apiResp);
						HashMap<String, Object> envEnvelope = (HashMap<String, Object>) xmlMap.get("soap:Envelope");
						HashMap<String, Object> envBody = (HashMap<String, Object>) envEnvelope.get("soap:Body");
						HashMap<String, Object> RMGetExchangeRatesResponse = (HashMap<String, Object>) envBody.get("RMGetExchangeRatesResponse");
						HashMap<String, Object> RMGetExchangeRatesResult = (HashMap<String, Object>) RMGetExchangeRatesResponse.get("RMGetExchangeRatesResult");

						String Status = (String) RMGetExchangeRatesResult.get("Status") == null ? "" : (String) RMGetExchangeRatesResult.get("Status");
						String Message = (String) RMGetExchangeRatesResult.get("Message") == null ? "" : (String) RMGetExchangeRatesResult.get("Message");
						String ExchangeRate = (String) RMGetExchangeRatesResult.get("ExchangeRate") == null ? "" : (String) RMGetExchangeRatesResult.get("ExchangeRate");

						if (null != Status) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
							apiRespMap.put("Status", Status);
							apiRespMap.put("Message", Message);
							apiRespMap.put("ExchangeRate", ExchangeRate);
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
					updateResult = updateRexData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateRexData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Rex Integration data end
				Logger.log("updateRexData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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
	public Map<String, Object> authorizeTransaction(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "REX_RM_AUTHORIZE_TRANSACTION";
		String methodName = "authorizeTransaction";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {

			String soapAction = "", loginCode = "", password = "", userCode = "", agentCode = "", client_secret = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				soapAction = propMap.get("SOAPAction") == null ? "" : propMap.get("SOAPAction");

				loginCode = propMap.get("LoginCode") == null ? "" : propMap.get("LoginCode");
				agentCode = propMap.get("AgentCode") == null ? "" : propMap.get("AgentCode");
				userCode = propMap.get("UserCode") == null ? "" : propMap.get("UserCode");
				password = propMap.get("Password") == null ? "" : propMap.get("Password");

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
			reqPropertyMap.put("Content-Type", "application/soap+xml;charset=UTF-8");
			reqPropertyMap.put("SOAPAction", soapAction);
			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(loginCode);
			reqValueList.add(agentCode);
			reqValueList.add(userCode);
			reqValueList.add(password);
			reqValueList.add(requestData.get(2)); // PartnerTransactionNo

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertRexData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertRexData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						HashMap<String, Object> xmlMap = new XmlParser().parseXML(apiResp);
						HashMap<String, Object> envEnvelope = (HashMap<String, Object>) xmlMap.get("soap:Envelope");
						HashMap<String, Object> envBody = (HashMap<String, Object>) envEnvelope.get("soap:Body");
						HashMap<String, Object> RMAuthorizeTransactionResponse = (HashMap<String, Object>) envBody.get("RMAuthorizeTransactionResponse");
						HashMap<String, Object> RMAuthorizeTransactionResult = (HashMap<String, Object>) RMAuthorizeTransactionResponse.get("RMAuthorizeTransactionResult");

						String Status = (String) RMAuthorizeTransactionResult.get("Status") == null ? "" : (String) RMAuthorizeTransactionResult.get("Status");
						String Message = (String) RMAuthorizeTransactionResult.get("Message") == null ? "" : (String) RMAuthorizeTransactionResult.get("Message");

						if (null != Status) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
							apiRespMap.put("Status", Status);
							apiRespMap.put("Message", Message);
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
					updateResult = updateRexData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateRexData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Rex Integration data end
				Logger.log("updateRexData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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
	public Map<String, Object> sendTransaction(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "REX_RM_SEND_TRANSACTION";
		String methodName = "sendTransaction";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {

			String soapAction = "", loginCode = "", password = "", userCode = "", agentCode = "", payoutAgentID = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				soapAction = propMap.get("SOAPAction") == null ? "" : propMap.get("SOAPAction");

				loginCode = propMap.get("LoginCode") == null ? "" : propMap.get("LoginCode");
				agentCode = propMap.get("AgentCode") == null ? "" : propMap.get("AgentCode");
				userCode = propMap.get("UserCode") == null ? "" : propMap.get("UserCode");
				password = propMap.get("Password") == null ? "" : propMap.get("Password");
				payoutAgentID = propMap.get("PayoutAgentID") == null ? "" : propMap.get("PayoutAgentID");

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
			reqPropertyMap.put("Content-Type", "application/soap+xml;charset=UTF-8");
			reqPropertyMap.put("SOAPAction", soapAction);
			api.setReqPropertyMap(reqPropertyMap);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(loginCode);
			reqValueList.add(agentCode);
			reqValueList.add(userCode);
			reqValueList.add(password);
			reqValueList.add(requestData.get(2)); // CustomerNo
			reqValueList.add(requestData.get(3)); // SenderFirstName
			reqValueList.add(requestData.get(4)); // SenderLastName
			reqValueList.add(requestData.get(5)); // SenderMiddleName1
			reqValueList.add(requestData.get(6)); // SenderDOB
			reqValueList.add(requestData.get(7)); // SenderGender
			reqValueList.add(requestData.get(8)); // SenderAddress
			reqValueList.add(requestData.get(9)); // SenderPostorZipCode
			reqValueList.add(requestData.get(10)); // SenderStateorCounty
			reqValueList.add(requestData.get(11)); // SenderCity
			reqValueList.add(requestData.get(12)); // SenderCountryCode
			reqValueList.add(requestData.get(13)); // SenderTelephone
			reqValueList.add(requestData.get(14)); // SenderDocType
			reqValueList.add(requestData.get(15)); // SenderDOC
			reqValueList.add(requestData.get(16)); // SenderDOCDateOfIssue
			reqValueList.add(requestData.get(17)); // SenderDOCDateOfExpiry
			reqValueList.add(requestData.get(18)); // SenderDOCCountryOfIssue
			reqValueList.add(requestData.get(19)); // SenderPlaceOfBirth
			reqValueList.add(requestData.get(20)); // SenderOccupation
			reqValueList.add(requestData.get(21)); // SenderSocialSecurityNo
			reqValueList.add(requestData.get(22)); // SenderStateOfIssue
			reqValueList.add(requestData.get(23)); // SenderNationality
			reqValueList.add(requestData.get(24)); // ReceiverNo
			reqValueList.add(requestData.get(25)); // ReceiverFirstName
			reqValueList.add(requestData.get(26)); // ReceiverLastName
			reqValueList.add(requestData.get(27)); // ReceiverMiddleName1
			reqValueList.add(requestData.get(28)); // ReceiverDOB
			reqValueList.add(requestData.get(29)); // ReceiverGender
			reqValueList.add(requestData.get(30)); // ReceiverAddress
			reqValueList.add(requestData.get(31)); // ReceiverPostorZipCode
			reqValueList.add(requestData.get(32)); // ReceiverStateorCounty
			reqValueList.add(requestData.get(33)); // ReceiverCity
			reqValueList.add(requestData.get(34)); // ReceiverCountryCode
			reqValueList.add(requestData.get(35)); // ReceiverTelephone
			reqValueList.add(requestData.get(36)); // ReceiverEmail
			reqValueList.add(requestData.get(37)); // ReceiverDocType
			reqValueList.add(requestData.get(38)); // ReceiverDOC
			reqValueList.add(requestData.get(39)); // ReceiverDOCDateOfIssue
			reqValueList.add(requestData.get(40)); // ReceiverDOCDateOfExpiry
			reqValueList.add(requestData.get(41)); // ReceiverDOCCountryOfIssue
			reqValueList.add(requestData.get(42)); // ReceiverPlaceOfBirth
			reqValueList.add(requestData.get(43)); // TestQuestion
			reqValueList.add(requestData.get(44)); // TestAnswer
			reqValueList.add(requestData.get(45)); // ReasonForPayment
			reqValueList.add(requestData.get(46)); // SourceOfFund
			reqValueList.add(requestData.get(47)); // BankAccount
			reqValueList.add(requestData.get(48)); // Bank
			reqValueList.add(requestData.get(49)); // LocalBankCode
			reqValueList.add(requestData.get(50)); // BankBranch
			reqValueList.add(requestData.get(51)); // BankAddress
			reqValueList.add(requestData.get(52)); // BankCity
			reqValueList.add(requestData.get(53)); // IBAN
			reqValueList.add(requestData.get(54)); // BankState
			reqValueList.add(requestData.get(55)); // BankCountry
			reqValueList.add(requestData.get(56)); // CPFNumber
			reqValueList.add(requestData.get(57)); // BankAccountType
			reqValueList.add(requestData.get(58)); // ReceiverMobile
			reqValueList.add(requestData.get(59)); // Relationship
			reqValueList.add(requestData.get(60)); // TransServiceType
			reqValueList.add(requestData.get(61)); // EmployerName
			reqValueList.add(requestData.get(62)); // EmployerAddress
			reqValueList.add(requestData.get(63)); // EmployerPhone
			reqValueList.add(requestData.get(64)); // SwiftCode
			reqValueList.add(requestData.get(65)); // SortCode
			reqValueList.add(requestData.get(66)); // AccountType
			reqValueList.add(requestData.get(67)); // TransitNo
			reqValueList.add(requestData.get(68)); // ACHCode
			reqValueList.add(requestData.get(69)); // ReceiverNationality
			reqValueList.add(requestData.get(70)); // PartnerTransactionNo
			reqValueList.add(requestData.get(71)); // ProcessDateTime
			reqValueList.add(requestData.get(72)); // SourceCountry
			reqValueList.add(requestData.get(73)); // SourceCurrency
			reqValueList.add(requestData.get(74)); // DestinationCountry
			reqValueList.add(requestData.get(75)); // DestinationCurrency
			reqValueList.add(requestData.get(76)); // ProductId
			reqValueList.add(requestData.get(77)); // LocalAmount
			reqValueList.add(requestData.get(78)); // PayoutAmount
			reqValueList.add(requestData.get(79)); // ExchangeRate
			reqValueList.add(requestData.get(80)); // PayoutAgentID
			reqValueList.add(requestData.get(81)); // TransferCharge

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertRexData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertRexData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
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
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				if (null != apiResp && !"".equals(apiResp)) {
					try {
						HashMap<String, Object> xmlMap = new XmlParser().parseXML(apiResp);
						HashMap<String, Object> envEnvelope = (HashMap<String, Object>) xmlMap.get("soap:Envelope");
						HashMap<String, Object> envBody = (HashMap<String, Object>) envEnvelope.get("soap:Body");
						HashMap<String, Object> RMSendTransactionResponse = (HashMap<String, Object>) envBody.get("RMSendTransactionResponse");
						HashMap<String, Object> RMSendTransactionResult = (HashMap<String, Object>) RMSendTransactionResponse.get("RMSendTransactionResult");

						String Status = (String) RMSendTransactionResult.get("Status") == null ? "" : (String) RMSendTransactionResult.get("Status");
						String Message = (String) RMSendTransactionResult.get("Message") == null ? "" : (String) RMSendTransactionResult.get("Message");
						String Description = (String) RMSendTransactionResult.get("Description") == null ? "" : (String) RMSendTransactionResult.get("Description");
						String MTRefNo = (String) RMSendTransactionResult.get("MTRefNo") == null ? "" : (String) RMSendTransactionResult.get("MTRefNo");
						String CustomerId = (String) RMSendTransactionResult.get("CustomerId") == null ? "" : (String) RMSendTransactionResult.get("CustomerId");
						String BeneficiaryId = (String) RMSendTransactionResult.get("BeneficiaryId") == null ? "" : (String) RMSendTransactionResult.get("BeneficiaryId");
						String Remarks = (String) RMSendTransactionResult.get("Remarks") == null ? "" : (String) RMSendTransactionResult.get("Remarks");
						String Code = (String) RMSendTransactionResult.get("Code") == null ? "" : (String) RMSendTransactionResult.get("Code");
						String ReadMe = (String) RMSendTransactionResult.get("ReadMe") == null ? "" : (String) RMSendTransactionResult.get("ReadMe");

						if (null != Status) {
							apiRespMsg = "SUCCESS";
							apiStatus = "S";
							apiRespMap.put("Status", Status);
							apiRespMap.put("Message", Message);

							apiRespMap.put("Description", Description);
							apiRespMap.put("MTRefNo", MTRefNo);
							apiRespMap.put("CustomerId", CustomerId);
							apiRespMap.put("BeneficiaryId", BeneficiaryId);
							apiRespMap.put("Remarks", Remarks);
							apiRespMap.put("Code", Code);
							apiRespMap.put("ReadMe", ReadMe);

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
					updateResult = updateRexData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateRexData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Rex Integration data end
				Logger.log("updateRexData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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

}
