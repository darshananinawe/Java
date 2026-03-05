package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.naming.Context;

import com.api.remitGuru.component.controller.KiaIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class KiaIntegrationsController implements WebController {

	Context ctx = null;
	KiaIntegrationsHandler dh = null;

	public void doLookUp() {

		if (dh == null) {

			try {
				//ctx = getContextObject(this);
				//dh = (KiaIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(KiaIntegrationsHandler.class); // here class name should be handlername.class
			} catch (Throwable t) {

				Logger.log("Exception in doLookUp", "KiaIntegrationsController.java", "Controller", t, Logger.ERROR);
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

	public int insertKiaData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.insertKiaData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateKiaData(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.updateKiaData(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> getAccessToken(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getAccessToken(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public Map<String, Object> scanIndividual(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.scanIndividual(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	public String toString() {
		return "KiaIntegrationsController -- WEB Contoller.";
	}

}
