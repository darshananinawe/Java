package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import javax.naming.Context;

import com.api.remitGuru.component.controller.BeneValidationIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class BeneValidationIntegrationController implements WebController{
	
	Context 		  ctx  	 = null;
	BeneValidationIntegrationHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (BeneValidationIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(BeneValidationIntegrationHandler.class);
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
		
		public int insertNameMatchWithPercentage(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertNameMatchWithPercentage(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateNameMatchWithPercentage(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateNameMatchWithPercentage(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertIMPSNameEquiry(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertIMPSNameEquiry(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateIMPSNameEquiry(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateIMPSNameEquiry(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertUpiValidationData(ArrayList<String> exrateData) {
			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertUpiValidationData(exrateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}

		

		public int updateUpiValidationData(ArrayList<String> exrateData) {

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUpiValidationData(exrateData,new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		

}

