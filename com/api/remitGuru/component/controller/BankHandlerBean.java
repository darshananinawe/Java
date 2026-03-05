/*
 * @(#)BankHandlerBean.java	23-April-2012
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

import com.api.remitGuru.component.domain.Bank;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for Bank.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 23-April-2012
 */

@Stateless
@Remote(BankHandler.class)
public class BankHandlerBean implements BankHandler{
	
	private  SessionContext sessionContext = null;
	Bank bank = new Bank();
	
	
	public int addBank(ArrayList bankInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.addBank(bankInfo);
	}
	
	public int checkBankExists(String bankId, String groupId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.checkBankExists(bankId,groupId);
	}
	
	public ArrayList getBankList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankList(groupId);
	}
	
	public ArrayList checkBankNameExists(String groupId, String bankName, String branchName, String recvCountry,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.checkBankNameExists(groupId,bankName,branchName,recvCountry);
	}
	
	public ArrayList getBankDetails(String bankId, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankDetails(bankId,groupId);
	}
	
	public ArrayList getBankDetails(ArrayList fileGenerateInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankDetails(fileGenerateInfo);
	}
	
	public int modifyBank(ArrayList bankData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.modifyBank(bankData);
	}
	
	public int addBankBranch(ArrayList bankBranchInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.addBankBranch(bankBranchInfo);
	}
	
	public ArrayList getBankName(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankName(groupId);
	}
	
	public ArrayList getBankName(String groupId, String countryCode, String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankName(groupId, countryCode,keyword);
	}
	
	public ArrayList getBankCityDetails(String groupId, String bankName, String state,String city,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankCityDetails(groupId,bankName,state,city);
	}
	public ArrayList getBankCityDetailsForCountry(String groupId, String bankName, String state,String city,String countryCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankCityDetailsForCountry(groupId,bankName,state,city,countryCode);
	}
	
	public ArrayList getBankDetailsforIFSC(String groupId, String ifscCodeEntered,String bankType,String bankCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankDetailsforIFSC(groupId,ifscCodeEntered,bankType,bankCode); 
	}
	public ArrayList getRecvIbanDetails(String groupId, String recvCountryCode,String identifer,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getRecvIbanDetails(groupId,recvCountryCode,identifer);
	}
	public ArrayList getRecvIbanDetails(String groupId, String recvCountryCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getRecvIbanDetails(groupId,recvCountryCode);
	}
	
	public ArrayList getBankDetailsforIFSCAndBankName(String groupId, String ifscCodeEntered, String bankName,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankDetailsforIFSCAndBankName(groupId,ifscCodeEntered,bankName);
	}
	
	public ArrayList getBankDetailsforTransfast(String groupId, String ifscCodeEntered, String bankName,String recvCountryCode,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankDetailsforTransfast(groupId,ifscCodeEntered,bankName,recvCountryCode);
	}

	public ArrayList bankDetails(String bankName, String city,String state,String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.bankDetails(bankName,city,state,groupId);
	}
	
	public ArrayList getGroupCountryCurrencyBankList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getGroupCountryCurrencyBankList(groupId);
	}
	
	public ArrayList getBankBranchDetails(String bankId, String countryCode,String state,String city,String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankBranchDetails(bankId,countryCode,state,city,groupId);
	}
	
	public int modifyBankBranch(ArrayList branchData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.modifyBankBranch(branchData);
	}
	
	public ArrayList getGroupCountryCurrencyCollectionBankList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getGroupCountryCurrencyCollectionBankList(groupId);
	}
	
	public ArrayList getCorrespondenceBankAccDetails(String groupId, String countryCode, String currencyCode, String sendModeCode, String bankId ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getCorrespondenceBankAccDetails(groupId, countryCode, currencyCode, sendModeCode, bankId);
	}
	
	public ArrayList getBankBranchDetails(String bankId, String countryCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankBranchDetails(bankId, countryCode,groupId);
	}
	
	public ArrayList getBankBranchDetails(String bankId, String countryCode,String state,String city, String keyword, String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankBranchDetails(bankId, countryCode, state, city, keyword, groupId);
	}
	
	public ArrayList getBankBranchDetails1(String bankId, String countryCode,String state,String city, String keyword, String groupId, String currencyCode,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankBranchDetails1(bankId, countryCode, state, city, keyword, groupId, currencyCode);
	}
		
	public ArrayList getBankDetails(String countryCode,String state, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getBankDetails(countryCode, state,groupId);
	}
	
	public ArrayList getBranchDetails(ArrayList receiverInfo, Map<String, String> threadAttributes) {
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return bank.getBranchDetails(receiverInfo);
	}
	
	public ArrayList getBankIdDtls(ArrayList receiverInfo, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return bank.getBankIdDtls(receiverInfo);
	}
	 
	public ArrayList getCountryStateCityBanks(String groupId, String countryCode, String stateCode, String city,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getCountryStateCityBanks(groupId, countryCode, stateCode, city);
	}
	
	public ArrayList getCorrespondenceBankId(ArrayList fileData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getCorrespondenceBankId(fileData);
	}
	
	public ArrayList checkGroupCorrespondenceBankAccDetails(ArrayList recordList,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.checkGroupCorrespondenceBankAccDetails(recordList);
	}

	public ArrayList checkGroupCorrespondenceBankAccDetailsModify(ArrayList recordList,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.checkGroupCorrespondenceBankAccDetailsModify(recordList);
	}

	public int addGroupCorrespondenceBankAccDetails(ArrayList recordList,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.addGroupCorrespondenceBankAccDetails(recordList);
	}

	public ArrayList getCorrespondenceBankName(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getCorrespondenceBankName(groupId);
	}

	public ArrayList getGroupCorrespondenceBankAccDetails(ArrayList getCorrespondenceBankDetails,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getGroupCorrespondenceBankAccDetails(getCorrespondenceBankDetails);
	}

	public int modifyGroupCorrespondenceBankAccDetails(ArrayList recordList,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.modifyGroupCorrespondenceBankAccDetails(recordList);
	}

	public ArrayList checkIfscExists(String ifsc, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.checkIfscExists(ifsc,groupId);
	}

	public ArrayList getMinMaxAccountNo(ArrayList reqData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getMinMaxAccountNo(reqData);
	}

	public ArrayList<String[]> getBankName(String groupId, String countryCode, String keyword, String bankType,
			Map<String, String> threadAttributes) {
		return bank.getBankName(groupId,countryCode,keyword,bankType);
	}	
	
	public ArrayList<String[]> getBankFromBankBankBranch(String groupId, String countryCode, String keyword, String bankType,
			Map<String, String> threadAttributes) {
		return bank.getBankFromBankBankBranch(groupId,countryCode,keyword,bankType);
	}	
	
	public ArrayList getProcPartnerBankBranchDtls(ArrayList reqData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getProcPartnerBankBranchDtls(reqData);
	}
		
	public ArrayList getTerrapayBankDtls(ArrayList reqData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getTerrapayBankDtls(reqData);
	}
	
	public ArrayList getHblBankDtls(ArrayList reqData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getHblBankDtls(reqData);
	}
	
	public ArrayList getMoneygramBankDtls(ArrayList reqData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getMoneygramBankDtls(reqData);
	}
	
	
	public ArrayList getUsiMoneyBankDtls(ArrayList reqData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getUsiMoneyBankDtls(reqData);
	}
	
	public ArrayList getTransfastBankDtls(ArrayList reqData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getTransfastBankDtls(reqData);
	}
	
	public ArrayList getReceiveFlowBankMapDtls(ArrayList reqData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return bank.getReceiveFlowBankMapDtls(reqData);
	}

	public ArrayList<String[]> getProcPartnerBankList(String groupId, String countryCode, String keyword, String bankType, String procPartner,
			Map<String, String> threadAttributes) {
		return bank.getProcPartnerBankList(groupId,countryCode,keyword,bankType,procPartner);
	}
	
	public ArrayList<String[]> getProcPartnerMapBankList(String groupId, String countryCode, String keyword, String bankType, String procPartner,
			Map<String, String> threadAttributes) {
		return bank.getProcPartnerMapBankList(groupId,countryCode,keyword,bankType,procPartner);
	}
	
	
	public HashMap<String, String> getIFSCCodeList(String groupId, ArrayList ifscCodeMapTemp, String countryCode, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return bank.getIFSCCodeList(groupId, ifscCodeMapTemp, countryCode);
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

        return "BankHandlerBean -- Stateless Session Bean.";
    }	
}
