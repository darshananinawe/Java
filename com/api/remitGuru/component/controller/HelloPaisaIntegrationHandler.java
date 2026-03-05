package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface HelloPaisaIntegrationHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertHelloPaisaGetRate(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHelloPaisaGetRate(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertHelloPaisaCreateQuote(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHelloPaisaCreateQuote(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertHelloPaisaTransactionStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHelloPaisaTransactionStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertHelloPaisaTransactionDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHelloPaisaCancelTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHelloPaisaConfirmTxnDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHelloPaisai2cDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHelloPaisaBenefitDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);

}
