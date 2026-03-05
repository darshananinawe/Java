/*
 * @(#)CurrencyController.java	29-Mar-2012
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

import com.api.remitGuru.component.controller.CurrencyHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			CurrencyController

*  Class Description:	This class acts as a <b>Web Controller</b> for Currency, forwards any request to SessionBean.

*  Methods List: 
*         
 
    public int addCurrency(ArrayList currencyInfo);
	
	public int checkCurrencyExists(String currencyCode);
	
	public ArrayList getActiveCurrencyList();
	
	public ArrayList getCurrencyDetails(String currencyCode);
	
	public int modifyCurrency(ArrayList formData);
	

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addCurrencyAction.jsp

*  Version:				1.00, 29-Mar-2012

*  Author:				shankar  
*  
*/

public class CurrencyController implements WebController {
	
	Context 		ctx  	= null;
	CurrencyHandler	ch 		= null;	

	public void doLookUp() {

		if (ch == null) {
			
			try {
				//ctx = getContextObject(this);
				//ch = (CurrencyHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				ch = HandlerBeanConfig.get(CurrencyHandler.class);
			}
			catch(Throwable t) {
				Logger.log("Exception in doLookUp", "CurrencyController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table Currency
	 * 
 	 */
	public int addCurrency(ArrayList currencyInfo) throws Throwable {
		
		if (ch == null) {
			doLookUp();
		}

		return ch.addCurrency(currencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkCurrencyExists(String currencyCode, String groupId) throws Throwable {
		
		if (ch == null) {
			doLookUp();
		}

		return ch.checkCurrencyExists(currencyCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveCurrencyList(String groupId) throws Throwable {
		
		if(ch == null) {
			doLookUp();
		}

		return ch.getActiveCurrencyList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCurrencyDetails(String currencyCode, String groupId) throws Throwable {
		
		if(ch == null) {
			doLookUp();
		}

		return ch.getCurrencyDetails(currencyCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyCurrency(ArrayList formData) throws Throwable {
		
		if(ch == null) {
			doLookUp();
		}

		return ch.modifyCurrency(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "CurrencyController -- WEB Contoller.";
	}
}
