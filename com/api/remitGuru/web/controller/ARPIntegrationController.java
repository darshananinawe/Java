package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.controller.ARPIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class ARPIntegrationController implements WebController {

	ARPIntegrationHandler yh = null;
	 
	public void doLookUp() {

		if (yh == null) {
			
			try {
				//ctx = getContextObject(this);
				//yh = (ARPIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				yh = HandlerBeanConfig.get(ARPIntegrationHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "SwiftXIntegrationController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller
	public HashMap<String, String> getApiPropDetails(String groupId, String apiName) {
	if (yh == null) {
		doLookUp();
	}

	return yh.getApiPropDetails(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
    }
	
	public int insertArpCreateQuote(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertArpCreateQuote(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateArpCreateQuote(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateArpCreateQuote(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertArpTransaction(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertArpTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateArpTransaction(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateArpTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertArpTransactionStatus(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertArpTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateArpTransactionStatus(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateArpTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertCreateRecipientDtls(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertCreateRecipientDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateArpCreateRecipient(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateArpCreateRecipient(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertArpQuoteTxnDetails(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertArpQuoteTxnDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateTransactionStatus(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateArpi2cDataAndStatusCode(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateArpi2cDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateARPCancelTxn(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateARPCancelTxn(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateArpBenefitDataAndStatusCode(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateArpBenefitDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertArpTransactionDtls(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertArpTransactionDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
		
}
