/*
 * @(#)GroupServiceCharge.java	24-April-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.PromoApplicableDataObj;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			GroupServiceCharge

*  Class Description:	This class use to manage GroupServiceCharge details.

*  Methods List:         

    public int addgroupServiceChargeBreakUp(ArrayList serviceChargeInfo);
	
	public ArrayList getGroupServiceChargeBreakUp(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency, String receiveModeCode);
	
	public int modifyGroupServiceChargeMaker(ArrayList grpCtryCurrencyInfo);
	
	public int modifyGroupServiceChargeChecker(ArrayList grpCtryCurrencyInfo);
	

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupServiceChargeAction.jsp

*  Version:				1.00, 24-April-2012

*  Author:				Shankar
*/


public class GroupServiceCharge implements Serializable{
	
	// SCERR1001 = "Service Charge Define."
	private String serviceChargeErrCode = "";  //Service Charge Error Code starts from 1001 eg : SCERR1001
	private String serviceChargeErrMsg = "";
	private HashMap serviceChargeErrParam = new HashMap();

	/**
	 * Stores amount user wishes to transact
	 */
	double destinationAmt				= 0.0;

	float	groupServiceCharge   		= 0.0f;
	String	isGroupSvcChargeApplicable	= null;
	float	custServiceCharge   		= 0.0f;
	String	isCustSvcChargeApplicable	= null;
	String	flatPercFlag				= null;
	float	fircFee						= 0.0f;
	double	totalServiceCharge			= 0.0;
	
	float merchServiceCharge			= 0.0f;	
	String isMerchSvcChargeApplicable 	= "N";
	String serviceChargeflatPercFlag 	= null;
	
	ArrayList serviceChargeAL			= new ArrayList();
	ArrayList merchServiceChargeAL		= new ArrayList();
	double	  maxtotalServiceCharge		= 0.0;
	int	maxtotalServiceChargeIndex		= 0;
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupServiceCharge(){

		repository = new SQLRepository();
	}
	
	public int addgroupServiceChargeBreakUp(ArrayList serviceChargeInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)serviceChargeInfo.get(1));
		
		try
		{
			RGSequence rgSeq = new RGSequence();
			String groupSvcId = rgSeq.getNextGroupSvcId((String)serviceChargeInfo.get(1));
			rgSeq = null;

			insQry.append(" INSERT INTO groupServiceChargeBreakUp (		");
			insQry.append("		groupSvcId,								"); //0
			insQry.append("		groupId,								");//1
			insQry.append("		recordStatus,							"); //default
			insQry.append("		sendCountryCode,						");//2
			insQry.append("		sendCurrencyCode,						");//3 
			insQry.append("		recvCountryCode,						");//4
			insQry.append("		recvCurrencyCode,						");//5 
			insQry.append("		sendModeCode,							");//6
			insQry.append("		programCode,							");//7
			insQry.append("		receiveModeCode,						");//8
			insQry.append("		roleId,									");//9
			insQry.append("		rangeFrom,					            ");//10
			insQry.append("		rangeTo,						        ");//11 
			insQry.append("		groupServiceCharge,					    ");//12 
			insQry.append("		isGroupSvcChargeApplicable,				");//13
			insQry.append("		custServiceCharge,				        ");//14
			insQry.append("		isCustSvcChargeApplicable,				");//15
			insQry.append("		flatpercflag,							");//16
			insQry.append("		fircFee,								");//17
			insQry.append("		isACtive,								");//18
			insQry.append("		updatedBy,								");//19        
			insQry.append("		updatedUlId,							");//19        
			insQry.append("		updatedDate)							");//20
			insQry.append("	     VALUES ( ?, ?, ? , ?, ?, ?, ?,	?, ?, ?, ?,	");
			insQry.append("		?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " + currentdatetime + ")");
									

			params.add(groupSvcId);//groupSvcId
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(1));//groupId
			paramTypes.add(0);
			params.add("U");//recordStatus
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(2));//sendCountryCode
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(3));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(4));//recvCountryCode
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(5));//recvCurrencyCode
			paramTypes.add(0);
			
			params.add((String)serviceChargeInfo.get(16));//sendModeCode
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(17));//programCode
			paramTypes.add(0);
			
			params.add((String)serviceChargeInfo.get(6));//receiveModeCode
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(7));//roleId
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(8));//rangeFrom
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(9));//rangeTo
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(10));//groupServiceCharge
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(11));//isGroupSvcChargeApplicable
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(12));//custServiceCharge
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(13));//isCustSvcChargeApplicable
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(14));//flatpercflag
			paramTypes.add(0);
			params.add((String)serviceChargeInfo.get(15));//fircFee
			paramTypes.add(0);
			params.add("Y");//isActive
			paramTypes.add(0);
			//params.add((String)serviceChargeInfo.get(0));//updatedBy
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);

			try 
			{				
				//Logger.log("addgroupServiceChargeBreakUp()   insQry : " + insQry + "  \n params :"  + params, "GroupServiceCharge.java", "GroupServiceCharge", null, Logger.CRITICAL);
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)serviceChargeInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addgroupServiceChargeBreakUp()", "GroupServiceCharge.java", "GroupServiceCharge", t, Logger.CRITICAL, (String)serviceChargeInfo.get(1));
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addgroupServiceChargeBreakUp()", "GroupServiceCharge.java", "GroupServiceCharge", t, Logger.CRITICAL, (String)serviceChargeInfo.get(1));
			insertResult = -1;
		}

		finally
		{
			insQry       = null;
			params       = null;
			paramTypes   = null;			
		}	

		return insertResult;
	} 	
	
	public ArrayList getGroupServiceChargeBreakUp(String groupId, String sendCountry, String sendCurrency, String recvCountry, String recvCurrency, String receiveModeCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 a.groupSvcId,						");
		query.append("       a.groupId,							");
		query.append("       a.recordStatus,					");
		query.append("       a.sendCountryCode,					");
		query.append("       a.sendCurrencyCode,				");
		query.append("       a.recvCountryCode,					");
		query.append("       a.recvCurrencyCode,				");		
		query.append("       a.receiveModeCode,					");		
		query.append("       a.roleId,							");
		query.append("       a.rangeFrom,						");
		query.append("       a.rangeTo,							");
		query.append("       a.groupServiceCharge,				");
		query.append("       a.isGroupSvcChargeApplicable,		");
		query.append("       a.custServiceCharge,				");
		query.append("       a.isCustSvcChargeApplicable,		");
		query.append("       a.flatPercFlag,					");
		query.append("       a.fircFee,							");
		query.append("       a.updatedBy,						");
		query.append("       a.updatedDate,						");
		query.append("       a.authorizedBy,					");
		query.append("       a.authorizedDate,					");
		query.append("       b.roleName,						");
		query.append("       b.roleType, 						");
		query.append("       a.isActive, 						");
		query.append("       a.sendModeCode,					");
		query.append("       a.programCode,						");
		query.append("       c.programName						");
		query.append(" FROM 									");
		query.append(" 		GroupServiceChargeBreakUp a,		");
		query.append(" 		role_mst b,							");
		query.append(" 		GrpCntCurSendModeProgram c			");
		query.append(" WHERE 									");
		query.append(" 		a.roleId = b.roleId 				");
		query.append(" AND	a.groupId			= ?				");
		query.append(" AND	a.sendCountryCode	= ?				");
		query.append(" AND	a.sendCurrencyCode	= ?				");
		query.append(" AND	a.recvCountryCode	= ?				");
		query.append(" AND	a.recvCurrencyCode	= ?				");
		query.append(" AND	a.receiveModeCode	= ?				");
		
		query.append(" AND	a.groupId			= c.groupId			");
		query.append(" AND	a.sendCountryCode	= c.countryCode		");
		query.append(" AND	a.sendCurrencyCode	= c.currencyCode	");
		query.append(" AND	a.sendModeCode	= c.sendModeCode		");
		query.append(" AND	a.programCode	= c.programCode			");
		
		query.append(" ORDER BY a.groupSvcId, a.recordStatus	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountry);
		paramTypes.add(0);
		params.add(sendCurrency);
		paramTypes.add(0);
		params.add(recvCountry);
		paramTypes.add(0);
		params.add(recvCurrency);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupServiceCharge.java", "GroupServiceCharge", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupServiceCharge.java", "GroupServiceCharge", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupServiceChargeMaker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                          = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		              = null;
		ArrayList<Integer> paramTypes	              = null;
		StringBuffer updQry		                      = new StringBuffer();
		StringBuffer insQry		                      = new StringBuffer();
		int insertResult		                      = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCtryCurrencyInfo.get(1));
		
		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+12)
			{
				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  GroupServiceChargeBreakUp 		");
					insQry.append("			 (groupSvcId, 						");
					insQry.append("		      groupId,							");
					insQry.append("		      recordStatus,						");
					insQry.append("		      sendCountryCode,					");
					insQry.append("		      sendCurrencyCode,					");
					insQry.append("		      recvCountryCode,					");
					insQry.append("		      recvCurrencyCode,					");
					
					insQry.append("		      sendModeCode,						");
					insQry.append("		      programCode,						");
					
					insQry.append("		      receiveModeCode,					");			
					insQry.append("		      roleId,							");
					insQry.append("		      rangeFrom,						");
					insQry.append("		      rangeTo,							");
					insQry.append("		      groupServiceCharge,				");
					insQry.append("		      isGroupSvcChargeApplicable,		");
					insQry.append("		      custServiceCharge,				");
					insQry.append("		      isCustSvcChargeApplicable,		");
					insQry.append("		      flatPercFlag,						");
					insQry.append("		      fircFee,							");
					insQry.append("		      isActive,							");
					insQry.append("		      updatedBy,						");
					insQry.append("		      updatedUlId,						");
					insQry.append("		      updatedDate,						");
					insQry.append("		      authorizedBy,						");
					insQry.append("		      authorizedDate)					");
					insQry.append("		      (									");
					insQry.append("		SELECT 									");
					insQry.append("			  groupSvcId, 						");
					insQry.append("		      groupId,							");
					insQry.append("		      'U',								");
					insQry.append("		      sendCountryCode,					");
					insQry.append("		      sendCurrencyCode,					");
					insQry.append("		      recvCountryCode,					");
					insQry.append("		      recvCurrencyCode,					");
					
					insQry.append("		      sendModeCode,						");
					insQry.append("		      programCode,						");
					
					insQry.append("		      receiveModeCode,					");			
					insQry.append("		      roleId,							");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      ?,								");
					insQry.append("		      " + currentdatetime + ",						");
					insQry.append("		      authorizedBy,						");
					insQry.append("		      authorizedDate					");
					insQry.append("		FROM									");
					insQry.append("			  GroupServiceChargeBreakUp			");
					insQry.append("		WHERE									");		
			        insQry.append("		groupSvcId				= ?	)		    ");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)grpCtryCurrencyInfo.get(x+3));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+4));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+5));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+6));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+7));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+8));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+9));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+10));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+11));
					paramTypes.add(0);
					//params.add((String)grpCtryCurrencyInfo.get(0));
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("modifyGroupServiceChargeBreakUp : "+ insQry.toString() +  "  \n  params : "  + params , "GroupServiceCharge.java", "GroupServiceCharge", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupServiceChargeBreakUp SET			");
					updQry.append("		rangeFrom					= ? ,			");
					updQry.append("		rangeTo						= ? ,			");
					updQry.append("		groupServiceCharge			= ? ,			");
					updQry.append("		isGroupSvcChargeApplicable	= ? ,			");
					updQry.append("		custServiceCharge			= ? ,			");
					updQry.append("		isCustSvcChargeApplicable	= ? ,			");
					updQry.append("		flatPercFlag				= ? ,			");
					updQry.append("		fircFee						= ? ,			");
					updQry.append("		isActive					= ? ,			");
					updQry.append("		updatedBy					= ? ,			");
					updQry.append("		updatedUlId					= ? ,			");
					updQry.append("		updatedDate					= " + currentdatetime + "		");	
					updQry.append("	WHERE 											");
					updQry.append("		groupSvcId					= ?				");
					updQry.append("	AND	recordStatus				= 'U'			");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)grpCtryCurrencyInfo.get(x+3));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+4));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+5));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+6));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+7));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+8));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+9));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+10));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+11));
					paramTypes.add(0);
					//params.add((String)grpCtryCurrencyInfo.get(0));
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes); 

					//Logger.log("modifyGroupServiceCharge : "+ updQry.toString() +  "  \n  params : "  + params , "GroupServiceCharge.java", "GroupServiceCharge", null, Logger.INFO);
				}
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupServiceCharge", "GroupServiceCharge.java", "GroupServiceCharge", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupServiceCharge", "GroupServiceCharge.java", "GroupServiceCharge", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	} 
	
	public int modifyGroupServiceChargeChecker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry								= new StringBuffer();
		StringBuffer delQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCtryCurrencyInfo.get(1));

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+3)
			{
				//Logger.log("X : "+ x + " - " + (String)grpCtryCurrencyInfo.get(x+1), "RGGroupServiceCharge.java", "GroupServiceCharge", null, Logger.INFO);

				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("N"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupServiceChargeBreakUp 		");
					delQry.append("	WHERE 										");
					delQry.append("		groupSvcId				= ?				");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete : "+ delQry.toString() +  "  \n  params : "  + params , "RGGroupServiceCharge.java", "GroupServiceCharge", null, Logger.INFO);
				}
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupServiceChargeBreakUp 		");
					delQry.append("	WHERE 										");
					delQry.append("		groupSvcId			= (SELECT groupSvcId FROM GroupServiceChargeBreakUp WHERE groupSvcId = ? AND recordStatus = 'U' )					");
					delQry.append("	AND	recordStatus		= 'A'				");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "RGGroupServiceCharge.java", "GroupServiceCharge", null, Logger.INFO);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupServiceChargeBreakUp SET			");
					updQry.append("		recordStatus		= 'A',					");
					//updQry.append("		updatedBy			= ? ,					");
					//updQry.append("		updatedDate			= " + currentdatetime + ",			");
					updQry.append("		authorizedBy		= ? ,					");
					updQry.append("		authorizedUlId		= ? ,					");
					updQry.append("		authorizedDate		= " + currentdatetime + "				");
					updQry.append("	WHERE 											");
					updQry.append("		groupSvcId			= ?						");
					updQry.append("	AND	recordStatus		= 'U'					");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					//params.add((String)grpCtryCurrencyInfo.get(0));
					//paramTypes.add(0);
					//params.add((String)grpCtryCurrencyInfo.get(0));
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);

					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "RGGroupServiceCharge.java", "GroupServiceCharge", null, Logger.INFO);
				}				
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupFee", "RGGroupServiceCharge.java", "GroupServiceCharge", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupFee", "RGGroupServiceCharge.java", "GroupServiceCharge", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			delQry 			= null;
			updQry 			= null;
			quries			= null;
			params   		= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList 	= null;
		}

		return insertResult;
	}
	
	public TransactionDataObj computeServiceCharge(TransactionDataObj txnObj) {
		
		txnObj = getServiceChargeBreakUp(txnObj);
		
		if(txnObj.isServiceChargeDefine())
		{
			destinationAmt = Double.parseDouble(txnObj.getTransactionDestinationAmount());
			//Logger.log("destinationAmt(GETTER())[computeServiceCharge()] : "+destinationAmt, "GroupCurrencyCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			
			//Service Charge are on Flat basis
			if(flatPercFlag.equalsIgnoreCase("F")) 
			{
				if(isGroupSvcChargeApplicable.equalsIgnoreCase("Y")) 
				{				
					totalServiceCharge += groupServiceCharge;
					txnObj.setGroupServiceCharge(""+groupServiceCharge);
				}
				else
				{
					txnObj.setGroupServiceCharge("0");
				}
				
				if(isCustSvcChargeApplicable.equalsIgnoreCase("Y")) 
				{
					totalServiceCharge += custServiceCharge;
					txnObj.setCustServiceCharge(""+custServiceCharge);
				}
				else
				{
					txnObj.setCustServiceCharge("0");
				}
			} 
			//Service Charge are on Percentage basis
			else if(flatPercFlag.equalsIgnoreCase("P")) 
			{
				if(isGroupSvcChargeApplicable.equalsIgnoreCase("Y")) 
				{
					totalServiceCharge += destinationAmt * groupServiceCharge;
					//Logger.log("totalServiceCharge((CALCULATION)) : "+totalServiceCharge, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
					txnObj.setGroupServiceCharge(""+groupServiceCharge);
				}
				else
				{
					txnObj.setGroupServiceCharge("0");
				}
				
				if(isCustSvcChargeApplicable.equalsIgnoreCase("Y")) 
				{
					totalServiceCharge += destinationAmt * custServiceCharge;
					//Logger.log("totalServiceCharge((CALCULATION)) : "+totalServiceCharge, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
					txnObj.setCustServiceCharge(""+custServiceCharge);
				}
				else
				{
					txnObj.setCustServiceCharge("0");
				}
			}
			
			if(isMerchSvcChargeApplicable.equalsIgnoreCase("Y")) 
			{
				if(serviceChargeflatPercFlag.equalsIgnoreCase("F")) 
				{
					totalServiceCharge += merchServiceCharge;
					txnObj.setMerchServiceCharge(""+merchServiceCharge);
				}
				else if(serviceChargeflatPercFlag.equalsIgnoreCase("P")) 
				{
					totalServiceCharge += destinationAmt * merchServiceCharge;
					//Logger.log("totalServiceCharge((CALCULATION)) : "+totalServiceCharge, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
					txnObj.setMerchServiceCharge(""+merchServiceCharge);
				}		
				else
				{
					txnObj.setMerchServiceCharge("0");
				}
			}
			
			//promo start for  service charge waiver
			if(txnObj.isPromoApplicable())
			{
				if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() >0)
				{
					for(Map.Entry map : txnObj.getPromoMap().entrySet())
					{
						PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();
						
						if("SCW".equalsIgnoreCase(promoDto.getPromoType()))
						{
							totalServiceCharge =  0.0d;
							break;
						}
						
						if("SCC".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									totalServiceCharge = totalServiceCharge +  Double.parseDouble(promoDto.getPromoValue());
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									totalServiceCharge = totalServiceCharge + (destinationAmt * Double.parseDouble(promoDto.getPromoValue()) * 0.01);
								}
							}
						}
						
						if("SCD".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									totalServiceCharge = totalServiceCharge -  Double.parseDouble(promoDto.getPromoValue());
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									totalServiceCharge = totalServiceCharge -  (destinationAmt * Double.parseDouble(promoDto.getPromoValue()) * 0.01);
								}
							}
							
							if(totalServiceCharge <= 0)
							{
								totalServiceCharge = 0.0d;
							}
						}
					}
				}
			}
			//promo start for  service charge waiver
			
			//Logger.log("destinationAmt((BEFORE CALCULATION)) [computeServiceCharge] : "+destinationAmt, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			//Logger.log("totalServiceCharge((BEFORE CALCULATION)) [computeServiceCharge] : "+totalServiceCharge, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			//Logger.log("fircFee((BEFORE CALCULATION)) [computeServiceCharge] : "+fircFee, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			
			destinationAmt = (destinationAmt - totalServiceCharge - fircFee);
			
			//promo start for  extra rupees
			if(txnObj.isPromoApplicable())
			{
				if(null != txnObj.getPromoMap() && txnObj.getPromoMap().size() > 0)
				{
					for(Map.Entry map : txnObj.getPromoMap().entrySet())
					{
						PromoApplicableDataObj promoDto = (PromoApplicableDataObj) map.getValue();
						
						if("ER".equalsIgnoreCase(promoDto.getPromoType()))
						{
							if("F".equalsIgnoreCase(promoDto.getPromoFlatPercFlag()))
							{
								if(null != promoDto.getPromoValue())
								{	
									destinationAmt = destinationAmt + Double.parseDouble(promoDto.getPromoValue());							
								}
							}
							else // for P - percentage 
							{
								if(null != promoDto.getPromoValue())
								{	
									destinationAmt = destinationAmt + ( destinationAmt * Double.parseDouble(promoDto.getPromoValue()) * 0.01);	
								}
							}
						}
					}
				}
			}
			//promo end for  extra rupees
			
			//Logger.log("destinationAmt((AFTER CALCULATION)) [computeServiceCharge] : "+destinationAmt, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			BigDecimal bigDestinationAmt1 = new BigDecimal("" + destinationAmt);
			//Logger.log("bigDestinationAmt1((BigDecimal)) [computeServiceCharge] : "+bigDestinationAmt1, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			//bigDestinationAmt1 = bigDestinationAmt1.setScale(2,BigDecimal.ROUND_UP);
			bigDestinationAmt1 = bigDestinationAmt1.setScale(txnObj.getDestAmtDecimals(),  txnObj.getRoundingOption());			
			
			//Logger.log("bigDestinationAmt1((ROUND_UP)) [computeServiceCharge] : "+bigDestinationAmt1, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);

			// Set all the values in the RemitDataObj - Value Object
			if(fircFee > 0.0)
			{
				txnObj.setFircFee("" + fircFee);
				txnObj.setFircFlag("Y");
			}
			else
			{
				txnObj.setFircFee("0");
				txnObj.setFircFlag("N");
			}
			txnObj.setFircFee("" + fircFee);
			txnObj.setServiceChargeFlatPercFlag(flatPercFlag);
			txnObj.setMerchServiceChargeFlatPercFlag(serviceChargeflatPercFlag);
			txnObj.setTotalServiceCharge(""+totalServiceCharge);
			txnObj.setTransactionDestinationAmount(""+bigDestinationAmt1);
			txnObj.setServiceChargeDefine(true);
		}
		else
		{
			if(!"ALN".equals(txnObj.getSendGroupId()))
			{
				serviceChargeErrCode = "SCERR1001";
				serviceChargeErrMsg = "Service Charge Not Define.";
				Logger.log("Service Charge not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getReceiveModeCode()  + ", " + txnObj.getSendModeCode() + ", " + txnObj.getProgramCode() + "]", "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
				
				if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
				{
					txnObj.setTxnErrCode(serviceChargeErrCode);
					txnObj.setTxnErrMsg(serviceChargeErrMsg);
					txnObj.setTxnErrParam(serviceChargeErrParam);
				}
			}
			else
			{
				txnObj.setFircFee("0");
				txnObj.setFircFlag("N");	
				txnObj.setServiceChargeFlatPercFlag("F");
				txnObj.setMerchServiceChargeFlatPercFlag("F");
				txnObj.setTotalServiceCharge("0");				
				txnObj.setServiceChargeDefine(true);

				Logger.log("Service Charge not define for : ALN " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getReceiveModeCode()  + ", " + txnObj.getSendModeCode() + ", " + txnObj.getProgramCode() + "]", "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
			}
		}				

		Logger.log(" Service Charge Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getRecvRoleType() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getSendModeCode() + ", " + txnObj.getProgramCode()  + "]" + "\n"
				+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
				+ "Destination Amount : " + txnObj.getRecvCurrencyCode() + " " + txnObj.getTransactionDestinationAmount() + "\n"
				+ "Cust Service Charge : " + txnObj.getCustServiceCharge() + "\n"
				+ "Group Service Charge : " + txnObj.getGroupServiceCharge() + "\n"
				+ "Merchant Service Charge : " + txnObj.getMerchServiceCharge() + "\n"
				+ "Merchant Service Charge Flag : " + txnObj.getMerchServiceChargeFlatPercFlag() + "\n"
				+ "Flat Perc Flag : " + txnObj.getServiceChargeFlatPercFlag() + "\n"
				+ "Total Service Charge : " + txnObj.getTotalServiceCharge() + "\n"
				+ "Is Service Charge Define : " + txnObj.isServiceChargeDefine() + "\n"
				+ "Firc Fee : " + txnObj.getFircFee() + "\n"
				+ "Fee Error Code : " + txnObj.getTxnErrCode() + "\n"
				+ "Fee Error Message : " + txnObj.getTxnErrMsg() + "\n"
				+ "Fee Error Param : " + txnObj.getTxnErrParam() + "\n"			
				, "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());

		return txnObj;
	}

	public TransactionDataObj getServiceChargeBreakUp(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		txnObj.setServiceChargeDefine(false);
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);	

		query.append(" SELECT							");  
		query.append("		groupServiceCharge,   		");
		query.append("		isGroupSvcChargeApplicable,	");
		query.append("		custServiceCharge,   		");
		query.append("		isCustSvcChargeApplicable,	");
		query.append("		flatPercFlag,				");
		query.append("		fircFee,					");
		query.append("		sendModeCode				");		
		query.append(" FROM 							"); 
		query.append(" 		GroupServiceChargeBreakUp	"); 
		query.append(" WHERE 							"); 
		query.append("			?						");
		query.append(" BETWEEN rangeFrom AND rangeTo	");
		query.append(" AND	groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	roleId				= ?		");
		query.append(" AND	receiveModeCode		= ?		");
		query.append(" AND	isActive			= 'Y'	");
		query.append(" AND  sendModeCode 		= ?		");
		query.append(" AND  programCode	 		= ?		");
		
		query.append(" UNION							");
		
		query.append(" SELECT							");  
		query.append("		groupServiceCharge,   		");
		query.append("		isGroupSvcChargeApplicable,	");
		query.append("		custServiceCharge,   		");
		query.append("		isCustSvcChargeApplicable,	");
		query.append("		flatPercFlag,				");
		query.append("		fircFee,					");
		query.append("		sendModeCode				");
		query.append(" FROM 							"); 
		query.append(" 		GroupServiceChargeBreakUp	"); 
		query.append(" WHERE 							"); 
		query.append("			?						");
		query.append(" BETWEEN rangeFrom AND rangeTo	");
		query.append(" AND	groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	roleId				= ?		");
		query.append(" AND	receiveModeCode		= ?		");
		query.append(" AND	isActive			= 'Y'	");
		query.append(" AND (sendModeCode IS NULL 	OR sendModeCode = '')	");
		query.append(" AND (programCode	 IS NULL	OR programCode	= '')	");
		query.append(" ORDER BY sendModeCode DESC		");
		
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvRoleId());
		paramTypes.add(0);
		params.add(txnObj.getReceiveModeCode());
		paramTypes.add(0);		
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);
		
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvRoleId());
		paramTypes.add(0);
		params.add(txnObj.getReceiveModeCode());
		paramTypes.add(0);

		try
		{			
			Logger.log("getServiceChargeBreakUp GroupServiceChargeBreakUp query : " + query +  "  \n params:  " + params, "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", null, Logger.INFO,txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getServiceChargeBreakUp GroupServiceChargeBreakUp", "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", t, Logger.CRITICAL,txnObj.getSendGroupId());
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		if(result != null && result.size() > 0)
		{
			Logger.log("Service Charge define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getSendModeCode() + ", " + txnObj.getProgramCode() + "]", "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
			
			String [] temp	= (String [])result.get(0);
			txnObj.setServiceChargeDefine(true);

			groupServiceCharge   		= Float.parseFloat(temp[0]);
			isGroupSvcChargeApplicable	= temp[1];
			custServiceCharge			= Float.parseFloat(temp[2]);
			isCustSvcChargeApplicable	= temp[3];
			flatPercFlag				= temp[4];
			fircFee						= Float.parseFloat(temp[5]);
			
			if(txnObj.getRecvRoleType() != null && txnObj.getRecvRoleType().equals("MERCH"))
			{
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				query 		= new StringBuffer();
				result 		= new ArrayList();
				
				query.append(" SELECT								");  		
				query.append("		merchServiceCharge,				"); 
				query.append("		isMerchSvcChargeApplicable,		"); 
				query.append("		serviceChargeflatPercFlag		"); 
				query.append(" FROM 								"); 
				query.append(" 		GroupMerchantChargesBreakUp		"); 
				query.append(" WHERE 							"); 
				query.append("			?						");
				query.append(" BETWEEN rangeFrom AND rangeTo	");
				query.append(" AND	groupId				= ?		"); 
				query.append(" AND	recordStatus		= 'A'	");
				query.append(" AND	sendCountryCode		= ?		");
				query.append(" AND	sendCurrencyCode	= ?		");
				query.append(" AND	recvCountryCode		= ?		");
				query.append(" AND	recvCurrencyCode	= ?		");
				query.append(" AND	sendModeCode		= ?		");
				query.append(" AND	programCode			= ?		");
				query.append(" AND	roleId				= ?		");
				query.append(" AND	userId				= ?		");
				//query.append(" AND	loginId				= ?		");
				query.append(" AND	isActive			= 'Y'	");

				params.add(roundAmount);
				paramTypes.add(4);	
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getSendCurrencyCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCurrencyCode());
				paramTypes.add(0);
				params.add(txnObj.getSendModeCode());
				paramTypes.add(0);
				params.add(txnObj.getProgramCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvRoleId());
				paramTypes.add(0);
				params.add(txnObj.getRecvUserId());
				paramTypes.add(0);
				//params.add(txnObj.getRecvLoginId());
				//paramTypes.add(0);

				try
				{			
					Logger.log("getGroupServiceCharge Merchant GroupMerchantChargesBreakUp query : " + query +  "  \n params:  " + params, "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", null, Logger.INFO,txnObj.getSendGroupId());
					result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				}
				catch(Throwable t)
				{
					Logger.log("Error in getGroupServiceCharge Merchant GroupMerchantChargesBreakUp", "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", t, Logger.CRITICAL,txnObj.getSendGroupId());
				}
				finally
				{
					params     	= null;
					paramTypes 	= null;
					query 		= null;
				}

				if(result != null && result.size() > 0)
				{
					temp	= (String [])result.get(0);

					merchServiceCharge			= Float.parseFloat(temp[0]);		
					isMerchSvcChargeApplicable	= temp[1];	
					serviceChargeflatPercFlag	= temp[2];	
				}
			}
		}

		return txnObj;
	}	
	
	public TransactionDataObj computeFixDestAmtServiceCharge(TransactionDataObj txnObj) {
		
		txnObj = getHighestServiceChargeBreakUp(txnObj);
		
		if(txnObj.isServiceChargeDefine())
		{
			destinationAmt = Double.parseDouble(txnObj.getTransactionDestinationAmount());
			//Logger.log("destinationAmt(GETTER()) [computeFixDestAmtServiceCharge]: "+destinationAmt, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			maxtotalServiceCharge = 0.0;
			maxtotalServiceChargeIndex = 0;

			for(int x = 0; x < serviceChargeAL.size(); x++)
			{
				String [] temp	= (String [])serviceChargeAL.get(x);

				groupServiceCharge   		= Float.parseFloat(temp[0]);
				isGroupSvcChargeApplicable	= temp[1];
				custServiceCharge			= Float.parseFloat(temp[2]);
				isCustSvcChargeApplicable	= temp[3];
				flatPercFlag				= temp[4];
				fircFee						= Float.parseFloat(temp[5]);
				totalServiceCharge			= 0.0;

				//Service Charge are on Flat basis
				if(flatPercFlag.equalsIgnoreCase("F")) 
				{
					if(isGroupSvcChargeApplicable.equalsIgnoreCase("Y")) 
					{				
						totalServiceCharge += groupServiceCharge;
					}
					if(isCustSvcChargeApplicable.equalsIgnoreCase("Y")) 
					{
						totalServiceCharge += custServiceCharge;
					}
				} 
				//Service Charge are on Percentage basis
				else if(flatPercFlag.equalsIgnoreCase("P")) 
				{
					if(isGroupSvcChargeApplicable.equalsIgnoreCase("Y")) 
					{
						totalServiceCharge += destinationAmt * groupServiceCharge;
						//Logger.log("totalServiceCharge(GroupServiceCharge()) [computeFixDestAmtServiceCharge]: "+totalServiceCharge, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
					}
					if(isCustSvcChargeApplicable.equalsIgnoreCase("Y")) 
					{
						totalServiceCharge += destinationAmt * custServiceCharge;
						//Logger.log("totalServiceCharge(GroupServiceCharge()) [computeFixDestAmtServiceCharge]: "+totalServiceCharge, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
					}
				}
		
				if(maxtotalServiceCharge < totalServiceCharge)
				{
					maxtotalServiceCharge = totalServiceCharge;
					maxtotalServiceChargeIndex = x;
				}
			}	

			String [] tempf	= (String [])serviceChargeAL.get(maxtotalServiceChargeIndex);

			groupServiceCharge   		= Float.parseFloat(tempf[0]);
			isGroupSvcChargeApplicable	= tempf[1];
			custServiceCharge			= Float.parseFloat(tempf[2]);
			isCustSvcChargeApplicable	= tempf[3];
			flatPercFlag				= tempf[4];
			fircFee						= Float.parseFloat(tempf[5]);
			totalServiceCharge			= 0.0;

			//Service Charge are on Flat basis
			if(flatPercFlag.equalsIgnoreCase("F")) 
			{
				if(isGroupSvcChargeApplicable.equalsIgnoreCase("Y")) 
				{				
					totalServiceCharge += groupServiceCharge;
					txnObj.setGroupServiceCharge(""+groupServiceCharge);
				}
				if(isCustSvcChargeApplicable.equalsIgnoreCase("Y")) 
				{
					totalServiceCharge += custServiceCharge;
					txnObj.setCustServiceCharge(""+custServiceCharge);
				}
			} 
			//Service Charge are on Percentage basis
			else if(flatPercFlag.equalsIgnoreCase("P")) 
			{
				if(isGroupSvcChargeApplicable.equalsIgnoreCase("Y")) 
				{
					totalServiceCharge += destinationAmt * groupServiceCharge;
					//Logger.log("totalServiceCharge(GroupServiceCharge()) :[computeFixDestAmtServiceCharge] "+totalServiceCharge, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
					txnObj.setGroupServiceCharge(""+groupServiceCharge);
				}
				if(isCustSvcChargeApplicable.equalsIgnoreCase("Y")) 
				{
					totalServiceCharge += destinationAmt * custServiceCharge;
					//Logger.log("totalServiceCharge(GroupServiceCharge()) :[computeFixDestAmtServiceCharge] "+totalServiceCharge, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
					txnObj.setCustServiceCharge(""+custServiceCharge);
				}
			}
			
			if(merchServiceChargeAL != null && merchServiceChargeAL.size() > 0)
			{
				maxtotalServiceCharge = 0.0;
				maxtotalServiceChargeIndex = 0;
				totalServiceCharge = 0.0;

				for(int x = 0; x < merchServiceChargeAL.size(); x++)
				{
					String [] temp	= (String [])merchServiceChargeAL.get(x);

					merchServiceCharge			= Float.parseFloat(temp[0]);		
					isMerchSvcChargeApplicable	= temp[1];	
					serviceChargeflatPercFlag	= temp[2];	
					totalServiceCharge			= 0.0;

					if(isMerchSvcChargeApplicable.equalsIgnoreCase("Y")) 
					{
						if(serviceChargeflatPercFlag.equalsIgnoreCase("F")) 
						{
							totalServiceCharge += merchServiceCharge;
							txnObj.setMerchServiceCharge(""+merchServiceCharge);
						}

						if(serviceChargeflatPercFlag.equalsIgnoreCase("P")) 
						{
							totalServiceCharge += destinationAmt * merchServiceCharge;
							//Logger.log("totalServiceCharge((GroupServiceCharge)) :[computeFixDestAmtServiceCharge] "+totalServiceCharge, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
							txnObj.setMerchServiceCharge(""+merchServiceCharge);
						}				
					}

					if(maxtotalServiceCharge < totalServiceCharge)
					{
						maxtotalServiceCharge = totalServiceCharge;
						maxtotalServiceChargeIndex = x;
					}
				}

				String [] temp	= (String [])merchServiceChargeAL.get(maxtotalServiceChargeIndex);

				merchServiceCharge			= Float.parseFloat(temp[0]);		
				isMerchSvcChargeApplicable	= temp[1];	
				serviceChargeflatPercFlag	= temp[2];	
				totalServiceCharge			= 0.0;

				if(isMerchSvcChargeApplicable.equalsIgnoreCase("Y")) 
				{
					if(serviceChargeflatPercFlag.equalsIgnoreCase("F")) 
					{
						totalServiceCharge += merchServiceCharge;
						txnObj.setMerchServiceCharge(""+merchServiceCharge);
					}

					if(serviceChargeflatPercFlag.equalsIgnoreCase("P")) 
					{
						totalServiceCharge += destinationAmt * merchServiceCharge;
						txnObj.setMerchServiceCharge(""+merchServiceCharge);
					}				
				}
			}
			//Logger.log("destinationAmt((BEFORE CALCULATION)) [computeServiceCharge] : "+destinationAmt, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			//Logger.log("totalServiceCharge((BEFORE CALCULATION)) [computeServiceCharge] : "+totalServiceCharge, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			//Logger.log("fircFee((BEFORE CALCULATION)) [computeServiceCharge] : "+fircFee, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			
			destinationAmt = (destinationAmt + totalServiceCharge + fircFee);
			//Logger.log("destinationAmt((AFTER CALCULATION))[computeFixDestAmtServiceCharge] : "+destinationAmt, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			BigDecimal bigDestinationAmt = new BigDecimal("" + destinationAmt);
			//Logger.log("bigDestinationAmt((BigDecimal ))[computeFixDestAmtServiceCharge] :"+bigDestinationAmt, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			//bigDestinationAmt = bigDestinationAmt.setScale(2,BigDecimal.ROUND_UP);	
			bigDestinationAmt = bigDestinationAmt.setScale(txnObj.getDestAmtDecimals(), txnObj.getRoundingOption());
			
			//Logger.log("bigDestinationAmt((ROUND_UP ))[computeFixDestAmtServiceCharge] :"+bigDestinationAmt, "GroupServiceCharge.jsp", "CONVERSIONRATELOG", null, Logger.INFO);

			// Set all the values in the RemitDataObj - Value Object
			if(fircFee > 0.0)
			{
				txnObj.setFircFee("" + fircFee);
				txnObj.setFircFlag("Y");
			}
			txnObj.setFircFee("" + fircFee);
			txnObj.setServiceChargeFlatPercFlag(flatPercFlag);
			txnObj.setMerchServiceChargeFlatPercFlag(serviceChargeflatPercFlag);
			txnObj.setTotalServiceCharge(""+totalServiceCharge);
			txnObj.setTransactionDestinationAmount(""+bigDestinationAmt);
			txnObj.setServiceChargeDefine(true);
		}
		else
		{
			serviceChargeErrCode = "SCERR1001";
			serviceChargeErrMsg = "Service Charge Not Define.";
			Logger.log("Service Charge not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getReceiveModeCode()  + ", " + txnObj.getSendModeCode() + ", " + txnObj.getProgramCode() + "]", "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
			
			if(null == txnObj.getTxnErrCode() || "".equals(txnObj.getTxnErrCode()))
			{
				txnObj.setTxnErrCode(serviceChargeErrCode);
				txnObj.setTxnErrMsg(serviceChargeErrMsg);
				txnObj.setTxnErrParam(serviceChargeErrParam);	
			}
		}			

		Logger.log(" Service Charge Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getRecvRoleType() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getSendModeCode() + ", " + txnObj.getProgramCode() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Destination Amount : " + txnObj.getRecvCurrencyCode() + " " + txnObj.getTransactionDestinationAmount() + "\n"
			+ "Cust Service Charge : " + txnObj.getCustServiceCharge() + "\n"
			+ "Group Service Charge : " + txnObj.getGroupServiceCharge() + "\n"
			+ "Merchant Service Charge : " + txnObj.getMerchServiceCharge() + "\n"
			+ "Merchant Service Charge Flag : " + txnObj.getMerchServiceChargeFlatPercFlag() + "\n"
			+ "Flat Perc Flag : " + txnObj.getServiceChargeFlatPercFlag() + "\n"
			+ "Total Service Charge : " + txnObj.getTotalServiceCharge() + "\n"
			+ "Is Service Charge Define : " + txnObj.isServiceChargeDefine() + "\n"
			+ "Firc Fee : " + txnObj.getFircFee() + "\n"
			+ "Fee Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Fee Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Fee Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());

		return txnObj;
	}

	public TransactionDataObj getHighestServiceChargeBreakUp(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		txnObj.setServiceChargeDefine(false);

		query.append(" SELECT							");  
		query.append("		groupServiceCharge,   		");
		query.append("		isGroupSvcChargeApplicable,	");
		query.append("		custServiceCharge,   		");
		query.append("		isCustSvcChargeApplicable,	");
		query.append("		flatPercFlag,				");
		query.append("		fircFee,					");
		query.append("		sendModeCode				");		
		query.append(" FROM 							"); 
		query.append(" 		GroupServiceChargeBreakUp	"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	roleId				= ?		");
		query.append(" AND	receiveModeCode		= ?		");
		query.append(" AND	isActive			= 'Y'	");
		query.append(" AND  sendModeCode 		= ?		");
		query.append(" AND  programCode	 		= ?		");
		
		query.append(" UNION							");
		
		query.append(" SELECT							");  
		query.append("		groupServiceCharge,   		");
		query.append("		isGroupSvcChargeApplicable,	");
		query.append("		custServiceCharge,   		");
		query.append("		isCustSvcChargeApplicable,	");
		query.append("		flatPercFlag,				");
		query.append("		fircFee,					");
		query.append("		sendModeCode				");
		query.append(" FROM 							"); 
		query.append(" 		GroupServiceChargeBreakUp	"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	roleId				= ?		");
		query.append(" AND	receiveModeCode		= ?		");
		query.append(" AND	isActive			= 'Y'	");
		query.append(" AND (sendModeCode IS NULL 	OR sendModeCode = '')	");
		query.append(" AND (programCode	 IS NULL	OR programCode	= '')	");
		query.append(" ORDER BY sendModeCode DESC		");
		
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvRoleId());
		paramTypes.add(0);
		params.add(txnObj.getReceiveModeCode());
		paramTypes.add(0);		
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);
		
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvRoleId());
		paramTypes.add(0);
		params.add(txnObj.getReceiveModeCode());
		paramTypes.add(0);

		try
		{			
			Logger.log("getServiceChargeBreakUp GroupServiceChargeBreakUp query : " + query +  "  \n params:  " + params, "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", null, Logger.INFO,txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getServiceChargeBreakUp GroupServiceChargeBreakUp", "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", t, Logger.CRITICAL,txnObj.getSendGroupId());
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		if(result != null && result.size() > 0)
		{
			Logger.log("Service Charge define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getSendModeCode() + ", " + txnObj.getProgramCode() + "]", "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());
			
			txnObj.setServiceChargeDefine(true);
			serviceChargeAL = new ArrayList();

			for(int x = 0; x < result.size(); x++)
			{
				serviceChargeAL.add((String [])result.get(x));
			}			

			if(txnObj.getRecvRoleType() != null && txnObj.getRecvRoleType().equals("MERCH"))
			{
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				query 		= new StringBuffer();
				result 		= new ArrayList();
				
				query.append(" SELECT								");  		
				query.append("		merchServiceCharge,				"); 
				query.append("		isMerchSvcChargeApplicable,		"); 
				query.append("		serviceChargeflatPercFlag		"); 
				query.append(" FROM 								"); 
				query.append(" 		GroupMerchantChargesBreakUp		"); 
				query.append(" WHERE 							"); 
				query.append("		groupId				= ?		"); 
				query.append(" AND	recordStatus		= 'A'	");
				query.append(" AND	sendCountryCode		= ?		");
				query.append(" AND	sendCurrencyCode	= ?		");
				query.append(" AND	recvCountryCode		= ?		");
				query.append(" AND	recvCurrencyCode	= ?		");
				query.append(" AND	sendModeCode		= ?		");
				query.append(" AND	programCode			= ?		");
				query.append(" AND	roleId				= ?		");
				query.append(" AND	userId				= ?		");
				//query.append(" AND	loginId				= ?		");
				query.append(" AND	isActive			= 'Y'	");

				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getSendCurrencyCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCurrencyCode());
				paramTypes.add(0);
				params.add(txnObj.getSendModeCode());
				paramTypes.add(0);
				params.add(txnObj.getProgramCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvRoleId());
				paramTypes.add(0);
				params.add(txnObj.getRecvUserId());
				paramTypes.add(0);
				//params.add(txnObj.getRecvLoginId());
				//paramTypes.add(0);

				try
				{			
					Logger.log("getGroupServiceCharge Merchant GroupMerchantChargesBreakUp query : " + query +  "  \n params:  " + params, "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", null, Logger.INFO,txnObj.getSendGroupId());
					result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				}
				catch(Throwable t)
				{
					Logger.log("Error in getGroupServiceCharge Merchant GroupMerchantChargesBreakUp", "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", t, Logger.CRITICAL,txnObj.getSendGroupId());
				}
				finally
				{
					params     	= null;
					paramTypes 	= null;
					query 		= null;
				}

				if(result != null && result.size() > 0)
				{
					Logger.log("Merchant Service Charge define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getRecvUserId() + ", " + txnObj.getRecvLoginId() + "]", "RGServiceChargeBreakUp.java", "ServiceChargeBreakUp", null, Logger.WARNING,txnObj.getSendGroupId());

					merchServiceChargeAL = new ArrayList();

					for(int x = 0; x < result.size(); x++)
					{
						merchServiceChargeAL.add((String [])result.get(x));
					}
				}
			}
		}

		return txnObj;
	}
	
	public ArrayList getGroupUserBackendCharges(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();

		query.append(" SELECT						        ");
		query.append(" 		senderCharges,					");
		query.append(" 		recvCharges, 					");
		query.append("		chargedTo, 						");
		query.append(" 		flatPercFlag, 					");
		query.append(" 		chargeType ,					");
		query.append(" 		isChargesApplicable 			");
		query.append(" FROM 								");
		query.append(" 		GroupUserBackendCharges 		");
		query.append(" WHERE 								");
		query.append(" 		groupId	 = ?					");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getGroupUserBackendCharges() query :"+query, "GroupServiceCharge.java", "GroupUserBackendCharges", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupUserBackendCharges()", "GroupServiceCharge.java", "GroupUserBackendCharges", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}

		return result;
	}	
	
	public ArrayList getBackendChargesDtls(ArrayList selBKCDtlsData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();
		/*******old Query End *********************/
		/*
		query.append(" SELECT						        ");
		query.append(" 		charges,						");	//0
		query.append(" 		flatPercFlag 					");	//1
		query.append(" FROM 								");
		query.append(" 		GroupUserBackendCharges 		");
		query.append(" WHERE 								");
		query.append(" 		groupId	 = ?					");
		query.append(" AND  sendCountryCode = ?				");
		query.append(" AND  sendCurrencyCode = ?			");
		query.append(" AND  recvCountryCode = ?				");
		query.append(" AND  recvCurrencyCode = ?			");
		query.append(" AND  RECVMODE = ?					"); //Delivery Mode
		query.append(" AND  PROCESSINGPARTNER = ?			"); //J&B 2962
		query.append(" AND  isActive = 'Y'					");
		query.append(" AND  recordStatus = 'A'				");
		query.append(" AND  (? between rangefrom and rangeto) "); 
		if("TRUE".equalsIgnoreCase((String)selBKCDtlsData.get(9)))
		{
			query.append(" AND  recvRole = ?					");
		}
		query.append(" UNION								");
		
		query.append(" SELECT						        ");
		query.append(" 		charges,						");	//0
		query.append(" 		flatPercFlag 					");	//1
		query.append(" FROM 								");
		query.append(" 		GroupUserBackendCharges 		");
		query.append(" WHERE 								");
		query.append(" 		groupId	 = ?					");
		query.append(" AND (sendCountryCode 	IS NULL 	OR sendCountryCode = '')	");
		query.append(" AND (sendCurrencyCode 	IS NULL 	OR sendCurrencyCode = '')	");
		query.append(" AND  recvCountryCode = ?				");
		query.append(" AND  recvCurrencyCode = ?			");
		query.append(" AND  RECVMODE = ?					"); //Delivery Mode
		query.append(" AND  PROCESSINGPARTNER = ?			"); //J&B 2962
		query.append(" AND  isActive = 'Y'					");
		query.append(" AND  recordStatus = 'A'				");
		query.append(" AND  (? between rangefrom and rangeto) "); 
		if("TRUE".equalsIgnoreCase((String)selBKCDtlsData.get(9)))
		{
			query.append(" AND  recvRole = ?					");
		}

		params.add((String)selBKCDtlsData.get(0));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(1));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(2));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(3));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(4));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(5));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(6));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(7));
		paramTypes.add(0);
		
		if("TRUE".equalsIgnoreCase((String)selBKCDtlsData.get(9)))
		{
			params.add((String)selBKCDtlsData.get(8));
			paramTypes.add(0);
		}
		
		params.add((String)selBKCDtlsData.get(0));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(3));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(4));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(5));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(6));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(7));
		paramTypes.add(0);
		if("TRUE".equalsIgnoreCase((String)selBKCDtlsData.get(9)))
		{
			params.add((String)selBKCDtlsData.get(8));
			paramTypes.add(0);
		}
		
		*/
		/*******old Query End *********************/
		
		if("POSTGRE".equals(SQLRepository.getDatabaseType((String)selBKCDtlsData.get(0)))) {
		    query.append(" SELECT       ");
		} else {
		    query.append(" SELECT TOP 1  ");
		}
		
		query.append("	  charges,                                                              ");
		query.append("	  flatpercflag,                                                         ");
		query.append("	  CASE                                                                  ");
		query.append("	    WHEN sendcountrycode = ? AND sendcurrencycode = ? THEN 1     		");
		query.append("	    WHEN (sendcountrycode IS NULL OR sendcountrycode = '')				");
		query.append("OR (sendcurrencycode IS NULL OR sendcurrencycode = '') THEN 2				");
		query.append("	    ELSE 3																");
		query.append("	  END AS priority_number											    ");
		query.append("	FROM groupuserbackendcharges                                            ");
		query.append("	WHERE groupid = ?                                                 	    ");
		query.append("	  AND recvcountrycode = ?                                           	");
		query.append("	  AND recvcurrencycode = ?                                          	");
		query.append("	  AND recvmode = ?	                                                    ");
		query.append("	  AND processingpartner = ?                                        		");
		query.append("	  AND isactive = 'Y'                                                    ");
		query.append("	  AND recordstatus = 'A'                                                ");
		query.append("	  AND ? BETWEEN rangefrom AND rangeto                           		");
		if("TRUE".equalsIgnoreCase((String)selBKCDtlsData.get(9)))
		{
			query.append("	  AND recvrole = ?	                                              ");
		}		
		query.append(" ORDER BY priority_number;                                              ");
		
		if("POSTGRE".equals(SQLRepository.getDatabaseType((String)selBKCDtlsData.get(0)))) {
		    query.append(" LIMIT 1 ");
		}
				
		params.add((String)selBKCDtlsData.get(1));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(2));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(0));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(3));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(4));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(5));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(6));
		paramTypes.add(0);
		params.add((String)selBKCDtlsData.get(7));
		paramTypes.add(0);
		if("TRUE".equalsIgnoreCase((String)selBKCDtlsData.get(9)))
		{
			params.add((String)selBKCDtlsData.get(8));
			paramTypes.add(0);
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)selBKCDtlsData.get(0));
		
			Logger.log("getGroupUserBackendCharges() query :"+query+ " \n params: "+params , "GroupServiceCharge.java", "GroupUserBackendCharges", null, Logger.INFO);
			Logger.log("\n 1589 getGroupUserBackendCharges() query :"+query+ " \n params: "+params, "GroupServiceCharge.java", "backendCharges", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupUserBackendCharges()", "GroupServiceCharge.java", "GroupUserBackendCharges", t, Logger.CRITICAL,(String)selBKCDtlsData.get(0));
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}

		return result;
	}
	
	public ArrayList getGroupUserBackendChargesData(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();
		
		query.append(" SELECT						        ");
		query.append(" 		chargeType	,					");
		query.append(" 		senderCharges,					");
		query.append(" 		recvCharges,					");
		query.append(" 		flatPercFlag,					");
		query.append(" 		chargedTo						");
		query.append(" FROM 								");
		query.append(" 		GroupUserBackendCharges 		");
		query.append(" WHERE 								");
		query.append(" 		groupId	 = ?					");
		query.append(" AND  sendCountryCode = ?				");
		query.append(" AND  recvCountryCode = ?				");
		query.append(" AND  sendModeCode = ?				");
		query.append(" AND  programCode = ?					");
		query.append(" AND  isActive = 'Y'					");
		query.append(" AND  recordStatus = 'A'				");
		query.append(" AND  isChargesApplicable = 'Y'		");
		query.append(" AND  PROCESSINGPARTNER = ?			"); // will fetch from arraylist
		query.append(" AND  (? between rangefrom and rangeto)			"); // will fetch from arraylist
		

		params.add((String)txnData.get(0));
		paramTypes.add(0);
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add((String)txnData.get(4));
		paramTypes.add(0);
		params.add((String)txnData.get(5));
		paramTypes.add(0);
		params.add((String)txnData.get(6));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(0));
			
			Logger.log("getGroupUserBackendChargesData() query :"+query +"\n params" +params, "GroupServiceCharge.java", "GroupUserBackendCharges", null, Logger.INFO,(String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupUserBackendChargesData()", "GroupServiceCharge.java", "GroupUserBackendCharges", t, Logger.CRITICAL,(String)txnData.get(0));
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}

		return result;
	}
	
	
}
