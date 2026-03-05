/*
 * @(#)TransactionController.java	23-April-2012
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

import com.api.remitGuru.component.controller.TransactionHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransactionDataObj;

/**
*  Class Name:			TransactionController

*  Class Description:	This class acts as a <b>Web Controller</b> for Transaction, forwards any request to SessionBean.

*  Method List:         - doLookUp()

*  Method Description:	

*  List of JSPs associated with this class:	transactionAction.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Avenues  
*  
*/
public class TransactionController implements WebController {
	
	Context 			ctx  	= null;
	TransactionHandler	th 		= null;	
	
	public TransactionDataObj txnDataObj = new TransactionDataObj();

	public void doLookUp() {

		if (th == null) {
			
			try {
				//ctx = getContextObject(this);
				//th = (TransactionHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				th = HandlerBeanConfig.get(TransactionHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "TransactionController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method will call getTransactionData method of EJB and
	 * set DataObj returned by EJB with
	 * user compliance, Fee and FX values
	 * This is used on transaction action page
	 */
	public void getTransactionData() throws Throwable {

		if (th == null) {
			doLookUp();
		}

		txnDataObj = th.getTransactionData(txnDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public void getAgentTransactionData() throws Throwable {

		if (th == null) {
			doLookUp();
		}

		txnDataObj = th.getAgentTransactionData(txnDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public void getFixDestAmtTransactionData() throws Throwable {

		if (th == null) {
			doLookUp();
		}

		txnDataObj = th.getFixDestAmtTransactionData(txnDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public void getTransactionData_Outward() throws Throwable {

		if (th == null) {
			doLookUp();
		}

		txnDataObj = th.getTransactionData_Outward(txnDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public void getTransactionData_Outward_2() throws Throwable {

		if (th == null) {
			doLookUp();
		}

		txnDataObj = th.getTransactionData_Outward_2(txnDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public void getFixDestAmtTransactionData_Outward() throws Throwable {

		if (th == null) {
			doLookUp();
		}

		txnDataObj = th.getFixDestAmtTransactionData_Outward(txnDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public void getFixDestAmtTransactionData_Outward_2() throws Throwable {

		if (th == null) {
			doLookUp();
		}

		txnDataObj = th.getFixDestAmtTransactionData_Outward_2(txnDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public void processTransaction() throws Throwable {

		if (th == null) {
			doLookUp();
		}

		txnDataObj = th.processTransaction(txnDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String[] bookTransaction(String[] txnDtls) throws Throwable {

		if (th == null) {
			doLookUp();
		}

		return th.bookTransaction(txnDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPartnerTransactionIdDtls(String groupId, String partnerTransactionId) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getPartnerTransactionIdDtls(groupId,partnerTransactionId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRgtnStatus(String rgtn, String groupId) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getRgtnStatus(rgtn,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSuccessfulTxn(ArrayList showUserDetails) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getSuccessfulTxn(showUserDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getFERStatusLimit(ArrayList ferLimit) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getFERStatusLimit(ferLimit, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getFgdId(ArrayList showUserDetails) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getFgdId(showUserDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTxnFeeDtls(ArrayList feeData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.updateTxnFeeDtls(feeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updatePayModeTypeDtls(ArrayList txnData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.updatePayModeTypeDtls(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updatePartnerTransactionIdOfTxn(String groupId, String rgtn, String txnRefno, String extRefno) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.updatePartnerTransactionIdOfTxn(groupId, rgtn, txnRefno, extRefno, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getValidityDate(String txnCountryCode, String groupId) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getValidityDate(txnCountryCode, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int  addRecordToTxnGSTDtls(ArrayList requestData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.addRecordToTxnGSTDtls(requestData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addTxnKycDtls(ArrayList insertInfo) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.addTxnKycDtls(insertInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTxnKycDtlsSbm(ArrayList insertInfo) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.insertTxnKycDtlsSbm(insertInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyFavourite(ArrayList<String> favouriteFlagData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.modifyFavourite(favouriteFlagData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addPurposeDeclaration(ArrayList reqData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.addPurposeDeclaration(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGlobalPayData(ArrayList reqData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getGlobalPayData(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderOneToManyTxn(ArrayList reqData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getSenderOneToManyTxn(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getManySenderToOneReceiverList(ArrayList reqData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getManySenderToOneReceiverList(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderOneToManyTxnSameRecevier(ArrayList reqData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getSenderOneToManyTxnSameRecevier(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addTransactionAdditionalDtls(ArrayList reqData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.addTransactionAdditionalDtls(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderRiskDocRGTN(String groupId, String rgtn, String idType, String idNumber, String idExpiryDate, String idIssueDate, String placeOfIssue) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		return th.updateSenderRiskDocRGTN(groupId, rgtn, idType, idNumber, idExpiryDate, idIssueDate, placeOfIssue,
				new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addExttransactionDtls(ArrayList reqData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.addExttransactionDtls(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAmountDateSpecTransactionDetails(ArrayList reqData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getAmountDateSpecTransactionDetails(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderRecevierSameTransactionList(ArrayList reqData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getSenderRecevierSameTransactionList(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAmountDateSpecInboundTxnDtls(ArrayList reqData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getAmountDateSpecInboundTxnDtls(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSameReceiverFromDiffSenderInboundTxnDtls(ArrayList reqData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getSameReceiverFromDiffSenderInboundTxnDtls(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public String getExternalTransacvtionData(String groupId, String userId) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getExternalTransacvtionData(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int addTxnStamentEntry(ArrayList txnData)throws Throwable{

		if (th == null) {
			doLookUp();
		}

		return th.addTxnStamentEntry(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	
	
	
	public String toString() { 

		return "TransactionController -- WEB Contoller.";
	}
	
}
