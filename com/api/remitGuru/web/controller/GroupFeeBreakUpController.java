/*
 * @(#)GroupFeeBreakUpController.java	24-April-2012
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

import com.api.remitGuru.component.controller.GroupFeeBreakUpHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			GroupFeeBreakUpController

*  Class Description:	This class acts as a <b>Web Controller</b> for GroupFeeBreakUp, forwards any request to SessionBean.

*  Methods List:       
*  

    public int addGroupFeeBreakUp(ArrayList groupcontactInfo);
	
	public ArrayList getCheckerGroupFeeBreakUp(String groupId, String origCountry, String origCurrency, String sendMode);
	
	public int modifyGroupFeeChecker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupFeeBreakUp(ArrayList feeData);
	
	public int modifyGroupFee(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getSendProgramFeeList(ArrayList feeData);

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addGroupFeeBreakUpAction.jsp

*  Version:				1.00, 24-April-2012

*  Author:				Avenues  
*  
*/
public class GroupFeeBreakUpController implements WebController {
	
	
	Context 		       ctx  	= null;
	GroupFeeBreakUpHandler	gh 		= null;	

	public void doLookUp() {

		if (gh == null) {
			
			try {
				//ctx = getContextObject(this);
				//gh = (GroupFeeBreakUpHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				gh = HandlerBeanConfig.get(GroupFeeBreakUpHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "GroupFeeBreakUpController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table GroupFeeBreakUp
	 * 
 	 */
	
	public int addGroupFeeBreakUp(ArrayList groupcontactInfo)throws Throwable{
		

		if (gh == null) {
			doLookUp();
		}

		return gh.addGroupFeeBreakUp(groupcontactInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupFeeChecker(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupFeeChecker(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupFeeBreakUpData(ArrayList feeData)throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupFeeBreakUpData(feeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupFee(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupFee(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupFeeBreakUp(ArrayList txnData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupFeeBreakUp(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getRangeStatus(ArrayList rangeDetails)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getRangeStatus(rangeDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getNextSlabId(String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getNextSlabId(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addGroupFeeBreakUpWithRangeCheck(ArrayList groupcontactInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.addGroupFeeBreakUpWithRangeCheck(groupcontactInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSendProgramFeeList(ArrayList feeData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getSendProgramFeeList(feeData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	
	public String toString() { 

		return "GroupFeeBreakUpController -- WEB Contoller.";
	}
}
