/*
 * @(#)AccountHandlerBean.java	04-May-2012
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

import com.api.remitGuru.component.domain.Account;
import com.api.remitGuru.component.util.EJBThreadUtil;


/**
 * This class is a Stateless Session Bean for Account.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 04-May-2012
 */

@Stateless
@Remote(AccountHandler.class)
public class AccountHandlerBean implements AccountHandler {
	
	private  SessionContext sessionContext = null;

	Account account = new Account();
	

	
	public int accountExists(String groupId,String routingNo,String accountNo,String processType,String userId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.accountExists(groupId,routingNo,accountNo,processType,userId);
	}
	
	public int [] addAccount(ArrayList accInfo ,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.addAccount(accInfo);	
	}
	
	public ArrayList getACHAccDtlforVerification(String groupId, String loginId, String achAccId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return account.getACHAccDtlforVerification(groupId,loginId,achAccId);
	}
	
	public int verifyAccount(ArrayList accInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.verifyAccount(accInfo);
	}
	
	public ArrayList getACHAccountList(String groupId, String loginId, String countryCode, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccountList(groupId, loginId, countryCode);
	}
	
	public ArrayList getACHAccontDtl(String groupId, String loginId, String achAccId, String countryCode, String currencyCode,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccontDtl(groupId, loginId, achAccId, countryCode, currencyCode);
	}
	
	public ArrayList getACHAccountDetail(String groupId, String loginId, String achAccId ,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccountDetail(groupId, loginId, achAccId);
	}
	
	public ArrayList getACHAccCancelCheckerRecords(ArrayList accInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccCancelCheckerRecords(accInfo);
	}
	
	public int updateACHAccountChecker(ArrayList accData,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.updateACHAccountChecker(accData);
	}
	
	public ArrayList getACHAccCancelMakerRecords(ArrayList accInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccCancelMakerRecords(accInfo);
	}
	
	public int updateACHAccountMaker(ArrayList accData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.updateACHAccountMaker(accData);
	}
	
	public ArrayList getACHAccDeleteMakerRecords(ArrayList accInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccDeleteMakerRecords(accInfo);
	}
	
	public ArrayList getACHAccVerificationCheckerRecords(ArrayList accInfo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccVerificationCheckerRecords(accInfo);
	}
	
	public int getVerificationFileGenerationQuery(ArrayList txnData ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getVerificationFileGenerationQuery(txnData);
	}
	
	public ArrayList getVerificationFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getVerificationFileGenerationDetailQuery(srNo,rgtn,amount, groupId);
	}
	
	public ArrayList getACHAccVerificationMakerRecords(ArrayList accInfo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccVerificationMakerRecords(accInfo);
	}
	
	public ArrayList getACHAccDeleteCheckerRecords(ArrayList accInfo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccDeleteCheckerRecords(accInfo);
	}
	
	public ArrayList getACHAccVerificationCheckerRecordsDetail(ArrayList accInfo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccVerificationCheckerRecordsDetail(accInfo);
	}
	
	public ArrayList getACHAccVerificationFileMakerRecords(ArrayList accInfo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccVerificationFileMakerRecords(accInfo);
	}
	
	public int updateACHAccountVerificationFileChecker(ArrayList accData ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.updateACHAccountVerificationFileChecker(accData);
	}	

	public ArrayList getAccountList(String groupId, String userId, String countryCode, String nickName, String statusFlag, String sameBankFlag, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getAccountList(groupId,userId,countryCode,nickName,statusFlag,sameBankFlag);
	}

	
	public int achAccountsChecker(ArrayList grpCtryCurrencyInfo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.achAccountsChecker(grpCtryCurrencyInfo);
	}

	public int rejectACHAccountVerificationChecker(ArrayList accDataDel ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.rejectACHAccountVerificationChecker(accDataDel);
	}

	public int  addAchRefType(ArrayList solInfoList ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.addAchRefType(solInfoList);
	}

	public int refIdExists(String refId, String groupId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.refIdExists(refId,groupId);
	}

	public ArrayList getLockedACHAccCheckerRecords(ArrayList accInfo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getLockedACHAccCheckerRecords(accInfo);
	}

	public int unlockACHAccountChecker(ArrayList accData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.unlockACHAccountChecker(accData);
	}

	public ArrayList getLockedACHAccMakerRecords(ArrayList accInfo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getLockedACHAccMakerRecords(accInfo);
	}
	
	public ArrayList getACHAccountDetails(ArrayList achAccDtl ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccountDetails(achAccDtl);
	}

	public ArrayList getACHAccountsList(String groupId, String loginId,String countryCode ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccountsList(groupId,loginId,countryCode);
	}
	
	public ArrayList getCustomerAccountList(ArrayList accInfo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getCustomerAccountList(accInfo);
	}
	public ArrayList getAccountDtls(String groupId, String achAccId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getAccountDtls(groupId, achAccId);
	}
	

	public int addSenderAccount(ArrayList addSenderAccountAPIReqDto ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.addSenderAccount(addSenderAccountAPIReqDto);
	}
	

	public ArrayList getSenderAccountList(String groupId, String userId, String countryCode ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getSenderAccountList(groupId, userId, countryCode);
	}
	
	public String getUpdatedAccountBalance(String groupId, String userId, String accountNo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getUpdatedAccountBalance(groupId, userId, accountNo);
	}
	

	public ArrayList getSenderAccountData(String groupId, String userId, String sendAccId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getSenderAccountData(groupId, userId, sendAccId);
	}
	

	public int deleteSenderAccount(String groupId, String userId, String sendAccId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.deleteSenderAccount(groupId, userId, sendAccId);
	}
	

	public ArrayList validateBankCode(ArrayList swiftData ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.validateBankCode(swiftData);
	}
	
	public ArrayList swiftCodeList(ArrayList ReqData ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.swiftCodeList(ReqData);
	}
	
	public ArrayList getAccountTypeList(String groupId, String countryCode, String transferType ,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getAccountTypeList(groupId, countryCode, transferType);
	}
	
	public ArrayList getBeneAccountTypeList(String groupId, Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getBeneAccountTypeList(groupId);
	}
	
	public ArrayList checkBankAccNickname(ArrayList reqData ,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.checkBankAccNickname(reqData);
	}
	
	public int[] addSenderACHAccount(ArrayList addSenderACHAccAPIReqDTO ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.addAccount(addSenderACHAccAPIReqDTO);
	}

	public int modifySenderAccount(ArrayList reqData ,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.modifySenderAccount(reqData);
	}
	
	public int modifyACHAccount(ArrayList senderACHAccountAddRequestDTO ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.modifyACHAccount(senderACHAccountAddRequestDTO);
	}
	
	public int deleteACHAccount(String groupId, String userId, String achAccId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.deleteACHAccount(groupId, userId, achAccId);
	}
	
	public ArrayList getAbroadBankList(ArrayList bankData ,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getAbroadBankList(bankData);
	}
	
	public ArrayList getRoutingList(ArrayList bankData ,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getRoutingList(bankData);
	}
	
	public ArrayList getSenderAccountCount(String groupId, String userId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getSenderAccountCount(groupId, userId);
	}
	
	public ArrayList getAchAccountCount(String groupId, String userId , Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getAchAccountCount(groupId, userId);
	}
	
	public int updateYodleeRequestResponse(ArrayList reqData ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.updateYodleeRequestResponse(reqData);
	}
	
	public int updateYodleeResponse(ArrayList yodleeInfo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.updateYodleeResponse(yodleeInfo);
	}
	
	public int updateACHStatus(ArrayList updData ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.updateACHStatus(updData);
	}
	
	public ArrayList getPaymentsOptions(ArrayList paymentData ,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getPaymentsOptions(paymentData);
	}
	
	public ArrayList checkDuplicateSenderAccount(ArrayList reqData ,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.checkDuplicateSenderAccount(reqData);
	}
	
	public ArrayList getRoutingNumberData(String groupId, String countryCode, String routingNumber ,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getRoutingNumberData(groupId,countryCode,routingNumber);
	}

	public ArrayList checkAchAccNickname(ArrayList reqData ,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.checkAchAccNickname(reqData);
	}
	
	public ArrayList getACHAccHolderDetail(String groupId, String userId, String achAccId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getACHAccHolderDetail(groupId, userId, achAccId);
	}

	public int getNoOfVerifyAttempts(String groupId, String userId, String achAccId ,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getNoOfVerifyAttempts(groupId, userId, achAccId);
	}
	
	public int updateACHAccountStatus(ArrayList achAccInfo,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.updateACHAccountStatus(achAccInfo);
	}
	
	public int updateACHRecordStatus(ArrayList achAccInfo,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.updateACHRecordStatus(achAccInfo);
	}
	
	public int updateInvalidACHAccount(ArrayList achAccInfo ,Map<String,String> threadAttributes)  {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.updateInvalidACHAccount(achAccInfo);
	}
	
	public ArrayList checkVerifiedInstantAccount(String groupId, String userId, String achAccId, String recvNickName,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.checkVerifiedInstantAccount(groupId, userId, achAccId, recvNickName);
	}
	
	public ArrayList getBankList(ArrayList bankData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getBankList(bankData);
	}
	
	public ArrayList getRoutingNoFromBankName(String groupId, String countryCode, String bankName ,String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getRoutingNoFromBankName(groupId,countryCode,bankName,keyword);
	}
	
	public ArrayList checkSameBankExist(ArrayList reqData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.checkSameBankExist(reqData);
	}
	
	public ArrayList getDuplicateAchAccount(ArrayList accountInfo, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getDuplicateAchAccount(accountInfo);
	}
	
	public int addPlaidAccountResponse(String groupId, String userId, String loginId, String response, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.addPlaidAccountResponse(groupId,userId,loginId,response);
	}
	
	public int modifyAccFavourite(ArrayList accData ,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.modifyAccFavourite(accData);
	}
	
	public int generateVirtualAccount(ArrayList accountInfo, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.generateVirtualAccount(accountInfo);
	}
	
	public int addVirtualAccountPassbook(ArrayList accountInfo, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.addVirtualAccountPassbook(accountInfo);
	}
	
	public ArrayList getVirtualAccountsList(ArrayList bankData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getVirtualAccountsList(bankData);
	}
	
	public ArrayList getVirtualAccountListBalance(ArrayList accountInfo,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getVirtualAccountListBalance(accountInfo);
	}
	
	public ArrayList getVirtualAccountsPassbook(ArrayList bankData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getVirtualAccountsPassbook(bankData);
	}
	
	public int modifyVirualAccPassbookStatus(ArrayList accData ,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.modifyVirualAccPassbookStatus(accData);
	}
	
	public ArrayList getVirtualAccountsPassbookDtls(ArrayList bankData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.getVirtualAccountsPassbookDtls(bankData);
	}
	
	public int addDebitVirtualAccount(ArrayList accData ,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.addDebitVirtualAccount(accData);
	}
	
	public int addRoutingMasterMissingData(ArrayList insData ,Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return account.addRoutingMasterMissingData(insData);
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

        return "AccountHandlerBean -- Stateless Session Bean.";
    }
}
