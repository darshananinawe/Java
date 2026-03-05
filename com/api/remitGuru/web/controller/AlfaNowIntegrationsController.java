package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.naming.Context;

import com.api.remitGuru.component.controller.AlfaNowIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class AlfaNowIntegrationsController implements WebController {

	Context ctx = null;
	AlfaNowIntegrationsHandler dh = null;

	public void doLookUp() {

		if (dh == null) {

			try {
				//ctx = getContextObject(this);
				//dh = (AlfaNowIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(AlfaNowIntegrationsHandler.class);
			} catch (Throwable t) {

				Logger.log("Exception in doLookUp", "AlfaNowIntegrationsController.java", "Controller", t, Logger.ERROR);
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

	public int insertAlfaNowData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertAlfaNowData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateAlfaNowData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateAlfaNowData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getPayoutAgents(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getPayoutAgents(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getPayoutAgentBranches(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getPayoutAgentBranches(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> transactionInitialize(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.transactionInitialize(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> transactionValidation(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.transactionValidation(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> transactionConfirmation(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.transactionConfirmation(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getDisbursementPayoutDetails(String groupId, String rgtn) throws Throwable {

		if (dh == null) {
			doLookUp();
		}

		return dh.getDisbursementPayoutDetails(groupId, rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, String> updateDisbursementPayoutStatus(String groupId, String updatedBy, String rgtn, String statusCode, String statusRemarks, ArrayList recvRequestAltDtlsData) throws Throwable {

		if (dh == null) {
			doLookUp();
		}

		return dh.updateDisbursementPayoutStatus(groupId, updatedBy, rgtn, statusCode, statusRemarks, recvRequestAltDtlsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	public String toString() {
		return "AlfaNowIntegrationsController -- WEB Contoller.";
	}

}
