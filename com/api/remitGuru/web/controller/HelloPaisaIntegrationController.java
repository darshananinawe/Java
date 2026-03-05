package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.HelloPaisaIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class HelloPaisaIntegrationController implements WebController{
	
	Context 		  ctx  	 = null;
	HelloPaisaIntegrationHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (HelloPaisaIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(HelloPaisaIntegrationHandler.class); // here class name should be handlername.class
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
		
		public int insertHelloPaisaGetRate(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertHelloPaisaGetRate(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHelloPaisaGetRate(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHelloPaisaGetRate(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertHelloPaisaCreateQuote(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertHelloPaisaCreateQuote(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHelloPaisaCreateQuote(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHelloPaisaCreateQuote(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}

		
		public int insertHelloPaisaTransactionStatus(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertHelloPaisaTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHelloPaisaTransactionStatus(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHelloPaisaTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertHelloPaisaTransactionDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertHelloPaisaTransactionDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHelloPaisaCancelTxn(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHelloPaisaCancelTxn(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHelloPaisaConfirmTxnDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHelloPaisaConfirmTxnDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHelloPaisai2cDataAndStatusCode(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHelloPaisai2cDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateHelloPaisaBenefitDataAndStatusCode(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateHelloPaisaBenefitDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
}
