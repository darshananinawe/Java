package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.SingXIntegrationsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class SingXIntegrationsController implements WebController{
	Context ctx  	 					= null;
	SingXIntegrationsHandler singxh	= null;	

	public void doLookUp() {

		if (singxh == null) {
			
			try {
				//ctx = getContextObject(this);
				//singxh = (SingXIntegrationsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				singxh = HandlerBeanConfig.get(SingXIntegrationsHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "SingXIntegrationsController.java", "SingXIntegrationsController", t, Logger.ERROR);
			}
		}
	}

	// Business Methods for Controller
	
	public int insertSingXDetails(ArrayList singXData)
	{
		if (singxh == null) {
			doLookUp();
		}
	
		return singxh.insertSingXDetails(singXData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateSingXDetails(ArrayList singXData) {
		if (singxh == null) {
			doLookUp();
		}
	
		return singxh.updateSingXDetails(singXData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateReceiverSingxStatus(ArrayList updRecData) {
		if (singxh == null) {
			doLookUp();
		}
	
		return singxh.updateReceiverSingxStatus(updRecData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateSingxCustomerId(ArrayList updRecData) {
		if (singxh == null) {
			doLookUp();
		}
	
		return singxh.updateSingxCustomerId(updRecData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
}
