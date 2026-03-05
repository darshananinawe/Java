package com.api.remitGuru.component.util;

import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.Date;
import org.json.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.nio.charset.StandardCharsets;





public class EficyentDisbPartnerAPIIntegration {

	String callerFileName = "EficyentDisbPartnerAPIIntegration.java";
	String logFileName = "EficyentDisbPartnerAPIIntegration";

	DisbursementPartnerAuthorization disbPartAuth = new DisbursementPartnerAuthorization();
	com.api.remitGuru.component.util.DisbursementPartnerProcessingDaemon disbProcDae = new com.api.remitGuru.component.util.DisbursementPartnerProcessingDaemon();
	DisbursementPartnerAPIIntegration disbPartApiIntg = new DisbursementPartnerAPIIntegration();

	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
	LocalDateTime now = LocalDateTime.now();
	String requestDate = dtf.format(now);

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public ArrayList<String> eficyentQuotesStoreAPI(ArrayList<String> requestData) {

		ArrayList<String> commitRespDataList = new ArrayList<>();
		ArrayList<String> reqValueList = new ArrayList<>();
		ArrayList<String> authToken = new ArrayList<>();

		String apiRespMsg = "", responseCode = "", responseStatus = "", message = "";
		String transferId = "", ltnNumber = "", responseDataInfo = "", recipientType = "";
		String sendingAmount = "", recevingAmount = "", totalAmount = "", fixRate = "", uniqueId = "";

		String apiName = "EFICYENT_QUOTES_STORE_NEW_API";
		String methodName = "eficyentQuotesStoreAPI";
		String apiStatus = "F";

		// Extract request data
		String groupId = requestData.get(0) == null ? "" : requestData.get(0); // 0 - groupId
		String userId = "-7";
		String amount = requestData.get(2) == null ? "" : requestData.get(2); // amount
		String recipientCountry = requestData.get(4) == null ? "" : requestData.get(4); // recipient_country
		String receivingCurrency = requestData.get(5) == null ? "" : requestData.get(5); // receiving_currency
		String bankAccountId = ""; // bank_account_id
		String quoteType = ""; // quote_type

		Logger.log("requestData : " + requestData + "\n quoteType: " + quoteType + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		int insertResult = -1;
		// String res = "";
		Logger.log("requestData : " + requestData + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		Logger.log("api.getIntgCallFlag() : " + api.getIntgCallFlag() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("POST");

			api.setPostQueryParamFlag(false);

			HashMap<String, String> propMap = new HashMap<String, String>();

			String readTimeOut = "", connectionTimeOut = "", errorCode = "";
			String responseId = "", timestamp = "", errorDescription = "", customerdetails = "", id = "", order = "";
			String parseCustNo = "", status = "", passportNo = "", passportExpiry = "", custDob = "";
			String accessTokenVal = "", saltkey = "", apikey = "", recipentTypeIndividual = "", recipentTypeBusiness = "";
			String saltKey = "", privateKeyPem = "", merchantId = "", apiKey = "";
			try {
				propMap = disbPartApiIntg.getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {

				Logger.log("Error in getApiPropDetails for groupId=" + groupId + ", apiName=" + apiName  + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO,
						groupId);

			}

			if (null != propMap && propMap.size() > 0) {
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				recipentTypeIndividual = propMap.get("recipentTypeIndividual") == null ? "" : propMap.get("recipentTypeIndividual");
				recipentTypeBusiness = propMap.get("recipentTypeBusiness") == null ? "" : propMap.get("recipentTypeBusiness");
				
				bankAccountId = propMap.get("bank_account_id") == null ? "" : propMap.get("bank_account_id"); // bank_account_id
				quoteType = propMap.get("quote_type") == null ? "" : propMap.get("quote_type"); // quote_type

				 saltKey = propMap.get("saltKey") == null ? "" : propMap.get("saltKey");
				 privateKeyPem = propMap.get("privateKeyPem") == null ? "" :propMap.get("privateKeyPem");
				 merchantId = propMap.get("merchantId") == null ? "" : propMap.get("merchantId");
				 apiKey = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");

			} else {
				Logger.log("PropMap Data Not Found : " + propMap + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}
			Logger.log("PropMap Data  Found : " + propMap + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// recipient_type-55. recvCustomerType
			recipientType = requestData.get(6) == null ? "" : requestData.get(6); // recipient_type

			if (recipientType.equalsIgnoreCase("Individual")) {
				recipientType = recipentTypeIndividual;// "1"
			} else if (recipientType.equalsIgnoreCase("Corporate")) {
				recipientType = recipentTypeBusiness;// "2"
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "100000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "100000" : readTimeOut));

			// generate Auth Token
			try {
				authToken = refreshAuthToken(groupId);
				accessTokenVal = authToken.get(0) == null ? "" : authToken.get(0);
			} catch (Throwable t) {

				Logger.log("4003 Error getting authToken () : " + authToken + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}
			Logger.log("Successfully got authToken:: " + authToken + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// generate signature
			// Request data in json form
			Map<String, String> bodyMap = new LinkedHashMap<>();
			bodyMap.put("amount", amount);
			bodyMap.put("recipient_type", recipientType);
			bodyMap.put("recipient_country", recipientCountry);
			bodyMap.put("receiving_currency", receivingCurrency);
			bodyMap.put("bank_account_id", bankAccountId);
			bodyMap.put("quote_type", quoteType);
			StringBuilder jsonBuilder = new StringBuilder("{");
			for (Map.Entry<String, String> entry : bodyMap.entrySet()) {
				jsonBuilder.append("\"").append(entry.getKey()).append("\":\"").append(entry.getValue()).append("\",");
			}
			// remove last comma
			jsonBuilder.setLength(jsonBuilder.length() - 1);
			jsonBuilder.append("}");
			String bodyJson = jsonBuilder.toString();

			// timestamp
			String timeStamp = String.valueOf(Instant.now().getEpochSecond());

			String signatureBase64 = rsaSignature(api.getApiUrl(), bodyJson, timeStamp, saltKey, privateKeyPem, apiName, methodName, groupId);

			Logger.log("Successfully got signatureBase64:: " + signatureBase64 + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// RequestProperty means header contains
			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();

			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Connection", "keep-alive");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
			reqPropertyMap.put("Authorization", "Bearer " + accessTokenVal);
			reqPropertyMap.put("X-Merchant-Id", merchantId);
			reqPropertyMap.put("X-Api-Key", apiKey);
			reqPropertyMap.put("X-Api-Signature", signatureBase64);

			reqPropertyMap.put("X-Api-Timestamp", timeStamp);

			api.setReqPropertyMap(reqPropertyMap);

			// Set request data - requestBody

			reqValueList.add(amount);
			reqValueList.add(recipientType);
			reqValueList.add(recipientCountry);
			reqValueList.add(receivingCurrency);
			reqValueList.add(bankAccountId);
			reqValueList.add(quoteType);

			Logger.log("reqValueList : " + reqValueList + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setReqValueList(reqValueList);

			api.setRequestBodyData();

			Logger.log("getURl() : " + api.getApiUrl() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			Logger.log("getRequestBody() : " + api.getRequestBody() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			Logger.log("getIntegrationDetails() : " + api.toString() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// Execute API call
			StringBuffer sb_apiResp = new StringBuffer();

			Logger.log("api.getStopFlag() : " + api.getStopFlag() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			if ("N".equals(api.getStopFlag())) {
				sb_apiResp = api.executeApiDetails();
			} else {
				Logger.log("API stopped : " + api.toString() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			Logger.log("\n 1078 EFICYENT_QUOTES_STORE_NEW_API:: executeApi response : " + sb_apiResp + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// Parse response
			if (sb_apiResp != null && !"".equals(sb_apiResp.toString())) {
				try {
					JSONObject parsedResponse = new JSONObject(sb_apiResp.toString());

					// Get the nested "responseStatus" as a JSONObject
					apiRespMsg = parsedResponse.optString("success");
					message = parsedResponse.optString("message");

					responseCode = parsedResponse.optString("code");

					if ("true".equals(apiRespMsg)) {
						apiRespMsg = "Success";
						apiStatus = "S";

						// Get the nested "Response" as a JSONObject
						JSONObject responseObj = parsedResponse.optJSONObject("data");
						if (responseObj != null) {
							// Get "PaySvcRs" as a JSONObject
							JSONObject quote = responseObj.optJSONObject("quote");
							if (quote != null) {
								uniqueId = quote.optString("unique_id");
								sendingAmount = quote.optString("sending_amount");
								recevingAmount = quote.optString("receiving_amount");
								totalAmount = quote.optString("total_amount");
								fixRate = quote.optString("fx_rate");

							}
						}

					} else {
						apiRespMsg = "FAIL";
						apiStatus = "F";

					}

					Logger.log("Error in parsing : " + apiRespMsg + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

				} catch (Exception e) {

					Logger.log("Error in parsing : " + apiRespMsg + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
					apiRespMsg = "FAIL";
					apiStatus = "F";
					responseCode = "909090";
				}
			} else {
				apiStatus = "E";
				apiRespMsg = "FAIL";
				if ("E".equals(api.getResponseType())) {
					apiStatus = "E";
					responseCode = "909090";
					apiRespMsg = api.getErrorDesc();
				}

				Logger.log("Error in parsing : " + apiRespMsg + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}
		} else {
			Logger.log("Integration is stopped due to issues : " + api.toString() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		}
		commitRespDataList.add(apiStatus);// 0
		commitRespDataList.add(apiRespMsg);// 1
		commitRespDataList.add(responseCode);// 2
		commitRespDataList.add(message);// 3
		commitRespDataList.add(uniqueId);// 4
		commitRespDataList.add(sendingAmount);// 5
		commitRespDataList.add(recevingAmount);// 6
		commitRespDataList.add(totalAmount);// 7
		commitRespDataList.add(fixRate);// 8
		commitRespDataList.add("" + insertResult);// 9 txnDisbPartReqId

		Logger.log("commitRespDataList : " + commitRespDataList, callerFileName, logFileName, null, Logger.INFO, groupId);
		return commitRespDataList;
	}

	public ArrayList<String> eficyentCreateDepositAPI(ArrayList<String> requestData) {

		ArrayList<String> commitRespDataList = new ArrayList<>();
		ArrayList<String> reqValueList = new ArrayList<>();
		ArrayList<String> resultDataList = new ArrayList<>();

		ArrayList<String> authToken = new ArrayList<>();

		String apiRespMsg = "", responseCode = "", responseStatus = "", message = "";
		String transferId = "", ltnNumber = "", responseDataInfo = "", recipientType = "";

		String apiName = "EFICYENT_CREATE_DEPOSIT_API";
		String methodName = "eficyentCreateDepositAPI";
		String apiStatus = "F";

		// Extract request data
		String groupId = requestData.get(0) == null ? "" : requestData.get(0); // 0 - groupId
		String userId = "-7";

		String amount = requestData.get(59) == null ? "" : requestData.get(59); // amount
		String clientReferenceId = requestData.get(64) == null ? "" : requestData.get(64); // sender userid 

		Logger.log("requestData : " + requestData + "\n clientReferenceId: " + clientReferenceId + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		int insertResult = -1;
		// String res = "";
		Logger.log("requestData : " + requestData + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		Logger.log("api.getIntgCallFlag() : " + api.getIntgCallFlag() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("POST");

			api.setPostQueryParamFlag(false);

			HashMap<String, String> propMap = new HashMap<String, String>();

			String readTimeOut = "", connectionTimeOut = "", errorCode = "";
			String responseId = "", timestamp = "", errorDescription = "", customerdetails = "", id = "", order = "";
			String parseCustNo = "", status = "", passportNo = "", passportExpiry = "", custDob = "";
			String accessTokenVal = "", saltkey = "", apikey = "", recipentTypeIndividual = "", recipentTypeBusiness = "";
			String saltKey = "", privateKeyPem = "", merchantId = "", apiKey = "",bankAccountId="";
			try {
				propMap = disbPartApiIntg.getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {

				Logger.log("Error in getApiPropDetails for groupId=" + groupId + ", apiName=" + apiName + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			if (null != propMap && propMap.size() > 0) {
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				
				 bankAccountId = propMap.get("bankAccountId") == null ? "" : propMap.get("bankAccountId");

				 saltKey = propMap.get("saltKey") == null ? "" : propMap.get("saltKey");
				privateKeyPem = propMap.get("privateKeyPem") == null ? "" : propMap.get("privateKeyPem");
				merchantId = propMap.get("merchantId") == null ? "" :propMap.get("merchantId");
				 apiKey = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");

			} else {
				Logger.log("PropMap Data Not Found : " + propMap + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}
			Logger.log("PropMap Data  Found : " + propMap + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "100000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "100000" : readTimeOut));

			// generate Auth Token
			try {
				authToken = refreshAuthToken(groupId);
				accessTokenVal = authToken.get(0) == null ? "" : authToken.get(0);
			} catch (Throwable t) {

				Logger.log("4003 Error getting authToken () : " + authToken + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			Logger.log("Successfully got authToken:: " + authToken + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			String urlPath = extractUrlPath(api.getApiUrl());

			Map<String, String> bodyMap = new LinkedHashMap<>();
			bodyMap.put("bank_account_id", bankAccountId);
			bodyMap.put("amount", amount);
			bodyMap.put("client_reference_id", clientReferenceId);

			StringBuilder jsonBuilder = new StringBuilder("{");

			for (Map.Entry<String, String> entry : bodyMap.entrySet()) {
				jsonBuilder.append("\"").append(entry.getKey()).append("\":\"").append(entry.getValue()).append("\",");
			}

			// remove last comma
			jsonBuilder.setLength(jsonBuilder.length() - 1);
			jsonBuilder.append("}");

			String bodyJson = jsonBuilder.toString();

			timestamp = String.valueOf(Instant.now().getEpochSecond());

			String plainText = urlPath + bodyJson + timestamp + saltKey;
			String hmacHex = "", signatureBase64 = "";
			try {
				// Step 1: HMAC
				hmacHex = hmacSha256Hex(plainText, saltKey);
			} catch (Exception e) {

				Logger.log("Error in hmacHex : " + hmacHex + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			try {
				// Step 2: RSA Signature
				signatureBase64 = rsaSignBase64(hmacHex, privateKeyPem);
			} catch (Exception e) {

				Logger.log("Error in signatureBase64 : " + signatureBase64 + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}
			Logger.log("X-Api-Timestamp: " + timestamp + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("PlainText: " + plainText + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("HMAC: " + hmacHex + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("bodyJson: " + bodyJson + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("Successfully got signatureBase64:: " + signatureBase64 + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// RequestProperty means header contains
			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();

			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Connection", "keep-alive");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
			reqPropertyMap.put("Authorization", "Bearer " + accessTokenVal);
			reqPropertyMap.put("X-Merchant-Id", merchantId);
			reqPropertyMap.put("X-Api-Key", apiKey);
			reqPropertyMap.put("X-Api-Signature", signatureBase64);

			reqPropertyMap.put("X-Api-Timestamp", timestamp);

			api.setReqPropertyMap(reqPropertyMap);

			// Set request data - requestBody

			reqValueList.add(bankAccountId);
			reqValueList.add(amount);
			reqValueList.add(clientReferenceId);

			Logger.log("reqValueList : " + reqValueList + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setReqValueList(reqValueList);

			api.setRequestBodyData();

			Logger.log("getURl() : " + api.getApiUrl() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			Logger.log("getRequestBody() : " + api.getRequestBody() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			Logger.log("getIntegrationDetails() : " + api.toString() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			
			// Execute API call
			StringBuffer sb_apiResp = new StringBuffer();

			Logger.log("api.getStopFlag() : " + api.getStopFlag() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			if ("N".equals(api.getStopFlag())) {
				sb_apiResp = api.executeApiDetails();
			} else {
				Logger.log("API stopped : " + api.toString() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			Logger.log("\n 1078 EFICYENT_CREATE_DEPOSIT_API:: executeApi response : " + sb_apiResp + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// Parse response
			if (sb_apiResp != null && !"".equals(sb_apiResp.toString())) {
				try {
					JSONObject parsedResponse = new JSONObject(sb_apiResp.toString());

					// Get the nested "responseStatus" as a JSONObject
					apiRespMsg = parsedResponse.optString("success");
					message = parsedResponse.optString("message");

					responseCode = parsedResponse.optString("code");

					if ("true".equals(apiRespMsg)) {
						apiRespMsg = "Success";
						apiStatus = "S";
						responseCode = "200";

					} else {
						apiRespMsg = "FAIL";
						apiStatus = "F";

					}

					Logger.log("Error in parsing : " + apiRespMsg + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

				} catch (Exception e) {

					Logger.log("Error in parsing : " + apiRespMsg + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
					apiRespMsg = "FAIL";
					apiStatus = "F";
					responseCode = "909090";
				}
			} else {
				apiStatus = "E";
				apiRespMsg = "FAIL";
				if ("E".equals(api.getResponseType())) {
					apiStatus = "E";
					responseCode = "909090";
					apiRespMsg = api.getErrorDesc();
				}

				Logger.log("Error in parsing : " + apiRespMsg + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}
		} else {
			Logger.log("Integration is stopped due to issues : " + api.toString() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		}
		commitRespDataList.add(apiStatus);// 0
		commitRespDataList.add(apiRespMsg);// 1
		commitRespDataList.add(responseCode);// 2
		commitRespDataList.add(responseCode);// 3
		commitRespDataList.add(message);// 4
		commitRespDataList.add("" + insertResult);// 5 txnDisbPartReqId

		Logger.log("commitRespDataList : " + commitRespDataList, callerFileName, logFileName, null, Logger.INFO, groupId);
		if ("200".equals(responseCode)) {
			resultDataList = eficyentOneStepAPI(requestData);
			if ("E".equals(resultDataList.get(0))) {
				return resultDataList;

			}
			Logger.log("resultList : " + resultDataList, callerFileName, logFileName, null, Logger.INFO,
					groupId);
			return resultDataList;

		}
		
		return commitRespDataList;

	}

	public ArrayList<String> eficyentOneStepAPI(ArrayList<String> requestData) {

		ArrayList<String> commitRespDataList = new ArrayList<>();
		ArrayList<String> reqValueList = new ArrayList<>();
		ArrayList<String> authToken = new ArrayList<>();

		String apiRespMsg = "", responseCode = "", responseStatus = "", message = "";
		String transferId = "", ltnNumber = "", responseDataInfo = "", recvType = "", senderType = "",uniqueId="";

		String apiName = "EFICYENT_ONE_STEP_API";
		String methodName = "eficyentOneStepAPI";
		String apiStatus = "F";

		// Extract request data
		String groupId = requestData.get(0) == null ? "" : requestData.get(0); // 0 - groupId
		String userId = "-7";
        String txnQuoteid = requestData.get(2) == null ? "" : requestData.get(2); // amount
		String txnRemarks = requestData.get(3) == null ? "NA" : requestData.get(3); // recipient_country

		String recvFName = requestData.get(4) == null ? "" : requestData.get(4); // receiving_currency
		String recvMName = requestData.get(5) == null ? "" : requestData.get(5); // receiving_currency
		String recvLName = requestData.get(6) == null ? "" : requestData.get(6); // receiving_currency
		
		String recvBusinessName = (!"".equals(recvFName) ?  recvFName : "") + (!"".equals(recvMName) ?  " "+recvMName : "") + (!"".equals(recvLName) ?  " "+recvLName : "");
        
		String recvEmail = requestData.get(7) == null ? "" : requestData.get(7); // bank_account_id
		String recvMobileCountryCode = requestData.get(8) == null ? "" : requestData.get(8); // quote_type
		String recvMobile = requestData.get(9) == null ? "" : requestData.get(9);
		String recvAddress1 = requestData.get(10) == null ? "" : requestData.get(10);
		String recvAddress2 = requestData.get(11) == null ? "" : requestData.get(11);
		String recvCountry = requestData.get(12) == null ? "" : requestData.get(12);
		String recvState = requestData.get(13) == null ? "" : requestData.get(13);
		String recvPostalCode = requestData.get(14) == null ? "" : requestData.get(14);
		String recvCity = requestData.get(15) == null ? "" : requestData.get(15);
		String recvAccountName = requestData.get(16) == null ? "" : requestData.get(16);
		String recvAccountType = requestData.get(17) == null ? "" : requestData.get(17);
		String recvAccountNumber = requestData.get(18) == null ? "" : requestData.get(18);
		String recvCode = requestData.get(19) == null ? "" : requestData.get(19);
		String recvServiceBank = requestData.get(20) == null ? "" : requestData.get(20);
		String recvPurposeOfTxn = requestData.get(21) == null ? "" : requestData.get(21);
		String country = requestData.get(12) == null ? "" : requestData.get(12);
		String recvCurrency = requestData.get(23) == null ? "" : requestData.get(23);

		String senderFName = requestData.get(24) == null ? "" : requestData.get(24);
		String senderMName = requestData.get(25) == null ? "" : requestData.get(25);
		String senderLName = requestData.get(26) == null ? "" : requestData.get(26);							
		String senderBusinessName = requestData.get(27) == null ? "" : requestData.get(27);
		String senderEmail = requestData.get(28) == null ? "" : requestData.get(28);
		String senderMobileCountryCode = requestData.get(29) == null ? "" : requestData.get(29);
		String senderMobile = requestData.get(30) == null ? "" : requestData.get(30);
		String senderAdress = requestData.get(31) == null ? "" : requestData.get(31);
		String senderCountry = requestData.get(32) == null ? "" : requestData.get(32);
		String sendernationality = requestData.get(33) == null ? "" : requestData.get(33);

		//String senderState = requestData.get(34) == null ? "" : requestData.get(34);
		String senderState = requestData.get(34) == null ? "" : requestData.get(34);

		String senderCity = requestData.get(35) == null ? "" : requestData.get(35);
		String senderPostalCode = requestData.get(36) == null ? "" : requestData.get(36);
		String senderSourceOfFund = requestData.get(37) == null ? "" : requestData.get(37);
		String senderIdType = requestData.get(38) == null ? "" : requestData.get(38);
		String senderIdNumber = requestData.get(39) == null ? "" : requestData.get(39);
		String clientReferenceId = requestData.get(40) == null ? "" : requestData.get(40);

		String ownerFName = requestData.get(41) == null ? "" : requestData.get(41);
		String ownerLName = requestData.get(42) == null ? "" : requestData.get(42);
        String ownerIdType = requestData.get(43) == null ? "" : requestData.get(43);
		String ownerIdNumber = requestData.get(44) == null ? "" : requestData.get(44);
		
		String ownerEmail = requestData.get(45) == null ? "" : requestData.get(45);
		String ownerMobileCountryCode = requestData.get(46) == null ? "" : requestData.get(46);
		String ownerMobile = requestData.get(47) == null ? "" : requestData.get(47);
		String ownerAddress1 = requestData.get(48) == null ? "" : requestData.get(48);
		String ownerAddress2 = requestData.get(49) == null ? "" : requestData.get(49);
		String ownerCountry = requestData.get(50) == null ? "" : requestData.get(50);
		String ownernationality = requestData.get(51) == null ? "" : requestData.get(51);
		String ownerState = requestData.get(52) == null ? "" : requestData.get(52);
		String ownerCity = requestData.get(53) == null ? "" : requestData.get(53);
		String ownerPostalCode = requestData.get(54) == null ? "" : requestData.get(54);

		String documentType = requestData.get(55) == null ? "" : requestData.get(55);
		String filePath = requestData.get(56) == null ? "" : requestData.get(56);
		//String documentBackfile = filePath;
		String documentExpiryDate = requestData.get(58) == null ? "" : requestData.get(58);
		String senderCustomerType = requestData.get(60) == null ? "" : requestData.get(60);
		String recvBankName = requestData.get(61) == null ? "" : requestData.get(61);
		String recvCustomerType = requestData.get(62) == null ? "" : requestData.get(62);
		String support_doc_file_path = requestData.get(63) == null ? "" : requestData.get(63);
		
		

		Logger.log("requestData : " + requestData + "\n txnQuoteid: " + txnQuoteid + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		int insertResult = -1;
		// String res = "";
		Logger.log("requestData : " + requestData + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		Logger.log("api.getIntgCallFlag() : " + api.getIntgCallFlag() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("POST");

			api.setPostQueryParamFlag(false);

			HashMap<String, String> propMap = new HashMap<String, String>();

			String readTimeOut = "", connectionTimeOut = "", errorCode = "";
			String responseId = "", timestamp = "", errorDescription = "", customerdetails = "", id = "", order = "";
			String parseCustNo = "", status = "", passportNo = "", passportExpiry = "", custDob = "";
			String accessTokenVal = "", saltkey = "", apikey = "";
			String saltKey = "", privateKeyPem = "", merchantId = "", apiKey = "";
			String reciverTypeIndividual = "", reciverTypeBusiness = "", senderTypeIndividual = "", senderTypeBusiness = "";
			try {
				propMap = disbPartApiIntg.getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {

				Logger.log("Error in getApiPropDetails for groupId=" + groupId + ", apiName=" + apiName + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO,
						groupId);

			}

			if (null != propMap && propMap.size() > 0) {
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");

				
				saltKey = propMap.get("saltKey") == null ? "" : propMap.get("saltKey");
				 privateKeyPem = propMap.get("privateKeyPem") == null ? "" : propMap.get("privateKeyPem");
				 merchantId = propMap.get("merchantId") == null ? "" :propMap.get("merchantId");
				 apiKey = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				 documentType = propMap.get("proof_documentType") == null ? "" : propMap.get("proof_documentType");

			} else {
				Logger.log("PropMap Data Not Found : " + propMap + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}
			Logger.log("PropMap Data  Found : " + propMap + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// ✨ Build Multipart Headers
			String boundary = "----JavaFormBoundary" + System.currentTimeMillis();
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "100000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "100000" : readTimeOut));

			// generate Auth Token
			try {
				authToken = refreshAuthToken(groupId);
				accessTokenVal = authToken.get(0) == null ? "" : authToken.get(0);
			} catch (Throwable t) {

				Logger.log("4003 Error getting authToken () : " + authToken + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}
			Logger.log("Successfully got authToken:: " + authToken + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// Set request data - requestBody

			reqValueList.add(txnQuoteid);// 0

			if("".equals(txnRemarks.trim()))
				reqValueList.add("NA");// 1
			else 
				reqValueList.add(txnRemarks);// 1

			reqValueList.add(recvFName);// 2
			reqValueList.add(recvMName);// 3
			reqValueList.add(recvLName);// 4
			
			reqValueList.add(recvEmail);// 5
			reqValueList.add(recvMobileCountryCode);// 6
			reqValueList.add(recvMobile);// 7
			reqValueList.add(recvAddress1);// 8
			reqValueList.add(recvAddress2);// 9
			reqValueList.add(recvCountry);// 10
			reqValueList.add(recvState);// 11
			reqValueList.add(recvPostalCode);// 12
			reqValueList.add(recvCity);// 13
			reqValueList.add(recvAccountName);// 14
			reqValueList.add(recvAccountType);// 15
			reqValueList.add(recvAccountNumber);// 16
			reqValueList.add(recvCode);// 17
			reqValueList.add(recvServiceBank);// 18
			reqValueList.add(recvPurposeOfTxn);// 19
			reqValueList.add(country);// 20
			reqValueList.add(recvCurrency);// 21
			
			reqValueList.add(senderFName);// 22
			reqValueList.add(senderMName);// 23
			reqValueList.add(senderLName);// 24
			
			reqValueList.add(senderBusinessName);// 25
			reqValueList.add(senderEmail);// 26
			reqValueList.add(senderMobileCountryCode);// 27
			reqValueList.add(senderMobile);// 28
			reqValueList.add(senderAdress);// 29
			reqValueList.add(senderCountry);// 30

			reqValueList.add(sendernationality);// 31
			reqValueList.add(senderState);// 32
			reqValueList.add(senderCity);// 33
			reqValueList.add(senderPostalCode);// 34
			reqValueList.add(senderSourceOfFund);// 35
			reqValueList.add(senderIdType);// 36
			reqValueList.add(senderIdNumber);// 37
			reqValueList.add(clientReferenceId);// 38
			
			reqValueList.add(ownerFName);// 39
			reqValueList.add(ownerLName);// 40
			reqValueList.add(ownerIdType);// 41
			reqValueList.add(ownerIdNumber);// 42
			reqValueList.add(ownerEmail);// 43
			reqValueList.add(ownerMobileCountryCode);// 44
			reqValueList.add(ownerMobile);// 45
			reqValueList.add(ownerAddress1);// 46

			reqValueList.add(ownerAddress2);// 47
			reqValueList.add(ownerCountry);// 48
			reqValueList.add(ownernationality);// 49
			reqValueList.add(ownerState);// 50
			reqValueList.add(ownerCity);// 51
			reqValueList.add(ownerPostalCode);// 52

			reqValueList.add(documentType);// 53
			reqValueList.add(filePath);// 54
			reqValueList.add("");// 55 document_back_file
			reqValueList.add(documentExpiryDate);// 56
			reqValueList.add(support_doc_file_path);// 57 - supportng document
			reqValueList.add("CORPORATE".equals(recvCustomerType) ? "2" : "1");// 58 - receiver customer type
			reqValueList.add(recvBusinessName);// 59 - receiver bussiness_name
			reqValueList.add(recvCountry);// 60 - receiver bussiness_country
			reqValueList.add(recvBankName);// 61 - receiver bank name
			reqValueList.add("CORPORATE".equals(senderCustomerType) ? "2" : "1");// 62 - sender customer type
			reqValueList.add("CORPORATE".equals(senderCustomerType) ? "2" : "1");// 63 - sender owner designation
			reqValueList.add(requestData.get(64) == null ? "" : requestData.get(64));// 64 - sender user id
			
			Logger.log("documentType : " + reqValueList.get(53) + " : documentExpiryDate : " + reqValueList.get(56)  + " filePath: " + reqValueList.get(54) , callerFileName, logFileName, null, Logger.INFO, groupId);

		
			
			Logger.log("reqValueList : " + reqValueList + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setReqValueList(reqValueList);

			api.setRequestBodyData();
			
			try {
				JSONObject jsonObject;
				
				jsonObject = new JSONObject(api.getRequestBody());
				
				if(!"CORPORATE".equals(senderCustomerType))
				{
					jsonObject.remove("proofs");
					jsonObject.remove("supporting_document");
				}
			}
			catch(Exception e)
			{
				
			}

			String minifiedJson="",bodyJson="";
			try {
				bodyJson = api.getRequestBody().toString(); // original JSON
				ObjectMapper mapper = new ObjectMapper();
				// Read JSON into Object
				Object jsonObj = mapper.readValue(bodyJson, Object.class);

				// Write JSON as single line (no pretty print)
				minifiedJson = mapper.writeValueAsString(jsonObj);
				Logger.log("minifiedJson " + minifiedJson + "\n apiName: " + apiName + " methodName: " + methodName,
						callerFileName, logFileName, null, Logger.INFO, groupId);
			} catch (Throwable t) {
				Logger.log(
					"JSON parsing error: " + t.getMessage() + "\n apiName: "
							+ apiName + " methodName: " + methodName,
					callerFileName, logFileName, null, Logger.INFO, groupId);
                    
                 // Handle the error gracefully, maybe set a default value
                   minifiedJson = "";
             }

			// timestamp
			String timeStamp = String.valueOf(Instant.now().getEpochSecond());

			String signatureBase64 = rsaSignature(api.getApiUrl(), minifiedJson, timeStamp, saltKey, privateKeyPem, apiName, methodName, groupId);

			Logger.log("Successfully got signatureBase64:: " + signatureBase64 + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// RequestProperty means header contains
			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();

			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Connection", "keep-alive");
			reqPropertyMap.put("Content-Type", "application/json");
			// reqPropertyMap.put("Content-Type", "multipart/form-data; boundary=" +
			// boundary);
			reqPropertyMap.put("Authorization", "Bearer " + accessTokenVal);
			reqPropertyMap.put("X-Merchant-Id", merchantId);
			reqPropertyMap.put("X-Api-Key", apiKey);
			reqPropertyMap.put("X-Api-Signature", signatureBase64);

			reqPropertyMap.put("X-Api-Timestamp", timeStamp);

			api.setReqPropertyMap(reqPropertyMap);

			Logger.log("getURl() : " + api.getApiUrl() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			Logger.log("getRequestBody() : " + api.getRequestBody() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			Logger.log("getIntegrationDetails() : " + api.toString() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// insert integration Experian data
			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId-0
			reqRespData.add(requestData.get(1) == null ? "" : requestData.get(1)); // RGTN No-2
			reqRespData.add(api.getRequestBody()); // apiRequest-2
			reqRespData.add("NEW"); // requestType-3
			reqRespData.add("-7"); // createdBy-4
			reqRespData.add(""); // createdUlId-5
			reqRespData.add("0"); // payoutProcessingPartner-4
			reqRespData.add("W"); // status-7
			reqRespData.add(""); // remarks-8
			reqRespData.add(""); // errorCode-9
			reqRespData.add(""); // errorMessage-10
			reqRespData.add("EFICYENT_ONE_STEP_API"); // apiType-11

			Logger.log(" \n 1063 EFICYENT_ONE_STEP_API:: Before insertTxnDisbPartnerData : " + reqRespData + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			try {
				insertResult = disbPartApiIntg.insertTxnDisbPartnerData(reqRespData);
				Logger.log("\n 1069   insertResult: " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			} catch (Throwable t) {
				Logger.log("\n 1072 EFICYENT_QUOTES_STORE_NEW_API while calling insertTxnDisbPartnerData : " + insertResult + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			// Execute API call
			StringBuffer sb_apiResp = new StringBuffer();

			Logger.log("api.getStopFlag() : " + api.getStopFlag() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			if ("N".equals(api.getStopFlag())) {
				sb_apiResp = api.executeApiDetails();
			} else {
				Logger.log("API stopped : " + api.toString() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			Logger.log("\n 1078 EFICYENT_ONE_STEP_API:: executeApi response : " + sb_apiResp + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// Parse response
			if (sb_apiResp != null && !"".equals(sb_apiResp.toString())) {
				try {
					JSONObject parsedResponse = new JSONObject(sb_apiResp.toString());

					// Get the nested "responseStatus" as a JSONObject
					apiRespMsg = parsedResponse.optString("success");
					message = parsedResponse.optString("message");

					responseCode = parsedResponse.optString("code");

					if ("true".equals(apiRespMsg)) {
						apiRespMsg = "Success";
						apiStatus = "S";
						// Get the nested "Response" as a JSONObject
                        JSONObject responseObj = parsedResponse.optJSONObject("data");
                       if (responseObj != null) {
                         // Get "PaySvcRs" as a JSONObject
                          JSONObject beneficiaryTxn = responseObj.optJSONObject("beneficiary_transaction");
                          if (beneficiaryTxn != null) {
                       	         uniqueId = beneficiaryTxn.optString("unique_id");
                                }
                            }

					} else {
						apiRespMsg = "FAIL";
						apiStatus = "F";

					}

					Logger.log("Error in parsing : " + apiRespMsg + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

				} catch (Exception e) {

					Logger.log("Error in parsing : " + apiRespMsg + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
					apiRespMsg = "FAIL";
					apiStatus = "F";
					responseCode = "909090";
				}
			} else {
				apiStatus = "E";
				apiRespMsg = "FAIL";
				if ("E".equals(api.getResponseType())) {
					apiStatus = "E";
					responseCode = "909090";
					apiRespMsg = api.getErrorDesc();
				}

				Logger.log("Error in parsing : " + apiRespMsg + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			// data tobe update
			reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId-0
			reqRespData.add("" + insertResult); // txnDisbPartReqId-1
			reqRespData.add(requestData.get(1) == null ? "" : requestData.get(1)); // RGTN No-2
			reqRespData.add(sb_apiResp.toString().trim()); // apiResponse-3
			reqRespData.add(apiStatus); // status-4
			reqRespData.add(apiRespMsg); // remarks-5
			reqRespData.add(apiStatus); // errorCode-6
			reqRespData.add(apiRespMsg); // errorMessage-7
			reqRespData.add("-7"); // updatedBy-8

			int updateResult = -1;

			Logger.log(" \n 1063 EFICYENT_ONE_STEP_API:: Before updateTxnDisbPartnerData : " + reqRespData + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			try {
				updateResult = disbPartApiIntg.updateTxnDisbPartnerData(reqRespData);

				Logger.log("\n 731 EFICYENT_ONE_STEP_API:: updateTxnDisbPartnerData updateResult : " + updateResult + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			} catch (Throwable t) {

				Logger.log("\n 734 EFICYENT_ONE_STEP_API Error while calling updateTxnDisbPartnerData : " + updateResult + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
			}


		} else {
			Logger.log("Integration is stopped due to issues : " + api.toString() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		}
		commitRespDataList.add(apiStatus);// 0
		commitRespDataList.add(apiRespMsg);// 1
		commitRespDataList.add(responseCode);// 2
		commitRespDataList.add(responseCode);// 3
		commitRespDataList.add(message);// 4
		commitRespDataList.add("" + insertResult);// 5 txnDisbPartReqId
		commitRespDataList.add(uniqueId);// 6 uniqueId
		

		Logger.log("commitRespDataList : " + commitRespDataList, callerFileName, logFileName, null, Logger.INFO, groupId);
		return commitRespDataList;
	}

	
	public ArrayList<String> eficyentTxnStatusAPI(ArrayList<String> requestData) {

		ArrayList<String> commitRespDataList = new ArrayList<>();
		ArrayList<String> reqValueList = new ArrayList<>();
		ArrayList<String> authToken = new ArrayList<>();

		String apiRespMsg = "", responseCode = "", responseStatus = "", message = "";
		String transferId = "", ltnNumber = "", responseDataInfo = "", recipientType = "";

		String apiName = "EFICYENT_TXN_STATUS_API";
		String methodName = "eficyentTxnStatusAPI";
		String apiStatus = "F";

		// Extract request data
		String groupId = requestData.get(0) == null ? "" : requestData.get(0); // 0 - groupId
		String userId = "-7";

		String beneficiaryTransactionId = requestData.get(2) == null ? "" : requestData.get(2); // bank_account_id

		Logger.log("requestData : " + requestData + "\n beneficiaryTransactionId: " + beneficiaryTransactionId + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		int insertResult = -1;
		// String res = "";
		Logger.log("requestData : " + requestData + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		Logger.log("api.getIntgCallFlag() : " + api.getIntgCallFlag() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("GET");

			api.setPostQueryParamFlag(true);

			HashMap<String, String> propMap = new HashMap<String, String>();

			String readTimeOut = "", connectionTimeOut = "", errorCode = "";
			String responseId = "", timestamp = "", errorDescription = "", customerdetails = "", id = "", order = "";
			String parseCustNo = "", status = "", passportNo = "", passportExpiry = "", custDob = "";
			String accessTokenVal = "";
			String saltKey = "", privateKeyPem = "", merchantId = "", apiKey = "";
			try {
				propMap = disbPartApiIntg.getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {

				Logger.log("Error in getApiPropDetails for groupId=" + groupId + ", apiName=" + apiName + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO,
						groupId);

			}
			if (null != propMap && propMap.size() > 0) {
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");

				 saltKey = propMap.get("saltKey") == null ? "" : propMap.get("saltKey");
				 privateKeyPem = propMap.get("privateKeyPem") == null ? "" :propMap.get("privateKeyPem");
				 merchantId = propMap.get("merchantId") == null ? "" :propMap.get("merchantId");
				 apiKey = propMap.get("apiKey") == null ? "" : propMap.get("apiKey");

			} else {
				Logger.log("PropMap Data Not Found : " + propMap + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}
			Logger.log("PropMap Data  Found : " + propMap + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "100000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "100000" : readTimeOut));

		

			// generate Auth Token
			try {
				authToken = refreshAuthToken(groupId);
				accessTokenVal = authToken.get(0) == null ? "" : authToken.get(0);
			} catch (Throwable t) {

				Logger.log("4003 Error getting authToken () : " + authToken + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}
			Logger.log("Successfully got authToken:: " + authToken + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			String urlPath = extractUrlPath(api.getApiUrl());

			Map<String, String> bodyMap = new LinkedHashMap<>();
			bodyMap.put("beneficiary_transaction_id", beneficiaryTransactionId);

			StringBuilder jsonBuilder = new StringBuilder("{");

			for (Map.Entry<String, String> entry : bodyMap.entrySet()) {
				jsonBuilder.append("\"").append(entry.getKey()).append("\":\"").append(entry.getValue()).append("\",");
			}

			// remove last comma
			jsonBuilder.setLength(jsonBuilder.length() - 1);
			jsonBuilder.append("}");

			String bodyJson = jsonBuilder.toString();

			timestamp = String.valueOf(Instant.now().getEpochSecond());

			String plainText = urlPath + bodyJson + timestamp + saltKey;
			String hmacHex = "", signatureBase64 = "";
			try {
				// Step 1: HMAC
				hmacHex = hmacSha256Hex(plainText, saltKey);
			} catch (Exception e) {

				Logger.log("Error in hmacHex : " + hmacHex + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			try {
				// Step 2: RSA Signature
				signatureBase64 = rsaSignBase64(hmacHex, privateKeyPem);
			} catch (Exception e) {

				Logger.log("Error in signatureBase64 : " + signatureBase64 + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			Logger.log("X-Merchant-Id: " + merchantId + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("X-Api-Key: " + apiKey + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("X-Api-Timestamp: " + timestamp + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("X-Api-Signature: " + signatureBase64 + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			Logger.log("PlainText: " + plainText + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("HMAC: " + hmacHex + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("bodyJson: " + bodyJson + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("Successfully got signatureBase64:: " + signatureBase64 + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// RequestProperty means header contains
			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();

			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Connection", "keep-alive");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
			reqPropertyMap.put("Authorization", "Bearer " + accessTokenVal);
			reqPropertyMap.put("X-Merchant-Id", merchantId);
			reqPropertyMap.put("X-Api-Key", apiKey);
			reqPropertyMap.put("X-Api-Signature", signatureBase64);

			reqPropertyMap.put("X-Api-Timestamp", timestamp);

			api.setReqPropertyMap(reqPropertyMap);

			// Set request data - requestBody

			//reqValueList.add(beneficiaryTransactionId);

			Logger.log("reqValueList : " + reqValueList + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setReqValueList(reqValueList);

			api.setRequestBodyData();
			
			String apiURl = api.getApiUrl();
			Logger.log("\n 823 apiURl::: " + apiURl, callerFileName, logFileName, null, Logger.INFO,
					groupId);

			String fullUrl = apiURl + "?beneficiary_transaction_id=" + beneficiaryTransactionId ;

			api.setApiUrl(fullUrl);

			Logger.log("getURl() : " + api.getApiUrl() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			Logger.log("getRequestBody() : " + api.getRequestBody() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			Logger.log("getIntegrationDetails() : " + api.toString() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// insert integration Experian data
			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId-0
			reqRespData.add(requestData.get(1) == null ? "" : requestData.get(1)); // RGTN No-2
			reqRespData.add(api.getRequestBody()); // apiRequest-2
			reqRespData.add("NEW"); // requestType-3
			reqRespData.add("-7"); // createdBy-4
			reqRespData.add(""); // createdUlId-5
			reqRespData.add(requestData.get(52) == null ? "" : requestData.get(52)); // payoutProcessingPartner-4
			reqRespData.add("W"); // status-7
			reqRespData.add(""); // remarks-8
			reqRespData.add(""); // errorCode-9
			reqRespData.add(""); // errorMessage-10
			reqRespData.add("EFICYENT_TXN_STATUS_API"); // apiType-11

			Logger.log(" \n 1063 EFICYENT_TXN_STATUS_API:: Before insertTxnDisbPartnerData : " + reqRespData + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			try {
				insertResult = disbPartApiIntg.insertTxnDisbPartnerData(reqRespData);
				Logger.log("\n 1069   insertResult: " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			} catch (Throwable t) {
				Logger.log("\n 1072 EFICYENT_TXN_STATUS_API while calling insertTxnDisbPartnerData : " + insertResult + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			// Execute API call
			StringBuffer sb_apiResp = new StringBuffer();

			Logger.log("api.getStopFlag() : " + api.getStopFlag() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			if ("N".equals(api.getStopFlag())) {
				sb_apiResp = api.executeApiDetails();
			} else {
				Logger.log("API stopped : " + api.toString() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			Logger.log("\n 1078 EFICYENT_TXN_STATUS_API:: executeApi response : " + sb_apiResp + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			// Parse response
			if (sb_apiResp != null && !"".equals(sb_apiResp.toString())) {
				try {
					JSONObject parsedResponse = new JSONObject(sb_apiResp.toString());

					// Get the nested "responseStatus" as a JSONObject
					apiRespMsg = parsedResponse.optString("success");
					message = parsedResponse.optString("message");

					responseCode = parsedResponse.optString("code");

					if ("true".equals(apiRespMsg)) {
						apiRespMsg = "Success";
						apiStatus = "S";

					} else {
						apiRespMsg = "FAIL";
						apiStatus = "F";

					}

					Logger.log("Error in parsing : " + apiRespMsg + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

				} catch (Exception e) {

					Logger.log("Error in parsing : " + apiRespMsg + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
					apiRespMsg = "FAIL";
					apiStatus = "F";
					responseCode = "909090";
				}
			} else {
				apiStatus = "E";
				apiRespMsg = "FAIL";
				if ("E".equals(api.getResponseType())) {
					apiStatus = "E";
					responseCode = "909090";
					apiRespMsg = api.getErrorDesc();
				}

				Logger.log("Error in parsing : " + apiRespMsg + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			}

			// data tobe update
			reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId-0
			reqRespData.add("" + insertResult); // txnDisbPartReqId-1
			reqRespData.add(requestData.get(1) == null ? "" : requestData.get(1)); // RGTN No-2
			reqRespData.add(sb_apiResp.toString().trim()); // apiResponse-3
			reqRespData.add(apiStatus); // status-4
			reqRespData.add(apiRespMsg); // remarks-5
			reqRespData.add(apiStatus); // errorCode-6
			reqRespData.add(apiRespMsg); // errorMessage-7
			reqRespData.add("-7"); // updatedBy-8

			int updateResult = -1;

			Logger.log(" \n 1063 EFICYENT_TXN_STATUS_API:: Before updateTxnDisbPartnerData : " + reqRespData + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			try {
				updateResult = disbPartApiIntg.updateTxnDisbPartnerData(reqRespData);

				Logger.log("\n 731 EFICYENT_TXN_STATUS_API:: updateTxnDisbPartnerData updateResult : " + updateResult + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			} catch (Throwable t) {

				Logger.log("\n 734 EFICYENT_TXN_STATUS_API Error while calling updateTxnDisbPartnerData : " + updateResult + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);
			}

		} else {
			Logger.log("Integration is stopped due to issues : " + api.toString() + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		}
		commitRespDataList.add(apiStatus);// 0
		commitRespDataList.add(apiRespMsg);// 1
		commitRespDataList.add(responseCode);// 2
		commitRespDataList.add(responseCode);// 3
		commitRespDataList.add(message);// 4
		commitRespDataList.add("" + insertResult);// 5 txnDisbPartReqId

		Logger.log("commitRespDataList : " + commitRespDataList, callerFileName, logFileName, null, Logger.INFO, groupId);
		return commitRespDataList;
	}

	public ArrayList<String> refreshAuthToken(String groupId) {
		String apiName = "EFICYENT_AUTHTOKEN_API";
		String methodName = "refreshAuthToken";
		APIHandler api = new APIHandler(groupId, apiName);
		ArrayList<String> commitRespDataList = new ArrayList<>();
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		String accessTokenVal = "", expiresIn = "", tokenType = "", scope = "", readTimeOut = "", connectionTimeOut = "", email = "", password = "";
		String saltkey = "", apikey = "", data = "";
		HashMap<String, String> propMap = new HashMap<String, String>();

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			try {
				propMap = disbPartApiIntg.getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {

				Logger.log("Error in getApiPropDetails for groupId=" + groupId + ", apiName=" + apiName  + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO,
						groupId);
			}

			if (null != propMap && propMap.size() > 0) {
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut").trim();
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut").trim();
				email = propMap.get("email") == null ? "" : propMap.get("email").trim();
				password = propMap.get("password") == null ? "" : propMap.get("password").trim();
			} else {
				Logger.log(apiName + " Api  properties not found:", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}

			UUID uuid = UUID.randomUUID();
			String deviceId = uuid.toString();
			// Timeouts
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("Connection", "keep-alive");
			reqPropertyMap.put("X-Merchant-Id", "d7ae2406-367a-4936-8028-a1df1598b7ac");

			api.setReqPropertyMap(reqPropertyMap);

			ArrayList<String> reqValueList = new ArrayList<String>();
			// Set request data - requestBody

			reqValueList.add(email);
			reqValueList.add(password);
			reqValueList.add(deviceId);

			Logger.log("reqValueList : " + reqValueList + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setReqValueList(reqValueList);

			api.setRequestBodyData();

			Logger.log("getURl() : " + api.getApiUrl(), callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("getIntegrationDetails() : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
			Logger.log("getRequestBody() : " + api.getRequestBody(), callerFileName, logFileName, null, Logger.INFO, groupId);

			String res = "";

			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
			} else {
				Logger.log("API stopped: " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			Logger.log("res : " + res, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (res != null && !"".equals(res)) {
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);

				try {
					Map<String, String> resultHM = trjsonp.readJSONRequestData(reqData);

					Logger.log("EFICYENT_AUTHTOKEN_API parsedResponse : " + resultHM, "EficyentIntegration.java", apiName, null, Logger.INFO, groupId);

					if (null != resultHM && resultHM.size() > 0) {
						data = resultHM.get("data") == null ? "" : resultHM.get("data");

						if (null != data && !"".equalsIgnoreCase(data)) {
							try {
								ArrayList<String> reqData1 = new ArrayList<String>();
								HashMap<String, String> customerDetailsMap = new HashMap<String, String>();
								reqData1.add(data);

								try {
									customerDetailsMap = trjsonp.readJSONRequestData(reqData1);
								} catch (Throwable t) {
									Logger.log("Error in readJSONRequestData ", "EficyentIntegration.java", apiName, t, Logger.CRITICAL, groupId);
								}

								if (null != customerDetailsMap && customerDetailsMap.size() > 0) {

									accessTokenVal = customerDetailsMap.get("access_token") == null ? "" : customerDetailsMap.get("access_token");

								}

								commitRespDataList.add(accessTokenVal);// 0

							} catch (Throwable t) {
								Logger.log("Error in data ", "EficyentIntegration.java", apiName, t, Logger.CRITICAL, groupId);
							}

						}
					}
				} catch (Throwable t) {
					Logger.log("ERROR: " + apiName + " in read response", "EficyentIntegration.java", apiName, t, Logger.CRITICAL, groupId);
				}

			}
		} else {
			Logger.log("Integration is stopped due to issues: " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("Final Access Token: " + accessTokenVal, callerFileName, logFileName, null, Logger.INFO, groupId);

		return commitRespDataList;
	}

	public String rsaSignature(String url, String bodyJson, String timestamp, String saltKey, String privateKeyPem, String apiName, String methodName, String groupId) {
		String urlPath = extractUrlPath(url);
		String plainText = urlPath + bodyJson + timestamp + saltKey;

		// Step 1: HMAC
		String hmacHex = "";
		try {
			hmacHex = hmacSha256Hex(plainText, saltKey);
		} catch (Throwable t) {
			// TODO Auto-generated catch block
			Logger.log("error in hmacHex: " + hmacHex + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		}

		// Step 2: RSA Signature
		String signatureBase64 = "";
		try {
			signatureBase64 = rsaSignBase64(hmacHex, privateKeyPem);
		} catch (Throwable t) {
			// TODO Auto-generated catch block
			Logger.log("error for signatureBase64 " + signatureBase64 + "\n apiName: " + apiName + " methodName: " + methodName, callerFileName, logFileName, null, Logger.INFO, groupId);

		}

		return signatureBase64;
	}

	// 1. HMAC-SHA256
	public String hmacSha256Hex(String data, String saltKey) throws Exception {
		// Convert key to bytes (same as TextEncoder in JS)
		byte[] keyBytes = saltKey.getBytes(StandardCharsets.UTF_8);

		// Create HMAC key
		SecretKeySpec hmacKey = new SecretKeySpec(keyBytes, "HmacSHA256");

		// Initialize Mac for signing
		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(hmacKey);

		// Example data to sign
		byte[] hmacBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));

		// Optional: convert to hex
		return bytesToHex(hmacBytes);
	}

// 2. RSA Sign (SHA256withRSA)
	public String rsaSignBase64(String data, String privateKeyPem) throws Exception {
		PrivateKey privateKey = loadPrivateKey(privateKeyPem);
		Signature signature = Signature.getInstance("SHA256withRSA");
		signature.initSign(privateKey);
		signature.update(data.getBytes(StandardCharsets.UTF_8));
		byte[] signedBytes = signature.sign();
		return Base64.getEncoder().encodeToString(signedBytes);
	}

// Load PKCS8 private key from PEM
	private PrivateKey loadPrivateKey(String pem) throws Exception {
		String privateKeyPem = pem.replaceAll("-----BEGIN PRIVATE KEY-----", "").replaceAll("-----END PRIVATE KEY-----", "").replaceAll("\\s+", "");

		byte[] decoded = Base64.getDecoder().decode(privateKeyPem);
		PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decoded);
		KeyFactory keyFactory = KeyFactory.getInstance("RSA");
		return keyFactory.generatePrivate(keySpec);
	}

	private String bytesToHex(byte[] bytes) {
		StringBuilder hex = new StringBuilder(bytes.length * 2);
		for (byte b : bytes) {
			hex.append(String.format("%02x", b));
		}
		return hex.toString();
	}

	public String extractUrlPath(String fullPath) {
		int lastSlash = fullPath.lastIndexOf("/");
		return lastSlash >= 0 ? fullPath.substring(lastSlash) : fullPath;
	}

}
