package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface TransFastIntegrationsHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	
	public String getLuluCustDetails(String groupId,String custUserId, Map<String, String> requestThreadAttributes);

	public int insertTFExchangeRate(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateTFExchangeRate(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public String getAuthDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	
	public int insertTFSenderData(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateTFSenderData(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertTFReleaseTransaction(ArrayList relTxnData , Map<String , String> requestThreadAttributes);
	
	public int updateTFReleaseTransaction(ArrayList relTxnData , Map<String , String> requestThreadAttributes);
	
	public int insertTFInvoiceTxn(ArrayList txnData , Map<String , String> requestThreadAttributes);
	
	public int updateTFInvoiceTxn(ArrayList txnData , Map<String , String> requestThreadAttributes);

	public int insertTransfastTransactionDetails(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int updateTransfastTransactionDetails(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int updateTransfastStatusCode(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int updateTransfasti2cDataAndStatusCode(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int updateTransfastIftDetails(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int updateTransfastbenefitDataAndStatusCode(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int insertTFCancelTransaction(ArrayList relTxnData , Map<String , String> requestThreadAttributes);
	
	public int updateTransfastCancelTxn(ArrayList txnData, Map<String, String> requestThreadAttributes);

	public int insertRateFetchIntegration(ArrayList rateData , Map<String , String> requestThreadAttributes);
	
	public int updateRateFetchIntegration(ArrayList rateData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getRateFetchDetails(String groupId,String date, Map<String, String> requestThreadAttributes);
	
	public int insertPremonioRate(ArrayList rateData , Map<String , String> requestThreadAttributes);
	
	public ArrayList getPremonioRateCountryWise(ArrayList rateData , Map<String , String> requestThreadAttributes);
	
	public int insertI2CDebitFund(ArrayList debitData,Map<String,String> requestThreadAttributes);
	
	public int  updateI2CDebitFund(ArrayList debitData,Map<String,String> requestThreadAttributes);
	
	public int insertBenefitPay(ArrayList txnData,Map<String,String> requestThreadAttributes);
	
	public int updateBenefitPay(ArrayList txnData,Map<String,String> requestThreadAttributes);
	
	public int updateBenefitPayCallback(ArrayList txnData,Map<String,String> requestThreadAttributes);

	public ArrayList getPayerIdDtls(String groupId,String recvCountry,String recvCur,String recvmodecode,String mobileWalletName,String procType, Map<String, String> requestThreadAttributes);

	public int updateTransFastStatusRes(ArrayList tfData,Map<String,String> requestThreadAttributes);

	public int insertTrasnfastGetRate(ArrayList tfgData, Map<String, String> requestThreadAttributes);

	public int updateTrasnfastGetRate(ArrayList tfgData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getTransfastTransactionDetails(ArrayList txnData, Map<String, String> requestThreadAttributes);

	public int updateBenefitPayStatusResponse(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int insertValidateCustomerNumberData(ArrayList<String> custData, Map<String, String> requestThreadAttributes);
	
	public int updateValidateCustomerNumberData(ArrayList<String> custData, Map<String, String> requestThreadAttributes);
	
	public int insertgetPayInvoice(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updategetPayInvoice(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertDownloadedInvoices(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateDownloadedInvoices(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertCustomercareComplaints(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateCustomercareComplaints(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertInvoiceStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateInvoiceStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertPutPayInvoice(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updatePutPayInvoice(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateTransfastReceiveInvoiceTransactions(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertTFBusinessInvoiceTxn(ArrayList txnData , Map<String , String> requestThreadAttributes);
	
	public int updateTFBusinessInvoiceTxn(ArrayList txnData , Map<String , String> requestThreadAttributes);
	
	public int insertTFAmendBusinessInvoiceTxn(ArrayList txnData , Map<String , String> requestThreadAttributes);
	
	public int updateTFAmendBusinessInvoiceTxn(ArrayList txnData , Map<String , String> requestThreadAttributes);

	public int updateIsAcknowledged(ArrayList txnData , Map<String , String> requestThreadAttributes);

	public int updateIsPayInvoiced(ArrayList txnData , Map<String , String> requestThreadAttributes);
	
	public int updateIsComplaintRaised(ArrayList txnData , Map<String , String> requestThreadAttributes);
	
	public int updateTransfastRecvStatus(ArrayList txnData , Map<String , String> requestThreadAttributes);
	
	public int updateTransfastSendStatus(ArrayList txnData , Map<String , String> requestThreadAttributes);
	
	public ArrayList checkTransfastReceiveTxnExist(String groupId,String tfpin, Map<String , String> requestThreadAttributes);
	
	public ArrayList checkTransfastSendTxnExist(String groupId,String tfpin, Map<String , String> requestThreadAttributes);
	
	public int insertDeletePayInvoice(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateDeletePayInvoice(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertReceiverId(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateReceiverId(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertRemittanceId(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateRemittanceId(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertOccupationId(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateOccupationId(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertComplaintCodes(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int updateComplaintCodes(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public ArrayList getTransfastSendTxnDetails(ArrayList txnData, Map<String, String> requestThreadAttributes);
	
	public int insertPutInvoiceReceiverDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public String getBenefitToken(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	
	public int updateBenefitTokenDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertDebitTransaction(ArrayList txnData , Map<String , String> requestThreadAttributes);
	
	public int updateDebitTransaction(ArrayList txnData , Map<String , String> requestThreadAttributes);
	
	public ArrayList getTransfastIdTypesList(ArrayList txnData, Map<String , String> requestThreadAttributes);
	
	public int insertTransfastGetPayers(ArrayList txnData , Map<String , String> requestThreadAttributes);
   
   	public int updateTransfastGetPayers(ArrayList txnData , Map<String , String> requestThreadAttributes);
	
	public int insertOccupation(ArrayList txnData, Map<String , String> requestThreadAttributes);

	public int updateOccupation(ArrayList txnData, Map<String , String> requestThreadAttributes);
	
	public int insertTransfastCatalog(ArrayList txnData, Map<String , String> requestThreadAttributes);

	public int updateTransfastCatalog(ArrayList txnData, Map<String , String> requestThreadAttributes);
	
	public int insertSourceOfFunds(ArrayList txnData, Map<String , String> requestThreadAttributes);

	public int updateSourceOfFunds(ArrayList txnData, Map<String , String> requestThreadAttributes);

	public ArrayList getUserDtlsFromTransfastReceiveInvTxn(String groupId,String tfpin, Map<String , String> requestThreadAttributes);
	
	public int insertTransfastRecvCPTransactionDtls(ArrayList exRateData, Map<String, String> requestThreadAttributes);
   
	public ArrayList checkUserRecvCPTxnExist(String groupId,String tfpin, String userId,Map<String , String> requestThreadAttributes);
	
	public int deleteTransfastRecvStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateCashpickupPutId(ArrayList txnData , Map<String , String> requestThreadAttributes);

	public int insertMintStatusUpdate(ArrayList txnData, Map<String, String> requestThreadAttributes);

	public int updateMintStatusUpdate(ArrayList txnData, Map<String, String> requestThreadAttributes);

}
