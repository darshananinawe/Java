/*
 * @(#)TransactionDisbursementController.java	11-June-2012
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

import com.api.remitGuru.component.controller.TransactionDisbursementHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			TransactionDisbursementController

*  Class Description:	This class acts as a <b>Web Controller</b> for TransactionDisbursement, forwards any request to SessionBean.

*  Methods List:   
  
    public ArrayList getDisbFileCheckerRecords(ArrayList txnInfo);
	
	public int updateDisbFileDownloadChecker(ArrayList txnData);
	
	public int getDisbFileGenerationQuery(ArrayList txnData);
	
	public ArrayList getTxnFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId);
	
	public ArrayList getDisbFileMakerRecords(ArrayList txnInfo);
	
	public int updateDisbFileDownloadMaker(ArrayList txnData);
	
	public ArrayList getDisbursementFilesList(ArrayList fileInfo);
	
	public int updateAmtDeliveredChecker(ArrayList txnData);
	
	public ArrayList getDisbFileMakerRecordsList(ArrayList txnInfo);
	
	public int updateDisbFileDownload(ArrayList txnData);
	
	public int updateDisbStatusMaker(ArrayList txnData);
	
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/.jsp

*  Version:				1.00, 11-June-2012

*  Author:				Shankar  
*  
*/

public class TransactionDisbursementController implements WebController {
	
	Context 		                  ctx  	= null;
	TransactionDisbursementHandler	th 		= null;	

	public void doLookUp() {

		if (th == null) {
			
			try {
				//ctx = getContextObject(this);
				//th = (TransactionDisbursementHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				th = HandlerBeanConfig.get(TransactionDisbursementHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "TransactionDisbursementController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	public ArrayList getDisbFileCheckerRecords(ArrayList txnInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getDisbFileCheckerRecords(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDisbFileDownloadChecker(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateDisbFileDownloadChecker(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getDisbFileGenerationQuery(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getDisbFileGenerationQuery(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnFileGenerationDetailQuery(srNo,rgtn,amount, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDisbFileMakerRecords(ArrayList txnInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getDisbFileMakerRecords(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDisbFileDownloadMaker(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateDisbFileDownloadMaker(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDisbursementFilesList(ArrayList fileInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getDisbursementFilesList(fileInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDisbursementFilesListWithReturn(ArrayList fileInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getDisbursementFilesListWithReturn(fileInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDisbursementFilesListWithBenefits(ArrayList fileInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getDisbursementFilesListWithBenefits(fileInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAmtDeliveredChecker(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateAmtDeliveredChecker(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDisbStatusUpdateMakerRecords(ArrayList txnInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getDisbStatusUpdateMakerRecords(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public ArrayList getDisbFileMakerRecordsList(ArrayList txnInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getDisbFileMakerRecordsList(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDisbFileDownload(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateDisbFileDownload(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDisbStatusMaker(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateDisbStatusMaker(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	

	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "TransactionDisbursementController -- WEB Contoller.";
	}
	
}
