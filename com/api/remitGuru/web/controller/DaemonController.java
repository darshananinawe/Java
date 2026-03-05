package com.api.remitGuru.web.controller;


import javax.naming.Context;

import com.api.remitGuru.component.controller.DaemonHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class DaemonController implements WebController {
	
	Context 		ctx  	= null;
	DaemonHandler	ah 		= null;	

	public void doLookUp() {

		if (ah == null) {
			
			try {
				//ctx = getContextObject(this);
				//ah = (DaemonHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				ah = HandlerBeanConfig.get(DaemonHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "DaemonController.java", "DaemonController", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public int xrTransactionStatusUpdate(String groupId,String txnStatusCode,String txnUpdatedStatus)throws Throwable {     

		if (ah == null) {
			doLookUp();
		}
	
		return ah.xrTransactionStatusUpdate(groupId,txnStatusCode,txnUpdatedStatus, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

}
