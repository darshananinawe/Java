/*
 * @(#)StatusController.java	23-April-2012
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

import com.api.remitGuru.component.controller.StatusHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			StatusController

*  Class Description:	This class acts as a <b>Web Controller</b> for Status, forwards any request to SessionBean.

*  Methods List: 
      
    public int addStatus(ArrayList statusInfo);
	
	public int checkStatusExists(String statusCode);
	
	public ArrayList getActiveStatusList();
	
	public ArrayList getStatusDetails(String statusCode);
	
	public int modifyStatus(ArrayList formData);
	
	public int addSubStatus(ArrayList statusInfo);
	
	public int checkSubStatusExists(String subStatusCode);
	
	public ArrayList getActiveSubStatusList();
	
	public ArrayList getSubStatusDetails(String subStatusCode);
	
	public int modifySubStatus(ArrayList formData);
	
	public int addStatusMap(ArrayList mapInfo);
	
	public int checkStatusMapExists(String statusCode,String subStatusCode);
	
	public ArrayList getActiveSubStatus();
	

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addStatusAction.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Avenues  
*  
*/

public class StatusController implements WebController {
	
	Context 		ctx  	= null;
	StatusHandler	sh 		= null;	

	public void doLookUp() {

		if (sh == null) {
			
			try {
				//ctx = getContextObject(this);
				//sh = (StatusHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				sh = HandlerBeanConfig.get(StatusHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "StatusController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table Status
	 * 
 	 */
	public int addStatus(ArrayList statusInfo) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.addStatus(statusInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());	
	}
	
	public int checkStatusExists(String statusCode, String groupId) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.checkStatusExists(statusCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());	
	}
	
	public ArrayList getActiveStatusList(String groupId) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.getActiveStatusList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getStatusDetails(String statusCode, String groupId) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.getStatusDetails(statusCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyStatus(ArrayList formData) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.modifyStatus(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addSubStatus(ArrayList statusInfo) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.addSubStatus(statusInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int checkSubStatusExists(String subStatusCode, String groupId) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.checkSubStatusExists(subStatusCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveSubStatusList(String groupId) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.getActiveSubStatusList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());

	}
	
	public ArrayList getSubStatusDetails(String subStatusCode, String groupId) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.getSubStatusDetails(subStatusCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifySubStatus(ArrayList formData) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.modifySubStatus(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());	
	}
	
	public int addStatusMap(ArrayList mapInfo) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.addStatusMap(mapInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());	
	}
	
	public int checkStatusMapExists(String statusCode,String subStatusCode, String groupId)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.checkStatusMapExists(statusCode,subStatusCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveSubStatus(String groupId)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.getActiveSubStatus(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveSubStatus(String statusCode, String groupId)throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.getActiveSubStatus(statusCode,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSubStatusList(String groupId) throws Throwable{
		
		if (sh == null) {
			doLookUp();
		}
		
		return sh.getSubStatusList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	
	public String toString() { 

		return "StatusController -- WEB Contoller.";
	}

}
