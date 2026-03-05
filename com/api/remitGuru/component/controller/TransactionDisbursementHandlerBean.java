/*
 * @(#)TransactionDisbursementHandlerBean.java	11-June-2012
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
import javax.ejb.Stateless;
import javax.ejb.SessionContext;

import com.api.remitGuru.component.domain.TransactionDisbursement;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
 * This class is a Stateless Session Bean for TransactionDisbursement.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 11-June-2012
 */

@Stateless
@Remote(TransactionDisbursementHandler.class)
public class TransactionDisbursementHandlerBean implements TransactionDisbursementHandler{
	
	private  SessionContext sessionContext = null;

	TransactionDisbursement transactionDisbursement = new TransactionDisbursement();
	
	
	public ArrayList getDisbFileCheckerRecords(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.getDisbFileCheckerRecords(txnInfo);
	}
	
	public int updateDisbFileDownloadChecker(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.updateDisbFileDownloadChecker(txnData);
	}
	
	public int getDisbFileGenerationQuery(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.getDisbFileGenerationQuery(txnData);
	}
	
	public ArrayList getTxnFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.getTxnFileGenerationDetailQuery(srNo,rgtn,amount,groupId);
	}
	
	public ArrayList getDisbFileMakerRecords(ArrayList txnInfo, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.getDisbFileMakerRecords(txnInfo);
	}
	
	public int updateDisbFileDownloadMaker(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.updateDisbFileDownloadMaker(txnData);
	}
	
	public ArrayList getDisbursementFilesList(ArrayList fileInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.getDisbursementFilesList(fileInfo);
	}
	
	public ArrayList getDisbursementFilesListWithReturn(ArrayList fileInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.getDisbursementFilesListWithReturn(fileInfo);
	}
	
	public ArrayList getDisbursementFilesListWithBenefits(ArrayList fileInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.getDisbursementFilesListWithBenefits(fileInfo);
	}
	
	public int updateAmtDeliveredChecker(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.updateAmtDeliveredChecker(txnData);
	}
	
	public ArrayList getDisbStatusUpdateMakerRecords(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.getDisbStatusUpdateMakerRecords(txnInfo);
	}
	
	public ArrayList getDisbFileMakerRecordsList(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.getDisbFileMakerRecordsList(txnInfo);
	}
	
	public int updateDisbFileDownload(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.updateDisbFileDownload(txnData);
	}
	
	public int updateDisbStatusMaker(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionDisbursement.updateDisbStatusMaker(txnData);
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

        return "TransactionDisbursementBean -- Stateless Session Bean.";
    }
}

