package com.api.remitGuru.component.util;

import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.fasterxml.jackson.databind.ObjectMapper;



public class ExChangeRateDeamon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	String url = "", apiName = "", reqMethod = "POST", contentType = "application/json",
			contentLang = "Content-Language", charSet = "UTF-8", apiResponse = "", apiRequest = "", selGroupId = "OEQ",
			ipAddress = "", moduleName = "usr/", channelId = "WEB", requestId = "1452",
			sessionId = "5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk", user_Agent = "";
	
	Map<String, String> resMap = new HashMap<String, String>();
	Map<String, String> reqMap = new HashMap<String, String>();
	Map<String, String> apiData = new HashMap<String, String>();
	
	public ExChangeRateDeamon() {
		
		url="https://qaone.remit.in/services/";

		//ipAddress = request.getHeader("True-Client-IP") == null?(request.getRemoteAddr() == null?"":request.getRemoteAddr()):request.getHeader("True-Client-IP");
		//user_Agent = request.getHeader("User-Agent")==null?"":request.getHeader("User-Agent");

		apiData.put("groupId",selGroupId);
		apiData.put("url",url);
		apiData.put("reqMethod",reqMethod);
		apiData.put("contentType",contentType);
		apiData.put("contentLang",contentLang);
		apiData.put("charSet",charSet);
		apiData.put("User-Agent",user_Agent);
	}

	//javax.servlet.http.HttpServletResponse response;
	static String encryptionDisabled = EnvProperties.getValue("ENCRYPTION-DISABLED") == null ? "" : EnvProperties.getValue("ENCRYPTION-DISABLED");
			

	public int modifyGroupCurrencyRateMaker(ArrayList grpCtryCurrencyInfo, ArrayList listData)
	{
		ArrayList quries = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry = new StringBuffer();
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params = null;
		ArrayList<Integer> paramTypes = null;
		int insertResult = -1;
		
		try 
		{
			updQry = new StringBuffer();
			params = new ArrayList<Object>();
			paramTypes = new ArrayList<Integer>();

			updQry.append(" UPDATE GroupCurrencyRate SET			");
			updQry.append("		conversionRate			= ? ,		"); // conversionRate
			updQry.append("		updatedBy				= ? ,		"); // updatedBy
			updQry.append("	updatedDate	= GETDATE()				");
			updQry.append("	WHERE 									");
			updQry.append("		sendCurrencyCode		= ?			"); // sendCurrencyCode
			updQry.append("	AND	recvCurrencyCode		= ?			"); // recvCurrencyCode
			updQry.append("	AND	groupId					= ?			"); // groupId
			updQry.append("	AND	sendModeCode			= ?			"); // sendModeCode
			updQry.append("	AND	programCode	in('FDA','FDA_BR')		"); // programCode
			updQry.append("	AND	recordstatus = 'A'					");

			quries.add(updQry.toString());

			params.add((String) grpCtryCurrencyInfo.get(2)); // conversionRate
			paramTypes.add(0);
			params.add((String) listData.get(1)); // updatedBy
			paramTypes.add(0);
			params.add((String) grpCtryCurrencyInfo.get(0)); // sendCurrencyCode
			paramTypes.add(0);
			params.add((String) grpCtryCurrencyInfo.get(1)); // recvCurrencyCode
			paramTypes.add(0);
			params.add((String) listData.get(0)); // groupId
			paramTypes.add(0);
			params.add("CIP"); // sendModeCode
			paramTypes.add(0);
			// params.add("FDA"); //programCode
			// paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String) listData.get(0));

				Logger.log(" Update modifyGroupCurrencyRateMaker : " + insertResult, "ExChangeRateDeamon.java","ExChangeRateDeamon", null, Logger.INFO);
						

			} catch (Throwable t) {
				Logger.log("Error in modifyGroupCurrencyRate Inner", "ExChangeRateDeamon.java", "ExChangeRateDeamon", t,Logger.CRITICAL);
						
				insertResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in modifyGroupCurrencyRate Outer", "ExChangeRateDeamon.java", " ExChangeRateDeamon", t,Logger.CRITICAL);
					
			insertResult = -1;
		} finally {
			insQry = null;
			updQry = null;
			quries = null;
			params = null;
			paramTypes = null;
			paramsList = null;
			paramTypesList = null;
		}
		return insertResult;
	}

	public ArrayList getCurrencyCode(String groupId) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		ArrayList result = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT 					");
		query.append(" sendCurrencyCode ,		");// 0
		query.append(" recvCurrencyCode			");// 1
		query.append(" FROM						");
		query.append(" GroupFeeBreakUp			");
		query.append(" WHERE					");
		query.append(" groupId = ?				");

		params.add(groupId.toUpperCase());
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log(" getCurrencyCode : " + query + "\n param " + params + "\n result : " + result.size(),"ExChangeRateDeamon.java", "ExChangeRateDeamon", null, Logger.INFO);
					
		} catch (Throwable t) {
			Logger.log("Error in getCurrencyCode ", "ExChangeRateDeamon.java", "ExChangeRateDeamon", t,Logger.CRITICAL);
					
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}

	public void getExChangeRateDeamonDetails() 
	{

		String recvCountryName = "", recvCountryCode = "", recvCurrencyCode = "", sendCurrCode = "", recvCurrCode = "";

		ArrayList currCodeData = new ArrayList();
		int updateRateResult = -1;
		ArrayList listData = new ArrayList();
		ArrayList selectedCorridor = new ArrayList();

		try
		{
			currCodeData = getCurrencyCode("OEQ");
		} 
		catch (Throwable t) {
			
			Logger.log(" ERROR in calling getCurrencyCode : " + t, "ExChangeRateDeamon.java", "ExChangeRateDeamon", t,Logger.CRITICAL);
					
		}

		Logger.log("currCodeData :: " + currCodeData.size(), "ExChangeRateDeamon.java", "ExChangeRateDeamon", null,Logger.INFO);
				

		if (currCodeData != null && currCodeData.size() > 0) {
			for (int x = 0; x < currCodeData.size(); x++) {
				String[] temp = (String[]) currCodeData.get(x);

				sendCurrCode = temp[0] == null ? "" : temp[0];
				recvCurrCode = temp[1] == null ? "" : temp[1];

				try {
					resMap = new HashMap<String, String>();
					reqMap = new HashMap<String, String>();
					apiName = "getExRates";
					apiResponse = "";
					apiRequest = "";
					moduleName = "equitas/";

					reqMap.put("requestId", requestId);
					reqMap.put("requestType", "GETEXRATES");
					reqMap.put("channelId", channelId);
					reqMap.put("clientId", (selGroupId == null ? "OEQ" : selGroupId));
					reqMap.put("groupId", (selGroupId == null ? "OEQ" : selGroupId));
					reqMap.put("sessionId", sessionId);
					reqMap.put("ipAddress", ipAddress);
					reqMap.put("sendCurrCode", sendCurrCode);
					reqMap.put("recvCurrCode", recvCurrCode);

					apiRequest = createJsonRequest(reqMap, apiName);

					if (!"".equals(apiRequest)) {
						apiResponse = callApi(apiData, apiName, apiRequest, moduleName, "");

						Logger.log(" apiRequest  :: " + apiRequest + "\n apiResponse  : " + apiResponse,
								"ExChangeRateDeamon.java", "ExChangeRateDeamon", null, Logger.INFO);

						if (!"".equals(apiResponse)) {
							try {
								resMap = convertJsonToMap(apiResponse, apiName);

								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

								ArrayList ReqData = new ArrayList();
								ReqData.add(apiResponse);

								Map responseHm = trjsonp.readJSONRequestData(ReqData);

								Logger.log("  ResponseHm :: " + responseHm, "ExChangeRateDeamon.java",
										"ExChangeRateDeamon", null, Logger.INFO);

								/* **************** PARSE APIRESPONSE **************** */

								org.json.JSONObject jsonProductObject = new org.json.JSONObject(apiResponse.trim());

								if (jsonProductObject.get("responseData") != null) {

									JSONArray responseDataArray = jsonProductObject.getJSONArray("responseData");

									if (responseDataArray.length() > 0) {

										org.json.JSONObject responseData = responseDataArray.getJSONObject(0);

										Logger.log("responseDataArrayresponseData : " + responseData,"ExChangeRateDeamon.java", "ExChangeRateDeamon", null, Logger.INFO);
												

										// JSONArray ratesArray = responseData.getJSONArray("currencyPair");
										String currencyPair = responseData.getString("currencyPair");
										String midRate = responseData.getString("midRate");
										String bidRate = responseData.getString("bidRate");
										String askRate = responseData.getString("askRate");

										String recvCurr = currencyPair.substring(0, 3);
										String sendCurr = currencyPair.substring(3);

										Logger.log("ratesArray currencyPair: " + currencyPair,"ExChangeRateDeamon.java", "ExChangeRateDeamon", null, Logger.INFO);
												

										// org.json.JSONArray ratesArray = new
										// org.json.JSONArray(responseData.getString("rates"));

										listData = new ArrayList();
										selectedCorridor = new ArrayList();

										listData.add("OEQ"); // 0 groupId
										listData.add("SYSTEM"); // 1 updatedBy

										selectedCorridor.add(sendCurr); // 0 sendCurrencyCode
										selectedCorridor.add(recvCurr); // 1 recvCurrencyCode
										selectedCorridor.add(midRate); // 2 conversionRate

										try {
											updateRateResult = modifyGroupCurrencyRateMaker(selectedCorridor, listData);

											Logger.log("updateRateResult :: " + updateRateResult,"ExChangeRateDeamon.java", "ExChangeRateDeamon", null, Logger.INFO);
													

										} catch (Throwable e) {
											Logger.log("Error in modifyGroupCurrencyRateMaker","ExChangeRateDeamon.java", "ExChangeRateDeamon", e,Logger.CRITICAL);
													
										}
									}

								}

							} catch (Throwable t) {
								Logger.log(" ERROR in calling convertJsonToMap : " + t, "ExChangeRateDeamon.java","ExChangeRateDeamon", t, Logger.CRITICAL);
										
							}
						} else {
							Logger.log(" EMPTY RESPONSE FOUND ", "ExChangeRateDeamon.java", "ExChangeRateDeamon", null,Logger.INFO);
									
						}
					} else {
						Logger.log(" Request not generated for : " + apiName, "ExChangeRateDeamon.java","ExChangeRateDeamon", null, Logger.INFO);
								
					}
				} catch (Throwable t) {
					Logger.log("Error in timer  outer : ", "ExChangeRateDeamon.java", "ExChangeRateDeamon", t,Logger.CRITICAL);
							
				}
			}
		} else {
			Logger.log(" NO currency Code found ", "ExChangeRateDeamon.java", "ExChangeRateDeamon", null, Logger.INFO);
		}
	}

	// Common API Call

	public String RequiredString(String AlphaNumericString, int n) {
		StringBuilder s = null;

		try {
			s = new StringBuilder(n);
			int y;
			for (y = 0; y < n; y++) {
				int index = (int) (AlphaNumericString.length() * new SecureRandom().nextInt());
				s.append(AlphaNumericString.charAt(index));
			}
		} catch (Throwable t) {
			Logger.log("ERROR: in calling RequiredString ", "ExChangeRateDeamon.java", "ExChangeRateDeamon", t,Logger.CRITICAL);
					
		}

		return s.toString();
	}

	public String aesDecrypt(String encBody, String key, String iv) {

		SymmetricEncryptionDecryption aes = new SymmetricEncryptionDecryption();
		try {
			return aes.decrypt(encBody.getBytes(StandardCharsets.UTF_8), key.getBytes(), iv.getBytes());
		} catch (Throwable t) {
			Logger.log("Error in aesDecrypt :", "ExChangeRateDeamon.java", "ExChangeRateDeamon", t, Logger.CRITICAL);
			return "Error decrypting body";
		}
	}

	public String aesEcrypt(String encBody, String key, String iv) {

		SymmetricEncryptionDecryption aes = new SymmetricEncryptionDecryption();
		try {
			return aes.encrypt(encBody.getBytes(StandardCharsets.UTF_8), key.getBytes(), iv.getBytes());
		} catch (Throwable t) {
			Logger.log("Error in aesEcrypt : ", "ExChangeRateDeamon.java", "ExChangeRateDeamon", t, Logger.CRITICAL);
			return "Error encrypting body";
		}
	}

	public String rsaEncrypt(String identifier) {
		AsymmetricEncryptionDecryption rsa = new AsymmetricEncryptionDecryption();

		try {
			return rsa.encrypt(identifier);
		} catch (Throwable t) {
			Logger.log("Error in rsaEncrypt : ", "ExChangeRateDeamon.java", "ExChangeRateDeamon", t, Logger.CRITICAL);
			return "Error rsaEncrypt body";
		}
	}

	public String createJsonRequest(Map<String, String> map, String apiName) {
		JSONObject requestBody = new JSONObject();

		Iterator<Entry<String, String>> it = map.entrySet().iterator();
		try {
			while (it.hasNext()) {
				Map.Entry<String, String> pair = (Map.Entry<String, String>) it.next();

				requestBody.put(pair.getKey(), pair.getValue());
			}
		} catch (Throwable t) {
			Logger.log("Error in creating json Iterator : ", "ExChangeRateDeamon.java", apiName + "_API", t,Logger.CRITICAL);
					
		}
		
		/*String req = "";
		APIAuditManager apiAuditManager = new APIAuditManager();
		try {			
			req = requestBody.toString();
			
			if (req != null && req.contains("password")) {
				req = apiAuditManager.getStringWithMaskedPassValue("RG", req.toString());
			}
		}catch(Exception e) {
			Logger.log("error in writeValueAsString trhDataObj :" + req + "requestedGroupId :"+ "RG", "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", null, Logger.INFO);
		}
		
		Logger.log("created JSON request for : " + apiName + "\n JsonRequest : " + req,"ExChangeRateDeamon.java", apiName + "_API", null, Logger.INFO);*/
				
		return requestBody.toString();
	}

	public Map convertJsonToMap(String jsonStr, String apiName)
	{
		try
		{
			ObjectMapper mapper = new ObjectMapper();
			Map<String, String> map = mapper.readValue(jsonStr, Map.class);
			
			return map;
		}
		catch(Throwable t)
		{
			Logger.log(" ERROR in convertJsonToMap for api : " + apiName, "ExChangeRateDeamon.java", apiName+"_API", t, Logger.CRITICAL);
			return null;
		}
		
		
	}
	
	public String callApi(Map<String, String> apiData, String apiName, String apiRequest, String moduleName, String authToken)
	{
		String apiResponse = "";
		
		try
		{
			TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
				@Override
				public java.security.cert.X509Certificate[] getAcceptedIssuers() {
					return null;
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
				}
			} };

			SSLContext sc = SSLContext.getInstance("SSL");

			sc.init(null, trustAllCerts, new java.security.SecureRandom());

			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

			
			  // Create all-trusting host name verifier 
			
			HostnameVerifier allHostsValid = new HostnameVerifier() {
				public boolean verify(String hostname, SSLSession session) {
					return true;
				}
			};

			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);

		try {
		
		String key = "", iv = "", encBody = "";
		
		if("FALSE".equalsIgnoreCase(encryptionDisabled))
		{
			key = RequiredString("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz1234567890", 16);
			iv = RequiredString("1234567890", 16);
		
			if (null != apiRequest && !"".equals(apiRequest)) {
				String encryptedKey = rsaEncrypt(iv + key);
		
				if (null != encryptedKey) {
					encBody = aesEcrypt(apiRequest, key, iv);
				}
		
				encBody = "{" + "  \"body\": \"" + encBody + "\"," + "  \"identifier\": \"" + encryptedKey + "\"" + "}";
			}
		
			if (!"".equals(encBody))
				apiRequest = encBody;
		
			Logger.log("encrypted JSON request for : " + apiRequest + "\n encBody : " + encBody, "ExChangeRateDeamon.java",
					apiName + "_API", null, Logger.INFO);
		}
		
		APIHandler api = new APIHandler((apiData.get("groupId") == null ? "IFR" : apiData.get("groupId")), apiName);
		
		api.setApiUrl((apiData.get("url")==null?"":apiData.get("url"))+moduleName+apiName);api.setRequestBody(apiRequest);
		
		HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
		
		reqPropertyMap.put("Content-Type",apiData.get("contentType")==null?"application/json":apiData.get("contentType"));reqPropertyMap.put("Content-Language",apiData.get("contentLang")==null?"en-US":apiData.get("contentLang"));reqPropertyMap.put("Charset",apiData.get("charSet")==null?"UTF-8":apiData.get("charSet"));reqPropertyMap.put("User-Agent",apiData.get("User-Agent")==null?"":apiData.get("User-Agent"));
		
		if(!"".equals(apiData.get("apiKey")==null?"":apiData.get("apiKey")))reqPropertyMap.put("apiKey",apiData.get("apiKey")==null?"":apiData.get("apiKey"));
		
		if(!"".equals(authToken))reqPropertyMap.put("Authorization","AuthToken "+authToken);
		
		api.setReqPropertyMap(reqPropertyMap);
		
		api.setReqMethod(apiData.get("reqMethod")==null?"POST":apiData.get("reqMethod"));
		
		apiResponse=api.executeApiDirect();
		
			if("FALSE".equalsIgnoreCase(encryptionDisabled))
			{
				if (null != apiResponse) 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
			
					ArrayList<String> reqData = new ArrayList<String>();
			
					reqData.add(apiResponse);
			
					Map<String, String> resultHM = trjsonp.readJSONRequestData(reqData);
			
					apiResponse = resultHM.get("body") == null ? "" : resultHM.get("body");
					apiResponse = new String(aesDecrypt(apiResponse, key, iv).getBytes(), "UTF-8");
				}
			}
		
		Logger.log(apiName+" url : "+((apiData.get("url")==null?"":apiData.get("url"))+moduleName+apiName)+"\n apiResponse : "+apiResponse+"\n authToken : "+authToken+"\n getGroupId : "+api.getGroupId()+"\n getReadTimeOut : "+api.getReadTimeOut()+"\n getConnectionTimeOut : "+api.getConnectionTimeOut(),"ExChangeRateDeamon.java",apiName+"_API",null,Logger.INFO,"OEQ");
		}
		catch(Throwable ex)
		{
			Logger.log("ERROR: in callApi outer for api : " + apiName, "ExChangeRateDeamon.java", apiName + "_API", ex,Logger.CRITICAL);
					
		}
	}
	catch(Throwable t)
	{
			Logger.log("ERROR: in callApi outer catch for api : " + apiName, "ExChangeRateDeamon.java", apiName+"_API", t, Logger.CRITICAL);
	}

	return apiResponse;
}

 
}

