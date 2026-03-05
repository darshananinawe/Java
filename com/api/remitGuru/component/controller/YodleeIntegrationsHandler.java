package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface YodleeIntegrationsHandler {
	
	HashMap<String, String> getApiPropDetails(String groupId, String apiName,Map<String, String> threadRequestAttributesAsMap);

	int insertYodleeCobData(ArrayList yodleeCOBData, Map<String, String> requestThreadAttributes);

	int updateCobrandDetails(ArrayList yodleeData, Map<String, String> requestThreadAttributes);

	ArrayList geACHAccDetails(String achAccId, String groupId, Map<String, String> requestThreadAttributes);
	
	public int insertYodleeData(ArrayList senderData, Map<String, String> requestThreadAttributes);
	
	public int updateYodleeData(ArrayList yodleeData, Map<String, String> requestThreadAttributes);

	public ArrayList getTxnYodleeData(String groupId, String userId, String achAccId, Map<String, String> requestThreadAttributes);
	
	public int getTxnYodleeAttemptCount(String groupId, String userId, String achAccId, Map<String, String> requestThreadAttributes);
	
	public int updateYodleeResponseData(ArrayList yodleeInfo, Map<String, String> requestThreadAttributes);
	
	int insertGenTokenData(ArrayList<String> exrateData, Map<String, String> threadRequestAttributesAsMap);

	int updateGenTokenData(ArrayList<String> exrateData, Map<String, String> threadRequestAttributesAsMap);

	int insertYodleeDtls(ArrayList<String> exrateData, Map<String, String> threadRequestAttributesAsMap);

	int updateYodleeCallbackResponseDtls(ArrayList<String> exrateData, Map<String, String> threadRequestAttributesAsMap);

	int insertGetVerifiedAccounts(ArrayList<String> exrateData, Map<String, String> threadRequestAttributesAsMap);

	int updateGetVerifiedAccounts(ArrayList<String> exrateData, Map<String, String> threadRequestAttributesAsMap);

	int insertGetAccountDetails(ArrayList<String> exrateData, Map<String, String> threadRequestAttributesAsMap);

	int updateGetAccountDetails(ArrayList<String> exrateData, Map<String, String> threadRequestAttributesAsMap);

	int insertYodProviderIdIntDtls(ArrayList<String> exrateData,Map<String, String> threadRequestAttributesAsMap);

	int updateYodProviderIdIntDtls(ArrayList<String> exrateData,Map<String, String> threadRequestAttributesAsMap);

	ArrayList<String[]> getProviderList(String groupId, String countryCode, String keyword,Map<String, String> threadRequestAttributesAsMap);
	
	ArrayList<String[]> getYodleeProviderDetails(String groupId, String countryCode, String providerId,Map<String, String> threadRequestAttributesAsMap);
	
	public int getYodleeAcctVerAttemptCount(String groupId, String userId, String achAccId, Map<String, String> requestThreadAttributes);
	
	ArrayList<String[]> getYodleeIdDetails(String groupId, String countryCode, String providerId,Map<String, String> threadRequestAttributesAsMap);
	
	int updateAchIdAgaintsYodleeId(ArrayList<String> exrateData,Map<String, String> threadRequestAttributesAsMap);

}
