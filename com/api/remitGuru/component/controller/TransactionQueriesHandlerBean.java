/*
 * @(#)TransactionQueriesHandlerBean.java	04-May-2012
 *
 * Copyright 2012 Auenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 */
 
package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import com.api.remitGuru.component.domain.TransactionQueries;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
 * This class is a Stateless Session Bean for TransactionQueries.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 04-May-2012
 */

@Stateless
@Remote(TransactionQueriesHandler.class)
public class TransactionQueriesHandlerBean implements TransactionQueriesHandler{
	
	private  SessionContext sessionContext = null;
	
	TransactionQueries transactionQueries = new TransactionQueries();
	
	
	public int getTransactionCount(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionCount(groupId,loginId);
	}
	
	public ArrayList getSenderLastTxnDetail(ArrayList txnCorridorData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getSenderLastTxnDetail(txnCorridorData);
	}
	
	public ArrayList getSenderDefaultTxnDetail(ArrayList txnCorridorData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getSenderDefaultTxnDetail( txnCorridorData);
	}
	
	public ArrayList getSenderLastTxnStatus(ArrayList txnCorridorData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getSenderLastTxnStatus(txnCorridorData);
	}	
	
	public ArrayList getTransactionDtl(String groupId, String loginId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionDtl(groupId,loginId,rgtn);
	}
	
	public ArrayList getItDelaration(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getItDelaration(groupId,rgtn);
	}
	
	public ArrayList getRecvProcPartnerAgentRate(String groupId, String agencyId, String recvCountryCode,
			String recvCurrencyCode, String receiveModeCode, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRecvProcPartnerAgentRate(groupId, agencyId, recvCountryCode, recvCurrencyCode, receiveModeCode);
	}
	
public ArrayList getTransactionDetails(String groupId, String loginId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionDetails(groupId,loginId,rgtn);
	}
	
	public ArrayList getTransactionList(ArrayList txnListData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionList(txnListData);
	}
	
	public ArrayList getMerchantTransactionList(ArrayList txnListData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getMerchantTransactionList(txnListData);
	}
	
	public ArrayList getTransactionACHDetails(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionACHDetails(rgtn, groupId);
	}
	
	public ArrayList getSenderTransactionDetails(String groupId, String userId, String loginId, String roleId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getSenderTransactionDetails(groupId,userId,loginId,roleId,sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode);
	}
	
	public ArrayList getSenderTransactionDetails(String groupId, String userId, String loginId, String roleId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getSenderTransactionDetails(groupId,userId,loginId,roleId,sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode, sendModeCode, programCode);
	}
	
	public ArrayList getTransactionDetailsList(String groupId, String loginId, String rgtn, String receiver, String status, String fromDate, String toDate, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionDetailsList(groupId,loginId,rgtn,receiver,status,fromDate,toDate);
	}
	
	public ArrayList getTransactionWIREDetails(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionWIREDetails(rgtn, groupId);
	}
	
	public ArrayList getTransactionIBTRDetails(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionIBTRDetails(rgtn, groupId);
	}
	
	public ArrayList getTransactionCIPDetails(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionCIPDetails(rgtn, groupId);
	}
	
	public int getDownloadFileId(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getDownloadFileId(txnData);
	}
	
	public ArrayList getDownloadFilesList(ArrayList fileInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getDownloadFilesList(fileInfo);
	}
	
	public ArrayList getTransactionStatusHistoryDetails(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionStatusHistoryDetails(rgtn, groupId);
	}
	
	public ArrayList getIBTRTraceNo(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getIBTRTraceNo(rgtn, groupId);
	}
	
	public ArrayList getCIPTraceNo(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getCIPTraceNo(rgtn, groupId);
	}

	public ArrayList getAUTraceNo(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getAUTraceNo(rgtn, groupId);
	}
	
	public ArrayList getTraceNo(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTraceNo(rgtn, groupId);
	}
	
	public int updateCustomerTraceNo(ArrayList traceData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateCustomerTraceNo(traceData);
	}
	
	public int updateCustomerCIPTraceNo(ArrayList traceData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateCustomerCIPTraceNo(traceData);
	}
	
	public int insertCustomerTraceNo(ArrayList traceData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.insertCustomerTraceNo(traceData);
	}
	
	public ArrayList getAlertTxnData(String groupId, String loginId, int days, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getAlertTxnData(groupId, loginId, days);
	}
	
	public ArrayList getTxnAmtCollectionStatusDetails(String groupId, String rgtn,String status,String dateFrom,String dateTo, String sendCountryCode, String sendCurrencyCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnAmtCollectionStatusDetails(groupId, rgtn, status, dateFrom,dateTo, sendCountryCode, sendCurrencyCode);
	}
    
    public int updateTxnCollStatus(ArrayList statusData, Map<String,String> threadAttributes){
		
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTxnCollStatus(statusData);
	}
    
    public ArrayList getRiskStatusComments(String rgtn, String groupId, Map<String,String> threadAttributes){
		
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRiskStatusComments(rgtn, groupId);
	}
    
    public int updateTxnAmtCollectionStatus(ArrayList txnData, Map<String,String> threadAttributes){
		
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTxnAmtCollectionStatus(txnData);
	}
   
    public ArrayList getDisbTraceNoHistory(String rgtn, String groupId, Map<String,String> threadAttributes) {
    	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getDisbTraceNoHistory(rgtn, groupId);
	}
	
    
    public ArrayList getTxnAmtArrivedMakerRecords(ArrayList txnInfo, Map<String,String> threadAttributes){
	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return transactionQueries.getTxnAmtArrivedMakerRecords(txnInfo);
    }	
    
    public ArrayList getTransactionReportDetails(ArrayList transactionValues, Map<String,String> threadAttributes){
	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return transactionQueries.getTransactionReportDetails(transactionValues);
    }
    
    public ArrayList getTransactionTechnicalDetails(String sendGroupId, String sendCountryCode,String dateFrom,String dateTo, Map<String,String> threadAttributes){
	
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return transactionQueries.getTransactionTechnicalDetails(sendGroupId,sendCountryCode,dateFrom,dateTo);
    }
	
	public ArrayList getTransactionKycDetail(String groupId, String countryCode ,String dateFrom,String dateTo, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return transactionQueries.getTransactionKycDetail(groupId,countryCode,dateFrom,dateTo);
    }
	
	public ArrayList getLendProtectResponseDetails(ArrayList lendProtectInfo, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return transactionQueries.getLendProtectResponseDetails(lendProtectInfo);
    }
	
	public ArrayList getMobileResponseDetails(ArrayList mobileInfo, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
    	return transactionQueries.getMobileResponseDetails(mobileInfo);
    }

	public ArrayList getSmsList(String groupId,String dateFrom,String dateTo,String loginId,String userId,String sendFlag,String mobile,String mobileCountryCode,String selectedEventType, Map<String,String> threadAttributes)
	{
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getSmsList(groupId, dateFrom, dateTo,loginId,userId,sendFlag,mobile,mobileCountryCode,selectedEventType);
	}
	
	public String getTxnCountMailContent(String groupId, int dateRange, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnCountMailContent(groupId, dateRange);
	}
	
	public ArrayList getTxnDetails(String rgtn, String strGroupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnDetails(rgtn, strGroupId);
	}
	
	public int updateTransactionAltDetails(ArrayList txnDtls, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTransactionAltDetails(txnDtls);
	}
	
	public ArrayList getTxnSendReceiveDetails(String rgtn, String strGroupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnSendReceiveDetails(rgtn, strGroupId);
	}
	
	public String getRecvAmountInUSD(String groupId, String intermRecvConvRate, String transactionDestinationAmount, String totalSpread, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRecvAmountInUSD(groupId, intermRecvConvRate, transactionDestinationAmount, totalSpread);
	}
	
	public ArrayList getAmtArrivedMTD(String groupId, String sendCountryCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getAmtArrivedMTD(groupId, sendCountryCode);
	}

	public ArrayList getTxnAmtCollectionStatusPullDetails(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnAmtCollectionStatusPullDetails(txnInfo);
	}

	 public ArrayList getTxnAmtArrivedPullMakerRecords(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnAmtArrivedPullMakerRecords(txnInfo);
	}

	public int updateTransactionStatusDetails(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTransactionStatusDetails(txnData);
	}
	
	public int updateTransactionCancelFromGatewayStatus(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTransactionCancelFromGatewayStatus(txnData);
	}

	 public ArrayList getSenderKYCKiaFraudResult(String groupId, String userid, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getSenderKYCKiaFraudResult(groupId, userid, rgtn);
	}
	 
	public ArrayList getScheduleRecurringDetails(ArrayList schRecData, Map<String,String> threadAttributes){
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getScheduleRecurringDetails(schRecData);
	}
	
	public ArrayList getFIRCData(ArrayList fircData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getFIRCData(fircData);
	}
	
	public ArrayList getTxnRefNo(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnRefNo(rgtn, groupId);
	}
	
	public ArrayList getRGTNFromRefNo(String refNo, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRGTNFromRefNo(refNo, groupId);
	}

	public ArrayList getRGTN(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRGTN(rgtn, groupId);
	}

	public ArrayList getPayoutCurrencyConfigured(String txnrefno, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getPayoutCurrencyConfigured(txnrefno, groupId);
	}
	
	public ArrayList getTxnDealDtls(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnDealDtls(rgtn, groupId);
	}
	
	public ArrayList getTxnDetails_1(ArrayList txnInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnDetails_1(txnInfo);
	}
	
	public int updateTransactionStatus(ArrayList txnInfo, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTransactionStatus(txnInfo);
	}
	
	public int addUpdateTransactionNotes(ArrayList notesData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.addUpdateTransactionNotes(notesData);
	}
   	
   	public int updateTransactionNotes(ArrayList notesData, Map<String,String> threadAttributes){
		
   		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTransactionNotes(notesData);
	}
   	
   	public ArrayList getTransactionNotes(ArrayList notesData, Map<String,String> threadAttributes){
		
   		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionNotes(notesData);
	}
   	
   	public String getFXConversion(ArrayList fxData, Map<String,String> threadAttributes){
		
   		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getFXConversion(fxData);
	}
   	
   	public HashMap getTxnNotesList(String rgtnList, String loginIdList, String groupId, Map<String,String> threadAttributes){
		
   		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnNotesList(rgtnList,loginIdList, groupId);
	}
   	
   	public ArrayList getTransactionNotesHistory(ArrayList notesData, Map<String,String> threadAttributes){
		
   		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionNotesHistory(notesData);
	}   	
   	
   	public int updateTxnPurpose(ArrayList lstTransactionUpdateList, Map<String,String> threadAttributes) {
   		
   		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateTxnPurpose(lstTransactionUpdateList);
   	}
   	
	public ArrayList getSender1stTxn(ArrayList txnCorridorData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.getSender1stTxn(txnCorridorData);
   	}

	public ArrayList getCustBankAccDetails(ArrayList custData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.getCustBankAccDetails(custData);
   	}

	public boolean isCheckUserLastTxn(String groupId, String userId, String loginId, String CountryCode, String CurrencyCode, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.isCheckUserLastTxn(groupId, userId, loginId, CountryCode, CurrencyCode);
   	}
	
	public ArrayList getRequestMoneyDetails(String rmId, String groupId, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.getRequestMoneyDetails(rmId, groupId);
   	}
	
	public int updateUserTransactionStatus(String rgtn, String groupId, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateUserTransactionStatus(rgtn, groupId);
   	}
	
	public int updateKotakUserStatus(ArrayList kotakUserData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateKotakUserStatus(kotakUserData);
   	}
	
	public ArrayList txnRiskScoreData(String groupId, String rgtn, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.txnRiskScoreData(groupId,rgtn);
   	}
	
	public ArrayList getSenderDtls(String groupId,String loginId, String userId, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.getSenderDtls(groupId,loginId,userId);
   	}
	
	public int insertTransactionLimitDetails(ArrayList txnLimitData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.insertTransactionLimitDetails(txnLimitData);
   	}
	
	public int addUserOTPDetails(ArrayList otpInfo, Map<String,String> threadAttributes) {
   		
   		return transactionQueries.addUserOTPDetails(otpInfo);
   	}
	
	public int addTxnAcceptanceStatus(ArrayList txnStatus, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.addTxnAcceptanceStatus(txnStatus);
   	}
	
	public int updateUserOTPDetails(String url, String groupId,String userId,int ulId, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateUserOTPDetails(url,groupId,userId,ulId);
   	}
	
	public int updateTxnDetails(ArrayList formData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateTxnDetails(formData);
   	}
	
	public String isNickNameExist(ArrayList txnData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.isNickNameExist(txnData);
   	}
	
	public ArrayList getFERStatusLimit(ArrayList ferLimit, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.getFERStatusLimit(ferLimit);
   	}
	
	public ArrayList getRgtnStatus(String rgtn, String groupId, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.getRgtnStatus(rgtn,groupId);
   	}
	
	public String getDisbPartRefNo(String groupId, String rgtn, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.getDisbPartRefNo(groupId,rgtn);
   	}		
	
	public ArrayList processPartnerCancellation(ArrayList refundAPIData, String apiType, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.processPartnerCancellation(refundAPIData,apiType);
   	}
	
	public ArrayList getRequestMoneyRecv(String rmId, String groupId, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.getRequestMoneyRecv(rmId,groupId);
   	}
	
	public ArrayList getTransactionStatusLimit(ArrayList txnLimit, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.getTransactionStatusLimit(txnLimit);
   	}
	
	public int modifySocialMediaDetails(String status, String rmId, String groupId, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.modifySocialMediaDetails(status,rmId,groupId);
   	}
	
	public int insertTxnAmtCollectionStatus(ArrayList txnData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.insertTxnAmtCollectionStatus(txnData);
   	}
	
	public ArrayList getSsoFlagDtls(String groupId, String userId, String loginId, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.getSsoFlagDtls(groupId,userId,loginId);
   	}
	
	public boolean isACHAccountStatusActive(ArrayList listData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.isACHAccountStatusActive(listData);
   	}

	public ArrayList getTransactionList(String groupId, String loginId, String rgtn, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionList(groupId,loginId,rgtn,userId);
	}
	
	public int updateTransactionCancelStatus(ArrayList txnData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateTransactionCancelStatus(txnData);
   	}
	
	public int updateSenderTransactionDetails(ArrayList txnData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateSenderTransactionDetails(txnData);
   	}
	
	public int updateReceiverTransactionDetails(ArrayList txnData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateReceiverTransactionDetails(txnData);
   	}
	
	public int updateTxnFGMDtls(ArrayList recordList, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateTxnFGMDtls(recordList);
   	}

	public int insertTxnFGMReqRes(ArrayList recordList, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.insertTxnFGMReqRes(recordList);
   	}

	public int updateTxnAcceptanceStatus(String accptStatus, String groupId, String rgtn, String userId, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateTxnAcceptanceStatus(accptStatus,groupId,rgtn,userId);
   	}

	public ArrayList gettxnAuthenticationDetails(String groupId,String userId, String rgtn, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.gettxnAuthenticationDetails(groupId,userId,rgtn);
   	}
	
	public ArrayList getWeightBasedRate(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getWeightBasedRate(txnData);
	}
	
	public ArrayList getScheduleTransactionFlag(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getScheduleTransactionFlag(groupId);
	}
	
	public ArrayList getUserTxnSumAmount(ArrayList senderData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getUserTxnSumAmount(senderData);
	}
	
	public ArrayList checkTxnIntiate(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.checkTxnIntiate(txnData);
	}
	
	public ArrayList getStatusCodeDetails(ArrayList txnData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getStatusCodeDetails(txnData);
		
	}
	
	public ArrayList getTranDisbursementDtl(String groupId, String rgtnList, String statusCodeList, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTranDisbursementDtl(groupId, rgtnList, statusCodeList);
	}
	
	public ArrayList getTransactionPurpose(String groupId, String rgtn, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionPurpose(groupId, rgtn);
	}

	public ArrayList getTransactionDetails(ArrayList userData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionDetails(userData);
	}
	
	public ArrayList getTransactionStatusDetails(String groupId, String userId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionStatusDetails(groupId,userId);
	}
	
	public ArrayList getPaymentModeList(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getPaymentModeList(reqData);
	}
	
	public ArrayList getDenomination(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getDenomination(reqData);
	}
	
	public int getPaymentDetails(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getPaymentDetails(reqData);
	}
	
    public int getTransactionUniqueReqChecker(ArrayList reqData, Map<String, String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionUniqueReqChecker(reqData);
	}
    
    public ArrayList getTxnPayDetails(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnPayDetails(groupId,rgtn);
	}
    
    public ArrayList getStatusFromTxnRefNo(String groupId, String txnRefNo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getStatusFromTxnRefNo(groupId,txnRefNo);
	}

    public ArrayList getTransfastTxnDtls(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransfastTxnDtls(groupId,userId,rgtn);
	}
    
    public ArrayList getTerrapayTxnDtls(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTerrapayTxnDtls(groupId,userId,rgtn);
	}
    
    public ArrayList getHblTxnDtls(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getHblTxnDtls(groupId,userId,rgtn);
	}
    
    public ArrayList getMoneygramTxnDtls(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getMoneygramTxnDtls(groupId,userId,rgtn);
	}
    
    public ArrayList getUsiMoneyTxnDtls(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getUsiMoneyTxnDtls(groupId,userId,rgtn);
	}
    
    public ArrayList getHelloPaisaTxnDtls(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getHelloPaisaTxnDtls(groupId,userId,rgtn);
	}
    
    public ArrayList getSendValidationDtls(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getSendValidationDtls(reqData);
	}
    
    public ArrayList getTransTxnDtls(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransTxnDtls(groupId,userId,rgtn);
	}
    
	public ArrayList getTransTxnDtlsNew(ArrayList reqList, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransTxnDtlsNew(reqList);
	}
    
    
    public ArrayList getTfPinFromRGTN(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTfPinFromRGTN(groupId,rgtn);
	}
	
    public ArrayList getTpQuoteIdFromRGTN(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTpQuoteIdFromRGTN(groupId,rgtn);
	}
    
    public ArrayList getswiftXQuoteIdFromRGTN(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getswiftXQuoteIdFromRGTN(groupId,rgtn);
	}
    
    public ArrayList getImeQuoteIdFromRGTN(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getImeQuoteIdFromRGTN(groupId,rgtn);
	}
 
    public ArrayList getMgSessionIdFromRGTN(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getMgSessionIdFromRGTN(groupId,rgtn);
	}
    
    public ArrayList getUsiMoneySessionIdFromRGTN(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getUsiMoneySessionIdFromRGTN(groupId,rgtn);
	}
    
    public ArrayList getRgtnfromMgRefNo(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRgtnfromMgRefNo(groupId,rgtn);
	}
    
    public ArrayList getGroupIdFromMGRef(String groupId,String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getGroupIdFromMGRef(groupId,rgtn);
	}
    
	public ArrayList getTransactionDetailsList(ArrayList txnListData, Map<String,String> threadAttributes){
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return transactionQueries.getTransactionDetailsList(txnListData);
	}	

	public ArrayList getRGTNFromTFPIN(String groupId, String tfpin, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRGTNFromTFPIN(groupId,tfpin);
	}
	
	public ArrayList getViAmericaTxnDtls(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getViAmericaTxnDtls(groupId,rgtn);
	}
	
	public ArrayList getViAmericaFeeDtls(String groupId, String loginId,String ccId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getViAmericaFeeDtls(groupId,loginId,ccId);
	}
	
	public ArrayList getViAmericaSenderDtls(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getViAmericaSenderDtls(groupId,loginId);
	}
	
	public ArrayList getViAmericaReceiverDtls(String groupId, String loginId, String nickName,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getViAmericaReceiverDtls(groupId,loginId,nickName);
	}
	
	public ArrayList getStatusList(String groupId,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getStatusList(groupId);
	}
	
	public ArrayList getTxnSofortStatus(String groupId,String rgtn,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnSofortStatus(groupId,rgtn);
	}
	
	public int updateTransactionType(ArrayList txnData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTransactionType(txnData);
	}

	public Boolean checkACHReturnDetails(ArrayList achReturnData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.checkACHReturnDetails(achReturnData);
	}
	
	public int updateTxnStatusForKiaResult(ArrayList txnData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTxnStatusForKiaResult(txnData);
	}

	public ArrayList getTxnDetails(ArrayList userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnDetails(userData);
	}
	
	public ArrayList getBranchPaymentModeList(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getBranchPaymentModeList(reqData);
	}
	
	public ArrayList getGmtMessage(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getGmtMessage(reqData);
	}
	
	public ArrayList getRoutingRuleAgent(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRoutingRuleAgent(reqData);
	}
	
	public ArrayList getTxnResponseDtls(String groupId, String rgtn, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnResponseDtls(groupId, rgtn);
	}
	
	public ArrayList getTxnRFXNotificationDtls(String groupId, String rgtn, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnRFXNotificationDtls(groupId, rgtn);
	}
	
	public ArrayList getTxnCollectionNotifDtls(String groupId, String rgtn, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnCollectionNotifDtls(groupId, rgtn);
	}
	
	public ArrayList getRgtnForWiseTransactionId(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRgtnForWiseTransactionId(rgtn, groupId);
	}
	
	public ArrayList getRGTNfromUserId(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRGTNfromUserId(reqData);
	}
	
	public ArrayList getAgentPaymentModeList(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getAgentPaymentModeList(reqData);
	}
	
	public ArrayList getGroupPaymentModeList(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getGroupPaymentModeList(reqData);
	}
	
	public int updateExtTxnId(ArrayList txnData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateExtTxnId(txnData);
	}
	

	public int updateTransactionRecvAmount(String rgtn, String groupId, String calRecvAmount, String calRecvAmntBackendCharge, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTransactionRecvAmount(rgtn, groupId, calRecvAmount, calRecvAmntBackendCharge);
	}
	
	public int insertInvoiceDetails(ArrayList invoiceData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.insertInvoiceDetails(invoiceData);
	}
	
	public int insertApiRequestIdAndProcPartner(ArrayList invoiceData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.insertApiRequestIdAndProcPartner(invoiceData);
	}
	
	public int updateInvoiceTxtStatus(ArrayList txnData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateInvoiceTxtStatus(txnData);
	}
	
	public int updateInterimConversionD(ArrayList txnData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateInterimConversionD(txnData);
	}
	
	public String getSendAmountWithRoundingOption_Denomination(ArrayList alData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getSendAmountWithRoundingOption_Denomination(alData);
	}
	
	public ArrayList getAgencyLocatorList(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getAgencyLocatorList(reqData);
	}
	
	public ArrayList checkComplianceTxnFromRGTN(String groupId, String rgtn, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.checkComplianceTxnFromRGTN(groupId, rgtn);
	}
	
	public ArrayList getInvoiceReviewDetail(ArrayList usrInvoiceData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getInvoiceReviewDetail(usrInvoiceData);
	}
	
	public ArrayList getCompanyRecvReviewDetail(ArrayList usrData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getCompanyRecvReviewDetail(usrData);
	}
	public ArrayList getTransactionType(String groupId, String agencyId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionType(groupId, agencyId);
	}
	
	public ArrayList getNonKYCUserTxnSumAmount(ArrayList senderData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getNonKYCUserTxnSumAmount(senderData);
	}
	
	public int checkDuplicateTxnRecvExists(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.checkDuplicateTxnRecvExists(reqData);
	}
	
	public int getDeliveredTxnStatusCount(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getDeliveredTxnStatusCount(reqData);
	}
	
	public ArrayList getUserPendingInvoiceList(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getUserPendingInvoiceList(groupId, userId);
	}
	
	public ArrayList getUserPendingInvoiceData(ArrayList usrInvoiceData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getUserPendingInvoiceData(usrInvoiceData);
	}

	public ArrayList getDealData(ArrayList isDealData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getDealData(isDealData);
	}
	
	public ArrayList getDealDetails(String recvcountrycode, String recvcurrencycode, String dealmode, String dealtype, String procpartner,String groupId, String agencyId, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getDealDetails(recvcountrycode,recvcurrencycode, dealmode, dealtype, procpartner,groupId, agencyId);
	}
	
	public ArrayList getAgencyBalanceDetails(ArrayList isAgencyBalData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getAgencyBalanceDetails(isAgencyBalData);
	}
	
	public ArrayList getAgencyPendingTxnDetails(ArrayList isAgencyBalData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getAgencyPendingTxnDetails(isAgencyBalData);
	}
	
	public ArrayList getAgencyDetails(ArrayList isAgencyBalData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getAgencyDetails(isAgencyBalData);
	}
	
	public int modifyStopPaymentTxnStatus(String  refundAmt,String refundFee,String totalRefundAmt,String reasonFor,String rgtn,String groupId,String loginId,String commWaiver,String subStatusCode,String txnStatus, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.modifyStopPaymentTxnStatus(refundAmt, refundFee, totalRefundAmt,  reasonFor, rgtn, groupId, loginId, commWaiver, subStatusCode, txnStatus);
	}
	
	public int modifyTxnStatusForStopPayment(String  refundAmt,String refundFee,String totalRefundAmt,String reasonFor,String rgtn,String groupId,String loginId,String commWaiver,String subStatusCode,String txnStatus, String apiStatus, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.modifyTxnStatusForStopPayment(refundAmt, refundFee, totalRefundAmt,  reasonFor, rgtn, groupId, loginId, commWaiver, subStatusCode, txnStatus, apiStatus);
	}
	
	public int addRefundTxnDetails(ArrayList isTxnData,String rrn,String groupId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.addRefundTxnDetails(isTxnData,rrn,groupId);
	}
	
	public ArrayList getStopPaymentDetails(ArrayList isTxnData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getStopPaymentDetails(isTxnData);
	}
	
	public ArrayList getTLRAgency(String groupId, String TLRUserId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTLRAgency(groupId, TLRUserId);
	}
	
	public ArrayList getTLRAgencyForActiveCheck(String groupId, String TLRUserId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTLRAgencyForActiveCheck(groupId, TLRUserId);
	}
	
	public ArrayList getStatusCodeDtlsCheck(String groupId, String txnRefno, String subStatus, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getStatusCodeDtlsCheck(groupId, txnRefno ,subStatus);
	}
	
	public int updatePaymentStatus(ArrayList tranData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updatePaymentStatus(tranData);
	}
	
	public int updateTransactionPaymentStatus(ArrayList tranData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTransactionPaymentStatus(tranData);
	}
	
	public ArrayList getStaleTransactionDetails(String groupId ,String txnrefNo,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getStaleTransactionDetails(groupId,txnrefNo);
	}
	
	public int modifyStaleTxnStatus(ArrayList txnData,ArrayList txnStatusData,String groupId,String loginId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.modifyStaleTxnStatus(txnData,txnStatusData,groupId,loginId);
	}

	public ArrayList getRefundTxnDetails(String sendGroupId ,String txnRefNo,Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRefundTxnDetails(sendGroupId,txnRefNo);
	}
	
	public HashMap<String,String> getTxnStatementDeductDetails(String strGroupId, ArrayList rgtnList, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnStatementDeductDetails(strGroupId,rgtnList);
	}
	
	public LinkedHashMap<String,String> processRejRefundTxn(ArrayList rejRefData, String strGroupId, HashMap<String,String> rgtnDeductMap, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.processRejRefundTxn(rejRefData,strGroupId,rgtnDeductMap);
	}
	
	public LinkedHashMap<String,String> processRejRefundTxnALN(ArrayList rejRefData, String strGroupId, HashMap<String,String> rgtnDeductMap, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.processRejRefundTxnALN(rejRefData,strGroupId,rgtnDeductMap);
	}
	
	public ArrayList getTxnStatusALN(String strGroupId, String rgtn, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnStatusALN(strGroupId,rgtn);
	}
	
	public boolean isTradeLiscnseSenderDocAvailable( String userId,String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.isTradeLiscnseSenderDocAvailable(userId, groupId);
	}
	
	public String generateRRN(String sendGroupId, String selectedAgencyId,Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.generateRRN(sendGroupId,selectedAgencyId);
	}

	public int updateTxnStatusWithComplianceCheck(ArrayList alData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTxnStatusWithComplianceCheck(alData);
	}
	
	public int updateAmtArrivedInTransactionStatus(ArrayList alData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateAmtArrivedInTransactionStatus(alData);
	}
	
	public ArrayList getTxnKycDtls(String groupId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnKycDtls(groupId,rgtn);
	}
	
	public ArrayList  getAgencyBranchDetails(String groupId, String agencyId, String branchId, Map<String,String> threadAttributes){
		
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getAgencyBranchDetails(groupId,agencyId,branchId);
	}
	
	public ArrayList getAgencyTxnHistoryDetailsList(String groupId, String bookingDateFrom, String bookingDateTo, String agentId, String statusCode, Map<String,String> threadAttributes)
	{
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getAgencyTxnHistoryDetailsList(groupId, bookingDateFrom,bookingDateTo,agentId,statusCode);
	}
	
	public ArrayList getTransactionLookupList(ArrayList txnListData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionLookupList(txnListData);
	}
	
	public ArrayList getAgencyTxnHistoryDetailsList(ArrayList txnListData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getAgencyTxnHistoryDetailsList(txnListData);
	}
	
	public ArrayList getRateSheetList(ArrayList txnListData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRateSheetList(txnListData);
	}
	
	public int addLRSPrevTxnDetails(ArrayList lrsTxnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.addLRSPrevTxnDetails(lrsTxnData);
	}
	
	public int modifyLRSPrevTxnDetails(ArrayList lrsTxnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.modifyLRSPrevTxnDetails(lrsTxnData);
	}
	
    public ArrayList transactionHistory(ArrayList userData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.transactionHistory(userData);
	}
	
	public int deleteLRSPrevTxnDetails(ArrayList lrsTxnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.deleteLRSPrevTxnDetails(lrsTxnData);
	}
	
	public ArrayList lrsTransactionList(ArrayList userData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.lrsTransactionList(userData);
	}
	
	public ArrayList lrsExternalTransactionList(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.lrsExternalTransactionList(groupId, userId);
	}
	
	public ArrayList getLRSTxnDetails(ArrayList lrsData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getLRSTxnDetails(lrsData);
	}
	
	public ArrayList getProcessingPartnerRefNo(ArrayList lrsData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getProcessingPartnerRefNo(lrsData);
	}
	
	public int addLRSTransaction(ArrayList lrsTxnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.addLRSTransaction(lrsTxnData);
	}
	
	
	
	public ArrayList referralExtraDoclists(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.referralExtraDoclists(groupId, userId);
	}
	
	public int modifyReferralExtraDoc(ArrayList lrsTxnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.modifyReferralExtraDoc(lrsTxnData);
	}

	public int updateTransactionId(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTransactionId(txnData);
	}
	
	public ArrayList getRgtnForLuluTransactionId(String rgtn, String groupId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRgtnForLuluTransactionId(rgtn,groupId);
	}
	
	public ArrayList getTransactionDebitAdviceDtls(String groupId, String loginId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionDebitAdviceDtls(groupId,loginId,rgtn);
	}

	public ArrayList<String[]> getRgtnForVIATransactionId(ArrayList txnList,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRgtnForVIATransactionId(txnList);
	}

	public String getViaTxnPromo(ArrayList txnData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getViaTxnPromo(txnData);
	}
	
	public ArrayList getTxnAdditionalDtls(ArrayList txnCorridorData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTxnAdditionalDtls(txnCorridorData);
	}
	
	public ArrayList getEzRemitSessionIdFromRGTN(String groupId, String rgtn, Map<String,String> threadAttributes){
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return transactionQueries.getEzRemitSessionIdFromRGTN(groupId,rgtn);
	}
	
	public ArrayList getEZRMoneyTxnDtls(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getEZRMoneyTxnDtls(groupId,userId,rgtn);
	}
	
	public String getTransactionStatusCode(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTransactionStatusCode(groupId,userId,rgtn);
	}
	
	public String getProcPartnerCatalogMapDetails(String groupId, String procType, String mapType,String existingValue, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getProcPartnerCatalogMapDetails(groupId,procType,mapType,existingValue);
	}
	
   public ArrayList getProcPartnerCatalogMapDetail(String groupId, String procType, String mapType, String existingValue, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getProcPartnerCatalogMapDetail(groupId,procType,mapType,existingValue);
	}

	public int getProcessedTransactionCount(String groupId, String userId, int i, int j,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getProcessedTransactionCount(groupId,userId,i,j);
	}
	
	public ArrayList getEastnetTxnDtls(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getEastnetTxnDtls(groupId,userId,rgtn);
	}
	
	public int insertTxnComplianceDetails(ArrayList txnLimitData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.insertTxnComplianceDetails(txnLimitData);
   	}

	public int insertTransactionWebhookRequest(ArrayList txnLimitData, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.insertTransactionWebhookRequest(txnLimitData);
   	}
	
	public ArrayList findTraceNo(ArrayList traceNoData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.findTraceNo(traceNoData);
	}
	public ArrayList findTraceNoAU(ArrayList traceNoData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.findTraceNoAU(traceNoData);
	}
	public String getTraceNoByRgtn(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getTraceNoByRgtn(rgtn,groupId);
	}
	
	public ArrayList<String[]> expiredCorporateDocument(String userId, String groupId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.expiredCorporateDocument(userId, groupId);
	}

	public int updateTxnStatusRemarks(ArrayList updData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateTxnStatusRemarks(updData);
	}

	public int updateTxnStatusComment(ArrayList updData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateTxnStatusComment(updData);
	}

	public ArrayList getStatusCommentsList(String groupId, String userId,
			Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.getStatusCommentsList(groupId,userId);
	}

	public int updateExpDeliveryDate_tz(ArrayList<String> updData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateExpDeliveryDate_tz(updData);
	}

	public int updateTxnAmount(ArrayList txnData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.updateTxnAmount(txnData);
	}
	
	public ArrayList getSwiftXTxnDtls(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getSwiftXTxnDtls(groupId,userId,rgtn);
	}
	
	public ArrayList getImeTxnDtls(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getImeTxnDtls(groupId,userId,rgtn);
	}
	
   public ArrayList getArpTxnDtls(String groupId, String userId, String rgtn, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getArpTxnDtls(groupId,userId,rgtn);
	}

	public int updateTxnIneterimParam(ArrayList txnData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTxnIneterimParam(txnData);
	}
	
	public ArrayList getReceiveFlowTransactionList(String groupId, String userId, String tfpin, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getReceiveFlowTransactionList(groupId,userId,tfpin);
	}

	public int updateRateConfirmationAmount(ArrayList rateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateRateConfirmationAmount(rateData);
	}

	public ArrayList checkRateDecisionChanges(ArrayList txnData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.checkRateDecisionChanges(txnData);
	}

	public int updateRefundData(ArrayList insData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateRefundData(insData);
	}
	
	public ArrayList getRgtnFromExtTxnId(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.getRgtnFromExtTxnId(rgtn, groupId);
	}
	
	public int updateTransactionStatus(String rgtn, String groupId, String prevStatusCode, String newStatusCode, String updatedBy, String disbRefNo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateTransactionStatus(rgtn, groupId, prevStatusCode, newStatusCode, updatedBy, disbRefNo);
	}
	public ArrayList findTraceNoAUExcludeRgtn(ArrayList checkParams, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.findTraceNoAUExcludeRgtn(checkParams);
	}
	
	public boolean checkUTRRecordExists(String rgtn, String utrPosition, String groupId, Map<String,String> threadAttributes) {
   		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   		return transactionQueries.checkUTRRecordExists(rgtn, utrPosition, groupId);
   	}
	
	public int insertUTRByLocation(ArrayList checkParams, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.insertUTRByLocation(checkParams);
	}
	
	public int updateUTRByLocation(ArrayList checkParams, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return transactionQueries.updateUTRByLocation(checkParams);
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

	        return "TransactionQueriesHandlerBean -- Stateless Session Bean.";
	    }
}
