package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.SessionContext;
import com.api.remitGuru.component.domain.TerrapayIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(TerrapayIntegrationHandler.class)
public class TerrapayIntegrationHandlerBean  implements TerrapayIntegrationHandler{
	private  SessionContext sessionContext = null;

	TerrapayIntegration terrapayIntegrations = new TerrapayIntegration();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.getApiPropDetails(groupId, apiName);
	}
	
	public int insertAccountStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.insertAccountStatus(exRateData);
	}
	
	public int updateAccountStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.updateAccountStatus(exRateData);
	}
	
	public int insertQuoteDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.insertQuoteDetails(exRateData);
	}
	
	public int insertTerrapayFetchRateDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.insertTerrapayFetchRateDtls(exRateData);
	}
	
	public int updateTerrapayFetchRateDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.updateTerrapayFetchRateDtls(exRateData);
	}
	
	public int updateQuoteDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.updateQuoteDetails(exRateData);
	}
	
	public int insertTransactionDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.insertTransactionDetails(exRateData);
	}
	
	public int updateTransactionDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.updateTransactionDetails(exRateData);
	}
	
	public int updateViewTransactionDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.updateViewTransactionDetails(exRateData);
	}
	
	public int insertCancelTxnReqDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.insertCancelTxnReqDetails(exRateData);
	}
	
	public int updateCancelTxnReqDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.updateCancelTxnReqDetails(exRateData);
	}
	
	public int insertTerrapayQuoteTxnDetails(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.insertTerrapayQuoteTxnDetails(txnData);
	}
	
	public int updateTerrapayTransactionDetails(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.updateTerrapayTransactionDetails(txnData);
	}
	
	public int updateTerrapayi2cDataAndStatusCode(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.updateTerrapayi2cDataAndStatusCode(txnData);
	}
	
	public int updateTerrapayBenefitDataAndStatusCode(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.updateTerrapayBenefitDataAndStatusCode(txnData);
	}
	
	public int updateTerrapayCancelTxn(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.updateTerrapayCancelTxn(txnData);
	}
	
	public int updateTerrapayTxnStatus(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return terrapayIntegrations.updateTerrapayTxnStatus(txnData);
	}
}
