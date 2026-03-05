package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.math.MathContext;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.apache.commons.codec.digest.DigestUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.webapi.entity.TreasuryRateCalculationDTO;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSession;
import java.security.Security;
import java.net.URL;
import java.net.URLConnection;
import java.security.*;
import java.security.cert.*;





public class TreasuryRateIntegrations {
	
	SQLRepository repository;

	RGUtil rgUtil = new RGUtil();

	private final String logFileName = "TreasuryRateIntegration";
	private final String callerFileName = "TreasuryRateIntegration";
	
	String CompanyCode = EnvProperties.getPropertyValue("CompanyCode") == null ? "" : EnvProperties.getPropertyValue("CompanyCode");

	/**
	 * Default no parameter constructor
	 */

	public TreasuryRateIntegrations() {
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
	public int insertTreasuryRateData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);

		try {
			insQry.append(" INSERT INTO TreasuryRateReqResDtls (		");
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
				Logger.log("Error in insertTreasuryRateData inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertTreasuryRateData outer catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	@SuppressWarnings("rawtypes")
	public int updateTreasuryRateData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);

		try {
			updQry.append(" UPDATE	TreasuryRateReqResDtls SET			");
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
				Logger.log("Error in updateTreasuryRateData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateTreasuryRateData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> getRateDetails(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "TREASURY_RATE_DETAILS";
		String methodName = "getRateDetails";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String acquirerid = "", sharedKey = "", channel = "", mti = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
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

			// https://uat.afitappservices.com:9043/ords/afexremit/alfanow/list/rates?sendtoken={0}
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), sendtoken));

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
				insertResult = insertTreasuryRateData(reqRespData);
				api.setReqId("" + insertResult);
			} catch (Throwable t) {
				Logger.log("Error while calling insertTreasuryRateData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.DEBUG, groupId);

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

							Map<String, TreasuryRateCalculationDTO> ratesMap = updateRatesToGroupCurrencyRateTable(groupId, userId, parsedResponse);

							try
							{
								Logger.log("Before calling updateRatesToGroupCurrencyRateTableForOther :ratesMap ::"+ratesMap, callerFileName, logFileName, null, Logger.INFO, groupId);

								updateRatesToGroupCurrencyRateTableForOther(groupId, userId, ratesMap);
							}
							catch (Exception e)
							{
								Logger.log("Error while calling updateRatesToGroupCurrencyRateTableForOther :", callerFileName, logFileName, e, Logger.CRITICAL, groupId);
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
				reqRespData.add(apiResp); // response
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateTreasuryRateData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateTreasuryRateData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update TreasuryRate Integration data end
				Logger.log("updateTreasuryRateData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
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
	
		public String postPBCDataWithoutReqMap(String pbcRequestStr, ArrayList data, String operation) {

		// String url = "http://smartaccapi.pbcss.com/CommonRQ/"+operation;
		String 	url = EnvProperties.getValue("PBC_ACCOUNTING_URL", "ALN");
				url = url + operation;
		// pbcaccountingurl in envirment proprties in ALNremit
		String gotResponse = "";
		
		String pbcRequestMapToJson = pbcRequestStr;
		
		int insertResult = -1;
		try {
					ArrayList<String> reqRespData = new ArrayList<>();
					reqRespData.add((String) data.get(0));	// groupId-0
					reqRespData.add((String) data.get(1));	// userId-1
					reqRespData.add((String) data.get(2));	// RGTN-2
					reqRespData.add((String) data.get(3));	// RRN-3
					reqRespData.add((String) data.get(4));	// EVENT-4
					reqRespData.add((String) data.get(5));	// recvNickName-5
					reqRespData.add((String) data.get(6));	// AGENCYID-6				
					reqRespData.add(operation);				// operation-7
					reqRespData.add(pbcRequestMapToJson);	// apiRequest-8
					
					 if(data.size() >= 7)
						 reqRespData.add((String) data.get(7));	// otherDetails1 -9
					
					// if(data.size() > 8)
						// recvNickname = (String) data.get(8);
					
			insertResult = insertReqData(reqRespData);
			//insertResult = 1;
			Logger.log("\n 439 insertReqData 299 insertResult :" + insertResult, "TreasuryRateIntegrations.java","TreasuryRateApiCall", null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("postPBCDataWithoutReqMap() Error while calling insertReqData", "TreasuryRateIntegrations.java","TreasuryRateApiCall", t, Logger.CRITICAL);
		}

		// Logger.log("\n\n 293 insertResult : " + insertResult, "TreasuryRateIntegrations.java","TreasuryRateApiCall", null, Logger.INFO);
		
		if (insertResult > 0) {
			try {
				
					gotResponse = executePbcAPI(url,pbcRequestMapToJson);
					
				} catch (Throwable t) {
					Logger.log("postPBCDataWithoutReqMap() Error while parsing response", "TreasuryRateIntegrations.java","TreasuryRateApiCall", t, Logger.CRITICAL);
				}
			Logger.log("\n 454 postPBCDataWithoutReqMap 299 gotResponse :"+gotResponse, "TreasuryRateIntegrations.java","TreasuryRateApiCall", null, Logger.INFO);
		}
		
			int Status = 0, StatusCode = 0;
			String StringStatus = "F";
			try {
					JSONObject getJsonRequest=new JSONObject(gotResponse);
			
					Status = (Integer)getJsonRequest.get("Status");
					StatusCode = (Integer)getJsonRequest.get("StatusCode");
					
					if(Status > 0 )
					{
						StringStatus = "S";
					}
			
					Logger.log("postPBCDataWithoutReqMap 346 Status : " + Status +" StatusCode : " + StatusCode, "TreasuryRateIntegrations.java","TreasuryRateApiCall", null, Logger.INFO);
				
				} catch (Throwable t) {
					Logger.log("postPBCDataWithoutReqMap() Error while parsing response", "TreasuryRateIntegrations.java","TreasuryRateApiCall", t, Logger.CRITICAL);
				}
				
		int updateResult = -1;
		try {
				ArrayList<String> respData = new ArrayList<>();
				respData.add((String) data.get(0));	// groupId-0
				respData.add((String) data.get(1));	// userId-1
				respData.add(""+insertResult);		// tableId-2
				respData.add(StringStatus);			// status-3
				respData.add(gotResponse);			// apiResponse-4
				respData.add(""+StatusCode);		// responsecode-5
				respData.add("");			//6
				respData.add("");			//7
				respData.add("0");			//8
					
				updateResult = updateReqData(respData);
				Logger.log("\n 490 updateReqData 299 updateResult :" + updateResult, "TreasuryRateIntegrations.java","TreasuryRateApiCall", null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("postPBCDataWithoutReqMap() Error while calling insertReqData", "TreasuryRateIntegrations.java","TreasuryRateApiCall", t, Logger.CRITICAL);
		}		
				
				
		return gotResponse;
	}
	
	HttpURLConnection getHTTPConnection(String astargetURL) throws IOException
	{
		HttpURLConnection connection = null;
		URL url = new URL(astargetURL);		
		return connection = (HttpURLConnection)url.openConnection();
	}
	
	public String executePbcAPI(String reqUrl,String requestBody)
	{
		HostnameVerifier allHostsValid = new HostnameVerifier() {
			@Override
			public boolean verify(String hostname, SSLSession session) {
				return true;
			}
		};
		HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);

		
		HttpURLConnection connection = null;
		BufferedReader rd = null;
		OutputStreamWriter  out1 = null;
		String walletResponse = "";
		try
		{
			connection = getHTTPConnection(reqUrl);
			connection.setRequestMethod("POST");
			connection.setRequestProperty("Content-Type", "application/json");			
			// connection.setRequestProperty("X-IBM-Client-Secret", "L5sS8oN4hY0tE8aM7fN3vG5rN0mG4nF2oY2cM5pI8pA6qA0dU7");
			// connection.setRequestProperty("X-IBM-Client-Id","c2e2e72e-51e6-4fc1-9267-50681703917c");
			connection.setRequestProperty("Accept", "application/json");
			connection.setConnectTimeout(50000);			
			connection.setReadTimeout(120000);
			connection.setDoOutput(true);
			connection.setDoInput(true);
			connection.setUseCaches(false);							
			
			out1 = new OutputStreamWriter(connection.getOutputStream());
			out1.write(requestBody);
			out1.flush();	
			out1.close();
			
			String line = "";
			InputStream is = null;


			Logger.log("\n 50 connection.getResponseCode() = "+ connection.getResponseCode(), "TreasuryRateIntegrations.java","TreasuryRateApiCall", null, Logger.INFO);

			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
			}
			else
			{
				is = connection.getInputStream();
			}

			rd = new BufferedReader(new InputStreamReader(is));
			
			while ((line = rd.readLine()) != null) 
			{
				walletResponse = walletResponse + line;
			}
			
			Logger.log("\n 60 walletResponse:"+walletResponse, "TreasuryRateIntegrations.java","TreasuryRateApiCall", null, Logger.INFO);
		}
		catch(MalformedURLException t)
		{
			
			Logger.log("MalformedURLException:"+t, "TreasuryRateIntegrations.java","TreasuryRateApiCall", t, Logger.CRITICAL);
		}
		catch(Throwable t)
		{
			Logger.log("Error:2002 Exception While reading response"+t, "TreasuryRateIntegrations.java","TreasuryRateApiCall", t, Logger.CRITICAL);
		}
		finally
		{
				try
				{
					if(rd != null)
					{
						rd.close();
					}
					if(out1 != null)
					{
						out1.close();
					}
					if(connection != null)
					{
						connection.disconnect();
					}
				}
			catch(Throwable t)
			{
				Logger.log("Error while executing request"+t, "TreasuryRateIntegrations.java","TreasuryRateApiCall", t, Logger.CRITICAL);
			}
		}
		return walletResponse;
	}
	
	public int insertReqData(ArrayList data) {
		
		//Logger.log("In insertReqData \n data :: " + data, "TreasuryRateIntegrations.java","TreasuryRateApiCall", null, Logger.INFO);
		
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);
		String recvNickname = "", agencyid ="", agentownerid ="";
		
		Logger.log("before query formation", "TreasuryRateIntegrations.java","TreasuryRateApiCall", null, Logger.INFO);		

	try {
			insQry.append(" INSERT INTO PBCReqRespDtls (	");
			insQry.append("			groupId,				");	//0
			insQry.append("			userId,					");	//1
			insQry.append("			RGTN,					");	//2
			insQry.append("			RRN,					");	//3
			insQry.append("			EVENT,					");	//4
			insQry.append("			recvNickName,			");	//5
			insQry.append("			AGENCYID,				");	//6
			insQry.append("			operation,				");	//7
			insQry.append("			apiRequest,				");	//8
			insQry.append("			createdBy,				");	//9
			insQry.append("			createdDate,			");	//10
			insQry.append("			createdUlId,			");	//11
			insQry.append("			status					");	//12
			if(data.size() >= 9) {
				insQry.append("			,otherDetails1			");	//13
			}
			insQry.append("			)	VALUES	(			");
			insQry.append("		      ?						");	//0 groupId
			insQry.append("		      ,?					");	//1 userId
			insQry.append("		      ,?					");	//2 RGTN
			insQry.append("		      ,?					");	//3 RRN
			insQry.append("		      ,?					");	//4 EVENT
			insQry.append("		      ,?					");	//5 recvNickName
			insQry.append("		      ,?					");	//6 AGENCYID
			insQry.append("		      ,?					");	//7 operation
			insQry.append("		      ,?					");	//8 apiRequest
			insQry.append("		      ,?					");	//9 createdBy
			insQry.append("		      ,GETDATE()			");	//10 createdDate
			insQry.append("		      ,?					");	//11 createdUlId
			insQry.append("		      ,'P'					");	//12
			if(data.size() >= 9) {
				insQry.append("		      ,?					"); //13
			}
			insQry.append("		      )						");	

			params.add(data.get(0)); // groupId
			paramTypes.add(0);
			params.add(data.get(1)); // userId
			paramTypes.add(0);
			params.add(data.get(2)); // RGTN
			paramTypes.add(0);
			params.add(data.get(3)); // RRN
			paramTypes.add(0);
			params.add(data.get(4)); // EVENT
			paramTypes.add(0);
			params.add(data.get(5)); // recvNickName
			paramTypes.add(0);
			params.add(data.get(6)); // AGENCYID
			paramTypes.add(0);
			params.add(data.get(7)); // operation
			paramTypes.add(0);
			params.add(data.get(8)); // apiRequest
			paramTypes.add(0);		
			params.add(data.get(1)); // userId
			paramTypes.add(0);		
			params.add(data.get(1)); // userId
			paramTypes.add(0);
			if(data.size() >= 9) {
				params.add(data.get(9)); // 13 currencyCode = ISOCode
				paramTypes.add(0);
			}
			
			try {
				
				Logger.log("\n\n 304 insertReqData \n insQry :: " + insQry +"\n params :: "+ params, "TreasuryRateIntegrations.java","TreasuryRateApiCall", null, Logger.INFO);
				// if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					// insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "ID" });
				// else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
				
				Logger.log("\n\n 186  insertResult :: "+insertResult, "TreasuryRateIntegrations.java","TreasuryRateApiCall", null, Logger.INFO);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertReqData inner catch", "TreasuryRateIntegrations.java","TreasuryRateApiCall", t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertReqData outer catch", "TreasuryRateIntegrations.java","TreasuryRateApiCall", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	public int updateReqData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);
				
		try {
			updQry.append(" UPDATE	PBCReqRespDtls SET				");
			updQry.append("			status				= ? 		");// 3
			updQry.append("			,apiResponse		= ? 		");// 4
			updQry.append("			,responsecode		= ? 		");// 5
			updQry.append("			,updatedBy			= ? 		");// 6
			updQry.append("			,updatedDate		= GETDATE()	");// 7
			updQry.append("			,updatedUlId		= ? 		");// 8
			updQry.append(" WHERE	groupId				= ? 		");// 0
			
			if("1".equals((String) data.get(8)))
			{
				updQry.append(" 	AND	rgtn				= ? 	    		");// 1
				updQry.append(" 	AND operation			= ? 	    		");// 2
			}
			else
			{
				updQry.append(" 	AND	userId				= ? 	    ");// 1
				updQry.append(" 	AND	id					= ? 	    ");// 2
			}
			
			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(data.get(3));// status
			paramTypes.add(0);
			params.add(data.get(4));// apiResponse
			paramTypes.add(0);
			params.add(data.get(5));// apiResponse
			paramTypes.add(0);				
			params.add(data.get(1));// userId
			paramTypes.add(0);		
			params.add(data.get(1));// userId
			paramTypes.add(0);
			params.add(data.get(0));// groupId
			paramTypes.add(0);
			
			if("1".equals((String) data.get(8)))
			{
				params.add(""+data.get(6));// rgtn
				paramTypes.add(0);
				params.add(""+data.get(7));// operation
				paramTypes.add(0);
			}
			else
			{
				params.add(data.get(1));// userId
				paramTypes.add(0);
				params.add(data.get(2));// table id
				paramTypes.add(0);
			}
				

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				Logger.log("\n\n 236 updQry :: " + updQry +"\n params :: "+ params +"\n groupId :: "+ groupId +"\n updateResult :: "+ updateResult, "TreasuryRateIntegrations.java","TreasuryRateApiCall", null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateReqData", "TreasuryRateIntegrations.java","TreasuryRateApiCall", t, Logger.CRITICAL);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateReqData", "TreasuryRateIntegrations.java","TreasuryRateApiCall", t, Logger.CRITICAL);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}

	private Map<String, TreasuryRateCalculationDTO> updateRatesToGroupCurrencyRateTable(String groupId, String userId, JSONObject parsedResponse) {
		Logger.log("updateRatesToGroupCurrencyRateTable started.", callerFileName, logFileName, null, Logger.INFO, groupId);
		
		String accessKey = EnvProperties.getValue("PBC_ACCOUNTING_ACCESS_Key", groupId);
		String securityKey = EnvProperties.getValue("PBC_ACCOUNTING_SECURITY_Key", groupId);
		
		Map<String, TreasuryRateCalculationDTO> ratesMap =  null;
		try {
			//JSONArray dataArray = parsedResponse.getJSONArray("RateDetails");

			Logger.log("updateRatesToGroupCurrencyRateTable rateDetails :."+(parsedResponse.get("RateDetails")), callerFileName, "ratelog", null, Logger.INFO, groupId);


			JSONArray dataArray = (JSONArray) parsedResponse.get("RateDetails");

			if (dataArray.length() > 0) {

				ratesMap = calculateUSDRates(userId, dataArray);

				if (ratesMap == null) {
					Logger.log("ratesMap is null, nothing saved in rates table.", callerFileName, logFileName, null, Logger.INFO, groupId);
					return ratesMap;
				}
				
				ArrayList alRate = null;
				
				int x=0;
				String iso_code = "";

				//START of AED for loop
				for (Map.Entry<String, TreasuryRateCalculationDTO> entry : ratesMap.entrySet()) {
					iso_code = "";					
					iso_code = entry.getKey();
					
					try
						{
						TreasuryRateCalculationDTO rate = entry.getValue();
						
						/*if(x > 0)
							break; */ //commented by Yashashree on 12-08-2025
						
						x++;
						
						Logger.log("In updateRatesToGroupCurrencyRateTable in for loop00 ::iso_code :"+iso_code +"::transfer_rate :"+rate.getTransferRate()+" USDRate :"+rate.getUsdRate(), callerFileName, logFileName, null, Logger.DEBUG, groupId);
	
						
						double transfer_rate = rate.getTransferRate();
						double usd_rate = rate.getUsdRate();
						// make provision for "rate_source": "R" in future
						
										
	
						java.math.BigDecimal rate1 = java.math.BigDecimal.valueOf(transfer_rate);
						java.math.BigDecimal count = new java.math.BigDecimal("1");
	
						//Logger.log("In updateRatesToGroupCurrencyRateTable groupId :"+groupId+" ::transfer_rate :"+transfer_rate+" ::iso_code :"+iso_code, callerFileName, logFileName, null, Logger.DEBUG, groupId);
	
						java.math.BigDecimal finalTrnsRt = count.divide(rate1, 4, java.math.RoundingMode.CEILING);
						int res = -1;
						
						try {
							alRate = new ArrayList();
							
							alRate.add(groupId); //0-groupid
							alRate.add("AED"); //1-sendcurrencycode
							alRate.add(iso_code); //2-recvcurrencycode
							alRate.add(finalTrnsRt.doubleValue()); //3-traansfer_rate 
							alRate.add(usd_rate); //4-usd_recvcurr_transfer_rate
							alRate.add(rate.getCash_buy()); //5-cash_buy
							alRate.add(rate.getCash_sell()); //6-cash_sell
							alRate.add(userId); //7-createdby
							alRate.add(rate.getCurrencyname()); //8-currencyname
							alRate.add(rate.getRateSource()); //9-ratesource
							
							
							res = updateInsertTreasurayRateMasterData(alRate); //Method for storing rate in rate master table
						}
						catch(Exception e)
						{
							Logger.log("Error while calling updateInsertTreasurayRateMasterData res :"+res, callerFileName, logFileName, e, Logger.CRITICAL, groupId);						
						}
						
						Logger.log("In updateRatesToGroupCurrencyRateTable for iso_code :"+iso_code+" finalTrnsRt :"+finalTrnsRt, callerFileName, logFileName, null, Logger.DEBUG, groupId);
	
						ArrayList<Object> params = new ArrayList<>();
						ArrayList<Integer> paramTypes = new ArrayList<>();
						StringBuffer updQry = new StringBuffer();
						int updateResult 				= -1;
						
						//if(x==0)
					/*	if(iso_code.equalsIgnoreCase("AED"))
						{
							try
							{
								String curr = "AED";
								
								String gotResponse = "";
								ArrayList<String> reqRespData = new ArrayList<>();
								reqRespData = new ArrayList<>();
								reqRespData.add("ALN");					// groupId-0
								reqRespData.add(userId);				// userId-1
								reqRespData.add("");					// RGTN-2
								reqRespData.add("");					// RRN-3
								reqRespData.add("");					// EVENT-4
								reqRespData.add("");					// recvNickName-5
								reqRespData.add("");					// AGENCYID-6
								
								String operation = "CurrencyRateSync";
														
								//String rateCursor = "{'AccessKey':'"+""+"','serviceCode':212,'CompCode':1001,'Reserve1':1,'RateCursor':[{'CurrencyCode':'"+curr+"','Rate':"+usd_rate+",'Reserve2':1}]}";
								
								String rateCursor="{\r\n"
										+ "        \"AccessKey\":"+"\""+accessKey+"\""+",\r\n"
										+ "        \"SecurityKey\":"+"\""+securityKey+"\""+",\r\n"
										+ "        \"ServiceCode\":212,\r\n"
										+ "        \"CompCode\":"+"\""+CompanyCode+"\""+",\r\n"
										+ "        \"Reserve1\":1,\r\n"
										+ "        \"RateCursor\":[{\r\n"
										+ "        \"CurrencyCode\":"+"\""+curr+"\""+",\r\n"
										+ "        \"Rate\":"+usd_rate+",\r\n"
										+ "        \"Reserve2\":1\r\n"
										+ "        }\r\n"
										+ "        ]\r\n"
										+ "    }";
								
								//com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon1 = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();
							
								//gotResponse = autoDisbFileTransmissionDaemon1.postPBCDataWithoutReqMap(rateCursor,reqRespData,operation);		
								gotResponse = postPBCDataWithoutReqMap(rateCursor,reqRespData,operation);		
								Logger.log("AED iso_code: "+ iso_code +" gotResponse usd_rate:"+ usd_rate +"\n curr:"+curr , callerFileName, logFileName, null, Logger.DEBUG, groupId);
							}
							catch(Throwable t)
							{
								Logger.log("Error while parsing AED :", callerFileName, logFileName, t, Logger.CRITICAL);
							}
						}
						*/

						//START - Code commented by Yashashree on 13th Aug 25 due to jiraid 1678 and this AED part is not required as it is handled already in procedure.
						/*
						updQry.append(" UPDATE	GroupCurrencyRate SET			");
						updQry.append("			interimSendconvRate = (select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvcurrencycode='AED'),		");//
						updQry.append("            AUTHORIZEDBY       = ? ,           ");//
	                    updQry.append("            AUTHORIZEDDATE     =  " + Constants.currentdatetime);//
						updQry.append(" WHERE	groupId				= ? 		");//
						updQry.append(" 	AND	sendCurrencyCode 	= 'AED'	    ");//
						updQry.append(" 	AND	rateSource 	= 'A'	    ");//
	
	
						params.add(userId);// updatedBy
						paramTypes.add(0);
	
						params.add(groupId);// groupId
						paramTypes.add(0);
						
						try 
						{
							updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
						} 
						catch (Throwable t) 
						{
							Logger.log("Error in updateRatesToGroupCurrencyRateTable", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("updateRatesToGroupCurrencyRateTable for iso_code :"+iso_code+" for send Curr AED params :"+params +  " updateResult :"+updateResult, callerFileName, logFileName, null, Logger.DEBUG, groupId);
						
						if(updateResult != -1)
						{
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							ArrayList recordData			= new ArrayList();
							int result 						= -1;
					 
							
							StringBuffer selectRecordQry = new StringBuffer("SELECT SLABID,conversionRate, interimSendconvRate, interimRecvconvRate FROM GroupCurrencyRate WHERE groupId = ? AND	sendCurrencyCode 	= 'AED'	");
							
							
							Logger.log("for AED test in iso_code :"+iso_code +"\n selectRecordQry:"+selectRecordQry , callerFileName, logFileName, null, Logger.DEBUG, groupId);
							
							params.add(groupId);
							paramTypes.add(0);
							
							recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
							
							if(recordData != null && recordData.size() > 0)
							{
								for(int i=0;i<recordData.size();i++)//Start of for loop for GroupCurrencyRate
								{
									try
									{
									
									String [] temp	= (String [])recordData.get(i);	
									
									String slabId = temp[0] == null ? "" : temp[0];
									String groupCurrencyRate = temp[1] == null ? "" : temp[1];
									String intrSendConvRate = temp[2] == null ? "" : temp[2];
									String intrRecvConvRate = temp[3] == null ? "0" : temp[3];
									
									Logger.log("Select slabId AGENTCURRENCYRATE for iso_code :"+iso_code+" :: slabId : " + slabId+"\n intrRecvConvRate:"+intrRecvConvRate ,callerFileName, logFileName, null, Logger.DEBUG, groupId);
									
									StringBuffer selectAgentRecordQry = new StringBuffer("select SLABID,GROUPTXNSPREAD,RGTXNSPREAD,txnSpread1,txnSpread2,CONVERSIONRATE,FLATPERCFLAG,ACRID from AGENTCURRENCYRATE where GROUPID =? AND SLABID=? ");
	
						            params = new ArrayList<>();
						            paramTypes = new ArrayList<>();
						            ArrayList agentRecordData = new ArrayList();
	
						            params.add(groupId);
						            paramTypes.add(0);
						            params.add(slabId);
						            paramTypes.add(0);
	
						            try
						            {
						                agentRecordData = repository.getRepositoryItems(selectAgentRecordQry, params, paramTypes, groupId);
						                Logger.log("Select Query to fatch slabId from AGENTCURRENCYRATE Table params : " + params + "\n agentRecordData : " + agentRecordData.size() ,callerFileName, logFileName, null, Logger.DEBUG, groupId);
						            }
						            catch (Throwable t)
						            {
						                Logger.log("Error in Select Query to fatch slabId from AGENTCURRENCYRATE Table",callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						            }
	
						            if(agentRecordData != null && agentRecordData.size() > 0 && (Double.parseDouble(intrRecvConvRate) > 0 ) )
						            {
						                for(int j=0;j<agentRecordData.size();j++) //Start of agency for loop
						                {
						                	try
						                	{
						                	
						                    String [] tempOne    = (String [])agentRecordData.get(j);
						                    String agentConversionRate = "";
						                    String agentSlabId        = tempOne[0] == null ? "" : tempOne[0];
						                    String groupTxnSpread    = tempOne[1] == null ? "" : tempOne[1];
						                    String rgTxnSpread        = tempOne[2] == null ? "" : tempOne[2];
						                    String txnSpread1        = tempOne[3] == null ? "" : tempOne[3];
						                    String txnSpread2        = tempOne[4] == null ? "" : tempOne[4];
						                    String conversionRate    = tempOne[5] == null ? "" : tempOne[5];
						                    String fatPercFlag        = tempOne[6] == null ? "" : tempOne[6];
						                    String agencyCurrencyId    = tempOne[7] == null ? "" : tempOne[7];
											
											 Logger.log("ind For j="+j+" :: slabid :"+agentSlabId+" :: intrRecvConvRate : " + intrRecvConvRate+ "\n intrSendConvRate:"+intrSendConvRate +" :: groupTxnSpread :"+groupTxnSpread+" :: rgTxnSpread : "+rgTxnSpread+" :: txnSpread1 :"+txnSpread1+" :: txnSpread2 :"+txnSpread2,callerFileName, logFileName, null, Logger.DEBUG, groupId);
	
											try
											{
												if(fatPercFlag.equalsIgnoreCase("F"))
							                    {
													agentConversionRate = "" + ((Double.parseDouble("" + intrRecvConvRate) - (Double.parseDouble("" + groupTxnSpread) + Double.parseDouble("" +rgTxnSpread) + Double.parseDouble("" +txnSpread1) + Double.parseDouble("" +txnSpread2))) * Double.parseDouble("" + intrSendConvRate));
		
							                    }
							                    else
							                    {
												   agentConversionRate = "" + (( Double.parseDouble("" + intrRecvConvRate) - ( ( Double.parseDouble("" + intrRecvConvRate) * (Double.parseDouble("" + groupTxnSpread) + Double.parseDouble("" +rgTxnSpread) + Double.parseDouble("" +txnSpread1) + Double.parseDouble("" +txnSpread2) )) )  ) * Double.parseDouble("" + intrSendConvRate));
							                    }
											}
											catch (Throwable t)
											{
												Logger.log("Error in formatting data",callerFileName, logFileName, t, Logger.CRITICAL, groupId);
											}
	
						                    params = new ArrayList<>();
						                    paramTypes = new ArrayList<>();
						                    updQry = new StringBuffer();
	
						                    ArrayList quries                             = new ArrayList();
						                    ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
						                    ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
						                    int updateRateResult = -1;
	
						                    updQry.append(" UPDATE    AGENTCURRENCYRATE SET          ");
						                    updQry.append("            CONVERSIONRATE   = ? ,        ");
						                    updQry.append("            AUTHORIZEDBY       = ? ,           ");//
						                    updQry.append("            AUTHORIZEDDATE     =  " + Constants.currentdatetime);//
						                    updQry.append(" WHERE    GROUPID     		= ?         ");//
						                    updQry.append("     AND    SLABID     		= ?         ");//
						                    updQry.append("     AND    ACRID     		= ?         ");//
	
						                    params.add(agentConversionRate);// conversionRate
						                    paramTypes.add(0);
						                    params.add(userId);// updatedBy
						                    paramTypes.add(0);
						                    params.add(groupId);// groupId
						                    paramTypes.add(0);
						                    params.add(agentSlabId);// agentSlabId
						                    paramTypes.add(0);
						                    params.add(agencyCurrencyId);// agencyCurrencyId
						                    paramTypes.add(0);
	
						                    try
						                    {
						                        updateRateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
						                       
						                    }
						                    catch (Throwable t)
						                    {
						                        Logger.log("Error in updateRatesToGroupCurrencyRateTable in updating agencycurrencyrate table ", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						                    }
					                	}
					                    catch (Throwable t)
					                    {
					                        Logger.log("Error in updateRatesToGroupCurrencyRateTable in agency loop", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					                    }
						                } //End of agency for loop

										Logger.log("End of for loop for AgencyCurrencyRate:iso_code :"+iso_code+" ::slabId :"+slabId, callerFileName, logFileName, null, Logger.INFO, groupId);
						            }
	
						            StringBuffer selectBranchRecordQry = new StringBuffer("select SLABID,GROUPTXNSPREAD,RGTXNSPREAD,txnSpread1,txnSpread2,CONVERSIONRATE,FLATPERCFLAG,BCRID,AGENCYID,BRANCHID from BRANCHCURRENCYRATE where GROUPID =? AND SLABID=?");
	
						            params = new ArrayList<>();
						            paramTypes = new ArrayList<>();
						            ArrayList branchRecordData     = new ArrayList();
	
						            params.add(groupId);
						            paramTypes.add(0);
						            params.add(slabId);
						            paramTypes.add(0);
	
						            try
						            {
						                branchRecordData = repository.getRepositoryItems(selectBranchRecordQry, params, paramTypes, groupId);
						                Logger.log("Select Query to fatch slabId from BRANCHCURRENCYRATE Table params :" + params + "\n branchRecordData : " + branchRecordData.size() , callerFileName, logFileName, null, Logger.DEBUG, groupId);
						            }
						            catch (Throwable t)
						            {
						                Logger.log("Error in updateRatesToGroupCurrencyRateTable", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						            }
	
						            if(branchRecordData != null && branchRecordData.size() > 0 && (Double.parseDouble(intrRecvConvRate) > 0 ) )
						            {
						                for(int k=0;k<branchRecordData.size();k++) //START of loop
						                {						                	
						                    String [] tempTwo    = (String [])branchRecordData.get(k);
						                    
						                    try
						                    {
							                    String branchConversionRate = "";
							                    String branchSlabId        = tempTwo[0] == null ? "" : tempTwo[0];
							                    String groupTxnSpread    = tempTwo[1] == null ? "" : tempTwo[1];
							                    String rgTxnSpread        = tempTwo[2] == null ? "" : tempTwo[2];
							                    String txnSpread1        = tempTwo[3] == null ? "" : tempTwo[3];
							                    String txnSpread2        = tempTwo[4] == null ? "" : tempTwo[4];
							                    String conversionRate    = tempTwo[5] == null ? "" : tempTwo[5];
							                    String fatPercFlag        = tempTwo[6] == null ? "" : tempTwo[6];
							                    String branchCurrId        = tempTwo[7] == null ? "" : tempTwo[7];
							                    String agencyId            = tempTwo[8] == null ? "" : tempTwo[8];
							                    String branchId            = tempTwo[9] == null ? "" : tempTwo[9];
		
							                    if(fatPercFlag.equalsIgnoreCase("F"))
							                    {		
													branchConversionRate = "" + ((Double.parseDouble("" + intrRecvConvRate) - (Double.parseDouble("" + groupTxnSpread) + Double.parseDouble("" +rgTxnSpread) + Double.parseDouble("" +txnSpread1) + Double.parseDouble("" +txnSpread2))) * Double.parseDouble("" + intrSendConvRate));
							                    }
							                    else
							                    {													
													branchConversionRate = "" + (( Double.parseDouble("" + intrRecvConvRate) - ( ( Double.parseDouble("" + intrRecvConvRate) * (Double.parseDouble("" + groupTxnSpread) + Double.parseDouble("" +rgTxnSpread) + Double.parseDouble("" +txnSpread1) + Double.parseDouble("" +txnSpread2) )) )  ) * Double.parseDouble("" + intrSendConvRate));
							                    }
		
							                    params = new ArrayList<>();
							                    paramTypes = new ArrayList<>();
							                    updQry = new StringBuffer();
		
							                    ArrayList quries                             = new ArrayList();
							                    ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
							                    ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
							                    int updateRateResult = -1;
		
							                    updQry.append(" UPDATE    BRANCHCURRENCYRATE SET           ");
							                    updQry.append("            CONVERSIONRATE  = ? ,           ");//
							                    updQry.append("            AUTHORIZEDBY       = ? ,           ");//
							                    updQry.append("            AUTHORIZEDDATE     =  " + Constants.currentdatetime);//
							                    updQry.append(" WHERE    GROUPID     	   = ?             ");//
							                    updQry.append("     AND    SLABID    	   = ?             ");//
							                    updQry.append("     AND    BCRID      		= ?            ");//
							                    updQry.append("     AND    AGENCYID     	= ?            ");//
							                    updQry.append("     AND    BRANCHID     	= ?            ");//
		
							                    params.add(branchConversionRate);// conversionRate
							                    paramTypes.add(0);
							                    params.add(userId);// updatedBy
							                    paramTypes.add(0);
							                    params.add(groupId);// groupId
							                    paramTypes.add(0);
							                    params.add(branchSlabId);// branchSlabId
							                    paramTypes.add(0);
							                    params.add(branchCurrId);// branchCurrId
							                    paramTypes.add(0);
							                    params.add(agencyId);// agencyId
							                    paramTypes.add(0);
							                    params.add(branchId);// branchId
							                    paramTypes.add(0);
		
							                    try
							                    {
							                        updateRateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
							                    }
							                    catch (Throwable t)
							                    {
							                        Logger.log("Error in updateRatesToGroupCurrencyRateTable in executeQuery", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
							                    }
						                    }
						                    catch(Exception e)
						                    {
						                    	Logger.log("Error in updateRatesToGroupCurrencyRateTable in updating BRANCHCURRENCYRATE", callerFileName, logFileName, e, Logger.CRITICAL, groupId);
						                    }
											
						                } //ENd of for loop
										Logger.log("End of for loop for BRanchCurrencyRate:iso_code :"+iso_code+" ::slabId :"+slabId, callerFileName, logFileName, null, Logger.INFO, groupId);
						            }
										
									}
									catch (Exception e)
									{
										Logger.log("Error in outer loop updateRatesToGroupCurrencyRateTable in updating GroupCurrencyRate :iso_code :"+iso_code, callerFileName, logFileName, e, Logger.CRITICAL, groupId);
									}

									Logger.log("End of for loop for GroupCurrencyRate:iso_code :"+iso_code, callerFileName, logFileName, null, Logger.INFO, groupId);
								}	 //End of for loop for GroupCurrencyRate
							}
							else
							{
								Logger.log("No result to found for recv currency code", callerFileName, logFileName, null, Logger.INFO, groupId);
							} 
	
						} */ //END - Code commented by Yashashree on 13th Aug 25 due to jiraid 1678 and this AED part is not required as it is handled already in procedure.
					}
					catch(Exception e)
					{
						Logger.log("Exception in iteration of reading resposes :x "+x+" iso_code :"+iso_code, callerFileName, logFileName, null, Logger.CRITICAL, groupId);
					}
				} //END of AED for loop - Yash
				//x++;
			} 
			else {
				Logger.log("No result to found, nothing saved in rates table.", callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in updateRatesToGroupCurrencyRateTable", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		}
		
		return ratesMap;
	}

	private Map<String, TreasuryRateCalculationDTO> calculateUSDRates(String groupId, JSONArray dataArray) {

		//Logger.log("In calculateUSDRates ::", callerFileName, logFileName, null, Logger.INFO, groupId);

		try {
			Map<String, TreasuryRateCalculationDTO> ratesMap = new HashMap<>();
			for (int i = 0; i < dataArray.length(); i++) {
				JSONObject object = dataArray.getJSONObject(i);

				Logger.log("In calculateUSDRates :: i :"+i+" :: object :"+object, callerFileName, logFileName, null, Logger.INFO, groupId);

				try
				{
					double transferRate = object.getDouble("transfer_rate");

					Logger.log("In calculateUSDRates :: i :"+i+" :: transfer_rate :"+object.getDouble("transfer_rate"), callerFileName, logFileName, null, Logger.INFO, groupId);

					String isoCode = object.getString("iso_code");
					String rateSource = object.getString("rate_source");
					String currencyName = object.getString("name");
					double cash_buy = object.getDouble("cash_buy");
					double cash_sell = object.getDouble("cash_sell");

					ratesMap.put(isoCode, new TreasuryRateCalculationDTO(object, 0, transferRate, "M", rateSource,cash_buy,cash_sell,currencyName));
				}
				catch (Exception e)
				{
					Logger.log("Error IN  In calculateUSDRates() e :"+e, callerFileName, logFileName, null, Logger.CRITICAL, groupId);
				}
			}

			Logger.log("In calculateUSDRates ::After for loop ratesMap :"+ratesMap, callerFileName, logFileName, null, Logger.INFO, groupId);

			Logger.log("In calculateUSDRates ::After for loop USD :"+ratesMap.get("USD"), callerFileName, logFileName, null, Logger.INFO, groupId);

			double usdTransferRate = ratesMap.get("USD").getTransferRate();

			Logger.log("In calculateUSDRates ::After for loop ratesMap :"+ratesMap, callerFileName, logFileName, null, Logger.INFO, groupId);

			for (Map.Entry<String, TreasuryRateCalculationDTO> entry : ratesMap.entrySet()) {
				if (entry.getKey().equals("USD")) {
					entry.getValue().setUsdRate(1.00000000d);
				} else {
					TreasuryRateCalculationDTO rate = entry.getValue();
					rate.setUsdRate(rate.getTransferRate() / usdTransferRate);
				}
			}

			return ratesMap;

		} catch (JSONException e) {
			Logger.log("Error in updateRatesToGroupCurrencyRateTable", callerFileName, logFileName, e, Logger.CRITICAL, groupId);
			return null;
		}
	}
	
	private void updateRatesToGroupCurrencyRateTableForOther(String groupId, String userId, Map<String, TreasuryRateCalculationDTO> ratesMap) {
		Logger.log("updateRatesToGroupCurrencyRateTableForOther started.", callerFileName, logFileName, null, Logger.INFO, groupId);

		try {
			if (ratesMap == null || ratesMap.isEmpty()) {
				Logger.log("ratesMap is null or empty, nothing saved in rates table.", callerFileName, logFileName, null, Logger.INFO, groupId);
				return;
			}

			try {

				if ("ALN".equals(groupId)) {
					String p_noop_limit_exceed_S_I = "", p_noop_limit_exceed_I_R = "", p_threshold_limit_exceed_S_I = "", p_threshold_limit_exceed_I_R = "";
					String p_next_lotAmt_S_I = "", p_next_lotAmt_I_R = "";
					String weigthBasedRate_S = "", weigthBasedRate_I = "";
					String p_variable_S_I = "", p_variable_I_R = "";
					String execStatus = "", errDesc = "", stmtId = "";
					String noopThreshold_limit_exceed_S = "", noopThreshold_limit_exceed_I = "", lastThreshHoldMailSent = "", lastFullConsumptionMailSent = "";

					Connection conn = null;
					CallableStatement proc_stmt = null;

					try {
						conn = repository.setRepositoryConnection(groupId);
						proc_stmt = conn.prepareCall("{? = call  sp_TreasuryRateCalculation}");

						// Register the type of the return value
						proc_stmt.registerOutParameter(1, java.sql.Types.INTEGER);

						proc_stmt.execute();
						int userId1 = proc_stmt.getInt(1);

						Logger.log("\n 1264 Procedure execute successfully..." + userId1, callerFileName, logFileName, null, Logger.INFO, groupId);
					} catch (SQLException sqle) {
						execStatus = "F";
						errDesc = sqle.toString();
						Logger.log("\n 1268 SQlException occured in checkAndUpdateBalance for bookingData :", callerFileName, logFileName, sqle, Logger.CRITICAL, groupId);
					} catch (Throwable t) {
						execStatus = "F";
						errDesc = t.toString();
						Logger.log("\n 1272 Exception while generating checkAndUpdateBalance for bookingData ", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					} finally {
						try {
							proc_stmt.close();
						} catch (Exception e) {
							Logger.log("\n 1277 Exception occured in checkAndUpdateBalance While closing STATEMENT ", callerFileName, logFileName, e, Logger.CRITICAL, groupId);
						}
						proc_stmt = null;
						try {
							conn.close();
						} catch (Exception e) {
							Logger.log("\n 1282 Exception occured in checkAndUpdateBalance While closing CONNECTION ", callerFileName, logFileName, e, Logger.CRITICAL, groupId);
						}
						conn = null;
						repository.closeRepositoryConnection(conn);
					}
					
					Logger.log("\n 1289 Procedure execute successfully END." , callerFileName, logFileName, null, Logger.INFO, groupId);

				} else {
					
				// get all the non AED mapping from currency rate table
				ArrayList<Object> params = new ArrayList<>();
				ArrayList<Integer> paramTypes = new ArrayList<>();
				// StringBuffer selectOtherRecordQry = new StringBuffer("SELECT currRateId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, sendModeCode, programCode, conversionRate FROM GroupCurrencyRate WHERE GROUPID =? AND sendCurrencyCode != 'AED' and rateSource='A'");
				StringBuffer selectOtherRecordQry = new StringBuffer("SELECT currRateId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, sendModeCode, programCode, conversionRate FROM GroupCurrencyRate WHERE GROUPID =? AND sendCurrencyCode != 'AED'");
				// StringBuffer selectOtherRecordQry = new StringBuffer("SELECT currRateId,  sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, sendModeCode, programCode, conversionRate FROM GroupCurrencyRate WHERE GROUPID =? ");

				params = new ArrayList<>();
				paramTypes = new ArrayList<>();

				params.add(groupId);
				paramTypes.add(0);

			
				ArrayList<String[]> repositoryItems = repository.getRepositoryItems(selectOtherRecordQry, params, paramTypes, groupId);

				Logger.log("repositoryItems <> AED size ::"+repositoryItems.size()+"\n selectOtherRecordQry:"+selectOtherRecordQry, callerFileName, "sdknonaed", null, Logger.INFO, groupId);
				Logger.log("repositoryItems <> AED size ::"+repositoryItems.size()+"\n ratesMap:"+ratesMap, callerFileName, "sdknonaedratesMap", null, Logger.INFO, groupId);

				if (repositoryItems != null && !repositoryItems.isEmpty()) {

					for (int m1 = 0; m1 < repositoryItems.size(); m1++) { //fOR LOOP START
						String[] tempM = repositoryItems.get(m1);

						String currRateId = tempM[0] == null ? "" : tempM[0];
//						String sendCountryCode = tempM[1] == null ? "" : tempM[1];
						String sendCurrencyCode = tempM[2] == null ? "" : tempM[2];
//						String recvCountryCode = tempM[3] == null ? "" : tempM[3];
						String recvCurrencyCode = tempM[4] == null ? "" : tempM[4];
//						String sendModeCode = tempM[5] == null ? "" : tempM[5];
//						String programCode = tempM[6] == null ? "" : tempM[6];
//						String conversionRate = tempM[7] == null ? "" : tempM[7]; // from DB

						String iso_code = recvCurrencyCode; // iso currency code coming from api
						
						TreasuryRateCalculationDTO rate;
						double recv_transfer_rate=0.0d;
						double send_transfer_rate=0.0d;
						double usd_rate=0.0d;
						
						try {
							
							Logger.log("Inside for non aed test currRateId :"+currRateId+" :: sendCurrencyCode :"+sendCurrencyCode+" :: recvCurrencyCode : " + recvCurrencyCode , callerFileName, "sdknonaed", null, Logger.DEBUG, groupId);
							
								 rate = ratesMap.get(recvCurrencyCode);
	
								 recv_transfer_rate = rate.getTransferRate();
							
								 rate = ratesMap.get(sendCurrencyCode);
	
								 send_transfer_rate = rate.getTransferRate();
								
								 usd_rate = rate.getUsdRate();
						
						
						
						Logger.log("In updateRatesToGroupCurrencyRateTableForOther currRateId :"+currRateId+" :: sendCurrencyCode :"+sendCurrencyCode+" :: recvCurrencyCode : " + recvCurrencyCode +  " sendCurrencyCode :  " + sendCurrencyCode  + " recv_transfer_rate :" + recv_transfer_rate + " ::send_transfer_rate :" + send_transfer_rate + " :: usd_rate : " + usd_rate, callerFileName, logFileName, null, Logger.DEBUG, groupId);

						// make provision for "rate_source": "R" in future

						java.math.BigDecimal rateForSendCurr = java.math.BigDecimal.valueOf(send_transfer_rate); // as it is rate from api response
						java.math.BigDecimal rateForRecvCurr = java.math.BigDecimal.valueOf(recv_transfer_rate); // existing rate present in DB
						java.math.BigDecimal count = new java.math.BigDecimal("1");
						
						java.math.BigDecimal finalrateForSendCurr = count.divide(rateForSendCurr, 4, java.math.RoundingMode.CEILING);
						java.math.BigDecimal finalrateForRecvCurr = count.divide(rateForRecvCurr, 4, java.math.RoundingMode.CEILING);

						
						Logger.log("rateForSendCurr :" + rateForSendCurr + " ::rateForRecvCurr :" + rateForRecvCurr, callerFileName, logFileName, null, Logger.DEBUG, groupId);
						//Logger.log("In updateRatesToGroupCurrencyRateTableForOther finalrateForSendCurr :" + finalrateForSendCurr + " ::finalrateForRecvCurr :" + finalrateForRecvCurr, callerFileName, logFileName, null, Logger.DEBUG, groupId);

						// TODO : update below logic
						java.math.BigDecimal finalTrnsRt = finalrateForRecvCurr.multiply(( new BigDecimal("1")).divide(finalrateForSendCurr, 4, java.math.RoundingMode.CEILING), new MathContext(4));

						//Logger.log("In updateRatesToGroupCurrencyRateTableForOther finalTrnsRt :" + finalTrnsRt+" :usd_rate :"+usd_rate+" currRateId :"+currRateId+" :: iso_code :"+iso_code, callerFileName, logFileName, null, Logger.INFO, groupId);
						
						String accessKey = EnvProperties.getValue("PBC_ACCOUNTING_ACCESS_Key", groupId);
						String securityKey = EnvProperties.getValue("PBC_ACCOUNTING_SECURITY_Key", groupId);
						
						/* if(!sendCurrencyCode.equalsIgnoreCase("AED"))
						{
							try
							{
								String curr = sendCurrencyCode;
								
								String gotResponse = "";
								ArrayList<String> reqRespData = new ArrayList<>();
								reqRespData = new ArrayList<>();
								reqRespData.add("ALN");					// groupId-0
								reqRespData.add(userId);				// userId-1
								reqRespData.add("");					// RGTN-2
								reqRespData.add("");					// RRN-3
								reqRespData.add("");					// EVENT-4
								reqRespData.add("");					// recvNickName-5
								reqRespData.add("");					// AGENCYID-6
								
								String operation = "CurrencyRateSync";
														
								//String rateCursor = "{'AccessKey':'"+""+"','serviceCode':212,'CompCode':1001,'Reserve1':1,'RateCursor':[{'CurrencyCode':'"+curr+"','Rate':"+usd_rate+",'Reserve2':1}]}";
								
								String rateCursor="{\r\n"
										+ "        \"AccessKey\":"+"\""+accessKey+"\""+",\r\n"
										+ "        \"SecurityKey\":"+"\""+securityKey+"\""+",\r\n"
										+ "        \"ServiceCode\":212,\r\n"
										+ "        \"CompCode\":"+"\""+CompanyCode+"\""+",\r\n"
										+ "        \"Reserve1\":1,\r\n"
										+ "        \"RateCursor\":[{\r\n"
										+ "        \"CurrencyCode\":"+"\""+curr+"\""+",\r\n"
										+ "        \"Rate\":"+usd_rate+",\r\n"
										+ "        \"Reserve2\":1\r\n"
										+ "        }\r\n"
										+ "        ]\r\n"
										+ "    }";
								
								//com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon1 = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();
							
								//gotResponse = autoDisbFileTransmissionDaemon1.postPBCDataWithoutReqMap(rateCursor,reqRespData,operation);		
								//gotResponse = postPBCDataWithoutReqMap(rateCursor,reqRespData,operation);		at end of this method we are now posting all currency AC-1129
								Logger.log("nonAED iso_code: "+ iso_code +" usd_rate:"+ usd_rate +"\n curr:"+curr , callerFileName, logFileName, null, Logger.DEBUG, groupId);
							}
							catch(Throwable t)
							{
								Logger.log("Error while parsing :", callerFileName, logFileName, t, Logger.CRITICAL);
							}
						} 
					*/

						params = new ArrayList<>();
						paramTypes = new ArrayList<>();
						StringBuffer updQry = new StringBuffer();

						updQry.append(" UPDATE	GroupCurrencyRate SET			");
						//updQry.append("			conversionRate		= ? ,		");//
						//updQry.append("			interimSendconvRate = (select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvcurrencycode=sendCurrencyCode),	");//
						updQry.append("			interimSendconvRate = ?,	");//
						//updQry.append("			interimRecvconvRate = ? ,		");
						//updQry.append("			updatedBy			= ? ,		");//
						//updQry.append("			updatedDate			= " + Constants.currentdatetime);
						updQry.append("            AUTHORIZEDBY       = ? ,           ");//
	                    updQry.append("            AUTHORIZEDDATE     =  " + Constants.currentdatetime);//
						updQry.append(" WHERE	groupId				= ? 		");//
						updQry.append(" AND		recvCurrencyCode 	= ? 	    ");//
						updQry.append(" AND		currRateId 			= ?	    	");//

						/*params.add(finalTrnsRt.doubleValue());// conversionRate
						paramTypes.add(4); // double type*/
						
						params.add(usd_rate);
						paramTypes.add(4); 

						params.add(userId);// updatedBy
						paramTypes.add(0);

						params.add(groupId);// groupId
						paramTypes.add(0);

						params.add(iso_code);// recvCurrencyCode
						paramTypes.add(0);

						params.add(currRateId);// currRateId
						paramTypes.add(0);

						Logger.log("In non aed updateRatesToGroupCurrencyRateTableForOther updQry :"+updQry+" :: params :" + params, callerFileName, "sdknonaed", null, Logger.INFO, groupId);

						int updateResult = -1;
						try {
							updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
						} catch (Throwable t) {
							Logger.log("Error in updateRatesToGroupCurrencyRateTableForOther", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						}
						Logger.log("updateRatesToGroupCurrencyRateTableForOther updateResult :" + updateResult, callerFileName, logFileName, null, Logger.DEBUG, groupId);
					
						//=================================================
						if(updateResult != -1)
						{
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							ArrayList recordData			= new ArrayList();
							int result 						= -1;
					 
							StringBuffer selectRecordQry = new StringBuffer("SELECT SLABID, conversionRate, interimSendconvRate, interimRecvconvRate FROM GroupCurrencyRate WHERE groupId = ? AND recvCurrencyCode = ? AND	sendCurrencyCode 	= ?	");

							params.add(groupId);
							paramTypes.add(0);
							params.add(iso_code);
							paramTypes.add(0);
							params.add(sendCurrencyCode);
							paramTypes.add(0);							
							
							Logger.log("non aed GroupCurrencyRate select :" + selectRecordQry+"\n params:"+params, callerFileName, "sdknonaed", null, Logger.DEBUG, groupId);
							recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);


							if(recordData != null && recordData.size() > 0)
							{
								for(int i=0;i<recordData.size();i++)
								{
									String [] temp	= (String [])recordData.get(i);	
									
									String slabId = temp[0] == null ? "" : temp[0];
									String groupCurrencyRate = temp[1] == null ? "" : temp[1];
									String intrSendConvRate = temp[2] == null ? "" : temp[2];
									String intrRecvConvRate = temp[3] == null ? "0" : temp[3];
									
									Logger.log("non aed slab GroupCurrencyRate select :" +slabId+"\n intrRecvConvRate:"+intrRecvConvRate, callerFileName, "sdknonaed", null, Logger.DEBUG, groupId);
									
									StringBuffer selectAgentRecordQry = new StringBuffer("select SLABID,GROUPTXNSPREAD,RGTXNSPREAD,txnSpread1,txnSpread2,CONVERSIONRATE,FLATPERCFLAG,ACRID from AGENTCURRENCYRATE where GROUPID =? AND SLABID=? ");

						            params = new ArrayList<>();
						            paramTypes = new ArrayList<>();
						            ArrayList agentRecordData = new ArrayList();

						            params.add(groupId);
						            paramTypes.add(0);
						            params.add(slabId);
						            paramTypes.add(0);

						            try
						            {
						                agentRecordData = repository.getRepositoryItems(selectAgentRecordQry, params, paramTypes, groupId);
						               // Logger.log("updateRatesToGroupCurrencyRateTableForOther Select Query to fatch slabId from AGENTCURRENCYRATE Table selectRecordQry : " + selectAgentRecordQry + "\n params : " + params + "\n agentRecordData : " + agentRecordData.size() ,callerFileName, logFileName, null, Logger.INFO);
						            }
						            catch (Throwable t)
						            {
						                Logger.log("updateRatesToGroupCurrencyRateTableForOther Error in Select Query to fatch slabId from AGENTCURRENCYRATE Table",callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						            }

						            if(agentRecordData != null && agentRecordData.size() > 0 && (Double.parseDouble(intrRecvConvRate) > 0 ) )
						            {
						                for(int j=0;j<agentRecordData.size();j++)
						                {
						                    String [] tempOne    = (String [])agentRecordData.get(j);
						                    String agentConversionRate = "";
						                    String agentSlabId        = tempOne[0] == null ? "" : tempOne[0];
						                    String groupTxnSpread    = tempOne[1] == null ? "" : tempOne[1];
						                    String rgTxnSpread        = tempOne[2] == null ? "" : tempOne[2];
						                    String txnSpread1        = tempOne[3] == null ? "" : tempOne[3];
						                    String txnSpread2        = tempOne[4] == null ? "" : tempOne[4];
						                    String conversionRate    = tempOne[5] == null ? "" : tempOne[5];
						                    String fatPercFlag        = tempOne[6] == null ? "" : tempOne[6];
						                    String agencyCurrencyId    = tempOne[7] == null ? "" : tempOne[7];
											
											// Logger.log("sdk intrRecvConvRate : " + intrRecvConvRate + "\n groupTxnSpread : " + groupTxnSpread + "\n rgTxnSpread : " + rgTxnSpread+"\ntxnSpread1:"+txnSpread1+"\n txnSpread2:"+txnSpread2+"\n intrSendConvRate:"+intrSendConvRate ,callerFileName, logFileName, null, Logger.DEBUG, groupId);

										try{
											   if(fatPercFlag.equalsIgnoreCase("F"))
												{
													agentConversionRate = "" + ((Double.parseDouble("" + intrRecvConvRate) - (Double.parseDouble("" + groupTxnSpread) + Double.parseDouble("" +rgTxnSpread) + Double.parseDouble("" +txnSpread1) + Double.parseDouble("" +txnSpread2))) * Double.parseDouble("" + intrSendConvRate));
												}
												else
												{
													//This will get changed
													//agentConversionRate = "" + (Double.parseDouble("" + groupCurrencyRate) *  (1 - (Double.parseDouble("" + groupTxnSpread) + Double.parseDouble("" + rgTxnSpread) + Double.parseDouble("" + txnSpread1) + Double.parseDouble("" + txnSpread2))));
													agentConversionRate = "" + (( Double.parseDouble("" + intrRecvConvRate) - ( ( Double.parseDouble("" + intrRecvConvRate) * (Double.parseDouble("" + groupTxnSpread) + Double.parseDouble("" +rgTxnSpread) + Double.parseDouble("" +txnSpread1) + Double.parseDouble("" +txnSpread2) )) )  ) * Double.parseDouble("" + intrSendConvRate));
												}
										}
										catch (Throwable t)
										{
											Logger.log("error in format:",callerFileName, logFileName, t, Logger.CRITICAL, groupId);
										}
										

						                    params = new ArrayList<>();
						                    paramTypes = new ArrayList<>();
						                    updQry = new StringBuffer();

						                    ArrayList quries                             = new ArrayList();
						                    ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
						                    ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
						                    int updateRateResult = -1;

						                    updQry.append(" UPDATE    AGENTCURRENCYRATE SET          ");
						                    updQry.append("            CONVERSIONRATE   = ? ,        ");//
						                    //updQry.append("            UPDATEDBY     	= ? ,        ");//
						                    //updQry.append("            UPDATEDDATE  	= " + Constants.currentdatetime);
						                    updQry.append("            AUTHORIZEDBY       = ? ,           ");//
						                    updQry.append("            AUTHORIZEDDATE     =  " + Constants.currentdatetime);//
						                    updQry.append(" WHERE    GROUPID     		= ?         ");//
						                    updQry.append("     AND    SLABID     		= ?         ");//
						                    updQry.append("     AND    ACRID     		= ?         ");//

						                    params.add(agentConversionRate);// conversionRate
						                    paramTypes.add(0);
						                    params.add(userId);// updatedBy
						                    paramTypes.add(0);
						                    params.add(groupId);// groupId
						                    paramTypes.add(0);
						                    params.add(agentSlabId);// agentSlabId
						                    paramTypes.add(0);
						                    params.add(agencyCurrencyId);// agencyCurrencyId
						                    paramTypes.add(0);

						                    try
						                    {
						                        updateRateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
						                        //Logger.log("updateRatesToGroupCurrencyRateTableForOther Update Query to update CONVERSIONRATE in AGENTCURRENCYRATE Table params : " + params +  "\n recordData : " + updateRateResult , callerFileName, logFileName, null, Logger.DEBUG, groupId);
						                    }
						                    catch (Throwable t)
						                    {
						                        Logger.log("updateRatesToGroupCurrencyRateTableForOther Error in updateRatesToGroupCurrencyRateTable", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						                    }
						                }
						            }

						            StringBuffer selectBranchRecordQry = new StringBuffer("select SLABID,GROUPTXNSPREAD,RGTXNSPREAD,txnSpread1,txnSpread2,CONVERSIONRATE,FLATPERCFLAG,BCRID,AGENCYID,BRANCHID from BRANCHCURRENCYRATE where GROUPID =? AND SLABID=?");

						            params = new ArrayList<>();
						            paramTypes = new ArrayList<>();
						            ArrayList branchRecordData     = new ArrayList();

						            params.add(groupId);
						            paramTypes.add(0);
						            params.add(slabId);
						            paramTypes.add(0);

						            try
						            {
						                branchRecordData = repository.getRepositoryItems(selectBranchRecordQry, params, paramTypes, groupId);
						                //Logger.log("updateRatesToGroupCurrencyRateTableForOther Select Query to fatch slabId from BRANCHCURRENCYRATE Table params :" + params + "\n branchRecordData : " + branchRecordData.size() , callerFileName, logFileName, null, Logger.DEBUG, groupId);
						            }
						            catch (Throwable t)
						            {
						                Logger.log("updateRatesToGroupCurrencyRateTableForOther Error in updateRatesToGroupCurrencyRateTable", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						            }

						            if(branchRecordData != null && branchRecordData.size() > 0 && (Double.parseDouble(intrRecvConvRate) > 0 ) )
						            {
						                for(int k=0;k<branchRecordData.size();k++)
						                {
						                    String [] tempTwo    = (String [])branchRecordData.get(k);
						                    String branchConversionRate = "";
						                    String branchSlabId        = tempTwo[0] == null ? "" : tempTwo[0];
						                    String groupTxnSpread    = tempTwo[1] == null ? "" : tempTwo[1];
						                    String rgTxnSpread        = tempTwo[2] == null ? "" : tempTwo[2];
						                    String txnSpread1        = tempTwo[3] == null ? "" : tempTwo[3];
						                    String txnSpread2        = tempTwo[4] == null ? "" : tempTwo[4];
						                    String conversionRate    = tempTwo[5] == null ? "" : tempTwo[5];
						                    String fatPercFlag        = tempTwo[6] == null ? "" : tempTwo[6];
						                    String branchCurrId        = tempTwo[7] == null ? "" : tempTwo[7];
						                    String agencyId            = tempTwo[8] == null ? "" : tempTwo[8];
						                    String branchId            = tempTwo[9] == null ? "" : tempTwo[9];

						                    if(fatPercFlag.equalsIgnoreCase("F"))
						                    {
						                        //branchConversionRate    = "" + (Double.parseDouble("" + groupCurrencyRate) - (Double.parseDouble("" + groupTxnSpread) + Double.parseDouble("" +rgTxnSpread) + Double.parseDouble("" +txnSpread1) + Double.parseDouble("" +txnSpread2)));

												branchConversionRate = "" + ((Double.parseDouble("" + intrRecvConvRate) - (Double.parseDouble("" + groupTxnSpread) + Double.parseDouble("" +rgTxnSpread) + Double.parseDouble("" +txnSpread1) + Double.parseDouble("" +txnSpread2))) * Double.parseDouble("" + intrSendConvRate));
						                    }
						                    else
						                    {
												//This will get changed.
						                        //branchConversionRate = "" + (Double.parseDouble("" + groupCurrencyRate) *  (1 - (Double.parseDouble("" + groupTxnSpread) + Double.parseDouble("" + rgTxnSpread) + Double.parseDouble("" + txnSpread1) + Double.parseDouble("" + txnSpread2))));
						                        branchConversionRate = "" + (( Double.parseDouble("" + intrRecvConvRate) - ( ( Double.parseDouble("" + intrRecvConvRate) * (Double.parseDouble("" + groupTxnSpread) + Double.parseDouble("" +rgTxnSpread) + Double.parseDouble("" +txnSpread1) + Double.parseDouble("" +txnSpread2) )) )  ) * Double.parseDouble("" + intrSendConvRate));
						                    }

						                    params = new ArrayList<>();
						                    paramTypes = new ArrayList<>();
						                    updQry = new StringBuffer();

						                    ArrayList quries                             = new ArrayList();
						                    ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
						                    ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
						                    int updateRateResult = -1;

						                    updQry.append(" UPDATE    BRANCHCURRENCYRATE SET           ");
						                    updQry.append("            CONVERSIONRATE  = ? ,           ");//
						                    //updQry.append("            UPDATEDBY       = ? ,           ");//
						                    //updQry.append("            UPDATEDDATE     =  " + Constants.currentdatetime);//
						                    updQry.append("            AUTHORIZEDBY       = ? ,           ");//
						                    updQry.append("            AUTHORIZEDDATE     =  " + Constants.currentdatetime);//
						                    updQry.append(" WHERE    GROUPID     	   = ?             ");//
						                    updQry.append("     AND    SLABID    	   = ?             ");//
						                    updQry.append("     AND    BCRID      		= ?            ");//
						                    updQry.append("     AND    AGENCYID     	= ?            ");//
						                    updQry.append("     AND    BRANCHID     	= ?            ");//

						                    params.add(branchConversionRate);// conversionRate
						                    paramTypes.add(0);
						                    params.add(userId);// updatedBy
						                    paramTypes.add(0);
						                    params.add(groupId);// groupId
						                    paramTypes.add(0);
						                    params.add(branchSlabId);// branchSlabId
						                    paramTypes.add(0);
						                    params.add(branchCurrId);// branchCurrId
						                    paramTypes.add(0);
						                    params.add(agencyId);// agencyId
						                    paramTypes.add(0);
						                    params.add(branchId);// branchId
						                    paramTypes.add(0);

						                    try
						                    {
						                        updateRateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
						                        //Logger.log("updateRatesToGroupCurrencyRateTableForOther Update Query to update CONVERSIONRATE in BRANCHCURRENCYRATE Table params : " + params +  "\n recordData : " + updateRateResult , callerFileName, logFileName, null, Logger.DEBUG, groupId);
						                    }
						                    catch (Throwable t)
						                    {
						                        Logger.log("updateRatesToGroupCurrencyRateTableForOther Error in updateRatesToGroupCurrencyRateTable", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						                    }
						                }
						            }
									
								}	
							}
							else
							{
								Logger.log("updateRatesToGroupCurrencyRateTableForOther No result to found for recv currency code", callerFileName, logFileName, null, Logger.INFO, groupId);
							}

						}
						//=================================================

						}
						catch(Throwable t) {
							Logger.log("Error in rate fetch from ratesMap:", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						}
					
					} //FOR LOOP ENDS

				} else {
					Logger.log("Non AED records not found", callerFileName, logFileName, null, Logger.INFO, groupId);
				}
			
				} //ALN ELSE END
				
				/*** START - PBC Code moved by Yashashree **/

				// code block two to start posting all currencies AC-1129 AC-1150
				String accessKey = EnvProperties.getValue("PBC_ACCOUNTING_ACCESS_Key", groupId);
				String securityKey = EnvProperties.getValue("PBC_ACCOUNTING_SECURITY_Key", groupId);
				ArrayList PBCStatusRecordData = new ArrayList();
				ArrayList params = new ArrayList<>();
				ArrayList paramTypes = new ArrayList<>();

				try {

					StringBuffer selectPBCRecordStatusQry = new StringBuffer(
							"SELECT TOP 1 pbc.operation from PBCReqRespDtls pbc WHERE groupId = ? AND pbc.operation='CurrencyRateSync' AND CONVERT(DATE, pbc.createdDate ) =  CONVERT(DATE, GETDATE()) order by pbc.createdDate desc ");
					params.add(groupId);
					paramTypes.add(0);
					try {
						PBCStatusRecordData = repository.getRepositoryItems(selectPBCRecordStatusQry, params, paramTypes, groupId);
						Logger.log("\n 1660 selectPBCRecordStatusQry : " + selectPBCRecordStatusQry + "\n params : " + params + "\n PBCStatusRecordData : " + PBCStatusRecordData.size(),
								callerFileName, logFileName, null, Logger.INFO);
					} catch (Throwable t) {
						Logger.log(" \n 1664 updateRatesToGroupCurrencyRateTableForOther Error in Select Query to fatch slabId from AGENTCURRENCYRATE Table", callerFileName, logFileName, t,
								Logger.CRITICAL, groupId);
					}

					// if for todays entry count in PBC table should be execute once per day
					if (PBCStatusRecordData == null || PBCStatusRecordData.isEmpty()) {

						int providerCode = 0;
						ArrayList LicenseServiceProviderData = new ArrayList();
						params = new ArrayList<>();
						paramTypes = new ArrayList<>();

						StringBuffer selectLicenseServiceProviderQry = new StringBuffer("SELECT LisServPrdId FROM LicenseServiceProviderMaster WHERE isactive = ? ");
						params.add("Y");
						paramTypes.add(0);
						try {
							LicenseServiceProviderData = repository.getRepositoryItems(selectLicenseServiceProviderQry, params, paramTypes, groupId);
							Logger.log(
									"\n 1700 selectPBCRecordStatusQry : " + selectLicenseServiceProviderQry + "\n params : " + params + "\n PBCStatusRecordData : " + LicenseServiceProviderData.size(),
									callerFileName, logFileName, null, Logger.INFO);
						} catch (Throwable t) {
							Logger.log(" \n 1705 updateRatesToGroupCurrencyRateTableForOther Error in Select Query to fatch slabId from AGENTCURRENCYRATE Table", callerFileName, logFileName, t,
									Logger.CRITICAL, groupId);
						}

						if (LicenseServiceProviderData != null && LicenseServiceProviderData.size() > 0) {
							for (int i = 0; i < LicenseServiceProviderData.size(); i++) {
								String[] LSPtemp = (String[]) LicenseServiceProviderData.get(i);
								providerCode = Integer.parseInt((LSPtemp[0] == null || LSPtemp[0].isEmpty()) ? "0" : LSPtemp[0]);
								Logger.log("\n 1715 providerCode : " + providerCode, callerFileName, logFileName, null, Logger.INFO);

								if (providerCode > 0) {
									for (Map.Entry<String, TreasuryRateCalculationDTO> entry : ratesMap.entrySet()) {

										double usd_rate = 0.0d;
										String iso_code = entry.getKey();
										TreasuryRateCalculationDTO rate = entry.getValue();
										double usdRate = rate.getUsdRate();

										String curr = iso_code; // sendCurrencyCode;
										usd_rate = usdRate;

										String gotResponse = "";
										ArrayList<String> reqRespData = new ArrayList<>();
										reqRespData = new ArrayList<>();
										reqRespData.add("ALN"); // groupId-0
										reqRespData.add(userId); // userId-1
										reqRespData.add(""); // RGTN-2
										reqRespData.add(""); // RRN-3
										reqRespData.add(""); // EVENT-4
										reqRespData.add(""); // recvNickName-5
										reqRespData.add(""); // AGENCYID-6
										reqRespData.add("CurrencyCode:" + curr); // otherDetails1 -7

										String operation = "CurrencyRateSync";
										String rateCursor = "{\r\n" + "        \"AccessKey\":" + "\"" + accessKey + "\"" + ",\r\n" + "        \"SecurityKey\":" + "\"" + securityKey + "\"" + ",\r\n"
												+ "        \"ServiceCode\":212,\r\n" + "        \"CompCode\":" + providerCode + ",\r\n" + "        \"Reserve1\":1,\r\n"
												+ "        \"RateCursor\":[{\r\n" + "        \"CurrencyCode\":" + "\"" + curr + "\"" + ",\r\n" + "        \"Rate\":" + usd_rate + ",\r\n"
												+ "        \"Reserve2\":1\r\n" + "        }\r\n" + "        ]\r\n" + "    }";

										gotResponse = postPBCDataWithoutReqMap(rateCursor, reqRespData, operation);
										Logger.log("\n 1692 nonAED iso_code: " + iso_code + " usd_rate:" + usd_rate + " curr:" + curr + "\n gotResponse:" + gotResponse, callerFileName, logFileName,
												null, Logger.DEBUG, groupId);
									} // FOR
								} // IF providerCode > 0
							} // LicenseServiceProviderData For
						} // LicenseServiceProviderData IF
					} else { // if end of todays entry count in PBC table
						Logger.log("\n 1716 Not pushing data as records are found PBCStatusRecordData : " + PBCStatusRecordData.size(), callerFileName, logFileName, null, Logger.INFO);
					}
				} catch (Throwable t) {
					Logger.log("\n 1696 Error in rate update in postPBCDataWithoutReqMap  from ratesMap", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}
				// code block two to End posting all currencies
				/*** END - PBC Code moved by Yashashree **/
				
			} catch (Throwable t) {
				Logger.log("Error while getting non AED records", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

		} catch (Throwable t) {
			Logger.log("Error in updateRatesToGroupCurrencyRateTableForOther", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		}
	}
	
	public int updateInsertTreasurayRateMasterData(ArrayList alRate)
	{
		int res = -1;
		
		Logger.log("In updateInsertTreasurayRateMasterData() alRate :"+alRate, callerFileName, logFileName, null, Logger.DEBUG, (String)alRate.get(0));
		
		/*
				alRate.add() //0-groupid
		alRate.add() //1-sendcurrencycode
		alRate.add() //2-recvcurrencycode
		alRate.add() //3-traansfer_rate
		alRate.add() //4-usd_recvcurr_transfer_rate
		alRate.add() //5-cash_buy
		alRate.add() //6-cash_sell
		alRate.add() //7-createdby
		alRate.add() //8-currencyname
		alRate.add() //9-ratesource
		*/
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		
		ArrayList<String[]> result = null;
		
		String trRateMstId = "";
		
		try
		{	
			selectQry.append("SELECT trRateMstId FROM TreasuraryRateMaster WHERE sendCurrencyCode = ? AND recvCurrencyCode =  ? ");	 	
			
			params.add((String)alRate.get(1)); // sendCurrencyCode
			paramTypes.add(0);
			params.add((String)alRate.get(2)); // recvCurrencyCode
			paramTypes.add(0);
						
			
			result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)alRate.get(0));
			
			if(null != result && result.size() > 0)
			{					
				String[] temp = (String [])result.get(0);
				
				trRateMstId = temp[0];				
					
			}
			
			Logger.log("In updateInsertTreasurayRateMasterData() trRateMstId :"+trRateMstId, callerFileName, logFileName, null, Logger.DEBUG, (String)alRate.get(0));
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry              = new StringBuffer();
			
			if(trRateMstId != null && !trRateMstId.equals(""))	//If record already exist then update
			{
				updQry.append("	Update TreasuraryRateMaster 							");
				updQry.append(" 	SET transfer_rate = ?,							");
				updQry.append(" 	usd_recvcurr_transfer_rate = ?,							");
				updQry.append(" 	cash_buy = ?,				");
				updQry.append(" 	cash_sell = ?,				");
				updQry.append(" 	updatedBy = ?,				");
				updQry.append(" 	updatedUlid = ?,			");
				updQry.append(" 	updatedDate = GETDATE()		");
				updQry.append(" 	WHERE trRateMstId = ?		");				
				updQry.append("	  	AND sendCurrencyCode = ?    ");
				updQry.append("	  	AND recvcurrencycode = ?   	");
				
				params.add((double)alRate.get(3));//transfer_rate
				paramTypes.add(4);
				params.add((double)alRate.get(4));//usd_recvcurr_transfer_rate
				paramTypes.add(4);
				params.add((double)alRate.get(5));//cash_buy
				paramTypes.add(4);
				params.add((double)alRate.get(6));//cash_sell
				paramTypes.add(4);
				params.add((String)alRate.get(7));//updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlid
				paramTypes.add(0);
				params.add(trRateMstId);//agencyId
				paramTypes.add(0);
				params.add((String)alRate.get(1));//sendCurrencyCode
				paramTypes.add(0);
				params.add((String)alRate.get(2));//recvcurrencycode
				paramTypes.add(0);
			}
			else { //else insert
				updQry.append("	INSERT INTO TreasuraryRateMaster (sendCurrencyCode,recvcurrencycode,recvCurrencyName,transfer_rate,usd_recvcurr_transfer_rate,cash_buy,cash_sell,rate_source,createdBy,createdUlId,createdDate) VALUES						");
				updQry.append(" (?,?,?,?,?,?,?,?,?,?,getdate())");
				
				params.add((String)alRate.get(1));//sendCurrencyCode
				paramTypes.add(0);
				params.add((String)alRate.get(2));//recvcurrencycode
				paramTypes.add(0);
				params.add((String)alRate.get(8));//currencyname
				paramTypes.add(0);
				params.add((double)alRate.get(3));//transfer_rate
				paramTypes.add(4);
				params.add((double)alRate.get(4));//usd_recvcurr_transfer_rate
				paramTypes.add(4);
				params.add((double)alRate.get(5));//cash_buy
				paramTypes.add(4);
				params.add((double)alRate.get(6));//cash_sell
				paramTypes.add(4);
				params.add((String)alRate.get(9));//ratesource
				paramTypes.add(0);
				params.add((String)alRate.get(7));//createdby
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//cretedUIid
				paramTypes.add(0);
				
			}			
			Logger.log("In updateInsertTreasurayRateMasterData() insert/update of  TreasuraryRateMaster updQry :"+updQry + " params :"+params, callerFileName, logFileName, null, Logger.DEBUG, (String)alRate.get(0));
			
			res = repository.executeQuery(updQry, params, paramTypes, (String)alRate.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("In updateInsertTreasurayRateMasterData() error in insert/update of  TreasuraryRateMaster", callerFileName, logFileName, t, Logger.CRITICAL, (String)alRate.get(0));
		}		
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return res;
	}
}
