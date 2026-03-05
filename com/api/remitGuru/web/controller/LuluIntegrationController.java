package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.naming.Context;

import com.api.remitGuru.component.controller.LuluIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class LuluIntegrationController implements WebController {

	Context ctx = null;
	LuluIntegrationHandler dh = null;

	public void doLookUp() {

		if (dh == null) {

			try {
				//ctx = getContextObject(this);
				//dh = (LuluIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(LuluIntegrationHandler.class);
			} catch (Throwable t) {

				Logger.log("Exception in doLookUp", "LuluIntegrationsController.java", "Controller", t, Logger.ERROR);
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

	public int insertLuluData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertLuluData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateLuluData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateLuluData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getAccessToken(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getAccessToken(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getCodes(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getCodes(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> onBoarding(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.onBoarding(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getServiceCorridor(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getServiceCorridor(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getRates(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getRates(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getMasterBanks(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getMasterBanks(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getMasterBranches(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getMasterBranches(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> createTransaction(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.createTransaction(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> createQuote(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.createQuote(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> confirmTransaction(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.confirmTransaction(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> uaepassPresentation(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.uaepassPresentation(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> lookup(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.lookup(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> checkAvailablity(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.checkAvailablity(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> enquireTransaction(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.enquireTransaction(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public Map<String, Object> getLuluAPIDetails(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getLuluAPIDetails(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getLuluCustomerNumber(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getLuluCustomerNumber(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateLuluTransactionDetails(ArrayList updData) throws Throwable {

		if (dh == null) {
			doLookUp();
		}

		return dh.updateLuluTransactionDetails(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> requestEkyc(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.requestEkyc(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> lookupV2(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.lookupV2(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public Map<String, Object> onBoardingV2(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.onBoardingV2(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	public String toString() {
		return "LuluIntegrationsController -- WEB Contoller.";
	}

}
