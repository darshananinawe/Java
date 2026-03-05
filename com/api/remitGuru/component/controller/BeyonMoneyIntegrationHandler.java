package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface BeyonMoneyIntegrationHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	
	public int insertBeyonMoneyUpdateSender(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateBeyonMoneyUpdateSender(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertBeyonMoneyAuthToken(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateBeyonMoneyAuthToken(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	}
