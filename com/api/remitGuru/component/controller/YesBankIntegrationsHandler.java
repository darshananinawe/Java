package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface YesBankIntegrationsHandler {

	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	
	public int insertSaveRemitDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int updateSaveRemitDetails(ArrayList<String> insData, Map<String, String> threadRequestAttributesAsMap);
	
	public int insertTxnDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int updateTxnDetails(ArrayList<String> insData, Map<String, String> threadRequestAttributesAsMap);
	
	public int updateCheckTxnDetails(ArrayList<String> insData, Map<String, String> threadRequestAttributesAsMap);
	
	public int updateRemitterStatusDetails(ArrayList<String> insData, Map<String, String> threadRequestAttributesAsMap);
	
	public int updatePaymentNotificationDtls(ArrayList insData, Map<String, String> threadRequestAttributesAsMap);
	
	public int insertYesBankTransactionDtls(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
}
