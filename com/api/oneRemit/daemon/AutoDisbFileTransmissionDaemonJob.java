package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

public class AutoDisbFileTransmissionDaemonJob implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
	
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		Logger.log("1:AutoDisbFileTransmissionDaemonJob Daemon started at " + (new Date()), "AutoDisbFileTransmissionDaemonJob.java", "AutoDisbFileTransmissionDaemonJob", null, Logger.INFO);

		String daemon="";
		
		//Start daemon
		try
		{
			
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at for groupId : "+((String)grpArr[i]), "AutoDisbFileTransmissionDaemonJob.java", "AutoDisbFileTransmissionDaemonJob", null, Logger.INFO, ((String)grpArr[i]));
					
					if("ALN".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "1";
							
							AutoDisbFileTransmissionDaemon autoDisbFileDowloadDaemon = new AutoDisbFileTransmissionDaemon();
							autoDisbFileDowloadDaemon.autoDisbTranmissionDaemon(((String)grpArr[i]));
							
							Logger.log("AutoDisbFileTransmissionDaemonJob for groupId : "+((String)grpArr[i]), "AutoDisbFileTransmissionDaemonJob.java", "AutoDisbFileTransmissionDaemonJob", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting AutoDisbFileTransmissionDaemonJob.java Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "AutoDisbFileTransmissionDaemonJob.java", "AutoDisbFileTransmissionDaemonJob", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
				}
			}
		
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling AutoDisbFileTransmissionDaemonJob", "AutoDisbFileTransmissionDaemonJob.java", "AutoDisbFileTransmissionDaemonJob", t, Logger.CRITICAL);
		}
		
		Logger.log("1:AutoDisbFileTransmissionDaemonJob.java ended at " + (new Date()), "AutoDisbFileTransmissionDaemonJob.java", "AutoDisbFileTransmissionDaemonJob", null, Logger.INFO);
	}
}
