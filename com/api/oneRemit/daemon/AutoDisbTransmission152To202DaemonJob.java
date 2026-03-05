package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.AutoDisbTransmission152To202Daemon;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

public class AutoDisbTransmission152To202DaemonJob implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
	
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		Logger.log("1:AutoDisbTransmission152To202DaemonJob Daemon started at " + (new Date()), "AutoDisbTransmission152To202DaemonJob.java", "AutoDisbTransmission152To202DaemonJob", null, Logger.INFO);

		String daemon="";
		
		//Start daemon
		try
		{
			
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at for groupId : "+((String)grpArr[i]), "AutoDisbTransmission152To202DaemonJob.java", "AutoDisbTransmission152To202DaemonJob", null, Logger.INFO, ((String)grpArr[i]));
					
					if("ALN".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "1";
							
							AutoDisbTransmission152To202Daemon autoDisbFileDowloadDaemon = new AutoDisbTransmission152To202Daemon();
							autoDisbFileDowloadDaemon.autoDisbTranmissionDaemon(((String)grpArr[i]));
							
							Logger.log("AutoDisbTransmission152To202DaemonJob for groupId : "+((String)grpArr[i]), "AutoDisbTransmission152To202DaemonJob.java", "AutoDisbTransmission152To202DaemonJob", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting AutoDisbTransmission152To202DaemonJob.java Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "AutoDisbTransmission152To202DaemonJob.java", "AutoDisbTransmission152To202DaemonJob", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
				}
			}
		
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling AutoDisbTransmission152To202DaemonJob", "AutoDisbTransmission152To202DaemonJob.java", "AutoDisbTransmission152To202DaemonJob", t, Logger.CRITICAL);
		}
		
		Logger.log("1:AutoDisbTransmission152To202DaemonJob.java ended at " + (new Date()), "AutoDisbTransmission152To202DaemonJob.java", "AutoDisbTransmission152To202DaemonJob", null, Logger.INFO);
	}
}
