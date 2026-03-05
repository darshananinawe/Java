package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.AutoDisbFileDowloadDaemon;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

public class AutoDisbFileDowloadDaemonJob implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
	
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		Logger.log("1:AutoDisbFileDowloadDaemonJob Daemon started at " + (new Date()), "AutoDisbFileDowloadDaemonJob.java", "AutoDisbFileDowloadDaemonJob", null, Logger.INFO);

		String daemon="";
		
		//Start daemon
		try
		{
			
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at for groupId : "+((String)grpArr[i]), "AutoDisbFileDowloadDaemonJob.java", "AutoDisbFileDowloadDaemonJob", null, Logger.INFO, ((String)grpArr[i]));
					
					if("ALN".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "1";
							
							AutoDisbFileDowloadDaemon autoDisbFileDowloadDaemon = new AutoDisbFileDowloadDaemon();
							autoDisbFileDowloadDaemon.autoDisbFileDaemon(((String)grpArr[i]),"","","","","-7");
							
							Logger.log("AutoDisbFileDowloadDaemonJob for groupId : "+((String)grpArr[i]), "AutoDisbFileDowloadDaemonJob.java", "AutoDisbFileDowloadDaemonJob", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting AutoDisbFileDowloadDaemonJob.java Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "AutoDisbFileDowloadDaemonJob.java", "AutoDisbFileDowloadDaemonJob", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
				}
			}
		
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling AutoDisbFileDowloadDaemonJob", "AutoDisbFileDowloadDaemonJob.java", "AutoDisbFileDowloadDaemonJob", t, Logger.CRITICAL);
		}
		
		Logger.log("1:AutoDisbFileDowloadDaemonJob.java ended at " + (new Date()), "AutoDisbFileDowloadDaemonJob.java", "AutoDisbFileDowloadDaemonJob", null, Logger.INFO);
	}
}
