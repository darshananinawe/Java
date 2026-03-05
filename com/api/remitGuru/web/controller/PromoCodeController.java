/*
 * @(#)PromoCodeController.java	20-Oct-2012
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

import com.api.remitGuru.component.controller.PromoCodeHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.PromoDataObj;

/**
*  Class Name:			PromoCodeController

*  Class Description:	This class acts as a <b>Web Controller</b> for PromoCode, forwards any request to SessionBean.

*  Methods List:  
  
 	public int mapPromoGroup(ArrayList groupPromo);
	
	public ArrayList getPromoMasterList(String promoId, String groupId);
	
	public int addPromoExecutive(ArrayList PromoExecutiveInfo);
		
	public int addPromoMaster(ArrayList PromoMasterInfo);
	
	public int deletePromo(String  slabRangeId);
	
	public int mapBankToPormo(ArrayList promoData, String promoId);
	
	public int modifyPromoMasterList(ArrayList promoData);
	
	public int addpromoBenefit(ArrayList promoBenefit);
	
	public ArrayList promoBenefitDetails(String rgtn, String groupId);

	public ArrayList getPromoResult(ArrayList promoData);
	
	public int addPromoDetails(ArrayList promoData);
	
	public int updatePromoDetails(ArrayList promoData);
	
	public ArrayList getPromoSlabRangeList(String promoId);
	
	public int addSlabRangeDetails(ArrayList promoSlabData);
	
	public ArrayList getGroupPromoDetail(String groupId, String promoId);
	
	public ArrayList getPromoBankName(String groupId);
	
	public ArrayList getPromoGroupBankName(String groupId, String promoId);

	public ArrayList getPromoDetailsWithPromoCode(String mktId);
	
	public ArrayList getPromoBenefitsDetails(String groupId,String dateFrom,String dateTo,String loginId,String rgtn,String statusRecord,String statusCode,String promoType,String promoId);
	
	public int promoIsActiveStatusUpdate(ArrayList transferFileInfo);
	
	public int insertRecordPromoMarketingRefCodes(ArrayList recordList))
	
	public ArrayList getDetailsPromoMarketingRefCodes(String promoId, String promoCode, String groupId);
	
	public ArrayList getPromoDetailsOfPromoCode(String enteredPromoCode);
	
	public ArrayList getPromoBeneficiary(String groupId, String promoId, String userId);
	
	public ArrayList getPromoBeneficiary(String groupId, String promoId, String userId, String dateFrom, String dateTo);

	public ArrayList getPromoLeads(String groupId, String promoId, String emailId, String dateFrom, String dateTo);

	public ArrayList getPromoLeads(String groupId, String promoId, String emailId);
  
  	public int insertRecordPromoBeneficiary(ArrayList recordList);

	public int insertRecordPromoLeads(ArrayList recordList);
  	
	public ArrayList getPromoMasterList(String isPromoBeneDefine, String isPromoMktRefDefine, String isRangeDefine, String isRecvBankNameDefine, String isCountryDefine, String isLeadsDefine, String groupId);
	
	public PromoDataObj computePromo(PromoDataObj promoObj);		
  	
  	public ArrayList getPromoBeneficiaryDetails(String groupId, String promoId, String userId);
	
	public ArrayList getPromoDetailsByPromoName(ArrayList lpPromoData);
	
	public ArrayList getLoyaltyPointStatement(ArrayList stmtData);
	
	public ArrayList getLPPromoBenefitsData(ArrayList stmtData);
	public ArrayList getMktOffersDetails(ArrayList data);
	
	public ArrayList getPromoBeneficiaryDetailsByDate(ArrayList lpData);
	
	public int modifyPromoCountryMap(ArrayList promoCountryData);
	
	public ArrayList getCountriesForPromo(String groupId, String promoId);
	
	public int mapCountriesToPromo(ArrayList countryData, String promoId);
	
	public ArrayList getPromoBeneficiaryDetailsByPromoName(String groupId, String userId,String promoName);
	
	public int checkPromoMarketCodeExists(String groupId,String promoId,String promoCode);
	
	public int addPromoMarketingRefCode(ArrayList promoInfo);
	
	public ArrayList getPromoDetails(ArrayList inputDate);
	

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addPromoMaster.jsp

*  Version:				1.00, 20-Oct-2012

*  Author:				Shankar  
*  
*/

public class PromoCodeController implements WebController {
	
	
	Context 		ctx  		= null;
	PromoCodeHandler	ph 		= null;	

	public void doLookUp() {

		if (ph == null) {
			
			try {
				//ctx = getContextObject(this);
				//ph = (PromoCodeHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				ph = HandlerBeanConfig.get(PromoCodeHandler.class); 
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "PromoCodeController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table promomaster
	 * 
 	 */
	public int mapPromoGroup(ArrayList groupPromo)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.mapPromoGroup(groupPromo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoMasterList(String promoId, String groupId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getPromoMasterList(promoId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addPromoExecutive(ArrayList PromoExecutiveInfo)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.addPromoExecutive(PromoExecutiveInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addPromoMaster(ArrayList PromoMasterInfo)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.addPromoMaster(PromoMasterInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deletePromo(String  slabRangeId, String groupId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.deletePromo(slabRangeId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int mapBankToPormo(ArrayList promoData, String promoId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.mapBankToPormo(promoData,promoId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyPromoMasterList(ArrayList promoData)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.modifyPromoMasterList(promoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addpromoBenefit(ArrayList promoBenefit)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.addpromoBenefit(promoBenefit, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList promoBenefitDetails(String rgtn, String groupId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.promoBenefitDetails(rgtn, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getPromoResult(ArrayList promoData)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getPromoResult(promoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoResultReport(ArrayList promoData)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getPromoResultReport(promoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int addPromoDetails(ArrayList promoData)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.addPromoDetails(promoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updatePromoDetails(ArrayList promoData)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.updatePromoDetails(promoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoSlabRangeList(String promoId, String txnAmount, String groupId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getPromoSlabRangeList(promoId, txnAmount,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addSlabRangeDetails(ArrayList promoSlabData)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.addSlabRangeDetails(promoSlabData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupPromoDetail(String groupId, String promoId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getGroupPromoDetail(groupId,promoId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoBankName(String groupId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getPromoBankName(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoGroupBankName(String groupId, String promoId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getPromoGroupBankName(groupId,promoId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoMasterDetails(String promoCode,String groupId) throws Throwable {
		if (ph == null) {
			doLookUp();
		}

		return ph.getPromoMasterDetails(promoCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	

	public ArrayList getPromoDetails(String promoId, String groupId) throws Throwable {
		if (ph == null) {
			doLookUp();
		}

		return ph.getPromoDetails(promoId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Object createPromoBenefits(ArrayList promoData) throws Throwable{
		if (ph == null) {
			doLookUp();
		}

		return ph.createPromoBenefits(promoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public HashMap getPromoBenefitsData(String rgtnList, String groupId) throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoBenefitsData(rgtnList, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getApplicablePromo(double availableCredit, String promo, String sendCountryCode,String sendCurrencyCode,String recvCountryCode,String recvCurrencyCode, String groupId) throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getApplicablePromo(availableCredit, promo, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}


	public ArrayList getPromoDetailsWithPromoCode(String promoCode, String groupId) throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoDetailsWithPromoCode(promoCode, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoBenefitsDetails(String groupId,String dateFrom,String dateTo,String loginId,String rgtn,String statusRecord,String statusCode,String promoType,String promoId)throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoBenefitsDetails(groupId,dateFrom,dateTo,loginId,rgtn,statusRecord,statusCode,promoType,promoId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int promoIsActiveStatusUpdate(ArrayList transferFileInfo)throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.promoIsActiveStatusUpdate(transferFileInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertRecordPromoMarketingRefCodes(ArrayList recordList)throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.insertRecordPromoMarketingRefCodes(recordList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getDetailsPromoMarketingRefCodes(String promoId, String promoCode, String groupId)throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getDetailsPromoMarketingRefCodes(promoId,promoCode, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoDetailsOfPromoCode(String enteredPromoCode, String groupId)throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoDetailsOfPromoCode(enteredPromoCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoBeneficiary(String groupId, String promoId, String userId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getPromoBeneficiary(groupId, promoId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public ArrayList getPromoBeneficiary(String groupId, String promoId, String userId, String dateFrom, String dateTo)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getPromoBeneficiary(groupId, promoId, userId, dateFrom, dateTo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getPromoLeads(String groupId, String promoId, String emailId, String dateFrom, String dateTo)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getPromoLeads(groupId, promoId, emailId, dateFrom, dateTo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getPromoLeads(String groupId, String promoId, String emailId)throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.getPromoLeads(groupId, promoId, emailId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public int insertRecordPromoBeneficiary(ArrayList recordList) throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.insertRecordPromoBeneficiary(recordList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertRecordPromoLeads(ArrayList recordList) throws Throwable {     

		if (ph == null) {
			doLookUp();
		}

		return ph.insertRecordPromoLeads(recordList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoMasterList(String isPromoBeneDefine, String isPromoMktRefDefine, String isRangeDefine, String isRecvBankNameDefine, String isCountryDefine, String isLeadsDefine, String groupId) throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoMasterList(isPromoBeneDefine, isPromoMktRefDefine, isRangeDefine, isRecvBankNameDefine, isCountryDefine, isLeadsDefine, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
	}
	
	public PromoDataObj computePromo(PromoDataObj promoObj) throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.computePromo(promoObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addPromoBenefitDetails(ArrayList promoBenefit) throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.addPromoBenefitDetails(promoBenefit, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoBeneficiaryDetails(String groupId, String promoId, String userId) throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoBeneficiaryDetails(groupId,promoId,userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoDetailsByPromoName(ArrayList lpPromoData) throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoDetailsByPromoName(lpPromoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLoyaltyPointStatement(ArrayList stmtData) throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getLoyaltyPointStatement(stmtData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLPPromoBenefitsData(ArrayList stmtData) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getLPPromoBenefitsData(stmtData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getMktOffersDetails(ArrayList data) throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getMktOffersDetails(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoBeneficiaryDetailsByDate(ArrayList lpData) throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoBeneficiaryDetailsByDate(lpData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList gePromoCountryList(String groupId) throws Throwable{
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.gePromoCountryList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyPromoCountryMap(ArrayList promoCountryData) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.modifyPromoCountryMap(promoCountryData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCountriesForPromo(String groupId, String promoId) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getCountriesForPromo(groupId, promoId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int mapCountriesToPromo(ArrayList countryData, String promoId) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.mapCountriesToPromo(countryData, promoId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoCodeList(ArrayList promoCodeData) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoCodeList(promoCodeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoBeneficiaryDetailsByPromoName(String groupId, String userId,String promoName) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoBeneficiaryDetailsByPromoName(groupId , userId , promoName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoBenefitsDetails(ArrayList promoDetails) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoBenefitsDetails(promoDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoEligibilityRemitMoney(ArrayList promoDt) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoEligibilityRemitMoney(promoDt, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public boolean isCheckUserLastTxnPromo(String groupId, String userId, String loginId, String CountryCode, String CurrencyCode) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.isCheckUserLastTxnPromo(groupId,userId,loginId,CountryCode,CurrencyCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkPromoMarketCodeExists(String groupId,String promoId,String promoCode) throws Throwable {
	
	if (ph == null) {
		doLookUp();
	}
		
		return ph.checkPromoMarketCodeExists(groupId,promoId,promoCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addPromoMarketingRefCode(ArrayList promoInfo) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.addPromoMarketingRefCode(promoInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoDetails(ArrayList inputDate) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoDetails(inputDate, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	//Fetch active promolist for getExchangeRateRest Webservice
	public ArrayList getActivePromoExchangeRateRest(PromoDataObj promoObj) throws Throwable {     
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getActivePromoExchangeRateRest(promoObj, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getEligiblePromoList(ArrayList promoData) {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getEligiblePromoList(promoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoMasterdata(String promoId,String groupId) { 
	
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoMasterdata(promoId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updatePromoBenefitsReedemRupee(ArrayList updateData) {
	
		if (ph == null) {
			doLookUp();
		}
		
		return ph.updatePromoBenefitsReedemRupee(updateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoDtlsFromRGTN(String rgtn,String groupId, String recvBankPromo) { 
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoDtlsFromRGTN(rgtn, groupId, recvBankPromo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoApplicable(ArrayList promoData) { 
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoApplicable(promoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTxnCountPromoApplicable(ArrayList promoData) { 
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getTxnCountPromoApplicable(promoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCurrentMonthPromoApplicable(ArrayList promoData) { 
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getCurrentMonthPromoApplicable(promoData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPromoBeneficiaryFromCode(String groupId, String prmCode,String userId) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoBeneficiaryFromCode(groupId , prmCode , userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public ArrayList getPromoMultiMapData(ArrayList promoDetails)throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoMultiMapData(promoDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getPromoMultiMapList(String groupId)throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.getPromoMultiMapList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkIfPromoExists(ArrayList inputDate) throws Throwable {
		
		if (ph == null) {
			doLookUp();
		}
		
		return ph.checkIfPromoExists(inputDate, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	// Business Methods for Controller

		/**
	     * Used to print the String representation of this object.
	     *
	     */
		public String toString() { 

			return "PromoCodeController -- WEB Contoller.";
		}
			
	}
