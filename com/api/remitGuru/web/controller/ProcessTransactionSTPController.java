/*
 * @(#)ProcessTransactionSTPController.java	16-Mar-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.web.controller;

import javax.naming.Context;

import com.api.remitGuru.component.controller.ProcessTransactionSTPHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

public class ProcessTransactionSTPController implements WebController {
	
	
	Context 		ctx  	= null;
	ProcessTransactionSTPHandler	ph 		= null;	

	public void doLookUp() {

		if (ph == null) {
			
			try {
				//ctx = getContextObject(this);
				//ph = (ProcessTransactionSTPHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				ph = HandlerBeanConfig.get(ProcessTransactionSTPHandler.class); 
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "ProcessTransactionSTPController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public int  processTransactionSTP(String rgtnList, String fromStatus, String toStatus, String processName, String groupId) throws Throwable {     

		if (ph == null) {
			doLookUp();
		}
	
		return ph.processTransactionSTP(rgtnList, fromStatus, toStatus, processName, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String toString() { 

		return "ProcessTransactionSTPController -- WEB Contoller.";
	}
}
