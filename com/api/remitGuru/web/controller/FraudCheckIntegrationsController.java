package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.naming.Context;

import com.api.remitGuru.component.controller.FraudCheckIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class FraudCheckIntegrationsController implements WebController {

	Context ctx = null;
	FraudCheckIntegrationsHandler dh = null;

	public void doLookUp() {

		if (dh == null) {

			try {
				//ctx = getContextObject(this);
				//dh = (FraudCheckIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(FraudCheckIntegrationsHandler.class); // here class name should be handlername.class
			} catch (Throwable t) {

				Logger.log("Exception in doLookUp", "FraudCheckIntegrationsController.java", "Controller", t, Logger.ERROR);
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

	public int insertFraudCheckData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertFraudCheckData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateFraudCheckData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateFraudCheckData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> transactionCheck(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.transactionCheck(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> transactionUpdate(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.transactionUpdate(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	public String toString() {
		return "FraudCheckIntegrationsController -- WEB Contoller.";
	}

}
