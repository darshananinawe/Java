package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.IPQSIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class IPQSIntegrationController implements WebController{
	
	Context 		  ctx  	 = null;
	IPQSIntegrationHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (IPQSIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(IPQSIntegrationHandler.class); // here class name should be handlername.class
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
		
		public int insertIPQSPhoneNumberValidation(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertIPQSPhoneNumberValidation(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateIPQSPhoneNumberValidation(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateIPQSPhoneNumberValidation(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertIPQSEmailVerification(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertIPQSEmailVerification(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateIPQSEmailVerification(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateIPQSEmailVerification(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		
}
