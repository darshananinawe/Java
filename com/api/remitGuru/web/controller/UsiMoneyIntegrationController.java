package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.UsiMoneyIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class UsiMoneyIntegrationController implements WebController{
	
	Context 		  ctx  	 = null;
	UsiMoneyIntegrationHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (UsiMoneyIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(UsiMoneyIntegrationHandler.class);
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
		
		public int insertUsiMoneyGetRate(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertUsiMoneyGetRate(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneyGetRate(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneyGetRate(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertUsiMoneySender(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertUsiMoneySender(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneySender(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneySender(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertUsiMoneyReceiver(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertUsiMoneyReceiver(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneyReceiver(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneyReceiver(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertUsiMoneyCreateTxn(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertUsiMoneyCreateTxn(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneyCreateTxn(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneyCreateTxn(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertUsiMoneyGetTransactionStatus(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertUsiMoneyGetTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneyGetTransactionStatus(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneyGetTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertUsiMoneyVerifyRemitter(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertUsiMoneyVerifyRemitter(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneyVerifyRemitter(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneyVerifyRemitter(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneyConfirmTxnReq(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneyConfirmTxnReq(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneyConfirmTxnRes(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneyConfirmTxnRes(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertUsiMoneyTransactionDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertUsiMoneyTransactionDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneyCancelTxn(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneyCancelTxn(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneyConfirmTxnDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneyConfirmTxnDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneyi2cDataAndStatusCode(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneyi2cDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneyBenefitDataAndStatusCode(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneyBenefitDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public String getUsiMoneySenderId(String groupId, String userId) throws Throwable {
			
			if (tfh == null) {
				doLookUp();
			}
			
			return tfh.getUsiMoneySenderId(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertUsiMoneyBank(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertUsiMoneyBank(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateUsiMoneyBank(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateUsiMoneyBank(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
}
