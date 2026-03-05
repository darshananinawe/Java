/*
 * @(#)ReceiverController.java	07-May-2013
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

import com.api.remitGuru.component.controller.MerchantPaymentHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			MerchantPaymentController

*  Class Description:	This class acts as a <b>Web Controller</b> for MerchantPaymentController, forwards any request to SessionBean.

*  Methods List:        
  
		public ArrayList checkRequestId(String requestId, String groupId);
		
		public int setMerchTxnRequest(ArrayList merchTxnReq);
		
		public int setMerchTxnResponse(ArrayList merchTxnRes);
		
		public int setMerchantAuditTrail(String reqData, String dataFormat, String webName, String ipAddress, String reason);
		
		public int updateMerchantAuditTrail(int reqId, String reason);
		
		public ArrayList getMerchantPaymentDetails(ArrayList merchData);
		
		public ArrayList getAgentReport(ArrayList agentDtls);
    
*  Method Description:	

*  List of JSPs associated with this class:	transfer/jsp/pageRedirect.jsp, transfer/secure/transactionConfirmation.jsp

*  Version:				1.00, 07-May-2013

*  Author:				Avenues  
*  
*/

public class MerchantPaymentController implements WebController {
	
	Context 				ctx  	= null;
	MerchantPaymentHandler	mph 	= null;	

	public void doLookUp() {

		if (mph == null) {
			
			try {
				//ctx = getContextObject(this);
				//mph = (MerchantPaymentHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				mph = HandlerBeanConfig.get(MerchantPaymentHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "MerchantPaymentController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller
	
	public ArrayList checkRequestId(String requestId, String groupId)throws Throwable{
		
		if (mph == null) {
			doLookUp();
		}

		return mph.checkRequestId(requestId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
	}
	
	public int setMerchTxnRequest(ArrayList merchTxnReq)throws Throwable{
		
		if (mph == null) {
			doLookUp();
		}

		return mph.setMerchTxnRequest(merchTxnReq, new EJBThreadUtil().getThreadRequestAttributesAsMap());	
	}
	
	public int setMerchTxnResponse(ArrayList merchTxnRes)throws Throwable{
		
		if (mph == null) {
			doLookUp();
		}

		return mph.setMerchTxnResponse(merchTxnRes, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int setMerchantAuditTrail(String reqData, String dataFormat, String webName, String ipAddress, String reason, String groupId)throws Throwable{
		
		if (mph == null) {
			doLookUp();
		}

		return mph.setMerchantAuditTrail(reqData,dataFormat,webName,ipAddress,reason,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMerchantAuditTrail(int reqId, String reason, String groupId)throws Throwable{
		
		if (mph == null) {
			doLookUp();
		}

		return mph.updateMerchantAuditTrail(reqId,reason,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getMerchantPaymentDetails(ArrayList merchData)throws Throwable{
		
		if (mph == null) {
			doLookUp();
		}

		return mph.getMerchantPaymentDetails(merchData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgentReport(ArrayList agentDtls)throws Throwable{
		if (mph == null) {
			doLookUp();
		}

		return mph.getAgentReport(agentDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}
}
