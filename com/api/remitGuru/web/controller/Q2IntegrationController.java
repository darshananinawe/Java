package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.naming.Context;

import com.api.remitGuru.component.controller.Q2IntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class Q2IntegrationController implements WebController {

	Context ctx = null;
	Q2IntegrationHandler dh = null;

	public void doLookUp() {

		if (dh == null) {

			try {
				//ctx = getContextObject(this);
				//dh = (Q2IntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(Q2IntegrationHandler.class);
			} catch (Throwable t) {

				Logger.log("Exception in doLookUp", "Q2IntegrationsController.java", "Controller", t, Logger.ERROR);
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

	public int insertQ2Data(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertQ2Data(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateQ2Data(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateQ2Data(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getAccessToken(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getAccessToken(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getAccountList(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getAccountList(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> addFundsTransfer(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.addFundsTransfer(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateQ2TransactionDetails(ArrayList updData) throws Throwable {

		if (dh == null) {
			doLookUp();
		}

		return dh.updateQ2TransactionDetails(updData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	public String toString() {
		return "Q2IntegrationsController -- WEB Contoller.";
	}

}
