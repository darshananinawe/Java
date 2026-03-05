package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.MoneygramIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(MoneygramIntegrationHandler.class)
public class MoneygramIntegrationHandlerBean  implements MoneygramIntegrationHandler{
	private  SessionContext sessionContext = null;

	MoneygramIntegration mgInt = new MoneygramIntegration();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getApiPropDetails(groupId, apiName);
	}
	
	public int insertMoneygramFeeLookupDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertMoneygramFeeLookupDtls(exRateData);
	}
	
	public int updateMoneygramFeeLookupDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramFeeLookupDtls(exRateData);
	}
	
	public int insertMoneygramFeeLookupDaemonDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertMoneygramFeeLookupDaemonDtls(exRateData);
	}
	
	public int updateMoneygramFeeLookupDaemonDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramFeeLookupDaemonDtls(exRateData);
	}
	
	public int insertMoneygramGFFPDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertMoneygramGFFPDtls(exRateData);
	}
	
	public int updateMoneygramGFFPDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramGFFPDtls(exRateData);
	}
	
	public int insertMoneygramSendValidationDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertMoneygramSendValidationDtls(exRateData);
	}
	
	public int updateMoneygramSendValidationDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramSendValidationDtls(exRateData);
	}
	
	public int insertMoneygramCommitTransactionDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertMoneygramCommitTransactionDtls(exRateData);
	}
	
	public int updateMoneygramCommitTransactionDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramCommitTransactionDtls(exRateData);
	}
	
	public int insertMoneygramLookupTransactionDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertMoneygramLookupTransactionDtls(exRateData);
	}
	
	public int updateMoneygramLookupTransactionDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramLookupTransactionDtls(exRateData);
	}
	
	public int insertMoneygramTxnDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertMoneygramTxnDtls(exRateData);
	}
	
	public int updateMoneygrami2cDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygrami2cDataAndStatusCode(exRateData);
	}
	
	public int updateMoneygramTransactionDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramTransactionDetails(exRateData);
	}
	
	public int updateMoneygramCancelTxn(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramCancelTxn(exRateData);
	}
	
	public ArrayList getFeelookupDetails(String groupId, String userId,String mgiSessionId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getFeelookupDetails(groupId, userId, mgiSessionId);
	}
	
	public ArrayList getMgPurposeOfFund(ArrayList exData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getMgPurposeOfFund(exData);
	}
	
	public int updateMoneygramBenefitDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramBenefitDataAndStatusCode(exRateData);
	}
	
	public int insertMoneygramSendReversalDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertMoneygramSendReversalDtls(exRateData);
	}
	
	public int updateMoneygramSendReversalDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramSendReversalDtls(exRateData);
	}
	
	public int updateMoneygramTxnStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramTxnStatus(exRateData);
	}
	
	public int insertMoneygramWebHookStatusDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertMoneygramWebHookStatusDetails(exRateData);
	}
	
	public int updateMoneygramWebHookStatusDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramWebHookStatusDetails(exRateData);
	}
	
	public ArrayList getSendValidationDetails(String groupId, String userId,String mgiSessionId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getSendValidationDetails(groupId, userId, mgiSessionId);
	}

	public int updateRgtnAgaintsMgiSessionId(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateRgtnAgaintsMgiSessionId(exRateData);
	}
	
	public int updateMoneygramViewTxnStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateMoneygramViewTxnStatus(exRateData);
	}
	
	public ArrayList getPKPRIRebitTxnDetails(ArrayList exData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getPKPRIRebitTxnDetails(exData);
	}
	
	public String getMgReceiveAgentIdfromRgtn(String groupId, String userId,String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getMgReceiveAgentIdfromRgtn(groupId,userId,rgtn);
	}
	
}
