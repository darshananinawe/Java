package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface SwiftXIntegrationHandler { 
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

    public int insertSwiftXCreateQuote(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateSwiftXCreateQuote(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertSwiftXPayment(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateSwiftXPayment(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertSwiftXPaymentStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateSwiftXPaymentStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertSwiftXQuoteTxnDetails(ArrayList txnData, Map<String, String> requestThreadAttributes);
    
	public int updateSwiftXTransactionStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateSwiftXi2cDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateSwiftXBenefitDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateSwiftXCancelTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);

}
