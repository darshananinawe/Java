package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.WizzFinancialIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class WizzFinancialIntegrationsController implements WebController{

	Context ctx = null;
	WizzFinancialIntegrationsHandler dh = null;	
	
	public void doLookUp() {

		if (dh == null) {
			
			try {
				//ctx = getContextObject(this);
				//dh = (WizzFinancialIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dh = HandlerBeanConfig.get(WizzFinancialIntegrationsHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "WizzFinancialIntegrationsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller
	


	public int insertWizzApiDetails(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.insertWizzApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateWizzApiDetails(ArrayList<String> insData) {

		if (dh == null) {
			doLookUp();
		}
	
		return dh.updateWizzApiDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	// Business Methods for Controller ::

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "WizzFinancialIntegrationsController -- WEB Contoller.";
	}



}
