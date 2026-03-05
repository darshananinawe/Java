/*
 * @(#)TransferRequestProcessorHandlerBean.java	04-May-2012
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

import com.api.remitGuru.component.domain.TransferRequestProcessor;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.TransferRequestHandlerDataObj;


/**
 * This class is a Stateless Session Bean for TransferRequestProcessor.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 22-Nov-2012
 */

@Stateless
@Remote(TransferRequestProcessorHandler.class)
public class TransferRequestProcessorHandlerBean implements TransferRequestProcessorHandler{
	
	private  SessionContext sessionContext = null;

	TransferRequestProcessor transferRequestProcessor = new TransferRequestProcessor();
	
	public int insertRequestData(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.insertRequestData(reqData);
	}
	
	public boolean isRequestIDExists(String groupId, String requestId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.isRequestIDExists(groupId,requestId);
	}
	
	public int insertTransferRequestData(TransferRequestHandlerDataObj trhDataObj, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.insertTransferRequestData(trhDataObj);
	}
	
	public int insertTransferResponseData(TransferRequestHandlerDataObj trhDataObj, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.insertTransferResponseData(trhDataObj);
	}
	
	public int updateTransferRequestStatus(TransferRequestHandlerDataObj trhDataObj, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.updateTransferRequestStatus(trhDataObj);
	}
	
	public int insertTransferRequestSessionDetails(TransferRequestHandlerDataObj trhDataObj, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.insertTransferRequestSessionDetails(trhDataObj);
	}
	
	public int updateTransferRequestSessionDetails(String groupId, String loginId, String sessionId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.updateTransferRequestSessionDetails(groupId, loginId, sessionId);
	}
	
	public int checkNoofLoginAttmpts(String groupId, String loginId, String userAgent, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.checkNoofLoginAttmpts(groupId,loginId,userAgent);
	}
	
	public boolean checkISLoggedIn(String groupId, String loginId, String sessionId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.checkISLoggedIn(groupId,loginId,sessionId);
	}
	
	public int logoutUser(String sessionId, String groupId , String logindId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.logoutUser(sessionId,groupId,logindId);
	}
	
	public String getLoginulId(String sessionId, String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.getLoginulId(sessionId,groupId,loginId);
	}
	public ArrayList getSMSRemitUserDetails(ArrayList userDetails, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.getSMSRemitUserDetails(userDetails);
	}

	public ArrayList getSMSTransferRequestDtls(ArrayList userDetails, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.getSMSTransferRequestDtls(userDetails);
	}

	public int addSMSTransferRequestDtls(ArrayList transferReqDtls, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.addSMSTransferRequestDtls(transferReqDtls);
	}

	public int updateSMSTransferRequestDtlsStatusById(String smsRemitTxnId, String toStatus, String loginId, String groupId, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.updateSMSTransferRequestDtlsStatusById(smsRemitTxnId,toStatus,loginId,groupId);
	}

	public int updateSMSTransferRequestDtlsRGTN(String smsRemitTxnId, String rgtn, String loginId, String groupId, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.updateSMSTransferRequestDtlsRGTN(smsRemitTxnId, rgtn, loginId, groupId);
	}

	public int updateSMSTransferRequestDtlsErrCode(String smsRemitTxnId, String errCode, String loginId, String groupId, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.updateSMSTransferRequestDtlsErrCode(smsRemitTxnId,errCode,loginId,groupId);
	}

	public int updateSMSTransferRequestDtlsStatus(ArrayList reqDtls, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.updateSMSTransferRequestDtlsStatus(reqDtls);
	}
	
	public ArrayList getSMSAccountDtlsByCountry(ArrayList userData, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.getSMSAccountDtlsByCountry(userData);
	}
	
	public int addTransferUser(ArrayList remitSMSData, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.addTransferUser(remitSMSData);
	}
	
	public ArrayList getSMSAccountDtlsById(ArrayList userData, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.getSMSAccountDtlsById(userData);
	}
	
	public ArrayList getSMSTransferUserList(String smsRemitUsrId, String groupId, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.getSMSTransferUserList(smsRemitUsrId, groupId);
	}
	
	public int addSMSTransferRegisteredUser(ArrayList userMobData, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.addSMSTransferRegisteredUser(userMobData);
	}
	
	public int modifySMSTransferRegisteredUser(ArrayList smsUsrData, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.modifySMSTransferRegisteredUser(smsUsrData);
	}
	
	public int modifySMSTransferUsers(ArrayList smsData, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.modifySMSTransferUsers(smsData);
	}
	
	public int updateTransferRequestAuditTrail(	ArrayList auditRequestResponseData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.updateTransferRequestAuditTrail(auditRequestResponseData);
	}
	
	public ArrayList getNotifications(ArrayList notfList, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.getNotifications(notfList);
	}
	
	public int addNotificationData(ArrayList lstNotificationList, Map<String,String> threadAttributes) { 
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.addNotificationData(lstNotificationList);
	}
	
	public ArrayList getNotificationsList(ArrayList arData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.getNotificationsList(arData);
	}
	
	public int updateNotificationData(ArrayList lstNotificationList, Map<String,String> threadAttributes) { 
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.updateNotificationData(lstNotificationList);
	}
	
	public ArrayList getAPIAuthData(ArrayList arData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.getAPIAuthData(arData);
	}
	
	
	public ArrayList getNotificationData(ArrayList arData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transferRequestProcessor.getNotificationData(arData);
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

	        return "TransferRequestProcessorHandler -- Stateless Session Bean.";
	    }
		
	}
