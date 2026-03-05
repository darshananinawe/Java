/*
 * @(#)BankController.java	23-April-2012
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

import javax.naming.Context;

import com.api.remitGuru.component.controller.BankHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			BankController

*  Class Description:	This class acts as a <b>Web Controller</b> for Bank, forwards any request to SessionBean.

* Methods List:        

    public int addBank(ArrayList bankInfo);
	
	public int checkBankExists(String bankId );
	
	public ArrayList getBankList();
	
	public ArrayList getBankDetails(String bankId);
	
	public int modifyBank(ArrayList bankData);
	
	public int addBankBranch(ArrayList bankBranchInfo);
	
	public ArrayList getBankName(String groupId);
	
	public ArrayList getBankName(String groupId, String countryCode);
	
	public ArrayList getBankCityDetails(String groupId, String bankName, String state);
	
	public ArrayList getBankDetailsforIFSC(String groupId, String ifscCodeEntered);
	
	public ArrayList bankDetails(String bankName, String city);
	
	public ArrayList getBranchDetails(ArrayList receiverInfo);
	
	public ArrayList getGroupCountryCurrencyBankList(String groupId);
	
	public ArrayList getBankBranchDetails(String bankId, String countryCode,String state,String city);
	
	public int modifyBankBranch(ArrayList branchData);
	
	public ArrayList getBankBranchDetails(String bankId, String countryCode);
	
	public ArrayList getBankCityDetails(String countryCode,String state);
	
	public ArrayList getCountryStateCityBanks(String groupId, String countryCode, String stateCode, String city);
	
	public ArrayList getCorrespondenceBankId(ArrayList fileData);
	
	public ArrayList checkGroupCorrespondenceBankAccDetails(ArrayList recordList);

	public ArrayList checkGroupCorrespondenceBankAccDetailsModify(ArrayList recordList);
    
    public int addGroupCorrespondenceBankAccDetails(ArrayList recordList);
    
    public ArrayList getCorrespondenceBankName(String groupId);
    
    public ArrayList getGroupCorrespondenceBankAccDetails(ArrayList getCorrespondenceBankDetails);
    
    public int modifyGroupCorrespondenceBankAccDetails(ArrayList recordList);

	public ArrayList checkIfscExists(String ifsc);
	

	
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addBankAction.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Shankar  
*  
*/

public class BankController implements WebController {
	
	Context 		ctx  	= null;
	BankHandler	    bh 		= null;	

	public void doLookUp() {

		if (bh == null) {
			
			try {
				//ctx = getContextObject(this);
				//bh = (BankHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				bh = HandlerBeanConfig.get(BankHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "BankController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table bank
	 * 
 	 */
	
	public int addBank(ArrayList bankInfo) throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}

		return bh.addBank(bankInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkBankExists(String bankId, String groupId) throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}

		return bh.checkBankExists(bankId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankList(String groupId) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getBankList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());	
	}
	
	public ArrayList checkBankNameExists(String groupId, String bankName, String branchName, String recvCountry) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.checkBankNameExists(groupId, bankName,branchName,recvCountry, new EJBThreadUtil().getThreadRequestAttributesAsMap());	
	}
	
	public ArrayList getBankDetails(String bankId, String groupId) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getBankDetails(bankId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankDetails(ArrayList fileGenerateInfo) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getBankDetails(fileGenerateInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyBank(ArrayList bankData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.modifyBank(bankData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addBankBranch(ArrayList bankBranchInfo) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.addBankBranch(bankBranchInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankName(String groupId)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getBankName(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankName(String groupId, String countryCode, String keyword) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getBankName(groupId, countryCode,keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankCityDetails(String groupId, String bankName, String state, String city)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getBankCityDetails(groupId,bankName,state,city, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankCityDetailsForCountry(String groupId, String bankName, String state, String city,String countryCode)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getBankCityDetailsForCountry(groupId,bankName,state,city,countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankDetailsforIFSC(String groupId, String ifscCodeEntered, String bankType, String bankCode)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getBankDetailsforIFSC(groupId,ifscCodeEntered,bankType,bankCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public ArrayList getBranchDetails(ArrayList receiverInfo)throws Throwable{
	
		if (bh == null) {
			doLookUp();
		}

		return bh.getBranchDetails(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankIdDtls(ArrayList receiverInfo)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getBankIdDtls(receiverInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRecvIbanDetails(String groupId, String recvCountryCode, String identifer)throws Throwable{
		
		if (bh == null) {
			doLookUp(); 
		}

		return bh.getRecvIbanDetails(groupId,recvCountryCode,identifer, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getRecvIbanDetails(String groupId, String recvCountryCode)throws Throwable{
		
		if (bh == null) {
			doLookUp(); 
		}
 
		return bh.getRecvIbanDetails(groupId,recvCountryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getBankDetailsforIFSCAndBankName(String groupId, String ifscCodeEntered,String bankName)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getBankDetailsforIFSCAndBankName(groupId,ifscCodeEntered,bankName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankDetailsforTransfast(String groupId, String ifscCodeEntered,String bankName, String recvCountryCode)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getBankDetailsforTransfast(groupId,ifscCodeEntered,bankName,recvCountryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList bankDetails(String bankName, String city,String state, String groupId)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.bankDetails(bankName,city,state,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencyBankList(String groupId)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getGroupCountryCurrencyBankList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankBranchDetails(String bankId, String countryCode,String state,String city, String groupId)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getBankBranchDetails(bankId,countryCode,state,city,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyBankBranch(ArrayList branchData)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.modifyBankBranch(branchData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCountryCurrencyCollectionBankList(String groupId)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getGroupCountryCurrencyCollectionBankList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCorrespondenceBankAccDetails(String groupId, String countryCode, String currencyCode, String sendModeCode, String bankId)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
	
		return bh.getCorrespondenceBankAccDetails(groupId, countryCode, currencyCode, sendModeCode, bankId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankBranchDetails(String bankId, String countryCode, String groupId)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
	
		return bh.getBankBranchDetails(bankId, countryCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankBranchDetails(String bankId, String countryCode,String state,String city, String keyword, String groupId) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
	
		return bh.getBankBranchDetails(bankId, countryCode, state, city, keyword, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
    public ArrayList getBankBranchDetails1(String bankId, String countryCode,String state,String city, String keyword, String groupId, String currencyCode) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
	
		return bh.getBankBranchDetails1(bankId, countryCode, state, city, keyword, groupId, currencyCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBankDetails(String countryCode, String state, String groupId)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
	
		return bh.getBankDetails(countryCode, state,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	   
	public ArrayList getCountryStateCityBanks(String groupId, String countryCode, String stateCode, String city)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
	
		return bh.getCountryStateCityBanks(groupId, countryCode, stateCode, city, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCorrespondenceBankId(ArrayList fileData)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
	
		return bh.getCorrespondenceBankId(fileData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkGroupCorrespondenceBankAccDetails(ArrayList recordList) throws Throwable{
	
		if (bh == null) {
			doLookUp();
		}
		
		return bh.checkGroupCorrespondenceBankAccDetails(recordList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}
	
	public ArrayList checkGroupCorrespondenceBankAccDetailsModify(ArrayList recordList) throws Throwable{
	
		if (bh == null) {
			doLookUp();
		}
		
		return bh.checkGroupCorrespondenceBankAccDetailsModify(recordList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}

	 public int addGroupCorrespondenceBankAccDetails(ArrayList recordList) throws Throwable {
		
		 if (bh == null) {
				doLookUp();
			}
		 
		 return bh.addGroupCorrespondenceBankAccDetails(recordList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	 
	 }
	 
	 public ArrayList getCorrespondenceBankName(String groupId) throws Throwable {
		
		 if (bh == null) {
				doLookUp();
			}
		 
		 return bh.getCorrespondenceBankName(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	 }
	 
	 public ArrayList getGroupCorrespondenceBankAccDetails(ArrayList getCorrespondenceBankDetails) throws Throwable {
		 
		 if (bh == null) {
				doLookUp();
			}
		 
		 return bh.getGroupCorrespondenceBankAccDetails(getCorrespondenceBankDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		 
	 }
	 
	 public int modifyGroupCorrespondenceBankAccDetails(ArrayList recordList) throws Throwable {
		 
		 if (bh == null) {
				doLookUp();
			}
		 
		 return bh.modifyGroupCorrespondenceBankAccDetails(recordList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	 }
	
	public ArrayList checkIfscExists(String ifsc, String groupId) throws Throwable {
		 
		 if (bh == null) {
				doLookUp();
			}
		 
		 return bh.checkIfscExists(ifsc,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	 }
	

	public ArrayList getMinMaxAccountNo(ArrayList reqData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getMinMaxAccountNo(reqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList<String[]> getBankName(String groupId, String countryCode, String keyword, String bankType) {
		if (bh == null) {
			doLookUp();
		}

		return bh.getBankName(groupId,countryCode,keyword,bankType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList<String[]> getBankFromBankBankBranch(String groupId, String countryCode, String keyword, String bankType) {
		if (bh == null) {
			doLookUp();
		}

		return bh.getBankFromBankBankBranch(groupId,countryCode,keyword,bankType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getProcPartnerBankBranchDtls(ArrayList terraBankReqData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getProcPartnerBankBranchDtls(terraBankReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTerrapayBankDtls(ArrayList terraBankReqData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getTerrapayBankDtls(terraBankReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public ArrayList getHblBankDtls(ArrayList terraBankReqData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getHblBankDtls(terraBankReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getMoneygramBankDtls(ArrayList terraBankReqData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getMoneygramBankDtls(terraBankReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUsiMoneyBankDtls(ArrayList terraBankReqData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getUsiMoneyBankDtls(terraBankReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransfastBankDtls(ArrayList terraBankReqData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getTransfastBankDtls(terraBankReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiveFlowBankMapDtls(ArrayList terraBankReqData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}

		return bh.getReceiveFlowBankMapDtls(terraBankReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList<String[]> getProcPartnerBankList(String groupId, String countryCode, String keyword, String bankType, String procPartner) {
		if (bh == null) {
			doLookUp();
		}

		return bh.getProcPartnerBankList(groupId,countryCode,keyword,bankType, procPartner,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList<String[]> getProcPartnerMapBankList(String groupId, String countryCode, String keyword, String bankType, String procPartner) {
		if (bh == null) {
			doLookUp();
		}

		return bh.getProcPartnerMapBankList(groupId,countryCode,keyword,bankType, procPartner,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	
	public HashMap<String, String> getIFSCCodeList(String groupId, ArrayList ifscCodeMapTemp, String countryCode)throws Throwable{

		if (bh == null) {
			doLookUp();
		}

		return bh.getIFSCCodeList(groupId, ifscCodeMapTemp, countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String toString() {

		return "BankController -- WEB Contoller.";
	}

}
