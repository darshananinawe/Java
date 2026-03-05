package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface IMEIntegrationHandler { 
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
    
	public int insertIMEGetCalculation(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	   
	public int updateIMEGetCalculation(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertIMECreateTxnV2(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateIMECreateTxnV2(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertIMEGetTxnStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateIMEGetTxnStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateImeTransactionStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateImei2cDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);

    public int insertImeQuoteTxnDetails(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateIMECancelTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateImeBenefitDataAndStatusCode(ArrayList exRateData, Map<String, String> requestThreadAttributes);
   
}
