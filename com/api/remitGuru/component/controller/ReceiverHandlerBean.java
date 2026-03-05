/*
* @(#)ReceiverHandlerBean.java	14-May-2012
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

import com.api.remitGuru.component.domain.Receiver;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.ReceiverDataObj;


/**
* This class is a Stateless Session Bean for Receiver.java
*
*
*
* @author		Avenues
* @version 	1.00, 14-May-2012
*/

@Stateless
@Remote(ReceiverHandler.class)
public class ReceiverHandlerBean implements ReceiverHandler {
	
	private  SessionContext sessionContext = null;

	Receiver receiver = new Receiver();
	
	public int addReceiver(ReceiverDataObj receiverDataObj, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.addReceiver(receiverDataObj);
	}
	
	public ArrayList getReceiverList(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverList(groupId,userId);
	}
	
	public ArrayList getNickNameDetails(String groupId, String userId, String loginId, String enteredNickName, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getNickNameDetails(groupId,userId,loginId,enteredNickName);
	}
	
	public ArrayList getNickNameDetails(String groupId, String userId, String enteredNickName, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getNickNameDetails(groupId,userId,enteredNickName);
	}
	
	public ArrayList getRelationshipList(ArrayList recvData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getRelationshipList(recvData);
	}

	public ArrayList getReceiverDetails(ArrayList receiverInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverDetails(receiverInfo);
	}
	public ArrayList getReceiverBranchDetails(String groupId, String branchId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverBranchDetails( groupId,  branchId);
	}
	 
	public ArrayList getReceiverOrMerchantDetails(ArrayList receiverInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverOrMerchantDetails(receiverInfo);
	}
	
	public boolean getReceiverAddFlag(String userId, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverAddFlag(userId, groupId);
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getGroupCountryCurrencyReceiveModeList(groupId,recvCountryCode);
	}
	
	public int modifyReceiver(ReceiverDataObj receiverDataObj, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.modifyReceiver(receiverDataObj);
	}
	
	public int modifyReceiverAccountDetails(ReceiverDataObj receiverDataObj, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.modifyReceiverAccountDetails(receiverDataObj);
	}
	
	public int modifyReceiverAll(ReceiverDataObj receiverDataObj, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.modifyReceiverAll(receiverDataObj);
	}
	
	public int deleteReceiverData(String groupId, String userId, String loginId, String nickName, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.deleteReceiverData(groupId,userId,loginId,nickName);
	}
	
	public int deleteReceiverData(String groupId, String userId, String nickName, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.deleteReceiverData(groupId,userId,nickName);
	}
	
	public ArrayList getMerchantReceiverDetails(ArrayList merchInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getMerchantReceiverDetails(merchInfo);
	}
	
	public boolean checkSenderReceiverMapping(ArrayList recvInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.checkSenderReceiverMapping(recvInfo);
	}
	
	public int mapSenderReceiver(ArrayList recvInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.mapSenderReceiver(recvInfo);
	}
	
	public ArrayList getReceiverDetailsList(ArrayList receiverInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverDetailsList(receiverInfo);
	}
	
	public int modifyReceiverList(ReceiverDataObj receiverDataObj, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.modifyReceiverList(receiverDataObj);
	}
	
	public ArrayList getReceiverInfoChecker(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverInfoChecker(groupId, userId);
	}
	
	public int updateReceiverData(ArrayList updateReceiver, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.updateReceiverData(updateReceiver);
	}
	
	public ArrayList getReceiverChangeDetail(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverChangeDetail(groupId,rgtn);
	}
	
	public ArrayList getReceiverInfo(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverInfo(rgtn, groupId);
	}
	
	public ArrayList newReceiverData(String rgtn,String nickName, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.newReceiverData(rgtn,nickName, groupId);
	}
	
	public int changeReceiverData(ArrayList changeReceiver, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.changeReceiverData(changeReceiver);
	}
	
	public ArrayList getMerchantRevenueReport(ArrayList merchantDtls, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getMerchantRevenueReport( merchantDtls);
	}
	                                                      
	public ArrayList getRequestMoneyRecvList(String groupId,String loginId, String StatusFlag, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getRequestMoneyRecvList(groupId, loginId, StatusFlag);
	}
	
	public ArrayList getRequesterRequestMoneyRecvList(String groupId,String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getRequesterRequestMoneyRecvList(groupId, loginId);
	}

	public ArrayList getReceiverList(String groupId, String loginId, String sendCountryCode, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverList(groupId, loginId, sendCountryCode);
	}
	
	public ArrayList getReceiverList(ArrayList recvData, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverList(recvData);
	}
	
	public ArrayList getRecvPurpose(ArrayList recvData, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getRecvPurpose(recvData);
	}
	
	public int addReceiverReqMoney(ReceiverDataObj receiverDataObj , ArrayList list, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.addReceiverReqMoney(receiverDataObj, list);
	}
	
	public int modifyFavourite(ArrayList<String> favouriteFlagData, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.modifyFavourite(favouriteFlagData);
	}
	
	public ArrayList getDuplicateReceiver(ArrayList receiverInfo, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getDuplicateReceiver(receiverInfo);
	}
	
	public int modifyAccountType(ArrayList<String> recvData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.modifyAccountType(recvData);
	}
	
	public int updateReceiverKYC(ArrayList<String> recvKycData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.updateReceiverKYC(recvKycData);
	}
	
	public ArrayList getRecvAddCount(ArrayList receiverInfo, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getRecvAddCount(receiverInfo);
	}
	
	public int modifyReceiverStatus(ArrayList recvData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.modifyReceiverStatus(recvData);
	}
	
	public int modifyReceiverOtpStatus(ArrayList recvData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.modifyReceiverOtpStatus(recvData);
	}
	
	public int modifyReceiverDetails(ArrayList recvData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.modifyReceiverDetails(recvData);
	}
	
	public ArrayList getReceiverKYCPendingList(String groupId, String userId, String nickName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverKYCPendingList(groupId, userId, nickName);
	}
	
	public ArrayList getReceiverKYCDetails(String groupId, String userId, String nickName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverKYCDetails(groupId, userId, nickName);
	}

	public int approveRequestRecipient(ArrayList recvData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.approveRequestRecipient(recvData);
	}
	
	public int updateNickNameRequestRecipient(ArrayList recvData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.updateNickNameRequestRecipient(recvData);
	}
	
	public int updateUserIdForRequestMoney(ArrayList recvData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.updateUserIdForRequestMoney(recvData);
	}
	
	public ArrayList getRequestMoneyRecvDetail(String groupId,String loginId,String rmId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getRequestMoneyRecvDetail(groupId, loginId, rmId);
	}
	
	public ArrayList getRequestMoneyRecvRejectDetail(String groupId,String loginId,String rmId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getRequestMoneyRecvRejectDetail(groupId, loginId, rmId);
	}
	
	public ArrayList getVerifiedReceiverListDetails(String groupId, String userId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getVerifiedReceiverListDetails(groupId, userId);
	}
	
	public ArrayList getReceiverDetailsForVianex(ArrayList receiverInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverDetailsForVianex(receiverInfo);
	}
	
	public ArrayList getReceiverCoolingDetails(ArrayList receiverInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getReceiverCoolingDetails(receiverInfo);
	}
	
	public int updateReceiverKYCForKia(ArrayList<String> recvKycData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.updateReceiverKYCForKia(recvKycData);
	}

	public ArrayList getDuplicateReceiverHistory(ArrayList receiverInfo, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getDuplicateReceiverHistory(receiverInfo);
	}
	
	public ArrayList getRequestMoneyNotiDetail(String groupId, String userId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getRequestMoneyNotiDetail(groupId, userId);
	}
	
	public int deleteWiseReceiverFromDB(String groupId, String userId, String wiseReceiverId, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.deleteWiseReceiverFromDB(groupId, userId, wiseReceiverId);
	}	
	
	public ArrayList getRecvUploadDocumentDetails(String groupId,String userId,String isActive,String recvNickName, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getRecvUploadDocumentDetails(groupId, userId, isActive, recvNickName);
	}
	
	public ArrayList getSenderReceiverTypeDetails(ArrayList receiverInfo , Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getSenderReceiverTypeDetails(receiverInfo);
	}
	
	public ArrayList getGroupExpressPowerModeDtls(ArrayList receiverInfo , Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getGroupExpressPowerModeDtls(receiverInfo);
	}
	
	public int modifyReceiver(ArrayList recvData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.modifyReceiver(recvData);
	}

	public int modifyReceiverNpci(ArrayList recvData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.modifyReceiverNpci(recvData);
	}
	
	public int addReceiverReqMoneyV1(ReceiverDataObj receiverDataObj , ArrayList list, Map<String, String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.addReceiverReqMoneyV1(receiverDataObj,list);
	}

	public ArrayList getRequesterRequestMoneyPayableList(String groupId, String userId,String statusFlag, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.getRequesterRequestMoneyPayableList(groupId,userId,statusFlag);
	}
	
	public ArrayList sendReqMoneyReminder(String groupId,String senderLoginId,String rmId,String invoiceNumber,String userId,Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.sendReqMoneyReminder(groupId,senderLoginId,rmId,invoiceNumber,userId);
	}
	
	public int modifyReceiverDtlsForReqMoney(ReceiverDataObj receiverDataObj,Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return receiver.modifyReceiverDtlsForReqMoney(receiverDataObj);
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

        return "ReceiverHandlerBean -- Stateless Session Bean.";
    }
	
}
