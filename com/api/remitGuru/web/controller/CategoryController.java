/*
 * @(#)CategoryController.java	01-Jan-2012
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

import com.api.remitGuru.component.controller.CategoryHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			CategoryController

*  Class Description:	This class acts as a <b>Web Controller</b> for Category, forwards any request to SessionBean.

*   Methods List: 
*   
    public int addCategory(ArrayList categoryInfo);
	
	public int checkCategoryExists(String categoryName);
	
	public ArrayList getCategoriesList();
	
	public ArrayList getActiveCategoriesList();
	
	public ArrayList getCategoryDetails(String categoryId);
	
	public int modifyCategory(ArrayList formData);

	public int checkCategoryExists(String categoryName, String categoryId);

	public int deleteCategory(String categoryId);
	
	
*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addCategoryAction.jsp

*  Version:				1.00, 16-Mar-2012

*  Author:				Shankar
*/

public class CategoryController implements WebController {

	Context 		ctx = null;
	CategoryHandler	ch 	= null;	

	public void doLookUp() 
	{
		if (ch == null)
		{
			try 
			{
				//ctx = getContextObject(this);
				//ch = (CategoryHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				ch = HandlerBeanConfig.get(CategoryHandler.class);
			}
			catch(Throwable t) 
			{
				Logger.log("Exception in doLookUp", "CategoryController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table role_mst
	 * 
 	 */
	
	public int addCategory(ArrayList categoryInfo) throws Throwable {     

		if (ch == null){
			doLookUp();
		}

		return ch.addCategory(categoryInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int checkCategoryExists(String categoryName, String groupId) throws Throwable {     
		 
		if (ch == null){
			doLookUp();
		}
	
		return ch.checkCategoryExists(categoryName,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCategoriesList(String groupId) throws Throwable {     

		if (ch == null){
			doLookUp();
		}
	
		return ch.getCategoriesList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getActiveCategoriesList(String groupId) throws Throwable {     

		if (ch == null){
			doLookUp();
		}
	
		return ch.getActiveCategoriesList(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCategoryDetails(String categoryId, String groupId) throws Throwable {     

        if (ch == null){
			doLookUp();
		}
	
		return ch.getCategoryDetails(categoryId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyCategory(ArrayList formData, String groupId) throws Throwable {     

		if (ch == null){
			doLookUp();
		}
	
		return ch.modifyCategory(formData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	

	public int checkCategoryExists(String categoryName, String categoryId, String groupId) throws Throwable {     
		
		if (ch == null){
			doLookUp();
		}
	
		return ch.checkCategoryExists(categoryName, categoryId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int deleteCategory(String categoryId, String groupId) throws Throwable {     

		if (ch == null){
			doLookUp();
		}
	
		return ch.deleteCategory(categoryId,groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}


	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "CategoryController -- WEB Contoller.";
	}

}