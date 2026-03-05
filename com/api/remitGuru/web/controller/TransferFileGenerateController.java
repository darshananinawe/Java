/*
 * @(#)TransferFileGenerateController.java	5/3/2012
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

import com.api.remitGuru.component.controller.TransferFileGenerateHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class TransferFileGenerateController implements WebController {

	Context 		ctx  	= null;
	TransferFileGenerateHandler	tfgh 		= null;	

	public void doLookUp() {

		if (tfgh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfgh = (TransferFileGenerateHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfgh = HandlerBeanConfig.get(TransferFileGenerateHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "TransferFileGenerateController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	public String downloadFile(ArrayList fileGenerateInfo) throws Throwable {
		
		if (tfgh == null) {
			doLookUp();
		}

		return tfgh.downloadFile(fileGenerateInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransferFilesList(ArrayList fileInfo)throws Throwable {
		
		if (tfgh == null) {
			doLookUp();
		}

		return tfgh.getTransferFilesList(fileInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkTransactionDealRateRgtnExists(String rgtn, String groupId)throws Throwable {
		
		if (tfgh == null) {
			doLookUp();
		}

		return tfgh.checkTransactionDealRateRgtnExists(rgtn,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertTransactionDealRate(ArrayList addTxnInfo,ArrayList rgtnList)throws Throwable {
		
		if (tfgh == null) {
			doLookUp();
		}

		return tfgh.insertTransactionDealRate(addTxnInfo, rgtnList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTransferNo(String detailNo, String groupId)throws Throwable {
		
		if (tfgh == null) {
			doLookUp();
		}

		return tfgh.getTransferNo(detailNo, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAchTransferFilesList(ArrayList fileInfo)throws Throwable {
		
		if (tfgh == null) {
			doLookUp();
		}

		return tfgh.getAchTransferFilesList(fileInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransferFileTxnDetails(String srNo, String groupId)throws Throwable {
		
		if (tfgh == null) {
			doLookUp();
		}

		return tfgh.getTransferFileTxnDetails(srNo, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransferFileAchAccDetails(String srNo, String groupId) throws Throwable{
		
		if (tfgh == null) {
			doLookUp();
		}
		
		return tfgh.getTransferFileAchAccDetails(srNo, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() 
	{ 
		return "TransferFileGenerateController -- WEB Contoller.";
	}
	
}
