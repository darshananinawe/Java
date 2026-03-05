package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.controller.EastnetIntegrationHandler;
import com.api.remitGuru.component.domain.EastnetIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;

public  class EastnetIntegrationHandlerBean  implements EastnetIntegrationHandler{

	EastnetIntegration mgInt = new EastnetIntegration();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getApiPropDetails(groupId, apiName);
	}
	
	
	public int insertEastnetTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertEastnetTransactionStatus(exRateData);
	}
	
	public int updateEastnetTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEastnetTransactionStatus(exRateData);
	}
	
	public int insertEastnetCreateTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertEastnetCreateTransaction(exRateData);
	}
		
	public int updateEastnetCreateTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEastnetCreateTransaction(exRateData);
	}
	
	public int insertEastnetCreateTransactionOffline(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertEastnetCreateTransactionOffline(exRateData);
	}
		
	public int updateEastnetCreateTransactionOffline(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEastnetCreateTransactionOffline(exRateData);
	}
	
	public String getAmlAndComplianceTxnAction(String groupId, String isAml, String isCompliance, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return mgInt.getAmlAndComplianceTxnAction(groupId,isAml,isCompliance);
 	}
}
