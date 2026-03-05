/*
 * @(#)TransactionReconciliationHandlerBean.java	12-June-2012
 *
 * Copyright 2012 Auenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 */
 
package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;
import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.TransactionReconciliation;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
 * This class is a Stateless Session Bean for TransactionReconciliation.java
 *
 *
 *
 * @author		Shankar
 * @version 	1.00, 12-June-2012
 */

@Stateless
@Remote(TransactionReconciliationHandler.class)
public class TransactionReconciliationHandlerBean implements TransactionReconciliationHandler{
	
	private  SessionContext sessionContext = null;

	TransactionReconciliation transactionReconciliation = new TransactionReconciliation();
	
	public int updateTxnReconChecker(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTxnReconChecker(txnData);
	}
	
	public int getTxnFileGenerationQuery(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTxnFileGenerationQuery(txnData);
	}
	
	public ArrayList getTxnReconCheckerRecords(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTxnReconCheckerRecords(txnInfo);
	}
	
	public int updateTxnReconMaker(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTxnReconMaker(txnData);
	}
	
	public ArrayList getTransactionDetails(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTransactionDetails(groupId,rgtn);
	}	
	
	public ArrayList getGroupServiceTaxBreakUpDetails(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getGroupServiceTaxBreakUpDetails(groupId,sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode);	
	}

	public ArrayList getTxnReconMakerRecords(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTxnReconMakerRecords(txnInfo);
	}
	
	public ArrayList getTransactionDetailsList(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTransactionDetailsList(groupId,rgtn);
	}
	public ArrayList getTxnRiskDecisionReconMakerRecords(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTxnRiskDecisionReconMakerRecords(txnInfo);
	}
	
	public int updateTxnRiskDecisionReconMakerRecords(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTxnRiskDecisionReconMakerRecords(txnData);
	}
	
	public ArrayList getTxnRiskDecisionReconCheckerRecords(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTxnRiskDecisionReconCheckerRecords( txnInfo);
	}
	
	public int updateTxnRiskDecisionReconCheckerRecords(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTxnRiskDecisionReconCheckerRecords(txnData);
	}

	public ArrayList getTxnReconCheckerRecordsExcel(ArrayList txnInfo, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTxnReconCheckerRecordsExcel(txnInfo);
	}
	
	public ArrayList getTransactionMakerRecords(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTransactionMakerRecords(txnInfo);
	}
	
	public ArrayList getTxnReconMakerPullRecords(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTxnReconMakerPullRecords(txnInfo);
	}

	public ArrayList getTxnReconMakerRecordsExcel(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTxnReconMakerRecordsExcel(txnInfo);
	}

	public int updateRiskDecisionRecords(ArrayList txnData, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateRiskDecisionRecords(txnData);
	}

	public int  updateTxnCloseMaker(ArrayList txnData, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTxnCloseMaker(txnData);
	}
	
	
	public ArrayList getTxnReconMakerRecordsExcelPull(ArrayList txnInfo, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTxnReconMakerRecordsExcelPull(txnInfo);
	}
	
	
	public ArrayList getTxnReconCheckerRecordsExcelPull(ArrayList txnInfo, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTxnReconCheckerRecordsExcelPull(txnInfo);
	}
	
	public int updateTransactionCancelStatus(ArrayList txnData, Map<String,String> threadAttributes) {     

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTransactionCancelStatus(txnData);
	}

	public ArrayList getTransactionStatus(String rgtn, String groupId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTransactionStatus(rgtn,groupId);
	}
	
	public int updateTransactionStatus(ArrayList txnData, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTransactionStatus(txnData);
	}

	public String refundGlobalPayTxn(ArrayList refundData, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.refundGlobalPayTxn(refundData);
	}
	
	public String cdciFundTransferStatusInquiry(ArrayList txnData, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.cdciFundTransferStatusInquiry(txnData);
	}
	
	public String impsFundTransferStatusInquiry2(ArrayList txnData, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.impsFundTransferStatusInquiry2(txnData);
	}
	
	public int updateTxnStatus(ArrayList txnData, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTxnStatus(txnData);
	}
	
	public int updateTransactionRespUpdatedDate(String groupId,String dateTime, String rgtn, String statusCode, String reqType, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTransactionRespUpdatedDate(groupId,dateTime,rgtn,statusCode,reqType);
	}
	
	public String refundNEFTTxn(String groupId,String rgtn, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.refundNEFTTxn(groupId,rgtn);
	}
	
	public ArrayList<String[]> processRefund(ArrayList txnData, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.processRefund(txnData);
	}
	
	public ArrayList<String[]> processGPayRefund(ArrayList txnData, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.processGPayRefund(txnData);
	}
	
	public int updateTxnReconMaker1(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTxnReconMaker1(txnData);
	}
	
	public int updateTransactionQueueName(String groupId, String rgtn, String logname,String activityName, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTransactionQueueName(groupId,rgtn,logname,activityName);
	}
	
	public String getTxnDate(String groupId,String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.getTxnDate(groupId,rgtn);
	}
	
	public int updateTxnReconciliationChecker(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTxnReconciliationChecker(txnData);
	}
	
	public int updateTransactionCancelStatusForRefund(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTransactionCancelStatusForRefund(txnData);
	}

	public int updateTransactionRefund(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTransactionRefund(txnData);
	}
	
	public int updateTxnRecon(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionReconciliation.updateTxnRecon(txnData);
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

        return "	TransactionReconciliationHandlerBean -- Stateless Session Bean.";
    }
	
}