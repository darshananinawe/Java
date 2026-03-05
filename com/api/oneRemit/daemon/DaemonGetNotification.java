package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.GMTGetNotifications;

public class DaemonGetNotification implements Job {
	
	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:DaemonGetNotification Daemon started at " + (new Date()), "DaemonGetNotification.java", "DaemonGetNotification", null, Logger.INFO);

		//Start daemon
		try
		{
			GMTGetNotifications gmtGetNotifications = new GMTGetNotifications();
			gmtGetNotifications.processGmtNotifications();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DaemonGetNotification", "DaemonGetNotification.java", "DaemonGetNotification", t, Logger.CRITICAL);
		}
		
		Logger.log("1:DaemonGetNotification ended at " + (new Date()), "DaemonGetNotification.java", "DaemonGetNotification", null, Logger.INFO);
		
	}

}
