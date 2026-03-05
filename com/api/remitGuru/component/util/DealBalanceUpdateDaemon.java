package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class DealBalanceUpdateDaemon {
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getGroupBankDetails(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append(" SELECT							");					
		query.append("		dealId,						");//0
		query.append("		currentBalance				");//1
		query.append(" FROM								");  
		query.append("		GroupBankDealDetails b 		");  
		query.append(" WHERE							");	
		query.append(" 		groupId = ?					");
		query.append("	AND ISACTIVE = 'Y'				");
		query.append("	AND recordStatus = 'A'			");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("getGroupBankDetails query : "+query + "\n params : "+params, "DealBalanceUpdateDaemon.java","DealBalanceUpdateDaemon", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupBankDetails", "DealBalanceUpdateDaemon.java","DealBalanceUpdateDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
		
	}
	
	public void callDealBalanceUpdateIntegration(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "DEAL_BALANCE_UPDATE");
		}
		catch(Exception e)
		{
			Logger.log("DEAL_BALANCE_UPDATE() >> Exception in checking Daemon Status groupId : "+groupId, "DealBalanceUpdateDaemon.java", "DealBalanceUpdateDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("DEAL_BALANCE_UPDATE Daemon() >> Status " + daemonStatus + "Daemon Active " + daemonIsActive, "DealBalanceUpdateDaemon.java", "DealBalanceUpdateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();

			try
			{
				txnData  = getGroupBankDetails(groupId);
			}
			catch(Throwable t) 
			{
				Logger.log("Error in getGroupBankDetails", "DealBalanceUpdateDaemon.java", "DealBalanceUpdateDaemon", t, Logger.CRITICAL);
			}
			
			Logger.log( " getGroupBankDetails : "+txnData.size() +" for groupid :"+ groupId, "DealBalanceUpdateDaemon.java","DealBalanceUpdateDaemon", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{	
				try
				{
					for(int i=0; i<txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String dealId ="", currentBalance = "";
						
						dealId 			 = temp[0] == null ? "" : temp[0];
						currentBalance 	 = temp[1] == null ? "" : temp[1];
						
						if(!"".equals(currentBalance) && !"".equals(dealId))
						{
							ArrayList<Object> params		= new ArrayList<Object>();
							ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
							StringBuffer insQry		        = new StringBuffer();
							int insertResult		        = -1;
							String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
							
							try
							{
								insQry.append(" INSERT INTO GroupBankDealBalanceHistDtls						"); 
								insQry.append("    ( groupId ,													"); 
								insQry.append("     dealId ,													"); 
								insQry.append("     openingBalance ,											"); 
								insQry.append("     balanceForDate ,											"); 
								insQry.append("     CREATEDBY ,													"); 
								insQry.append("     CREATEDDATE ) Values										"); 
								insQry.append("    (															"); 
								insQry.append("			? ,												"); 
								insQry.append("			? ,												"); 
								insQry.append("			?,										"); 
								insQry.append("			" + currentdatetime + "  ,								"); 
								insQry.append("			'-7'	 ,												"); 
								insQry.append("			" + currentdatetime + "									");
								insQry.append("     )                                                  			");
								
								params.add(groupId); 
								paramTypes.add(0);
								params.add(dealId); 
								paramTypes.add(0);
								params.add(currentBalance); 
								paramTypes.add(0);
								
								try 
								{				
									insertResult = repository.executeQuery(insQry, params, paramTypes,groupId);
									Logger.log("insertResult  : "+insertResult, "DealBalanceUpdateDaemon.java","DealBalanceUpdateDaemon", null, Logger.INFO, dealId);
								}
								catch (Throwable t) 
								{
									Logger.log("Error in INSERT DEAL_BALANCE_UPDATE() inner", "DealBalanceUpdateDaemon.java", "DealBalanceUpdateDaemon", t, Logger.CRITICAL, groupId);
									insertResult = -1;
								}	
								
								if (insertResult !=-1)
								{
									try
									{
										params		= new ArrayList<Object>();
										paramTypes	= new ArrayList<Integer>();
										insQry		= new StringBuffer();
										insertResult  = -1;
										
										insQry.append("	UPDATE GroupBankDealBalanceHistDtls SET						"); 
										insQry.append("		closingBalance 	 =	? ,									"); 
										insQry.append("		balanceForDate 	 = (" + currentdatetime + "),			");  
										insQry.append("		UPDATEDDATE 	 = (" + currentdatetime + "),			");  
										insQry.append("		UPDATEDBY 	 	 = '-7'									");  
										insQry.append("   WHERE														"); 
										insQry.append(" 	dealId = ?												");
										insQry.append("  AND	balanceForDate 	 = (" + currentdatetime + "	-1)		");
										
										params.add(currentBalance); 
										paramTypes.add(0);
										
										params.add(dealId); 
										paramTypes.add(0);
										
										try 
										{
											insertResult = repository.executeQuery(insQry, params, paramTypes,groupId);
											
											Logger.log(" Update updateGroupBankDealBalanceHistDtls updQuery : " + insQry + "\n params : " + params + "\n result : " + insertResult, "DealBalanceUpdateDaemon.java", "DealBalanceUpdateDaemon", null, Logger.INFO);			
										}
										catch(Throwable t) 
										{
											Logger.log("Exception in updateGroupBankDealBalanceHistDtls ", "DealBalanceUpdateDaemon.java", "DealBalanceUpdateDaemon", t, Logger.CRITICAL);
										}																									
									}
									catch (Throwable t) 
									{
										Logger.log("Error in UPDATE DEAL_BALANCE_UPDATE() inner", "DealBalanceUpdateDaemon.java", "DealBalanceUpdateDaemon", t, Logger.CRITICAL, groupId);
										
									}	
								}
										
							}
							catch(Throwable t)
							{
								Logger.log("Error in DEAL_BALANCE_UPDATE()", "DealBalanceUpdateDaemon.java", "DealBalanceUpdateDaemon", t, Logger.CRITICAL, groupId);
								insertResult = -1;
							}
							finally
							{
								params       = null;
								paramTypes   = null;
								insQry       = null;
							}
						}
						else
						{
							Logger.log("No balance found : ", "DealBalanceUpdateDaemon.java","DealBalanceUpdateDaemon", null, Logger.INFO, groupId);
						}
					}
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in DEAL_BALANCE_UPDATE()  ", "DealBalanceUpdateDaemon.java","DealBalanceUpdateDaemon", t, Logger.CRITICAL, groupId);
				}
			}
			
			Logger.log("End Of Deamon  : "+txnData.size(), "DealBalanceUpdateDaemon.java","DealBalanceUpdateDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check Deal Balance Update Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "DealBalanceUpdateDaemon.java", "DealBalanceUpdateDaemon", null, Logger.INFO, groupId);
		}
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "FircosoftContinuityWrite.java", "FircosoftContinuityWrite", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "DealBalanceUpdateDaemon.java", "DealBalanceUpdateDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "DealBalanceUpdateDaemon.java","DealBalanceUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					DealBalanceUpdateDaemon dealBalDaemon = new DealBalanceUpdateDaemon();
					
					dealBalDaemon.callDealBalanceUpdateIntegration((String)grpArr[i]);
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "DealBalanceUpdateDaemon.java","DealBalanceUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}