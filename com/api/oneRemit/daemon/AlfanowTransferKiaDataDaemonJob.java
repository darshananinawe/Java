package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.AlfanowTransferKiaDataDaemon;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

public class AlfanowTransferKiaDataDaemonJob implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		String daemon="";
		
		//Start daemon
		if(!activeGroupIds.equals(""))
		{
			String [] grpArr = activeGroupIds.split(",");
			for(int i=1 ; i < grpArr.length; i++)
			{
				if("ALN".equals(((String)grpArr[i])))
				{
					try
					{
						daemon = "1";
										
						AlfanowTransferKiaDataDaemon alfanowTransferKiaDataDaemon = new AlfanowTransferKiaDataDaemon();
						alfanowTransferKiaDataDaemon.AlfanowTransferKiaDaemon((String)grpArr[i]);
										
						Logger.log("AlfanowTransferKiaDataDaemonJob groupId : "+(String)grpArr[i], "AlfanowTransferKiaDataDaemonJob.java", "AlfanowTransferKiaDataDaemonJob", null, Logger.INFO, (String)grpArr[i]);
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting AlfanowTransferKiaDataDaemonJob Daemon for groupId :"+(String)grpArr[i]+" at Daemon : " + daemon, "AlfanowTransferKiaDataDaemonJob.java", "AlfanowTransferKiaDataDaemonJob", t, Logger.CRITICAL, (String)grpArr[i]);
					}
				}						
			}
		}
		
		Logger.log("1:AlfanowTransferKiaDataDaemonJob ended at " + (new Date()), "AlfanowTransferKiaDataDaemonJob.java", "AlfanowTransferKiaDataDaemonJob", null, Logger.INFO);
	}
	
}
