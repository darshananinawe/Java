/*
 * @(#)CountryController.java	29-Mar-2012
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

import com.api.remitGuru.component.controller.CountryHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			CountryController

*  Class Description:	This class acts as a <b>Web Controller</b> for Country, forwards any request to SessionBean.

*  Methods List:        

    public int addCountry(ArrayList countryInfo);
	
	public int checkCountryExists(String countryCode);
	
	public ArrayList getCountryList();
	
	public ArrayList getCountryDetails(String countryCode);
	
	public int modifyCountry(ArrayList formData);
	
	public int addCountryCurrency(ArrayList countryInfo);
	
	public int checkCountryCurrencyExists(String countryCode, String currencyCode);
	
	public ArrayList getCountryCurrencyList();
	
	public ArrayList getActiveStateList(String countryCode);
	
	public ArrayList getActiveCountriesList();
	
	public ArrayList getActiveCityList(String countryCode, String state);
	
	public int addState(ArrayList stateInfo);
	
	public int checkStateExists(String countryCode);
	
	public ArrayList getCountryPhoneCode();
	
	public ArrayList getNationalityList(String groupId);
	
	public ArrayList getCitizenshipList(String groupId, String keyword);

    public ArrayList getCountryCurrency(String groupId);
    
    public ArrayList getRecvCountryCurrency(String groupId);
    
    public ArrayList getStateDetails(String countryCode);
    
    public ArrayList getStateDetails(String countryCode, String state);
    
    public int modifyState(ArrayList formData);
    
    public ArrayList getActiveStateDetails(String countryCode);
    
    public ArrayList getStateCityList(String countryCode);
    
    public ArrayList getStateCityDetails(String countryCode,String state);
    
    public ArrayList getCurrencyDetails(String groupId,String countryCode,String sendRecvFlag);
	

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addCountryAction.jsp

*  Version:				1.00, 30-Mar-2012

*  Author:				shankar  
*  
*/
public class CountryController implements WebController {
	
	Context 		ctx  	= null;
	CountryHandler	ch 		= null;	

	public void doLookUp() {

		if (ch == null) {
			
			try {
				//ctx = getContextObject(this);
				//ch = (CountryHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				 ch = HandlerBeanConfig.get(CountryHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "CountryController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table Country
	 * 
 	 */
	
	public int addCountry(ArrayList countryInfo) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.addCountry(countryInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkCountryExists(String countryCode, String groupId) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.checkCountryExists(countryCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCountryList(String groupId) throws Throwable{
	
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getCountryList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCountryDetails(String countryCode, String groupId) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getCountryDetails(countryCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getValidWalletDtls(String walletName, String countryCode, String currencyCode ,String groupId) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getValidWalletDtls(walletName,countryCode,currencyCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCityDetails(String countryCode,String stateCode, String cityCode, String groupId) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getCityDetails(countryCode,stateCode,cityCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyCountry(ArrayList formData) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.modifyCountry(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());	
	}
	
	 public int addCountryCurrency(ArrayList countryInfo) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.addCountryCurrency(countryInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
		
	 public int checkCountryCurrencyExists(String countryCode, String currencyCode, String groupId) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.checkCountryCurrencyExists(countryCode, currencyCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
		
	 public ArrayList getCountryCurrencyList(String groupId) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getCountryCurrencyList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getSendingCountryList(String groupId) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getSendingCountryList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getAllCountryList(String groupId,String keyword) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getAllCountryList(groupId,keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getGroupCountryCurrency(String groupId,String keyword) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getGroupCountryCurrency(groupId,keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getCountryLocationData(String groupId,String countryCode) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getCountryLocationData(groupId,countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getActiveStateList(String countryCode, String groupId) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getActiveStateList(countryCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }

	 public ArrayList getActiveCountriesList(String groupId) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getActiveCountriesList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }

	 public ArrayList getActiveCityList(String countryCode, String state, String groupId, String keyword) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getActiveCityList(countryCode, state, groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getActiveTownsList(String countryCode, String state, String groupId, String city,String keyword) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getActiveTownsList(countryCode, state, groupId, city,keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }

	 public int addState(ArrayList stateInfo) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.addState(stateInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }

	 public int checkStateExists(String countryCode, String stateCode, String groupId) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.checkStateExists(countryCode, stateCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getStateDtls(String recvCountryCode, String groupId, String stateCode) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getStateDtls(recvCountryCode, groupId,stateCode, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getCityDtls(String groupId, String cityCode, String recvState, String recvCountry) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getCityDtls(groupId, cityCode, recvState, recvCountry, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getCountryPhoneCode(String groupId, String keyword) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getCountryPhoneCode(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }

	 public ArrayList getCountryDetail(String groupId, String countryCode) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getCountryDetail(groupId, countryCode, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }

	 public ArrayList getNationalityList(String groupId, String keyword) throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getNationalityList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getCitizenshipList(String groupId, String keyword)throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getCitizenshipList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }

	 public ArrayList getCountryCurrency(String groupId)throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getCountryCurrency(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getRecvCountryCurrency(String groupId)throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getRecvCountryCurrency(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getStateDetails(ArrayList stateData)throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getStateDetails(stateData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getStateDetails(String countryCode, String state, String groupId)throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getStateDetails(countryCode, state,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public int modifyState(ArrayList formData)throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.modifyState(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getActiveStateDetails(String countryCode, String groupId)throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getActiveStateDetails(countryCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getStateCityList(String countryCode, String groupId)throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getStateCityList(countryCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }
	 
	 public ArrayList getStateCityDetails(String countryCode,String state, String groupId)throws Throwable{
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getStateCityDetails(countryCode,state,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	 }

	 public ArrayList getCurrencyDetails(String groupId,String countryCode,String sendRecvFlag)throws Throwable {
		 
		 if (ch == null) {
				doLookUp();
			}
			
			return ch.getCurrencyDetails(groupId,countryCode,sendRecvFlag, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		 
	 }

	public ArrayList getMobileCountryCode(String sendCountryCode,String groupId)throws Throwable {
		 
		 if (ch == null) {
				doLookUp();
			}
			
			return ch.getMobileCountryCode(sendCountryCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		 
	 }
	
	public ArrayList getIndustryList(String groupId,String keyword,String professionId)throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getIndustryList(groupId, keyword,professionId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	
	public ArrayList getProfessionList(String groupId,String keyword)throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getProfessionList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	
	public ArrayList getPepList(String groupId) {
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getPepList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDesignation(String groupId , String keyword)throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getDesignation(groupId ,keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}

	public ArrayList getPep(String groupId,String pepCode)  {
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getPep(groupId,pepCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getProfession(String groupId,String profCode)  {
			
			if (ch == null) {
				doLookUp();
			}
			
			return ch.getProfession(groupId,profCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
	
	public ArrayList getBusiness(String groupId,String busCode)  {
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getBusiness(groupId,busCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getIndustry(String groupId,String indsCode)  {
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getIndustry(groupId,indsCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getStateCodeDetails(String countryCode, String stateCode, String groupId)throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getStateCodeDetails(countryCode, stateCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	public ArrayList getStateCodeDetailsFRM(String countryCode, String stateCode, String groupId)throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getStateCodeDetailsFRM(countryCode, stateCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "CountryController -- WEB Controller.";
	}

	public ArrayList getBusinessList(ArrayList businessData) {
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getBusinessList(businessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getOccupationList(String groupId, String keyword) {
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getOccupationList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getIncomeList(String groupId) {
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getIncomeList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCountriesList(String groupId, String keyword) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getCountriesList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	
	public ArrayList checkIndustryBusinessMap(ArrayList businessData) {
		if (ch == null) {
			doLookUp();
		}
		
		return ch.checkIndustryBusinessMap(businessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getCountryCount(String groupId) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getCountryCount(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	
	public ArrayList getDesignationCode(String groupId,String id)  {
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getDesignationCode(groupId,id, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBusinessCode(String groupId,String id)  {
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getBusinessCode(groupId,id, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getIndustryCode(String groupId,String id)  {
	
	if (ch == null) {
		doLookUp();
	}
	
		return ch.getIndustryCode(groupId,id, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getProfessionCode(String groupId,String id)  {
	
	if (ch == null) {
		doLookUp();
	}
	
		return ch.getProfessionCode(groupId,id, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getProfessionById(String groupId,String id)  {
		
		if (ch == null) {
			doLookUp();
		}
		
			return ch.getProfessionById(groupId,id, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
	
	public ArrayList getDesignationId(String groupId , String keyword)throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getDesignationId(groupId ,keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	

	public int addOccupation(ArrayList countryInfo) throws Throwable {
		if (ch == null) {
			doLookUp();
		}
		return ch.addOccupation(countryInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getOccupationId(String groupId, String keyword) {
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getOccupationId(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getIndustrySubTypeList(String groupId,String keyword,String industryTypeId)throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getIndustrySubTypeList(groupId, keyword,industryTypeId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	
	public ArrayList getCompanyDocumentUploadList(String groupId,String keyword,String companyTypeId)throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getCompanyDocumentUploadList(groupId, keyword,companyTypeId, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	
	public ArrayList getAnnualTurnOverList(String groupId)throws Throwable {     

		if (ch == null) {
			doLookUp();
		}
	
		return ch.getAnnualTurnOverList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupAnnualTurnOverList(String groupId, String keyword)throws Throwable {     

		if (ch == null) {
			doLookUp();
		}
	
		return ch.getGroupAnnualTurnOverList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCompanyTypeList(String groupId)throws Throwable {     

		if (ch == null) {
			doLookUp();
		}
	
		return ch.getCompanyTypeList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCompanyTypeList(String groupId, String keyword)throws Throwable {     

		if (ch == null) {
			doLookUp();
		}
	
		return ch.getGroupCompanyTypeList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSourceOfWealthList(String groupId)throws Throwable {     

		if (ch == null) {
			doLookUp();
		}
	
		return ch.getSourceOfWealthList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupSourceOfWealthList(String groupId, String keyword)throws Throwable {     

		if (ch == null) {
			doLookUp();
		}
	
		return ch.getGroupSourceOfWealthList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public ArrayList getGroupCountryBankMappingList(ArrayList stateData)throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getGroupCountryBankMappingList(stateData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	
	public ArrayList getGroupCountry(String groupId) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getGroupCountry(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getPEPCode(String groupId,String id)  {
		
		if (ch == null) {
			doLookUp();
		}
		
			return ch.getPEPCode(groupId,id, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRaceCodeList(String groupId, String keyword) {
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getRaceCodeList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSourceOfFundDtlsList(String groupId, String keyword) {
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getSourceOfFundDtlsList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getResidenceTypeList(String groupId, String keyword) {
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getResidenceTypeList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getGenderList(String groupId, String keyword) {
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getGenderList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getWorkExperienceList(String groupId, String keyword) {
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getWorkExperienceList(groupId, keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getCountrySqlDate(String groupId) {
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getCountrySqlDate(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getStateByCode(String stateCode, String groupId) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getStateByCode(stateCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getValidStateDetails(String countryCode,String stateCode, String groupId) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getValidStateDetails(countryCode,stateCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getCityByCode(String cityCode, String groupId) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getCityByCode(cityCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getValidCityDetails(String countryCode,String stateCode,String cityCode, String groupId) throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getValidCityDetails(countryCode,stateCode,cityCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getIncomeId(String groupId, String income) {
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getIncomeId(groupId, income, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCorporate(String groupId , String keyword)throws Throwable{
		
		if (ch == null) {
			doLookUp();
		}
		
		return ch.getCorporate(groupId ,keyword, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
}