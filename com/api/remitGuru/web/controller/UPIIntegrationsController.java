package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.naming.Context;

import com.api.remitGuru.component.controller.UPIIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class UPIIntegrationsController implements WebController {

	Context ctx = null;
	UPIIntegrationsHandler dh = null;

	public void doLookUp() {

		if (dh == null) {

			try {
				//ctx = getContextObject(this);
				//dh = (UPIIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(UPIIntegrationsHandler.class);
			} catch (Throwable t) {

				Logger.log("Exception in doLookUp", "UPIIntegrationsController.java", "Controller", t, Logger.ERROR);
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

	public int insertUPIData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertUPIData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateUPIData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateUPIData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> oauth2ClientHandshake(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.oauth2ClientHandshake(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getAccessToken(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getAccessToken(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> refreshToken(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.refreshToken(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> checkVPA(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.checkVPA(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getBankList(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getBankList(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public Map<String, Object> verifyVPAUsingLastMilesAPI(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.verifyVPAUsingLastMilesAPI(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	

//	public Map<String, Object> getAccountNumberListFromMobileNumberForM2P(ArrayList data) throws Throwable {
//		if (dh == null) {
//			doLookUp();
//		}
//		return dh.getAccountNumberListFromMobileNumberForM2P(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
//	}
//
//	public Map<String, Object> m2pPayTransaction(ArrayList data) throws Throwable {
//		if (dh == null) {
//			doLookUp();
//		}
//		return dh.m2pPayTransaction(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
//	}
//
//	public Map<String, Object> transactionStatusEnquiry(ArrayList data) throws Throwable {
//		if (dh == null) {
//			doLookUp();
//		}
//		return dh.transactionStatusEnquiry(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
//	}

	// Business Methods for Controller

	/**
	 * Used to print the String representation of this object.
	 */
	public String toString() {
		return "UPIIntegrationsController -- WEB Contoller.";
	}

}
