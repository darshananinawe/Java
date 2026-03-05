package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;

import javax.naming.Context;

import com.api.remitGuru.component.controller.EficyentIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class EficyentIntegrationsController implements WebController {
	Context ctx = null;
	EficyentIntegrationsHandler yh = null;

	public void doLookUp() {
		if (yh == null) {
			try {
				yh = HandlerBeanConfig.get(EficyentIntegrationsHandler.class);
			}
			catch(Throwable t) {
				Logger.log("Exception in doLookUp", "EficyentIntegrationsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName) {
		if (yh == null) { 
			doLookUp(); 
			}
		return yh.getApiPropDetails(groupId, apiName, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertEficyentRegisterUser(ArrayList exRateData) throws Throwable {
		if (yh == null) { 
			doLookUp(); 
			}
		return yh.insertEficyentRegisterUser(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateEficyentRegisterUser(ArrayList exRateData) throws Throwable {
		if (yh == null) { 
			doLookUp(); 
			}
		return yh.updateEficyentRegisterUser(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertEficyentStepTwo(ArrayList exRateData) throws Throwable {
		if (yh == null) { 
			doLookUp(); 
			}
		return yh.insertEficyentStepTwo(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateEficyentStepTwo(ArrayList exRateData) throws Throwable {
		if (yh == null) { 
		doLookUp(); 
		}
		return yh.updateEficyentStepTwo(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertEficyentGetUserStatus(ArrayList exRateData) throws Throwable {
		if (yh == null) { 
		doLookUp(); 
		}
		return yh.insertEficyentGetUserStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateEficyentGetUserStatus(ArrayList exRateData) throws Throwable {
		if (yh == null) { 
		doLookUp(); 
		}
		return yh.updateEficyentGetUserStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertEficyentCreateQuote(ArrayList exRateData) throws Throwable {
		if (yh == null) {
		doLookUp();
		}
		return yh.insertEficyentCreateQuote(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateEficyentCreateQuote(ArrayList exRateData) throws Throwable {
		if (yh == null) {
		doLookUp();
		}
		return yh.updateEficyentCreateQuote(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertEficyentSendMoney(ArrayList exRateData) throws Throwable {
		if (yh == null) {
		doLookUp();
		}
		return yh.insertEficyentSendMoney(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateEficyentSendMoney(ArrayList exRateData) throws Throwable {
		if (yh == null) {
		doLookUp();
		}
		return yh.updateEficyentSendMoney(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertEficyentCheckTxnStatus(ArrayList exRateData) throws Throwable {
		if (yh == null) {
		doLookUp();
		}
		return yh.insertEficyentCheckTxnStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateEficyentCheckTxnStatus(ArrayList exRateData) throws Throwable {
		if (yh == null) {
		doLookUp();
		}
		return yh.updateEficyentCheckTxnStatus(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertEficyentStepThree(ArrayList exRateData) throws Throwable {
		if (yh == null) {
		doLookUp();
		}
		return yh.insertEficyentStepThree(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateEficyentStepThree(ArrayList exRateData) throws Throwable {
		if (yh == null) {
		doLookUp();
		}
		return yh.updateEficyentStepThree(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertEficyentCancelTxn(ArrayList exRateData) throws Throwable {
		if (yh == null) {
		doLookUp();
		}
		return yh.insertEficyentCancelTxn(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateEficyentCancelTxn(ArrayList exRateData) throws Throwable {
		if (yh == null) {
		doLookUp();
		}
		return yh.updateEficyentCancelTxn(exRateData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

}
