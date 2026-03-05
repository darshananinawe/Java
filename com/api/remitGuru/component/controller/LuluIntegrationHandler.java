package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("rawtypes")
public interface LuluIntegrationHandler {

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertLuluData(ArrayList data, Map<String, String> requestThreadAttributes);

	public int updateLuluData(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getAccessToken(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getCodes(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> onBoarding(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getServiceCorridor(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getRates(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getMasterBanks(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getMasterBranches(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> createTransaction(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> createQuote(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> confirmTransaction(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> uaepassPresentation(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> lookup(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> checkAvailablity(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> enquireTransaction(ArrayList data, Map<String, String> requestThreadAttributes);
	
	public Map<String, Object> getLuluAPIDetails(ArrayList data, Map<String, String> requestThreadAttributes);

	public String getLuluCustomerNumber(ArrayList data, Map<String, String> requestThreadAttributes);

	public int updateLuluTransactionDetails(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> requestEkyc(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> lookupV2(ArrayList data, Map<String, String> requestThreadAttributes);
	
	public Map<String, Object> onBoardingV2(ArrayList data, Map<String, String> requestThreadAttributes);

}
