package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.MoneygramIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class MoneygramIntegrationController implements WebController{
	
	Context 		  ctx  	 = null;
	MoneygramIntegrationHandler  tfh 	 = null;	

	public void doLookUp() {

		if (tfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//tfh = (MoneygramIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				tfh = HandlerBeanConfig.get(MoneygramIntegrationHandler.class);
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
		
		
		public int insertMoneygramFeeLookupDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertMoneygramFeeLookupDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramFeeLookupDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramFeeLookupDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertMoneygramFeeLookupDaemonDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertMoneygramFeeLookupDaemonDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramFeeLookupDaemonDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramFeeLookupDaemonDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertMoneygramGFFPDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertMoneygramGFFPDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramGFFPDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramGFFPDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertMoneygramSendValidationDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertMoneygramSendValidationDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramSendValidationDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramSendValidationDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertMoneygramCommitTransactionDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertMoneygramCommitTransactionDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramCommitTransactionDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramCommitTransactionDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertMoneygramLookupTransactionDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertMoneygramLookupTransactionDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramLookupTransactionDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramLookupTransactionDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public ArrayList getFeelookupDetails(String groupId, String userId,String mgiSessionId) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.getFeelookupDetails(groupId,userId,mgiSessionId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}

		public int insertMoneygramTxnDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertMoneygramTxnDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygrami2cDataAndStatusCode(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygrami2cDataAndStatusCode(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramTransactionDetails(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramTransactionDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramCancelTxn(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramCancelTxn(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramBenefitDataAndStatusCode(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramBenefitDataAndStatusCode(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public ArrayList getMgPurposeOfFund(ArrayList exdata) throws Throwable{
			
			if (tfh == null) {
				doLookUp();
			}

			return tfh.getMgPurposeOfFund(exdata, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertMoneygramSendReversalDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertMoneygramSendReversalDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramSendReversalDtls(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramSendReversalDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramTxnStatus(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramTxnStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int insertMoneygramWebHookStatusDetails(ArrayList exRateData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.insertMoneygramWebHookStatusDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramWebHookStatusDetails(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramWebHookStatusDetails(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public ArrayList getSendValidationDetails(String groupId, String userId,String mgiSessionId) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.getSendValidationDetails(groupId,userId,mgiSessionId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateRgtnAgaintsMgiSessionId(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateRgtnAgaintsMgiSessionId(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public int updateMoneygramViewTxnStatus(ArrayList txnData) throws Throwable {     

			if (tfh == null) {
				doLookUp();
			}
		
			return tfh.updateMoneygramViewTxnStatus(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}	
		
		public ArrayList getPKPRIRebitTxnDetails(ArrayList exdata) throws Throwable{
			
			if (tfh == null) {
				doLookUp();
			}

			return tfh.getPKPRIRebitTxnDetails(exdata, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
		public String getMgReceiveAgentIdfromRgtn(String groupId, String userId,String rgtn) {
			if(tfh == null) {
				doLookUp();
			}
			
			return tfh.getMgReceiveAgentIdfromRgtn(groupId,userId,rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		}
		
}
