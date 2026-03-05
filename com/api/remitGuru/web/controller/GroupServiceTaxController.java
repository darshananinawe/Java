/*
 * @(#)GroupServiceTaxController.java	15-May-2012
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

import com.api.remitGuru.component.controller.GroupServiceTaxHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			GroupServiceTaxController

*  Class Description:	This class acts as a <b>Web Controller</b> for GroupServiceTax, forwards any request to SessionBean.

*  Methods List:        

    public int addgroupServiceTaxBreakUp(ArrayList serviceTaxInfo);
	
	public ArrayList getGroupServiceTaxBreakUp(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency);
	
	public int modifyGroupServiceTaxMaker(ArrayList grpCtryCurrencyInfo);
	
	public int modifyGroupServiceTaxChecker(ArrayList grpCtryCurrencyInfo);
	
	public String calServiceTax(String amtReceived, String groupId);

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addGroupServiceTaxBreakUpAction.jsp

*  Version:				1.00, 15-May-2012

*  Author:				Avenues  
*  
*/

public class GroupServiceTaxController implements WebController {
	
	Context 		        ctx     = null;
	GroupServiceTaxHandler	gh 		= null;	

	public void doLookUp() {

		if (gh == null) {
			
			try {
				//ctx = getContextObject(this);
				//gh = (GroupServiceTaxHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				gh = HandlerBeanConfig.get(GroupServiceTaxHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "GroupServiceTaxController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table GroupServiceTaxBreakUp
	 * 
 	 */
	
	public int addgroupServiceTaxBreakUp(ArrayList serviceTaxInfo)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.addgroupServiceTaxBreakUp(serviceTaxInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupServiceTaxBreakUp(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupServiceTaxBreakUp(groupId,sendCountry,sendCurrency,recvCountry,recvCurrency, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupServiceTaxMaker(ArrayList grpCtryCurrencyInfo)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupServiceTaxMaker(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupServiceTaxChecker(ArrayList grpCtryCurrencyInfo)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupServiceTaxChecker(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String calServiceTax(String amtReceived, String groupId)
	{
		if (gh == null) {
			doLookUp();
		}

		return gh.calServiceTax(amtReceived, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String computeServiceTax(ArrayList serviceTaxList)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.computeServiceTax(serviceTaxList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	

	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "GroupServiceTaxController -- WEB Contoller.";
	}
	
}