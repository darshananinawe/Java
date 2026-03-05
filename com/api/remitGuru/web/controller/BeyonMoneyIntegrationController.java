package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.BeyonMoneyIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class BeyonMoneyIntegrationController implements WebController{
	
	Context 		  ctx  	 = null;
	BeyonMoneyIntegrationHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (BeyonMoneyIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(BeyonMoneyIntegrationHandler.class);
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
		
		public int insertBeyonMoneyUpdateSender(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertBeyonMoneyUpdateSender(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateBeyonMoneyUpdateSender(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateBeyonMoneyUpdateSender(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		public int insertBeyonMoneyAuthToken(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertBeyonMoneyAuthToken(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateBeyonMoneyAuthToken(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateBeyonMoneyAuthToken(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
}
