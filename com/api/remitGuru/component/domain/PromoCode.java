/*
 * @(#)PromoCode.java	20-Oct-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.PromoDataObj;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			PromoCode

*  Class Description:	This class use to manage PromoCode details.

*  Methods List:   

 	public int mapPromoGroup(ArrayList groupPromo);
	
	public ArrayList getPromoMasterList(String promoId);
	
	public int addPromoExecutive(ArrayList PromoExecutiveInfo);
	
	public int addPromoMaster(ArrayList PromoMasterInfo);
	
	public int deletePromo(String  slabRangeId);
	
	public int mapBankToPormo(ArrayList promoData, String promoId);
	
	public int modifyPromoMasterList(ArrayList promoData);
	
	public int addpromoBenefit(ArrayList promoBenefit);
	
	public ArrayList promoBenefitDetails(String rgtn, String groupId);
	
	public int addPromoDetails(ArrayList promoData);
	
	public int updatePromoDetails(ArrayList promoData);
	
	public ArrayList getPromoSlabRangeList(String promoId);

	public ArrayList getPromoResult(ArrayList promoData);

	public ArrayList getPromoResultReport(ArrayList promoData);	
	
	public int addSlabRangeDetails(ArrayList promoSlabData);
	
	public ArrayList getGroupPromoDetail(String groupId, String promoId);
	
	public ArrayList getPromoBankName(String groupId);
	
	public ArrayList getPromoGroupBankName(String groupId, String promoId);
	
	public ArrayList getPromoBenefitsDetails(String groupId,String dateFrom,String dateTo,String loginId,String rgtn,String statusRecord, String statusCode,String promoType,String promoId);

	public ArrayList getPromoLeads(String groupId, String promoId, String emailId, String dateFrom, String dateTo);
	
	public int promoIsActiveStatusUpdate(ArrayList transferFileInfo);

	public int insertRecordPromoMarketingRefCodes(ArrayList recordList);

	public int insertRecordPromoLeads(ArrayList recordList);

	public ArrayList getPromoLeads(String groupId, String promoId, String emailId)

	public ArrayList getDetailsPromoMarketingRefCodes(String promoId, String promoCode, String groupId);
	
	public ArrayList getPromoDetailsOfPromoCode(String enteredPromoCode);

	public ArrayList getPromoBeneficiary(String groupId, String promoId, String userId);
	
	public ArrayList getPromoBeneficiary(String groupId, String promoId, String userId, String dateFrom, String dateTo);

	public int insertRecordPromoBeneficiary(ArrayList recordList);
	
    public ArrayList getPromoMasterList(String isPromoBeneDefine, String isPromoMktRefDefine, String isRangeDefine, String isRecvBankNameDefine, String isCountryDefine,String isLeadsDefine, String groupId);	

	public int addPromoBenefitDetails(ArrayList promoBenefit);
	
	public ArrayList getPromoBeneficiaryDetails(String groupId, String promoId, String userId);
	
	public ArrayList getPromoDetailsByPromoName(ArrayList lpPromoData);
	
	public ArrayList getLoyaltyPointStatement(ArrayList stmtData);
	
	public ArrayList getLPPromoBenefitsData(ArrayList stmtData);
	
	public ArrayList getMktOffersDetails(ArrayList data);
	
	public ArrayList getPromoBeneficiaryDetailsByDate(ArrayList lpData);
	
	public ArrayList getCountriesForPromo(String groupId, String promoId);
	
	public int mapCountriesToPromo(ArrayList countryData, String promoId);
	
	public ArrayList getPromoBeneficiaryDetailsByPromoName(String groupId, String userId,String promoName);
	
	public boolean isCheckUserLastTxnPromo(String groupId, String userId, String loginId, String CountryCode, String CurrencyCode);
	
	public ArrayList getPromoEligibilityRemitMoney(ArrayList promoDt);
	
	public ArrayList getPromoBenefitsDetails(ArrayList promoDetails);
	
	public int checkPromoMarketCodeExists(String groupId,String promoId,String promoCode);
	
	public int addPromoMarketingRefCode(ArrayList promoInfo);
	
	public ArrayList getPromoDetails(ArrayList inputDate);
        	 						
*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addPromoMaster.jsp

*  Version:				1.00, 20-Oct-2012

*  Author:				Shankar
*/

public class PromoCode implements Serializable{
	

	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public PromoCode(){

		repository = new SQLRepository();
	}
	
	
	/**
	 * This method provides functionality to insert and update the PromoData
	 * 
	 */

	public int mapPromoGroup(ArrayList groupPromo)
	{   
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry 			= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupPromo.get(1));
		
		try
		{
			int result = checkPromoExists((String)groupPromo.get(2), (String)groupPromo.get(1));

			if (result != -9)
			{		
				insQry.append(" INSERT INTO GroupPromo (	");
				insQry.append("		groupId,				");
				insQry.append("		promoId,				");
				insQry.append("		isActive,			 	");
				insQry.append("		createdBy,				");
				insQry.append("		createdDate,			");
				insQry.append("		updatedBy,				");
				insQry.append("		updatedDate) VALUES (	");
				insQry.append("     ? , ? , ? , ? , " + currentdatetime + ", ? , " + currentdatetime + ") ");

				params.add((String)groupPromo.get(1));//groupId
				paramTypes.add(0);
				params.add((String)groupPromo.get(2));//promoId
				paramTypes.add(0);
				params.add((String)groupPromo.get(3));//isActive
				paramTypes.add(0);
				params.add((String)groupPromo.get(0));//createdBy
				paramTypes.add(0);
				params.add((String)groupPromo.get(0));//updatedBy
				paramTypes.add(0);

				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)groupPromo.get(1));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
				}
			}
			else
			{

				updQry.append(" UPDATE	GroupPromo  SET			");
				updQry.append("		isActive		= ?,		"); 
				updQry.append("		updatedBy		= ?,		"); 
				updQry.append("		updatedDate		= " + currentdatetime + "	"); 
				updQry.append(" WHERE	groupId	= ?				"); 
				updQry.append(" AND		promoId	= ?				"); 
				
				params.add(((String)groupPromo.get(3)));//isActive
				paramTypes.add(0);
				params.add((String)groupPromo.get(0));//updatedBy
				paramTypes.add(0);
				params.add(((String)groupPromo.get(1)).toUpperCase());//groupId
				paramTypes.add(0);
				params.add(((String)groupPromo.get(2)));//promoId
				paramTypes.add(0);
			
				try 
				{
					result = repository.executeQuery(updQry, params, paramTypes, (String)groupPromo.get(1));	
				}
				catch(Throwable t)
				{
					result = -1;
				}

				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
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

	public int checkPromoExists(String promoId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
        ArrayList recordData			= new ArrayList();
		int result 						= 1;
	
		StringBuffer selectRecordQry = new StringBuffer("SELECT promoId FROM GroupPromo WHERE upper(promoId) = upper( ? )  and groupId = ?");

		params.add(promoId);
		paramTypes.add(0);
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
				
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			recordData = null;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			recordData 	= null;			
		}		
		return result;
	}
	
	public ArrayList getPromoMasterList(String promoId,String groupId)
	{
		promoId = promoId == null ? "" : promoId;
		ArrayList result				= new ArrayList();
		StringBuffer query				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" 	SELECT					"); 
		query.append(" 		promoId,			");// 0  
		query.append(" 		promoName,			");// 1  
		query.append(" 		promoCode,			");// 2  
		query.append(" 		promoDesc,			");// 3  
		query.append(" 		comments,			");// 4  
		query.append(" 		sendCountryCode,	");// 5  
		query.append(" 		sendCurrencyCode,	");// 6  
		query.append(" 		recvCountryCode,	");// 7  
		query.append(" 		recvCurrencyCode,	");// 8  
		query.append(" 		promoEvent,			");// 9  
		query.append(" 		startDate,			");// 10 
		query.append(" 		endDate,			");// 11 
		query.append(" 		isRangeDefine,		");// 12 
		query.append(" 		isPromoBeneDefine,	");// 13 
		query.append(" 		isRecvBankNameDefine,");// 14 
		query.append(" 		isActive,			");// 15 
		query.append(" 		createdBy,			");// 16 
		query.append(" 		createdDate,		");// 17 
		query.append(" 		updatedBy,			");// 18 
		query.append(" 		updatedDate,		");// 19 
		query.append(" 		isPromoMktRefDefine,");// 20 
		query.append(" 		isCountryDefine,	");// 21 
		query.append(" 		isLeadsDefine		");// 22
		query.append(" 	FROM					");  
		query.append(" 		PromoMaster			"); 
		
		if(! promoId.equals(""))
		{
			query.append(" 	WHERE				"); 
			query.append(" 		promoId = ?		"); 

			params.add(promoId);
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getPromoMasterList"+query, "PromoMasterList.java", "PromoMasterList", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in select getPromoMasterList", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getPromoApplicable(ArrayList promoData)
	{
		ArrayList result				= new ArrayList();
		StringBuffer query				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		String  promoApplicableStatusCodes = EnvProperties.getPropertyValue("PROMO_APPLICABLE_STATUS_CODES") == null ? "203" : EnvProperties.getPropertyValue("PROMO_APPLICABLE_STATUS_CODES");
		
		query.append(" 	SELECT								"); 
		
		if("SQL".equals(SQLRepository.getDatabaseType((String)promoData.get(0))))
			query.append("		TOP 1				 		");
		
		query.append(" 		a.rgtn,							");// 0  
		query.append(" 		c.promoCode,					");// 1  
		query.append(" 		a.createdDate,					");// 2  
		query.append(" 		DATEADD(day,"+(String)promoData.get(3)+",a.createdDate) as nextDate,		");// 3  
		query.append(" 		DATEDIFF(day, DATEADD(day,"+(String)promoData.get(3)+",a.createdDate), GETDATE()) AS DateDiff 	,		");// 4  
		query.append(" 		convert(varchar, a.createdDate, 34) as promoFirstDate,															");// 5
		query.append(" 		convert(varchar, DATEADD(day,"+(String)promoData.get(3)+",a.createdDate), 34) as promoLastDateDate	");// 6
		query.append(" 	FROM								");  
		query.append(" 		PromoBenefits a,				"); 
		query.append(" 		PromoDetails b,					"); 
		query.append(" 		PromoMaster c,					"); 
		query.append(" 		transactions e					"); 
		
		if(("BT".equals((String)promoData.get(0)) || "BPI".equals((String)promoData.get(0)) || "SDD".equals((String)promoData.get(0)) || "MBME".equals((String)promoData.get(0)) ) && "true".equals((String)promoData.get(4)))
			query.append(" 		, TransactionStatusDetails d		"); 
			
		query.append(" 	WHERE								"); 
		query.append(" 	a.promoId = b.promoId				"); 
		query.append(" 	AND 	a.promoId = c.promoId		"); 
		query.append(" 	AND 	b.promoId = c.promoId		"); 
		query.append(" 	AND 	a.rgtn = e.rgtn				"); 
		query.append("	AND 	c.promoCode = ?						"); 
		//query.append("	AND (	a.rgtn LIKE  ?	or a.rgtn LIKE  ?	)		"); 
		query.append("	AND (	e.sendUserId in ("+(String)promoData.get(5)+") 	)		"); 
		
		if(("BT".equals((String)promoData.get(0)) || "BPI".equals((String)promoData.get(0)) || "SDD".equals((String)promoData.get(0)) || "MBME".equals((String)promoData.get(0))) && "true".equals((String)promoData.get(4)))
		{
			query.append(" 	AND 	a.rgtn = d.rgtn				");
			query.append(" 	AND 	d.rgtn = e.rgtn				"); 
			query.append("	AND 	d.statusCode in ("+promoApplicableStatusCodes+")  ");	
			query.append(" 	AND 	a.isActive = 'Y'			");
		}
		//query.append(" 	AND 	a.isActive = 'Y'			");	
		query.append(" AND a.createdDate >= ?				");
		query.append("  AND 	c.isActive = 'Y'			");
		query.append(" Order by a.createdDate desc			");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)promoData.get(0))))
			query.append("  FETCH FIRST 1 rows only   	");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)promoData.get(0))))
			query.append("  LIMIT 1   	");
		
		params.add((String)promoData.get(2));
		paramTypes.add(0);
		//params.add((String)promoData.get(1) + "%");
		//paramTypes.add(0);
		params.add((String)promoData.get(6));
		paramTypes.add(0);

		try
		{
			//Logger.log("getPromoMasterList"+query, "PromoMasterList.java", "PromoMasterList", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, (String)promoData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in select getPromoApplicable", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoData.get(0));
		}
		finally
		{
			query     = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTxnCountPromoApplicable(ArrayList txnData)
	{
		ArrayList result				= new ArrayList();
		StringBuffer query				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		int  timeDiffwithUTC = Integer.parseInt(EnvProperties.getPropertyValue("TIME_DIFF_WITH_UTC") == null ? "3" : EnvProperties.getPropertyValue("TIME_DIFF_WITH_UTC"));
		

		/*query.append(" 	SELECT					"); 
		query.append(" 		count(a.rgtn)		");// 0  
		query.append(" 	FROM					");  
		query.append(" 		transactions a,			"); 
		query.append(" 		TransactionStatusDetails b			"); 
		query.append(" 		where a.rgtn = b.rgtn			"); 
		//query.append("	AND (a.rgtn LIKE  ?	or a.rgtn LIKE  ?	)		"); 
		query.append("	AND a.sendUserId in  ("+(String)txnData.get(2)+")	"); 
		query.append(" 	AND b.statusCode in ('203','152','151')	");
		query.append("	AND b.recordStatus = 'A'				");
		query.append("  AND DATEADD(HOUR,3,a.bookingDate) BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)");

		//params.add((String)txnData.get(1)+ "%");
		//paramTypes.add(0);
		
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add((String)txnData.get(4));
		paramTypes.add(0);
		*/
		
		query.append(" SELECT					 																					");
		query.append(" 	count(a.rgtn)		                                                                                        ");
		query.append(" FROM					                                                                                        ");
		query.append(" 	transactions a,			                                                                                    ");
		query.append(" 	TransactionStatusDetails b			                                                                        ");
		query.append(" 	where a.rgtn = b.rgtn			                                                                            ");
		query.append("	AND a.sendUserId in  ("+(String)txnData.get(2)+")															"); 
		query.append(" AND b.statusCode in ('203','152','151')	                                                                    ");
		query.append(" AND b.recordStatus = 'A'				                                                                        ");
		query.append(" AND DATEADD(HOUR,"+timeDiffwithUTC+",a.bookingDate)                                                                            ");
		query.append("  BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)   						");
		query.append(" AND a.recvCountryCode IN  													");
		query.append(" 		(select p.recvCountryCode from PromoCountry p,PromoMaster q,GroupPromo r");
		query.append(" 		 	where p.promoId = q.promoId 										");
		query.append(" 		  	AND p.promoId = r.promoId											");
		query.append(" 		  	AND q.promoCode = ? 												");
		query.append(" 		 	AND q.isActive = 'Y' and r.isActive = 'Y')							");
		query.append(" AND a.bookingDate > (SELECT					                                                                ");
		query.append(" 	top 1 a.bookingDate		                                                                                    ");
		query.append(" FROM					                                                                                        ");
		query.append(" 	transactions a,			                                                                                    ");
		query.append(" 	TransactionStatusDetails b,			                                                                        ");
		query.append(" 	promoBenefits c,			                                                                                ");
		query.append(" 	PromoMaster d,			                                                                                    ");
		query.append(" 	GroupPromo e			                                                                                    ");
		query.append(" 	where a.rgtn = b.rgtn			                                                                            ");
		query.append(" 	AND a.rgtn = c.rgtn			                                                                                ");
		query.append(" 	AND c.promoId = d.promoId			                                                                        ");
		query.append(" 	AND c.promoId = e.promoId				                                                                    ");
		query.append("	AND a.sendUserId in  ("+(String)txnData.get(2)+")                                                           ");
		query.append(" AND b.statusCode in ('203','152','151')	                                                                    ");
		query.append(" AND b.recordStatus = 'A'				                                                                        ");
		query.append(" AND c.isActive = 'Y'				                                                                            ");
		query.append(" AND d.promoCode = ?			                                                                   				");
		//query.append(" AND e.groupid = 'BT'			                                                                            ");
		query.append(" AND DATEADD(HOUR,"+timeDiffwithUTC+",a.bookingDate)                                                                            ");
		query.append(" BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)   						");
		query.append(" order by a.bookingDate desc)                                                                                 ");
		
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add((String)txnData.get(4));
		paramTypes.add(0);
		params.add((String)txnData.get(5));
		paramTypes.add(0);
		params.add((String)txnData.get(5));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add((String)txnData.get(4));
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getPromoMasterList"+query, "PromoMasterList.java", "PromoMasterList", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in select getTxnCountPromoApplicable", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query     = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getCurrentMonthPromoApplicable(ArrayList txnData)
	{
		ArrayList result				= new ArrayList();
		StringBuffer query				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" 	SELECT					"); 
		query.append(" 		count(a.rgtn)		");// 0  
		query.append(" 	FROM					");  
		query.append(" 		transactions a,			"); 
		query.append(" 		TransactionStatusDetails b,			"); 
		query.append(" 		promoBenefits c,			"); 
		query.append(" 		PromoMaster d,			"); 
		query.append(" 		GroupPromo e			"); 
		query.append(" 		where a.rgtn = b.rgtn			"); 
		query.append(" 		AND a.rgtn = c.rgtn			");
		query.append(" 		AND c.promoId = d.promoId			");
		query.append(" 		AND c.promoId = e.promoId			");
		//query.append("	AND (a.rgtn LIKE  ?	or a.rgtn LIKE  ?	)		"); 
		query.append("	AND a.sendUserId in  ("+(String)txnData.get(2)+")	"); 
		query.append(" 	AND b.statusCode in ('203','152','151')	");
		query.append("	AND b.recordStatus = 'A'				");
		query.append("	AND c.isActive = 'Y'				");
		query.append("	AND d.promoCode = ?			");
		//query.append("	AND e.groupid = ?			");
		//query.append("  AND DATEADD(HOUR,3,a.bookingDate) BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)");
		query.append("  AND a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)");

		//params.add((String)txnData.get(1)+ "%");
		//paramTypes.add(0);
		params.add((String)txnData.get(5));
		paramTypes.add(0);
		//params.add((String)txnData.get(0));
		//paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add((String)txnData.get(4));
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getPromoMasterList"+query, "PromoMasterList.java", "PromoMasterList", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in select getCurrentMonthPromoApplicable", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query     = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int addPromoExecutive(ArrayList PromoExecutiveInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)PromoExecutiveInfo.get(4));
		try
		{
			int result = checkPromoExecutiveExists((String)PromoExecutiveInfo.get(1),(String)PromoExecutiveInfo.get(4));

			if (result != -9)
			{
				insQry.append(" INSERT INTO	PromoExecutive(					");
				insQry.append("		promoId,								");//1                   
				insQry.append("		executiveId,							");//2                  
				insQry.append("		isActive,								"); //3                                           
				insQry.append("		createdBy,								"); 
				insQry.append("		createdDate,							");								
				insQry.append("		updatedBy,								"); 
				insQry.append("		updatedDate) VALUES (					"); 							                  						     
				insQry.append("		?, ?, ?,?, " + currentdatetime + ",	?,				");								      
				insQry.append("		" + currentdatetime + ")								");								      
																												    
				params.add((String)PromoExecutiveInfo.get(1));
				paramTypes.add(0);
				params.add((String)PromoExecutiveInfo.get(2));
				paramTypes.add(0);
				params.add((String)PromoExecutiveInfo.get(3));
				paramTypes.add(0);
				params.add((String)PromoExecutiveInfo.get(0));  
				paramTypes.add(0);
				params.add((String)PromoExecutiveInfo.get(0));  
				paramTypes.add(0);
				
				try 
				{
					//Logger.log("addPromoExecutive : " + insQry.toString(), "PromoCode.java", "PromoCode", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)PromoExecutiveInfo.get(4));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addPromoExecutive", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)PromoExecutiveInfo.get(4));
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
			Logger.log("Error in addPromoExecutive", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)PromoExecutiveInfo.get(4));
			insertResult = -1;
		}
		finally
		{
			insQry     = null;
			params     = null;
			paramTypes = null;	
		}

		return insertResult;
	} 

	private int checkPromoExecutiveExists(String promoId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT promoId FROM PromoExecutive WHERE upper(promoId) = upper( ? )");

		params.add(promoId);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkPromoExecutiveExists : "+selectRecordQry.toString(), "PromoExecutive.java", "PromoExecutive", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkPromoExecutiveExists", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			selectRecordQry = null;
			params          = null;
			paramTypes      = null;
		}

		return result;
	}
	
	public int addPromoMaster(ArrayList PromoMasterInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		try
		{
			String groupId =  (String)PromoMasterInfo.get(19);
			
			String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
			
			int result = checkPromoMasterExists((String)PromoMasterInfo.get(1), (String)PromoMasterInfo.get(19));

			if (result != -9)
			{
				insQry.append(" INSERT INTO	PromoMaster(					");
				insQry.append("		promoName,								");  
				insQry.append("		promoCode,								"); 
				insQry.append("		promoDesc,								"); 
				insQry.append("		comments,								"); 
				insQry.append("		sendCountryCode,						"); 
				insQry.append("		sendCurrencyCode,						"); 
				insQry.append("		recvCountryCode,						"); 
				insQry.append("		recvCurrencyCode,						"); 
				insQry.append("		promoEvent,								"); 
				insQry.append("		startDate,								"); 
				insQry.append("		endDate,								"); 
				insQry.append("		isRangeDefine,							");                        
				insQry.append("		isPromoBeneDefine,						");                        
				insQry.append("		isRecvBankNameDefine,					");                        
				insQry.append("		isActive,								");                                             
				insQry.append("		createdBy,								"); 
				insQry.append("		createdDate,							");								
				insQry.append("		updatedBy,								"); 
				insQry.append("		updatedDate,							"); 							                                                   
				insQry.append("		isPromoMktRefDefine , 					"); 							                                                   
				insQry.append("		isCountryDefine,						"); 							                                                   
				insQry.append("		isLeadsDefine) VALUES (					");
				insQry.append("		 ?, ?, ?, ?, ?, ?,?,?,?,				");
				
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)PromoMasterInfo.get(19))))
				{
					insQry.append("	 	" + rgUtil.convertDateFormat("CONVERT(datetime, ? ,104)",groupId) + ",		");	
					insQry.append("	 	" + rgUtil.convertDateFormat("CONVERT(datetime, ? ,104)",groupId) + ",		");
				}
				else
				{
					insQry.append("		?,?,											");					
				}
				
				insQry.append("		?,?,												");								     
				insQry.append("		?, ?, ?, " + currentdatetime + ",	?,		");								      
				insQry.append("		" + currentdatetime + ",?,?,?)			");							      
																												    
				params.add((String)PromoMasterInfo.get(1));//promo Name
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(2));//promo Code
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(3));//promo Description
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(4));//Comments
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(5));//send Country Code
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(6));//send Currency Code
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(7));//received Country Code
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(8));//received Currency Code
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(9));//promo Event
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(10));//start Date
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(11));//End Date
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(12));//is Range Define
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(13));//isPromoBeneDefine
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(14));//isRecvBankNameDefine
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(15));//isActive
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(0));//created By
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(0));//updated By
				paramTypes.add(0);
				params.add((String)PromoMasterInfo.get(16));//isPromoMktRefDefine
				paramTypes.add(0);				
				params.add((String)PromoMasterInfo.get(17));//isCountryDefined
				paramTypes.add(0);					
				params.add((String)PromoMasterInfo.get(18));//isLeadsDefined
				paramTypes.add(0);			
				
				try 
				{					
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)PromoMasterInfo.get(19));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addPromoMaster", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)PromoMasterInfo.get(19));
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
			Logger.log("Error in addPromoMaster", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)PromoMasterInfo.get(19));
			insertResult = -1;
		}
		finally
		{
			insQry     = null;
			params     = null;
			paramTypes = null;	
		}

		return insertResult;
	} 

	private int checkPromoMasterExists(String promoName,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT promoName FROM PromoMaster WHERE upper(promoName) = upper( ? )");

		params.add(promoName);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkPromoMasterExists : "+selectRecordQry.toString(), "PromoMaster.java", "PromoMaster", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkPromoMasterExists", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			selectRecordQry = null;
			params          = null;
			paramTypes      = null;
		}

		return result;
	}
	
	public int deletePromo(String  slabRangeId,String groupId)
	{  

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer delQry				= new StringBuffer();
		int result				= -1;
		try
		{
			delQry.append("   Delete From    PromoSlabRange         "); 
			delQry.append("   WHERE   slabRangeId=?					");// 0 

			params.add(slabRangeId);
			paramTypes.add(0);
			
			try
			{
				
				result = repository.executeQuery(delQry, params, paramTypes, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in select deletePromo", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in deletePromo", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			
		}
		finally
		{
				delQry     = null;
				params     = null;
				paramTypes = null;	
		}
		return result;
	}
	
	public int mapBankToPormo(ArrayList promoData, String promoId)
	{		
		StringBuffer insQry 							= new StringBuffer();
		ArrayList<String> quries						= new ArrayList<String>();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;
		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)promoData.get(1));
		
		
		insQry.append(" DELETE FROM GroupPromoRecvBank WHERE promoId = ? AND groupId= ? ");

		quries.add(insQry.toString());
		
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();

		params.add(promoId);
		paramTypes.add(0);
		params.add((String)promoData.get(1));
		paramTypes.add(0);

		paramsList.add(params);
		paramTypesList.add(paramTypes);
		
		for(int i=2; i< promoData.size(); i++)
		{
			insQry = new StringBuffer();
			
			insQry.append(" INSERT INTO GroupPromoRecvBank (	");
			insQry.append(" bankId,								");
			insQry.append(" nearestLogisticCity,				");
			insQry.append(" groupId,							");
			insQry.append(" promoId ,							");
			insQry.append("	createdBy,							");
			insQry.append("	createdUlId,			  			");
			insQry.append("	createdDate ) VALUES (				");
			insQry.append(" ? ,									");
			insQry.append(" ? ,									");
			insQry.append(" ? ,									");
			insQry.append(" ? ,									");
			insQry.append("	 ?, ?, " + currentdatetime + " )");

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add(((String)promoData.get(i)));//bankId
			paramTypes.add(0);
			params.add("" + (i-1));//nearestLogisticCity
			paramTypes.add(0);
			params.add((String)promoData.get(1));//groupId
			paramTypes.add(0);
			params.add(promoId);//promoId
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
			paramTypes.add(0);
	
			paramsList.add(params);
			paramTypesList.add(paramTypes);
		}

		try 
		{
			insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)promoData.get(1));
		}
		catch (Throwable t) 
		{
			//Logger.log("Error in mapBankToPormo", "GroupRecvBankMap.java", "GroupRecvBankMap", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params 			= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList 	= null;
			quries 			= null;
			insQry 			= null;			
		}
		
		return insertResult;
	}
	
	public int modifyPromoMasterList(ArrayList promoData)
	{    
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList quries	            				= new ArrayList();
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer updQry 							= new StringBuffer();
		int updateResult 								= -1;

		try
		{
			String groupId = (String)promoData.get(19);
			int result = checkPromoMastExists((String)promoData.get(1),(String)promoData.get(19));
			
			String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
			
			if (result != -9)
			{

				updQry.append(" UPDATE	PromoMaster  SET							");                       	
				updQry.append("			promoCode				= ?,				"); //2			  	
				updQry.append("			promoDesc				= ?,				"); //3				  	
				updQry.append("			comments				= ?,				"); //4				   	
				updQry.append("			sendCountryCode			= ?,				"); //5				   		
				updQry.append("			sendCurrencyCode		= ?,				"); //6					   		
				updQry.append("			recvCountryCode			= ?,				"); //7				   	
				updQry.append("			recvCurrencyCode		= ?,				"); //8				   		
				updQry.append("			promoEvent				= ?,				"); //9				  		
				updQry.append("			startDate				= " + rgUtil.convertDateFormat("CONVERT(datetime, ? ,120)",groupId) + ",	"); //10       			   	    
				updQry.append("			endDate					= " + rgUtil.convertDateFormat("CONVERT(datetime, ? ,120)",groupId) + ",	"); //11				  	    
				updQry.append("			isRangeDefine			= ?,				"); //12				         
				updQry.append("			isPromoBeneDefine		= ?,				"); //13				   	    
				updQry.append("			isRecvBankNameDefine	= ?, 				"); //14				   
				updQry.append("			isActive				= ?,				"); //15				  
				updQry.append("			createdBy				= ?,				"); 
				updQry.append("			createdDate				= " + currentdatetime + ",		"); 
				updQry.append("			updatedBy				= ?,				"); //0
				updQry.append("			updatedDate				= " + currentdatetime + ",		"); 																
				updQry.append("			isPromoMktRefDefine		= ?,				"); //16																
				updQry.append("			isCountryDefine			= ?,				"); //17																
				updQry.append("			isLeadsDefine			= ?					"); //18
				updQry.append(" WHERE	 promoId				= ?					"); //1
		

				params.add((String)promoData.get(2));//promoCode
				paramTypes.add(0);
				params.add((String)promoData.get(3));//promoDesc
				paramTypes.add(0);
				params.add((String)promoData.get(4));//comments
				paramTypes.add(0);
				params.add((String)promoData.get(5));//sendCountryCode
				paramTypes.add(0);
				params.add((String)promoData.get(6));//sendCurrencyCode
				paramTypes.add(0);
				params.add((String)promoData.get(7));//recvCurrencyCode
				paramTypes.add(0);
				params.add((String)promoData.get(8));//recvCountryCode
				paramTypes.add(0);
				params.add((String)promoData.get(9));//promoEvent
				paramTypes.add(0);
				params.add((String)promoData.get(10));//startDate
				paramTypes.add(0);
				params.add((String)promoData.get(11));//endDate
				paramTypes.add(0);
				params.add((String)promoData.get(12));//isRangeDefine
				paramTypes.add(0);
				params.add((String)promoData.get(13)); // isPromoBeneDefine
				paramTypes.add(0);
				params.add((String)promoData.get(14));//isRecvBankNameDefine
				paramTypes.add(0);
				params.add((String)promoData.get(15));//isActive
				paramTypes.add(0);
				params.add((String)promoData.get(0));//createdBy
				paramTypes.add(0);
				params.add((String)promoData.get(0));//updatedBy
				paramTypes.add(0);
				params.add((String)promoData.get(16));//isPromoMktRefDefine
				paramTypes.add(0);
				params.add((String)promoData.get(17));//isCountryDefined
				paramTypes.add(0);
				params.add((String)promoData.get(18));//isLeadsDefined
				paramTypes.add(0);
				params.add((String)promoData.get(1));//promoId
				paramTypes.add(0);
				
				try 
				{
					//Logger.log("modifyPromoMasterList: "+updQry.toString(), "UpdateContactDataQuries.java", "UpdateContactDataQuries", null, Logger.INFO);
					updateResult = repository.executeQuery(updQry,params, paramTypes, (String)promoData.get(19));	
				}
				catch (Throwable t) 
				{
					Logger.log("Error in modifyPromoMasterList", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoData.get(19));
					updateResult = -1;
				}
			}
			else
			{
				updateResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyPromoMasterList", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoData.get(19));
			updateResult = -1;
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}

		return updateResult;
	}
	
	public int checkPromoMastExists(String promoId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT promoId FROM PromoMaster WHERE upper(promoId) = upper( ? )");

		params.add(promoId);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);	

			if(recordData != null && recordData.size() > 0)
			{	
				result = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkPromoMastExists", "promoCode.java", "promoCode", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params 			= null;	
			paramTypes 		= null;
			recordData 		= null;
			selectRecordQry = null;
		}	

		return result;
	}

	public int addpromoBenefit(ArrayList promoBenefit)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int dataArrayStart							 = 1;
		int insertResult		                     = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)promoBenefit.get(0));

		try
		{

			for(int x=dataArrayStart; x < promoBenefit.size(); x = x+7)
			{

				insQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" INSERT INTO	promoBenefits(		"); 
				insQry.append(" 	rgtn,						"); 
				insQry.append(" 	promoId,					"); 
				insQry.append(" 	promoEvent,					"); 
				insQry.append(" 	promoType,					"); 
				insQry.append(" 	value,						"); 
				insQry.append(" 	flatPercFlag,				"); 
				insQry.append(" 	eligibilityCode,			"); 
				insQry.append(" 	eligibilityPromoValue,		"); 
				insQry.append(" 	eligibilityValue,			"); 
				insQry.append(" 	promoPriority,				"); 
				insQry.append(" 	createdDate,				"); 
				insQry.append(" 	isActive)					"); 
				insQry.append(" 	VALUES( ?,?,?,?,?,?,?,?,?,?," + currentdatetime + ",'Y')"); 							      
																												    
				params.add((String)promoBenefit.get(x));//rgtn
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+1)); //promoId
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+2));//promoEvent
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+3));//promoType
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+4));//value
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+5));//flatPercFlag
				paramTypes.add(0);
				params.add("");//eligibilityCode
				paramTypes.add(0);
				params.add("");//eligibilityPromoValue
				paramTypes.add(0);
				params.add("");//eligibilityValue
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+6));//promoPriority
				paramTypes.add(0);
				
				quries.add(insQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);

			}
				
				try 
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)promoBenefit.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addpromoBenefit", "promoCode.java", "promoCode", t, Logger.CRITICAL, (String)promoBenefit.get(0));
					insertResult = -1;
				}

		}
		catch(Throwable t)
		{
			Logger.log("Error in addpromoBenefit", "promoCode.java", "promoCode", t, Logger.CRITICAL, (String)promoBenefit.get(0));
			insertResult = -1;
		}
		finally
		{
			insQry     = null;
			params     = null;
			paramTypes = null;	
		}

		return insertResult;
	}
	
	public ArrayList promoBenefitDetails(String rgtn, String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT                        	");  
			selectQry.append("		a.rgtn,                 	");//0   
			selectQry.append("		a.promoId,              	");//1   
			selectQry.append("		a.promoEvent,           	");//2   
			selectQry.append("		a.promoType,            	");//3   
			selectQry.append("		a.value,                	");//4   
			selectQry.append("		a.flatPercFlag,         	");//5   
			selectQry.append("		a.eligibilityCode,      	");//6   
			selectQry.append("		a.eligibilityPromoValue,	");//7   
			selectQry.append("		a.eligibilityValue,     	");//8   
			selectQry.append("		a.promoPriority,        	");//9   
			selectQry.append("		a.createdDate,           	");//10  
			selectQry.append("		a.isActive,           		");//11
			selectQry.append("		b.txnRefNo,           		");//12
			selectQry.append("		a.updatedBy,           		");//13
			selectQry.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.updatedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.updatedDate, 114)",groupId) + ",  ");//14
			selectQry.append("		c.comments,           		");//15
			selectQry.append("		c.promoDesc  ,         		");//16
			selectQry.append("		b.sendAmtBenefit,			");//17
			selectQry.append("		b.recvAmtBenefit,			");//18
			selectQry.append("		b.feeBenefit,				");//19
			selectQry.append("		c.promoCode					");//20
			selectQry.append("	FROM                          	");  
			selectQry.append("		PromoBenefits  a,	       	");
			selectQry.append("		Transactions b,      		");
			selectQry.append("		PromoMaster	 c      		");
			selectQry.append("	WHERE                         	");
			selectQry.append("		a.rgtn = b.rgtn             ");
			selectQry.append("	AND a.promoId = c.promoId      	");
			selectQry.append("	AND a.rgtn = ?              	");  
			

			params.add(rgtn);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in promoBenefitDetails() ", "promoCode.java", "promoCode", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in promoBenefitDetails() ", "promoCode.java", "promoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public int addPromoDetails(ArrayList promoData)
	{  

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)promoData.get(25));
		try
		{
			insQry.append(" INSERT INTO PromoDetails(    ");
			insQry.append("	 promoId,					 "); //21  
			insQry.append("	 promoType,                  "); //0    
			insQry.append("	 value,                      "); //1    
			insQry.append("	 flatPercFlag,               "); //2    
			insQry.append("	 sendModeCode,               ");  //3   
			insQry.append("	 isSendModeCodeApplicable,   ");  //4   
			insQry.append("	 programCode,                ");  //5   
			insQry.append("	 isProgramCodeApplicable,    ");  //6   
			insQry.append("	 receiveModeCode,            ");  //7   
			insQry.append("	 isReceiveModeCodeApplicable,");  //8   
			insQry.append("	 roleId,                     ");  //9   
			insQry.append("	 isRoleIdApplicable,         ");  //10  
			insQry.append("	 dobPromoApplicable,         ");  //11  
			insQry.append("	 regStartDate,               ");  //12  
			insQry.append("	 regEndDate,                 ");  //13  
			insQry.append("	 txnStartDate,               ");  //14  
			insQry.append("	 txnEndDate,                 ");  //15  
			insQry.append("	 diffBetweenRegAndTxnDate,   ");  //16  
			insQry.append("	 nthTransaction,             ");  //17  
			insQry.append("	 marketingRef,               ");  //18  
			insQry.append("	 inventoryLimit,             ");  //19  
			insQry.append("	 inventoryCount,			 ");   //20 
			insQry.append("	 regValidityDays,			 ");   //22 
			insQry.append("	 txnValidityDays,			 ");   //23 
			insQry.append("	 nTimes,                       ");   //24
			insQry.append("	createdBy,				     ");   //25
			insQry.append("	createdUlId,			         ");   //26
			insQry.append("	createdDate) VALUES (			 ");  //27
			insQry.append("			?,					");//21  
			insQry.append("			?,					");//0   
			insQry.append("			?,					");//1   
			insQry.append("			?,					");//2   
			insQry.append("			?,					"); //3  
			insQry.append("			?,					"); //4  
			insQry.append("			?,					"); //5  
			insQry.append("			?,					"); //6  
			insQry.append("			?,					"); //7  
			insQry.append("			?,					"); //8  
			insQry.append("			?,					"); //9  
			insQry.append("			?,					"); //10 
			insQry.append("			?,					"); //11 
			insQry.append("			?,					"); //12 
			insQry.append("			?,					"); //13 
			insQry.append("			?,					"); //14 
			insQry.append("			?,					"); //15 
			insQry.append("			?,					"); //16 
			insQry.append("			?,					"); //17 
			insQry.append("			?,					"); //18 
			insQry.append("			?,  				"); //19 
			insQry.append("			?,  				");	//20 
			insQry.append("			?,  				");	//22 
			insQry.append("			?,					");	//23 
			insQry.append("			?,  				");	//24 
			insQry.append("			?,					");	//25 
			insQry.append("			?, " + currentdatetime +" )	");	//26 //27
			
			params.add((String)promoData.get(21));
			paramTypes.add(0);
			params.add((String)promoData.get(0));
			paramTypes.add(0);
			params.add((String)promoData.get(1));
			paramTypes.add(0);
			params.add((String)promoData.get(2)); 
			paramTypes.add(0);
			params.add((String)promoData.get(3));
			paramTypes.add(0);
			params.add((String)promoData.get(4));
			paramTypes.add(0);
			params.add((String)promoData.get(5));
			paramTypes.add(0);
			params.add((String)promoData.get(6));
			paramTypes.add(0);
			params.add((String)promoData.get(7));
			paramTypes.add(0);
			params.add((String)promoData.get(8));
			paramTypes.add(0);
			params.add((String)promoData.get(9));
			paramTypes.add(0);
			params.add((String)promoData.get(10));
			paramTypes.add(0);
			params.add((String)promoData.get(11));
			paramTypes.add(0);
			params.add((String)promoData.get(12));
			paramTypes.add(0);
			params.add((String)promoData.get(13));
			paramTypes.add(0);
			params.add((String)promoData.get(14));
			paramTypes.add(0);
			params.add((String)promoData.get(15));
			paramTypes.add(0);
			params.add((String)promoData.get(16));  
			paramTypes.add(0);
			params.add((String)promoData.get(17));  
			paramTypes.add(0);
			params.add((String)promoData.get(18));
			paramTypes.add(0);
			params.add((String)promoData.get(19));
			paramTypes.add(0);
			params.add((String)promoData.get(20));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
			paramTypes.add(0);
			
			try 
			{
				params.add(Integer.parseInt(""+promoData.get(22)));
				paramTypes.add(1);
				params.add(Integer.parseInt(""+promoData.get(23)));
				paramTypes.add(1);
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in parsing addPromoDetails", "promoCode.java", "promoCode", t, Logger.CRITICAL, (String)promoData.get(25));
			}
			
			params.add((String)promoData.get(24));//nTimes
			paramTypes.add(0);
						
			try 
			{
				//Logger.log("addPromoDetails : " + insQry.toString(), "promoDetailsAction.jsp", "addPromoDetails", null, Logger.INFO);
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)promoData.get(25));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addPromoDetails", "promoCode.java", "promoCode", t, Logger.CRITICAL, (String)promoData.get(25));
				
			}
		}
		
		catch(Throwable t)
		{
			Logger.log("Error in addPromoDetails", "promoCode.java", "promoCode", t, Logger.CRITICAL, (String)promoData.get(25));
			
		}	
		return insertResult;
	}


	public int updatePromoDetails(ArrayList promoData)
	{  

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updateQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)promoData.get(25));
		
		try
		{
			updateQry.append(" UPDATE PromoDetails  SET			   		");
			updateQry.append("		 promoType  				 = ?,   ");//0	  
			updateQry.append("		 value  					 = ?,   ");//1    
			updateQry.append("		 flatPercFlag  				 = ?,   ");//2    
			updateQry.append("		 sendModeCode  				 = ?,   ");//3   
			updateQry.append("		 isSendModeCodeApplicable  	 = ?,   ");//4   
			updateQry.append("		 programCode  				 = ?,   ");//5   
			updateQry.append("		 isProgramCodeApplicable  	 = ?,   ");//6   
			updateQry.append("		 receiveModeCode  			 = ?,   ");//7   
			updateQry.append("		 isReceiveModeCodeApplicable = ?,   ");//8   
			updateQry.append("		 roleId   					 = ?,   ");//9   
			updateQry.append("		 isRoleIdApplicable  		 = ?,   ");//10  
			updateQry.append("		 dobPromoApplicable  		 = ?,   ");//11  
			updateQry.append("		 regStartDate  				 = ?,   ");//12  
			updateQry.append("		 regEndDate  				 = ?,   ");//13  
			updateQry.append("		 txnStartDate   			 = ?,   ");//14  
			updateQry.append("		 txnEndDate  				 = ?,   ");//15  
			updateQry.append("		 diffBetweenRegAndTxnDate  	 = ?,   ");//16  
			updateQry.append("		 nthTransaction  			 = ?,   ");//17  
			updateQry.append("		 marketingRef  				 = ?,   ");//18  
			updateQry.append("		 inventoryLimit  			 = ?,   ");//19  
			updateQry.append("		 inventoryCount              = ?,   ");//20  
			updateQry.append("		 regValidityDays             = ?,	");//22  
			updateQry.append("		 txnValidityDays             = ?,   ");//23 
			updateQry.append("		 nTimes						 = ?,	");//24
			updateQry.append("		updatedBy	= ?,					");//25
			updateQry.append("		updatedUlId	= ?,					");//26
			updateQry.append("		updatedDate	= "+currentdatetime+" ");
			updateQry.append("  WHERE								 	");   
			updateQry.append("		 promoId					 = ?    ");//21  

			params.add((String)promoData.get(0));
			paramTypes.add(0);
			params.add((String)promoData.get(1));
			paramTypes.add(0);
			params.add((String)promoData.get(2)); 
			paramTypes.add(0);
			params.add((String)promoData.get(3));
			paramTypes.add(0);
			params.add((String)promoData.get(4));
			paramTypes.add(0);
			params.add((String)promoData.get(5));
			paramTypes.add(0);
			params.add((String)promoData.get(6));
			paramTypes.add(0);
			params.add((String)promoData.get(7));
			paramTypes.add(0);
			params.add((String)promoData.get(8));
			paramTypes.add(0);
			params.add((String)promoData.get(9));
			paramTypes.add(0);
			params.add((String)promoData.get(10));
			paramTypes.add(0);
			params.add((String)promoData.get(11));
			paramTypes.add(0);
			params.add((String)promoData.get(12));
			paramTypes.add(0);
			params.add((String)promoData.get(13));
			paramTypes.add(0);
			params.add((String)promoData.get(14));
			paramTypes.add(0);
			params.add((String)promoData.get(15));
			paramTypes.add(0);
			params.add((String)promoData.get(16));  
			paramTypes.add(0);
			params.add((String)promoData.get(17));  
			paramTypes.add(0);
			params.add((String)promoData.get(18));
			paramTypes.add(0);
			params.add((String)promoData.get(19));
			paramTypes.add(0);
			params.add((String)promoData.get(20));
			paramTypes.add(0);
			
			try 
			{
				params.add(Integer.parseInt(""+promoData.get(22)));
				paramTypes.add(1);
				params.add(Integer.parseInt(""+promoData.get(23)));
				paramTypes.add(1);
				params.add((String)promoData.get(24));//nTimes
				paramTypes.add(0);
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in parsing updatePromoDetails", "promoCode.java", "promoCode", t, Logger.CRITICAL, (String)promoData.get(25));
			}
			
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
			paramTypes.add(0);
			params.add((String)promoData.get(21));//check the arraylist for promoId placed in 21 
			
			try 
			{
				//Logger.log("addPromoDetails : " + updateQry.toString(), "promoDetailsAction.jsp", "addPromoDetails", null, Logger.INFO);
				insertResult = repository.executeQuery(updateQry, params, paramTypes, (String)promoData.get(25));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updatePromoDetails", "promoCode.java", "promoCode", t, Logger.CRITICAL, (String)promoData.get(25));
				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updatePromoDetails", "promoCode.java", "promoCode", t, Logger.CRITICAL, (String)promoData.get(25));
			
		}
		finally
		{
			updateQry  = null;
			params     = null;
			paramTypes = null;	
		}
		return insertResult;
	}
	
	public ArrayList getPromoSlabRangeList(String promoId, String txnAmount,String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		double amount		= 0.0d;
		double roundAmount	= 0.0d;
		
		if (txnAmount != null && !txnAmount.equals("")){
			try	{
				amount		= Double.parseDouble(txnAmount);
				roundAmount	= Math.ceil(amount);	
			}
			catch(Throwable t){
				Logger.log("Error in parse txnAmount getPromoSlabRangeList", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
				return result; 
			}

		}

		query.append("   SELECT             "); 
		query.append("       slabRangeId,	");// 0  
		query.append("       promoId,		");// 1  
		query.append("       rangeFrom,     ");// 2  
		query.append("       rangeTo,       ");// 3  
		query.append("       value,         ");// 4  
		query.append("       flatPercFlag	");// 5  
		query.append("   FROM				");
		query.append("		PromoSlabRange	");
		query.append("   WHERE				");
		query.append("		  promoId = ?	");

		params.add(promoId);
		paramTypes.add(0);

		if (txnAmount != null && !txnAmount.equals(""))
		{
			query.append(" 	AND ? BETWEEN rangeFrom AND rangeTo	"); 

			params.add(roundAmount);
			paramTypes.add(4);
		}

		try
		{
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in select getPromoSlabRangeList", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int addSlabRangeDetails(ArrayList promoSlabData)
	{  

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)promoSlabData.get(5));
		try
		{
			insQry.append(" INSERT INTO PromoSlabRange(    ");
			insQry.append("	 promoId,					 ");  
			insQry.append("	 rangeFrom,					 ");   
			insQry.append("	 rangeTo,					 "); //0    
			insQry.append("	 value,						 "); //1    
			insQry.append("	 flatPercFlag,				 "); //2    
			insQry.append("	createdBy,				");
			insQry.append("	createdUlId,			");
			insQry.append("	createdDate ) VALUES (	");
			insQry.append("			?,					");//0   
			insQry.append("			?,					");//1   
			insQry.append("			?,					");//2   
			insQry.append("			?,					");	//20 
			insQry.append("			? , 				");	//20 
			insQry.append("			?,					");	//20 
			insQry.append("			?, " + currentdatetime + " )				");	//20 
			
			params.add((String)promoSlabData.get(0));
			paramTypes.add(0);
			params.add((String)promoSlabData.get(1));
			paramTypes.add(0);
			params.add((String)promoSlabData.get(2)); 
			paramTypes.add(0);
			params.add((String)promoSlabData.get(3));
			paramTypes.add(0);
			params.add((String)promoSlabData.get(4));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
			paramTypes.add(0);
			
				
			try 
			{
				//Logger.log("promoSlabRangeDetails : " + insQry.toString(), "promoSlabRangeDetails.jsp", "promoSlabRangeDetails", null, Logger.INFO);
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)promoSlabData.get(5));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addSlabRangeDetails", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoSlabData.get(5));
				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addSlabRangeDetails", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoSlabData.get(5));
			
		}	
		return insertResult;
	}
	
	public ArrayList getGroupPromoDetail(String groupId, String promoId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT										");
		query.append(" 		a.groupId,								");// 0 
		query.append(" 		b.promoId,								");// 1 
		query.append(" 		b.promoName,							");// 2 
		query.append(" 		b.promoCode,							");// 3 
		query.append(" 		b.promoDesc,							");// 4 
		query.append(" 		b.comments,								");// 5 
		query.append(" 		b.sendCountryCode,						");// 6 
		query.append(" 		b.sendCurrencyCode,						");// 7 
		query.append(" 		b.recvCountryCode,						");// 8 
		query.append(" 		b.recvCurrencyCode,						");// 9 
		query.append(" 		b.promoEvent,							");// 10
		query.append(" 		b.startDate,							");// 11
		query.append(" 		b.endDate,								");// 12
		query.append(" 		b.isRangeDefine,						");// 13
		query.append(" 		b.isPromoBeneDefine,					");// 14
		query.append(" 		b.isRecvBankNameDefine,					");// 15
		query.append(" 		a.isActive								");// 16
		query.append(" FROM											");
		query.append(" 		PromoMaster b LEFT JOIN 				");
		query.append(" 			(SELECT 							");
		query.append(" 				groupId, 						");
		query.append(" 				promoId, 						");
		query.append(" 				isActive 						");
		query.append(" 			 FROM 								");
		query.append(" 				GroupPromo 						");
		query.append(" 			 WHERE 								");
		query.append(" 					groupId = ? 				");
		query.append(" 			 AND	promoId = ?					");
		query.append(" 			) a ON 	a.promoId = b.promoId		");
		query.append(" WHERE 										");
		query.append(" 		b.promoId = ?							");

		params.add(groupId);
		paramTypes.add(0);
		params.add(promoId);
		paramTypes.add(0);
		params.add(promoId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupEventDetail Query : " + query + "\n Param : " + params, "Event.java", "Event", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupPromoDetail", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getPromoBankName(String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append("	SELECT						");      
			selectQry.append("			a.bankId,			"); 
			selectQry.append("			a.bankName			"); 
			selectQry.append("	FROM						"); 
			selectQry.append("			Bank a,				"); 
			selectQry.append("			GroupBanks b		"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("			a.bankId = b.bankId	"); 
			selectQry.append("	AND		b.groupId = ?		");
			selectQry.append("	AND 	b.isActive ='Y'		");
			selectQry.append("	AND		b.bankType ='D'		");
			selectQry.append("	ORDER BY bankName			"); 
		
			params.add(groupId);
			paramTypes.add(0);
		
	
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
			Logger.log("Error in getPromoBankName", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);			
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoBankName", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	public ArrayList getPromoGroupBankName(String groupId, String promoId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append("	SELECT								");      
			selectQry.append("			a.bankId,					"); 
			selectQry.append("			a.bankName					"); 
			selectQry.append("	FROM								"); 
			selectQry.append("			Bank a,						"); 
			selectQry.append("			GroupBanks b,           	"); 
			selectQry.append("			GroupPromoRecvBank c		"); 
			selectQry.append("	WHERE								"); 
			selectQry.append("			a.bankId = b.bankId     	");
			selectQry.append("	AND		a.bankId = c.bankId			");
			selectQry.append("	AND		b.groupId = ?				");
			selectQry.append("	AND 	b.isActive ='Y'             "); 
			selectQry.append("	AND		c.promoId = ?				"); 
			selectQry.append("	AND		b.bankType ='D'				"); 
			selectQry.append("	ORDER BY bankName					"); 
		
			params.add(groupId);
			paramTypes.add(0);
			params.add(promoId);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getPromoGroupBankName", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoGroupBankName", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	//returns an array list of applicable promos for params
	public ArrayList getActivePromoList(PromoDataObj promoObj)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String groupId = promoObj.getSendGroupId();

		query.append("  SELECT								"); 
		query.append(" 		a.promoId,                    	");// 0 
		query.append(" 		a.promoName,                  	");// 1 
		query.append(" 		a.promoCode,                  	");// 2 
		query.append(" 		a.promoDesc,                  	");// 3 
		query.append(" 		a.sendCountryCode,            	");// 4 
		query.append(" 		a.sendCurrencyCode,           	");// 5 
		query.append(" 		a.recvCountryCode,            	");// 6 
		query.append(" 		a.recvCurrencyCode,           	");// 7 
		query.append(" 		a.promoEvent,                 	");// 8 
		query.append(" 		a.startDate,                  	");// 9 
		query.append(" 		a.endDate,                    	");// 10
		query.append(" 		a.isRangeDefine,              	");// 11
		query.append(" 		a.isPromoBeneDefine,          	");// 12
		query.append(" 		a.isRecvBankNameDefine,       	");// 13
		query.append(" 		a.isActive,                   	");// 14
		query.append(" 		b.promoType,                  	");// 15
		query.append(" 		b.value,                      	");// 16
		query.append(" 		b.flatPercFlag,               	");// 17
		query.append(" 		b.sendModeCode,               	");// 18
		query.append(" 		b.isSendModeCodeApplicable,   	");// 19
		query.append(" 		b.programCode,                	");// 20
		query.append(" 		b.isProgramCodeApplicable,    	");// 21
		query.append(" 		b.receiveModeCode,            	");// 22
		query.append(" 		b.isReceiveModeCodeApplicable,	");// 23
		query.append(" 		b.roleId,                     	");// 24
		query.append(" 		b.isRoleIdApplicable,         	");// 25
		query.append(" 		b.dobPromoApplicable,         	");// 26
		query.append("		 " + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.regStartDate,106)",groupId) + ",	");// 27
		query.append("		 " + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.regEndDate,106)",groupId) + ",	");// 28
		query.append("		 " + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.txnStartDate,106)",groupId) + ",	");// 29
		query.append("		 " + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.txnEndDate,106)",groupId) + ",	");// 30
		query.append(" 		b.diffBetweenRegAndTxnDate,   	");// 31
		query.append(" 		b.nthTransaction,             	");// 32
		query.append(" 		b.marketingRef,               	");// 33
		query.append(" 		b.inventoryLimit,             	");// 34
		query.append(" 		b.inventoryCount,              	");// 35
		query.append(" 		a.isPromoMktRefDefine,         	");// 36
		query.append(" 		a.isCountryDefine,         		");// 37
		query.append(" 		a.isLeadsDefine,          		");// 38
		query.append(" 		b.nTimes,		          		");// 39
		query.append("		 " + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.txnStartDate1,106)",groupId) + ",	");// 40
		query.append("		 " + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.txnEndDate1,106)",groupId) + ",	");// 41
		query.append(" 		b.sumAmount,                   	");// 42
		query.append(" 		b.isCategoryApplicable,       	");// 43
		query.append(" 		b.categoryId,                  	");// 44
		
		query.append(" 		b.isChannelIdApplicable,      	");// 45
		query.append(" 		b.channelId,                   	");// 46
		query.append(" 		b.isPaymodeApplicable,         	");// 47
		query.append(" 		b.payModeType,                 	");// 48
		query.append(" 		b.isCappingApplicable,          ");// 49
		query.append(" 		b.cappingCurrency,              ");// 50
		query.append(" 		b.maxCapping                 	");// 51
		
		query.append(" 	FROM								");
		query.append(" 		PromoMaster a, PromoDetails b,	");
		query.append(" 		GroupPromo c					");
		query.append(" 	WHERE								");
		query.append(" 		a.promoId = b.promoId			");
		query.append(" 	AND a.promoId = c.promoId			");
		query.append(" 	AND a.isActive = 'Y'				");
		query.append(" 	AND c.isActive = 'Y'				");
		query.append(" 	AND c.groupId = ?					");
		query.append(" 	AND a.promoEvent = ?				");
		query.append(" 	AND ((a.sendCountryCode = ?			");
		query.append(" 	AND a.sendCurrencyCode = ?			");
		query.append(" 	AND a.recvCountryCode = ?			");
		query.append(" 	AND a.recvCurrencyCode = ?	)	OR isCountryDefine = 'Y' )	");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(promoObj.getSendGroupId())))
			query.append(" 	AND localtimestamp	between a.startDate and a.endDate	");
		else if("IUK".equals(promoObj.getSendGroupId()))
			query.append(" 	AND " + rgUtil.convertDateFormat(" CONVERT(DATETIME2(0), dbo.getDate2(), 104)AT TIME ZONE 'India Standard Time' AT TIME ZONE  'GMT Standard Time'",groupId) + "	between a.startDate and a.endDate	");
			//query.append(" AND " + rgUtil.convertDateFormat("CONVERT(DATETIME2(0), SWITCHOFFSET(dbo.getDate2() AT TIME ZONE 'GMT Standard Time', '+00:00'))", groupId) + " BETWEEN a.startDate AND a.endDate ");
		else
			query.append(" 	AND " + rgUtil.convertDateFormat("CONVERT(datetime, GETDATE() + ' 00:00',104)",groupId) + "	between a.startDate and a.endDate	");
		
		query.append(" 	AND a.promoId NOT IN (SELECT promoId FROM PromoBenefits WHERE rgtn = ?)				");
		
		params.add(promoObj.getSendGroupId());
		paramTypes.add(0);
		params.add(promoObj.getPromoEvent());
		paramTypes.add(0);
		params.add(promoObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(promoObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(promoObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(promoObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(promoObj.getRgtn());
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,promoObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in select getActivePromoList", "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getPromoBeneficiary(String groupId, String promoId, String userId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try
		{
			selectQry.append(" SELECT                   ");  
			selectQry.append("		groupId,	  		");//0   
			selectQry.append("		promoId,	  		");//1   
			selectQry.append("		userId,	          	");//2 
			selectQry.append("		nTimes		       	");//3
			selectQry.append("	FROM PromoBeneficiary   ");
			selectQry.append("	WHERE                   ");
			selectQry.append("		groupId = ?      	");
			selectQry.append("	AND promoId = ?         ");
			selectQry.append("	AND userId =  ?	        ");
			selectQry.append("	AND isActive =  'Y'     ");
			if("IUK".equals(groupId))
				selectQry.append(" 	AND " + rgUtil.convertDateFormat(" CONVERT(DATETIME2(0), dbo.getDate2(), 104)AT TIME ZONE 'India Standard Time' AT TIME ZONE  'GMT Standard Time'",groupId) + "	between dateFrom and dateTo	");
			else
				selectQry.append("	AND " + currentdatetime + " between dateFrom and dateTo   ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(promoId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);	
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPromoBeneficiary() execute query", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoBeneficiary() ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	
	public ArrayList getPromoBeneficiaryFromCode(String groupId, String promoCode, String userId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try
		{
			selectQry.append(" SELECT                   ");  
			selectQry.append("		a.groupId,	  		");//0   
			selectQry.append("		a.promoId,	  		");//1   
			selectQry.append("		a.userId,	          	");//2 
			selectQry.append("		a.nTimes		       	");//3
			selectQry.append("	FROM PromoBeneficiary a,");
			selectQry.append("		promoMaster b		");//3
			selectQry.append("	WHERE                   ");
			selectQry.append("		a.promoId = b.promoId ");
			selectQry.append("	AND a.groupId = ?         ");
			selectQry.append("	AND a.userId =  ?	      ");
			selectQry.append("	AND b.promoCode =  ?	  ");
			selectQry.append("	AND a.isActive =  'Y'       ");
			selectQry.append("	AND b.isActive =  'Y'       ");
			selectQry.append("	AND " + currentdatetime + " between a.dateFrom and a.dateTo   ");
			selectQry.append("	order by a.createdDate Desc  ");
			
			params.add(groupId);
			paramTypes.add(0);
			
			params.add(userId);
			paramTypes.add(0);	
			
			params.add(promoCode);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPromoBeneficiaryFromCode() execute query", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoBeneficiaryFromCode() ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}

	public ArrayList getPromoLeads(String groupId, String promoId, String emailId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try
		{
			selectQry.append(" SELECT                   ");  
			selectQry.append("		groupId,	  		");//0   
			selectQry.append("		promoId,	  		");//1   
			selectQry.append("		emailId,	        ");//2 
			selectQry.append("		nTimes		       	");//3
			selectQry.append("	FROM PromoLeads 		");
			selectQry.append("	WHERE                   ");
			selectQry.append("		groupId = ?      	");
			selectQry.append("	AND promoId = ?         ");
			selectQry.append("	AND emailId =  ?	    ");
			if("IUK".equals(groupId))
				 selectQry.append(" 	AND " + rgUtil.convertDateFormat(" CONVERT(DATETIME2(0), dbo.getDate2(), 104)AT TIME ZONE 'India Standard Time' AT TIME ZONE  'GMT Standard Time'",groupId) + "	between dateFrom and dateTo	");
			else
				selectQry.append("	AND " + currentdatetime + " between dateFrom and dateTo   ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(promoId);
			paramTypes.add(0);
			params.add(emailId);
			paramTypes.add(0);	
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPromoLeads() execute query", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoLeads() ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}

	public int insertRecordPromoLeads(ArrayList recordList)
	{  
		ArrayList queries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;			
		String currentdatetime = SQLRepository.getCurrentDatetime((String)recordList.get(0));
		try
		{
			for(int x=0; x<recordList.size()-3; x=x+7)
			{
				insQry		= new StringBuffer();
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" INSERT INTO PromoLeads (		");
				insQry.append("			groupId,				");
				insQry.append("			promoId,				");
				insQry.append("			emailId,				");
				insQry.append("			dateFrom,				");
				insQry.append("			dateTo,					");
				insQry.append("			nTimes,					");
				insQry.append(" 		promoDesc,				");
				insQry.append("			comments,				");
				insQry.append(" 		isActive,				");
				insQry.append(" 		leadsId,				");
				insQry.append(" 		createdDate)			");
				insQry.append(" VALUES 							");
				insQry.append("	( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " + currentdatetime + ")	");

				queries.add(insQry.toString());				
			
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)recordList.get(0));
				paramTypes.add(0);
				params.add((String)recordList.get(x+3));
				paramTypes.add(0);
				params.add((String)recordList.get(x+4));
				paramTypes.add(0);
				params.add((String)recordList.get(1));
				paramTypes.add(0);
				params.add((String)recordList.get(2));
				paramTypes.add(0);
				params.add((String)recordList.get(x+5));//nTimes
				paramTypes.add(0);
				params.add((String)recordList.get(x+6));//Description
				paramTypes.add(0);
				params.add((String)recordList.get(x+7));//Comments
				paramTypes.add(0);
				params.add((String)recordList.get(x+8));//isActive
				paramTypes.add(0);
				params.add((String)recordList.get(x+9));//leadsId
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);	
			}
			try 
			{
				insertResult = repository.executeBatch(queries, paramsList, paramTypesList,(String)recordList.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertRecordPromoLeads inner catch", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)recordList.get(0));
			}
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("Error in insertRecordPromoLeads outer catch", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)recordList.get(0));
		}
		finally
		{
			insQry         = null;
			queries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getPromoBeneficiary(String groupId, String promoId, String userId, String dateFrom, String dateTo)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT								");  
			selectQry.append("		groupId,						");//0   
			selectQry.append("		promoId,						");//1   
			selectQry.append("		userId							");//2   
			selectQry.append("	FROM PromoBeneficiary				");//3   
			selectQry.append("	WHERE								");//4   
			selectQry.append("		groupId = ?						");//5   
			selectQry.append("	AND promoId = ?						");//6   
			selectQry.append("	AND userId =  ?						");//7   
			selectQry.append("	AND DATEDIFF(day, dateTo, ?) <= 0	");//8
			selectQry.append("	AND DATEDIFF(day, dateFrom, ?) >= 0	");//9

			params.add(groupId);
			paramTypes.add(0);
			params.add(promoId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(dateFrom);
			paramTypes.add(0);
			params.add(dateTo);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPromoBeneficiary() inner catch", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoBeneficiary() outer catch", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	
	public ArrayList getPromoRecvBankName(String groupId, String promoId, String bankName)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append("	SELECT									");      
			selectQry.append("			a.bankId,						"); 
			selectQry.append("			a.promoId						"); 
			selectQry.append("	FROM									"); 
			selectQry.append("			GroupPromoRecvBank a, Bank b	"); 
			selectQry.append("	WHERE									"); 
			selectQry.append("			a.groupId	= ?					");
			selectQry.append("	AND		a.promoId	= ?					"); 
			selectQry.append("	AND		a.bankId	= b.bankId			");
			selectQry.append("	AND		b.bankName	= ?					"); 
		
			params.add(groupId);
			paramTypes.add(0);
			params.add(promoId);
			paramTypes.add(0);
			params.add(bankName);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getPromoRecvBankName", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoRecvBankName", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}	
	
	
	public PromoDataObj computePromo(PromoDataObj promoObj) {

		//PCERR1025
		//get list of all matching promos where isActive = y 
		//returning ArrayList getActivePromoList(promoObj);
		ArrayList promoResult  = new ArrayList();
		ArrayList promoDataAdd = new ArrayList();
		ArrayList errorDataAdd  = new ArrayList();
		SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");
		
		String promoStatusCode = null; 
		String promoStatusMsg = null; 
		String eligibilityCode = null;
		String eligibilityPromoValue = null;
		String eligibilityValue = null;
		int inventoryLimit = 0; 
		int inventoryCount = 0;
		int masterNTimes   = 0;
		String masterNTimesStr   = "";
		String promoId = null;
		String promoCode = null;
		String isSendModeCodeApplicable = null;
		String sendModeCode = null;
		String isProgramCodeApplicable = null;
		String programCode = null;
		String isReceiveModeCodeApplicable = null;
		String receiveModeCode = null;
		String isRoleIdApplicable = null;
		String roleId = null;
		String isCategoryApplicable = null;
		String categoryId = null;
		
		String isChannelIdApplicable = null;
		String channelId = null;
		String isPaymodeApplicable = null;
		String payModeType = null;
		
		String dobPromoApplicable = null;

		String regStartDate = null;
		String regEndDate = null;
		String txnStartDate = null;
		String txnEndDate = null;
		
		String txnStartDate1 = null;
		String txnEndDate1 = null;
		String sumAmount = null;
		
		String diffBetweenRegAndTxnDate = null;
		String nthTransaction = null;
		String marketingRef = null;
		String isRangeDefine = null;
		String isPromoBeneDefine = null;
		String isRecvBankNameDefine = null;
		String isPromoMktRefDefine = null;
		String isCountryDefine = null;
		String isLeadsDefine = null;

		String promoEvent = null;
		String promoType = null;
		float  promoValue = 0.0f;
		String flatPercFlag = null;
		String recvBankId = null;
		
		String isCappingApplicable = null;
		String cappingCurrency = null;
		double maxCapping = 0.0;
		
		String[] resultData = null;
		Logger.log("In computePromo for  : " + promoObj.toString(), "PromoCode.java", "PromoCode", null, Logger.INFO);

		try
		{
			promoResult = getActivePromoList(promoObj);
		}
		catch(Throwable t)
		{
			Logger.log(" Error in getActivePromoList for  : " + promoObj.toString(), "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
		}
		
		try
		{
			if(promoResult != null && promoResult.size() > 0)
			{
				//Get Sender / Transaction Details for computation
				ArrayList userData   = new ArrayList();
				RGUser rgUser = new RGUser();
				
				if(!"DUMMYUSERID".equalsIgnoreCase(promoObj.getSendUserId()))
				{
					try
					{
						userData = rgUser.getSenderDetails(promoObj.getSendGroupId(), promoObj.getSendLoginId(), promoObj.getSendUserId());
					}
					catch(Throwable t)
					{
						Logger.log(" Error in getSenderDetails for  : " + promoObj.toString(), "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
					}
				}
				
				rgUser = null;
				
				if((userData != null && userData.size() > 0) || "DUMMYUSERID".equals(promoObj.getSendUserId()))
				{
					if(userData != null && userData.size() > 0)
					{
						String senderDob = ((String [])userData.get(0))[4];
						
						try
						{
							senderDob = RGUtil.getStringDateFormatterFromTo(senderDob, "yyyy-MM-dd", "dd MMM yyyy");
						}
						catch(Throwable t)
						{
							Logger.log(" Error in getStringDateFormatterFromTo for  : " + senderDob, "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
						}
						
						String userLoginId = ((String [])userData.get(0))[65];
						
						promoObj.setSendLoginId(userLoginId);
						promoObj.setSenderDob(senderDob) ;
						promoObj.setMarketingRef(((String [])userData.get(0))[16]);
						promoObj.setRegistrationDate(((String [])userData.get(0))[17]);							
		
						if (promoObj.getRgtn() != null && !promoObj.getRgtn().equals("")) 
						{
							userData = new ArrayList();
							TransactionQueries txnQry = new TransactionQueries();
							
							try
							{
								userData = txnQry.getTransactionDtl(promoObj.getSendGroupId(),promoObj.getSendUserId(), promoObj.getRgtn());//txnQry
							}
							catch(Throwable t)
							{
								Logger.log(" Error in getTransactionDtl for  : " + promoObj.toString(), "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
							}
		
							if (userData != null && userData.size() > 0) 
							{						
								promoObj.setBookingDate(((String[]) userData.get(0))[4]);
							}
							else
							{							
								promoObj.setBookingDate(sdf.format(new java.util.Date()));
							}
						}
					}
					else if("DUMMYUSERID".equals(promoObj.getSendUserId()))
					{
						promoObj.setSendLoginId("DUMMYLOGINID");
						promoObj.setSenderDob("") ;
						promoObj.setMarketingRef("");
						promoObj.setRegistrationDate(sdf.format(new java.util.Date()));	
						promoObj.setBookingDate(sdf.format(new java.util.Date()));
						txnStartDate1 = "01 Jan 1900";
						txnEndDate1 = "01 Jan 1900";
					}
					
					Logger.log(" promoObj  : " + promoObj.toString(), "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
					
					userData = null;
					//Get Sender / Transaction Details for computation
					
					promoDataAdd = new ArrayList();
					errorDataAdd = new ArrayList();
	
					Logger.log("In Active Promo Count for : " + promoResult.size() + " RGTN : "+ (promoObj.getRgtn() == null ? "" : promoObj.getRgtn()), "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
	
					for(int x = 0; x < promoResult.size(); x++)
					{
						Logger.log("promoId  : " + promoId + "\npromoCode :"+ promoCode+"\nRGTN: "+ (promoObj.getRgtn() == null ? "" : promoObj.getRgtn()) +"\npromoStatusCode : " + promoStatusCode + "\npromoStatusMsg : "  + promoStatusMsg + "\npromoDataAdd : " + printPromoDataAdd(promoDataAdd)  + "\nresultData : " + resultData + "\neligibilityCode : " + eligibilityCode + "\neligibilityPromoValue : " + eligibilityPromoValue + "\neligibilityValue : " + eligibilityValue, "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
						//Logger.log("promoStatusCode : " + promoStatusCode + " promoStatusMsg : "  + promoStatusMsg + " promoDataAdd : " + printPromoDataAdd(promoDataAdd) + " eligibilityCode : " + eligibilityCode + " eligibilityPromoValue : " + eligibilityPromoValue + " eligibilityValue : " + eligibilityValue, "PromoCode.java", "PromoCode", null, Logger.INFO);
	
						String [] temp	= (String [])promoResult.get(x);
						
						promoStatusCode 			= "";  
						promoStatusMsg 				= "";
						eligibilityCode				= "";
						eligibilityPromoValue		= "";
						eligibilityValue			= "";
						
						try
						{
							inventoryLimit				= Integer.parseInt(""+temp[34]);
							inventoryCount				= Integer.parseInt(""+temp[35]);
						}
						catch(Throwable t)
						{
							Logger.log(" Error in inventoryLimit and inventoryCount for  : " + promoObj.toString(), "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
						}
						
						promoId						= temp[0] == null ? "" : temp[0];
						promoCode					= temp[2] == null ? "" : temp[2];
						
						isRangeDefine				= temp[11] == null ? "N" : temp[11];
						isPromoBeneDefine			= temp[12] == null ? "N" : temp[12];
						isRecvBankNameDefine		= temp[13] == null ? "N" : temp[13];
						isPromoMktRefDefine			= temp[36] == null ? "N" : temp[36];

						isSendModeCodeApplicable	= temp[19] == null ? "" : temp[19];
						sendModeCode				= temp[18] == null ? "" : temp[18];
						isProgramCodeApplicable		= temp[21] == null ? "" : temp[21];
						programCode					= temp[20] == null ? "" : temp[20];
						isReceiveModeCodeApplicable = temp[23] == null ? "" : temp[23];
						receiveModeCode				= temp[22] == null ? "" : temp[22];
						isRoleIdApplicable			= temp[25] == null ? "" : temp[25];
						roleId						= temp[24] == null ? "" : temp[24];						
						isCategoryApplicable		= temp[43] == null ? "" : temp[43];
						categoryId					= temp[44] == null ? "" : temp[44];					
						dobPromoApplicable			= temp[26] == null ? "" : temp[26];
						
						isChannelIdApplicable		= temp[45] == null ? "" : temp[45];
						channelId					= temp[46] == null ? "" : temp[46];	
						isPaymodeApplicable			= temp[47] == null ? "" : temp[47];
						payModeType					= temp[48] == null ? "" : temp[48];	
	
						regStartDate				= temp[27] == null ? "" : temp[27];
						regEndDate					= temp[28] == null ? "" : temp[28];
						txnStartDate				= temp[29] == null ? "" : temp[29];
						txnEndDate					= temp[30] == null ? "" : temp[30];
						diffBetweenRegAndTxnDate	= temp[31] == null ? "" : temp[31];
						nthTransaction				= (temp[32] == null || temp[32].equals("")) ? "" : ","+temp[32]+",";
						marketingRef				= temp[33] == null ? "" : temp[33];
						
						promoEvent					= temp[8] == null ? "" : temp[8];
						promoType					= temp[15] == null ? "" : temp[15];
						promoValue					= temp[15] == null ? 0.0f : Float.parseFloat(temp[16]);
						flatPercFlag				= temp[17] == null ? "" : temp[17];
						isCountryDefine				= temp[37] == null ? "N" : temp[37];
						isLeadsDefine				= temp[38] == null ? "N" : temp[38];
						masterNTimesStr				= temp[39] == null ? "0" : temp[39];
						
						txnStartDate1				= temp[40] == null ? "" : temp[40];
						txnEndDate1					= temp[41] == null ? "" : temp[41];
						sumAmount					= temp[42] == null ? "" : temp[42];
						
						isCappingApplicable			= temp[49] == null ? "N" : temp[49];
						cappingCurrency				= temp[50] == null ? "" : temp[50];	
						maxCapping					= Double.parseDouble(temp[51] == null ? "0.0" : temp[51]);
						
						Logger.log("InSide Promo Computation :  promoId  : " + promoId + " promoCode :"+ promoCode+" promoStatusCode : " + promoStatusCode + " promoStatusMsg  : " + promoStatusMsg + " eligibilityCode : " + eligibilityCode + " eligibilityPromoValue : " + eligibilityPromoValue + " eligibilityValue : " + eligibilityValue + " inventoryLimit : " + inventoryLimit + " inventoryCount  : " + inventoryCount + " isSendModeCodeApplicable : " + isSendModeCodeApplicable + " sendModeCode :  " + sendModeCode + " isProgramCodeApplicable : " + isProgramCodeApplicable + " programCode :  " +  programCode + " isReceiveModeCodeApplicable :  " + isReceiveModeCodeApplicable  + " receiveModeCode : " + receiveModeCode + " isRoleIdApplicable  :  " + isRoleIdApplicable + " roleId : " + roleId +" isCategoryApplicable : " + isCategoryApplicable + " cateGoryId :  " + categoryId +" isChannelIdApplicable : " + isChannelIdApplicable + " channelId :  " + channelId  +" isPaymodeApplicable : " + isPaymodeApplicable + " payModeType :  " + payModeType + " dobPromoApplicable : " + dobPromoApplicable + " regStartDate  : " + regStartDate + " regEndDate  : " + regEndDate + " txnStartDate : " + txnStartDate + " txnEndDate : " + txnEndDate + " diffBetweenRegAndTxnDate  : " + diffBetweenRegAndTxnDate + " txnStartDate1 : " + txnStartDate1 + " txnEndDate1 : " + txnEndDate1 + " sumAmount  : " + sumAmount + " nthTransaction : " + nthTransaction + " marketingRef : " + marketingRef + " promoEvent : " + promoEvent + " promoType : " + promoType + " value : " + promoValue + " flatPercFlag : " + flatPercFlag+ " isRangeDefine : " + isRangeDefine+ " isPromoBeneDefine : " + isPromoBeneDefine+ " isRecvBankNameDefine : " + isRecvBankNameDefine+ " isPromoMktRefDefine : "+ isPromoMktRefDefine +" promoObj.getRgtn() "+promoObj.getRgtn()+" promoObj.getRegistrationDate() "+promoObj.getRegistrationDate()+" promoObj.getBookingDate()"+promoObj.getBookingDate()+ " isCountryDefine "+isCountryDefine+" masterNTimesStr: "+masterNTimesStr, "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
						Logger.log("promoObj.toString() : " + promoObj.toString(), "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());

						try
						{
							masterNTimes = Integer.parseInt(masterNTimesStr);
						}
						catch(Exception t)
						{
							Logger.log("ParseException: cannot parse int masterNTimes", "PromoCode.java", "PromoCode", t, Logger.INFO,promoObj.getSendGroupId());
						}
						
					/*	if(promoObj.getPromoCode() == null)
							promoObj.setPromoCode("");*/
						
						String currentPromoCode = "";
						if(null != promoObj.getPromoCode() && !("").equals(promoObj.getPromoCode()))
						{
							//if(!promoCode.equalsIgnoreCase(promoObj.getPromoCode()))
							if((promoObj.getPromoCode()).indexOf("~"+promoCode+"~") > -1)
							{
								currentPromoCode = promoCode;
							}
							else
							{
								Logger.log("promo code does not match : promoCode" + promoCode  + " promoObj.getPromoCode() :"+promoObj.getPromoCode(), "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
								continue;
							}
						}
						
						//if(!(promoObj.getPromoCode().equals("")	&& !promoCode.equals("")))
						//{		
							// -1 is for infinite promo 0 or more to check
							if (inventoryLimit >= 0)
							{
								ArrayList<Object> params		= new ArrayList<Object>();
								ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
								StringBuffer query 				= new StringBuffer();
								ArrayList result 				= new ArrayList();
								int count = 0;
								
								query.append(" SELECT								");
								query.append("	 	COUNT(a.promoid)				");
								query.append(" FROM									");
								query.append("	 	PromoBenefits a, PromoDetails b	");
								query.append(" WHERE								");
								query.append("	 	a.promoId = b.promoId			");
								query.append(" AND 	b.promoId = ?					");
								query.append(" AND 	a.isActive <> 'N'				");
								
								params.add(promoId);
								paramTypes.add(0);
								
								try
								{
									result = repository.getRepositoryItems(query, params, paramTypes, promoObj.getSendGroupId());
								}
								catch(Throwable t)
								{
									Logger.log("Error in getting master PromoBenefits count", "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
								}
								finally
								{
									params     = null;
									paramTypes = null;
									query      = null;
								}

								if(result != null && result.size() > 0)
								{
									String qCount = (String)((String [])result.get(0))[0];
									
									try
									{
										inventoryCount = Integer.parseInt(qCount);
									}
									catch(Exception t)
									{
										Logger.log("ParseException: cannot parse int masters pCount", "PromoCode.java", "PromoCode", t, Logger.INFO,promoObj.getSendGroupId());
									}
								}
								
								if(inventoryCount + 1 <= inventoryLimit)
								{
									eligibilityCode			= eligibilityCode + "inventoryCount" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + (""+inventoryCount + 1) + "~";
									eligibilityValue		= eligibilityValue  + (""+inventoryLimit) + "~"; 
								}
								else
								{
									//dont check the other promos
									promoStatusCode = promoStatusCode +  "PCERR1002" + "~";
									promoStatusMsg = promoStatusMsg +  "Promo Inventory Limit Error" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}
							}
							else
							{
								eligibilityCode			= eligibilityCode + "inventoryCount" + "~";
								//eligibilityPromoValue	= eligibilityPromoValue  + (""+inventoryCount + 1) + "~";
								//eligibilityValue		= eligibilityValue  + (""+inventoryLimit) + "~"; 
							}
							
							// -1 is for infinite promo 0 or more to check
							if(masterNTimes >= 0) 
							{
								ArrayList<Object> params		= new ArrayList<Object>();
								ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
								StringBuffer query 				= new StringBuffer();
								ArrayList result 				= new ArrayList();
								int count = 0;
								
								query.append(" SELECT								");
								query.append("	 	COUNT(a.promoid)				");
								query.append(" FROM									");
								query.append("	 	PromoBenefits a, PromoDetails b	");
								query.append(" WHERE								");
								query.append("	 	a.promoId = b.promoId			");
								query.append("	 	AND b.promoId = ?				");
								query.append("	 	AND a.isActive <> 'N'			");
								query.append("	 	AND a.rgtn LIKE ?				");
								
								params.add(promoId);
								paramTypes.add(0);								
								params.add(promoObj.getSendUserId() + "%");
								paramTypes.add(0);
								
								try
								{
									result = repository.getRepositoryItems(query, params, paramTypes, promoObj.getSendGroupId());
								}
								catch(Throwable t)
								{
									Logger.log("Error in getting master PromoBenefits count", "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
								}
								finally
								{
									params     = null;
									paramTypes = null;
									query      = null;
								}

								if(result != null && result.size() > 0)
								{
									String qCount = (String)((String [])result.get(0))[0];
									
									try
									{
										count = Integer.parseInt(qCount);
									}
									catch(Exception t)
									{
										Logger.log("ParseException: cannot parse int master pCount", "PromoCode.java", "PromoCode", t, Logger.INFO,promoObj.getSendGroupId());
									}
									
									if(masterNTimes > count)
									{
										eligibilityCode			= eligibilityCode + "isPromoDetails and master nTime" + "~";
										eligibilityPromoValue	= eligibilityPromoValue  + promoObj.getSendGroupId() +"-"+ promoId + "-" + currentPromoCode + "-" + count + "~";
										eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + currentPromoCode + "-" + count +"~";
									}
									else
									{
										Logger.log("RGTN : " + (promoObj.getRgtn() == null ? "" : promoObj.getRgtn()) + " promoId : " + promoId + " masterNTimes : " + masterNTimes + " count : " + count, "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
										
										promoStatusCode = promoStatusCode +  "PCERR1029" + "~";
										promoStatusMsg = promoStatusMsg +  "isPromoDetails and master nTime exceeded" + "~";
										errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
										continue;
									}
								}
								else
								{
									eligibilityCode			= eligibilityCode + "isPromoDetails and master benefitCnt null" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + promoObj.getSendGroupId() +"-"+ promoId + "-" + currentPromoCode+ "~";
									eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + currentPromoCode +"~";
								}
							}
							else
							{
								eligibilityCode			= eligibilityCode + "isPromoDetails and master nTime" + "~";
								//eligibilityPromoValue	= eligibilityPromoValue  + promoObj.getSendGroupId() +"-"+ promoId + "-" + currentPromoCode + "-" + count + "~";
								//eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + currentPromoCode + "-" + count +"~";
							
							}
							
							if(isCountryDefine.equalsIgnoreCase("Y") && promoStatusMsg.equals(""))
							{
								ArrayList promoBene = new ArrayList();
									
								promoBene.add(promoObj.getSendGroupId());
								promoBene.add("Y");
								promoBene.add(promoObj.getSendCountryCode());
								promoBene.add(promoObj.getSendCurrencyCode());
								promoBene.add(promoObj.getRecvCountryCode());
								promoBene.add(promoObj.getRecvCurrencyCode());
								promoBene.add(promoId);
									
								promoBene = getPromoCountry(promoBene);
									
								if (promoBene != null && promoBene.size() > 0)
								{
									String [] promoBeneTemp	= (String [])promoBene.get(0);
										
									eligibilityCode			= eligibilityCode + "isCountryDefine" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + promoBeneTemp[1] +"-"+ promoBeneTemp[0] + "-" + promoBeneTemp[2]+ "~";
									eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + promoObj.getSendCountryCode() +"~";
								}
								else
								{
									promoStatusCode = promoStatusCode +  " PCERR1020" + "~";
									promoStatusMsg = promoStatusMsg +  "isCountryDefine Does Not Match" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}							
							}
							
							if(isPromoMktRefDefine.equalsIgnoreCase("Y") && promoStatusMsg.equals("")) 
							{	
								if(currentPromoCode != null && !currentPromoCode.equals(""))
								{
									ArrayList promoBene = new ArrayList();
									
									promoBene = getPromoMarketingRefCodes(promoObj.getSendGroupId(), promoId, currentPromoCode);					
									
									if (promoBene != null && promoBene.size() > 0)
									{
										String [] promoBeneTemp	= (String [])promoBene.get(0);
										int nTimes = 0, count = 0;
										
										try
										{
											nTimes = Integer.parseInt(promoBeneTemp[3]);
										}
										catch(Exception t)
										{
											Logger.log("ParseException: cannot parse int nTimes", "PromoCode.java", "PromoCode", t, Logger.INFO,promoObj.getSendGroupId());
										}
										
										Logger.log("RGTN : " + (promoObj.getRgtn() == null ? "" : promoObj.getRgtn()) + " nTimes : " + nTimes, "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
										
										if(nTimes > 0)
										{
											ArrayList<Object> params		= new ArrayList<Object>();
											ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
											StringBuffer query 				= new StringBuffer();
											ArrayList result 				= new ArrayList();
											
											query.append(" SELECT									");
											query.append("	 	COUNT(a.promoid)					");
											query.append(" FROM										");
											query.append("	 	PromoBenefits a, PromoMarketingRefCodes b	");
											query.append(" WHERE									");
											query.append("	 	a.promoId = b.promoId				");
											query.append("	 	AND a.createdDate between b.dateFrom and b.dateTo	");
											query.append("	 	AND b.promoId = ?					");
											query.append("	 	AND b.promoCode = ?					");
											query.append("	 	AND a.isActive <> 'N'				");
											query.append("	 	AND a.rgtn LIKE ?					");
											
											params.add(promoId);
											paramTypes.add(0);
											params.add(currentPromoCode);
											paramTypes.add(0);
											params.add(promoObj.getSendUserId() + "%");
											paramTypes.add(0);
											
											try
											{
												result = repository.getRepositoryItems(query, params, paramTypes, promoObj.getSendGroupId());
											}
											catch(Throwable t)
											{
												Logger.log("Error in getting PromoBenefits count", "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
											}
											finally
											{
												params     = null;
												paramTypes = null;
												query      = null;
											}
											
											if(result != null && result.size() > 0)
											{
												String qCount = (String)((String [])result.get(0))[0];
												
												try
												{
													count = Integer.parseInt(qCount);
												}
												catch(Exception t)
												{
													Logger.log("ParseException: cannot parse int pCount", "PromoCode.java", "PromoCode", t, Logger.INFO,promoObj.getSendGroupId());
												}
												
												if(nTimes > count)
												{
													eligibilityCode			= eligibilityCode + "isPromoMktRefDefine and nTime" + "~";
													eligibilityPromoValue	= eligibilityPromoValue  + promoBeneTemp[0] +"-"+ promoBeneTemp[1] + "-" + promoBeneTemp[2] + "-" + promoBeneTemp[3] + "~";
													eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + currentPromoCode + "-" + count +"~";
												}
												else
												{
													Logger.log("RGTN : " + (promoObj.getRgtn() == null ? "" : promoObj.getRgtn()) + " promoId : " + promoId + " nTimes : " + nTimes + " count : " + count, "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
													
													promoStatusCode = promoStatusCode +  "PCERR1019" + "~";
													promoStatusMsg = promoStatusMsg +  "isPromoMktRefDefine and nTime exceeded" + "~";
													errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
													continue;
												}
											}
											else
											{
												eligibilityCode			= eligibilityCode + "isPromoMktRefDefine and benefitCnt null" + "~";
												eligibilityPromoValue	= eligibilityPromoValue  + promoBeneTemp[0] +"-"+ promoBeneTemp[1] + "-" + promoBeneTemp[2]+ "~";
												eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + currentPromoCode +"~";
											}
										}
										else
										{
											eligibilityCode			= eligibilityCode + "isPromoMktRefDefine" + "~";
											eligibilityPromoValue	= eligibilityPromoValue  + promoBeneTemp[0] +"-"+ promoBeneTemp[1] + "-" + promoBeneTemp[2]+ "~";
											eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + currentPromoCode +"~";
										}
									}
									else
									{
										promoStatusCode = promoStatusCode +  "PCERR1017" + "~";
										promoStatusMsg = promoStatusMsg +  "isPromoMktRefDefine Does Not Match" + "~";
										errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
										continue;
									}
								}
								else//if no promocode value
								{
									promoStatusCode = promoStatusCode +  "PCERR1018" + "~";
									promoStatusMsg = promoStatusMsg +  "isPromoMktRefDefine promo code blank" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}					
							}							
							
							if(promoObj.getPromoCode() != null && !promoCode.equals("") && !currentPromoCode.equals("") && promoStatusMsg.equals("") && !isPromoMktRefDefine.equalsIgnoreCase("Y"))
							{
								if(currentPromoCode.equals(promoCode))
								{
									eligibilityCode			= eligibilityCode + "promoCode" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + currentPromoCode + "~";
									eligibilityValue		= eligibilityValue  + promoCode + "~"; 
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1016" + "~";
									promoStatusMsg = promoStatusMsg +  "Promo Code Does Not Match" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}
							}
		
							if(isSendModeCodeApplicable.equalsIgnoreCase("Y") && promoStatusMsg.equals("") )
							{		
								if(sendModeCode.equalsIgnoreCase(promoObj.getSendModeCode())) 
								{				
									eligibilityCode			= eligibilityCode + "sendMode" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + sendModeCode + "~";
									eligibilityValue		= eligibilityValue  + promoObj.getSendModeCode() +"~";
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1003" + "~";
									promoStatusMsg = promoStatusMsg +  "Promo Send Mode Does Not Match" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}
							}
							
							if(isProgramCodeApplicable.equalsIgnoreCase("Y") && promoStatusMsg.equals("")) 
							{				
								if(programCode.equalsIgnoreCase(promoObj.getProgramCode()))
								{
									eligibilityCode			= eligibilityCode + "programCode" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + programCode + "~";
									eligibilityValue		= eligibilityValue + promoObj.getProgramCode() + "~";
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1004" + "~";
									promoStatusMsg = promoStatusMsg +  "Promo Code Program Code Does Not Match" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}							
							}
							
							if(isReceiveModeCodeApplicable.equalsIgnoreCase("Y") && promoStatusMsg.equals("")) 
							{				
								if (receiveModeCode.equalsIgnoreCase(promoObj.getReceiveModeCode()) )
								{
									eligibilityCode			= eligibilityCode + "receiveModeCode" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + receiveModeCode + "~";
									eligibilityValue		= eligibilityValue  + promoObj.getReceiveModeCode() + "~";
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1005" + "~";
									promoStatusMsg = promoStatusMsg +  "Promo Code Receive Mode Code Does Not Match" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}
							}
		
							if(isRoleIdApplicable.equalsIgnoreCase("Y") && promoStatusMsg.equals("")) 
							{	
								if (roleId.equalsIgnoreCase(promoObj.getSendRoleId()))
								{
									eligibilityCode			= eligibilityCode + "roleId" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + roleId + "~";
									eligibilityValue		= eligibilityValue  + promoObj.getSendRoleId() + "~";
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1006" + "~";
									promoStatusMsg = promoStatusMsg +  "Promo Code RoleId Does Not Match" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}					
							}
							
							if(isCategoryApplicable.equalsIgnoreCase("Y") && promoStatusMsg.equals("")) 
							{	
								if (categoryId.equalsIgnoreCase(promoObj.getSendCategoryId()))
								{
									eligibilityCode			= eligibilityCode + "categoryId" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + categoryId + "~";
									eligibilityValue		= eligibilityValue  + promoObj.getSendCategoryId() + "~";
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1025" + "~";
									promoStatusMsg = promoStatusMsg +  "Promo Code CategoryId Does Not Match" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}					
							}
							
							if(isChannelIdApplicable.equalsIgnoreCase("Y") && promoStatusMsg.equals("")) 
							{	
								Logger.log("PromoBeneficiary RGTN : " + (promoObj.getRgtn() == null ? "" : promoObj.getRgtn()) + " channelId : " + channelId + " promoObj.getSendChannelId() : " + promoObj.getSendChannelId(), "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
								
								if(("~" + channelId.toUpperCase() +"~").contains("~" + promoObj.getSendChannelId().toUpperCase() + "~"))
								{
									eligibilityCode			= eligibilityCode + "channelId" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + channelId + "~";
									eligibilityValue		= eligibilityValue  + promoObj.getSendChannelId() + "~";
									
									Logger.log("true RGTN : " + (promoObj.getRgtn() == null ? "" : promoObj.getRgtn()) + " channelId : " + channelId + " promoObj.getSendChannelId() : " + promoObj.getSendChannelId(), "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1026" + "~";
									promoStatusMsg = promoStatusMsg +  "Promo Code ChannelId Does Not Match " + channelId + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}					
							}
							
							if(isPaymodeApplicable.equalsIgnoreCase("Y") && promoStatusMsg.equals("")) 
							{	
								if (payModeType.equalsIgnoreCase(promoObj.getSendPayModeType()))
								{
									eligibilityCode			= eligibilityCode + "payModeType" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + payModeType + "~";
									eligibilityValue		= eligibilityValue  + promoObj.getSendPayModeType() + "~";
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1027" + "~";
									promoStatusMsg = promoStatusMsg +  "Promo Code PayModeType Does Not Match" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}					
							}
							
							if(dobPromoApplicable.equalsIgnoreCase("Y") && promoStatusMsg.equals("")) 
							{	
								
								if (rgUtil.compareBetweenDate(sdf.format(new java.util.Date()), sdf.format(new java.util.Date()), promoObj.getSenderDob(),"dd MMM",promoObj.getSendGroupId()))
								{
									eligibilityCode			= eligibilityCode + "dobPromoApplicable" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + dobPromoApplicable + "~";
									eligibilityValue		= eligibilityValue  + promoObj.getSenderDob() + "~";
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1007" + "~";
									promoStatusMsg = promoStatusMsg +  "DOB Does Not Match" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}	
								
							}
							
							if(!(regStartDate.equalsIgnoreCase("") && regEndDate.equals("")) && !regStartDate.equals("01 Jan 1900")	&& !regEndDate.equals("01 Jan 1900") && promoStatusMsg.equals("")) 
							{
								
								if (rgUtil.compareBetweenDate(regStartDate, regEndDate, promoObj.getRegistrationDate(),"dd MMM yyyy",promoObj.getSendGroupId()))
								{
									eligibilityCode			= eligibilityCode + "regStartDateregEndDate" + "~";
									eligibilityPromoValue	= eligibilityPromoValue + regStartDate + " to " + regEndDate + "~";
									eligibilityValue		= eligibilityValue + promoObj.getRegistrationDate() +   "~";
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1008" + "~";
									promoStatusMsg = promoStatusMsg +  "Registration Date Range Does Not Match" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}	
								
							}
		
							if(!(txnStartDate.equalsIgnoreCase("") && txnEndDate.equals("")) && !txnStartDate.equals("01 Jan 1900") && !txnEndDate.equals("01 Jan 1900") && promoStatusMsg.equals("")) 
							{
								
								if(null != promoObj.getBookingDate() && !"".equals(promoObj.getBookingDate()))
								{
									if (rgUtil.compareBetweenDate(txnStartDate, txnEndDate, promoObj.getBookingDate(),"dd MMM yyyy",promoObj.getSendGroupId()))
									{
										eligibilityCode			= eligibilityCode + "txnStartDatetxnEndDate" + "~";
										eligibilityPromoValue	= eligibilityPromoValue  + txnStartDate + " to " + txnEndDate + "~";
										eligibilityValue		= eligibilityValue  + promoObj.getBookingDate() + "~";
									}
									else
									{
										promoStatusCode = promoStatusCode +  "PCERR1009" + "~";
										promoStatusMsg = promoStatusMsg +  "Transaction Date Range Does Not Match" + "~";
										errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
										continue;
									}
								}
								
							}
							
							if(marketingRef != null && !marketingRef.equals("")	&& promoObj.getMarketingRef() !=null && !promoObj.getMarketingRef().equals("") && promoStatusMsg.equals("")) 
							{
								if (marketingRef.equalsIgnoreCase(promoObj.getMarketingRef().split("~")[0]))
								{
									eligibilityCode			= eligibilityCode + "marketingRef" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + marketingRef + "~";
									eligibilityValue		= eligibilityValue  + promoObj.getMarketingRef() + "~";
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1010" + "~";
									promoStatusMsg = promoStatusMsg +  "Marketing Ref Does Not Match" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}					
							}
							
							if(isRangeDefine.equalsIgnoreCase("Y") && promoStatusMsg.equals("")) 
							{
								ArrayList rangeData = new ArrayList();
	
								rangeData = getPromoSlabRangeList(promoId, promoObj.getTransactionAmount(), promoObj.getSendGroupId());					
	
								if (rangeData != null && rangeData.size() > 0)
								{
									String [] rangeTemp	= (String [])rangeData.get(0);
									promoValue				= rangeTemp[4] == null ? 0.0f : Float.parseFloat(rangeTemp[4]);
									flatPercFlag			= rangeTemp[5] == null ? "" : rangeTemp[5];
	
									eligibilityCode			= eligibilityCode + "isRangeDefine" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + rangeTemp[2] +"-"+rangeTemp[3]+"-"+ promoValue + "~";
									eligibilityValue		= eligibilityValue  + promoObj.getTransactionAmount() + "~";
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1011" + "~";
									promoStatusMsg = promoStatusMsg +  "isRangeDefine Range not defined" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}					
							}
							
							if(!"DUMMYUSERID".equalsIgnoreCase(promoObj.getSendUserId()))
							{	
								if(isPromoBeneDefine.equalsIgnoreCase("Y") && promoStatusMsg.equals("")) 
								{
									ArrayList promoBene = new ArrayList();
	
									promoBene = getPromoBeneficiary(promoObj.getSendGroupId(), promoId, promoObj.getSendUserId());					
	
									if (promoBene != null && promoBene.size() > 0)
									{
										String [] promoBeneTemp	= (String [])promoBene.get(0);
										int nTimes = 0, count = 0;
										
										try
										{
											nTimes = Integer.parseInt(promoBeneTemp[3]);
										}
										catch(Exception t)
										{
											Logger.log("ParseException: cannot parse int nTimes", "PromoCode.java", "PromoCode", t, Logger.INFO,promoObj.getSendGroupId());
										}
										
										Logger.log("PromoBeneficiary RGTN : " + (promoObj.getRgtn() == null ? "" : promoObj.getRgtn()) + " nTimes : " + nTimes, "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
										
										if(nTimes > 0)
										{
											ArrayList<Object> params		= new ArrayList<Object>();
											ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
											StringBuffer query 				= new StringBuffer();
											ArrayList result 				= new ArrayList();
											
											query.append(" SELECT									");
											query.append("	 	COUNT(a.promoid)					");
											query.append(" FROM										");
											query.append("	 	PromoBenefits a, PromoBeneficiary b	");
											query.append(" WHERE									");
											query.append("	 	a.promoId = b.promoId				");
											query.append("	 	AND a.createdDate between b.dateFrom and b.dateTo	");
											query.append("	 	AND b.promoId = ?					");
											query.append("	 	AND b.userId = ?					");
											query.append("	 	AND a.isActive <> 'N'				");
											query.append("	 	AND a.rgtn LIKE ?					");
											
											params.add(promoId);
											paramTypes.add(0);
											params.add(promoObj.getSendUserId());
											paramTypes.add(0);
											params.add(promoObj.getSendUserId() + "%");
											paramTypes.add(0);
											
											try
											{
												result = repository.getRepositoryItems(query, params, paramTypes, promoObj.getSendGroupId());
											}
											catch(Throwable t)
											{
												Logger.log("Error in getting PromoBenefits count", "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
											}
											finally
											{
												params     = null;
												paramTypes = null;
												query      = null;
											}
											
											if(result != null && result.size() > 0)
											{
												String qCount = (String)((String [])result.get(0))[0];
												
												try
												{
													count = Integer.parseInt(qCount);
												}
												catch(Exception t)
												{
													Logger.log("ParseException: cannot parse int pCount", "PromoCode.java", "PromoCode", t, Logger.INFO,promoObj.getSendGroupId());
												}
												
												if(nTimes > count)
												{
													eligibilityCode			= eligibilityCode + "isPromoBeneDefine and nTime" + "~";
													eligibilityPromoValue	= eligibilityPromoValue  + promoBeneTemp[0] +"-"+ promoBeneTemp[1] + "-" + promoBeneTemp[2] + "-" + promoBeneTemp[3] + "~";
													eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + promoObj.getSendUserId() + "-" + count +"~";
												}
												else
												{
													Logger.log("PromoBeneficiary RGTN : " + (promoObj.getRgtn() == null ? "" : promoObj.getRgtn()) + " promoId : " + promoId + " nTimes : " + nTimes + " count : " + count, "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
													
													promoStatusCode = promoStatusCode +  "PCERR1021" + "~";
													promoStatusMsg = promoStatusMsg +  "isPromoBeneDefine and nTime exceeded" + "~";
													errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
													continue;
												}
											}
											else
											{
												eligibilityCode			= eligibilityCode + "isPromoBeneDefine and benefitCnt null" + "~";
												eligibilityPromoValue	= eligibilityPromoValue  + promoBeneTemp[0] +"-"+ promoBeneTemp[1] + "-" + promoBeneTemp[2]+ "~";
												eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + promoObj.getSendUserId() +"~";
											}
										}
										else
										{
											eligibilityCode			= eligibilityCode + "isPromoBeneDefine" + "~";
											eligibilityPromoValue	= eligibilityPromoValue  + promoBeneTemp[0] +"-"+ promoBeneTemp[1] + "-" + promoBeneTemp[2]+ "~";
											eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + promoObj.getSendUserId() +"~";
										}
									}
									else
									{
										promoStatusCode = promoStatusCode +  "PCERR1012" + "~";
										promoStatusMsg = promoStatusMsg +  "isPromoBeneDefine Does Not Match" + "~";
										errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
										continue;
									}								
								}
							}

							// Added for isLeadsDefine condition
							if(isLeadsDefine.equalsIgnoreCase("Y") && promoStatusMsg.equals("")) 
							{	
								ArrayList promoBene = new ArrayList();

								promoBene = getPromoLeads(promoObj.getSendGroupId(), promoId, promoObj.getSendLoginId());					

								if (promoBene != null && promoBene.size() > 0)
								{
									String [] promoBeneTemp	= (String [])promoBene.get(0);
									int nTimes = 0, count = 0;
									
									try
									{
										nTimes = Integer.parseInt(promoBeneTemp[3]);
									}
									catch(Exception t)
									{
										Logger.log("ParseException: cannot parse int nTimes", "PromoCode.java", "PromoCode", t, Logger.INFO,promoObj.getSendGroupId());
									}
									
									Logger.log("RGTN : " + (promoObj.getRgtn() == null ? "" : promoObj.getRgtn()) + " nTimes : " + nTimes, "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
									
									if(nTimes > 0)
									{
										ArrayList<Object> params		= new ArrayList<Object>();
										ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
										StringBuffer query 				= new StringBuffer();
										ArrayList result 				= new ArrayList();
										
										query.append(" SELECT									");
										query.append("	 	COUNT(a.promoid)					");
										query.append(" FROM										");
										query.append("	 	PromoBenefits a, PromoLeads b		");
										query.append(" WHERE									");
										query.append("	 	a.promoId = b.promoId				");
										query.append("	 	AND a.createdDate between b.dateFrom and b.dateTo	");
										query.append("	 	AND b.promoId = ?					");
										query.append("	 	AND b.emailId = ?					");
										query.append("	 	AND a.isActive <> 'N'				");
										query.append("	 	AND a.rgtn LIKE ?					");
										
										params.add(promoId);
										paramTypes.add(0);
										params.add(promoObj.getSendLoginId());
										paramTypes.add(0);
										params.add(promoObj.getSendUserId() + "%");
										paramTypes.add(0);
										
										try
										{
											result = repository.getRepositoryItems(query, params, paramTypes, promoObj.getSendGroupId());
										}
										catch(Throwable t)
										{
											Logger.log("Error in getting PromoBenefits count", "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
										}
										finally
										{
											params     = null;
											paramTypes = null;
											query      = null;
										}
										
										if(result != null && result.size() > 0)
										{
											String qCount = (String)((String [])result.get(0))[0];
											
											try
											{
												count = Integer.parseInt(qCount);
											}
											catch(Exception t)
											{
												Logger.log("ParseException: cannot parse int pCount", "PromoCode.java", "PromoCode", t, Logger.INFO,promoObj.getSendGroupId());
											}
											
											if(nTimes > count)
											{
												eligibilityCode			= eligibilityCode + "isPromoLeadsDefine and nTime" + "~";
												eligibilityPromoValue	= eligibilityPromoValue  + promoBeneTemp[0] +"-"+ promoBeneTemp[1] + "-" + promoBeneTemp[2] + "-" + promoBeneTemp[3] + "~";
												eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + promoObj.getSendLoginId() + "-" + count +"~";
											}
											else
											{
												Logger.log("RGTN : " + (promoObj.getRgtn() == null ? "" : promoObj.getRgtn()) + " promoId : " + promoId + " nTimes : " + nTimes + " count : " + count, "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
												
												promoStatusCode = promoStatusCode +  "PCERR1022" + "~";
												promoStatusMsg = promoStatusMsg +  "isPromoLeadsDefine and nTime exceeded" + "~";
												errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
												continue;
											}
										}
										else
										{
											eligibilityCode			= eligibilityCode + "isPromoLeadsDefine and benefitCnt null" + "~";
											eligibilityPromoValue	= eligibilityPromoValue  + promoBeneTemp[0] +"-"+ promoBeneTemp[1] + "-" + promoBeneTemp[2]+ "~";
											eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + promoObj.getSendLoginId() +"~";
										}
									}
									else
									{
										eligibilityCode			= eligibilityCode + "isPromoLeadsDefine" + "~";
										eligibilityPromoValue	= eligibilityPromoValue  + promoBeneTemp[0] +"-"+ promoBeneTemp[1] + "-" + promoBeneTemp[2]+ "~";
										eligibilityValue		= eligibilityValue  + promoObj.getSendGroupId()+"-" + promoId+"-" + promoObj.getSendLoginId() +"~";
									}
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1023" + "~";
									promoStatusMsg = promoStatusMsg +  "isPromoLeadsDefine Does Not Match" + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}								
							}
							
							if(!"DUMMYUSERID".equalsIgnoreCase(promoObj.getSendUserId()))
							{	
								if(!(txnStartDate1.equalsIgnoreCase("") && txnEndDate1.equals("")) && !txnStartDate1.equals("01 Jan 1900") && !txnEndDate1.equals("01 Jan 1900") && !"".equals(sumAmount) && promoStatusMsg.equals(""))
								{
									ArrayList<Object> params		= new ArrayList<Object>();
									ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
									StringBuffer query 			= new StringBuffer();
									ArrayList result 			= new ArrayList();
	
									query.append(" SELECT sum(a.sendAmount)				");
									query.append(" FROM								");	
									query.append("		Transactions a, TransactionStatusDetails b ");
									query.append(" WHERE a.rgtn = b.rgtn				");
									query.append(" AND b.recordStatus = 'A'				");
									query.append(" AND b.statusCode NOT IN ('105', '301', '304') ");
									query.append(" AND a.sendUserId = ?					");
									//query.append(" AND a.sendLoginId = ?				");
									query.append(" AND a.sendCountryCode = ?			");
									query.append(" AND a.sendCurrencyCode = ?			");
									query.append(" AND a.recvCountryCode = ?			");
									query.append(" AND a.recvCurrencyCode = ?			");
									query.append(" AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)	",promoObj.getSendGroupId()) + "	"); 
									query.append(" AND " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)	",promoObj.getSendGroupId()) + "						");
									
									params.add(promoObj.getSendUserId());
									paramTypes.add(0);
									//params.add(promoObj.getSendLoginId());
									//paramTypes.add(0);
									params.add(promoObj.getSendCountryCode());
									paramTypes.add(0);
									params.add(promoObj.getSendCurrencyCode());
									paramTypes.add(0);
									params.add(promoObj.getRecvCountryCode());
									paramTypes.add(0);
									params.add(promoObj.getRecvCurrencyCode());
									paramTypes.add(0);
									params.add(txnStartDate1);
									paramTypes.add(0);
									params.add(txnEndDate1);
									paramTypes.add(0);
	
									try
									{
										result = repository.getRepositoryItems(query, params, paramTypes, promoObj.getSendGroupId());
									}
									catch(Throwable t)
									{
										Logger.log("Error in getting PromoBenefits count", "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
									}
									finally
									{
										params     = null;
										paramTypes = null;
										query      = null;
									}
	
									String qCount = "0";
	
									if(result != null && result.size() > 0)
									{
										qCount = (String)((String [])result.get(0))[0];
									}
									double sumTotal = 0;
									try
									{
										sumTotal = (Double.parseDouble(qCount)) + Double.parseDouble(""+promoObj.getTransactionAmount());
									}
									catch(Exception t)
									{
										Logger.log("ParseException: cannot parse int sumTotal", "PromoCode.java", "PromoCode", t, Logger.INFO,promoObj.getSendGroupId());
									}
									
									Logger.log("Transaction sumTotal: " + sumTotal  + " rgtn : " + promoObj.getRgtn(), "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
	
									if(Double.parseDouble(""+sumAmount) <= sumTotal)
									{
										eligibilityCode			= eligibilityCode + "sumAmount" + "~";
										eligibilityPromoValue	= eligibilityPromoValue  + sumAmount + "~";
										eligibilityValue		= eligibilityValue  + sumTotal + "~";
									}
									else
									{
										promoStatusCode = promoStatusCode +  "PCERR1024" + "~";
										promoStatusMsg = promoStatusMsg +  "Sum Amount Does Not Match" + "~";
										errorDataAdd.add(promoId +"~"+promoStatusCode+"~" + sumTotal + "~"+sumAmount + promoStatusMsg); 
										continue;
									}												
								}
							}
							
							//if (promoObj.getRgtn() != null && !promoObj.getRgtn().equals("") && nthTransaction != null && !nthTransaction.equals(""))
							if(!"DUMMYUSERID".equalsIgnoreCase(promoObj.getSendUserId()))
							{
								if(nthTransaction != null && !nthTransaction.equals(""))
								{
									ArrayList<Object> params		= new ArrayList<Object>();
									ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
									StringBuffer query 			= new StringBuffer();
									ArrayList result 			= new ArrayList();
									String status = "105,301,304";
									
									if("IUS".equals(promoObj.getSendGroupId()))
										status = status+",203";
									else if("ICA".equals(promoObj.getSendGroupId()))
										status = status+",208";
									else if("IUK".equals(promoObj.getSendGroupId()))
										status = status+",307";
									
									query.append(" SELECT count(a.rgtn)				");
									query.append(" FROM								");	
									query.append("		Transactions a, TransactionStatusDetails b ");
									query.append(" WHERE a.rgtn = b.rgtn				");
									query.append(" AND b.recordStatus = 'A'				");
									query.append(" AND b.statusCode NOT IN ("+status+") 	");
									query.append(" AND a.sendUserId = ?					");
									//query.append(" AND a.sendLoginId = ?				");
									query.append(" AND a.sendCountryCode = ?			");
									query.append(" AND a.sendCurrencyCode = ?			");
									query.append(" AND a.recvCountryCode = ?			");
									query.append(" AND a.recvCurrencyCode = ?			");
	
									params.add(promoObj.getSendUserId());
									paramTypes.add(0);
									//params.add(promoObj.getSendLoginId());
									//paramTypes.add(0);
									params.add(promoObj.getSendCountryCode());
									paramTypes.add(0);
									params.add(promoObj.getSendCurrencyCode());
									paramTypes.add(0);
									params.add(promoObj.getRecvCountryCode());
									paramTypes.add(0);
									params.add(promoObj.getRecvCurrencyCode());
									paramTypes.add(0);
	
									try
									{
										result = repository.getRepositoryItems(query, params, paramTypes, promoObj.getSendGroupId());
									}
									catch(Throwable t)
									{
										Logger.log("Error in getting PromoBenefits count", "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
									}
									finally
									{
										params     = null;
										paramTypes = null;
										query      = null;
									}
	
									String qCount = "0";
	
									if(result != null && result.size() > 0)
									{
										qCount = (String)((String [])result.get(0))[0];
									}
									String count = "0";
									try
									{
										count = "" + (Integer.parseInt(qCount) + 1);
									}
									catch(Exception t)
									{
										Logger.log("ParseException: cannot parse int pCount", "PromoCode.java", "PromoCode", t, Logger.INFO,promoObj.getSendGroupId());
									}
	
									Logger.log("Transaction Count: " + count  + " rgtn : " + promoObj.getRgtn(), "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
	
									if (nthTransaction.indexOf("," + count + ",") > -1)
									{
										eligibilityCode			= eligibilityCode + "nthTransaction" + "~";
										eligibilityPromoValue	= eligibilityPromoValue  + nthTransaction + "~";
										eligibilityValue		= eligibilityValue  + count + "~";
									}
									else
									{
										promoStatusCode = promoStatusCode +  "PCERR1013" + "~";
										promoStatusMsg = promoStatusMsg +  "nthTransaction Does Not Match" + "~";
										errorDataAdd.add(promoId +"~"+promoStatusCode+"~" + count + "~"+nthTransaction + promoStatusMsg); 
										continue;
									}
									/*String txnSrNo = rgutil.getSrNoFromRGTN(promoObj.getRgtn(),promoObj.getSendCountryCode());
									String rgtnCount = ""+Integer.parseInt(txnSrNo);
		
									Logger.log("Transaction Count: " +rgtnCount, "PromoCode.java", "PromoCode", null, Logger.INFO);
		
									if (nthTransaction.indexOf(","+rgtnCount+",") > -1)
									{
										eligibilityCode			= eligibilityCode + "nthTransaction" + "~";
										eligibilityPromoValue	= eligibilityPromoValue  + nthTransaction + "~";
										eligibilityValue		= eligibilityValue  + rgtnCount + "~";
									}
									else
									{
										promoStatusCode = promoStatusCode +  "PCERR1013" + "~";
										promoStatusMsg = promoStatusMsg +  "nthTransaction Does Not Match" + "~";
										errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
										continue;
									}*/					
								}
							}
							
							if(diffBetweenRegAndTxnDate != null && !diffBetweenRegAndTxnDate.equals("")	&& !diffBetweenRegAndTxnDate.equals("0") && promoStatusMsg.equals("")) 
							{
								int tempDiff = 0;
								
								if(null != promoObj.getBookingDate() && !"".equals(promoObj.getBookingDate()))
								{	
									int calDiffValue = rgUtil.calculateDaysDifference(promoObj.getRegistrationDate(), promoObj.getBookingDate(),"dd MMM yyyy",promoObj.getSendGroupId());
									
									try
									{
										tempDiff = Integer.parseInt(diffBetweenRegAndTxnDate);
									}
									catch(Exception ex)
									{
										Logger.log("ParseException: for diffBetweenRegAndTxnDate" +diffBetweenRegAndTxnDate, "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
									}
		
									//if the calculated number of days is less than or equals to  diff days then promo is applicable.
									if (calDiffValue <= tempDiff)
									{
										eligibilityCode			= eligibilityCode + "txnStartDatetxnEndDate" + "~";
										eligibilityPromoValue	= eligibilityPromoValue  + diffBetweenRegAndTxnDate + "~";
										eligibilityValue		= eligibilityValue  + calDiffValue + "~";
									}
									else
									{
										promoStatusCode = promoStatusCode +  "PCERR1014" + "~";
										promoStatusMsg = promoStatusMsg +  "diffBetweenRegAndTxnDate "+tempDiff+" calDiffValue "+calDiffValue+ " Does Not Match" + "~";
										errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
										continue;
									}
								}
								
							}
	
							if(isRecvBankNameDefine.equalsIgnoreCase("Y") && promoStatusMsg.equals("")) 
							{	
								ArrayList recvBankData = new ArrayList();
	
								recvBankData = getPromoRecvBankName(promoObj.getSendGroupId(), promoId, promoObj.getRecvBankId());					
								
								if (recvBankData != null && recvBankData.size() > 0)
								{
									String [] bankTemp	= (String [])recvBankData.get(0);
									recvBankId			= bankTemp[0];
	
									eligibilityCode			= eligibilityCode + "isRecvBankNameDefine" + "~";
									eligibilityPromoValue	= eligibilityPromoValue  + recvBankId + "~";
									eligibilityValue		= eligibilityValue  +  promoObj.getRecvBankId() + "~";
								}
								else
								{
									promoStatusCode = promoStatusCode +  "PCERR1015" + "~";
									promoStatusMsg = promoStatusMsg +  "isRecvBankNameDefine not defined " + promoObj.getRecvBankId() + "~";
									errorDataAdd.add(promoId +"~"+promoStatusCode + promoStatusMsg); 
									continue;
								}
							}
					/*	}
						else
						{
							Logger.log("Not Applicable for : " + promoObj.toString(), "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());	
						}*/
	
						if (promoStatusCode.equals("") && !eligibilityCode.equals(""))
						{							
							resultData = new String[10];
							resultData[0] = promoObj.getRgtn() == null ? "" : promoObj.getRgtn();
							resultData[1] = promoId;
							resultData[2] = promoEvent == null ? "" : promoEvent;
							resultData[3] = promoType == null ? "" : promoType;

							if(promoType.equals("LP"))	
							{
								try
								{
									if(promoValue == 0.0)
										resultData[4] = promoObj.getTransactionAmount();
									else
										resultData[4] = "" + (Float.parseFloat("" + promoObj.getTransactionAmount()) / promoValue);

									resultData[4] = ((resultData[4]).split("\\."))[0];
								}
								catch (Throwable t)
								{
									Logger.log("Error in computePromo LP for  : " + promoObj.toString(), "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
									resultData[4] = "0";
								}								
							}
							else if (flatPercFlag != null && flatPercFlag.equals("P") && false)
							{
								//logic need to be checked.
								Logger.log("Inside flatPercFlag Condition  : " + resultData[4], "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
								
								try
								{
									resultData[4] = "" + (Float.parseFloat("" + promoObj.getTransactionAmount()) * promoValue);

									resultData[4] = ((resultData[4]).split("\\."))[0];
								}
								catch (Throwable t)
								{
									Logger.log("Error in computePromo Percentage for  : " + promoObj.toString(), "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
									resultData[4] = "0";
								}
								
								Logger.log("After flatPercFlag Condition  : " + resultData[4], "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
							}
							else
								resultData[4] = "" + promoValue;

							resultData[5] = flatPercFlag == null ? "" : flatPercFlag;
							resultData[6] = eligibilityCode == null ? "" : eligibilityCode;
							resultData[7] = eligibilityPromoValue == null ? "" : eligibilityPromoValue;
							resultData[8] = eligibilityValue == null ? "" : eligibilityValue;
							//resultData[9] = "" + (promoPriority++);
	
							if(promoType.equals("SW"))			resultData[9] = "1";
							else if(promoType.equals("FW"))		resultData[9] = "2";
							else if(promoType.equals("SCW"))	resultData[9] = "3";
							else if(promoType.equals("FD"))		resultData[9] = "4";
							else if(promoType.equals("SCD"))	resultData[9] = "5";
							else if(promoType.equals("EP"))		resultData[9] = "6";
							else if(promoType.equals("ER"))		resultData[9] = "7";
							else if(promoType.equals("HS"))		resultData[9] = "8";
							else if(promoType.equals("BC"))		resultData[9] = "9";
							else if(promoType.equals("FC"))		resultData[9] = "10";
							else if(promoType.equals("SCC"))	resultData[9] = "11";
							else if(promoType.equals("GSW"))	resultData[9] = "12";
							else if(promoType.equals("GSCW"))	resultData[9] = "13";
							else if(promoType.equals("CSW"))	resultData[9] = "14";
							else if(promoType.equals("CFW"))	resultData[9] = "15";
							else if(promoType.equals("CSCW"))	resultData[9] = "16";
							else if(promoType.equals("LP"))		resultData[9] = "17";
							else if(promoType.equals("AD"))		resultData[9] = "18";
	
							promoDataAdd.add(resultData);
						}

						Logger.log("RGTN: "+ (promoObj.getRgtn() == null ? "" : promoObj.getRgtn()) +" promoStatusCode : " + promoStatusCode + " promoStatusMsg : "  + promoStatusMsg + " promoDataAdd : " + printPromoDataAdd(promoDataAdd)  + " resultData : " + resultData + " eligibilityCode : " + eligibilityCode + " eligibilityPromoValue : " + eligibilityPromoValue + " eligibilityValue : " + eligibilityValue, "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
					}
				}
				else
				{
					promoStatusCode = promoStatusCode +  "PCERR1002" + "~";
					promoStatusMsg = promoStatusMsg +  "No Sender Datails Found." + "~";
					
					Logger.log("No Sender Datails Found for : " + promoObj.toString(), "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());	
				}
			}
			else
			{
				promoStatusCode = promoStatusCode +  "PCERR1001" + "~";
				promoStatusMsg = promoStatusMsg +  "No Active Promo List Found." + "~";
				
				Logger.log("No Active Promo List Found for : " + promoObj.toString(), "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());
			}
		}
		catch(Throwable t)
		{
			Logger.log(" Error in computePromo for  : " + promoObj.toString(), "PromoCode.java", "PromoCode", t, Logger.CRITICAL,promoObj.getSendGroupId());
		}
		finally
		{
			promoId = null;
			promoCode = null;
			isSendModeCodeApplicable = null;
			sendModeCode = null;
			isProgramCodeApplicable = null;
			programCode = null;
			isReceiveModeCodeApplicable = null;
			receiveModeCode = null;
			isRoleIdApplicable = null;
			roleId = null;
			dobPromoApplicable = null;

			regStartDate = null;
			regEndDate = null;
			txnStartDate = null;
			txnEndDate = null;
			diffBetweenRegAndTxnDate = null;
			nthTransaction = null;
			marketingRef = null;

			promoEvent = null;
			promoType = null;
			flatPercFlag = null;
			
			promoResult = null;
			
			isCategoryApplicable = null;
			categoryId = null;
			isChannelIdApplicable = null;
			channelId = null;
			isPaymodeApplicable = null;
			payModeType = null;
			sumAmount = null;
		}
		
		promoObj.setPromoStatusCode(promoStatusCode);
		promoObj.setPromoMsg(promoStatusMsg);
		
		Logger.log("Final promoStatusCode : " + promoStatusCode + " promoStatusMsg : "  + promoStatusMsg + " promoDataAdd : " + printPromoDataAdd(promoDataAdd) + " eligibilityCode : " + eligibilityCode + " eligibilityPromoValue : " + eligibilityPromoValue + " eligibilityValue : " + eligibilityValue, "PromoCode.java", "PromoCode", null, Logger.INFO,promoObj.getSendGroupId());

		try 
		{
			promoObj.setPromoResult(promoDataAdd);
			promoObj.setErrorData(errorDataAdd);
		} 
		catch (Exception e) 
		{
			Logger.log("Error in computePromo setPromoResult : " + printPromoDataAdd(promoDataAdd), "PromoCode.java", "PromoCode", e, Logger.CRITICAL,promoObj.getSendGroupId());
		}
		finally
		{
			promoDataAdd = null;
			errorDataAdd = null;
			eligibilityCode = null;
			eligibilityPromoValue = null;
			eligibilityValue = null;
		}

		return promoObj;

	}
	
	public ArrayList getPromoMasterDetails(String promoCode,String groupId)
	{
		promoCode = promoCode == null ? "" : promoCode;
		ArrayList result				= new ArrayList();
		StringBuffer query				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" 	SELECT					"); 
		query.append(" 		a.promoId,			");// 0  
		query.append(" 		a.promoName,			");// 1  
		query.append(" 		a.promoCode,			");// 2  
		query.append(" 		a.promoDesc,			");// 3  
		query.append(" 		a.comments,			");// 4  
		query.append(" 		a.sendCountryCode,	");// 5  
		query.append(" 		a.sendCurrencyCode,	");// 6  
		query.append(" 		a.recvCountryCode,	");// 7  
		query.append(" 		a.recvCurrencyCode,	");// 8  
		query.append(" 		a.promoEvent,			");// 9  
		query.append(" 		a.startDate,			");// 10 
		query.append(" 		a.endDate,			");// 11 
		query.append(" 		a.isRangeDefine,		");// 12 
		query.append(" 		a.isPromoBeneDefine,	");// 13 
		query.append(" 		a.isRecvBankNameDefine,");// 14 
		query.append(" 		a.isActive,			");// 15 
		query.append(" 		a.createdBy,		");// 16 
		query.append(" 		a.createdDate,		");// 17 
		query.append(" 		a.updatedBy,		");// 18 
		query.append(" 		a.updatedDate,		");// 19 
		query.append(" 		c.flatPercFlag		");// 20 
		query.append(" 	FROM					");  
		query.append(" 		PromoMaster a,		"); 
		query.append(" 		GroupPromo b,		"); 
		query.append(" 		PromoDetails c		"); 
		
		query.append(" 	WHERE					"); 
		query.append(" 	a.promoId=b.promoId		"); 
		query.append("	AND a.promoId=c.promoId	"); 
		query.append(" 	AND a.isActive = 'Y'	"); 
		query.append(" 	AND b.isActive = 'Y'	"); 
		query.append(" 	AND	a.promoCode = ?		"); 
		query.append(" 	AND b.groupId=?			"); 

		params.add(promoCode);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		

		try
		{
			//Logger.log("getPromoMasterDetails"+query, "PromoCode.java", "PromoCode", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in select getPromoMasterDetails", "PromoCode.java", "PromoCode", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getPromoResult(ArrayList promoData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT								");			  
			selectQry.append("	 a.rgtn,							");//0		   
			selectQry.append("	 a.promoId,							");//1	   
			selectQry.append("	 b.sendloginid,						");//2   
			selectQry.append("	 b.senduserId,						");//3
			selectQry.append("	 b.sendAmount,						");//4	   
			selectQry.append("	 b.bookingDate,						");//5	
			selectQry.append("	 b.sendcountrycode,					");//6
			selectQry.append("	 c.registrationdate,				");//7	
			selectQry.append("	 c.firstName						");//8
			selectQry.append(" FROM									");	    
			selectQry.append("	 promobenefits a,					");			
			selectQry.append("	 Transactions b,					");
			selectQry.append("	 Sender c							");
			selectQry.append(" WHERE								");		
			selectQry.append("	 a.rgtn= b.rgtn						");
			selectQry.append("	 AND b.senduserId = c.userId		");
			selectQry.append("	 AND b.sendGroupId =  '"+(String)promoData.get(1)+"'	");							
			selectQry.append("	 AND a.promoid in ("+(String)promoData.get(0)+")		");							
			//selectQry.append("	 AND b.sendloginid not like 'RG_%'	");
			selectQry.append("	 AND a.isactive in ( 'Y','P','R')	");

			if(!((String)promoData.get(2)).equals("") && ((String)promoData.get(2)).equals("Equal INR - May15"))
			{
				selectQry.append("	 AND b.bookingDate < '2015-05-14'	");
			}
			else if( !((String)promoData.get(2)).equals("") && ((String)promoData.get(2)).equals("Equal INR Extended - May15"))
			{
				selectQry.append("	 AND b.bookingDate >= '2015-05-14'	");
			}
			selectQry.append(" ORDER BY b.bookingDate				");	
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)promoData.get(1));
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPromoResult() execute query", "PromoCode.java", "PromoCode", t, Logger.CRITICAL,(String)promoData.get(1));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoResult() ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL,(String)promoData.get(1));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public ArrayList getPromoResultReport(ArrayList promoData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT								");			  
			selectQry.append("	 a.rgtn,							");//0		   
			selectQry.append("	 a.promoId,							");//1	   
			selectQry.append("	 b.sendloginid,						");//2   
			selectQry.append("	 b.senduserId,						");//3
			selectQry.append("	 b.sendAmount,						");//4	   
			selectQry.append("	 b.bookingDate,						");//5	
			selectQry.append("	 b.sendcountrycode,					");//6
			selectQry.append("	 c.registrationdate,				");//7	
			selectQry.append("	 c.firstName,						");//8
			selectQry.append("	 d.statusCode,						");//9
			selectQry.append("	 a.promoType,						");//10
			selectQry.append("	 a.value,							");//11
			selectQry.append("	 e.promoName						");//12
			selectQry.append(" FROM									");	    
			selectQry.append("	 promobenefits a,					");
			selectQry.append("	 Transactions b,					");
			selectQry.append("	 Sender c,							");
			selectQry.append("	 TransactionStatusDetails d,		");
			selectQry.append("	 PromoMaster e						");
			selectQry.append(" WHERE								");		
			selectQry.append("	 a.rgtn= b.rgtn						");
			selectQry.append("	 AND b.rgtn= d.rgtn					");
			selectQry.append("	 AND a.promoid = e.promoid			");
			selectQry.append("	 AND d.recordStatus='A'				");
			selectQry.append("	 AND b.sendUserid = c.userId		");
			selectQry.append("	 AND b.sendGroupId =  '"+(String)promoData.get(1)+"'	");							
			selectQry.append("	 AND a.promoid in ("+(String)promoData.get(0)+")		");							
			//selectQry.append("	 AND b.sendloginid not like 'RG_%'	");
			selectQry.append("	 AND a.isactive in ( 'Y','P','R')	");

			if(!((String)promoData.get(2)).equals("") && ((String)promoData.get(2)).equals("Equal INR - May15"))
			{
				selectQry.append("	 AND b.bookingDate < '2015-05-14'	");
			}
			else if( !((String)promoData.get(2)).equals("") && ((String)promoData.get(2)).equals("Equal INR Extended - May15"))
			{
				selectQry.append("	 AND b.bookingDate >= '2015-05-14'	");
			}
			selectQry.append(" ORDER BY b.bookingDate				");	
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)promoData.get(1));
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPromoResultReport() execute query", "PromoCode.java", "PromoCode", t, Logger.CRITICAL,(String)promoData.get(1));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoResultReport() ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoData.get(1));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public ArrayList getPromoDetails(String promoId,String groupId)
	{
		promoId = promoId 				== null ? "" : promoId;
		ArrayList result   				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" 	SELECT								");
		query.append(" 		promoType,						");// 0 
		query.append(" 		value   ,						");// 1 
		query.append(" 		flatPercFlag,					");// 2 
		query.append(" 		sendModeCode,					");// 3 
		query.append(" 		isSendModeCodeApplicable,		");// 4 
		query.append(" 		programCode,					");// 5 
		query.append(" 		isProgramCodeApplicable,		");// 6 
		query.append(" 		receiveModeCode,				");// 7 
		query.append(" 		isReceiveModeCodeApplicable,	");// 8 
		query.append(" 		roleId,							");// 9 
		query.append(" 		isRoleIdApplicable,				");// 10
		query.append(" 		dobPromoApplicable,				");// 11
		query.append(" 		regStartDate,					");// 12
		query.append(" 		regEndDate,						");// 13
		query.append(" 		txnStartDate,					");// 14
		query.append(" 		txnEndDate,						");// 15
		query.append(" 		diffBetweenRegAndTxnDate,		");// 16
		query.append(" 		nthTransaction,					");// 17
		query.append(" 		marketingRef,					");// 18
		query.append(" 		inventoryLimit,					");// 19
		query.append(" 		inventoryCount,					");// 20
		query.append(" 		regValidityDays,				");// 21
		query.append(" 		txnValidityDays					");// 22
		query.append(" 	FROM								");
		query.append(" 		PromoDetails 					");
		query.append(" 	WHERE								");
		query.append(" 		promoId = ?						");
		
		params.add(promoId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getCountryCurrencyList"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoDetails", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}

		return result;
	}
	
	public ArrayList getApplicablePromo(double availableCredit,String promo,String sendCountryCode,String sendCurrencyCode,String recvCountryCode,String recvCurrencyCode,String groupId)
	{
		ArrayList result   				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" 	SELECT								");
		query.append(" 		a.promoId,						");// 0 
		query.append(" 		a.promoCode,						");// 1 
		query.append(" 		a.promoDesc,						");// 2 
		query.append(" 		a.comments						");// 3 
		
		query.append(" 	FROM								");
		query.append(" 		PromoMaster a, 					");
		query.append(" 		PromoDetails b, 				");
		query.append(" 		GroupPromo c 					");
		query.append(" 	WHERE								");
		query.append(" 		a.promoId = b.promoId			");
		query.append(" 		AND a.promoId = c.promoId		");
		query.append(" 		AND a.promoCode like ?			");
		query.append(" 		AND value <= ?					");
		query.append(" 		AND a.sendCountryCode   = ?		");
		query.append(" 		AND a.sendCurrencyCode  = ?		");
		query.append(" 		AND a.recvCountryCode   = ?		");
		query.append(" 		AND a.recvCurrencyCode  = ?		");
		
		query.append(" 		AND a.isActive = 'Y'			");
		query.append(" 		AND c.isActive = 'Y'			");
		
		params.add(promo + "-"+ sendCountryCode + "-" + sendCurrencyCode + "-" + recvCountryCode + "-" + recvCurrencyCode + "-%");		
		paramTypes.add(0);
		params.add(availableCredit);
		paramTypes.add(4);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);

		try
		{
			Logger.log("getApplicablePromo"+query + "\nparams>>"+params, "PromoCode.java", "PromoCode", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getApplicablePromo", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}

		return result;
	}

	
	public ArrayList createPromoBenefits(ArrayList promoData)
	{    
		StringBuffer insQry								= new StringBuffer();		
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		ArrayList<Object> insertQuery					= new ArrayList<Object>();
		String currentdatetime = SQLRepository.getCurrentDatetime((String)promoData.get(10));
		
		insQry.append(" INSERT INTO PromoBenefits (	");
		insQry.append(" rgtn,						");			
		insQry.append(" promoId,					");		
		insQry.append(" promoEvent,					");		
		insQry.append(" promoType,					");		
		insQry.append(" value,						");			
		insQry.append(" flatPercFlag,				");		
		insQry.append(" eligibilityCode,			");		
		insQry.append(" eligibilityPromoValue,		");	
		insQry.append(" eligibilityValue,			");	
		insQry.append(" promoPriority,				");		
		insQry.append(" createdDate,				");
		insQry.append(" isActive) VALUES (			");
		insQry.append(" ? ,							");
		insQry.append(" ? ,							");
		insQry.append(" ? ,							");
		insQry.append(" ? ,							");
		insQry.append(" ? ,							");
		insQry.append(" ? ,							");
		insQry.append(" ? ,							");
		insQry.append(" ? ,							");
		insQry.append(" ? ,							");
		insQry.append(" ? ,							");
		insQry.append(" " + currentdatetime + ",					");
		insQry.append(" 'Y')						");
		
		params.add((String)promoData.get(0));//rgtn
		paramTypes.add(0);
		params.add((String)promoData.get(1));//promoId
		paramTypes.add(0);
		params.add((String)promoData.get(2));//promoEvent
		paramTypes.add(0);
		params.add((String)promoData.get(3));//promoType
		paramTypes.add(0);
		params.add((String)promoData.get(4));//value
		paramTypes.add(0);
		params.add((String)promoData.get(5));//flatPercFlag
		paramTypes.add(0);
		params.add((String)promoData.get(6));//eligibilityCode
		paramTypes.add(0);
		params.add((String)promoData.get(7));//eligibilityPromoValue
		paramTypes.add(0);
		params.add((String)promoData.get(8));//eligibilityValue
		paramTypes.add(0);
		params.add((String)promoData.get(9));//promoPriority
		paramTypes.add(0);
		
		insertQuery.add(insQry);
		insertQuery.add(params);
		insertQuery.add(paramTypes);

		params     = null;
		paramTypes = null;
		insQry     = null;
		
		return insertQuery;
	}
	
	public HashMap getPromoBenefitsData(String rgtnList, String groupId)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		HashMap promo					= new HashMap();
		String prevRgtn					= "";
		
		if(rgtnList!=null && !rgtnList.equals(""))
		{
			String [] rgtnListArr = rgtnList.split(",");

			query.append(" SELECT									");
			query.append("		a.rgtn,								");//0
			query.append("		a.promoId,							");//1
			query.append("		a.promoEvent,						");//2
			query.append("		a.promoType,						");//3
			query.append("		a.value,							");//4
			query.append("		a.flatPercFlag,						");//5
			query.append("		a.promoPriority,					");//6
			query.append("		b.promoCode,						");//7
			query.append("		b.promoName							");//8
			query.append(" FROM										");
			query.append("		PromoBenefits a, PromoMaster b		");
			query.append(" WHERE									");
			query.append("		a.promoId = b. promoId AND			");
			query.append("		a.isActive in ('Y','P','R')		 	");
						
			if(rgtnListArr.length > 0)
			{
				query.append(" AND ( rgtn IN	( ");

				for(int count = 0 ; count < rgtnListArr.length ; count++)
				{
					if(count == (rgtnListArr.length-1))	
						query.append("? )	");
					else if((count+1) % 999 == 0)
						query.append("? ) OR	rgtn	IN ( ");
					else
						query.append("?, ");
			
					params.add(rgtnListArr[count]);
					paramTypes.add(0);
				}
				
				query.append("  	)								");
			}
			
			query.append(" ORDER BY rgtn, promoPriority	");
			
			try
			{
				result = repository.getRepositoryItems(query,params, paramTypes, groupId);
				
				ArrayList promos = new ArrayList();

				if(result != null && result.size() > 0)
				{
					for(int x=0; x < result.size(); x++)
					{	
						String [] temp	= (String [])result.get(x);			
						
						if(!prevRgtn.equals(temp[0]))
						{
							if(!prevRgtn.equals(""))
							{
								promo.put(prevRgtn,promos);
								promos = new ArrayList();																		
							}
							prevRgtn = temp[0];
							promos.add(temp);
						}
						else
						{
							promos.add(temp);
						}
					}					
					promo.put(prevRgtn,promos);
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getPromoBenefitsData", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}
		}
		return promo;
	}

	public ArrayList getPromoDetailsWithPromoCode(String promoCode,String groupId)
	{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append("	SELECT							 ");   

		if("SQL".equals(SQLRepository.getDatabaseType(groupId)))
		query.append("		TOP 1				 	 ");   	
		
		query.append("		a.promoId,             		 "); 
		query.append("		a.promoCode,           		 "); 
		query.append("		a.promodesc,           		 "); 
		query.append("		a.comments	     			 "); 
		query.append("	FROM PromoMaster a,            	 ");
		query.append("		 GroupPromo b            	 ");
		query.append(" WHERE a.promoId = b.promoId		 ");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  AND rownum = '1'  			 ");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append(" LIMIT 1 ");		 
		query.append(" AND a.promoCode = ?				 ");
		query.append(" AND b.groupId = ?			 	 ");
		query.append(" AND a.isActive = 'Y'			 	 ");
		query.append(" AND b.isActive = 'Y'			 	 ");
		query.append("	UNION    ALL                   	 "); 
		query.append("	SELECT											"); 
		query.append("		a.promoId,									"); 
		query.append("		a.promoCode,								"); 
		query.append("		a.promodesc,								"); 
		query.append("		b.comments									"); 
		query.append("	FROM PromoMarketingRefCodes a 					");
		query.append("		JOIN PromoMaster b ON a.promoId = b.promoId	");
		query.append(" WHERE a.promoCode = ?							");
		query.append(" AND groupId = ?				 	 ");
		query.append(" AND a.isActive = 'Y'			 	 ");
		query.append(" AND b.isActive = 'Y'			 	 ");

		params.add(promoCode);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(promoCode);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoDetailsWithPromoCode", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}
	
	private ArrayList getPromoMarketingRefCodes(String groupId, String promoId, String promoCode)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try
		{
			selectQry.append(" SELECT                   ");
			selectQry.append("		groupId,	  		");//0
			selectQry.append("		promoId,	  		");//1
			selectQry.append("		promoCode,	       	");//2
			selectQry.append("		nTimes		       	");//3
			selectQry.append("	FROM 				    ");
			selectQry.append("	    PromoMarketingRefCodes   ");
			selectQry.append("	WHERE                   ");
			selectQry.append("		groupId = ?      	");
			selectQry.append("	AND promoId = ?         ");
			selectQry.append("	AND promoCode =  ?	    ");
			selectQry.append("	AND " + currentdatetime + " between dateFrom and dateTo   ");

			params.add(groupId);
			paramTypes.add(0);
			params.add(promoId);
			paramTypes.add(0);
			params.add(promoCode);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPromoMarketingRefCodes() execute query", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoMarketingRefCodes() ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	
	public ArrayList getPromoBenefitsDetails(String groupId,String dateFrom,String dateTo,String loginId,String rgtn,String statusRecord, String statusCode,String promoType,String promoId )	
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		loginId=loginId.trim();
		rgtn=rgtn.trim();

		query.append("	SELECT																	");                    
		query.append("		a.rgtn,                                                             ");//0                  
		query.append("		a.promoId,                                                          ");//1                  
		query.append("		c.promoCode,                                                        ");//2                  
		query.append("		c.promoName,                                                        ");//3                  
		query.append("		c.promoDesc,                                                        ");//4                  
		query.append("		a.promoEvent,                                                       ");//5                  
		query.append("		a.promoType,                                                        ");//6                  
		query.append("		b.sendLoginId,                                                      ");//7                  
		query.append("		a.value,                                                            ");//8                  
		query.append("		a.flatPercFlag,                                                     ");//9                  
		query.append("		a.eligibilityCode,                                                  ");//10                  
		query.append("		a.eligibilityPromoValue,                                            ");//11                 
		query.append("		a.eligibilityValue,                                                 ");//12                 
		query.append("		a.promoPriority,                                                    ");//13
		query.append("		a.createdDate,														");//14   
		query.append("		a.isActive,															");//15
		query.append("		a.updatedDate,														");//16
		query.append("		d.statusCode,														");//17
		query.append("		e.description,														");//18
		query.append("		a.updatedBy,														");//19
		query.append("		b.recvAccHolderName,												");//20
		query.append("		b.recvAccNumber,													");//21
		query.append("		b.recvAccType,														");//22
		query.append("		b.recvMicr,															");//23
		query.append("		b.recvBankName,														");//24
		query.append("		b.recvBankBranch,													");//25
		query.append("		b.txnRefNo,															");//26
		query.append("		b.sendCurrencyCode,													");//27
		query.append("		b.sendAmount														");//28
		query.append(" FROM					                                                    "); 
		query.append("		PromoBenefits a,                                                    "); 	
		query.append("		Transactions b,	                                                    "); 	
		query.append("		PromoMaster c,	                                                    ");
		query.append("		TransactionStatusDetails d,                                         ");
		query.append("		Status e		                                                    ");
		query.append(" WHERE                                                                    ");                     
		query.append("	    a.rgtn = b.rgtn                                                     ");                     
		query.append("	    AND a.rgtn = d.rgtn													");
		query.append("	    AND d.statusCode = e.statusCode                                     ");                     
		query.append("	    AND a.promoId = c.promoId                                           ");                     
		query.append("		AND a.createdDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)	",groupId) + "	"); 
		query.append("		AND " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)	",groupId) + "							"); 
		query.append("		AND b.sendGroupId = ?												");
		query.append("		AND d.recordStatus = 'A'											"); 
	
		params.add(dateFrom);
		paramTypes.add(0);

		params.add(dateTo);
		paramTypes.add(0);

		params.add(groupId);
		paramTypes.add(0);

		if(!loginId.equals(""))
		{
			query.append("		AND b.sendLoginId = ?												"); 
			params.add(loginId);
			paramTypes.add(0);
		}

		if(!rgtn.equals(""))
		{
			query.append("		AND a.rgtn = ?														"); 
			params.add(rgtn);
			paramTypes.add(0);
		}

		if(!statusRecord.equals(""))
		{
			query.append("		AND a.isActive = ?												"); 
			params.add(statusRecord);
			paramTypes.add(0);
		}

		if(!statusCode.equals(""))
		{
			query.append("		AND e.statusCode = ?											"); 
			params.add(statusCode);
			paramTypes.add(0);
		}
		if(!promoType.equals(""))
		{
			query.append("		AND a.promoType = ?											"); 
			params.add(promoType);
			paramTypes.add(0);
		}
		
		if(!promoId.equals(""))
		{
			query.append("		AND c.promoId = ?											"); 
			params.add(promoId);
			paramTypes.add(0);
		}	

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoBenefitsDetails", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}
	
	public int promoIsActiveStatusUpdate(ArrayList transferFileInfo)
	{     
		ArrayList queries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int updateResult		        = -1;
		String groupId = "";
		if(transferFileInfo.size() > 0)
		{
			int index = transferFileInfo.size()-1;
			groupId = (String)transferFileInfo.get(index);
		}
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		for(int i=0;i<transferFileInfo.size()-1;i=i+4)
		{
			try
			{				
				updQry		= new StringBuffer();
		
				updQry.append(" UPDATE PromoBenefits SET			");
				updQry.append("			isActive	  = ?,			");
				updQry.append("			updatedBy	  = ?,			");
				updQry.append("			updatedDate	  = " + currentdatetime + "	");
				updQry.append(" WHERE	rgtn          = ?			");
				updQry.append(" AND 	promoId		  = ?			");
	
				queries.add(updQry.toString());
	
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
	
				params.add(((String)transferFileInfo.get(i)));
				paramTypes.add(0);
				params.add((String)transferFileInfo.get(i+1));
				paramTypes.add(0);
				params.add(((String)transferFileInfo.get(i+2)));
				paramTypes.add(0);
				params.add(((String)transferFileInfo.get(i+3)));
				paramTypes.add(0);
	
				paramsList.add(params);
				paramTypesList.add(paramTypes);	
			}
			catch(Throwable t)
			{
				Logger.log("Error in promoIsActiveStatusUpdate", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}			
		}

		try 
		{
			updateResult = repository.executeBatch(queries, paramsList, paramTypesList, groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in promoIsActiveStatusUpdate", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			paramsList     = null;
			paramTypesList = null;
			updQry     	= null;
		}
		
		return updateResult;
	}

	public int insertRecordPromoMarketingRefCodes(ArrayList recordList)
	{  
		ArrayList queries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)recordList.get(0));
		
		try
		{
			for(int x=0; x<recordList.size()-4; x=x+5)
			{
				insQry		= new StringBuffer();
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" INSERT INTO PromoMarketingRefCodes				  ");
				insQry.append(" (groupId, promoId, promoCode,					  ");
				insQry.append(" promoDesc, comments, isActive, createdDate, dateFrom, dateTo, nTimes)		  ");
				insQry.append(" VALUES	(										  ");
				insQry.append("		      ?, ?, ?, ?, ?, ?, " + currentdatetime + ", ?, ?, ?)	  ");

				queries.add(insQry.toString());
			
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)recordList.get(0));
				paramTypes.add(0);
				params.add((String)recordList.get(1));
				paramTypes.add(0);
				params.add((String)recordList.get(x+4));
				paramTypes.add(0);
				params.add((String)recordList.get(x+5));
				paramTypes.add(0);
				params.add((String)recordList.get(x+6));
				paramTypes.add(0);
				params.add((String)recordList.get(x+7));
				paramTypes.add(0);
				params.add((String)recordList.get(2));
				paramTypes.add(0);
				params.add((String)recordList.get(3));
				paramTypes.add(0);
				params.add((String)recordList.get(x+8));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);	
			}
			try 
			{
				insertResult = repository.executeBatch(queries, paramsList, paramTypesList,(String)recordList.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertRecordPromoMarketingRefCodes inner catch", "promoCode.java", "promoCode", t, Logger.CRITICAL,(String)recordList.get(0));
			}
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("Error in insertRecordPromoMarketingRefCodes outer catch", "promoCode.java", "promoCode", t, Logger.CRITICAL, (String)recordList.get(0));
		}
		finally
		{
			insQry         = null;
			queries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getDetailsPromoMarketingRefCodes(String promoId, String promoCode, String groupId){

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						 ");
		query.append("		groupId, promoCode		 ");
		query.append(" FROM							 ");
		query.append("		PromoMarketingRefCodes	 ");
		query.append(" WHERE						 ");
		query.append("		promoId = ?				 ");
		query.append(" AND	promoCode = ?		     ");

		params.add(promoId);
		paramTypes.add(0);
		params.add(promoCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDetailsPromoMarketingRefCodes", "promoCode.java", "promoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getPromoDetailsOfPromoCode(String enteredPromoCode, String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{		
			selectQry.append(" SELECT					");
			selectQry.append("  	promoId,			");
			selectQry.append("  	promoName,			");
			selectQry.append("  	promoCode,			");
			selectQry.append("  	promoDesc,			");
			selectQry.append("  	comments,			");
			selectQry.append("  	sendCountryCode,	");
			selectQry.append("  	sendCurrencyCode,	");
			selectQry.append("  	recvCountryCode,	");
			selectQry.append("  	recvCurrencyCode,	");
			selectQry.append("  	promoEvent,			");
			selectQry.append("  	startDate,			");
			selectQry.append("  	endDate,			");
			selectQry.append("  	isRangeDefine,		");
			selectQry.append("  	isPromoBeneDefine,	");
			selectQry.append("  	isRecvBankNameDefine,");
			selectQry.append("  	isActive,			");
			selectQry.append("  	createdBy,			");
			selectQry.append("  	createdDate,		");
			selectQry.append("  	updatedBy,			");
			selectQry.append("  	updatedDate,		");
			selectQry.append("  	isPromoMktRefDefine	");
			selectQry.append(" FROM						");
			selectQry.append("  	PromoMaster			");
			selectQry.append(" WHERE					");
			selectQry.append("  	promoCode = ?		");
			selectQry.append(" UNION		  			");
			selectQry.append(" (SELECT					");
			selectQry.append("  	promoId,'',			");
			selectQry.append("  	promoCode,			");
			selectQry.append("  	promoDesc,			");
			selectQry.append("  	comments,			");
			selectQry.append("  	'','','','','',		");
			selectQry.append("  	null,null,'','','',	");
			selectQry.append("  	isActive,'',		");
			selectQry.append("  	createdDate,		");
			selectQry.append("  	'',null,''			");	
			selectQry.append(" FROM						");
			selectQry.append("  PromoMarketingRefCodes	");
			selectQry.append(" WHERE					");
			selectQry.append("  	promoCode = ?)		");
			
			params.add(enteredPromoCode.toUpperCase()); 
			paramTypes.add(0);

			params.add(enteredPromoCode.toUpperCase()); 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getPromoDetailsOfPromoCode", "promoCode.java", "promoCode", t, Logger.CRITICAL, groupId);				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoDetailsOfPromoCode", "promoCode.java", "promoCode", t, Logger.CRITICAL, groupId);			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}

	public ArrayList getPromoLeads(String groupId, String promoId, String emailId, String dateFrom, String dateTo)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT								");  
			selectQry.append("		groupId,						");//0   
			selectQry.append("		promoId,						");//1   
			selectQry.append("		emailId							");//2   
			selectQry.append("	FROM PromoLeads						");//3   
			selectQry.append("	WHERE								");
			selectQry.append("		groupId = ?						");
			selectQry.append("	AND promoId = ?						");
			selectQry.append("	AND emailId =  ?					");
			selectQry.append("	AND DATEDIFF(day, dateTo, ?) <= 0	");
			selectQry.append("	AND DATEDIFF(day, dateFrom, ?) >= 0	");

			params.add(groupId);
			paramTypes.add(0);
			params.add(promoId);
			paramTypes.add(0);
			params.add(emailId);
			paramTypes.add(0);
			params.add(dateFrom);
			paramTypes.add(0);
			params.add(dateTo);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPromoLeads() inner catch", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoLeads() outer catch", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	
	public int insertRecordPromoBeneficiary(ArrayList recordList)
	{  
		ArrayList queries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)recordList.get(0));
		
		try
		{
			for(int x=0; x<recordList.size()-3; x=x+6)
			{
				insQry		= new StringBuffer();
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" INSERT INTO PromoBeneficiary (	");
				insQry.append("			groupId,				");
				insQry.append("			promoId,				");
				insQry.append("			userId,					");
				insQry.append("			dateFrom,				");
				insQry.append("			dateTo,					");
				insQry.append("			nTimes,					");
				insQry.append(" 		promoDesc,				");
				insQry.append("			comments,				");
				insQry.append(" 		isActive,				");
				insQry.append(" 		createdDate)			");
				insQry.append(" VALUES 							");
				insQry.append("	( ?, ?, ?, ?, ?, ?, ?, ?, ?, " + currentdatetime + ")	");

				queries.add(insQry.toString());
			
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)recordList.get(0));
				paramTypes.add(0);
				params.add((String)recordList.get(x+3));
				paramTypes.add(0);
				params.add((String)recordList.get(x+4));
				paramTypes.add(0);
				params.add((String)recordList.get(1));
				paramTypes.add(0);
				params.add((String)recordList.get(2));
				paramTypes.add(0);
				params.add((String)recordList.get(x+5));//nTimes
				paramTypes.add(0);
				params.add((String)recordList.get(x+6));//Description
				paramTypes.add(0);
				params.add((String)recordList.get(x+7));//Comments
				paramTypes.add(0);
				params.add((String)recordList.get(x+8));//isActive
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);	
			}
			try 
			{
				insertResult = repository.executeBatch(queries, paramsList, paramTypesList,(String)recordList.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertRecordPromoBeneficiary inner catch", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)recordList.get(0));
			}
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("Error in insertRecordPromoBeneficiary outer catch", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)recordList.get(0));
		}
		finally
		{
			insQry         = null;
			queries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getPromoMasterList(String isPromoBeneDefine, String isPromoMktRefDefine, String isRangeDefine, String isRecvBankNameDefine, String isCountryDefine,String isLeadsDefine, String groupId)
	{
		isPromoBeneDefine		= isPromoBeneDefine == null ? "" : isPromoBeneDefine;
		isPromoMktRefDefine		= isPromoMktRefDefine == null ? "" : isPromoMktRefDefine;
		isRangeDefine			= isRangeDefine == null ? "" : isRangeDefine;
		isRecvBankNameDefine	= isRecvBankNameDefine == null ? "" : isRecvBankNameDefine;
		isCountryDefine			= isCountryDefine == null ? "" : isCountryDefine;
		isLeadsDefine			= isLeadsDefine == null ? "" : isLeadsDefine;	

		ArrayList result				= new ArrayList();
		StringBuffer query				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT								"); 
		query.append("		a.promoId,					");// 0  
		query.append("		a.promoName,				");// 1  
		query.append("		a.promoCode,				");// 2  
		query.append("		a.promoDesc,				");// 3  
		query.append("		a.comments,					");// 4  
		query.append("		a.sendCountryCode,			");// 5  
		query.append("		a.sendCurrencyCode,			");// 6  
		query.append("		a.recvCountryCode,			");// 7  
		query.append("		a.recvCurrencyCode,			");// 8  
		query.append("		a.promoEvent,				");// 9  
		query.append("		a.startDate,				");// 10 
		query.append("		a.endDate,					");// 11 
		query.append("		a.isRangeDefine,			");// 12 
		query.append("		a.isPromoBeneDefine,		");// 13 
		query.append("		a.isRecvBankNameDefine,		");// 14 
		query.append("		a.isActive,					");// 15 
		query.append("		a.createdBy,				");// 16 
		query.append("		a.createdDate,				");// 17 
		query.append("		a.updatedBy,				");// 18 
		query.append("		a.updatedDate,				");// 19 
		query.append("		a.isPromoMktRefDefine,		");// 20 
		query.append("		a.isCountryDefine,			");// 21 
		query.append("		a.isLeadsDefine				");// 22
		query.append(" FROM								");  
		query.append("	    PromoMaster a,GroupPromo b	"); 
		query.append(" WHERE							"); 
		query.append(" 		a.promoId = b.promoId		"); 
		query.append(" AND	a.isActive = 'Y'			"); 
		query.append(" AND	b.groupId  = ?				"); 
		
		params.add(groupId);
		paramTypes.add(0);
	
		if(!isPromoBeneDefine.equals(""))
		{
			query.append(" 	AND a.isPromoBeneDefine = ?	"); 
			params.add(isPromoBeneDefine);
			paramTypes.add(0);
		}
		if(!isPromoMktRefDefine.equals(""))
		{
			query.append(" 	AND a.isPromoMktRefDefine = ?	"); 
			params.add(isPromoMktRefDefine);
			paramTypes.add(0);
		}
		if(!isRangeDefine.equals(""))
		{
			query.append(" 	AND a.isRangeDefine = ?	"); 
			params.add(isRangeDefine);
			paramTypes.add(0);
		}
		if(!isRecvBankNameDefine.equals(""))
		{
			query.append(" 	AND a.isRecvBankNameDefine = ?	"); 
			params.add(isRecvBankNameDefine);
			paramTypes.add(0);
		}
		if(!isCountryDefine.equals(""))
		{
			query.append(" 	AND a.isCountryDefine = ?	"); 
			params.add(isCountryDefine);
			paramTypes.add(0);
		}
		if(!isLeadsDefine.equals(""))
		{
			query.append(" 	AND a.isLeadsDefine = ?	"); 
			params.add(isLeadsDefine);
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getPromoMasterList"+query, "PromoMasterList.java", "PromoMasterList", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in select getPromoMasterList", "promoCode.java", "promoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int addPromoBenefitDetails(ArrayList promoBenefit)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int dataArrayStart							 = 1;
		int insertResult		                     = -1;		
		
		String groupId = "";
		if(promoBenefit.size() > 0)
		{
			int index = promoBenefit.size() - 1;
			groupId = (String)promoBenefit.get(index);
		}
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			for(int x=dataArrayStart; x < promoBenefit.size()-1; x = x+11)
			{
				insQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" INSERT INTO PromoBenefits(	");
				insQry.append("	 rgtn,						"); //0
				insQry.append("	 promoId,					"); //1
				insQry.append("	 promoEvent,				"); //2
				insQry.append("	 promoType,					"); //3 
				insQry.append("	 value,						"); //4 
				insQry.append("	 flatPercFlag,				"); //5 
				insQry.append("	 eligibilityCode,			");	//6
				insQry.append("	 eligibilityPromoValue,		");	//7
				insQry.append("	 eligibilityValue,			");	//8
				insQry.append("	 promoPriority,				");	//9
				insQry.append("	 createdDate,				");	//10
				insQry.append("	 isActive,					");	//11
				insQry.append("	 updatedBy,					");	//12
				insQry.append("	 updatedDate )	VALUES (	");	//13
				insQry.append("	 ?,?,?,?,?,?,?,?,?,?," + currentdatetime + ",'Y',?," + currentdatetime + "  )		");
																												    
				params.add((String)promoBenefit.get(x));//rgtn
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+1)); //promoId
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+2));//promoEvent
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+3));//promoType
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+4));//value
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+5));//flatPercFlag
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+6));//eligibilityCode
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+7));//eligibilityPromoValue
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+8));//eligibilityValue
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+9));//promoPriority
				paramTypes.add(0);
				params.add((String)promoBenefit.get(x+10));//updatedBy
				paramTypes.add(0);
				
				quries.add(insQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
				
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addPromoBenefitDetails", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addPromoBenefitDetails", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		}
		finally
		{
			insQry     = null;
			params     = null;
			paramTypes = null;	
		}

		return insertResult;
	}
	
	public ArrayList getPromoBeneficiaryDetails(String groupId, String promoId, String userId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT                   ");  
			selectQry.append("		groupId,	  		");//0   
			selectQry.append("		promoId,	  		");//1   
			selectQry.append("		userId,	          	");//2   
			selectQry.append("		dateFrom,          	");//3   
			selectQry.append("		dateTo	          	");//4   
			selectQry.append("	FROM PromoBeneficiary   ");   
			selectQry.append("	WHERE                   ");
			selectQry.append("		groupId = ?      	");
			selectQry.append("	AND promoId = ?         ");
			selectQry.append("	AND userId =  ?	        ");
			selectQry.append("	ORDER BY dateTo desc    ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(promoId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPromoBeneficiaryDetails() execute query", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoBeneficiaryDetails() ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}

	public ArrayList getPromoDetailsByPromoName(ArrayList lpPromoData)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append("	 SELECT									 ");   
		query.append("		a.promoId,							 ");//0   
		query.append("		a.promoName,						 ");//1   
		query.append("		a.promoCode,						 ");//2   
		query.append("		a.promoDesc,						 ");//3   
		query.append("		b.promoType,						 ");//4   
		query.append("		b.value,							 ");//5   
		query.append("		b.flatPercFlag,						 ");//6   
		query.append("		'0' regValidityDays,				 ");//7   
		query.append("		'365' txnValidityDays				 ");//8   
		query.append("	FROM									 ");   
		query.append("		 PromoMaster a,						 ");   
		query.append("		 PromoDetails b,					 ");   
		query.append("		 GroupPromo c						 ");   
		query.append("	WHERE									 ");   
		query.append("			a.promoId = b.promoId			 ");    
		query.append("		AND a.promoId = c.promoId 			 ");    
		query.append("		AND c.groupId = ?                    ");    
		query.append("		AND promoName= ?	                 ");    
		query.append("		AND a.isActive='Y'					 ");  
		query.append("		AND c.isActive='Y'					 ");  
		
		params.add((String)lpPromoData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)lpPromoData.get(1));//promoName
		paramTypes.add(0);

		try
		{			
			result = repository.getRepositoryItems(query,params,paramTypes,(String)lpPromoData.get(0));
		}		
		catch(Throwable t)
		{
			Logger.log("Error in getPromoDetailsByPromoName", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)lpPromoData.get(0));
		}
		return result;
	}

	public ArrayList getLoyaltyPointStatement(ArrayList stmtData)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append("	 SELECT									 ");   
		query.append("			statementId	,					 ");//0   
		query.append("			groupId		,					 ");   
		query.append("			userId		,					 ");   
		query.append("			loginId		,					 ");   
		query.append("			eventDate	,					 ");   
		query.append("			eventType	,					 ");//5
		query.append("			eventNo		,					 ");   
		query.append("			particulars	,					 ");   
		query.append("			claimType	,					 ");   
		query.append("			currencyCode ,					 ");   
		query.append("			points,							 ");   
		query.append("			amount,							 ");   
		query.append("			canRedeem,						 ");   
		query.append("			createdBy,						 ");   
		query.append("			createdDate,					 ");   
		query.append("			updatedBy,						 ");   
		query.append("			updatedDate						 ");   
		query.append("	FROM				 					 ");   
		query.append("			LoyaltyPointStatement		 	 ");   
		query.append("	WHERE				 					 ");   
		query.append("			groupId = ?		 				 ");   
		query.append("	AND		loginId = ?		 				 "); 

		params.add((String)stmtData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)stmtData.get(1));//loginId
		paramTypes.add(0);

		try
		{			
			result = repository.getRepositoryItems(query,params,paramTypes,(String)stmtData.get(0));
		}		
		catch(Throwable t)
		{
			Logger.log("Error in getLoyaltyPointStatement", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)stmtData.get(0));
		}

		return result;
	}
	
	public ArrayList getLPPromoBenefitsData(ArrayList stmtData)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append("	 SELECT									 ");   
		query.append("			a.rgtn,							 ");//0   
		query.append("			c.statusCode,					 ");   
		query.append("			a.promoId,					     ");   
		query.append("			a.promoEvent,					 ");   
		query.append("			a.value,						 ");
		query.append("			a.promoType,				     ");//5   
		query.append("			a.isActive,					     ");   
		query.append("			d.description,				     ");   
		query.append("			b.sendAmount,				     "); //8
		query.append("			b.sendCurrencyCode			     "); //9
		query.append("	FROM				 					 ");   
		query.append("			PromoBenefits a,   				 ");   
		query.append("			Transactions b ,				 ");   
		query.append("			TransactionStatusDetails c,		 ");   
		query.append("			Status d,						 ");   
		query.append("			PromoMaster e					 ");   
		query.append("	WHERE				 					 ");   
		query.append("			a.rgtn = b.rgtn				 	 ");   
		query.append("	AND		a.rgtn = c.rgtn				 	 ");   
		query.append("	AND		c.statusCode = d.statusCode	 	 ");   
		query.append("	AND		a.promoId = e.promoId	 		 ");   
		query.append("	AND		b.sendGroupId = ?		 		 ");   
		query.append("	AND		b.sendUserId = ?	 			 ");   
		//query.append("	AND		b.sendLoginId = ?		 		 "); 
		query.append("	AND		c.recordStatus = 'A' 			 ");
		query.append("	AND		(a.promoType = 'LP' OR e.promoCode LIKE '%LP-%')		 ");
		query.append("	ORDER BY b.bookingDate ASC	 			 ");

		params.add((String)stmtData.get(0));//sendGroupId
		paramTypes.add(0);
		params.add((String)stmtData.get(1));//sendUserId
		paramTypes.add(0);
		//params.add((String)stmtData.get(1));//sendLoginId
		//paramTypes.add(0);

		try
		{			
			result = repository.getRepositoryItems(query,params,paramTypes,(String)stmtData.get(0));
		}		
		catch(Throwable t)
		{
			Logger.log("Error in getLPPromoBenefitsData", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)stmtData.get(0));
		}

		return result;
	}
	
	public ArrayList getMktOffersDetails(ArrayList data)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		String groupId = (String)data.get(0);
		try
		{
			query.append("  SELECT a.sendLoginId,							");						
			query.append("         a.sendCountryCode,						");									             
			query.append("         sum(b.amtArrived) AS SumOfAmount,		");										             
			query.append("         COUNT(a.rgtn) AS TxnCount				");									             
			query.append("  FROM Transactions a ,							");															             
			query.append("       TransactionStatusDetails b,				");		
			query.append("       Sender c,									");          
			query.append("       transactiontechnicaldetails d				");          
			query.append("  WHERE 											");          
			query.append("  	a.rgtn = b.rgtn								");          
			query.append("  AND a.sendUserId = c.userId						");          
			//query.append("  AND a.sendLoginId = c.loginId					");          
			query.append("  AND a.sendGroupId = c.groupId					");          
			query.append("  and a.sendGroupId = d.groupId					"); 
			query.append("	and a.sendCountryCode = c.countryCode			"); 
			query.append("  AND a.rgtn = d.rgtn								");          
			query.append("  AND b.statusCode= 203							");
			query.append("  AND a.sendCountryCode = ?						");
			query.append("  AND b.recordStatus='A'							"); 
			query.append("	AND a.sendGroupId=  ?						    ");
			//query.append("  AND a.sendLoginId NOT LIKE 'rg^_%' ESCAPE '^'   ");          
			//query.append("  AND a.sendLoginId NOT LIKE '%@remit.in'		    ");          
			//query.append("  AND a.sendLoginId NOT LIKE '%@remitguru.com'    ");          
			query.append("  AND d.ipAddress NOT IN ('175.100.145.74',	    ");          
			query.append("  			  '27.106.72.217',					");  
			query.append("  			  '45.117.221.162',					");  
			query.append("  			  '183.87.208.154',					");          
			query.append("  			  '175.100.145.89')					");          
			query.append("  AND c.registrationDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " AND " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	");          
			query.append("  AND a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " AND " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "		");          
			query.append("  GROUP BY										");          
			query.append("  	 a.sendLoginId,								");          
			query.append("  	 a.sendCountryCode							");  
			query.append("  having  sum(b.amtArrived)						");

			if(((String)data.get(7)).equals("less than"))
			{
				query.append("   <											");
			}
			else  if(((String)data.get(7)).equals("greater than"))
			{
				query.append("  >											");
			}
			else
			{
				query.append("  =											");
			}
			
			query.append("    ?												");

			params.add(((String)data.get(1)));//country
			paramTypes.add(0);
			params.add(((String)data.get(0)));//groupId
			paramTypes.add(0);		
			params.add((String)data.get(3));//reg from date
			paramTypes.add(0);
			params.add((String)data.get(4));//reg To date
			paramTypes.add(0);
			params.add((String)data.get(5));//txn from date
			paramTypes.add(0);
			params.add((String)data.get(6));//txn To date
			paramTypes.add(0);
			params.add((String)data.get(2));//amt
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(query, params, paramTypes,((String)data.get(0)));
			}
			catch(Throwable t)
			{
				Logger.log("Error in getMktOffersDetails in inner catch ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)data.get(0));
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in getMktOffersDetails in outer catch ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)data.get(0));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query         = null;
		}
		return result;
	}
	
	public ArrayList getPromoBeneficiaryDetailsByDate(ArrayList lpData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		String groupId = (String)lpData.get(0);
		String nullCheck = SQLRepository.getNullCheck(groupId);
		try
		{
			selectQry.append(" SELECT							");			  
			selectQry.append("	 a.groupId,						");//0		   
			selectQry.append("	 a.promoId,						");//1	   
			selectQry.append("	 a.userId,						");//2   
			selectQry.append("	 a.dateFrom,					");//3
			selectQry.append("	 a.dateTo,						");//4	   
			selectQry.append("	 b.loginId,						");//5	
			selectQry.append("	 b.firstName,					");//6
			selectQry.append("	 b.lastName,					");//7	
			selectQry.append("	 b.countryCode,					");//8
			selectQry.append("	 b.registrationDate,			");//9
			selectQry.append("	 " + nullCheck + "(CreditPoints,'0') CreditPoints,			");//10
			selectQry.append("	 " + nullCheck + "(RedeemedPoints,'0') RedeemedPoints,		");//11
			selectQry.append("	 " + nullCheck + "(e.rgtn_Cnt,'0') Txn_Cnt, ");//12
			selectQry.append("	 " + nullCheck + "(e.TxnAmt_Cnt,'0') TxnAmt ");//13
			selectQry.append(" FROM								");	    
			selectQry.append("	 PromoBeneficiary a				");
			selectQry.append(" LEFT JOIN (SELECT senduserId, COUNT(rgtn) rgtn_Cnt,  SUM(sendAmount ) TxnAmt_Cnt FROM PromoBeneficiary a1, Transactions b1	");
			selectQry.append(" WHERE a1.userId = b1.sendUserId AND b1.bookingDate > a1.dateFrom	");
			selectQry.append(" GROUP BY sendUserId) e ON a.userId = e.sendUserId	");
			selectQry.append("	 , Sender b						");
			selectQry.append("	 LEFT JOIN  (					");
			selectQry.append("	 SELECT userId,sum(CreditPoints) CreditPoints ,sum(RedeemedPoints) RedeemedPoints FROM	");
			selectQry.append("	 (								");
			selectQry.append("	 SELECT b.userId,claimType,CASE WHEN claimType= 'C' THEN SUM(points) ELSE '0' END CreditPoints,	");
			selectQry.append("	 CASE WHEN claimType= 'D' THEN SUM(points) ELSE '0' END RedeemedPoints	");
			selectQry.append("	 FROM PromoBeneficiary a, LoyaltyPointStatement b	");
			selectQry.append("	 WHERE a.groupId = b.groupId	");
			selectQry.append("	 AND a.userId = b.userId		");
			selectQry.append("	 AND a.groupId = ?				");
			selectQry.append("	 AND a.promoId = ?				");
			selectQry.append("	 GROUP BY b.userId,claimType	");
			selectQry.append("	 ) c							");
			selectQry.append("	 GROUP BY c.userId) d ON d.userId = b.userid ");
			selectQry.append(" WHERE							");		
			selectQry.append("	 a.groupId = b.groupId			");
			selectQry.append("	 AND a.userId = b.userId		");
			selectQry.append("	 AND a.promoId = ?				");		
			selectQry.append("	 AND a.dateFrom BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " AND " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	");
			selectQry.append("	 AND b.countryCode = ?			");
			selectQry.append(" ORDER BY dateTo desc				");

			params.add((String)lpData.get(0));
			paramTypes.add(0);
			params.add((String)lpData.get(1));
			paramTypes.add(0);
			params.add((String)lpData.get(1));
			paramTypes.add(0);
			params.add((String)lpData.get(2));
			paramTypes.add(0);
			params.add((String)lpData.get(3));
			paramTypes.add(0);
			params.add((String)lpData.get(4));
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)lpData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPromoBeneficiaryDetailsByDate() execute query", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)lpData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoBeneficiaryDetailsByDate() ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)lpData.get(0));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	private ArrayList getPromoCountry(ArrayList promoDetails)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT                   ");  
			selectQry.append("		promoId,	  		");//0   
			selectQry.append("		groupId,	  		");//1   
			selectQry.append("		sendCountryCode	  	");//2 
			selectQry.append("	FROM 				    ");   
			selectQry.append("	    PromoCountry   		");   
			selectQry.append("	WHERE                   ");   
			selectQry.append("		groupId = ?      		");   
			selectQry.append("	AND isActive = ?         	");   
			selectQry.append("	AND sendCountryCode =  ? 	");   
			selectQry.append("	AND sendCurrencyCode =  ? 	");   
			selectQry.append("	AND recvCountryCode =  ? 	");   
			selectQry.append("	AND recvCurrencyCode =  ? 	");   
			selectQry.append("	AND promoId =  	? 			");   

			params.add((String) promoDetails.get(0));
			paramTypes.add(0);
			params.add((String) promoDetails.get(1));
			paramTypes.add(0);
			params.add((String) promoDetails.get(2));
			paramTypes.add(0);
			params.add((String) promoDetails.get(3));
			paramTypes.add(0);
			params.add((String) promoDetails.get(4));
			paramTypes.add(0);
			params.add((String) promoDetails.get(5));
			paramTypes.add(0);
			params.add((String) promoDetails.get(6));
			paramTypes.add(0);
			
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String) promoDetails.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPromoCountry() execute query", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String) promoDetails.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoCountry() ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String) promoDetails.get(0));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	
	public ArrayList gePromoCountryList(String groupId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");//0
		query.append(" 		a.groupName,						");//1
		query.append(" 		b.promoId,							");//2
		query.append(" 		b.sendCountryCode, 					");//3
		query.append("		b.sendCurrencyCode,					");//4
		query.append("		b.recvCountryCode,					");//5
		query.append("		b.recvCurrencyCode,					");//6
		query.append("		b.isActive,							");//7
		query.append("		b.createdDate,						");//8
		query.append("		c.promoName,						");//9
		query.append("		c.promoCode,						");//10
		query.append("		c.promoDesc							");//11
		query.append(" FROM 									");
		query.append(" 		GroupMaster a, 						");
		query.append(" 		PromoCountry b,	 					");
		query.append(" 		PromoMaster c	 					");
		query.append(" WHERE 									");
		query.append(" 	    a.groupId = b.groupId 				");
		query.append(" AND	b.promoId = c.promoId 				");
		query.append(" AND	a.groupId = ?						");
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in gePromoCountryList", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public int modifyPromoCountryMap(ArrayList promoCountryData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		       				 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		        			 = -1;

		try
		{
			for(int x=0; x < promoCountryData.size(); x = x+7)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  PromoCountry SET		");
				updQry.append("		isActive	= ? 			");
				updQry.append("	WHERE 							");
				updQry.append("		groupId		= ?				");
				updQry.append("	AND	promoId		= ?				");
				updQry.append("	AND	sendCountryCode		= ?		");
				updQry.append("	AND	sendCurrencyCode	= ?		");
				updQry.append("	AND	recvCountryCode		= ?		");
				updQry.append("	AND	recvCurrencyCode	= ?		");


				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)promoCountryData.get(x));
				paramTypes.add(0);
				params.add((String)promoCountryData.get(x+1));
				paramTypes.add(0);
				params.add((String)promoCountryData.get(x+2));
				paramTypes.add(0);
				params.add((String)promoCountryData.get(x+3));
				paramTypes.add(0);
				params.add((String)promoCountryData.get(x+4));
				paramTypes.add(0);
				params.add((String)promoCountryData.get(x+5));
				paramTypes.add(0);
				params.add((String)promoCountryData.get(x+6));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyPromoCountryMap : "+updQry.toString(), "Group.java", "Group", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)promoCountryData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyPromoCountryMap", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoCountryData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyPromoCountryMap", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoCountryData.get(1));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;	
		}

		return insertResult;
	} 
	
	public ArrayList getCountriesForPromo(String groupId, String promoId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT								");
		query.append("		a.sendCountryCode,				");
		query.append("		a.sendCurrencyCode,				");
		query.append("		b.country,						");
		query.append("		c.currency						");
		query.append(" FROM									");
		query.append("		PromoCountry a,					");
		query.append("		Country b,						");
		query.append("		Currency c						");
		query.append(" WHERE								");
		query.append("		a.groupId = ?					");
		query.append(" AND  a.promoId = ?					");
		query.append(" AND  a.sendCountryCode = b.countryCode	");
		query.append(" AND  a.sendCurrencyCode = c.currencyCode	");
	//	query.append(" AND	recvCountryCode = 'IN'			");
	//	query.append(" AND  recvCurrencyCode = 'INR'		");
		query.append(" AND  a.isActive = 'Y'				");
		query.append(" AND  b.isActive = 'Y'				");
		query.append(" ORDER BY b.displayOrder				");

		params.add(groupId);
		paramTypes.add(0);
		params.add(promoId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountriesForPromo", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public int mapCountriesToPromo(ArrayList countryData, String promoId)
	{
		StringBuffer insQry 							= new StringBuffer();
		ArrayList<String> quries						= new ArrayList<String>();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)countryData.get(0));

		insQry.append(" DELETE FROM PromoCountry WHERE promoId = ? AND groupId= ? ");

		quries.add(insQry.toString());
		
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();

		params.add(promoId);
		paramTypes.add(0);
		params.add((String)countryData.get(0));
		paramTypes.add(0);

		paramsList.add(params);
		paramTypesList.add(paramTypes);
		
		for(int i=1; i< countryData.size(); i++)
		{
			insQry = new StringBuffer();

			insQry.append(" INSERT INTO PromoCountry (	");
			insQry.append(" groupId,					");
			insQry.append(" promoId,					");
			insQry.append(" sendCountryCode,			");
			insQry.append(" sendCurrencyCode,			");
			insQry.append(" recvCountryCode,			");
			insQry.append(" recvCurrencyCode,			");
			insQry.append(" isActive,					");
			insQry.append(" createdDate )				");
			insQry.append(" VALUES (					");
			insQry.append(" ?,							");
			insQry.append(" ?,							");
			insQry.append(" ?,							");
			insQry.append(" ?,							");
			insQry.append(" 'IN',						");
			insQry.append(" 'INR',						");
			insQry.append(" 'Y',						");
			insQry.append(" " + currentdatetime + " )					");

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)countryData.get(0));
			paramTypes.add(0);
			params.add(promoId);
			paramTypes.add(0);
			params.add(((String)countryData.get(i)).split("-")[0]);
			paramTypes.add(0);
			params.add(((String)countryData.get(i)).split("-")[1]);
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
		}

		try 
		{
			insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)countryData.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in mapCountriesToPromo", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)countryData.get(0));
			insertResult = -1;
		}
		finally
		{
			params 			= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList 	= null;
			quries 			= null;
			insQry 			= null;
		}

		return insertResult;
	}
	

	private String printPromoDataAdd(ArrayList promoDataAdd) 
	{	
		String strResultData = "";

		if(promoDataAdd != null && promoDataAdd.size() > 0)
		{
			for(int i = 0; i < promoDataAdd.size(); i++)
			{
				strResultData += "{";
				
				String tempArr [] = (String []) promoDataAdd.get(i);
				
				for(String  temp : tempArr )
					strResultData += temp + ", ";
				
				strResultData += "}, ";
			}		
		}

		return strResultData;
	}


	public ArrayList getPromoCodeList(ArrayList promoCodeData) {		
		
		TransactionQueries txnQuryCntrl = new TransactionQueries();
		RGUser rgUser = new RGUser();		
		Referral ref = new Referral();
		ArrayList promoCodeList = new ArrayList();
		int newtxnCount = 0;
		ArrayList resultLastTxn = new ArrayList();
		ArrayList txnCorridorData	= new ArrayList();
		ArrayList userInfo = new ArrayList();
		String marketingRef = "";
		ArrayList resultData = new ArrayList();
		ArrayList promoCodeDtls = new ArrayList();
		double totalRedeemableCredit = 0.00;
		String groupId = (String)promoCodeData.get(0)!=null ? (String)promoCodeData.get(0) : "";
		String loginId = (String)promoCodeData.get(2)!=null ? (String)promoCodeData.get(2) : "";
		String userId = (String)promoCodeData.get(2)!=null ? (String)promoCodeData.get(2) : "";
		String sendCountryCode = (String)promoCodeData.get(3)!=null ? (String)promoCodeData.get(3) : "";
		String sendCurrencyCode = (String)promoCodeData.get(4)!=null ? (String)promoCodeData.get(4) : "";
		String recvCountryCode = (String)promoCodeData.get(5)!=null ? (String)promoCodeData.get(5) : "";
		String recvCurrencyCode = (String)promoCodeData.get(6)!=null ? (String)promoCodeData.get(6) : "";		

		txnCorridorData.add(groupId);//groupId
		txnCorridorData.add(loginId);//loginId
		txnCorridorData.add("");
		txnCorridorData.add("");
		txnCorridorData.add("");
		txnCorridorData.add("");

		try
		{
			resultLastTxn = txnQuryCntrl.getSenderLastTxnDetail(txnCorridorData); // txnQueryCntrl
			
			if(resultLastTxn == null || resultLastTxn.size() <= 0)
			{
				newtxnCount = 1;
			}
		}
		catch(Throwable t)
		{	
			Logger.log("getPromoCodeList error for first txn of any corridor ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			resultLastTxn = null;
			txnCorridorData = null;
		}
		
		try
		{
			userInfo  = rgUser.getSenderDetails(groupId, loginId,userId);
		}
		catch(Throwable t)
		{
			Logger.log("ERROR: Could Not Get Records By getSenderDetails()", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);	
		}

		if(userInfo != null && userInfo.size() > 0)
		{
			String [] temp	= (String [])userInfo.get(0);  
			marketingRef= (temp[16] == null) ? "" : temp[16];
		}
		
		/* Marketing ref and ROR check */
		if(newtxnCount == 1)
		{	
			ArrayList promoDtls = new ArrayList();	

			if(userInfo != null && userInfo.size() > 0)
			{
				if(marketingRef.indexOf("~") > -1 && (marketingRef.split("~")[0]).equals("Association"))
				{
					try
					{
						promoDtls = getPromoDetailsWithPromoCode(marketingRef.split("~")[1],groupId);
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: getPromoDetailsWithPromoCode  : ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);	
					}

					if(promoDtls!= null && promoDtls.size()>0)
					{
						String [] promoTemp			= (String [])promoDtls.get(0);
						promoCodeList.add(promoTemp[1] + "|" + promoTemp[2] + "|" + promoTemp[3]);
					}
					else
					{
						promoCodeList.add(marketingRef.split("~")[1] + "|" + marketingRef.split("~")[1] + "|" + marketingRef.split("~")[1]);
					}			
				}
			}
			
			ArrayList userData = new ArrayList();
			userData.add(groupId);
			userData.add(userId);
			userData.add(loginId);

			try
			{
				if(ref.checkIsReferral(userData))
				{
					try
					{
						promoDtls = getPromoDetailsWithPromoCode("RAF~"+sendCountryCode + "~" +sendCurrencyCode + "~" + recvCountryCode + "~" + recvCurrencyCode,groupId);
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: getPromoDetailsWithPromoCode  : ", "PromoCode.java", "PromoCode.java", t, Logger.CRITICAL, groupId);	
					}

					if(promoDtls!= null && promoDtls.size()>0)
					{
						String [] promoTemp			= (String [])promoDtls.get(0);
						promoCodeList.add("RAF~"+sendCountryCode + "~" +sendCurrencyCode + "~" + recvCountryCode + "~" + recvCurrencyCode + "|" + promoTemp[2] + "|" + promoTemp[3]);					
					}		
				}
			} 
			catch (Throwable t) {
				Logger.log("ERROR: checkIsReferral  : ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			}
				
		}
		/*ROR Check end */
		
		/* ROR Redemption Start*/
		try
		{
			resultData = ref.getRORBalance(loginId,groupId);//ref
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRORBalance", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		if(resultData != null && resultData.size() > 0)
		{
			totalRedeemableCredit = ((String[])resultData.get(0))[2]!=null ? Double.parseDouble(((String[])resultData.get(0))[2]) : totalRedeemableCredit;
		}
		try
		{
			promoCodeDtls = getApplicablePromo(totalRedeemableCredit,"RAF",sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode, groupId);//promoCntrl
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getApplicablePromo  : ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);	
		}

		if(promoCodeDtls!=null && promoCodeDtls.size() > 0)
		{
			for(int i = 0; i < promoCodeDtls.size(); i++)
			{
				String [] temp			= (String [])promoCodeDtls.get(i);
				promoCodeList.add(temp[1] + "|" +temp[2] + "|" +temp[3]);
			}
		}
		/* ROR Redemption END*/
		
		/*LP Redmeption Start */
		ArrayList queryResult = new ArrayList();
		ArrayList lpPromoDtls = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int lpBalPoints = 0 ;
		double lpAmount = 0;

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			queryResult = rgUser.getRepositoryItemsFromFile("LP_BAL_QRY",params,paramTypes,groupId);
		}
		catch(Throwable e)
		{
			Logger.log("Error in getRepositoryItemsFromFile", "PromoCode.java", "PromoCode", e, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
		}
		if(queryResult != null && queryResult.size() > 1)
		{
			try
			{
				lpBalPoints = Integer.parseInt(((String[])queryResult.get(1))[4]);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR in getting LP balance points.", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);	
			}
		}

		if(lpBalPoints >= 2500 && lpBalPoints < 5000) //Take from property file
		{
			lpAmount = 2500;
		}
		else if(lpBalPoints >= 5000 && lpBalPoints < 7500) 
		{
			lpAmount = 6000;
		}
		else if(lpBalPoints >= 7500) 
		{
			lpAmount = 10000;
		}

		try
		{
			lpPromoDtls = getApplicablePromo(lpAmount,"LP",sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode, groupId);//promoCntrl
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getApplicablePromo fo LP  : ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);	
		}

		if(lpPromoDtls!=null && lpPromoDtls.size() > 0)
		{
			for(int i = 0; i < lpPromoDtls.size(); i++)
			{
				String [] temp			= (String [])lpPromoDtls.get(i);
				promoCodeList.add(temp[1] + "|" +temp[2] + "|" +temp[3]);
			}
		}

		Logger.log("promoCodeList() after LP calculation: " + promoCodeList.toString(), "PromoCode.java", "PromoCode", null, Logger.WARNING, groupId);
		
		/*LP Redemption End */
		
		return promoCodeList;			
	}
	
	public ArrayList getPromoBeneficiaryDetailsByPromoName(String groupId, String userId,String promoName)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT                   	");  
			selectQry.append("		a.groupId,	  			");//0  
			selectQry.append("		a.userId,	          	");//1 
			selectQry.append("		a.promoId,	  			");//2
			selectQry.append("		b.promoName,	  		");//3  
			selectQry.append("		b.sendCountryCode, 		");//4   
			selectQry.append("		c.country,          	");//5   
			selectQry.append("		MAX(a.dateFrom),       	");//6
			selectQry.append("		MAX(a.dateTo) dateTo   	");//7   
			selectQry.append("	FROM PromoBeneficiary a,  	");  
			selectQry.append("		 PromoMaster b,		 	");
			selectQry.append("		 Country c			 	"); 
			selectQry.append("	WHERE                       ");
			selectQry.append("	a.promoId = b.promoId       ");
			selectQry.append("	AND b.sendCountryCode = c.countryCode       ");
			selectQry.append("	AND	groupId = ?      		");			
			selectQry.append("	AND userId =  ?				");
			selectQry.append("	AND a.promoId IN (SELECT promoId FROM PromoMaster where promoName LIKE ?) 	        ");
			selectQry.append("	GROUP BY groupId, userId , a.promoId , promoName , sendCountryCode , country		");
			selectQry.append("	ORDER BY dateTo				");
			
			params.add(groupId);
			paramTypes.add(0);			
			params.add(userId);
			paramTypes.add(0);
			params.add(promoName);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getPromoBeneficiaryDetailsByPromoName() execute query", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoBeneficiaryDetailsByPromoName() ", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	
	public boolean isCheckUserLastTxnPromo(String groupId, String userId, String loginId, String CountryCode, String CurrencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		boolean result 					= false;
		StringBuffer selectQry			= new StringBuffer();

		selectQry.append("  select a.rgtn from transactions a , TransactionStatusDetails b  ");
		selectQry.append("  where a.sendGroupId = ?      									");
		selectQry.append("  AND a.sendUserId = ?			      							");
		//selectQry.append("  AND a.sendLoginId = ?					      					");
		selectQry.append("  AND a.sendCountryCode 	= ?					      				");
		selectQry.append("  AND a.sendCurrencyCode  = ?					      				");
		selectQry.append("   AND a.sendModeCode =  'ACH'					      			");
		selectQry.append("  AND a.programCode  like 'FER%'				      				");
		selectQry.append("  AND a.rgtn = b.rgtn      										");
		selectQry.append("  AND b.statusCode = 203      									");

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		//params.add(loginId);
		//paramTypes.add(0);
		params.add(CountryCode);
		paramTypes.add(0);
		params.add(CurrencyCode);
		paramTypes.add(0);

		try
		{			
			recordData = repository.getRepositoryItems(selectQry, params, paramTypes,groupId.toUpperCase());		

			if(recordData != null && recordData.size() > 0)
			{	
				result = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isCheckUserLastTxn", "transaction.jsp", "transaction", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectQry		= null;
		}	

		return result;
	}
	
	public ArrayList getPromoEligibilityRemitMoney(ArrayList promoDt)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append("	SELECT																		");
		query.append("			b.promoId,															");//0
		query.append("			b.startdate,														");//1
		query.append("			b.enddate,															");//2
		query.append("			b.promoName,														");//3
		query.append("			b.promoCode,														");//4
		query.append("			b.promoName,														");//5
		query.append("			b.promoDesc,														");//6
		query.append("			b.comments,															");//7
		query.append("			c.rgtn 																");//8
		query.append("	FROM																		");
		query.append("			PromoMaster b														");
		query.append("			LEFT JOIN PromoBenefits c ON b.promoId = c.promoId					");
		//query.append("	AND		c.createdDate BETWEEN b.startdate AND b.enddate						");
		query.append("	AND		c.isActive <> 'N'													");
		query.append("	AND		c.rgtn LIKE ('" + (String)promoDt.get(0) +"%')						");
		query.append("	WHERE																		");
		query.append("			b.promoId IN ("+ (String)promoDt.get(1) +")							");
		//query.append("	AND		(" + currentdatetime + ") BETWEEN b.startdate AND b.enddate						");
		query.append("	order by c.rgtn desc							");
		
		
		//params.add((String)promoDt.get(0)); //userId 
		//paramTypes.add(0);
		//params.add((String)promoDt.get(0)); //userId 
		//paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, (String)promoDt.get(2));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoEligibilityRemitMoney", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoDt.get(2));
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getPromoBenefitsDetails(ArrayList promoDetails)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)promoDetails.get(2));
		
		query.append(" SELECT 							   	");
		query.append("		a.groupId,						");//0
		query.append("		a.promoId,						");//1
		query.append("		a.userId,						");//2
		query.append("		a.dateFrom,						");//3
		query.append("		a.dateTo,						");//4
		query.append("		b.promoName,					");//5
		query.append("		b.promoCode,					");//6
		query.append("		b.promoDesc,					");//7
		query.append("		b.comments,						");//8
		query.append("		c.rgtn,							");//9
		query.append("		c.value	,						");//10
		query.append("		c.flatPercFlag	,				");//11
		query.append("		c.promoType						");//12
		query.append("	FROM 								");
		query.append("		PromoBeneficiary a,PromoMaster b , PromoBenefits c	");
		query.append("	WHERE 								");
		query.append("		a.promoId = c.promoId 								");
		query.append("	AND b.promoId = c.promoId 								");
		query.append("	AND	a.userId = ?						");
		query.append("	AND	c.promoId IN ( " + (String)promoDetails.get(1) + ")					");
		query.append("	AND	c.rgtn LIKE ('" + (String)promoDetails.get(0) +"%')					");
		query.append("	AND	" + currentdatetime + " BETWEEN a.dateFrom AND a.dateTo		");
		query.append("	AND	b.isActive <> 'N'					");
		
		params.add((String)promoDetails.get(0));
		paramTypes.add(0);
			
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)promoDetails.get(2));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getPromoBenefitsDetails", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoDetails.get(2));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}

	public ArrayList getPromoMultiMapData(ArrayList promoDetails)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT 							   	");
		query.append("       a.promoCode, 					");
		query.append("       a.promoId 						");
		query.append("	FROM 								");
		query.append("		PromoMaster a, 					");
		query.append("		groupPromo  b					");
		query.append("	WHERE 								");
		query.append("		a.promoId IN ( 					");
		query.append(" SELECT 							   	");
		query.append("		a.childPromoId					");
		query.append("	FROM 								");
		query.append("		PromoMultiMap a,PromoMaster b,GroupPromo c 	");
		query.append("	WHERE 											");
		query.append("		a.masterPromoId = b.promoId  				");
		query.append("	AND a.masterPromoId = c.promoId 				");
		query.append("	AND a.groupId = c.groupId						");
		query.append("	and a.groupId = ?								");
		query.append("	and b.promoCode = ?								");
		query.append("	AND	a.isActive = 'Y'							");
		query.append("	AND	b.isActive = 'Y'							");
		query.append("	AND	c.isActive = 'Y'							");
		query.append("	)												");
		query.append("	AND	a.isActive = 'Y'							");
		query.append("	AND a.promoId = b.promoId						");
		query.append("	and b.groupId = ?								");

		params.add((String)promoDetails.get(0));
		paramTypes.add(0);
		params.add((String)promoDetails.get(1));
		paramTypes.add(0);
		params.add((String)promoDetails.get(0));
		paramTypes.add(0);
			
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)promoDetails.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getPromoMultiMapData", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoDetails.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public int addPromoMarketingRefCode(ArrayList promoInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)promoInfo.get(0));
		
		try
		{
			int result = checkPromoMarketCodeExists((String)promoInfo.get(0), (String)promoInfo.get(2),(String)promoInfo.get(3));

			if (result != -9)
			{
				insQry.append(" INSERT INTO PromoMarketingRefCodes				  ");
				insQry.append(" (groupId, promoId, promoCode,					  ");
				insQry.append(" promoDesc, comments, isActive, createdDate, dateFrom, dateTo, nTimes)		  ");
				insQry.append(" VALUES	(										  ");
				insQry.append("		      ?, ?, ?, ?, ?, ?, " + currentdatetime + ", ?, ?, ?)	  ");

				params.add((String)promoInfo.get(0));
				paramTypes.add(0);
				params.add((String)promoInfo.get(2));
				paramTypes.add(0);
				params.add((String)promoInfo.get(3));
				paramTypes.add(0);
				params.add((String)promoInfo.get(4));
				paramTypes.add(0);
				params.add((String)promoInfo.get(5));
				paramTypes.add(0);
				params.add("Y");
				paramTypes.add(0);
				params.add((String)promoInfo.get(6));
				paramTypes.add(0);
				params.add((String)promoInfo.get(7));
				paramTypes.add(0);
				params.add("100");
				paramTypes.add(0);

				try 
				{
					Logger.log("addPromoMarketingRefCode : "+insQry.toString() +" params :"+params, "PromoCode.java", "PromoCode", null, Logger.INFO, (String)promoInfo.get(0));
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)promoInfo.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addPromoMarketingRefCode", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoInfo.get(0));
					insertResult = -1;
				}
				finally
				{
					insQry	   = null;
					params     = null;
					paramTypes = null;	
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addPromoMarketingRefCode", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)promoInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public int checkPromoMarketCodeExists(String groupId,String promoId,String promoCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT promoCode FROM PromoMarketingRefCodes WHERE promoId = ? AND upper(promoCode) = upper( ? ) AND groupId = ?");

		params.add(promoId);
		paramTypes.add(0);
		params.add(promoCode);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		ArrayList recordData = new ArrayList();
		try
		{
			Logger.log("checkPromoMarketCodeExists : "+selectRecordQry.toString() + " params : "+params, "PromoCode.java", "PromoCode", null, Logger.INFO, groupId);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);	
			
			if(recordData != null && recordData.size() > 0)
			{
				Logger.log("recordData : "+recordData + " promoCode already present", "PromoCode.java", "PromoCode", null, Logger.INFO, groupId);
				
				result = -9;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkStatusExists", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getPromoDetails(ArrayList inputDate)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData = new ArrayList();
		String currentdatetime = SQLRepository.getCurrentDatetime((String)inputDate.get(0));
		StringBuffer query 				= new StringBuffer();
		
		query.append("	SELECT											"); 
		
		if("SQL".equals(SQLRepository.getDatabaseType((String)inputDate.get(0))))
			query.append("		TOP 1				 	 ");   
		
		query.append("		a.promoId,             						"); //0
		query.append("		a.promoCode,           						"); //1
		query.append("		a.promodesc,           						"); //2
		query.append("		a.comments,									"); //3
		query.append("		c.promoType,								"); //4
		query.append("		c.value,									"); //5
		query.append("		c.flatPercFlag,								"); //6
		query.append("		c.nthTransaction,							"); //7
		query.append("		c.nTimes,									"); //8
		query.append("		c.defaultSelected						"); //9
		query.append("	FROM PromoMaster a,            					"); 	
		query.append("		 GroupPromo b,								"); 
		query.append("		 PromoDetails c            					"); 	
		query.append(" WHERE a.promoId = b.promoId						"); 
		query.append(" AND a.promoId = c.promoId						"); 
		query.append(" AND a.promoCode = ?								"); 		
		query.append(" AND b.groupId = ?				 				"); 
		 if("IUK".equals((String)inputDate.get(0)))
		 {
				query.append(" 	AND " + rgUtil.convertDateFormat(" CONVERT(DATETIME2(0), dbo.getDate2(), 104)AT TIME ZONE 'India Standard Time' AT TIME ZONE  'GMT Standard Time'",(String)inputDate.get(0)) + "	between a.startDate and a.endDate	");
			 //query.append(" AND (CONVERT(DATETIME2(0), SWITCHOFFSET(dbo.getDate2() AT TIME ZONE 'GMT Standard Time', '+00:00'))) BETWEEN a.startdate AND a.enddate ");
		 }
		 else
		 {
			query.append(" AND (" + currentdatetime + ") BETWEEN a.startdate AND a.enddate ");
		 }
		query.append(" AND a.isActive = 'Y'			 					"); 
		query.append(" AND b.isActive = 'Y'			 					"); 

		query.append(" order by a.startdate desc						"); 
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)inputDate.get(0))))
			query.append("  FETCH FIRST 1 rows only   	");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)inputDate.get(0))))
			query.append("  LIMIT 1   	");
		
		params.add((String)inputDate.get(1));
		paramTypes.add(0);
		params.add((String)inputDate.get(0));
		paramTypes.add(0);
		
		
		try
		{
			Logger.log("getPromoDetails : "+query.toString() + " params : "+params, "PromoCode.java", "PromoCode", null, Logger.INFO, (String)inputDate.get(0));
			recordData = repository.getRepositoryItems(query, params, paramTypes, (String)inputDate.get(0));	
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoDetails", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)inputDate.get(0));
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes = null;
		}
		return recordData;
	}
	
	public ArrayList getPromoMasterdata(String promoId,String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result 				= new ArrayList();
		String promoData				= "-1";	

		try
		{
			selectQry.append("	SELECT						");      
			selectQry.append("			a.promoName,			"); //0
			selectQry.append("			a.promoCode,			"); //1
			selectQry.append("			a.promoDesc,			"); //2
			selectQry.append("			a.comments,				"); //3
			selectQry.append("			a.startDate,			"); //4
			selectQry.append("			a.endDate,				"); //5
			selectQry.append("			a.isRangeDefine,		");//6 
			selectQry.append("			a.isPromoMktRefDefine, 	"); //7
			selectQry.append("			a.isPromoBeneDefine,	");//8
			selectQry.append("			a.isLeadsDefine,		");//9
			selectQry.append("			b.isCategoryApplicable,	");//10
			selectQry.append("			b.categoryId,			");//11
			selectQry.append("			b.flatPercFlag,			");//12
			
			selectQry.append("			b.isChannelIdApplicable, ");//13
			selectQry.append("			b.channelId,			");//14
			selectQry.append("			b.isPaymodeApplicable,	");//15
			selectQry.append("			b.payModeType,			");//16
			selectQry.append(" 			b.isCappingApplicable,          ");// 17
			selectQry.append(" 			b.cappingCurrency,              ");// 18
			selectQry.append(" 			b.maxCapping,                 	");// 19
			selectQry.append(" 			b.defaultSelected                ");// 20
			
			selectQry.append("	FROM							"); 
			selectQry.append("			promoMaster	a,			"); 
			selectQry.append("			promoDetails  b			"); 
			selectQry.append("	WHERE							"); 
			selectQry.append("			a.promoId = b.promoId	");
			selectQry.append("	AND		a.promoId = ?			");
			selectQry.append("	AND		a.isActive= 'Y'			"); 	
		
			params.add(promoId);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getPromoRecvBankName", "promoEligibilityCheck.jsp", "promoEligibilityCheck", t, Logger.CRITICAL, groupId);			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoRecvBankName", "promoEligibilityCheck.jsp", "promoEligibilityCheck", t, Logger.CRITICAL, groupId);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}		
		return result;
	}	
	
	
	//returns an array list of active promo getExchangeRateRest Webservice
		public ArrayList getActivePromoExchangeRateRest(PromoDataObj promoObj)
		{
			ArrayList result   = new ArrayList();
			StringBuffer query = new StringBuffer();
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

			query.append("  SELECT								"); 
			query.append(" 		a.promoId,                    	");// 0 
			query.append(" 		a.promoName,                  	");// 1 
			query.append(" 		a.promoCode,                  	");// 2 
			query.append(" 		a.promoDesc,                  	");// 3 
			query.append(" 		a.sendCountryCode,            	");// 4 
			query.append(" 		a.sendCurrencyCode,           	");// 5 
			query.append(" 		a.recvCountryCode,            	");// 6 
			query.append(" 		a.recvCurrencyCode,           	");// 7 
			query.append(" 		b.promoType,                  	");// 8
			query.append(" 		b.value                      	");// 9
			query.append(" 	FROM								");
			query.append(" 		PromoMaster a, PromoDetails b,	");
			query.append(" 		GroupPromo c					");
			query.append(" 	WHERE								");
			query.append(" 		a.promoId = b.promoId			");
			query.append(" 	AND a.promoId = c.promoId			");
			query.append(" 	AND a.isActive = 'Y'				");
			query.append(" 	AND c.isActive = 'Y'				");
			query.append(" 	AND c.groupId = ?					");
			query.append(" 	AND b.promoType = 'RMER'			");
			query.append(" 	AND ((a.sendCountryCode = ?			");
			query.append(" 	AND a.sendCurrencyCode = ?			");
			query.append(" 	AND a.recvCountryCode = ?			");
			query.append(" 	AND a.recvCurrencyCode = ?	)	OR isCountryDefine = 'Y' )	");
			query.append(" 	AND " + rgUtil.convertDateFormat("CONVERT(datetime, GETDATE() + ' 00:00',104)", promoObj.getSendGroupId()) + "	between a.startDate and a.endDate	");
			query.append(" 	order by a.createdDate desc");
			
			params.add(promoObj.getSendGroupId());
			paramTypes.add(0);
			params.add(promoObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(promoObj.getSendCurrencyCode());
			paramTypes.add(0);
			params.add(promoObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(promoObj.getRecvCurrencyCode());
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(query, params, paramTypes,promoObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in select getActivePromoList", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, promoObj.getSendGroupId());
			}
			finally
			{
				query = null;
				params = null;
				paramTypes = null;
			}

			return result;
		}
		
		public int updatePromoBenefitsReedemRupee(ArrayList updateData)
		{
			ArrayList<Object> params		             = null;
			ArrayList<Integer> paramTypes	             = null;
			StringBuffer updQry		                     = new StringBuffer();
			int insertResult		                     = -1;
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			try
			{
				updQry.append(" UPDATE PromoBenefits SET	");
				updQry.append("		value	= 	?			");
				updQry.append("	WHERE 						");
				updQry.append("		rgtn		= ?			");	
				updQry.append("	AND	promoType	= 'ER'		");	
				updQry.append("	AND	promoId	= (select a.promoId from PromoMaster a,GroupPromo b where a.promoId = b.promoId and b.groupId = ?  and a.promoCode = ?)		");	
					
				params.add((String)updateData.get(2));
				paramTypes.add(0);
				params.add((String)updateData.get(1));
				paramTypes.add(0);
				params.add((String)updateData.get(0));
				paramTypes.add(0);
				params.add((String)updateData.get(3));
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(updQry, params, paramTypes, (String)updateData.get(0));
					
					Logger.log(" updatePromoBenefitsReedemRupee updQry : " + updQry + "\n params : " +  params + "\n insertResult : " + insertResult, "transactionAction.jsp", "transactionAction", null, Logger.INFO, (String)updateData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in updatePromoBenefitsReedemRupee inner catch", "transactionAction.jsp", "transactionAction", t, Logger.CRITICAL, (String)updateData.get(0));
				}
			}
			catch(Exception e)
			{
				Logger.log("Error in updatePromoBenefitsReedemRupee outer catch", "transactionAction.jsp", "transactionAction",e, Logger.CRITICAL, (String)updateData.get(0));
			}

			return insertResult;
		}

		public ArrayList getPromoDtlsFromRGTN(String rgtn,String groupId, String recvBankPromo)
		{     
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer selectQry			= new StringBuffer();
			ArrayList result 				= new ArrayList();

			try
			{
				selectQry.append("	SELECT							");      
				selectQry.append("			a.value,				"); //0
				selectQry.append("			b.promoDesc,			"); //1
				selectQry.append("			b.promoName,			"); //2
				selectQry.append("			b.promoCode,			"); //3
				selectQry.append("			c.ISCATEGORYAPPLICABLE,	"); //4
				selectQry.append("			a.promoType,			"); //5
				selectQry.append("			a.rgtn					"); //6
				selectQry.append("	FROM							"); 
				selectQry.append("			PromoBenefits	a,		"); 
				selectQry.append("			promomaster  b,			");
				selectQry.append("			PromoDetails  c			");
				selectQry.append("	WHERE							"); 
				
				String param = " a.rgtn IN ( " + rgtn + ")";
				
				selectQry.append(param);
				selectQry.append("	AND		a.promoId	= b.promoId	");
				selectQry.append("	AND		a.promoId	= c.promoId	");
				selectQry.append("	AND		b.promoCode ! = ?		"); 	
			
				params.add(recvBankPromo);
				paramTypes.add(0);
				
				try 
				{
					result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getPromoDtlsFromRGTN", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);			
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getPromoDtlsFromRGTN", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
				
			}
			finally
			{
				params      = null;
				paramTypes  = null;
				selectQry   = null;
			}		
			return result;
		}	
	
		
		public String getPromoMultiMapList(String groupId)
		{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer query              = new StringBuffer();
			ArrayList result                = new ArrayList();	
			String multiPromoIds = "~";
			
			query.append(" SELECT 							   	");
			query.append("       childPromoId 					");
			query.append("	FROM 								");
			query.append("		PromoMultiMap 					");
			query.append("	WHERE 								");
			query.append("	 groupId = ?						");
		
			params.add(groupId);
			paramTypes.add(0);
				
			try
			{
				result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			}
			catch(Throwable t)
			{			 
				Logger.log("Error in getPromoMultiMapList", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, groupId);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}
			
			if(result != null && result.size() > 0)
			{
				for(int x=0;x<result.size();x++)
				{
					String [] temp				 =	(String [])result.get(x);	
		
					multiPromoIds = multiPromoIds + temp[0]+ "~";
				}
			}
		
			return multiPromoIds;
		}
		
		public ArrayList checkIfPromoExists(ArrayList inputDate)
		{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			ArrayList recordData = new ArrayList();
			String currentdatetime = SQLRepository.getCurrentDatetime((String)inputDate.get(0));
			StringBuffer query 				= new StringBuffer();
			
			query.append("	SELECT											"); 
			
			if("SQL".equals(SQLRepository.getDatabaseType((String)inputDate.get(0))))
				query.append("		TOP 1				 	 ");   
			
			query.append("		a.promoId,             						"); //0
			query.append("		a.promoCode,           						"); //1
			query.append("		a.promodesc,           						"); //2
			query.append("		a.comments,									"); //3
			query.append("		c.promoType,								"); //4
			query.append("		c.value,									"); //5
			query.append("		c.flatPercFlag,								"); //6
			query.append("		c.nthTransaction,							"); //7
			query.append("		c.nTimes									"); //8
			query.append("	FROM PromoMaster a,            					"); 	
			query.append("		 GroupPromo b,								"); 
			query.append("		 PromoDetails c            					"); 	
			query.append(" WHERE a.promoId = b.promoId						"); 
			query.append(" AND a.promoId = c.promoId						"); 
			query.append(" AND a.promoCode = ?								"); 		
			query.append(" AND b.groupId = ?				 				");
			query.append(" order by a.startdate desc						"); 
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)inputDate.get(0))))
				query.append("  FETCH FIRST 1 rows only   	");
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)inputDate.get(0))))
				query.append("  LIMIT 1   	");
			
			params.add((String)inputDate.get(1));
			paramTypes.add(0);
			params.add((String)inputDate.get(0));
			paramTypes.add(0);
			
			
			try
			{
				Logger.log("getPromoDetails : "+query.toString() + " params : "+params, "PromoCode.java", "PromoCode", null, Logger.INFO, (String)inputDate.get(0));
				recordData = repository.getRepositoryItems(query, params, paramTypes, (String)inputDate.get(0));	
			}
			catch(Throwable t)
			{
				Logger.log("Error in getPromoDetails", "PromoCode.java", "PromoCode", t, Logger.CRITICAL, (String)inputDate.get(0));
				recordData = null;
			}
			finally
			{
				params     = null;
				paramTypes = null;
			}
			return recordData;
		}
		
		public ArrayList getEligiblePromoList(ArrayList promoData) {
			// TODO Auto-generated method stub
			return null;
		}
	
}
