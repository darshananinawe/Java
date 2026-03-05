package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.TabapayIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class TabapayIntegrationController implements WebController{
	
	Context 		  ctx  	 = null;
	TabapayIntegrationHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (TabapayIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(TabapayIntegrationHandler.class);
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
		
		public int insertTabapayQueryCard(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertTabapayQueryCard(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateTabapayQueryCard(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateTabapayQueryCard(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertTabapayCreateAccountCard(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertTabapayCreateAccountCard(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateTabapayCreateAccountCard(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateTabapayCreateAccountCard(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertTabapaySecureInitialize(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertTabapaySecureInitialize(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateTabapaySecureInitialize(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateTabapaySecureInitialize(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertTabapaySecureLookup(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertTabapaySecureLookup(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateTabapaySecureLookup(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateTabapaySecureLookup(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertTabapaySecureAuthenticate(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertTabapaySecureAuthenticate(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateTabapaySecureAuthenticate(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateTabapaySecureAuthenticate(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
}
