/*
 * @(#)GroupServiceChargeController.java	24-April-2012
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

import com.api.remitGuru.component.controller.GroupServiceChargeHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			GroupServiceChargeController

*  Class Description:	This class acts as a <b>Web Controller</b> for GroupServiceCharge, forwards any request to SessionBean.

*  Methods List: 

          
    public int addgroupServiceChargeBreakUp(ArrayList serviceChargeInfo);
	
	public ArrayList getGroupServiceChargeBreakUp(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency, String receiveModeCode);
	
	public int modifyGroupServiceChargeMaker(ArrayList grpCtryCurrencyInfo);
	
	public int modifyGroupServiceChargeChecker(ArrayList grpCtryCurrencyInfo);
	
	
	
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addGroupServiceChargeAction.jsp

*  Version:				1.00, 24-April-2012

*  Author:				Shankar  
*  
*/

public class GroupServiceChargeController implements WebController {
	
	Context 		            ctx  	= null;
	GroupServiceChargeHandler	gh 		= null;	

	public void doLookUp() {

		if (gh == null) {
			
			try {
				//ctx = getContextObject(this);
				//gh = (GroupServiceChargeHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				gh = HandlerBeanConfig.get(GroupServiceChargeHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "GroupServiceChargeController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table GroupServiceChargeBreakUp
	 * 
 	 */
	
	public int addgroupServiceChargeBreakUp(ArrayList serviceChargeInfo)throws Throwable {
		
		if (gh == null) {
			doLookUp();
		}

		return gh.addgroupServiceChargeBreakUp(serviceChargeInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupServiceChargeBreakUp(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency, String receiveModeCode)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getGroupServiceChargeBreakUp(groupId,sendCountry,sendCurrency,recvCountry,recvCurrency,receiveModeCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupServiceChargeMaker(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.modifyGroupServiceChargeMaker(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupServiceChargeChecker(ArrayList grpCtryCurrencyInfo) throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.modifyGroupServiceChargeChecker(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupUserBackendCharges(String groupId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getGroupUserBackendCharges(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBackendChargesDtls(ArrayList selBKCDtlsData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getBackendChargesDtls(selBKCDtlsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
		
	public ArrayList getGroupUserBackendChargesData(ArrayList txnData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getGroupUserBackendChargesData(txnData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	
	public String toString() { 

		return "GroupServiceChargeController -- WEB Contoller.";
	}
	
}
