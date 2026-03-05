package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface DTBIntegrationHandler { 
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
    
	public int insertDTBQueryCustomerByID(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDTBQueryCustomerByID(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    //insertDTBGetCustomerByNumber
    public int insertDTBGetCustomerByNumber(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    //updateDTBGetCustomerByNumber
    public int updateDTBGetCustomerByNumber(ArrayList exRateData, Map<String, String> requestThreadAttributes);

    public int insertDTBQuerySmsIntrigration(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDTBQuerySmsIntrigration(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertDTBQueryBalanceInquiry(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDTBQueryBalanceInquiry(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertIFTCreateTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
	public int updateIFTCreateTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);

    public int insertDtbCurrencyExchange(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDtbCurrencyExchange(ArrayList exRateData, Map<String, String> requestThreadAttributes);

    public int insertDTBQueryAccount(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
	public int updateDTBQueryAccount(ArrayList exRateData, Map<String, String> requestThreadAttributes);

    //insertDTBQueryTransactionAll
    public int insertDTBQueryTransactionAll(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    //updateDTBQueryTransactionAll
    public int updateDTBQueryTransactionAll(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    //insertDTBPesalinkTxnStatus
    public int insertDTBPesalinkTxnStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    //updateDTBPesalinkTxnStatus
    public int updateDTBPesalinkTxnStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    //insertDTBQueryTransaction
    public int insertDTBQueryTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    //updateDTBQueryTransaction
    public int updateDTBQueryTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    //insertDTBQueryPesalinkAcctValidate
    public int insertDTBQueryPesalinkAcctValidate(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    //updateDTBQueryPesalinkAcctValidate
    public int updateDTBQueryPesalinkAcctValidate(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertDtbPesaLinkSingleTransfer(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDtbPesaLinkSingleTransfer(ArrayList exRateData, Map<String, String> requestThreadAttributes);
  
    public int insertDTBQueryMpesaAndAirtelB2c(ArrayList exRateData, Map<String, String> requestThreadAttributes );
    
    public int updateDTBQueryMpesaAndAirtelB2c(ArrayList exRateData, Map<String, String> requestThreadAttributes );
    
    public int insertDtbWorldCheckAML(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDtbWorldCheckAML(ArrayList exRateData, Map<String, String> requestThreadAttributes);

    public int insertDTBQueryWorldCheckRetriveRecord(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDTBQueryWorldCheckRetriveRecord(ArrayList exRateData, Map<String, String> requestThreadAttributes);

    public int insertDtbTxnWorldCheckDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertDTBRtgsQueryFtContract(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDTBRtgsQueryFtContract(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertDTBSendRtgsRequest(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDTBSendRtgsRequest(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateworldCheckRetIdenDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateworldCheckFlag(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertDTBUCurrencyExchange(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDTBUCurrencyExchange(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertDTBUSmsIntegration(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDTBUSmsIntegration(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertDTBUEmailIntegration(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDTBUEmailIntegration(ArrayList exRateData, Map<String, String> requestThreadAttributes);

    public int insertDtbDisbursementB2B(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDtbDisbursementB2B(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertDTBUQueryTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDTBUQueryTransaction(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertDtbDisbursementB2W(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDtbDisbursementB2W(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertDTBUGQueryAccount(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDTBUGQueryAccount(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int insertDtbIPRS(ArrayList exRateData, Map<String, String> requestThreadAttributes);
    
    public int updateDtbIPRS(ArrayList exRateData, Map<String, String> requestThreadAttributes);

}
