/*
 * @(#)CategoryHandlerBean.java	16-Mar-2012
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

import com.api.remitGuru.component.domain.Category;
import com.api.remitGuru.component.util.EJBThreadUtil;

/**
 * This class is a Stateless Session Bean for Category.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 16-Mar-2012
 */

@Stateless
@Remote(CategoryHandler.class)
public class CategoryHandlerBean implements CategoryHandler {

	private  SessionContext sessionContext = null;

	Category category = new Category();
	
	//---------- Business Methods -----------

    /**
	 * This method provides functionality to insert in the table Category_mst
	 * 
 	 */

	public int addCategory(ArrayList categoryInfo ,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return category.addCategory(categoryInfo);
	}

	public int checkCategoryExists(String categoryName, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return category.checkCategoryExists(categoryName,groupId);
	}
	
	public ArrayList getCategoriesList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return category.getCategoriesList(groupId);
	}
	
	public ArrayList getActiveCategoriesList(String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		 return category.getActiveCategoriesList(groupId);
	}
	
	public ArrayList getCategoryDetails(String categoryId, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

         return category.getCategoryDetails(categoryId,groupId);
	}
	
	public int modifyCategory(ArrayList formData,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return category.modifyCategory(formData);
	}	

	public int checkCategoryExists(String categoryName, String categoryId, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return category.checkCategoryExists(categoryName, categoryId,groupId);
	}

	public int deleteCategory(String categoryId, String groupId,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return category.deleteCategory(categoryId,groupId);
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

        return "CategoryHandlerBean -- Stateless Session Bean.";
    }	
} 
