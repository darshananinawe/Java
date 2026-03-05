package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.naming.Context;

import com.api.remitGuru.component.controller.RexIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class RexIntegrationController implements WebController {

	Context ctx = null;
	RexIntegrationHandler dh = null;

	public void doLookUp() {

		if (dh == null) {

			try {
				//ctx = getContextObject(this);
				//dh = (RexIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(RexIntegrationHandler.class);
			} catch (Throwable t) {

				Logger.log("Exception in doLookUp", "RexIntegrationsController.java", "Controller", t, Logger.ERROR);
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

	public int insertRexData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertRexData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateRexData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateRexData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> statusCheck(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.statusCheck(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getExchangeRates(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getExchangeRates(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> authorizeTransaction(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.authorizeTransaction(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> sendTransaction(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.sendTransaction(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	public String toString() {
		return "RexIntegrationsController -- WEB Contoller.";
	}

}
