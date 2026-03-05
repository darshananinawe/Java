/*
 * @(#)TransferRequestProcessorController.java	22-Nov-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.web.controller.transferWebServices;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Vector;

import javax.naming.Context;

import com.api.remitGuru.component.controller.TransferRequestProcessorHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransferRequestHandlerDataObj;
import com.api.remitGuru.web.controller.HandlerBeanConfig;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.WebController;


/**
*  Class Name:			TransferRequestProcessorController

*  Class Description:	This class acts as a <b>Web Controller</b> for TransferRequestProcessor, forwards any request to SessionBean.

*  Methods List:   
*  
*   public int insertRequestData(ArrayList reqData);
	
	public Hashtable checkServerSideValidation(TransferRequestHandlerDataObj trhDataObj);
	
	public boolean isRequestIDExists(String groupId, String requestId);
	
	public int insertTransferRequestData(TransferRequestHandlerDataObj trhDataObj);
	
	public int insertTransferResponseData(TransferRequestHandlerDataObj trhDataObj);
	
	public int updateTransferRequestStatus(TransferRequestHandlerDataObj trhDataObj);
	
	public int insertTransferRequestSessionDetails(TransferRequestHandlerDataObj trhDataObj);
	
	public int updateTransferRequestSessionDetails(String groupId, String loginId, String sessionId);
	
	public int checkNoofLoginAttmpts(String groupId, String loginId, String userAgent);
	
	public boolean checkISLoggedIn(String groupId, String loginId, String sessionId);
	
	public int logoutUser(String sessionId, String groupId , String logindId);
	
	public String getLoginulId(String sessionId, String groupId, String loginId);
	
	public ArrayList getSMSAccountDtlsByCountry(ArrayList userData);
	
	public int addTransferUser(ArrayList remitSMSData)
	
	public ArrayList getSMSAccountDtlsById(ArrayList userData);
	
	public ArrayList getSMSTransferUserList(String smsRemitUsrId, String groupId);
	
	public int addSMSTransferRegisteredUser(ArrayList userMobData);
	
	public int modifySMSTransferRegisteredUser(ArrayList smsUsrData);
	
	public int modifySMSTransferUsers(ArrayList smsData);
	
	public int updateTransferRequestAuditTrail(ArrayList auditRequestResponseData);
	
	public ArrayList getNotifications(ArrayList notfList);
	
	public int addNotificationData(ArrayList lstNotificationList);
	
	public ArrayList getNotificationsList(ArrayList arData);
	
	public int updateNotificationData(ArrayList lstNotificationList);
	
	public ArrayList getNotificationData(ArrayList arData);
				
*  Method Description:	

*  List of JSPs associated with this class:

*  Version:				1.00, 22-Nov-2012

*  Author:				Avenues  
*  
*/

public class TransferRequestProcessorController implements WebController  {
	
	Context 						ctx  	= null;
	TransferRequestProcessorHandler	th 		= null;	

	/*public void doLookUp() {

		if (th == null) {
			
			try {
				Properties props = new Properties();
				String strContextFactory	= EnvProperties.getValue("EJBCONTEXTFACTORY");
				props.put(Context.INITIAL_CONTEXT_FACTORY,  strContextFactory);
				String strProviderUrl		= EnvProperties.getValue("EJBPROVIDERURL");
				props.put(Context.PROVIDER_URL, strProviderUrl);
				ctx = new InitialContext(props);				
				String strContextUrl		= EnvProperties.getValue("EJBCONTEXTURL");
				
				String myURL = "TransferRequestProcessorHandlerBean!com.api.remitGuru.component.controller.TransferRequestProcessorHandler";
				th	    = (TransferRequestProcessorHandler) ctx.lookup(strContextUrl + myURL);
				
				/*java.util.Hashtable env		= new java.util.Hashtable();
				String strContextFactory	= EnvProperties.getValue("EJBCONTEXTFACTORY");
				env.put(Context.INITIAL_CONTEXT_FACTORY,strContextFactory);
				String strProviderUrl		= EnvProperties.getValue("EJBPROVIDERURL");
				env.put(Context.PROVIDER_URL,strProviderUrl);
				String myURL				= "TransferRequestProcessorHandlerBean/remote";	
				ctx		= new InitialContext(env);
			    th		= (TransferRequestProcessorHandler) ctx.lookup(myURL);	*/
			/*}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "TransferRequestProcessorController.java", "Controller", t, Logger.ERROR);
			}
		}
	}*/	
	
	public void doLookUp() {

		if (th == null) {
			
			try {
				//ctx = getContextObject(this);
				//th = (TransferRequestProcessorHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				th = HandlerBeanConfig.get(TransferRequestProcessorHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "AccountController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public int insertRequestData(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.insertRequestData(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isRequestIDExists(String groupId, String requestId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.isRequestIDExists(groupId,requestId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTransferRequestData(TransferRequestHandlerDataObj trhDataObj)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.insertTransferRequestData(trhDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTransferResponseData(TransferRequestHandlerDataObj trhDataObj)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.insertTransferResponseData(trhDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransferRequestStatus(TransferRequestHandlerDataObj trhDataObj)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTransferRequestStatus(trhDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTransferRequestSessionDetails(TransferRequestHandlerDataObj trhDataObj)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.insertTransferRequestSessionDetails(trhDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransferRequestSessionDetails(String groupId, String loginId, String sessionId)throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.updateTransferRequestSessionDetails(groupId, loginId, sessionId, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
	}
	
	public int checkNoofLoginAttmpts(String groupId, String loginId, String userAgent)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.checkNoofLoginAttmpts(groupId,loginId,userAgent, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean checkISLoggedIn(String groupId, String loginId, String sessionId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.checkISLoggedIn(groupId,loginId,sessionId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int logoutUser(String sessionId, String groupId , String logindId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.logoutUser(sessionId,groupId,logindId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getLoginulId(String sessionId, String groupId, String loginId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getLoginulId(sessionId,groupId,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSMSRemitUserDetails(ArrayList userDetails) throws Throwable {    
		
		if (th == null) {
			doLookUp();
		}

		return th.getSMSRemitUserDetails(userDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getSMSTransferRequestDtls(ArrayList userDetails) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.getSMSTransferRequestDtls(userDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateSMSTransferRequestDtlsStatusById(String smsRemitTxnId,String toStatus, String loginId, String groupId) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.updateSMSTransferRequestDtlsStatusById(smsRemitTxnId,toStatus,loginId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateSMSTransferRequestDtlsRGTN(String smsRemitTxnId,String rgtn, String loginId, String groupId) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.updateSMSTransferRequestDtlsRGTN(smsRemitTxnId,rgtn,loginId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateSMSTransferRequestDtlsErrCode(String smsRemitTxnId,String errCode, String loginId, String groupId) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.updateSMSTransferRequestDtlsErrCode(smsRemitTxnId,errCode,loginId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateSMSTransferRequestDtlsStatus(ArrayList reqDtls) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.updateSMSTransferRequestDtlsStatus(reqDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int addSMSTransferRequestDtls(ArrayList transferReqDtls) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.addSMSTransferRequestDtls(transferReqDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSMSAccountDtlsByCountry(ArrayList userData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.getSMSAccountDtlsByCountry(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addTransferUser(ArrayList remitSMSData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.addTransferUser(remitSMSData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSMSAccountDtlsById(ArrayList userData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.getSMSAccountDtlsById(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSMSTransferUserList(String smsRemitUsrId, String groupId) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.getSMSTransferUserList(smsRemitUsrId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addSMSTransferRegisteredUser(ArrayList userMobData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.addSMSTransferRegisteredUser(userMobData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifySMSTransferRegisteredUser(ArrayList smsUsrData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.modifySMSTransferRegisteredUser(smsUsrData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifySMSTransferUsers(ArrayList smsData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}

		return th.modifySMSTransferUsers(smsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransferRequestAuditTrail(ArrayList auditRequestResponseData) throws Throwable {
	
		if (th == null) {
			doLookUp();
		}

		return th.updateTransferRequestAuditTrail(auditRequestResponseData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getNotifications(ArrayList notfList) throws Throwable {
	
		if (th == null) {
			doLookUp();
		}
		
		return th.getNotifications(notfList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addNotificationData(ArrayList lstNotificationList) throws Throwable { 
		

		if (th == null) {
			doLookUp();
		}
		
		return th.addNotificationData(lstNotificationList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getNotificationsList(ArrayList arData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getNotificationsList(arData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateNotificationData(ArrayList lstNotificationList) throws Throwable { 
		

		if (th == null) {
			doLookUp();
		}
		
		return th.updateNotificationData(lstNotificationList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getNotificationData(ArrayList arData) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getNotificationData(arData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAPIAuthData(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getAPIAuthData(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public LinkedHashMap checkServerSideValidation(TransferRequestHandlerDataObj trhDataObj)
	{
		Vector vecSiteValidation = null;
		LinkedHashMap ht = null;
		
		String[] valChkArray = new String[2];

		com.api.remitGuru.web.controller.SiteValidations siteValidation = new com.api.remitGuru.web.controller.SiteValidations();
	
		siteValidation.initializeValidation();			
		
		//validation for requestId
		siteValidation.checkMandatoryTxtbox("requestId", "label.common.requestId",trhDataObj.getRequestId());
		//siteValidation.checkStringValue("requestId", "label.common.requestId",trhDataObj.getRequestId());
		
		//validation for requestType
		siteValidation.checkMandatoryTxtbox("requestType", "label.common.requestType",trhDataObj.getRequestType());
		siteValidation.checkStringValue("requestType", "label.common.requestType",trhDataObj.getRequestType());

		//validation for channelId
		siteValidation.checkMandatoryTxtbox("channelId", "label.common.channelId",trhDataObj.getChannelId());
		siteValidation.checkStringValue("channelId", "label.common.channelId",trhDataObj.getChannelId());

		//validation for clientId
		siteValidation.checkMandatoryTxtbox("clientId", "label.common.clientId",trhDataObj.getClientId());
		
		if(trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS"))
			siteValidation.checkNumericValue("clientId", "label.common.clientId",trhDataObj.getClientId());
		else
			siteValidation.checkStringValue("clientId", "label.common.clientId",trhDataObj.getClientId());
		
		//validation for groupId
		siteValidation.checkMandatoryTxtbox("groupId", "label.common.groupId",trhDataObj.getGroupId());
		siteValidation.checkStringValue("groupId", "label.common.groupId",trhDataObj.getGroupId());

		//validation for loginId
		siteValidation.checkMandatoryTxtbox("loginId", "label.common.loginId",trhDataObj.getLoginId());
		siteValidation.checkValidLoginID("loginId", "label.common.loginId",trhDataObj.getLoginId());
		
		//validation for ipAddress
		siteValidation.checkMandatoryTxtbox("ipAddress", "label.common.ipAddress",trhDataObj.getIpAddress());
		//siteValidation.checkNumericValue("ipAddress", "label.common.ipAddress",trhDataObj.getIpAddress());

		//validation for Key
		siteValidation.checkMandatoryTxtbox("key", "label.common.key",trhDataObj.getKey());
		siteValidation.validateMessage("key", "label.common.key", trhDataObj.getKey());
		siteValidation.validateLength("key", "label.common.key", trhDataObj.getKey(),1,500);
		//Also Check Key Logic //tbd		

		if((!trhDataObj.getRequestType().equals("LOGIN") && !trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS") && !trhDataObj.getRequestType().equals("CONTACTME") && !trhDataObj.getRequestType().equals("REGISTRATION") && !trhDataObj.getChannelId().equals("SMS") && !trhDataObj.getChannelId().equals("WHATSAPP") && !trhDataObj.getRequestType().equals("IPCOUNTRYCHECK") && !trhDataObj.getRequestType().equals("QUICKTRANSFER") && !trhDataObj.getRequestType().equals("FORGOTPASSWORD") && !trhDataObj.getRequestType().equals("UNLOCKACCOUNT") && !trhDataObj.getRequestType().equals("GETRGTNDETAILS") && !trhDataObj.getRequestType().equals("RACB") && !trhDataObj.getRequestType().equals("NOTIFICATIONS") && !trhDataObj.getRequestType().equals("FEEDBACK") && !trhDataObj.getRequestType().equals("LOGINCHECK") && !trhDataObj.getRequestType().equals("ONECARDTXN")) || ((trhDataObj.getRequestType().equals("QUICKTRANSFER") && !trhDataObj.getLoginId().equals("DUMMYLOGINID")) || ((trhDataObj.getRequestType().equals("GETRGTNDETAILS") || trhDataObj.getRequestType().equals("RACB") || trhDataObj.getRequestType().equals("FEEDBACK")) && trhDataObj.getSessionId() != null)))
		{
			//validation for sessionId
			siteValidation.checkMandatoryTxtbox("sessionId", "label.common.sessionId",trhDataObj.getSessionId());
			siteValidation.checkNumericValue("sessionId", "label.common.sessionId",trhDataObj.getSessionId());
		}

		if(trhDataObj.getRequestType().equals("LOGIN"))
		{
			//validation for password
			siteValidation.checkMandatoryTxtbox("password", "label.common.password",trhDataObj.getPassword());
			siteValidation.checkSpaceValueEntered("password", "label.common.password",trhDataObj.getPassword());
			siteValidation.checkValidPassword("password", "label.common.password",trhDataObj.getPassword());

			//validation for noofAttempts
			siteValidation.checkMandatoryTxtbox("noofAttempts", "label.common.noofAttempts",trhDataObj.getNoofAttempts());
			siteValidation.checkNumericValue("noofAttempts", "label.common.noofAttempts",trhDataObj.getNoofAttempts());
			siteValidation.validateLength("noofAttempts", "label.common.noofAttempts", trhDataObj.getNoofAttempts(),1,2);
		}		
		else if(trhDataObj.getRequestType().equals("EXCHANGERATE") || trhDataObj.getRequestType().equals("SENDMONEY"))
		{
			//validation for sendCountry
			siteValidation.checkMandatoryTxtbox("sendCountry", "label.common.sendCountry", trhDataObj.getSendCountry());
			siteValidation.checkSpaceValueEntered("sendCountry", "label.common.sendCountry", trhDataObj.getSendCountry());
			//siteValidation.checkStringValue("sendCountry", "label.common.sendCountry", trhDataObj.getSendCountry());

			//validation for recvCountry
			siteValidation.checkMandatoryTxtbox("recvCountry", "label.common.recvCountry", trhDataObj.getRecvCountry());
			siteValidation.checkSpaceValueEntered("recvCountry", "label.common.recvCountry", trhDataObj.getRecvCountry());
			//siteValidation.checkStringValue("recvCountry", "label.common.recvCountry", trhDataObj.getRecvCountry());
		}
		else if(trhDataObj.getRequestType().equals("TRANSACTION") || trhDataObj.getRequestType().equals("TXNREVIEW"))
		{			
			//validation for sendCountry
			siteValidation.checkMandatoryTxtbox("sendCountry", "label.common.sendCountry", trhDataObj.getSendCountry());
			siteValidation.checkSpaceValueEntered("sendCountry", "label.common.sendCountry", trhDataObj.getSendCountry());
			//siteValidation.checkStringValue("sendCountry", "label.common.sendCountry", trhDataObj.getSendCountry());

			//validation for recvCountry
			siteValidation.checkMandatoryTxtbox("recvCountry", "label.common.recvCountry", trhDataObj.getRecvCountry());
			siteValidation.checkSpaceValueEntered("recvCountry", "label.common.recvCountry", trhDataObj.getRecvCountry());
			//siteValidation.checkStringValue("recvCountry", "label.common.recvCountry", trhDataObj.getRecvCountry());

			//validation for sendMode
			siteValidation.checkMandatoryTxtbox("sendMode", "label.common.sendMode",trhDataObj.getSendMode());
			//siteValidation.validateName("sendMode", "label.common.sendMode",trhDataObj.getSendMode()); 
			//siteValidation.checkStringValue("sendMode", "label.common.sendMode",trhDataObj.getSendMode());

			//validation for receiver
			siteValidation.checkMandatoryTxtbox("receiver", "label.common.receiver",trhDataObj.getReceiver());
			siteValidation.validateTextWithSeperator("receiver", "label.common.receiver",trhDataObj.getReceiver(),"~",0);

			//validation for amount
			siteValidation.checkMandatoryTxtbox("amount", "label.common.amount",trhDataObj.getAmount());
			siteValidation.checkSpaceValueEntered("amount", "label.common.amount",trhDataObj.getAmount());
			siteValidation.checkNumericValue("amount","label.common.amount",trhDataObj.getAmount());
			siteValidation.checkIsPositive("amount","label.common.amount",trhDataObj.getAmount());
			siteValidation.validateLength("amount","label.common.amount",trhDataObj.getAmount(),1,10);

			//validation for purpose
			siteValidation.checkMandatoryTxtbox("purpose", "label.common.purposeOfSending", trhDataObj.getPurpose());
			siteValidation.checkSpaceValueEntered("purpose", "label.common.purposeOfSending", trhDataObj.getPurpose());
			siteValidation.validateMessage("purpose", "label.common.purposeOfSending", trhDataObj.getPurpose());
			
			if(!(trhDataObj.getSendCountry().split("-")[0]).equals("CA") && !(trhDataObj.getSendCountry().split("-")[0]).equals("US"))
			{			
				//validation for bankName
				siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", trhDataObj.getBankName());
				siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", trhDataObj.getBankName());
				siteValidation.validateBankName("bankName", "label.common.bankName", trhDataObj.getBankName());
			}

			//validation for accountNo
			siteValidation.checkMandatoryTxtbox("accountNo", "label.common.accountNo", trhDataObj.getAccountNo());
			siteValidation.checkIsPositive("accountNo", "label.common.accountNo", trhDataObj.getAccountNo());
			siteValidation.checkNumericValueUserMsg("accountNo", "label.common.accountNo", trhDataObj.getAccountNo());
			siteValidation.checkSpaceValueEntered("accountNo", "label.common.accountNo", trhDataObj.getAccountNo());		
			if(!(trhDataObj.getSendCountry().split("-")[0]).equals("CA") && !(trhDataObj.getSendCountry().split("-")[0]).equals("US"))
				siteValidation.validateLength("accountNo", "label.common.accountNo", trhDataObj.getAccountNo(),5,30);

			//validation for personalMessage
			//siteValidation.checkMandatoryTxtbox("personalMessage", "label.common.personalMessage", trhDataObj.getPurpose());
			siteValidation.checkSpaceValueEntered("personalMessage", "label.common.message", trhDataObj.getPurpose());
			siteValidation.validateMessage("personalMessage", "label.common.message", trhDataObj.getPurpose());
			
			//validation for promoCode
			if(trhDataObj.getPromoCode() != null && !trhDataObj.getPromoCode().equals(""))
			{
				siteValidation.validatePromoCode("promoCode", "label.common.promoCode", trhDataObj.getPromoCode());
				
				if(trhDataObj.getPromoCode().equalsIgnoreCase("Other"))
				{
					siteValidation.checkMandatoryTxtbox("promoCode", "label.common.promoCode", trhDataObj.getPromoCode());
					siteValidation.validatePromoCode("promoCode", "label.common.promoCode", trhDataObj.getPromoCode());
				}
			}
		}
		else if(trhDataObj.getRequestType().equals("TRACENOUPDATE"))
		{
			//validation for rgtn
			siteValidation.checkMandatoryTxtbox("rgtn", "rgtn", trhDataObj.getRgtn());
			
			//validation for traceno
			siteValidation.checkMandatoryTxtbox("traceNo", "label.common.traceNo", trhDataObj.getTraceNo());
		}
		else if(trhDataObj.getRequestType().equals("GETRGTNDETAILS") || trhDataObj.getRequestType().equals("REPEATREMITTANCE"))
		{
			//validation for rgtn
			siteValidation.checkMandatoryTxtbox("rgtn", "rgtn", trhDataObj.getRgtn());
		}
		else if(trhDataObj.getRequestType().equals("GETMERCHRGTNDTLS"))
		{
			siteValidation.checkMandatoryTxtbox("rgtn", "rgtn", trhDataObj.getRgtn());
			siteValidation.checkMandatoryTxtbox("orderNo", "label.common.orderNo", trhDataObj.getOrderNo());
			siteValidation.checkSpaceValueEntered("orderNo", "label.common.orderNo", trhDataObj.getOrderNo());
			siteValidation.validateNumericOrAlphaNumeric("orderNo", "label.common.orderNo", trhDataObj.getOrderNo(),1,100);
		}
		else if(trhDataObj.getRequestType().equals("REFERFRIEND") || trhDataObj.getRequestType().equals("CONTACTME"))
		{
			siteValidation.checkMandatoryTxtbox("firstName", "label.common.firstName", trhDataObj.getFirstName());
			siteValidation.checkSpaceValueEntered("firstName", "label.common.firstName", trhDataObj.getFirstName());
			siteValidation.validateName("firstName", "label.common.firstName", trhDataObj.getFirstName());

			siteValidation.checkMandatoryTxtbox("lastName", "label.common.lastName", trhDataObj.getLastName());
			siteValidation.checkSpaceValueEntered("lastName", "label.common.lastName", trhDataObj.getLastName());
			siteValidation.validateName("lastName", "label.common.lastName", trhDataObj.getLastName());

			siteValidation.checkMandatoryTxtbox("emailId", "label.common.email", trhDataObj.getEmail());
			siteValidation.checkSpaceValueEntered("emailId", "label.common.email", trhDataObj.getEmail());
			siteValidation.validateEmailId("emailId","email", trhDataObj.getEmail());	

			siteValidation.checkMandatoryTxtbox("mobile", "label.common.mobileNumber", trhDataObj.getMobileNo());
			siteValidation.checkSpaceValueEntered("mobile", "label.common.mobileNumber", trhDataObj.getMobileNo());
			siteValidation.validatePhoneNo("mobile", "label.common.mobileNumber", trhDataObj.getMobileNo(),7,15);

			siteValidation.checkMandatoryTxtbox("country", "label.common.country",trhDataObj.getCountry());
			siteValidation.checkSpaceValueEntered("country", "label.common.country",trhDataObj.getCountry());
			siteValidation.checkStringValue("country", "label.common.country",trhDataObj.getCountry());				
		}
		else if(trhDataObj.getRequestType().equals("GETIFSCDATA"))
		{
			siteValidation.checkMandatoryTxtbox("ifscCode", "label.common.ifscCode", trhDataObj.getRecvDataObj().getMicr());
			siteValidation.checkSpaceValueEntered("ifscCode", "label.common.ifscCode", trhDataObj.getRecvDataObj().getMicr());
			siteValidation.checkAlphaNumeric("ifscCode", "label.common.ifscCode", trhDataObj.getRecvDataObj().getMicr());
		}
		else if(trhDataObj.getRequestType().equals("RECEIVERADD"))
		{
			siteValidation.checkMandatoryTxtbox("deliveryOption", "label.common.deliveryOption", trhDataObj.getRecvDataObj().getReceiveModeCode());
			siteValidation.checkStringValue("deliveryOption", "label.common.deliveryOption", trhDataObj.getRecvDataObj().getReceiveModeCode());
			
			if(trhDataObj.getRecvDataObj().getReceiveModeCode().equalsIgnoreCase("DC"))
			{
				siteValidation.checkMandatoryTxtbox("ifscCode", "label.common.ifscCode", trhDataObj.getRecvDataObj().getMicr());
				siteValidation.checkSpaceValueEntered("ifscCode", "label.common.ifscCode", trhDataObj.getRecvDataObj().getMicr());
				siteValidation.checkAlphaNumeric("ifscCode", "label.common.ifscCode", trhDataObj.getRecvDataObj().getMicr());
				
				if(!trhDataObj.getRecvDataObj().getMicr().equals(""))
				{
					if (!trhDataObj.getRecvDataObj().getBankName().equals(""))
						trhDataObj.getRecvDataObj().setBankName(trhDataObj.getRecvDataObj().getBankName().split("~")[1]);
					
					siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", trhDataObj.getRecvDataObj().getBankName());
					siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", trhDataObj.getRecvDataObj().getBankName());
					siteValidation.validateBankName("bankName", "label.common.bankName", trhDataObj.getRecvDataObj().getBankName());
					
					siteValidation.checkMandatoryTxtbox("bankState", "label.common.bankBranchState", trhDataObj.getRecvDataObj().getBankState());
					siteValidation.checkSpaceValueEntered("bankState", "label.common.bankBranchState", trhDataObj.getRecvDataObj().getBankState());
					siteValidation.validateCityState("bankState", "label.common.bankBranchState", trhDataObj.getRecvDataObj().getBankState());
	
					siteValidation.checkMandatoryTxtbox("bankCity", "Bank City", trhDataObj.getRecvDataObj().getBankCity());
					siteValidation.checkSpaceValueEntered("bankCity", "Bank City", trhDataObj.getRecvDataObj().getBankCity());
					siteValidation.validateCityState("bankCity", "Bank City", trhDataObj.getRecvDataObj().getBankCity());
	
					siteValidation.checkMandatoryTxtbox("bankBranch", "label.common.bankBranch", trhDataObj.getRecvDataObj().getBankBranch());
					siteValidation.checkSpaceValueEntered("bankBranch", "label.common.bankBranch", trhDataObj.getRecvDataObj().getBankBranch());
					siteValidation.validateAddress("bankBranch", "label.common.bankBranch", trhDataObj.getRecvDataObj().getBankBranch());
					
					if (trhDataObj.getRecvDataObj().getBankName().equalsIgnoreCase("THE FEDERAL BANK LTD"))
					{
						siteValidation.validateNumericOrAlphaNumeric("accNumber", "label.common.accountNo",trhDataObj.getRecvDataObj().getAccNumber(),14,14);
					}
					else if(trhDataObj.getRecvDataObj().getBankName().equalsIgnoreCase("STATE BANK OF TRAVANCORE") || trhDataObj.getRecvDataObj().getBankName().equalsIgnoreCase("STATE BANK OF INDIA"))
					{
						siteValidation.validateNumericOrAlphaNumeric("accNumber", "label.common.accountNo",trhDataObj.getRecvDataObj().getAccNumber(),11,11);
					}
					else if (trhDataObj.getRecvDataObj().getBankName().equalsIgnoreCase("CITIBANK NA"))
					{
						siteValidation.validateNumericOrAlphaNumeric("accNumber", "label.common.accountNo",trhDataObj.getRecvDataObj().getAccNumber(),10,10);
					}
					else if (trhDataObj.getRecvDataObj().getBankName().equalsIgnoreCase("AXIS BANK"))
					{
						siteValidation.validateNumericOrAlphaNumeric("accNumber", "label.common.accountNo",trhDataObj.getRecvDataObj().getAccNumber(),15,15);
					}
					else
					{
						siteValidation.validateNumericOrAlphaNumeric("accNumber", "label.common.accountNo", trhDataObj.getRecvDataObj().getAccNumber(),5,30);
					}
				}
				
				siteValidation.checkMandatoryTxtbox("accNumber", "label.common.accountNo", trhDataObj.getRecvDataObj().getAccNumber());
				siteValidation.checkSpaceValueEntered("accNumber", "label.common.accountNo", trhDataObj.getRecvDataObj().getAccNumber());

				siteValidation.checkMandatoryTxtbox("accType", "label.common.accountType", trhDataObj.getRecvDataObj().getAccType());
				siteValidation.checkSpaceValueEntered("accType", "label.common.accountType", trhDataObj.getRecvDataObj().getAccType());
				siteValidation.checkStringValue("accType", "label.common.accountType", trhDataObj.getRecvDataObj().getAccType());
			}
			
			siteValidation.checkMandatoryTxtbox("firstName", "label.common.firstName", trhDataObj.getRecvDataObj().getFirstName());
			siteValidation.checkSpaceValueEntered("firstName", "label.common.firstName", trhDataObj.getRecvDataObj().getFirstName());
			siteValidation.validateName("firstName", "label.common.firstName", trhDataObj.getRecvDataObj().getFirstName());

			siteValidation.checkMandatoryTxtbox("lastName", "label.common.lastName", trhDataObj.getRecvDataObj().getLastName());
			siteValidation.checkSpaceValueEntered("lastName", "label.common.lastName", trhDataObj.getRecvDataObj().getLastName());
			siteValidation.validateName("lastName", "label.common.lastName", trhDataObj.getRecvDataObj().getLastName());

			siteValidation.checkMandatoryTxtbox("nickName", "label.common.nickName", trhDataObj.getRecvDataObj().getNickName());
			siteValidation.checkSpaceValueEntered("nickName", "label.common.nickName", trhDataObj.getRecvDataObj().getNickName());
			siteValidation.validateNickName("nickName", "label.common.nickName", trhDataObj.getRecvDataObj().getNickName());

			siteValidation.checkMandatoryTxtbox("address", "label.common.address", trhDataObj.getRecvDataObj().getAddress1());
			siteValidation.checkSpaceValueEntered("address", "label.common.address", trhDataObj.getRecvDataObj().getAddress1());
			siteValidation.validateAddress("address", "label.common.address", trhDataObj.getRecvDataObj().getAddress1());

			siteValidation.checkMandatoryTxtbox("state", "label.common.state", trhDataObj.getRecvDataObj().getState());
			siteValidation.checkSpaceValueEntered("state", "label.common.state", trhDataObj.getRecvDataObj().getState());
			siteValidation.validateCityState("state", "label.common.state", trhDataObj.getRecvDataObj().getState());
			
			siteValidation.checkMandatoryTxtbox("city", "label.common.city", trhDataObj.getRecvDataObj().getCity());
			siteValidation.checkSpaceValueEntered("city", "label.common.city", trhDataObj.getRecvDataObj().getCity());
			siteValidation.validateCityState("city", "label.common.city", trhDataObj.getRecvDataObj().getCity());

			siteValidation.checkMandatoryTxtbox("pincode", "label.common.pincode", trhDataObj.getRecvDataObj().getPincode());
			siteValidation.checkSpaceValueEntered("pincode", "label.common.pincode", trhDataObj.getRecvDataObj().getPincode());
			siteValidation.validateCountryZipCode("pincode", "label.common.pincode", trhDataObj.getRecvDataObj().getCountryCode(), trhDataObj.getRecvDataObj().getPincode());

			if(!trhDataObj.getRecvDataObj().getEmailId().equals(""))
			{
				siteValidation.checkMandatoryTxtbox("email", "label.common.email", trhDataObj.getRecvDataObj().getEmailId());
				siteValidation.checkSpaceValueEntered("email", "label.common.email", trhDataObj.getRecvDataObj().getEmailId());
				siteValidation.validateEmailId("email", "email",trhDataObj.getRecvDataObj().getEmailId());
				siteValidation.validateDomain("email", trhDataObj.getRecvDataObj().getEmailId());
			}
			
			valChkArray = trhDataObj.getRecvDataObj().getMobile().split("-");
			
			if(valChkArray.length == 2 && !valChkArray[0].equals("") && !valChkArray[1].equals(""))
			{
				siteValidation.checkMandatoryTxtbox("mobileCountryCode", "label.common.mobileCountryCode", trhDataObj.getRecvDataObj().getMobile().split("-")[0]);
				siteValidation.validatePhoneNo("mobileCountryCode", "label.common.mobileCountryCode", trhDataObj.getRecvDataObj().getMobile().split("-")[0],1,3);
				siteValidation.checkMandatoryTxtbox("mobileNo", "label.common.mobileNo", trhDataObj.getRecvDataObj().getMobile().split("-")[1]);
				siteValidation.checkSpaceValueEntered("mobileNo", "label.common.mobileNo", trhDataObj.getRecvDataObj().getMobile().split("-")[1]);
				siteValidation.validatePhoneNo("mobileNo", "label.common.mobileNo", trhDataObj.getRecvDataObj().getMobile().split("-")[1],10,10);
			}
			else
			{
				siteValidation.addErrorMessage("mobileNo", "constraint.AssertValid.violated", "context", "label.common.mobileNo", trhDataObj.getRecvDataObj().getMobile());
				valChkArray = null;
			}

			if (!trhDataObj.getRecvDataObj().getResPhone().equals(""))
			{
				siteValidation.checkMandatoryTxtbox("phoneNo", "label.common.phoneNo", trhDataObj.getRecvDataObj().getResPhone());
				siteValidation.checkSpaceValueEntered("phoneNo", "label.common.phoneNo", trhDataObj.getRecvDataObj().getResPhone());
				siteValidation.validatePhoneNo("phoneNo", "label.common.phoneNo", trhDataObj.getRecvDataObj().getResPhone(),7,14);
			}
		}
		else if(trhDataObj.getRequestType().equals("REGISTRATION"))
		{
			int minSizeAreaCode = 0, maxSizeAreaCode = 0, minSizePhoneNo = 0, maxSizePhoneNo = 0, minMobileNo = 0, maxMobileNo = 0, minSizePostCode=0, maxSizePostCode=0;
			
			String phoneCodes = EnvProperties.getPropertyValue("PHONECODES") == null ? "" : EnvProperties.getPropertyValue("PHONECODES");
			boolean phoneFlag = true, mobFlag = true, euroFlag= true;
			String postCodeConditon ="";
			
			String [] phoneCodesArr = phoneCodes.split("\\|");
			
			for(int i=0; i<phoneCodesArr.length; i++)
			{
				if(trhDataObj.getRgUserDataObj().getTelNo() != null && phoneCodesArr[i].split("~")[0].equals(trhDataObj.getRgUserDataObj().getTelNo().split("-")[0]) && phoneFlag && !trhDataObj.getRgUserDataObj().getTelNo().equals(""))
				{
					minSizeAreaCode = Integer.parseInt(phoneCodesArr[i].split("~")[1]);
					maxSizeAreaCode = Integer.parseInt(phoneCodesArr[i].split("~")[2]);
					minSizePhoneNo = Integer.parseInt(phoneCodesArr[i].split("~")[3]);
					maxSizePhoneNo = Integer.parseInt(phoneCodesArr[i].split("~")[4]);
					phoneFlag = false;
				}

				if(phoneCodesArr[i].split("~")[0].equals(trhDataObj.getRgUserDataObj().getMobile().split("-")[0]) && mobFlag)
				{
					minMobileNo = Integer.parseInt(phoneCodesArr[i].split("~")[5]);
					maxMobileNo = Integer.parseInt(phoneCodesArr[i].split("~")[6]);
					mobFlag = false;
				}
				
				if(trhDataObj.getRgUserDataObj().getCountryCode().equals("EU"))
				{
					if(phoneCodesArr[i].split("~")[10].equals(trhDataObj.getRgUserDataObj().getAddress5().split("~")[0]) && euroFlag) //euroCountry - euro country variable
					{
						minSizePostCode = Integer.parseInt(phoneCodesArr[i].split("~")[7]);
						maxSizePostCode = Integer.parseInt(phoneCodesArr[i].split("~")[8]);	
						postCodeConditon    = phoneCodesArr[i].split("~")[9];	
						euroFlag = false;
					}
				}
				else
				{
					if(phoneCodesArr[i].split("~")[10].equals(trhDataObj.getRgUserDataObj().getCountryCode()))
					{
						minSizePostCode		= Integer.parseInt(phoneCodesArr[i].split("~")[7]);
						maxSizePostCode		= Integer.parseInt(phoneCodesArr[i].split("~")[8]);	
						postCodeConditon	 = phoneCodesArr[i].split("~")[9];
					}
				}
			}
			
			siteValidation.checkMandatoryTxtbox("countrySelected", "label.common.countryCode", trhDataObj.getRgUserDataObj().getCountryCode());
			siteValidation.checkStringValue("countrySelected", "label.common.countryCode", trhDataObj.getRgUserDataObj().getCountryCode());
			
			siteValidation.checkMandatoryTxtbox("firstName", "label.common.firstName", trhDataObj.getRgUserDataObj().getFirstName());
			siteValidation.validateName("firstName", "label.common.firstName", trhDataObj.getRgUserDataObj().getFirstName());

			siteValidation.validateName("middleName", "label.common.middleName", trhDataObj.getRgUserDataObj().getMiddleName());

			siteValidation.checkMandatoryTxtbox("lastName", "label.common.lastName", trhDataObj.getRgUserDataObj().getLastName());
			siteValidation.validateName("lastName", "label.common.lastName", trhDataObj.getRgUserDataObj().getLastName());

			siteValidation.checkMandatoryTxtbox("gender", "label.common.gender", trhDataObj.getRgUserDataObj().getGender());
			siteValidation.checkStringValue("gender", "label.common.gender", trhDataObj.getRgUserDataObj().getGender());
			
			valChkArray = trhDataObj.getRgUserDataObj().getDob().split("-");
			
			if(valChkArray.length == 3 && !valChkArray[0].equals("") && !valChkArray[1].equals("") && !valChkArray[2].equals(""))
			{
				siteValidation.checkMandatoryTxtbox("dobDay", "label.common.dateOfBirth", trhDataObj.getRgUserDataObj().getDob().split("-")[2]);
				siteValidation.validateDOB("dobDay", "dobMonth", "dobYear", "label.common.dateOfBirth", "label.common.monthOfBirth", "label.common.yearOfBirth", trhDataObj.getRgUserDataObj().getDob().split("-")[2], trhDataObj.getRgUserDataObj().getDob().split("-")[1], trhDataObj.getRgUserDataObj().getDob().split("-")[0]);
			}
			else
			{
				siteValidation.addErrorMessage("dateOfBirth", "constraint.AssertValid.violated", "context", "label.common.dateOfBirth", trhDataObj.getRgUserDataObj().getDob());
				valChkArray = null;
			}
			
			if(trhDataObj.getRgUserDataObj().getCountryCode().equalsIgnoreCase("GB"))
			{	
				if(!trhDataObj.getRgUserDataObj().getAddress1().equals("") && !trhDataObj.getRgUserDataObj().getAddress2().equals("") && !trhDataObj.getRgUserDataObj().getAddress3().equals(""))
				{
					if(trhDataObj.getRgUserDataObj().getAddress2().equalsIgnoreCase("") && trhDataObj.getRgUserDataObj().getAddress1().equals(""))
					{
						siteValidation.addErrorMessage("address1", "Please enter any one from  House / Building Number or House / Building Name", trhDataObj.getRgUserDataObj().getAddress1());
					}
					else
					{
						if(!trhDataObj.getRgUserDataObj().getAddress1().equals(""))
						{
							siteValidation.validateMessage("address1", "label.common.address", trhDataObj.getRgUserDataObj().getAddress1());
						}
						if(!trhDataObj.getRgUserDataObj().getAddress3().equals(""))
						{
							siteValidation.validateMessage("flatNumber", "label.common.flatNumber", trhDataObj.getRgUserDataObj().getAddress3());
						}	
						if(!trhDataObj.getRgUserDataObj().getAddress2().equals(""))
						{
							siteValidation.validateMessage("houseName", "label.common.houseName", trhDataObj.getRgUserDataObj().getAddress2());
						}
					}
				}
				
				if(!trhDataObj.getRgUserDataObj().getStreet().equals(""))
				{
					siteValidation.validateMessage("street", "label.common.street", trhDataObj.getRgUserDataObj().getStreet());
				}
			}
			else if(trhDataObj.getRgUserDataObj().getCountryCode().equalsIgnoreCase("CA"))
			{
				if(!trhDataObj.getRgUserDataObj().getAddress2().equals(""))
				{
					siteValidation.validateAddress("houseName", "label.common.houseName", trhDataObj.getRgUserDataObj().getAddress2());
				}

				if(!trhDataObj.getRgUserDataObj().getAddress1().equals(""))
				{
					siteValidation.validateAddress("address1", "label.common.address", trhDataObj.getRgUserDataObj().getAddress1());
				}
			}
			else
			{
				if(!trhDataObj.getRgUserDataObj().getAddress1().equals(""))
				{
					siteValidation.validateAddress("address1", "label.common.address", trhDataObj.getRgUserDataObj().getAddress1());
				}
			}
			
			if(!trhDataObj.getRgUserDataObj().getState().equals(""))
			{
				siteValidation.validateCityState("state", "label.common." + (trhDataObj.getRgUserDataObj().getCountryCode().equals("GB") ? "county" : trhDataObj.getRgUserDataObj().getCountryCode().equals("CA") ? "province":"state"), trhDataObj.getRgUserDataObj().getState());
			}
			
			if(!trhDataObj.getRgUserDataObj().getCity().equals(""))
			{
				siteValidation.validateCityState("city", "label.common.city", trhDataObj.getRgUserDataObj().getCity());
			}
			
			if(trhDataObj.getRgUserDataObj().getCountryCode().equalsIgnoreCase("EU"))
			{
				siteValidation.checkMandatoryTxtbox("euroCountry", "label.common.euroCountry", trhDataObj.getRgUserDataObj().getAddress5());
				//siteValidation.checkStringValue("euroCountry", "label.common.euroCountry", euroCountry);
			}

			if(trhDataObj.getRgUserDataObj().getCountryCode().equals("EU"))
			{
				if(!(trhDataObj.getRgUserDataObj().getAddress5().split("~")[0]).equals("IE") && !trhDataObj.getRgUserDataObj().getZip().equals(""))
				{
					siteValidation.checkMandatoryTxtbox("zip","label.common.postCode",trhDataObj.getRgUserDataObj().getZip());
				}
			}
			else
			{
				if(!trhDataObj.getRgUserDataObj().getZip().equals(""))
				{
					siteValidation.checkMandatoryTxtbox("zip","label.common."+ (trhDataObj.getRgUserDataObj().getCountryCode().equals("GB") ? "postCode" : "zipCode"),trhDataObj.getRgUserDataObj().getZip());
				}
			}
			if(minSizePostCode != 0 && maxSizePostCode != 0 && !trhDataObj.getRgUserDataObj().getZip().equals(""))
			{
				if(postCodeConditon.equals("VCZ"))
				{
					siteValidation.validateCountryZipCode("zip", "label.common." + (trhDataObj.getRgUserDataObj().getCountryCode().equals("GB") ? "postCode" : "zipCode"),trhDataObj.getRgUserDataObj().getCountryCode(), trhDataObj.getRgUserDataObj().getZip());
				}
				else if(postCodeConditon.equals("A"))
				{
					siteValidation.checkAlphaNumeric("zip", "label.common.postCode",trhDataObj.getRgUserDataObj().getZip());
				}
				else if(postCodeConditon.equals("N"))
				{
					siteValidation.checkMandatoryTxtbox("zip", "label.common.postCode", trhDataObj.getRgUserDataObj().getZip());				
					siteValidation.checkIsPositive("zip", "label.common.postCode", trhDataObj.getRgUserDataObj().getZip());
					siteValidation.validateLength("zip", "label.common.zip", trhDataObj.getRgUserDataObj().getZip(), minSizePostCode, maxSizePostCode);
					siteValidation.checkNumericValueUserMsg("zip", "label.common.postCode", trhDataObj.getRgUserDataObj().getZip());
				}
			}
			
			if(trhDataObj.getRgUserDataObj().getTelNo() != null && !trhDataObj.getRgUserDataObj().getTelNo().equals(""))
			{
				valChkArray = trhDataObj.getRgUserDataObj().getTelNo().split("-");
					
				if(valChkArray.length == 3 && !valChkArray[0].equals("") && !valChkArray[1].equals("") && !valChkArray[2].equals(""))
				{
					siteValidation.checkMandatoryTxtbox("telNoCountryCode", "label.common.countryCode", trhDataObj.getRgUserDataObj().getTelNo().split("-")[0]);
					siteValidation.validatePhoneNo("telNoCountryCode", "label.common.countryCode", trhDataObj.getRgUserDataObj().getTelNo().split("-")[0],1,3);
					siteValidation.checkMandatoryTxtbox("telNoNumber", "label.common.phoneNo", trhDataObj.getRgUserDataObj().getTelNo().split("-")[2]);
				
					if(minSizeAreaCode != 0 && maxSizeAreaCode != 0)
					{
						siteValidation.checkMandatoryTxtbox("telNoAreaCode", "label.common.areaCode", trhDataObj.getRgUserDataObj().getTelNo().split("-")[1]);
						siteValidation.validatePhoneNo("telNoAreaCode", "label.common.areaCode", trhDataObj.getRgUserDataObj().getTelNo().split("-")[1], minSizeAreaCode, maxSizeAreaCode);
					}
					siteValidation.validatePhoneNo("telNoNumber", "label.common.phoneNo", trhDataObj.getRgUserDataObj().getTelNo().split("-")[2], minSizePhoneNo, maxSizePhoneNo);
				}
				else
				{
					siteValidation.addErrorMessage("phoneNo", "constraint.AssertValid.violated", "context", "label.common.phoneNo", trhDataObj.getRgUserDataObj().getTelNo());
					valChkArray = null;
				}
			}
				
			valChkArray = trhDataObj.getRgUserDataObj().getMobile().split("-");
			
			if(valChkArray.length == 2 && !valChkArray[0].equals("") && !valChkArray[1].equals(""))
			{
				siteValidation.checkMandatoryTxtbox("mobileCountryCode", "label.common.mobileCountryCode", trhDataObj.getRgUserDataObj().getMobile().split("-")[0]);
				siteValidation.validatePhoneNo("mobileCountryCode", "label.common.mobileCountryCode", trhDataObj.getRgUserDataObj().getMobile().split("-")[0], 1, 3);

				siteValidation.checkMandatoryTxtbox("mobile", "label.common.mobileNumber", trhDataObj.getRgUserDataObj().getMobile().split("-")[1]);
				siteValidation.validatePhoneNo("mobile", "label.common.mobileNumber", trhDataObj.getRgUserDataObj().getMobile().split("-")[1], minMobileNo, maxMobileNo);
			}
			else
			{
				siteValidation.addErrorMessage("mobileNumber", "constraint.AssertValid.violated", "context", "label.common.mobileNumber", trhDataObj.getRgUserDataObj().getMobile());
				valChkArray = null;
			} 
			
			/****	Other details coding start	****/
			
			if(trhDataObj.getRgUserDataObj().getCountryCode().equals("GB"))
			{
				if(!trhDataObj.getRgUserDataObj().getNin().equals(""))
				{
					siteValidation.checkAlphaNumeric("nin", "label.common.insuranceNo",trhDataObj.getRgUserDataObj().getNin());
				}
			}
			else if(trhDataObj.getRgUserDataObj().getCountryCode().equals("CA"))
			{
				if(!trhDataObj.getRgUserDataObj().getSin().equals(""))
				{
					siteValidation.checkAlphaNumeric("sin", "label.common.insuranceNo",trhDataObj.getRgUserDataObj().getSin());
				}
			}
			
			/****	Other details coding end	****/
			
			//siteValidation.checkMandatoryTxtbox("emailId", "label.common.email", trhDataObj.getRgUserDataObj().getEmailId());
			siteValidation.validateEmailId("emailId","emailId", trhDataObj.getRgUserDataObj().getEmailId());
			
			siteValidation.checkMandatoryTxtbox("password", "label.common.password", trhDataObj.getRgUserDataObj().getPassword());
			siteValidation.checkSpaceValueEntered("password", "label.common.password", trhDataObj.getRgUserDataObj().getPassword());
			siteValidation.checkValidPassword("password", "label.common.password", trhDataObj.getRgUserDataObj().getPassword());
			
			valChkArray = trhDataObj.getRgUserDataObj().getMarketingRef().split("~"); 
			
			if(valChkArray.length == 2 && !valChkArray[0].equals("") && !valChkArray[1].equals(""))
			{
				siteValidation.checkMandatoryTxtbox("marketingRefDropDown", "label.common.howDidYouHearAboutUs", trhDataObj.getRgUserDataObj().getMarketingRef().split("~")[0]);
				siteValidation.checkStringValue("marketingRefDropDown", "label.common.howDidYouHearAboutUs", trhDataObj.getRgUserDataObj().getMarketingRef().split("~")[0]);

				siteValidation.checkMandatoryTxtbox("marketingRef", "label.common.howDidYouHearAboutUs", trhDataObj.getRgUserDataObj().getMarketingRef().split("~")[1]);
				siteValidation.validateMessage("marketingRef", "label.common.howDidYouHearAboutUs", trhDataObj.getRgUserDataObj().getMarketingRef().split("~")[1]);
			}
			else
			{
				siteValidation.addErrorMessage("marketingRef", "constraint.AssertValid.violated", "context", "label.common.howDidYouHearAboutUs", trhDataObj.getRgUserDataObj().getMarketingRef());
				valChkArray = null;
			}

			if (!trhDataObj.getRgUserDataObj().getPeriodicUpdates().equals(""))
				siteValidation.checkStringValue("periodicUpdates", "label.common.periodicUpdatesLabel", trhDataObj.getRgUserDataObj().getPeriodicUpdates());
			
			siteValidation.checkMandatoryTxtbox("recvCountry", "label.common.recvCountryCode", trhDataObj.getRgUserDataObj().getRecvCountryCode());
			siteValidation.checkStringValue("recvCountry", "label.common.recvCountryCode", trhDataObj.getRgUserDataObj().getRecvCountryCode());
		}
		else if(trhDataObj.getRequestType().equals("ACHACCADD"))
		{
			siteValidation.checkMandatoryTxtbox("accountHolder", "label.common.accountHolderName", trhDataObj.getTxnDataObj().getAchAccountHolder());
			siteValidation.checkSpaceValueEntered("accountHolder", "label.common.accountHolderName", trhDataObj.getTxnDataObj().getAchAccountHolder());
			siteValidation.validateName("accountHolder", "label.common.accountHolderName", trhDataObj.getTxnDataObj().getAchAccountHolder());

			siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", trhDataObj.getTxnDataObj().getAchBankName());
			siteValidation.checkSpaceValueEntered("bankName", "label.common.bankName", trhDataObj.getTxnDataObj().getAchBankName());
			siteValidation.validateBankName("bankName", "label.common.bankName", trhDataObj.getTxnDataObj().getAchBankName());

			siteValidation.checkMandatoryTxtbox("routingNumber", "label.common.routingNumber", trhDataObj.getTxnDataObj().getRoutingNo());
			siteValidation.checkSpaceValueEntered("routingNumber", "label.common.routingNumber", trhDataObj.getTxnDataObj().getRoutingNo());
			siteValidation.checkNumericValueUserMsg("routingNumber", "label.common.routingNumber", trhDataObj.getTxnDataObj().getRoutingNo());
			
			if(!trhDataObj.getTxnDataObj().getRoutingNo().equals(""))
			{
				if(trhDataObj.getTxnDataObj().getRoutingNo().length() != 9)
				{
					Map<String, String> map = new HashMap<String, String>();
					map.put("context","label.common.routingNumber");
					map.put("length","9");
					siteValidation.addErrorMessage("routingNumber", "constraint.ExactLength.violated", map, trhDataObj.getTxnDataObj().getRoutingNo());
				}
				else
				{
					 if(trhDataObj.getTxnDataObj().getSendCountryCode().equals("US"))
					 {
						if( siteValidation.checkNumericValue("routingNumber", "label.common.routingNumber", trhDataObj.getTxnDataObj().getRoutingNo()) ) // && document.addBankAccount.ctyCur[document.addBankAccount.ctyCur.selectedIndex].value == "US-USD"
						{
							int checkSumRoutingNo = (	(Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(0) )*3) + 
														(Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(1) )*7) +
														(Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(2) )*1) + 
														(Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(3) )*3) +
														(Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(4) )*7) +
														(Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(5) )*1) + 
														(Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(6) )*3) +
														(Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(7) )*7) +
														(Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(8) )*1)   );

							if(checkSumRoutingNo % 10 != 0)
							{
								siteValidation.addErrorMessage("routingNumber", "constraint.AssertValid.violated", "context", "label.common.routingNumber", trhDataObj.getTxnDataObj().getRoutingNo());
							}
						}
					}
					else if(trhDataObj.getTxnDataObj().getSendCountryCode().equals("CA"))
					{
						if( siteValidation.checkNumericValue("routingNumber", "label.common.routingNumber", trhDataObj.getTxnDataObj().getRoutingNo()))
						{
							if ((!(Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(0) ) == 0 || Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(0) ) == 2 || Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(0) ) ==3 || Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(0) )==6 || Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(0) )== 8 || Character.getNumericValue( trhDataObj.getTxnDataObj().getRoutingNo().charAt(0) )== 5)))
							{
								siteValidation.addErrorMessage("routingNumber", "constraint.AssertValid.violated", "context", "label.common.routingNumber", trhDataObj.getTxnDataObj().getRoutingNo());
							}
						}

					}
				}
			}
			
			siteValidation.checkMandatoryTxtbox("accountNo", "label.common.bankAccountNumber", trhDataObj.getTxnDataObj().getAchAccountNo());
			siteValidation.checkSpaceValueEntered("accountNo", "label.common.bankAccountNumber", trhDataObj.getTxnDataObj().getAchAccountNo());
			siteValidation.checkNumericValueUserMsg("accountNo", "label.common.bankAccountNumber", trhDataObj.getTxnDataObj().getAchAccountNo());

			siteValidation.checkMandatoryTxtbox("accountType", "label.common.accountType", trhDataObj.getTxnDataObj().getAchAccountType());
			siteValidation.checkSpaceValueEntered("accountType", "label.common.accountType", trhDataObj.getTxnDataObj().getAchAccountType());
			siteValidation.checkStringValue("accountType", "label.common.accountType", trhDataObj.getTxnDataObj().getAchAccountType());

			siteValidation.checkMandatoryTxtbox("country", "label.common.country", trhDataObj.getTxnDataObj().getSendCountryCode());
			siteValidation.checkSpaceValueEntered("country", "label.common.country", trhDataObj.getTxnDataObj().getSendCountryCode());
			siteValidation.checkStringValue("country", "label.common.country", trhDataObj.getTxnDataObj().getSendCountryCode());

			siteValidation.checkMandatoryTxtbox("currency", "label.common.currency", trhDataObj.getTxnDataObj().getSendCurrencyCode());
			siteValidation.checkSpaceValueEntered("currency", "label.common.currency", trhDataObj.getTxnDataObj().getSendCurrencyCode());
			siteValidation.checkStringValue("currency", "label.common.currency", trhDataObj.getTxnDataObj().getSendCurrencyCode());
			
			if(trhDataObj.getTxnDataObj().getSendCountryCode().equals("CA"))
			{
				if(trhDataObj.getTxnDataObj().getSin().equals(""))
				{
					siteValidation.checkMandatoryTxtbox("sin", "label.common.sin", trhDataObj.getTxnDataObj().getSin());	
				}
				else
				{
					siteValidation.validateSIN("sin", "label.common.sin", trhDataObj.getTxnDataObj().getSin());
				}
			}			
		}
		else if(trhDataObj.getRequestType().equals("ACHACCVERIFY"))
		{
			siteValidation.checkMandatoryTxtbox("achAccId", "label.common.accout", trhDataObj.getTxnDataObj().getAchAccId());

			siteValidation.checkMandatoryTxtbox("amount1", "label.common.creditAmount1", trhDataObj.getTxnDataObj().getAmount1());
			siteValidation.checkMandatoryTxtbox("amount2", "label.common.creditAmount2", trhDataObj.getTxnDataObj().getAmount2());
			siteValidation.checkMandatoryTxtbox("amount3", "label.common.creditAmount3", trhDataObj.getTxnDataObj().getAmount3());

			if ((!(trhDataObj.getTxnDataObj().getAmount1().startsWith("0") || trhDataObj.getTxnDataObj().getAmount1().startsWith("."))) || trhDataObj.getTxnDataObj().getAmount1().indexOf(".") == -1)
			{	
				Map<String, String> map = new HashMap<String, String>();
				map.put("context","label.common.creditAmount1");
				map.put("max","1");
				siteValidation.addErrorMessage("amount1", "constraint.Max.violated", map, trhDataObj.getTxnDataObj().getAmount1());
			}

			if ((!(trhDataObj.getTxnDataObj().getAmount2().startsWith("0") || trhDataObj.getTxnDataObj().getAmount2().startsWith("."))) || trhDataObj.getTxnDataObj().getAmount2().indexOf(".") == -1)
			{
				Map<String, String> map = new HashMap<String, String>();
				map.put("context","label.common.creditAmount2");
				map.put("max","1");
				siteValidation.addErrorMessage("amount2", "constraint.Max.violated", map, trhDataObj.getTxnDataObj().getAmount2());
			}
			if ((!(trhDataObj.getTxnDataObj().getAmount3().startsWith("0") || trhDataObj.getTxnDataObj().getAmount3().startsWith("."))) || trhDataObj.getTxnDataObj().getAmount3().indexOf(".") == -1)
			{
				Map<String, String> map = new HashMap<String, String>();
				map.put("context","label.common.creditAmount3");
				map.put("max","1");
				siteValidation.addErrorMessage("amount3", "constraint.Max.violated", map, trhDataObj.getTxnDataObj().getAmount3());
			}
		}
		else if(trhDataObj.getRequestType().equals("SMSTRANSFER"))
		{
			String [] temp = trhDataObj.getSmsMessage().split(" ");	
			if(temp.length == 4)
			{				
				if((!temp[0].equalsIgnoreCase("SENDGURU")))
				{
					siteValidation.addErrorMessage("Message", "Unable to process your request. Please login to www.remitguru.com for details.", trhDataObj.getSmsMessage());
				}
				else
				{				
					RGUserController rgUserCntrl = new RGUserController();			
					ArrayList queryResult = new ArrayList();
					ArrayList<Object> params		= new ArrayList<Object>();
					ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	
					params.add(trhDataObj.getGroupId());
					paramTypes.add(0);	
					params.add("SMS");
					paramTypes.add(0);	
					params.add(temp[2]);
					paramTypes.add(0);	
	
					try
					{
						queryResult = rgUserCntrl.getRepositoryItemsFromFile("SMS_CNTRY_CURR_QRY",params,paramTypes,trhDataObj.getGroupId());
					}
					catch(Throwable e)
					{
						Logger.log("Error in getRepositoryItemsFromFile in Transfer Request Processor Controller for SMS_CNTRY_CURR_QRY", "getTxnRequestHandler.jsp", "SiteValidation", e, Logger.CRITICAL, trhDataObj.getGroupId());
					} 
					finally
					{
						params = null;
						paramTypes = null;
					}		
					
					if(queryResult!=null && queryResult.size() > 1)
					{							
						siteValidation.checkNumericValueUserMsg("Message", "Invalid sending amount. Please send correct request.", temp[1]);
						siteValidation.validateLength("Message","Invalid sending amount. Please send correct request.",temp[1],2,6);
						siteValidation.validateNickName("Message", "Incorrect receiver. Please send correct request.", temp[3]);					
					}
					else
					{
						siteValidation.addErrorMessage("Message", "Invalid sending currency. Please send correct request.", trhDataObj.getSmsMessage());
					}
				}
			}
			else
			{	
				siteValidation.addErrorMessage("Message", "Unable to process your request. Please login to www.remitguru.com for details.", trhDataObj.getSmsMessage());
			}			
		}
		else if(trhDataObj.getRequestType().equals("OTPCONFIRM"))
		{
			String [] temp = trhDataObj.getSmsMessage().split(" ");	
			if(temp.length == 1) //temp.length == 2 In case OTP will be used
			{
				if(!temp[0].equalsIgnoreCase("YESGURU"))
				{
					siteValidation.addErrorMessage("Message", "Unable to process your request. Please login to www.remitguru.com for details.", trhDataObj.getSmsMessage());
				}

				//siteValidation.checkNumericValueUserMsg("Message", "Invalid OTP", temp[1]); In case OTP will be used
				//siteValidation.validateLength("Message","Invalid OTP",temp[1],4,5);
			}
			else
			{	
				siteValidation.addErrorMessage("Message", "Unable to process your request. Please login to www.remitguru.com for details.", trhDataObj.getSmsMessage());
			}				
		}
		else if(trhDataObj.getRequestType().equals("LASTTXN"))
		{
			String [] temp = trhDataObj.getSmsMessage().split(" ");	
			if(temp.length == 1)
			{
				if(!temp[0].equalsIgnoreCase("GETSTATUS"))
				{
					siteValidation.addErrorMessage("Message", "Unable to process your request. Please login to www.remitguru.com for details.", trhDataObj.getSmsMessage());
				}				
			}
			else
			{	
				siteValidation.addErrorMessage("Message", "Unable to process your request. Please login to www.remitguru.com for details.", trhDataObj.getSmsMessage());
			}	
		}
		else if(trhDataObj.getRequestType().equals("PERSONALINFOEDIT"))
		{
			int minSizeAreaCode=0, maxSizeAreaCode=0, minSizePhoneNo=0, maxSizePhoneNo=0, minMobileNo=0, maxMobileNo=0;
			String phoneCodes = EnvProperties.getPropertyValue("PHONECODES") == null ? "" : EnvProperties.getPropertyValue("PHONECODES");
			boolean phoneFlag = true, mobFlag = true;

			String [] phoneCodesArr = phoneCodes.split("\\|");
			
			for(int i=0; i<phoneCodesArr.length; i++)
			{
				if(phoneCodesArr[i].split("~")[0].equals(trhDataObj.getPhoneNo().split("-")[0]) && phoneFlag)
				{
					minSizeAreaCode = Integer.parseInt(phoneCodesArr[i].split("~")[1]);
					maxSizeAreaCode = Integer.parseInt(phoneCodesArr[i].split("~")[2]);
					minSizePhoneNo = Integer.parseInt(phoneCodesArr[i].split("~")[3]);
					maxSizePhoneNo = Integer.parseInt(phoneCodesArr[i].split("~")[4]);
					phoneFlag = false;
				}

				if(phoneCodesArr[i].split("~")[0].equals(trhDataObj.getMobileNo().split("-")[0]) && mobFlag)
				{
					minMobileNo = Integer.parseInt(phoneCodesArr[i].split("~")[5]);
					maxMobileNo = Integer.parseInt(phoneCodesArr[i].split("~")[6]);
					mobFlag = false;
				}
			}
			
			valChkArray = trhDataObj.getPhoneNo().split("-");
			
			if(valChkArray.length == 3 && !valChkArray[0].equals("") && !valChkArray[1].equals("") && !valChkArray[2].equals(""))
			{
				siteValidation.checkMandatoryTxtbox("phoneCountryCode", "label.common.countryCode", trhDataObj.getPhoneNo().split("-")[0]);
				siteValidation.validatePhoneNo("phoneCountryCode", "label.common.countryCode", trhDataObj.getPhoneNo().split("-")[0],1,3);

				if(minSizeAreaCode != 0 && maxSizeAreaCode != 0)
				{
					siteValidation.checkMandatoryTxtbox("phoneCityCode", "label.common.areaCode", trhDataObj.getPhoneNo().split("-")[1]);
					siteValidation.checkNumericValue("phoneCityCode", "label.common.areaCode", trhDataObj.getPhoneNo().split("-")[1]);
					siteValidation.validatePhoneNo("phoneCityCode", "label.common.phoneNo", trhDataObj.getPhoneNo().split("-")[1],minSizeAreaCode,maxSizeAreaCode);
				}

				siteValidation.checkMandatoryTxtbox("phoneNo", "label.common.phoneNo", trhDataObj.getPhoneNo().split("-")[2]);
				siteValidation.validatePhoneNo("phoneNo", "label.common.phoneNo", trhDataObj.getPhoneNo().split("-")[2],minSizePhoneNo,maxSizePhoneNo);
				siteValidation.checkIsPositive("phoneNo", "label.common.phoneNo", trhDataObj.getPhoneNo().split("-")[2]);
			}
			else
			{
				siteValidation.addErrorMessage("phoneNo", "constraint.AssertValid.violated", "context", "label.common.phoneNo", trhDataObj.getPhoneNo());
				valChkArray = null;
			}
			
			valChkArray = trhDataObj.getMobileNo().split("-");

			if(valChkArray.length == 2 && !valChkArray[0].equals("") && !valChkArray[1].equals(""))
			{
				siteValidation.checkMandatoryTxtbox("mobileCountryCode", "label.common.mobileCountryCode", trhDataObj.getMobileNo().split("-")[0]);
				siteValidation.validatePhoneNo("mobileCountryCode", "label.common.mobileCountryCode", trhDataObj.getMobileNo().split("-")[0], 1, 3);

				siteValidation.checkMandatoryTxtbox("mobile", "label.common.mobileNumber", trhDataObj.getMobileNo().split("-")[1]);
				siteValidation.validatePhoneNo("mobile", "label.common.mobileNumber", trhDataObj.getMobileNo().split("-")[1], minMobileNo, maxMobileNo);
				siteValidation.checkIsPositive("mobile", "label.common.mobileNumber", trhDataObj.getMobileNo().split("-")[1]);
			}
			else
			{
				siteValidation.addErrorMessage("mobileNumber", "constraint.AssertValid.violated", "context", "label.common.mobileNumber", trhDataObj.getMobileNo());
				valChkArray = null;
			}
			
			siteValidation.checkMandatoryTxtbox("industry", "label.common.Industry", trhDataObj.getRgUserDataObj().getIndustry());
			siteValidation.validateAddress("industry", "label.common.Industry", trhDataObj.getRgUserDataObj().getIndustry());

			siteValidation.checkMandatoryTxtbox("income", "label.common.annualIncome", trhDataObj.getRgUserDataObj().getIncome());
			siteValidation.validateAddress("income", "label.common.annualIncome", trhDataObj.getRgUserDataObj().getIncome()); //used to allow only - , symbol in  annual income			
		}
		else if(trhDataObj.getRequestType().equals("SCHEDULEREMINDER"))
		{
			siteValidation.checkMandatoryTxtbox("sendingcountry", "label.common.countryCode", trhDataObj.getSendCountry());
			siteValidation.validateMessage("sendingcountry", "label.common.countryCode", trhDataObj.getSendCountry());

			siteValidation.checkMandatoryTxtbox("sendMode", "label.common.sendMode", trhDataObj.getSendMode());
			siteValidation.validateMessage("sendMode", "label.common.sendMode", trhDataObj.getSendMode());

			siteValidation.checkMandatoryTxtbox("receiver", "label.common.receiver", trhDataObj.getReceiver());
			siteValidation.validateTextWithSeperator("receiver", "label.common.receiver", trhDataObj.getReceiver(), "~", 0);

			if((trhDataObj.getSendCountry().equals("CA-CAD") && trhDataObj.getSendMode().equals("PAD-NORMAL")) || (trhDataObj.getSendCountry().equals("US-USD") && trhDataObj.getSendMode().equals("ACH-NORMAL")))
			{
				siteValidation.checkMandatoryTxtbox("achAccount", "label.common.sendingAccount", trhDataObj.getAccountNo());
				siteValidation.validateMessage("achAccount", "label.common.sendingAccount", trhDataObj.getAccountNo());
			}
			else
			{
				if(!trhDataObj.getBankName().equals(""))
				{
					siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", trhDataObj.getBankName());
					siteValidation.validateBankName("bankName", "label.common.bankName", trhDataObj.getBankName());
				}

				if(!trhDataObj.getAccountNo().equals(""))
				{
					siteValidation.checkMandatoryTxtbox("accountNo", "label.common.accountNo", trhDataObj.getAccountNo());	
					siteValidation.checkSpaceValueEntered("accountNo", "label.common.accountNo", trhDataObj.getAccountNo());		
					siteValidation.validateNumericOrAlphaNumeric("accountNo", "label.common.accountNo", trhDataObj.getAccountNo(),5,30);
				}
			}

			siteValidation.checkMandatoryTxtbox("purpose", "label.common.purposeOfSending", trhDataObj.getPurpose());
			siteValidation.validateMessage("purpose", "label.common.purposeOfSending", trhDataObj.getPurpose());

			siteValidation.checkMandatoryTxtbox("noOfTransaction", "label.common.noOfTransactions", trhDataObj.getNoOfTxn());
			siteValidation.checkNumericValue("noOfTransaction", "label.common.noOfTransactions", trhDataObj.getNoOfTxn());
			siteValidation.checkIsPositive("noOfTransaction", "label.common.noOfTransactions", trhDataObj.getNoOfTxn());

			valChkArray = trhDataObj.getBookingDate().split("/");
			
			if(valChkArray.length == 3 && !valChkArray[0].equals("") && !valChkArray[1].equals("") && !valChkArray[2].equals(""))
			{
				siteValidation.checkMandatoryTxtbox("startDate", "label.common.startDate", trhDataObj.getBookingDate());
				siteValidation.validateDate("startDate","startDate","startDate","label.common.startDate","label.common.startDate", "label.common.startDate", trhDataObj.getBookingDate().split("/")[0],trhDataObj.getBookingDate().split("/")[1],trhDataObj.getBookingDate().split("/")[2]);
			}
			else
			{
				siteValidation.addErrorMessage("startDate", "constraint.AssertValid.violated", "context", "label.common.startDate", trhDataObj.getBookingDate());
				valChkArray = null;
			}
			
			siteValidation.checkMandatoryTxtbox("amount", "label.common.amount", trhDataObj.getAmount());
			siteValidation.checkSpaceValueEntered("amount", "label.common.amount", trhDataObj.getAmount());
			siteValidation.checkNumericValue("amount","label.common.amount", trhDataObj.getAmount());
			siteValidation.checkIsPositive("amount","label.common.amount", trhDataObj.getAmount());
			siteValidation.validateLength("amount","label.common.amount", trhDataObj.getAmount(),1,10);
			
			int amountIntg =  0 ;

			if(trhDataObj.getAmount() != null && !trhDataObj.getAmount().equals(""))
				amountIntg = Integer.parseInt(trhDataObj.getAmount());

			if(amountIntg < 50)
				siteValidation.addErrorMessage("amount", "Amount cannot be less than 50", "context", "label.common.amount", trhDataObj.getAmount());

			siteValidation.checkMandatoryTxtbox("frequency", "label.common.frequency", trhDataObj.getFrequency());
			siteValidation.checkSpaceValueEntered("frequency", "label.common.frequency", trhDataObj.getFrequency());
			siteValidation.checkNumericValue("frequency", "label.common.frequency", trhDataObj.getFrequency());

			if(trhDataObj.getPersonalMessage().equals("Message"))
			{
				siteValidation.addErrorMessage("Message", "constraint.AssertValid.violated", "context", "label.common.message", trhDataObj.getPersonalMessage());
			}

			siteValidation.checkMandatoryTxtbox("message", "label.common.message", trhDataObj.getPersonalMessage());
			siteValidation.checkSpaceValueEntered("message", "label.common.message", trhDataObj.getPersonalMessage());
			siteValidation.validateMessage("message", "label.common.message", trhDataObj.getPersonalMessage()); 
		}
		else if(trhDataObj.getRequestType().equals("SCHEDULEREMITTANCE"))
		{
			siteValidation.checkMandatoryTxtbox("sendMode", "label.common.sendMode", trhDataObj.getSendMode());
			siteValidation.validateName("sendMode", "label.common.sendMode", trhDataObj.getSendMode()); 
			siteValidation.checkStringValue("sendMode", "label.common.sendMode", trhDataObj.getSendMode());

			siteValidation.checkMandatoryTxtbox("receiver", "label.common.receiver", trhDataObj.getReceiver());
			siteValidation.validateTextWithSeperator("receiver", "label.common.receiver",trhDataObj.getReceiver(),"~",0);

			siteValidation.checkMandatoryTxtbox("purpose", "label.common.purposeOfSending", trhDataObj.getPurpose());
			siteValidation.validateMessage("purpose", "label.common.purposeOfSending", trhDataObj.getPurpose());

			siteValidation.checkMandatoryTxtbox("achAccount", "label.common.sendingAccount", trhDataObj.getAchAccount());
			siteValidation.validateMessage("achAccount", "label.common.sendingAccount", trhDataObj.getAchAccount());

			siteValidation.checkMandatoryTxtbox("noOfTransaction", "label.common.noOfTransactions", trhDataObj.getNoOfTxn());
			siteValidation.checkNumericValue("noOfTransaction", "label.common.noOfTransactions", trhDataObj.getNoOfTxn());

			valChkArray = trhDataObj.getBookingDate().split("/");
			
			if(valChkArray.length == 3 && !valChkArray[0].equals("") && !valChkArray[1].equals("") && !valChkArray[2].equals(""))
			{
				siteValidation.checkMandatoryTxtbox("startDate", "label.common.startDate", trhDataObj.getBookingDate());
				siteValidation.checkSpaceValueEntered("startDate", "label.common.startDate", trhDataObj.getBookingDate());
				siteValidation.validateMessage("startDate", "label.common.startDate", trhDataObj.getBookingDate());
			}
			else
			{
				siteValidation.addErrorMessage("startDate", "constraint.AssertValid.violated", "context", "label.common.startDate", trhDataObj.getBookingDate());
				valChkArray = null;
			}
			
			siteValidation.checkMandatoryTxtbox("amount", "label.common.amount", trhDataObj.getAmount());
			siteValidation.checkNumericValue("amount","label.common.amount", trhDataObj.getAmount());
			siteValidation.validateLength("amount","label.common.amount",trhDataObj.getAmount(),1,10);

			siteValidation.checkMandatoryTxtbox("frequency", "label.common.frequency", trhDataObj.getFrequency());
			siteValidation.checkNumericValue("frequency", "label.common.frequency", trhDataObj.getFrequency());

			if(trhDataObj.getPersonalMessage().equals("Message"))
			{
				siteValidation.addErrorMessage("Message", "constraint.AssertValid.violated", "context", "label.common.message", trhDataObj.getPersonalMessage());
			}

			siteValidation.checkMandatoryTxtbox("message", "label.common.message", trhDataObj.getPersonalMessage());
			siteValidation.validateMessage("message", "label.common.message", trhDataObj.getPersonalMessage());
		}
		else if(trhDataObj.getRequestType().equals("QUICKTRANSFER"))
		{
			int maxSize = trhDataObj.getDestAmount().equals("") ? 6 : 8;

			siteValidation.checkMandatoryTxtbox("sendMode", "label.common.sendMode", trhDataObj.getSendMode());
			siteValidation.checkSpaceValueEntered("sendMode", "label.common.sendMode", trhDataObj.getSendMode());
			siteValidation.validateMessage("sendMode", "label.common.sendMode", trhDataObj.getSendMode());

			siteValidation.checkMandatoryTxtbox("receiver", "label.common.receiver", trhDataObj.getReceiver());
			siteValidation.checkSpaceValueEntered("receiver", "label.common.receiver", trhDataObj.getReceiver());
			siteValidation.validateTextWithSeperator("receiver", "label.common.receiver", trhDataObj.getReceiver(),"~",0);

			if(!trhDataObj.getAmount().equals(""))
			{
			//	siteValidation.checkMandatoryTxtbox("amount", "label.common.amount", trhDataObj.getAmount());
				siteValidation.checkNumericValueUserMsg("amount", "label.common.amount", trhDataObj.getAmount());
				siteValidation.checkIsPositive("amount", "label.common.amount", trhDataObj.getAmount());
				siteValidation.checkSpaceValueEntered("amount", "label.common.amount", trhDataObj.getAmount());
				siteValidation.validateLength("amount","label.common.amount",trhDataObj.getAmount(), 1, maxSize);
			}

			if(!trhDataObj.getDestAmount().equals(""))
			{
			//	siteValidation.checkMandatoryTxtbox("amount", "label.common.amount", trhDataObj.getDestAmount());
				siteValidation.checkNumericValueUserMsg("amount", "label.common.amount", trhDataObj.getDestAmount());
				siteValidation.checkIsPositive("amount", "label.common.amount", trhDataObj.getDestAmount());
				siteValidation.checkSpaceValueEntered("amount", "label.common.amount", trhDataObj.getDestAmount());
				siteValidation.validateLength("amount","label.common.amount",trhDataObj.getDestAmount(),1,maxSize);
			}

			if(trhDataObj.getReceiver().equals("NewRecv"))
			{
				siteValidation.checkMandatoryTxtbox("deliveryOption", "label.common.deliveryOption", trhDataObj.getRecvMode());
				siteValidation.checkStringValue("deliveryOption", "label.common.deliveryOption", trhDataObj.getRecvMode());
			}
		}
		else if(trhDataObj.getRequestType().equals("RECEIVERREMOVE"))
		{
			siteValidation.checkMandatoryTxtbox("nickName", "label.common.nickName", trhDataObj.getRecvNickName());
			siteValidation.validateNickName("nickName", "label.common.nickName", trhDataObj.getRecvNickName());
		}
		else if(trhDataObj.getRequestType().equals("FORGOTPASSWORD") || trhDataObj.getRequestType().equals("UNLOCKACCOUNT"))
		{
			valChkArray = trhDataObj.getDob().split("-");
			
			if(valChkArray.length == 3 && !valChkArray[0].equals("") && !valChkArray[1].equals("") && !valChkArray[2].equals(""))
			{
				siteValidation.checkMandatoryTxtbox("dobDay", "label.common.dateOfBirth", trhDataObj.getDob().split("-")[2]);
				siteValidation.checkNumericValueUserMsg("dobDay", "label.common.dateOfBirth", trhDataObj.getDob().split("-")[2]);

				siteValidation.checkMandatoryTxtbox("dobMonth", "label.common.monthOfBirth", trhDataObj.getDob().split("-")[1]);
				siteValidation.checkNumericValueUserMsg("dobMonth", "label.common.monthOfBirth", trhDataObj.getDob().split("-")[1]);

				siteValidation.checkMandatoryTxtbox("dobYear", "label.common.yearOfBirth", trhDataObj.getDob().split("-")[0]);
				siteValidation.checkNumericValueUserMsg("dobYear", "label.common.yearOfBirth", trhDataObj.getDob().split("-")[0]);

				siteValidation.validateDOB("dobDay", "dobMonth", "dobYear", "label.common.dateOfBirth", "label.common.monthOfBirth", "label.common.yearOfBirth", trhDataObj.getDob().split("-")[2], trhDataObj.getDob().split("-")[1], trhDataObj.getDob().split("-")[0]);
			}
			else
			{
				siteValidation.addErrorMessage("dateOfBirth", "constraint.AssertValid.violated", "context", "label.common.dateOfBirth", trhDataObj.getDob());
				valChkArray = null;
			}
		}
		else if(trhDataObj.getRequestType().equals("CHANGEPASSWORD"))
		{
			siteValidation.checkMandatoryTxtbox("oldPassword", "label.common.oldPassword", trhDataObj.getPassword());
			siteValidation.checkMandatoryTxtbox("newPassword", "label.common.newPassword", trhDataObj.getNewPassword());
			
			siteValidation.compareTextboxesNotSame(trhDataObj.getNewPassword(), trhDataObj.getPassword(), "label.common.newPassword", "label.common.oldPassword", trhDataObj.getNewPassword(), trhDataObj.getPassword());
			
			siteValidation.checkValidPassword("oldPassword", "label.common.oldPassword", trhDataObj.getPassword());
			siteValidation.checkValidPassword("newPassword","label.common.newPassword", trhDataObj.getNewPassword());
		}
		else if(trhDataObj.getRequestType().equals("RACB"))
		{
			siteValidation.checkMandatoryTxtbox("fullName", "label.common.name", trhDataObj.getFirstName());
			siteValidation.validateName("fullName", "label.common.name", trhDataObj.getFirstName());

			siteValidation.checkMandatoryTxtbox("country", "label.common.country", trhDataObj.getCountry());
			siteValidation.validateName("country", "label.common.country", trhDataObj.getCountry());

			//siteValidation1.checkMandatoryTxtbox("email", "label.common.email", trhDataObj.getLoginId());
			if(!trhDataObj.getLoginId().equals(""))
				siteValidation.validateEmailId("email","email", trhDataObj.getLoginId());

			siteValidation.checkMandatoryTxtbox("telNo", "label.common.phoneNo", trhDataObj.getPhoneNo());
			//siteValidation1.validatePhoneNo("telNo", "label.common.phoneNo", trhDataObj.getPhoneNo(),5,12);
		}
		else if(trhDataObj.getRequestType().equals("FEEDBACK"))
		{
			siteValidation.validateMessage("feedBack", "label.common.feedBack", trhDataObj.getPersonalMessage());

			if(!trhDataObj.getPersonalMessage().equals(""))
			{
				siteValidation.validateLength("feedBack", "label.common.feedBack", trhDataObj.getPersonalMessage(), 1, 1000);
			}
		}
		else if(trhDataObj.getRequestType().equals("TRANSACTIONLIST"))
		{
			if(trhDataObj.getRgtn() != null && !trhDataObj.getRgtn().equals(""))
			{
				siteValidation.validateRGTN("rgtn", "label.common.rgtn", trhDataObj.getRgtn());
			}

			if(trhDataObj.getRecvNickName() != null && !trhDataObj.getRecvNickName().equals("")) 
			{
				siteValidation.checkSpaceValueEntered("nickName", "label.common.nickName", trhDataObj.getRecvNickName());
				siteValidation.validateNickName("nickName", "label.common.nickName", trhDataObj.getRecvNickName());
			}

			if(trhDataObj.getStatus() != null && !trhDataObj.getStatus().equals(""))
			{
				siteValidation.checkSpaceValueEntered("status", "label.common.status", trhDataObj.getStatus());
				siteValidation.checkNumericValueUserMsg("status", "label.common.status", trhDataObj.getStatus());
			}

			if(trhDataObj.getBookingDate() != null && !trhDataObj.getBookingDate().equals(""))
			{
				valChkArray = trhDataObj.getBookingDate().split("~");	// from ~ to => 24-09-2014 ~ 30-09-2014

				if(valChkArray.length == 2 && !valChkArray[0].equals("") && !valChkArray[1].equals(""))
				{
					String fromDate = valChkArray[0];
					String toDate = valChkArray[1];

					valChkArray = fromDate.split("-");

					if(valChkArray.length == 3 && !valChkArray[0].equals("") && !valChkArray[1].equals("") && !valChkArray[2].equals(""))
					{
						siteValidation.validateDate("from", "from", "from", "label.common.fromDate", "label.common.fromDate", "label.common.fromDate", valChkArray[0], valChkArray[1], valChkArray[2]);
					}
					else
					{
						siteValidation.addErrorMessage("from", "constraint.AssertValid.violated", "context", "label.common.fromDate", fromDate);
						valChkArray = null;
					}

					valChkArray = toDate.split("-");

					if(valChkArray.length == 3 && !valChkArray[0].equals("") && !valChkArray[1].equals("") && !valChkArray[2].equals(""))
					{
						siteValidation.validateDate("to", "to", "to", "label.common.toDate", "label.common.toDate", "label.common.toDate", valChkArray[0], valChkArray[1], valChkArray[2]);
					}
					else
					{
						siteValidation.addErrorMessage("to", "constraint.AssertValid.violated", "context", "label.common.toDate", toDate);
						valChkArray = null;
					}
				}
				else
				{
					siteValidation.addErrorMessage("bookingDate", "constraint.AssertValid.violated", "context", "label.common.dateOfBooking", trhDataObj.getBookingDate());
					valChkArray = null;
				}
			}
			
			siteValidation.checkMandatoryTxtbox("startIndex", "label.common.startIndex", trhDataObj.getStartIndex());
			siteValidation.checkIntegerValue("startIndex", "label.common.startIndex", trhDataObj.getStartIndex());		
		}
		else if(trhDataObj.getRequestType().equals("NOTIFICATIONS"))
		{
			siteValidation.checkMandatoryTxtbox("notificationType", "label.common.notificationType", trhDataObj.getNotificationType());
			
			if( trhDataObj.getNotificationType() == null || (!trhDataObj.getNotificationType().equalsIgnoreCase("N") && !trhDataObj.getNotificationType().equalsIgnoreCase("H")))
			{
				siteValidation.addErrorMessage("notificationType", "constraint.AssertValid.notificationType", "context", "label.common.notificationType", trhDataObj.getNotificationType());
			}

			if(trhDataObj.getSubNotification() !=null && !trhDataObj.getSubNotification().trim().equals(""))
			{
				siteValidation.validateMessage("subNotification", "label.common.subNotification", trhDataObj.getSubNotification());
				siteValidation.validateLength("subNotification", "label.common.subNotification", trhDataObj.getSubNotification(),1,150);
			}
		}
		else if(trhDataObj.getRequestType().equals("ACHACCLIST") || trhDataObj.getRequestType().equals("GETRECVLIST") || trhDataObj.getRequestType().equals("SCHEDULEREMINDERLIST") || trhDataObj.getRequestType().equals("SCHEDULEREMITTANCELIST") || trhDataObj.getRequestType().equals("REFERFRIENDLIST") || trhDataObj.getRequestType().equals("REPEATREMITTANCELIST"))
		{
			siteValidation.checkMandatoryTxtbox("startIndex", "label.common.startIndex", trhDataObj.getStartIndex());
			siteValidation.checkIntegerValue("startIndex", "label.common.startIndex", trhDataObj.getStartIndex());			
		}
		else if(trhDataObj.getRequestType().equals("FILEUPLOAD"))
		{ 
			siteValidation.checkMandatoryTxtbox("docType", "label.common.file.docType", trhDataObj.getDocType());
			siteValidation.checkMandatoryTxtbox("docExtn", "label.common.file.docExtn", trhDataObj.getDocExtn());
			siteValidation.checkMandatoryTxtbox("docFileName", "label.common.file.docFileName", trhDataObj.getDocFileName());
			siteValidation.checkMandatoryTxtbox("docFileSize", "label.common.file.docFileSize", trhDataObj.getDocFileSize());
			siteValidation.checkMandatoryTxtbox("docFile", "label.common.file.docFile", trhDataObj.getDocFile());
		}
		else if(trhDataObj.getRequestType().equals("ONECARDTXN"))
		{
			siteValidation.checkNumericValue("requestId", "label.common.requestId",trhDataObj.getRequestId());
			siteValidation.validateLength("requestId", "label.common.requestId", trhDataObj.getRequestId(),1,20);

			siteValidation.validateLength("requestType", "label.common.requestType", trhDataObj.getRequestType(),1,30); 

			siteValidation.validateLength("channelId", "label.common.channelId", trhDataObj.getChannelId(),1,30);

			siteValidation.validateLength("clientId", "label.common.clientId", trhDataObj.getClientId(),1,30);

			siteValidation.validateLength("groupId", "label.common.groupId", trhDataObj.getGroupId(),1,30);

			siteValidation.validateIP("ipAddress", "label.common.admin.ipAddress",trhDataObj.getIpAddress());
			
			String day = "" , year = "" , month = "";
			
			String tempArr [] = trhDataObj.getBookingDate().split(" ");

			String dateArr [] = null;
		
			if(tempArr.length == 2)
			{
				dateArr = tempArr[0].split("/");

				if(dateArr.length == 3)
				{
					day = dateArr [1];
					month = dateArr [0];
					year = dateArr [2];
				}
			}

			siteValidation.validateDate("transferDate","transferDate","transferDate","label.common.date","label.common.month", "label.common.year", day,month,year);
			siteValidation.checkMandatoryTxtbox("transferDate", "label.common.dateOfBooking", trhDataObj.getBookingDate());

			siteValidation.checkMandatoryTxtbox("transferDate", "label.common.date", day);
			siteValidation.checkMandatoryTxtbox("transferDate", "label.common.month", month);
			siteValidation.checkMandatoryTxtbox("transferDate", "label.common.year", year);

			siteValidation.validate_maxlength("transferDate", "label.common.dateOfBooking", trhDataObj.getBookingDate(), "" ,20);

			siteValidation.checkMandatoryTxtbox("trackingNumber", "label.common.trackingNumber", trhDataObj.getTrackingNumber());
			siteValidation.validateNumericOrAlphaNumeric("trackingNumber", "label.common.trackingNumber", trhDataObj.getTrackingNumber(),1,20);
			
			siteValidation.checkMandatoryTxtbox("oneCardId", "label.common.oneCardId", trhDataObj.getOneCardId());
			siteValidation.validateNumericOrAlphaNumeric("oneCardId", "label.common.oneCardId", trhDataObj.getOneCardId(),1,20);

			siteValidation.validateEmailId("sendEmailId","sendEmailId", trhDataObj.getLoginId());
			siteValidation.checkMandatoryTxtbox("sendEmailId", "label.common.emailId", trhDataObj.getLoginId());
			//siteValidation.validate_maxlength("sendEmailId", "label.common.emailId", trhDataObj.getLoginId(), "" ,100);

			siteValidation.checkMandatoryTxtbox("sendName", "label.common.name", trhDataObj.getFirstName() + trhDataObj.getLastName());
			siteValidation.validateName("sendName", "label.common.name", trhDataObj.getFirstName() + trhDataObj.getLastName());
			siteValidation.validateLength("sendName","label.common.name",trhDataObj.getFirstName() + trhDataObj.getLastName(),1,100);

			//Sender Mobile No
			String mobileNoArr [] = trhDataObj.getMobileNo().split("-");

			String mobileNo = ""  , countryCode = "" ;

			if(mobileNoArr.length >= 2)
			{
				countryCode = mobileNoArr[0];
				mobileNo = mobileNoArr[1];

				siteValidation.checkMandatoryTxtbox("sendMobile", "label.common.mobileNumber", mobileNo);
				siteValidation.validate_maxlength("sendMobile", "label.common.mobileNumber", mobileNo, "" ,18);
				siteValidation.checkIsPositive("sendMobile","label.common.mobileNumber",mobileNo);

				siteValidation.checkMandatoryTxtbox("sendMobile", "label.common.mobileNumber", countryCode);
				siteValidation.validate_maxlength("sendMobile", "label.common.mobileNumber", countryCode, "" ,3);
				siteValidation.checkIsPositive("sendMobile","label.common.mobileNumber",countryCode);
			}

			if(mobileNoArr.length == 1)
			{
				mobileNo = mobileNoArr[0];

				siteValidation.checkMandatoryTxtbox("sendMobile", "label.common.mobileNumber", mobileNo);
				siteValidation.validate_maxlength("sendMobile", "label.common.mobileNumber", mobileNo, "" ,20);
				siteValidation.checkIsPositive("sendMobile","label.common.mobileNumber",mobileNo);
			}
			//Sender Mobile No

			siteValidation.checkMandatoryTxtbox("gender", "label.common.gender", trhDataObj.getGender());
			siteValidation.checkStringValue("gender", "label.common.gender", trhDataObj.getGender());
			siteValidation.validate_maxlength("gender", "label.common.gender", trhDataObj.getGender(), "" ,1);

			day = "" ; year = "" ; month = "";

			dateArr = trhDataObj.getDob().split("/");

			if(dateArr.length == 3)
			{
				day = dateArr [0];
				month = dateArr [1];
				year = dateArr [2];
			}

			siteValidation.checkMandatoryTxtbox("transferDate", "label.common.dateOfBirth", day);
			siteValidation.checkMandatoryTxtbox("transferDate", "label.common.monthOfBirth", month);
			siteValidation.checkMandatoryTxtbox("transferDate", "label.common.yearOfBirth", year);

			siteValidation.validateDate("dob","dob","dob","label.common.date","label.common.month", "label.common.year", day,month,year);
			siteValidation.checkMandatoryTxtbox("dob", "label.common.dob", trhDataObj.getDob());
			siteValidation.validate_maxlength("dob", "label.common.dob", trhDataObj.getDob(), "" ,10);

			siteValidation.checkMandatoryTxtbox("address", "label.common.address1", trhDataObj.getAddress1());
			siteValidation.validateAddress("address", "label.common.address1", trhDataObj.getAddress1());
			siteValidation.validate_maxlength("address", "label.common.address1", trhDataObj.getAddress1(), "" , 150);

			if(!"".equals(trhDataObj.getAddress2()))
			{
				siteValidation.validateAddress("address", "label.common.address2", trhDataObj.getAddress2());
				siteValidation.validateNumericOrAlphaNumeric("address", "label.common.address2", trhDataObj.getAddress2(),1, 100);
			}

			siteValidation.checkMandatoryTxtbox("city", "label.common.city", trhDataObj.getSendCity());
			siteValidation.checkStringValue("city", "label.common.city", trhDataObj.getSendCity());
			siteValidation.validate_maxlength("city", "label.common.city", trhDataObj.getSendCity(), "" , 30);
			
			siteValidation.checkMandatoryTxtbox("state", "label.common.state", trhDataObj.getSendState());
			siteValidation.checkStringValue("state", "label.common.state", trhDataObj.getSendState());
			siteValidation.validate_maxlength("state", "label.common.state", trhDataObj.getSendState(), "" , 2);
			
			siteValidation.checkMandatoryTxtbox("sendCountry", "label.common.sendingCountry", trhDataObj.getSendCountry());
			siteValidation.checkStringValue("sendCountry", "label.common.sendingCountry", trhDataObj.getSendCountry());
			siteValidation.validate_maxlength_allowed("sendCountry", "label.common.sendingCountry", trhDataObj.getSendCountry(), "" ,2);
			
			siteValidation.checkMandatoryTxtbox("pincode", "label.common.pincode", trhDataObj.getSendZipCode());
			siteValidation.checkSpaceValueEntered("pincode", "label.common.pincode", trhDataObj.getSendZipCode());
			siteValidation.validateCountryZipCode("pincode", "label.common.pincode", trhDataObj.getSendCountry(), trhDataObj.getSendZipCode());

			siteValidation.checkMandatoryTxtbox("sendSSN", "label.common.socialSecurityNumber", trhDataObj.getSendSSN());
			siteValidation.checkSpaceValueEntered("sendSSN", "label.common.socialSecurityNumber", trhDataObj.getSendSSN());
			siteValidation.checkIsPositive("sendSSN", "label.common.socialSecurityNumber", trhDataObj.getSendSSN());
			siteValidation.checkNumericValueUserMsg("sendSSN", "label.common.socialSecurityNumber", trhDataObj.getSendSSN());
			siteValidation.validate_maxlength_allowed("sendSSN", "label.common.socialSecurityNumber", trhDataObj.getSendSSN(), "" ,9);			

			siteValidation.checkMandatoryTxtbox("sendCurrency", "label.common.currency", trhDataObj.getSendCurrency());
			siteValidation.checkStringValue("sendCurrency", "label.common.currency", trhDataObj.getSendCurrency());
			siteValidation.validate_maxlength_allowed("sendCurrency", "label.common.currency", trhDataObj.getSendCurrency(), "" ,3);

			siteValidation.checkMandatoryTxtbox("transferMethod", "label.common.sendMode", trhDataObj.getSendMode());
			siteValidation.checkStringValue("transferMethod", "label.common.sendMode", trhDataObj.getSendMode());
			siteValidation.validateLength("transferMethod", "label.common.sendMode",trhDataObj.getSendMode(), 3,15);

			/*double  doubleAmt = 0.0d;
			String strAmount = "";
			
			try
			{
				 doubleAmt = Double.parseDouble(trhDataObj.getAmount());
			}
			catch(Throwable t)
			{
				Logger.log("Error parsing double amount :" + trhDataObj.getAmount(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.WARNING);
			}

			DecimalFormat doubleFormat = new DecimalFormat("0.00");

			try
			{
				 strAmount = doubleFormat.format(doubleAmt);
			}
			catch(Throwable t)
			{
				Logger.log("Error parsing double amount :" + trhDataObj.getAmount(), "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.WARNING);
			}*/
			
			boolean isAmountInt = false;

			try
			{
				Integer intVal = Integer.valueOf(trhDataObj.getAmount());
				isAmountInt = true;
			}
			catch(NumberFormatException nfe)
			{
				isAmountInt = false;
			}

			siteValidation.checkMandatoryTxtbox("transferAmount", "label.common.amount",trhDataObj.getAmount());
			siteValidation.checkIsPositive("transferAmount","label.common.amount",trhDataObj.getAmount());
			
			if(!isAmountInt)
			{
				siteValidation.checkDecimalValue("transferAmount", "label.common.amount", trhDataObj.getAmount(), 2);
				siteValidation.validateLength("transferAmount","label.common.amount",trhDataObj.getAmount(),5,12);
			}
			else
				siteValidation.validateLength("transferAmount","label.common.amount",trhDataObj.getAmount(),2,12);

			boolean isFeeInt = false;

			try
			{
				Integer intVal = Integer.valueOf(trhDataObj.getFee());
				isFeeInt = true;
			}
			catch(NumberFormatException nfe)
			{
				isFeeInt = false;
			}

			siteValidation.checkMandatoryTxtbox("transferFees", "label.common.fee",trhDataObj.getFee());
			siteValidation.checkIsPositive("transferFees","label.common.fee",trhDataObj.getFee());
			
			if(!isFeeInt)
			{
				siteValidation.checkDecimalValue("transferFees", "label.common.fee", trhDataObj.getFee(), 2);
				siteValidation.validateLength("transferFees","label.common.fee",trhDataObj.getFee(),3,12);
			}
			else
				siteValidation.validateLength("transferFees","label.common.fee",trhDataObj.getFee(),1,12);

			boolean isRateInt = false;

			try
			{
				Integer intVal = Integer.valueOf(trhDataObj.getCurrencyRate());
				isRateInt = true;
			}
			catch(NumberFormatException nfe)
			{
				isRateInt = false;
			}

			siteValidation.checkMandatoryTxtbox("transferExRate", "label.common.exchangeRate",trhDataObj.getCurrencyRate());
			siteValidation.checkIsPositive("transferExRate","label.common.exchangeRate",trhDataObj.getCurrencyRate());

			if(!isRateInt)
			{
				siteValidation.checkDecimalValue("transferExRate", "label.common.exchangeRate", trhDataObj.getCurrencyRate(), 4);
				siteValidation.validateLength("transferExRate","label.common.exchangeRate",trhDataObj.getCurrencyRate(),6,12);
			}
			else
				siteValidation.validateLength("transferExRate","label.common.exchangeRate",trhDataObj.getCurrencyRate(),1,12);

			siteValidation.checkMandatoryTxtbox("purpose", "label.common.purposeOfSending", trhDataObj.getPurpose());
			siteValidation.checkStringValue("purpose", "label.common.purposeOfSending", trhDataObj.getPurpose());
			siteValidation.validate_maxlength("purpose", "label.common.purposeOfSending", trhDataObj.getPurpose(), "" , 60);

			//RECV
			siteValidation.checkMandatoryTxtbox("nickName", "label.common.receiverNickName", trhDataObj.getRecvDataObj().getNickName());
			siteValidation.validateNickName("nickName", "label.common.receiverNickName", trhDataObj.getRecvDataObj().getNickName());
			siteValidation.validate_maxlength("nickName", "label.common.receiverNickName", trhDataObj.getRecvDataObj().getNickName(), "" , 30);

			siteValidation.checkMandatoryTxtbox("recvName", "label.common.name", trhDataObj.getRecvDataObj().getFirstName() + trhDataObj.getRecvDataObj().getLastName());
			siteValidation.validateName("recvName", "label.common.name", trhDataObj.getRecvDataObj().getFirstName() + trhDataObj.getRecvDataObj().getLastName());
			siteValidation.validate_maxlength("recvName", "label.common.name", trhDataObj.getRecvDataObj().getFirstName() + trhDataObj.getRecvDataObj().getLastName(), "" , 30);

			siteValidation.checkMandatoryTxtbox("address", "label.common.address", trhDataObj.getRecvDataObj().getAddress1());
			siteValidation.checkSpaceValueEntered("address", "label.common.address", trhDataObj.getRecvDataObj().getAddress1());
			siteValidation.validateAddress("address", "label.common.address", trhDataObj.getRecvDataObj().getAddress1());
			siteValidation.validate_maxlength("address", "label.common.address", trhDataObj.getRecvDataObj().getAddress1(), "" , 300);

			siteValidation.checkMandatoryTxtbox("city", "label.common.city", trhDataObj.getRecvDataObj().getCity());
			siteValidation.checkSpaceValueEntered("city", "label.common.city", trhDataObj.getRecvDataObj().getCity());
			//siteValidation.validateCityState("city", "label.common.city", trhDataObj.getRecvDataObj().getCity());
			siteValidation.validateMessage("city", "label.common.city", trhDataObj.getRecvDataObj().getCity());
			siteValidation.validate_maxlength("city", "label.common.city", trhDataObj.getRecvDataObj().getCity(),"", 60);
			
			siteValidation.checkMandatoryTxtbox("state", "label.common.state", trhDataObj.getRecvDataObj().getState());

			//siteValidation.validateCityState("state", "label.common.state", trhDataObj.getRecvDataObj().getState());
			siteValidation.checkStringValue("state", "label.common.state", trhDataObj.getRecvDataObj().getState());
			siteValidation.validate_maxlength("state", "label.common.state", trhDataObj.getRecvDataObj().getState(), "" , 30);

			siteValidation.checkMandatoryTxtbox("pincode", "label.common.pincode", trhDataObj.getRecvDataObj().getPincode());
			siteValidation.checkSpaceValueEntered("pincode", "label.common.pincode", trhDataObj.getRecvDataObj().getPincode());
			siteValidation.validateCountryZipCode("pincode", "label.common.pincode", trhDataObj.getRecvCountry(), trhDataObj.getRecvDataObj().getPincode());

			siteValidation.checkMandatoryTxtbox("recvCountry", "label.common.recvCountryCode", trhDataObj.getRecvCountry());
			siteValidation.checkStringValue("recvCountry", "label.common.recvCountryCode", trhDataObj.getRecvCountry());
			siteValidation.validate_maxlength_allowed("recvCountry", "label.common.recvCountryCode", trhDataObj.getRecvCountry(), "" , 2);

			siteValidation.checkMandatoryTxtbox("recvCurrency", "label.common.currencyCode",  trhDataObj.getCurrencyCode());
			siteValidation.checkStringValue("recvCurrency", "label.common.currencyCode",  trhDataObj.getCurrencyCode());
			siteValidation.validate_maxlength_allowed("recvCurrency", "label.common.currencyCode", trhDataObj.getCurrencyCode(), "" , 3);

			//Recv Mobile No
			String recvMobileNoArr [] = trhDataObj.getRecvDataObj().getMobile().split("-");

			mobileNo = "" ; countryCode = "" ;

			if(recvMobileNoArr.length >= 2)
			{
				countryCode = recvMobileNoArr[0];
				mobileNo = recvMobileNoArr[1];

				siteValidation.checkMandatoryTxtbox("sendMobile", "label.common.mobile", mobileNo);
				siteValidation.checkIsPositive("sendMobile", "label.common.mobile", mobileNo);
				siteValidation.validate_maxlength("sendMobile", "label.common.mobile", mobileNo, "" ,18);

				siteValidation.checkMandatoryTxtbox("sendMobile", "label.common.mobile", countryCode);
				siteValidation.checkIsPositive("sendMobile", "label.common.mobile", countryCode);
				siteValidation.validate_maxlength("sendMobile", "label.common.mobile", countryCode, "" ,2);
			}

			if(recvMobileNoArr.length == 1)
			{
				mobileNo = recvMobileNoArr[0];

				siteValidation.checkMandatoryTxtbox("sendMobile", "label.common.mobile", mobileNo);
				siteValidation.validate_maxlength("sendMobile", "label.common.mobile", mobileNo, "" ,20);
				siteValidation.checkIsPositive("sendMobile", "label.common.mobile", mobileNo);
			}
			//Recv Mobile No
			
			siteValidation.validateEmailId("recvEmailId", "recvEmailId", trhDataObj.getRecvDataObj().getEmailId());
			siteValidation.checkMandatoryTxtbox("recvEmailId", "label.common.emailId", trhDataObj.getRecvDataObj().getEmailId());
			//siteValidation.validate_maxlength("recvEmailId", "label.common.emailId", trhDataObj.getRecvDataObj().getEmailId(), "" ,100);

			siteValidation.checkMandatoryTxtbox("accountNo", "label.common.accountNo", trhDataObj.getRecvDataObj().getAccNumber());
			siteValidation.checkIsPositive("accountNo", "label.common.accountNo", trhDataObj.getRecvDataObj().getAccNumber());
			siteValidation.checkNumericValueUserMsg("accountNo", "label.common.accountNo", trhDataObj.getRecvDataObj().getAccNumber());
			siteValidation.checkSpaceValueEntered("accountNo", "label.common.accountNo", trhDataObj.getRecvDataObj().getAccNumber());
			siteValidation.validate_maxlength("accountNo", "label.common.accountNo", trhDataObj.getRecvDataObj().getAccNumber(), "" ,30);

			siteValidation.checkMandatoryTxtbox("accType", "label.common.accountType", trhDataObj.getRecvDataObj().getAccType());		
			siteValidation.checkSpaceValueEntered("accType", "label.common.accountType", trhDataObj.getRecvDataObj().getAccType());
			siteValidation.checkStringValue("accType", "label.common.accountType", trhDataObj.getRecvDataObj().getAccType());
			siteValidation.validate_maxlength("accType", "label.common.accountType", trhDataObj.getRecvDataObj().getAccType(), "" ,2);

			siteValidation.checkMandatoryTxtbox("ifscCode", "label.common.ifscCode", trhDataObj.getRecvDataObj().getMicr());
			siteValidation.checkSpaceValueEntered("ifscCode", "label.common.ifscCode", trhDataObj.getRecvDataObj().getMicr());
			siteValidation.checkAlphaNumeric("ifscCode", "label.common.ifscCode", trhDataObj.getRecvDataObj().getMicr());
			siteValidation.validateLength("ifscCode","label.common.ifscCode",trhDataObj.getRecvDataObj().getMicr(),11,11);

			//siteValidation.checkMandatoryTxtbox("bankName", "label.common.bankName", trhDataObj.getRecvDataObj().getBankName());
			siteValidation.validateBankName("bankName", "label.common.bankName", trhDataObj.getRecvDataObj().getBankName());
			siteValidation.validate_maxlength("bankName", "label.common.bankName", trhDataObj.getRecvDataObj().getBankName(), "" , 60);

			//siteValidation.checkMandatoryTxtbox("bankBranch", "label.common.bankBranch", trhDataObj.getRecvDataObj().getBankBranch());
			siteValidation.validateAddress("bankBranch", "label.common.bankBranch", trhDataObj.getRecvDataObj().getBankBranch());
			siteValidation.validate_maxlength("bankBranch", "label.common.bankBranch", trhDataObj.getRecvDataObj().getBankBranch(),"", 200);

			//siteValidation.checkMandatoryTxtbox("bankBranchState", "label.common.bankBranchState", trhDataObj.getRecvDataObj().getBankState());
			siteValidation.validateCityState("bankBranchState", "label.common.bankBranchState", trhDataObj.getRecvDataObj().getBankState());
			siteValidation.validate_maxlength("bankBranchState", "label.common.bankBranchState", trhDataObj.getRecvDataObj().getBankState(), "" , 30);

			//siteValidation.checkMandatoryTxtbox("city", "label.common.bankBranchCity", trhDataObj.getRecvDataObj().getBankCity());
			siteValidation.validateCityState("city", "label.common.bankBranchCity", trhDataObj.getRecvDataObj().getBankCity());
			siteValidation.validate_maxlength("city", "label.common.bankBranchCity", trhDataObj.getRecvDataObj().getBankCity(),"", 60);
			
			if(!trhDataObj.getField1().equals(""))
			{
				siteValidation.validate_maxlength("field1", "label.common.field1", trhDataObj.getField1(), "" , 100);
				siteValidation.checkAlphaNumeric("field1", "label.common.field1",  trhDataObj.getField1());
			}

			if(!trhDataObj.getField2().equals(""))
			{
				siteValidation.validate_maxlength("field2", "label.common.field2", trhDataObj.getField2(), "" , 100);
				siteValidation.checkAlphaNumeric("field2", "label.common.field2",  trhDataObj.getField2());
			}

			if(!trhDataObj.getField3().equals(""))
			{
				siteValidation.validate_maxlength("field3", "label.common.field3", trhDataObj.getField3(), "" , 100);
				siteValidation.checkAlphaNumeric("field3", "label.common.field3",  trhDataObj.getField3());
			}

			if(!trhDataObj.getField4().equals(""))
			{
				siteValidation.validate_maxlength("field4", "label.common.field4", trhDataObj.getField4(), "" , 100);
				siteValidation.checkAlphaNumeric("field4", "label.common.field4",  trhDataObj.getField4());
			}

			if(!trhDataObj.getField5().equals(""))
			{
				siteValidation.validate_maxlength("field5", "label.common.field5", trhDataObj.getField5(), "" , 100);
				siteValidation.checkAlphaNumeric("field5", "label.common.field5",  trhDataObj.getField5());
			}	
		}
		
		/*//validation for dob
		siteValidation.checkMandatoryTxtbox("dob", "label.common.dateOfBirth",trhDataObj.getDob());
		siteValidation.checkNumericValueUserMsg("dob", "label.common.dateOfBirth",trhDataObj.getDob());
				
		//validation for mobileNo
		siteValidation.checkMandatoryTxtbox("mobileNo", "label.common.mobileNo", trhDataObj.getMobileNo());
		siteValidation.checkSpaceValueEntered("mobileNo", "label.common.mobileNo", trhDataObj.getMobileNo());
		siteValidation.validatePhoneNo("mobileNo", "label.common.mobileNo", trhDataObj.getMobileNo(),10,10);

		//validation for phoneNo
		siteValidation.checkMandatoryTxtbox("phoneNo", "label.common.phoneNo", trhDataObj.getPhoneNo());
		siteValidation.validatePhoneNo("phoneNo", "label.common.phoneNo", trhDataObj.getPhoneNo(),7,7);
		
		//validation for email
		siteValidation.checkMandatoryTxtbox("emailId", "label.common.email", trhDataObj.getEmail());
		siteValidation.checkSpaceValueEntered("emailId", "label.common.email", trhDataObj.getEmail());
		siteValidation.validateEmailId("emailId", trhDataObj.getEmail());

		//validation for gender
		siteValidation.checkMandatoryTxtbox("gender", "label.common.gender", trhDataObj.getGender());
		siteValidation.checkStringValue("gender", "label.common.gender", trhDataObj.getGender());

		//validation for address1
		siteValidation.checkMandatoryTxtbox("address1", "label.common.address", trhDataObj.getAddress1());
		siteValidation.checkSpaceValueEntered("address1", "label.common.address", trhDataObj.getAddress1());
		siteValidation.validateAddress("address1", "label.common.address", trhDataObj.getAddress1());

		//validation for address2
		siteValidation.checkMandatoryTxtbox("address2", "label.common.address", trhDataObj.getAddress2());
		siteValidation.checkSpaceValueEntered("address2", "label.common.address", trhDataObj.getAddress2());
		siteValidation.validateAddress("address2", "label.common.address", trhDataObj.getAddress2());

		//validation for address3
		siteValidation.checkMandatoryTxtbox("address3", "label.common.address", trhDataObj.getAddress3());
		siteValidation.checkSpaceValueEntered("address3", "label.common.address", trhDataObj.getAddress3());
		siteValidation.validateAddress("address3", "label.common.address", trhDataObj.getAddress3());

		//validation for sessionId
		siteValidation.checkMandatoryTxtbox("sessionId", "label.common.sessionId",trhDataObj.getSessionId());
		siteValidation.checkStringValue("sessionId", "label.common.sessionId",trhDataObj.getSessionId());	
						
		//validation for rgtn
		siteValidation.checkMandatoryTxtbox("rgtn", "label.common.rgtn",trhDataObj.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "label.common.rgtn",trhDataObj.getRgtn());
		siteValidation.checkNumericValue("rgtn","label.common.rgtn",trhDataObj.getRgtn());
		siteValidation.checkIsPositive("rgtn","label.common.rgtn",trhDataObj.getRgtn());		*/

		vecSiteValidation = siteValidation.returnErrorMessages();
		
		ht = siteValidation.returnErrorMessageText();
		
		/*if(vecSiteValidation!= null && vecSiteValidation.size() > 0)
		{
			Set<String> set = ht.keySet();
	
		    Iterator<String> itr = set.iterator();
		    String str= "";
		    String validationErrors = ""; 
		    while (itr.hasNext()) {
		      str = itr.next();
		      validationErrors =  validationErrors + str + ": " + ht.get(str) + "\n";
		    }
		    
		    Logger.log("Site Validation Text error for \n Error : " + validationErrors, "getTxnRequestHandler.jsp", "SiteValidation", null, Logger.WARNING);
		}*/

		if(vecSiteValidation!= null && vecSiteValidation.size() > 0)
		{
			String validationErrors = ""; 
			for(int vecSiteValCnt=0;vecSiteValCnt<vecSiteValidation.size();vecSiteValCnt++){
				validationErrors =  validationErrors + vecSiteValidation.get(vecSiteValCnt) + "\n";
			}

			Logger.log("Site Validation error for \n Error : " + validationErrors, "getTxnRequestHandler.jsp", "SiteValidation", null, Logger.WARNING, trhDataObj.getGroupId());

		}
		
		siteValidation.deInitializeValidation();

		return ht;
	}
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "TransferRequestProcessorController -- WEB Contoller.";
	}
	
}
