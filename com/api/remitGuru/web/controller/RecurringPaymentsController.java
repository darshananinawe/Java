/*
 * @(#)RecurringPaymentsController.java	13-July-2012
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

import com.api.remitGuru.component.controller.RecurringPaymentsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			RecurringPaymentsController

*  Class Description:	This class acts as a <b>Web Controller</b> for RecurringPayments, forwards any request to SessionBean.

*  Methods List:   
*  
*   public ArrayList getRecurringPaymentsList(String sendGroupId, String sendUserId, String sendLoginId, String sendRoleId);
	
	public int addRecurringPayments(ArrayList payments);
	
	public ArrayList getRecurringPaymentsTransactionsList(String sendGroupId,ArrayList fileInfo);
	
	public ArrayList getScheduleTxnReminderDetail(String sendGroupId, String sendUserId, String sendLoginId, String sendRoleId);
	
	public int addSchedulePayments(ArrayList payments);
	
	public int updateSchedulePaymentSender(String senderGroupId,String senderUserID,String senderloginID,String strId);
	
	public int updateRecurringPaymentDetails(ArrayList recurringDetails);
						
*  Method Description:	

*  List of JSPs associated with this class:	transfer/secure/recurringPayments.jsp

*  Version:				1.00, 13-July-2012

*  Author:				Shankar  
*  
*/

public class RecurringPaymentsController implements WebController {
	
	Context 		           ctx  	= null;
	RecurringPaymentsHandler	rh 		= null;	

	public void doLookUp() {

		if (rh == null) {
			
			try {
				//ctx = getContextObject(this);
				//rh = (RecurringPaymentsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				rh = HandlerBeanConfig.get(RecurringPaymentsHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "RecurringPaymentsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public ArrayList getRecurringPaymentsList(ArrayList recData)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getRecurringPaymentsList(recData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int[] addRecurringPayments(ArrayList payments)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.addRecurringPayments(payments, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRecurringPaymentsTransactionsList(String sendGroupId,ArrayList fileInfo)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getRecurringPaymentsTransactionsList(sendGroupId,fileInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getScheduleTxnReminderDetail(String sendGroupId, String sendUserId, String sendLoginId, String sendRoleId)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getScheduleTxnReminderDetail(sendGroupId, sendUserId, sendLoginId, sendRoleId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addSchedulePayments(ArrayList payments)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.addSchedulePayments(payments, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSchedulePaymentSender(String senderGroupId,String senderUserID,String senderloginID,String strId)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.updateSchedulePaymentSender(senderGroupId,senderUserID,senderloginID,strId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateRecurringPaymentDetails(ArrayList recurringDetails)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.updateRecurringPaymentDetails(recurringDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRecurringPaymentsDetail(String sendGroupId, String sendUserId, String rpId) throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getRecurringPaymentsDetail(sendGroupId, sendUserId, rpId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addFavouriteScheduleTxn(ArrayList favData) throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.addFavouriteScheduleTxn(favData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRecurringPaymentsStatus(String sendGroupId, String rpId, String userId) throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getRecurringPaymentsStatus(sendGroupId, rpId, userId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReccurringTransactionDtls(String rgtn, String groupId) throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getReccurringTransactionDtls(rgtn, groupId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int cancelRecurringPaymentDetails(ArrayList recurringDetails)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.cancelRecurringPaymentDetails(recurringDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList isCancellationTimeValid(String groupId,String rpId,String uniqueRefNo)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.isCancellationTimeValid(groupId,rpId,uniqueRefNo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList<String> getRpId(String uniqueRefNo ,String groupId) throws Throwable {
		
		if (rh == null) {
			doLookUp();
		}
		
		return rh.getRpId(uniqueRefNo,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	// Business Methods for Controller

		/**
	     * Used to print the String representation of this object.
	     *
	     */
		public String toString() { 

			return "RecurringPaymentsController -- WEB Contoller.";
		}
		
	}
