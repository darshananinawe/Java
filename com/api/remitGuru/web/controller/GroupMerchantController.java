/*
 * @(#)GroupMerchantController.java	16-May-2012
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

import com.api.remitGuru.component.controller.GroupMerchantHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			GroupMerchantController

*  Class Description:	This class acts as a <b>Web Controller</b> for GroupMerchant, forwards any request to SessionBean.

*  Methods List:         
  
    public ArrayList getActiveMerchantLoginList(String groupId);
	
	public int addGroupMerchantChargesBreakUp(ArrayList groupMerchantChargesBreakUpInfo);
	
	public int modifyGroupChargesBreakUpMaker(ArrayList grpChargesBreakUpInfo);
	
	public ArrayList getGroupMerchantChargesBreakUp(ArrayList currencyData);
	
	public int modifyMerchantChargesBreakUpChecker(ArrayList grpChargesBreakUpInfo);
	
	
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addGroupMerchantChargesBreakUpAction.jsp

*  Version:				1.00, 16-May-2012

*  Author:				Avenues  
*  
*/

public class GroupMerchantController implements WebController {
	
	Context 		        ctx     = null;
	GroupMerchantHandler	gh 		= null;	

	public void doLookUp() {

		if (gh == null) {
			
			try {
				//ctx = getContextObject(this);
				//gh = (GroupMerchantHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				gh = HandlerBeanConfig.get(GroupMerchantHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "GroupMerchantController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	
	
	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table GroupMerchantChargesBreakUp
	 * 
 	 */
	
	public ArrayList getActiveMerchantLoginList(String groupId)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.getActiveMerchantLoginList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addGroupMerchantChargesBreakUp(ArrayList groupMerchantChargesBreakUpInfo)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.addGroupMerchantChargesBreakUp(groupMerchantChargesBreakUpInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupChargesBreakUpMaker(ArrayList grpChargesBreakUpInfo)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupChargesBreakUpMaker(grpChargesBreakUpInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupMerchantChargesBreakUp(ArrayList currencyData)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupMerchantChargesBreakUp(currencyData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyMerchantChargesBreakUpChecker(ArrayList grpChargesBreakUpInfo)throws Throwable {     

		if (gh == null) {
			doLookUp();
		}

		return gh.modifyMerchantChargesBreakUpChecker(grpChargesBreakUpInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "AccountController -- WEB Contoller.";
	}
	
}



