package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface EzRemitIntegrationHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	
	public int insertEzRemitGetQuote(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEzRemitGetQuote(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertEzRemitTransactionDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEzRemitTransactionDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertEzRemitCreateTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEzRemitCreateTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertEzRemitAuthoriseOrRejectTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEzRemitAuthoriseOrRejectTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEzRemitConfirmTxnDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertEZRMoneyTransactionDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEzRemitCancelTransactionDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEzRemiti2cDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEzRemitBenefitDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertEzRemitIndicativeRate(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEzRemitIndicativeRate(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertEzRemitCatalogDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEzRemitCatalogDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
   public int insertEzRemitRelationshipList(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateEzRemitRelationshipList(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	}
