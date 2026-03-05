package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Logger;

public class OneRemitDeamonsJob implements Job 
{

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException 
	{
		Logger.log("1:OneRemitDeamonsJob started at " + (new Date()), "OneRemitDeamonsJob.java", "OneRemitDeamonsJob", null, Logger.INFO);
		
		
		Logger.log("1:OneRemitDeamonsJob ended at " + (new Date()), "OneRemitDeamonsJob.java", "OneRemitDeamonsJob", null, Logger.INFO);
	}
	
}
