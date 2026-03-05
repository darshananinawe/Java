package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.EzRemitIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(EzRemitIntegrationHandler.class)
public class EzRemitIntegrationHandlerBean  implements EzRemitIntegrationHandler{
	private  SessionContext sessionContext = null;

	EzRemitIntegration mgInt = new EzRemitIntegration();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getApiPropDetails(groupId, apiName);
	}
	
	public int insertEzRemitGetQuote(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertEzRemitGetQuote(exRateData);
	}
	
	public int updateEzRemitGetQuote(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEzRemitGetQuote(exRateData);
	}

	public int insertEzRemitTransactionDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertEzRemitTransactionDetails(exRateData);
	}
	
	public int updateEzRemitTransactionDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEzRemitTransactionDetails(exRateData);
	}
	
	public int insertEzRemitCreateTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertEzRemitCreateTransaction(exRateData);
	}
		
	public int updateEzRemitCreateTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEzRemitCreateTransaction(exRateData);
	}
	
	public int insertEzRemitAuthoriseOrRejectTxn(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertEzRemitAuthoriseOrRejectTxn(exRateData);
	}

	public int updateEzRemitAuthoriseOrRejectTxn(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEzRemitAuthoriseOrRejectTxn(exRateData);
	}
	
	public int updateEzRemitConfirmTxnDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEzRemitConfirmTxnDtls(exRateData);
	}
	
	public int insertEZRMoneyTransactionDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertEZRMoneyTransactionDetails(exRateData);
	}
	
	public int updateEzRemitCancelTransactionDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEzRemitCancelTransactionDetails(exRateData);
	}
	
	public int updateEzRemiti2cDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEzRemiti2cDataAndStatusCode(exRateData);
	}
	
	public int updateEzRemitBenefitDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEzRemitBenefitDataAndStatusCode(exRateData);
	}
	
	public int insertEzRemitIndicativeRate(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertEzRemitIndicativeRate(exRateData);
	}
	
	public int updateEzRemitIndicativeRate(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEzRemitIndicativeRate(exRateData);
	}
	
	public int insertEzRemitCatalogDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertEzRemitCatalogDetails(exRateData);
	}
	
	public int updateEzRemitCatalogDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEzRemitCatalogDetails(exRateData);
	}
	
	
	public int insertEzRemitRelationshipList(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertEzRemitRelationshipList(exRateData);
	}
	
	public int updateEzRemitRelationshipList(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateEzRemitRelationshipList(exRateData);
	}
	
}
