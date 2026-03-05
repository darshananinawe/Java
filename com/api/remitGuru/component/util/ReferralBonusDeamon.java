package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.SQLRepositoryController;

public class ReferralBonusDeamon 
{
	
	SQLRepositoryController repository;
	
	public ReferralBonusDeamon()
	{
		repository = new SQLRepositoryController();
	}

	public int insertReferrerStatement(ArrayList referrerInfo)
	{  		
		ArrayList<Object> params				= new ArrayList<Object>();
		ArrayList<Integer> paramTypes			= new ArrayList<Integer>();
		StringBuffer insQry						= new StringBuffer();
		int insertResult				= -1;	
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)referrerInfo.get(0));
		
		insQry.append(" INSERT INTO referrerstatement (						");
		insQry.append("		groupId,										");   
		insQry.append("		userId,											");   
		insQry.append("		loginId,										");  
		insQry.append("		referralId	,									");   
		insQry.append("		eventDate,										"); 
		insQry.append("		eventType,										");  
		insQry.append("		eventNo,										");			         
		insQry.append("		particulars,									");  
		insQry.append("		claimType,										");
		insQry.append("		currencycode,									");				
		insQry.append("		amount	,										");
		insQry.append("		canRedeem	,									");
		insQry.append("		isBonus	,										");
		insQry.append("     createdBy,										");                
		insQry.append("     createdDate,									");   
		insQry.append("     updatedBy,										");    
		insQry.append("     updatedDate)   VALUES (							"); 
		insQry.append(" ?,													");
		insQry.append("	?,													");
		insQry.append(" ?,													");
		insQry.append(" ?,													");
		insQry.append(" " + currentdatetime + ",							");
		insQry.append(" 'T',												");
		insQry.append(" ?,													");
		insQry.append(" 'BONUS',											");
		insQry.append(" 'C',												");
		insQry.append(" ?,													");
		insQry.append(" ?,													");
		insQry.append(" 'Y',												");
		insQry.append(" 'B',												");
		insQry.append(" ?,													");
		insQry.append(" " + currentdatetime + ",							");
		insQry.append(" ?,													");
		insQry.append(" " + currentdatetime + ")							");
	
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
	
		params.add((String)referrerInfo.get(0)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(1)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(1)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(2)); 
		paramTypes.add(0);	
		params.add((String)referrerInfo.get(3)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(4)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(5)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(1));// created by
		paramTypes.add(0);
		params.add((String)referrerInfo.get(1));// updatedBy
		paramTypes.add(0);
		
		
		try 
		{
			//Logger.log("insertReferrerStatement : " + insQry.toString(), "ReferralBonusDeamon.java", "ReferralBonusDeamon", null, Logger.INFO);
			insertResult = repository.executeQuery(insQry, params, paramTypes,(String)referrerInfo.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in insertReferrerStatement", "ReferralBonusDeamon.java", "ReferralBonusDeamon", t, Logger.CRITICAL, (String)referrerInfo.get(0));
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
	
	public int updateReferralStatements(String statementId, String groupId)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int insertResult				= -1;	
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime(groupId);
		
		updQry.append(" UPDATE referrerstatement SET			 	");
		updQry.append("		isBonus			= 'Y', 			 		");
		updQry.append("		updatedDate		= " + currentdatetime + "		");
		updQry.append("	WHERE 								 		");
		updQry.append("		statementId			in (" + statementId + ")	");
		updQry.append("	AND	groupId			= ?	 ");		
		
		params.add(groupId);
		paramTypes.add(0);	
	
		try 
		{
			//Logger.log("updateReferralStatements : " + insQry.toString(), "ReferralBonusDeamon.java", "ReferralBonusDeamon", null, Logger.INFO);
			insertResult = repository.executeQuery(updQry, params, paramTypes,groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateReferralStatements", "ReferralBonusDeamon.java", "ReferralBonusDeamon", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;	
		}
		
		return insertResult;	
	}
		
	public ArrayList getUserReferrrerStatement(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT	top 5 						");
		query.append("		a.statementId,					");
		query.append("		a.referralId					");
		query.append(" FROM									");
		query.append("		ReferrerStatement a,			");
		query.append("		ReferralDetails b				");
		query.append(" WHERE								");
		query.append("			a.referralId =b.referralId	");
		query.append("		AND	a.claimType='C'				");
		query.append("		AND	a.eventType='T'				");
		query.append("		AND	b.status='T'				");
		query.append("		AND a.userId=b.referrerUserId 	");
		query.append("		AND a.groupId=b.referrerGroupId ");
		query.append("		AND b.referrerGroupId = ?		");
		query.append("		AND a.userId = ?				");
		query.append("		AND a.referralId > 0 			");
		query.append("		AND a.isBonus='N'				");
		query.append("		order by a.eventDate			");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		
		params.add((String)txnData.get(1));
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserReferrrerStatement", "ReferralBonusDeamon.java", "ReferralBonusDeamon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	
	public ArrayList getUserListApplicable(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT							");
		query.append("		userid						");
		query.append(" FROM								");
		query.append("	(Select userId,COUNT(statementId) as count			");
		query.append("		FROM						");
		query.append("		ReferrerStatement			");
		query.append(" WHERE							");
		query.append("			claimType='C'			");
		query.append("		AND	eventType='T'			");
		query.append("		AND	referralId > 0			");
		query.append("		AND groupId = ? 	 		");
		query.append("		AND isbonus='N'				");
		query.append(" group by userId 					");
		query.append(" having COUNT(statementId) >= ?	");
		query.append(" )A		");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		
		params.add((String)txnData.get(1));
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserListApplicable", "ReferralBonusDeamon.java", "ReferralBonusDeamon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}


	public ArrayList getCreditPoints(ArrayList referralData)
	{		
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query					= new StringBuffer();
		ArrayList result					= new ArrayList();		

		query.append(" SELECT							");			
		query.append("		recvCurrencyCode, 			");
		query.append("		amount,						");
		query.append("		sendCountryCode,			");
		query.append("		sendCurrencyCode,			");
		query.append("		recvCountryCode,			");
		query.append("		creditCurrencyCode,			");
		query.append("		selfCreditAmount,			");
		query.append("		bonusAmount,				");
		query.append("		refTxnCount					");
		query.append(" FROM								");
		query.append("		ReferralCreditPointsMaster	");
		query.append(" WHERE							");
		query.append("		groupId = ?					");
		query.append(" AND	eventType = ?				");
		query.append(" AND	sendCountryCode = ?			");
		query.append(" AND	sendCurrencyCode = ?		");
		query.append(" AND	recvCountryCode  = ?		");
		query.append(" AND	recvCurrencyCode = ?		");
		query.append(" AND	isActive = 'Y'				");
		
		params.add((String)referralData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)referralData.get(1));//eventType
		paramTypes.add(0);
		params.add((String)referralData.get(2));//sendCountryCode
		paramTypes.add(0);
		params.add((String)referralData.get(3));//sendCurrencyCode
		paramTypes.add(0);
		params.add((String)referralData.get(4));//recvCountryCode
		paramTypes.add(0);
		params.add((String)referralData.get(5));//recvCurrencyCode
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)referralData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCreditPoints", "ReferralBonusDeamon.java", "ReferralBonusDeamon", t, Logger.CRITICAL, (String)referralData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList checkDaemonStatus(String groupId, String daemonName)
	{
		ArrayList daemonResult   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");
		
		if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");
		
		query.append(" WHERE				");
		query.append(" 		groupId = ?		");
		query.append(" 	AND	daemonName = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(daemonName);
		paramTypes.add(0);

		try
		{
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "ReferralBonusDeamon.java","ReferralBonusDeamon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public void proccessReferralBonusDeamon(String groupId)
	{
		
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "REFERRAL_BONUS");
		}
		catch(Exception e)
		{
			Logger.log("REFERRAL_BONUS() >> Exception in checking Daemon Status groupId : "+groupId, "ReferralBonusDeamon.java", "ReferralBonusDeamon", e, Logger.CRITICAL, groupId);
		}

		if(daemonResult != null && daemonResult.size() > 0)
		{
			for(int i=0; i < daemonResult.size(); i++)
			{
				String temp[] = (String [])daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("REFERRAL_BONUS Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "ReferralBonusDeamon.java", "ReferralBonusDeamon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			try
			{
				SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
				java.util.Date currdt = new java.util.Date();
				String datetime = bartDateFormat.format(currdt);
				Logger.log("Daemon started at :" + datetime+": for groupId : "+groupId, "ReferralBonusDeamon.java", "ReferralBonusDeamon", null, Logger.INFO, groupId);
				
				try
				{
					
					ArrayList creditData = new ArrayList();
					
					ArrayList creditResult = new ArrayList();
				
					creditData.add(groupId);
					creditData.add("T");
					creditData.add("GB");
					creditData.add("GBP");
					creditData.add("IN");
					creditData.add("INR");
					
					try
					{
						creditResult  = getCreditPoints(creditData);
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "ReferralBonusDeamon.java", "ReferralBonusDeamon", t, Logger.CRITICAL);
					}
					
					String refTxnCount = "5";
					if(null != creditResult && creditResult.size() > 0)
					{
						String [] temp2		= (String [])creditResult.get(0);
						refTxnCount = (temp2[8] == null ? "5" : temp2[8]);
					}
					
					String strUserId = "";
						
					ArrayList txnData = new ArrayList();
					ArrayList userData = new ArrayList();
					
					userData.add(groupId);
					userData.add(refTxnCount);
					
					try
					{
						txnData  = getUserListApplicable(userData);
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "ReferralBonusDeamon.java", "ReferralBonusDeamon", t, Logger.CRITICAL);
					}
					
					Logger.log("user list size :"+txnData.size(), "ReferralBonusDeamon.java", "ReferralBonusDeamon", null, Logger.INFO,groupId);	
					
					if(txnData != null &&  txnData.size() > 0)
					{
						Logger.log("user list size :"+txnData.size(), "ReferralBonusDeamon.java", "ReferralBonusDeamon", null, Logger.INFO,groupId);	
						
						for(int x = 0; x < txnData.size(); x++)
						{	
							String [] temp		= (String [])txnData.get(x);
							try
							{	
								strUserId		= temp[0] == null ? "" : temp[0];
							}
							catch(Throwable t)
							{
								Logger.log("ERROR: error in getting  sendCountryData temp  : ", "ReferralBonusDeamon.java", "ReferralBonusDeamon", t, Logger.CRITICAL);
							}
							
							Logger.log("groupId :"+groupId+  " strUserId :"+strUserId, "ReferralBonusDeamon.java", "ReferralBonusDeamon", null, Logger.INFO,groupId);	
							
							ArrayList userStmtData = new ArrayList();
							
							userData = new ArrayList();
							userData.add(groupId);
							userData.add(strUserId);
							
							try
							{
								userStmtData  = getUserReferrrerStatement(userData);
							}
							catch(Throwable t)
							{
								Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "ReferralBonusDeamon.java", "ReferralBonusDeamon", t, Logger.CRITICAL);
							}
							
							if(null != userStmtData && userStmtData.size() == Integer.parseInt(refTxnCount))
							{
								String statementId = "";
								for(int j = 0; j < userStmtData.size(); j++)
								{	
									String [] temp1		= (String [])userStmtData.get(j);
									if(j==0)	
									{
										statementId		= (temp1[0] == null ? "" : temp1[0]);
									}
									else
									{
										statementId		= statementId + "," +(temp1[0] == null ? "" : temp1[0]);
									}
								}
								
								String creditCurrencyCode = "GBP",bonusAmount = "10.00";
								if(null != creditResult && creditResult.size() > 0)
								{
									String [] temp2		= (String [])creditResult.get(0);
									creditCurrencyCode = (temp2[5] == null ? "" : temp2[5]);
									bonusAmount = (temp2[7] == null ? "" : temp2[7]);
								}
							
								ArrayList<String> stmtData = new ArrayList<String>();
					
								stmtData.add(groupId);//0
								stmtData.add(strUserId);//1
								stmtData.add("0");//2
								stmtData.add(strUserId);//3
								stmtData.add(creditCurrencyCode);//4
								stmtData.add(bonusAmount);//5
								
								int result	= -1;
								
								try
								{
									result  = insertReferrerStatement(stmtData);
								}
								catch(Throwable t)
								{	
									Logger.log( "4003 Error in insertReferrerStatement()  ", "ReferralBonusDeamon.java","ReferralBonusDeamon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log( "insert result :  " + result, "ReferralBonusDeamon.java","ReferralBonusDeamon", null, Logger.INFO,groupId);
								
								if(result > 0)
								{
									int updateResult	= -1;
								
									try
									{
										updateResult  = updateReferralStatements(statementId,groupId);
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error in updateReferralStatements()  ", "ReferralBonusDeamon.java","ReferralBonusDeamon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log( "updateResult  :  " + updateResult, "ReferralBonusDeamon.java","ReferralBonusDeamon", null, Logger.INFO,groupId);
								}
							}			
						}	
					}	
				}
				catch(Throwable t)
				{
					Logger.log("Error in ReferralBonusDeamon for groupId :"+groupId+":", "ReferralBonusDeamon.java", "ReferralBonusDeamon", t, Logger.CRITICAL, groupId);
				}
				Logger.log("Daemon for groupId :"+groupId+": stopped at :" + datetime+":", "ReferralBonusDeamon.java", "ReferralBonusDeamon", null, Logger.INFO, groupId);
				
			}
			catch(Throwable t)
			{
				Logger.log("Error in ReferralBonusDeamon:", "ReferralBonusDeamon.java", "ReferralBonusDeamon", t, Logger.CRITICAL, groupId);
			}
		}
		else
		{
			Logger.log("Check ReferralBonusDeamon Daemon Status :" + daemonStatus+": Active :" + daemonIsActive, "ReferralBonusDeamon.java","ReferralBonusDeamon", null, Logger.INFO, groupId);
		}
	}
	
	public static void main(String[] args) 
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "ReferralBonusDeamon.java","ReferralBonusDeamon", null, Logger.INFO,((String)grpArr[i]));
					
					ReferralBonusDeamon mailerDaemon = new ReferralBonusDeamon();
					
					mailerDaemon.proccessReferralBonusDeamon(((String)grpArr[i]));
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "ReferralBonusDeamon.java","ReferralBonusDeamon", t, Logger.CRITICAL);
		}
	}
}
