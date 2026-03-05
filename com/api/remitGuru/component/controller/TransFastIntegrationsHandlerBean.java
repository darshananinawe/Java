package com.api.remitGuru.component.controller;


import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.TransFastIntegrations;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(TransFastIntegrationsHandler.class)

public class TransFastIntegrationsHandlerBean implements TransFastIntegrationsHandler {

	private  SessionContext sessionContext = null;

	TransFastIntegrations transFastIntegrations = new TransFastIntegrations();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.getApiPropDetails(groupId, apiName);
	}
	
	public String getLuluCustDetails(String groupId,String custUserId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.getLuluCustDetails(groupId,custUserId);
	}
	
	public int insertTFExchangeRate(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertTFExchangeRate(exRateData);
	}
	
	public int updateTFExchangeRate(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTFExchangeRate(exRateData);
	}
	
	public String getAuthDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.getAuthDetails(groupId, apiName);
	}
	
	public int insertTFSenderData(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertTFSenderData(exRateData);
	}
	
	public int updateTFSenderData(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTFSenderData(exRateData);
	}
	
	public int insertTFReleaseTransaction(ArrayList relTxnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertTFReleaseTransaction(relTxnData);
	}
	
	public int updateTFReleaseTransaction(ArrayList relTxnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTFReleaseTransaction(relTxnData);
	}

	public int insertTFInvoiceTxn(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertTFInvoiceTxn(txnData);
	}
	
	public int updateTFInvoiceTxn(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTFInvoiceTxn(txnData);
	}
	
	public int insertTransfastTransactionDetails(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertTransfastTransactionDetails(txnData);
	}
	
	public int updateTransfastTransactionDetails(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTransfastTransactionDetails(txnData);
	}
	
	public ArrayList getTransfastTransactionDetails(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.getTransfastTransactionDetails(txnData);
	}
	
	public int updateBenefitPayStatusResponse(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateBenefitPayStatusResponse(txnData);
	}
	
	public int updateTransfastStatusCode(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTransfastStatusCode(txnData);
	}
	
	public int updateTransfasti2cDataAndStatusCode(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTransfasti2cDataAndStatusCode(txnData);
	}
	
	public int updateTransfastIftDetails(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTransfastIftDetails(txnData);
	}
	
	public int updateTransfastbenefitDataAndStatusCode(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTransfastbenefitDataAndStatusCode(txnData);
	}
	
	public int insertTFCancelTransaction(ArrayList relTxnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertTFCancelTransaction(relTxnData);
	}
	
	public int updateTransfastCancelTxn(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTransfastCancelTxn(txnData);
	}

	public int insertRateFetchIntegration(ArrayList rateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertRateFetchIntegration(rateData);
	}
	
	public int updateRateFetchIntegration(ArrayList rateData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateRateFetchIntegration(rateData);
	}
	
	public ArrayList getRateFetchDetails(String groupId,String date, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.getRateFetchDetails(groupId,date);
	}
	
	public int insertPremonioRate(ArrayList rateData , Map<String , String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertPremonioRate(rateData);
	}
	
	public ArrayList getPremonioRateCountryWise(ArrayList rateData , Map<String , String> threadAttributes)  {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.getPremonioRateCountryWise(rateData);
	}
		
	public int insertI2CDebitFund(ArrayList debitData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertI2CDebitFund(debitData);
	}
		
	public int updateI2CDebitFund(ArrayList debitData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateI2CDebitFund(debitData);
	}
	
	public int insertBenefitPay(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertBenefitPay(txnData);
	}
		
	public int updateBenefitPay(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateBenefitPay(txnData);
	}
	
	public int updateBenefitPayCallback(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateBenefitPayCallback(txnData);
	}

	public ArrayList getPayerIdDtls(String groupId,String recvCountry,String recvCur,String recvmodecode,String mobileWalletName,String procType, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.getPayerIdDtls(groupId,recvCountry,recvCur,recvmodecode,mobileWalletName,procType);
	}
	
	public int updateTransFastStatusRes(ArrayList tfData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTransFastStatusRes(tfData);
	}
	
	public int insertTrasnfastGetRate(ArrayList tfgData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertTrasnfastGetRate(tfgData);
	}
	
	public int updateTrasnfastGetRate(ArrayList tfgData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTrasnfastGetRate(tfgData);
	}
	
	public int insertValidateCustomerNumberData(ArrayList<String> custData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertValidateCustomerNumberData(custData);
	}
	
	public int updateValidateCustomerNumberData(ArrayList<String> custData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateValidateCustomerNumberData(custData);
	}
	
	public int insertgetPayInvoice(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertgetPayInvoice(exRateData);
	}
	
	public int updategetPayInvoice(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updategetPayInvoice(exRateData);
	}
	
	public int insertDownloadedInvoices(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertDownloadedInvoices(exRateData);
	}
	
	public int updateDownloadedInvoices(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateDownloadedInvoices(exRateData);
	}
	
	public int insertCustomercareComplaints(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertCustomercareComplaints(exRateData);
	}
	
	public int updateCustomercareComplaints(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateCustomercareComplaints(exRateData);
	}
	
	public int insertInvoiceStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertInvoiceStatus(exRateData);
	}
	
	public int updateInvoiceStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateInvoiceStatus(exRateData);
	}
	
	public int insertPutPayInvoice(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertPutPayInvoice(exRateData);
	}
	
	public int updatePutPayInvoice(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updatePutPayInvoice(exRateData);
	}
	
	public int updateTransfastReceiveInvoiceTransactions(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTransfastReceiveInvoiceTransactions(exRateData);
	}
	
	public int insertTFBusinessInvoiceTxn(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertTFBusinessInvoiceTxn(txnData);
	}
	
	public int updateTFBusinessInvoiceTxn(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTFBusinessInvoiceTxn(txnData);
	}
	
	public int insertTFAmendBusinessInvoiceTxn(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertTFAmendBusinessInvoiceTxn(txnData);
	}
	
	public int updateTFAmendBusinessInvoiceTxn(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTFAmendBusinessInvoiceTxn(txnData);
	}
	
	public int updateIsAcknowledged(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateIsAcknowledged(txnData);
	}
	
	public int updateIsPayInvoiced(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateIsPayInvoiced(txnData);
	}
	
	public int updateIsComplaintRaised(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateIsComplaintRaised(txnData);
	}
	
	public int updateTransfastRecvStatus(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTransfastRecvStatus(txnData);
	}
	
	public int updateTransfastSendStatus(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTransfastSendStatus(txnData);
	}
	
	public ArrayList  checkTransfastReceiveTxnExist(String groupId,String tfpin, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.checkTransfastReceiveTxnExist(groupId,tfpin);
	}
	
	public ArrayList  checkTransfastSendTxnExist(String groupId,String tfpin, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.checkTransfastSendTxnExist(groupId,tfpin);
	}
	
	public int insertDeletePayInvoice(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertDeletePayInvoice(exRateData);
	}
	
	public int updateDeletePayInvoice(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateDeletePayInvoice(exRateData);
	}
	
	public int insertReceiverId(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertReceiverId(exRateData);
	}
	
	public int updateReceiverId(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateReceiverId(exRateData);
	}
	
	public int insertRemittanceId(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertRemittanceId(exRateData);
	}
	
	public int updateRemittanceId(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateRemittanceId(exRateData);
	}
	
	public int insertOccupationId(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertOccupationId(exRateData);
	}
	
	public int updateOccupationId(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateOccupationId(exRateData);
	}
	
	public int insertComplaintCodes(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertComplaintCodes(exRateData);
	}
	
	public int updateComplaintCodes(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateComplaintCodes(exRateData);
	}
	
	public ArrayList getTransfastSendTxnDetails(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.getTransfastSendTxnDetails(txnData);
	}
	
	public int insertPutInvoiceReceiverDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertPutInvoiceReceiverDtls(exRateData);
	}
	
	public String getBenefitToken(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.getBenefitToken(groupId, userId);
	}
	
	public int updateBenefitTokenDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateBenefitTokenDtls(exRateData);
	}
	
	public int insertDebitTransaction(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertDebitTransaction(txnData);
	}
	
	public int updateDebitTransaction(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateDebitTransaction(txnData);
	}
	
	public ArrayList getTransfastIdTypesList(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.getTransfastIdTypesList(txnData);
	}
	
	public int insertTransfastGetPayers(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertTransfastGetPayers(txnData);
	}
	
	public int updateTransfastGetPayers(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateTransfastGetPayers(txnData);
	}

     public int insertOccupation(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertOccupation(txnData);
	}
     
     public int updateOccupation(ArrayList txnData, Map<String,String> threadAttributes) {
		
  		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
  		return transFastIntegrations.updateOccupation(txnData);
  	}
     
     public int insertTransfastCatalog(ArrayList txnData, Map<String,String> threadAttributes) {
 		
 		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return transFastIntegrations.insertTransfastCatalog(txnData);
 	}
      
      public int updateTransfastCatalog(ArrayList txnData, Map<String,String> threadAttributes) {
 		
   		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transFastIntegrations.updateTransfastCatalog(txnData);
   	}
     
     public int insertSourceOfFunds(ArrayList txnData, Map<String,String> threadAttributes) {
 		
 		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return transFastIntegrations.insertSourceOfFunds(txnData);
 	}
     
     
      
      public int updateSourceOfFunds(ArrayList txnData, Map<String,String> threadAttributes) {
 		
   		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transFastIntegrations.updateSourceOfFunds(txnData);
   	}
	
      public int insertTransfastRecvCPTransactionDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
  		
  		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
  		return transFastIntegrations.insertTransfastRecvCPTransactionDtls(exRateData);
  	}
      
      public ArrayList  checkUserRecvCPTxnExist(String groupId,String tfpin,String userId, Map<String,String> threadAttributes) {
  		
  		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
  		return transFastIntegrations.checkUserRecvCPTxnExist(groupId,tfpin,userId);
  	}  
     

       public int deleteTransfastRecvStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
    		
    		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    		return transFastIntegrations.deleteTransfastRecvStatus(exRateData);
    	}
       
       public int updateCashpickupPutId(ArrayList txnData, Map<String,String> threadAttributes) {
   		
   		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transFastIntegrations.updateCashpickupPutId(txnData);
   	}
      
	//--------------- END OF BUSINESS METHODS ------------------------
	
	//Implementing SessionBeanInterface methods.....//
	public void setSessionContext(SessionContext sessionCtx) throws javax.ejb.EJBException, RemoteException	{
		this.sessionContext = sessionCtx;
	}	
	
	//Serialization of BeanObject is to be done here.....//
	private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException {
		//write non-serializable attributes here
		out.defaultWriteObject();
	}

	private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
		//read non-serializable attributes here
		in.defaultReadObject();
	}
	// serialization done //

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString () {

        return "TransFastIntegrationsHandlerBean -- Stateless Session Bean.";
    }
	
	public ArrayList  getUserDtlsFromTransfastReceiveInvTxn(String groupId,String tfpin, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.getUserDtlsFromTransfastReceiveInvTxn(groupId,tfpin);
	}

	public int insertMintStatusUpdate(ArrayList txnData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.insertMintStatusUpdate(txnData);
	}

	public int updateMintStatusUpdate(ArrayList txnData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transFastIntegrations.updateMintStatusUpdate(txnData);
	}

}
