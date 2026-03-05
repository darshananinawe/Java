package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface MoneygramIntegrationHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertMoneygramFeeLookupDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMoneygramFeeLookupDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertMoneygramGFFPDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMoneygramFeeLookupDaemonDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertMoneygramFeeLookupDaemonDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMoneygramGFFPDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertMoneygramSendValidationDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMoneygramSendValidationDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertMoneygramCommitTransactionDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMoneygramCommitTransactionDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertMoneygramLookupTransactionDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMoneygramLookupTransactionDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertMoneygramTxnDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMoneygrami2cDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMoneygramTransactionDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMoneygramCancelTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getFeelookupDetails(String groupId, String userId,String mgiSessionId, Map<String, String> requestThreadAttributes);

	public int updateMoneygramBenefitDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getMgPurposeOfFund(ArrayList exData, Map<String, String> requestThreadAttributes);

	public int insertMoneygramSendReversalDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMoneygramSendReversalDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMoneygramTxnStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertMoneygramWebHookStatusDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateMoneygramWebHookStatusDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getSendValidationDetails(String groupId, String userId,String mgiSessionId, Map<String, String> requestThreadAttributes);
	
	public int updateRgtnAgaintsMgiSessionId(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateMoneygramViewTxnStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public ArrayList getPKPRIRebitTxnDetails(ArrayList exData, Map<String, String> requestThreadAttributes);
	
	public String getMgReceiveAgentIdfromRgtn(String groupId, String userId,String rgtn, Map<String, String> requestThreadAttributes);

}
