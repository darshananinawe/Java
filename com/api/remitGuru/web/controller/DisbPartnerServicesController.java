package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.DisbPartnerServicesHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class DisbPartnerServicesController implements WebController {

	Context ctx = null;
	DisbPartnerServicesHandler dh = null;

	public void doLookUp() {

		if (dh == null) {

			try {
				//ctx = getContextObject(this);
				//dh = (DisbPartnerServicesHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(DisbPartnerServicesHandler.class);
			} catch (Throwable t) {

				Logger.log("Exception in doLookUp", "AlfaNowIntegrationsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}

	// Business Methods for Controller

	public ArrayList getQuoteDetails(ArrayList data) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.getQuoteDetails(data, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList processDisbursementAtTxnBooking(String groupId, String rgtn, String apiType) throws Throwable {
		if (dh == null) {
			doLookUp();
		}
		return dh.processDisbursementAtTxnBooking(groupId, rgtn, apiType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	// Business Methods for Controller

	public String toString() {
		return "DisbPartnerServicesController -- WEB Contoller.";
	}

}
