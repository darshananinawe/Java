package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.Blog;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(BlogHandler.class)
public class BlogHandlerBean implements BlogHandler {
	
	private SessionContext sessionContext =null;
	
	Blog blog =new Blog();

	public ArrayList getBlogDetailsAuthorized(ArrayList blogDetails,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
	
		return blog.getBlogDetailsAuthorized(blogDetails);
	}

	public ArrayList getAuthBlogDetails(ArrayList blogDetails,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
	
		return blog.getAuthBlogDetails(blogDetails);
	}
	
	public ArrayList getAuthBlogDetailsWithComments(ArrayList blogDetails,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.getAuthBlogDetailsWithComments(blogDetails);
	}

	public ArrayList getNextPrevPost(ArrayList blogData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.getNextPrevPost(blogData);
	}

	public int addLeaveCommentsData(ArrayList commentsData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.addLeaveCommentsData(commentsData);
	}

	public ArrayList getBlogCategory(String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.getBlogCategory(groupId);
	}

	public int addBlogDetails(ArrayList blogData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.addBlogDetails(blogData);
	}

	public ArrayList getUnuthorizedBlogDetails(ArrayList blogDetails,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.getUnuthorizedBlogDetails(blogDetails);
	}

	public int updateBlogStatus(ArrayList blogData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.updateBlogStatus(blogData);
	}

	public ArrayList getBlogDetailsUnAuthorizedComments(ArrayList blogDetails,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.getBlogDetailsUnAuthorizedComments(blogDetails);
	}

	public int updateBlogCommentStatus(ArrayList blogData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.updateBlogCommentStatus(blogData);
	}

	public ArrayList getBlogReport(ArrayList blogDetails,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.getBlogReport(blogDetails);
	}

	public ArrayList getAllBlogDetails(ArrayList blogDetails,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.getAllBlogDetails(blogDetails);
	}

	public int deleteBlog(ArrayList blogData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.deleteBlog(blogData);
	}

	public ArrayList getBlogCategorySubject(String categoryId, String groupId,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.getBlogCategorySubject(categoryId, groupId);
	}

	public ArrayList getBlog(ArrayList blogDetails,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.getBlog(blogDetails);
	}

	public int updateBlogDetails(ArrayList blogData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.updateBlogDetails(blogData);
	}
	
	public ArrayList getBlogDetailsAuthorizedComments(ArrayList blogDetails,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.getBlogDetailsAuthorizedComments(blogDetails);
	}
	
	public int addBlogCategory(ArrayList blogData,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.addBlogCategory(blogData);
	}
	
	public ArrayList getBlogCategoryDetails(ArrayList categoryInfo,Map<String,String> threadAttributes){
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.getBlogCategoryDetails(categoryInfo);
	}

	public int updateBlogCategoryDetails(ArrayList categoryInfo,Map<String,String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);

		return blog.updateBlogCategoryDetails(categoryInfo);
	}
	
}
