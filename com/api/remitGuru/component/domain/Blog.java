package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.CurrentThreadRequest;


/**
*  Class Name:			Blog

*  Class Description:	This class use to manage Blog details.

*  Methods List:  

	public ArrayList getBlogDetailsAuthorized(ArrayList blogDetails)
	
	public ArrayList getAuthBlogDetails(ArrayList blogDetails)
	
	public ArrayList getAuthBlogDetailsWithComments(ArrayList blogDetails)
	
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
	
	public ArrayList getBlogDetailsAuthorizedComments(ArrayList blogDetails)
	
	public int addBlogCategory(ArrayList blogData)
	
	public ArrayList getBlogCategoryDetails(ArrayList categoryInfo)
	
	public int updateBlogCategoryDetails(ArrayList categoryInfo)
	
*  *  Method Description:	

*  List of JSPs associated with this class:	 

*  Version:				1.00, 7-Dec-2013

*  Author:				Rishikesh
*  **/

public class Blog implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public Blog(){

		repository = new SQLRepository();
	}

	public ArrayList getBlogDetailsAuthorized(ArrayList blogDetails)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		a.blogId,					");
		query.append("		a.groupId,					");
		query.append("		a.subject,					");
		query.append("		a.categoryId,				");
		query.append("		b.categoryName,				");
		query.append("		a.postedDate,				");
		query.append("		a.postedBy,					");
		query.append("		a.blogURL,					");
		query.append("		a.content,					");
		query.append("		a.recordStatus,				");
		query.append("		a.createdBy,				");
		query.append("		a.createdDate,				");
		query.append("		a.updatedBy,				");
		query.append("		a.updatedDate,				");
		query.append("		COUNT(c.blogId),			");//14
		query.append("		a.title,					");//15
		query.append("		a.keyword					");//16
		query.append(" FROM								");
		query.append("		blog a						");
		query.append("		LEFT JOIN blogComments c ON a.blogId = c.blogId AND c.recordStatus='A' ,");
		query.append("		blogCategory b				");
		query.append(" WHERE							");
		query.append("  	a.categoryId=b.categoryId	");
		query.append(" AND	a.groupId    = ?			");
		query.append(" AND	a.recordStatus    = ?		");
		
		if(!((String)blogDetails.get(2)).equals(""))
		{
			query.append(" AND	a.categoryId    = ?		");
		}
		
		if(!((String)blogDetails.get(3)).equals(""))
		{
			query.append(" AND	DATEPART(MONTH, postedDate) = ?	");
			query.append(" AND  DATEPART(YEAR, postedDate) =  ?	");	
		}

		query.append(" GROUP BY							");
		query.append("		a.blogId,					");
		query.append("		a.groupId,					");
		query.append("		a.subject,					");
		query.append("		a.categoryId,				");
		query.append("		b.categoryName,				");
		query.append("		a.postedDate,				");
		query.append("		a.postedBy,					");
		query.append("		a.blogURL,					");
		query.append("		a.content,					");
		query.append("		a.recordStatus,				");
		query.append("		a.createdBy,				");
		query.append("		a.createdDate,				");
		query.append("		a.updatedBy,				");
		query.append("		a.updatedDate,				");
		query.append("		a.title,					");
		query.append("		a.keyword					");
		query.append(" ORDER BY							");
		query.append("		a.postedDate desc			");		

		params.add((String)blogDetails.get(0)); //groupId 
		paramTypes.add(0);
		params.add((String)blogDetails.get(1)); //recordStatus
		paramTypes.add(0);

		
		if(!((String)blogDetails.get(2)).equals(""))
		{
			params.add((String)blogDetails.get(2)); //categoryId 
			paramTypes.add(0);
		}
		
		if(!((String)blogDetails.get(3)).equals(""))
		{
			params.add(((String)blogDetails.get(3)).split("~")[0]); //month 
			paramTypes.add(0);
			params.add(((String)blogDetails.get(3)).split("~")[1]); //year 
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)blogDetails.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBlogDetailsAuthorized", "blog.java", "blog", t, Logger.CRITICAL,(String)blogDetails.get(0));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getAuthBlogDetails(ArrayList blogDetails)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append("	SELECT																			");
		query.append("			a.blogId,																");//0
		query.append("			a.groupId,																");
		query.append("			a.subject,																");
		query.append("			a.categoryId,															");
		query.append("			b.categoryName,															");
		query.append("			a.postedDate,															");//5
		query.append("			a.postedBy,																");
		query.append("			a.blogURL,																");
		query.append("			a.content,																");
		query.append("			a.recordStatus,															");
		query.append("			a.createdBy,															");//10
		query.append("			a.createdDate,															");
		query.append("			a.updatedBy,															");
		query.append("			a.updatedDate,															");
		query.append("			COUNT(c.blogId),														");
		query.append("			a.keyword,																");//15
		query.append("			a.title																	");
		query.append("	FROM																			");
		query.append("			blog a																	");
		query.append("			LEFT JOIN blogComments c ON a.blogId = c.blogId AND c.recordStatus='A',	");
		query.append("			blogCategory b															");
		query.append("	WHERE																			");
		query.append("			a.categoryId=b.categoryId												");
		query.append("	AND		a.groupId = ?															");
		query.append("	AND		a.recordStatus = ?														");
		
		params.add((String)blogDetails.get(0)); //groupId 
		paramTypes.add(0);
		params.add((String)blogDetails.get(1)); //recordStatus 
		paramTypes.add(0);

		if(!(((String)blogDetails.get(2)).equals("")))
		{
			query.append("	AND		a.blogId=?																");
			params.add((String)blogDetails.get(2)); //blogId 
			paramTypes.add(0);
		}
		else
		{
			query.append("	AND		a.blogURL=?																");
			params.add((String)blogDetails.get(3)); //blogName 
			paramTypes.add(0);
		}

		query.append("	GROUP BY																		");
		query.append("			a.blogId,																");
		query.append("			a.groupId,																");
		query.append("			a.subject,																");
		query.append("			a.categoryId,															");
		query.append("			b.categoryName,															");
		query.append("			a.postedDate,															");
		query.append("			a.postedBy,																");
		query.append("			a.blogURL,																");
		query.append("			a.content,																");
		query.append("			a.recordStatus,															");
		query.append("			a.createdBy,															");
		query.append("			a.createdDate,															");
		query.append("			a.updatedBy,															");
		query.append("			a.updatedDate,															");
		query.append("			a.keyword,																");
		query.append("			a.title																	");
		query.append("	ORDER BY																		");
		query.append("			a.createdDate desc														");

		

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)blogDetails.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAuthBlogDetails", "Blog.java", "Blog", t, Logger.CRITICAL,(String)blogDetails.get(0));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getAuthBlogDetailsWithComments(ArrayList blogDetails)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT						 ");
		query.append("		parentCommentId,         ");//0
		query.append("		commentId,				 ");
		query.append("		blogId,					 ");
		query.append("		fullName,				 ");
		query.append("		emailId,				 ");
		query.append("		comments,				 ");//5
		query.append("		website,				 ");
		query.append("		commentNotificationFlag, ");
		query.append("		blogNotificationFlag,    ");
		query.append("		recordStatus,			 ");
		query.append("		ipAddress,				 ");//10
		query.append("		sessionId,				 ");
		query.append("		createdDate				 ");//12
		query.append(" FROM							 ");
		query.append("		 blogComments			 ");
		query.append(" WHERE						 ");
		query.append("	    blogId =?				");
		query.append(" GROUP BY						 ");
		query.append("		parentCommentId,          ");
		query.append("		commentId,				 ");
		query.append("		blogId,                   ");
		query.append("		fullName,				 ");
		query.append("		emailId,					 ");
		query.append("		comments,				 ");
		query.append("		website,					 ");
		query.append("		commentNotificationFlag,  ");
		query.append("		blogNotificationFlag,     ");
		query.append("		recordStatus,             ");
		query.append("		ipAddress,				 ");
		query.append("		sessionId,				 ");
		query.append("		createdDate				 ");
		query.append(" ORDER BY						 ");
		query.append("     parentCommentId           ");
	
		params.add((String)blogDetails.get(0)); //blogId 
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, (String)blogDetails.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAuthBlogDetailsWithComments", "getAuthBlogDetailsWithComments.java", "getAuthBlogDetailsWithComments", t, Logger.CRITICAL,(String)blogDetails.get(1));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getNextPrevPost(ArrayList blogData) // 0 prev / 1 next
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		if ("POSTGRE".equals(SQLRepository.getDatabaseType((String)blogData.get(2)))) {

		    query.append(" SELECT						 ");
		    query.append("		blogId	,				 ");
		    query.append("		blogURL					 ");
		    query.append(" FROM							 ");
		    query.append("		 blog					 ");
		    query.append(" WHERE						 ");
		    query.append("		blogId					 ");

		    if((Integer)blogData.get(0)==0)
		        query.append("		<						");
		    else
		        query.append("		>						");

		    query.append("		?						");
		    query.append("AND recordStatus='A'			");

		    if((Integer)blogData.get(0)==0)
		        query.append("order by blogId desc			 ");
		    else
		        query.append("order by blogId asc			 ");

		    query.append(" LIMIT 1					 ");

		}
		else {
		    query.append(" SELECT						 ");
		    query.append("		TOP 1					 ");
		    query.append("		blogId	,				 ");
		    query.append("		blogURL					 ");
		    query.append(" FROM							 ");
		    query.append("		 blog					 ");
		    query.append(" WHERE						 ");
		    query.append("		blogId					 ");

			if((Integer)blogData.get(0)==0)
			query.append("		<						");
			else
			query.append("		>						");

			query.append("		?						");
			query.append("AND recordStatus='A'			");
		
			if((Integer)blogData.get(0)==0)
				query.append("order by blogId desc			 ");
			else
				query.append("order by blogId asc			 ");

		}
		
		params.add((String)blogData.get(1)); //blogId 
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, (String)blogData.get(2));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getNextPrevPost", "blog.java", "blog", t, Logger.CRITICAL,(String)blogData.get(2));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int addLeaveCommentsData(ArrayList commentsData)
	{
		StringBuffer insQry 	= new StringBuffer();
		int result 	= -1;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String currentdatetime = SQLRepository.getCurrentDatetime((String)commentsData.get(13));
		
		try
		{
			insQry.append("	INSERT INTO blogComments				");             
			insQry.append("	           (parentCommentId,            ");  //0 
			insQry.append("	           blogId,                      ");  //1 
			insQry.append("	           fullName,                    ");  //2 
			insQry.append("	           emailId,                     ");  //3 
			insQry.append("	           loginId,                     ");  //4 
			insQry.append("	           mobileNo,                    ");  //5 
			insQry.append("	           comments,                    ");  //6
			insQry.append("	           website,                     ");  //7 
			insQry.append("	           commentNotificationFlag,     ");  //8 
			insQry.append("	           blogNotificationFlag,        ");  //9 
			insQry.append("	           recordStatus,                ");  //10 
			insQry.append("	           ipAddress,                   ");  //11 
			insQry.append("	           sessionId,                   ");  //12 
			insQry.append("	           createdDate,                 ");	 //13
			insQry.append("	           updatedDate,					");	 //14
			insQry.append("	           updatedBy	)               ");	 //15
			insQry.append("	     VALUES                             ");   
			insQry.append("	           (                            ");   
			if(((String)commentsData.get(12)).equals(""))
			{
			insQry.append("  			IDENT_CURRENT('blogComments'),        "); 
			}
			else
			{
				insQry.append("  		?,	                     		");      
			}
			insQry.append("  			?,	                     		"); //1     
			insQry.append("  			?,                           	"); //2     
			insQry.append("  			?,                           	"); //3     
			insQry.append("  			?,                           	"); //4     
			insQry.append("  			?,                           	"); //5     
			insQry.append("  			?,                           	"); //6     
			insQry.append("  			?,                           	"); //7     
			insQry.append("  			?,                           	"); //8     
			insQry.append("  			?,                           	"); //9     
			insQry.append("  			?,                           	"); //10 
			insQry.append("  			?,                           	"); //11
			insQry.append("  			?,                           	"); //12
			insQry.append("  			" + currentdatetime + ",                    	"); //13 
			insQry.append("  			" + currentdatetime + ",                   	"); //14
			insQry.append("  			?			                   	"); //15
			insQry.append("  		)                                   ");    
			
			if(!((String)commentsData.get(12)).equals(""))
			{
				params.add(((String)commentsData.get(12)));
				paramTypes.add(0);
			}

			params.add(((String)commentsData.get(0)));
			paramTypes.add(0);
			params.add(((String)commentsData.get(1)));
			paramTypes.add(0);
			params.add(((String)commentsData.get(2)));
			paramTypes.add(0);
			params.add(((String)commentsData.get(3)));
			paramTypes.add(0);
			params.add(((String)commentsData.get(4)));
			paramTypes.add(0);
			params.add(((String)commentsData.get(5)));
			paramTypes.add(0);
			params.add(((String)commentsData.get(6)));
			paramTypes.add(0);
			params.add(((String)commentsData.get(7)));
			paramTypes.add(0);
			params.add(((String)commentsData.get(8)));
			paramTypes.add(0);
			params.add(((String)commentsData.get(9)));
			paramTypes.add(0);
			params.add(((String)commentsData.get(10)));
			paramTypes.add(0);
			params.add(((String)commentsData.get(11)));
			paramTypes.add(0);
			params.add(((String)commentsData.get(2)));
			paramTypes.add(0);			
			
			try 
			{
				result = repository.executeQuery(insQry, params, paramTypes, (String)commentsData.get(13));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addLeaveCommentsData", "blog.java", "blog", t, Logger.CRITICAL,(String)commentsData.get(13));
				result = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addLeaveCommentsData", "blog.java", "blog", t, Logger.CRITICAL,(String)commentsData.get(13));
			result = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getBlogCategory(String groupId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		categoryId,			");
		query.append("		categoryName		");
		query.append(" FROM						");
		query.append("		blogCategory		");
		query.append(" ORDER BY					");
		query.append("		categoryName		");

		try
		{
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBlogCategory", "blog.java", "blog", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int addBlogDetails(ArrayList blogData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;				
		String currentdatetime = SQLRepository.getCurrentDatetime((String)blogData.get(0));
		
		try
		{
			
			insQry.append("	INSERT INTO blog (               ");
			insQry.append("	            groupId,             ");//0
			insQry.append("	            subject,             ");//1
			insQry.append("	           categoryId,           ");//2
			insQry.append("	           postedDate,           ");//3
			insQry.append("	           postedBy,             ");//4
			insQry.append("	           blogURL,              ");//5
			insQry.append("	           content,              ");//6
			insQry.append("	           recordStatus,         ");//7
			insQry.append("	           createdBy,            ");//8
			insQry.append("	           createdDate,          ");
			insQry.append("	           updatedBy,            ");//9
			insQry.append("	           updatedDate,          ");
			insQry.append("	           title,				 ");//10
			insQry.append("	           keyword)				 ");//11
			insQry.append("	     VALUES (                    "); 
			insQry.append("	          ?,                     ");//0  
			insQry.append("	          ?,                     ");//1  
			insQry.append("	          ?,                     ");//2  
			insQry.append("	          " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",(String)blogData.get(0)) + ",                     ");//3  
			insQry.append("	          ?,                     ");//4  
			insQry.append("	          ?,                     ");//5  
			insQry.append("	          ?,                     ");//6  
			insQry.append("	          ?,                     ");//7
			insQry.append("	          ?,                     ");//8
			insQry.append("	          " + currentdatetime + ",             ");  
			insQry.append("	          ?,                     ");//9
			insQry.append("	          " + currentdatetime + ",             ");
			insQry.append("	          ?,                     ");//10
			insQry.append("	          ? )                    ");//11

			params.add((String)blogData.get(0));
			paramTypes.add(0);
			params.add((String)blogData.get(1));
			paramTypes.add(0);
			params.add((String)blogData.get(2));
			paramTypes.add(0);
			params.add((String)blogData.get(3));
			paramTypes.add(0);
			params.add((String)blogData.get(4));
			paramTypes.add(0);
			params.add((String)blogData.get(5));
			paramTypes.add(0);
			params.add((String)blogData.get(6));
			paramTypes.add(0);
			params.add((String)blogData.get(7));
			paramTypes.add(0);
			params.add((String)blogData.get(8));
			paramTypes.add(0);
			params.add((String)blogData.get(8));
			paramTypes.add(0);
			params.add((String)blogData.get(9));
			paramTypes.add(0);
			params.add((String)blogData.get(10));
			paramTypes.add(0);
			
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)blogData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addBlogDetails", "addBlogDetails.java", "addBlogDetails", t, Logger.CRITICAL,(String)blogData.get(0));
				insertResult = -1;
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in addBlogDetails", "blog.java", "blog", t, Logger.CRITICAL,(String)blogData.get(0));
			insertResult = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;
		}
		return insertResult;
	}
	
	public ArrayList getUnuthorizedBlogDetails(ArrayList blogDetails)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String groupId = (String)blogDetails.get(0);
		query.append(" SELECT							");
		query.append("		a.blogId,					");
		query.append("		a.groupId,					");
		query.append("		a.subject,					");
		query.append("		a.categoryId,				");
		query.append("		b.categoryName,				");
		query.append("		a.postedDate,				");
		query.append("		a.postedBy,					");
		query.append("		a.blogURL,					");
		query.append("		a.content,					");
		query.append("		a.recordStatus,				");
		query.append("		a.createdBy,				");
		query.append("		a.createdDate,				");
		query.append("		a.updatedBy,				");
		query.append("		a.updatedDate				");
		query.append(" FROM								");
		query.append("		blog a,						");
		query.append("		blogCategory b				");
		query.append(" WHERE							");
		query.append("  	a.categoryId=b.categoryId	");
		query.append(" AND	a.recordStatus   = 'U'		");
		query.append(" AND	a.groupId    = ?			");
		query.append(" AND	a.categoryId = ?			");

		if(!((String)blogDetails.get(2)).equals("") && !((String)blogDetails.get(3)).equals(""))
		{
			query.append("AND	a.updatedDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		}

		query.append(" ORDER BY							");
		query.append("		a.updatedDate desc			");		

		params.add((String)blogDetails.get(0)); //groupId 
		paramTypes.add(0);
		params.add((String)blogDetails.get(1)); //categoryId 
		paramTypes.add(0);

		if(!((String)blogDetails.get(2)).equals("") && !((String)blogDetails.get(3)).equals(""))
		{
			params.add((String)blogDetails.get(2)); //dateTo 
			paramTypes.add(0);
			params.add((String)blogDetails.get(3)); //dateFrom 
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)blogDetails.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUnuthorizedBlogDetails", "blog.java", "blog", t, Logger.CRITICAL,(String)blogDetails.get(0));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int updateBlogStatus(ArrayList blogData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 2;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)blogData.get(1));
		
		try
		{
			for(int x=dataArrayStart; x < blogData.size(); x = x+2)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  blog SET					");
				updQry.append("		recordStatus		= ? ,		");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= " + currentdatetime + "	");	
				updQry.append("	WHERE 								");
				updQry.append("		groupId			= ?				");
				updQry.append("	AND	blogId			= ?				");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)blogData.get(x+1));
				paramTypes.add(0);
				params.add((String)blogData.get(0));
				paramTypes.add(0);
				params.add((String)blogData.get(1));
				paramTypes.add(0);
				params.add((String)blogData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("updateACHAccountMaker : "+ updQry.toString() +  "  \n  params : "  + params , "Account.java", "Account", null, Logger.INFO);
			}	

			try 
			{
				//Logger.log("updateACHAccountMaker Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Account.java", "Account", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)blogData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateBlogStatus", "blog.java", "blog", t, Logger.CRITICAL,(String)blogData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateBlogStatus", "blog.java", "blog", t, Logger.CRITICAL,(String)blogData.get(1));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getBlogDetailsUnAuthorizedComments(ArrayList blogDetails)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String groupId = (String)blogDetails.get(0);
		query.append(" SELECT							");
		query.append("		c.commentId,				");//0
		query.append("		a.groupId,					");
		query.append("		a.subject,					");
		query.append("		a.categoryId,				");
		query.append("		b.categoryName,				");
		query.append("		a.postedDate,				");//5
		query.append("		c.fullName,					");
		query.append("		a.blogURL,					");
		query.append("		a.content,					");
		query.append("		a.recordStatus,				");
		query.append("		a.createdBy,				");//10
		query.append("		a.createdDate,				");
		query.append("		a.updatedBy,				");
		query.append("		a.updatedDate,				");
		query.append("		c.comments,					");
		query.append("		c.createdDate,				");//15
		query.append("		c.recordStatus,				");
		query.append("		c.sessionId,				");//17
		query.append("		c.emailId,					");//18
		query.append("		c.recordStatus,				");//19
		query.append("		c.ipAddress,				");//20
		query.append("		c.updatedBy,				");//21
		query.append("		c.updatedDate				");//22
		query.append(" FROM								");
		query.append("		blog a,						");
		query.append("		blogCategory b,				");
		query.append("		blogComments c				");
		query.append(" WHERE							");
		query.append("  	a.categoryId=b.categoryId	");
		query.append(" AND	a.blogId=c.blogId			");
		query.append(" AND	a.groupId    = ?			");
		query.append(" AND	c.recordStatus    = ?		");
		query.append("AND	c.createdDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		query.append(" ORDER BY							");
		query.append("		c.createdDate desc			");		

		params.add((String)blogDetails.get(0)); //groupId 
		paramTypes.add(0);
		params.add((String)blogDetails.get(1)); //recordStatus 
		paramTypes.add(0);
		params.add((String)blogDetails.get(2)); //dateFrom 
		paramTypes.add(0);
		params.add((String)blogDetails.get(3)); //dateTo 
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)blogDetails.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBlogDetailsUnAuthorizedComments", "Blog.java", "Blog", t, Logger.CRITICAL,(String)blogDetails.get(0));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int updateBlogCommentStatus(ArrayList blogData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 0;
		int insertResult		                     = -1;		

		String groupId = ""; 
		if(blogData.size() > 0)
		{
			int index = blogData.size()-1;
			groupId = (String)blogData.get(index);
		}
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			for(int x=dataArrayStart; x < blogData.size()-1; x = x+3)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  blogComments SET			");
				updQry.append("		recordStatus		= ? ,		");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= " + currentdatetime + "	");	
				updQry.append("	WHERE 								");
				updQry.append("		commentId			= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)blogData.get(x+0));
				paramTypes.add(0);
				params.add((String)blogData.get(x+1));
				paramTypes.add(0);
				params.add((String)blogData.get(x+2));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateBlogCommentStatus", "blog.java", "blog", t, Logger.CRITICAL,groupId);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateBlogCommentStatus", "blog.java", "blog", t, Logger.CRITICAL,groupId);
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getBlogReport(ArrayList blogDetails)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String groupId = (String)blogDetails.get(4);
		query.append(" SELECT							");
		query.append("		a.blogId,					");
		query.append("		a.groupId,					");
		query.append("		a.subject,					");
		query.append("		a.categoryId,				");
		query.append("		c.categoryName,				");
		query.append("		a.postedDate,				");
		query.append("		a.postedBy,					");
		query.append("		a.blogURL,					");
		query.append("		a.content,					");
		query.append("		a.recordStatus,				");
		query.append("		a.createdBy,				");
		query.append("		a.createdDate,				");
		query.append("		a.updatedBy,				");
		query.append("		a.updatedDate,				");
		query.append("		Count(b.commentId)  comments_count				");
		query.append(" FROM								");
		query.append("		blog a						");
		query.append("		LEFT JOIN  blogComments b ON a.blogId=b.blogId AND b.recordStatus='A',");
		query.append("		blogCategory c				");
		query.append(" WHERE							");
		query.append("  	a.categoryId=c.categoryId	");
		query.append(" AND	a.recordStatus   = ?		");

		if(!((String)blogDetails.get(0)).equals(""))
		{
			query.append(" AND	a.categoryId = ?			");
		}

		if(!((String)blogDetails.get(1)).equals("") && !((String)blogDetails.get(2)).equals(""))
		{
			query.append("AND	a.createdDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		}

		query.append("    GROUP BY a.blogId,         ");
		query.append("     a.groupId,         ");
		query.append("     a.subject,         ");
		query.append("     a.categoryId,         ");
		query.append("     c.categoryName,         ");
		query.append("     a.postedDate,         ");
		query.append("     a.postedBy,         ");
		query.append("     a.blogURL,         ");
		query.append("     a.content,         ");
		query.append("     a.recordStatus,         ");
		query.append("     a.createdBy,         ");
		query.append("     a.createdDate,         ");
		query.append("     a.updatedBy,         ");
		query.append("     a.updatedDate         ");
				
		params.add((String)blogDetails.get(3)); //recordStatus 
		paramTypes.add(0);

		if(!((String)blogDetails.get(0)).equals(""))
		{
			params.add((String)blogDetails.get(0)); //categoryId 
			paramTypes.add(0);
		}


		if(!((String)blogDetails.get(1)).equals("") && !((String)blogDetails.get(2)).equals(""))
		{
			params.add((String)blogDetails.get(1)); //dateTo 
			paramTypes.add(0);
			params.add((String)blogDetails.get(2)); //dateFrom 
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, (String)blogDetails.get(4));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBlogReport", "blog.java", "blog", t, Logger.CRITICAL, (String)blogDetails.get(4));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getAllBlogDetails(ArrayList blogDetails)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String groupId = (String)blogDetails.get(0);
		
		query.append(" SELECT							");
		query.append("		a.blogId,					");
		query.append("		a.groupId,					");
		query.append("		a.subject,					");
		query.append("		a.categoryId,				");
		query.append("		b.categoryName,				");
		query.append("		a.postedDate,				");
		query.append("		a.postedBy,					");
		query.append("		a.blogURL,					");
		query.append("		a.content,					");
		query.append("		a.recordStatus,				");
		query.append("		a.createdBy,				");
		query.append("		a.createdDate,				");
		query.append("		a.updatedBy,				");
		query.append("		a.updatedDate				");
		query.append(" FROM								");
		query.append("		blog a,						");
		query.append("		blogCategory b				");
		query.append(" WHERE							");
		query.append("  	a.categoryId=b.categoryId	");
		query.append(" AND	a.groupId    = ?			");
		query.append(" AND	a.categoryId = ?			");

		if(!((String)blogDetails.get(2)).equals("") && !((String)blogDetails.get(3)).equals(""))
		{
			query.append("AND	a.createdDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		}

		query.append(" ORDER BY							");
		query.append("		a.createdDate desc			");		

		params.add((String)blogDetails.get(0)); //groupId 
		paramTypes.add(0);
		params.add((String)blogDetails.get(1)); //categoryId 
		paramTypes.add(0);

		if(!((String)blogDetails.get(2)).equals("") && !((String)blogDetails.get(3)).equals(""))
		{
			params.add((String)blogDetails.get(2)); //dateTo 
			paramTypes.add(0);
			params.add((String)blogDetails.get(3)); //dateFrom 
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)blogDetails.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAllBlogDetails", "blog.java", "blog", t, Logger.CRITICAL,(String)blogDetails.get(0));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int deleteBlog(ArrayList blogData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer delQry		                     = new StringBuffer();
		int dataArrayStart							 = 1;
		int deleteResult		                     = -1;		

		try
		{
			for(int x=dataArrayStart; x < blogData.size();	x++)
			{
				delQry		= new StringBuffer();

				delQry.append(" DELETE								");
				delQry.append("	FROM	blogComments				");
				delQry.append("	WHERE 								");
				delQry.append("			blogId			= ?			");

				quries.add(delQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)blogData.get(x));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				delQry		= new StringBuffer();

				delQry.append(" DELETE								");
				delQry.append("	FROM	BLOG						");
				delQry.append("	WHERE 								");
				delQry.append("		groupId			= ?				");
				delQry.append("	AND	blogId			= ?				");

				quries.add(delQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)blogData.get(0));
				paramTypes.add(0);
				params.add((String)blogData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("updateACHAccountMaker : "+ delQry.toString() +  "  \n  params : "  + params , "Account.java", "Account", null, Logger.INFO);
			}	

			try 
			{
				//Logger.log("updateACHAccountMaker Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Account.java", "Account", null, Logger.INFO);

				deleteResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)blogData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in deleteBlog", "deleteBlog.java", "blog", t, Logger.CRITICAL,(String)blogData.get(0));
				deleteResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in deleteBlog", "blog.java", "blog", t, Logger.CRITICAL,(String)blogData.get(0));
			deleteResult = -1;
		}
		finally
		{
			delQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return deleteResult;
	}
	
	public ArrayList getBlogCategorySubject(String categoryId, String groupId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		a.categoryId,				");
		query.append("		b.blogId,		            ");
		query.append("		b.subject		            ");
		query.append(" FROM								");
		query.append("		blogCategory a,				");
		query.append("		blog b						");
		query.append(" WHERE 							");
		query.append("     a.categoryId=b.categoryId	");
		query.append(" AND a.categoryId=?				");
		query.append(" ORDER BY							");
		query.append("		b.createdDate DESC			");

		params.add(categoryId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBlogCategorySubject", "blog.java", "blog", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getBlog(ArrayList blogDetails)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		a.blogId,					");
		query.append("		a.groupId,					");
		query.append("		a.subject,					");
		query.append("		a.categoryId,				");
		query.append("		b.categoryName,				");
		query.append("		a.postedDate,				");
		query.append("		a.postedBy,					");
		query.append("		a.blogURL,					");
		query.append("		a.content,					");
		query.append("		a.recordStatus,				");
		query.append("		a.createdBy,				");
		query.append("		a.createdDate,				");
		query.append("		a.updatedBy,				");
		query.append("		a.updatedDate,				");//13
		query.append("		a.title,					");//14
		query.append("		a.keyword					");//15
		query.append(" FROM								");
		query.append("		blog a,						");
		query.append("		blogCategory b				");
		query.append(" WHERE							");
		query.append("  	a.categoryId=b.categoryId	");
		query.append(" AND	a.groupId    = ?			");
		query.append(" AND	a.categoryId = ?			");
		query.append(" AND	a.blogId = ?			");


		query.append(" ORDER BY							");
		query.append("		a.createdDate desc			");		

		params.add((String)blogDetails.get(0)); //groupId 
		paramTypes.add(0);
		params.add((String)blogDetails.get(1)); //categoryId 
		paramTypes.add(0);
		params.add((String)blogDetails.get(2)); //blogId 
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)blogDetails.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBlog", "blog.java", "blog", t, Logger.CRITICAL,(String)blogDetails.get(0));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int updateBlogDetails(ArrayList blogData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		int result						= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)blogData.get(8));

		query.append(" UPDATE blog SET					");
		query.append(" 		subject		 = ?,			");
		query.append(" 		categoryId   = ?,			");
		query.append(" 		postedDate   =  " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",(String)blogData.get(8)) + ",			");
		query.append(" 		postedBy	 = ?,			");
		query.append(" 		blogURL		 = ?,			");
		query.append(" 		content		 = ?,			");
		query.append(" 		recordStatus = ?,			");
		query.append(" 		updatedDate  = " + currentdatetime + ",	");
		query.append(" 		updatedBy    = ?,			");
		query.append(" 		title		 = ?,			");
		query.append(" 		keyword      = ?			");
		query.append(" WHERE						 	");
		
		query.append(" 		 groupId = ?				");
		query.append(" AND	 blogId = ?					");
		
				
		params.add(blogData.get(0));
		paramTypes.add(0);
		params.add(blogData.get(1));
		paramTypes.add(0);
		params.add(blogData.get(2));
		paramTypes.add(0);
		params.add(blogData.get(3));
		paramTypes.add(0);
		params.add(blogData.get(4));
		paramTypes.add(0);
		params.add(blogData.get(5));
		paramTypes.add(0);
		params.add(blogData.get(6));
		paramTypes.add(0);
		params.add(blogData.get(7));
		paramTypes.add(0);
		params.add(blogData.get(10));
		paramTypes.add(0);
		params.add(blogData.get(11));
		paramTypes.add(0);
		params.add(blogData.get(8));
		paramTypes.add(0);
		params.add(blogData.get(9));
		paramTypes.add(0);
			
		try
		{
			result = repository.executeQuery(query, params, paramTypes,(String)blogData.get(8));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateBlogDetails", "blog.java", "blog", t, Logger.CRITICAL,(String)blogData.get(8));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getBlogDetailsAuthorizedComments(ArrayList blogDetails)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		c.commentId,				");//0
		query.append("		a.groupId,					");
		query.append("		a.subject,					");
		query.append("		a.categoryId,				");
		query.append("		b.categoryName,				");
		query.append("		a.postedDate,				");//5
		query.append("		c.fullName,					");
		query.append("		a.blogURL,					");
		query.append("		a.content,					");
		query.append("		a.recordStatus,				");
		query.append("		a.createdBy,				");//10
		query.append("		a.createdDate,				");
		query.append("		a.updatedBy,				");
		query.append("		a.updatedDate,				");
		query.append("		c.comments,					");
		query.append("		c.createdDate,				");//15
		query.append("		c.recordStatus,				");
		query.append("		c.sessionId,				");//17
		query.append("		c.emailId,					");//18
		query.append("		a.postedBy,					");//19
		query.append("		c.recordStatus,				");//20
		query.append("		c.ipAddress					");//21
		query.append(" FROM								");
		query.append("		blog a,						");
		query.append("		blogCategory b,				");
		query.append("		blogComments c				");
		query.append(" WHERE							");
		query.append("  	a.categoryId=b.categoryId	");
		query.append(" AND	a.blogId=c.blogId			");
		query.append(" AND	a.groupId    = ?			");
		query.append(" AND	c.recordStatus    = ?		");
		query.append(" AND	c.blogId    = ?				");

		query.append(" ORDER BY							");
		query.append("		a.createdDate desc			");		

		params.add((String)blogDetails.get(0)); //groupId 
		paramTypes.add(0);
		params.add((String)blogDetails.get(1)); //recordStatus 
		paramTypes.add(0);
		params.add((String)blogDetails.get(2)); //blogId 
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)blogDetails.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBlogDetailsAuthorizedComments", "Blog.java", "Blog", t, Logger.CRITICAL,(String)blogDetails.get(0));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int addBlogCategory(ArrayList blogData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)blogData.get(0));
		
		try
		{
			
			insQry.append("	INSERT INTO blogCategory (       ");
			insQry.append("	            groupId,			 ");//0
			insQry.append("	            categoryName,		 ");//1
			insQry.append("	           	isActive,			 ");//2
			insQry.append("				createdBy,			");
			insQry.append("				createdUlId,		");
			insQry.append("		createdDate ) VALUES (		");
			insQry.append("	          ?,                     ");//0  
			insQry.append("	          ?,                     ");//1  
			insQry.append("	          ?,                   	 ");//2  
			insQry.append("	          ?,                     "); 
			insQry.append("	          ?,                     "); 
			insQry.append("	 " + currentdatetime +" )   ");  

			
			params.add((String)blogData.get(0));
			paramTypes.add(0);
			params.add((String)blogData.get(1));
			paramTypes.add(0);
			params.add((String)blogData.get(2));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)blogData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addBlogCategory", "Blog.java", "Blog", t, Logger.CRITICAL,(String)blogData.get(0));
				insertResult = -1;
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in addBlogCategory", "Blog.java", "Blog", t, Logger.CRITICAL,(String)blogData.get(0));
			insertResult = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;
		}
		return insertResult;
	}
	
	public ArrayList getBlogCategoryDetails(ArrayList categoryInfo)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		categoryId,			");
		query.append("		groupId,			");
		query.append("		categoryName,		");
		query.append("		isActive			");
		query.append(" FROM						");
		query.append("		blogCategory		");
		query.append(" WHERE groupId=?			");
		query.append(" AND   categoryId=?		");

		
		params.add((String)categoryInfo.get(0));
		paramTypes.add(0);
		params.add((String)categoryInfo.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)categoryInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBlogCategoryDetails", "Blog.java", "Blog", t, Logger.CRITICAL,(String)categoryInfo.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int updateBlogCategoryDetails(ArrayList categoryInfo)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result=-1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)categoryInfo.get(2));
		
		query.append(" UPDATE					");
		query.append("			blogCategory	");
		query.append(" SET						");
		query.append("		categoryName=?,		");
		query.append("		isActive=?,			");
		query.append("		updatedBy	= ?,		");
		query.append("		updatedUlId	= ?,		");
		query.append("		updatedDate	= "+currentdatetime+" ");
		query.append(" WHERE groupId=?			");
		query.append(" AND   categoryId=?		");

		
		params.add((String)categoryInfo.get(0));
		paramTypes.add(0);
		params.add((String)categoryInfo.get(1));
		paramTypes.add(0);
		params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
		paramTypes.add(0);
		params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
		paramTypes.add(0);
		params.add((String)categoryInfo.get(2));
		paramTypes.add(0);
		params.add((String)categoryInfo.get(3));
		paramTypes.add(0);
		try
		{
			result = repository.executeQuery(query,params,paramTypes,(String)categoryInfo.get(2));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBlogCategoryDetails", "Blog.java", "Blog", t, Logger.CRITICAL,(String)categoryInfo.get(2));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}
}
