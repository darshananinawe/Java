package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public interface TerrapayIntegrationHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertAccountStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateAccountStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertQuoteDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertTerrapayFetchRateDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateTerrapayFetchRateDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateQuoteDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertTransactionDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateTransactionDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateViewTransactionDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertCancelTxnReqDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateCancelTxnReqDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertTerrapayQuoteTxnDetails(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int updateTerrapayTransactionDetails(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int updateTerrapayi2cDataAndStatusCode(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int updateTerrapayBenefitDataAndStatusCode(ArrayList txnData, Map<String, String> requestThreadAttributes);

	public int updateTerrapayCancelTxn(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int updateTerrapayTxnStatus(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
}
