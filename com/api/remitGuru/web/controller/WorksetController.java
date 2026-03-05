/*
 * @(#)WorksetController.java	17-Jan-2012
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

import com.api.remitGuru.component.controller.WorksetHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			WorksetController

*  Class Description:	This class acts as a <b>Web Controller</b> for Workset, forwards any request to SessionBean.

*  Methods List:         
  
  
    public int addWorkset(ArrayList worksetInfo);
	
	public int checkWorksetExists(String worksetName);
	
	public ArrayList getWorksetsList();
	
	public ArrayList getActiveWorksetsList();

	public ArrayList getWorksetDetails(String worksetId);

	public int modifyWorkset(ArrayList formData);

	public int checkWorksetExists(String worksetName, String worksetId);
	
	public int deleteWorkset(String worksetId);	
	
	public int mapWorksetToRole(ArrayList worksetData, String roleId);
	
	public ArrayList getWorksetsForRole(String roleId, String groupId);
	
	
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addWorksetAction.jsp

*  Version:				1.00, 17-Mar-2012

*  Author:				Avenues
*/
public class WorksetController implements WebController {

	Context 		    ctx  	= null;
	WorksetHandler		wh 		= null;	

	public void doLookUp(){
		
		if (wh == null){
			
			try {
				//ctx = getContextObject(this);
				//wh = (WorksetHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				wh = HandlerBeanConfig.get(WorksetHandler.class);
			}
			catch(Throwable t){
				
				Logger.log("Exception in doLookUp", "WorksetController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	
	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table role_mst
	 * 
 	 */
	
	public int addWorkset(ArrayList worksetInfo) throws Throwable {     

		if (wh == null) {
			doLookUp();
		}

		return wh.addWorkset(worksetInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int checkWorksetExists(String worksetName, String groupId) throws Throwable {    
	
		if (wh == null) {
			doLookUp();
		}

		return wh.checkWorksetExists(worksetName,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getWorksetsList(String groupId) throws Throwable {    

		if (wh == null) {
			doLookUp();
		}

		return wh.getWorksetsList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getActiveWorksetsList(String groupId) throws Throwable {    

		if (wh == null) {
			doLookUp();
		}

		return wh.getActiveWorksetsList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getWorksetDetails(String worksetId, String groupId) throws Throwable {    

		if (wh == null) {
			doLookUp();
		}

		return wh.getWorksetDetails(worksetId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	

	public int modifyWorkset(ArrayList formData) throws Throwable {    
		
		if (wh == null) {
			doLookUp();
		}

		return wh.modifyWorkset(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int checkWorksetExists(String worksetName, String worksetId, String groupId) throws Throwable {    

		if (wh == null) {
			doLookUp();
		}

		return wh.checkWorksetExists(worksetName, worksetId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	

	public int deleteWorkset(String worksetId, String groupId) throws Throwable {    
		
		if (wh == null) {
			doLookUp();
		}

		return wh.deleteWorkset(worksetId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int mapWorksetToRole(ArrayList worksetData, String roleId)  throws Throwable {
		
		if (wh == null) {
			doLookUp();
		}

		return wh.mapWorksetToRole(worksetData, roleId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getWorksetsForRole(String roleId, String groupId){
		
		if (wh == null) {
			doLookUp();
		}

		return wh.getWorksetsForRole(roleId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() 
	{ 
		return "WorksetController -- WEB Contoller.";
	}
}


