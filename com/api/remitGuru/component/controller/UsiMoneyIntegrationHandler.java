package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public interface UsiMoneyIntegrationHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertUsiMoneyGetRate(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneyGetRate(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertUsiMoneySender(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneySender(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertUsiMoneyReceiver(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneyReceiver(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertUsiMoneyCreateTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneyCreateTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertUsiMoneyGetTransactionStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneyGetTransactionStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertUsiMoneyVerifyRemitter(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneyVerifyRemitter(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneyConfirmTxnReq(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneyConfirmTxnRes(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertUsiMoneyTransactionDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneyCancelTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneyConfirmTxnDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneyi2cDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneyBenefitDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public String getUsiMoneySenderId(String groupId, String userId, Map<String, String> requestThreadAttributes);
	
	public int insertUsiMoneyBank(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateUsiMoneyBank(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
}
