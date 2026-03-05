package com.api.remitGuru.web.controller;

import javax.naming.Context;

import com.api.remitGuru.component.controller.AlfanowTransferKiaDataDaemonHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class AlfanowTransferKiaDataDaemonController implements WebController{
	
	Context ctx  								= null;
	AlfanowTransferKiaDataDaemonHandler ah 		= null;	

	public void doLookUp() {

		if (ah == null) {
			
			try {
				//ctx = getContextObject(this);
				//ah = (AlfanowTransferKiaDataDaemonHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				ah = HandlerBeanConfig.get(AlfanowTransferKiaDataDaemonHandler.class);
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
	
	public String processTransferKiaData(String groupId)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.processTransferKiaData(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
}
