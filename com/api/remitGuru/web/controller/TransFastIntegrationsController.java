package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.TransFastIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class TransFastIntegrationsController implements WebController {

	Context 		  ctx  	 = null;
	TransFastIntegrationsHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (TransFastIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(TransFastIntegrationsHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "IntegrationsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.getApiPropDetails(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getLuluCustDetails(String groupId, String custUseId) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.getLuluCustDetails(groupId, custUseId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTFExchangeRate(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTFExchangeRate(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTFExchangeRate(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTFExchangeRate(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getAuthDetails(String groupId, String apiName) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.getAuthDetails(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTFSenderData(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTFSenderData(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTFSenderData(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTFSenderData(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertTFReleaseTransaction(ArrayList relTxnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTFReleaseTransaction(relTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTFReleaseTransaction(ArrayList relTxnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTFReleaseTransaction(relTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTFInvoiceTxn(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTFInvoiceTxn(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTrasnfastGetRate(ArrayList tfgData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTrasnfastGetRate(tfgData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public int updateTrasnfastGetRate(ArrayList tfgData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTrasnfastGetRate(tfgData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public int updateTFInvoiceTxn(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTFInvoiceTxn(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTransfastTransactionDetails(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTransfastTransactionDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransfastTransactionDetails(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTransfastTransactionDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransfastTransactionDetails(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.getTransfastTransactionDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransfastStatusCode(ArrayList txnData)throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTransfastStatusCode(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransfasti2cDataAndStatusCode(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTransfasti2cDataAndStatusCode(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransfastIftDetails(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTransfastIftDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransfastbenefitDataAndStatusCode(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTransfastbenefitDataAndStatusCode(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public int insertTFCancelTransaction(ArrayList relTxnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTFCancelTransaction(relTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransfastCancelTxn(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTransfastCancelTxn(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertRateFetchIntegration(ArrayList rateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertRateFetchIntegration(rateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateRateFetchIntegration(ArrayList rateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateRateFetchIntegration(rateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());   
	}
	
	public ArrayList getRateFetchDetails(String groupId,String date)throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.getRateFetchDetails(groupId,date, new EJBThreadUtil().getThreadRequestAttributesAsMap());   
	}
	
	public int insertPremonioRate(ArrayList relTxnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertPremonioRate(relTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());   
	}
	
	public ArrayList getPremonioRateCountryWise(ArrayList relTxnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.getPremonioRateCountryWise(relTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());   
	}
	
	public int insertI2CDebitFund(ArrayList debitData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertI2CDebitFund(debitData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateI2CDebitFund(ArrayList debitData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateI2CDebitFund(debitData, new EJBThreadUtil().getThreadRequestAttributesAsMap());   
	}
	
	public int insertBenefitPay(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertBenefitPay(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateBenefitPay(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateBenefitPay(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());   
	}
	
	public int updateBenefitPayCallback(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateBenefitPayCallback(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());   
	}
	
	public ArrayList getPayerIdDtls(String groupId,String recvCountry,String recvCur,String recvmodecode,String mobileWalletName,String procType) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.getPayerIdDtls(groupId,recvCountry,recvCur,recvmodecode,mobileWalletName,procType, new EJBThreadUtil().getThreadRequestAttributesAsMap());   
	}
	
	public int updateTransFastStatusRes(ArrayList tfData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTransFastStatusRes(tfData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateBenefitPayStatusResponse(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateBenefitPayStatusResponse(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertValidateCustomerNumberData(ArrayList<String> custData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertValidateCustomerNumberData(custData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateValidateCustomerNumberData(ArrayList<String> custData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateValidateCustomerNumberData(custData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertgetPayInvoice(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertgetPayInvoice(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updategetPayInvoice(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updategetPayInvoice(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDownloadedInvoices(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertDownloadedInvoices(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDownloadedInvoices(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateDownloadedInvoices(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCustomercareComplaints(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertCustomercareComplaints(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCustomercareComplaints(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateCustomercareComplaints(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertInvoiceStatus(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertInvoiceStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateInvoiceStatus(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateInvoiceStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertPutPayInvoice(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertPutPayInvoice(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updatePutPayInvoice(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updatePutPayInvoice(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransfastReceiveInvoiceTransactions(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTransfastReceiveInvoiceTransactions(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTFBusinessInvoiceTxn(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTFBusinessInvoiceTxn(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateTFBusinessInvoiceTxn(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTFBusinessInvoiceTxn(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTFAmendBusinessInvoiceTxn(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTFAmendBusinessInvoiceTxn(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateTFAmendBusinessInvoiceTxn(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTFAmendBusinessInvoiceTxn(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIsAcknowledged(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateIsAcknowledged(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIsPayInvoiced(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateIsPayInvoiced(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIsComplaintRaised(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateIsComplaintRaised(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransfastRecvStatus(ArrayList txnData)throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTransfastRecvStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransfastSendStatus(ArrayList txnData)throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTransfastSendStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkTransfastReceiveTxnExist(String groupId,String tfpin)throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.checkTransfastReceiveTxnExist(groupId,tfpin, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkTransfastSendTxnExist(String groupId,String tfpin)throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.checkTransfastSendTxnExist(groupId,tfpin, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDeletePayInvoice(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertDeletePayInvoice(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDeletePayInvoice(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateDeletePayInvoice(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertReceiverId(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertReceiverId(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateReceiverId(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateReceiverId(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertRemittanceId(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertRemittanceId(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateRemittanceId(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateRemittanceId(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertOccupationId(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertOccupationId(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateOccupationId(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateOccupationId(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertComplaintCodes(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertComplaintCodes(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateComplaintCodes(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateComplaintCodes(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public ArrayList getTransfastSendTxnDetails(ArrayList txnData) throws Throwable { 
		
		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.getTransfastSendTxnDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertPutInvoiceReceiverDtls(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertPutInvoiceReceiverDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getBenefitToken(String groupId, String apiName) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.getBenefitToken(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateBenefitTokenDtls(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateBenefitTokenDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDebitTransaction(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertDebitTransaction(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDebitTransaction(ArrayList txnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateDebitTransaction(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransfastIdTypesList(ArrayList txnData) throws Throwable { 
		
		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.getTransfastIdTypesList(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTransfastGetPayers(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTransfastGetPayers(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransfastGetPayers(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTransfastGetPayers(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
}
	
	
	
	public int insertOccupation(ArrayList relTxnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertOccupation(relTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateOccupation(ArrayList relTxnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateOccupation(relTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTransfastCatalog(ArrayList relTxnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTransfastCatalog(relTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransfastCatalog(ArrayList relTxnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTransfastCatalog(relTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertSourceOfFunds(ArrayList relTxnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertSourceOfFunds(relTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSourceOfFunds(ArrayList relTxnData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateSourceOfFunds(relTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserDtlsFromTransfastReceiveInvTxn(String groupId,String tfpin)throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.getUserDtlsFromTransfastReceiveInvTxn(groupId,tfpin, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTransfastRecvCPTransactionDtls(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTransfastRecvCPTransactionDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList checkUserRecvCPTxnExist(String groupId,String tfpin,String userId)throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.checkUserRecvCPTxnExist(groupId,tfpin, userId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteTransfastRecvStatus(ArrayList exRateData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.deleteTransfastRecvStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCashpickupPutId(ArrayList txnData)throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateCashpickupPutId(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertMintStatusUpdate(ArrayList txnData) throws Throwable {

		if (tfh == null) {
			doLookUp();
		}

		return tfh.insertMintStatusUpdate(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateMintStatusUpdate(ArrayList txnData) throws Throwable {

		if (tfh == null) {
			doLookUp();
		}

		return tfh.updateMintStatusUpdate(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
}
