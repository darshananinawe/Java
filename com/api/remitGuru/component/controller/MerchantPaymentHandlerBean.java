/*
* @(#)MerchantPaymentHandlerBean.java	07-May-2013
*
* Copyright 2012 Auenues. All Rights Reserved.
* 
* This software is the proprietary information of Avenues.
* Use is subject to license terms.
*/

package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.MerchantPayment;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
* This class is a Stateless Session Bean for MerchantPayment.java
*
*
*
* @author		Avenues
* @version 	1.00, 07-May-2013
*/

@Stateless
@Remote(MerchantPaymentHandler.class)
public class MerchantPaymentHandlerBean implements MerchantPaymentHandler {

	MerchantPayment merchantPayment = new MerchantPayment();
	
	public ArrayList checkRequestId(String requestId, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return merchantPayment.checkRequestId(requestId, groupId);
	}
	
	public int setMerchTxnRequest(ArrayList merchTxnReq, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return merchantPayment.setMerchTxnRequest(merchTxnReq);
	}
	
	public int setMerchTxnResponse(ArrayList merchTxnRes, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return merchantPayment.setMerchTxnResponse(merchTxnRes);
	}
	
	public int setMerchantAuditTrail(String reqData, String dataFormat, String webName, String ipAddress, String reason, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return merchantPayment.setMerchantAuditTrail(reqData,dataFormat,webName,ipAddress,reason, groupId);
	}
	
	public int updateMerchantAuditTrail(int reqId, String reason, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return merchantPayment.updateMerchantAuditTrail(reqId,reason,groupId);
	}
	
	public ArrayList getMerchantPaymentDetails(ArrayList merchData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return merchantPayment.getMerchantPaymentDetails(merchData);
	}
	
	public ArrayList getAgentReport(ArrayList agentDtls, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return merchantPayment.getAgentReport(agentDtls);
	}
	
}
