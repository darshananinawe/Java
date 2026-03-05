package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface EastnetIntegrationHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	
	public int insertEastnetTransactionStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEastnetTransactionStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertEastnetCreateTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEastnetCreateTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertEastnetCreateTransactionOffline(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEastnetCreateTransactionOffline(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public String getAmlAndComplianceTxnAction(String groupId, String isAml, String isCompliance, Map<String, String> requestThreadAttributes);

	}
