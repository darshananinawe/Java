/*
 * @(#)AccountController.java	14-May-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.web.controller;

import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.AccountHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			AccountController

*  Class Description:	This class acts as a <b>Web Controller</b> for Account, forwards any request to SessionBean.

*  Methods List:   
*  
*   

	public int accountExists(String groupId,String routingNo,String accountNo);
	
	public int [] addAccount(ArrayList accInfo);
	
	public ArrayList getACHAccDtlforVerification(String groupId, String loginId, String achAccId);
	
	public int verifyAccount(ArrayList accInfo);
	
	public ArrayList getACHAccountList(String groupId, String loginId, String countryCode);
	
	public ArrayList getACHAccontDtl(String groupId, String loginId, String achAccId, String countryCode, String currencyCode);
	
	public ArrayList getACHAccountDetail(String groupId, String loginId, String achAccId);
	
	public ArrayList getACHAccCancelCheckerRecords(ArrayList accInfo);
	
	public int updateACHAccountChecker(ArrayList accData);
	
	public ArrayList getACHAccCancelMakerRecords(ArrayList accInfo);
	
	public int updateACHAccountMaker(ArrayList accData);
	
	public ArrayList getACHAccDeleteMakerRecords(ArrayList accInfo);
	
	public ArrayList getACHAccVerificationCheckerRecords(ArrayList accInfo);
	
	public int getVerificationFileGenerationQuery(ArrayList txnData);
	
	public ArrayList getVerificationFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId);
	
	public ArrayList getACHAccVerificationMakerRecords(ArrayList accInfo);
	
	public ArrayList getACHAccDeleteCheckerRecords(ArrayList accInfo);
	
	public ArrayList getACHAccVerificationCheckerRecordsDetail(ArrayList accInfo);	

	public ArrayList getAccountList(String groupId, String loginId, String countryCode);

	public int achAccountsChecker(ArrayList grpCtryCurrencyInfo);
	
	public int modifyAchAccountsMaker(ArrayList grpCtryCurrencyInfo);

	public int  addAchRefType(ArrayList solInfoList);

	public int refIdExists(String refId);

	public ArrayList getACHAccountsList(String groupId, String loginId,String countryCode)
	
	public ArrayList getCustomerAccountList(ArrayList accInfo)
	
	public ArrayList getRoutingNumberData(String groupId, String countryCode, String routingNumber);
	
	public ArrayList checkAchAccNickname(ArrayList reqData);
	
	public ArrayList getACHAccHolderDetail(String groupId, String userId, String achAccId);
	
	public ArrayList getBankList(ArrayList bankData);
	
	public ArrayList getRoutingNoFromBankName(String groupId, String countryCode, String bankName);
						
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/achBankAccountAddAction.jsp

*  Version:				1.00, 16-Mar-2012

*  Author:				Shankar  
*  
*/
public class AccountController implements WebController {
	
	
	Context 		ctx  	= null;
	AccountHandler	ah 		= null;	

	public void doLookUp() {

		if (ah == null) {
			
			try {
				//ctx = getContextObject(this);
				//ah = (AccountHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				
				ah = HandlerBeanConfig.get(AccountHandler.class); 
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "AccountController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public ArrayList getAccountList(String groupId, String userId, String countryCode, String nickName, String statusFlag, String sameBankFlag)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.getAccountList(groupId,userId,countryCode,nickName,statusFlag,sameBankFlag, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int accountExists(String groupId,String routingNo,String accountNo,String processType,String userId)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}

		return ah.accountExists(groupId,routingNo,accountNo,processType,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addPlaidAccountResponse(String groupId,String userId,String loginId,String response)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}

		return ah.addPlaidAccountResponse(groupId,userId,loginId,response, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int [] addAccount(ArrayList accInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		return ah.addAccount(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccDtlforVerification(String groupId, String loginId, String achAccId)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		return ah.getACHAccDtlforVerification(groupId,loginId,achAccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int verifyAccount(ArrayList accInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		return ah.verifyAccount(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccountList(String groupId, String loginId, String countryCode)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		return ah.getACHAccountList(groupId, loginId, countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccontDtl(String groupId, String loginId, String achAccId, String countryCode, String currencyCode)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getACHAccontDtl(groupId, loginId, achAccId, countryCode, currencyCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccountDetail(String groupId, String loginId, String achAccId)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getACHAccountDetail(groupId, loginId, achAccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccCancelCheckerRecords(ArrayList accInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getACHAccCancelCheckerRecords(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateACHAccountChecker(ArrayList accData)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.updateACHAccountChecker(accData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccCancelMakerRecords(ArrayList accInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getACHAccCancelMakerRecords(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateACHAccountMaker(ArrayList accData)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.updateACHAccountMaker(accData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccDeleteMakerRecords(ArrayList accInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getACHAccDeleteMakerRecords(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccVerificationCheckerRecords(ArrayList accInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getACHAccVerificationCheckerRecords(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getVerificationFileGenerationQuery(ArrayList txnData)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getVerificationFileGenerationQuery(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getVerificationFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getVerificationFileGenerationDetailQuery(srNo,rgtn,amount, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccVerificationMakerRecords(ArrayList accInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getACHAccVerificationMakerRecords(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccDeleteCheckerRecords(ArrayList accInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getACHAccDeleteCheckerRecords(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccVerificationCheckerRecordsDetail(ArrayList accInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getACHAccVerificationCheckerRecordsDetail(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccVerificationFileMakerRecords(ArrayList accInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getACHAccVerificationFileMakerRecords(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateACHAccountVerificationFileChecker(ArrayList accData)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.updateACHAccountVerificationFileChecker(accData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public int achAccountsChecker(ArrayList grpCtryCurrencyInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.achAccountsChecker(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int rejectACHAccountVerificationChecker(ArrayList accDataDel)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.rejectACHAccountVerificationChecker(accDataDel, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int  addAchRefType(ArrayList solInfoList)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.addAchRefType(solInfoList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int refIdExists(String refId,String groupId)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.refIdExists(refId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getACHAccountsList(String groupId, String loginId,String countryCode) throws Throwable{
	
		if (ah == null) {
			doLookUp();
		}
	
		return ah.getACHAccountsList(groupId,loginId,countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public HashMap<String ,String> getACHReturnFileData(String filePath,String groupId)
	{	
		HashMap<String, String> achReturnFileData=null;
		try 
		{
			RandomAccessFile file=new RandomAccessFile(filePath, "r");
			long fileLength=file.length();
			String isValid=file.readLine();
			isValid=isValid.toUpperCase();
			
			String filePathName="",fileName="";
			
			String temp[]=filePath.split("/");
			filePathName=temp[temp.length-1];
			temp=filePathName.split("_");
			filePathName=temp[temp.length-1];
			filePathName=filePathName.substring(0, filePathName.indexOf(".")); //file name from file path
					
			fileName=isValid;
			fileName=fileName.replaceAll("[A-Za-z]", "");//file name inside file
	
			
			if(fileName.equals(filePathName))
			{	
				if(isValid.endsWith("VALID") )
				{
					achReturnFileData =new HashMap<String, String>(); 
					while(file.getFilePointer()!=fileLength)
					{
							String rec=file.readLine();
							String reasonCode=rec.split("~")[0];
							String detailedNo=rec.split("~")[1];
							achReturnFileData.put(detailedNo, reasonCode);
					}
				}
				else if(isValid.endsWith("EMPTY"))
				{
					Logger.log("Empty File getACHReturnFileData" , "Account.java", "Account", null, Logger.INFO, groupId);
				}
				else
				{
					Logger.log("Invalid File getACHReturnFileData" , "Account.java", "Account", null, Logger.INFO, groupId);
				}
			}
			else
			{
				Logger.log("Incorrect File getACHReturnFileData" , "Account.java", "Account", null, Logger.INFO, groupId);
			}
			
			file.close();
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getACHReturnFileData" , "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}
	
		return achReturnFileData;
	}

	public ArrayList getLockedACHAccCheckerRecords(ArrayList accInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.getLockedACHAccCheckerRecords(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int unlockACHAccountChecker(ArrayList accData)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.unlockACHAccountChecker(accData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getLockedACHAccMakerRecords(ArrayList accInfo)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.getLockedACHAccMakerRecords(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccountDetails(ArrayList achAccDtl)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.getACHAccountDetails(achAccDtl, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getCustomerAccountList(ArrayList accInfo) throws Throwable{
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getCustomerAccountList(accInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}
	
	public ArrayList getAccountDtls(String groupId, String achAccId) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getAccountDtls(groupId,achAccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	

	public int addSenderAccount(ArrayList addSenderAccountAPIReqDto) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.addSenderAccount(addSenderAccountAPIReqDto, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderAccountList(String groupId, String userId, String countryCode) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getSenderAccountList(groupId,userId,countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getUpdatedAccountBalance(String groupId, String userId, String accountNo) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getUpdatedAccountBalance(groupId,userId,accountNo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderAccountData(String groupId, String userId, String sendAccId) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getSenderAccountData(groupId,userId,sendAccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteSenderAccount(String groupId, String userId, String sendAccId) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.deleteSenderAccount(groupId,userId,sendAccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList validateBankCode(ArrayList swiftData) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.validateBankCode(swiftData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList swiftCodeList(ArrayList reqData) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.swiftCodeList(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBeneAccountTypeList(String groupId) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getBeneAccountTypeList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAccountTypeList(String groupId, String countryCode, String transferType) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getAccountTypeList(groupId, countryCode, transferType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int[] addSenderACHAccount(ArrayList addSenderACHAccAPIReqDTO) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.addSenderACHAccount(addSenderACHAccAPIReqDTO, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyACHAccount(ArrayList senderACHAccountAddRequestDTO) {
		if (ah == null) {
			doLookUp();
		}
		
		return ah.modifyACHAccount(senderACHAccountAddRequestDTO, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteACHAccount(String groupId, String userId, String achAccId) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.deleteACHAccount(groupId,userId,achAccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderAccountCount(String groupId, String userId) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getSenderAccountCount(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAchAccountCount(String groupId, String userId) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getAchAccountCount(groupId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkVerifiedInstantAccount(String groupId, String userId, String achAccId, String recvNickName)  throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.checkVerifiedInstantAccount(groupId,userId,achAccId,recvNickName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateYodleeRequestResponse(ArrayList reqData) {
		if (ah == null) {
			doLookUp();
		}
		
		return ah.updateYodleeRequestResponse(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateYodleeResponse(ArrayList yodleeInfo){
		if (ah == null) {
			doLookUp();
		}
		
		return ah.updateYodleeResponse(yodleeInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateACHStatus(ArrayList updData) {
		if (ah == null) {
			doLookUp();
		}
		
		return ah.updateACHStatus(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int modifyAccFavourite(ArrayList accData) {
		if (ah == null) {
			doLookUp();
		}
		
		return ah.modifyAccFavourite(accData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getVirtualAccountsList(ArrayList bankData) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getVirtualAccountsList(bankData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "AccountController -- WEB Contoller.";
	}

	public ArrayList checkBankAccNickname(ArrayList reqData) {
		if (ah == null) {
			doLookUp();
		}
		
		return ah.checkBankAccNickname(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int modifySenderAccount(ArrayList reqData) {
		if (ah == null) {
			doLookUp();
		}
		return ah.modifySenderAccount(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getAbroadBankList(ArrayList bankData) {
		if (ah == null) {
			doLookUp();
		}
		return ah.getAbroadBankList(bankData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getRoutingList(ArrayList bankData) {
		if (ah == null) {
			doLookUp();
		}
		return ah.getRoutingList(bankData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getPaymentsOptions(ArrayList paymentData) {
		if (ah == null) {
			doLookUp();
		}
		return ah.getPaymentsOptions(paymentData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public ArrayList checkDuplicateSenderAccount(ArrayList reqData) {
		if (ah == null) {
			doLookUp();
		}
		
		return ah.checkDuplicateSenderAccount(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRoutingNumberData(String groupId, String countryCode, String routingNumber)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.getRoutingNumberData(groupId,countryCode,routingNumber, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkAchAccNickname(ArrayList reqData) {
		if (ah == null) {
			doLookUp();
		}
		
		return ah.checkAchAccNickname(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getACHAccHolderDetail(String groupId, String userId, String achAccId)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
		
		return ah.getACHAccHolderDetail(groupId, userId, achAccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int getNoOfVerifyAttempts(String groupId, String userId, String achAccId) {
	
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getNoOfVerifyAttempts(groupId, userId, achAccId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateACHAccountStatus(ArrayList achAccInfo) {
	
		if (ah == null) {
			doLookUp();
		}
		
		return ah.updateACHAccountStatus(achAccInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateACHRecordStatus(ArrayList achAccInfo) {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.updateACHRecordStatus(achAccInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateInvalidACHAccount(ArrayList achAccInfo) {
	
		if (ah == null) {
			doLookUp();
		}
		
		return ah.updateInvalidACHAccount(achAccInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankList(ArrayList bankData) {
		
		if (ah == null) {
			doLookUp();
		}
		return ah.getBankList(bankData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRoutingNoFromBankName(String groupId, String countryCode, String bankName, String keyword)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.getRoutingNoFromBankName(groupId,countryCode,bankName,keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList checkSameBankExist(ArrayList reqData) throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.checkSameBankExist(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDuplicateAchAccount(ArrayList accountInfo) throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.getDuplicateAchAccount(accountInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int generateVirtualAccount(ArrayList accountInfo) throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.generateVirtualAccount(accountInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addVirtualAccountPassbook(ArrayList accountInfo)   throws Throwable {   
	
		if (ah == null) {
			doLookUp();
		}
	
		return ah.addVirtualAccountPassbook(accountInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getVirtualAccountListBalance(ArrayList accountInfo)   throws Throwable {   
		
		if (ah == null) {
			doLookUp();
		}
	
		return ah.getVirtualAccountListBalance(accountInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getVirtualAccountsPassbook(ArrayList bankData) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getVirtualAccountsPassbook(bankData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyVirualAccPassbookStatus(ArrayList accData) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.modifyVirualAccPassbookStatus(accData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getVirtualAccountsPassbookDtls(ArrayList bankData) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.getVirtualAccountsPassbookDtls(bankData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addDebitVirtualAccount(ArrayList accData) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.addDebitVirtualAccount(accData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addRoutingMasterMissingData(ArrayList insData) throws Throwable {
		
		if (ah == null) {
			doLookUp();
		}
		
		return ah.addRoutingMasterMissingData(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
}