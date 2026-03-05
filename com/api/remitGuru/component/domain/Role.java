/*
 * @(#)Role.java	16-Mar-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.component.util.RequestAttributeTypes;


/**
*  Class Name:			Role

*  Class Description:	This class use to manage Role details.

*  Methods List:         
 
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

*  List of JSPs associated with this class:	 secure/admin/addRoleAction.jsp

*  Version:				1.00, 16-Mar-2012

*  Author:				Avenues
*/

public class Role implements Serializable {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;


	/**
	 *	Default no parameter constructor
	 */

	public Role(){

		repository = new SQLRepository();
	}

	/**
	 * This method provides functionality to insert the table role_mst
	 * 
	 */
	public int addRole(ArrayList roleInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)roleInfo.get(3));
		
		try
		{
			int result = checkRoleExists((String)roleInfo.get(0), (String)roleInfo.get(3));

			if (result != -9)
			{
				insQry.append(" INSERT INTO role_mst (	");
				insQry.append("		roleName,			");
				insQry.append("		roleDesc,				");
				insQry.append("		roleType,				");
				insQry.append("		isActive,		 		");
				insQry.append("		createdBy,				");
				insQry.append("		createdUlId,			");
				insQry.append("		createdDate ) VALUES (	");
				insQry.append("		?, ?, ?, ?, ?, ?, " + currentdatetime + " )");
	
				params.add((String)roleInfo.get(0));
				paramTypes.add(0);
				params.add((String)roleInfo.get(1));
				paramTypes.add(0);
				params.add((String)roleInfo.get(2));
				paramTypes.add(0);
				params.add("Y");
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
				paramTypes.add(0);

				try 
				{
					//Logger.log("addRole : "+insQry.toString(), "Role.java", "Role", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)roleInfo.get(3));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addRole", "Role.java", "Role", t, Logger.CRITICAL, (String)roleInfo.get(3));
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addRole", "Role.java", "Role", t, Logger.CRITICAL, (String)roleInfo.get(3));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		
		return insertResult;
	}

	public int checkRoleExists(String roleName, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT roleName FROM role_mst WHERE upper(roleName) = upper( ? )");

		params.add(roleName);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkRoleExists : "+selectRecordQry.toString(), "Role.java", "Role", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkRoleExists", "Role.java", "Role", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}
		
		return result;
	}

	public int deleteRole(String roleId, String groupId)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer(1000);
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try
		{	   
			updQry.append(" UPDATE	role_mst SET	");
			updQry.append("			isActive	= 'N',      	");
			updQry.append("		    updatedBy	= ?,		");
			updQry.append("		    updatedUlId	= ?,		");
			updQry.append("		    updatedDate	= "+currentdatetime+" ");
			updQry.append(" WHERE	roleId		= ?		");
			
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
			paramTypes.add(0);
			params.add(roleId);
			paramTypes.add(0);

			//Logger.log("deleteRole : "+updQry.toString(), "Role.java", "Role", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in deleteRole", "Role.java", "Role", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;	
			updQry     = null;
		}

		return updateResult;
	}	
	
	public ArrayList getRolesList(String groupId)
	{
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();		

		query.append(" SELECT					");
		query.append("		roleId,				");
		query.append("		roleName,			");
		query.append("		isActive			");
		query.append(" FROM						");
		query.append("		role_mst	 		");
		query.append(" ORDER BY					");
		query.append("		roleName			");

		try
		{
			//Logger.log("getActiveRolesList"+query, "Role.java", "Role", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveRolesList", "Role.java", "Role", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getActiveRolesList(String groupId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();		

		query.append(" SELECT					");
		query.append("		roleId,				");
		query.append("		roleName,			");
		query.append("		roleType			");
		query.append(" FROM						");
		query.append("		role_mst	 		");
		query.append(" WHERE				    ");
		query.append("		isActive = 'Y'		");
		query.append(" ORDER BY					");
		query.append("		roleName			");

		try
		{
			//Logger.log("getActiveRolesList"+query, "Role.java", "Role", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveRolesList", "Role.java", "Role", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getRoleDetails(String roleId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT                       ");
		query.append("		roleName,			    ");
		query.append("		roleDesc,			    ");
		query.append("		roleType,			    ");
		query.append("		isActive				");
		query.append(" FROM							");
		query.append("		role_mst				");
		query.append(" WHERE					    ");
		query.append("		roleId = ?				");
		
		params.add(roleId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getRoleDetails"+query, "Role.java", "Role", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRoleDetails", "Role.java", "Role", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;	
			query      = null;
		}

		return result;
	}

	public ArrayList getUserRoleDetails(ArrayList roleInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT						");
		query.append(" 		a.roleId, 				");
		query.append(" 		a.roleName, 				");
		query.append(" 		a.roleType, 				");
		query.append(" 		a.roleDesc, 				");
		query.append(" 		a.isActive 				");
		query.append(" FROM 						");
		query.append(" 		role_mst a, UserMaster b 		");
		query.append(" WHERE 						");
		query.append(" 		a.roleId = b.roleId			");
		query.append(" AND	b.groupId		= ?		");
		query.append(" AND	b.loginId		= ?		");
		
		params.add((String)roleInfo.get(0));
		paramTypes.add(0);
		params.add((String)roleInfo.get(1));
		paramTypes.add(0);		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)roleInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserRoleDetails for bank", "Role.java", "Role", t, Logger.CRITICAL, (String)roleInfo.get(0));
			result = null;
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query       = null;
		}
		
		return result;
	}


	public int modifyRole(ArrayList formData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)formData.get(5));
		try
		{
			int result = checkRoleExists((String)formData.get(0), (String)formData.get(4),(String)formData.get(5));

			if (result != -9)
			{
				updQry.append(" UPDATE	role_mst  SET		");
				updQry.append("		roleName		= ? ,	");
				updQry.append("		roleDesc		= ? ,	");	
				updQry.append("		roleType		= ? ,	");
				updQry.append("		isActive		= ?,	");
				updQry.append("		updatedBy	= ?,	");
				updQry.append("		updatedUlId	= ?,	");
				updQry.append("		updatedDate	= "+currentdatetime+" ");
				updQry.append(" WHERE	roleId	= ?			");

				params.add((String)formData.get(0));
				paramTypes.add(0);
				params.add((String)formData.get(1));
				paramTypes.add(0);
				params.add((String)formData.get(2));
				paramTypes.add(0);
				params.add((String)formData.get(3));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
				params.add((String)formData.get(4));
				paramTypes.add(0);
							
				//Logger.log("modifyRole: "+updQry.toString(), "Role.java", "Role", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(5));		
			}
			else
			{
				updateResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyRole", "Role.java", "Role", t, Logger.CRITICAL, (String)formData.get(5));
			updateResult = -1;
		}
		finally
		{
			params      = null;
			paramTypes  = null;	
			updQry      = null;
		}

		return updateResult;
	}
	
	public int checkRoleExists(String roleName, String roleId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT roleName FROM role_mst WHERE upper(roleName) = upper( ? ) and roleId <> ? ");

		params.add(roleName);
		paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkRoleExists : "+selectRecordQry.toString(), "Role.java", "Role", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);	
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkRoleExists", "Role.java", "Role", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params 				= null;
			paramTypes 			= null;	
			recordData 			= null;
			selectRecordQry 	= null;
		}		

		return result;
	}
	
	public ArrayList getActiveRolesForType(String roleType, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT					");
		query.append("		roleId,				");
		query.append("		roleName,			");
		query.append("		roleType,			");
		query.append("		roleDesc			");
		query.append(" FROM						");
		query.append("		role_mst	 		");
		query.append(" WHERE				    ");
		query.append("		isActive = 'Y'		");

		/*if ("ALN".equalsIgnoreCase(groupId)) {
			query.append(" AND	roleType in ( ? ) ");
			params.add(roleType);
			paramTypes.add(0);
		} else {*/
			query.append(" AND	roleType in ( " + roleType + " ) ");
		//}

		query.append(" ORDER BY					");
		query.append("		roleType, roleName	");
		
		//params.add(roleType);
		//paramTypes.add(0);

		try
		{
			//Logger.log("getActiveRolesForType"+query + "\n params : " + params, "Role.java", "Role", null, Logger.INFO);
			/*if ("ALN".equalsIgnoreCase(groupId)) {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n 512 getActiveRolesForType"+query + "\n params : " + params + " params: " + params , "Role.java", "Role", null, Logger.INFO);
			}else {*/
				result = repository.getRepositoryItems(query, groupId);				
			//}			
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveRolesForType", "Role.java", "Role", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;	
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getUserInfo(String groupId,String uid)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		int u_id=0;
		try{
			u_id = Integer.parseInt(uid);
		}catch(Exception e){
			
		}
		 
		query.append(" SELECT userId FROM UserMaster       "); 
		query.append(" WHERE  groupId= ? AND      	"); 
		if(u_id > 0){
			query.append(" userId = ?    OR    			"); 
		}
		query.append(" loginId = ?      			 "); 
		
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		if(u_id > 0){
			params.add(uid);
			paramTypes.add(0);
		}
		params.add(uid);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("Res "+result.size()+"  Query : "+query+"\n "+params, "mapUserRoles.jsp", "mapUserRoles", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getting user: ", "mapUserRoles.jsp", "mapUserRoles", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}


	public ArrayList getRoles(String groupId,String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		 
		query.append("  select  a.roleId,a.roleName from role_mst a         "); 
		query.append(" LEFT JOIN user_roles c on a.roleId=c.roleId,   	"); 
		query.append("  UserMaster b										");
		query.append("  where c.roleId IS NULL								");
		query.append("  and b.userId=? and b.roleId <> a.roleId				");
		
		params.add(userId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("Res "+result.size()+"  Query : "+query+"\n "+params, "mapUserRoles.jsp", "mapUserRoles", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getting user: ", "mapUserRoles.jsp", "mapUserRoles", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}

	public ArrayList getUserRoles(String groupId, String userIdStr)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		 
	   	query.append("select a.roleId,a.roleName from role_mst a ,user_roles b ");
	   	query.append(" WHERE a.roleId = b.roleId AND			");
	   	query.append(" b.userId=?					");
		
	   	params.add(userIdStr);
	   	paramTypes.add(0);
	   	
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("Res "+result.size()+"  Query : "+query+"\n "+params, "mapUserRoles.jsp", "mapUserRoles", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getting user: ", "mapUserRoles.jsp", "mapUserRoles", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getRolesData(String groupId,String roles)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		 
		query.append(" SELECT      "); 
		query.append(" 	roleId,  	"); 
		//query.append(" 	roleName,	");
		//query.append(" 	roleType,	");
		//query.append(" 	roleDesc,	");
		query.append(" 	isActive     ");
		query.append(" FROM role_mst ");
		query.append(" WHERE         ");
		query.append(" roleId IN (	");
		
		if(roles.contains("~")){
			String[] temp = roles.split("~");
			String args="";
			for(int i=0;i<temp.length;i++){
				if(i==0) args = "?";
				else args +=" ,?";
				
				params.add(temp[i]);
				paramTypes.add(0);
			}
			query.append( args);
		}else{
			query.append( "?" );
			params.add(roles);
			paramTypes.add(0);
		}
		query.append(" 	)");
		
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("Res "+result.size()+"  Query : "+query+"\n "+params, "mapUserRolesAction.jsp", "mapUserRolesAction", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getting user: ", "mapUserRolesAction.jsp", "mapUserRolesAction", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public int updateRoles(String groupId,String userIdStr, ArrayList roleData)
	{
		ArrayList params = new ArrayList();
		ArrayList paramTypes = new ArrayList();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;

		try {

				
				int result = 0;
				insQry.append(" DELETE FROM user_roles WHERE userId =? 		");
				
				params.add(userIdStr);
				paramTypes.add(0);
		
					
				result = repository.executeQuery(insQry, params, paramTypes, groupId);
				
				ArrayList paramsList = new ArrayList();
				ArrayList paramTypesList = new ArrayList();
				ArrayList queries = new ArrayList();
				for(int i=0;i<roleData.size();i++){
					insQry = new StringBuffer();
					params = new ArrayList();       
					paramTypes = new ArrayList(); 
					
					String[] temp = (String[]) roleData.get(i);
					
					insQry.append(" INSERT INTO user_roles(groupId,userId,roleId,isActive)	");
					insQry.append(" VALUES( ?,?,?,?)");

					params.add(groupId);
					paramTypes.add(0);
					
					params.add(userIdStr);
					paramTypes.add(0);
					
					params.add(temp[0]);
					paramTypes.add(0);
					params.add(temp[1]);
					paramTypes.add(0);
									
					
					queries.add(insQry);
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
				}
				
				insertResult = repository.executeBatch(queries, paramsList, paramTypesList, groupId);
				Logger.log("Insert 1"+insertResult +"\n" +queries+"\n "+paramsList, "mapUserRolesAction.jsp", "mapUserRolesAction", null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in addDisbursementPartnerConfigAction", "mapUserRolesAction.jsp", "mapUserRolesAction", t, Logger.CRITICAL);
				insertResult = -1;
			} finally {
				params = null;
				paramTypes = null;
				insQry = null;
			}
		return insertResult;
	}
	
	public boolean getRoleInfo(String groupId,String userId, String roleId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		
		query.append(" SELECT						       "); 
		query.append(" 	a.userId,					       "); 
		query.append(" 	a.roleId					       "); 
		query.append(" FROM							       "); 
		query.append("  	UserMaster a ,role_mst b 		"); 
		query.append(" WHERE								  "); 
		query.append("  	a.groupId = ? 				    ");
		query.append(" AND	a.userId = 	?		    ");
		query.append("  AND	a.roleId = b.roleId	 		");
		query.append(" 	AND a.roleId=?		 	");
		query.append(" UNION                       		");
		query.append(" SELECT                              ");
		query.append(" 	a.userId,				      	");
		query.append(" 	a.roleId             		");
		query.append(" FROM							 		");
		query.append("  	user_roles a     	");    
		query.append("  WHERE						");
		query.append("  	a.groupId = ?			");	     
		query.append("  AND	a.userId = ?	");	
		query.append("  AND a.roleId=?		 	");
		query.append("  AND	a.isActive = 'Y'     	");

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
			Logger.log("changing Role: "+result.size()+"\n"+query+"\n"+params, "changeRole.jsp", "ChnageRole", null, Logger.INFO, groupId);

		}
		catch(Throwable t)
		{
			Logger.log("Error in changing Role: ", "changeRole.jsp", "ChnageRole", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result.size() > 0;
	}
}

