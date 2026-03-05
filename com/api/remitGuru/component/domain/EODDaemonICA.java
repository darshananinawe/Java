package com.api.remitGuru.component.domain;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.CountryController;

public class EODDaemonICA {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	/**
	 *	Default no parameter constructor
	 */

	public EODDaemonICA(){

		repository = new SQLRepository();
	}
	
	public void proccessEOD() 
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		EODDaemon eodDaemon = new EODDaemon();
		
		eodDaemon.logger.append("\nSummary --> Start time : " + datetime);
		
		//Group group = new Group();
		//ArrayList groupList = group.getActiveGroupList(args[0]);
		//if(groupList != null && groupList.size() > 0)
		//{
			//for(int i=0; i<groupList.size(); i++)
			//{
				//String[] grpArr = (String[])groupList.get(i);

		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "EODDaemonICA.java", "EODDaemonICA", null, Logger.INFO,((String)grpArr[i]));
					
					try
					{
						if("ICA".equals((String)grpArr[i]))
						{
							daemon = "1";
							
							CountryController countryCntrl = new CountryController();
							
							String dateTimeWithZone  = countryCntrl.getCountrySqlDate((String)grpArr[i]); 
							String[] parts = dateTimeWithZone.split(" ");
					        String dbDateTimePart = parts[0] + " " + parts[1]; 
					        String zoneTime = parts[2];        

					        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
							Date dateTime  = dateFormat.parse(dbDateTimePart);
							
							Calendar calendar = Calendar.getInstance();
						    calendar.setTime(dateTime);
						    int hour = calendar.get(Calendar.HOUR_OF_DAY);
						    int minute = calendar.get(Calendar.MINUTE);
						    
							Logger.log("zoneTime :"+zoneTime+" hour :"+hour+" minute :"+minute, "EODDaemonICA.java", "EODDaemonICA", null, Logger.INFO, grpArr[i]);
							
						    if ("EDT".equalsIgnoreCase(zoneTime))
						    {
						        if (hour == 9 && minute >= 28 && minute <= 32)
						        {
						            eodDaemon.resetCustomerRiskLimits((String)grpArr[i]);
						            Logger.log("Reset done at 9:28-32 IST (EDT)", "EODDaemonICA.java", "EODDaemonICA", null, Logger.INFO, grpArr[i]);
						        }
						    }
						    else if ("EST".equalsIgnoreCase(zoneTime))
						    {
						        if (hour == 10 && minute >= 28 && minute <= 32) 
						        {
						            eodDaemon.resetCustomerRiskLimits((String)grpArr[i]);
						            Logger.log("Reset done at 10:28-32 IST (EST)", "EODDaemonICA.java", "EODDaemonICA", null, Logger.INFO, grpArr[i]);
						        }
						    }
						    else 
						    {
						    	Logger.log("Unsupported timezone abbreviation: " + zoneTime, "EODDaemonICA.java", "EODDaemonICA", null, Logger.WARNING, grpArr[i]);
						    }
						    
						}
 
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting EODDaemon Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemonICA.java", "EODDaemonICA", t, Logger.CRITICAL,(String)grpArr[i]);
					}
					
					eodDaemon.logger.append("\n\n\nEnd Time : " + datetime);
					
					Logger.log("GroupID : "+((String)grpArr[i])+"\n "+eodDaemon.logger.toString(), "EODDaemonICA.java", "EODDaemonICA", null, Logger.INFO,(String)grpArr[i]);
					
					Logger.log("Daemon for groupId : "+((String)grpArr[i])+" stop at : " + datetime, "EODDaemonICA.java", "EODDaemonICA", null, Logger.INFO,(String)grpArr[i]);
				}
			}
			else
			{
				Logger.log("No active groupId found", "EODDaemonICA.java", "EODDaemonICA", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "EODDaemonICA.java", "EODDaemonICA", t, Logger.CRITICAL);
		}
	}
	
	public int resetCustomerRiskLimits(String groupId)
	{
		int updateResult	= -1;			
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF RESET CUSTOMER RISK LIMITS********************************** ","EODDaemonICA.java", "EODDaemonICA", null, Logger.INFO,groupId);
		
		updQry.append(" UPDATE SenderTransactionDetails SET										");
		updQry.append("		dailyTxnNoLimit = 0,												");
		updQry.append("		txnAmtDailyLimit = 0,												");	
		updQry.append("		weeklyTxnNoLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(WEEKDAY,GETDATE()) = 2)								");  
		updQry.append("		THEN																");   
		updQry.append("			0																");   
		updQry.append("		ELSE																");   
		updQry.append("			weeklyTxnNoLimit												");   
		updQry.append("		END),																");
		updQry.append("		txnAmtWeeklyLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(WEEKDAY,GETDATE()) = 2)								");  
		updQry.append("		THEN																");   
		updQry.append("			0																");   
		updQry.append("		ELSE																");   
		updQry.append("			txnAmtWeeklyLimit												");   
		updQry.append("		END),																");	
		updQry.append("		monthlyTxnNoLimit =													");
		updQry.append("(CASE																	");  
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(DAY,GETDATE()) = 1)									"); 
		updQry.append("		THEN																");  
		updQry.append("			0																");  
		updQry.append("		ELSE																");  
		updQry.append("			monthlyTxnNoLimit												");  
		updQry.append("		END),																");
		updQry.append("		txnAmtMonthlyLimit =												");
		updQry.append("(CASE																	");  
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(DAY,GETDATE()) = 1)									"); 
		updQry.append("		THEN																");  
		updQry.append("			0																");  
		updQry.append("		ELSE																");  
		updQry.append("			txnAmtMonthlyLimit												");  
		updQry.append("		END),																");
		updQry.append("		quarterlyTxnNoLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN(																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0104) 	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0107)	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0110)	");	
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0101))");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			quarterlyTxnNoLimit												"); 
		updQry.append("		END),																");
		updQry.append("		txnAmtQuarterlyLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN(																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0104) 	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0107)	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0110)	");	
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0101))");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			txnAmtQuarterlyLimit											"); 
		updQry.append("		END),																");
		updQry.append("		halfyearlyTxnNoLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			((REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0110' ELSE '0107' END from GroupServices  where groupId = ?))	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0104' ELSE '0101' END from GroupServices  where groupId = ?))) "); 
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			halfyearlyTxnNoLimit											"); 
		updQry.append("		END),																");
		updQry.append("		txnAmtHalfyearlyLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			((REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0110' ELSE '0107' END from GroupServices  where groupId = ?))	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0104' ELSE '0101' END from GroupServices  where groupId = ?)))	"); 
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			txnAmtHalfyearlyLimit											"); 
		updQry.append("		END),																");
		updQry.append("		annualTxnNoLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0104' ELSE '0101' END from GroupServices  where groupId = ?))		");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			annualTxnNoLimit												"); 
		updQry.append("		END),																");

		updQry.append("		txnAmtAnnualLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = (SELECT CASE WHEN limitResetFY = 'Y' THEN '0104' ELSE '0101' END from GroupServices  where groupId = ?))		");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			txnAmtAnnualLimit												"); 
		updQry.append("		END)																");

		updQry.append("	WHERE																	");
		updQry.append("		groupId = ?															");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try		
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in resetCustomerRiskLimits", "EODDaemonICA.java", "EODDaemonICA", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	:: " + updateResult, "EODDaemonICA.java", "EODDaemonICA", null, Logger.INFO,groupId);

		Logger.log("Time taken by resetCustomerRiskLimits	::"+ (System.currentTimeMillis() - startTime)+" ms","EODDaemonICA.java", "EODDaemonICA", null, Logger.INFO,groupId);

		Logger.log("**********************************END OF RESET CUSTOMER RISK LIMITS********************************** ","EODDaemonICA.java", "EODDaemonICA", null, Logger.INFO,groupId);

		logger.append("\n\nDaemon : RESET CUSTOMER RISK LIMITS\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;

	}
}
