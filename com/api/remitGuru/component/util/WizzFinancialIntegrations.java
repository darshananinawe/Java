package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.webapi.entity.WizzFinancialRequestDTO;

/**
 * This class handles Wizz Financial API Integrations.
 *
 * @author Shubham Mali
 * @since 2025-09-12
 * Authentication Done
 * Create an Individual customer Pending...
 */
public class WizzFinancialIntegrations {

	SQLRepository repository = new SQLRepository();
	private final String logFileName = "WizzFinancialIntegrations";
	static String readTimedOut = "readTimeOut";
	static String connectionTimedOut = "connectionTimeOut";

	public Map<String, String> getAccessToken(WizzFinancialRequestDTO reqDto, String accessToken, String groupId, String userId) {
		HashMap<String, String> respResult = new HashMap<>();
		String apiRespMsg = "FAIL", apiStatus = "F";
		String readTimeOut = "", grant_type = "",password = "", client_secret = "",username = "",  client_id ="", connectionTimeOut = "",audience ="";			
		String apiName = "GET_ACCESS_TOKEN";
		String apiN = "WZTOKEN";
		String logname = apiName + "_WizzFinancialIntegrations";
		String requestType = "Get Access Token";
		IntegrationsController intgCntrl = new IntegrationsController();
		try {
			// Check DB for existing token
			String userAccessToken = intgCntrl.getAccessTokenFromDB(groupId, apiN);
			Logger.log("Check for existing token:"+userAccessToken, "WizzFinancialIntegrations.java", logname, null, Logger.INFO, groupId);

			if (userAccessToken != null && !userAccessToken.isEmpty()) {
			    Map<String, String> result = new HashMap<>();
			    result.put("access_token", userAccessToken);
			    result.put("apiStatus", "S");
			    result.put("apiRespMsg", "SUCCESS");
			    return result;
			}
			
		} catch (Throwable t) {
			Logger.log("4003 Error in getAccessToken()", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

        if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("POST");
		api.setPostQueryParamFlag(false);

		// API properties
		HashMap<String, String> propMap = new HashMap<>();
		try {
			propMap = intgCntrl.getApiPropDetails(groupId, apiName);
		} catch (Throwable t) {
			Logger.log("4007 Error in getApiPropDetails()", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}

		if (propMap != null && !propMap.isEmpty()) {
			readTimeOut = getPropVal(groupId, readTimedOut);
			connectionTimeOut = getPropVal(groupId, connectionTimedOut);
			grant_type			= propMap.get("grant_type") == null ? "" : propMap.get("grant_type");
			audience		= propMap.get("audience") == null ? "" : propMap.get("audience");
			client_id	= propMap.get("client_id") == null ? "" : propMap.get("client_id");
			client_secret				= propMap.get("client_secret") == null ? "" : propMap.get("client_secret");
			username				= propMap.get("username") == null ? "" : propMap.get("username");
			password				= propMap.get("password") == null ? "" : propMap.get("password");
		} else {
			Logger.log("getAccessToken properties not found", "WizzFinancialIntegrations.java", logname, null, Logger.DEBUG, groupId);
		}

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		api.setReqPropertyMap(headers);

		// Request body
		ArrayList<String> reqValueList = new ArrayList<>();
		reqValueList.add(grant_type);                       //Address
		reqValueList.add(audience);                         //AddressType
	    reqValueList.add(client_id);                        //Country
	    reqValueList.add(client_secret);                    //City
	    reqValueList.add(username);                         //State
	    reqValueList.add(password);                         //ZipCode
	    
		api.setReqValueList(reqValueList);
		api.setRequestBodyData(); 

		Logger.log("generate Token Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname, null, Logger.DEBUG, groupId);
		
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
		Logger.log("code befor the customerData ADD:"+ customerData.toString(), "WizzFinancialIntegrations.java",logname , null, Logger.CRITICAL, groupId);
		customerData.add(groupId);	                //0 groupId
		customerData.add(userId);	                //1 userId
		customerData.add(requestType);			    //2 apiName
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
		} catch (Throwable t) {        
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}
		Logger.log("all api req data :"+api, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
			Logger.log("after third party api token generate :"+ res, "WizzFinancialIntegrations.java",logname , null, Logger.CRITICAL, groupId);
			}

		if (res != null && !res.isEmpty()) {
			try {
				JSONObject parsedResponse = new JSONObject(res);
				if (parsedResponse.has("access_token")) {
				    apiRespMsg = "SUCCESS";
				    apiStatus = "S";

				    respResult.put("access_token", parsedResponse.optString("access_token"));
				    respResult.put("token_type", parsedResponse.optString("token_type"));
				    respResult.put("expires_in", String.valueOf(parsedResponse.optInt("expires_in")));
				    String accessTokenn = parsedResponse.optString("access_token");
				    if (accessTokenn != null && !accessTokenn.isEmpty()) {
				        try {
				            ArrayList<String> updData = new ArrayList<>();
				            updData.add(groupId);         // 0
				            updData.add(apiN);            // 1 (API name)
				            updData.add(accessTokenn);    // 2 (token)
				            updData.add(String.valueOf(parsedResponse.optInt("expires_in"))); // 3 (expiry in seconds)
				            updData.add(userId);          // 4 (the user who updated)
				            updData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				            
				            int updateResult = integContrl.insertAccessTokenInDB(updData);

				            if (updateResult > 0) {
				                Logger.log("Access token updated successfully: " + accessTokenn, "WizzFinancialIntegrations.java",logname ,  null, groupId);
				            } else {
				                Logger.log("Access token update failed, attempted insert fallback: " + updateResult, "WizzFinancialIntegrations.java", logname, null, groupId);
				            }
				        } catch (Throwable t) {
				            Logger.log("Exception while updating access token: " + accessTokenn,  "WizzFinancialIntegrations.java", "updateAccessTokenInDB",t,  groupId);
				        }
				    }
				} else {
				    apiRespMsg = "FAILED";
				    apiStatus = "F";
				    handleErrorResponse(parsedResponse, respResult);
				}

				} catch (Exception t) {
					Logger.log("Error parsing response for createIndividualCustomer", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
		}
		// Update Audit
		ArrayList<String> updateData = new ArrayList<String>();
		updateData.add(groupId);            //0
		updateData.add(""+insertResult);	//1
		updateData.add(res.trim());		    //2
		updateData.add(apiStatus);        	//3
		int updateResult = -1;
		try {
			updateResult = integContrl.updateWizzApiDetails(updateData);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails :"+updateResult, "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		     }
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}
	
	public Map<String, String> getAccessToken(WizzFinancialRequestDTO remitAPIReqDTO) {
		HashMap<String, String> respResult = new HashMap<>();
		String apiRespMsg = "FAIL", apiStatus = "F";
		String readTimeOut = "", grant_type = "",password = "", client_secret = "",username = "",  client_id ="", connectionTimeOut = "",audience ="", branchId = "", user_Id = "", token = "", channelID = "", transactionType = "", transactionSubType = "";			
		String apiName = "GET_ACCESS_TOKEN";
		String logname = apiName + "_WizzFinancialIntegrations";

		try {
			// Check DB for existing token
			String userAccessToken = getAccessTokenFromDB(remitAPIReqDTO.getGroupId(), apiName);
			Logger.log("Check for existing token", "WizzFinancialIntegrations.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());

			if (userAccessToken != null && !userAccessToken.isEmpty()) {
			    Map<String, String> result = new HashMap<>();
			    result.put("access_token", userAccessToken);
			    result.put("apiStatus", "S");
			    result.put("apiRespMsg", "SUCCESS");
			    return result;
			}
			
		} catch (Throwable t) {
			Logger.log("4003 Error in getAccessToken()", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		APIHandler api = new APIHandler(remitAPIReqDTO.getGroupId(), apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

        if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("POST");
		api.setPostQueryParamFlag(false);

		// API properties
		IntegrationsController intgCntrl = new IntegrationsController();
		HashMap<String, String> propMap = new HashMap<>();
		try {
			propMap = intgCntrl.getApiPropDetails(remitAPIReqDTO.getGroupId(), apiName);
		} catch (Throwable t) {
			Logger.log("4007 Error in getApiPropDetails()", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if (propMap != null && !propMap.isEmpty()) {
			readTimeOut = getPropVal(remitAPIReqDTO.getGroupId(), readTimedOut);
			connectionTimeOut = getPropVal(remitAPIReqDTO.getGroupId(), connectionTimedOut);
			grant_type			= propMap.get("grant_type") == null ? "" : propMap.get("grant_type");
			audience		= propMap.get("audience") == null ? "" : propMap.get("audience");
			client_id	= propMap.get("client_id") == null ? "" : propMap.get("client_id");
			client_secret				= propMap.get("client_secret") == null ? "" : propMap.get("client_secret");
			username				= propMap.get("username") == null ? "" : propMap.get("username");
			password				= propMap.get("password") == null ? "" : propMap.get("password");
		} else {
			Logger.log("Auth properties not found", "WizzFinancialIntegrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
		}

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		api.setReqPropertyMap(headers);

		// Request body
		ArrayList<String> reqValueList = new ArrayList<>();
		reqValueList.add(grant_type);                //Address
		reqValueList.add(audience);                  //AddressType
		reqValueList.add(client_id);                 //Country
		reqValueList.add(client_secret);             //City
	    reqValueList.add(username);                  //State
		reqValueList.add(password);                  //ZipCode
	   
		api.setReqValueList(reqValueList);
		api.setRequestBodyData(); 

		Logger.log("generate Token Request Body: " + api.getReqValueList(), "WizzFinancialIntegrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
		
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(remitAPIReqDTO.getGroupId());	                 //0 groupId
		customerData.add(user_Id);	                 //1 userId
		customerData.add(apiName);					//2 apiName
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
		
		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
			}

		if (res != null && !res.isEmpty()) {
			try {
				JSONObject parsedResponse = new JSONObject(res);
				if (parsedResponse.has("access_token")) {
				    apiRespMsg = "SUCCESS";
				    apiStatus = "S";

				    respResult.put("access_token", parsedResponse.optString("access_token"));
				    respResult.put("token_type", parsedResponse.optString("token_type"));
				    respResult.put("expires_in", String.valueOf(parsedResponse.optInt("expires_in")));
				    String accessTokenn = parsedResponse.optString("access_token");
				    if (accessTokenn != null && !accessTokenn.isEmpty()) {
				        try {
				            ArrayList<String> updData = new ArrayList<>();
				            updData.add(remitAPIReqDTO.getGroupId()); // 0
				            updData.add("Wizz");  // 1 (API name)
				            updData.add(accessTokenn); // 2 (token)
				            updData.add(String.valueOf(parsedResponse.optInt("expires_in"))); // 3 (expiry in seconds)
				            updData.add(remitAPIReqDTO.getUserId()); // 4 (the user who updated)

				            int updateResult = updateAccessTokenInDB(updData);

				           if (updateResult > 0) {
				              Logger.log("Access token updated successfully: " + accessTokenn, "WizzFinancialIntegrations.java","updateAccessTokenInDB",  null, remitAPIReqDTO.getGroupId());
				           } else {
				             Logger.log("Access token update failed, attempted insert fallback. Token: " + accessTokenn, "WizzFinancialIntegrations.java", "updateAccessTokenInDB", null, remitAPIReqDTO.getGroupId());
				            }
				        } catch (Throwable t) {
				            Logger.log("Exception while updating access token: " + accessTokenn, "WizzFinancialIntegrations.java", "updateAccessTokenInDB",t,  remitAPIReqDTO.getGroupId());
				        }
				    }
				} else {
				    apiRespMsg = "FAILED";
				    apiStatus = "F";
				    handleErrorResponse(parsedResponse, respResult);
				}

				} catch (Exception t) {
					Logger.log("Error parsing response for createIndividualCustomer", "WizzFinancialIntegrations.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
		}
		// Update Audit
					ArrayList<String> updateData = new ArrayList<String>();
					updateData.add(remitAPIReqDTO.getGroupId());            //0
					updateData.add(""+insertResult);	//1
					updateData.add(res.trim());		    //2
					updateData.add(apiStatus);        	//3

					try {
						integContrl.updateWizzApiDetails(updateData);
					} catch (Throwable t) {
						Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	public String getAccessTokenFromDB(String groupId, String apiName) {
		StringBuffer query = new StringBuffer(
				"SELECT accessToken FROM APIAccessTokens " + "WHERE groupId=? AND apiName=? "
						+ "AND localtimestamp < (accessTokenValidTill - interval '200' second)");

		try {
			ArrayList<Object> params = new ArrayList<>(Arrays.asList(groupId, apiName));
			ArrayList<Integer> paramTypes = new ArrayList<>(Arrays.asList(0, 0));

			ArrayList<String[]> recordData = repository.getRepositoryItems(query, params, paramTypes, groupId);

			return (recordData != null && !recordData.isEmpty()) ? recordData.get(0)[0] : "";
		} catch (Throwable t) {
			Logger.log("Error in getAccessTokenFromDB", "WizzFinancialIntegrations.java", logFileName, t,Logger.CRITICAL, groupId);
			return "";
		}
	}

	public int updateAccessTokenInDB(ArrayList<String> updData) {
		String groupId = (String) updData.get(0);
		String apiName = (String) updData.get(1);
		String accessToken = (String) updData.get(2);
		String validTillSeconds = (String) updData.get(3);
		String updatedBy = (String) updData.get(4);

		String currentDatetime = SQLRepository.getCurrentDatetime(groupId);
		String query = "UPDATE APIAccessTokens SET " + "accessToken = ?, "
				+ "accessTokenValidTill = (localtimestamp + interval '" + validTillSeconds + "' second), "
				+ "updatedBy = ?, " + "updatedDate = " + currentDatetime + " " + "WHERE groupId = ? AND apiName = ?";

		List<Object> params = Arrays.asList(accessToken, updatedBy, groupId, apiName);
		List<Integer> paramTypes = Arrays.asList(0, 0, 0, 0);

		try {
			int result = repository.executeQuery(new StringBuffer(query), new ArrayList<>(params),
					new ArrayList<>(paramTypes), groupId);

//			if (result <= 0) {
//				// Insert new record if update failed
//				updData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
//			}
			return result;
		} catch (Throwable t) {
			Logger.log("Error in updateAccessTokenInDB", "WizzFinancialIntegrations.java", logFileName, t,Logger.CRITICAL, groupId);
			return -1;
		}
	}

	private String getPropVal(String groupId, String propName) {
		String propVal = "";
		try {
			IntegrationsController intCntrl = new IntegrationsController();

			HashMap<String, String> propMap = intCntrl.getApiPropDetails(groupId, propName);

			if (null != propMap && propMap.size() > 0)
				propVal = (propMap.get(propName) == null ? "" : propMap.get(propName));
		} catch (Throwable t) {
			Logger.log("4003 Error in getApiPropDetails for getting propName :" + propName,"WizzFinancialIntegrations.java", "WizzFinancialIntegrations", t, Logger.CRITICAL, groupId);
		}

		return propVal;
	}

	// Helper
	private String safe(String val) {
		return val == null ? "" : val;
	}

	private void handleErrorResponse(JSONObject parsedResponse, HashMap<String, String> respResult) {
		respResult.put("error", parsedResponse.optString("error"));
		respResult.put("error_code", parsedResponse.optInt("error_code") + "");
		respResult.put("error_description", parsedResponse.optString("error_description"));
		respResult.put("status_code", parsedResponse.optInt("status_code") + "");
		respResult.put("message", parsedResponse.optString("message"));
	}
	
	public HashMap<String, String> authentication(WizzFinancialRequestDTO reqDto) {
		return null;
	}

	/**
	 * This Method handles WizzFinancial Create an Individual customer API
	 * Integrations. Create an Individual customer
	 */

	public HashMap<String, String> createIndividualCustomer(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";		
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String requestType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String apiName = "CREATE_INDIVIDUAL_CUSTOMER";
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String logname = apiName + "_WizzFinancialCreateIndividualCustomerIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("POST");
		api.setPostQueryParamFlag(false);

		// Fetch Access Token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto,reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}

		readTimeOut = getPropVal(groupId, readTimedOut);
		connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("User-Agent", "Fable ORP/1.0.0");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
//		headers.put("User-Agent", "Fable ORP/1.0.0");
		api.setReqPropertyMap(headers);
		Logger.log("after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

		// Body (comes from JSP/backend as JSON string)
		ArrayList<String> reqValueList = new ArrayList<String>();			
	
	    reqValueList.add(reqDto.getFirstName() == null ? "" : reqDto.getFirstName());         //FirstName
	    reqValueList.add(reqDto.getLastName() == null ? "" : reqDto.getLastName());           //LastName
	    reqValueList.add(reqDto.getOccupation() == null ? "" : reqDto.getOccupation());       //Occupation
	    reqValueList.add(reqDto.getEmployerName() == null ? "" : reqDto.getEmployerName());   //EmployerName
	    reqValueList.add(reqDto.getFullLegalName() == null ? "" : reqDto.getFullLegalName()); //FullLegalName
	    reqValueList.add(reqDto.getGender() == null ? "" : reqDto.getGender());               // Gender
	    reqValueList.add(reqDto.getDateOfBirth() == null ? "" : reqDto.getDateOfBirth());     // DateOfBirth
	    reqValueList.add(reqDto.getPlaceOfBirth() == null ? "" : reqDto.getPlaceOfBirth());   // PlaceOfBirth
	    reqValueList.add(reqDto.getNationality() == null ? "" : reqDto.getNationality());     // Nationality
	    reqValueList.add(reqDto.getContactEmail() == null ? "" : reqDto.getContactEmail());   // ContactEmail
	    reqValueList.add(reqDto.getCountryIssued() == null ? "" : reqDto.getCountryIssued()); // CountryIssued
	    reqValueList.add(reqDto.getDocumentNumber() == null ? "" : reqDto.getDocumentNumber()); // DocumentNumber
	    reqValueList.add(reqDto.getDocumentType() == null ? "" : reqDto.getDocumentType());   // DocumentType
	    reqValueList.add(reqDto.getExpirationDate() == null ? "" : reqDto.getExpirationDate()); // ExpirationDate
	    reqValueList.add(reqDto.getIssuedDate() == null ? "" : reqDto.getIssuedDate());        // IssuedDate
	    reqValueList.add(reqDto.getAddress1() == null ? "" : reqDto.getAddress1());            // Address1
	    reqValueList.add(reqDto.getAddressType() == null ? "" : reqDto.getAddressType());      // AddressType
	    reqValueList.add(reqDto.getCountry() == null ? "" : reqDto.getCountry());              // Country
	    reqValueList.add(reqDto.getCity() == null ? "" : reqDto.getCity());                    // City
	    reqValueList.add(reqDto.getState() == null ? "" : reqDto.getState());                  //State
	    reqValueList.add(reqDto.getZipCode() == null ? "" : reqDto.getZipCode());              //ZipCode
	    reqValueList.add(reqDto.getCode() == null ? "" : reqDto.getCode());                    //Code
	    reqValueList.add(reqDto.getNumber() == null ? "" : reqDto.getNumber());                //Number
	    reqValueList.add(reqDto.getPhoneType() == null ? "" : reqDto.getPhoneType());          //PhoneType
	    reqValueList.add(reqDto.getType() == null ? "" : reqDto.getType());                    //Type
	    reqValueList.add(reqDto.getUrl() == null ? "" : reqDto.getUrl());                      //Url
	    reqValueList.add(reqDto.getCurrency() == null ? "" : reqDto.getCurrency());            //Currency
	    reqValueList.add(reqDto.getCountry1() == null ? "" : reqDto.getCountry1());              //Country1
	    reqValueList.add(reqDto.getSwiftCodeBic() == null ? "" : reqDto.getSwiftCodeBic());    //SwiftCodeBic
	    reqValueList.add(reqDto.getBankName() == null ? "" : reqDto.getBankName());            //BankName
	    reqValueList.add(reqDto.getAccountName() == null ? "" : reqDto.getAccountName());      //AccountName
	    reqValueList.add(reqDto.getAccountNumber() == null ? "" : reqDto.getAccountNumber());  //AccountNumber
	    reqValueList.add(reqDto.getAba() == null ? "" : reqDto.getAba());                      //Aba
	    reqValueList.add(reqDto.getAccountType() == null ? "" : reqDto.getAccountType());      //AccountType
	    reqValueList.add(reqDto.getPickupOrderNumber() == null ? "" : reqDto.getPickupOrderNumber()); //PickupOrderNumber
	    reqValueList.add(reqDto.getWalletId() == null ? "" : reqDto.getWalletId());            //WalletId
	    reqValueList.add(reqDto.getName() == null ? "" : reqDto.getName());                    //Name
	    
		api.setReqValueList(reqValueList);
		api.setRequestBodyData();

		Logger.log("createIndividualCustomer Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname, null, Logger.DEBUG, groupId);

		// Insert into Audit
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();

		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(requestType);			    //2 apiName
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId
		Logger.log("all api req data :"+api, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails1", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}

		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi response:"+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(res);
					boolean isSuccess = parsedResponse.optBoolean("isSuccess", false);
					if (isSuccess) {
                JSONObject dataObj = parsedResponse.optJSONObject("data");
				Logger.log("CreateIndivisualCustomer Response 585 line no :"+dataObj, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (dataObj != null) {
				        apiRespMsg = "SUCCESS";
				        apiStatus = "S";
				        respResult.put("statusCode", "200"); // or use parsedResponse.optString("statusCode") if available
				        respResult.put("status", String.valueOf(dataObj.optBoolean("isSuccess", true)));
				        respResult.put("customerReference", dataObj.optString("customerReference"));
				        respResult.put("bank-account-reference", dataObj.optString("bankAccountReference"));
				        respResult.put("cashPaymentMethodReference", dataObj.optString("cashPaymentMethodReference"));
				        respResult.put("walletPaymentMethodReference", dataObj.optString("walletPaymentMethodReference"));
						Logger.log("return resp final 593 no line :"+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				    } else {
						handleErrorResponse(parsedResponse, respResult);
				    }
				} else {
					respResult.put("Response", res);
				    apiRespMsg = "FAILED";
				    apiStatus = "F";
				}
				} catch (Exception t) {
					Logger.log("Error parsing response for createIndividualCustomer", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
			}else {
				Logger.log("Insert into WizzApiDetails failed. Skipping API call.","WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			// Update Audit
			int insertCreateIndCustData = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			
			updateData.add(groupId);                                  // 0 groupId
			updateData.add(""+insertResult);                          // 1 wizzId
			updateData.add(res.trim());                               // 2 apiResponse
			updateData.add(apiStatus);                                // 3 status
			updateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4 updatedUlId
			try {
				insertCreateIndCustData = integContrl.updateWizzApiDetails(updateData);
				Logger.log("Update executed successfully. Rows affected: " + insertCreateIndCustData, "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	/**
	 * This Method handles WizzFinancial Add an address to a customer API
	 * Integrations. Add an address to a customer
	 */

	public HashMap<String, String> addCustomerAddress(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "ADD_CUSTOMER_ADDRESS";
		String requestType = reqDto.getRequestType();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String logname = apiName + "_WizzFinancialIntegrationsAddCustomerAddress";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

        if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("POST");
		api.setPostQueryParamFlag(false);

		// Fetch access token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}

		readTimeOut = getPropVal(groupId, readTimedOut);
		connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

        api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), reqDto.getCustomerReference()));

		// Request body
		ArrayList<String> reqValueList = new ArrayList<>();
		reqValueList.add(reqDto.getAddress1() == null ? "" : reqDto.getAddress1());            //Address
		reqValueList.add(reqDto.getAddressType() == null ? "" : reqDto.getAddressType());      //AddressType
	    reqValueList.add(reqDto.getCountry() == null ? "" : reqDto.getCountry());              //Country
	    reqValueList.add(reqDto.getCity() == null ? "" : reqDto.getCity());                    //City
	    reqValueList.add(reqDto.getState() == null ? "" : reqDto.getState());                  //State
	    reqValueList.add(reqDto.getZipCode() == null ? "" : reqDto.getZipCode());              //ZipCode
	    
	    api.setReqValueList(reqValueList);
		api.setRequestBodyData(); 

		Logger.log("addCustomerAddress Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java",logname, null, Logger.DEBUG, groupId);
		
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);	                 //0 groupId
		customerData.add(user_Id);	                 //1 userId
		customerData.add(requestType);					 //2 apiName
		customerData.add(api.getRequestBody());		 //3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
		
		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("AFTER insert insertWizzApiDetails:"+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}
		
		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi response:"+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

		if (res != null && !res.isEmpty()) {
			try {
				JSONObject parsedResponse = new JSONObject(res);
				Logger.log("After parsedResponse :"+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
					 JSONObject dataObj = parsedResponse.optJSONObject("data");
						Logger.log("After dataObj  :"+dataObj, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					 if (dataObj != null) {
						 apiRespMsg = "SUCCESS";
					        apiStatus = "S";
					        respResult.put("statusCode", "200");
					        respResult.put("status", "SUCCESS");

					        // Extract all fields from "data"
					        respResult.put("id", String.valueOf(dataObj.optInt("id")));
					        respResult.put("addressType", dataObj.optString("addressType"));
					        respResult.put("address1", dataObj.optString("address1"));
					        respResult.put("address2", dataObj.optString("address2"));
					        respResult.put("city", dataObj.optString("city"));
					        respResult.put("state", dataObj.optString("state"));
					        respResult.put("zipCode", dataObj.optString("zipCode"));
					        respResult.put("country", dataObj.optString("country"));
					    } else {
							handleErrorResponse(parsedResponse, respResult);
					    }
				}else {
					respResult.put("Response", res.trim());
				}
				Logger.log("After respResult filling :"+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				} catch (Exception t) {
					Logger.log("Error parsing response for addCustomerAddress", "WizzFinancialIntegrations.java",logname, t, Logger.CRITICAL, groupId);
				}
		}
		// Update Audit
		int updateaddCustomerAddress = -1;
		ArrayList<String> updateData = new ArrayList<String>();
		updateData.add(groupId);            //0
		updateData.add(""+insertResult);	//1
		updateData.add(res.trim());		    //2
		updateData.add(apiStatus);        	//3
		Logger.log("After updateData filled " + updateData, "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
		try {
			updateaddCustomerAddress = integContrl.updateWizzApiDetails(updateData);
			Logger.log("After updateaddCustomerAddress: " + updateaddCustomerAddress,  "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
	  }else {
			Logger.log("Insert into WizzApiDetails failed. Skipping API call.","WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	/**
	 * This Method handles WizzFinancial Remove an address API Integrations. 
	 * Remove an address
	 */

	public HashMap<String, String> deleteCustomerAddress(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "DELETE_CUSTOMER_ADDRESS";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialDeleteCustomerAddressIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("DELETE");
		api.setPostQueryParamFlag(false);

		// Fetch Access Token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("After getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		readTimeOut = getPropVal(groupId, readTimedOut);
		connectionTimeOut = getPropVal(groupId, connectionTimedOut);

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("deleteCustomerAddress after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

        api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), reqDto.getAddressId()));

        //			ArrayList<String> reqValueList = new ArrayList<String>();
//			reqValueList.add(reqDto.getAddressId() == null ? "" : reqDto.getAddressId());         //AddressId
//			api.setReqValueList(reqValueList);
			api.setRequestBodyData();

		Logger.log("deleteCustomerAddress Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname, null, Logger.DEBUG, groupId);
			
		// Insert into Audit
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();

		customerData.add(groupId);               	//0 groupId
		customerData.add(user_Id);                	//1 userId
		customerData.add(reqType);					//2 apiName
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("909 no line result:"+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}

		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi response:"+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse :"+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
					    apiRespMsg = "SUCCESS";
					    apiStatus = "S";

					    respResult.put("statusCode", "200");
					    respResult.put("isSuccess", "true");
					    respResult.put("message", "Customer address deleted successfully.");
					} else {
					    apiRespMsg = "FAILED";
					    apiStatus = "F";
					    respResult.put("Response", res.trim());
					    respResult.put("status", "FAILED");
					    respResult.put("message", "Failed to delete customer address.");

					    handleErrorResponse(parsedResponse, respResult);
					}
					Logger.log("After respResult filling  :"+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				} catch (Exception t) {
					Logger.log("Error parsing response for deleteCustomerAddress", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
			}

			// Update Audit
			int insertdeleteCustomerAddress = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			Logger.log("After updateData Filling " + updateData, "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			try {
				insertdeleteCustomerAddress = integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertdeleteCustomerAddress " + insertdeleteCustomerAddress, "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	/**
	 * This Method handles WizzFinancial Add a phone to a customer API Integrations.
	 * Add a phone to a customer
	 */

	public HashMap<String, String> addCustomerPhone(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "",  apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "ADD_CUSTOMER_PHONE";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialAddCustomerPhoneIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("POST");
		api.setPostQueryParamFlag(false); // we will send query params

		// Fetch Access Token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		readTimeOut = getPropVal(groupId, readTimedOut);
		connectionTimeOut = getPropVal(groupId, connectionTimedOut);

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("addCustomerPhone after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

        api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), reqDto.getCustomerReference()));
		
		// Request body
		ArrayList<String> reqValueList = new ArrayList<>();
		reqValueList.add(reqDto.getCode() == null ? "" : reqDto.getCode());                    //Code
		reqValueList.add(reqDto.getNumber() == null ? "" : reqDto.getNumber());                //Number
		reqValueList.add(reqDto.getPhoneType() == null ? "" : reqDto.getPhoneType());          //PhoneType
		
		api.setReqValueList(reqValueList);
		api.setRequestBodyData(); 
					
		Logger.log("addCustomerPhone Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname, null, Logger.DEBUG, groupId);

		// Insert into Audit
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 apiName
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult "+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}

		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi response:"+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(res);
					Logger.log("addCustomerPhone Response 1078 line no :"+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
					    JSONObject dataObj = parsedResponse.optJSONObject("data");
						Logger.log("addCustomerPhone Response 1081 line no :"+dataObj, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					    if (dataObj != null) {
					        apiRespMsg = "SUCCESS";
					        apiStatus = "S";

					        respResult.put("statusCode", "200");
					        respResult.put("isSuccess", "true");

					        // Extract all fields from "data"
					        respResult.put("id", String.valueOf(dataObj.optInt("id")));
					        respResult.put("phoneType", dataObj.optString("phoneType"));
					        respResult.put("code", dataObj.optString("code"));
					        respResult.put("number", dataObj.optString("number"));
							Logger.log("addCustomerPhone Response 1094 line no :"+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
						    } else {
								handleErrorResponse(parsedResponse, respResult);
						    }
					}else {
					    apiRespMsg = "FAILED";
					    apiStatus = "F";
					}
					} catch (Exception t) {
					Logger.log("Error parsing response for addCustomerPhone", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
			}

			// Update Audit
			int insertaddCustomerPhone = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			Logger.log("Update executed successfully. Rows affected: " + updateData, "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			try {
				insertaddCustomerPhone = integContrl.updateWizzApiDetails(updateData);
				Logger.log("addCustomerPhone Response 1118 line no :"+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	/**
	 * This Method handles WizzFinancial Remove a phone API Integrations. 
	 * Remove a phone
	 */

	public HashMap<String, String> deleteCustomerPhone(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "",  apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "DELETE_CUSTOMER_PHONE";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialDeleteCustomerPhoneIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		 if (!"Y".equals(api.getIntgCallFlag())) {
				respResult.put("intgCallFlag", api.getIntgCallFlag());
				respResult.put("apiStatus", apiStatus);
				respResult.put("apiRespMsg", apiRespMsg);
				return respResult;
			}

		api.setReqMethod("DELETE");
		api.setPostQueryParamFlag(false);

		// Fetch Access Token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		readTimeOut = getPropVal(groupId, readTimedOut);
		connectionTimeOut = getPropVal(groupId, connectionTimedOut);

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("deleteCustomerPhone after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

		api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), reqDto.getPhoneId()));
		
		// Request body
//		ArrayList<String> reqValueList = new ArrayList<>();
//		reqValueList.add(reqDto.getPhoneId() == null ? "" : reqDto.getPhoneId());              //PhoneId
//		api.setReqValueList(reqValueList);
		api.setRequestBodyData();
		Logger.log("deleteCustomerPhone Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java",logname, null, Logger.DEBUG, groupId);
		
		// Insert into Audit
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
					
		customerData.add(groupId);              	//0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 apiName
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); 
		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult :"+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi response:"+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse :"+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
					    apiRespMsg = "SUCCESS";
					    apiStatus = "S";

					    respResult.put("statusCode", "200");
					    respResult.put("isSuccess", "true");
					    respResult.put("message", "Customer Phone deleted successfully.");
					} else {
					    apiRespMsg = "FAILED";
					    apiStatus = "F";

					    respResult.put("statusCode", "400");
					    respResult.put("status", "FAILED");
					    respResult.put("message", "Failed to delete customer Phone.");

					    handleErrorResponse(parsedResponse, respResult);
					}
					Logger.log("After respResult: " + respResult, "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
				} catch (Exception t) {
					Logger.log("Error parsing response for deleteCustomerPhone", "WizzFinancialIntegrations.java",logname, t, Logger.CRITICAL, groupId);
				}
			}

			// Update Audit
			int insertdeleteCustomerPhone = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			Logger.log("After updateData: " + updateData, "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			try {
				insertdeleteCustomerPhone = integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertdeleteCustomerPhone: " + insertdeleteCustomerPhone, "IntegWizzFinancialIntegrationsrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	/**
	 * This Method handles WizzFinancial Add an identity document to an individual
	 * API Integrations. Add an identity document to an individual
	 */
	public HashMap<String, String> addCustomerIdentityDocument(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "ADD_CUSTOMER_IDENTITY_DOCUMENT";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialAddCustomerIdentityDocumentIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("POST");
		api.setPostQueryParamFlag(false); // send query params

		// Fetch Access Token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		readTimeOut = getPropVal(groupId, readTimedOut);
		connectionTimeOut = getPropVal(groupId, connectionTimedOut);

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("addCustomerIdentityDocument after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		
        api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), reqDto.getCustomerReference()));

		// Request body
		ArrayList<String> reqValueList = new ArrayList<>();
		reqValueList.add(reqDto.getDocumentNumber() == null ? "" : reqDto.getDocumentNumber());  //DocumentNumber
		reqValueList.add(reqDto.getDocumentType() == null ? "" : reqDto.getDocumentType());      //DocumentType
		reqValueList.add(reqDto.getCountryIssued() == null ? "" : reqDto.getCountryIssued());    //CountryIssued
		reqValueList.add(reqDto.getIssuedDate() == null ? "" : reqDto.getIssuedDate());          //IssuedDate
		reqValueList.add(reqDto.getExpirationDate() == null ? "" : reqDto.getExpirationDate());  //ExpirationDate
				    
		api.setReqValueList(reqValueList);
		api.setRequestBodyData();

		Logger.log("addCustomerIdentityDocument Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java",logname, null, Logger.DEBUG, groupId);

		// Insert into Audit
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);               	//0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult:"+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}

		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi res: "+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
			    try {
			        JSONObject parsedResponse = new JSONObject(res);
			        Logger.log("After parsedResponse: " + parsedResponse,  "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

			        if (parsedResponse.optBoolean("isSuccess")) {

			            apiRespMsg = "SUCCESS";
			            apiStatus = "S";

			            JSONObject dataObj = parsedResponse.optJSONObject("data");

			            if (dataObj != null) {
			                respResult.put("id", dataObj.optString("id"));
			                respResult.put("documentType", dataObj.optString("documentType"));
			                respResult.put("documentNumber", dataObj.optString("documentNumber"));
			                respResult.put("issuedDate", dataObj.optString("issuedDate"));
			                respResult.put("expirationDate", dataObj.optString("expirationDate"));
			            }

			        } else {
			            respResult.put("statusCode", parsedResponse.optString("statusCode"));
			            respResult.put("message", parsedResponse.optString("message"));
			            apiStatus = "F";
			            apiRespMsg = "FAIL";
			        }

			    } catch (Exception t) {
			        Logger.log("Error parsing response for addCustomerIdentityDocument", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			    }
			}


			// Update Audit
			int insertaddCustomerIdentityDocument = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			Logger.log("After updateData: " + updateData, "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			try {
				insertaddCustomerIdentityDocument =	integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertaddCustomerIdentityDocument: " + insertaddCustomerIdentityDocument, "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	/**
	 * This Method handles WizzFinancial Update an Individual API Integrations.
	 * Update an Individual
	 */
	public HashMap<String, String> updateIndividualCustomer(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "UPDATE_INDIVIDUAL_CUSTOMER";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialUpdateIndividualCustomerIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		 if (!"Y".equals(api.getIntgCallFlag())) {
				respResult.put("intgCallFlag", api.getIntgCallFlag());
				respResult.put("apiStatus", apiStatus);
				respResult.put("apiRespMsg", apiRespMsg);
				return respResult;
			}

		api.setReqMethod("PATCH");
		api.setPostQueryParamFlag(false); // no query params, only path param

		// Fetch Access Token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		readTimeOut = getPropVal(groupId, readTimedOut);
		connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("X-HTTP-Method-Override", "PATCH");
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("updateIndividualCustomer after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

        api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), reqDto.getCustomerReference()));

		// Request body
		ArrayList<String> reqValueList = new ArrayList<>();
		reqValueList.add(reqDto.getOccupation() == null ? "" : reqDto.getOccupation());                //Occupation
		reqValueList.add(reqDto.getEmployerName() == null ? "" : reqDto.getEmployerName());            //EmployerName
		reqValueList.add(reqDto.getType() == null ? "" : reqDto.getType());                            //Type
	    reqValueList.add(reqDto.getUrl() == null ? "" : reqDto.getUrl());                              //Url
				    
		api.setReqValueList(reqValueList);
		api.setRequestBodyData();

		Logger.log("updateIndividualCustomer Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname, null, Logger.DEBUG, groupId);

		// Insert into Audit
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult: "+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi response: "+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse: "+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (parsedResponse.has("status")
							&& "success".equalsIgnoreCase(parsedResponse.getString("status"))) {
						apiRespMsg = "SUCCESS";
						apiStatus = "S";
						respResult.put("statusCode", parsedResponse.optInt("statusCode") + "");
						respResult.put("status", parsedResponse.optString("status"));
						respResult.put("message", parsedResponse.optString("message"));
					} else {
						handleErrorResponse(parsedResponse, respResult);
					}
				} catch (Exception t) {
					Logger.log("Error parsing response for updateIndividualCustomer", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
				}
			}

			// Update Audit
			int insertupdateIndividualCustomer = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			Logger.log("After updateData: " + updateData, "WizzFinancialIntegrations.java",  "updateIndividualCustomer",  null, Logger.CRITICAL, groupId);
			try {
				insertupdateIndividualCustomer = integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertupdateIndividualCustomer: " + insertupdateIndividualCustomer, "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	/**
	 * This Method handles WizzFinancial Add a beneficiary of type individual API
	 * Integrations. Add a beneficiary of type individual
	 */
	public HashMap<String, String> addBeneficiaryIndividual(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "ADD_BENEFICIARY_INDIVIDUAL";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialAddBeneficiaryIndividualIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		 if (!"Y".equals(api.getIntgCallFlag())) {
				respResult.put("intgCallFlag", api.getIntgCallFlag());
				respResult.put("apiStatus", apiStatus);
				respResult.put("apiRespMsg", apiRespMsg);
				return respResult;
			}

		api.setReqMethod("POST");
		api.setPostQueryParamFlag(false);

		// Fetch Access Token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}

		readTimeOut = getPropVal(groupId, readTimedOut);
		connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		
		api.setReqPropertyMap(headers);
		Logger.log("addBeneficiaryIndividual after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

        api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), reqDto.getCustomerReference()));

		// Request body
		ArrayList<String> reqValueList = new ArrayList<>();
		reqValueList.add(reqDto.getFirstName() == null ? "" : reqDto.getFirstName());            //FirstName
		reqValueList.add(reqDto.getMiddleName() == null ? "" : reqDto.getMiddleName());          //MiddleName
	    reqValueList.add(reqDto.getLastName() == null ? "" : reqDto.getLastName());              //LastName
		reqValueList.add(reqDto.getOccupation() == null ? "" : reqDto.getOccupation());          //Occupation
		reqValueList.add(reqDto.getEmployerName() == null ? "" : reqDto.getEmployerName());      //EmployerName
		reqValueList.add(reqDto.getGender() == null ? "" : reqDto.getGender());                  //Gender
		reqValueList.add(reqDto.getDateOfBirth() == null ? "" : reqDto.getDateOfBirth());        //DateOfBirth
		reqValueList.add(reqDto.getPlaceOfBirth() == null ? "" : reqDto.getPlaceOfBirth());      //PlaceOfBirth
		reqValueList.add(reqDto.getNationality() == null ? "" : reqDto.getNationality());        //Nationality
		reqValueList.add(reqDto.getId() == null ? "" : reqDto.getId());                          //Id
		reqValueList.add(reqDto.getDocumentNumber() == null ? "" : reqDto.getDocumentNumber());  //DocumentNumber
		reqValueList.add(reqDto.getDocumentType() == null ? "" : reqDto.getDocumentType());      //DocumentType
		reqValueList.add(reqDto.getCountryIssued() == null ? "" : reqDto.getCountryIssued());    //CountryIssued
		reqValueList.add(reqDto.getIssuedDate() == null ? "" : reqDto.getIssuedDate());          //IssuedDate
		reqValueList.add(reqDto.getExpirationDate() == null ? "" : reqDto.getExpirationDate());  //ExpirationDate
		reqValueList.add(reqDto.getContactEmail() == null ? "" : reqDto.getContactEmail());      //ContactEmail
		reqValueList.add(reqDto.getAddress1() == null ? "" : reqDto.getAddress1());              //Address1
		reqValueList.add(reqDto.getAddressType() == null ? "" : reqDto.getAddressType());        //getAddressType
		reqValueList.add(reqDto.getCountry() == null ? "" : reqDto.getCountry());                //Country
		reqValueList.add(reqDto.getCity() == null ? "" : reqDto.getCity());                      //City
		reqValueList.add(reqDto.getState() == null ? "" : reqDto.getState());                    //State
		reqValueList.add(reqDto.getZipCode() == null ? "" : reqDto.getZipCode());                //ZipCode
		reqValueList.add(reqDto.getCode() == null ? "" : reqDto.getCode());                      //Code
		reqValueList.add(reqDto.getNumber() == null ? "" : reqDto.getNumber());                  //Number
		reqValueList.add(reqDto.getPhoneType() == null ? "" : reqDto.getPhoneType());            //PhoneType
		reqValueList.add(reqDto.getType() == null ? "" : reqDto.getType());                      //Type
		reqValueList.add(reqDto.getUrl() == null ? "" : reqDto.getUrl());                        //Url
		reqValueList.add(reqDto.getCurrency() == null ? "" : reqDto.getCurrency());              //Currency
		reqValueList.add(reqDto.getCountry1() == null ? "" : reqDto.getCountry1());              //Country1
		reqValueList.add(reqDto.getSwiftCodeBic() == null ? "" : reqDto.getSwiftCodeBic());      //SwiftCodeBic
		reqValueList.add(reqDto.getBankName() == null ? "" : reqDto.getBankName());              //BankName
		reqValueList.add(reqDto.getBankAddress() == null ? "" : reqDto.getBankAddress());        //BankAddress
		reqValueList.add(reqDto.getAccountNumber() == null ? "" : reqDto.getAccountNumber());    //AccountNumber
		reqValueList.add(reqDto.getAccountName() == null ? "" : reqDto.getAccountName());        //AccountName
		reqValueList.add(reqDto.getAccountType() == null ? "" : reqDto.getAccountType());        //AccountType
		reqValueList.add(reqDto.getBranchName() == null ? "" : reqDto.getBranchName());          //BranchName
		reqValueList.add(reqDto.getIfsc() == null ? "" : reqDto.getIfsc());                      //Ifsc
				    
		api.setReqValueList(reqValueList);
		api.setRequestBodyData(); 

		Logger.log("addBeneficiaryIndividual Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname,null, Logger.DEBUG, groupId);

		// ---- AUDIT (same as your other methods) ----
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult: "+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi response: "+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse: "+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
					    JSONObject dataObj = parsedResponse.optJSONObject("data");
						Logger.log("After dataObj: "+dataObj, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					    if (dataObj != null) {
					        apiRespMsg = "SUCCESS";
					        apiStatus = "S";

					        respResult.put("statusCode", "200");
					        respResult.put("status", "SUCCESS");
					        // Extract data fields safely
					        respResult.put("customerReference", dataObj.optString("customerReference"));
					        respResult.put("bankAccountReference", dataObj.optString("bankAccountReference"));
					        respResult.put("cashPaymentMethodReference", dataObj.optString("cashPaymentMethodReference"));
					        respResult.put("walletPaymentMethodReference", dataObj.optString("walletPaymentMethodReference"));
					        respResult.put("isSuccess", String.valueOf(dataObj.optBoolean("isSuccess")));
					    } else {
					        handleErrorResponse(parsedResponse, respResult);
					    }
					} else {
					    apiRespMsg = "FAILED";
					    apiStatus = "F";
					    handleErrorResponse(parsedResponse, respResult);
					}
				} catch (Exception t) {
					Logger.log("Error parsing response for addBeneficiaryIndividual", "WizzFinancialIntegrations.java",logname, t, Logger.CRITICAL, groupId);
				}
			}

			// Update Audit
			int insertaddBeneficiaryIndividual = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			try {
				insertaddBeneficiaryIndividual = integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertaddBeneficiaryIndividual: " + insertaddBeneficiaryIndividual, "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	/**
	 * This Method handles WizzFinancial Get customer status reasons API
	 * Integrations. Get customer status reasons
	 */
	public HashMap<String, String> getCustomerStatusReasons(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "GET_CUSTOMER_STATUS_REASONS";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialGetCustomerStatusReasonsIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("GET");
		api.setPostQueryParamFlag(false);

		// Fetch Access Token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		readTimeOut = getPropVal(groupId, readTimedOut);
		connectionTimeOut = getPropVal(groupId, connectionTimedOut);

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("getCustomerStatusReasons after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

		// API URL
		String apiUrl = api.getApiUrl(); // Assuming URL comes from admin panel
		api.setApiUrl(apiUrl);

		Logger.log("getCustomerStatusReasons Request URL: " + apiUrl, "WizzFinancialIntegrations.java", logname, null, Logger.DEBUG, groupId);

		// Insert into Audit
		IntegrationsController intgContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);              	//1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

		int insertResult = -1;
		try {
			insertResult = intgContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult:"+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi response: "+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse: "+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
					    JSONArray dataArray = parsedResponse.optJSONArray("data");
						Logger.log("After dataArray: "+dataArray, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					    if (dataArray != null && dataArray.length() > 0) {
					        apiRespMsg = "SUCCESS";
					        apiStatus = "S";

					        respResult.put("statusCode", "200");
					        respResult.put("status", "SUCCESS");

					         JSONArray finalData = new JSONArray();
					         for (int i = 0; i < dataArray.length(); i++) {
					             JSONObject obj = dataArray.optJSONObject(i);

					             if (obj != null) {
					                 JSONObject item = new JSONObject();
					                 item.put("status", obj.optString("status"));
					                 item.put("reasons", obj.optJSONArray("reasons"));
					                 finalData.put(item);
					             }
					         }

					         JSONObject finalResponse = new JSONObject();
					         finalResponse.put("data", finalData);
					         respResult.put("responseData", finalResponse.toString());
					    } else {
					        handleErrorResponse(parsedResponse, respResult);
					    }
					} else {
					    apiRespMsg = "FAILED";
					    apiStatus = "F";
					    handleErrorResponse(parsedResponse, respResult);
					}
					Logger.log("After respResult:"+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				} catch (Exception t) {
					Logger.log("Error parsing response for getCustomerStatusReasons", "WizzFinancialIntegrations.java",logname, t, Logger.CRITICAL, groupId);
				}
			}

			// Update Audit
			int insertCustomerStatusReasons = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			try {
				insertCustomerStatusReasons = intgContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertCustomerStatusReasons: " + insertCustomerStatusReasons,  "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	/**
	 * This Method handles WizzFinancial Add a new bank account API Integrations.
	 * Add a new bank account
	 */
	public HashMap<String, String> addBankAccount(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "ADD_BANK_ACCOUNT";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialAddBankAccountIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("POST");
		api.setPostQueryParamFlag(false);

		// Fetch Access Token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}
		readTimeOut = getPropVal(groupId, readTimedOut);
		connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("addBankAccount after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

		// Prepare flat request value list
		ArrayList<String> reqValueList = new ArrayList<>();

		reqValueList.add(reqDto.getCustomerReference() == null ? "" : reqDto.getCustomerReference());    //getCustomerReference
		reqValueList.add(reqDto.getCurrency() == null ? "" : reqDto.getCurrency());                      //getCurrency
	    reqValueList.add(reqDto.getCountry() == null ? "" : reqDto.getCountry());                        //Country
	    reqValueList.add(reqDto.getSwiftCodeBic() == null ? "" : reqDto.getSwiftCodeBic());              //getSwiftCodeBic
	    reqValueList.add(reqDto.getBankName() == null ? "" : reqDto.getBankName());                      //getBankName
	    reqValueList.add(reqDto.getBankAddress() == null ? "" : reqDto.getBankAddress());                //getBankAddress
	    reqValueList.add(reqDto.getAccountNumber() == null ? "" : reqDto.getAccountNumber());            //getAccountNumber
	    reqValueList.add(reqDto.getAccountName() == null ? "" : reqDto.getAccountName());                //getAccountName
	    reqValueList.add(reqDto.getAccountType() == null ? "" : reqDto.getAccountType());                //getAccountType
	    reqValueList.add(reqDto.getBranchName() == null ? "" : reqDto.getBranchName());                  //getBranchName
	    reqValueList.add(reqDto.getIfsc() == null ? "" : reqDto.getIfsc());                              //getIfsc

		api.setReqValueList(reqValueList);
		api.setRequestBodyData();

		Logger.log("addBankAccount Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname, null,Logger.DEBUG, groupId);

		// ---- AUDIT ----
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult: "+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi response: "+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse: "+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
					    JSONObject dataObj = parsedResponse.optJSONObject("data");
					    Logger.log("After dataObj: "+dataObj, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					    if (dataObj != null) {
					        apiRespMsg = "SUCCESS";
					        apiStatus = "S";

					        respResult.put("statusCode", "200");
					        respResult.put("status", "SUCCESS");

					        //  Extract top-level data fields
					        respResult.put("bankAccountReference", dataObj.optString("bankAccountReference"));
					        respResult.put("customerReference", dataObj.optString("customerReference"));
					        respResult.put("currency", dataObj.optString("currency"));
					        respResult.put("country", dataObj.optString("country"));
					        respResult.put("active", String.valueOf(dataObj.optBoolean("active")));
					        respResult.put("validated", String.valueOf(dataObj.optBoolean("validated")));

					        //  Extract nested "fields" object (if present)
					        JSONObject fieldsObj = dataObj.optJSONObject("fields");
					        if (fieldsObj != null) {
					            respResult.put("swiftCodeBic", fieldsObj.optString("swiftCodeBic"));
					            respResult.put("bankName", fieldsObj.optString("bankName"));
					            respResult.put("bankAddress", fieldsObj.optString("bankAddress"));
					            respResult.put("accountNumber", fieldsObj.optString("accountNumber"));
					            respResult.put("accountName", fieldsObj.optString("accountName"));
					            respResult.put("accountType", fieldsObj.optString("accountType"));
					            respResult.put("branchName", fieldsObj.optString("branchName"));
					            respResult.put("ifsc", fieldsObj.optString("ifsc"));
					        }
					    } else {
					        handleErrorResponse(parsedResponse, respResult);
					    }
					} else {
					    apiRespMsg = "FAILED";
					    apiStatus = "F";
					    handleErrorResponse(parsedResponse, respResult);
					}
			        Logger.log("After respResult filling: "+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				} catch (Exception t) {
					Logger.log("Error parsing response for addBankAccount", "WizzFinancialIntegrations.java", logname,t, Logger.CRITICAL, groupId);
				}
			}

			// Update Audit
			int insertaddBankAccount = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			try {
				insertaddBankAccount = integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertaddBankAccount: " + insertaddBankAccount,  "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	/**
	 * This Method handles WizzFinancial Remove a bank account API Integrations.
	 * Remove a bank account
	 */
	public HashMap<String, String> deleteBankAccount(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "DELETE_BANK_ACCOUNT";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialDeleteBankAccountIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("DELETE");
		api.setPostQueryParamFlag(false);

		// Fetch Access Token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		// API properties
		IntegrationsController intgContrl = new IntegrationsController();
		HashMap<String, String> propMap = new HashMap<>();
		try {
			propMap = intgContrl.getApiPropDetails(groupId, apiName);
		} catch (Throwable t) {
			Logger.log("4007 Error in getApiPropDetails()", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
		}

		if (propMap != null && !propMap.isEmpty()) {
			readTimeOut = getPropVal(groupId, readTimedOut);
			connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		} else {
			Logger.log("deleteBankAccount properties not found", "WizzFinancialIntegrations.java", logname, null,Logger.DEBUG, groupId);
		}

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("deleteBankAccount after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

		api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), reqDto.getCustomerReference(),reqDto.getBankAccountReference()));
		
//		ArrayList<String> reqValueList = new ArrayList<String>();	
//		reqValueList.add(reqDto.getCustomerReference() == null ? "" : reqDto.getCustomerReference());         //CustomerReference
//		reqValueList.add(reqDto.getBankAccountReference() == null ? "" : reqDto.getBankAccountReference());   //BankAccountReference
//		api.setReqValueList(reqValueList);

		api.setRequestBodyData();
		Logger.log("deleteBankAccount Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname, null,Logger.DEBUG, groupId);

		// Insert into Audit
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId

		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult: "+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi response:"+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse:"+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
					    apiRespMsg = "SUCCESS";
					    apiStatus = "S";

					    respResult.put("statusCode", "200");
					    respResult.put("isSuccess", "true");
					    respResult.put("message", "Delete Bank Account deleted successfully.");
					} else {
					    apiRespMsg = "FAILED";
					    apiStatus = "F";

					    respResult.put("statusCode", "400");
					    respResult.put("status", "FAILED");
					    respResult.put("message", "Failed to delete customer address.");

					    handleErrorResponse(parsedResponse, respResult);
					}
					Logger.log("After respResult: "+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				} catch (Exception t) {
					Logger.log("Error parsing response for deleteBankAccount", "WizzFinancialIntegrations.java",logname, t, Logger.CRITICAL, groupId);
				}
			}

			// Update Audit
			int insertdeleteBankAccount = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			try {
				insertdeleteBankAccount = integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertdeleteBankAccount: " + insertdeleteBankAccount,  "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	/**
	 * This Method handles WizzFinancial Validate a bank account API Integrations.
	 * Validate a bank account
	 */
	public HashMap<String, String> validateBankAccount(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "VALIDATE_BANK_ACCOUNT";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialValidateBankAccountIntegration";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("POST");
		api.setPostQueryParamFlag(false);

		// ---- Fetch Access Token ----
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		// ---- API properties ----
		IntegrationsController intgCntrl = new IntegrationsController();
		HashMap<String, String> propMap = new HashMap<>();
		try {
			propMap = intgCntrl.getApiPropDetails(groupId, apiName);
		} catch (Throwable t) {
			Logger.log("4007 Error in getApiPropDetails()", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
		}

		if (propMap != null && !propMap.isEmpty()) {
			readTimeOut = getPropVal(groupId, readTimedOut);
			connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		} else {
			Logger.log("validateBankAccount properties not found", "WizzFinancialIntegrations.java", logname, null,Logger.DEBUG, groupId);
		}

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("validateBankAccount after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

		api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), reqDto.getBankAccountReference()));

		// Request body
	    ArrayList<String> reqValueList = new ArrayList<>();
		reqValueList.add(reqDto.getCode() == null ? "" : reqDto.getCode());                                 //Code
		reqValueList.add(reqDto.getAmount() == null ? "" : reqDto.getAmount());                             //Amount
				    
		api.setReqValueList(reqValueList);
		api.setRequestBodyData(); 

		Logger.log("validateBankAccount Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname, null,Logger.DEBUG, groupId);

		// ---- AUDIT ----
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult: "+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		// ---- Execute ----
		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi response :"+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse: "+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
					    apiRespMsg = "SUCCESS";
					    apiStatus = "S";

					    respResult.put("statusCode", "200");
					    respResult.put("isSuccess", String.valueOf(parsedResponse.getBoolean("isSuccess")));
					} else {
					    apiRespMsg = "FAILED";
					    apiStatus = "F";
					    handleErrorResponse(parsedResponse, respResult);
					}
					Logger.log("After respResult:"+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				} catch (Exception t) {
					Logger.log("Error parsing response for validateBankAccount", "WizzFinancialIntegrations.java",logname, t, Logger.CRITICAL, groupId);
				}
			}

			// Update Audit
			int insertvalidateBankAccount = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			try {
				insertvalidateBankAccount =	integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertvalidateBankAccount: " + insertvalidateBankAccount,  "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}

	/**
	 * This Method handles WizzFinancial Quote API API Integrations. Quote API
	 */
	public HashMap<String, String> createQuote(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "QUOTE_API";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialCreateQuoteIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("POST");
		api.setPostQueryParamFlag(false);

		// ---- Fetch Access Token ----
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		// ---- API properties ----
		IntegrationsController intgCntrl = new IntegrationsController();
		HashMap<String, String> propMap = new HashMap<>();
		try {
			propMap = intgCntrl.getApiPropDetails(groupId, apiName);
		} catch (Throwable t) {
			Logger.log("4007 Error in getApiPropDetails()", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
		}

		if (propMap != null && !propMap.isEmpty()) {
			readTimeOut = getPropVal(groupId, readTimedOut);
			connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		} else {
			Logger.log("createQuote properties not found", "WizzFinancialIntegrations.java", logname, null,Logger.DEBUG, groupId);
		}

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// ---- Headers ----
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("createQuote after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

		// ---- URL ----
		String apiUrl = api.getApiUrl();
		api.setApiUrl(apiUrl);
		
		// Request body
		ArrayList<String> reqValueList = new ArrayList<>();
		reqValueList.add(reqDto.getOriginalCurrency() == null ? "" : reqDto.getOriginalCurrency());    //OriginalCurrency
		reqValueList.add(reqDto.getSettledCurrency() == null ? "" : reqDto.getSettledCurrency());      //SettledCurrency
		reqValueList.add(reqDto.getOriginalAmount() == null ? "" : reqDto.getOriginalAmount());        //OriginalAmount
		reqValueList.add(reqDto.getSettledAmount() == null ? "" : reqDto.getSettledAmount());          //SettledAmount
		reqValueList.add(reqDto.getPayoutPaymentType() == null ? "" : reqDto.getPayoutPaymentType());  //PayoutPaymentType
				    
		api.setReqValueList(reqValueList);
		api.setRequestBodyData();
		
		Logger.log("createQuote Request url: " + api.getApiUrl(), "WizzFinancialIntegrations.java", logname,null, Logger.DEBUG, groupId);
		Logger.log("createQuote Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname,null, Logger.DEBUG, groupId);

		// ---- Insert Audit ----
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult:"+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		// ---- Execute ----
		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi response: "+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse: "+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (parsedResponse.has("quoteId")) { // success indicator since there's no isSuccess key
					    apiRespMsg = "SUCCESS";
					    apiStatus = "S";

					    respResult.put("statusCode", "200");
					    respResult.put("status", "SUCCESS");

					    //  Extract all fields directly from the root JSON
					    respResult.put("quoteId", parsedResponse.optString("quoteId"));
					    respResult.put("originalCurrency", parsedResponse.optString("originalCurrency"));
					    respResult.put("settledCurrency", parsedResponse.optString("settledCurrency"));
					    respResult.put("originalAmount", String.valueOf(parsedResponse.optDouble("originalAmount")));
					    respResult.put("settledAmount", String.valueOf(parsedResponse.optDouble("settledAmount")));
					    respResult.put("fxRate", String.valueOf(parsedResponse.optDouble("fxRate")));
					    respResult.put("createdAt", parsedResponse.optString("createdAt"));
					    
					} else {
					    apiRespMsg = "FAILED";
					    apiStatus = "F";
					    handleErrorResponse(parsedResponse, respResult);
					}
					Logger.log("After respResult: "+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				} catch (Exception t) {
					Logger.log("Error parsing response for createQuote", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
				}
			}

			// Update Audit
			int insertcreateQuote = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			Logger.log("Update executed filled for createQuote " + updateData,  "WizzFinancialIntegrations.java",  "addBankAccount",  null, Logger.CRITICAL, groupId);
			try {
				insertcreateQuote = integContrl.updateWizzApiDetails(updateData);
				Logger.log("Update executed successfully createQuote: " + insertcreateQuote,  "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}
	
	/**
	 * This Method handles WizzFinancial Add a new transfer with funding payment API Integrations.
	 * Add a new transfer with funding payment
	 */
	public HashMap<String, String> addNewTransferWithFundingPayment(WizzFinancialRequestDTO reqDto) {
	    HashMap<String, String> respResult = new HashMap<>();
	    String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
	    String apiName = "ADD_TRANSFER_WITH_FUNDING_PAYMENT";
	    String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
	    String logname = apiName + "_WizzFinancialTransferPaymentIntegrations";

	    APIHandler api = new APIHandler(groupId, apiName);
	    api.getIntegrationDetails(api.getGroupId(), api.getApiName());

	    if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

	    api.setReqMethod("POST");
	    api.setPostQueryParamFlag(false);

	    // Fetch Access Token
	    try {
	        HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
	                reqDto.getGroupId(), reqDto.getUserId());
	        Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	        if (tokenMap != null && tokenMap.containsKey("access_token")) {
	            reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
	        }
	    } catch (Throwable t) {
	        Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	    }

	    // API properties
	    IntegrationsController intgCntrl = new IntegrationsController();
	    HashMap<String, String> propMap = new HashMap<>();
	    try {
	        propMap = intgCntrl.getApiPropDetails(groupId, apiName);
	    } catch (Throwable t) {
	        Logger.log("4007 Error in getApiPropDetails()", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	    }

	    if (propMap != null && !propMap.isEmpty()) {
			readTimeOut = getPropVal(groupId, readTimedOut);
			connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		} else {
			Logger.log("NewTransferWithFundingPayment properties not found", "WizzFinancialIntegrations.java", logname, null,Logger.DEBUG, groupId);
		}

	    api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
	    api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

	    // Headers
	    HashMap<String, String> headers = new HashMap<>();
	    headers.put("Content-Language", "en-US");
	    headers.put("Charset", "UTF-8");
	    headers.put("Content-Type", "application/json");
	    headers.put("Accept", "application/json");
	    headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
	    api.setReqPropertyMap(headers);
		Logger.log("NewTransferWithFundingPayment after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

	 // Request body
	 ArrayList<String> reqValueList = new ArrayList<>();
	 reqValueList.add(reqDto.getPaymentExternalReference() == null ? "" : reqDto.getPaymentExternalReference()); //PaymentExternalReference
	 reqValueList.add(reqDto.getSourcePaymentMethod() == null ? "" : reqDto.getSourcePaymentMethod());           //SourcePaymentMethod
	 reqValueList.add(reqDto.getTargetPaymentMethod() == null ? "" : reqDto.getTargetPaymentMethod());           //TargetPaymentMethod
	 reqValueList.add(reqDto.getOriginatorReference() == null ? "" : reqDto.getOriginatorReference());           //OriginatorReference
	 reqValueList.add(reqDto.getSourcePaymentMethodReference() == null ? "" : reqDto.getSourcePaymentMethodReference()); //SourcePaymentMethodReference
	 reqValueList.add(reqDto.getOriginalAmount() == null ? "" : reqDto.getOriginalAmount());                     //OriginalAmount
	 reqValueList.add(reqDto.getOriginalCurrency() == null ? "" : reqDto.getOriginalCurrency());                 //OriginalCurrency
	 reqValueList.add(reqDto.getBeneficiaryReference() == null ? "" : reqDto.getBeneficiaryReference());         //BeneficiaryReference
	 reqValueList.add(reqDto.getTargetPaymentMethodReference() == null ? "" : reqDto.getTargetPaymentMethodReference());  //TargetPaymentMethodReference
	 reqValueList.add(reqDto.getSettledAmount() == null ? "" : reqDto.getSettledAmount());                       //SettledAmount
	 reqValueList.add(reqDto.getProcessingFee() == null ? "" : reqDto.getProcessingFee());                       //ProcessingFee
	 reqValueList.add(reqDto.getSettledCurrency() == null ? "" : reqDto.getSettledCurrency());                   //SettledCurrency
	 reqValueList.add(reqDto.getPaymentReason() == null ? "" : reqDto.getPaymentReason());                       //PaymentReason
	 reqValueList.add(reqDto.getDescription() == null ? "" : reqDto.getDescription());                           //Description
	 reqValueList.add(reqDto.getQuoteId() == null ? "" : reqDto.getQuoteId());                                   //QuoteId
	 reqValueList.add(reqDto.getSourceOfFunds() == null ? "" : reqDto.getSourceOfFunds());                       //SourceOfFunds
	 reqValueList.add(reqDto.getEntitiesRelationship() == null ? "" : reqDto.getEntitiesRelationship());         //EntitiesRelationship
	 		    
	 api.setReqValueList(reqValueList);
	 api.setRequestBodyData();

	 Logger.log("NewTransferWithFundingPayment Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname, null, Logger.DEBUG, groupId);

	    // Insert into Audit
	 IntegrationsController integContrl = new IntegrationsController();
	    ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

	    int insertResult = -1;
	    try {
	        insertResult = integContrl.insertWizzApiDetails(customerData);
	        Logger.log("After insertResult:"+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	    } catch (Throwable t) {
	        Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	    }

	    String res = "";
	    if (insertResult > 0) {
	        if ("N".equals(api.getStopFlag())) {
	            res = api.executeApi();
				Logger.log("After executeApi reponse:"+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	        }

	        if (res != null && !res.isEmpty()) {
	            try {
	            	JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse: "+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	            	if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
	            	    apiRespMsg = "SUCCESS";
	            	    apiStatus = "S";

	            	    respResult.put("statusCode", "200");
	            	    respResult.put("isSuccess", "true");

	            	    respResult.put("paymentReference", parsedResponse.optString("paymentReference"));
	            	    respResult.put("workflowId", parsedResponse.optString("workflowId"));
	            	    respResult.put("workflowReference", parsedResponse.optString("workflowReference"));
	            	} else {
	            	    apiRespMsg = "FAILED";
	            	    apiStatus = "F";
	            	    handleErrorResponse(parsedResponse, respResult);
	            	}
					Logger.log("After respResult:"+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	            } catch (Exception t) {
	                Logger.log("Error parsing response for addNewTransferWithFundingPayment", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	            }
	        }
	     // Update Audit
	        int insertaddNewTransferWithFundingPayment = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
	        try {
	        	insertaddNewTransferWithFundingPayment =  integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertaddNewTransferWithFundingPayment: " + insertaddNewTransferWithFundingPayment,  "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
	        } catch (Throwable t) {
	            Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
	        }
	    }

	    respResult.put("intgCallFlag", api.getIntgCallFlag());
	    respResult.put("apiStatus", apiStatus);
	    respResult.put("apiRespMsg", apiRespMsg);
	    return respResult;
	}

	/**
	 * This Method handles WizzFinancial Get details of a payment API Integrations.
	 * Get details of a payment
	 */
	public HashMap<String, String> getPaymentDetails(WizzFinancialRequestDTO reqDto) {
	    HashMap<String, String> respResult = new HashMap<>();
	    String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
	    String apiName = "GET_PAYMENT_DETAILS";
	    String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
	    String logname = apiName + "_WizzFinancialGetPaymentDetailsIntegrations";

	    APIHandler api = new APIHandler(groupId, apiName);
	    api.getIntegrationDetails(api.getGroupId(), api.getApiName());

	    if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

	    api.setReqMethod("GET");
	    api.setPostQueryParamFlag(false);

	    // Fetch Access Token
	    try {
	        HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
	                reqDto.getGroupId(), reqDto.getUserId());
	        Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	        if (tokenMap != null && tokenMap.containsKey("access_token")) {
	            reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
	        }
	    } catch (Throwable t) {
	        Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	    }

	    // API properties
	    IntegrationsController intgCntrl = new IntegrationsController();
	    HashMap<String, String> propMap = new HashMap<>();
	    try {
	        propMap = intgCntrl.getApiPropDetails(groupId, apiName);
	    } catch (Throwable t) {
	        Logger.log("4007 Error in getApiPropDetails()", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	    }

	    if (propMap != null && !propMap.isEmpty()) {
			readTimeOut = getPropVal(groupId, readTimedOut);
			connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		} else {
			Logger.log("getPaymentDetails properties not found", "WizzFinancialIntegrations.java", logname, null,Logger.DEBUG, groupId);
		}

	    api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
	    api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

	 // Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("getPaymentDetails after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

		api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), reqDto.getPaymentReference()));

	    api.setRequestBodyData();
		Logger.log("getPaymentDetails Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname, null, Logger.DEBUG, groupId);
			
	    // Insert into Audit
		IntegrationsController integContrl = new IntegrationsController();
	    ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);	                 //0 groupId
		customerData.add(user_Id);	                 //1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId

	    int insertResult = -1;
	    try {
	        insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult: "+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	    } catch (Throwable t) {
	        Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	    }

	    String res = "";
	    if (insertResult > 0) {
	        if ("N".equals(api.getStopFlag())) {
	            res = api.executeApi();
				Logger.log("After executeApi reponse:"+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	        }

	        if (res != null && !res.isEmpty()) {
	            try {
	            	JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse:"+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	            	if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
	            	    JSONObject dataObj = parsedResponse.optJSONObject("data");
	        			Logger.log("After dataObj:"+dataObj, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	            	    if (dataObj != null) {
	            	        apiRespMsg = "SUCCESS";
	            	        apiStatus = "S";

	            	        respResult.put("statusCode", "200");
	            	        respResult.put("isSuccess", "true");

	            	        //Extract all fields from "data"
	            	        respResult.put("paymentId", String.valueOf(dataObj.optInt("paymentId")));
	            	        respResult.put("paymentReference", dataObj.optString("paymentReference"));
	            	        respResult.put("paymentExternalReference", dataObj.optString("paymentExternalReference"));
	            	        respResult.put("paymentType", dataObj.optString("paymentType"));
	            	        respResult.put("paymentMethod", dataObj.optString("paymentMethod"));
	            	        respResult.put("paymentMethodType", dataObj.optString("paymentMethodType"));
	            	        respResult.put("paymentMethodReference", dataObj.optString("paymentMethodReference"));
	            	        respResult.put("partnerReference", dataObj.optString("partnerReference"));
	            	        respResult.put("partnerName", dataObj.optString("partnerName"));
	            	        respResult.put("originatorReference", dataObj.optString("originatorReference"));
	            	        respResult.put("originatorName", dataObj.optString("originatorName"));
	            	        respResult.put("originalAmount", String.valueOf(dataObj.optDouble("originalAmount")));
	            	        respResult.put("originalCurrency", dataObj.optString("originalCurrency"));
	            	        respResult.put("beneficiaryReference", dataObj.optString("beneficiaryReference"));
	            	        respResult.put("beneficiaryName", dataObj.optString("beneficiaryName"));
	            	        respResult.put("preSettledAmount", String.valueOf(dataObj.optDouble("preSettledAmount")));
	            	        respResult.put("settledAmount", String.valueOf(dataObj.opt("settledAmount")));
	            	        respResult.put("settledCurrency", dataObj.optString("settledCurrency"));
	            	        respResult.put("paymentStatus", dataObj.optString("paymentStatus"));
	            	        respResult.put("paymentReason", dataObj.optString("paymentReason"));
	            	        respResult.put("description", dataObj.optString("description"));
	            	        respResult.put("paymentStatusReason", dataObj.optString("paymentStatusReason"));
	            	        respResult.put("timeStamp", dataObj.optString("timeStamp"));
	            	        respResult.put("sourceOfFunds", dataObj.optString("sourceOfFunds"));
	            	        respResult.put("entitiesRelationship", dataObj.optString("entitiesRelationship"));
	            	    } else {
	            	        handleErrorResponse(parsedResponse, respResult);
	            	    }
	            	} else {
	            	    apiRespMsg = "FAILED";
	            	    apiStatus = "F";
	            	    handleErrorResponse(parsedResponse, respResult);
	            	}
					Logger.log("After respResult:"+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	            } catch (Exception t) {
	                Logger.log("Error parsing response for getPaymentDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	            }
	        }

	     // Update Audit
	        int insertgetPaymentDetails = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
	        try {
	        	insertgetPaymentDetails =  integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertgetPaymentDetails: " + insertgetPaymentDetails,  "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
	        } catch (Throwable t) {
	            Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
	        }
	    }

	    respResult.put("intgCallFlag", api.getIntgCallFlag());
	    respResult.put("apiStatus", apiStatus);
	    respResult.put("apiRespMsg", apiRespMsg);
	    return respResult;
	}
	
	/**
	 * This Method handles WizzFinancial Cancel a payment API Integrations.
	 * Cancel a payment
	 */
	public HashMap<String, String> cancelPayment(WizzFinancialRequestDTO reqDto) {
	    HashMap<String, String> respResult = new HashMap<>();
	    String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
	    String apiName = "CANCEL_PAYMENT";
	    String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
	    String logname = apiName + "_WizzFinancialCancelPaymentIntegrations";

	    APIHandler api = new APIHandler(groupId, apiName);
	    api.getIntegrationDetails(api.getGroupId(), api.getApiName());

	    if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

	    api.setReqMethod("POST");
	    api.setPostQueryParamFlag(false);

	    // Fetch Access Token
	    try {
	        HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
	                reqDto.getGroupId(), reqDto.getUserId());
	        Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	        if (tokenMap != null && tokenMap.containsKey("access_token")) {
	            reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
	        }
	    } catch (Throwable t) {
	        Logger.log("Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	    }

	    // API properties
	    IntegrationsController intgCntrl = new IntegrationsController();
	    HashMap<String, String> propMap = new HashMap<>();
	    try {
	        propMap = intgCntrl.getApiPropDetails(groupId, apiName);
	    } catch (Throwable t) {
	        Logger.log("Error in getApiPropDetails()", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	    }

	    if (propMap != null && !propMap.isEmpty()) {
			readTimeOut = getPropVal(groupId, readTimedOut);
			connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		} else {
			Logger.log("cancelPayment properties not found", "WizzFinancialIntegrations.java", logname, null,Logger.DEBUG, groupId);
		}

	    api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
	    api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

	    // Headers
	    HashMap<String, String> headers = new HashMap<>();
	    headers.put("Content-Language", "en-US");
	    headers.put("Charset", "UTF-8");
	    headers.put("Content-Type", "application/json");
	    headers.put("Accept", "application/json");
	    headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
	    api.setReqPropertyMap(headers);
		Logger.log("cancelPayment after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

		api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), reqDto.getPaymentReference()));

		ArrayList<String> reqValueList = new ArrayList<String>();
		reqValueList.add(reqDto.getCancellationReason() == null ? "" : reqDto.getCancellationReason());    //CancellationReason
		api.setReqValueList(reqValueList);
		api.setRequestBodyData();
	    Logger.log("cancelPayment Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java", logname, null, Logger.DEBUG, groupId);

	    // Insert into Audit
	    IntegrationsController integContrl = new IntegrationsController();
	    ArrayList<String> customerData = new ArrayList<String>();
		
		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

	    int insertResult = -1;
	    try {
	        insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult:"+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	    } catch (Throwable t) {
	        Logger.log("Error in insertWizzApiDetails insertResult"+insertResult, "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	    }

	    String res = "";
	    if (insertResult > 0) {
	        if ("N".equals(api.getStopFlag())) {
	            res = api.executeApi();
				Logger.log("After executeApi response: "+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	        }

	        if (res != null && !res.isEmpty()) {
	            try {
	            	JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse:"+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
					    apiRespMsg = "SUCCESS";
					    apiStatus = "S";

					    respResult.put("statusCode", "200");
					    respResult.put("isSuccess", "true");
					    respResult.put("message", "Delete Bank Account deleted successfully.");
					} else {
					    apiRespMsg = "FAILED";
					    apiStatus = "F";

					    respResult.put("statusCode", "400");
					    respResult.put("status", "FAILED");
					    respResult.put("message", "Failed to delete customer address.");

					    handleErrorResponse(parsedResponse, respResult);
					}
					Logger.log("After respResult: "+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
	            } catch (Exception t) {
	                Logger.log("Error parsing response for cancelPayment", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	            }
	        }

	     // Update Audit
	        int insertcancelPayment = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
	        try {
	        	insertcancelPayment = integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertcancelPayment: " + insertcancelPayment,  "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
	        } catch (Throwable t) {
	            Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
	        }
	    }

	    respResult.put("intgCallFlag", api.getIntgCallFlag());
	    respResult.put("apiStatus", apiStatus);
	    respResult.put("apiRespMsg", apiRespMsg);
	    return respResult;
	}
	
	
	public HashMap<String, String> downloadPaymentReceipt(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail", base64Encoded = "";
		String apiName = "DOWNLOAD_PAYMENT_RECEIPT";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialDownloadPaymentReceiptIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("GET");
		// Fetch Access Token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto, reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}

		// API properties
		IntegrationsController intgCntrl = new IntegrationsController();
		HashMap<String, String> propMap = new HashMap<>();
		try {
			propMap = intgCntrl.getApiPropDetails(groupId, apiName);
		} catch (Throwable t) {
			Logger.log("4007 Error in getApiPropDetails()", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}

		if (propMap != null && !propMap.isEmpty()) {
			readTimeOut = getPropVal(groupId, readTimedOut);
			connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		} else {
			Logger.log("downloadPaymentReceipt properties not found", "WizzFinancialIntegrations.java", logname, null,Logger.DEBUG, groupId);
		}

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Accept", "application/pdf");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("downloadPaymentReceipt after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

		api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), reqDto.getPaymentReference()));

		api.setRequestBodyData();

		Logger.log("downloadPaymentReceipt Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java",logname, null, Logger.DEBUG, groupId);
		
		String rootPath = EnvProperties.getValue("KYCDOCPATH");
		String fileNameS = "WizzFinancial_receipt.pdf";
		rootPath = rootPath+fileNameS;
		api.setKeyStorePath(rootPath.trim());
		
		// Insert into Audit
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();

		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
		
		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult: "+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi reponse: "+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}
		}

		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(res);

			if(res != null && res.trim().startsWith("%PDF")) {
			apiStatus = "S";
			try 
			{
		        byte[] pdfBytes = res.getBytes("ISO-8859-1");
		        Logger.log("pdfBytes ISO-8859-1: " + pdfBytes, "WizzFinancialIntegrations.java", logname, null, Logger.INFO, groupId);

		        // Save PDF
		        File pdfFile = new File(api.getKeyStorePath());
		        Logger.log("pdfFile: " +pdfFile, "WizzFinancialIntegrations.java", logname, null, Logger.INFO, groupId);

		        try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
		            fos.write(pdfBytes);
		        }
		        base64Encoded = Base64.getEncoder().encodeToString(pdfBytes);
		        Logger.log("PDF saved & Base64 created: " + api.getKeyStorePath(), "WizzFinancialIntegrations.java", logname, null, Logger.INFO, groupId);
				
//	            File pdfFile = new File(api.getKeyStorePath());
		     // Convert string back to binary
//	            if(pdfFile.exists())
//	            {
//	            	
//		            byte[] fileContent = new byte[(int) pdfFile.length()];
//		            try (FileInputStream fis = new FileInputStream(pdfFile)) {
//		                fis.read(fileContent);
//		            }
		        // Convert saved file → Base64
//		            base64Encoded = Base64.getEncoder().encodeToString(fileContent);
//	            }
	        } 
			catch (Throwable e) 
			{
				Logger.log("Error while reading pdf : " + api.getKeyStorePath(), "WizzFinancialIntegrations.java", apiName, e, Logger.CRITICAL, groupId);
	        }
		}
			// Update Audit
			int insertdownloadPaymentReceipt = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			try {
				insertdownloadPaymentReceipt = integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertdownloadPaymentReceipt: " + insertdownloadPaymentReceipt,  "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
			}

		respResult.put("intgCallFlag", api.getKeyStorePath());
		respResult.put("apiStatus", apiStatus);
		respResult.put("rawResponse", res);
		respResult.put("fileBase64", base64Encoded);   // PDF content
		return respResult;
	}

	
	public HashMap<String, String> addNewFile(WizzFinancialRequestDTO reqDto) {
		HashMap<String, String> respResult = new HashMap<>();
		String readTimeOut = "", connectionTimeOut = "", apiRespMsg = "" ,apiStatus = "Fail";
		String apiName = "ADD_NEW_FILE";
		String user_Id = reqDto.getUserId() == null ? "" : reqDto.getUserId();
		String groupId = reqDto.getGroupId() == null ? "" : reqDto.getGroupId();
		String reqType = reqDto.getRequestType() == null ? "" : reqDto.getRequestType();
		String logname = apiName + "_WizzFinancialAddNewFileIntegrations";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if (!"Y".equals(api.getIntgCallFlag())) {
			respResult.put("intgCallFlag", api.getIntgCallFlag());
			respResult.put("apiStatus", apiStatus);
			respResult.put("apiRespMsg", apiRespMsg);
			return respResult;
		}

		api.setReqMethod("POST");
		api.setPostQueryParamFlag(false);

		// Fetch Access Token
		try {
			HashMap<String, String> tokenMap = (HashMap<String, String>) getAccessToken(reqDto,reqDto.getAccessToken(),
					reqDto.getGroupId(), reqDto.getUserId());
			Logger.log("after getAccessToken:"+tokenMap, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			if (tokenMap != null && tokenMap.containsKey("access_token")) {
				reqDto.setAccessToken(tokenMap.getOrDefault("access_token", ""));
			}
		} catch (Throwable t) {
			Logger.log("4007 Error in getAccessToken", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}

		// API properties
		IntegrationsController intgCntrl = new IntegrationsController();
		HashMap<String, String> propMap = new HashMap<>();
		try {
			propMap = intgCntrl.getApiPropDetails(groupId, apiName);
		} catch (Throwable t) {
			Logger.log("4007 Error in getApiPropDetails()", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL, groupId);
		}

		if (propMap != null && !propMap.isEmpty()) {
			readTimeOut = getPropVal(groupId, readTimedOut);
			connectionTimeOut = getPropVal(groupId, connectionTimedOut);
		} else {
			Logger.log("addNewFile properties not found", "WizzFinancialIntegrations.java", logname, null,Logger.DEBUG, groupId);
		}

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

		// Headers
		HashMap<String, String> headers = new HashMap<>();
		headers.put("Content-Language", "en-US");
		headers.put("Charset", "UTF-8");
		headers.put("Content-Type", "application/json");
		headers.put("Accept", "application/json");
		headers.put("Authorization", "Bearer " + reqDto.getAccessToken());
		api.setReqPropertyMap(headers);
		Logger.log("addNewFile after header set :"+api.getReqPropertyMap(), "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);

		// Body (comes from JSP/backend as JSON string)
		ArrayList<String> reqValueList = new ArrayList<String>();			
	
	    reqValueList.add(reqDto.getEntityId() == null ? "" : reqDto.getEntityId());           //EntityId
	    reqValueList.add(reqDto.getEntityType() == null ? "" : reqDto.getEntityType());       //EntityType
	    reqValueList.add(reqDto.getDocumentType() == null ? "" : reqDto.getDocumentType());   //DocumentType

		api.setReqValueList(reqValueList);

		api.setRequestBodyData();

		Logger.log("addNewFile Request Body: " + api.getRequestBody(), "WizzFinancialIntegrations.java",logname, null, Logger.DEBUG, groupId);

		// Insert into Audit
		IntegrationsController integContrl = new IntegrationsController();
		ArrayList<String> customerData = new ArrayList<String>();

		customerData.add(groupId);	                //0 groupId
		customerData.add(user_Id);	                //1 userId
		customerData.add(reqType);					//2 reqType
		customerData.add(api.getRequestBody());		//3 request
		customerData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
		
		int insertResult = -1;
		try {
			insertResult = integContrl.insertWizzApiDetails(customerData);
			Logger.log("After insertResult:"+insertResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
		} catch (Throwable t) {
			Logger.log("Error in insertWizzApiDetails", "WizzFinancialIntegrations.java", logname, t, Logger.CRITICAL,groupId);
		}

		String res = "";
		if (insertResult > 0) {
			if ("N".equals(api.getStopFlag())) {
				res = api.executeApi();
				Logger.log("After executeApi: "+res, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
			}

			if (res != null && !res.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(res);
					Logger.log("After parsedResponse:"+parsedResponse, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
                    if (parsedResponse.has("isSuccess") && parsedResponse.getBoolean("isSuccess")) {
                     JSONObject dataObj = parsedResponse.optJSONObject("data");
     				Logger.log("After dataObj:"+dataObj, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
					if (dataObj != null) {
				        apiRespMsg = "SUCCESS";
				        apiStatus = "S";
				        respResult.put("statusCode", "200"); // or use parsedResponse.optString("statusCode") if available
//				        respResult.put("status", dataObj.optString("isSuccess"));
//				        respResult.put("customerReference", dataObj.optString("customerReference"));
//				        respResult.put("bank-account-reference", dataObj.optString("bankAccountReference"));
//				        respResult.put("cashPaymentMethodReference", dataObj.optString("cashPaymentMethodReference"));
//				        respResult.put("walletPaymentMethodReference", dataObj.optString("walletPaymentMethodReference"));
				    } else {
						handleErrorResponse(parsedResponse, respResult);
				    }
					Logger.log("After respResult: "+respResult, "WizzFinancialIntegrations.java", logname, null, Logger.CRITICAL, groupId);
				} else {
				    apiRespMsg = "FAILED";
				    apiStatus = "F";
				}
				} catch (Exception t) {
					Logger.log("Error parsing response for addNewFile", "WizzFinancialIntegrations.java",logname, t, Logger.CRITICAL, groupId);
				}
			}

			// Update Audit
			int insertaddNewFile = -1;
			ArrayList<String> updateData = new ArrayList<String>();
			updateData.add(groupId);            //0
			updateData.add(""+insertResult);	//1
			updateData.add(res.trim());		    //2
			updateData.add(apiStatus);        	//3
			try {
				insertaddNewFile = integContrl.updateWizzApiDetails(updateData);
				Logger.log("After insertaddNewFile: " + insertaddNewFile,  "WizzFinancialIntegrations.java",  logname,  null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				Logger.log("Error in updateWizzApiDetails", "WizzFinancialIntegrations.java", logname, t,Logger.CRITICAL, groupId);
			}
		}

		respResult.put("intgCallFlag", api.getIntgCallFlag());
		respResult.put("apiStatus", apiStatus);
		respResult.put("apiRespMsg", apiRespMsg);
		return respResult;
	}
	
}
