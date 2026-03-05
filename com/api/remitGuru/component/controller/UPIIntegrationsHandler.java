package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface UPIIntegrationsHandler {

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertUPIData(ArrayList data, Map<String, String> requestThreadAttributes);

	public int updateUPIData(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> oauth2ClientHandshake(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getAccessToken(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> refreshToken(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> checkVPA(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> verifyVPAUsingLastMilesAPI(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getBankList(ArrayList data, Map<String, String> requestThreadAttributes);

//	public Map<String, Object> getAccountNumberListFromMobileNumberForM2P(ArrayList data, Map<String, String> requestThreadAttributes);
//
//	public Map<String, Object> m2pPayTransaction(ArrayList data, Map<String, String> requestThreadAttributes);
//
//	public Map<String, Object> transactionStatusEnquiry(ArrayList data, Map<String, String> requestThreadAttributes);

}
