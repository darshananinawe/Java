package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.Map;

public interface EquitasIntegrationsHandler {
	
	public int updateEquitasApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public int updateEquitasCustDetails(ArrayList<String> custReqData, Map<String, String> requestThreadAttributes);
	
	public int updateEquitasStatusApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int updateTxnCloseStatus(ArrayList<String> updData, Map<String, String> requestThreadAttributes);

	public int insertEquitasApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int insertEquitasStatusApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int deleteAccessTokenData(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public int updateAvgMonthlyBalanceData(ArrayList customerData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getTransactionDtl(String groupId, String loginId, String rgtn, Map<String, String> requestThreadAttributes);
	
	public ArrayList getDealTransactionDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getMarketingHoursTime(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public int insertDealId(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getDealStatusRecord(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public int updateDealStatusRecord(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public ArrayList checkEquitasCustomerRegistration(ArrayList<String> selData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getDealCreationTimeStamp(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public int insertHoldMarkingData(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getHoldMarkingData(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public int insertAmlDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public int updateAlmStatusDetails(ArrayList<String> updData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getAmlDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getDealData(ArrayList<String> dealReqData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getUserRecord(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getUserDetailsBene(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getSpotRateDate(ArrayList<String> spotDateReq, Map<String, String> requestThreadAttributes);
	
	public ArrayList getReceiverRecords(ArrayList<String> insData, Map<String, String> requestThreadAttributes);  
	
	public ArrayList getSenderRecords(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getUserDataInfo(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getFrmTransactionRecords(ArrayList<String> selData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getClientApiData(ArrayList<String> selData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getCustomerValidationData(ArrayList<String> insData, Map<String, String> requestThreadAttributes);
	
	public int updatePanDetails(ArrayList<String> updData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getLastLoginTsData(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public ArrayList getEquitasTokenFromDB(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int updateAccessTokenInDB(ArrayList<String> updData, Map<String, String> requestThreadAttributes);

	public int updateTxnCompleteStatus(ArrayList<String> updData, Map<String, String> requestThreadAttributes);

	public ArrayList getOtpAttemptDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int resetOtpAttempt(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public int insertOrUpdateOtpAttempt(ArrayList<String> insData, Map<String, String> requestThreadAttributes);

	public ArrayList getStatusRecordHoldAML(ArrayList<String> insData,Map<String, String> requestThreadAttributes);

	public ArrayList getAmlDetailsByRgtn(ArrayList<String> amlSearchData,Map<String, String> requestThreadAttributes);

	public int updateAlmDetails(ArrayList<String> updData, Map<String, String> requestThreadAttributes);

	public ArrayList getCustomerFetchStatus(ArrayList<String> custData,Map<String, String> requestThreadAttributes);

	public ArrayList getMakerCheckerRecord(String groupId, String custId, String rgtn,Map<String, String> requestThreadAttributes);

	
}
