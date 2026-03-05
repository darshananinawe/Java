package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface HblIntegrationHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertHblFetchAccountTitle(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHblFetchAccountTitle(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertHblTransactionStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHblTransactionStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertHblCancelTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHblCancelTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertHblCreateTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHblCreateTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHblTransactionDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertHblTransactionDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHbli2cDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateHblBenefitDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateHblCancelTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);

}
