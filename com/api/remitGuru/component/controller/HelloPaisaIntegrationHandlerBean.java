package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.HelloPaisaIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(HelloPaisaIntegrationHandler.class)
public class HelloPaisaIntegrationHandlerBean  implements HelloPaisaIntegrationHandler{
	private  SessionContext sessionContext = null;

	HelloPaisaIntegration mgInt = new HelloPaisaIntegration();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getApiPropDetails(groupId, apiName);
	}
	
	public int insertHelloPaisaGetRate(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertHelloPaisaGetRate(exRateData);
	}
	
	public int updateHelloPaisaGetRate(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHelloPaisaGetRate(exRateData);
	}
	
	public int insertHelloPaisaCreateQuote(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertHelloPaisaCreateQuote(exRateData);
	}
	
	public int updateHelloPaisaCreateQuote(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHelloPaisaCreateQuote(exRateData);
	}	
	
public int insertHelloPaisaTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertHelloPaisaTransactionStatus(exRateData);
	}
	
	public int updateHelloPaisaTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHelloPaisaTransactionStatus(exRateData);
	}
	
	public int insertHelloPaisaTransactionDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertHelloPaisaTransactionDetails(exRateData);
	}
	
	public int updateHelloPaisaCancelTxn(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHelloPaisaCancelTxn(exRateData);
	}
	
	public int updateHelloPaisaConfirmTxnDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHelloPaisaConfirmTxnDtls(exRateData);
	}
	
	public int updateHelloPaisai2cDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHelloPaisai2cDataAndStatusCode(exRateData);
	}
	
	public int updateHelloPaisaBenefitDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateHelloPaisaBenefitDataAndStatusCode(exRateData);
	}
}
