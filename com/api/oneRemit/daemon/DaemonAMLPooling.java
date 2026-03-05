package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.KCBAMLPoolingDeamon;
import com.api.remitGuru.component.util.Logger;

public class DaemonAMLPooling implements Job {
	
	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:DaemonAMLPooling Daemon started at " + (new Date()), "DaemonAMLPooling.java", "DaemonAMLPooling", null, Logger.INFO);

		//Start daemon
		try
		{
			KCBAMLPoolingDeamon kcbAMLPoolingDeamon = new KCBAMLPoolingDeamon();
			kcbAMLPoolingDeamon.processAMLPooling();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DaemonAMLPooling", "DaemonAMLPooling.java", "DaemonAMLPooling", t, Logger.CRITICAL);
		}
		
		Logger.log("1:DaemonAMLPooling ended at " + (new Date()), "DaemonAMLPooling.java", "DaemonAMLPooling", null, Logger.INFO);
		
	}

}
