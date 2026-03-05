package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.DTBIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class DTBIntegrationController implements WebController {
	Context ctx  = null;
	DTBIntegrationHandler yh = null;
	 
		public void doLookUp() {

			if (yh == null) {
				
				try {
					//ctx = getContextObject(this);
					//yh = (DTBIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
					yh = HandlerBeanConfig.get(DTBIntegrationHandler.class);
				}
				catch(Throwable t) {
					
					Logger.log("Exception in doLookUp", "DTBIntegrationController.java", "Controller", t, Logger.ERROR);
				}
			}
		}
	 
	// Business Methods for Controller
	public HashMap<String, String> getApiPropDetails(String groupId, String apiName) {
	if (yh == null) {
		doLookUp();
	}
	return yh.getApiPropDetails(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBQueryCustomerByID(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBQueryCustomerByID(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBQueryCustomerByID(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBQueryCustomerByID(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBGetCustomerByNumber(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBGetCustomerByNumber(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBGetCustomerByNumber(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBGetCustomerByNumber(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBQuerySmsIntrigration(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBQuerySmsIntrigration(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBQuerySmsIntrigration(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBQuerySmsIntrigration(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertIFTCreateTransaction(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertIFTCreateTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIFTCreateTransaction(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateIFTCreateTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDtbCurrencyExchange(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDtbCurrencyExchange(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDtbCurrencyExchange(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDtbCurrencyExchange(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBQueryAccount(ArrayList exRateData) throws Throwable {   
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBQueryAccount(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBQueryAccount(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBQueryAccount(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	//DtbQueryTransactionAll
	public int insertDTBQueryTransactionAll(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBQueryTransactionAll(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBQueryTransactionAll(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBQueryTransactionAll(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBQueryBalanceInquiry(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBQueryBalanceInquiry(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBQueryBalanceInquiry(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBQueryBalanceInquiry(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	//DTBPesalinkTxnStatus
	public int insertDTBPesalinkTxnStatus(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBPesalinkTxnStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBPesalinkTxnStatus(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBPesalinkTxnStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	//DtbQueryTransaction
	public int insertDTBQueryTransaction(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBQueryTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBQueryTransaction(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBQueryTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	//dtbPesalinkAcctValidate
	public int insertDTBQueryPesalinkAcctValidate(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBQueryPesalinkAcctValidate(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBQueryPesalinkAcctValidate(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBQueryPesalinkAcctValidate(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
		public int insertDtbPesaLinkSingleTransfer(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDtbPesaLinkSingleTransfer(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDtbPesaLinkSingleTransfer(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDtbPesaLinkSingleTransfer(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBQueryMpesaAndAirtelB2c(ArrayList exRateData) throws Throwable  {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBQueryMpesaAndAirtelB2c(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBQueryMpesaAndAirtelB2c(ArrayList exRateData) throws Throwable  {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBQueryMpesaAndAirtelB2c(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertDtbWorldCheckAML(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDtbWorldCheckAML(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateDtbWorldCheckAML(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDtbWorldCheckAML(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertDTBQueryWorldCheckRetriveRecord(ArrayList exRateData) throws Throwable {
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBQueryWorldCheckRetriveRecord(exRateData,
				new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateDTBQueryWorldCheckRetriveRecord(ArrayList exRateData) throws Throwable {
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBQueryWorldCheckRetriveRecord(exRateData,
				new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDtbTxnWorldCheckDtls(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDtbTxnWorldCheckDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBRtgsQueryFtContract(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBRtgsQueryFtContract(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBRtgsQueryFtContract(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBRtgsQueryFtContract(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBSendRtgsRequest(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBSendRtgsRequest(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBSendRtgsRequest(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBSendRtgsRequest(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateworldCheckRetIdenDtls(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateworldCheckRetIdenDtls(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateworldCheckFlag(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateworldCheckFlag(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBUCurrencyExchange(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBUCurrencyExchange(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBUCurrencyExchange(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBUCurrencyExchange(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBUSmsIntegration(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBUSmsIntegration(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBUSmsIntegration(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBUSmsIntegration(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBUEmailIntegration(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBUEmailIntegration(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBUEmailIntegration(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBUEmailIntegration(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDtbDisbursementB2B(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDtbDisbursementB2B(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDtbDisbursementB2B(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDtbDisbursementB2B(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBUQueryTransaction(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBUQueryTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBUQueryTransaction(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBUQueryTransaction(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDtbDisbursementB2W(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDtbDisbursementB2W(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDtbDisbursementB2W(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDtbDisbursementB2W(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDTBUGQueryAccount(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDTBUGQueryAccount(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDTBUGQueryAccount(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDTBUGQueryAccount(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertDtbIPRS(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertDtbIPRS(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateDtbIPRS(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateDtbIPRS(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
}
