package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.json.JSONObject;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class OFACIntegrations {

	SQLRepository repository;

	RGUtil rgUtil = new RGUtil();

	private static final String logFileName = "OFACIntegration";
	private static final String callerFileName = "OFACIntegration";

	public OFACIntegrations() {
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
	public int insertOFACData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);

		try {
			insQry.append(" INSERT INTO OFACReqResDtls (		");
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
				Logger.log("Error in insertOFACData inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertOFACData outer catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	@SuppressWarnings("rawtypes")
	public int updateOFACData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);

		try {
			updQry.append(" UPDATE	OFACReqResDtls SET			");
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
				Logger.log("Error in updateOFACData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateOFACData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> screenClient(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "OFAC_SCREEN_CLIENT";
		String methodName = "screenClient";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String apiKey = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				apiKey = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			api.setReqPropertyMap(reqPropertyMap);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(apiKey); // apiKey
			reqValueList.add(requestData.get(5)); // MinScore
			reqValueList.add(requestData.get(9));// Name
			reqValueList.add(requestData.get(10));// Dob
			reqValueList.add(requestData.get(11));// Citizenship
			reqValueList.add(requestData.get(12));// PhoneNumber
			reqValueList.add(requestData.get(13));// Address1
			reqValueList.add(requestData.get(14));// Address2 // 15
			reqValueList.add(requestData.get(15));// Address3
			reqValueList.add(requestData.get(16));// Address4
			reqValueList.add(requestData.get(17));// City
			reqValueList.add(requestData.get(18));// StateOrProvince
			reqValueList.add(requestData.get(19));// PostalCode // 20
			reqValueList.add(requestData.get(20));// Country
			reqValueList.add(requestData.get(21));// PassportNumber
			reqValueList.add(requestData.get(22));// PassportCountry
			reqValueList.add(requestData.get(23));// LicenseNumber
			reqValueList.add(requestData.get(24));// LicenseCountry // 25
			reqValueList.add(requestData.get(25));// Gender
			reqValueList.add(requestData.get(26));// Ssn
			reqValueList.add(requestData.get(27));// TaxId
			reqValueList.add(requestData.get(28));// DigitalCurrencyAddress

			api.setReqValueList(reqValueList);

			api.setRequestBodyData(); // plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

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
				insertResult = insertOFACData(reqRespData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertOFACData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
				} else {
					Logger.log("API is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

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
					updateResult = updateOFACData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateOFACData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update OFAC Integration data end
				Logger.log("updateOFACData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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
