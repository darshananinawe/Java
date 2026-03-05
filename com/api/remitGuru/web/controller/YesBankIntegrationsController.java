package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.YesBankIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class YesBankIntegrationsController implements WebController {
	
	Context 		  ctx  	 = null;
	YesBankIntegrationsHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (YesBankIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(YesBankIntegrationsHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "IntegrationsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller

	public HashMap<String,String> getApiPropDetails(String groupId, String apiName) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.getApiPropDetails(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertSaveRemitDetails(ArrayList insData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertSaveRemitDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSaveRemitDetails(ArrayList insData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateSaveRemitDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertTxnDetails(ArrayList insData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertTxnDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTxnDetails(ArrayList insData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateTxnDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updateCheckTxnDetails(ArrayList insData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateCheckTxnDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateRemitterStatusDetails(ArrayList insData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updateRemitterStatusDetails(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public int updatePaymentNotificationDtls(ArrayList insData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.updatePaymentNotificationDtls(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertYesBankTransactionDtls(ArrayList insData) throws Throwable {     

		if (tfh == null) {
			doLookUp();
		}
	
		return tfh.insertYesBankTransactionDtls(insData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "YesBankIntegrationsController -- WEB Contoller.";
	}
}
