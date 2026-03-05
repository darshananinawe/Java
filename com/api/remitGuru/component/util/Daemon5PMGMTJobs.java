package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;

import com.api.remitGuru.web.controller.EODController;

public class Daemon5PMGMTJobs {
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	StringBuffer logger = new StringBuffer("");
	
	public void processDaemon()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		Daemon5PMGMTJobs daemon5 = new Daemon5PMGMTJobs();
		
		daemon5.logger.append("\nSummary --> Start time : " + datetime);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
					
					if("IUK".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "1";
							
							Logger.log("TransactionONEDAYREMINDERDaemon call start for groupId : "+((String)grpArr[i]),"Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
							
							try 
							{
								TransactionONEDAYREMINDERDaemon mailerDeamon = new TransactionONEDAYREMINDERDaemon();
								mailerDeamon.callTxnMailer((String)grpArr[i]);
							}
							catch(Throwable t) 
							{
								Logger.log("Error while calling TransactionONEDAYREMINDERDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							
							Logger.log("TransactionONEDAYREMINDERDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
							
							daemon = "2";
							
							Logger.log("deactivateUserExchangeRateAlert call start for groupId : "+((String)grpArr[i]),"Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
							
							int res =  -1;
							try 
							{
								EODController eodDaemon = new EODController();
								res = eodDaemon.deactivateUserExchangeRateAlert((String)grpArr[i]);
							}
							catch(Throwable t) 
							{
								Logger.log("Error while calling deactivateUserExchangeRateAlert for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							
							Logger.log("deactivateUserExchangeRateAlert call ended for groupId : "+((String)grpArr[i]) + " res : " + res, "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
							
							daemon = "3";
							
							Logger.log("TransactionTWODAYREMINDERDaemon call start for groupId : "+((String)grpArr[i]),"Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
							
							try 
							{
								TransactionTWODAYREMINDERDaemon mailerDeamon = new TransactionTWODAYREMINDERDaemon();
								mailerDeamon.callTxnMailer((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling TransactionTWODAYREMINDERDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							
							Logger.log("TransactionTWODAYREMINDERDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
							
							daemon = "4";
							
							Logger.log("TransactionFIVEDAYREMINDERDaemon call start for groupId : "+((String)grpArr[i]),"Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
							
							try 
							{
								TransactionFIVEDAYREMINDERDaemon mailerDeamon = new TransactionFIVEDAYREMINDERDaemon();
								mailerDeamon.callTxnMailer((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling TransactionFIVEDAYREMINDERDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							   
							Logger.log("TransactionFIVEDAYREMINDERDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting Daemon5PMGMTJobs  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					Logger.log("GroupID : "+((String)grpArr[i])+"\n "+daemon5.logger.toString(), "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", null, Logger.INFO, (String)grpArr[i]);
					
					Logger.log("Daemon for groupId : "+((String)grpArr[i])+" stop at : " + datetime, "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", null, Logger.INFO, (String)grpArr[i]);
				}
			}
			else
			{
				Logger.log("No active groupId found", "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", t, Logger.CRITICAL);
		}
	}

}
