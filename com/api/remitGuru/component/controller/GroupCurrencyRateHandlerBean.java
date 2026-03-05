/*
 * @(#)GroupCurrencyRateHandlerBean.java	 24-April-2012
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

import com.api.remitGuru.component.domain.GroupCurrencyRate;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.TransactionDataObj;

/**
 * This class is a Stateless Session Bean for GroupCurrencyRate.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00,  24-April-2012
 */

@Stateless
@Remote(GroupCurrencyRateHandler.class)
public class GroupCurrencyRateHandlerBean implements GroupCurrencyRateHandler{
	
	
	private  SessionContext sessionContext = null;

	GroupCurrencyRate groupCurrencyRate = new GroupCurrencyRate();
	
	
	public int addGroupCurrencyRate(ArrayList groupCurrencyRateInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.addGroupCurrencyRate(groupCurrencyRateInfo);
	}
	
	public ArrayList getCheckerGroupCurrencyRate(ArrayList currencyData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getCheckerGroupCurrencyRate(currencyData);
	}
	
	public int modifyCurrencyRateChecker(ArrayList grpCtryCurrencyInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.modifyCurrencyRateChecker(grpCtryCurrencyInfo);
	}
	
	public ArrayList getGroupCurrencyRate(ArrayList currencyData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getGroupCurrencyRate(currencyData);
	}
	
	public int modifyGroupCurrencyRateMaker(ArrayList grpCtryCurrencyInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.modifyGroupCurrencyRateMaker(grpCtryCurrencyInfo);
	}
	
	public ArrayList getGroupConversionRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode,String sendAmount, String sendRoleId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getGroupConversionRate(sendGroupId,sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode,sendModeCode,programCode,sendAmount,sendRoleId);
	}
	
	public ArrayList getUserExchangeRateDetails(ArrayList userExchangeRateInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getUserExchangeRateDetails(userExchangeRateInfo);
		
	}
	
	public ArrayList getBulkCurrencyRate(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getBulkCurrencyRate(groupId);
	}
	
	public int groupCurrencyBulkModifyMaker(ArrayList bulkData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.groupCurrencyBulkModifyMaker(bulkData);
	}

	public ArrayList getUserExchangeRateData(String groupId,String userId,String loginId,String roleId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getUserExchangeRateData(groupId, userId, loginId, roleId);
	}

	public int addUserExchangeRate(ArrayList exchangeRateDetailsList,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.addUserExchangeRate(exchangeRateDetailsList);
	}

	public int userExchangeRateisActiveStatusUpdate(String groupId,String userId,String userExRateId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.userExchangeRateisActiveStatusUpdate(groupId, userId, userExRateId);
	}

	public ArrayList getUserExchangeRateDataForReport(ArrayList exchangeRateInfoList,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getUserExchangeRateDataForReport(exchangeRateInfoList);
	}

	public ArrayList<String []> getExchangeRate(String groupId,String sendModeCode,String programCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getExchangeRate(groupId,sendModeCode,programCode);
	}
	
	public ArrayList getExchangeRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, String minMax, String sendRoleId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getExchangeRate(sendGroupId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, sendModeCode, programCode, minMax, sendRoleId);
	}
	
	public ArrayList getUSDSenderExchangeRate(ArrayList inputData, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getUSDSenderExchangeRate(inputData);
	}
	
	public ArrayList getCurrencyRateSlabDetails(ArrayList inputData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getCurrencyRateSlabDetails(inputData);
	}
	
	public ArrayList getGroupActiveSlabDetails(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getGroupActiveSlabDetails(groupId);
	}	

	public ArrayList getLatestExRateList(ArrayList exRateList,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getLatestExRateList(exRateList);
	}	

	public int addExchangeRate(ArrayList exRateList,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.addExchangeRate(exRateList);
	}
	
	public String reverseCalculationData(TransactionDataObj txnObj, String recvAmount,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.reverseCalculationData(txnObj, recvAmount);
	}
	
	public ArrayList calculateTaxCollectedAtSource(TransactionDataObj txnObj, String purposeId,String senderType,String isItrReturnFile,String panAadharStatus,String channelId,boolean isPromoApplicable,String getSendAmount,String calculationType,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.calculateTaxCollectedAtSource(txnObj, purposeId,senderType,isItrReturnFile, panAadharStatus,channelId,isPromoApplicable,getSendAmount,calculationType);
	}
	public ArrayList calculateTaxCollectedAtSourceForOEQ(TransactionDataObj txnObj, String purposeId,String senderType,String isItrReturnFile,String panAadharStatus,String channelId,boolean isPromoApplicable,String getSendAmount,String calculationType,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.calculateTaxCollectedAtSourceForOEQ(txnObj, purposeId,senderType,isItrReturnFile, panAadharStatus,channelId,isPromoApplicable,getSendAmount,calculationType);
	}
	
	
	public int insertExhRateDetails(ArrayList exchangeRateDetailsList,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.insertExhRateDetails(exchangeRateDetailsList);
	}
	
	public ArrayList getRateAlertNotification(String groupId,String userId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getRateAlertNotification(groupId,userId);
	}
	
	public String setMinConversionRateNotification(String temp[], int getDecimalValue,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.setMinConversionRateNotification(temp, getDecimalValue);
	}
	
	public ArrayList getSetRateAlertData(String groupId,String userId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getSetRateAlertData(groupId,userId);
	}
	
	public ArrayList getExpiryRateAlertData(String groupId,String userId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getExpiryRateAlertData(groupId,userId);
	}

	public ArrayList getTransactionStatusLimitDaily(ArrayList txnLimit, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getTransactionStatusLimitDaily(txnLimit);
	}
	
	public ArrayList getGroupRateAlertConfig(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getGroupRateAlertConfig(groupId);
	}
	
	public String getCntCurrOutwardFlag(ArrayList outwardData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getCntCurrOutwardFlag(outwardData);
	}
	
	public int getUpdateRecvExchangeRateAtPayout(String sendGroupId, String txnRefNo, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCurrencyRate.getUpdateRecvExchangeRateAtPayout(sendGroupId, txnRefNo);
		
	}
	
	public int deleteExRateToken(String groupId, String txnToken, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupCurrencyRate.deleteExRateToken(groupId, txnToken);
	}

	public ArrayList getTxnIneterimParam(String groupId, String tokenId, String sendUserId, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupCurrencyRate.getTxnIneterimParam(groupId, tokenId, sendUserId);
	}

	public ArrayList getExchangeRateQuoteExpiryTime(String groupId, String tokenId, String operation, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupCurrencyRate.getExchangeRateQuoteExpiryTime(groupId, tokenId, operation);
	}

	public String getUSDCurrencyRate(ArrayList isAgencyBalData, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupCurrencyRate.getUSDCurrencyRate(isAgencyBalData);
	}

	public String getRecvAmountInUSD(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String receiveModeCode, String sendRoleId, String processingPartner, String convSendAmount, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return groupCurrencyRate.getRecvAmountInUSD(groupId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, receiveModeCode, sendRoleId, processingPartner, convSendAmount);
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

        return "GroupCurrencyRateHandlerBean -- Stateless Session Bean.";
    }
	
}
