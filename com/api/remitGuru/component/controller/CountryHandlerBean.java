/*
 * @(#)CountryHandlerBean.java	30-Mar-2012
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

import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.ejb.Remote;

import com.api.remitGuru.component.domain.Country;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for Country.java
 *
 *
 *
 * @author		shankar
 * @version 	1.00, 30-Mar-2012
 */

@Stateless
@Remote(CountryHandler.class)
public class CountryHandlerBean implements CountryHandler{
	
   private  SessionContext sessionContext = null;
	
   Country country = new Country();
   
   public int addCountry(ArrayList countryInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

	   return country.addCountry(countryInfo);
   }
   
   public int checkCountryExists(String countryCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 
	   return country.checkCountryExists(countryCode,groupId);
   }
   
   public ArrayList getCountryList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

	   return country.getCountryList(groupId);
   }
   
   public ArrayList getCountryDetails(String countryCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 
	   return country.getCountryDetails(countryCode,groupId);
   }
   
   public ArrayList getValidWalletDtls(String walletName, String countryCode, String currencyCode, String groupId, Map<String, String> threadRequestAttributesAsMap){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadRequestAttributesAsMap);

	   return country.getValidWalletDtls(walletName, countryCode, currencyCode, groupId);
  }
    
   public ArrayList getCityDetails(String countryCode,String stateCode, String cityCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 
	   return country.getCityDetails(countryCode, stateCode, cityCode,groupId);
   }
   
   public int modifyCountry(ArrayList formData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

	   return country.modifyCountry(formData); 
   }
   
   public int addCountryCurrency(ArrayList countryInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

	   return country.addCountryCurrency(countryInfo); 
   }
	
   public int checkCountryCurrencyExists(String countryCode, String currencyCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 
	   return country.checkCountryCurrencyExists(countryCode, currencyCode,groupId); 
   }
	
   public ArrayList getCountryCurrencyList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 
	   return country.getCountryCurrencyList(groupId); 
   }
   
   public ArrayList getSendingCountryList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

	   return country.getSendingCountryList(groupId); 
   }
   
   public ArrayList getAllCountryList(String groupId,String keyword,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

	   return country.getAllCountryList(groupId,keyword); 
   }
   
   public ArrayList getGroupCountryCurrency(String groupId,String keyword,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

	   return country.getGroupCountryCurrency(groupId,keyword); 
  }
   public ArrayList getCountryLocationData(String groupId,String countryCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

	   return country.getCountryLocationData(groupId,countryCode); 
   }
   	
   	public ArrayList getActiveStateList(String countryCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

 	   return country.getActiveStateList(countryCode,groupId); 
    }
	
	public ArrayList getActiveCountriesList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
	   
	   return country.getActiveCountriesList(groupId); 
   }
	
	public ArrayList getActiveCityList(String countryCode, String state, String groupId, String keyword, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   
	   return country.getActiveCityList(countryCode, state, groupId, keyword); 
   }
	
	public ArrayList getActiveTownsList(String countryCode, String state, String groupId,String city, String keyword, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   
	   return country.getActiveTownsList(countryCode, state, groupId, city,keyword); 
   }
	
	
	public int addState(ArrayList stateInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   
	   return country.addState(stateInfo); 
   }
	
	public int checkStateExists(String countryCode, String stateCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   
		return country.checkStateExists(countryCode, stateCode,groupId); 
	}
	
	public ArrayList getStateDtls(String recvCountryCode, String groupId, String stateCode,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   
		return country.getStateDtls(recvCountryCode, groupId,stateCode); 
	}
	
	public ArrayList getCityDtls(String groupId, String cityCode,String recvState, String recvCountry, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   
		return country.getCityDtls(groupId, cityCode, recvState, recvCountry); 
	}
	
	public ArrayList getCountryPhoneCode(String groupId,String keyword, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getCountryPhoneCode(groupId,keyword); 
	}
	
	public ArrayList getCountryDetail(String groupId,String countryCode, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getCountryDetail(groupId,countryCode); 
	}
		
	public ArrayList getNationalityList(String groupId, String keyword, Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   
		return country.getNationalityList(groupId, keyword); 
	}
	
	public ArrayList getCitizenshipList(String groupId, String keyword,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
  
		return country.getCitizenshipList(groupId, keyword); 
	}
	
	public ArrayList getCountryCurrency(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getCountryCurrency(groupId);

	}
	
	public ArrayList getRecvCountryCurrency(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getRecvCountryCurrency(groupId);
	}
	
	public ArrayList getStateDetails(ArrayList stateData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getStateDetails(stateData);
	}
	
	public ArrayList getStateDetails(String countryCode, String state, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getStateDetails(countryCode, state,groupId);
	}
	
	public int modifyState(ArrayList formData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.modifyState(formData);
	}
	
	public ArrayList getActiveStateDetails(String countryCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getActiveStateDetails(countryCode,groupId);
	}
	
	public ArrayList getStateCityList(String countryCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getStateCityList(countryCode,groupId);
	}
	
	public ArrayList getStateCityDetails(String countryCode,String state, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getStateCityDetails(countryCode,state,groupId);
	}
   
	public ArrayList getCurrencyDetails(String groupId,String countryCode,String sendRecvFlag,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getCurrencyDetails(groupId, countryCode,sendRecvFlag);
	}

	public ArrayList getMobileCountryCode(String sendCountryCode,String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getMobileCountryCode(sendCountryCode, groupId);
	}
	
	public ArrayList getIndustryList(String groupId,String keyword,String professionId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   
		return country.getIndustryList(groupId,keyword,professionId); 
	}
	
	public ArrayList getProfessionList(String groupId,String keyword,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   
		return country.getProfessionList(groupId,keyword); 
	}
	
	public ArrayList getPepList(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getPepList(groupId);
	}
	
	public ArrayList getBusinessList(ArrayList businessData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getBusinessList(businessData);
	}
	
	public ArrayList getDesignation(String groupId , String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getDesignation(groupId,keyword);
	}
	
	public ArrayList getOccupationList(String groupId, String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getOccupationList(groupId,keyword);
	}	
	
	public ArrayList getIncomeList(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getIncomeList(groupId);
	}	
	
	public ArrayList getCountriesList(String groupId, String keyword,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
	   
	   return country.getCountriesList(groupId, keyword); 
    }
	
	public ArrayList checkIndustryBusinessMap(ArrayList businessData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
	   
	   return country.checkIndustryBusinessMap(businessData); 
    }
	
	public ArrayList getPep(String groupId,String pepCode,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getPep(groupId,pepCode);
	}
	
	public ArrayList getProfession(String groupId,String profCode,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getProfession(groupId,profCode);
	}
	
	public ArrayList getBusiness(String groupId,String busCode,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getBusiness(groupId,busCode);
	}
	
	public ArrayList getIndustry(String groupId,String indsCode,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getIndustry(groupId,indsCode);
	}
	
	public String getCountryCount(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getCountryCount(groupId);
	}
	
	public ArrayList getDesignationCode(String groupId,String id,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getDesignationCode(groupId,id);
	}
	
	public ArrayList getBusinessCode(String groupId,String id,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getBusinessCode(groupId,id);
	}
	
	public ArrayList getIndustryCode(String groupId,String id,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getIndustryCode(groupId,id);
	}
	
	public ArrayList getProfessionCode(String groupId,String id,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getProfessionCode(groupId,id);
	}
	public ArrayList getProfessionById(String groupId,String id,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getProfessionById(groupId,id);
	}
	
	public ArrayList getStateCodeDetails(String countryCode, String stateCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getStateCodeDetails(countryCode, stateCode,groupId);
	}
	public ArrayList getStateCodeDetailsFRM(String countryCode, String stateCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getStateCodeDetailsFRM(countryCode, stateCode,groupId);
	}
	
	public ArrayList getDesignationId(String groupId , String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getDesignationId(groupId,keyword);
	}
	
	public int addOccupation(ArrayList countryInfo, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return country.addOccupation(countryInfo);
	}
	
	public ArrayList getOccupationId(String groupId, String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getOccupationId(groupId,keyword);
	}
	
	public ArrayList getIndustrySubTypeList(String groupId,String keyword,String industryTypeId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   
		return country.getIndustrySubTypeList(groupId,keyword,industryTypeId); 
	}
	
	public ArrayList getCompanyDocumentUploadList(String groupId,String keyword,String companyTypeId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
   
		return country.getCompanyDocumentUploadList(groupId,keyword,companyTypeId); 
	}
	
	public ArrayList getAnnualTurnOverList(String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return country.getAnnualTurnOverList(groupId);
	}
	
	public ArrayList getGroupAnnualTurnOverList(String groupId, String keyword,Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return country.getGroupAnnualTurnOverList(groupId, keyword);
	}
	
	public ArrayList getSourceOfWealthList(String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return country.getSourceOfWealthList(groupId);
	}
	
	public ArrayList getGroupSourceOfWealthList(String groupId, String keyword,Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return country.getGroupSourceOfWealthList(groupId, keyword);
	}
	
	public ArrayList getCompanyTypeList(String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return country.getCompanyTypeList(groupId);
	}
	
	public ArrayList getGroupCompanyTypeList(String groupId, String keyword,Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return country.getGroupCompanyTypeList(groupId, keyword);
	}
	
	public ArrayList getGroupCountryBankMappingList(ArrayList stateData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getGroupCountryBankMappingList(stateData);
	}
	
	public ArrayList getGroupCountry(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getGroupCountry(groupId);
	}
	
	public ArrayList getPEPCode(String groupId,String id,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getPEPCode(groupId,id);
	}
	
	public ArrayList getRaceCodeList(String groupId, String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getRaceCodeList(groupId,keyword);
	}
	
	public ArrayList getSourceOfFundDtlsList(String groupId, String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getSourceOfFundDtlsList(groupId,keyword);
	}
	
	public ArrayList getResidenceTypeList(String groupId, String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getResidenceTypeList(groupId,keyword);
	}
	
	public ArrayList getGenderList(String groupId, String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getGenderList(groupId,keyword);
	}
	
	public ArrayList getWorkExperienceList(String groupId, String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getWorkExperienceList(groupId,keyword);
	}
	
	public String getCountrySqlDate(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getCountrySqlDate(groupId);
	}
	public ArrayList getStateByCode(String stateCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 
	   return country.getStateByCode(stateCode,groupId);
   }
   
   public ArrayList getValidStateDetails(String countryCode,String stateCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 
	   return country.getValidStateDetails(countryCode,stateCode,groupId);
   }
   
   
   public ArrayList getCityByCode(String cityCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 
	   return country.getCityByCode(cityCode,groupId);
   }
   
   public ArrayList getValidCityDetails(String countryCode,String stateCode,String cityCode, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 
	   return country.getValidCityDetails(countryCode,stateCode,cityCode,groupId);
   }
   
   public ArrayList getIncomeId(String groupId, String income,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

	   return country.getIncomeId(groupId,income);
   }
   
    public ArrayList getCorporate(String groupId , String keyword,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return country.getCorporate(groupId,keyword);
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

       return "CountryHandlerBean -- Stateless Session Bean.";
   }	
}