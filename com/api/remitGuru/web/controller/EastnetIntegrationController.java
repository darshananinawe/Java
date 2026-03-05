package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.EastnetIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class EastnetIntegrationController implements WebController{
	
	Context 		  ctx  	 = null;
	EastnetIntegrationHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (EastnetIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(EastnetIntegrationHandler.class); // here class name should be handlername.class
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
		
		public int insertEastnetTransactionStatus(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertEastnetTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateEastnetTransactionStatus(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEastnetTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertEastnetCreateTransaction(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertEastnetCreateTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		

		public int updateEastnetCreateTransaction(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEastnetCreateTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertEastnetCreateTransactionOffline(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertEastnetCreateTransactionOffline(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		

		public int updateEastnetCreateTransactionOffline(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEastnetCreateTransactionOffline(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public String getAmlAndComplianceTxnAction(String groupId, String isAml , String isCompliance)throws Throwable {
			
			if (tfh == null) {
				doLookUp();
			}
			
			return tfh.getAmlAndComplianceTxnAction(groupId,isAml,isCompliance, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
}
