package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.FercosoftUtil;
import com.api.remitGuru.component.util.Logger;


//not in use
public class FircosoftDeamon implements Job {

	public void execute(JobExecutionContext arg0) throws JobExecutionException
	{
		String groupId = "ICA";
		int mins = -30;
		Logger.log("1:FercosoftDeamon started at " + (new Date()), "FercosoftDeamon.java", "FercosoftDeamon", null, Logger.INFO, groupId);
		
		try
		{
			FercosoftUtil ferUtil = new FercosoftUtil();
			ferUtil.submitTxnToFercosft(groupId, mins);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling submitTxnToFercosft", "FercosoftDeamon.java", "FercosoftDeamon", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("1:FercosoftDeamon ended at " + (new Date()), "FercosoftDeamon.java", "FercosoftDeamon", null, Logger.INFO, groupId);
	}
}
