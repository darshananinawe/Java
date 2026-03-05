package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.controller.HblIntegrationHandler;
import com.api.remitGuru.component.domain.HblIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;

public class HblIntegrationHandlerBean  implements HblIntegrationHandler{

	HblIntegration mgInt = new HblIntegration();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getApiPropDetails(groupId, apiName);
	}
	
	public int insertHblFetchAccountTitle(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertHblFetchAccountTitle(exRateData);
	}
	
	public int updateHblFetchAccountTitle(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHblFetchAccountTitle(exRateData);
	}
	
	public int insertHblTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertHblTransactionStatus(exRateData);
	}
	
	public int updateHblTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHblTransactionStatus(exRateData);
	}
	
	public int insertHblCancelTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertHblCancelTransaction(exRateData);
	}
	
	public int updateHblCancelTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHblCancelTransaction(exRateData);
	}
	
	public int insertHblCreateTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertHblCreateTransaction(exRateData);
	}
	
	public int updateHblCreateTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHblCreateTransaction(exRateData);
	}
	
	public int updateHblTransactionDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHblTransactionDtls(exRateData);
	}
	
	public int insertHblTransactionDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertHblTransactionDtls(exRateData);
	}
	
	public int updateHbli2cDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHbli2cDataAndStatusCode(exRateData);
	}
	
	public int updateHblBenefitDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHblBenefitDataAndStatusCode(exRateData);
	}
	
	public int updateHblCancelTxn(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHblCancelTxn(exRateData);
	}
}
