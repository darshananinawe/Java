package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.EquitasIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class EquitasIntegrationsController implements WebController{
	
	Context 		ctx  		= null;
	EquitasIntegrationsHandler	dh 		= null;	
	
	public void doLookUp() {

		if (dh == null) {
			
			try {
				//ctx = getContextObject(this);
				//dh = (EquitasIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(EquitasIntegrationsHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "EquitasIntegrationsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller
	
	public int deleteAccessTokenData(ArrayList<String> insData) {
		
		if (dh == null) {
			doLookUp();
		}
	
		return dh.deleteAccessTokenData(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertEquitasApiDetails(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertEquitasApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateEquitasApiDetails(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateEquitasApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateEquitasCustDetails(ArrayList<String> custReqData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateEquitasCustDetails(custReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateEquitasStatusApiDetails(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateEquitasStatusApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertEquitasStatusApiDetails(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertEquitasStatusApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateTxnCloseStatus(ArrayList<String> updData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateTxnCloseStatus(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateTxnCompleteStatus(ArrayList<String> updData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateTxnCompleteStatus(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList checkEquitasCustomerRegistration(ArrayList<String> selData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.checkEquitasCustomerRegistration(selData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAvgMonthlyBalanceData(ArrayList customerData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateAvgMonthlyBalanceData(customerData, new EJBThreadUtil().getThreadRequestAttributesAsMap()); 
	}
	
	public ArrayList getTransactionDtl(String groupId, String loginId, String rgtn)throws Throwable {     

		if (dh == null) {
			doLookUp();
		}

		return dh.getTransactionDtl(groupId,loginId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDealTransactionDetails(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getDealTransactionDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getMarketingHoursTime(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getMarketingHoursTime(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDealId(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertDealId(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDealStatusRecord(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getDealStatusRecord(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDealStatusRecord(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateDealStatusRecord(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	
	public ArrayList getDealCreationTimeStamp(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getDealCreationTimeStamp(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}		
	
	public int insertHoldMarkingData(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertHoldMarkingData(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getHoldMarkingData(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getHoldMarkingData(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getCustomerFetchStatus(ArrayList<String> custData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getCustomerFetchStatus(custData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getStatusRecordHoldAML(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getStatusRecordHoldAML(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getAmlDetailsByRgtn(ArrayList<String> amlSearchData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getAmlDetailsByRgtn(amlSearchData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertAmlDetails(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertAmlDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAlmStatusDetails(ArrayList<String> updData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateAlmStatusDetails(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateAlmDetails(ArrayList<String> updData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateAlmDetails(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAmlDetails(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getAmlDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDealData(ArrayList<String> dealReqData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getDealData(dealReqData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserRecord(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getUserRecord(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserDetailsBene(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getUserDetailsBene(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSpotRateDate(ArrayList<String> spotDateReq) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getSpotRateDate(spotDateReq, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getReceiverRecords(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getReceiverRecords(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSenderRecords(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getSenderRecords(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserDataInfo(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getUserDataInfo(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getFrmTransactionRecords(ArrayList<String> selData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getFrmTransactionRecords(selData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getClientApiData(ArrayList<String> selData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getClientApiData(selData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCustomerValidationData(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getCustomerValidationData(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updatePanDetails(ArrayList<String> updData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updatePanDetails(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getLastLoginTsData(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getLastLoginTsData(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList getEquitasTokenFromDB(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getEquitasTokenFromDB(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateAccessTokenInDB(ArrayList<String> updData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateAccessTokenInDB(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getOtpAttemptDetails(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.getOtpAttemptDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public int resetOtpAttempt(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.resetOtpAttempt(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertOrUpdateOtpAttempt(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertOrUpdateOtpAttempt(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getMakerCheckerRecord(String groupId, String custId, String rgtn)throws Throwable {     

		if (dh == null) {
			doLookUp();
		}

		return dh.getMakerCheckerRecord(groupId,custId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	// Business Methods for Controller ::

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "EquitasIntegrationsController -- WEB Contoller.";
	}

}
