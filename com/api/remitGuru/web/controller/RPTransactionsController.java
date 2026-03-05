/*
 * @(#)RPTransactionsController.java	30-Jun-2014
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.web.controller;

import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.RPTransactionsHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			RPTransactionsController

*  Class Description:	This class acts as a <b>Web Controller</b> for RPTransactions, forwards any request to SessionBean.

* Methods List:   

*  Method Description:	

*  List of JSPs associated with this class:	transfer/secure/repeatRemittanceIntr.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Avenues  
*  
*/

public class RPTransactionsController implements WebController {
	
	Context 		            ctx     = null;
	RPTransactionsHandler 		rpTransactionsHandler = null;
	
	public void doLookUp() {

		if (rpTransactionsHandler == null) {
			
			try {
				//ctx = getContextObject(this);
				//rpTransactionsHandler = (RPTransactionsHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				rpTransactionsHandler = HandlerBeanConfig.get(RPTransactionsHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "RPTransactionsController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table RPTransactions
	 * 
 	 */
	
	public ArrayList repeatRemittance(String groupId , String rgtn) throws Throwable {
		
		if (rpTransactionsHandler == null) {
			doLookUp();
		}
		
		return rpTransactionsHandler.repeatRemittance(groupId, rgtn, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkRPTransactions(String groupId) throws Throwable {
		
		if (rpTransactionsHandler == null) {
			doLookUp();
		}
		
		return rpTransactionsHandler.checkRPTransactions(groupId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

		/**
	     * Used to print the String representation of this object.
	     *
	     */
		
		public String toString() { 

			return "RPTransactionsController -- WEB Contoller.";
		}
}
