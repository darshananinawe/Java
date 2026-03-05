package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface WizzFinancialIntegrationsHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	public int insertWizzApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	public int updateWizzApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
}
