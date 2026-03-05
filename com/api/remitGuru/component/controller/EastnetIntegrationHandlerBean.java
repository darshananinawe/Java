package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.EastnetIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(EastnetIntegrationHandler.class)
public  class EastnetIntegrationHandlerBean  implements EastnetIntegrationHandler{
	private  SessionContext sessionContext = null;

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
