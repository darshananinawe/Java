package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.HblIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class HblIntegrationController implements WebController{
	
	Context 		  ctx  	 = null;
	HblIntegrationHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (HblIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(HblIntegrationHandler.class); // here class name should be handlername.class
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
		
		public int insertHblFetchAccountTitle(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertHblFetchAccountTitle(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHblFetchAccountTitle(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHblFetchAccountTitle(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertHblTransactionStatus(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertHblTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHblTransactionStatus(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHblTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertHblCancelTransaction(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertHblCancelTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHblCancelTransaction(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHblCancelTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertHblCreateTransaction(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertHblCreateTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHblCreateTransaction(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHblCreateTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHblTransactionDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHblTransactionDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertHblTransactionDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertHblTransactionDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHbli2cDataAndStatusCode(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHbli2cDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHblBenefitDataAndStatusCode(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHblBenefitDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHblCancelTxn(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHblCancelTxn(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
}
