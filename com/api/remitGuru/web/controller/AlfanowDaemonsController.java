package com.api.remitGuru.web.controller;

import javax.naming.Context;

import com.api.remitGuru.component.controller.AlfanowDaemonsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class AlfanowDaemonsController implements WebController {

	
	Context ctx  					= null;
	AlfanowDaemonsHandler ah 		= null;	

	public void doLookUp() {

		if (ah == null) {
			
			try {
				//ctx = getContextObject(this);
				//ah = (AlfanowDaemonsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				
				ah = HandlerBeanConfig.get(AlfanowDaemonsHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "AlfanowDaemonsController.java", "AlfanowDaemonsController", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public String callGetTxnHistoryCount(String groupId,int durationInMins)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.callGetTxnHistoryCount(groupId,durationInMins, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String compalianceTxnAlertSms(String groupId,int durationInMins)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.compalianceTxnAlertSms(groupId,durationInMins, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}


}
