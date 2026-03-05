/*
 * @(#)GroupRiskLimit.java	24-April-2012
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
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCurrencyRateController;
import com.api.remitGuru.webapi.service.Transactions;

/**
*  Class Name:			GroupRiskLimit

*  Class Description:	This class use to manage GroupRiskLimit details.

*  Methods List:         
  
    public int addGroupRiskLimitRules(ArrayList groupcontactInfo);
	
	public int modifyGroupRiskChecker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupRiskLimitRules(ArrayList riskData);
	
	public int modifyGroupRiskLimitRules(ArrayList grpCtryCurrencyInfo);
	
	public TransactionDataObj computeRiskLimit(TransactionDataObj txnObj);
	
	public TransactionDataObj getRiskLimitRules(TransactionDataObj txnObj);
	
	public void getSenderLimitData(TransactionDataObj txnObj);
	
	private void checkSenderRiskLimits(TransactionDataObj txnObj);
	
	
*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupRiskLimitAction.jsp

*  Version:				1.00, 24-April-2012

*  Author:				Shankar
*/
public class GroupRiskLimit implements Serializable{
	
	private boolean isRiskLimitDefine = false;
	private boolean isAmountInRange = false;
	private boolean isSenderRiskLimitCompatible = false;
	private boolean isRiskLimitCompatible = false;


	// RLERR1001 = "Risk Limit Not Define."
	// RLERR1002 = Txn Amount range
	private String riskLimitErrCode = "";  //Rsik Limit Error Code starts from 1001 eg : RLERR1001
	private String riskLimitErrMsg = "";
	private HashMap riskLimitErrParam = new HashMap();

	/**
	 * Stores amount user wishes to transact
	 */
	double  transactionAmt	= 0.0;
	double  equiUSDTxnAmt	= 0.0;
	
	/**
	 * Stores transaction risk limit details
	 */
	double riskLmtMinTxnLimit			= 0.0;
	double riskLmtMaxTxnLimit			= 0.0;
										  
	double riskLmtTxnAmtDailyLimit	    = 0.0;
	float riskLmtDailyTxnNoLimit	    = 0.0f;
										  
	double riskLmtTxnAmtWeeklyLimit	    = 0.0;
	float riskLmtWeeklyTxnNoLimit	    = 0.0f;
										  
	double riskLmtTxnAmtMonthlyLimit	= 0.0;
	float riskLmtMonthlyTxnNoLimit	    = 0.0f;
										  
	double riskLmtTxnAmtQuarterlyLimit	= 0.0;
	float riskLmtQuarterlyTxnNoLimit	= 0.0f;
										  
	double riskLmtTxnAmtHalfyearlyLimit	= 0.0;
	float riskLmtHalfyearlyTxnNoLimit	= 0.0f;
										  
	double riskLmtTxnAmtAnnualLimit		= 0.0;
	float riskLmtAnnualTxnNoLimit		= 0.0f;
										  
	String isRiskLimitApplicable		= "";
	
	String limitType					= "C";
	String limitApplicableFlag			= "P";	
	String limitCheckOn					= "I";	
	
	/**
	 * Stores sender limit details
	 */
	double sendTxnAmtDailyLimit			= 0.0;
	int sendDailyTxnNoLimit				= 0;

	double sendTxnAmtWeeklyLimit		= 0.0;
	int sendWeeklyTxnNoLimit			= 0;

	double sendTxnAmtMonthlyLimit		= 0.0;
	int sendMonthlyTxnNoLimit			= 0;

	double sendTxnAmtQuarterlyLimit		= 0.0;
	int sendQuarterlyTxnNoLimit			= 0;

	double sendTxnAmtHalfYearlyLimit	= 0.0;
	int sendHalfYearlyTxnNoLimit		= 0;

	double sendTxnAmtAnnualLimit		= 0.0;
	int sendAnnualTxnNoLimit			= 0;

	double sendPendingAmt				= 0.0;
	int sendPendingTxns					= 0;	
	
	
	double sendOccPerTxnAmtLimit				= 0.0;
	double sendOccTxnAmtDailyLimit				= 0.0;
	double sendOccTxnAmtMonthlyLimit			= 0.0;
	int sendOccTxnMonthlyCountLimit				= 0;
	
	double sendOccTxnAmtDailyUtilize				= 0.0;
	double sendOccTxnAmtMonthlyUtilize				= 0.0;
	int sendOccTxnMonthlyCountUtilize				= 0;
	
	
	DecimalFormat formatter = new DecimalFormat("#0.00");
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupRiskLimit(){

		repository = new SQLRepository();		
	}
	
	public int addGroupRiskLimitRules(ArrayList groupcontactInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupcontactInfo.get(1));
		
		try
		{
			RGSequence rgSeq        = new RGSequence();
			String groupRiskLimitId = rgSeq.getNextGroupRiskLimitId((String)groupcontactInfo.get(1));
			rgSeq = null;

			insQry.append(" INSERT INTO GroupRiskLimitRules (				        ");
			insQry.append("		groupRiskLimitId,								    ");
			insQry.append("		groupId,								            ");
			insQry.append("		recordStatus,									    ");
			insQry.append("		sendCountryCode,								    ");
			insQry.append("		sendCurrencyCode,							        ");
			insQry.append("		recvCountryCode,							        ");
			insQry.append("		recvCurrencyCode,							        ");
			insQry.append("		sendModeCode,									    ");
			insQry.append("		programCode,									    ");
			insQry.append("		roleId,									            ");
			insQry.append("		minTxnLimit,					                    ");
			insQry.append("		maxTxnLimit,						                ");
			insQry.append("		txnAmtDailyLimit,				                    ");
			insQry.append("		dailyTxnNoLimit,						            ");
			insQry.append("		txnAmtWeeklyLimit,								    ");
			insQry.append("		weeklyTxnNoLimit,							        ");
			insQry.append("		txnAmtMonthlyLimit,								    ");
			insQry.append("		MonthlyTxnNoLimit,								    ");
			insQry.append("		txnAmtQuarterlyLimit,								");
			insQry.append("		QuarterlyTxnNoLimit,								");
			insQry.append("		txnAmtHalfyearlyLimit,							    ");
			insQry.append("		halfyearlyTxnNoLimit,								");
			insQry.append("		txnAmtAnnualLimit,								    ");
			insQry.append("		annualTxnNoLimit,								    ");
			insQry.append("		isRiskLimitApplicable,								");
			insQry.append("		limitType,											");
			insQry.append("		updatedBy,							                ");
			insQry.append("		updatedUlId,							                ");
			insQry.append("		updatedDate, limitCountryCode, limitCurrencyCode)	");
			insQry.append("	     VALUES ( ?, ?, 'U', ?, ?, ?, ?, ?, ?,?,			");
			insQry.append("		?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " + currentdatetime + " , ? , ? ) ");									

			params.add(groupRiskLimitId);
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(1));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(2));//sendCountryCode
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(3));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(6));//recvCountryCode
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(7));//sendModeCode
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(4));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(5));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(9));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(11));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(12));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(13));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(14));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(15));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(16));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(17));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(18));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(19));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(20));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(21));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(22));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(23));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(24));
			paramTypes.add(0);	
			params.add((String)groupcontactInfo.get(25));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(26));
			paramTypes.add(0);
			//params.add((String)groupcontactInfo.get(0));
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(27));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(28));
			paramTypes.add(0);
			
			Logger.log("addGroupRiskLimitRules()   insQry : " + insQry + "  \n params :"  + params, "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO,(String)groupcontactInfo.get(1));

			try 
			{				
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupcontactInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addGroupRiskLimitRules()", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL, (String)groupcontactInfo.get(1));
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupRiskLimitRules()", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL, (String)groupcontactInfo.get(1));
			insertResult = -1;
		}

		finally
		{
			params       = null;
			paramTypes   = null;
			insQry       = null;
		}	

		return insertResult;
	} 	
	
	public int modifyGroupRiskChecker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                          = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		              = null;
		ArrayList<Integer> paramTypes	              = null;
		StringBuffer updQry		                      = new StringBuffer();
		StringBuffer delQry		                      = new StringBuffer();
		int insertResult		                      = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)grpCtryCurrencyInfo.get(1));

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+3)
			{
				//Logger.log("X : "+ x + " -     " + (String)grpCtryCurrencyInfo.get(x+1), "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);

				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("N"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupRiskLimitRules 	");
					delQry.append("	WHERE 								");
					delQry.append("		groupRiskLimitId	= ?			");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete : "+ delQry.toString() +  "  \n  params : "  + params , "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);
				}
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupRiskLimitRules 	");
					delQry.append("	WHERE 								");
					delQry.append("		groupRiskLimitId	= (SELECT groupRiskLimitId FROM GroupRiskLimitRules WHERE groupRiskLimitId = ? AND recordStatus = 'U')			");
					delQry.append("	AND	recordStatus		= 'A'		");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupRiskLimitRules SET		");
					updQry.append("		recordStatus		= 'A',		");
					//updQry.append("		updatedBy			= ? ,		");
					//updQry.append("		updatedDate			= " + currentdatetime + ",");
					updQry.append("		authorizedBy		= ? ,		");
					updQry.append("		authorizedUlId		= ? ,		");
					updQry.append("		authorizedDate		= " + currentdatetime + "	");
					updQry.append("	WHERE 								");
					updQry.append("		groupRiskLimitId	= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");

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

					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);
				}				
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupFee", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupFee", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
			insertResult = -1;
		}
		finally
		{
			delQry          = null;
			updQry          = null;
			quries	        = null;
			params          = null;
			paramTypes      = null;
			paramsList      = null;
			paramTypesList  = null;
		}

		return insertResult;
	} 
	
	public ArrayList getGroupRiskLimitRules(ArrayList riskData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									    ");
		query.append(" 		 a.groupRiskLimitId,				    ");
		query.append("       a.groupId,							    ");
		query.append("       a.recordStatus,					    ");
		query.append("       a.sendCountryCode,					    ");
		query.append("       a.sendCurrencyCode,				    ");
		query.append("       a.recvCountryCode,					    ");
		query.append("       a.recvCurrencyCode,				    ");
		query.append("       a.sendModeCode,					    ");
		query.append("       a.programCode,					        ");
		query.append("       a.roleId,							    ");
		query.append("       a.minTxnLimit,						    ");
		query.append("       a.maxTxnLimit,						    ");
		query.append("       a.txnAmtDailyLimit,				    ");
		query.append("       a.dailyTxnNoLimit,			            ");
		query.append("       a.txnAmtWeeklyLimit,				    ");
		query.append("       a.weeklyTxnNoLimit,				    ");
		query.append("       a.txnAmtMonthlyLimit,				    ");
		query.append("       a.MonthlyTxnNoLimit,				    ");
		query.append("       a.txnAmtQuarterlyLimit,			    ");
		query.append("       a.QuarterlyTxnNoLimit,				    ");
		query.append("       a.txnAmtHalfyearlyLimit,			    ");
		query.append("       a.halfyearlyTxnNoLimit,			    ");
		query.append("       a.txnAmtAnnualLimit,				    ");
		query.append("       a.annualTxnNoLimit,				    ");
		query.append("       a.isRiskLimitApplicable,			    ");
		query.append("       a.updatedBy,						    "); //25
		query.append("       a.updatedDate,						    ");
		query.append("       a.authorizedBy,					    ");
		query.append("       a.authorizedDate,					    ");
		query.append("       b.roleName,						    ");
		query.append("       b.roleType, 						    ");
		query.append("       a.limitType,							");//31
		query.append("       a.limitCountryCode,					");//32
		query.append("       a.limitCurrencyCode					");//33
		query.append(" FROM 									    ");
		query.append(" 		GroupRiskLimitRules a,					");
		query.append(" 		role_mst b							    ");
		query.append(" WHERE 									    ");
		query.append(" 		a.roleId = b.roleId 				    ");
	  //query.append(" AND	a.isActive			= 'Y'			    ");
		query.append(" AND	a.groupId			= ?				    ");
		query.append(" AND	a.sendCountryCode	= ?				    ");
		query.append(" AND	a.sendCurrencyCode	= ?				    ");
		query.append(" AND	a.sendModeCode		= ?				    ");
		query.append(" AND	a.programCode		= ?				    ");
		query.append(" AND	a.recvCountryCode	= ?					");
		query.append(" AND	a.recvCurrencyCode	= ?					");
		query.append(" ORDER BY a.groupRiskLimitId, a.recordStatus  ");

		params.add(riskData.get(0));
		paramTypes.add(0);
		params.add(riskData.get(1));
		paramTypes.add(0);
		params.add(riskData.get(2));
		paramTypes.add(0);
		params.add(riskData.get(3));
		paramTypes.add(0);
		params.add(riskData.get(4));
		paramTypes.add(0);
		params.add(riskData.get(5));
		paramTypes.add(0);
		params.add(riskData.get(6));
		paramTypes.add(0);

		try
		{
			Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO, (String)riskData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)riskData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL, (String)riskData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupRiskLimitRulesForAmount(ArrayList riskData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									    ");
		query.append(" 		 a.groupRiskLimitId,				    ");
		query.append("       a.groupId,							    ");
		query.append("       a.recordStatus,					    ");
		query.append("       a.sendCountryCode,					    ");
		query.append("       a.sendCurrencyCode,				    ");
		query.append("       a.recvCountryCode,					    ");
		query.append("       a.recvCurrencyCode,				    ");
		query.append("       a.sendModeCode,					    ");
		query.append("       a.programCode,					        ");
		query.append("       a.roleId,							    ");
		query.append("       a.minTxnLimit,						    ");
		query.append("       a.maxTxnLimit,						    ");
		query.append("       a.txnAmtDailyLimit,				    ");
		query.append("       a.dailyTxnNoLimit,			            ");
		query.append("       a.txnAmtWeeklyLimit,				    ");
		query.append("       a.weeklyTxnNoLimit,				    ");
		query.append("       a.txnAmtMonthlyLimit,				    ");
		query.append("       a.MonthlyTxnNoLimit,				    ");
		query.append("       a.txnAmtQuarterlyLimit,			    ");
		query.append("       a.QuarterlyTxnNoLimit,				    ");
		query.append("       a.txnAmtHalfyearlyLimit,			    ");
		query.append("       a.halfyearlyTxnNoLimit,			    ");
		query.append("       a.txnAmtAnnualLimit,				    ");
		query.append("       a.annualTxnNoLimit,				    ");
		query.append("       a.isRiskLimitApplicable,			    ");
		query.append("       a.updatedBy,						    "); //25
		query.append("       a.updatedDate,						    ");
		query.append("       a.authorizedBy,					    ");
		query.append("       a.authorizedDate,					    ");
		query.append("       b.roleName,						    ");
		query.append("       b.roleType, 						    ");
		query.append("       a.limitType,							");//31
		query.append("       a.limitCountryCode,					");//32
		query.append("       a.limitCurrencyCode					");//33
		query.append(" FROM 									    ");
		query.append(" 		GroupRiskLimitRules a,					");
		query.append(" 		role_mst b							    ");
		query.append(" WHERE 										"); 
		query.append("			?									");
		query.append(" BETWEEN a.minTxnLimit AND a.maxTxnLimit		");
		query.append(" AND	a.roleId = b.roleId 				    ");
		query.append(" AND	a.groupId			= ?				    ");
		query.append(" AND	a.sendCountryCode	= ?				    ");
		query.append(" AND	a.sendCurrencyCode	= ?				    ");
		query.append(" AND	a.recvCountryCode	= ?					");
		query.append(" AND	a.recvCurrencyCode	= ?					");
		query.append(" AND	a.sendModeCode		= ?				    ");
		query.append(" AND	a.programCode		= ?				    ");
		query.append(" AND	a.roleId 			= ?				    ");
		query.append(" ORDER BY a.groupRiskLimitId, a.recordStatus  ");

		double amount		= Double.parseDouble(""+riskData.get(8));

		params.add(amount);
		paramTypes.add(4);
		
		params.add(riskData.get(0));
		paramTypes.add(0);
		params.add(riskData.get(1));
		paramTypes.add(0);
		params.add(riskData.get(2));
		paramTypes.add(0);
		params.add(riskData.get(3));
		paramTypes.add(0);
		params.add(riskData.get(4));
		paramTypes.add(0);
		params.add(riskData.get(5));
		paramTypes.add(0);
		params.add(riskData.get(6));
		paramTypes.add(0);
		params.add(riskData.get(7));
		paramTypes.add(0);

		try
		{
			Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO, (String)riskData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)riskData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupRiskLimitRulesForAmount", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL, (String)riskData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupRiskLimitRules(ArrayList grpCtryCurrencyInfo)
	{    
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)grpCtryCurrencyInfo.get(1));
		
		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+21)
			{
				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  GroupRiskLimitRules 	");
					insQry.append("			 (groupRiskLimitId, 		");
					insQry.append("		      groupId,					");
					insQry.append("		      recordStatus,				");
					insQry.append("		      sendCountryCode,			");
					insQry.append("		      sendCurrencyCode,			");
					insQry.append("		      recvCountryCode,			");
					insQry.append("		      recvCurrencyCode,			");
					insQry.append("		      sendModeCode,				");
					insQry.append("		      programCode,				");
					insQry.append("		      roleId,					");
					insQry.append("		      minTxnLimit,				");
					insQry.append("		      maxTxnLimit,				");
					insQry.append("		      txnAmtDailyLimit,			");
					insQry.append("		      dailyTxnNoLimit,			");
					insQry.append("		      txnAmtWeeklyLimit,		");
					insQry.append("		      weeklyTxnNoLimit,			");
					insQry.append("		      txnAmtMonthlyLimit,		");
					insQry.append("		      monthlyTxnNoLimit,		");
					insQry.append("		      txnAmtQuarterlyLimit,		");
					insQry.append("		      quarterlyTxnNoLimit,		");
					insQry.append("		      txnAmtHalfyearlyLimit,	");
					insQry.append("		      halfyearlyTxnNoLimit,		");
					insQry.append("		      txnAmtAnnualLimit,		");
					insQry.append("		      annualTxnNoLimit,			");
					insQry.append("		      isRiskLimitApplicable,	");
					insQry.append("		      limitType,				");
					insQry.append("		      limitCountryCode,			");
					insQry.append("		      limitCurrencyCode,		");
					insQry.append("		      updatedBy,				");
					insQry.append("		      updatedUlId,				");
					insQry.append("		      updatedDate,				");
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate)			");
					insQry.append("		      (							");
					insQry.append("		SELECT 							");
					insQry.append("			  groupRiskLimitId, 		");
					insQry.append("		      groupId,					");
					insQry.append("		      'U',						");
					insQry.append("		      sendCountryCode,			");
					insQry.append("		      sendCurrencyCode,			");
					insQry.append("		      recvCountryCode,			");
					insQry.append("		      recvCurrencyCode,			");
					insQry.append("		      sendModeCode,				");
					insQry.append("		      programCode,				");
					insQry.append("		      roleId,					");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      " + currentdatetime + ",				");
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate			");
					insQry.append("		FROM							");
					insQry.append("			  GroupRiskLimitRules		");
					insQry.append("		WHERE							");		
			        insQry.append("		groupRiskLimitId	= ?	)		");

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
					params.add((String)grpCtryCurrencyInfo.get(x+12));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+13));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+14));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+15));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+16));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+17));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+18));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+19));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+20));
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

					//Logger.log("modifyGroupRiskLimitRules : "+ insQry.toString() +  "  \n  params : "  + params , "RGGroupRisk.java", "GroupRisk", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupRiskLimitRules SET			");
					updQry.append("		minTxnLimit			     = ? ,	    ");
					updQry.append("		maxTxnLimit				 = ? ,		");
					updQry.append("		txnAmtDailyLimit		 = ? ,		");
					updQry.append("		dailyTxnNoLimit          = ? ,		");
					updQry.append("		txnAmtWeeklyLimit		 = ? ,		");
					updQry.append("		weeklyTxnNoLimit	     = ? ,		");
					updQry.append("		txnAmtMonthlyLimit		 = ? ,		");
					updQry.append("		MonthlyTxnNoLimit		 = ? ,		");
					updQry.append("		txnAmtQuarterlyLimit	 = ? ,		");
					updQry.append("		QuarterlyTxnNoLimit		 = ? ,		");
					updQry.append("		txnAmtHalfyearlyLimit	 = ? ,		");
					updQry.append("		halfyearlyTxnNoLimit	 = ? ,		");
					updQry.append("		txnAmtAnnualLimit		 = ? ,		");
					updQry.append("		annualTxnNoLimit		 = ? ,		");
					updQry.append("		isRiskLimitApplicable	 = ? ,		");
					updQry.append("		limitType				 = ? ,		");
					updQry.append("		limitCountryCode		 = ? ,		");
					updQry.append("		limitCurrencyCode		 = ? ,		");
					updQry.append("		updatedBy			     = ? ,		");
					updQry.append("		updatedUlId			     = ? ,		");
					updQry.append("		updatedDate			     = " + currentdatetime + " ");	
					updQry.append("	  WHERE 								");
					updQry.append("		groupRiskLimitId	     = ?		");
					updQry.append("	AND	recordStatus		     = 'U'		");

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
					params.add((String)grpCtryCurrencyInfo.get(x+12));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+13));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+14));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+15));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+16));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+17));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+18));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+19));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+20));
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

					//Logger.log("modifyGroupRiskLimitRules : "+ updQry.toString() +  "  \n  params : "  + params , "RGGroupRisk.java", "GroupRisk", null, Logger.INFO);
				}
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupRiskLimitRules", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupRiskLimitRules", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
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
	
	public TransactionDataObj computeRiskLimit(TransactionDataObj txnObj) {
		
		Logger.log("\n 881 txnObj : getLimitCountryCode : "+txnObj.getLimitCountryCode() +" :: SendCountryCode :"+txnObj.getSendCountryCode() + " txnObj.getExRateMdIdentifier(): " + txnObj.getExRateMdIdentifier(), "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
		
		String idExRateMdAPI = txnObj.getExRateMdIdentifier();
		if (idExRateMdAPI == null || idExRateMdAPI.trim().isEmpty() || !"ExRateMdAPI".equalsIgnoreCase(idExRateMdAPI)) {
			
			
		txnObj = getRiskLimitRules(txnObj); 
		
		//xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx START OF CALCULATE LIMIT SEND AMOUNT xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
		
		//commented by yashashree for rate error debugging
		//if(!txnObj.getSendCountryCode().equals(txnObj.getLimitCountryCode()) && "ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
		if("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
		{

			GroupCurrencyRateController grcCntrl = new GroupCurrencyRateController();
			String countryCodeUS = "US", currencyCodeUS = "USD", conversionRateUS = "0.00",programCode="";
			//double conversionRate1 = 0.00, sendAmountUS = 0.00, txnLimitAmount = 0.00, conversionRateUSD = 0.00;
			
			BigDecimal conversionRate1 = new BigDecimal(0.00);
			BigDecimal sendAmountUS = new BigDecimal(0.00);
			BigDecimal txnLimitAmount = new BigDecimal(0.00);
			BigDecimal conversionRateUSD = new BigDecimal(0.00);
			
			ArrayList result = new ArrayList();
			ArrayList insertResult = new ArrayList();
			int txnLimitResult = 0;		
			
			programCode = (txnObj.getProgramCode() == null || txnObj.getProgramCode().isEmpty())  ? "FER" : txnObj.getProgramCode();

			ArrayList<Object> data = new ArrayList<>();

			data.add(txnObj.getSendGroupId());                // 0
			data.add(txnObj.getSendCountryCode());            // 1
			data.add(txnObj.getSendCurrencyCode());           // 2
			data.add(txnObj.getRecvCountryCode());            // 3
			data.add(txnObj.getRecvCurrencyCode());           // 4
			data.add(txnObj.getReceiveModeCode());             // 5
			data.add(txnObj.getSendRoleId());                  // 6
			data.add(txnObj.getProcessingPartner());           // 7
			data.add(txnObj.getTransactionDestinationAmount()); // 8
			data.add("" + txnObj.getTotalSpread());             // 9
			data.add(programCode);                 				// 10

			if("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
			data.add(txnObj.getRecvAgencyId());                            // 11
			data.add(txnObj.getReceiveModeCode());                            // 12
			data.add("CIP"); //13
	    	data.add("MAX"); //14
	    	data.add("2");  //15
			}
			Logger.log("\n *** Before Entering USDSenderExchangeRate :"+ data, "API_Transactions.java","RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			
			try 
			{
				//result = grcCntrl.getExchangeRate(txnObj.getSendGroupId(),txnObj.getLimitCountryCode(),txnObj.getLimitCurrencyCode(),txnObj.getSendCountryCode(),txnObj.getSendCurrencyCode(),"CIP","FDA","MAX","2");
			//	result = grcCntrl.getUSDSenderExchangeRate(txnObj.getSendGroupId(),txnObj.getSendCountryCode(),txnObj.getSendCurrencyCode(),txnObj.getRecvCountryCode(),txnObj.getRecvCurrencyCode(),"CIP",programCode,"MAX","2");
				result = grcCntrl.getUSDSenderExchangeRate(data);
				
				Logger.log("\n *** 913 Inside ALN getExchangeRate  :"+result.toString()+"\n LimitCountryCode:- "+txnObj.getLimitCountryCode()+"\n LimitCurrencyCode:-"+txnObj.getLimitCurrencyCode()+"\n Result Size:-"+result.size()
				+"\n Recv-Country:-"+txnObj.getRecvCountryCode()+" ,Recv-Currency:-"+txnObj.getRecvCurrencyCode()+"\n Send-Country Code:-"+txnObj.getSendCountryCode()+", Send-Currency Code:-"+txnObj.getSendCurrencyCode()+"\n Program Code:-"+programCode, "API_Transactions.java","RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in ALN getGroupConversionRate()", "API_Transactions.java","GroupRiskLimit_outward", t, Logger.CRITICAL);
			}

			if(result != null && result.size() > 0)
			{
				conversionRateUS = ((String [])result.get(0))[0];
				//String totalSpread = ((String [])result.get(0))[5];
				//conversionRateUS = String.valueOf(Double.parseDouble(conversionRateUS) - (Double.parseDouble(conversionRateUS) * Double.parseDouble(totalSpread)));
			
				Logger.log("\n *** 927 Inside ALN Transaction conversionRateUS :"+conversionRateUS
						+ " getConvSendAmount : " + txnObj.getConvSendAmount() + " txnObj: "+ txnObj.toString() , "API_Transactions.java","RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
				
				Logger.log("\n 933 Inside ALN Transaction conversionRateUS :"+  txnObj.getEnteredAmount()
				 + " " + txnObj.getInterimSendAmount() + " " + txnObj.getLimitSendAmount() + " " + txnObj.getTransactionAmount()
				 + " " + txnObj.getTransactionNetAmount()  
				 , "API_Transactions.java","RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());

				
				conversionRate1 = new BigDecimal(""+txnObj.getNetConversionRate());
				conversionRateUSD = new BigDecimal(conversionRateUS).setScale(txnObj.getExchnageRateDecimals(), txnObj.getExRateRoundingOption());;
				sendAmountUS = new BigDecimal(""+txnObj.getTransactionAmount()); 

				//txnLimitAmount = (conversionRate1/conversionRateUSD)*sendAmountUS;,
				//txnLimitAmount = (conversionRate1.divide(conversionRateUSD,txnObj.getSendAmtDecimals(),txnObj.getSendAmtRoundingOption())).multiply(sendAmountUS); //change by yashsashree for rate issue AC-1618
				
				//txnLimitAmount = new BigDecimal(""+txnLimitAmount).setScale(txnObj.getSendAmtDecimals(), txnObj.getSendAmtRoundingOption()); //change by yashsashree for rate issue AC-1618
				Logger.log("\n *** 941 Inside ALN Transaction sendAmountUS :"+sendAmountUS + " conversionRateUSD: "+ conversionRateUSD , "API_Transactions.java","RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());

				txnLimitAmount = sendAmountUS.multiply(conversionRateUSD);
				BigDecimal txnSendAmountBD = txnLimitAmount.setScale(4, RoundingMode.HALF_UP);
				
				txnObj.setLimitConversionRate(conversionRateUSD.toPlainString());
				txnObj.setLimitSendAmount(txnSendAmountBD.toPlainString());
				
				Logger.log("\n *** Inside ALN 942 conversionRateUSD :"+conversionRateUSD.toPlainString() + "\n txnLimitSendAmount :"+txnLimitAmount.toPlainString() + " :: txnSendAmountBD :"+txnSendAmountBD.toPlainString()+" getLimitConversionRate :"+txnObj.getLimitConversionRate()+ "\n getLimitSendAmount :"+txnObj.getLimitSendAmount() , "API_Transactions.java","RiskLimitRules_newlog", null, Logger.INFO,txnObj.getSendGroupId());

			}
		
		}
		//xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx END OF CALCULATE LIMIT SEND AMOUNT xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
		Logger.log("\n 955 isRiskLimitDefine :"+ isRiskLimitDefine, "API_Transactions.java","RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
		if(isRiskLimitDefine)
		{
			if(null != txnObj.getLimitWithFee() && "Y".equals(txnObj.getLimitWithFee()))
			{
				if(null != txnObj.getLimitSendAmount() && !"".equals(txnObj.getLimitSendAmount()))
				{
					transactionAmt = Double.parseDouble(txnObj.getLimitSendAmount());
					
					//txnObj.setLimitSendAmount("");
				}
				else
				{
					transactionAmt = Double.parseDouble(txnObj.getTransactionAmount());
				}
			}
			else
			{
				transactionAmt = Double.parseDouble(txnObj.getTransactionAmount());
			}
			
			//Logger.log("transactionAmt : "+transactionAmt, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);

			txnObj.setRiskLmtMinTxnLimit(""+riskLmtMinTxnLimit);
			txnObj.setRiskLmtMaxTxnLimit(""+riskLmtMaxTxnLimit);
			
			if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()) && "IN".equalsIgnoreCase(txnObj.getSendCountryCode()) && !"INR".equalsIgnoreCase(txnObj.getLimitCurrencyCode()))
			{
				try
				{
					Transactions txnserObj = new Transactions();
					Map<String, String> rateData = new HashMap<String, String>();
					
					rateData.put("groupId", txnObj.getSendGroupId());
					rateData.put("sendCountryCode", txnObj.getSendCountryCode());
					rateData.put("sendCurrencyCode", txnObj.getSendCurrencyCode());
					rateData.put("recvAmount", ""+transactionAmt);
					rateData.put("CONVERSIONRATEAPPLIED", "");
					rateData.put("sendModeCode",txnObj.getSendModeCode());
					rateData.put("programCode", txnObj.getProgramCode());
					rateData.put("recvCountryCode",txnObj.getLimitCountryCode());
					rateData.put("recvCurrencyCode", txnObj.getLimitCurrencyCode());
						
					HashMap<String, String> convData = txnserObj.getConveratedRate(rateData);
						
					if(null != convData && convData.size() > 0)
					{
						transactionAmt = Double.valueOf((String)convData.get("txnLimitAmount") == null ? "0" : (String)convData.get("txnLimitAmount"));
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in calling method getConveratedRate", "API_Transactions.java","RiskLimitRules_outward", t, Logger.CRITICAL,txnObj.getSendGroupId());
				}
				
				/*
				GroupCurrencyRateController grcCntrl = new GroupCurrencyRateController();
		        String conversionRateUS = "0.00", totalSpread = "0.00", currRateFlatPercFlag = "";
				
				ArrayList result = new ArrayList();
				Double equiUSDTxnAmt = 0.00;
				
				try 
				{
					result = grcCntrl.getExchangeRate(txnObj.getSendGroupId(),txnObj.getSendCountryCode(),txnObj.getSendCurrencyCode(),txnObj.getLimitCountryCode(),txnObj.getLimitCurrencyCode(),txnObj.getSendModeCode(),txnObj.getProgramCode(),"MAX","2");
				} 
				catch (Throwable t) 
				{
					Logger.log("Error in method getExchangeRate", "API_Transactions.java","RiskLimitRules_outward", t, Logger.CRITICAL,txnObj.getSendGroupId());
				}

				Logger.log("result : " + result.size() + " : transactionAmt : " + transactionAmt, "RiskLimitRules.java","RiskLimitRules_outward", null, Logger.INFO,txnObj.getSendGroupId());
				
				if(result != null && result.size() > 0)
				{
					try
					{
						conversionRateUS		= ((String [])result.get(0))[0] == null ? "0.00" : ((String [])result.get(0))[0];
						totalSpread				= ((String [])result.get(0))[5] == null ? "0.00" : ((String [])result.get(0))[5];
						currRateFlatPercFlag	= ((String [])result.get(0))[6] == null ? "" : ((String [])result.get(0))[6];
					
						Logger.log("else US conversionRateUS : " + conversionRateUS + " :: totalSpread :: " + totalSpread + " :: currRateFlatPercFlag :: " + currRateFlatPercFlag, "API_Transactions.java","RiskLimitRules_outward", null, Logger.INFO,txnObj.getSendGroupId());
						
						if(null != currRateFlatPercFlag && "F".equalsIgnoreCase(currRateFlatPercFlag))
						{
							conversionRateUS = ""+(Double.parseDouble("" +conversionRateUS) + Double.parseDouble("" +totalSpread));
						}
						else
						{
							conversionRateUS = ""+(Double.parseDouble("" + conversionRateUS) + (Double.parseDouble("" + conversionRateUS) * Double.parseDouble("" + totalSpread)));
						}
						
						Logger.log("calculated conversionRateUS : " + conversionRateUS, "API_Transactions.java","RiskLimitRules_outward", null, Logger.INFO,txnObj.getSendGroupId());
						
						if(null != conversionRateUS && !"".equals(conversionRateUS))
						{
							equiUSDTxnAmt = transactionAmt / Double.parseDouble("" +conversionRateUS);
							
							Logger.log("equiUSDTxnAmt : " + equiUSDTxnAmt, "API_Transactions.java","RiskLimitRules_outward", null, Logger.INFO,txnObj.getSendGroupId());
							
							if(equiUSDTxnAmt > 0)
								transactionAmt = Double.valueOf(formatter.format(equiUSDTxnAmt)); 
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error in method getExchangeRate", "API_Transactions.java","RiskLimitRules_outward", t, Logger.CRITICAL,txnObj.getSendGroupId());
					}
				}*/
			}
			
			Logger.log("\n 1072 final transactionAmt : " + transactionAmt + " >= riskLmtMinTxnLimit " + riskLmtMinTxnLimit + " transactionAmt " + transactionAmt +  " <= riskLmtMaxTxnLimit " + riskLmtMaxTxnLimit, "API_Transactions.java","RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			
			if(transactionAmt >= riskLmtMinTxnLimit && transactionAmt <= riskLmtMaxTxnLimit)
			{			
				isAmountInRange = true; //transaction amount is between min and max transaction limits defined by Risk Limit Rules
				Logger.log("\n 1077 isAmountInRange: " + isAmountInRange  , "API_Transactions.java","RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			}
			else 
			{
				isAmountInRange = false; //transaction amount is not between min and max transaction limits defined by Risk Limit Rules
				
				Logger.log("\n 1083 isAmountInRange : " + isAmountInRange + "\n To Be deleted for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "] isRiskLimitDefine : " + isRiskLimitDefine + "  transactionAmt : " + transactionAmt + " riskLmtMinTxnLimit : "  +riskLmtMinTxnLimit + "  riskLmtMaxTxnLimit :" + riskLmtMaxTxnLimit + " isAmountInRange : "+ isAmountInRange + " getEquivalentUSDAmount :" + txnObj.getEquivalentUSDAmount(), "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
				
				isRiskLimitCompatible = false;
				isSenderRiskLimitCompatible = false;  // added by robin for risk Limit flag issue(15th Sept 2025)
				riskLimitErrCode = "RLERR1002";
				
				String language = SQLRepository.getDBLanguage(txnObj.getSendGroupId()); 
				
				if("IN".equalsIgnoreCase(txnObj.getSendCountryCode()) && !"INR".equalsIgnoreCase(txnObj.getLimitCurrencyCode()))
					riskLimitErrMsg = java.text.MessageFormat.format(EnvProperties.getMessage("constraint.dailyLimits.violated_"+txnObj.getSendGroupId(),language), txnObj.getLimitCurrencyCode(), formatter.format(Double.parseDouble(""+riskLmtMinTxnLimit)), formatter.format(Double.parseDouble(""+riskLmtMaxTxnLimit)));
				else
					riskLimitErrMsg = "As per our standard policy, you can send an amount between "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+riskLmtMinTxnLimit)) + " - "+ formatter.format(Double.parseDouble(""+riskLmtMaxTxnLimit));
				
				if("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
					riskLimitErrMsg = "As per our standard policy, you can send an amount between USD " + formatter.format(Double.parseDouble(""+riskLmtMinTxnLimit)) + " - "+ formatter.format(Double.parseDouble(""+riskLmtMaxTxnLimit));
					riskLimitErrCode = "RLERR1001";
				}
						
				riskLimitErrParam.put("riskLmtMinTxnLimit", riskLmtMinTxnLimit);
				riskLimitErrParam.put("riskLmtMaxTxnLimit", riskLmtMaxTxnLimit);
				Logger.log("\n 1100 riskLimitErrCode : " + riskLimitErrCode + " riskLimitErrMsg : " + riskLimitErrMsg , "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			}
			
			Logger.log("\n 1103 isAmountInRange : " + isAmountInRange + " txnObj.getSendUserId() : "+ txnObj.getSendUserId() + " txnObj.getCalculationFlowIndentifer():"+ txnObj.getCalculationFlowIndentifer() , "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			
			if(isAmountInRange)
			{
				if(txnObj.getSendLoginId().equals("DUMMYLOGINID") && txnObj.getSendUserId().equals("DUMMYUSERID")) //For Quick transfer calculation
				{
					isSenderRiskLimitCompatible = true;			
				}
				else
				{
					if("ALN".equals(txnObj.getSendGroupId()) && "EXCHANGERATE".equals(txnObj.getCalculationFlowIndentifer()))
					{
						// No need to check further compilance limit
						Logger.log("\n 1116. ", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
					}
					else
					{	
						Logger.log("\n 1122. ", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
						if("ALN".equals(txnObj.getSendGroupId()))
						{
							isRiskLimitCompatible = true ;							
							isSenderRiskLimitCompatible = true;
						}
						getSenderLimitData(txnObj);

						checkSenderRiskLimits(txnObj);
						Logger.log("\n 1126. txnObj.isGlobalRiskLimitApplicable() : " + txnObj.isGlobalRiskLimitApplicable(), "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
						
						if(txnObj.isGlobalRiskLimitApplicable() && !"ALN".equals(txnObj.getSendGroupId()))
						{
							checkSenderOccupationRiskLimits(txnObj);//checkSenderOccupationRiskLimits
						}
						Logger.log("\n 1132" , "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
					}
				}

				Logger.log("\n 1132 isSenderRiskLimitCompatible: " + isSenderRiskLimitCompatible , "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
				if(isSenderRiskLimitCompatible)
				{
					isRiskLimitCompatible = true;					
				}

			}
		}
		else
		{
			isRiskLimitCompatible = false;
			riskLimitErrCode = "RLERR1001";
			riskLimitErrMsg = "Risk Limit Not Define.";
			Logger.log("\n 1149 Global / Customer Risk Limit not Define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING,txnObj.getSendGroupId());
		}

		if("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
		{
			Logger.log("\n 1154 In computeRiskLimit **** riskLimitErrCode :: "+riskLimitErrCode+" isRiskLimitDefine :"+isRiskLimitDefine+ "\n isRiskLimitCompatible :"+isRiskLimitCompatible, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
		}
		
		txnObj.setRiskLimitCompatible(isRiskLimitCompatible);
	
		txnObj.setSenderRiskLimitCompatible(isSenderRiskLimitCompatible);
		txnObj.setAmountInRange(isAmountInRange);
		txnObj.setRiskLimitDefine(isRiskLimitDefine);

		if(!riskLimitErrCode.equals(""))
		{	
			txnObj.setTxnErrCode(riskLimitErrCode);
			txnObj.setTxnErrMsg(riskLimitErrMsg);
			txnObj.setTxnErrParam(riskLimitErrParam);
		}

		Logger.log("\n 1170 " + (txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Risk Limit Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Is Global Risk Limit Flag : " + txnObj.isGlobalRiskLimitApplicable() + "\n"
			+ "Is Risk Limit Applicable : " + isRiskLimitApplicable + "\n"
			+ "Is Risk Limit Compatible : " + txnObj.isRiskLimitCompatible() + "\n"
			+ "Is Sender Risk Limit Compatible : " + txnObj.isSenderRiskLimitCompatible() + "\n"
			+ "Is Txn amount in Range : " + txnObj.isAmountInRange() + "\n"
			+ "Is Risk Limit Define (Global / Customer) : " + txnObj.isRiskLimitDefine() + "\n"
			+ "Risk Limit Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Risk Limit Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Risk Limit Error Param : " + txnObj.getTxnErrParam() + "\n"
			+ "Sender Risk Limit Flag :" + txnObj.getSenderRiskLimit() + "\n"
			, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING,txnObj.getSendGroupId());
	}
		return txnObj;
	}


	public TransactionDataObj getRiskLimitRules(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		isRiskLimitDefine 				= false;
		
		limitApplicableFlag = checkLimitApplicableFlag(txnObj.getSendGroupId());
		
		limitCheckOn = checkLimitCheckFlag(txnObj.getSendGroupId());
		
		
		Logger.log("\n 11180 inside getRiskLimitRules:: limitApplicableFlag : " + limitApplicableFlag +  " limitCheckOn:  " + limitCheckOn + " txnObj.getSendUserId() :"+ txnObj.getSendUserId(), "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());

		if(!"DUMMYUSERID".equals(txnObj.getSendUserId()))
		{
			if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
			{
				query.append(" SELECT							");  
				query.append("		groupCustRiskLimitId,		"); 
				query.append("		roleId,						"); 
				query.append("		minTxnLimit,				"); 
				query.append("		maxTxnLimit,				"); 
				query.append("		txnAmtDailyLimit,			"); 
				query.append("		dailyTxnNoLimit,			"); //5
				query.append("		txnAmtWeeklyLimit,			"); 
				query.append("		weeklyTxnNoLimit,			"); 
				query.append("		txnAmtMonthlyLimit,			"); 
				query.append("		monthlyTxnNoLimit,			"); 
				query.append("		txnAmtQuarterlyLimit,		"); //10
				query.append("		quarterlyTxnNoLimit,		"); 
				query.append("		txnAmtHalfyearlyLimit,		"); 
				query.append("		halfyearlyTxnNoLimit,		"); 
				query.append("		txnAmtAnnualLimit,			"); 
				query.append("		annualTxnNoLimit,			"); //15
				query.append("		isRiskLimitApplicable,		"); 
				query.append("		allowResetFlag,				"); 
				query.append("		limitType,					");
				query.append("		limitCountryCode,			");
				query.append("		limitCurrencyCode			");
				query.append(" FROM 							"); 
				query.append(" 		GroupCustomerRiskLimitRules	"); 
				query.append(" WHERE 							"); 
				query.append("		groupId			in ("+txnObj.getSendAllGroupIds()+")	"); 
				query.append(" AND	userId			in ("+txnObj.getSendAllUserIds()+")		");
				query.append(" AND	recordStatus		= 'A'	");
				query.append(" AND	sendCountryCode		= ?		");
				query.append(" AND	sendCurrencyCode	= ?		");
				//query.append(" AND	recvCountryCode		= ?		");
				//query.append(" AND	recvCurrencyCode	= ?		");
				//query.append(" AND	sendModeCode		= ?		");
				//query.append(" AND	programCode			= ?		");
				query.append(" AND	roleId				= ?		");
				query.append(" AND	isActive			= 'Y'	");
					
				/*params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);*/
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getSendCurrencyCode());
				paramTypes.add(0);
				/*params.add(txnObj.getRecvCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCurrencyCode());
				paramTypes.add(0);
				params.add(txnObj.getSendModeCode());
				paramTypes.add(0);
				params.add(txnObj.getProgramCode());
				paramTypes.add(0);*/
				params.add(txnObj.getSendRoleId());
				paramTypes.add(0);
			}
			else
			{
				query.append(" SELECT							");  
				query.append("		groupCustRiskLimitId,		"); 
				query.append("		roleId,						"); 
				query.append("		minTxnLimit,				"); 
				query.append("		maxTxnLimit,				"); 
				query.append("		txnAmtDailyLimit,			"); 
				query.append("		dailyTxnNoLimit,			"); //5
				query.append("		txnAmtWeeklyLimit,			"); 
				query.append("		weeklyTxnNoLimit,			"); 
				query.append("		txnAmtMonthlyLimit,			"); 
				query.append("		monthlyTxnNoLimit,			"); 
				query.append("		txnAmtQuarterlyLimit,		"); //10
				query.append("		quarterlyTxnNoLimit,		"); 
				query.append("		txnAmtHalfyearlyLimit,		"); 
				query.append("		halfyearlyTxnNoLimit,		"); 
				query.append("		txnAmtAnnualLimit,			"); 
				query.append("		annualTxnNoLimit,			"); //15
				query.append("		isRiskLimitApplicable,		"); 
				query.append("		allowResetFlag,				"); 
				query.append("		limitType,					");
				query.append("		limitCountryCode,			");
				query.append("		limitCurrencyCode			");
				query.append(" FROM 							"); 
				query.append(" 		GroupCustomerRiskLimitRules	"); 
				query.append(" WHERE 							"); 
				query.append("		groupId				= ?		"); 
				query.append(" AND	userId				= ?		");
				query.append(" AND	recordStatus		= 'A'	");
				query.append(" AND	sendCountryCode		= ?		");
				query.append(" AND	sendCurrencyCode	= ?		");
				query.append(" AND	recvCountryCode		= ?		");
				query.append(" AND	recvCurrencyCode	= ?		");
				query.append(" AND	sendModeCode		= ?		");
				query.append(" AND	programCode			= ?		");
				query.append(" AND	roleId				= ?		");
				query.append(" AND	isActive			= 'Y'	");
					
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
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
				params.add(txnObj.getSendRoleId());
				paramTypes.add(0);
			}
	
			try
			{			
				
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				Logger.log("\n 1305 getRiskLimitRules GroupCustomerRiskLimitRules query : " + query +  "  \n params:  " + params + " result.size() :"+ result.size(), "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskLimitRules GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}
		}
		
		// check purpose wise limit if applicable
		if(null != txnObj.getTransactionPurpose() && !"".equals(txnObj.getTransactionPurpose()))
		{
			Logger.log("\n txnObj.getTransactionPurpose() : " + txnObj.getTransactionPurpose() , "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());

			// customer risk limit limit 
			if(result != null && result.size() > 0)
			{
				Logger.log("\n customer risk limit limit  size : " + result.size() , "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());

				String [] temp	= (String [])result.get(0);
				
				int groupCustRiskLimitId = temp[0] == null ? 0 : Integer.parseInt(temp[0]);
				
				Logger.log("\n customer risk limit limit  groupCustRiskLimitId : " + groupCustRiskLimitId, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());

				if (groupCustRiskLimitId > 0)
				{
					// check purpose wise limits
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					query 		= new StringBuffer();
					ArrayList purposeResult 	= new ArrayList();	

					query.append(" SELECT							");  
					query.append("		groupCustPurposeLimitId,	"); 
					query.append("		groupCustRiskLimitId,		");
					query.append("		purposeId,					"); 
					query.append("		subPurposeId				"); 
					query.append(" FROM 							"); 
					query.append(" 		GroupCustomerPurposeLimit	"); 
					query.append(" WHERE 							"); 
					query.append("		groupId				= ?		"); 
					query.append(" AND	groupCustRiskLimitId= ?		");
					//query.append(" AND	purposeId			= ?		");
					
					/*if(null != txnObj.getTransactionSubPurpose() && !"".equals(txnObj.getTransactionSubPurpose()))
					{
						query.append(" AND	subPurposeId		= ?		");
					}*/
					query.append(" AND	countryCode			= ?		");
					query.append(" AND	isActive		    = 'Y'	");
						
					params.add(txnObj.getSendGroupId());
					paramTypes.add(0);
					
					params.add(groupCustRiskLimitId);
					paramTypes.add(1);
					
					/*params.add(txnObj.getTransactionPurpose());
					paramTypes.add(0);
					
					if(null != txnObj.getTransactionSubPurpose() && !"".equals(txnObj.getTransactionSubPurpose()))
					{
						params.add(txnObj.getTransactionSubPurpose());
						paramTypes.add(0);
					}
					*/
					params.add(txnObj.getRecvCountryCode());
					paramTypes.add(0);

					try
					{
						purposeResult = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
						Logger.log("\n 1383 getRiskLimitRules get purpose wise limit query : " + query +  "  \n params:  " + params + " result :"+ purposeResult.size(), "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
					}
					catch(Throwable t)
					{
						Logger.log("Error in getRiskLimitRules get purpose wise limit", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,txnObj.getSendGroupId());
					}
					finally
					{
						params     	= null;
						paramTypes 	= null;
						query 		= null;
					}
					
					

					boolean purposeMatch = false;
					if(null != purposeResult && purposeResult.size() > 0)
					{
						int txnPurposeId = Integer.parseInt(txnObj.getTransactionPurpose());
						
						Logger.log("\n customer risk limit limit  purposeResult : " + purposeResult.size() + " txnPurposeId :"+txnPurposeId, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());

						for(int i=0; i<purposeResult.size();i++)
						{
							String [] purpTemp	= (String [])purposeResult.get(i);	
							int purposeId = purpTemp[2] == null ? 0 : Integer.parseInt(purpTemp[2]);
							
							if(purposeId == txnPurposeId)
							{
								purposeMatch = true;
								break;
							}
						}
						
						Logger.log("\n customer risk limit limit  purposeMatch : " + purposeMatch, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());

						if(!purposeMatch)
						{
							// clear customer specific limit if purpose does not match
							result 		= new ArrayList();	
						}
					}
				}
			}
		}

		if(result == null || result.size() == 0)
		{
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 		= new StringBuffer();
			result 		= new ArrayList();	

			if("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {				

				query.append(" SELECT							");  
				query.append("		groupRiskLimitId,			"); 
				query.append("		roleId,						"); 
				query.append("		minTxnLimit,				"); 
				query.append("		maxTxnLimit,				"); 
				query.append("		txnAmtDailyLimit,			"); 
				query.append("		dailyTxnNoLimit,			"); //5
				query.append("		txnAmtWeeklyLimit,			"); 
				query.append("		weeklyTxnNoLimit,			"); 
				query.append("		txnAmtMonthlyLimit,			"); 
				query.append("		monthlyTxnNoLimit,			"); 
				query.append("		txnAmtQuarterlyLimit,		"); //10
				query.append("		quarterlyTxnNoLimit,		"); 
				query.append("		txnAmtHalfyearlyLimit,		"); 
				query.append("		halfyearlyTxnNoLimit,		"); 
				query.append("		txnAmtAnnualLimit,			"); 
				query.append("		annualTxnNoLimit,			"); //15
				query.append("		isRiskLimitApplicable,		"); 
				query.append("		'Y'	,						"); 
				query.append("		limitType,					");//18
				query.append("		limitCountryCode,			");//19
				query.append("		limitCurrencyCode			");//20
				query.append(" FROM 							"); 
				query.append(" 		GroupRiskLimitRules			"); 
				query.append(" WHERE 							"); 
				query.append("		groupId				= ?		"); 
				query.append(" AND	recordStatus		= 'A'	");
				query.append(" AND	sendCountryCode		= ?		");
				query.append(" AND	sendCurrencyCode	= ?		");
				//query.append(" AND	recvCountryCode		= ?		");
				//query.append(" AND	recvCurrencyCode	= ?		");
				query.append(" AND	sendModeCode		= ?		");
				query.append(" AND	programCode			= ?		");
				query.append(" AND	roleId				= ?		");
				query.append(" AND	isRiskLimitApplicable= 'Y'	");
					
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getSendCurrencyCode());
				paramTypes.add(0);
				/*
				params.add(txnObj.getRecvCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCurrencyCode());
				paramTypes.add(0);
				*/
				params.add(txnObj.getSendModeCode());
				paramTypes.add(0);
				params.add(txnObj.getProgramCode());
				paramTypes.add(0);
				params.add(txnObj.getSendRoleId());
				paramTypes.add(0);
				
			}else {
				
			query.append(" SELECT							");  
			query.append("		groupRiskLimitId,			"); 
			query.append("		roleId,						"); 
			query.append("		minTxnLimit,				"); 
			query.append("		maxTxnLimit,				"); 
			query.append("		txnAmtDailyLimit,			"); 
			query.append("		dailyTxnNoLimit,			"); //5
			query.append("		txnAmtWeeklyLimit,			"); 
			query.append("		weeklyTxnNoLimit,			"); 
			query.append("		txnAmtMonthlyLimit,			"); 
			query.append("		monthlyTxnNoLimit,			"); 
			query.append("		txnAmtQuarterlyLimit,		"); //10
			query.append("		quarterlyTxnNoLimit,		"); 
			query.append("		txnAmtHalfyearlyLimit,		"); 
			query.append("		halfyearlyTxnNoLimit,		"); 
			query.append("		txnAmtAnnualLimit,			"); 
			query.append("		annualTxnNoLimit,			"); //15
			query.append("		isRiskLimitApplicable,		"); 
			query.append("		'Y'	,						"); 
			query.append("		limitType,					");//18
			query.append("		limitCountryCode,			");//19
			query.append("		limitCurrencyCode			");//20
			query.append(" FROM 							"); 
			query.append(" 		GroupRiskLimitRules			"); 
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
			query.append(" AND	isRiskLimitApplicable= 'Y'	");
				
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
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);

			}
			
			try
			{
				
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				Logger.log("\n 1383 getRiskLimitRules GroupRiskLimitRules query : " + query +  "  \n params:  " + params + " result :"+ result.size(), "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());

				//Set Global Risk Limit Applicable
				txnObj.setGlobalRiskLimitApplicable(true);				
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskLimitRules GroupRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}
		}
		else
		{
			txnObj.setGlobalRiskLimitApplicable(false);
			//Set Customer Risk Limit Applicable 
		}

		if("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
		{
			Logger.log("\n 1407 In getRiskLimitRules before checking the result :: "+result.size(), "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
		}


		if(result != null && result.size() > 0)
		{
			Logger.log("\n 1413 " + (txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Risk Limit define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getProgramCode() + "]" 
					+"\n 1324 isRiskLimitDefine:-" + isRiskLimitDefine, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING,txnObj.getSendGroupId());
			
			
			String [] temp	= (String [])result.get(0);
			isRiskLimitDefine = true;			
			if("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
			{
				Logger.log("\n 1421 ALN getRiskLimitRules GroupRiskLimitRules :Risk Limit Flag: " + isRiskLimitDefine +" txnObj.getSendRoleType():"+txnObj.getSendRoleType(), "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			}
			
			if((txnObj.getSendRoleType()).equals("SEND") || (txnObj.getSendRoleType()).equals("CORP"))
			{
				riskLmtMinTxnLimit				= Double.parseDouble(temp[2]);
				riskLmtMaxTxnLimit				= Double.parseDouble(temp[3]);
				//Logger.log("riskLmtMinTxnLimit : "+riskLmtMinTxnLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				//Logger.log("riskLmtMaxTxnLimit : "+riskLmtMaxTxnLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				
				riskLmtTxnAmtDailyLimit			= Double.parseDouble(temp[4]);
				//Logger.log("riskLmtTxnAmtDailyLimit : "+riskLmtTxnAmtDailyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				riskLmtDailyTxnNoLimit			= Integer.parseInt(temp[5]);

				riskLmtTxnAmtWeeklyLimit		= Double.parseDouble(temp[6]);
				//Logger.log("riskLmtTxnAmtWeeklyLimit : "+riskLmtTxnAmtWeeklyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				riskLmtWeeklyTxnNoLimit			= Integer.parseInt(temp[7]);
				
				riskLmtTxnAmtMonthlyLimit		= Double.parseDouble(temp[8]);
				//Logger.log("riskLmtTxnAmtMonthlyLimit : "+riskLmtTxnAmtMonthlyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				riskLmtMonthlyTxnNoLimit		= Integer.parseInt(temp[9]);
				
				riskLmtTxnAmtQuarterlyLimit		= Double.parseDouble(temp[10]);
				//Logger.log("riskLmtTxnAmtQuarterlyLimit : "+riskLmtTxnAmtQuarterlyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				riskLmtQuarterlyTxnNoLimit		= Integer.parseInt(temp[11]);
				
				riskLmtTxnAmtHalfyearlyLimit	= Double.parseDouble(temp[12]);
				//Logger.log("riskLmtTxnAmtHalfyearlyLimit : "+riskLmtTxnAmtHalfyearlyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				riskLmtHalfyearlyTxnNoLimit		= Integer.parseInt(temp[13]);
				
				riskLmtTxnAmtAnnualLimit		= Double.parseDouble(temp[14]);
				//Logger.log("riskLmtTxnAmtAnnualLimit : "+riskLmtTxnAmtAnnualLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				riskLmtAnnualTxnNoLimit			= Integer.parseInt(temp[15]);
				
				isRiskLimitApplicable			= temp[16];
				
				//txnObj.setAllowResetFlag(temp[17]);
				limitType						= temp[18];
				
				txnObj.setLimitCountryCode(temp[19] == null ? txnObj.getSendCountryCode() : temp[19]);
				txnObj.setLimitCurrencyCode(temp[20] == null ? txnObj.getSendCurrencyCode() : temp[20]);
				
				Logger.log("\n 1462 ", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
				
			}
			else if((txnObj.getSendRoleType()).equals("RECV"))
			{
				//Set Receiver Side Compliance
				Logger.log("\n 1468 ", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			}
		}
		else
		{
			Logger.log("\n 1473 No Global / Customer Risk Limit define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getProgramCode() +  "]", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING,txnObj.getSendGroupId());
		}

		return txnObj;
	}

	public String checkLimitApplicableFlag(String groupId) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		String res 						= "P";

		query.append(" SELECT							");  
		query.append("		limitApplicableOn			"); 
		query.append(" FROM 							"); 
		query.append(" 		GroupServices				"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		");
			
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{			
			//Logger.log("getSenderLimitData checkLimitApplicableFlag query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskLimitRules checkLimitApplicableFlag", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		if(result != null && result.size() > 0)
		{
			res = ((String [])result.get(0))[0];
		}
		
		return res;
	}
	
	public String checkLimitCheckFlag(String groupId) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		String res 						= "I";

		query.append(" SELECT							");  
		query.append("		limitCheckOn				"); 
		query.append(" FROM 							"); 
		query.append(" 		GroupServices				"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		");
			
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{			
			//Logger.log("getSenderLimitData checkLimitApplicableFlag query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskLimitRules checkLimitApplicableFlag", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		if(result != null && result.size() > 0)
		{
			res = ((String [])result.get(0))[0];
		}
		
		return res;
	}
	
	public String getLimitWithFeeFlag(String groupId) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		String res 						= "N";

		query.append(" SELECT							");  
		query.append("		limitWithFee				"); 
		query.append(" FROM 							"); 
		query.append(" 		GroupServices				"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		");
			
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{			
			//Logger.log("getSenderLimitData checkLimitApplicableFlag query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskLimitRules getLimitWithFeeFlag", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		if(result != null && result.size() > 0)
		{
			res = ((String [])result.get(0))[0];
		}
		
		return res;
	}

	/**
	 * This method is used to get Sender Limit data, it queries SenderTransactionDetails
	 * If its a first time sender or if his records does not exist
	 * in database for a particular country, currency etc... parameters
	 * then it creates a new record for sender with default 0 values.
	 */
	public void getSenderLimitData(TransactionDataObj txnObj) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	

		query.append(" SELECT							");  
		query.append("		roleId,						"); 
		query.append("		txnAmtDailyLimit,			"); 
		query.append("		dailyTxnNoLimit,			"); 
		query.append("		txnAmtWeeklyLimit,			"); 
		query.append("		weeklyTxnNoLimit,			"); 
		query.append("		txnAmtMonthlyLimit,			"); 
		query.append("		monthlyTxnNoLimit,			"); 
		query.append("		txnAmtQuarterlyLimit,		"); 
		query.append("		quarterlyTxnNoLimit,		"); 
		query.append("		txnAmtHalfyearlyLimit,		"); 
		query.append("		halfyearlyTxnNoLimit,		"); 
		query.append("		txnAmtAnnualLimit,			"); 
		query.append("		annualTxnNoLimit,			"); 
		query.append("		pendingAmt,					"); 
		query.append("		pendingTxns					"); 
		query.append(" FROM 							"); 
		query.append(" 		SenderTransactionDetails	"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	userId				= ?		");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	roleId				= ?		");
		query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	programCode			= ?		");
			
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendUserId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);

		try
		{			
			
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
			Logger.log("\n 1689 getSenderLimitData SenderTransactionDetails query : " + query +  "  \n params:  " + params + " result.size(): "+ result.size(), "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("\n 1693 Error in getRiskLimitRules GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,txnObj.getSendGroupId());
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		Logger.log("\n 1702 getSenderLimitData SenderTransactionDetails result.size() : " + result.size() , "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
		if(result == null || result.size() == 0)
		{
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 		= new StringBuffer();
			int intResult = -1;	

			query.append(" INSERT INTO SenderTransactionDetails	");  
			query.append("		(groupId,					"); 
			query.append("		userId,						"); 
			query.append("		loginId,					"); 
			query.append("		roleId,						"); 
			query.append("		sendCountryCode,			"); 
			query.append("		sendCurrencyCode,			"); 
			
			query.append("		sendModeCode,				");
			query.append("		programCode,				");
			
			query.append("		recvCountryCode,			"); 
			query.append("		recvCurrencyCode,			"); 
			query.append("		txnAmtDailyLimit,			"); 
			query.append("		dailyTxnNoLimit,			"); 
			query.append("		txnAmtWeeklyLimit,			"); 
			query.append("		weeklyTxnNoLimit,			"); 
			query.append("		txnAmtMonthlyLimit,			"); 
			query.append("		monthlyTxnNoLimit,			"); 
			query.append("		txnAmtQuarterlyLimit,		"); 
			query.append("		quarterlyTxnNoLimit,		"); 
			query.append("		txnAmtHalfyearlyLimit,		"); 
			query.append("		halfyearlyTxnNoLimit,		"); 
			query.append("		txnAmtAnnualLimit,			"); 
			query.append("		annualTxnNoLimit,			"); 
			query.append("		pendingAmt,					"); 
			query.append("		pendingTxns,				"); 
			query.append("		limitCountryCode,			"); 
			query.append("		limitCurrencyCode)			"); 
			query.append(" VALUES (							"); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			
			query.append(" 		? ,	 ");
			query.append(" 		? ,	 ");
			
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			
			query.append(" 		? ,	 "); 
			query.append(" 		? )	 "); 

			params.add(txnObj.getSendGroupId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId()); //getSendLoginId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getSendModeCode());
			paramTypes.add(0);
			params.add(txnObj.getProgramCode());
			paramTypes.add(0);
			
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCurrencyCode());
			paramTypes.add(0);
			
			params.add(txnObj.getLimitCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getLimitCurrencyCode());
			paramTypes.add(0);

			try
			{
				
				intResult = repository.executeQuery(query, params, paramTypes,txnObj.getSendGroupId());
				Logger.log("\n 1801 getSenderLimitData SenderTransactionDetails query : " + query +  "  params:  " + params + " intResult: "+ intResult, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskLimitRules GroupRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}
		}
		
		Logger.log("\n 1815 limitType : " + limitType, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
		
		if("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 		= new StringBuffer();
			
			query.append(" SELECT							");  
			query.append("		roleId,						"); 
			query.append("		sum(txnAmtDailyLimit),		"); 
			query.append("		sum(dailyTxnNoLimit),		"); 
			query.append("		sum(txnAmtWeeklyLimit),		"); 
			query.append("		sum(weeklyTxnNoLimit),		"); 
			query.append("		sum(txnAmtMonthlyLimit),	"); 
			query.append("		sum(monthlyTxnNoLimit),		"); 
			query.append("		sum(txnAmtQuarterlyLimit),	"); 
			query.append("		sum(quarterlyTxnNoLimit),	"); 
			query.append("		sum(txnAmtHalfyearlyLimit),	"); 
			query.append("		sum(halfyearlyTxnNoLimit),	"); 
			query.append("		sum(txnAmtAnnualLimit),		"); 
			query.append("		sum(annualTxnNoLimit),		"); 
			query.append("		sum(pendingAmt),			"); 
			query.append("		sum(pendingTxns)			"); 
			query.append(" FROM 							"); 
			query.append(" 		SenderTransactionDetails	"); 
			query.append(" WHERE 							"); 
			query.append("		groupId				= ?		"); 
			query.append(" AND	userId				= ?		");
			query.append(" AND	sendCountryCode		= ?		");
			query.append(" AND	sendCurrencyCode	= ?		");
			//query.append(" AND	recvCountryCode		= ?		");
			//query.append(" AND	recvCurrencyCode	= ?		");
			query.append(" AND	roleId				= ?		");
			//query.append(" GROUP BY 	groupId, userId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, roleId 		");
			query.append(" GROUP BY 	groupId, userId, sendCountryCode, sendCurrencyCode, roleId 		");
							
			params.add(txnObj.getSendGroupId());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			/*
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCurrencyCode());
			paramTypes.add(0);
			*/
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);
	
			try
			{		
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				Logger.log("\n 1986 getSenderLimitData SenderTransactionDetails query : " + query +  "  \n params:  " + params + " result:" + result.size(), "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("\n 1873 Error in getRiskLimitRules GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}
			
		}else {
			
		if(limitType.equals("C"))
		{		
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 		= new StringBuffer();
			
			query.append(" SELECT							");  
			query.append("		roleId,						"); 
			query.append("		sum(txnAmtDailyLimit),		"); 
			query.append("		sum(dailyTxnNoLimit),		"); 
			query.append("		sum(txnAmtWeeklyLimit),		"); 
			query.append("		sum(weeklyTxnNoLimit),		"); 
			query.append("		sum(txnAmtMonthlyLimit),	"); 
			query.append("		sum(monthlyTxnNoLimit),		"); 
			query.append("		sum(txnAmtQuarterlyLimit),	"); 
			query.append("		sum(quarterlyTxnNoLimit),	"); 
			query.append("		sum(txnAmtHalfyearlyLimit),	"); 
			query.append("		sum(halfyearlyTxnNoLimit),	"); 
			query.append("		sum(txnAmtAnnualLimit),		"); 
			query.append("		sum(annualTxnNoLimit),		"); 
			query.append("		sum(pendingAmt),			"); 
			query.append("		sum(pendingTxns)			"); 
			query.append(" FROM 							"); 
			query.append(" 		SenderTransactionDetails	"); 
			query.append(" WHERE 							"); 
			query.append("		groupId				= ?		"); 
			query.append(" AND	userId				= ?		");
			query.append(" AND	sendCountryCode		= ?		");
			query.append(" AND	sendCurrencyCode	= ?		");
			query.append(" AND	recvCountryCode		= ?		");
			query.append(" AND	recvCurrencyCode	= ?		");
			query.append(" AND	roleId				= ?		");
			query.append(" GROUP BY 	groupId, userId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, roleId 		");
							
			params.add(txnObj.getSendGroupId());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);
	
			try
			{			
				
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				Logger.log("\n 1869 getSenderLimitData SenderTransactionDetails query : " + query +  "  \n params:  " + params + " result:" + result.size(), "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("\n 1873 Error in getRiskLimitRules GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}			
		}
		else if(limitType.equals("A"))
		{		
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 		= new StringBuffer();
			
			query.append(" SELECT							");  
			query.append("		roleId,						"); 
			query.append("		sum(txnAmtDailyLimit),		"); 
			query.append("		sum(dailyTxnNoLimit),		"); 
			query.append("		sum(txnAmtWeeklyLimit),		"); 
			query.append("		sum(weeklyTxnNoLimit),		"); 
			query.append("		sum(txnAmtMonthlyLimit),	"); 
			query.append("		sum(monthlyTxnNoLimit),		"); 
			query.append("		sum(txnAmtQuarterlyLimit),	"); 
			query.append("		sum(quarterlyTxnNoLimit),	"); 
			query.append("		sum(txnAmtHalfyearlyLimit),	"); 
			query.append("		sum(halfyearlyTxnNoLimit),	"); 
			query.append("		sum(txnAmtAnnualLimit),		"); 
			query.append("		sum(annualTxnNoLimit),		"); 
			query.append("		sum(pendingAmt),			"); 
			query.append("		sum(pendingTxns)			"); 
			query.append(" FROM 							"); 
			query.append(" 		SenderTransactionDetails	"); 
			query.append(" WHERE 							"); 
			query.append("		groupId				= ?		"); 
			query.append(" AND	userId				= ?		");
			query.append(" AND	sendCountryCode		= ?		");
			query.append(" AND	sendCurrencyCode	= ?		");
			//query.append(" AND	recvCountryCode		= ?		");
			//query.append(" AND	recvCurrencyCode	= ?		");
			query.append(" AND	roleId				= ?		");
			query.append(" GROUP BY 	groupId, userId, sendCountryCode, sendCurrencyCode,roleId ");

			//query.append(" GROUP BY 	groupId, userId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, roleId 		");
							
			params.add(txnObj.getSendGroupId());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			//params.add(txnObj.getRecvCountryCode());
			//paramTypes.add(0);
			//params.add(txnObj.getRecvCurrencyCode());
			//paramTypes.add(0);
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);
	
			try
			{			
				
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				Logger.log("\n 1937 getSenderLimitData SenderTransactionDetails query : " + query +  "  \n params:  " + params + " result: "+ result.size(), "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("\n 1941 Error in getRiskLimitRules GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}			
		}
		
		Logger.log("\n 1949 limitCheckOn : " + limitCheckOn, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
		if(limitCheckOn.equals("A"))
		{		
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 		= new StringBuffer();
			
			query.append(" SELECT							");  
			query.append("		roleId,						"); 
			query.append("		sum(txnAmtDailyLimit),		"); 
			query.append("		sum(dailyTxnNoLimit),		"); 
			query.append("		sum(txnAmtWeeklyLimit),		"); 
			query.append("		sum(weeklyTxnNoLimit),		"); 
			query.append("		sum(txnAmtMonthlyLimit),	"); 
			query.append("		sum(monthlyTxnNoLimit),		"); 
			query.append("		sum(txnAmtQuarterlyLimit),	"); 
			query.append("		sum(quarterlyTxnNoLimit),	"); 
			query.append("		sum(txnAmtHalfyearlyLimit),	"); 
			query.append("		sum(halfyearlyTxnNoLimit),	"); 
			query.append("		sum(txnAmtAnnualLimit),		"); 
			query.append("		sum(annualTxnNoLimit),		"); 
			query.append("		sum(pendingAmt),			"); 
			query.append("		sum(pendingTxns)			"); 
			query.append(" FROM 							"); 
			query.append(" 		SenderTransactionDetails	"); 
			query.append(" WHERE 							"); 
			query.append("		groupId			in ("+txnObj.getSendAllGroupIds()+")	"); 
			query.append(" AND	userId			in ("+txnObj.getSendAllUserIds()+")		");
			query.append(" AND	sendCountryCode		= ?		");
			query.append(" AND	sendCurrencyCode	= ?		");
			//query.append(" AND	recvCountryCode		= ?		");
			//query.append(" AND	recvCurrencyCode	= ?		");
			query.append(" AND	roleId				= ?		");
			query.append(" GROUP BY  sendCountryCode, sendCurrencyCode,roleId ");

			//query.append(" GROUP BY 	groupId, userId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, roleId 		");
							
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			//params.add(txnObj.getRecvCountryCode());
			//paramTypes.add(0);
			//params.add(txnObj.getRecvCurrencyCode());
			//paramTypes.add(0);
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);
	
			try
			{			
				
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				Logger.log("\n 2003 getSenderLimitData SenderTransactionDetails query : " + query +  "  \n params:  " + params + " result.size():"+ result.size() , "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskLimitRules GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}			
		}
			
		}
		
		Logger.log("\n 2017 result.size():"+ result.size() , "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
		if(result == null || result.size() == 0)
		{
			sendTxnAmtDailyLimit		= 0.0;
			sendDailyTxnNoLimit			= 0;
			sendTxnAmtWeeklyLimit		= 0.0;
			sendWeeklyTxnNoLimit		= 0;
			sendTxnAmtMonthlyLimit		= 0.0;
			sendMonthlyTxnNoLimit		= 0;
			sendTxnAmtQuarterlyLimit	= 0.0;
			sendQuarterlyTxnNoLimit		= 0;
			sendTxnAmtHalfYearlyLimit	= 0.0;
			sendHalfYearlyTxnNoLimit	= 0;
			sendTxnAmtAnnualLimit		= 0.0;
			sendAnnualTxnNoLimit		= 0;
			sendPendingAmt				= 0.0;
			sendPendingTxns				= 0;
			sendOccTxnAmtDailyUtilize 		=	0.0;
			sendOccTxnAmtMonthlyUtilize		=	0.0;
			sendOccTxnMonthlyCountUtilize	= 	0;
		}
		else
		{
			String [] temp				= (String [])result.get(0);
			
			sendTxnAmtDailyLimit		= Double.parseDouble(temp[1]);
			//Logger.log("sendTxnAmtDailyLimit : "+sendTxnAmtDailyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendDailyTxnNoLimit			= Integer.parseInt(temp[2]);
			sendTxnAmtWeeklyLimit		= Double.parseDouble(temp[3]);
			//Logger.log("sendTxnAmtWeeklyLimit : "+sendTxnAmtWeeklyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendWeeklyTxnNoLimit		= Integer.parseInt(temp[4]);
			sendTxnAmtMonthlyLimit		= Double.parseDouble(temp[5]);
			//Logger.log("sendTxnAmtMonthlyLimit : "+sendTxnAmtMonthlyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendMonthlyTxnNoLimit		= Integer.parseInt(temp[6]);
			sendTxnAmtQuarterlyLimit	= Double.parseDouble(temp[7]);
			//Logger.log("sendTxnAmtQuarterlyLimit : "+sendTxnAmtQuarterlyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendQuarterlyTxnNoLimit		= Integer.parseInt(temp[8]);
			sendTxnAmtHalfYearlyLimit	= Double.parseDouble(temp[9]);
			//Logger.log("sendTxnAmtHalfYearlyLimit : "+sendTxnAmtHalfYearlyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendHalfYearlyTxnNoLimit	= Integer.parseInt(temp[10]);
			sendTxnAmtAnnualLimit		= Double.parseDouble(temp[11]);
			//Logger.log("sendTxnAmtAnnualLimit : "+sendTxnAmtAnnualLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendAnnualTxnNoLimit		= Integer.parseInt(temp[12]);
			sendPendingAmt				= Double.parseDouble(temp[13]);
			//Logger.log("sendPendingAmt : "+sendPendingAmt, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendPendingTxns				= Integer.parseInt(temp[14]);
			
			sendOccTxnAmtDailyUtilize 		=	Double.parseDouble(temp[1]);
			sendOccTxnAmtMonthlyUtilize		=	Double.parseDouble(temp[5]);
			sendOccTxnMonthlyCountUtilize	= 	Integer.parseInt(temp[6]);
			
			Logger.log("\n 2068 occupationUtilize :Daily- "+sendOccTxnAmtDailyUtilize+",Monthly-"+sendOccTxnAmtMonthlyUtilize+",MonthlyCount-"+sendOccTxnMonthlyCountUtilize, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);

			if(limitApplicableFlag.equals("B") && !"ALN".equals(txnObj.getSendGroupId()))
			{
				sendPendingAmt			= 0.0;
				sendPendingTxns			= 0;
			}		
			
			Logger.log("\n 2076 sendTxnAmtDailyLimit : "+sendTxnAmtDailyLimit+"\n sendDailyTxnNoLimit : "+sendDailyTxnNoLimit+"\n sendTxnAmtWeeklyLimit : "+sendTxnAmtWeeklyLimit+"\n sendTxnAmtMonthlyLimit : "+sendTxnAmtMonthlyLimit+"\n sendTxnAmtQuarterlyLimit : "+sendTxnAmtQuarterlyLimit+"\n sendQuarterlyTxnNoLimit : "+sendQuarterlyTxnNoLimit+"\n sendTxnAmtHalfYearlyLimit : "+sendTxnAmtHalfYearlyLimit+"\n sendHalfYearlyTxnNoLimit : "+sendHalfYearlyTxnNoLimit+"\n sendTxnAmtAnnualLimit : "+sendTxnAmtAnnualLimit+"\n sendAnnualTxnNoLimit : "+sendAnnualTxnNoLimit+"\n sendPendingAmt : "+sendPendingAmt+"\n sendPendingTxns : "+sendPendingTxns, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
		}
	}

	private void checkSenderRiskLimits(TransactionDataObj txnObj) {
		
		Double balance = 0.0;
		boolean balanceCheckflag = true;
		DecimalFormat df = new DecimalFormat("0");
		String senderRiskLimit="";
		StringBuffer triggeredAmountMsgs = new StringBuffer();
		ArrayList<String>  triggeredAmountLimits = new ArrayList<>();
		
		if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
		{
			balanceCheckflag = false;
		}

		Logger.log("\n 2093 isRiskLimitApplicable: "+ isRiskLimitApplicable, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
		if (isRiskLimitApplicable.equals("Y")) 
		{ 
			Logger.log("\n 2096 isRiskLimitApplicable : "+isRiskLimitApplicable, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
			
			boolean exceedsSenderDailyAmtLimit = (riskLmtTxnAmtDailyLimit < (sendTxnAmtDailyLimit + sendPendingAmt + transactionAmt));
			boolean exceedsSenderDailyNoLimit = (riskLmtDailyTxnNoLimit <= sendDailyTxnNoLimit + sendPendingTxns);
	
			Logger.log("\n 2101 riskLmtTxnAmtDailyLimit : " +riskLmtTxnAmtDailyLimit+"\n ***sendTxnAmtDailyLimit:-" +sendTxnAmtDailyLimit+ "\n ***sendPendingAmt:-"+sendPendingAmt+ "\n ***transactionAmt:-"+transactionAmt+"\n riskLmtTxnAmtWeeklyLimit:-"+riskLmtTxnAmtWeeklyLimit+"\nsendTxnAmtWeeklyLimit:-" + sendTxnAmtWeeklyLimit+
					"\n sendPendingTxns:-"+sendPendingTxns+"\n sendDailyTxnNoLimit "+sendDailyTxnNoLimit+"\n ***Daily No of Txn riskLmtDailyTxnNoLimit:- "+riskLmtDailyTxnNoLimit+"\n\n 2102 Flag for Sender Risk Amt Limit:-"+exceedsSenderDailyAmtLimit+"\n Flag for No of Txn Limit:-"+exceedsSenderDailyNoLimit+ "\ntxnObj.getSendGroupId() :"+txnObj.getSendGroupId(), "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
			
			String language = SQLRepository.getDBLanguage(txnObj.getSendGroupId());
			

			//Daily Amount Risk Limit Check
			//Need to add ALN check here
			if("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) //Code added by Robin 
			{
				// Daily Amount Risk Limit Check for ALN
				if (riskLmtTxnAmtDailyLimit < (sendTxnAmtDailyLimit + sendPendingAmt + transactionAmt)) {		
				    balance = riskLmtTxnAmtDailyLimit - (sendTxnAmtDailyLimit + sendPendingAmt);
				    Logger.log("\n 2110 balance : "+balance+": riskLmtTxnAmtDailyLimit :"+riskLmtTxnAmtDailyLimit+": sendTxnAmtDailyLimit :"+sendTxnAmtDailyLimit+": sendPendingAmt :"+sendPendingAmt, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());

				    triggeredAmountLimits.add("DAILY-TRANSACTION-AMOUNT");
				    
				    //String dailyMsg = "Remitters send transaction amount is >= "+riskLmtTxnAmtDailyLimit+" USD in a single day.<br>";
				    
				    triggeredAmountMsgs.append("Remitters send transaction amount is >= "+riskLmtTxnAmtDailyLimit+" USD in a single day.<br>");

				    Logger.log("\n *** 2068 senderRiskLimit txnObj.getSendGroupId() :"+txnObj.getSendGroupId()+" balance : "+balance+": riskLmtTxnAmtDailyLimit :"+riskLmtTxnAmtDailyLimit+": sendTxnAmtDailyLimit :"+sendTxnAmtDailyLimit+": sendPendingAmt :"+sendPendingAmt + "\n Daily Sender Limit Flag:-DAILY", "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());

				    if(balance > 0.0 && balanceCheckflag)
				    {
				      //  isRiskLimitCompatible = false;
				        riskLimitErrCode = "";							
				        riskLimitErrParam.put("balance", balance);					
				    }
				    else
				    {
				     //   isRiskLimitCompatible = false;
				        riskLimitErrCode = "";	
				    }

				   // isSenderRiskLimitCompatible = false; commented by Robin for Risk Limit error issue
				    Logger.log("\n 2164 riskLmtTxnAmtDailyLimit  " , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				}	

				// Weekly Amount Risk Limit Check for ALN
				if(riskLmtTxnAmtWeeklyLimit < (sendTxnAmtWeeklyLimit + sendPendingAmt + transactionAmt))
				{
				    balance = riskLmtTxnAmtWeeklyLimit - (sendTxnAmtWeeklyLimit + sendPendingAmt);
				    triggeredAmountLimits.add("WEEKLY-TRANSACTION-AMOUNT");

				    //String weeklyMsg = "Remitters send transaction amount is >= "+riskLmtTxnAmtWeeklyLimit+" USD in a week.<br>";
				    triggeredAmountMsgs.append("Remitters send transaction amount is >= "+riskLmtTxnAmtWeeklyLimit+" USD in a week.<br>");

				    Logger.log("\n*** 2119 senderRiskLimit:-WEEKLY\n balance : "+balance, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);

				    if(balance > 0.0 && balanceCheckflag)
				    {
				    //    isRiskLimitCompatible = false;
				        riskLimitErrCode = "";
				        riskLimitErrParam.put("balance", balance);					
				    }
				    else
				    {
				    //    isRiskLimitCompatible = false;
				        riskLimitErrCode = "";	
				    }

				 // isSenderRiskLimitCompatible = false; commented by Robin for Risk Limit error issue
				    Logger.log("\n 2212. riskLmtTxnAmtWeeklyLimit " , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				}
				// *** END Weekly Amount Risk Limit Check FOR ALN ***
				
				// Monthly Amount Risk Limit Check ALN
				if(riskLmtTxnAmtMonthlyLimit < (sendTxnAmtMonthlyLimit + sendPendingAmt + transactionAmt))
				{
				    balance = riskLmtTxnAmtMonthlyLimit - (sendTxnAmtMonthlyLimit + sendPendingAmt);
				    //Logger.log("balance : "+balance, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				    triggeredAmountLimits.add("MONTHLY-TRANSACTION-AMOUNT");
				    //String monthlyMsg = "Remitters send transaction amount is >= "+riskLmtTxnAmtMonthlyLimit+" USD in a month.<br>";
				    triggeredAmountMsgs.append("Remitters send transaction amount is >= "+riskLmtTxnAmtMonthlyLimit+" USD in a month.<br>");

				    // Keeping original logs and logic
				    if(balance > 0.0 && balanceCheckflag)
				    {
				        riskLimitErrCode = "";
				        riskLimitErrParam.put("balance", balance);	
				        //Logger.log("\n 2236 riskLimitErrMsg: " + monthlyMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				    }
				    else
				    {
				     //   isRiskLimitCompatible = false;
				        riskLimitErrCode = "";
				    }

				 // isSenderRiskLimitCompatible = false; commented by Robin for Risk Limit error issue
				    //Logger.log("\n 2267 riskLimitErrMsg: " + monthlyMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				}

				// Quarterly Amount Risk Limit Check ALN
				if(riskLmtTxnAmtQuarterlyLimit < (sendTxnAmtQuarterlyLimit + sendPendingAmt + transactionAmt))
				{
				    balance = riskLmtTxnAmtQuarterlyLimit - (sendTxnAmtQuarterlyLimit + sendPendingAmt);
				    triggeredAmountLimits.add("QUARTERLY-TRANSACTION-AMOUNT");
				    //String quarterlyMsg = "Remitters send transaction amount is >= "+riskLmtTxnAmtQuarterlyLimit+" USD in a quarter.<br>";
				    triggeredAmountMsgs.append("Remitters send transaction amount is >= "+riskLmtTxnAmtQuarterlyLimit+" USD in a quarter.<br>");

				    //Logger.log("balance : "+balance, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				    if(balance > 0.0 && balanceCheckflag)
				    {
				     //   isRiskLimitCompatible = false;
				        riskLimitErrCode = "";
				        riskLimitErrParam.put("balance", balance);	
				        //Logger.log("\n 2291 riskLimitErrMsg: " + quarterlyMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				    }
				    else
				    {
				      //  isRiskLimitCompatible = false;
				        riskLimitErrCode = "";
				    }

				 // isSenderRiskLimitCompatible = false; commented by Robin for Risk Limit error issue
				    //Logger.log("\n 2315 riskLimitErrMsg: riskLmtTxnAmtQuarterlyLimit " + quarterlyMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				}

				// Half Yearly Amount Risk Limit Check ALN
				if(riskLmtTxnAmtHalfyearlyLimit < (sendTxnAmtHalfYearlyLimit + sendPendingAmt + transactionAmt))
				{
				    balance = riskLmtTxnAmtHalfyearlyLimit - (sendTxnAmtHalfYearlyLimit + sendPendingAmt);

				    triggeredAmountLimits.add("HALF_YEARLY-TRANSACTION-AMOUNT");
				   // String halfYearlyMsg = "Remitters send transaction amount is >= "+riskLmtTxnAmtHalfyearlyLimit+" USD in a half year.<br>";
				    triggeredAmountMsgs.append("Remitters send transaction amount is >= "+riskLmtTxnAmtHalfyearlyLimit+" USD in a half year.<br>");

				    senderRiskLimit="HALF_YEARLY-TRANSACTION-AMOUNT";
				    txnObj.setSenderRiskLimit("HALF_YEARLY-TRANSACTION-AMOUNT");

				    Logger.log("\n 2325 balance : "+balance+"\n*** 2247 Half-Yearly Flag:-"+senderRiskLimit, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				    if(balance > 0.0 && balanceCheckflag)
				    {
				       // isRiskLimitCompatible = false;
				        riskLimitErrCode = "";
				        riskLimitErrParam.put("balance", balance);		
				        //Logger.log("\n  riskLimitErrMsg: " + halfYearlyMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				    }
				    else
				    {
				      //  isRiskLimitCompatible = false;
				        riskLimitErrCode = "";
				        //Logger.log("\nInside Else riskLimitErrMsg: " + halfYearlyMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				    }

				 // isSenderRiskLimitCompatible = false; commented by Robin for Risk Limit error issue
				}
				// *** End of Half Yearly ***

				// Yearly Amount Risk Limit Check ALN
				if(riskLmtTxnAmtAnnualLimit < (sendTxnAmtAnnualLimit + sendPendingAmt + transactionAmt))
				{
				    balance = riskLmtTxnAmtAnnualLimit - (sendTxnAmtAnnualLimit + sendPendingAmt);

				    triggeredAmountLimits.add("YEARLY-TRANSACTION-AMOUNT");
				    //String yearlyMsg = "Remitters send transaction amount is >= "+riskLmtTxnAmtAnnualLimit+" USD for the year<br>";
				    triggeredAmountMsgs.append("Remitters send transaction amount is >= "+riskLmtTxnAmtAnnualLimit+" USD for the year<br>");

				    senderRiskLimit="YEARLY";
				    txnObj.setSenderRiskLimit("YEARLY");

				    Logger.log("\n  balance : "+balance+"\n*** Annual Flag:-"+senderRiskLimit, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				    if(balance > 0.0 && balanceCheckflag)
				    {
				       // isRiskLimitCompatible = false;
				        riskLimitErrCode = "";
				        riskLimitErrParam.put("balance", balance);	
				        //Logger.log("\n  IF riskLimitErrMsg: " + yearlyMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				    }
				    else
				    {
				       // isRiskLimitCompatible = false;
				        riskLimitErrCode = "";
				        //Logger.log("\n Yealry ELSE  riskLimitErrMsg: " + yearlyMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				    }

				 // isSenderRiskLimitCompatible = false; commented by Robin for Risk Limit error issue
				}
				//**** END OF Yearly Amount Risk Limit Check ALN ****

				if (triggeredAmountMsgs != null && triggeredAmountMsgs.length() >0) {
				    //riskLimitErrMsg = String.join(", ", triggeredAmountMsgs);   //THIS WILL BE SET IN THE END 
				    
				    riskLimitErrMsg = triggeredAmountMsgs.toString();  //THIS WILL BE SET IN THE END 
				    
				    String joinedLimits = String.join(",", triggeredAmountLimits);
				    Logger.log("\n Yealry ELSE  riskLimitErrMsg: " + riskLimitErrMsg+ "\n joinedLimits"+ joinedLimits , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				    txnObj.setSenderRiskLimit(joinedLimits);     // **** PLEASE CHECK BECOZ IN THE END WAPAS HO RAHA HAI ****
				    senderRiskLimit = joinedLimits;
				}
				
				/** START of Txn count check **/
				//isRiskLimitCompatible = true; commented by Robin for Risk Limit error issue
				// isSenderRiskLimitCompatible = true; commented by Robin for Risk Limit error issue
			    Logger.log("\n*** BEFORE CHECKING THE NO OF TXN FLAG CHECK " + txnObj.getSenderRiskLimit() +" message :"+triggeredAmountMsgs.toString(), "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
			    ArrayList<String> triggeredLimits = new ArrayList<String>();
			    //ArrayList triggeredReceiverMsgs   = new ArrayList<>();

			    if (riskLmtDailyTxnNoLimit <= sendDailyTxnNoLimit + sendPendingTxns) {
			        //isRiskLimitCompatible = false;
			        triggeredLimits.add("DAILY-TXN-COUNT-" + riskLmtDailyTxnNoLimit);
			        triggeredAmountMsgs.append("Remitters Send Transaction Count is " + riskLmtDailyTxnNoLimit + " for the day.<BR>");
			        Logger.log("\n *** Inside riskLmtDaily_Txn_No_Limit : " , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
			    }
			    if (riskLmtWeeklyTxnNoLimit <= sendWeeklyTxnNoLimit + sendPendingTxns) {
			       // isRiskLimitCompatible = false;
			        triggeredLimits.add("WEEKLY-TXN-COUNT-" + riskLmtWeeklyTxnNoLimit);
			        triggeredAmountMsgs.append("Remitters Send Transaction Count is " + riskLmtWeeklyTxnNoLimit + " for the week.<br>");
			        Logger.log("\n *** Inside riskLmtWeekly_Txn_No_Limit : " , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
			    }
			    if (riskLmtMonthlyTxnNoLimit <= sendMonthlyTxnNoLimit + sendPendingTxns) {
			      //  isRiskLimitCompatible = false;
			        triggeredLimits.add("MONTHLY-TXN-COUNT-" + riskLmtMonthlyTxnNoLimit);
			        triggeredAmountMsgs.append("Remitters Send Transaction Count is " + riskLmtMonthlyTxnNoLimit + " for the month.<br>");
			        Logger.log("\n *** Inside riskLmtMonthly_Txn_No_Limit : " , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
			    }
			    if (riskLmtQuarterlyTxnNoLimit <= sendQuarterlyTxnNoLimit + sendPendingTxns) {
			      //  isRiskLimitCompatible = false;
			        triggeredAmountMsgs.append("Remitters Send Transaction Count is " + riskLmtQuarterlyTxnNoLimit + " for the quarter.<br>");
			        triggeredLimits.add("QUARTERLY-TXN-COUNT-" + riskLmtQuarterlyTxnNoLimit);
			    }
			    if (riskLmtHalfyearlyTxnNoLimit <= sendHalfYearlyTxnNoLimit + sendPendingTxns) {
			      //  isRiskLimitCompatible = false;
			        triggeredLimits.add("HALF_YEARLY-TXN-COUNT-" + riskLmtHalfyearlyTxnNoLimit);
			        triggeredAmountMsgs.append("Remitters Send Transaction Count is " + riskLmtHalfyearlyTxnNoLimit + " for the half-yearly.<br>");
			    }
			    if (riskLmtAnnualTxnNoLimit <= sendAnnualTxnNoLimit + sendPendingTxns) {
			      //  isRiskLimitCompatible = false;
			        triggeredLimits.add("YEARLY-TXN-COUNT-" + riskLmtAnnualTxnNoLimit);
			        triggeredAmountMsgs.append("Remitters Send Transaction Count is " + riskLmtAnnualTxnNoLimit + " for the annual year.<br>");
			    }


			    /*if (!triggeredLimits.isEmpty()) {
			        riskLimitErrCode = ""; 
			        riskLimitErrMsg = "Sender transaction count exceeded for: " + String.join(",", triggeredLimits);
			        String combinedLimits = String.join(",", triggeredLimits);
			        senderRiskLimit = combinedLimits;
			        txnObj.setSenderRiskLimit(combinedLimits);
			       // txnObj.setSenderRiskLimitReason(riskLimitErrMsg);
			        isSenderRiskLimitCompatible = false;
			         
			        Logger.log("\n*** Risk Limit(s) triggered: " + combinedLimits, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
			    } */
			    
			 // Combining all the error messages if exist of amtCheck then we will append of no_of_txn limit check too
			    if (!triggeredLimits.isEmpty()) {
			        riskLimitErrCode = "";
			       // String countLimitMsg = "Sender transaction count exceeded for: " + String.join(",", triggeredLimits);
			        
			       // triggeredAmountMsgs.add(countLimitMsg);
			        String countLimitsCombined = String.join(",", triggeredLimits); 
			        Logger.log("\n***Before Combining Risk Limit Error Flag countLimitsCombined :"+countLimitsCombined + "\n senderRiskLimit before Merge :-"+senderRiskLimit, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
			        // If previous TXN-amount limits already exist, append these too
			        if (!senderRiskLimit.isEmpty()) {
			            senderRiskLimit = senderRiskLimit + "," + countLimitsCombined;
			            Logger.log("\n***After Combining Risk Limit Error Flag countLimitsCombined :"+senderRiskLimit, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
			        } else {
			            senderRiskLimit = countLimitsCombined;
			        }
			        
			        // Combine error amount and count messages here: code commented by yash
				   // ArrayList allReceiverMsgs = new ArrayList();
				  //  if (riskLimitErrMsg != null && !riskLimitErrMsg.isEmpty()) {
				  //  	Logger.log("\n***Before Combining Risk Limit Error Message :"+riskLimitErrMsg, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				  //  	allReceiverMsgs.add(riskLimitErrMsg); // messages from amount check
				  //  }
				  //  allReceiverMsgs.addAll(triggeredReceiverMsgs); // add messages from count check

				  //  riskLimitErrMsg = String.join(", ", allReceiverMsgs);
			        
			        riskLimitErrMsg = triggeredAmountMsgs.toString();

			        txnObj.setSenderRiskLimit(senderRiskLimit); //by robin
			        Logger.log("\n***After Combining Risk Limit Error Flag countLimitsCombined getSenderRiskLimit:"+txnObj.getSenderRiskLimit()+" message :"+triggeredAmountMsgs.toString(), "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
			       // txnObj.setSenderRiskLimit(riskLimitErrMsg); //by yash
			        //riskLimitErrMsg = String.join(", ", triggeredAmountMsgs);
			        // isSenderRiskLimitCompatible = false;   *** commented on 15th Sept by Robin/Yash for risk limit issue Transaction status False is being set in BranchTool

			        Logger.log("\n*** Risk Limit(s) triggered (count check): " + countLimitsCombined + "\n*** Combined Risk Limit Error Message :"+riskLimitErrMsg, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
			    }
				/** ENd of Txn count check **/
			
			} //END of ALN check - Robin
			else
			{
				if (riskLmtTxnAmtDailyLimit < (sendTxnAmtDailyLimit + sendPendingAmt + transactionAmt)) 
				{
					
					balance = riskLmtTxnAmtDailyLimit - (sendTxnAmtDailyLimit + sendPendingAmt);
					Logger.log("\n 2110 balance : "+balance+": riskLmtTxnAmtDailyLimit :"+riskLmtTxnAmtDailyLimit+": sendTxnAmtDailyLimit :"+sendTxnAmtDailyLimit+": sendPendingAmt :"+sendPendingAmt, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
					
					
					senderRiskLimit="DAILY";
					txnObj.setSenderRiskLimit("DAILY");
					
					Logger.log("\n *** 2068 senderRiskLimit txnObj.getSendGroupId() :"+txnObj.getSendGroupId()+" balance : "+balance+": riskLmtTxnAmtDailyLimit :"+riskLmtTxnAmtDailyLimit+": sendTxnAmtDailyLimit :"+sendTxnAmtDailyLimit+": sendPendingAmt :"+sendPendingAmt + "\n Daily Sender Limit Flag:-" + senderRiskLimit, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
	
					if(balance > 0.0 && balanceCheckflag)
					{
						isRiskLimitCompatible = false;
						if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
						{
							riskLimitErrCode = "RLERR1101";							
							riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" today.";
						}
						else
						{
							riskLimitErrCode = "";							
							//riskLimitErrMsg = "Sender daily transaction amount has been exceeded";
							riskLimitErrMsg = "Remitters send transaction amount is GRT EQ TO "+riskLmtTxnAmtDailyLimit +" USD in a single day.";
						}
						riskLimitErrParam.put("balance", balance);					
					}
					else
					{
						isRiskLimitCompatible = false;
						if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
						{
							riskLimitErrCode = "RLERR1102";					
	
							riskLimitErrMsg = "You have exceeded the transaction limit for the day.";
							Map<String, String> map = new HashMap<String, String>();
							
							if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
							{
								map.put("context", ""+df.format(riskLmtTxnAmtDailyLimit));
							}
							else
							{
								map.put("context", ""+riskLmtTxnAmtDailyLimit);
							}
							
							if("IUK".equals(txnObj.getSendGroupId()))
								map.put("currency", "£");
							else
								map.put("currency", ""+txnObj.getSendCurrencyCode());
							
							if(txnObj.getProgramCode().toUpperCase().indexOf("_NTB") > -1)
								riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.dailyLimit_"+txnObj.getSendGroupId()+".violated",map,language);
							else
								riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.dailyLimit.violated",map,language);
						}
						else
						{
							riskLimitErrCode = "";	
							riskLimitErrMsg = "Remitters send transaction amount is GRT EQ TO "+riskLmtTxnAmtDailyLimit+" USD in a single day.";
						}
					}
	
					isSenderRiskLimitCompatible = false;
					Logger.log("\n 2164 " , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
	
				}
				//Weekly Amount Risk Limit Check
				else if(riskLmtTxnAmtWeeklyLimit < (sendTxnAmtWeeklyLimit + sendPendingAmt + transactionAmt))
				{
					balance = riskLmtTxnAmtWeeklyLimit - (sendTxnAmtWeeklyLimit + sendPendingAmt);
					senderRiskLimit="WEEKLY";
					txnObj.setSenderRiskLimit("WEEKLY");
					Logger.log("\n*** 2119 senderRiskLimit:-"+ senderRiskLimit +"\n balance : "+balance, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
					if(balance > 0.0 && balanceCheckflag)
					{
						isRiskLimitCompatible = false;
						if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
						{
							riskLimitErrCode = "RLERR1103";
							riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" this week.";
						}
						else
						{
							riskLimitErrCode = "";
							//riskLimitErrMsg = "Sender Weekly transaction amount has been exceeded";
							riskLimitErrMsg = "Remitters send transaction amount is GRT EQ TO "+riskLmtTxnAmtWeeklyLimit+" USD in a week.";
						}
						riskLimitErrParam.put("balance", balance);					
					}
					else
					{
						isRiskLimitCompatible = false;
						if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
						{
							riskLimitErrCode = "RLERR1104";
							riskLimitErrMsg = "You have exceeded the transaction Amount limit for this week.";
							Map<String, String> map = new HashMap<String, String>();
												
							BigDecimal bigTransactionAmt = new BigDecimal("" + riskLmtTxnAmtWeeklyLimit);
							map.put("context", ""+bigTransactionAmt);
							
							if("IUK".equals(txnObj.getSendGroupId()))
								map.put("currency", "£");
							else
								map.put("currency", ""+txnObj.getSendCurrencyCode());
							
							riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.weeklyLimit.violated",map,language);
						}
						else
						{
							riskLimitErrCode = "";	
							riskLimitErrMsg = "Remitters send transaction amount is GRT EQ TO "+riskLmtTxnAmtWeeklyLimit+" USD in a week.";
						}
					}
	
					isSenderRiskLimitCompatible = false;
					Logger.log("\n 2212. " , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				}
				//Monthly Amount Risk Limit Check
				else if(riskLmtTxnAmtMonthlyLimit < (sendTxnAmtMonthlyLimit + sendPendingAmt + transactionAmt))
				{
					balance = riskLmtTxnAmtMonthlyLimit - (sendTxnAmtMonthlyLimit + sendPendingAmt);
					//Logger.log("balance : "+balance, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
					senderRiskLimit="MONTHLY";
					txnObj.setSenderRiskLimit("MONTHLY");
					if(balance > 0.0 && balanceCheckflag)
					{
						isRiskLimitCompatible = false;
						if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
						{
							riskLimitErrCode = "RLERR1105";	
							riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" this month.";
						}					
						else
						{
							riskLimitErrCode = "";
							//riskLimitErrMsg = "Sender Monthly transaction amount has been exceeded";
							riskLimitErrMsg = "Remitters send transaction amount is GRT EQ TO "+riskLmtTxnAmtMonthlyLimit+" USD in a month.";
						}
						
						riskLimitErrParam.put("balance", balance);	
						Logger.log("\n 2236 riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
					}
					else
					{
						isRiskLimitCompatible = false;
						if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
						{
							riskLimitErrCode = "RLERR1106";
							//riskLimitErrMsg = "You have exceeded the transaction amount limit for this month.";
							
							Map<String, String> map = new HashMap<String, String>();
							
							if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
							{
								map.put("context", ""+df.format(riskLmtTxnAmtMonthlyLimit));
							}
							else
							{
								map.put("context", ""+riskLmtTxnAmtMonthlyLimit);
							}
							
							if("IUK".equals(txnObj.getSendGroupId()))
								map.put("currency", "£");
							else
								map.put("currency", ""+txnObj.getSendCurrencyCode());
							
							riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.monthlyLimit.violated",map,language);
						}					
						else
						{
							riskLimitErrCode = "";
							//riskLimitErrMsg = "Sender Monthly transaction amount has been exceeded";
							riskLimitErrMsg = "Remitters send transaction amount is GRT EQ TO "+riskLmtTxnAmtMonthlyLimit+" USD in a month.";
						}
					}
	
					isSenderRiskLimitCompatible = false;
					Logger.log("\n 2267 riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				}
				//Quarterly Amount Risk Limit Check
				else if(riskLmtTxnAmtQuarterlyLimit < (sendTxnAmtQuarterlyLimit + sendPendingAmt + transactionAmt))
				{
					balance = riskLmtTxnAmtQuarterlyLimit - (sendTxnAmtQuarterlyLimit + sendPendingAmt);
					senderRiskLimit="QUARTERLY";
					txnObj.setSenderRiskLimit("QUARTERLY");
					//Logger.log("balance : "+balance, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
					if(balance > 0.0 && balanceCheckflag)
					{
						isRiskLimitCompatible = false;
						if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
						{
							riskLimitErrCode = "RLERR1107";
							riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" this quarter.";
						}										
						else
						{
							riskLimitErrCode = "";
							//riskLimitErrMsg = "Sender Quarterly transaction amount has been exceeded";
							riskLimitErrMsg = "Remitters send transaction amount is GRT EQ TO "+riskLmtTxnAmtQuarterlyLimit+" USD in a quarter.";
						}					
						
						riskLimitErrParam.put("balance", balance);	
						Logger.log("\n 2291 riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
					}
					else
					{
						isRiskLimitCompatible = false;
						if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
						{
							riskLimitErrCode = "RLERR1108";
						
							
							riskLimitErrMsg = "You have exceeded the transaction amount limit for this quarter.";
							
							Map<String, String> map = new HashMap<String, String>();
							map.put("context", ""+riskLmtTxnAmtQuarterlyLimit);
							
							if("IUK".equals(txnObj.getSendGroupId()))
								map.put("currency", "£");
							else
								map.put("currency", ""+txnObj.getSendCurrencyCode());
							
							riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.quarterlyLimit.violated",map,language);
						}										
						else
						{
							riskLimitErrCode = "";
							//riskLimitErrMsg = "Sender Quarterly transaction amount has been exceeded";
							riskLimitErrMsg = "Remitters send transaction amount is GRT EQ TO "+riskLmtTxnAmtQuarterlyLimit+" USD in a quarter.";
						}
					}
	
					isSenderRiskLimitCompatible = false;
					Logger.log("\n 2315 riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				}
				//Half Yearly Amount Risk Limit Check
				else if(riskLmtTxnAmtHalfyearlyLimit < (sendTxnAmtHalfYearlyLimit + sendPendingAmt + transactionAmt))
				{
					balance = riskLmtTxnAmtHalfyearlyLimit - (sendTxnAmtHalfYearlyLimit + sendPendingAmt);
					
					senderRiskLimit="HALF_YEARLY";
					txnObj.setSenderRiskLimit("HALF_YEARLY");
					
					Logger.log("\n 2325 balance : "+balance+"\n*** 2247 Half-Yearly Flag:-"+senderRiskLimit, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
					if(balance > 0.0 && balanceCheckflag)
					{
						isRiskLimitCompatible = false;
						if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
						{
							riskLimitErrCode = "RLERR1109";						
							riskLimitErrMsg = "Based on our risk limits,you can transact upto amount "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" this half of the year.";
						}															
						else
						{
							riskLimitErrCode = "";
							//riskLimitErrMsg = "Sender half yearly sender transaction amount has been exceeded";
							riskLimitErrMsg = "Remitters send transaction amount is GRT EQ TO "+riskLmtTxnAmtHalfyearlyLimit+" USD in a half year.";
						}
						riskLimitErrParam.put("balance", balance);		
						Logger.log("\n 2340 riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
					}
					else
					{
						isRiskLimitCompatible = false;
						if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
						{
							riskLimitErrCode = "RLERR1110";			
						
							
							riskLimitErrMsg = "You have exceeded the transaction amount limit for this half of the year.";
							Map<String, String> map = new HashMap<String, String>();
							map.put("context", ""+riskLmtTxnAmtHalfyearlyLimit);
							
							if("IUK".equals(txnObj.getSendGroupId()))
								map.put("currency", "£");
							else
								map.put("currency", ""+txnObj.getSendCurrencyCode());
							
							riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.halfYearlyLimit.violated",map,language);
						}															
						else
						{
							riskLimitErrCode = "";
							//riskLimitErrMsg = "Sender half yearly sender transaction amount has been exceeded";
							riskLimitErrMsg = "Remitters send transaction amount is GRT EQ TO "+riskLmtTxnAmtHalfyearlyLimit+" USD in a half year.";
						}
						Logger.log("\n 2360 riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
					}
	
					isSenderRiskLimitCompatible = false;
				}
				//Yearly Amount Risk Limit Check
				else if(riskLmtTxnAmtAnnualLimit < (sendTxnAmtAnnualLimit + sendPendingAmt + transactionAmt))
				{
					balance = riskLmtTxnAmtAnnualLimit - (sendTxnAmtAnnualLimit + sendPendingAmt);
					
					senderRiskLimit="YEARLY";
					txnObj.setSenderRiskLimit("YEARLY");
					
					Logger.log("\n 2373 balance : "+balance+"\n*** 2182 Annual Flag:-"+senderRiskLimit, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
					if(balance > 0.0 && balanceCheckflag)
					{
						isRiskLimitCompatible = false;
						if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
						{
							riskLimitErrCode = "RLERR1111";						
							riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" this year.";
						}																				
						else
						{
							riskLimitErrCode = "";
							//riskLimitErrMsg = "Sender yearly transaction amount has been exceeded";
							riskLimitErrMsg = "Remitters send transaction amount is GRT EQ TO "+riskLmtTxnAmtAnnualLimit+" USD for the year";
						}
						txnObj.setSenderRiskLimit("YEARLY");
						riskLimitErrParam.put("balance", balance);	
						Logger.log("\n 2389 riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
					}
					else
					{
						isRiskLimitCompatible = false;
						if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
						{
							riskLimitErrCode = "RLERR1112";
							//riskLimitErrMsg = "You have exceeded the transaction amount limit for this year.";
						
							Map<String, String> map = new HashMap<String, String>();
							map.put("context", ""+riskLmtTxnAmtAnnualLimit);
	
							if("IUK".equals(txnObj.getSendGroupId()))
								map.put("currency", "£");
							else
								map.put("currency", ""+txnObj.getSendCurrencyCode());
							
							riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.yearlyLimit.violated",map,language);
						}																				
						else
						{
							riskLimitErrCode = "";
							//riskLimitErrMsg = "Sender yearly transaction amount has been exceeded";
							riskLimitErrMsg = "Remitters send transaction amount is GRT EQ TO "+riskLmtTxnAmtAnnualLimit+" USD for the year.";
						}
						Logger.log("\n 2408  riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
					}
	
					isSenderRiskLimitCompatible = false;
				}	
				
				//No of Transaction Limit Check
				//Daily No of Transaction Limit Check
				else if (riskLmtDailyTxnNoLimit <= sendDailyTxnNoLimit + sendPendingTxns)
				{
					isRiskLimitCompatible = false;
					
					if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
					{
						riskLimitErrCode = "RLERR1201";
						riskLimitErrMsg = "You have exceeded the limit on the number of transactions for the day.";
					}
					else {
						riskLimitErrCode = "";
						riskLimitErrMsg = "Sender transaction count is "+ riskLmtDailyTxnNoLimit +" for the day.";
					}
					
					
					senderRiskLimit="DAILY";
					txnObj.setSenderRiskLimit("DAILY");
					Logger.log("\n*** 2334 Daily TxnNoLimit senderRiskLimit Flag : "+senderRiskLimit, "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
			
					isSenderRiskLimitCompatible = false;
				}
				//Weekly No of Transaction Limit Check
				else if (riskLmtWeeklyTxnNoLimit <= sendWeeklyTxnNoLimit + sendPendingTxns)
				{
					isRiskLimitCompatible = false;
					if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
					{
						riskLimitErrCode = "RLERR1202";
						riskLimitErrMsg = "You have exceeded the limit on the number of transactions for the week.";
					}
					else {
						riskLimitErrCode = "";
						riskLimitErrMsg = "Sender transaction count is "+ riskLmtWeeklyTxnNoLimit +" for the week.";
					}
									
					senderRiskLimit="WEEKLY";
					txnObj.setSenderRiskLimit("WEEKLY");
					isSenderRiskLimitCompatible = false;
					Logger.log("\n 2454  riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				}
				//Monthly No of Transaction Limit Check
				else if (riskLmtMonthlyTxnNoLimit <= sendMonthlyTxnNoLimit + sendPendingTxns)
				{
					isRiskLimitCompatible = false;
					if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
					{
						riskLimitErrCode = "RLERR1203";		
						riskLimitErrMsg = "You have exceeded the limit on the number of transactions for this month.";
					}				
					else {
						riskLimitErrCode = "";
						riskLimitErrMsg = "Sender transaction count is "+ riskLmtMonthlyTxnNoLimit +" for the month.";
					}				
					
					senderRiskLimit="MONTHLY";
					txnObj.setSenderRiskLimit("MONTHLY");
				
					isSenderRiskLimitCompatible = false;
					Logger.log("\n 2474  riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				}
				//Quarterly No of Transaction Limit Check
				else if (riskLmtQuarterlyTxnNoLimit <= sendQuarterlyTxnNoLimit + sendPendingTxns)
				{
					isRiskLimitCompatible = false;
					if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
					{
						riskLimitErrCode = "RLERR1204";	
						riskLimitErrMsg = "You have exceeded the limit on the number of transactions for the quarter.";
					}								
					else 					
					{
						riskLimitErrCode = "";
						riskLimitErrMsg = "Sender transaction count is "+ riskLmtHalfyearlyTxnNoLimit +" for the quarter.";
					}				
					
					senderRiskLimit="QUARTERLY";
					txnObj.setSenderRiskLimit("QUARTERLY");
					isSenderRiskLimitCompatible = false;
					Logger.log("\n 2494  riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				}
				//Half Yearly No of Transaction Limit Check
				else if (riskLmtHalfyearlyTxnNoLimit <= sendHalfYearlyTxnNoLimit + sendPendingTxns) 
				{
					isRiskLimitCompatible = false;
					if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
					{
						riskLimitErrCode = "RLERR1205";	
						riskLimitErrMsg = "You have exceeded the limit on the number of transactions for this half of the year.";
					}											
					else 					
					{
						riskLimitErrCode = "";
						riskLimitErrMsg = "Sender transaction count is "+ riskLmtHalfyearlyTxnNoLimit +" for this half of the year.";
					}	
					
					
					senderRiskLimit="HALF_YEARLY";
					txnObj.setSenderRiskLimit("HALF_YEARLY");
					isSenderRiskLimitCompatible = false;
					Logger.log("\n 2515  riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				}
				//Yearly No of Transaction Limit Check
				else if (riskLmtAnnualTxnNoLimit <= sendAnnualTxnNoLimit + sendPendingTxns)
				{
					isRiskLimitCompatible = false;
					if(!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
					{
						riskLimitErrCode = "RLERR1206";
						riskLimitErrMsg = "You have exceeded the limit on the number of transactions for the year.";
					}															
					else 					
					{
						riskLimitErrCode = "";
						riskLimitErrMsg = "Sender transaction count is "+ riskLmtAnnualTxnNoLimit +" for the year.";
					}	
					
					
					senderRiskLimit="YEARLY";
					txnObj.setSenderRiskLimit("YEARLY");
					isSenderRiskLimitCompatible = false;
					Logger.log("\n 2536  riskLimitErrMsg: " + riskLimitErrMsg , "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
				}
				else
				{				
					isSenderRiskLimitCompatible = true;
					Logger.log("\n 2541 " + (txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Sender Risk Limit Compatible for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
				}
			} //Else for other partners
		}
		else
		{
			isSenderRiskLimitCompatible = true;
			Logger.log("\n 2547 " + (txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Risk Limit not applicable for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
		}	
		Logger.log("\n*** 2415 Final End senderRiskLimit Flag : "+senderRiskLimit +"\n***2431 Final Risk Flag Reason:- "+ riskLimitErrMsg + "\n txnObj.setSenderRiskLimitReason:-"+txnObj.getSenderRiskLimitReason(), "GroupRiskLimit.java", "RiskLimitRules", null, Logger.INFO);
		Logger.log("\n** Final Check for Flag isSenderRiskLimitCompatible :" + isSenderRiskLimitCompatible + "\n ** isRiskCompatible :"+isRiskLimitCompatible , "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,txnObj.getSendGroupId());
		txnObj.setSenderRiskLimitReason(riskLimitErrMsg);
		//txnObj.setSenderRiskLimit(senderRiskLimit);
	}
	
	public ArrayList getRiskLimitRulesForCustomer(ArrayList reqData) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		//isRiskLimitDefine 				= false;
		
		//limitApplicableFlag = checkLimitApplicableFlag((String)reqData.get(0));

		if(!"DUMMYUSERID".equals((String)reqData.get(1)))
		{	
			query.append(" SELECT							");  
			query.append("		groupCustRiskLimitId,		"); 
			query.append("		roleId,						"); 
			query.append("		minTxnLimit,				"); 
			query.append("		maxTxnLimit,				"); 
			query.append("		txnAmtDailyLimit,			"); 
			query.append("		dailyTxnNoLimit,			"); //5
			query.append("		txnAmtWeeklyLimit,			"); 
			query.append("		weeklyTxnNoLimit,			"); 
			query.append("		txnAmtMonthlyLimit,			"); 
			query.append("		monthlyTxnNoLimit,			"); 
			query.append("		txnAmtQuarterlyLimit,		"); //10
			query.append("		quarterlyTxnNoLimit,		"); 
			query.append("		txnAmtHalfyearlyLimit,		"); 
			query.append("		halfyearlyTxnNoLimit,		"); 
			query.append("		txnAmtAnnualLimit,			"); 
			query.append("		annualTxnNoLimit,			"); //15
			query.append("		isRiskLimitApplicable,		"); 
			query.append("		allowResetFlag,				"); 
			query.append("		limitType,					");
			query.append("		limitCountryCode,			");
			query.append("		limitCurrencyCode			");
			query.append(" FROM 							"); 
			query.append(" 		GroupCustomerRiskLimitRules	"); 
			query.append(" WHERE 							"); 
			query.append("		groupId				= ?		"); 
			query.append(" AND	userId				= ?		");
			query.append(" AND	recordStatus		= 'A'	");
			query.append(" AND	sendCountryCode		= ?		");
			query.append(" AND	sendCurrencyCode	= ?		");
			query.append(" AND	recvCountryCode		= ?		");
			query.append(" AND	recvCurrencyCode	= ?		");
			query.append(" AND	sendModeCode		= ?		");
			query.append(" AND	programCode			= ?		");
			query.append(" AND	roleId				= ?		");
			query.append(" AND	isActive			= 'Y'	");
				
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);
			params.add((String)reqData.get(3));
			paramTypes.add(0);
			params.add((String)reqData.get(4));
			paramTypes.add(0);
			params.add((String)reqData.get(5));
			paramTypes.add(0);
			params.add((String)reqData.get(6));
			paramTypes.add(0);
			params.add((String)reqData.get(7));
			paramTypes.add(0);
			params.add((String)reqData.get(8));
			paramTypes.add(0);
	
			try
			{			
				Logger.log("getRiskLimitRules GroupCustomerRiskLimitRules query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,(String)reqData.get(0));
				result = repository.getRepositoryItems(query, params, paramTypes,(String)reqData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskLimitRules GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,(String)reqData.get(0));
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}
		}

		if(result == null || result.size() == 0)
		{
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 		= new StringBuffer();
			result 		= new ArrayList();	

			query.append(" SELECT							");  
			query.append("		groupRiskLimitId,			"); 
			query.append("		roleId,						"); 
			query.append("		minTxnLimit,				"); 
			query.append("		maxTxnLimit,				"); 
			query.append("		txnAmtDailyLimit,			"); 
			query.append("		dailyTxnNoLimit,			"); //5
			query.append("		txnAmtWeeklyLimit,			"); 
			query.append("		weeklyTxnNoLimit,			"); 
			query.append("		txnAmtMonthlyLimit,			"); 
			query.append("		monthlyTxnNoLimit,			"); 
			query.append("		txnAmtQuarterlyLimit,		"); //10
			query.append("		quarterlyTxnNoLimit,		"); 
			query.append("		txnAmtHalfyearlyLimit,		"); 
			query.append("		halfyearlyTxnNoLimit,		"); 
			query.append("		txnAmtAnnualLimit,			"); 
			query.append("		annualTxnNoLimit,			"); //15
			query.append("		isRiskLimitApplicable,		"); 
			query.append("		'Y'	,						"); 
			query.append("		limitType					");//18
			query.append(" FROM 							"); 
			query.append(" 		GroupRiskLimitRules			"); 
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
			query.append(" AND	isRiskLimitApplicable = 'Y' ");
				
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);
			params.add((String)reqData.get(3));
			paramTypes.add(0);
			params.add((String)reqData.get(4));
			paramTypes.add(0);
			params.add((String)reqData.get(5));
			paramTypes.add(0);
			params.add((String)reqData.get(6));
			paramTypes.add(0);
			params.add((String)reqData.get(7));
			paramTypes.add(0);
			params.add((String)reqData.get(8));
			paramTypes.add(0);

			try
			{
				Logger.log("getRiskLimitRules GroupRiskLimitRules query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO,(String)reqData.get(0));
				result = repository.getRepositoryItems(query, params, paramTypes,(String)reqData.get(0));

			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskLimitRules GroupRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL,(String)reqData.get(0));
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}
		}
		
		return result;
	}
	
	private void checkSenderOccupationRiskLimits(TransactionDataObj txnObj) {
		
		Double balance = 0.0;
		boolean balanceCheckflag = true;
		DecimalFormat df = new DecimalFormat("0");
		
		if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
		{
			balanceCheckflag = false;
		}

		if (txnObj.getLimitonOccupation().equals("Y")) 
		{ 
			String language = SQLRepository.getDBLanguage(txnObj.getSendGroupId());
			
			getSenderOccupationLimitData(txnObj);//get occupation limit data
			
			//getSenderTxnData(txnObj);//get txn data i.e last24Hours,last30Days
			
			//occupation based per txn Risk Limit Check
			if (sendOccPerTxnAmtLimit < transactionAmt) 
			{
				
				balance = sendOccPerTxnAmtLimit;
				Logger.log("Occupation Per Txn : "+balance, "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);
				
				if(balance > 0.0 && balanceCheckflag)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "OLERR1001";
					riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" today.";
					riskLimitErrParam.put("balance", balance);					
				}
				else
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "OLERR1001";
					//riskLimitErrMsg = "You have exceeded the transaction limit for the day.";
					
					Map<String, String> map = new HashMap<String, String>();
					
					if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
					{
						map.put("context", ""+df.format(sendOccPerTxnAmtLimit));
					}
					else
					{
						map.put("context", ""+sendOccPerTxnAmtLimit);
					}
					
					if("IUK".equals(txnObj.getSendGroupId()))
						map.put("currency", "ï¿½");
					else
						map.put("currency", ""+txnObj.getSendCurrencyCode());
					
					riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.occupationPerTxnLimit.violated",map,language);
				}

				isSenderRiskLimitCompatible = false;

			}
			//occupation based Daily Amount Risk Limit Check
			else if (sendOccTxnAmtDailyLimit < (sendOccTxnAmtDailyUtilize + sendPendingAmt + transactionAmt)) 
			{
				
				balance = sendOccTxnAmtDailyLimit - (sendOccTxnAmtDailyUtilize + sendPendingAmt);
				Logger.log("sendOccTxnAmtDailyLimit Available: "+balance, "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);
				
				
				if(balance > 0.0 && balanceCheckflag)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "OLERR1002";
					riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" today.";
					riskLimitErrParam.put("balance", balance);					
				}
				else
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "OLERR1002";
					//riskLimitErrMsg = "You have exceeded the transaction limit for the day.";
					
					Map<String, String> map = new HashMap<String, String>();
					
					if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
					{
						map.put("context", ""+df.format(sendOccTxnAmtDailyLimit));
					}
					else
					{
						map.put("context", ""+sendOccTxnAmtDailyLimit);
					}
					
					if("IUK".equals(txnObj.getSendGroupId()))
						map.put("currency", "ï¿½");
					else
						map.put("currency", ""+txnObj.getSendCurrencyCode());
					
					riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.occupationDailyLimit.violated",map,language);
				}

				isSenderRiskLimitCompatible = false;

			}
			//Monthly Amount Risk Limit Check
			else if(sendOccTxnAmtMonthlyLimit < (sendOccTxnAmtMonthlyUtilize + sendPendingAmt + transactionAmt))
			{
				balance = sendOccTxnAmtMonthlyLimit - (sendOccTxnAmtMonthlyUtilize+ sendPendingAmt);
				Logger.log("sendOccTxnAmtMonthlyLimit : "+balance, "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);
				
				if(balance > 0.0 && balanceCheckflag)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "OLERR1003";
					riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" this month.";
					riskLimitErrParam.put("balance", balance);					
				}
				else
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "OLERR1003";
					//riskLimitErrMsg = "You have exceeded the transaction limit for this month.";
					
					Map<String, String> map = new HashMap<String, String>();
					
					if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
					{
						map.put("context", ""+df.format(sendOccTxnAmtMonthlyLimit));
					}
					else
					{
						map.put("context", ""+sendOccTxnAmtMonthlyLimit);
					}
					
					if("IUK".equals(txnObj.getSendGroupId()))
						map.put("currency", "ï¿½");
					else
						map.put("currency", ""+txnObj.getSendCurrencyCode());
					
					riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.occupationMonthlyLimit.violated",map,language);
				}

				isSenderRiskLimitCompatible = false;
			}
					
			//Occupation Based Monthly No of Transaction Limit Check
			else if (sendOccTxnMonthlyCountLimit <= sendOccTxnMonthlyCountUtilize + sendPendingTxns)
			{
				isRiskLimitCompatible = false;
				riskLimitErrCode = "OLERR1201";
				riskLimitErrMsg = "You have exceeded occupation limit on the number of transactions for this month.";
			
				isSenderRiskLimitCompatible = false;
			}
			else
			{				
				isSenderRiskLimitCompatible = true;
				Logger.log((txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Sender Risk Limit Compatible for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING,txnObj.getSendGroupId());
			}
		}
		else
		{
			//isSenderRiskLimitCompatible = true;
			//Logger.log((txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Risk Limit not applicable for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING,txnObj.getSendGroupId());
		}		
	}
	
	public void getSenderOccupationLimitData(TransactionDataObj txnObj) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT							"); 
		query.append("		occId,						"); //0
		query.append("		perTXNAmt,					"); //1
		query.append("		dailyLimit,					"); //2
		query.append("		last30Days,					"); //3
		query.append("		last30DaysTXNCnt			"); //4
		query.append(" FROM 							"); 
		query.append(" 		OccupationLimit				"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	occId				= ?		");
		query.append(" AND	isActive			= 'Y'	");
			
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getOccupationId());
		paramTypes.add(0);
		
		try
		{			
			Logger.log("getSenderOccLimitData SenderTransactionDetails query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderOccLimitData GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "RiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
			
		if(null == result || result.isEmpty())
		{
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 		= new StringBuffer();
			result 		= new ArrayList();
			
			query.append(" SELECT							"); 
			query.append("		a.occId,					"); //0
			query.append("		a.perTXNAmt,				"); //1
			query.append("		a.dailyLimit,				"); //2
			query.append("		a.last30Days,				"); //3
			query.append("		a.last30DaysTXNCnt			"); //4
			query.append(" FROM 							"); 
			query.append(" 		OccupationLimit a,			");
			query.append(" 		Occupation b				");
			query.append(" WHERE 							"); 
			query.append("		a.groupId				= ?	"); 
			query.append(" AND	b.occupationName		= 'No Occupation'");
			query.append(" AND	a.isActive			= 'Y'	");
			query.append(" AND	a.occId=b.occId				");
			query.append(" AND	a.groupId=b.groupId			");
				
			params.add(txnObj.getSendGroupId());
			paramTypes.add(0);
			
			try
			{			
				Logger.log("getSenderOccLimitData1 SenderTransactionDetails query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in getSenderOccLimitData1 GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "RiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}
		}
		
		if(null != result || result.size() > 0)
		{
			String [] temp				= (String [])result.get(0);
			
			sendOccPerTxnAmtLimit 		= Double.parseDouble(temp[1]);
			sendOccTxnAmtDailyLimit		= Double.parseDouble(temp[2]);
			sendOccTxnAmtMonthlyLimit	= Double.parseDouble(temp[3]);
			sendOccTxnMonthlyCountLimit	= Integer.parseInt(temp[4]);
			
			Logger.log("occupationLimits : "+txnObj.getOccupationId()+","+sendOccPerTxnAmtLimit+","+sendOccTxnAmtDailyLimit+","+sendOccTxnAmtMonthlyLimit+","+sendOccTxnMonthlyCountLimit, "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);
		}
		else
		{
			sendOccPerTxnAmtLimit 		= 0.0;
			sendOccTxnAmtDailyLimit		= 0.0;
			sendOccTxnAmtMonthlyLimit	= 0.0;
			sendOccTxnMonthlyCountLimit	= 0;
		}
	}
	
	public void getSenderTxnData(TransactionDataObj txnObj) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
			
		query.append(" SELECT															"); 
		query.append(" (																"); 
		query.append("		SELECT SUM (a.convSendAmount)								");
		query.append("		FROM 	Transactions a,										"); 
		query.append("				TransactionStatusDetails b							"); 
		query.append("		WHERE 	a.sendGroupId IN ("+txnObj.getSendAllGroupIds()+") 	"); 
		query.append("		AND 	a.sendUserId IN ("+txnObj.getSendAllUserIds()+") 	");
		query.append("		AND 	b.statusCode IN ('152','203','101','151')		 	");
		query.append("		AND 	b.recordStatus = 'A'								");
		
		if("SQL".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId()))) {
		    query.append("     AND a.bookingDate >= DATEADD(day, -1, GETDATE())	 		");
		} else {
		    query.append("     AND a.bookingDate >= (CURRENT_TIMESTAMP - INTERVAL '1 day') ");
		}
		
		query.append("		AND 	a.rgtn = b.rgtn									 	");
		query.append("		AND 	a.sendCountryCode=?	 								");
		query.append("		AND 	a.sendCurrencyCode= ?							 	");
		query.append(" ) as last24TxnAmt,												");
		query.append(" (																"); 
		query.append("		SELECT SUM (a.convSendAmount)								");
		query.append("		FROM 	Transactions a,										"); 
		query.append("				TransactionStatusDetails b							"); 
		query.append("		WHERE 	a.sendGroupId IN ("+txnObj.getSendAllGroupIds()+") 	"); 
		query.append("		AND 	a.sendUserId IN ("+txnObj.getSendAllUserIds()+") 	");
		query.append("		AND 	b.statusCode IN ('152','203','101','151')		 	");
		query.append("		AND 	b.recordStatus = 'A'								");

         if("SQL".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
         {
                  query.append("     AND a.bookingDate >= DATEADD(day, -30, GETDATE())	 		");
         } 
         else {
                  query.append("     AND a.bookingDate >= (CURRENT_TIMESTAMP - INTERVAL '30 day') ");
        }
         
		query.append("		AND 	a.rgtn = b.rgtn									 	");
		query.append("		AND 	a.sendCountryCode=?	 								");
		query.append("		AND 	a.sendCurrencyCode= ?							 	");
		query.append(" ) as last30DaysTxnAmt,											");
		query.append(" (																"); 
		query.append("		SELECT COUNT (a.rgtn)										");
		query.append("		FROM 	Transactions a,										"); 
		query.append("				TransactionStatusDetails b							"); 
		query.append("		WHERE 	a.sendGroupId IN ("+txnObj.getSendAllGroupIds()+") 	"); 
		query.append("		AND 	a.sendUserId IN ("+txnObj.getSendAllUserIds()+") 	");
		query.append("		AND 	b.statusCode IN ('152','203','101','151')		 	");
		query.append("		AND 	b.recordStatus = 'A'								");

        if("SQL".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
        {
        	query.append("		AND 	a.bookingDate >= DATEADD(day, -30, GETDATE())	 	");
        }
        else 
        {
        	query.append(" AND a.bookingDate >= (CURRENT_TIMESTAMP - INTERVAL '30 day') ");
        }
        
		
		query.append("		AND 	a.rgtn = b.rgtn									 	");
		query.append("		AND 	a.sendCountryCode=?	 								");
		query.append("		AND 	a.sendCurrencyCode= ?							 	");
		query.append(" ) as last30DaysTxnAmt											");
		
			
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		
		try
		{			
			Logger.log("getSenderOccLimitData SenderTransactionDetails query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderOccLimitData GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "RiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
			
		
		if(null != result || result.size() > 0)
		{
			String [] temp				= (String [])result.get(0);
			
			sendOccTxnAmtDailyUtilize		=  	temp[0] == null ? 0.0 : Double.parseDouble(temp[0]);
			sendOccTxnAmtMonthlyUtilize		= 	temp[1] == null ? 0.0 : Double.parseDouble(temp[1]);
			sendOccTxnMonthlyCountUtilize	= 	temp[2] == null ? 0 : Integer.parseInt(temp[2]);
			
			Logger.log("occupationLimits : "+txnObj.getSendAllUserIds()+","+sendOccTxnAmtDailyUtilize+","+sendOccTxnAmtMonthlyUtilize+","+sendOccTxnMonthlyCountUtilize, "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);
		}
	}
	
	public ArrayList getActiveBusinessRule(String groupId,String txnType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									    ");
		query.append(" 		 ruleId,							    ");
		query.append("       ruleName							    ");
		query.append(" FROM 									    ");
		query.append(" 		BusinessRule							");
		query.append(" WHERE 									    ");
		query.append(" 		groupId=?	 				   			");
		query.append(" AND isActive			= 'Y'			  		");
		query.append(" AND  txnType			= ?						");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(txnType);
		paramTypes.add(0);

		try
		{
			Logger.log("getActiveBusinessRule"+query + " \n params : " +params , "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		return result;
	}
	
	public ArrayList getActiveBusinessRuleConditions(String groupId,String txnType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	

		query.append(" SELECT									    ");
		query.append(" 		 a.ruleName,						    ");
		query.append("       b.conditionStmt,					    ");
		query.append("       b.conditionValue					    ");
		query.append(" FROM 									    ");
		query.append(" 		BusinessRule a	,						");
		query.append(" 		BusinessRuleCondition b					");
		query.append(" WHERE 									    ");
		query.append(" 		a.groupId=?	 				   			");
		query.append(" AND  a.ruleId=b.ruleId						");
		query.append(" AND  a.isActive			= 'Y'				");
		query.append(" AND  a.txnType			= ?					");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(txnType);
		paramTypes.add(0);

		try
		{
			Logger.log("getActiveBusinessRuleConditions"+query + " \n params : " +params , "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveBusinessRuleConditions", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		return result;
	}
	
	public ArrayList getActiveBusinessRuleAction(String groupId,String txnType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	

		query.append(" SELECT									    ");
		query.append(" 		 a.ruleName,						    ");
		query.append("       b.actionStmt,					    	");
		query.append("       b.conditionValue					    ");
		query.append(" FROM 									    ");
		query.append(" 		BusinessRule a	,						");
		query.append(" 		BusinessRuleAction b					");
		query.append(" WHERE 									    ");
		query.append(" 		a.groupId=?	 				   			");
		query.append(" AND  a.ruleId=b.ruleId						");
		query.append(" AND  a.isActive			= 'Y'				");
		query.append(" AND  a.txnType			= ?					");

		params.add(groupId);
		paramTypes.add(0);
		params.add(txnType);
		paramTypes.add(0);

		try
		{
			Logger.log("getActiveBusinessRuleAction"+query + " \n params : " +params , "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveBusinessRuleAction", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		return result;
	}
	
	public ArrayList getActiveComplWhitelistRecords(ArrayList exRateData) {
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		com.api.remitGuru.component.util.dao.SQLRepository repository	= new com.api.remitGuru.component.util.dao.SQLRepository()	;

		EncryptionDecryption2 encDec = null;
		
		try
		{
			encDec = EncryptionDecryption2.getEncryptionDecryption();
		}	
		catch(Throwable t)
		{
			Logger.log("Error in getEncryptionDecryption-getActiveComplWhitelistList()", "GroupCustomerRiskLimit.java", "complianceWhitelistModule", t, Logger.CRITICAL, (String)exRateData.get(0));
		}
		
		try
		{
			selectQry.append(" SELECT							");
			selectQry.append("		businessRule				");
			selectQry.append(" FROM								");
			selectQry.append(" 		ComplianceWhitelistMaster   ");
			selectQry.append(" WHERE							");
			selectQry.append("		groupId 	= ? 			");
			selectQry.append("	AND	loginid 	= ? 			");
			selectQry.append("	AND	recvCountryCode  = ?		");
			selectQry.append("	AND	recvCurrencyCode = ? 		");
			selectQry.append("	AND	recvModeCode 	 = ? 		");
			
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			
			if (((String)exRateData.get(4)).equals("DC")) 
			{
				selectQry.append("	AND recvBankName = ?			");
				selectQry.append("	AND recvAccountNo = ?			");
				
				params.add((String)exRateData.get(5));
				paramTypes.add(0);
				params.add(encDec.encryptDE(((String)exRateData.get(6)).toUpperCase())); 
				paramTypes.add(0);
			}
			else if (((String)exRateData.get(4)).equals("MW")) 
			{
				selectQry.append("	AND recvMobileNo= ?				");
				selectQry.append("	AND recvWalletName=?			");
				
				params.add(encDec.encryptDE(((String)exRateData.get(7)).toUpperCase())); 
				paramTypes.add(0);
				params.add((String)exRateData.get(8));
				paramTypes.add(0);
			}
			else if (((String)exRateData.get(4)).equals("CP")) 
			{
				selectQry.append("	AND recvMobileNo =?				");
				
				params.add(encDec.encryptDE(((String)exRateData.get(7)).toUpperCase())); 
				paramTypes.add(0);
			}
			selectQry.append("		AND isActive 	= 'Y' 			");

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)exRateData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in getActiveComplWhitelistRecords execute query", "GroupCustomerRiskLimit.java", "complianceWhitelistModule", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveComplWhitelistRecords ", "GroupCustomerRiskLimit.java", "complianceWhitelistModule", t, Logger.CRITICAL,(String)exRateData.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}	
}
