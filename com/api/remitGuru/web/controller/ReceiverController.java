/*
 * @(#)ReceiverController.java	14-May-2012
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

import com.api.remitGuru.component.controller.ReceiverHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.ReceiverDataObj;

/**
*  Class Name:			ReceiverController

*  Class Description:	This class acts as a <b>Web Controller</b> for Receiver, forwards any request to SessionBean.

*  Methods List:        
  
 
    public int addReceiver(ReceiverDataObj receiverDataObj;
	
	public ArrayList getReceiverList(String groupId, String userId);
	
	public ArrayList getNickNameDetails(String groupId, String userId, String loginId, String enteredNickName);
	
	public ArrayList getReceiverDetails(ArrayList receiverInfo);
	
	public boolean getReceiverAddFlag(String userId, String groupId);
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode);
	
	public int modifyReceiver(ReceiverDataObj receiverDataObj);
	
	public int deleteReceiverData(String groupId, String userId, String loginId, String nickName);
	
	public ArrayList getMerchantReceiverDetails(ArrayList merchInfo);
	
	public boolean checkSenderReceiverMapping(ArrayList recvInfo);
	
	public int mapSenderReceiver(ArrayList recvInfo);
	
	public ArrayList getReceiverDetailsList(ArrayList receiverInfo);
	
	public int modifyReceiverList(ReceiverDataObj receiverDataObj);
	
	public ArrayList getReceiverInfoChecker(String groupId, String userId);
	
	public int updateReceiverData(ArrayList updateReceiver);
	
	public ArrayList getReceiverChangeDetail(String groupId, String rgtn);
	
	public ArrayList getReceiverInfo(String rgtn, String groupId);
	
	public ArrayList newReceiverData(String rgtn,String nickName, String groupId);
	
	public int changeReceiverData(ArrayList changeReceiver);
	
	public ArrayList getMerchantRevenueReport(ArrayList merchantDtls);
	
	public ArrayList getRecvPurpose(ArrayList recvData);
	

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/receiverAddAction.jsp

*  Version:				1.00, 14-May-2012

*  Author:				Avenues  
*  
*/

public class ReceiverController implements WebController {
	
	Context 		ctx  	= null;
	ReceiverHandler	rh 		= null;
	
	public ReceiverDataObj receiverDataObj = new ReceiverDataObj();

	public void doLookUp() {

		if (rh == null) {
			
			try {
				//ctx = getContextObject(this);
				//rh = (ReceiverHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				rh = HandlerBeanConfig.get(ReceiverHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "ReceiverController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public int addReceiver()throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.addReceiver(receiverDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverList(String groupId, String userId)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverList(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}
	
	public ArrayList getNickNameDetails(String groupId, String userId, String loginId, String enteredNickName)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getNickNameDetails(groupId,userId,loginId,enteredNickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getNickNameDetails(String groupId, String userId, String enteredNickName)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getNickNameDetails(groupId,userId,enteredNickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverDetails(ArrayList receiverInfo)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverDetails(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverBranchDetails(String groupId, String branchId)throws Throwable{
		
		if (rh == null) {
			doLookUp(); 
		}

		return rh.getReceiverBranchDetails( groupId,  branchId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public ArrayList getReceiverOrMerchantDetails(ArrayList receiverInfo)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverOrMerchantDetails(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean getReceiverAddFlag(String userId, String groupId)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverAddFlag(userId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getRelationshipList(ArrayList receiverInfo)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getRelationshipList(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getGroupCountryCurrencyReceiveModeList(groupId,recvCountryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyReceiver()throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyReceiver(receiverDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyReceiverAccountDetails() throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyReceiverAccountDetails(receiverDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyReceiverAll()throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyReceiverAll(receiverDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteReceiverData(String groupId, String userId, String loginId, String nickName)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.deleteReceiverData(groupId,userId,loginId,nickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteReceiverData(String groupId, String userId, String nickName)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.deleteReceiverData(groupId,userId,nickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getMerchantReceiverDetails(ArrayList merchInfo)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getMerchantReceiverDetails(merchInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean checkSenderReceiverMapping(ArrayList recvInfo)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.checkSenderReceiverMapping(recvInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int mapSenderReceiver(ArrayList recvInfo)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.mapSenderReceiver(recvInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverDetailsList(ArrayList receiverInfo)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverDetailsList(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyReceiverList()throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyReceiverList(receiverDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverInfoChecker(String groupId, String userId)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverInfoChecker(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateReceiverData(ArrayList updateReceiver)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.updateReceiverData(updateReceiver, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverChangeDetail(String groupId, String rgtn)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverChangeDetail(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverInfo(String rgtn,  String groupId)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverInfo(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList newReceiverData(String rgtn,String nickName, String groupId)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.newReceiverData(rgtn,nickName, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int changeReceiverData(ArrayList changeReceiver)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.changeReceiverData(changeReceiver, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getMerchantRevenueReport(ArrayList merchantDtls)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getMerchantRevenueReport(merchantDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getRequestMoneyRecvList(String groupId,String loginId,String statusFlag) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getRequestMoneyRecvList(groupId, loginId, statusFlag, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRequesterRequestMoneyRecvList(String groupId,String loginId) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getRequesterRequestMoneyRecvList(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getReceiverList(String groupId, String loginId, String sendCountryCode) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverList(groupId, loginId, sendCountryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverList(ArrayList recvData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverList(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRecvPurpose(ArrayList recvData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getRecvPurpose(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addReceiverReqMoney(ArrayList list) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.addReceiverReqMoney(receiverDataObj, list, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyFavourite(ArrayList<String> favouriteFlagData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyFavourite(favouriteFlagData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDuplicateReceiver(ArrayList receiverInfo) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getDuplicateReceiver(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyAccountType(ArrayList<String> recvData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyAccountType(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateReceiverKYC(ArrayList<String> recvKycData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.updateReceiverKYC(recvKycData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRecvAddCount(ArrayList receiverInfo)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getRecvAddCount(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyReceiverStatus(ArrayList recvData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyReceiverStatus(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyReceiverOtpStatus(ArrayList recvData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyReceiverOtpStatus(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyReceiverDetails(ArrayList recvData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyReceiverDetails(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverKYCPendingList(String groupId, String userId, String nickName) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverKYCPendingList(groupId, userId, nickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverKYCDetails(String groupId, String userId, String nickName) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverKYCDetails(groupId, userId, nickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int approveRequestRecipient(ArrayList recvData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.approveRequestRecipient(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateNickNameRequestRecipient(ArrayList recvData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.updateNickNameRequestRecipient(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateUserIdForRequestMoney(ArrayList recvData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.updateUserIdForRequestMoney(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getRequestMoneyRecvDetail(String groupId,String loginId,String rmId)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getRequestMoneyRecvDetail(groupId, loginId,rmId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRequestMoneyRecvRejectDetail(String groupId,String loginId,String rmId)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getRequestMoneyRecvRejectDetail(groupId, loginId,rmId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getVerifiedReceiverListDetails(String groupId, String userId)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getVerifiedReceiverListDetails(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public ArrayList getReceiverDetailsForVianex(ArrayList receiverInfo)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverDetailsForVianex(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	

	public ArrayList getReceiverCoolingDetails(ArrayList receiverInfo)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getReceiverCoolingDetails(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateReceiverKYCForKia(ArrayList<String> recvKycData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.updateReceiverKYCForKia(recvKycData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getDuplicateReceiverHistory(ArrayList receiverInfo) {

		if (rh == null) {
			doLookUp();
		}

		return rh.getDuplicateReceiverHistory(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRequestMoneyNotiDetail(String groupId, String userId)throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getRequestMoneyNotiDetail(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteWiseReceiverFromDB(String groupId, String userId, String wiseReceiverId) throws Throwable {

		if (rh == null) {
			doLookUp();
		}

		return rh.deleteWiseReceiverFromDB(groupId, userId, wiseReceiverId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRecvUploadDocumentDetails(String groupId,String userId,String isActive,String recvNickName) throws Throwable {

		if (rh == null) {
			doLookUp();
		}

		return rh.getRecvUploadDocumentDetails(groupId, userId, isActive, recvNickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderReceiverTypeDetails(ArrayList receiverInfo) throws Throwable {

		if (rh == null) {
			doLookUp();
		}

		return rh.getSenderReceiverTypeDetails(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupExpressPowerModeDtls(ArrayList receiverInfo) throws Throwable {

		if (rh == null) {
			doLookUp();
		}

		return rh.getGroupExpressPowerModeDtls(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyReceiver(ArrayList recvData) throws Throwable{
			
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyReceiver(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyReceiverNpci(ArrayList recvData) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyReceiverNpci(recvData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addReceiverReqMoneyV1(ReceiverDataObj receiverDataObj , ArrayList list) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.addReceiverReqMoneyV1(receiverDataObj,list, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRequesterRequestMoneyPayableList(String groupId,String userId,String statusFlag) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getRequesterRequestMoneyPayableList(groupId,userId,statusFlag, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList sendReqMoneyReminder(String groupId,String senderLoginId,String rmId,String invoiceNumber,String userId) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.sendReqMoneyReminder(groupId,senderLoginId,rmId,invoiceNumber,userId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyReceiverDtlsForReqMoney(ReceiverDataObj receiverDataObj) throws Throwable{
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyReceiverDtlsForReqMoney(receiverDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "ReceiverController -- WEB Contoller.";
	}
	
}
