package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.naming.Context;

import com.api.remitGuru.component.controller.TreasuryRateIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class TreasuryRateIntegrationsController implements WebController {

	Context ctx = null;
	TreasuryRateIntegrationsHandler dh = null;

	public void doLookUp() {

		if (dh == null) {

			try {
				//ctx = getContextObject(this);
				//dh = (TreasuryRateIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(TreasuryRateIntegrationsHandler.class);
			} catch (Throwable t) {

				Logger.log("Exception in doLookUp", "TreasuryRateIntegrationsController.java", "Controller", t, Logger.ERROR);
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

	public int insertTreasuryRateData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertTreasuryRateData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateTreasuryRateData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateTreasuryRateData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getRateDetails(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getRateDetails(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	public String toString() {
		return "TreasuryRateIntegrationsController -- WEB Contoller.";
	}

}
