package com.api.remitGuru.component.domain;

import java.text.SimpleDateFormat;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.NEFTLimitDailyMISDaemon;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class EODDaemonIST {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	/**
	 *	Default no parameter constructor
	 */

	public EODDaemonIST(){

		repository = new SQLRepository();
	}
	
	public void proccessEOD() 
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		EODDaemonIST EODDaemonIST = new EODDaemonIST();
		
		EODDaemonIST.logger.append("\nSummary --> Start time : " + datetime);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "EODDaemonIST.java", "EODDaemonIST", null, Logger.INFO,((String)grpArr[i]));
					
					try
					{
						daemon = "1";
						
						NEFTLimitDailyMISDaemon NEFTDaemon = new NEFTLimitDailyMISDaemon();
						
						NEFTDaemon.callDaemon((String)grpArr[i]);
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting EODDaemonIST Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemonIST.java", "EODDaemonIST", t, Logger.CRITICAL,(String)grpArr[i]);
					}
					
					EODDaemonIST.logger.append("\n\n\nEnd Time : " + datetime);
					
					Logger.log("GroupID : "+((String)grpArr[i])+"\n "+EODDaemonIST.logger.toString(), "EODDaemonIST.java", "EODDaemonIST", null, Logger.INFO,(String)grpArr[i]);
					
					Logger.log("Daemon for groupId : "+((String)grpArr[i])+" stop at : " + datetime, "EODDaemonIST.java", "EODDaemonIST", null, Logger.INFO,(String)grpArr[i]);
				}
			}
			else
			{
				Logger.log("No active groupId found", "EODDaemonIST.java", "EODDaemonIST", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "EODDaemonIST.java", "EODDaemonIST", t, Logger.CRITICAL);
		}
	}
}
