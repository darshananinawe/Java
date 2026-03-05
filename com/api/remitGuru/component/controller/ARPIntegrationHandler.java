package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface ARPIntegrationHandler { 
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
    
	public int insertArpCreateQuote(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateArpCreateQuote(ArrayList exRateData,Map<String, String> requestThreadAttributes);

	public int insertArpTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateArpTransaction(ArrayList exRateData,Map<String, String> requestThreadAttributes);

	public int insertArpTransactionStatus(ArrayList exRateData,  Map<String, String> requestThreadAttributes);

	public int updateArpTransactionStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertCreateRecipientDtls(ArrayList exRateData,  Map<String, String> requestThreadAttributes);

	public int updateArpCreateRecipient(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertArpQuoteTxnDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateTransactionStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateArpi2cDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateARPCancelTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateArpBenefitDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertArpTransactionDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
}
