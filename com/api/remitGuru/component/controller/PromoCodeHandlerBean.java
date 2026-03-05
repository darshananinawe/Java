/*
 * @(#)PromoCodeHandlerBean.java	20-Oct-2012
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

import com.api.remitGuru.component.domain.PromoCode;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.PromoDataObj;

/**
 * This class is a Stateless Session Bean for PromoCode.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 20-Oct-2012
 */

@Stateless
@Remote(PromoCodeHandler.class)
public class PromoCodeHandlerBean implements PromoCodeHandler{
	
	private  SessionContext sessionContext = null;

	PromoCode promoCode = new PromoCode();
	
	public int mapPromoGroup(ArrayList groupPromo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.mapPromoGroup(groupPromo);
	}
	
	public ArrayList getPromoMasterList(String promoId, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoMasterList(promoId,groupId);
	}
	
	public int addPromoExecutive(ArrayList PromoExecutiveInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.addPromoExecutive(PromoExecutiveInfo);
	}
	
	public int addPromoMaster(ArrayList PromoMasterInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.addPromoMaster(PromoMasterInfo);
	}
	
	public int deletePromo(String  slabRangeId, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.deletePromo(slabRangeId,groupId);
	}
	
	public int mapBankToPormo(ArrayList promoData, String promoId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.mapBankToPormo(promoData,promoId);
	}
	
	
	public int modifyPromoMasterList(ArrayList promoData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.modifyPromoMasterList(promoData);
	}
	
	public int addpromoBenefit(ArrayList promoBenefit, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.addpromoBenefit(promoBenefit);
	}
	
	public ArrayList promoBenefitDetails(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		return promoCode.promoBenefitDetails(rgtn, groupId);
	}
	
	public int addPromoDetails(ArrayList promoData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.addPromoDetails(promoData);
	}
	
	public int updatePromoDetails(ArrayList promoData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.updatePromoDetails(promoData);
	}
	
	public ArrayList getPromoSlabRangeList(String promoId, String txnAmount, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoSlabRangeList(promoId, txnAmount,groupId);
	}
	
	public int addSlabRangeDetails(ArrayList promoSlabData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.addSlabRangeDetails(promoSlabData);
	}

	public ArrayList getPromoResult(ArrayList promoData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoResult(promoData);
	}

	public ArrayList getPromoResultReport(ArrayList promoData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoResultReport(promoData);
	}
	
	public ArrayList getGroupPromoDetail(String groupId, String promoId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getGroupPromoDetail(groupId,promoId);
	}
	
	public ArrayList getPromoBankName(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoBankName(groupId);
	}
	
	public ArrayList getPromoGroupBankName(String groupId, String promoId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoGroupBankName(groupId,promoId);
	}
	
	public ArrayList getPromoMasterDetails(String promoCodeValue,String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoMasterDetails(promoCodeValue, groupId);		
	}

	public ArrayList getPromoDetails(String promoId, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoDetails(promoId,groupId);
	}

	public Object createPromoBenefits(ArrayList promoData, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.createPromoBenefits(promoData);		
	}

	public HashMap getPromoBenefitsData(String rgtnList, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoBenefitsData(rgtnList, groupId);
	}	
	
	public ArrayList getApplicablePromo(double availableCredit,String promo,String sendCountryCode,String sendCurrencyCode,String recvCountryCode,String recvCurrencyCode, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getApplicablePromo(availableCredit,promo, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, groupId);
	}

	public ArrayList getPromoDetailsWithPromoCode(String promoCode1,String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoDetailsWithPromoCode(promoCode1, groupId);
	}
	
	public ArrayList getPromoBenefitsDetails(String groupId,String dateFrom,String dateTo,String loginId,String rgtn,String statusRecord, String statusCode,String promoType,String promoId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoBenefitsDetails(groupId,dateFrom,dateTo,loginId,rgtn,statusRecord,statusCode,promoType,promoId);
	}
	
	public int promoIsActiveStatusUpdate(ArrayList transferFileInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.promoIsActiveStatusUpdate(transferFileInfo);
	}
		
	public int insertRecordPromoMarketingRefCodes(ArrayList recordList, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.insertRecordPromoMarketingRefCodes(recordList);
	}
	
	public ArrayList getDetailsPromoMarketingRefCodes(String promoId, String promoCode1, String groupId, Map<String,String> threadAttributes){

		return promoCode.getDetailsPromoMarketingRefCodes(promoId,promoCode1, groupId);
	}
	
	public ArrayList getPromoDetailsOfPromoCode(String enteredPromoCode, String groupId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoDetailsOfPromoCode(enteredPromoCode,groupId);
	}

	public ArrayList getPromoBeneficiary(String groupId, String promoId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoBeneficiary(groupId, promoId, userId);
	}	
	
	public ArrayList getPromoBeneficiary(String groupId, String promoId, String userId, String dateFrom, String dateTo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoBeneficiary(groupId, promoId, userId, dateFrom, dateTo);
	}	

	public ArrayList getPromoLeads(String groupId, String promoId, String emailId, String dateFrom, String dateTo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoLeads(groupId, promoId, emailId, dateFrom, dateTo);
	}

	public ArrayList getPromoLeads(String groupId, String promoId, String emailId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoLeads(groupId, promoId, emailId);
	}	
	
	public int insertRecordPromoBeneficiary(ArrayList recordList, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.insertRecordPromoBeneficiary(recordList);
	}

	public int insertRecordPromoLeads(ArrayList recordList, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.insertRecordPromoLeads(recordList);
	}

	public ArrayList getPromoMasterList(String isPromoBeneDefine, String isPromoMktRefDefine, String isRangeDefine, String isRecvBankNameDefine, String isCountryDefine,String isLeadsDefine,String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoMasterList(isPromoBeneDefine, isPromoMktRefDefine, isRangeDefine, isRecvBankNameDefine, isCountryDefine,isLeadsDefine, groupId);
	}

	public PromoDataObj computePromo(PromoDataObj promoObj, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.computePromo(promoObj);
	}
	
	public int addPromoBenefitDetails(ArrayList promoBenefit, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.addPromoBenefitDetails(promoBenefit);
	}
	
	public ArrayList getPromoBeneficiaryDetails(String groupId, String promoId, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoBeneficiaryDetails(groupId,promoId,userId);
	}
	
	public ArrayList getPromoDetailsByPromoName(ArrayList lpPromoData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoDetailsByPromoName(lpPromoData);
	}
	
	public ArrayList getLoyaltyPointStatement(ArrayList stmtData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getLoyaltyPointStatement(stmtData);
	}
	
	public ArrayList getLPPromoBenefitsData(ArrayList stmtData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getLPPromoBenefitsData(stmtData);
	}
	
	public ArrayList getMktOffersDetails(ArrayList data, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getMktOffersDetails(data);
	}
	
	public ArrayList getPromoBeneficiaryDetailsByDate(ArrayList lpData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoBeneficiaryDetailsByDate(lpData);
	}
	
	public ArrayList gePromoCountryList(String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.gePromoCountryList(groupId);
	}
	
	public int modifyPromoCountryMap(ArrayList promoCountryData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.modifyPromoCountryMap(promoCountryData);
	}
	
	public ArrayList getCountriesForPromo(String groupId, String promoId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getCountriesForPromo(groupId, promoId);
	}
	
	public int mapCountriesToPromo(ArrayList countryData, String promoId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.mapCountriesToPromo(countryData, promoId);
	}
	
	public ArrayList getPromoCodeList(ArrayList promoCodeData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoCodeList(promoCodeData);
	}
	
	public ArrayList getPromoBeneficiaryDetailsByPromoName(String groupId, String userId,String promoName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoBeneficiaryDetailsByPromoName(groupId , userId , promoName);
	}
	
	public ArrayList getPromoBenefitsDetails(ArrayList promoDetails, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoBenefitsDetails(promoDetails);
	}
	
	public ArrayList getPromoEligibilityRemitMoney(ArrayList promoDt, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoEligibilityRemitMoney(promoDt);
	}
	
	public boolean isCheckUserLastTxnPromo(String groupId, String userId, String loginId, String CountryCode, String CurrencyCode, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.isCheckUserLastTxnPromo(groupId,userId,loginId,CountryCode,CurrencyCode);
	}
	
	public int checkPromoMarketCodeExists(String groupId,String promoId,String promoCode1, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.checkPromoMarketCodeExists(groupId,promoId,promoCode1);
	}
	
	public int addPromoMarketingRefCode(ArrayList promoInfo, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.addPromoMarketingRefCode(promoInfo);
	}
	
	public ArrayList getPromoDetails(ArrayList inputDate, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoDetails(inputDate);
	}
	//Fetch active promolist for getExchangeRateRest Webservice
	public ArrayList getActivePromoExchangeRateRest(PromoDataObj promoObj, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getActivePromoExchangeRateRest(promoObj);
	}
	
	public ArrayList getEligiblePromoList(ArrayList promoData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getEligiblePromoList(promoData);
	}
	
	public ArrayList getPromoMasterdata(String promoId, String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoMasterdata(promoId, groupId);
	}
	
	public int updatePromoBenefitsReedemRupee(ArrayList updateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.updatePromoBenefitsReedemRupee(updateData);
	}
	
	public ArrayList getPromoDtlsFromRGTN(String rgtn,String groupId, String recvBankPromo, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoDtlsFromRGTN(rgtn, groupId, recvBankPromo);
	}
	
	public ArrayList getPromoApplicable(ArrayList promoData, Map<String, String> threadAttributes) {
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoApplicable(promoData);
	}
	
	public ArrayList getTxnCountPromoApplicable(ArrayList promoData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getTxnCountPromoApplicable(promoData);
	}
	
	public ArrayList getCurrentMonthPromoApplicable(ArrayList promoData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getCurrentMonthPromoApplicable(promoData);
	}
	
	public ArrayList getPromoBeneficiaryFromCode(String groupId, String prmCode, String userId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoBeneficiaryFromCode(groupId,prmCode,userId);
	}
			
	public ArrayList getPromoMultiMapData(ArrayList promoDetails, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoMultiMapData(promoDetails);
	}
	
	public String getPromoMultiMapList(String groupId, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.getPromoMultiMapList(groupId);
	}
	
	public ArrayList checkIfPromoExists(ArrayList inputDate, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return promoCode.checkIfPromoExists(inputDate);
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

      return "PromoCodeHandlerBean -- Stateless Session Bean.";
  }
	
}
