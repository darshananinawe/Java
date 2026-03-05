package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import javax.naming.Context;
import com.api.remitGuru.component.controller.TerrapayIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class TerrapayIntegrationController implements WebController{
	
	Context 		  ctx  	 = null;
	TerrapayIntegrationHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (TerrapayIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(TerrapayIntegrationHandler.class);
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
		
		public int insertAccountStatus(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertAccountStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateAccountStatus(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateAccountStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertQuoteDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertQuoteDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertTerrapayFetchRateDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertTerrapayFetchRateDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateTerrapayFetchRateDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateTerrapayFetchRateDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateQuoteDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateQuoteDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertTransactionDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertTransactionDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateTransactionDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateTransactionDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateViewTransactionDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateViewTransactionDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertCancelTxnReqDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertCancelTxnReqDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateCancelTxnReqDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateCancelTxnReqDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		
		public int insertTerrapayQuoteTxnDetails(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertTerrapayQuoteTxnDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateTerrapayTransactionDetails(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateTerrapayTransactionDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateTerrapayi2cDataAndStatusCode(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateTerrapayi2cDataAndStatusCode(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateTerrapayBenefitDataAndStatusCode(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateTerrapayBenefitDataAndStatusCode(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		
		public int updateTerrapayCancelTxn(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateTerrapayCancelTxn(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateTerrapayTxnStatus(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateTerrapayTxnStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
}
