/*
 * @(#)BlogController.java	9-Dec-2013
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

import com.api.remitGuru.component.controller.BlogHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.Logger;

/**
*  Class Name:			Blog

*  Class Description:	This class use to manage Blog details.

*  Methods List:  

	public ArrayList getBlogDetailsAuthorized(ArrayList blogDetails)
	
	public ArrayList getAuthBlogDetails(ArrayList blogDetails)
	
	public ArrayList getNextPrevPost(ArrayList blogData) 
	
	public int addLeaveCommentsData(ArrayList commentsData)
	
	public ArrayList getBlogCategory(String groupId)
	
	public int addBlogDetails(ArrayList blogData)
	
	public ArrayList getUnuthorizedBlogDetails(ArrayList blogDetails)
	
	public int updateBlogStatus(ArrayList blogData)
	
	public ArrayList getBlogDetailsUnAuthorizedComments(ArrayList blogDetails)
	
	public int updateBlogCommentStatus(ArrayList blogData)
	
	public ArrayList getBlogReport(ArrayList blogDetails)
	
	public ArrayList getAllBlogDetails(ArrayList blogDetails)
	
	public int deleteBlog(ArrayList blogData)
	
	public ArrayList getBlogCategorySubject(String categoryId, String groupId)
	
	public ArrayList getBlog(ArrayList blogDetails)
	
	public int updateBlogDetails(ArrayList blogData)
	
	public int addBlogCategory(ArrayList blogData)
	
	public ArrayList getBlogCategoryDetails(ArrayList categoryInfo)
	
	public int updateBlogCategoryDetails(ArrayList categoryInfo)
	
*  *  Method Description:	

*  List of JSPs associated with this class:	 

*  Version:				1.00, 7-Dec-2013

*  Author:				Rishikesh
*  **/

public class BlogController implements WebController {

	Context ctx 			= null;
	BlogHandler bh		=null;
	
	public void doLookUp() {

		if (bh == null) {
			
			try {
				//ctx = getContextObject(this);
				//bh = (BlogHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				bh = HandlerBeanConfig.get(BlogHandler.class);
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "BlogController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	public ArrayList getBlogDetailsAuthorized(ArrayList blogDetails) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getBlogDetailsAuthorized(blogDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAuthBlogDetails(ArrayList blogDetails) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getAuthBlogDetails(blogDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAuthBlogDetailsWithComments(ArrayList blogDetails) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getAuthBlogDetailsWithComments(blogDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}
	
	
	public ArrayList getNextPrevPost(ArrayList blogData)  throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getNextPrevPost(blogData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int addLeaveCommentsData(ArrayList commentsData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.addLeaveCommentsData(commentsData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBlogCategory(String groupId) throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getBlogCategory(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addBlogDetails(ArrayList blogData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.addBlogDetails(blogData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUnuthorizedBlogDetails(ArrayList blogDetails)throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getUnuthorizedBlogDetails(blogDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateBlogStatus(ArrayList blogData)throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.updateBlogStatus(blogData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBlogDetailsUnAuthorizedComments(ArrayList blogDetails)throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getBlogDetailsUnAuthorizedComments(blogDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateBlogCommentStatus(ArrayList blogData)throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.updateBlogCommentStatus(blogData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBlogReport(ArrayList blogDetails)throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getBlogReport(blogDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getAllBlogDetails(ArrayList blogDetails)throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getAllBlogDetails(blogDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int deleteBlog(ArrayList blogData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.deleteBlog(blogData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getBlogCategorySubject(String categoryId, String groupId)throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getBlogCategorySubject(categoryId, groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBlog(ArrayList blogDetails)throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getBlog(blogDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateBlogDetails(ArrayList blogData)throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.updateBlogDetails(blogData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBlogDetailsAuthorizedComments(ArrayList blogDetails) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getBlogDetailsAuthorizedComments(blogDetails, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int addBlogCategory(ArrayList blogData) throws Throwable{
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.addBlogCategory(blogData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getBlogCategoryDetails(ArrayList categoryInfo) throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.getBlogCategoryDetails(categoryInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int updateBlogCategoryDetails(ArrayList categoryInfo) throws Throwable {
		
		if (bh == null) {
			doLookUp();
		}
		
		return bh.updateBlogCategoryDetails(categoryInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	// Business Methods for Controller

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() { 

		return "BlogController -- WEB Contoller.";
	}
}
