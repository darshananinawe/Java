/*
 * @(#)TransactionQueriesController.java	11-July-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.naming.Context;
import com.api.remitGuru.component.controller.TransactionQueriesHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;




public class TransactionQueriesController implements WebController {
	
	Context 		ctx  	= null;
	TransactionQueriesHandler	th 		= null;	

	public void doLookUp() {

		if (th == null) {
			
			try {
				//ctx = getContextObject(this);
				//th = (TransactionQueriesHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				th = HandlerBeanConfig.get(TransactionQueriesHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "TransactionQueriesController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public int getTransactionCount(String groupId, String loginId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionCount(groupId,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getDeliveredTxnStatusCount(ArrayList txnCorridorData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getDeliveredTxnStatusCount(txnCorridorData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderLastTxnDetail(ArrayList txnCorridorData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getSenderLastTxnDetail(txnCorridorData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderDefaultTxnDetail(ArrayList txnCorridorData) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getSenderDefaultTxnDetail(txnCorridorData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderLastTxnStatus(ArrayList txnCorridorData) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getSenderLastTxnStatus(txnCorridorData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionDtl(String groupId, String loginId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionDtl(groupId,loginId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getItDelaration(String groupId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getItDelaration(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRecvProcPartnerAgentRate(String groupId,String agencyId,String recvCountryCode,String recvCurrencyCode,String receiveModeCode)throws Throwable  {     

		if (th == null) {
			doLookUp();
		}

		return th.getRecvProcPartnerAgentRate( groupId, agencyId, recvCountryCode, recvCurrencyCode, receiveModeCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public ArrayList getTransactionDetails(String groupId, String loginId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionDetails(groupId,loginId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionList(ArrayList txnListData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionList(txnListData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getMerchantTransactionList(ArrayList txnListData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getMerchantTransactionList(txnListData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionACHDetails(String rgtn, String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionACHDetails(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderTransactionDetails(String groupId, String userId, String loginId, String roleId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getSenderTransactionDetails(groupId,userId,loginId,roleId,sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderTransactionDetails(String groupId, String userId, String loginId, String roleId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getSenderTransactionDetails(groupId,userId,loginId,roleId,sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode,sendModeCode,programCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionDetailsList(String groupId, String loginId, String rgtn, String receiver, String status, String fromDate, String toDate)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionDetailsList(groupId,loginId,rgtn,receiver,status,fromDate,toDate, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionWIREDetails(String rgtn, String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionWIREDetails(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionIBTRDetails(String rgtn, String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionIBTRDetails(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionCIPDetails(String rgtn, String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionCIPDetails(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getDownloadFileId(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getDownloadFileId(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDownloadFilesList(ArrayList fileInfo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getDownloadFilesList(fileInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionStatusHistoryDetails(String rgtn, String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionStatusHistoryDetails(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getIBTRTraceNo(String rgtn, String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getIBTRTraceNo(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCIPTraceNo(String rgtn, String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getCIPTraceNo(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getAUTraceNo(String rgtn, String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getAUTraceNo(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTraceNo(String rgtn, String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTraceNo(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCustomerTraceNo(ArrayList traceData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateCustomerTraceNo(traceData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCustomerCIPTraceNo(ArrayList traceData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateCustomerCIPTraceNo(traceData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCustomerTraceNo(ArrayList traceData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.insertCustomerTraceNo(traceData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAlertTxnData(String groupId, String loginId, int days)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getAlertTxnData(groupId, loginId, days, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnAmtCollectionStatusDetails(String groupId, String rgtn,String status,String dateFrom,String dateTo, String sendCountryCode, String sendCurrencyCode)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnAmtCollectionStatusDetails(groupId, rgtn, status, dateFrom,dateTo, sendCountryCode, sendCurrencyCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
    
    public int updateTxnCollStatus(ArrayList statusData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTxnCollStatus(statusData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
    
    public ArrayList getRiskStatusComments(String rgtn, String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getRiskStatusComments(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
    
    public int updateTxnAmtCollectionStatus(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTxnAmtCollectionStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
    
    public ArrayList getDisbTraceNoHistory(String rgtn, String groupId) throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getDisbTraceNoHistory(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
    
    public ArrayList getTxnAmtArrivedMakerRecords(ArrayList txnInfo)throws Throwable {     

  		if (th == null) {
  			doLookUp();
  		}

  		return th.getTxnAmtArrivedMakerRecords(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
  	}
    
    public ArrayList getTransactionReportDetails(ArrayList  transactionValues)throws Throwable {     

  		if (th == null) {
  			doLookUp();
  		}

  		return th.getTransactionReportDetails(transactionValues, new EJBThreadUtil().getThreadRequestAttributesAsMap());
  	}
    
    public ArrayList getTransactionTechnicalDetails(String sendGroupId, String sendCountryCode,String dateFrom,String dateTo)throws Throwable {     

  		if (th == null) {
  			doLookUp();
  		}

  		return th.getTransactionTechnicalDetails(sendGroupId,sendCountryCode,dateFrom,dateTo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
  	}
    
	public ArrayList getTransactionKycDetail(String groupId, String countryCode ,String dateFrom,String dateTo)throws Throwable {     

  		if (th == null) {
  			doLookUp();
  		}

  		return th.getTransactionKycDetail(groupId,countryCode,dateFrom,dateTo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
  	}
	
	public ArrayList getLendProtectResponseDetails(ArrayList lendProtectInfo)throws Throwable {     

  		if (th == null) {
  			doLookUp();
  		}

  		return th.getLendProtectResponseDetails(lendProtectInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
  	}
	
	public ArrayList getMobileResponseDetails(ArrayList mobileInfo)throws Throwable {     

  		if (th == null) {
  			doLookUp();
  		}

  		return th.getMobileResponseDetails(mobileInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
  	}

	public ArrayList getSmsList(String groupId,String dateFrom,String dateTo,String loginId,String userId,String sendFlag,String mobile,String mobileCountryCode,String selectedEventType) throws Throwable {     

  		if (th == null) {
  			doLookUp();
  		}

  		return th.getSmsList(groupId, dateFrom, dateTo,loginId,userId,sendFlag,mobile,mobileCountryCode,selectedEventType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
  	}

	public String getTxnCountMailContent(String groupId, int dateRange) {
		
		if (th == null) {
  			doLookUp();
  		}

  		return th.getTxnCountMailContent(groupId, dateRange, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
    
	public ArrayList getTxnDetails(String rgtn, String strGroupId){
		
		if (th == null) {
  			doLookUp();
  		}

  		return th.getTxnDetails(rgtn, strGroupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionAltDetails(ArrayList txnDtls){
		
		if (th == null) {
  			doLookUp();
  		}

  		return th.updateTransactionAltDetails(txnDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnSendReceiveDetails(String rgtn, String strGroupId){
		
		if (th == null) {
  			doLookUp();
  		}

  		return th.getTxnSendReceiveDetails(rgtn, strGroupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getRecvAmountInUSD(String groupId, String intermRecvConvRate, String transactionDestinationAmount, String totalSpread){
		
		if (th == null) {
  			doLookUp();
  		}

  		return th.getRecvAmountInUSD(groupId, intermRecvConvRate, transactionDestinationAmount, totalSpread, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public ArrayList getAmtArrivedMTD(String groupId, String sendCountryCode){
		
		if (th == null) {
  			doLookUp();
  		}

  		return th.getAmtArrivedMTD(groupId, sendCountryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTxnAmtCollectionStatusPullDetails(ArrayList txnInfo) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}

  		return th.getTxnAmtCollectionStatusPullDetails(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTxnAmtArrivedPullMakerRecords(ArrayList txnInfo) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}

  		return th.getTxnAmtArrivedPullMakerRecords(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getScheduleRecurringDetails(ArrayList schRecData) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}

  		return th.getScheduleRecurringDetails(schRecData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getFIRCData(ArrayList fircData) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getFIRCData(fircData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnRefNo(String rgtn, String groupId) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getTxnRefNo(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRGTNFromRefNo(String refNo, String groupId) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getRGTNFromRefNo(refNo, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getRGTN(String rgtn, String groupId) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getRGTN(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPayoutCurrencyConfigured(String txnrefno, String groupId) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getPayoutCurrencyConfigured(txnrefno, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnDealDtls(String rgtn, String groupId)throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getTxnDealDtls(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTxnDetails_1(ArrayList txnInfo)throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getTxnDetails_1(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionStatus(ArrayList txnInfo)throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.updateTransactionStatus(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addUpdateTransactionNotes(ArrayList notesData)throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.addUpdateTransactionNotes(notesData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
   	
   	public int updateTransactionNotes(ArrayList notesData)throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.updateTransactionNotes(notesData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
   	
   	public ArrayList getTransactionNotes(ArrayList notesData)throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getTransactionNotes(notesData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
   	
   	public String getFXConversion(ArrayList fxData)throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getFXConversion(fxData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
   	
   	public HashMap getTxnNotesList(String rgtnList, String loginIdList, String groupId)throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getTxnNotesList(rgtnList,loginIdList, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
   	
   	public ArrayList getTransactionNotesHistory(ArrayList notesData)throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getTransactionNotesHistory(notesData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
   	
   	public int updateTxnPurpose(ArrayList lstTransactionUpdateList) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.updateTxnPurpose(lstTransactionUpdateList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   	}
   	
	public ArrayList getSender1stTxn(ArrayList txnCorridorData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.getSender1stTxn(txnCorridorData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   	}

	public ArrayList getCustBankAccDetails(ArrayList custData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.getCustBankAccDetails(custData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   	}

	public boolean isCheckUserLastTxn(String groupId, String userId, String loginId, String CountryCode, String CurrencyCode) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.isCheckUserLastTxn(groupId, userId, loginId, CountryCode, CurrencyCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   	}
	
	public ArrayList getRequestMoneyDetails(String rmId, String groupId) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.getRequestMoneyDetails(rmId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   	}
	
	public int updateUserTransactionStatus(String rgtn, String groupId) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.updateUserTransactionStatus(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   	}
	
	public int updateKotakUserStatus(ArrayList kotakUserData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.updateKotakUserStatus(kotakUserData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   	}
	
	public ArrayList txnRiskScoreData(String groupId, String rgtn) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.txnRiskScoreData(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   	}
	
	public ArrayList getSenderDtls(String groupId,String loginId, String userId) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.getSenderDtls(groupId,loginId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public int insertTransactionLimitDetails(ArrayList txnLimitData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.insertTransactionLimitDetails(txnLimitData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public int addUserOTPDetails(ArrayList otpInfo) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.addUserOTPDetails(otpInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public int addTxnAcceptanceStatus(ArrayList txnStatus) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.addTxnAcceptanceStatus(txnStatus, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public int updateUserOTPDetails(String url, String groupId,String userId,int ulId) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.updateUserOTPDetails(url,groupId,userId,ulId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public int updateTxnDetails(ArrayList formData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.updateTxnDetails(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public String isNickNameExist(ArrayList txnData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.isNickNameExist(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public ArrayList getFERStatusLimit(ArrayList ferLimit) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.getFERStatusLimit(ferLimit, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public ArrayList getRgtnStatus(String rgtn, String groupId) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.getRgtnStatus(rgtn,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public ArrayList getRequestMoneyRecv(String rmId, String groupId) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.getRequestMoneyRecv(rmId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public ArrayList getTransactionStatusLimit(ArrayList txnLimit) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.getTransactionStatusLimit(txnLimit, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public int modifySocialMediaDetails(String status, String rmId, String groupId) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.modifySocialMediaDetails(status,rmId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public int insertTxnAmtCollectionStatus(ArrayList txnData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.insertTxnAmtCollectionStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public ArrayList getSsoFlagDtls(String groupId, String userId, String loginId) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.getSsoFlagDtls(groupId,userId,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   	}
	
	public boolean isACHAccountStatusActive(ArrayList listData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.isACHAccountStatusActive(listData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   	}
	
	public ArrayList getTransactionList(String groupId, String loginId, String rgtn, String userId) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.getTransactionList(groupId,loginId,rgtn,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   	}

	public int updateTransactionCancelStatus(ArrayList txnData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.updateTransactionCancelStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public int updateSenderTransactionDetails(ArrayList txnData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.updateSenderTransactionDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public int updateReceiverTransactionDetails(ArrayList txnData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.updateReceiverTransactionDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public ArrayList gettxnAuthenticationDetails(String groupId, String userId, String rgtn) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.gettxnAuthenticationDetails(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
   	}

	public int updateTxnAcceptanceStatus(String accptStatus, String groupId, String rgtn, String userId) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.updateTxnAcceptanceStatus(accptStatus, groupId, rgtn, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}

	public int updateTxnFGMDtls(ArrayList recordList) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.updateTxnFGMDtls(recordList, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public ArrayList getWeightBasedRate(ArrayList txnData) {
	
		if (th == null) {
  			doLookUp();
  		}
		return th.getWeightBasedRate(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getScheduleTransactionFlag(String groupId) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getScheduleTransactionFlag(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserTxnSumAmount(ArrayList senderData) throws Throwable {
		
		if(th == null) {
			doLookUp();
		}
		
		return th.getUserTxnSumAmount(senderData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkTxnIntiate(ArrayList txnData) throws Throwable {
		
		if(th == null) {
			doLookUp();
		}
		
		return th.checkTxnIntiate(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getStatusCodeDetails(ArrayList txnData) throws Throwable {

		if (th == null) {
			doLookUp();
		}

		return th.getStatusCodeDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTranDisbursementDtl(String groupId, String rgtnList, String statusCodeList) {
		
		if(th == null) {
			doLookUp();
		}
		
		return th.getTranDisbursementDtl(groupId, rgtnList, statusCodeList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public ArrayList getTransactionPurpose(String groupId, String rgtn) {
		
		if(th == null) {
			doLookUp();
		}
		
		return th.getTransactionPurpose(groupId, rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionDetails(ArrayList userData) {
		
		if(th == null) {
			doLookUp();
		}
		
		return th.getTransactionDetails(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionStatusDetails(String groupId, String userId) {
		
		if(th == null) {
			doLookUp();
		}
		
		return th.getTransactionStatusDetails(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPaymentModeList(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getPaymentModeList(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDenomination(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getDenomination(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getPaymentDetails(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getPaymentDetails(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnPayDetails(String groupId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getTxnPayDetails(groupId, rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getStatusFromTxnRefNo(String groupId, String txnRefNo)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getStatusFromTxnRefNo(groupId, txnRefNo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getTransactionUniqueReqChecker(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getTransactionUniqueReqChecker(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransfastTxnDtls(String groupId, String userId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransfastTxnDtls(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransTxnDtls(String groupId, String userId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransTxnDtls(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransTxnDtlsNew(ArrayList reqList)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransTxnDtlsNew(reqList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTfPinFromRGTN(String groupId,String rgtn) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getTfPinFromRGTN(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionDetailsList(ArrayList txnListData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionDetailsList(txnListData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRGTNFromTFPIN(String groupId,String tfpin) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getRGTNFromTFPIN(groupId,tfpin, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getViAmericaTxnDtls(String groupId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getViAmericaTxnDtls(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getViAmericaFeeDtls(String groupId, String loginId, String ccId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getViAmericaFeeDtls(groupId,loginId,ccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getViAmericaSenderDtls(String groupId, String loginId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getViAmericaSenderDtls(groupId,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getViAmericaReceiverDtls(String groupId, String loginId, String nickName)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getViAmericaReceiverDtls(groupId,loginId,nickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getStatusList(String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getStatusList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnSofortStatus(String groupId,String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnSofortStatus(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTransactionType(ArrayList txnData) {
		if (th == null) {
			doLookUp();
		}

		return th.updateTransactionType(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Boolean checkACHReturnDetails(ArrayList achReturnData) {
		if (th == null) {
			doLookUp();
		}

		return th.checkACHReturnDetails(achReturnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTxnStatusForKiaResult(ArrayList txnData) {
		if (th == null) {
			doLookUp();
		}

		return th.updateTxnStatusForKiaResult(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTxnDetails(ArrayList userData) {
		if (th == null) {
			doLookUp();
		}

		return th.getTxnDetails(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTransactionStatusDetails(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.updateTransactionStatusDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public int updateTransactionCancelFromGatewayStatus(ArrayList txnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.updateTransactionCancelFromGatewayStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}


	public ArrayList getSenderKYCKiaFraudResult(String groupId, String userid, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getSenderKYCKiaFraudResult(groupId,userid,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBranchPaymentModeList(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getBranchPaymentModeList(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGmtMessage(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getGmtMessage(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRoutingRuleAgent(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getRoutingRuleAgent(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTerrapayTxnDtls(String groupId, String userId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTerrapayTxnDtls(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getHblTxnDtls(String groupId, String userId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getHblTxnDtls(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getMoneygramTxnDtls(String groupId, String userId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getMoneygramTxnDtls(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUsiMoneyTxnDtls(String groupId, String userId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getUsiMoneyTxnDtls(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getHelloPaisaTxnDtls(String groupId, String userId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getHelloPaisaTxnDtls(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSendValidationDtls(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getSendValidationDtls(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTpQuoteIdFromRGTN(String groupId,String rgtn) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getTpQuoteIdFromRGTN(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getswiftXQuoteIdFromRGTN(String groupId,String rgtn) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		return th.getswiftXQuoteIdFromRGTN(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
   public ArrayList getImeQuoteIdFromRGTN(String groupId,String rgtn) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		return th.getImeQuoteIdFromRGTN(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getMgSessionIdFromRGTN(String groupId,String rgtn) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getMgSessionIdFromRGTN(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUsiMoneySessionIdFromRGTN(String groupId,String rgtn) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getUsiMoneySessionIdFromRGTN(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRgtnfromMgRefNo(String groupId,String rgtn) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getRgtnfromMgRefNo(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupIdFromMGRef(String groupId,String rgtn) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getGroupIdFromMGRef(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnResponseDtls(String groupId, String rgtn) {
		
		if(th == null) {
			doLookUp();
		}
		
		return th.getTxnResponseDtls(groupId, rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnRFXNotificationDtls(String groupId, String userId) {
		
		if(th == null) {
			doLookUp();
		}
		
		return th.getTxnRFXNotificationDtls(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnCollectionNotifDtls(String groupId, String userId) {
		
		if(th == null) {
			doLookUp();
		}
		
		return th.getTxnCollectionNotifDtls(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getRgtnForWiseTransactionId(String rgtn, String groupId) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getRgtnForWiseTransactionId(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRGTNfromUserId(ArrayList txnInfo)throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getRGTNfromUserId(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgentPaymentModeList(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getAgentPaymentModeList(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupPaymentModeList(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getGroupPaymentModeList(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateExtTxnId(ArrayList txnData) {
		if (th == null) {
			doLookUp();
		}

		return th.updateExtTxnId(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionRecvAmount(String rgtn, String groupId, String calRecvAmount, String calRecvAmoountWithoutBackCharges) {
		if (th == null) {
			doLookUp();
		}

		return th.updateTransactionRecvAmount(rgtn, groupId,calRecvAmount, calRecvAmoountWithoutBackCharges, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertInvoiceDetails(ArrayList invoiceData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.insertInvoiceDetails(invoiceData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateInvoiceTxtStatus(ArrayList txnData) {
		if (th == null) {
			doLookUp();
		}

		return th.updateInvoiceTxtStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateInterimConversionD(ArrayList txnData) {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.updateInterimConversionD(txnData,  new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgencyLocatorList(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getAgencyLocatorList(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getSendAmountWithRoundingOption_Denomination(ArrayList alData) {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getSendAmountWithRoundingOption_Denomination(alData,  new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkComplianceTxnFromRGTN(String groupId,String rgtn) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.checkComplianceTxnFromRGTN(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getInvoiceReviewDetail(ArrayList usrInvoiceData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getInvoiceReviewDetail(usrInvoiceData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCompanyRecvReviewDetail(ArrayList usrData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getCompanyRecvReviewDetail(usrData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getTransactionType(String groupId, String agencyId) throws Throwable {
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getTransactionType(groupId,agencyId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getNonKYCUserTxnSumAmount(ArrayList senderData) throws Throwable {
		
		if(th == null) {
			doLookUp();
		}
		
		return th.getNonKYCUserTxnSumAmount(senderData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkDuplicateTxnRecvExists(ArrayList reqData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.checkDuplicateTxnRecvExists(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserPendingInvoiceList(String groupId, String userId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getUserPendingInvoiceList(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserPendingInvoiceData(ArrayList usrInvoiceData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getUserPendingInvoiceData(usrInvoiceData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getDealData(ArrayList isDealData) {

		if (th == null) {
			doLookUp();
		}

		return th.getDealData(isDealData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getDealDetails(String recvcountrycode, String recvcurrencycode, String dealmode, String dealtype,String procpartner ,String groupId, String agencyId) throws Throwable  { 
		if (th == null) {
			doLookUp();
		}
		 
		return th.getDealDetails( recvcountrycode,  recvcurrencycode,  dealmode,dealtype,procpartner, groupId, agencyId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgencyBalanceDetails(ArrayList isAgencyBalData) {

		if (th == null) {
			doLookUp();
		}

		return th.getAgencyBalanceDetails(isAgencyBalData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgencyDetails(ArrayList isAgencyBalData) {

		if (th == null) {
			doLookUp();
		}

		return th.getAgencyDetails(isAgencyBalData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgencyPendingTxnDetails(ArrayList isAgencyBalData) {

		if (th == null) {
			doLookUp();
		}

		return th.getAgencyPendingTxnDetails(isAgencyBalData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updatePaymentStatus(ArrayList txnInfo)throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.updatePaymentStatus(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionPaymentStatus(ArrayList txnInfo)throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.updateTransactionPaymentStatus(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTxnStatusWithComplianceCheck(ArrayList alData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.updateTxnStatusWithComplianceCheck(alData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAmtArrivedInTransactionStatus(ArrayList txnInfo) throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.updateAmtArrivedInTransactionStatus(txnInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnKycDtls(String groupId, String rgtn) {

		if (th == null) {
			doLookUp();
		}

		return  th.getTxnKycDtls(groupId, rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgencyBranchDetails(String groupId, String agencyId, String branchId)throws Throwable {     
	
		if (th == null) {
			doLookUp();
		}
	
		return th.getAgencyBranchDetails(groupId, agencyId, branchId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList agencyTxnHistoryDetails(String groupId, String bookingDateFrom, String bookingDateTo,
			String agentId, String statusCode)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getAgencyTxnHistoryDetailsList(groupId,bookingDateFrom,bookingDateTo, agentId,statusCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionLookupList(ArrayList txnListData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionLookupList(txnListData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgencyTxnHistoryDetailsList(ArrayList txnListData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getAgencyTxnHistoryDetailsList(txnListData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
		public ArrayList getStopPaymentDetails(ArrayList isTxnData) {

		if (th == null) {
			doLookUp();
		}

		return th.getStopPaymentDetails(isTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
		
		public ArrayList getTLRAgency(String groupId, String TLRUserId) {

		if (th == null) {
			doLookUp();
		}

		return th.getTLRAgency(groupId, TLRUserId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
		
		public ArrayList getTLRAgencyForActiveCheck(String groupId, String TLRUserId) {

			if (th == null) {
				doLookUp();
			}

			return th.getTLRAgencyForActiveCheck(groupId, TLRUserId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public ArrayList getStatusCodeDtlsCheck(String groupId, String txnRefno , String subStatus) {

			if (th == null) {
				doLookUp();
			}

			return th.getStatusCodeDtlsCheck(groupId, txnRefno , subStatus , new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
	
	public int modifyStopPaymentTxnStatus(String  refundAmt,String refundFee,String totalRefundAmt,String reasonFor,String rgtn,String groupId,String loginId,String commWaiver,String subStatusCode,String txnStatus) {

		if (th == null) {
			doLookUp();
		}

		return th.modifyStopPaymentTxnStatus(  refundAmt, refundFee, totalRefundAmt, reasonFor, rgtn, groupId, loginId, commWaiver, subStatusCode, txnStatus , new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int modifyTxnStatusForStopPayment(String  refundAmt,String refundFee,String totalRefundAmt,String reasonFor,String rgtn,String groupId,String loginId,String commWaiver,String subStatusCode,String txnStatus, String apiStatus) {

		if (th == null) {
			doLookUp();
		}

		return th.modifyTxnStatusForStopPayment(  refundAmt, refundFee, totalRefundAmt, reasonFor, rgtn, groupId, loginId, commWaiver, subStatusCode, txnStatus, apiStatus , new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
		
	public String getDisbPartRefNo(String groupId,String rgtn) {

		if (th == null) {
			doLookUp();
		}

		return th.getDisbPartRefNo(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}		
	
	public ArrayList processPartnerCancellation(ArrayList refundAPIData,String apiType) {

		if (th == null) {
			doLookUp();
		}

		return th.processPartnerCancellation(refundAPIData,apiType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public int addRefundTxnDetails(ArrayList isTxnData,String rrn,String groupId) {

		if (th == null) {
			doLookUp();
		}

		return th.addRefundTxnDetails(isTxnData,rrn,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getStaleTransactionDetails(String groupId ,String txnrefNo) {

		if (th == null) {
			doLookUp();
		}

		return th.getStaleTransactionDetails(groupId, txnrefNo,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyStaleTxnStatus(ArrayList txnData,ArrayList txnStatusData,String groupId,String loginId) {

		if (th == null) {
			doLookUp();
		}

		return th.modifyStaleTxnStatus(txnData,txnStatusData,groupId,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public HashMap<String,String> getTxnStatementDeductDetails(String strGroupId, ArrayList rgtnList) {

		if (th == null) {
			doLookUp();
		}

		return th.getTxnStatementDeductDetails(strGroupId,rgtnList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public  LinkedHashMap<String,String> processRejRefundTxn(ArrayList rejRefData, String strGroupId, HashMap<String,String> rgtnDeductMap) {

		if (th == null) {
			doLookUp();
		}

		return th.processRejRefundTxn(rejRefData,strGroupId,rgtnDeductMap, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public  LinkedHashMap<String,String> processRejRefundTxnALN(ArrayList rejRefData, String strGroupId, HashMap<String,String> rgtnDeductMap) {

		if (th == null) {
			doLookUp();
		}

		return th.processRejRefundTxnALN(rejRefData,strGroupId,rgtnDeductMap, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public  ArrayList getTxnStatusALN(String strGroupId, String rgtn) {

		if (th == null) {
			doLookUp();
		}

		return th.getTxnStatusALN(strGroupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public String generateRRN(String sendGroupId, String selectedAgencyId) {

		if (th == null) {
			doLookUp();
		}

		return th.generateRRN(sendGroupId,selectedAgencyId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRefundTxnDetails(String sendGroupId ,String txnRefNo) {

		if (th == null) {
			doLookUp();
		}

		return th.getRefundTxnDetails(sendGroupId, txnRefNo,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRateSheetList(ArrayList txnListData)throws Throwable {     
		
		if (th == null) {
			doLookUp();
		}
		
		return th.getRateSheetList(txnListData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addLRSPrevTxnDetails(ArrayList lrsTxnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.addLRSPrevTxnDetails(lrsTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyLRSPrevTxnDetails(ArrayList lrsTxnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.modifyLRSPrevTxnDetails(lrsTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteLRSPrevTxnDetails(ArrayList lrsTxnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.deleteLRSPrevTxnDetails(lrsTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList lrsTransactionList(ArrayList userData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.lrsTransactionList(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList lrsExternalTransactionList(String groupId, String userId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.lrsExternalTransactionList(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLRSTxnDetails(ArrayList lrsData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getLRSTxnDetails(lrsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getProcessingPartnerRefNo(ArrayList lrsData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.getProcessingPartnerRefNo(lrsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addLRSTransaction(ArrayList lrsData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.addLRSTransaction(lrsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList referralExtraDoclists(String groupId, String userId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.referralExtraDoclists(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyReferralExtraDoc(ArrayList lrsTxnData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.modifyReferralExtraDoc(lrsTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTransactionId(ArrayList txnData) {

		if (th == null) {
			doLookUp();
		}
	
		return th.updateTransactionId(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRgtnForLuluTransactionId(String rgtn, String groupId)throws Throwable {
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getRgtnForLuluTransactionId(rgtn,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionDebitAdviceDtls(String groupId, String loginId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionDebitAdviceDtls(groupId,loginId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList<String[]> getRgtnForVIATransactionId(ArrayList txnList) {

		if (th == null) {
			doLookUp();
		}

		return th.getRgtnForVIATransactionId(txnList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getViaTxnPromo(ArrayList txnData) {
		if (th == null) {
			doLookUp();
		}

		return th.getViaTxnPromo(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnAdditionalDtls(ArrayList txnCorridorData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTxnAdditionalDtls(txnCorridorData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getEzRemitSessionIdFromRGTN(String groupId,String rgtn) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getEzRemitSessionIdFromRGTN(groupId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getEZRMoneyTxnDtls(String groupId,String userId, String rgtn) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getEZRMoneyTxnDtls(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertApiRequestIdAndProcPartner(ArrayList invoiceData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.insertApiRequestIdAndProcPartner(invoiceData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getTransactionStatusCode(String groupId, String userId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTransactionStatusCode(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getProcPartnerCatalogMapDetails(String groupId, String procType, String mapType,String existingValue)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getProcPartnerCatalogMapDetails(groupId,procType,mapType,existingValue, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getProcPartnerCatalogMapDetail(String groupId, String procType, String mapType,String existingValue)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getProcPartnerCatalogMapDetail(groupId,procType,mapType,existingValue, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int getProcessedTransactionCount(String groupId, String userId, int i, int j) {
		if (th == null) {
			doLookUp();
		}

		return th.getProcessedTransactionCount(groupId,userId,i,j, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getEastnetTxnDtls(String groupId, String userId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getEastnetTxnDtls(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTxnComplianceDetails(ArrayList txnLimitData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.insertTxnComplianceDetails(txnLimitData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}
	
	public int insertTransactionWebhookRequest(ArrayList txnLimitData) throws Throwable {
   		
   		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.insertTransactionWebhookRequest(txnLimitData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
   	}

	public ArrayList findTraceNo(ArrayList traceNoData) {
		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.findTraceNo(traceNoData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	public ArrayList findTraceNoAU(ArrayList traceNoData) {
		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.findTraceNoAU(traceNoData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	
	public String getTraceNoByRgtn(String rgtn, String groupId)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getTraceNoByRgtn(rgtn,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList<String[]> expiredCorporateDocument(String userId, String groupId) {
		if (th == null) {
  			doLookUp();
  		}
   		
   		return th.expiredCorporateDocument(userId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	
	public boolean isTradeLiscnseSenderDocAvailable(String userId, String groupId) 
	{
		if (th == null) {
			doLookUp();
		}

		return th.isTradeLiscnseSenderDocAvailable(userId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTxnStatusRemarks(ArrayList updData) {
		if (th == null) {
			doLookUp();
		}

		return th.updateTxnStatusRemarks(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTxnStatusComment(ArrayList updData) {
		if (th == null) {
			doLookUp();
		}

		return th.updateTxnStatusComment(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getStatusCommentsList(String groupId, String userId) {
		if (th == null) {
			doLookUp();
		}

		return th.getStatusCommentsList(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateExpDeliveryDate_tz(ArrayList<String> updData) {
		if (th == null) {
			doLookUp();
		}

		return th.updateExpDeliveryDate_tz(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTxnAmount(ArrayList txnData) {
		if (th == null) {
			doLookUp();
		}

		return th.updateTxnAmount(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSwiftXTxnDtls(String groupId, String userId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getSwiftXTxnDtls(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getImeTxnDtls(String groupId, String userId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getImeTxnDtls(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getArpTxnDtls(String groupId, String userId, String rgtn)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getArpTxnDtls(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTxnIneterimParam(ArrayList txnData) {
		if (th == null) {
			doLookUp();
		}

		return th.updateTxnIneterimParam(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiveFlowTransactionList(String groupId, String userId, String tfpin)throws Throwable {     

		if (th == null) {
			doLookUp();
		}

		return th.getReceiveFlowTransactionList(groupId,userId,tfpin, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateRateConfirmationAmount(ArrayList rateData) {
		if (th == null) {
			doLookUp();
		}

		return th.updateRateConfirmationAmount(rateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList checkRateDecisionChanges(ArrayList txnData) 
	{
		if (th == null) {
			doLookUp();
		}

		return th.checkRateDecisionChanges(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateRefundData(ArrayList insData) 
	{
		if (th == null) {
			doLookUp();
		}

		return th.updateRefundData(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRtgnFromExtTxnId(String rgtn, String groupId) throws Throwable{
		
		if (th == null) {
  			doLookUp();
  		}
		
		return th.getRgtnFromExtTxnId(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList transactionHistory(ArrayList userData)throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.transactionHistory(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionStatus(String rgtn, String groupId, String prevStatusCode, String newStatusCode, String updatedBy, String disbRefNO) throws Throwable {     

		if (th == null) {
			doLookUp();
		}
	
		return th.updateTransactionStatus(rgtn, groupId, prevStatusCode, newStatusCode, updatedBy, disbRefNO, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList findTraceNoAUExcludeRgtn(ArrayList checkParams) {
		
		if (th == null) {
			doLookUp();
		}
	
		return th.findTraceNoAUExcludeRgtn(checkParams, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean checkUTRRecordExists(String rgtn, String utrLocation, String groupId) {
		if (th == null) {
			doLookUp();
		}
	
		return th.checkUTRRecordExists(rgtn, utrLocation, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertUTRByLocation(ArrayList checkParams) {
		
		if (th == null) {
			doLookUp();
		}
	
		return th.insertUTRByLocation(checkParams, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateUTRByLocation(ArrayList checkParams) {
	
		if (th == null) {
			doLookUp();
		}

	return th.updateUTRByLocation(checkParams, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

		/**
	     * Used to print the String representation of this object.
	     *
	     */
		public String toString() { 

			return "TransactionQueriesController -- WEB Contoller.";
		}

		
}
