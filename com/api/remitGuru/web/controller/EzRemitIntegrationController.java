package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.EzRemitIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class EzRemitIntegrationController implements WebController{
	
	Context 		  ctx  	 = null;
	EzRemitIntegrationHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (EzRemitIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(EzRemitIntegrationHandler.class); // here class name should be handlername.class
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
		
		public int insertEzRemitGetQuote(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertEzRemitGetQuote(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateEzRemitGetQuote(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEzRemitGetQuote(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		public int insertEzRemitTransactionDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertEzRemitTransactionDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateEzRemitTransactionDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEzRemitTransactionDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertEzRemitCreateTransaction(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertEzRemitCreateTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		

		public int updateEzRemitCreateTransaction(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEzRemitCreateTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertEzRemitAuthoriseOrRejectTxn(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertEzRemitAuthoriseOrRejectTxn(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateEzRemitAuthoriseOrRejectTxn(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEzRemitAuthoriseOrRejectTxn(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateEzRemitConfirmTxnDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEzRemitConfirmTxnDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		public int insertEZRMoneyTransactionDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertEZRMoneyTransactionDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		public int updateEzRemitCancelTransactionDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEzRemitCancelTransactionDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateEzRemiti2cDataAndStatusCode(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEzRemiti2cDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateEzRemitBenefitDataAndStatusCode(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEzRemitBenefitDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		public int insertEzRemitIndicativeRate(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertEzRemitIndicativeRate(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateEzRemitIndicativeRate(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEzRemitIndicativeRate(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertEzRemitCatalogDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertEzRemitCatalogDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateEzRemitCatalogDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEzRemitCatalogDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertEzRemitRelationshipList(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertEzRemitRelationshipList(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateEzRemitRelationshipList(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateEzRemitRelationshipList(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
}
