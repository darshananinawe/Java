package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import com.api.remitGuru.component.domain.UsiMoneyIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;



@Stateless
@Remote(UsiMoneyIntegrationHandler.class)
public class UsiMoneyIntegrationHandlerBean  implements UsiMoneyIntegrationHandler{
	private  SessionContext sessionContext = null;

	UsiMoneyIntegration mgInt = new UsiMoneyIntegration();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getApiPropDetails(groupId, apiName);
	}
	
	public int insertUsiMoneyGetRate(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertUsiMoneyGetRate(exRateData);
	}
	
	public int updateUsiMoneyGetRate(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneyGetRate(exRateData);
	}
	
	public int insertUsiMoneySender(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertUsiMoneySender(exRateData);
	}
	
	public int updateUsiMoneySender(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneySender(exRateData);
	}
	
	public int insertUsiMoneyReceiver(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertUsiMoneyReceiver(exRateData);
	}
	
	public int updateUsiMoneyReceiver(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneyReceiver(exRateData);
	}
	
	public int insertUsiMoneyCreateTxn(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertUsiMoneyCreateTxn(exRateData);
	}
	
	public int updateUsiMoneyCreateTxn(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneyCreateTxn(exRateData);
	}
	
	public int insertUsiMoneyGetTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertUsiMoneyGetTransactionStatus(exRateData);
	}
	
	public int updateUsiMoneyGetTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneyGetTransactionStatus(exRateData);
	}
	
	public int insertUsiMoneyVerifyRemitter(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertUsiMoneyVerifyRemitter(exRateData);
	}
	
	public int updateUsiMoneyVerifyRemitter(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneyVerifyRemitter(exRateData);
	}
	
	public int updateUsiMoneyConfirmTxnReq(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneyConfirmTxnReq(exRateData);
	}
	
	public int updateUsiMoneyConfirmTxnRes(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneyConfirmTxnRes(exRateData);
	}
	
	public int insertUsiMoneyTransactionDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertUsiMoneyTransactionDetails(exRateData);
	}
	
	public int updateUsiMoneyCancelTxn(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneyCancelTxn(exRateData);
	}
	
	public int updateUsiMoneyConfirmTxnDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneyConfirmTxnDtls(exRateData);
	}
	
	public int updateUsiMoneyi2cDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneyi2cDataAndStatusCode(exRateData);
	}
	
	public int updateUsiMoneyBenefitDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneyBenefitDataAndStatusCode(exRateData);
	}
	
	public String getUsiMoneySenderId(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getUsiMoenySenderId(groupId, userId);
	}
	
	public int insertUsiMoneyBank(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertUsiMoneyBank(exRateData);
	}
	
	public int updateUsiMoneyBank(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateUsiMoneyBank(exRateData);
	}
	
}
