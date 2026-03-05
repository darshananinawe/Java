package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.IMEIntegrationHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class IMEIntegrationController implements WebController {
	Context ctx  = null;
	IMEIntegrationHandler yh = null;
	 
		public void doLookUp() {

			if (yh == null) {
				
				try {
					//ctx = getContextObject(this);
					//yh = (IMEIntegrationHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
					yh = HandlerBeanConfig.get(IMEIntegrationHandler.class); // here class name should be handlername.class
				}
				catch(Throwable t) {
					
					Logger.log("Exception in doLookUp", "IMEIntegrationController.java", "Controller", t, Logger.ERROR);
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
	
	public int insertIMEGetCalculation(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertIMEGetCalculation(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIMEGetCalculation(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateIMEGetCalculation(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertIMECreateTxnV2(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertIMECreateTxnV2(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIMECreateTxnV2(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateIMECreateTxnV2(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertIMEGetTxnStatus(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertIMEGetTxnStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIMEGetTxnStatus(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateIMEGetTxnStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateImeTransactionStatus(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateImeTransactionStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateImei2cDataAndStatusCode(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateImei2cDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int insertImeQuoteTxnDetails(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.insertImeQuoteTxnDetails(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateIMECancelTxn(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateIMECancelTxn(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateImeBenefitDataAndStatusCode(ArrayList exRateData) throws Throwable {     
		if (yh == null) {
			doLookUp();
		}
		return yh.updateImeBenefitDataAndStatusCode(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	
}