package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.SwiftXIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class SwiftXIntegrationController implements WebController {
	Context ctx  = null;
	 SwiftXIntegrationHandler yh = null;
	 

	public void doLookUp() {

		if (yh == null) {
			
			try {
				//ctx = getContextObject(this);
				//yh = (SwiftXIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				yh = HandlerBeanConfig.get(SwiftXIntegrationHandler.class);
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
	
	public int insertSwiftXCreateQuote(ArrayList exRateData) throws Throwable {     

		if (yh == null) {
			doLookUp();
		}
	
		return yh.insertSwiftXCreateQuote(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSwiftXCreateQuote(ArrayList exRateData) throws Throwable {     

		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateSwiftXCreateQuote(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertSwiftXPayment(ArrayList exRateData) throws Throwable {     

		if (yh == null) {
			doLookUp();
		}
		return yh.insertSwiftXPayment(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSwiftXPayment(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateSwiftXPayment(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertSwiftXPaymentStatus(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertSwiftXPaymentStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSwiftXPaymentStatus(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateSwiftXPaymentStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertSwiftXQuoteTxnDetails(ArrayList txnData) throws Throwable {     

		if (yh == null) {
			doLookUp();
		}
		return yh.insertSwiftXQuoteTxnDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSwiftXTransactionStatus(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateSwiftXTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSwiftXi2cDataAndStatusCode(ArrayList exRateData) throws Throwable {     

		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateSwiftXi2cDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSwiftXBenefitDataAndStatusCode(ArrayList exRateData) throws Throwable {     

		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateSwiftXBenefitDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateSwiftXCancelTxn(ArrayList exRateData) throws Throwable {     

		if (yh == null) {
			doLookUp();
		}
	
		return yh.updateSwiftXCancelTxn(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
		
}
