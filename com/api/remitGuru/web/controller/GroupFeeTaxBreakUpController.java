/*
 * @(#)GroupFeeTaxBreakUpController.java	14-May-2012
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

import com.api.remitGuru.component.controller.GroupFeeTaxBreakUpHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			GroupFeeTaxBreakUpController

*  Class Description:	This class acts as a <b>Web Controller</b> for Account, forwards any request to SessionBean.

*  Methods List:   
*  
*   
	public int addGroupFeeTaxBreakUp(ArrayList groupFeeTaxBreakUpData);
	
	public ArrayList getGroupFeeBreakUpMaker(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency);
	
	public int modifyGroupFeeTaxBreakUpMaker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupFeeTaxBreakUpChk(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency);

	public int modifyGroupFeeTaxChecker(ArrayList grpFeeTaxBreakUpData);
	
	*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addGroupFeeTaxBreakUp.jsp

*  Version:				1.00, 16-Mar-2012

*  Author:				Shankar  
*  
*/
public class GroupFeeTaxBreakUpController implements WebController {
	
	
	Context 		ctx  		= null;
	GroupFeeTaxBreakUpHandler	gfh 		= null;	

	public void doLookUp() {

		if (gfh == null) {
			
			try {
				//ctx = getContextObject(this);
				//gfh = (GroupFeeTaxBreakUpHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				gfh = HandlerBeanConfig.get(GroupFeeTaxBreakUpHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "GroupFeeTaxBreakUpController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller

	
	public int addGroupFeeTaxBreakUp(ArrayList groupFeeTaxBreakUpData)throws Throwable {     

		if (gfh == null) {
			doLookUp();
		}
	
		return gfh.addGroupFeeTaxBreakUp(groupFeeTaxBreakUpData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupFeeTaxBreakUpMaker(ArrayList grpCtryCurrencyInfo)throws Throwable {     

		if (gfh == null) {
			doLookUp();
		}
	
		return gfh.modifyGroupFeeTaxBreakUpMaker(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupFeeBreakUpMaker(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency)throws Throwable {     

		if (gfh == null) {
			doLookUp();
		}
	
		return gfh.getGroupFeeBreakUpMaker(groupId,sendCountry,sendCurrency,recvCountry,recvCurrency, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupFeeTaxBreakUpChk(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency)throws Throwable {     

		if (gfh == null) {
			doLookUp();
		}
	
		return gfh.getGroupFeeTaxBreakUpChk(groupId,sendCountry,sendCurrency,recvCountry,recvCurrency, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupFeeTaxChecker(ArrayList grpFeeTaxBreakUpData)throws Throwable {     

		if (gfh == null) {
			doLookUp();
		}
	
		return gfh.modifyGroupFeeTaxChecker(grpFeeTaxBreakUpData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "GroupFeeTaxBreakUpController -- WEB Contoller.";
	}
	
}