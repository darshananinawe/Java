/*
 * @(#)GroupCustomerRiskLimitHandlerBean.java	24-April-2012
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
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.GroupCustomerRiskLimit;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.VerificationDataObj;

/**
 * This class is a Stateless Session Bean for GroupCustomerRiskLimit.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 24-April-2012
 */

@Stateless
@Remote(GroupCustomerRiskLimitHandler.class)
public class GroupCustomerRiskLimitHandlerBean implements GroupCustomerRiskLimitHandler{
	
	private  SessionContext sessionContext = null;

	GroupCustomerRiskLimit groupCustomerRiskLimit = new GroupCustomerRiskLimit();

	public int addGroupCustomerRiskLimitRules(ArrayList groupcontactInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.addGroupCustomerRiskLimitRules(groupcontactInfo);
	}
	
	public ArrayList getCheckerGroupCustRiskLimitRules(String groupId, String origCountry, String origCurrency, String sendMode, String programCode,String loginId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getCheckerGroupCustRiskLimitRules(groupId,origCountry,origCurrency,sendMode, programCode,loginId);
	}
	
	public int modifyGroupCustChecker(ArrayList grpCtryCurrencyInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.modifyGroupCustChecker(grpCtryCurrencyInfo);
	}
	
	public ArrayList getGroupCustomerRiskLimitRules(ArrayList CustRiskData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getGroupCustomerRiskLimitRules(CustRiskData);
	}
	
	public int modifyGroupCustomerRiskLimitRules(ArrayList grpCtryCurrencyInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.modifyGroupCustomerRiskLimitRules(grpCtryCurrencyInfo);
	}
	
	public ArrayList tempCustomerVerificationData(String loginId,String userId,String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.tempCustomerVerificationData(loginId,userId,groupId);
	}
	
	public int deleteTempCustomerVerificationData(String loginId,String userId,String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.deleteTempCustomerVerificationData(loginId,userId,groupId);
	}
	
	public int addCustomerVerificationData(VerificationDataObj verificationDataObj,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.addCustomerVerificationData(verificationDataObj);
	}
	
	public ArrayList getLuluCustomerDocDtls(String groupId,String userId,String luluCustomerId,String docNo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getLuluCustomerDocDtls( groupId, userId, luluCustomerId, docNo);
	}

	public ArrayList getLuluTransactionDetails(String groupId,String userId,String luluTxnId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getLuluTransactionDetails(groupId, userId, luluTxnId);
	}
	
	public ArrayList getVerificationSenderDetails(String senderGroupId,String senderUserId,String senderLoginId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getVerificationSenderDetails(senderGroupId,senderUserId, senderLoginId);
	}
	
	public ArrayList getKycDetails(String groupId,String loginId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getKycDetails(groupId,loginId);
	}
	
	public ArrayList getGroupCustomerRiskLimitRulesDetails(String strGroupId, String strloginId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getGroupCustomerRiskLimitRulesDetails(strGroupId,strloginId);
	}
	
	public int groupCustomerRiskLimitRules(ArrayList grpCtryCurrencyInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.groupCustomerRiskLimitRules(grpCtryCurrencyInfo);
	}
	
	public ArrayList getDataForRiskScore(String rgtn,String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getDataForRiskScore(rgtn,groupId);
	}
	
	public Map getRiskScoreDetails(String rgtn,String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getRiskScoreDetails(rgtn,groupId);
	}
	public ArrayList getLendProtectComments(String rgtn,String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getLendProtectComments(rgtn,groupId);
	}
	public int addLendProtectComments(ArrayList commentsData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.addLendProtectComments(commentsData);
	}
	
	public int addUploadDocumentData(ArrayList addData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.addUploadDocumentData(addData);
	}
	
	public ArrayList getUploadDocumentData(String groupId,String userId,String loginId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getUploadDocumentData(groupId,userId,loginId);
	}
	
	public ArrayList alertLinkData(String strUserId,String strLoginId,String strGroupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.alertLinkData(strUserId,strLoginId,strGroupId);
	}
	
	public int updateUploadDocumentData(ArrayList addData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateUploadDocumentData(addData);
	}
	
	public int addTxnRiskScoreDetails(ArrayList regData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.addTxnRiskScoreDetails(regData);
	}
	
	public ArrayList getTxnRiskScore(String rgtn,String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getTxnRiskScore(rgtn,groupId);
	}
		
	public ArrayList getUserVerificationRequest(String country, String postFlag, String rgtn, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getUserVerificationRequest(country, postFlag, rgtn, groupId);
	}

	public int updateUserVerificationRequestFlag(String requestIds, String country, String postFlag, String toPostFlag, String xmlRequest, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateUserVerificationRequestFlag(requestIds, country, postFlag, toPostFlag, xmlRequest, groupId);
	}

	public ArrayList getServiceProviderDetails(String country, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getServiceProviderDetails(country, groupId);
	}

	public String generateXMLRequest(String[] spDetails, String[] uvDetails,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.generateXMLRequest(spDetails, uvDetails);
	}

	public int storeResponse(String [] uvDetails, String xmlResponse,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.storeResponse(uvDetails, xmlResponse);
	}

	public int readResponse(String [] uvDetails, String xmlResponse, String storeResult,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.readResponse(uvDetails, xmlResponse, storeResult);
	}
	
	public ArrayList getUserVerificationResult(String groupId,String userId, String loginId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getUserVerificationResult(groupId, userId, loginId);
	}
	
	public int addUserverificationRequest(ArrayList data,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.addUserverificationRequest(data);
	}
	
	public String generateXMLRequestCA(String[] spDetails, String[] uvDetails,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.generateXMLRequestCA(spDetails, uvDetails);
	}
	
	public ArrayList getSenderTxnLimitData(ArrayList userLimitData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getSenderTxnLimitData(userLimitData);
	}
	
	public int updateSenderTxnLimitData(ArrayList recordList,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateSenderTxnLimitData(recordList);
	}
	
	public int deleteTxnRiskScoreDetails(String rgtn,String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.deleteTxnRiskScoreDetails(rgtn,groupId);
	}
	
	public ArrayList getTxnRiskScoreDetails(ArrayList riskScoreData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getTxnRiskScoreDetails(riskScoreData);
	}
	
	public ArrayList getNewReceiverCount(String rgtnList, String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getNewReceiverCount(rgtnList, groupId);
	}
	
	public ArrayList getNewTxnCount(String rgtnList, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getNewTxnCount(rgtnList, groupId);
	}

	public int logUploadDocumentData(ArrayList addData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.logUploadDocumentData(addData);
	}
	
	public ArrayList getKYCCallData(String rgtn, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getKYCCallData(rgtn, groupId);
	}
	
	public int addUpdateKYCCallData(ArrayList kycCallData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.addUpdateKYCCallData(kycCallData);
	}
	
	public boolean isCustNewTxn(String groupId, String loginId, String countryCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.isCustNewTxn(groupId, loginId, countryCode);
	}
	
	public ArrayList getLendProtectRGTN(String countryCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getLendProtectRGTN(countryCode, groupId);
	}
	
	public int insertUploadDocumentData(ArrayList uploadData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.insertUploadDocumentData(uploadData);
	}
	
	public ArrayList getKycDocDetails(ArrayList data,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getKycDocDetails(data);
	}
	
	public int deleteRiskDocUploadReq(ArrayList DocUploadData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.deleteRiskDocUploadReq(DocUploadData);
	}
	
	public int addBlackListedDetails(ArrayList blackListedData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.addBlackListedDetails(blackListedData);
	}
	
	public int checkBlackListedDetailsExists(ArrayList blackListedData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.checkBlackListedDetailsExists(blackListedData);
	}
	
	public ArrayList getBlackListData(ArrayList blackListedData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getBlackListData(blackListedData);
	}
	
	public int updateBlackListMaster(ArrayList blackListedData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateBlackListMaster(blackListedData);
	}
	
	public HashMap getRiskScoreValues(String rgtnList, String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getRiskScoreValues(rgtnList, groupId);
	}
	
	public HashMap getRiskScoreValuesLendProtect(String userIdList, String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getRiskScoreValuesLendProtect(userIdList, groupId);
	}
	
	public HashMap getKYCDocUploadStatus(String userIdList, String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getKYCDocUploadStatus(userIdList, groupId);
	}
	
	public ArrayList getTransactionRiskLimits(ArrayList kycData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getTransactionRiskLimits(kycData);
	}
	
	public ArrayList getTxnSenderReceiverDtls(ArrayList blacklistedData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getTxnSenderReceiverDtls(blacklistedData);
	}
	
	public ArrayList getBlackListMatchDtls(ArrayList blacklistedData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getBlackListMatchDtls(blacklistedData);
	}
	
	public int addBlackListMatch(ArrayList blacklistedData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.addBlackListMatch(blacklistedData);
	}
	
	public boolean checkWithBlackListData(String strGroupId, String strRgtn, String loginId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.checkWithBlackListData(strGroupId , strRgtn, loginId);
	}
	
	public ArrayList getBlackListDtls(ArrayList blacklistedData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getBlackListDtls(blacklistedData);
	}
	
	public int checkJumioNetverifyDataExists(String groupId, String userId, String merchantIdScanReference,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.checkJumioNetverifyDataExists(groupId, userId, merchantIdScanReference);
	}

	public int insertNetverifyAuthData(ArrayList jumioNetverifyInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.insertNetverifyAuthData(jumioNetverifyInfo);
	}
	
	public int updateNetVerifyResponse(ArrayList jumioData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateNetVerifyResponse(jumioData);
	}

	public int updateNetVerifyCallBackResponse(ArrayList jumioData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateNetVerifyCallBackResponse(jumioData);
	}
	
	public int updateTUResponse(ArrayList tuData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateTUResponse(tuData);
	}
	
	public int updateExperianResponse(ArrayList experianData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateExperianResponse(experianData);
	}
	
	public int updateUserKYCPreference(ArrayList kycPrefData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateUserKYCPreference(kycPrefData);
	}
	
	public int updateRoyalMailResponse(ArrayList royalMailInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateRoyalMailResponse(royalMailInfo);
	}

	public int updateCanadaPostResponse(ArrayList canadaPostInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateCanadaPostResponse(canadaPostInfo);
	}
	
	public ArrayList getRiskQuestionair(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getRiskQuestionair(groupId);
	}
	
	public int insertUserRiskQueData(ArrayList userRiskQueList,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.insertUserRiskQueData(userRiskQueList);
	}
	
	public int updateUserRiskQuestionair(ArrayList userRiskQueFlag,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateUserRiskQuestionair(userRiskQueFlag);
	}
	
	public int updateUserRiskDecision(ArrayList userRiskQueFlag,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateUserRiskDecision(userRiskQueFlag);
	}
	
	public int insertDocumentData(ArrayList uploadData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.insertDocumentData(uploadData);
	}
	
	public ArrayList getMaxDailyTransactionRiskLimits(ArrayList txnData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getMaxDailyTransactionRiskLimits(txnData);
	}
	
	public int updateFircoResponse(ArrayList fircoData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateFircoResponse(fircoData);
	}
	
	public int addNetVerifyCallBackFileData(ArrayList fileData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.addNetVerifyCallBackFileData(fileData);
	}
	
	public ArrayList getNetVerifyUserId(String groupId,String txnRef,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getNetVerifyUserId(groupId,txnRef);
	}
	
	public ArrayList getShuftiProUserId(String groupId,String reference,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getShuftiProUserId(groupId,reference);
	}
	
	public int addShuftiProCallBackFileData(ArrayList fileData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.addShuftiProCallBackFileData(fileData);
	}
	
	public ArrayList getFircoTrustUserId(String groupId,String trn,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getFircoTrustUserId(groupId,trn);
	}
	
	public ArrayList getFircoTrustUserIdForDaemon(String groupId,String trn,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getFircoTrustUserIdForDaemon(groupId,trn);
	}
	
	public String getFileFromDB(String groupId, String srduId, String filePath,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getFileFromDB(groupId,srduId,filePath);
	}
	
	public String getFileFromDBToBase64(String groupId, String srduId, String filePath,	Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getFileFromDBToBase64(groupId,srduId,filePath);
	}
	public String getFileFromDBToBase64ALN(String groupId, String srduId, String filePath,	Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getFileFromDBToBase64ALN(groupId,srduId,filePath);
	}
	
	
	public String getRecvDocFileFromDBToBase64(String groupId, String rrduId, String filePath,	Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getRecvDocFileFromDBToBase64(groupId,rrduId,filePath);
	}
	
	public ArrayList getUploadDocumentDataDetails(String groupId, String userId, String loginId,String isActive,String typeOfDocument,String userRefIdInfo,Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getUploadDocumentDataDetails(groupId,userId,loginId,isActive,typeOfDocument,userRefIdInfo); 
	}
	
	public ArrayList getUploadDocumentDataDetailsExcludingTypeDoc(String groupId, String userId, String loginId,String isActive,String typeOfDocument,String userRefIdInfo,String typeDocumentToExclude, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getUploadDocumentDataDetailsExcludingTypeDoc(groupId,userId,loginId,isActive,typeOfDocument,userRefIdInfo, typeDocumentToExclude); 
	}
	
	public ArrayList getSenderTxnStatus(ArrayList userData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getSenderTxnStatus(userData);
	}
	
	public ArrayList getRecvUploadDocumentDataDetails(String groupId, String userId, String loginId,String isActive,String recvNickName,Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getRecvUploadDocumentDataDetails(groupId,userId,loginId,isActive,recvNickName);
	}
	
	public ArrayList getRecvUploadDocumentDataDetailsALN(String groupId, String userId, String loginId,String isActive,String recvNickName,Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getRecvUploadDocumentDataDetailsALN(groupId,userId,loginId,isActive,recvNickName);
	}
	
	public ArrayList getDocumentRepositoryList(String groupId, String category, String loginId,Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getDocumentRepositoryList(groupId,category,loginId);
	}
	
	public int updateJumioStatus(ArrayList jumioData, Map<String, String> threadAttributes) {
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateJumioStatus(jumioData);
	}
	
	public int updateExperianStatus(ArrayList experianData,  Map<String, String> threadAttributes) {
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateExperianStatus(experianData);
	}
	
	public int updateVerificationStatus(ArrayList verifyData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateVerificationStatus(verifyData);
	}
	
	public int updateTuStatus(ArrayList tuData,  Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateTuStatus(tuData);
	}
	
	public ArrayList getUploadDocumentDataDetailsByType(String groupId, String userId, String docType, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getUploadDocumentDataDetailsByType(groupId,userId,docType);
	}
	
	public int insertRecvDocumentData(ArrayList uploadData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.insertRecvDocumentData(uploadData);
	}
	
	public ArrayList getRecvUploadDocumentData(String groupId,String userId,String loginId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getRecvUploadDocumentData(groupId,userId,loginId);
	}
	
	public ArrayList getBlackListedDtls(ArrayList blacklistedData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getBlackListedDtls(blacklistedData);
	}
	
	public int insertInvoiceDocumentData(ArrayList uploadData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.insertInvoiceDocumentData(uploadData);
	}
	
	public ArrayList getInvoiceUploadDocumentData(String groupId,String userId,String invoiceId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getInvoiceUploadDocumentData(groupId,userId,invoiceId);
	}
	
	public int updateTxnDocumentData(ArrayList addData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.updateTxnDocumentData(addData);
	}

	public int addSenderKYCAudit(ArrayList userData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.addSenderKYCAudit(userData);
	}
	
	public ArrayList getSenderKYCCount(String groupId,String userId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getSenderKYCCount(groupId,userId);
	}
	
	public ArrayList getHoldMasterDtls(ArrayList holdData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getHoldMasterDtls(holdData);
	}

	public ArrayList getRecoveryMasterDtls(ArrayList recoveryData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getRecoveryMasterDtls(recoveryData);
	}
	
	public ArrayList getDocumentListUserRef(String groupId, String rmId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getDocumentListUserRef(groupId,rmId);
	}
	
	public ArrayList getPreDocumentDataDetails(String groupId , String fileId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return groupCustomerRiskLimit.getPreDocumentDataDetails(groupId,fileId);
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

        return "GroupCustomerRiskLimitHandlerBean -- Stateless Session Bean.";
    }
	
}
