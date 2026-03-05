/*
 * @(#)GroupCustomerRiskLimitController.java	24-April-2012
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
import java.util.Iterator;
import java.util.Map;

import javax.naming.Context;

import org.json.JSONObject;

import com.api.remitGuru.component.controller.GroupCustomerRiskLimitHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.VerificationDataObj;

/**
*  Class Name:			GroupCustomerRiskLimitController

*  Class Description:	This class acts as a <b>Web Controller</b> for GroupCustomerRiskLimit, forwards any request to SessionBean.

*  Methods List:         
*  
  
    public int addGroupCustomerRiskLimitRules(ArrayList groupcontactInfo);
	
	public ArrayList getCheckerGroupCustRiskLimitRules(String groupId, String origCountry, String origCurrency, String sendMode);
	
	public int modifyGroupCustChecker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupCustomerRiskLimitRules(ArrayList CustRiskData);

	public int modifyGroupCustomerRiskLimitRules(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList tempCustomerVerificationData(String loginId,String userId,String groupId);
	
	public int deleteTempCustomerVerificationData(String loginId,String userId,String groupId);
	
	public int addCustomerVerificationData(ArrayList verificationFormData);
	
	public ArrayList getVerificationSenderDetails(String senderGroupId,String senderUserId,String senderLoginId);
	
	public ArrayList getKycDetails(String groupId,String loginId);
	
	public ArrayList getGroupCustomerRiskLimitRulesDetails(String strGroupId, String strloginId);
	
	public int groupCustomerRiskLimitRules(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getDataForRiskScore(String rgtn, String groupId);
	
	public Map getRiskScoreDetails(String rgtn,String groupId);
	
	public ArrayList getLendProtectComments(String rgtn,String groupId);
	
	public int addLendProtectComments(ArrayList commentsData);	
	
	public int addUploadDocumentData(ArrayList addData);
	
	public ArrayList getUploadDocumentData(String groupId,String userId,String loginId);
	
	public ArrayList alertLinkData(String strUserId,String strLoginId,String strGroupId);
	
	public int updateUploadDocumentData(ArrayList addData);
	
	public int addTxnRiskScoreDetails(ArrayList regData);
	
	public ArrayList getTxnRiskScore(String rgtn,String groupId);
	
	public ArrayList getUserVerificationRequest(String country, String postFlag, String rgtn, String groupId)

	public int updateUserVerificationRequestFlag(String requestIds, String country, String postFlag, String toPostFlag, String xmlRequest, String groupId)

	public ArrayList getServiceProviderDetails(String country,String groupId)

	public String generateXMLRequest(String[] spDetails, String[] uvDetails)

	public int storeResponse(String [] uvDetails, String xmlResponse)

	public int readResponse(String [] uvDetails, String xmlResponse, String storeResult)
	
	public ArrayList getUserVerificationResult(String groupId,String userId, String loginId);
	
	public int addUserverificationRequest(ArrayList data);
	
	public String generateXMLRequestCA(String[] spDetails, String[] uvDetails);
	
	public ArrayList getSenderTxnLimitData(ArrayList userLimitData);
	
	public int updateSenderTxnLimitData(ArrayList recordList);
	
	public int deleteTxnRiskScoreDetails(String rgtn,String groupId);
	
	public ArrayList getTxnRiskScoreDetails(ArrayList riskScoreData);
	
	public ArrayList getNewReceiverCount(String rgtnList, String groupId );
	
	public ArrayList getNewTxnCount(String rgtnList, String groupId);

	public int logUploadDocumentData(ArrayList addData);
	
	public ArrayList getKYCCallData(String rgtn, String groupId);
	
	public int addUpdateKYCCallData(ArrayList kycCallData);
	
	public boolean isCustNewTxn(String groupId, String loginId, String countryCode);
	
	public ArrayList getLendProtectRGTN(String countryCode,String groupId);
	
	public int insertUploadDocumentData(ArrayList uploadData);
	
	public int deleteRiskDocUploadReq(ArrayList DocUploadData);
	
	public int addBlackListedDetails(ArrayList blackListedData);
	
	public int checkBlackListedDetailsExists(ArrayList blackListedData);
	
	public ArrayList getBlackListData(ArrayList blackListedData);
	
	public int updateBlackListMaster(ArrayList blackListedData);
	
	public HashMap getRiskScoreValues(String rgtnList, String groupId);
	
	public HashMap getRiskScoreValuesLendProtect(String userIdList, String groupId);
	
	public HashMap getKYCDocUploadStatus(String userIdList, String groupId);

	public ArrayList getTransactionRiskLimits(ArrayList kycData);
	
	public ArrayList getBlackListDtls(ArrayList blacklistedData);
	
	public int checkJumioNetverifyDataExists(String groupId, String userId, String merchantIdScanReference);

	public int insertNetverifyAuthData(ArrayList jumioNetverifyInfo);
	
	public int updateNetVerifyResponse(ArrayList jumioData);

	public int updateNetVerifyCallBackResponse(ArrayList jumioData);
	
	public int updateTUResponse(ArrayList tuData);
	
	public int updateExperianResponse(ArrayList experianData);
	
	public int updateUserKYCPreference(ArrayList kycPrefData);

	
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addGroupCustomerRiskLimitAction.jsp

*  Version:				1.00, 24-April-2012

*  Author:				Avenues  
*  
*/

public class GroupCustomerRiskLimitController implements WebController {
	
	Context 		               ctx  	= null;
	GroupCustomerRiskLimitHandler	gh 		= null;	

	public VerificationDataObj verificationDataObj = new VerificationDataObj();
	
	public void doLookUp() {

		if (gh == null) {
			
			try {
				//ctx = getContextObject(this);
				//gh = (GroupCustomerRiskLimitHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				gh = HandlerBeanConfig.get(GroupCustomerRiskLimitHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "GroupCustomerRiskLimitController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table addGroupCustomerRiskLimitRules
	 * 
 	 */
	
	public int addGroupCustomerRiskLimitRules(ArrayList groupcontactInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.addGroupCustomerRiskLimitRules(groupcontactInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLuluCustomerDocDtls(String groupId,String userId,String luluCustomerId,String docNo )throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getLuluCustomerDocDtls(groupId,userId, luluCustomerId, docNo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getLuluTransactionDetails(String groupId,String userId,String luluTxnId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getLuluTransactionDetails(groupId,userId, luluTxnId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCheckerGroupCustRiskLimitRules(String groupId, String origCountry, String origCurrency, String sendMode, String programCode,String loginId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getCheckerGroupCustRiskLimitRules(groupId,origCountry,origCurrency,sendMode, programCode,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupCustChecker(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupCustChecker(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCustomerRiskLimitRules(ArrayList CustRiskData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupCustomerRiskLimitRules(CustRiskData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupCustomerRiskLimitRules(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupCustomerRiskLimitRules(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList tempCustomerVerificationData(String loginId,String userId,String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.tempCustomerVerificationData(loginId,userId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteTempCustomerVerificationData(String loginId,String userId,String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.deleteTempCustomerVerificationData(loginId,userId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addCustomerVerificationData()throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.addCustomerVerificationData(verificationDataObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getVerificationSenderDetails(String senderGroupId,String senderUserId,String senderLoginId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getVerificationSenderDetails(senderGroupId, senderUserId, senderLoginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getKycDetails(String groupId,String loginId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getKycDetails(groupId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCustomerRiskLimitRulesDetails(String strGroupId, String strloginId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getGroupCustomerRiskLimitRulesDetails(strGroupId, strloginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int groupCustomerRiskLimitRules(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.groupCustomerRiskLimitRules(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public ArrayList getDataForRiskScore(String rgtn, String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getDataForRiskScore(rgtn,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public Map getRiskScoreDetails(String rgtn,String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getRiskScoreDetails(rgtn,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getLendProtectComments(String rgtn,String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getLendProtectComments(rgtn,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int addLendProtectComments(ArrayList commentsData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.addLendProtectComments(commentsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addUploadDocumentData(ArrayList addData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.addUploadDocumentData(addData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUploadDocumentData(String groupId,String userId,String loginId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getUploadDocumentData(groupId,userId,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUploadDocumentDataDetails(String groupId,String userId,String loginId,String isActive,String typeOfDocument,String userRefIdInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getUploadDocumentDataDetails(groupId,userId,loginId,isActive,typeOfDocument,userRefIdInfo,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderTxnStatus(ArrayList userData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getSenderTxnStatus(userData,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRecvUploadDocumentDataDetails(String groupId,String userId,String loginId,String isActive,String recvNickName)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getRecvUploadDocumentDataDetails(groupId,userId,loginId,isActive,recvNickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRecvUploadDocumentDataDetailsALN(String groupId,String userId,String loginId,String isActive,String recvNickName)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getRecvUploadDocumentDataDetailsALN(groupId,userId,loginId,isActive,recvNickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDocumentRepositoryList(String groupId,String category,String loginId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getDocumentRepositoryList(groupId,category,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public ArrayList alertLinkData(String strUserId,String strLoginId,String strGroupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.alertLinkData(strUserId,strLoginId,strGroupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateUploadDocumentData(ArrayList addData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.updateUploadDocumentData(addData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addTxnRiskScoreDetails(ArrayList regData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.addTxnRiskScoreDetails(regData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnRiskScore(String rgtn,String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getTxnRiskScore(rgtn,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int calculateRiskScore(String rgtn,String groupId) throws Throwable
	{
		
		int insertResult	= -1;
		int count=0 ,riskCalculate =0;
		JSONObject json = new JSONObject();
		Map<String,String> map = new HashMap<String,String>();
		ArrayList riskScoreDtls = new ArrayList();
		
		/* Form all the risk related parameters */
		try
		{
			map = getRiskScoreDetails(rgtn,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskScoreDetails", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL, groupId);
		}
	
		/* Form json object from the map above*/
		json = new JSONObject();
        
		try
		{
			Iterator it = map.entrySet().iterator();
			while (it.hasNext()) 
			{
				Map.Entry pairs = (Map.Entry)it.next();
				String value	= (String)pairs.getValue();
				json.put((String) pairs.getKey(), value);
				
				if(!((String) pairs.getKey()).equals("DRIVINGLICENCE")|| !((String) pairs.getKey()).equals("NIN") || !((String) pairs.getKey()).equals("PASSPORT")|| !((String) pairs.getKey()).equals("SIN")|| !((String) pairs.getKey()).equals("SSN") || !((String) pairs.getKey()).equals("UniqueIdentifier"))
				{		
					if(value!=null && value.equals("0"))
						count++;
					if(value!=null && value.equals("1"))
					{
						riskCalculate++;
						count++;
					}
				}
			}
			
			int  riskScore1 = 0;
			try
			{
				riskScore1 = Math.round(((float) riskCalculate / count)*100);
			}
			catch(Throwable t)
			{
				 Logger.log("Error in getTxnRiskScore.","popUpRiskScore.jsp","popUpRiskScore", t, Logger.CRITICAL, groupId);
			}
		
			riskScoreDtls = new ArrayList();
			riskScoreDtls.add(rgtn.trim());
			riskScoreDtls.add(json.toString());
			riskScoreDtls.add(String.valueOf(riskScore1));//risk score hard coded as 0 for now
			riskScoreDtls.add(groupId);//group id for split db
		}
		catch(Throwable t)
		{
			Logger.log("Error in calculateRiskScore adding json data", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL, groupId);					
		}
		
		try
		{
			Logger.log("riskScoreDtls::"+riskScoreDtls.toString(), "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO, groupId);
			insertResult = addTxnRiskScoreDetails(riskScoreDtls);			
		}
		catch(Throwable t)
		{
			Logger.log("Error in addTxnRiskScoreDetails", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL, groupId);					
		}
		
		return insertResult;
	
	}
	
	public ArrayList getUserVerificationRequest(String country, String postFlag, String rgtn, String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getUserVerificationRequest(country, postFlag, rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateUserVerificationRequestFlag(String requestIds, String country, String postFlag, String toPostFlag, String xmlRequest, String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.updateUserVerificationRequestFlag(requestIds, country, postFlag, toPostFlag, xmlRequest, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getServiceProviderDetails(String country,String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getServiceProviderDetails(country,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String generateXMLRequest(String[] spDetails, String[] uvDetails)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.generateXMLRequest(spDetails, uvDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int storeResponse(String [] uvDetails, String xmlResponse)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.storeResponse(uvDetails, xmlResponse, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int readResponse(String [] uvDetails, String xmlResponse, String storeResult)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.readResponse(uvDetails, xmlResponse, storeResult, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserVerificationResult(String groupId,String userId, String loginId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getUserVerificationResult(groupId, userId, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addUserverificationRequest(ArrayList data)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.addUserverificationRequest(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String generateXMLRequestCA(String[] spDetails, String[] uvDetails)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.generateXMLRequestCA(spDetails, uvDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderTxnLimitData(ArrayList userLimitData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getSenderTxnLimitData(userLimitData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSenderTxnLimitData(ArrayList recordList)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.updateSenderTxnLimitData(recordList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int deleteTxnRiskScoreDetails(String rgtn,String groupId) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.deleteTxnRiskScoreDetails(rgtn,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	
	public ArrayList getTxnRiskScoreDetails(ArrayList riskScoreData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getTxnRiskScoreDetails(riskScoreData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getNewReceiverCount(String rgtnList, String groupId) throws Throwable{
	
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getNewReceiverCount(rgtnList, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getNewTxnCount(String rgtnList, String groupId)throws Throwable{
	
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getNewTxnCount(rgtnList, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int logUploadDocumentData(ArrayList addData)throws Throwable{
	
		if (gh == null) {
			doLookUp();
		}

		return gh.logUploadDocumentData(addData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getKYCCallData(String rgtn, String groupId) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getKYCCallData(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addUpdateKYCCallData(ArrayList kycCallData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.addUpdateKYCCallData(kycCallData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isCustNewTxn(String groupId, String loginId, String countryCode) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.isCustNewTxn(groupId, loginId, countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLendProtectRGTN(String countryCode,String groupId) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getLendProtectRGTN(countryCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertUploadDocumentData(ArrayList uploadData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.insertUploadDocumentData(uploadData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDocumentData(ArrayList uploadData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.insertDocumentData(uploadData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getKycDocDetails(ArrayList data) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getKycDocDetails(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteRiskDocUploadReq(ArrayList DocUploadData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.deleteRiskDocUploadReq(DocUploadData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addBlackListedDetails(ArrayList blackListedData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.addBlackListedDetails(blackListedData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkBlackListedDetailsExists(ArrayList blackListedData) throws Throwable{
	
		if (gh == null) {
			doLookUp();
		}
		
		return gh.checkBlackListedDetailsExists(blackListedData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBlackListData(ArrayList blackListedData) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getBlackListData(blackListedData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateBlackListMaster(ArrayList blackListedData) {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.updateBlackListMaster(blackListedData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
 	public HashMap getRiskScoreValues(String rgtnList, String groupId) {
 		
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.getRiskScoreValues(rgtnList, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
 	
 	public HashMap getRiskScoreValuesLendProtect(String userIdList, String groupId) {
 		
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.getRiskScoreValuesLendProtect(userIdList, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
 	
 	public HashMap getKYCDocUploadStatus(String userIdList, String groupId) throws Throwable{
 		
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.getKYCDocUploadStatus(userIdList, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}

 	public ArrayList getTransactionRiskLimits(ArrayList kycData) throws Throwable{
 		
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.getTransactionRiskLimits(kycData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
 	
 	public ArrayList getTxnSenderReceiverDtls(ArrayList blacklistedData) throws Throwable{
 		
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.getTxnSenderReceiverDtls(blacklistedData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
 	
 	public ArrayList getBlackListMatchDtls(ArrayList blacklistedData) throws Throwable {
 		
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.getBlackListMatchDtls(blacklistedData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
 	
 	public int addBlackListMatch(ArrayList blacklistedData) throws Throwable {
 		
 		if (gh == null) {
			doLookUp();
		}
 	
 		return gh.addBlackListMatch(blacklistedData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
 	
 	public boolean checkWithBlackListData(String strGroupId, String strRgtn, String loginId) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.checkWithBlackListData(strGroupId,strRgtn, loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
 	
	public ArrayList getBlackListDtls(ArrayList blacklistedData) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.getBlackListDtls(blacklistedData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public int checkJumioNetverifyDataExists(String groupId, String userId, String merchantIdScanReference) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.checkJumioNetverifyDataExists(groupId, userId, merchantIdScanReference, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}

	public int insertNetverifyAuthData(ArrayList jumioNetverifyInfo) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.insertNetverifyAuthData(jumioNetverifyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public int updateNetVerifyResponse(ArrayList jumioData) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.updateNetVerifyResponse(jumioData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}

	public int updateNetVerifyCallBackResponse(ArrayList jumioData) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.updateNetVerifyCallBackResponse(jumioData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public int updateTUResponse(ArrayList tuData) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.updateTUResponse(tuData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public int updateExperianResponse(ArrayList experianData) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.updateExperianResponse(experianData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public int updateUserKYCPreference(ArrayList kycPrefData) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.updateUserKYCPreference(kycPrefData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public int updateRoyalMailResponse(ArrayList royalMailInfo) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.updateRoyalMailResponse(royalMailInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}

	public int updateCanadaPostResponse(ArrayList canadaPostInfo) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.updateCanadaPostResponse(canadaPostInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public ArrayList getRiskQuestionair(String groupId) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.getRiskQuestionair(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public int insertUserRiskQueData(ArrayList userRiskQueList) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.insertUserRiskQueData(userRiskQueList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public int updateUserRiskQuestionair(ArrayList userRiskQueFlag) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.updateUserRiskQuestionair(userRiskQueFlag, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public int updateUserRiskDecision(ArrayList userRiskQueFlag) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.updateUserRiskDecision(userRiskQueFlag, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public ArrayList getMaxDailyTransactionRiskLimits(ArrayList txnData) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.getMaxDailyTransactionRiskLimits(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public int updateFircoResponse(ArrayList fircoData) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.updateFircoResponse(fircoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public int addNetVerifyCallBackFileData(ArrayList fileData) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.addNetVerifyCallBackFileData(fileData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public ArrayList getNetVerifyUserId(String groupId,String txnRef) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getNetVerifyUserId(groupId, txnRef, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getShuftiProUserId(String groupId,String reference) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getShuftiProUserId(groupId, reference, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addShuftiProCallBackFileData(ArrayList fileData) throws Throwable
 	{
 		if (gh == null) {
			doLookUp();
		}
 		
 		return gh.addShuftiProCallBackFileData(fileData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
 	}
	
	public ArrayList getFircoTrustUserId(String groupId,String trn) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getFircoTrustUserId(groupId, trn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getFircoTrustUserIdForDaemon(String groupId,String trn) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getFircoTrustUserIdForDaemon(groupId, trn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getFileFromDB(String groupId, String srduId, String filePath) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getFileFromDB(groupId, srduId, filePath, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getRecvDocFileFromDBToBase64(String groupId, String rrduId, String filePath)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getRecvDocFileFromDBToBase64(groupId, rrduId, filePath, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getFileFromDBToBase64(String groupId, String srduId, String filePath)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getFileFromDBToBase64(groupId, srduId, filePath, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public String getFileFromDBToBase64ALN(String groupId, String srduId, String filePath)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.getFileFromDBToBase64ALN(groupId, srduId, filePath, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateJumioStatus(ArrayList jumioData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.updateJumioStatus(jumioData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateExperianStatus(ArrayList experianData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.updateExperianStatus(experianData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateVerificationStatus(ArrayList verifyData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.updateVerificationStatus(verifyData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTuStatus(ArrayList tuData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
	
		return gh.updateTuStatus(tuData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUploadDocumentDataDetailsByType(String groupId, String userId, String docType)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getUploadDocumentDataDetailsByType(groupId, userId, docType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertRecvDocumentData(ArrayList uploadData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.insertRecvDocumentData(uploadData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRecvUploadDocumentData(String groupId,String userId,String loginId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getRecvUploadDocumentData(groupId,userId,loginId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBlackListedDtls(ArrayList blacklistedData) throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getBlackListedDtls(blacklistedData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertInvoiceDocumentData(ArrayList uploadData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.insertInvoiceDocumentData(uploadData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getInvoiceUploadDocumentData(String groupId,String userId,String invoiceId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getInvoiceUploadDocumentData(groupId,userId,invoiceId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTxnDocumentData(ArrayList addData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.updateTxnDocumentData(addData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addSenderKYCAudit(ArrayList userData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.addSenderKYCAudit(userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderKYCCount(String groupId,String userId) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getSenderKYCCount(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getHoldMasterDtls(ArrayList holdData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getHoldMasterDtls(holdData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	public ArrayList getRecoveryMasterDtls(ArrayList recoveryData) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getRecoveryMasterDtls(recoveryData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDocumentListUserRef(String groupId , String rmId) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getDocumentListUserRef(groupId,rmId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	 
	public ArrayList getPreDocumentDataDetails(String groupId , String fileId) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getPreDocumentDataDetails(groupId,fileId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUploadDocumentDataDetailsExcludingTypeDoc(String groupId,String userId,String loginId,String isActive,String typeOfDocument,String userRefIdInfo, String typeDocumentToExclude)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getUploadDocumentDataDetailsExcludingTypeDoc(groupId,userId,loginId,isActive,typeOfDocument,userRefIdInfo,typeDocumentToExclude,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	
	public String toString() { 

		return "GroupCustomerRiskLimitController -- WEB Contoller.";
	}

	 
	
}
