/*
 * @(#)RoleHandlerBean.java	16-Mar-2012
 *
 * Copyright 2012 Auenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 */
 
package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.Role;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for Role.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 16-Mar-2012
 */

@Stateless
@Remote(RoleHandler.class)
public class RoleHandlerBean implements RoleHandler{
	
	private  SessionContext sessionContext = null;
	Role role = new Role();
	
	//---------- Business Methods -----------

    /**
	 * This method provides functionality to insert in the table role_mst
	 * 
 	 */

	public int addRole(ArrayList roleInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.addRole(roleInfo);
	}
	
	public int checkRoleExists(String roleName, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.checkRoleExists(roleName, groupId);
	}
	
	public int deleteRole(String roleId, String groupId, Map<String,String> threadAttributes){
		
		return role.deleteRole(roleId, groupId);
	}
	
	public ArrayList getRolesList(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.getRolesList(groupId);
	}
	
	public ArrayList getActiveRolesList(String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.getActiveRolesList(groupId);
	}
	
	public ArrayList getRoleDetails(String roleId, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.getRoleDetails(roleId,groupId);		
	}

	public ArrayList getUserRoleDetails(ArrayList roleInfo, Map<String,String> threadAttributes){
	
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.getUserRoleDetails(roleInfo);		
	}
	
	public int modifyRole(ArrayList formData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.modifyRole(formData);
	}

	public int checkRoleExists(String roleName, String roleId, String groupId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.checkRoleExists(roleName, roleId,groupId);
	}
	
	public ArrayList getActiveRolesForType(String roleType, String groupId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.getActiveRolesForType(roleType, groupId);
	}

	public ArrayList getUserInfo(String groupId,String uid, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.getUserInfo(groupId, uid);
	}

	public ArrayList getRoles(String groupId,String userId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.getRoles(groupId, userId);
	}

	public ArrayList getUserRoles(String groupId, String userIdStr, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.getUserRoles(groupId, userIdStr);
	}

	public ArrayList getRolesData(String groupId,String roles, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.getRolesData(groupId, roles);
	}

	public int updateRoles(String groupId,String userIdStr, ArrayList roleData, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.updateRoles(groupId, userIdStr,  roleData);
	}

	public boolean getRoleInfo(String groupId,String userId, String roleId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return role.getRoleInfo(groupId, userId, roleId);
	}

	
	//--------------- END OF BUSINESS METHODS ------------------------
	
	//Implementing SessionBeanInterface methods.....//
	public void setSessionContext(SessionContext sessionCtx) throws javax.ejb.EJBException, RemoteException	{
		this.sessionContext = sessionCtx;
	}	
	
	//Serialization of BeanObject is to be done here.....//
	private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException {
		//write non-serializable attributes here
		out.defaultWriteObject();
	}

	private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
		//read non-serializable attributes here
		in.defaultReadObject();
	}
	// serialization done //

	/**
     * Used to print the String representation of this object.
     *
     */
    public String toString () {

        return "RoleHandlerBean -- Stateless Session Bean.";
    }
	
} ///:~
