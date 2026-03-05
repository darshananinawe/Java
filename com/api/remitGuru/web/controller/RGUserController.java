/*
 * @(#)RGUserController.java	05-Mar-2012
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


import com.api.remitGuru.component.controller.RGUserHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUserDataObj;
import com.api.remitGuru.component.util.UserInfo;

/**
*  Class Name:			RGUserController

*  Class Description:	This class acts as a <b>Web Controller</b> for User, forwards any request to SessionBean.

*  Methods List:         
*  

    public UserInfo doLogin(String strUser, String strPassword, UserInfo userObj);
	
	public ArrayList checkPageAccess(String userId, String groupId, String activityId);
	
	public ArrayList checkPageAccess(String userId, String groupId, String activityId, String roleId);
	
	public boolean checkforGroupAdminIPAccess(String groupId, String hostAddress);
	
	public boolean isUserExists(String groupId, String loginId);
	
	public ArrayList getLastLoginDetails(String groupId, String loginId);
	
	public int createUser();
	
	public int modifyPassword(ArrayList formData);
	
	public ArrayList<String[]> getAccessFlagsForSender(String groupId, String userId, String loginId);
	
	public ArrayList<String[]> getSenderSSNDetail(String groupId, String userId, String loginId);
	
	public ArrayList getRegistrationCountry(String groupId, String loginId);
	
	public ArrayList getUserDetails(String groupId, String loginId);
	
	public ArrayList getUserDetailsFromUserId(String groupId, String userId);
	
	public int modifyUser(ArrayList formData);
	
	public int modifyProfile(ArrayList formData);
	
	public String getUserId(String groupId, String loginId);
	
	public String getCompanyId(String groupId, String userId);
	
	public boolean isCompanyDetailsExist(String groupId, String enteredLoginId, String companyName);
	
	public int updateCompanyDirectorDetails(ArrayList dirData);
	
	public int updateCompanyDataDetails(ArrayList compData);
	
	public String getLoginId(String groupId, String userId);
	
	public ArrayList getSenderDetails(String groupId, String loginId, String userId);
	
	public int lockUserAccount(String groupId, String loginId);
	
	public boolean isUserLocked(String groupId, String loginId);
	
	public int forgotPassword(ArrayList userInfo);
	
	public ArrayList getLoginDetails(String groupId, String enteredLoginId);
	
	public ArrayList getCustomerAccountDetails(String strGroupId, String strLoginId,String roleType);
	
	public int modifygroupActiveRegistration(ArrayList grpActiveInfo);
	
	public ArrayList getQuestionsList(String loginId, String groupId);
	
	public int checkQuestionAnswerExists(String questionNo,String answer, String strGroupId);
	
	public ArrayList getAnswerDetails(String loginId, String groupId);
	
	public ArrayList getQuestionsList(String groupId);
	
	public int addQuestionAnswer(ArrayList AnswerInfo);
	
	public int deleteQuestionAnswer(String loginId);
	
	public int addQuestionAnswerDetails(ArrayList AnswerInfo);
	
	public int addfeedBack(ArrayList feedBackForm);
	
	public boolean isGroupExists(String groupId);
	
	public int updateLanguage(String groupId, String loginId, String locale);
	
	public int updateTimeZone(String groupId, String loginId, String timeZoneVal);
	
	public int logoutUser(String ulId, UserInfo userObj);
	
	public int logoutUser(String ulId, String groupId);
	
	public int updateAppToken(String ulId, String appToken, String groupId);
	
	public ArrayList getIPCountryStateCityZipData(ArrayList ipData);
	
	public int tempUpdateRegistrationData(ArrayList regData);
	
	public int addRegistrationData(ArrayList regData);
	
	public int createSmsResponseList();
	
	public int modifygroupActiveSenderRegistration(ArrayList grpActiveInfo);
	
	public ArrayList getRepositoryItemsFromFile(String queryName,ArrayList params,ArrayList paramTypes);
	
	public ArrayList getRepositoryItemsFromFileWithoutHeader(String queryName,ArrayList params,ArrayList paramTypes);
	
	public ArrayList getRegistrationReportDetails(ArrayList regDetails);
	
	getLeadsRegistrationDetails(String dateFrom,String dateTo,String lpId,String countrySelected,String regFlag);
	
	getLeadsRegistrationDetailsWithIP(String dateFrom,String dateTo,String lpId,String countrySelected,String regFlag, String groupId);

	public int addCustomerData(ArrayList custData);
	
	public int insertFeedback(ArrayList feedBackRes);

	public ArrayList getLeadsLpId(String groupId);

	public ArrayList contactUsDetails(String dateFrom, String dateTo, String groupId);

	public ArrayList feedbackReportDetails(String dateFrom, String dateTo, String groupId);

	public int updateRecordSender(ArrayList recordList);
	
	public ArrayList selectUserDataSender(String selectedGroupId, String selLoginId);

	public int updatePageFlowTracker(String sessionId,String bannerId,String pageId, String groupId);
	
	public ArrayList getUserRiskCalculationData(String selectedGroupId, String sendUserId);
	
	public ArrayList getRgtnForRiskCalculate(String userId, String groupId, String loginId);
	
	public ArrayList getTopLoginIds(String groupId, String loginId);
	
	public int userAccountActiveInactive(ArrayList userData);

	public String resetPassword(ArrayList userInfo);
	
	public ArrayList getAdminUserDetails(ArrayList roleData);
	
	public int addDND(ArrayList dndInfo);
	
	public ArrayList getDNDDetails(String groupId);
	
	public int pageFlowTracker(ArrayList pageInfo);
	
	public int insertCallbackRequest(ArrayList requestData);
	
	public ArrayList getPageFlowData(String sessionId, String isSecure, String groupId);
	
	public int unlockAccount(ArrayList userInfo);

	public int updatePersonalDetails(ArrayList personalDetails);
	
	public String getTodaysDate(String groupId);
	
	public ArrayList getHolidays(String countryCode, String groupId);
	
	public ArrayList<String[]> getSenderCategoryDetail(String groupId, String userId);
	
	public ArrayList matchEmail(String loginId,String groupId);
	
	public int updateSenderContactDtls(ArrayList userData);
	
	public void changeRoleIfPrimaryIsDeactivated(String loginId, String groupId);
	
	public ArrayList getFraudLoginDetails(String groupId, String loginId);
	
*  Method Description:	

*  List of JSPs associated with this class:	

*  Version:				1.00, 05-Mar-2012

*  Author:				Avenues
*/
public class RGUserController implements WebController {

	Context 		ctx  	= null;
	RGUserHandler   rguh	= null;	
	public UserInfo userObj = new UserInfo();
	
	public RGUserDataObj rgUserDataObj = new RGUserDataObj();

	public void doLookUp() {

		if (rguh == null) {

			try {
				//ctx = getContextObject(this);
				//rguh = (RGUserHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				rguh = HandlerBeanConfig.get(RGUserHandler.class);
			}
			catch(Throwable t) {
				Logger.log("Exception in doLookUp", "RGUserController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality related to the table UserMaster
	 * 
 	 */

	 public UserInfo doLogin(String strUser, String strPassword, String mpin) throws Throwable {     
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.doLogin (strUser, strPassword, mpin, userObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	 }

	 public UserInfo doLogin(String strUser) throws Throwable {     
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.doLogin (strUser, userObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	 }
	 
		public UserInfo registerInvalidLogin(String strUser, String strPassword) throws Throwable {

			if (rguh == null) {
				doLookUp();
			}

			return rguh.registerInvalidLogin(strUser, strPassword, userObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
	 
	 public ArrayList checkPageAccess(String userId, String groupId, String activityId) throws Throwable {
			
		if (rguh == null) {
				doLookUp();
		}
			
		return rguh.checkPageAccess(userId, groupId, activityId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	public ArrayList checkPageAccess(String userId, String groupId, String activityId, String roleId) throws Throwable {
			
		if (rguh == null) {
				doLookUp();
		}
			
		return rguh.checkPageAccess(userId, groupId, activityId, roleId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean checkforGroupAdminIPAccess(String groupId, String hostAddress) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkforGroupAdminIPAccess(groupId, hostAddress, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isUserExists(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.isUserExists(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isUserActive(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.isUserActive(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isUserActiveALN(String groupId, String loginId,String reqType) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.isUserActiveALN(groupId, loginId,reqType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isUserExists(String groupId, String userId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.isUserExists(groupId, userId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isUserActive(String groupId, String userId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.isUserActive(groupId, userId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLastLoginDetails(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getLastLoginDetails(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int createUser() throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.createUser(rgUserDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyPassword(ArrayList formData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.modifyPassword(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList<String[]> getAccessFlagsForSender(String groupId, String userId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getAccessFlagsForSender(groupId, userId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList<String[]> getAgencyToken(String groupId, String agencyToken, String agencyId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getAgencyToken(groupId, agencyToken, agencyId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList<String[]> getAgencyAllowedIPListConf(String groupId, String agencyToken, String agencyId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getAgencyAllowedIPListConf(groupId, agencyToken, agencyId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public ArrayList<String[]> getSenderSSNDetail(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderSSNDetail(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRegistrationCountry(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getRegistrationCountry(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRecvRegistrationCountry(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getRecvRegistrationCountry(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserDetails(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserDetails(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderUserList(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderUserList(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserSenderDetails(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserSenderDetails(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkExistingSenderDtls(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkExistingSenderDtls(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserDetailsFromUserId(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserDetailsFromUserId(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyUser(ArrayList formData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.modifyUser(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyProfile(ArrayList formData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.modifyProfile(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderProfile(ArrayList formData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateSenderProfile(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderProfileALN(ArrayList formData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateSenderProfileALN(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getUserId(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserId(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getUserIdForOneTXN(ArrayList userData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserIdForOneTXN(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgencyUserDtls(String groupId, String agencyUserId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getAgencyUserDtls(groupId, agencyUserId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgencyRemitTypeDtls(String groupId, String agencyId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getAgencyRemitTypeDtls(groupId, agencyId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getValidAgentDetails(String groupId, String agentId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getValidAgentDetails(groupId, agentId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkReprensentativeId(String groupId, String repUserId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkReprensentativeId(groupId, repUserId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getValidDocumentDetails(String groupId, String docType, String countryCode, String idFor) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getValidDocumentDetails(groupId,docType,countryCode,idFor, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkIsAnywherePayout(String groupId, String procPartner) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkIsAnywherePayout(groupId, procPartner, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankCityState(String groupId, String bankName, String branchName,String bankId,String countryCode) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getBankCityState(groupId, bankName, branchName, bankId, countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRelationshipDtls(String groupId, String relationship) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getRelationshipDtls(groupId, relationship, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getSourceOfFundDtls(String groupId, String sourceOfFund) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSourceOfFundDtls(groupId, sourceOfFund, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getAgentIdExists(String groupId, String sendCountry,String agentId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getAgentIdExists(groupId, sendCountry ,agentId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getLoginId(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getLoginId(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getBatelcoSenderAddressStatus(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getBatelcoSenderAddressStatus(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderDetails(String groupId, String loginId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderDetails(groupId, loginId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderDetailsPartner(String groupId, String loginId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderDetailsPartner(groupId, loginId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
   
	public int lockUserAccount(String groupId, String loginId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.lockUserAccount(groupId, loginId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isUserLocked(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.isUserLocked(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserDetailsList(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserDetailsList(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int forgotPassword(ArrayList userInfo)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.forgotPassword(userInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLoginDetails(String groupId, String enteredLoginId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getLoginDetails(groupId,enteredLoginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLoginDetails(String groupId, String enteredEmailId,String countryCode)throws Throwable {
		
		if (rguh == null) {
			doLookUp(); 
		}
		
		return rguh.getLoginDetails(groupId,enteredEmailId,countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCustomerDetails(ArrayList custDts)
	{
		if(rguh==null)
		{
			doLookUp();
		}
		return rguh.getCustomerDetails(custDts , new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgencyBranchDtls(ArrayList branchDtls)
	{
		if(rguh==null)
		{
			doLookUp();
		}
		return rguh.getAgencyBranchDtls(branchDtls , new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
 
	public ArrayList getDedupeCheck(String groupId, String mobileNo, String firstName, String lastName, String dob) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getDedupeCheck(groupId, mobileNo, firstName, lastName, dob, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDedupeCheckWithoutMobileEmail(String groupId, String firstName, String lastName, String dob, String emailId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getDedupeCheckWithoutMobileEmail(groupId, firstName, lastName, dob, emailId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCustomerAccountDetails(String strGroupId, String strLoginId,String roleType)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getCustomerAccountDetails(strGroupId,strLoginId,roleType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifygroupActiveRegistration(ArrayList grpActiveInfo)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.modifygroupActiveRegistration(grpActiveInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getQuestionsList(String loginId, String groupId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getQuestionsList(loginId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkQuestionAnswerExists(String questionNo,String answer, String strGroupId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkQuestionAnswerExists(questionNo,answer, strGroupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAnswerDetails(String loginId, String groupId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getAnswerDetails(loginId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getQuestionsList(String groupId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getQuestionsList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addQuestionAnswer(ArrayList AnswerInfo)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addQuestionAnswer(AnswerInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteQuestionAnswer(String loginId, String groupId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.deleteQuestionAnswer(loginId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addQuestionAnswerDetails(ArrayList AnswerInfo)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addQuestionAnswerDetails(AnswerInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addfeedBack(ArrayList feedBackForm)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addfeedBack(feedBackForm, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isGroupExists(String groupId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.isGroupExists(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateLanguage(String groupId, String loginId, String locale)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateLanguage(groupId,loginId,locale, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTimeZone(String groupId, String loginId, String timeZoneVal)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateTimeZone(groupId,loginId,timeZoneVal, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int logoutUser(String ulId, UserInfo userObj, String groupId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.logoutUser(ulId,userObj,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int logoutUser(String ulId, String groupId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.logoutUser(ulId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAppToken(String ulId, String appToken, String groupId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateAppToken(ulId, appToken, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveUserTokenDtls(ArrayList<String> userData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getActiveUserTokenDtls(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getMailData(String groupId) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getMailData(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateMailPool(String mailId,String flag, String groupId) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateMailPool(mailId,flag,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSMSData(String groupId) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSMSData(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSmsProviderDtls(String smsProvider, String smsProviderName, String groupId) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSmsProviderDtls(smsProvider, smsProviderName,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSmsPool(String response, String smsId,String flag, String groupId) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateSmsPool(response, smsId,flag,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getIPCountryStateCityZipData(ArrayList ipData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getIPCountryStateCityZipData(ipData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkForIPMismatch(ArrayList ipData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkForIPMismatch(ipData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int tempUpdateRegistrationData(ArrayList regData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.tempUpdateRegistrationData(regData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addRegistrationData(ArrayList regData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addRegistrationData(regData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int createSmsResponseList(ArrayList smsData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.createSmsResponseList(smsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifygroupActiveSenderRegistration(ArrayList grpActiveInfo)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.modifygroupActiveSenderRegistration(grpActiveInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRepositoryItemsFromFile(String queryName,ArrayList params,ArrayList paramTypes,String groupId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getRepositoryItemsFromFile(queryName,params,paramTypes,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRepositoryItemsFromFileWithoutHeader(String queryName,ArrayList params,ArrayList paramTypes,String groupId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getRepositoryItemsFromFileWithoutHeader(queryName,params,paramTypes,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRegistrationReportDetails(ArrayList regDetails)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getRegistrationReportDetails(regDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLeadsRegistrationDetails(ArrayList leads) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getLeadsRegistrationDetails(leads, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLeadsRegistrationDetailsWithIP(String dateFrom,String dateTo,String lpId,String countrySelected,String regFlag, String groupId) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getLeadsRegistrationDetailsWithIP(dateFrom, dateTo, lpId, countrySelected, regFlag, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int pageFlowTracker(String url,String uri,String sessionId,String previousPgUrl,String QString,String ipAddress, String groupId) throws Throwable{
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.pageFlowTracker(url,uri,sessionId,previousPgUrl,QString,ipAddress,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int addCustomerData(ArrayList custData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addCustomerData(custData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertFeedback(ArrayList feedBackRes)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.insertFeedback(feedBackRes, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}


	public ArrayList getLeadsLpId(String groupId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getLeadsLpId(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList contactUsDetails(String dateFrom, String dateTo, String groupId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.contactUsDetails(dateFrom,dateTo, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList feedbackReportDetails(String dateFrom, String dateTo, String groupId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.feedbackReportDetails(dateFrom,dateTo, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateRecordSender(ArrayList recordList) throws Throwable {

		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateRecordSender(recordList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList selectUserDataSender(String selectedGroupId, String selLoginId) throws Throwable {

		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.selectUserDataSender(selectedGroupId, selLoginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	

	public int updatePageFlowTracker(String sessionId,String bannerId,String pageId, String groupId) throws Throwable {
	
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updatePageFlowTracker( sessionId, bannerId, pageId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());

	}
	
	public ArrayList getUserRiskCalculationData(String selectedGroupId, String sendUserId) throws Throwable {
	
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserRiskCalculationData( selectedGroupId, sendUserId, new EJBThreadUtil().getThreadRequestAttributesAsMap());

	}
	
	public ArrayList getRgtnForRiskCalculate(String userId, String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getRgtnForRiskCalculate( userId,  groupId,  loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
	}
	
	public ArrayList getTopLoginIds(String groupId, String loginId) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getTopLoginIds(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int userAccountActiveInactive(ArrayList userData) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.userAccountActiveInactive(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String resetPassword(ArrayList userInfo) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.resetPassword(userInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAdminUserDetails(ArrayList roleData) throws Throwable {
	
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getAdminUserDetails(roleData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
		
	public int addDND(ArrayList dndInfo) throws Throwable {
	
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.addDND(dndInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDNDDetails(ArrayList dndData) throws Throwable {
	
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getDNDDetails(dndData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int pageFlowTracker(ArrayList pageInfo) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.pageFlowTracker(pageInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int pageFlowTrackerSecure(ArrayList pageInfo) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.pageFlowTrackerSecure(pageInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String matchOTP(String groupId, String userOtp,String refId, String refModule) {
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.matchOTP(groupId,userOtp,refId,refModule, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int addOTPPool(ArrayList transferReqDtls) {
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.addOTPPool(transferReqDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getOTPPool(String groupId, String refId,String refModule)
	{
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getOTPPool(groupId,refId,refModule, new EJBThreadUtil().getThreadRequestAttributesAsMap());	
	}
	
	public int insertCallbackRequest(ArrayList requestData){
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.insertCallbackRequest(requestData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPageFlowData(String sessionId, String isSecure, String groupId) throws Throwable {
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getPageFlowData(sessionId, isSecure, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyPasswordALN(ArrayList requestData) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.modifyPasswordALN(requestData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int unlockAccount(ArrayList userInfo) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.unlockAccount(userInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	
	public int updateUserOTPDetailsALN(String groupId, String decUserId,String decUlId,String statusFlag,String queryFlag) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.updateUserOTPDetailsALN(groupId ,decUserId , decUlId , statusFlag , queryFlag, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertFriendForwardDetails(ArrayList referralInfo) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.insertFriendForwardDetails(referralInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updatePersonalDetails(ArrayList personalDetails) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.updatePersonalDetails(personalDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getTodaysDate(String groupId) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getTodaysDate(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getHolidays(String countryCode, String groupId) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getHolidays(countryCode, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getHolidayMsgData(String groupId) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getHolidayMsgData(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderCategoryDetail(String groupId, String userId) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderCategoryDetail(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getEncryptPassword(String data, String groupId) {
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getEncryptPassword(data, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String randomString(int length) {
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.randomString(length, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String matchUserIDAndDob(String userId, String dob,String groupId) {
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.matchUserIDAndDob(userId,dob,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList matchEmail(String loginId,String groupId) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.matchEmail(loginId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public String emailVerficationLink(ArrayList userData) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.emailVerficationLink(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String forgotPasswordLink(ArrayList userData) {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.forgotPasswordLink(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String verifyEmailLink(ArrayList userData) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.verifyEmailLink(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int changePassword(ArrayList passwordData) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.changePassword(passwordData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String sendOtp(ArrayList userData) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.sendOtp(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList verifyOtp(ArrayList userData) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.verifyOtp(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateLastAccessTime(ArrayList userData) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateLastAccessTime(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateLastAccessTimeAdmin(ArrayList userData) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateLastAccessTimeAdmin(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTokenExpDtls(String groupId, String userId, String appToekn) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getTokenExpDtls(groupId, userId, appToekn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTokenExpDtls(String groupId, String userId, String appToekn, String reqType) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getTokenExpDtls(groupId, userId, appToekn, reqType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTokenExpDtlsFromUlId(String groupId, String userId, String ulId) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getTokenExpDtlsFromUlId(groupId, userId, ulId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean matchDBPassword(String groupId, String userId, String loginId, String password, String mpin) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.matchDBPassword(groupId,userId,loginId,password, mpin, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateUserLoginDetails(String groupId, String userId, String loginId, String ulStatus, String ulId) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateUserLoginDetails(groupId,userId,loginId,ulStatus, ulId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
		
	public int getDateDiffInMinites(String lastAccessTime,String dbDateTime,String groupId) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.getDateDiffInMinites(lastAccessTime,dbDateTime,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String checkLoginInstance(String groupId, String userId, String loginId, String password, String ulId, String mpin)  throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkLoginInstance(groupId,userId,loginId,password, ulId, mpin, userObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int clearPreviousSession(String groupId, String userId)  throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.clearPreviousSession(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserDetailsFromMobileNoOrEMailId(ArrayList userData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getUserDetailsFromMobileNoOrEMailId(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserOTPDetails(ArrayList uidData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getUserOTPDetails(uidData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateUserOTPDetails(String groupId, String decUserId, String decUlId, String statusFlag) {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateUserOTPDetails(groupId,decUserId,decUlId,statusFlag, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserLoginTechnicalDetails(ArrayList frmData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getUserLoginTechnicalDetails(frmData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addUserLoginTechnDetails(ArrayList frmData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.addUserLoginTechnDetails(frmData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int setTokenValue(String groupId, String tokenId, String tokenVal) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.setTokenValue(groupId, tokenId, tokenVal, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean matchTokenVal(String groupId, String tokenId, String tokenVal) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.matchTokenVal(groupId, tokenId, tokenVal, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String forgotPasswordOtp(ArrayList userData) {

		if (rguh == null) {
			doLookUp();
		}
		return rguh.forgotPasswordOtp(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getOtpPoolDetails(ArrayList otpData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getOtpPoolDetails(otpData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getOtpPoolDetailsVerified(ArrayList otpData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getOtpPoolDetailsVerified(otpData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateOTPPool(String otpId,String status, String groupId) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateOTPPool(otpId,status,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLeadsRegDetails(ArrayList regData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getLeadsRegDetails(regData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderKYCDetails(String groupId, String userId){
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getSenderKYCDetails(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getWAData(String groupId){
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getWAData(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	

	public ArrayList getWAProviderDtls(String waProvider, String waProviderName, String groupId) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getWAProviderDtls(waProvider, waProviderName, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	

	public int updateWAPool(String response,String waId,String flag, String groupId){
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateWAPool(response, waId, flag, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public ArrayList getAdminUserDetails(String groupId, String userId) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getAdminUserDetails(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAdminUserList(String groupId, String isActive) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getAdminUserList(groupId, isActive, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderRecordStatus(String groupId, String decUserId) {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateSenderRecordStatus(groupId, decUserId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderProfile1(ArrayList formData) throws Throwable {
		
			if (rguh == null) {
				doLookUp();
			}
		
			return rguh.updateSenderProfile1(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}

	public int updateSenderProfile2(ArrayList formData) throws Throwable {
	
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateSenderProfile2(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateSenderProfile3(ArrayList formData) throws Throwable {
	
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateSenderProfile3(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateThroughOneTXN(ArrayList formData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateThroughOneTXN(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getNoOfFailedLoginAttempts(String groupId, String userId, String loginType) {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.getNoOfFailedLoginAttempts(groupId,userId,loginType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderLinkDtls(ArrayList senderLinkData){
	
		if (rguh == null) {
		
			doLookUp();
		}

		return rguh.updateSenderLinkDtls(senderLinkData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateUserStatus(String groupId, String decUserId) {
		
		if (rguh == null) {
			
			doLookUp();
		}

		return rguh.updateUserStatus(groupId, decUserId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int editSenderProfile(ArrayList senderData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.editSenderProfile(senderData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDeliverySMS(ArrayList smsData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateDeliverySMS(smsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addFATCADeclaration(ArrayList userData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.addFATCADeclaration(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderContactDtls(ArrayList userData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateSenderContactDtls(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateSenderContactDtlsOEQ(ArrayList userData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateSenderContactDtlsOEQ(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderTouchAndFaceIds(ArrayList senderData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateSenderTouchAndFaceIds(senderData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addRegFireBaseToken(ArrayList userData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.addRegFireBaseToken(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deregisterFirebaseToken(ArrayList requestData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.deregisterFirebaseToken(requestData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyMpin(ArrayList requestData) throws Throwable {
	
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.modifyMpin(requestData,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean getMPINUser(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getMPINUser(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderCustId(String groupId, String userId, String custId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateSenderCustId(groupId, userId, custId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIsMigCustomerFlag(String groupId, String userId, String flag) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateIsMigCustomerFlag(groupId, userId, flag, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateUsiMoneySenderId(String groupId, String usiSenderId, String groupIds,String userIds) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
	return rguh.updateUsiMoneySenderId(groupId, usiSenderId, groupIds,userIds, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderStatus(String groupId, String senderStatus, String groupIds,String userIds) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
	return rguh.updateSenderStatus(groupId, senderStatus, groupIds,userIds, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
 
	public ArrayList getCorpAuthsignatoryUser(String groupId, String userId) throws Throwable {
		
		if (rguh == null) { 
			doLookUp();
		}
		
		return rguh.getCorpAuthsignatoryUser(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	public ArrayList getRepresentativeUser(String groupId, String userId,String source) throws Throwable {
		
		if (rguh == null) { 
			doLookUp();
		}
		
		return rguh.getRepresentativeUser(groupId, userId,source, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertUserNotifications(ArrayList requestData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.insertUserNotifications(requestData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserNotificationsData(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserNotificationsData(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public String getSenderCustId(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderCustId(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public String checkFailInLast5Min(String groupId, String userId,String loginType) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkFailInLast5Min(groupId, userId,loginType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertUserFeedback(ArrayList requestData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.insertUserFeedback(requestData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserFeedBackFlag(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserFeedBackFlag(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderDocDtls(ArrayList userData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateSenderDocDtls(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderCIFDetails(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderCIFDetails(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLoginIds(String groupId, String loginId) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getLoginIds(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverSearch(String groupId, String loginId,String sendCifId) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getReceiverSearch(groupId, loginId,sendCifId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLoginIdsWithLoyalty(String groupId, String loginId) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getLoginIdsWithLoyalty(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLoginIdsWithSpecific(String groupId, String loginId, String searchfor, String agencyId, String userId) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getLoginIdsWithSpecific(groupId, loginId, searchfor, agencyId, userId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgentIdForLogin(String groupId, String loginId, String agencyId) throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getAgentIdForLogin(groupId, loginId, agencyId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public void changeRoleIfPrimaryIsDeactivated(String loginId, String groupId) {
		if (rguh == null) {
			doLookUp();
		}
		
		rguh.changeRoleIfPrimaryIsDeactivated(loginId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getChannelIdList(String groupId, String keyword) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getChannelIdList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList validateChannelId(String groupId, String channelId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.validateChannelId(groupId, channelId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String checkIfD2DUser(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkIfD2DUser(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String sendToCIFCreation(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.sendToCIFCreation(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String callFircoTrustIntegration(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.callFircoTrustIntegration(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String checkD2DUploadedUser(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkD2DUploadedUser(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLeadsRegDetailsById(ArrayList regData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getLeadsRegDetailsById(regData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getSenderProfileUpdateDetails(ArrayList senderInfo) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderProfileUpdateDetails(senderInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
		
	public int updateLeadsRegDetailsById(ArrayList regData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateLeadsRegDetailsById(regData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderKYCDtls(String groupId, String userId){
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getSenderKYCDtls(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addConsentDetails(ArrayList senderInfo) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.addConsentDetails(senderInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkConsentExist(ArrayList consentValues){
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.checkConsentExist(consentValues, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateConsentDetails(ArrayList senderInfo) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateConsentDetails(senderInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getConsentDetails(ArrayList consentValues){
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getConsentDetails(consentValues, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean validateMacAddress(String loginId, String macAddress, String groupId) {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.validateMacAddress(loginId, macAddress, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String generateNewOtp() {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.generateNewOtp(new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String verifyOtpMfa(ArrayList userData) {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.verifyOtpMfa(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSchemeCodeDetails(String groupId,String schemeCode){
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getSchemeCodeDetails(groupId,schemeCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getSenderCustIdByLoginId(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderCustIdByLoginId(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderKycDetails(ArrayList<String> userData) {
	
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateSenderKycDetails(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertUserFeedback2(ArrayList requestData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.insertUserFeedback2(requestData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateUserVerificationDetails(ArrayList kycData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateUserVerificationDetails(kycData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getMigratedLoginDetails(String groupId, String loginId) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getMigratedLoginDetails(groupId,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getSenderVerificataionKYCDtls(String groupId, String userId, String sendCountry) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderVerificataionKYCDtls(groupId,userId,sendCountry, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int modifyAltMailId(ArrayList<String> userData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.modifyAltMailId(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRoleId(String groupId, String roleType, String roleName)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getRoleId(groupId,roleType,roleName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCorpUserSenderDetails(String groupId, String companyId, String roleName) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getCorpUserSenderDetails(groupId, companyId, roleName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getParentCompany(String groupId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getParentCompany(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateSenderKycDetailsForKia(ArrayList<String> userData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateSenderKycDetailsForKia(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateSenderKycAutoRating(ArrayList<String> userData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateSenderKycAutoRating(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	public int updateSenderKycDetailsForFraudCheck(ArrayList<String> userData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateSenderKycDetailsForFraudCheck(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateReceiverKycDetailsForFraudCheck(ArrayList<String> userData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateReceiverKycDetailsForFraudCheck(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getParentCompanyDetails(String groupId,String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getParentCompanyDetails(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int corpUserUpdateStatus(String groupId,String loginId,String userId,String status) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.corpUserUpdateStatus(groupId,loginId,userId,status, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int editCorpCompanyDetails(ArrayList<String> userData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.editCorpCompanyDetails(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int editCorpUserDetails(ArrayList<String> userData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.editCorpUserDetails(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int editCorpSupportProfileDetails(ArrayList<String> userData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.editCorpSupportProfileDetails(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifySenderKycDecisionChecker(ArrayList updData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.modifySenderKycDecisionChecker(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addXrrFXDaemon(ArrayList fxDaemonInfo) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.addXrrFXDaemon(fxDaemonInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderMarketingRef(String referralId, String loginId, String groupId, String userId) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateSenderMarketingRef(referralId,loginId,groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getHolidayLists(ArrayList userdata) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getHolidayLists(userdata, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getFraudLoginDetails(ArrayList custData)throws Throwable {
			
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getFraudLoginDetails(custData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addPreContactData(ArrayList contactField)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addPreContactData(contactField, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addPostContactData(ArrayList contactField)throws Throwable {
			
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addPostContactData(contactField, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList isSSOUserExists(ArrayList ssoUserData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.isSSOUserExists(ssoUserData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateSenderSSOCustId(ArrayList ssoUpdData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateSenderSSOCustId(ssoUpdData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList<String[]> getUserVerificationDetails(String groupId, String sendCountry, String userId, String partner) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserVerificationDetails(groupId,sendCountry,userId,partner, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int authenticateAzureAD(String userName, String password, String groupId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.authenticateAzureAD(userName, password, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateOccupation(ArrayList formData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateOccupation(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgentAllowedRecvModes(ArrayList userdata) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getAgentAllowedRecvModes(userdata, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgentBranchShiftTimeDetails(ArrayList userdata) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getAgentBranchShiftTimeDetails(userdata, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int  insertCompanyDetails(ArrayList userdata) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.insertCompanyDetails(userdata, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCompanyData(String groupId, String userId) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.getCompanyData(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int  addAccountUsage(ArrayList userdata) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.addAccountUsage(userdata, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int  editAuthorizeUserDetails(ArrayList userdata) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.editAuthorizeUserDetails(userdata, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int  editOwnerUserDetails(ArrayList userdata) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.editOwnerUserDetails(userdata, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int  editDirectorDetails(ArrayList userdata) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.editDirectorDetails(userdata, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSofortData(ArrayList sofortData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateSofortData(sofortData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getCompanyId(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getCompanyId(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isCompanyDetailsExist(String groupId, String enteredLoginId, String companyName)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.isCompanyDetailsExist(groupId,enteredLoginId, companyName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList isCorpSignupDetailsExist(ArrayList corpData) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.isCorpSignupDetailsExist(corpData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCompanyDirectorDetails(ArrayList dirData) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.updateCompanyDirectorDetails(dirData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateCompanyDataDetails(ArrayList compData) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.updateCompanyDataDetails(compData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserRoleDetails(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserRoleDetails(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkDuplicateUniqueIdentifier(String groupId,String uniqueIdentifierType,String uniqueIdentifierValue)  {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.checkDuplicateUniqueIdentifier(groupId,uniqueIdentifierType,uniqueIdentifierValue, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDirShortRegDetails(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getDirShortRegDetails(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean checkCaptchaIdentifier(String groupId, String loginId, String verificationToken)  {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.checkCaptchaIdentifier(groupId,loginId,verificationToken, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addCaptchaIdentifier(String groupId, String loginId, String verificationToken)  {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.addCaptchaIdentifier(groupId,loginId,verificationToken, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderKycDetailsDocUpload(ArrayList userData) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.updateSenderKycDetailsDocUpload(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateRIBKycDetails(String groupId,String userId,String ShuftiProStatus,String tuStatus,String tuNextAction) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateRIBKycDetails(groupId, userId,ShuftiProStatus,tuStatus,tuNextAction, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRfxKycStatus(ArrayList custData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getRfxKycStatus(custData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkKYCPendingLimit(String groupId,String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkKYCPendingLimit(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSourceType(String groupId, String userId, String SourceType) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateSourceType(groupId, userId, SourceType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifySenderRiskDecisionHoldQueueChecker(ArrayList updData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.modifySenderRiskDecisionHoldQueueChecker(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyUserState(ArrayList userStates)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.modifyUserState(userStates, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int unlockUserAccount(ArrayList userInfo) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.unlockUserAccount(userInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderDetails(String groupId, String userId, String SourceType) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.updateSenderDetails(groupId, userId, SourceType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkForCompromisedTokens(String groupId, String passToken) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkForCompromisedTokens(groupId, passToken, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getRFXUserData(ArrayList rfxInfo) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getRFXUserData(rfxInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public boolean isClientRegistered(ArrayList clientTxnData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.isClientRegistered(clientTxnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertRationalFXData(ArrayList rFXList) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.insertRationalFXData(rFXList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getRFXUserKYCData(ArrayList rfxInfo) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getRFXUserKYCData(rfxInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getClientId(ArrayList txnClientData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getClientId(txnClientData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getKYCId(ArrayList txnClientDealData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getKYCId(txnClientDealData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getCurrencyCode(ArrayList getCurrencyData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getCurrencyCode(getCurrencyData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getOccupation(ArrayList occupationData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getOccupation(occupationData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getFundsSource(ArrayList fundsSourceData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getFundsSource(fundsSourceData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getPurpose(ArrayList purposeData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getPurpose(purposeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getUserDocUploadData(ArrayList txnUploadInfo) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserDocUploadData(txnUploadInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public boolean checkDocDtls(ArrayList docData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkDocDtls(docData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isUserRoleActive(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.isUserRoleActive(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isUserRoleTLRAPI(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.isUserRoleTLRAPI(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addWireTransferDtls(ArrayList wireData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addWireTransferDtls(wireData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getWireTransferDtls(ArrayList wireData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getWireTransferDtls(wireData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addWireDtlsJourneyInfo(ArrayList wireData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addWireDtlsJourneyInfo(wireData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertSSODetails(ArrayList ssoData) {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.insertSSODetails(ssoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList ssoDetailsAU(String groupId, String userId)  throws Throwable {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.ssoDetailsAU(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addSOFDtlsDeclaration(ArrayList reqData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addSOFDtlsDeclaration(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int addDigitalFootprintData(ArrayList userData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addDigitalFootprintData(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAgentDetails(ArrayList data)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getAgentDetails(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderPrimaryDtls(ArrayList userData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateSenderPrimaryDtls(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getDuplicatePan(String groupId, String userId) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getDuplicatePan(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int addUserMasterActivity(String loginID,String updatedBy,String action,String remark,String groupId,String createdBy) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addUserMasterActivity(loginID, updatedBy, action, remark, groupId, createdBy, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertUserMasterMaker(ArrayList usrData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.insertUserMasterMaker(usrData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertUserMasterMakerWithSelect(ArrayList usrData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.insertUserMasterMakerWithSelect(usrData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getNTBTrackerDtls(ArrayList userData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getNTBTrackerDtls(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertNTBTrackerDtls(ArrayList userData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.insertNTBTrackerDtls(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateNTBTrackerDtls(ArrayList userData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateNTBTrackerDtls(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public double getRiskScore(String groupId,String roleId, String category, String categoryType) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getRiskScore( groupId,roleId,  category,  categoryType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int  addCustQrDetails(ArrayList userdata) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.addCustQrDetails(userdata, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupOTPConfig(String groupId, String otpType) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getGroupOTPConfig(groupId,otpType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPreOTPPoolAttemptsExpiredforEmailId(String groupId, String emailId,String otpType,String userId, int resendOTPCoolingTime) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getPreOTPPoolAttemptsExpiredforEmailId(groupId,emailId,otpType,userId,resendOTPCoolingTime, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getOTPPoolAttemptsExpired(String groupId, String emailId,String otpType,String userId, int resendOTPCoolingTime) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getOTPPoolAttemptsExpired(groupId,emailId,otpType,userId,resendOTPCoolingTime, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPincodeDtls(String groupId, String pincode) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getPincodeDtls(groupId, pincode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getNameTrimmingConfig(String groupId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getNameTrimmingConfig(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int  addRibCustomerNameMatchDtls(ArrayList ribData) throws Throwable {
		
		if(rguh == null) {
			doLookUp();
		}
		
		return rguh.addRibCustomerNameMatchDtls(ribData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderDataLinkDetails(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderDataLinkDetails(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateNameDetails(ArrayList kycData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateNameDetails(kycData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateSenderDocDetails(ArrayList docData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateSenderDocDetails(docData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateOTPPoolVerified(String otpId,String groupId) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateOTPPoolVerified(otpId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertWaitingListData(ArrayList waitingData) {

		if (rguh == null) {
			doLookUp();
		}
		return rguh.insertWaitingListData(waitingData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCorpSignUpDocumentData(ArrayList addData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.insertCorpSignUpDocumentData(addData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList checkCustomerType(ArrayList userData) {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.checkCustomerType(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	//RXM specific methods
	public int addTokenDetails(ArrayList tokenData) {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.addTokenDetails(tokenData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public boolean checkTokenExist(ArrayList tokenVerifyData) {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.checkTokenExist(tokenVerifyData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTokenVerifyRes(ArrayList tokenUpdateData) {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateTokenVerifyRes(tokenUpdateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getSenderDocId(String groupId, String userId, String idType, String idNumber) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderDocId(groupId, userId, idType, idNumber, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getFeedBackQuestionData( String selectedGroupId,String screenType,String rating) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getFeedBackQuestionData( selectedGroupId, screenType, rating, new EJBThreadUtil().getThreadRequestAttributesAsMap());

	}
	
	public int insertFeedbackRequestData(ArrayList feedbackReqData) {

		if (rguh == null) {
			doLookUp();
		}
		return rguh.insertFeedbackRequestData(feedbackReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateUserFeedbackQueData(ArrayList feedbackReqData) {

		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateUserFeedbackQueData(feedbackReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertFeedbackSkipData(ArrayList feedbackReqData) {

		if (rguh == null) {
			doLookUp();
		}
		return rguh.insertFeedbackSkipData(feedbackReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserFeedBackSkipData(String groupId, String userId , String screenType) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserFeedBackSkipData(groupId, userId, screenType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int insertSurveySkipData(ArrayList feedbackReqData) {

		if (rguh == null) {
			doLookUp();
		}
		return rguh.insertSurveySkipData(feedbackReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserSurveySkipData(String groupId, String userId , String screenType) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserSurveySkipData(groupId, userId, screenType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	//RXM specific methods end
	
	public int updateUserLoginIdDetails(ArrayList updLoginDtls) {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateUserLoginIdDetails(updLoginDtls, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String checkCIFWithLoginExists(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkCIFWithLoginExists(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserFeedBackFlag1(String groupId, String userId , String screenType) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserFeedBackFlag1(groupId, userId, screenType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getUserFeedbackRatingData(String groupId, String userId , String screenType) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserFeedbackRatingData(groupId, userId, screenType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getTodayCorrTxnAmount(ArrayList sendData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getTodayCorrTxnAmount(sendData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTodayCorrTxnFCYLimit(ArrayList sendData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getTodayCorrTxnFCYLimit(sendData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderDocData(ArrayList senderDocDataList) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getSenderDocData(senderDocDataList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverDocData(ArrayList recvDocDataList) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getReceiverDocData(recvDocDataList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDocToInActive(ArrayList docDataList) {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateDocToInActive(docDataList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateRecvIdentifierDtls(ArrayList<String> recvIdetifierData) {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.updateRecvIdentifierDtls(recvIdetifierData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getWalletDtls(String groupId, String walletName,String countryCode, String currencyCode) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getWalletDtls(groupId, walletName, countryCode, currencyCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTotalCIPTxnAmt(ArrayList sendData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getTotalCIPTxnAmt(sendData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkPanDataAvailable(ArrayList panReqData) {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.checkPanDataAvailable(panReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int userNameChangeUpdate(ArrayList<String> formData) {
		if (rguh == null) {
			doLookUp();
		}
		return rguh.userNameChangeUpdate(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserActiveDetails(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserActiveDetails(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSSOKYC(String groupId, String userId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateSSOKYC(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateUser(ArrayList formData) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateUser(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCustomerRiskScoreWeightage(String groupId, String customerType) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getCustomerRiskScoreWeightage(groupId, customerType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkCntryHighRiskThreshold(String groupId, String countryCode, String identifier) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkCntryHighRiskThreshold(groupId, countryCode, identifier, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addRelationshipManagerDetails(ArrayList reqData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addRelationshipManagerDetails(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAdditionalInfo(ArrayList userData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.updateAdditionalInfo(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertBlockAPIAccessALN(ArrayList<String> userData) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.insertBlockAPIAccessALN(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	ArrayList checkIsUserActive(String userId, String groupId) {
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.checkIsUserActive(userId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getConsentStatus(ArrayList reqData) throws Throwable {     

		if (rguh == null) {
			doLookUp();
		}
	
		return rguh.getConsentStatus(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addConsentSubmitDetails(ArrayList reqData)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.addConsentSubmitDetails(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserFlags(String groupId, String loginId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getUserFlags(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getEmpOccBankSelList(String optionLevel,String choiceType, String groupId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getEmpOccBankSelList(optionLevel,choiceType, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLastAccessTimeFromToken(String groupId, String userId,String appToken) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getLastAccessTimeFromToken(groupId,userId, appToken, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserLockDetailsOEQ(ArrayList otpData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.getUserLockDetailsOEQ(otpData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReqMoneyCount(String userId, String groupId) throws Throwable {
			
			if (rguh == null) {
				doLookUp();
			}
			
			return rguh.getReqMoneyCount(userId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addCompanyClient(ArrayList clientReqData) {

		if (rguh == null) {
			doLookUp();
		}
		return rguh.addCompanyClient(clientReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCompanyClientList(String userId,String groupId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getCompanyClientList(userId,groupId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getCompanyClientInfo(String userId, String ccId, String groupId) {

		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getCompanyClientInfo(userId,ccId,groupId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyCompanyClient(ArrayList clientReqData) {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.modifyCompanyClient(clientReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteCompanyClient(String groupId, String userId, String ccId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		return rguh.deleteCompanyClient(groupId,userId,ccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	//RXM specific methods end
		
		
	public String getbypassMailId(String groupId, String userId, String flag) {
			
		if (rguh == null) {
			doLookUp();
		}
			
		return rguh.getbypassMailId(groupId,userId,flag, new EJBThreadUtil().getThreadRequestAttributesAsMap());			
	}
	
	public ArrayList getReqMoneyCurrencyWiseCount(String userId, String groupId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getReqMoneyCurrencyWiseCount(userId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getCompanyDataDetails(String userId, String groupId) throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.getCompanyDataDetails(userId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
   public int custSessionDetails(ArrayList reqData, String groupId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.custSessionDetails(reqData, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
   
   public int custSessionEndDetails(ArrayList reqData, String groupId)throws Throwable {
		
		if (rguh == null) {
			doLookUp();
		}
		
		return rguh.custSessionEndDetails(reqData, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
   public int custSessionEventDetails(ArrayList reqData, String groupId)throws Throwable {

		if (rguh == null) {
			doLookUp();
		}

		return rguh.custSessionEventDetails(reqData, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getAgentDetails(String groupId, String userId, String loginId)throws Throwable {

		if (rguh == null) {
			doLookUp();
		}

		return rguh.getAgentDetails(groupId, userId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getAgencyIdByAgentId(String groupId, String agentId)throws Throwable {

		if (rguh == null) {
			doLookUp();
		}

		return rguh.getAgencyIdByAgentId(groupId, agentId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getAgencyIdByUserID(String groupId, String userId)throws Throwable {

		if (rguh == null) {
			doLookUp();
		}

		return rguh.getAgencyIdByUserID(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getCorporateRiskScoreALN(String groupId, String userid)throws Throwable {

		if (rguh == null) {
			doLookUp();
		}

		return rguh.getCorporateRiskScoreALN(groupId, userid, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getCorpOwnerDetails(String userid, String groupId, String loginId, String companyId)throws Throwable {

		if (rguh == null) {
			doLookUp();
		}

		return rguh.getCorpOwnerDetails(userid, groupId, loginId, companyId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getCorpUserFor1tabDetails(String userid, String groupId)throws Throwable {

		if (rguh == null) {
			doLookUp();
		}

		return rguh.getCorpUserFor1tabDetails(userid, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getAgencyIdByValue(String groupId, String agencyUniqueValue)throws Throwable {

		if (rguh == null) {
			doLookUp();
		}

		return rguh.getAgencyIdByValue(groupId, agencyUniqueValue, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getAgencyActiveLockFlagByAgentId(String groupId, String agentID)throws Throwable {

		if (rguh == null) {
			doLookUp();
		}

		return rguh.getAgencyActiveLockFlagByAgentId(groupId, agentID, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getAgencyBranchCountry(String groupId, String value1, String value2)throws Throwable {

		if (rguh == null) {
			doLookUp();
		}

		return rguh.getAgencyBranchCountry(groupId, value1, value2, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getAgentRecvMode(String groupId, String value1, String value2, String value3, String value4)throws Throwable {

		if (rguh == null) {
			doLookUp();
		}

		return rguh.getAgentRecvMode(groupId, value1, value2, value3, value4, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int enableWhatsappTxnDetails(ArrayList reqData) {

		if (rguh == null) {
			doLookUp();
		}
		return rguh.enableWhatsappTxnDetails(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int editWhatsAppTransaction(ArrayList reqData) {

		if (rguh == null) {
			doLookUp();
		}
		return rguh.editWhatsAppTransaction(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getWhatsAppTransaction(String userId, String groupId) {

		if (rguh == null) {
			doLookUp();
		}
		return rguh.getWhatsAppTransaction(userId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() {

		return "RGUserController -- WEB Contoller.";
	}
}