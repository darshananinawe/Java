/*
 * @(#)RoleController.java	20-Mar-2012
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

import com.api.remitGuru.component.controller.RoleHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			RoleController

*  Class Description:	This class acts as a <b>Web Controller</b> for Role, forwards any request to SessionBean.

*   Methods List:         
*  
    public int addRole(ArrayList roleInfo);
	
	public int checkRoleExists(String roleName);
	
	public int deleteRole(String roleId);
	
	public ArrayList getRolesList();
	
	public ArrayList getActiveRolesList();
	
	public ArrayList getRoleDetails(String roleId);

	public ArrayList getUserRoleDetails(ArrayList roleInfo);
	
	public int modifyRole(ArrayList formData);

	public int checkRoleExists(String roleName, String roleId);
	
	public ArrayList getActiveRolesForType(String roleType);
	

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addRoleAction.jsp

*  Version:				1.00, 16-Mar-2012

*  Author:				Avenues
*/
public class RoleController implements WebController {

	Context      ctx  = null;
	RoleHandler	 rh   = null;	

	public void doLookUp() {
		
		if (rh == null) {
			
			try	{
				//ctx = getContextObject(this);
				//rh = (RoleHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				rh = HandlerBeanConfig.get(RoleHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "RoleController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table role_mst
	 * 
 	 */
	
	public int addRole(ArrayList roleInfo) throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.addRole(roleInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}


	public int checkRoleExists(String roleName, String groupId) throws Throwable {     
		
		if (rh == null) {
			doLookUp();
		}

		return rh.checkRoleExists(roleName,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteRole(String roleId, String groupId) throws Throwable {     
		
		if (rh == null) {
			doLookUp();
		}

		return rh.deleteRole(roleId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRolesList(String groupId) throws Throwable {     
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getRolesList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getActiveRolesList(String groupId) throws Throwable {     
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getActiveRolesList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRoleDetails(String roleId, String groupId) throws Throwable {     
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getRoleDetails(roleId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
	}

	public ArrayList getUserRoleDetails(ArrayList roleInfo) throws Throwable {     
		
		if (rh == null) {
			doLookUp();
		}

		return rh.getUserRoleDetails(roleInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());		
	}
	
	public int modifyRole(ArrayList formData) throws Throwable {     
		
		if (rh == null) {
			doLookUp();
		}

		return rh.modifyRole(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int checkRoleExists(String roleName, String roleId, String groupId) throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.checkRoleExists(roleName, roleId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveRolesForType(String roleType, String groupId) throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getActiveRolesForType(roleType,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserInfo(String groupId,String uid)throws Throwable {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getUserInfo(groupId, uid, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getRoles(String groupId,String userId) {     

		if (rh == null) {
			doLookUp();
		}

		return rh.getRoles(groupId, userId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getUserRoles(String groupId, String userIdStr){     

		if (rh == null) {
			doLookUp();
		}

		return rh.getUserRoles(groupId, userIdStr, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getRolesData(String groupId,String roles){     

		if (rh == null) {
			doLookUp();
		}

		return rh.getRolesData(groupId, roles, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int updateRoles(String groupId,String userIdStr, ArrayList roleData){     

		if (rh == null) {
			doLookUp();
		}

		return rh.updateRoles(groupId, userIdStr, roleData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public boolean getRoleInfo(String groupId,String userId, String roleId) {
	
		if (rh == null) {
			doLookUp();
		}

		return rh.getRoleInfo(groupId, userId, roleId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString()
	{ 
		return "RoleController -- WEB Contoller.";
	}
}