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

public class GroupReceiverRiskLimit implements Serializable{
	

	private boolean isRiskLimitDefine = false;
	private boolean isAmountInRange = false;
	private boolean isReceiverRiskLimitCompatible = false;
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
	 * Stores receiver limit details
	 */
	double receiveTxnAmtDailyLimit			= 0.0;
	int receiveDailyTxnNoLimit				= 0;

	double receiveTxnAmtWeeklyLimit		= 0.0;
	int receiveWeeklyTxnNoLimit			= 0;

	double receiveTxnAmtMonthlyLimit		= 0.0;
	int receiveMonthlyTxnNoLimit			= 0;

	double receiveTxnAmtQuarterlyLimit		= 0.0;
	int receiveQuarterlyTxnNoLimit			= 0;

	double receiveTxnAmtHalfYearlyLimit	= 0.0;
	int receiveHalfYearlyTxnNoLimit		= 0;

	double receiveTxnAmtAnnualLimit		= 0.0;
	int receiveAnnualTxnNoLimit			= 0;

	double receivePendingAmt				= 0.0;
	int receivePendingTxns					= 0;	
	
	
	double receiveOccPerTxnAmtLimit				= 0.0;
	double receiveOccTxnAmtDailyLimit				= 0.0;
	double receiveOccTxnAmtMonthlyLimit			= 0.0;
	int receiveOccTxnMonthlyCountLimit				= 0;
	
	double receiveOccTxnAmtDailyUtilize				= 0.0;
	double receiveOccTxnAmtMonthlyUtilize				= 0.0;
	int receiveOccTxnMonthlyCountUtilize				= 0;
	
	
	DecimalFormat formatter = new DecimalFormat("#0.00");
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupReceiverRiskLimit(){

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
			
			Logger.log("addGroupRiskLimitRules()   insQry : " + insQry + "  \n params :"  + params, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,(String)groupcontactInfo.get(1));

			try 
			{				
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupcontactInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addGroupRiskLimitRules()", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, (String)groupcontactInfo.get(1));
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupRiskLimitRules()", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, (String)groupcontactInfo.get(1));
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
				//Logger.log("X : "+ x + " -     " + (String)grpCtryCurrencyInfo.get(x+1), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO);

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

					//Logger.log("Delete : "+ delQry.toString() +  "  \n  params : "  + params , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO);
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

					//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO);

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

					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO);
				}				
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupFee", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupFee", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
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
			Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, (String)riskData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)riskData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, (String)riskData.get(0));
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
			Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, (String)riskData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)riskData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupRiskLimitRulesForAmount", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, (String)riskData.get(0));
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
				Logger.log("Error in modifyGroupRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,(String)grpCtryCurrencyInfo.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, (String)grpCtryCurrencyInfo.get(1));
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
	 	
	public TransactionDataObj computeReceiverRiskLimit(TransactionDataObj txnObj) {
		
		Logger.log("\n 839 computeReceiverRiskLimit :: txnObj.getLimitWithFee() : "+txnObj.getLimitWithFee() + " txnObj.getExRateMdIdentifier(): " + txnObj.getExRateMdIdentifier() + " txnObj.getInterimRecvconvRate(): " + txnObj.getInterimRecvconvRate() + "\n\\ txnObj.getTransactionDestinationAmount() ::" +txnObj.getTransactionDestinationAmount() , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO);
		
		String idExRateMdAPI = txnObj.getExRateMdIdentifier();
		if (idExRateMdAPI == null || idExRateMdAPI.trim().isEmpty() || !"ExRateMdAPI".equalsIgnoreCase(idExRateMdAPI)) { //To escape check when request from exchange-rate-md
		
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
			data.add(txnObj.getProgramCode());                 // 10

			if("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
			data.add(txnObj.getRecvAgencyId());                            // 11
			data.add(txnObj.getReceiveModeCode());                            // 12
			}
			Logger.log("\n\n Before Calculation of RecvAmountInUSD data :" + data, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			
		try {
			/* String recvAmountInUSD = getRecvAmountInUSD(txnObj.getSendGroupId(), txnObj.getSendCountryCode(), txnObj.getSendCurrencyCode()
						, txnObj.getRecvCountryCode(), txnObj.getRecvCurrencyCode()
						, txnObj.getReceiveModeCode(), txnObj.getSendRoleId()
						, txnObj.getProcessingPartner(), txnObj.getTransactionDestinationAmount(), "" + txnObj.getTotalSpread(), txnObj.getProgramCode() ); */
			String recvAmountInUSD = getRecvAmountInUSD(data);
				
			recvAmountInUSD = (recvAmountInUSD == null || "".equalsIgnoreCase(recvAmountInUSD)) ? "0" : recvAmountInUSD; 
			txnObj.setInterimRecvconvRate(recvAmountInUSD); 	
			Logger.log("\n\n 852 recvAmountInUSD :" + recvAmountInUSD, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log("\n 856 4003 Error in getRecvAmountInUSD", "GroupReceiverRiskLimit.java","GroupReceiverRiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
		}
			
		txnObj = getReceiverRiskLimitRules(txnObj); 
		
		Logger.log("\n 861 txnObj :" + txnObj  , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		Logger.log("\n 862 isRiskLimitDefine: "+ isRiskLimitDefine + " txnObj.getLimitWithFee():"+ txnObj.getLimitWithFee() + " txnObj.getInterimRecvconvRate():"+ txnObj.getInterimRecvconvRate() , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		
		if(isRiskLimitDefine)
		{
			if(null != txnObj.getLimitWithFee() && "Y".equals(txnObj.getLimitWithFee()))
			{
				if(null != txnObj.getInterimRecvconvRate() && !"".equals(txnObj.getInterimRecvconvRate()))
				{
					//transactionAmt = Double.parseDouble(txnObj.getLimitSendAmount());
					transactionAmt = Double.parseDouble(txnObj.getInterimRecvconvRate());
					
					//txnObj.setLimitSendAmount("");
				}
				else
				{
					transactionAmt = Double.parseDouble(txnObj.getInterimRecvconvRate()); 
				}
			}
			else
			{
				transactionAmt = Double.parseDouble(txnObj.getInterimRecvconvRate());
			}
			
			Logger.log("\n 884 transactionAmt :" + transactionAmt + " txnObj.getInterimRecvconvRate(): "+ txnObj.getInterimRecvconvRate() + " xnObj.getTotalSpread():"+ txnObj.getTotalSpread() , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			//Logger.log("transactionAmt : "+transactionAmt, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);

			txnObj.setRiskLmtMinTxnLimit(""+riskLmtMinTxnLimit);
			txnObj.setRiskLmtMaxTxnLimit(""+riskLmtMaxTxnLimit);
			
			/*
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

					
					Logger.log("\n rateData : " + rateData +" :: convData :"+convData, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		
						
					if(null != convData && convData.size() > 0)
					{
						transactionAmt = Double.valueOf((String)convData.get("txnLimitAmount") == null ? "0" : (String)convData.get("txnLimitAmount"));
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in calling method getConveratedRate", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
				} 
			}
			*/
			
			Logger.log("\n 925 final transactionAmt : " + transactionAmt + " >= riskLmtMinTxnLimit:"+ riskLmtMinTxnLimit + " \n transactionAmt : " + transactionAmt + " <= riskLmtMaxTxnLimit:" + riskLmtMaxTxnLimit , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			
			if(transactionAmt >= riskLmtMinTxnLimit && transactionAmt <= riskLmtMaxTxnLimit)
			{			
				isAmountInRange = true; //transaction amount is between min and max transaction limits defined by Risk Limit Rules
			}
			else 
			{
				isAmountInRange = false; //transaction amount is not between min and max transaction limits defined by Risk Limit Rules
				
				Logger.log("\n 910 To Be deleted for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "] isRiskLimitDefine : " + isRiskLimitDefine + "  transactionAmt : " + transactionAmt + " riskLmtMinTxnLimit : "  +riskLmtMinTxnLimit + "  riskLmtMaxTxnLimit :" + riskLmtMaxTxnLimit + " isAmountInRange : "+ isAmountInRange + " getEquivalentUSDAmount :" + txnObj.getEquivalentUSDAmount(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.WARNING,txnObj.getSendGroupId());
				
				isRiskLimitCompatible = false;
				riskLimitErrCode = "RLERR1002";
				
				/*
				 * String language = SQLRepository.getDBLanguage(txnObj.getSendGroupId()); 
				
				if("IN".equalsIgnoreCase(txnObj.getSendCountryCode()) && !"INR".equalsIgnoreCase(txnObj.getLimitCurrencyCode()))
					riskLimitErrMsg = java.text.MessageFormat.format(EnvProperties.getMessage("constraint.dailyLimits.violated_"+txnObj.getSendGroupId(),language), txnObj.getLimitCurrencyCode(), formatter.format(Double.parseDouble(""+riskLmtMinTxnLimit)), formatter.format(Double.parseDouble(""+riskLmtMaxTxnLimit)));
				else
					riskLimitErrMsg = "As per our standard policy, you can send an amount between USD "+ formatter.format(Double.parseDouble(""+riskLmtMinTxnLimit)) + " - "+ formatter.format(Double.parseDouble(""+riskLmtMaxTxnLimit));
				*/
				
				riskLimitErrMsg = "As per our standard policy, receive amount should be between USD "+ formatter.format(Double.parseDouble(""+riskLmtMinTxnLimit)) + " - "+ formatter.format(Double.parseDouble(""+riskLmtMaxTxnLimit));
				riskLimitErrParam.put("riskLmtMinTxnLimit", riskLmtMinTxnLimit);
				riskLimitErrParam.put("riskLmtMaxTxnLimit", riskLmtMaxTxnLimit);
			}
			
			Logger.log("\n 951 isAmountInRange : " + isAmountInRange + " txnObj.getSendLoginId(): "+ txnObj.getSendLoginId() + " txnObj.getCalculationFlowIndentifer(): " + txnObj.getCalculationFlowIndentifer() , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			
			if(isAmountInRange)
			{
				if(txnObj.getSendLoginId().equals("DUMMYLOGINID") && txnObj.getSendUserId().equals("DUMMYUSERID")) //For Quick transfer calculation
				{
					isReceiverRiskLimitCompatible = true;			
				}
				else {
					
					if("ALN".equals(txnObj.getSendGroupId()) && "EXCHANGERATE".equals(txnObj.getCalculationFlowIndentifer()))
					{
						// No need to check further compliance limit
						Logger.log("\n 964 No need to check further compliance Risk limit. ", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
					}
					else
					{

					try {
						Logger.log("\n 962. ", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
						
						getReceiverLimitData(txnObj);
						
					} catch (Throwable t) {
						Logger.log("\n 967 Error in calling method getReceiverLimitData", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, txnObj.getSendGroupId());
					}

					try {
						Logger.log("\n 965. ", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
						
						checkReceiverRiskLimits(txnObj);
						
						Logger.log("\n 989 getReceiverRiskLimit: " +  txnObj.getReceiverRiskLimit()  + " getReceiverRiskLimitReason: " +  txnObj.getReceiverRiskLimitReason()  , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
						
					} catch (Throwable t) {
						Logger.log("Error in calling method checkReceiverRiskLimits", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, txnObj.getSendGroupId());
					}

					Logger.log("\n 968 txnObj.isGlobalRiskLimitApplicable() : " + txnObj.isGlobalRiskLimitApplicable(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
					
					try {
						
						if (txnObj.isGlobalRiskLimitApplicable()) {
							checkReceiverOccupationRiskLimits(txnObj); // checkReceiverOccupationRiskLimits
						}
						
					} catch (Throwable t) {
						Logger.log("Error in calling method checkReceiverOccupationRiskLimits", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, txnObj.getSendGroupId());
					}
					Logger.log("\n 997. ", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
					}
					Logger.log("\n 973. ", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				}

				Logger.log("\n 976 isReceiverRiskLimitCompatible: " + isReceiverRiskLimitCompatible  , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
				
				if(isReceiverRiskLimitCompatible)
				{
					isRiskLimitCompatible = true;					
				}
				
				Logger.log("\n 981 isReceiverRiskLimitCompatible: " + isReceiverRiskLimitCompatible + " isRiskLimitCompatible: "+ isRiskLimitCompatible  , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());

			}
			
			Logger.log("\n 984."  , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		}
		else
			isRiskLimitCompatible = true; //As per govinda if no definition set then make txn allowed.
		/*else
		{
			isRiskLimitCompatible = false;
			riskLimitErrCode = "RLERR1002";
			riskLimitErrMsg = "Receiver Risk Limit Not Define.";
			Logger.log("\n 957 Global / Customer Risk Limit not Define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.WARNING,txnObj.getSendGroupId());
		}
		*/
		Logger.log("\n 996."  , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		txnObj.setRiskLimitCompatible(isRiskLimitCompatible);
	
		//txnObj.set SenderRiskLimitCompatible(isReceiverRiskLimitCompatible);
		txnObj.setAmountInRange(isAmountInRange);
		txnObj.setRiskLimitDefine(isRiskLimitDefine);

		Logger.log("\n 1003 riskLimitErrCode: "  + riskLimitErrCode , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		if(!riskLimitErrCode.equals(""))
		{	
			txnObj.setTxnErrCode(riskLimitErrCode);
			txnObj.setTxnErrMsg(riskLimitErrMsg);
			txnObj.setTxnErrParam(riskLimitErrParam);
		}

		Logger.log("\n 973 " + (txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Receiver Risk Limit Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Is Global Risk Limit Flag : " + txnObj.isGlobalRiskLimitApplicable() + "\n"
			+ "Is Risk Limit Applicable : " + isRiskLimitApplicable + "\n"
			+ "Is Risk Limit Compatible : " + txnObj.isRiskLimitCompatible() + "\n"
			//+ "Is Sender Risk Limit Compatible : " + txnObj.isReceiverRiskLimitCompatible() + "\n"
			+ "Is Txn amount in Range : " + txnObj.isAmountInRange() + "\n"
			+ "Is Risk Limit Define (Global / Customer) : " + txnObj.isRiskLimitDefine() + "\n"
			+ "Risk Limit Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Risk Limit Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Risk Limit Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.WARNING,txnObj.getSendGroupId());
	}
		Logger.log("\n 1024 txnObj: " +txnObj , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		return txnObj;
	}

	public TransactionDataObj getReceiverRiskLimitRules(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		isRiskLimitDefine 				= false;
		
		limitApplicableFlag = checkLimitApplicableFlag(txnObj.getSendGroupId());
		
		limitCheckOn = checkLimitCheckFlag(txnObj.getSendGroupId());
		
		Logger.log("\n 1033 isRiskLimitDefine : " + isRiskLimitDefine +  "  \n limitApplicableFlag:  " + limitApplicableFlag + "\n limitCheckOn: "+ limitCheckOn, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
/*
		if(!"DUMMYUSERID".equals(txnObj.getSendUserId()))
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
	
			try
			{			
				
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				Logger.log("\n 1606 getRiskLimitRules GroupCustomerRiskLimitRules query : " + query +  "  \n params:  " + params + " result.size(): "+ result.size(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskLimitRules GroupCustomerRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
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
			*/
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
			query.append("		limitType,					");//18
			query.append("		limitCountryCode,			");//19
			query.append("		limitCurrencyCode			");//20
			query.append(" FROM 							"); 
			query.append(" 		GroupReceiverRiskLimitRules	"); 
			query.append(" WHERE 							"); 
			query.append("		groupId				= ?		"); 
			query.append(" AND	recordStatus		= 'A'	");
			//query.append(" AND	sendCountryCode		= ?		");
			//query.append(" AND	sendCurrencyCode	= ?		");
			query.append(" AND	recvCountryCode		= ?		");
			query.append(" AND	recvCurrencyCode	= ?		");
			query.append(" AND	sendModeCode		= ?		");
			//query.append(" AND	programCode			= ?		");
			query.append(" AND	roleId				= ?		");
			query.append(" AND	isRiskLimitApplicable= 'Y'	");
				
			params.add(txnObj.getSendGroupId());
			paramTypes.add(0);
			/*
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			*/
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getSendModeCode());
			paramTypes.add(0);
			//params.add(txnObj.getProgramCode());
			//paramTypes.add(0);
			params.add(txnObj.getRecvRoleId());
			paramTypes.add(0);

			try
			{
				
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				Logger.log("\n 1683 getRiskLimitRules GroupRiskLimitRules query : " + query +  "  \n params:  " + params + " result.size(): "+ result.size(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());

				//Set Global Risk Limit Applicable
				txnObj.setGlobalRiskLimitApplicable(true);				
			}
			catch(Throwable t)
			{
				Logger.log("\n 1691 Error in getRiskLimitRules GroupRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}
		/*}
		
		else
		{
			txnObj.setGlobalRiskLimitApplicable(false);
			//Set Customer Risk Limit Applicable 
		}
		 */

		if(result != null && result.size() > 0)
		{
			Logger.log("\n 1170 " + (txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Risk Limit define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getProgramCode() + "]", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.WARNING,txnObj.getSendGroupId());
			
			String [] temp	= (String [])result.get(0);
			isRiskLimitDefine = true;			
			
			//if((txnObj.getSendRoleType()).equals("SEND") || (txnObj.getSendRoleType()).equals("CORP"))
			//{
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
				
				txnObj.setLimitCountryCode(temp[19] == null ? txnObj.getRecvCountryCode() : temp[19]);
				txnObj.setLimitCurrencyCode(temp[20] == null ? txnObj.getRecvCurrencyCode() : temp[20]);
			//}
			//else if((txnObj.getSendRoleType()).equals("RECV"))
			//{
				//Set Receiver Side Compliance
			//}
		}
		else
		{
			Logger.log("\n 1221 No Global / Customer Risk Limit define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getProgramCode() +  "]", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.WARNING,txnObj.getSendGroupId());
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
			//
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("\n 1249   checkLimitApplicableFlag query : " + query +  "  \n params:  " + params + " result.size(): "+ result.size(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskLimitRules checkLimitApplicableFlag", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,groupId);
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
			//
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("\n 1292   checkLimitApplicableFlag query : " + query +  "  \n params:  " + params + " result.size():"+ result.size(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskLimitRules checkLimitApplicableFlag", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,groupId);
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
			//
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("\n 1335 checkLimitApplicableFlag query : " + query +  "  \n params:  " + params + " result.size(): "+ result.size(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskLimitRules getLimitWithFeeFlag", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,groupId);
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
	 * This method is used to get Sender Limit data, it queries ReceiverTransactionDetails
	 * If its a first time sender or if his records does not exist
	 * in database for a particular country, currency etc... parameters
	 * then it creates a new record for sender with default 0 values.
	 */
	public void getReceiverLimitData(TransactionDataObj txnObj) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		ArrayList receiverDataLst 				= new ArrayList();
		
		
		try {
			Logger.log("\n 1452 getrecvDetails txnObj.getRecvNickName(): " + txnObj.getRecvNickName(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			receiverDataLst = getRecvDetails(txnObj.getSendGroupId(),txnObj.getRecvNickName());
			Logger.log("\n 11373 getrecvDetails receiverDataLst: " + receiverDataLst.size(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		}catch(Throwable t)
		{
			Logger.log("\n 1376 Error in getrecvDetails ", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
		}
		 
		query.append(" SELECT							");  
		/*
		 * query.append("		roleId,						"); 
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
		*/
		query.append("		senduserId					"); 
		query.append(" FROM 							"); 
		query.append(" 		ReceiverTransactionDetails	"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		//query.append(" AND	senduserId			= ?		");
		query.append(" AND	recvNickName		= ?		");
		
		/*
		 * query.append(" AND	sendCountryCode		= ?		");
		 * query.append(" AND	sendCurrencyCode	= ?		");
		 * query.append(" AND	recvCountryCode		= ?		");
		 * query.append(" AND	recvCurrencyCode	= ?		");
		 * query.append(" AND	roleId				= ?		");
		 * query.append(" AND	sendModeCode		= ?		");
		 * query.append(" AND	programCode			= ?		");
		 * 
		 * query.append(" AND 	receiveModeCode 	= ?	");
		 * query.append(" AND 	firstName 			= ? ");
		 * query.append(" AND 	lastName 			= ? ");
		 * query.append(" AND		countryCode 		= ?	");
		 * query.append(" AND 	currencyCode 		= ? ");
		 * query.append(" AND 	city 				= ? ");
		 * query.append(" AND 	state 				= ? ");
		 * query.append(" AND 	mobile 				= ? ");
		 */
			
		params.add(txnObj.getSendGroupId()); 		paramTypes.add(0);
		//params.add(txnObj.getRecvUserId()); 		paramTypes.add(0);
		params.add(txnObj.getRecvNickName()); 	paramTypes.add(0);
		/*
		 * params.add(txnObj.getSendCountryCode()); paramTypes.add(0);
		 * params.add(txnObj.getSendCurrencyCode()); paramTypes.add(0);
		 * params.add(txnObj.getRecvCountryCode()); paramTypes.add(0);
		 * params.add(txnObj.getRecvCurrencyCode()); paramTypes.add(0);
		 * params.add(txnObj.getRecvRoleId()); paramTypes.add(0);
		 * params.add(txnObj.getSendModeCode()); paramTypes.add(0);
		 * params.add(txnObj.getProgramCode()); paramTypes.add(0);
		 * 
		 * if(receiverDataLst != null && receiverDataLst.size() > 0) { String[]
		 * receiverData = (String[]) receiverDataLst.get(0);
		 * params.add(txnObj.getReceiveModeCode()); paramTypes.add(0); //receiveModeCode
		 * params.add(receiverData[1] ==null ? "": receiverData[1] ); paramTypes.add(0);
		 * //firstName params.add(receiverData[2] ==null ? "": receiverData[2] );
		 * paramTypes.add(0); //lastName params.add(receiverData[3] ==null ? "":
		 * receiverData[3] ); paramTypes.add(0); //countryCode
		 * params.add(receiverData[4] ==null ? "": receiverData[4] ); paramTypes.add(0);
		 * //currencyCode params.add(receiverData[5] ==null ? "": receiverData[5] );
		 * paramTypes.add(0); //city params.add(receiverData[6] ==null ? "":
		 * receiverData[6] ); paramTypes.add(0); //state params.add(receiverData[7]
		 * ==null ? "": receiverData[7] ); paramTypes.add(0); //mobile }
		 */

		try
		{			
			
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
			Logger.log("\n 1418 getSenderLimitData ReceiverTransactionDetails query : " + query +  "\n  params:  " + params + " result.size(): " + result.size(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskLimitRules GroupCustomerRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		if(result == null || result.size() == 0) 
		{
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 		= new StringBuffer();
			int intResult = -1;	

			query.append(" INSERT INTO ReceiverTransactionDetails	");  
			query.append("		(groupId,							"); 
			query.append("		recvNickName,						"); 
			query.append("		senduserId,							"); 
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
			params.add(txnObj.getRecvNickName());
			paramTypes.add(0);
			params.add(txnObj.getRecvUserId());
			paramTypes.add(0);
			params.add(txnObj.getRecvUserId()); //getSendLoginId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getRecvRoleId());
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
				Logger.log("\n 1529 getSenderLimitData ReceiverTransactionDetails query : " + query +  " params:  " + params + " intResult: "+ intResult, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskLimitRules GroupRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}
		}
		
		Logger.log("\n 1591 limitType : " + limitType + " receiverDataLst.size(): " + receiverDataLst.size(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		
		//if(limitType.equals("C"))
		//{		
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 		= new StringBuffer();
			try
			{
			query.append(" SELECT							");  
			//query.append("		rtd.roleId,					"); 
			query.append("		'',							"); 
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
			query.append(" 		ReceiverTransactionDetails rtd	");  
			
			
			
			query.append(" WHERE 								"); 
			query.append("		rtd.groupId				= ?		"); 
			/*
			 * query.append(" AND	rtd.senduserId			= ?		");
			 * query.append(" AND	rtd.sendCountryCode		= ?		");
			 * query.append(" AND	rtd.sendCurrencyCode	= ?		");
			 * query.append(" AND	rtd.recvCountryCode		= ?		");
			 * query.append(" AND	rtd.recvCurrencyCode	= ?		"); 
			 * query.append(" AND	rtd.roleId				= ?		");
				*/					
			params.add(txnObj.getSendGroupId()); paramTypes.add(0);
			/*
			 * params.add(txnObj.getRecvUserId()); paramTypes.add(0);
			 * params.add(txnObj.getSendCountryCode()); paramTypes.add(0);
			 * params.add(txnObj.getSendCurrencyCode()); paramTypes.add(0);
			 * params.add(txnObj.getRecvCountryCode()); paramTypes.add(0);
			 * params.add(txnObj.getRecvCurrencyCode()); paramTypes.add(0);
			 * params.add(txnObj.getRecvRoleId()); paramTypes.add(0);
			 */
			
			if(receiverDataLst != null && receiverDataLst.size() > 0) {				 
				 
				 query.append(" AND recvNickName in (				"); 
				 query.append(" SELECT nickName FROM Receiver r	 	"); 
				 query.append(" WHERE r.groupId =  rtd.groupId	 	"); 				 
				 query.append(" AND 	r.receiveModeCode 	= ?		");
				 query.append(" AND 	r.firstName 		= ? 	");
				 query.append(" AND 	r.lastName 			= ? 	");
				 query.append(" AND		r.countryCode 		= ?		");
				 query.append(" AND 	r.currencyCode 		= ? 	");
				 query.append(" AND 	r.city 				= ? 	");
				 query.append(" AND 	r.state 			= ? 	");
				 query.append(" AND 	r.mobile 			= ? 	");
				 query.append(" )									");
				 
				 String[] receiverData = (String[]) receiverDataLst.get(0);
				 params.add(receiverData[0] ==null ? "": receiverData[0] ); paramTypes.add(0);
				 params.add(receiverData[1] ==null ? "": receiverData[1] ); paramTypes.add(0);
				 params.add(receiverData[2] ==null ? "": receiverData[2] ); paramTypes.add(0);
				 params.add(receiverData[3] ==null ? "": receiverData[3] ); paramTypes.add(0);
				 params.add(receiverData[4] ==null ? "": receiverData[4] ); paramTypes.add(0);
				 params.add(receiverData[5] ==null ? "": receiverData[5] ); paramTypes.add(0);
				 params.add(receiverData[6] ==null ? "": receiverData[6] ); paramTypes.add(0);
				 params.add(receiverData[7] ==null ? "": receiverData[7] ); paramTypes.add(0);
					
				}
			
			//query.append(" GROUP BY 	rtd.groupId, rtd.senduserId, rtd.sendCountryCode, rtd.sendCurrencyCode, rtd.recvCountryCode, rtd.recvCurrencyCode, rtd.roleId 		");
  
						
				
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
				Logger.log("\n 1644 getSenderLimitData ReceiverTransactionDetails query : " + query +  "\n  params:  " + params + " result : " + result.size(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("\n 1648 Error in getRiskLimitRules GroupCustomerRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}			
			/*
			 * } else if(limitType.equals("A")) { params = new ArrayList<Object>();
			 * paramTypes = new ArrayList<Integer>(); query = new StringBuffer();
			 * 
			 * query.append(" SELECT							");
			 * query.append("		roleId,						");
			 * query.append("		sum(txnAmtDailyLimit),		");
			 * query.append("		sum(dailyTxnNoLimit),		");
			 * query.append("		sum(txnAmtWeeklyLimit),		");
			 * query.append("		sum(weeklyTxnNoLimit),		");
			 * query.append("		sum(txnAmtMonthlyLimit),	");
			 * query.append("		sum(monthlyTxnNoLimit),		");
			 * query.append("		sum(txnAmtQuarterlyLimit),	");
			 * query.append("		sum(quarterlyTxnNoLimit),	");
			 * query.append("		sum(txnAmtHalfyearlyLimit),	");
			 * query.append("		sum(halfyearlyTxnNoLimit),	");
			 * query.append("		sum(txnAmtAnnualLimit),		");
			 * query.append("		sum(annualTxnNoLimit),		");
			 * query.append("		sum(pendingAmt),			");
			 * query.append("		sum(pendingTxns)			");
			 * query.append(" FROM 							");
			 * query.append(" 		ReceiverTransactionDetails	");
			 * query.append(" WHERE 							");
			 * query.append("		groupId				= ?		");
			 * query.append(" AND	senduserId			= ?		");
			 * query.append(" AND	recvNickName		= ?		");
			 * //query.append(" AND	sendCountryCode		= ?		");
			 * //query.append(" AND	sendCurrencyCode	= ?		");
			 * query.append(" AND	recvCountryCode		= ?		");
			 * query.append(" AND	recvCurrencyCode	= ?		");
			 * query.append(" AND	roleId				= ?		"); query.
			 * append(" GROUP BY 	groupId, userId, recvCountryCode, recvCurrencyCode,roleId "
			 * );
			 * 
			 * //query.
			 * append(" GROUP BY 	groupId, userId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, roleId 		"
			 * );
			 * 
			 * params.add(txnObj.getSendGroupId()); paramTypes.add(0);
			 * params.add(txnObj.getRecvUserId()); paramTypes.add(0);
			 * params.add(txnObj.getRecvNickName()); paramTypes.add(0);
			 * //params.add(txnObj.getSendCountryCode()); //paramTypes.add(0);
			 * //params.add(txnObj.getSendCurrencyCode()); //paramTypes.add(0);
			 * params.add(txnObj.getRecvCountryCode()); paramTypes.add(0);
			 * params.add(txnObj.getRecvCurrencyCode()); paramTypes.add(0);
			 * params.add(txnObj.getRecvRoleId()); paramTypes.add(0);
			 * 
			 * try {
			 * 
			 * result = repository.getRepositoryItems(query, params,
			 * paramTypes,txnObj.getSendGroupId());
			 * Logger.log("\n 1749 getSenderLimitData ReceiverTransactionDetails query : " +
			 * query + "  \n params:  " + params + " result: "+ result.size(),
			 * "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null,
			 * Logger.INFO,txnObj.getSendGroupId()); } catch(Throwable t) {
			 * Logger.log("\n 1753 Error in getRiskLimitRules GroupCustomerRiskLimitRules",
			 * "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t,
			 * Logger.CRITICAL,txnObj.getSendGroupId()); } finally { params = null;
			 * paramTypes = null; query = null; } }
			 */
		
		Logger.log("\n 1763 limitCheckOn : " + limitCheckOn + " result.size(): "+ result.size(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		
		/*
		 * if(limitCheckOn.equals("A")) { params = new ArrayList<Object>(); paramTypes =
		 * new ArrayList<Integer>(); query = new StringBuffer();
		 * 
		 * query.append(" SELECT							");
		 * query.append("		roleId,						");
		 * query.append("		sum(txnAmtDailyLimit),		");
		 * query.append("		sum(dailyTxnNoLimit),		");
		 * query.append("		sum(txnAmtWeeklyLimit),		");
		 * query.append("		sum(weeklyTxnNoLimit),		");
		 * query.append("		sum(txnAmtMonthlyLimit),	");
		 * query.append("		sum(monthlyTxnNoLimit),		");
		 * query.append("		sum(txnAmtQuarterlyLimit),	");
		 * query.append("		sum(quarterlyTxnNoLimit),	");
		 * query.append("		sum(txnAmtHalfyearlyLimit),	");
		 * query.append("		sum(halfyearlyTxnNoLimit),	");
		 * query.append("		sum(txnAmtAnnualLimit),		");
		 * query.append("		sum(annualTxnNoLimit),		");
		 * query.append("		sum(pendingAmt),			");
		 * query.append("		sum(pendingTxns)			");
		 * query.append(" FROM 							");
		 * query.append(" 		ReceiverTransactionDetails	");
		 * 
		 * query.append(" WHERE 							");
		 * query.append("		groupId			in ("+txnObj.getSendAllGroupIds()
		 * +")	");
		 * query.append(" AND	senduserId			in ("+txnObj.getSendAllUserIds()
		 * +")		"); //query.append(" AND	sendCountryCode		= ?		");
		 * //query.append(" AND	sendCurrencyCode	= ?		");
		 * query.append(" AND	recvCountryCode		= ?		");
		 * query.append(" AND	recvCurrencyCode	= ?		");
		 * query.append(" AND	roleId				= ?		");
		 * query.append(" GROUP BY  sendCountryCode, sendCurrencyCode,roleId ");
		 * 
		 * //query.
		 * append(" GROUP BY 	groupId, userId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, roleId 		"
		 * );
		 * 
		 * //params.add(txnObj.getSendCountryCode()); //paramTypes.add(0);
		 * //params.add(txnObj.getSendCurrencyCode()); //paramTypes.add(0);
		 * params.add(txnObj.getRecvCountryCode()); paramTypes.add(0);
		 * params.add(txnObj.getRecvCurrencyCode()); paramTypes.add(0);
		 * params.add(txnObj.getSendRoleId()); paramTypes.add(0);
		 * 
		 * try {
		 * 
		 * result = repository.getRepositoryItems(query, params,
		 * paramTypes,txnObj.getSendGroupId());
		 * Logger.log("\n 1817 getSenderLimitData ReceiverTransactionDetails query : " +
		 * query + "  \n params:  " + params + " result: "+ result.size(),
		 * "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null,
		 * Logger.INFO,txnObj.getSendGroupId()); } catch(Throwable t) {
		 * Logger.log("\n 1821 Error in getRiskLimitRules GroupCustomerRiskLimitRules",
		 * "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t,
		 * Logger.CRITICAL,txnObj.getSendGroupId()); } finally { params = null;
		 * paramTypes = null; query = null; } }
		 */
		
		Logger.log("\n 1831  result: "+ result.size(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		
		if(result == null || result.size() == 0)
		{
			receiveTxnAmtDailyLimit		= 0.0;
			receiveDailyTxnNoLimit			= 0;
			receiveTxnAmtWeeklyLimit		= 0.0;
			receiveWeeklyTxnNoLimit		= 0;
			receiveTxnAmtMonthlyLimit		= 0.0;
			receiveMonthlyTxnNoLimit		= 0;
			receiveTxnAmtQuarterlyLimit	= 0.0;
			receiveQuarterlyTxnNoLimit		= 0;
			receiveTxnAmtHalfYearlyLimit	= 0.0;
			receiveHalfYearlyTxnNoLimit	= 0;
			receiveTxnAmtAnnualLimit		= 0.0;
			receiveAnnualTxnNoLimit		= 0;
			receivePendingAmt				= 0.0;
			receivePendingTxns				= 0;
			receiveOccTxnAmtDailyUtilize 		=	0.0;
			receiveOccTxnAmtMonthlyUtilize		=	0.0;
			receiveOccTxnMonthlyCountUtilize	= 	0;
		}
		else
		{
			String [] temp				= (String [])result.get(0);
			
			Logger.log("\n 1857  temp: " + String.valueOf(temp), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			
			try {
			receiveTxnAmtDailyLimit		= Double.parseDouble(temp[1]);
			Logger.log("\n 1906 receiveTxnAmtDailyLimit : "+receiveTxnAmtDailyLimit, "GroupRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			receiveDailyTxnNoLimit			= Integer.parseInt(temp[2]);
			receiveTxnAmtWeeklyLimit		= Double.parseDouble(temp[3]);
			Logger.log("\n 1909 receiveTxnAmtWeeklyLimit : "+receiveTxnAmtWeeklyLimit, "GroupRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			receiveWeeklyTxnNoLimit		= Integer.parseInt(temp[4]);
			receiveTxnAmtMonthlyLimit		= Double.parseDouble(temp[5]);
			Logger.log("\n 1912 receiveTxnAmtMonthlyLimit : "+receiveTxnAmtMonthlyLimit, "GroupRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			receiveMonthlyTxnNoLimit		= Integer.parseInt(temp[6]);
			receiveTxnAmtQuarterlyLimit	= Double.parseDouble(temp[7]);
			Logger.log("\n 1915 receiveTxnAmtQuarterlyLimit : "+receiveTxnAmtQuarterlyLimit, "GroupRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			receiveQuarterlyTxnNoLimit		= Integer.parseInt(temp[8]);
			receiveTxnAmtHalfYearlyLimit	= Double.parseDouble(temp[9]);
			Logger.log("\n 1918 receiveTxnAmtHalfYearlyLimit : "+receiveTxnAmtHalfYearlyLimit, "GroupRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			receiveHalfYearlyTxnNoLimit	= Integer.parseInt(temp[10]);
			receiveTxnAmtAnnualLimit		= Double.parseDouble(temp[11]);
			Logger.log("\n 1921 receiveTxnAmtAnnualLimit : "+receiveTxnAmtAnnualLimit, "GroupRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			receiveAnnualTxnNoLimit		= Integer.parseInt(temp[12]);
			receivePendingAmt				= Double.parseDouble(temp[13]);
			Logger.log("\n 1924 receivePendingAmt : "+receivePendingAmt, "GroupRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			receivePendingTxns				= Integer.parseInt(temp[14]);
			
			receiveOccTxnAmtDailyUtilize 		=	Double.parseDouble(temp[1]);
			receiveOccTxnAmtMonthlyUtilize		=	Double.parseDouble(temp[5]);
			receiveOccTxnMonthlyCountUtilize	= 	Integer.parseInt(temp[6]);
			
			Logger.log("\n 1885 occupationUtilize :Daily- "+receiveOccTxnAmtDailyUtilize+",Monthly-"+receiveOccTxnAmtMonthlyUtilize+",MonthlyCount-"+receiveOccTxnMonthlyCountUtilize + " limitApplicableFlag: "+ limitApplicableFlag, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());

			} catch(Throwable t) {
				  Logger.log("\n 1753 Error in getRiskLimitRules GroupCustomerRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId()); 
			} 
			
			/*if(limitApplicableFlag.equals("B"))
			{
				receivePendingAmt			= 0.0;
				receivePendingTxns			= 0;
			}
			*/		
			
			Logger.log("\n 1893 recvTxnAmtDailyLimit : "+receiveTxnAmtDailyLimit+"\n receiveDailyTxnNoLimit : "+receiveDailyTxnNoLimit+"\n receiveTxnAmtWeeklyLimit : "+receiveTxnAmtWeeklyLimit+"\n receiveTxnAmtMonthlyLimit : "+receiveTxnAmtMonthlyLimit+"\n receiveTxnAmtQuarterlyLimit : "+receiveTxnAmtQuarterlyLimit+"\n receiveQuarterlyTxnNoLimit : "+receiveQuarterlyTxnNoLimit+"\n receiveTxnAmtHalfYearlyLimit : "+receiveTxnAmtHalfYearlyLimit+"\n receiveHalfYearlyTxnNoLimit : "+receiveHalfYearlyTxnNoLimit+"\n receiveTxnAmtAnnualLimit : "+receiveTxnAmtAnnualLimit+"\n receiveAnnualTxnNoLimit : "+receiveAnnualTxnNoLimit+"\n receivePendingAmt : "+receivePendingAmt+"\n receivePendingTxns : "+receivePendingTxns, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
		}
		
		Logger.log("\n 1896." , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
	}

	private void checkReceiverRiskLimits(TransactionDataObj txnObj) {
		
		Double balance = 0.0;
		boolean balanceCheckflag = true;
		String receiverRiskLimitstr="";
		DecimalFormat df = new DecimalFormat("0");
		 
		Logger.log("\n 1910  isRiskLimitApplicable : "+isRiskLimitApplicable, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
		if (isRiskLimitApplicable.equals("Y")) 
		{ 
			Logger.log("\n 1813 isRiskLimitApplicable : "+isRiskLimitApplicable, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			
			String language = SQLRepository.getDBLanguage(txnObj.getSendGroupId());
			//Daily Amount Risk Limit Check
			Logger.log("\n 1917 riskLmtTxnAmtDailyLimit : "+ riskLmtTxnAmtDailyLimit + " receiveTxnAmtDailyLimit :"+ receiveTxnAmtDailyLimit + " receivePendingAmt: "+ receivePendingAmt + " transactionAmt : "+ transactionAmt + " = " + (receiveTxnAmtDailyLimit + receivePendingAmt + transactionAmt), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			ArrayList triggeredReceiverAmtLimits = new ArrayList<>();
			ArrayList triggeredReceiverAmtMsgs 	 = new ArrayList<>();
			
			if("ALN".equals(txnObj.getSendGroupId()))
			{

				// Daily Amount Risk Limit Check
				if (riskLmtTxnAmtDailyLimit < (receiveTxnAmtDailyLimit + receivePendingAmt + transactionAmt)) {
					balance = riskLmtTxnAmtDailyLimit - (receiveTxnAmtDailyLimit + receivePendingAmt);
					Logger.log("\n 1923 balance : "+balance+": riskLmtTxnAmtDailyLimit :"+riskLmtTxnAmtDailyLimit+": receiveTxnAmtDailyLimit :"+receiveTxnAmtDailyLimit+": receivePendingAmt :"+receivePendingAmt, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());

					receiverRiskLimitstr="DAILY-TRANSACTION-AMOUNT";
					riskLimitErrCode = "RLERR1102";
					riskLimitErrMsg = "Beneficiarys received transaction amount is >= "+ riskLmtTxnAmtDailyLimit +" USD in a single day.<br>";

					triggeredReceiverAmtLimits.add(receiverRiskLimitstr);
					triggeredReceiverAmtMsgs.add(riskLimitErrMsg);

					Logger.log("\n 1879 balance : "+balance+": riskLmtTxnAmtDailyLimit :"+riskLmtTxnAmtDailyLimit+": receiveTxnAmtDailyLimit :"+receiveTxnAmtDailyLimit+": receivePendingAmt :"+receivePendingAmt + "\n Daily Receiver Limit Flag:-" + receiverRiskLimitstr, "GroupRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());			
					Logger.log("\n 1964 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
				}

				// Weekly Amount Risk Limit Check
				if (riskLmtTxnAmtWeeklyLimit < (receiveTxnAmtWeeklyLimit + receivePendingAmt + transactionAmt)) {
					balance = riskLmtTxnAmtWeeklyLimit - (receiveTxnAmtWeeklyLimit + receivePendingAmt);
					receiverRiskLimitstr="WEEKLY-TRANSACTION-AMOUNT";
					riskLimitErrCode = "RLERR1103";
					riskLimitErrMsg = "Beneficiarys received transaction amount is >= "+ riskLmtTxnAmtWeeklyLimit +" USD this week.<br>";

					triggeredReceiverAmtLimits.add(receiverRiskLimitstr);
					triggeredReceiverAmtMsgs.add(riskLimitErrMsg);

					Logger.log("\n 1970 riskLmtTxnAmtWeeklyLimit :"+ riskLmtTxnAmtWeeklyLimit + " receiveTxnAmtWeeklyLimit: "+ receiveTxnAmtWeeklyLimit + " receivePendingAmt: "+ receivePendingAmt + " balance: "+ balance , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					Logger.log("\n 2043 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
				}

				// Monthly Amount Risk Limit Check
				if (riskLmtTxnAmtMonthlyLimit < (receiveTxnAmtMonthlyLimit + receivePendingAmt + transactionAmt)) {
					balance = riskLmtTxnAmtMonthlyLimit - (receiveTxnAmtMonthlyLimit + receivePendingAmt); 
					receiverRiskLimitstr="MONTHLY-TRANSACTION-AMOUNT";
					riskLimitErrCode = "RLERR1105";
					riskLimitErrMsg = "Beneficiarys received transaction amount is >= "+ riskLmtTxnAmtMonthlyLimit +" USD this month.<br>";

					triggeredReceiverAmtLimits.add(receiverRiskLimitstr);
					triggeredReceiverAmtMsgs.add(riskLimitErrMsg);

					Logger.log("\n 2012 riskLmtTxnAmtMonthlyLimit :"+ riskLmtTxnAmtMonthlyLimit + " receiveTxnAmtMonthlyLimit: "+ receiveTxnAmtMonthlyLimit + " receivePendingAmt: "+ receivePendingAmt + " transactionAmt: " + transactionAmt+ " balance: "+ balance , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					Logger.log("\n 2086 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
				}

				// Quarterly Amount Risk Limit Check
				if (riskLmtTxnAmtQuarterlyLimit < (receiveTxnAmtQuarterlyLimit + receivePendingAmt + transactionAmt)) {
					balance = riskLmtTxnAmtQuarterlyLimit - (receiveTxnAmtQuarterlyLimit + receivePendingAmt);
					receiverRiskLimitstr="QUARTERLY-TRANSACTION-AMOUNT"; 
					riskLimitErrCode = "RLERR1107";
					riskLimitErrMsg = "Beneficiarys received transaction amount is >= "+ riskLmtTxnAmtQuarterlyLimit +" USD this quarter.<br>";

					triggeredReceiverAmtLimits.add(receiverRiskLimitstr);
					triggeredReceiverAmtMsgs.add(riskLimitErrMsg);

					Logger.log("\n 2053 riskLmtTxnAmtQuarterlyLimit :"+ riskLmtTxnAmtQuarterlyLimit + " receiveTxnAmtQuarterlyLimit: "+ receiveTxnAmtQuarterlyLimit + " receivePendingAmt: "+ receivePendingAmt + " transactionAmt: " + transactionAmt+ " balance: "+ balance , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					Logger.log("\n 2120 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());		
				}

				// Half Yearly Amount Risk Limit Check
				if (riskLmtTxnAmtHalfyearlyLimit < (receiveTxnAmtHalfYearlyLimit + receivePendingAmt + transactionAmt)) {
					balance = riskLmtTxnAmtHalfyearlyLimit - (receiveTxnAmtHalfYearlyLimit + receivePendingAmt);
					receiverRiskLimitstr="HALF_YEARLY-TRANSACTION-AMOUNT";
					riskLimitErrCode = "RLERR1109";
					riskLimitErrMsg = "Beneficiarys received transaction amount is >= "+ riskLmtTxnAmtHalfyearlyLimit +" USD this half of the year.<br>";

					triggeredReceiverAmtLimits.add(receiverRiskLimitstr);
					triggeredReceiverAmtMsgs.add(riskLimitErrMsg);

					Logger.log("\n 2087 riskLmtTxnAmtHalfyearlyLimit :"+ riskLmtTxnAmtHalfyearlyLimit + " receiveTxnAmtHalfYearlyLimit: "+ receiveTxnAmtHalfYearlyLimit + " receivePendingAmt: "+ receivePendingAmt + " transactionAmt: " + transactionAmt+ " balance: "+ balance , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					Logger.log("\n 2154 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());	
				}

				// Yearly Amount Risk Limit Check
				if (riskLmtTxnAmtAnnualLimit < (receiveTxnAmtAnnualLimit + receivePendingAmt + transactionAmt)) {
					balance = riskLmtTxnAmtAnnualLimit - (receiveTxnAmtAnnualLimit + receivePendingAmt); 
					receiverRiskLimitstr="YEARLY-TRANSACTION-AMOUNT";
					riskLimitErrCode = "RLERR1111";
					riskLimitErrMsg = "Beneficiarys received transaction amount is >= "+ riskLmtTxnAmtAnnualLimit +" USD this year.<br>"; 

					triggeredReceiverAmtLimits.add(receiverRiskLimitstr);
					triggeredReceiverAmtMsgs.add(riskLimitErrMsg);

					Logger.log("\n ****triggeredReceiverAmtMsgs"+triggeredReceiverAmtMsgs+"*** triggeredReceiverAmtLimits :"+triggeredReceiverAmtLimits+"\n 2121 riskLmtTxnAmtAnnualLimit :"+ riskLmtTxnAmtAnnualLimit + " receiveTxnAmtAnnualLimit: "+ receiveTxnAmtAnnualLimit + " receivePendingAmt: "+ receivePendingAmt + " transactionAmt: " + transactionAmt+ " balance: "+ balance , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					Logger.log("\n 2189 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
				}
				
				// Final appending all the  if any limits triggered
				if (!triggeredReceiverAmtMsgs.isEmpty()) {
					String joinedMsgs = String.join(", ", triggeredReceiverAmtMsgs);
					String joinedLimits = String.join(",", triggeredReceiverAmtLimits);

					
					txnObj.setReceiverRiskLimit(joinedLimits);
					riskLimitErrMsg = joinedMsgs;
					receiverRiskLimitstr=joinedLimits;
					
					Logger.log("***receiverRiskLimitstr :"+receiverRiskLimitstr+"\n Before Count merge triggeredReceiverAmtLimits"+triggeredReceiverAmtLimits+"\n  AFTER CLUBBING ALL THE MESSAGES AND CODE:- \n **** riskLimitErrMsg :"+ riskLimitErrMsg + "\n ****txnObj.getReceiverRiskLimit() :"+txnObj.getReceiverRiskLimit() , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
				}
				
			}
			else
			{
				if (riskLmtTxnAmtDailyLimit < (receiveTxnAmtDailyLimit + receivePendingAmt + transactionAmt))
				{
					
					balance = riskLmtTxnAmtDailyLimit - (receiveTxnAmtDailyLimit + receivePendingAmt);
					Logger.log("\n 1923 balance : "+balance+": riskLmtTxnAmtDailyLimit :"+riskLmtTxnAmtDailyLimit+": receiveTxnAmtDailyLimit :"+receiveTxnAmtDailyLimit+": receivePendingAmt :"+receivePendingAmt, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
					
					receiverRiskLimitstr="DAILY";
					riskLimitErrCode = "RLERR1102";
					riskLimitErrMsg = "Beneficiarys received transaction amount is GRT EQ TO "+ riskLmtTxnAmtDailyLimit +" USD in a single day.";
					Logger.log("\n 1879 balance : "+balance+": riskLmtTxnAmtDailyLimit :"+riskLmtTxnAmtDailyLimit+": receiveTxnAmtDailyLimit :"+receiveTxnAmtDailyLimit+": receivePendingAmt :"+receivePendingAmt + "\n Daily Receiver Limit Flag:-" + receiverRiskLimitstr, "GroupRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());			
					
					/*
					 * if(balance > 0.0 && balanceCheckflag) { isRiskLimitCompatible = false;
					 * riskLimitErrCode = "RLERR1102"; //riskLimitErrMsg =
					 * "Based on our receiver risk limits,you can transact upto "+
					 * txnObj.getSendCurrencyCode() +" "+
					 * formatter.format(Double.parseDouble(""+balance)) +" today."; riskLimitErrMsg
					 * = "Based on our receiver risk limits,you can transact upto USD "+
					 * formatter.format(Double.parseDouble(""+balance)) +" today.";
					 * riskLimitErrParam.put("balance", balance);
					 * 
					 * } else { isRiskLimitCompatible = false; riskLimitErrCode = "RLERR1102";
					 * //riskLimitErrMsg = "You have exceeded the transaction limit for the day.";
					 * 
					 * Map<String, String> map = new HashMap<String, String>();
					 * 
					 * if("BT".equals(txnObj.getSendGroupId()) ||
					 * "BPI".equals(txnObj.getSendGroupId()) ||
					 * "SDD".equals(txnObj.getSendGroupId()) ||
					 * "MBME".equals(txnObj.getSendGroupId())) { map.put("context",
					 * ""+df.format(riskLmtTxnAmtDailyLimit)); } else { map.put("context",
					 * ""+riskLmtTxnAmtDailyLimit); }
					 * 
					 * if("IUK".equals(txnObj.getSendGroupId())) map.put("currency", "£"); else
					 * map.put("currency", ""+txnObj.getSendCurrencyCode());
					 * 
					 * if(txnObj.getProgramCode().toUpperCase().indexOf("_NTB") > -1)
					 * riskLimitErrMsg =
					 * EnvProperties.getErrorMessage("constraint.dailyLimit_"+txnObj.getSendGroupId(
					 * )+".violated",map,language); else riskLimitErrMsg =
					 * EnvProperties.getErrorMessage("constraint.dailyLimit.violated",map,language);
					 * }
					 * 
					 * isReceiverRiskLimitCompatible = false;
					 */
					Logger.log("\n 1964 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
	
				}
				//Weekly Amount Risk Limit Check
				else if(riskLmtTxnAmtWeeklyLimit < (receiveTxnAmtWeeklyLimit + receivePendingAmt + transactionAmt))
				{
					
					balance = riskLmtTxnAmtWeeklyLimit - (receiveTxnAmtWeeklyLimit + receivePendingAmt);
					//Logger.log("balance : "+balance, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
					receiverRiskLimitstr="WEEKLY";
					riskLimitErrCode = "RLERR1103";
					riskLimitErrMsg = "Beneficiarys received transaction amount is GRT EQ TO "+ riskLmtTxnAmtWeeklyLimit +" USD this week.";
					Logger.log("\n 1970 riskLmtTxnAmtWeeklyLimit :"+ riskLmtTxnAmtWeeklyLimit + " receiveTxnAmtWeeklyLimit: "+ receiveTxnAmtWeeklyLimit + " receivePendingAmt: "+ receivePendingAmt + " balance: "+ balance , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					
					/*
					 * if(balance > 0.0 && balanceCheckflag) { isRiskLimitCompatible = false;
					 * riskLimitErrCode = "RLERR1103"; riskLimitErrMsg =
					 * "Based on our receiver risk limits,you can transact upto USD "+
					 * formatter.format(Double.parseDouble(""+balance)) +" this week.";
					 * riskLimitErrParam.put("balance", balance); } else {
					 * Logger.log("\n 1984  riskLmtTxnAmtWeeklyLimit :"+ riskLmtTxnAmtWeeklyLimit +
					 * " receiveTxnAmtWeeklyLimit: "+ receiveTxnAmtWeeklyLimit +
					 * " receivePendingAmt: "+ receivePendingAmt + " balance: "+ balance ,
					 * "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO
					 * ,txnObj.getSendGroupId()); isRiskLimitCompatible = false; riskLimitErrCode =
					 * "RLERR1104"; //riskLimitErrMsg =
					 * "You have exceeded the transaction limit for this week.";
					 * 
					 * Map<String, String> map = new HashMap<String, String>();
					 * 
					 * BigDecimal bigTransactionAmt = new BigDecimal("" + riskLmtTxnAmtWeeklyLimit);
					 * map.put("context", ""+bigTransactionAmt);
					 * 
					 * if("IUK".equals(txnObj.getSendGroupId())) map.put("currency", "£"); else
					 * map.put("currency", ""+txnObj.getSendCurrencyCode());
					 * 
					 * riskLimitErrMsg =
					 * EnvProperties.getErrorMessage("constraint.weeklyLimit.violated",map,language)
					 * ; } isReceiverRiskLimitCompatible = false;
					 */
					Logger.log("\n 2043 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					
				}
				//Monthly Amount Risk Limit Check
				else if(riskLmtTxnAmtMonthlyLimit < (receiveTxnAmtMonthlyLimit + receivePendingAmt + transactionAmt))
				{
					
					balance = riskLmtTxnAmtMonthlyLimit - (receiveTxnAmtMonthlyLimit + receivePendingAmt); 
					receiverRiskLimitstr="MONTHLY";
					riskLimitErrCode = "RLERR1105";
					riskLimitErrMsg = "Beneficiarys received transaction amount is GRT EQ TO "+ riskLmtTxnAmtMonthlyLimit +" USD this month.";
					Logger.log("\n 2012 riskLmtTxnAmtMonthlyLimit :"+ riskLmtTxnAmtMonthlyLimit + " receiveTxnAmtMonthlyLimit: "+ receiveTxnAmtMonthlyLimit + " receivePendingAmt: "+ receivePendingAmt + " transactionAmt: " + transactionAmt+ " balance: "+ balance , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					
					/*
					 * if(balance > 0.0 && balanceCheckflag) { isRiskLimitCompatible = false;
					 * riskLimitErrCode = "RLERR1105"; riskLimitErrMsg =
					 * "Based on our receiver risk limits,you can transact upto USD "+
					 * formatter.format(Double.parseDouble(""+balance)) +" this month.";
					 * riskLimitErrParam.put("balance", balance); } else {
					 * Logger.log("\n 2021 riskLmtTxnAmtMonthlyLimit :"+ riskLmtTxnAmtMonthlyLimit +
					 * " receiveTxnAmtMonthlyLimit: "+ receiveTxnAmtMonthlyLimit +
					 * " receivePendingAmt: "+ receivePendingAmt + " transactionAmt: " +
					 * transactionAmt+ " balance: "+ balance , "GroupReceiverRiskLimit.java",
					 * "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					 * isRiskLimitCompatible = false; riskLimitErrCode = "RLERR1106";
					 * //riskLimitErrMsg =
					 * "You have exceeded the transaction limit for this month.";
					 * 
					 * Map<String, String> map = new HashMap<String, String>();
					 * 
					 * if("BT".equals(txnObj.getSendGroupId()) ||
					 * "BPI".equals(txnObj.getSendGroupId()) ||
					 * "SDD".equals(txnObj.getSendGroupId()) ||
					 * "MBME".equals(txnObj.getSendGroupId())) { map.put("context",
					 * ""+df.format(riskLmtTxnAmtMonthlyLimit)); } else { map.put("context",
					 * ""+riskLmtTxnAmtMonthlyLimit); }
					 * 
					 * if("IUK".equals(txnObj.getSendGroupId())) map.put("currency", "£"); else
					 * map.put("currency", ""+txnObj.getSendCurrencyCode());
					 * 
					 * riskLimitErrMsg =
					 * EnvProperties.getErrorMessage("constraint.monthlyLimit.violated",map,language
					 * ); } isReceiverRiskLimitCompatible = false;
					 */
					Logger.log("\n 2086 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					
				}
				//Quarterly Amount Risk Limit Check
				else if(riskLmtTxnAmtQuarterlyLimit < (receiveTxnAmtQuarterlyLimit + receivePendingAmt + transactionAmt))
				{
					balance = riskLmtTxnAmtQuarterlyLimit - (receiveTxnAmtQuarterlyLimit + receivePendingAmt);
					receiverRiskLimitstr="QUARTERLY"; 
					riskLimitErrCode = "RLERR1107";
					riskLimitErrMsg = "Beneficiarys received transaction amount is GRT EQ TO "+ riskLmtTxnAmtQuarterlyLimit +" USD this quarter.";
					Logger.log("\n 2053 riskLmtTxnAmtQuarterlyLimit :"+ riskLmtTxnAmtQuarterlyLimit + " receiveTxnAmtQuarterlyLimit: "+ receiveTxnAmtQuarterlyLimit + " receivePendingAmt: "+ receivePendingAmt + " transactionAmt: " + transactionAmt+ " balance: "+ balance , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					
					/*
					 * if(balance > 0.0 && balanceCheckflag) { isRiskLimitCompatible = false;
					 * riskLimitErrCode = "RLERR1107"; riskLimitErrMsg =
					 * "Based on our receiver risk limits,you can transact upto USD "+
					 * formatter.format(Double.parseDouble(""+balance)) +" this quarter.";
					 * riskLimitErrParam.put("balance", balance); } else {
					 * Logger.log("\n 2063 riskLmtTxnAmtQuarterlyLimit :"+
					 * riskLmtTxnAmtQuarterlyLimit + " receiveTxnAmtQuarterlyLimit: "+
					 * receiveTxnAmtQuarterlyLimit + " receivePendingAmt: "+ receivePendingAmt +
					 * " transactionAmt: " + transactionAmt+ " balance: "+ balance ,
					 * "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO
					 * ,txnObj.getSendGroupId()); isRiskLimitCompatible = false; riskLimitErrCode =
					 * "RLERR1108"; //riskLimitErrMsg =
					 * "You have exceeded the transaction limit for this quarter.";
					 * 
					 * Map<String, String> map = new HashMap<String, String>(); map.put("context",
					 * ""+riskLmtTxnAmtQuarterlyLimit);
					 * 
					 * if("IUK".equals(txnObj.getSendGroupId())) map.put("currency", "£"); else
					 * map.put("currency", ""+txnObj.getSendCurrencyCode());
					 * 
					 * riskLimitErrMsg =
					 * EnvProperties.getErrorMessage("constraint.quarterlyLimit.violated",map,
					 * language); } isReceiverRiskLimitCompatible = false;
					 */
					Logger.log("\n 2120 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					
				}
				//Half Yearly Amount Risk Limit Check
				else if(riskLmtTxnAmtHalfyearlyLimit < (receiveTxnAmtHalfYearlyLimit + receivePendingAmt + transactionAmt))
				{
					balance = riskLmtTxnAmtHalfyearlyLimit - (receiveTxnAmtHalfYearlyLimit + receivePendingAmt);
					//Logger.log("balance : "+balance, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
					receiverRiskLimitstr="HALF_YEARLY";
					riskLimitErrCode = "RLERR1109";
					riskLimitErrMsg = "Beneficiarys received transaction amount is GRT EQ TO "+ riskLmtTxnAmtHalfyearlyLimit +" USD this half of the year.";
					Logger.log("\n 2087 riskLmtTxnAmtHalfyearlyLimit :"+ riskLmtTxnAmtHalfyearlyLimit + " receiveTxnAmtHalfYearlyLimit: "+ receiveTxnAmtHalfYearlyLimit + " receivePendingAmt: "+ receivePendingAmt + " transactionAmt: " + transactionAmt+ " balance: "+ balance , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					
					/*
					 * if(balance > 0.0 && balanceCheckflag) { isRiskLimitCompatible = false;
					 * riskLimitErrCode = "RLERR1109"; riskLimitErrMsg =
					 * "Based on our receiver risk limits,you can transact upto USD "+
					 * formatter.format(Double.parseDouble(""+balance)) +" this half of the year.";
					 * riskLimitErrParam.put("balance", balance); } else {
					 * Logger.log("\n 2097 riskLmtTxnAmtHalfyearlyLimit :"+
					 * riskLmtTxnAmtHalfyearlyLimit + " receiveTxnAmtHalfYearlyLimit: "+
					 * receiveTxnAmtHalfYearlyLimit + " receivePendingAmt: "+ receivePendingAmt +
					 * " transactionAmt: " + transactionAmt+ " balance: "+ balance ,
					 * "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO
					 * ,txnObj.getSendGroupId()); isRiskLimitCompatible = false; riskLimitErrCode =
					 * "RLERR1110"; //riskLimitErrMsg =
					 * "You have exceeded the transaction limit for this half of the year.";
					 * 
					 * Map<String, String> map = new HashMap<String, String>(); map.put("context",
					 * ""+riskLmtTxnAmtHalfyearlyLimit);
					 * 
					 * if("IUK".equals(txnObj.getSendGroupId())) map.put("currency", "£"); else
					 * map.put("currency", ""+txnObj.getSendCurrencyCode());
					 * 
					 * riskLimitErrMsg =
					 * EnvProperties.getErrorMessage("constraint.halfYearlyLimit.violated",map,
					 * language); } isReceiverRiskLimitCompatible = false;
					 */
					Logger.log("\n 2154 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					
				}
				//Yearly Amount Risk Limit Check
				else if(riskLmtTxnAmtAnnualLimit < (receiveTxnAmtAnnualLimit + receivePendingAmt + transactionAmt))
				{
					balance = riskLmtTxnAmtAnnualLimit - (receiveTxnAmtAnnualLimit + receivePendingAmt); 
					receiverRiskLimitstr="YEARLY";
					riskLimitErrCode = "RLERR1111";
					riskLimitErrMsg = "Beneficiarys received transaction amount is >= "+ riskLmtTxnAmtAnnualLimit +" USD this year."; 
					Logger.log("\n 2121 riskLmtTxnAmtAnnualLimit :"+ riskLmtTxnAmtAnnualLimit + " receiveTxnAmtAnnualLimit: "+ receiveTxnAmtAnnualLimit + " receivePendingAmt: "+ receivePendingAmt + " transactionAmt: " + transactionAmt+ " balance: "+ balance , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					
					/*
					 * if(balance > 0.0 && balanceCheckflag) { isRiskLimitCompatible = false;
					 * riskLimitErrCode = "RLERR1111"; riskLimitErrMsg =
					 * "Based on our receiver risk limits,you can transact upto USD "+
					 * formatter.format(Double.parseDouble(""+balance)) +" this year.";
					 * riskLimitErrParam.put("balance", balance); } else {
					 * Logger.log("\n 2131 riskLmtTxnAmtAnnualLimit :"+ riskLmtTxnAmtAnnualLimit +
					 * " receiveTxnAmtAnnualLimit: "+ receiveTxnAmtAnnualLimit +
					 * " receivePendingAmt: "+ receivePendingAmt + " transactionAmt: " +
					 * transactionAmt+ " balance: "+ balance , "GroupReceiverRiskLimit.java",
					 * "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					 * isRiskLimitCompatible = false; riskLimitErrCode = "RLERR1112";
					 * //riskLimitErrMsg = "You have exceeded the transaction limit for this year.";
					 * 
					 * Map<String, String> map = new HashMap<String, String>(); map.put("context",
					 * ""+riskLmtTxnAmtAnnualLimit);
					 * 
					 * if("IUK".equals(txnObj.getSendGroupId())) map.put("currency", "£"); else
					 * map.put("currency", ""+txnObj.getSendCurrencyCode());
					 * 
					 * riskLimitErrMsg =
					 * EnvProperties.getErrorMessage("constraint.yearlyLimit.violated",map,language)
					 * ; } isReceiverRiskLimitCompatible = false;
					 */
	
					Logger.log("\n 2189 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
					
					
				}
		}
			if("ALN".equals(txnObj.getSendGroupId()))
			{
				ArrayList triggeredReceiverLimits = new ArrayList<>();
				ArrayList triggeredReceiverMsgs   = new ArrayList<>();

				// Daily No of Transaction Limit Check
				if (riskLmtDailyTxnNoLimit <= receiveDailyTxnNoLimit + receivePendingTxns) {
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1201";
					triggeredReceiverLimits.add("DAILY-TXN-COUNT-" + riskLmtDailyTxnNoLimit);
					triggeredReceiverMsgs.add("Beneficiarys received transaction count is " + riskLmtDailyTxnNoLimit + " for the day.");
					isReceiverRiskLimitCompatible = false;
					Logger.log("\n 2203 riskLimitErrMsg : Beneficiarys received transaction count is " + riskLmtDailyTxnNoLimit + " for the day.<br>", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				}

				// Weekly No of Transaction Limit Check
				if (riskLmtWeeklyTxnNoLimit <= receiveWeeklyTxnNoLimit + receivePendingTxns) {
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1202";
					triggeredReceiverLimits.add("WEEKLY-TXN-COUNT-" + riskLmtWeeklyTxnNoLimit);
					triggeredReceiverMsgs.add("Beneficiarys received transaction count is " + riskLmtWeeklyTxnNoLimit + " for the week.<br>");
					isReceiverRiskLimitCompatible = false;
					Logger.log("\n 2214 riskLimitErrMsg : Beneficiarys received transaction count is " + riskLmtWeeklyTxnNoLimit + " for the week.", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				}

				// Monthly No of Transaction Limit Check
				if (riskLmtMonthlyTxnNoLimit <= receiveMonthlyTxnNoLimit + receivePendingTxns) {
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1203";
					triggeredReceiverLimits.add("MONTHLY-TXN-COUNT-" + riskLmtMonthlyTxnNoLimit);
					triggeredReceiverMsgs.add("Beneficiarys received transaction count is " + riskLmtMonthlyTxnNoLimit + " for the month.<br>");
					isReceiverRiskLimitCompatible = false;
					Logger.log("\n 2225 riskLimitErrMsg : Beneficiarys received transaction count is " + riskLmtMonthlyTxnNoLimit + " for the month.", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				}

				// Quarterly No of Transaction Limit Check
				if (riskLmtQuarterlyTxnNoLimit <= receiveQuarterlyTxnNoLimit + receivePendingTxns) {
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1204";
					triggeredReceiverLimits.add("QUARTERLY-TXN-COUNT-" + riskLmtQuarterlyTxnNoLimit);
					triggeredReceiverMsgs.add("Beneficiarys received transaction count is " + riskLmtQuarterlyTxnNoLimit + " for the quarter.<br>");
					isReceiverRiskLimitCompatible = false;
					Logger.log("\n 2235 riskLimitErrMsg : Beneficiarys received transaction count is " + riskLmtQuarterlyTxnNoLimit + " for the quarter.", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				}

				// Half Yearly No of Transaction Limit Check
				if (riskLmtHalfyearlyTxnNoLimit <= receiveHalfYearlyTxnNoLimit + receivePendingTxns) {
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1205";
					triggeredReceiverLimits.add("HALF_YEARLY-TXN-COUNT-" + riskLmtHalfyearlyTxnNoLimit);
					triggeredReceiverMsgs.add("Beneficiarys received transaction count is " + riskLmtHalfyearlyTxnNoLimit + " for this half of the year.<br>");
					isReceiverRiskLimitCompatible = false;
					Logger.log("\n 2245 riskLimitErrMsg : Beneficiarys received transaction count is " + riskLmtHalfyearlyTxnNoLimit + " for this half of the year.", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				}

				// Yearly No of Transaction Limit Check
				if (riskLmtAnnualTxnNoLimit <= receiveAnnualTxnNoLimit + receivePendingTxns) {
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1206";
					triggeredReceiverLimits.add("YEARLY-TXN-COUNT-" + riskLmtAnnualTxnNoLimit);
					triggeredReceiverMsgs.add("Beneficiarys received transaction count is " + riskLmtAnnualTxnNoLimit + " for the year.");
					isReceiverRiskLimitCompatible = false;
					Logger.log("\n 2255 riskLimitErrMsg : Beneficiarys received transaction count is " + riskLmtAnnualTxnNoLimit + " for the year.", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				}
				
				/*if (!triggeredReceiverMsgs.isEmpty()) {
					String joinedReceiverLimits = String.join(",", triggeredReceiverLimits);
					String joinedReceiverMsgs = String.join(", ", triggeredReceiverMsgs);

					txnObj.setReceiverRiskLimit(joinedReceiverLimits);
					receiverRiskLimitstr = joinedReceiverLimits;
					riskLimitErrMsg = joinedReceiverMsgs;
					Logger.log("\n*** INside ALN TXN No Limit IF  txnObj.getReceiverRiskLimit(): " + txnObj.getReceiverRiskLimit() + "\n *** riskLimitErrMsg." + riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				} else {
					isReceiverRiskLimitCompatible = true;
					Logger.log("\n INside ALN TXN No Limit else  " + (txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Receiver Risk Limit Compatible for : " +
						"[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getRecvNickName() + ", " +
						txnObj.getSendCountryCode() + ", " + txnObj.getSendCurrencyCode() + ", " + txnObj.getRecvCountryCode() + ", " +
						txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode() + ", " + txnObj.getSendRoleId() + "]",
						"GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.WARNING, txnObj.getSendGroupId());
				}*/
				
				if (!triggeredReceiverMsgs.isEmpty()) {
				    riskLimitErrCode = "";
				   // String receiverLimitMsg = "Receiver transaction count exceeded for: " + String.join(",", triggeredReceiverLimits);

				    //triggeredReceiverMsgs.add(receiverLimitMsg);// take the messges and append them

				    String receiverLimitsCombined = String.join(",", triggeredReceiverLimits);

				    Logger.log("\n***BEFORE Message Merge in Receiver Count : " + receiverRiskLimitstr,
				               "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				    // Append if previous receiverRiskLimitstr already exists, else init it MSG SET
				    if (!receiverRiskLimitstr.isEmpty()) {
				        receiverRiskLimitstr = receiverRiskLimitstr + "," + receiverLimitsCombined;
				        Logger.log("\n***After Message Merge in Receiver Count : " + receiverRiskLimitstr,
					               "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				    } else {
				        receiverRiskLimitstr = receiverLimitsCombined;
				    }
				    
				    txnObj.setReceiverRiskLimit(receiverRiskLimitstr);
				    
				    Logger.log("\n***After Message Merge in Receiver Count for getReceiverRiskLimit(): " + txnObj.getReceiverRiskLimit(),
				               "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				    
				    //FLAG SET cpmbine for both AMT+NO_OF_LIMIT check 
				    /* String currentReceiverLimits = txnObj.getReceiverRiskLimit();
				    if (currentReceiverLimits != null && !currentReceiverLimits.isEmpty()) {
				        txnObj.setReceiverRiskLimit(currentReceiverLimits + "," + receiverLimitsCombined);
				    } else {
				        txnObj.setReceiverRiskLimit(receiverLimitsCombined);
				    } */

				    
				    
				    // Combine amount and count messages here:
				    ArrayList allReceiverMsgs = new ArrayList();
				    if (riskLimitErrMsg != null && !riskLimitErrMsg.isEmpty()) {
				    	 Logger.log("\n***BEFORE Message Merge in Receiver Count : " + riskLimitErrMsg,
					               "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				        allReceiverMsgs.add(riskLimitErrMsg); // messages from amount check
				    }
				    allReceiverMsgs.addAll(triggeredReceiverMsgs); // add messages from count check

				    riskLimitErrMsg = String.join(", ", allReceiverMsgs);

				    isReceiverRiskLimitCompatible = false;

				    Logger.log("\n*** Risk Limit(s) triggered (receiver count check): " + receiverLimitsCombined + "riskLimitErrMsg :"+riskLimitErrMsg,
				               "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				} else {
				    isReceiverRiskLimitCompatible = true;
				    Logger.log("\n Inside ALN TXN No Limit else  " + (txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer")
				        + " Receiver Risk Limit Compatible for : [" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId()
				        + ", " + txnObj.getRecvNickName() + ", " + txnObj.getSendCountryCode() + ", " + txnObj.getSendCurrencyCode()
				        + ", " + txnObj.getRecvCountryCode() + ", " + txnObj.getRecvCurrencyCode() + ", "
				        + txnObj.getSendModeCode() + ", " + txnObj.getSendRoleId() + "]",
				        "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.WARNING, txnObj.getSendGroupId());
				}

			}
				
			
			// *** No of Transaction Limit Check NOT ALN ***
			else if(!"ALN".equals(txnObj.getSendGroupId()))
			{
				//Daily No of Transaction Limit Check
				 if (riskLmtDailyTxnNoLimit <= receiveDailyTxnNoLimit + receivePendingTxns)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1201";
					//riskLimitErrMsg = "You have exceeded the receiver limit on the number of transactions for the day.";
					riskLimitErrMsg = "Beneficiarys received transaction count is "+ riskLmtDailyTxnNoLimit +" for the day.";
					receiverRiskLimitstr="DAILY";
			
					isReceiverRiskLimitCompatible = false;
					Logger.log("\n 2203 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
				}
				//Weekly No of Transaction Limit Check
				else if (riskLmtWeeklyTxnNoLimit <= receiveWeeklyTxnNoLimit + receivePendingTxns)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1202";
					//riskLimitErrMsg = "You have exceeded the receiver limit on the number of transactions for the week.";
					riskLimitErrMsg = "Beneficiarys received transaction count is "+ riskLmtWeeklyTxnNoLimit +" for the week.";
					receiverRiskLimitstr="WEEKLY";
				
					isReceiverRiskLimitCompatible = false;
					Logger.log("\n 2214 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
				}
				//Monthly No of Transaction Limit Check
				else if (riskLmtMonthlyTxnNoLimit <= receiveMonthlyTxnNoLimit + receivePendingTxns)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1203";
					//riskLimitErrMsg = "You have exceeded the receiver limit on the number of transactions for this month.";
					riskLimitErrMsg = "Beneficiarys received transaction count is "+ riskLmtMonthlyTxnNoLimit +" for the month.";
					receiverRiskLimitstr="MONTHLY";
				
					isReceiverRiskLimitCompatible = false;
					Logger.log("\n 2225 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
				}
				//Quarterly No of Transaction Limit Check
				else if (riskLmtQuarterlyTxnNoLimit <= receiveQuarterlyTxnNoLimit + receivePendingTxns)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1204";
					///riskLimitErrMsg = "You have exceeded the receiver limit on the number of transactions for the quarter.";
					riskLimitErrMsg = "Beneficiarys received transaction count is "+ riskLmtQuarterlyTxnNoLimit +" for the quarter.";
					receiverRiskLimitstr="QUARTERLY";
					isReceiverRiskLimitCompatible = false;
					Logger.log("\n 2235 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
				}
				//Half Yearly No of Transaction Limit Check
				else if (riskLmtHalfyearlyTxnNoLimit <= receiveHalfYearlyTxnNoLimit + receivePendingTxns) 
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1205";
					//riskLimitErrMsg = "You have exceeded the receiver limit on the number of transactions for this half of the year.";
					riskLimitErrMsg = "Beneficiarys received transaction count is "+ riskLmtHalfyearlyTxnNoLimit +" for this half of the year.";
					receiverRiskLimitstr="HALF_YEARLY";
					isReceiverRiskLimitCompatible = false;
					Logger.log("\n 2245 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
				}
				//Yearly No of Transaction Limit Check
				else if (riskLmtAnnualTxnNoLimit <= receiveAnnualTxnNoLimit + receivePendingTxns)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1206";
					//riskLimitErrMsg = "You have exceeded the receiver limit on the number of transactions for the year.";
					riskLimitErrMsg = "Beneficiarys received transaction count is "+ riskLmtAnnualTxnNoLimit +" for the year.";
					receiverRiskLimitstr="YEARLY";
					isReceiverRiskLimitCompatible = false;
					Logger.log("\n 2255 riskLimitErrMsg :"+ riskLimitErrMsg , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
				}
			}
			else
			{				
				isReceiverRiskLimitCompatible = true;
				Logger.log("\n 2218 " + (txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Receiver Risk Limit Compatible for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.WARNING,txnObj.getSendGroupId());
			}
		}
		else
		{
			isReceiverRiskLimitCompatible = true;
			Logger.log("\n 2224 " + (txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Receiver Risk Limit not applicable for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.WARNING,txnObj.getSendGroupId());
		}
		
		txnObj.setReceiverRiskLimit(receiverRiskLimitstr);
		txnObj.setReceiverRiskLimitReason(riskLimitErrMsg);
		isRiskLimitCompatible = true;
		riskLimitErrCode = "";
		riskLimitErrMsg = "";
		
		
		Logger.log("\n 2227 receiverRiskLimitstr: " + receiverRiskLimitstr + " getReceiverRiskLimit: " +  txnObj.getReceiverRiskLimit()  + " getReceiverRiskLimitReason: " +  txnObj.getReceiverRiskLimitReason()  , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO ,txnObj.getSendGroupId());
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
				Logger.log("\n 2170 getRiskLimitRules GroupCustomerRiskLimitRules query : " + query +  "  \n params:  " + params, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,(String)reqData.get(0));
				result = repository.getRepositoryItems(query, params, paramTypes,(String)reqData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskLimitRules GroupCustomerRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,(String)reqData.get(0));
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
				Logger.log("\n 2245 getRiskLimitRules GroupRiskLimitRules query : " + query +  "  \n params:  " + params, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,(String)reqData.get(0));
				result = repository.getRepositoryItems(query, params, paramTypes,(String)reqData.get(0));

			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskLimitRules GroupRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,(String)reqData.get(0));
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
	
	private void checkReceiverOccupationRiskLimits(TransactionDataObj txnObj) {
		
		Double balance = 0.0;
		boolean balanceCheckflag = true;
		DecimalFormat df = new DecimalFormat("0");
		
		Logger.log("\n 2420 txnObj.getLimitonOccupation(): " + txnObj.getLimitonOccupation() , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
		
		if("BT".equals(txnObj.getSendGroupId()) || "BPI".equals(txnObj.getSendGroupId()) || "SDD".equals(txnObj.getSendGroupId()) || "MBME".equals(txnObj.getSendGroupId()))
		{
			balanceCheckflag = false;
		}

		if (txnObj.getLimitonOccupation().equals("Y")) 
		{ 
			String language = SQLRepository.getDBLanguage(txnObj.getSendGroupId());
			
			getReceiverOccupationLimitData(txnObj);//get occupation limit data
			
			//getSenderTxnData(txnObj);//get txn data i.e last24Hours,last30Days
			
			Logger.log("\n 2436 receiveOccPerTxnAmtLimit: " + receiveOccPerTxnAmtLimit + " transactionAmt:" + transactionAmt , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
			//occupation based per txn Risk Limit Check
			if (receiveOccPerTxnAmtLimit < transactionAmt) 
			{
				
				balance = receiveOccPerTxnAmtLimit;
				Logger.log("\n 2285 Occupation Per Txn : "+balance, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, txnObj.getSendGroupId());
				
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
						map.put("context", ""+df.format(receiveOccPerTxnAmtLimit));
					}
					else
					{
						map.put("context", ""+receiveOccPerTxnAmtLimit);
					}
					
					if("IUK".equals(txnObj.getSendGroupId()))
						map.put("currency", "ï¿½");
					else
						map.put("currency", ""+txnObj.getSendCurrencyCode());
					
					riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.occupationPerTxnLimit.violated",map,language);
				}

				isReceiverRiskLimitCompatible = false;

			}
			//occupation based Daily Amount Risk Limit Check
			else if (receiveOccTxnAmtDailyLimit < (receiveOccTxnAmtDailyUtilize + receivePendingAmt + transactionAmt)) 
			{
				
				balance = receiveOccTxnAmtDailyLimit - (receiveOccTxnAmtDailyUtilize + receivePendingAmt);
				Logger.log("receiveOccTxnAmtDailyLimit Available: "+balance, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO);
				
				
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
						map.put("context", ""+df.format(receiveOccTxnAmtDailyLimit));
					}
					else
					{
						map.put("context", ""+receiveOccTxnAmtDailyLimit);
					}
					
					if("IUK".equals(txnObj.getSendGroupId()))
						map.put("currency", "ï¿½");
					else
						map.put("currency", ""+txnObj.getSendCurrencyCode());
					
					riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.occupationDailyLimit.violated",map,language);
				}

				isReceiverRiskLimitCompatible = false;

			}
			//Monthly Amount Risk Limit Check
			else if(receiveOccTxnAmtMonthlyLimit < (receiveOccTxnAmtMonthlyUtilize + receivePendingAmt + transactionAmt))
			{
				balance = receiveOccTxnAmtMonthlyLimit - (receiveOccTxnAmtMonthlyUtilize+ receivePendingAmt);
				Logger.log("receiveOccTxnAmtMonthlyLimit : "+balance, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO);
				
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
						map.put("context", ""+df.format(receiveOccTxnAmtMonthlyLimit));
					}
					else
					{
						map.put("context", ""+receiveOccTxnAmtMonthlyLimit);
					}
					
					if("IUK".equals(txnObj.getSendGroupId()))
						map.put("currency", "ï¿½");
					else
						map.put("currency", ""+txnObj.getSendCurrencyCode());
					
					riskLimitErrMsg = EnvProperties.getErrorMessage("constraint.occupationMonthlyLimit.violated",map,language);
				}

				isReceiverRiskLimitCompatible = false;
			}
					
			//Occupation Based Monthly No of Transaction Limit Check
			else if (receiveOccTxnMonthlyCountLimit <= receiveOccTxnMonthlyCountUtilize + receivePendingTxns)
			{
				isRiskLimitCompatible = false;
				riskLimitErrCode = "OLERR1201";
				riskLimitErrMsg = "You have exceeded occupation limit on the number of transactions for this month.";
			
				isReceiverRiskLimitCompatible = false;
			}
			else
			{				
				isReceiverRiskLimitCompatible = true;
				Logger.log("\n 2418 " + (txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Sender Risk Limit Compatible for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.WARNING,txnObj.getSendGroupId());
			}
		}
		else
		{
			//isReceiverRiskLimitCompatible = true;
			//Logger.log((txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Risk Limit not applicable for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.WARNING,txnObj.getSendGroupId());
		}		
	}
	
	public void getReceiverOccupationLimitData(TransactionDataObj txnObj) {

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
			Logger.log("getSenderOccLimitData ReceiverTransactionDetails query : " + query +  "  \n params:  " + params, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderOccLimitData GroupCustomerRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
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
				Logger.log("getSenderOccLimitData1 ReceiverTransactionDetails query : " + query +  "  \n params:  " + params, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in getSenderOccLimitData1 GroupCustomerRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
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
			
			receiveOccPerTxnAmtLimit 		= Double.parseDouble(temp[1]);
			receiveOccTxnAmtDailyLimit		= Double.parseDouble(temp[2]);
			receiveOccTxnAmtMonthlyLimit	= Double.parseDouble(temp[3]);
			receiveOccTxnMonthlyCountLimit	= Integer.parseInt(temp[4]);
			
			Logger.log("occupationLimits : "+txnObj.getOccupationId()+","+receiveOccPerTxnAmtLimit+","+receiveOccTxnAmtDailyLimit+","+receiveOccTxnAmtMonthlyLimit+","+receiveOccTxnMonthlyCountLimit, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO);
		}
		else
		{
			receiveOccPerTxnAmtLimit 		= 0.0;
			receiveOccTxnAmtDailyLimit		= 0.0;
			receiveOccTxnAmtMonthlyLimit	= 0.0;
			receiveOccTxnMonthlyCountLimit	= 0;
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
		
		if("SQL".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId())))
		{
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
		
		if("SQL".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId()))) {
		    query.append("     AND a.bookingDate >= DATEADD(day, -30, GETDATE())	 		");
		} else {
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
         if ("POSTGRE".equals(SQLRepository.getDatabaseType(txnObj.getSendGroupId()))) {
               query.append(" AND a.bookingDate >= (CURRENT_TIMESTAMP - INTERVAL '30 days') ");
         } else {
                query.append(" AND a.bookingDate >= DATEADD(day, -30, GETDATE()) ");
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
			Logger.log("\n 2599 getSenderOccLimitData ReceiverTransactionDetails query : " + query +  "  \n params:  " + params, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,txnObj.getSendGroupId());
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderOccLimitData GroupCustomerRiskLimitRules", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,txnObj.getSendGroupId());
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
			
			receiveOccTxnAmtDailyUtilize		=  	temp[0] == null ? 0.0 : Double.parseDouble(temp[0]);
			receiveOccTxnAmtMonthlyUtilize		= 	temp[1] == null ? 0.0 : Double.parseDouble(temp[1]);
			receiveOccTxnMonthlyCountUtilize	= 	temp[2] == null ? 0 : Integer.parseInt(temp[2]);
			
			Logger.log("occupationLimits : "+txnObj.getSendAllUserIds()+","+receiveOccTxnAmtDailyUtilize+","+receiveOccTxnAmtMonthlyUtilize+","+receiveOccTxnMonthlyCountUtilize, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO);
		}
	}
	
	public ArrayList getActiveBusinessRule(String groupId)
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

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			Logger.log("\n 2647 getActiveBusinessRule"+query + " \n params : " +params , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		return result;
	}
	
	public ArrayList getActiveBusinessRuleConditions(String groupId)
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

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			Logger.log("\n 2687 getActiveBusinessRuleConditions"+query + " \n params : " +params , "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveBusinessRuleConditions", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, groupId);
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
			Logger.log("Error in getEncryptionDecryption-getActiveComplWhitelistList()", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, (String)exRateData.get(0));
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
				Logger.log("Error in getActiveComplWhitelistRecords execute query", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveComplWhitelistRecords ", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,(String)exRateData.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}	
	
	public ArrayList getRecvDetails(String groupId, String nickname) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList(); 
		 
		 query.append(" SELECT							");  
		 query.append(" r.receiveModeCode 	");
		 query.append(" ,r.firstName 		");
		 query.append(" ,r.lastName 		");
		 query.append(" ,r.countryCode 		");
		 query.append(" ,r.currencyCode 	");
		 query.append(" ,r.city 			");
		 query.append(" ,r.state 			");
		 query.append(" ,r.mobile 			"); 
		 query.append(" FROM 							"); 
		 query.append(" 		Receiver r				"); 
		 query.append(" WHERE 							"); 
		 query.append("		groupId				= ?		");
		 query.append("		AND r.nickName		= ?		");
			
		params.add(groupId);
		paramTypes.add(0);
		params.add(nickname);
		paramTypes.add(0);
		
		try
		{		 
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("\n 2860 getRecvDetails query : " + query +  "  \n params:  " + params + " result.size(): "+ result.size(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("\n 2864 Error in getRiskLimitRules getLimitWithFeeFlag", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		} 
		
		return result;
	}
//	public String getRecvAmountInUSD(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String receiveModeCode, String sendRoleId, String processingPartner, String transactionDestinationAmount, String totalSpread, String programCode)
	public String getRecvAmountInUSD(ArrayList data) 
	{
	    ArrayList<Object> params = new ArrayList<>();
	    ArrayList<Integer> paramTypes = new ArrayList<>();
	    ArrayList result = new ArrayList<>();
	    StringBuffer query = new StringBuffer();
	    BigDecimal interimRecvconvRate = BigDecimal.ZERO;
	    String interimRecvconvRateStr = "" , totalSpread = (String)data.get(9) == null ? "" : (String)data.get(9);
	    String transactionDestinationAmount = (String) data.get(8) == null ? "" : (String) data.get(8) ; 
	    GroupCurrencyRateController grcCntrl = new GroupCurrencyRateController();
	    
	    try {
	       /* query.append("SELECT TOP 1 gcr.interimRecvconvRate 				");
	        query.append("FROM GroupCurrencyRate gcr 						");
	        query.append("WHERE gcr.groupId = ? 							");
	        query.append("AND gcr.isActive = 'Y' AND gcr.recordStatus = 'A' ");
	        query.append("AND gcr.sendCountryCode = ? 						");
	        query.append("AND gcr.sendCurrencyCode = ? 						");
	        query.append("AND gcr.recvCountryCode = ? 						");
	        query.append("AND gcr.recvCurrencyCode = ? 						");
	        query.append("AND gcr.RECVMODE = ? 								");
	        query.append("AND gcr.PROCESSINGPARTNER = ? 					");
	        query.append("AND ? BETWEEN gcr.rangeFrom AND gcr.rangeTo		");

	        params.add(groupId); paramTypes.add(0);
	        params.add(sendCountryCode); paramTypes.add(0);
	        params.add(sendCurrencyCode); paramTypes.add(0);
	        params.add(recvCountryCode); paramTypes.add(0);
	        params.add(recvCurrencyCode); paramTypes.add(0);
	        params.add(receiveModeCode); paramTypes.add(0);
	        params.add(processingPartner); paramTypes.add(0);
	        params.add(transactionDestinationAmount); paramTypes.add(0);
	        */
	    	
	    	/*data.add(txnObj.getSendGroupId());                // 0
			data.add(txnObj.getSendCountryCode());            // 1
			data.add(txnObj.getSendCurrencyCode());           // 2
			data.add(txnObj.getRecvCountryCode());            // 3
			data.add(txnObj.getRecvCurrencyCode());           // 4
			data.add(txnObj.getReceiveModeCode());            // 5
			data.add(txnObj.getSendRoleId());                 // 6
			data.add(txnObj.getProcessingPartner());          // 7
			data.add(txnObj.getTransactionDestinationAmount());// 8
			data.add("" + txnObj.getTotalSpread());           // 9
			data.add(txnObj.getProgramCode());                // 10
			// If ALN groupId:
			data.add(txnObj.getRecvAgencyId());               // 11
			data.add(txnObj.getReceiveModeCode());            // 12
			*/
	    	data.add("CIP"); //13
	    	data.add("MAX"); //14
	    	data.add("2");  //15
	        try {
	            //result = repository.getRepositoryItems(query, params, paramTypes, groupId);
	            Logger.log("\n 2962 getExchangeRateQuoteExpiryTime query: " + query + " params: " + params + "\n Requst Parameter printing : "+data.toString(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, (String) data.get(5));
	            
	            result = grcCntrl.getUSDSenderExchangeRate(data);
	            Logger.log("\n 3060  result: " + result.size() + " \n*** interimRecvconvRateStr :"+interimRecvconvRateStr+"\n *** transactionDestinationAmount :"+transactionDestinationAmount + "\n*** totalSpread :"+totalSpread, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, (String) data.get(0));

				
	            if (result != null && !result.isEmpty()) {
	                for (int i = 0; i < result.size(); i++) {
	                    String[] temp21 = (String[]) result.get(i);
	                    interimRecvconvRateStr = temp21[1] == null ? "0" : temp21[1];
	                }
	            }
	        } catch (Throwable t) {
	            Logger.log("\n 2975 Error in getAgencyIdByValue inner", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL);
	        }
	     
	        try {
	            BigDecimal interimRecvconvRateBD = new BigDecimal(interimRecvconvRateStr).setScale(8, RoundingMode.HALF_UP);
	            BigDecimal totalSpreadBD = new BigDecimal(totalSpread).setScale(8, RoundingMode.HALF_UP);
	            
	            // Subtract totalSpread from interimRecvconvRate
	            BigDecimal adjustedRate = interimRecvconvRateBD.subtract(totalSpreadBD).setScale(8, RoundingMode.HALF_UP);
	            Logger.log("\n 2983 adjustedRate: " + adjustedRate, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO);
	            
	            // Calculate transaction amount in USD
	            BigDecimal txnDestinationAmountBD = new BigDecimal(transactionDestinationAmount).setScale(8, RoundingMode.HALF_UP);
	            BigDecimal amountInUSD = txnDestinationAmountBD.divide(adjustedRate, 8, RoundingMode.HALF_UP);
	            Logger.log("\n 2987 adjustedRate: " + adjustedRate + " txnDestinationAmountBD: "+ txnDestinationAmountBD, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO);

	            interimRecvconvRate = amountInUSD;

	            Logger.log("\n 2999 transactionDestinationAmount: " + transactionDestinationAmount + " adjustedRate: " + adjustedRate + " amountInUSD: " + amountInUSD + "\n interimRecvconvRate : "+interimRecvconvRate, "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO);

	        } catch (Throwable t) {
	            Logger.log("\n 2992 Error in getAgencyIdByValue inner", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL);
	        }

	    } catch (Throwable t) {
	        Logger.log("\n 2982 Error in getTxnInterimParam", "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", t, Logger.CRITICAL, (String) data.get(0));
	    } finally {
	        query = null;
	        params = null;
	        paramTypes = null;
	    }

	    Logger.log("\n 3005 interimRecvconvRate: " + interimRecvconvRate.toPlainString(), "GroupReceiverRiskLimit.java", "GroupReceiverRiskLimit", null, Logger.INFO, (String) data.get(0));

	    return interimRecvconvRate.toPlainString();
	}

}
