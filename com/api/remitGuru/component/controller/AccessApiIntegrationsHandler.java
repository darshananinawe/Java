package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface AccessApiIntegrationsHandler {

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	
	public int insertAccessApiCountries(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int updateAccessApiCountries(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int insertAccessApiCountryBanks(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int updateAccessApiCountryBanks(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int insertAccessApiNameEnquiry(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int updateAccessApiNameEnquiry(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int insertExtBankReqTxnDetails(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int insertExtBankReqFailTxnDetails(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int updateTfpinRelease(String groupId, String tfpin, Map<String, String> requestThreadAttributes);
	
	public int checkDuplicateTxnRecvExists(String groupId, String extTxnId, Map<String, String> requestThreadAttributes);

	public int insertAccessApiAddPayment(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int updateAccessApiAddPayment(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int insertAccessFetchTransactions(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int updateAccessFetchTransactions(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int insertAccessTransactionStatus(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int updateAccessTransactionStatus(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int insertAccessApiPaymentFee(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
	public int updateAccessApiPaymentFee(ArrayList accessData, Map<String, String> requestThreadAttributes);
	
}
