/*
 * @(#)TransactionReconciliationController.java	12-June-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.TransactionReconciliationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			TransactionReconciliationController

*  Class Description:	This class acts as a <b>Web Controller</b> for TransactionReconciliation, forwards any request to SessionBean.

*  Methods List:   
*  

   public int updateTxnReconChecker(ArrayList txnData);
	
	public int getTxnFileGenerationQuery(ArrayList txnData);
	
	public ArrayList getTxnReconCheckerRecords(ArrayList txnInfo);
	
	public int updateTxnReconMaker(ArrayList txnData);
	
	public ArrayList getTransactionDetails(String groupId, String rgtn);
	
	public ArrayList getGroupServiceTaxBreakUpDetails(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode);
	
	public ArrayList getTxnReconMakerRecords(ArrayList txnInfo);
	
	public ArrayList getTransactionDetailsList(String groupId, String rgtn);
	
	public ArrayList getTransactionMakerRecords(ArrayList txnInfo);

	public int updateRiskDecisionRecords(ArrayList txnData);

	public int updateTxnCloseMaker(ArrayList txnData);
	
	public ArrayList getTxnReconMakerRecordsExcelPull(ArrayList txnInfo);
	
	public ArrayList getTxnReconCheckerRecordsExcelPull(ArrayList txnInfo);
	
	public int updateTransactionCancelStatus(ArrayList txnData);

	public ArrayList getTransactionStatus(String rgtn, String groupId);
	
	public int updateTxnStatus(ArrayList txnData)

						

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/.jsp

*  Version:				1.00, 12-June-2012

*  Author:				Shankar  
*  
*/

public class TransactionReconciliationController implements WebController {
	
	Context 		                    ctx  	= null;
	TransactionReconciliationHandler	th 		= null;	

	public void doLookUp() {

		if (th == null) {
			
			try {
				//ctx = getContextObject(this);
				//th = (TransactionReconciliationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				th = HandlerBeanConfig.get(TransactionReconciliationHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "TransactionReconciliationController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public int updateTxnReconChecker(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTxnReconChecker(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getTxnFileGenerationQuery(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnFileGenerationQuery(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnReconCheckerRecords(ArrayList txnInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnReconCheckerRecords(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTxnReconMaker(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTxnReconMaker(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionDetails(String groupId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionDetails(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupServiceTaxBreakUpDetails(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getGroupServiceTaxBreakUpDetails(groupId,sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnReconMakerRecords(ArrayList txnInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnReconMakerRecords(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionDetailsList(String groupId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionDetailsList(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnRiskDecisionReconMakerRecords(ArrayList txnInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnRiskDecisionReconMakerRecords(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTxnRiskDecisionReconMakerRecords(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTxnRiskDecisionReconMakerRecords(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnRiskDecisionReconCheckerRecords(ArrayList txnInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnRiskDecisionReconCheckerRecords(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTxnRiskDecisionReconCheckerRecords(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTxnRiskDecisionReconCheckerRecords(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}



	public ArrayList getTxnReconCheckerRecordsExcel(ArrayList txnInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnReconCheckerRecordsExcel(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionMakerRecords(ArrayList txnInfo) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionMakerRecords(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnReconMakerPullRecords(ArrayList txnInfo) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnReconMakerPullRecords(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnReconMakerRecordsExcel(ArrayList txnInfo) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnReconMakerRecordsExcel(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateRiskDecisionRecords(ArrayList txnData) throws Throwable {
	if (th == null) {
			doLookUp();
		}

		return th.updateRiskDecisionRecords(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}


	public int updateTxnCloseMaker(ArrayList  txnData) throws Throwable {
		if (th == null) {
			doLookUp();
		}
		return th.updateTxnCloseMaker(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTxnReconMakerRecordsExcelPull(ArrayList txnInfo) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnReconMakerRecordsExcelPull(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTxnReconCheckerRecordsExcelPull(ArrayList txnInfo) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnReconCheckerRecordsExcelPull(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionCancelStatus(ArrayList txnData) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTransactionCancelStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTransactionStatus(String rgtn, String groupId) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionStatus(rgtn,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionStatus(ArrayList txnData) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTransactionStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String refundGlobalPayTxn(ArrayList refundData) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.refundGlobalPayTxn(refundData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String cdciFundTransferStatusInquiry(ArrayList txnData)  throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.cdciFundTransferStatusInquiry(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String impsFundTransferStatusInquiry2(ArrayList txnData) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.impsFundTransferStatusInquiry2(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTxnStatus(ArrayList txnData) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTxnStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionRespUpdatedDate(String groupId,String dateTime,String rgtn,String statusCode,String reqType) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTransactionRespUpdatedDate(groupId,dateTime,rgtn,statusCode,reqType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String refundNEFTTxn(String groupId,String rgtn)  throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.refundNEFTTxn(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList<String[]> processRefund(ArrayList txnData) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.processRefund(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList<String[]> processGPayRefund(ArrayList txnData) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.processGPayRefund(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTxnReconMaker1(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTxnReconMaker1(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionQueueName(String groupId, String rgtn, String logname,String activityName)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTransactionQueueName(groupId,rgtn,logname,activityName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getTxnDate(String groupId,String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnDate(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTxnReconciliationChecker(ArrayList txnData) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTxnReconciliationChecker(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionCancelStatusForRefund(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTransactionCancelStatusForRefund(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionRefund(ArrayList txnData)throws Throwable {     
		
		if (th == null) {
			doLookUp();
		}
		
		return th.updateTransactionRefund(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTxnRecon(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTxnRecon(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "TransactionReconciliationController -- WEB Contoller.";
	}
	
}


	


