package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.AccessApiIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class AccessApiIntegrationsController implements WebController {

	Context ctx = null;
	AccessApiIntegrationsHandler dh = null;

	public void doLookUp() {

		if (dh == null) {

			try {
				//ctx = getContextObject(this);
				//dh = (AccessApiIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				
				dh = HandlerBeanConfig.get(AccessApiIntegrationsHandler.class);
			} catch (Throwable t) {

				Logger.log("Exception in doLookUp", "AccessApiIntegrationsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}

	// Business Methods for Controller

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName) throws Throwable {

		if (dh == null) {
			doLookUp();
		}

		return dh.getApiPropDetails(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertAccessApiCountries(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertAccessApiCountries(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAccessApiCountries(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateAccessApiCountries(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertAccessApiCountryBanks(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertAccessApiCountryBanks(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAccessApiCountryBanks(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateAccessApiCountryBanks(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertAccessApiNameEnquiry(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertAccessApiNameEnquiry(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAccessApiNameEnquiry(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateAccessApiNameEnquiry(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertExtBankReqTxnDetails(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertExtBankReqTxnDetails(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertExtBankReqFailTxnDetails(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertExtBankReqFailTxnDetails(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTfpinRelease(String groupId, String tfpin) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateTfpinRelease(groupId,tfpin, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkDuplicateTxnRecvExists(String groupId, String extTxnId) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.checkDuplicateTxnRecvExists(groupId,extTxnId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertAccessApiAddPayment(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertAccessApiAddPayment(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAccessApiAddPayment(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateAccessApiAddPayment(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int insertAccessFetchTransactions(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertAccessFetchTransactions(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAccessFetchTransactions(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateAccessFetchTransactions(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertAccessTransactionStatus(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertAccessTransactionStatus(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAccessTransactionStatus(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateAccessTransactionStatus(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertAccessApiPaymntFee(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertAccessApiPaymentFee(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateAccessApiPaymentFee(ArrayList accessData) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateAccessApiPaymentFee(accessData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
}
