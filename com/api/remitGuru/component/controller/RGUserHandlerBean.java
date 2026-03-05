/*
 * @(#)RGUserHandlerBean.java	01-Jan-2012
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

import com.api.remitGuru.component.domain.RGUser;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.RGUserDataObj;
import com.api.remitGuru.component.util.UserInfo;

/**
 * This class is a Stateless Session Bean for Country.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 01-Jan-2012
 */

@Stateless
@Remote(RGUserHandler.class)
public class RGUserHandlerBean implements RGUserHandler {

	private  SessionContext sessionContext = null;

	RGUser user = new RGUser();
	
	//---------- Business Methods -----------

    /**
	 * This method provides functionality to 
	 * 
 	 */
	public UserInfo doLogin(String strUser, String strPassword,String mpin, UserInfo userObj, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.doLogin(strUser, strPassword,mpin, userObj);
	}

	public UserInfo doLogin(String strUser, UserInfo userObj, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.doLogin(strUser, userObj);
	}
	
	public UserInfo registerInvalidLogin(String strUser, String strPassword, UserInfo userObj, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.registerInvalidLogin(strUser, strPassword, userObj);
	}
	
	public ArrayList checkPageAccess(String userId, String groupId, String activityId, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkPageAccess(userId, groupId, activityId);
	}
	
	public ArrayList checkPageAccess(String userId, String groupId, String activityId, String roleId, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkPageAccess(userId, groupId, activityId, roleId);
	}
	
	public boolean checkforGroupAdminIPAccess(String groupId, String hostAddress, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkforGroupAdminIPAccess(groupId, hostAddress);
	}
	
	public boolean isUserExists(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.isUserExists(groupId, loginId);
	}
	
	public boolean isUserActive(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.isUserActive(groupId, loginId);
	}
	
	public boolean isUserActiveALN(String groupId, String loginId,String reqType, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.isUserActiveALN(groupId, loginId,reqType);
	}
	
	public boolean isUserExists(String groupId, String userId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.isUserExists(groupId, userId, loginId);
	}
	
	public boolean isUserActive(String groupId, String userId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.isUserActive(groupId, userId, loginId);
	}
	
	public ArrayList getLastLoginDetails(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getLastLoginDetails(groupId, loginId);
	}
	
	public int createUser(RGUserDataObj rgUserDataObj, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.createUser(rgUserDataObj);
	}
	
	public int modifyPassword(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.modifyPassword(formData);
	}
	
	public ArrayList<String[]> getAccessFlagsForSender(String groupId, String userId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAccessFlagsForSender(groupId, userId, loginId);
	}
	public ArrayList<String[]> getAgencyToken(String groupId, String agencyToken, String agencyId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgencyToken(groupId, agencyToken, agencyId);
	}
	public ArrayList<String[]> getAgencyAllowedIPListConf(String groupId, String agencyToken, String agencyId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgencyAllowedIPListConf(groupId, agencyToken, agencyId);
	}
	public ArrayList<String[]> getSenderSSNDetail(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderSSNDetail(groupId, userId);
	}	
	
	public ArrayList getRegistrationCountry(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getRegistrationCountry(groupId, loginId);
	}
	
	public ArrayList getRecvRegistrationCountry(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getRecvRegistrationCountry(groupId, loginId);
	}
	
	public ArrayList getUserDetails(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserDetails(groupId, loginId);
	}
	
	public ArrayList getSenderUserList(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderUserList(groupId, loginId);
	}
	
	public ArrayList getUserSenderDetails(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserSenderDetails(groupId, loginId);
	}
	
	public ArrayList getUserDetailsFromUserId(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserDetailsFromUserId(groupId, userId);
	}
	
	public ArrayList checkExistingSenderDtls(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkExistingSenderDtls(groupId, userId);
	}
	
	public int modifyUser(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.modifyUser(formData);
	}
	
	public int modifyProfile(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.modifyProfile(formData);
	}
	
	public int updateSenderProfile(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderProfile(formData);
	}
	
	public int updateSenderProfileALN(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderProfileALN(formData);
	}
	
	public ArrayList getAgencyUserDtls(String groupId, String agencyUserId, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgencyUserDtls(groupId, agencyUserId);
	}
	
	public ArrayList getAgencyRemitTypeDtls(String groupId, String agencyId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgencyRemitTypeDtls(groupId, agencyId);
	}
	
	public ArrayList getValidAgentDetails(String groupId, String agentId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getValidAgentDetails(groupId, agentId);
	}
	
	public ArrayList checkReprensentativeId(String groupId, String repUserId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkReprensentativeId(groupId, repUserId, userId);
	}
	
	public ArrayList getValidDocumentDetails(String groupId, String docType, String countryCode, String idFor, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getValidDocumentDetails(groupId, docType, countryCode, idFor);
	}
	
	public ArrayList checkIsAnywherePayout(String groupId, String procPartner, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkIsAnywherePayout(groupId, procPartner);
	}
	
	public ArrayList getBankCityState(String groupId, String bankName, String branchName, String bankId, String countryCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getBankCityState(groupId, bankName, branchName, bankId, countryCode);
	}
	
	public ArrayList getRelationshipDtls(String groupId, String relationship, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getRelationshipDtls(groupId, relationship);
	}
	
	public int getSourceOfFundDtls(String groupId, String sourceOfFund, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSourceOfFundDtls(groupId, sourceOfFund);
	}
	
	public int getAgentIdExists(String groupId, String sendCountry,String agentId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgentIdExists(groupId, sendCountry,agentId);
	}
	
	public String getUserId(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserId(groupId, loginId);
	}
	
	public String getUserIdForOneTXN(ArrayList userData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserIdForOneTXN(userData);
	}
	
	public String getSenderDocId(String groupId, String userId, String idType, String idNumber, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderDocId(groupId, userId, idType, idNumber);
	}
	
	public String getLoginId(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getLoginId(groupId, userId);
	}
	
	public String getBatelcoSenderAddressStatus(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getBatelcoSenderAddressStatus(groupId, userId);
	}
	
	public ArrayList getSenderDetails(String groupId, String loginId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderDetails(groupId, loginId, userId);
	}
	
	public ArrayList getSenderDetailsPartner(String groupId, String loginId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderDetailsPartner(groupId, loginId, userId);
	}
	
	public int lockUserAccount(String groupId, String loginId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.lockUserAccount(groupId, loginId, userId);
	}
	
	public boolean isUserLocked(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.isUserLocked(groupId, loginId);
	}
	
	public ArrayList getUserDetailsList(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserDetailsList(groupId, loginId);
	}
	
	public int forgotPassword(ArrayList userInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.forgotPassword(userInfo);
	}
	
	public ArrayList getLoginDetails(String groupId, String enteredLoginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getLoginDetails(groupId,enteredLoginId);
	}
	public ArrayList getLoginDetails(String groupId, String enteredEmailId, String countryCode,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getLoginDetails(groupId,enteredEmailId,countryCode);
	}
	
	public ArrayList getDedupeCheck(String groupId, String mobileNo, String firstName, String lastName, String dob, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getDedupeCheck(groupId, mobileNo, firstName, lastName, dob);
	}
	
	public ArrayList getDedupeCheckWithoutMobileEmail(String groupId, String firstName, String lastName, String dob, String emailId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getDedupeCheckWithoutMobileEmail(groupId, firstName, lastName, dob, emailId);
	}
	
	public ArrayList getCustomerAccountDetails(String strGroupId, String strLoginId,String roleType, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCustomerAccountDetails(strGroupId,strLoginId,roleType);
	}
	
	public int modifygroupActiveRegistration(ArrayList grpActiveInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.modifygroupActiveRegistration(grpActiveInfo);
	}
	
     public ArrayList getQuestionsList(String loginId, String groupId, Map<String,String> threadAttributes){
 		
    	new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getQuestionsList(loginId,groupId);
 	}
	
	public int checkQuestionAnswerExists(String questionNo,String answer, String groupId, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.checkQuestionAnswerExists(questionNo,answer,groupId);
 	}
	
	public ArrayList getAnswerDetails(String loginId, String groupId, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getAnswerDetails(loginId, groupId);
 	}
	
	public ArrayList getQuestionsList(String groupId, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getQuestionsList(groupId);
 	}
	
	public int addQuestionAnswer(ArrayList AnswerInfo, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.addQuestionAnswer(AnswerInfo);
 	}
	
	public int deleteQuestionAnswer(String loginId, String groupId, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.deleteQuestionAnswer(loginId, groupId);
 	}
	
	public int addQuestionAnswerDetails(ArrayList AnswerInfo, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.addQuestionAnswerDetails(AnswerInfo);
 	}
	
	public int addfeedBack(ArrayList feedBackForm, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.addfeedBack(feedBackForm);
 	}

	public boolean isGroupExists(String groupId, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.isGroupExists(groupId);
 	}
	
	public int updateLanguage(String groupId, String loginId, String locale, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.updateLanguage(groupId,loginId,locale);
 	}
	
	public int updateTimeZone(String groupId, String loginId, String timeZoneVal, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.updateTimeZone(groupId,loginId,timeZoneVal);
 	}
	
	public int logoutUser(String ulId, UserInfo userObj, String groupId, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.logoutUser(ulId,userObj,groupId);
 	}
	
	public int logoutUser(String ulId, String groupId, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.logoutUser(ulId, groupId);
 	}
	
	public int updateAppToken(String ulId, String appToken, String groupId, Map<String,String> threadAttributes) {
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.updateAppToken(ulId, appToken, groupId);
 	}
	
	public ArrayList getActiveUserTokenDtls(ArrayList<String> userData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getActiveUserTokenDtls(userData);
	}
	
	public ArrayList getMailData(String groupId, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getMailData(groupId);
 	}
	
	public int updateMailPool(String mailId,String flag, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateMailPool(mailId, flag,groupId);
	}
	
	public int getNoOfFailedLoginAttempts(String groupId, String userId, String loginType,  Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getNoOfFailedLoginAttempts(groupId, userId, loginType);
	}
	
	public ArrayList getSMSData(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSMSData(groupId);
	}

	public ArrayList getSmsProviderDtls(String smsProvider, String smsProviderName, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSmsProviderDtls(smsProvider, smsProviderName,groupId);
	}

	public int updateSmsPool(String response, String smsId,String flag, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSmsPool(response,smsId,flag,groupId);
	}
	
	public ArrayList getIPCountryStateCityZipData(ArrayList ipData, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getIPCountryStateCityZipData(ipData);
 	}
	
	public ArrayList getSenderDocData(ArrayList senderDocDataList, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getSenderDocData(senderDocDataList);
 	}
	
	public ArrayList getReceiverDocData(ArrayList recvDocDataList, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getReceiverDocData(recvDocDataList);
 	}
	
	public int updateDocToInActive(ArrayList docDataList, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.updateDocToInActive(docDataList);
 	}
	
	public int updateRecvIdentifierDtls(ArrayList<String> recvIdetifierData, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.updateRecvIdentifierDtls(recvIdetifierData);
 	}
	
	public String getWalletDtls(String groupId, String walletName,String countryCode, String currencyCode, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getWalletDtls(groupId, walletName, countryCode, currencyCode);
 	}

	public ArrayList checkForIPMismatch(ArrayList ipData, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.checkForIPMismatch(ipData);
 	}
	
	public int tempUpdateRegistrationData(ArrayList regData, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.tempUpdateRegistrationData(regData);
 	}
	
	public int addRegistrationData(ArrayList regData, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.addRegistrationData(regData);
 	}
	
	public int createSmsResponseList(ArrayList smsData, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.createSmsResponseList(smsData);
 	}
	
	public int modifygroupActiveSenderRegistration(ArrayList grpActiveInfo, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.modifygroupActiveSenderRegistration(grpActiveInfo);
 	}
	
	public ArrayList getRepositoryItemsFromFile(String queryName,ArrayList params,ArrayList paramTypes,String groupId, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getRepositoryItemsFromFile(queryName,params,paramTypes,groupId);
 	}
	
	public ArrayList getRepositoryItemsFromFileWithoutHeader(String queryName,ArrayList params,ArrayList paramTypes,String groupId, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getRepositoryItemsFromFileWithoutHeader(queryName,params,paramTypes,groupId);
 	}
	
	public ArrayList getRegistrationReportDetails(ArrayList regDetails, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getRegistrationReportDetails(regDetails);
 	}
	
	public ArrayList getLeadsRegistrationDetails(ArrayList leads, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getLeadsRegistrationDetails(leads);
 	}
	
	public ArrayList getLeadsRegistrationDetailsWithIP(String dateFrom,String dateTo,String lpId,String countrySelected,String regFlag, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getLeadsRegistrationDetailsWithIP(dateFrom, dateTo, lpId, countrySelected, regFlag, groupId);
	}
	
	public int pageFlowTracker(String url,String uri,String sessionId,String previousPgUrl,String QString,String ipAddress, String groupId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.pageFlowTracker(url,uri,sessionId,previousPgUrl,QString,ipAddress,groupId);
	}

	public int addCustomerData(ArrayList custData, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.addCustomerData(custData);
 	}
	
	public int insertFeedback(ArrayList feedBackRes, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.insertFeedback(feedBackRes);
 	}

	public ArrayList getLeadsLpId(String groupId, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getLeadsLpId(groupId);
 	}

	public ArrayList contactUsDetails(String dateFrom, String dateTo, String groupId, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.contactUsDetails(dateFrom,dateTo, groupId);
 	}

	public ArrayList feedbackReportDetails(String dateFrom, String dateTo, String groupId, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.feedbackReportDetails(dateFrom,dateTo, groupId);
 	}

	public int updateRecordSender(ArrayList recordList, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateRecordSender(recordList);
	}

	public ArrayList selectUserDataSender(String selectedGroupId, String selLoginId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.selectUserDataSender(selectedGroupId, selLoginId);
	}

	public int updatePageFlowTracker(String sessionId,String bannerId,String pageId, String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updatePageFlowTracker(sessionId, bannerId, pageId, groupId);

	}
	
	public ArrayList getUserRiskCalculationData(String selectedGroupId, String sendUserId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserRiskCalculationData(selectedGroupId, sendUserId);

	}
	
	public ArrayList getRgtnForRiskCalculate(String userId, String groupId, String loginId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getRgtnForRiskCalculate(userId, groupId, loginId);
		
	}
	
	public ArrayList getTopLoginIds(String groupId, String loginId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getTopLoginIds(groupId, loginId);
	}
	
	public int userAccountActiveInactive(ArrayList userData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.userAccountActiveInactive(userData);
	}
	
	public String resetPassword(ArrayList userInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.resetPassword(userInfo);
	}
	
	public ArrayList getAdminUserDetails(ArrayList roleData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAdminUserDetails(roleData);
	}
	
	public int addDND(ArrayList dndInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addDND(dndInfo);
	}
	
	public ArrayList getDNDDetails(ArrayList dndData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getDNDDetails(dndData);
	}
	
	public int pageFlowTracker(ArrayList pageInfo, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.pageFlowTracker(pageInfo);
	}
	
	public int pageFlowTrackerSecure(ArrayList pageInfo, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.pageFlowTrackerSecure(pageInfo);
	}
	
	public String matchOTP(String groupId, String userOtp, String refId,String refModule, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.matchOTP(groupId, userOtp, refId, refModule);
	}
	

	public int addOTPPool(ArrayList transferReqDtls, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addOTPPool(transferReqDtls);
	}

	public ArrayList getOTPPool(String groupId, String refId, String refModule, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getOTPPool(groupId, refId, refModule);
	}
	
	public int insertCallbackRequest(ArrayList requestData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertCallbackRequest(requestData);
	}
	
	public ArrayList getPageFlowData(String sessionId, String isSecure, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getPageFlowData(sessionId, isSecure, groupId);
	}
	
	public int unlockAccount(ArrayList userInfo, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.unlockAccount(userInfo);
	}
	
	public int modifyPasswordALN(ArrayList requestData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.modifyPasswordALN(requestData);
	}
		
	
	public int updateUserOTPDetailsALN(String groupId, String decUserId, String decUlId, String statusFlag, String queryFlag, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateUserOTPDetailsALN(groupId, decUserId, decUlId, statusFlag, queryFlag);
	}
	
	public int insertFriendForwardDetails(ArrayList referralInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertFriendForwardDetails(referralInfo);
	}
	
	public int updatePersonalDetails(ArrayList personalDetails, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updatePersonalDetails(personalDetails);
	}
	
	public String getTodaysDate(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getTodaysDate(groupId);
	}
	
	public ArrayList getHolidays(String countryCode, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getHolidays(countryCode, groupId);
	}
	
	public ArrayList getHolidayMsgData(String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getHolidayMsgData(groupId);
	}
	
	public ArrayList getSenderCategoryDetail(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderCategoryDetail(groupId, userId);
	}
	
	public String getEncryptPassword(String data,String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getEncryptPassword(data,groupId);
	}
	
	public String randomString(int length, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.randomString(length);
	}

	public String matchUserIDAndDob(String userId, String dob,String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.matchUserIDAndDob(userId,dob,groupId);
	}

	public ArrayList matchEmail(String loginId,String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.matchEmail(loginId,groupId);
	}
	
	public String emailVerficationLink(ArrayList userData, Map<String,String> threadAttributes){		
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.emailVerficationLink(userData);
	}
	
	public String forgotPasswordLink(ArrayList userData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.forgotPasswordLink(userData);
	}
	
	public String verifyEmailLink(ArrayList userData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.verifyEmailLink(userData);
	}
	
	public int changePassword(ArrayList passwordData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.changePassword(passwordData);
	}
	
	public String sendOtp(ArrayList userData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.sendOtp(userData);
	}
	
	public ArrayList verifyOtp(ArrayList userData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.verifyOtp(userData);
	}
	
	public int updateLastAccessTime(ArrayList userData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateLastAccessTime(userData);
	}
	
	public int updateLastAccessTimeAdmin(ArrayList userData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateLastAccessTimeAdmin(userData);
	}
	
	public ArrayList getTokenExpDtls(String groupId, String userId, String appToekn, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getTokenExpDtls(groupId, userId, appToekn);
	}

	public ArrayList getTokenExpDtls(String groupId, String userId, String appToekn, String reqType, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getTokenExpDtls(groupId, userId, appToekn, reqType);
	}
	
	public ArrayList getTokenExpDtlsFromUlId(String groupId, String userId, String ulId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getTokenExpDtlsFromUlId(groupId, userId, ulId);
	}
	
	public boolean matchDBPassword(String groupId, String userId, String loginId, String password,String mpin, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.matchDBPassword(groupId, userId, loginId, password, mpin);
	}
	
	public int updateUserLoginDetails(String groupId, String userId, String loginId, String ulStatus, String ulId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateUserLoginDetails(groupId, userId, loginId, ulStatus, ulId);
	}
		
	public int getDateDiffInMinites(String lastAccessTime,String dbDateTime,String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getDateDiffInMinites(lastAccessTime, dbDateTime, groupId);
	}

	public String checkLoginInstance(String groupId, String userId, String loginId, String password, String ulId, String mpin, UserInfo userObj, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkLoginInstance(groupId, userId, loginId, password, ulId, mpin, userObj);
	}
	
	public int clearPreviousSession(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.clearPreviousSession(groupId, userId);
	}
	public ArrayList getCustomerDetails(ArrayList custDts, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCustomerDetails(custDts);
	}
	public ArrayList getAgencyBranchDtls(ArrayList branchDtls, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgencyBranchDtls(branchDtls);
	}
	
	public ArrayList getUserDetailsFromMobileNoOrEMailId(ArrayList userData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserDetailsFromMobileNoOrEMailId(userData);
	}
	
	public ArrayList getUserOTPDetails(ArrayList uidData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserOTPDetails(uidData);
	}
	
	public int updateUserOTPDetails(String groupId, String decUserId, String decUlId, String statusFlag, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateUserOTPDetails(groupId,decUserId,decUlId,statusFlag);
	}
	
	public ArrayList getUserLoginTechnicalDetails(ArrayList uidData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserLoginTechnicalDetails(uidData);
	}
	
	public int addUserLoginTechnDetails(ArrayList frmData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addUserLoginTechnDetails(frmData);
	}
	
	public int setTokenValue(String groupId, String tokenId, String tokenVal, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.setUserTokenDetails(groupId, tokenId, tokenVal);
	}
	
	public boolean matchTokenVal(String groupId, String tokenId, String tokenVal, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.matchAndRemoveUserTokenDetials(groupId, tokenId, tokenVal);
	}

	public String forgotPasswordOtp(ArrayList userData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.forgotPasswordOtp(userData);
	}
	
	public ArrayList getOtpPoolDetails(ArrayList otpData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getOtpPoolDetails(otpData);
	}
	
	public ArrayList getOtpPoolDetailsVerified(ArrayList otpData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getOtpPoolDetailsVerified(otpData);
	}
	
	public int updateOTPPool(String otpId, String status, String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateOTPPool(otpId,status,groupId);
	}

	public ArrayList getLeadsRegDetails(ArrayList regData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getLeadsRegDetails(regData);
	}
	
	public ArrayList getSenderKYCDetails(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderKYCDetails(groupId, userId);
	}
	
	public ArrayList getWAData(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getWAData(groupId);
	}

	public ArrayList getWAProviderDtls(String waProvider, String waProviderName, String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getWAProviderDtls(waProvider, waProviderName, groupId);
	}

	public int updateWAPool(String response,String waId,String flag, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateWAPool(response, waId, flag, groupId);
	}
	
	public ArrayList getAdminUserDetails(String groupId, String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAdminUserDetails(groupId, userId);
	}
	
	public ArrayList getAdminUserList(String groupId, String isActive, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAdminUserList(groupId, isActive);
	}
	
	public int updateSenderRecordStatus(String groupId, String decUserId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderRecordStatus(groupId, decUserId);
	}
	
	public int updateSenderProfile1(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderProfile1(formData);
	}

	public int updateSenderProfile2(ArrayList formData, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderProfile2(formData);
	}

	public int updateSenderProfile3(ArrayList formData, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderProfile3(formData);
	}
	
	public int updateThroughOneTXN(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateThroughOneTXN(formData);
	}
	
	public int updateSenderLinkDtls(ArrayList senderLinkData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderLinkDtls(senderLinkData);
	}
	
	public int updateUserStatus(String groupId, String decUserId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateUserStatus(groupId, decUserId);
	}
	
	public int editSenderProfile(ArrayList senderData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.editSenderProfile(senderData);
	}
	
	public int updateDeliverySMS(ArrayList smsData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateDeliverySMS(smsData);
	}
	
	public int addFATCADeclaration(ArrayList userData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addFATCADeclaration(userData);
	}
	
	public int updateSenderContactDtls(ArrayList userData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderContactDtls(userData);
	}
	public int updateSenderContactDtlsOEQ(ArrayList userData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderContactDtlsOEQ(userData);
	}
	
	public int updateSenderTouchAndFaceIds(ArrayList senderData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderTouchAndFaceIds(senderData);
	}
	
	public int addRegFireBaseToken(ArrayList userData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addRegFireBaseToken(userData);
	}
	
	public int deregisterFirebaseToken(ArrayList requestData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.deregisterFirebaseToken(requestData);
	}
	
	public int modifyMpin(ArrayList requestData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.modifyMpin(requestData);
	}

	public boolean getMPINUser(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getMPINUser(groupId, userId);
	}
	
	public int updateSenderCustId(String groupId, String userId, String custId, Map<String, String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderCustId(groupId, userId, custId);
	}
	
	public int updateIsMigCustomerFlag(String groupId, String userId, String flag, Map<String, String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateIsMigCustomerFlag(groupId, userId, flag);
	}
	
	public int updateUsiMoneySenderId(String groupId, String usiSenderId, String groupIds,String UserIds, Map<String, String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateUsiMoneySenderId(groupId, usiSenderId, groupIds,UserIds);
	}
	
	public int updateSenderStatus(String groupId, String senderStatus, String groupIds,String UserIds, Map<String, String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderStatus(groupId, senderStatus, groupIds,UserIds);
	}
	
	public ArrayList getCorpAuthsignatoryUser(String groupId, String userId, Map<String, String> threadAttributes){ 
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCorpAuthsignatoryUser(groupId, userId);
	} 
	public ArrayList getRepresentativeUser(String groupId, String userId,String source ,Map<String, String> threadAttributes){ 
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getRepresentativeUser(groupId, userId,source);
	}
	public int insertUserNotifications(ArrayList requestData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertUserNotifications(requestData);
	}
	
	public ArrayList getUserNotificationsData(String groupId, String userId, Map<String, String> threadAttributes) {
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserNotificationsData(groupId, userId);	
	}

	public String getSenderCustId(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderCustId(groupId, userId);
	}
	
	public int insertUserFeedback(ArrayList requestData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertUserFeedback(requestData);
	}
	
	public ArrayList getUserFeedBackFlag(String groupId, String userId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserFeedBackFlag(groupId, userId);	
	}
	
	public int updateSenderDocDtls(ArrayList userData,Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderDocDtls(userData);	
	}
	
	public ArrayList getSenderCIFDetails(String groupId, String userId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderCIFDetails(groupId, userId);	
	}
	
	public ArrayList getLoginIds(String groupId, String loginId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getLoginIds(groupId, loginId);
	}
	
	public ArrayList getReceiverSearch(String groupId, String loginId,String sendCifId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getReceiverSearch(groupId, loginId,sendCifId);
	}
	
	public ArrayList getLoginIdsWithLoyalty(String groupId, String loginId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getLoginIdsWithLoyalty(groupId, loginId);
	}
	
	public ArrayList getLoginIdsWithSpecific(String groupId, String loginId, String searchFor, String agencyId,String userId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getLoginIdsWithSpecific(groupId, loginId, searchFor, agencyId, userId);
	}
	
	public ArrayList getAgentIdForLogin(String groupId, String loginId, String agencyId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgentIdForLogin(groupId, loginId, agencyId);
	}
	
	public void changeRoleIfPrimaryIsDeactivated(String loginId, String groupId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		user.changeRoleIfPrimaryIsDeactivated(loginId, groupId);
	}
	
	public ArrayList getChannelIdList(String groupId, String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return user.getChannelIdList(groupId,keyword);
	}

	public ArrayList validateChannelId(String groupId, String channelId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.validateChannelId(groupId, channelId);
	}
	
	public String checkIfD2DUser(String groupId, String userId, Map<String, String> requestThreadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(requestThreadAttributes);
		return user.checkIfD2DUser(groupId, userId);
	}
	
	public String sendToCIFCreation(String groupId, String userId, Map<String, String> requestThreadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(requestThreadAttributes);
		return user.sendToCIFCreation(groupId, userId);
	}
	
	public String callFircoTrustIntegration(String groupId, String userId, Map<String, String> requestThreadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(requestThreadAttributes);
		return user.callFircoTrustIntegration(groupId, userId);
	}
	
	public String checkD2DUploadedUser(String groupId, String loginId, Map<String, String> requestThreadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(requestThreadAttributes);
		return user.checkD2DUploadedUser(groupId, loginId);
	}
	
	public ArrayList getSenderProfileUpdateDetails(ArrayList senderInfo, Map<String, String> requestThreadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(requestThreadAttributes);
		return user.getSenderProfileUpdateDetails(senderInfo);
	}
	
	public ArrayList getLeadsRegDetailsById(ArrayList leads, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.getLeadsRegDetailsById(leads);
 	}
	

	public int updateLeadsRegDetailsById(ArrayList leads, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.updateLeadsRegDetailsById(leads);
 	}
	
	public ArrayList getSenderKYCDtls(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderKYCDtls(groupId, userId);
	}
	
	public int addConsentDetails(ArrayList senderInfo, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.addConsentDetails(senderInfo);
 	}
	
	public ArrayList checkConsentExist(ArrayList consentValues, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkConsentExist(consentValues);
	}
	
	public int updateConsentDetails(ArrayList senderInfo, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.updateConsentDetails(senderInfo);
 	}
	
	public ArrayList getConsentDetails(ArrayList consentValues, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getConsentDetails(consentValues);
	}
	
	public boolean validateMacAddress(String loginId, String macAddress, String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.validateMacAddress(loginId, macAddress, groupId);
	}

	public String generateNewOtp(Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.generateNewOtp();
	}
	
	public String verifyOtpMfa(ArrayList userData, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.verifyOtpMfa(userData, threadAttributes);
	}
	
	public ArrayList getSchemeCodeDetails(String groupId,String schemeCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSchemeCodeDetails(groupId,schemeCode);
	}
	
	public String getSenderCustIdByLoginId(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderCustIdByLoginId(groupId, loginId);
	}
	
	public int updateSenderKycDetails(ArrayList<String> userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderKycDetails(userData);
	}
	
	public int insertUserFeedback2(ArrayList requestData, Map<String,String> threadAttributes) {
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return user.insertUserFeedback2(requestData);
	}
	
	public int updateUserVerificationDetails(ArrayList kycData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateUserVerificationDetails(kycData);
	}
	
	public ArrayList getMigratedLoginDetails(String groupId, String loginId,Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getMigratedLoginDetails(groupId,loginId);
	}

	public ArrayList getSenderVerificataionKYCDtls(String groupId, String userId, String sendCountry,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderVerificataionKYCDtls(groupId,userId,sendCountry);
	}
	
	public int modifyAltMailId(ArrayList<String> userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.modifyAltMailId(userData);
	}
	
	public ArrayList getRoleId(String groupId, String roleType, String roleName,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getRoleId(groupId,roleType,roleName);
	}
	
	public ArrayList getCorpUserSenderDetails(String groupId, String companyId, String roleName,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCorpUserSenderDetails(groupId,companyId,roleName);
	}
	
	public ArrayList getParentCompany(String groupId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getParentCompany(groupId);
	}
	
	public int updateSenderKycDetailsForKia(ArrayList<String> userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderKycDetailsForKia(userData);
	}
	public int updateSenderKycAutoRating(ArrayList<String> userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderKycAutoRating(userData);
	}
	
	public int updateSenderKycDetailsForFraudCheck(ArrayList<String> userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderKycDetailsForFraudCheck(userData);
	}
	
	public int updateReceiverKycDetailsForFraudCheck(ArrayList<String> recvUserData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateReceiverKycDetailsForFraudCheck(recvUserData);
	}
	
	public ArrayList getParentCompanyDetails(String groupId, String userId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getParentCompanyDetails(groupId, userId);
	}
	
	public int corpUserUpdateStatus(String groupId,String loginId,String userId,String status, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.corpUserUpdateStatus(groupId,loginId,userId,status);
	}
	
	public int editCorpCompanyDetails(ArrayList<String> userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.editCorpCompanyDetails(userData);
	}
	
	public int editCorpUserDetails(ArrayList<String> userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.editCorpUserDetails(userData);
	}
	
	public int editCorpSupportProfileDetails(ArrayList<String> userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.editCorpSupportProfileDetails(userData);
	}
	
	public int modifySenderKycDecisionChecker(ArrayList updData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.modifySenderKycDecisionChecker(updData);
	}
	
	public int  addXrrFXDaemon(ArrayList fxDaemonInfo, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addXrrFXDaemon(fxDaemonInfo);
	}
	
	public int updateSenderMarketingRef(String referralId, String loginId, String groupId, String userId, Map<String, String> threadRequestAttributesAsMap) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadRequestAttributesAsMap);
		return user.updateSenderMarketingRef(referralId,loginId,groupId,userId);
		
	}
	
	public ArrayList getHolidayLists(ArrayList<String> userdata, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getHolidayLists(userdata);
	}
	
	public ArrayList getFraudLoginDetails(ArrayList<String> custData, Map<String,String> threadAttributes){
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getFraudLoginDetails(custData);
	}
	
	public int addPreContactData(ArrayList<String> contactField, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addPreContactData(contactField);
	}
	
	public int addPostContactData(ArrayList<String> contactField, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addPostContactData(contactField);
	}
	
	public ArrayList isSSOUserExists(ArrayList ssoUserData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.isSSOUserExists(ssoUserData);
	}
	
	public int updateSenderSSOCustId(ArrayList ssoUpdData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderSSOCustId(ssoUpdData);
	}

	public ArrayList<String[]> getUserVerificationDetails(String groupId, String sendCountry, String userId, String partner, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserVerificationDetails(groupId,sendCountry,userId,partner);
	}

	public int authenticateAzureAD(String userName, String password, String groupId,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.authenticateAzureAD(userName,password,groupId);
	}
	
	public int updateOccupation(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateOccupation(formData);
	}
	
	public ArrayList getAgentAllowedRecvModes(ArrayList<String> userdata, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgentAllowedRecvModes(userdata);
	}
	
	public ArrayList getAgentBranchShiftTimeDetails(ArrayList<String> userdata, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgentBranchShiftTimeDetails(userdata);
	}
	
	public int insertCompanyDetails(ArrayList userdata, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertCompanyDetails(userdata);
	}
	
	public ArrayList getCompanyData(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCompanyData(groupId, userId);
	}

	
	public int addAccountUsage(ArrayList userdata, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addAccountUsage(userdata);
	}
	
	public int editAuthorizeUserDetails(ArrayList userdata, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.editAuthorizeUserDetails(userdata);
	}
	
	public int editOwnerUserDetails(ArrayList userdata, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.editOwnerUserDetails(userdata);
	}
		
	public int editDirectorDetails(ArrayList userdata, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.editDirectorDetails(userdata);
	}
	
	public int updateSofortData(ArrayList sofortData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSofortData(sofortData);
	}
	
	public String getCompanyId(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCompanyId(groupId, userId);
	}
	
	public boolean isCompanyDetailsExist(String groupId, String enteredLoginId, String companyName, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.isCompanyDetailsExist(groupId,enteredLoginId,companyName);
	}
	
	public ArrayList isCorpSignupDetailsExist(ArrayList corpData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.isCorpSignupDetailsExist(corpData);
	}
	
	public int updateCompanyDirectorDetails(ArrayList dirData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateCompanyDirectorDetails(dirData);
	}
	
	public int updateCompanyDataDetails(ArrayList compData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateCompanyDataDetails(compData);
	}
	
	public ArrayList getUserRoleDetails(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserRoleDetails(groupId, userId);
	}
	
	public ArrayList checkDuplicateUniqueIdentifier(String groupId,String uniqueIdentifierType,String uniqueIdentifierValue, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkDuplicateUniqueIdentifier(groupId,uniqueIdentifierType,uniqueIdentifierValue);
	}
	
	public ArrayList getDirShortRegDetails(String groupId, String userId,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getDirShortRegDetails(groupId,userId);
	}
	
	public boolean checkCaptchaIdentifier(String groupId,String loginId,String verificationToken, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkCaptchaIdentifier(groupId,loginId,verificationToken);
	}
	
	public int addCaptchaIdentifier(String groupId,String loginId,String verificationToken, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addCaptchaIdentifier(groupId,loginId,verificationToken);
	}
	
	public int updateSenderKycDetailsDocUpload(ArrayList userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderKycDetailsDocUpload(userData);
	}
	
	public int updateRIBKycDetails(String groupId,String userId,String ShuftiProStatus,String tuStatus,String tuNextAction, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateRIBKycDetails(groupId,userId,ShuftiProStatus,tuStatus,tuNextAction);
	}
	
	public ArrayList getRfxKycStatus(ArrayList<String> custData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getRfxKycStatus(custData);
	}
	
	public ArrayList checkKYCPendingLimit(String groupId,String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkKYCPendingLimit(groupId,userId);
	}

	public int updateSourceType(String groupId, String userId, String SourceType, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSourceType(groupId,userId,SourceType);
	}
	
	public int modifySenderRiskDecisionHoldQueueChecker(ArrayList updData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.modifySenderRiskDecisionHoldQueueChecker(updData);
	}

	public int modifyUserState(ArrayList userStates, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.modifyUserState(userStates);
	}
	
	public int unlockUserAccount(ArrayList userInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.unlockUserAccount(userInfo);
	}
	
	public int updateSenderDetails(String groupId, String userId, String refCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderDetails(groupId,userId,refCode);
	}
	
	public ArrayList checkForCompromisedTokens(String groupId, String passToken, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkForCompromisedTokens(groupId, passToken);
	}

	public ArrayList getRFXUserData(ArrayList rfxInfo, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getRFXUserData(rfxInfo);
	}

	public boolean isClientRegistered(ArrayList clientTxnData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.isClientRegistered(clientTxnData);
	}

	public int insertRationalFXData(ArrayList rFXList, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertRationalFXData(rFXList);
	}

	public ArrayList getRFXUserKYCData(ArrayList rfxInfo, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getRFXUserKYCData(rfxInfo);
	}

	public ArrayList getClientId(ArrayList txnClientData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getClientId(txnClientData);
	}

	public ArrayList getKYCId(ArrayList txnClientDealData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getKYCId(txnClientDealData);
	}

	public ArrayList getCurrencyCode(ArrayList getCurrencyData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCurrencyCode(getCurrencyData);
	}

	public ArrayList getOccupation(ArrayList occupationData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getOccupation(occupationData);
	}

	public ArrayList getFundsSource(ArrayList fundsSourceData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getFundsSource(fundsSourceData);
	}

	public ArrayList getPurpose(ArrayList purposeData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getPurpose(purposeData);
	}

	public ArrayList getUserDocUploadData(ArrayList txnUploadInfo, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserDocUploadData(txnUploadInfo);
	}

	public boolean checkDocDtls(ArrayList docData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkDocDtls(docData);
	}
	
	public boolean isUserRoleActive(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.isUserRoleActive(groupId, loginId);
	}
	
	public boolean isUserRoleTLRAPI(String groupId, String loginId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.isUserRoleTLRAPI(groupId, loginId);
	}
	
	public int addWireTransferDtls(ArrayList wireData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addWireTransferDtls(wireData);
	}
	
	public ArrayList getWireTransferDtls(ArrayList wireData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getWireTransferDtls(wireData);
	}
	
	public int addWireDtlsJourneyInfo(ArrayList wireData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addWireDtlsJourneyInfo(wireData);
	}
	
	public int insertSSODetails(ArrayList ssoData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertSSODetails(ssoData);
	}
	
	public ArrayList ssoDetailsAU(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.ssoDetailsAU(groupId, userId);
	}
	public int addSOFDtlsDeclaration(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addSOFDtlsDeclaration(reqData);
	}

	public int addDigitalFootprintData(ArrayList userData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addDigitalFootprintData(userData);
	}
	
	public ArrayList getAgentDetails(ArrayList data, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgentDetails(data);
	}
	
	public int updateSenderPrimaryDtls(ArrayList userData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderPrimaryDtls(userData);
	}

	public ArrayList getDuplicatePan(String groupId, String userId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getDuplicatePan(groupId,userId);
	}

	public int addUserMasterActivity(String loginID,String updatedBy,String action,String remark,String groupId,String createdBy, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addUserMasterActivity(loginID, updatedBy, action, remark, groupId, createdBy);
	}

	public int insertUserMasterMaker(ArrayList usrData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertUserMasterMaker(usrData);
	}

	public int insertUserMasterMakerWithSelect(ArrayList usrData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertUserMasterMakerWithSelect(usrData);
	}

	public ArrayList getNTBTrackerDtls(ArrayList userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getNTBTrackerDtls(userData);
	}

	public int insertNTBTrackerDtls(ArrayList userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertNTBTrackerDtls(userData);
	}

	public int updateNTBTrackerDtls(ArrayList userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateNTBTrackerDtls(userData);
	}
	public double getRiskScore(String groupId,String roleId, String category, String categoryType, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getRiskScore(groupId,roleId, category,categoryType);
	}
	public int addCustQrDetails(ArrayList userdata, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addCustQrDetails(userdata);
	}
	
	public ArrayList getGroupOTPConfig(String groupId, String otpType, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getGroupOTPConfig(groupId, otpType);
	}
	
	public ArrayList getPreOTPPoolAttemptsExpiredforEmailId(String groupId, String emailId,String otpType,String userId, int resendOTPCoolingTime,Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getPreOTPPoolAttemptsExpiredforEmailId(groupId,emailId,otpType,userId,resendOTPCoolingTime);
	}
	
	public ArrayList getOTPPoolAttemptsExpired(String groupId, String emailId,String otpType,String userId, int resendOTPCoolingTime,Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getOTPPoolAttemptsExpired(groupId,emailId,otpType,userId,resendOTPCoolingTime);
	}
	
	public ArrayList getPincodeDtls(String groupId, String pincode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getPincodeDtls(groupId, pincode);
	}
	
	public ArrayList getNameTrimmingConfig(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getNameTrimmingConfig(groupId);
	}
	
	public int addRibCustomerNameMatchDtls(ArrayList ribData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addRibCustomerNameMatchDtls(ribData);
	}
	
	public ArrayList getSenderDataLinkDetails(String groupId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getSenderDataLinkDetails(groupId, userId);
	}

	public int updateNameDetails(ArrayList kycData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateNameDetails(kycData);
	}

	public int updateSenderDocDetails(ArrayList docData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSenderDocDetails(docData);
	}
	
	public int updateOTPPoolVerified(String otpId,String groupId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateOTPPoolVerified(otpId,groupId);
	}
	
	public int insertCorpSignUpDocumentData(ArrayList addData, Map<String, String> threadRequestAttributesAsMap) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadRequestAttributesAsMap);
		return user.insertCorpSignUpDocumentData(addData);
	}

	public int insertWaitingListData(ArrayList waitingData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertWaitingListData(waitingData);
	}

	public ArrayList checkCustomerType(ArrayList userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkCustomerType(userData);
	}
	
	//RXM specific methods 
	public int addTokenDetails(ArrayList tokenData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addTokenDetails(tokenData);
	}

	public boolean checkTokenExist(ArrayList tokenVerifyData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkTokenExist(tokenVerifyData);
	}

	public int updateTokenVerifyRes(ArrayList tokenUpdateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateTokenVerifyRes(tokenUpdateData);
	}
	
	public ArrayList getFeedBackQuestionData(String selectedGroupId, String screenType,String rating, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getFeedBackQuestionData(selectedGroupId, screenType,rating);

	}
	
	public int insertFeedbackRequestData(ArrayList feedbackReqData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertFeedbackRequestData(feedbackReqData);
	}
	
	public int updateUserFeedbackQueData(ArrayList feedbackReqData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateUserFeedbackQueData(feedbackReqData);
	}
	
	public ArrayList getUserFeedBackFlag1(String groupId, String userId, String screenType, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserFeedBackFlag1(groupId, userId, screenType);	
	}
	
	public ArrayList getUserFeedbackRatingData(String groupId, String userId, String screenType, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserFeedbackRatingData(groupId, userId, screenType);	
	}
	
	public int insertFeedbackSkipData(ArrayList feedbackReqData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertFeedbackSkipData(feedbackReqData);
	} 
	
	public ArrayList getUserFeedBackSkipData(String groupId, String userId, String screenType, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserFeedBackSkipData(groupId, userId, screenType);	
	}
	public ArrayList getUserSurveySkipData(String groupId, String userId, String screenType, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserSurveySkipData(groupId, userId, screenType);	
	}
	
	public int insertSurveySkipData(ArrayList feedbackReqData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertSurveySkipData(feedbackReqData);
	}
	//RXM specific methods end
	public int updateUserLoginIdDetails(ArrayList updLoginDtls, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateUserLoginIdDetails(updLoginDtls);
	}
	
	public String checkCIFWithLoginExists(String groupId, String loginId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkCIFWithLoginExists(groupId,loginId);
	}
	
	public String getTodayCorrTxnAmount(ArrayList sendData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getTodayCorrTxnAmount(sendData);
	}
	
	public ArrayList getTodayCorrTxnFCYLimit(ArrayList sendData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getTodayCorrTxnFCYLimit(sendData);
	}
	
	public ArrayList getTotalCIPTxnAmt(ArrayList sendData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getTotalCIPTxnAmt(sendData);
	}
	
	public ArrayList checkPanDataAvailable(ArrayList panReqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkPanDataAvailable(panReqData);
	}
	
	public int userNameChangeUpdate(ArrayList<String> formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.userNameChangeUpdate(formData);
	}
	
	public ArrayList getUserActiveDetails(String groupId, String userId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserActiveDetails(groupId,userId);
	}
	
	public int updateSSOKYC(String groupId, String userId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateSSOKYC(groupId,userId);
	}
	
	public int updateUser(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateUser(formData);
	}
	
	public ArrayList getCustomerRiskScoreWeightage(String groupId, String customerType, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCustomerRiskScoreWeightage(groupId,customerType);
	}
	
	public ArrayList checkCntryHighRiskThreshold(String groupId, String countryCode, String identifier, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkCntryHighRiskThreshold(groupId,countryCode,identifier);
	}
	
	public int addRelationshipManagerDetails(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addRelationshipManagerDetails(reqData);
	}

	public int updateAdditionalInfo(ArrayList userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.updateAdditionalInfo(userData);
	}
	
	public int insertBlockAPIAccessALN(ArrayList<String> userData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.insertBlockAPIAccessALN(userData);
	}
	
	public ArrayList checkIsUserActive(String userId, String groupId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.checkIsUserActive(userId,groupId);
	}
	
	public String getConsentStatus(ArrayList reqData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getConsentStatus(reqData);
	}
	
	public int addConsentSubmitDetails(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addConsentSubmitDetails(reqData);
	}
	
	public ArrayList getUserFlags(String userId, String loginId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserFlags(userId,loginId);
	}
	
	public ArrayList getEmpOccBankSelList(String optionLevel,String choiceType, String groupId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getEmpOccBankSelList(optionLevel,choiceType,groupId);
	}
	
	public ArrayList getLastAccessTimeFromToken(String groupId,String userId,String appToken, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getLastAccessTimeFromToken(groupId,userId,appToken);
	}
	
	public ArrayList getUserLockDetailsOEQ(ArrayList otpData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getUserLockDetailsOEQ(otpData);
	}
	
	public ArrayList getReqMoneyCount(String userId, String groupId, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getReqMoneyCount(userId,groupId);
	}
	
	public int addCompanyClient(ArrayList clientReqData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.addCompanyClient(clientReqData);
	}
	
	public ArrayList getCompanyClientList(String userId,String groupId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCompanyClientList(userId,groupId);
	}
	
	public ArrayList getCompanyClientInfo(String userId,String ccId,String groupId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCompanyClientInfo(userId,ccId,groupId);
	}
	
	public int modifyCompanyClient(ArrayList clientReqData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.modifyCompanyClient(clientReqData);
	}
	
	public int deleteCompanyClient(String groupId, String userId, String ccId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return user.deleteCompanyClient(groupId, userId, ccId);
	}
	
	public String getbypassMailId(String groupId, String userId, String flag,
			Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return user.getbypassMailId(groupId, userId, flag);
	}
	
	public ArrayList getReqMoneyCurrencyWiseCount(String userId, String groupId, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getReqMoneyCurrencyWiseCount(userId,groupId);
	}
	
	public ArrayList getCompanyDataDetails(String userId, String groupId, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCompanyDataDetails(userId,groupId);
	}
	
	public String checkFailInLast5Min(String groupId, String userId,String loginType, Map<String,String> threadAttributes){
 		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return user.checkFailInLast5Min(groupId, userId, loginType);
 	}

	public int custSessionDetails(ArrayList reqData,String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.custSessionDetails(reqData,groupId);
	}
	
	public int custSessionEndDetails(ArrayList reqData,String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.custSessionEndDetails(reqData,groupId);
	}
		
	public int custSessionEventDetails(ArrayList reqData,String groupId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.custSessionEventDetails(reqData,groupId);
	}

	public ArrayList getAgentDetails(String groupId, String userId, String loginId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgentDetails(groupId, userId, loginId);
	}

	public String getAgencyIdByAgentId(String groupId, String agentId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgencyIdByAgentId(groupId, agentId);
	}

	public String getAgencyIdByUserID(String groupId, String userId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgencyIdByUserID(groupId, userId);
	}

	public String getCorporateRiskScoreALN(String groupId, String userid, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCorporateRiskScoreALN(groupId, userid);
	}

	public ArrayList getCorpOwnerDetails(String userid, String groupId, String loginId, String companyId, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCorpOwnerDetails(userid, groupId, loginId, companyId);
	}

	public ArrayList getCorpUserFor1tabDetails(String userid, String groupId, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getCorpUserFor1tabDetails(userid, groupId);
	}

	public String getAgencyIdByValue(String groupId, String agencyUniqueValue, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgencyIdByValue(groupId, agencyUniqueValue);
	}

	public ArrayList getAgencyActiveLockFlagByAgentId(String groupId, String agentID, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgencyActiveLockFlagByAgentId(groupId, agentID);
	}

	public String getAgencyBranchCountry(String groupId, String value1, String value2, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgencyBranchCountry(groupId, value1, value2);
	}

	public ArrayList getAgentRecvMode(String groupId, String value1, String value2, String value3, String value4, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getAgentRecvMode(groupId, value1, value2, value3, value4);
	}
	
	public int editWhatsAppTransaction(ArrayList reqData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.editWhatsAppTransaction(reqData);
	}
	
	public int enableWhatsappTxnDetails(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.enableWhatsappTxnDetails(reqData);
	}

	public ArrayList getWhatsAppTransaction(String userId, String groupId, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return user.getWhatsAppTransaction(userId, groupId);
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

        return "RGUserHandlerBean -- Stateless Session Bean.";
    }
}
