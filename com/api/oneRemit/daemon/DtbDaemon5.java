package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.DtbIFTChargeDaemon;
import com.api.remitGuru.component.util.DtbNTBCustomerWorldCheckDaemon;
import com.api.remitGuru.component.util.Logger;

public class DtbDaemon5 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		
		//Start daemon-DTB ONLY
		Logger.log("1:DtbIFTChargeDaemon Daemon15 started at " + (new Date()), "DtbDaemon5.java", "DtbDaemon5", null, Logger.INFO);

		try
		{
			DtbIFTChargeDaemon daemonStatus16 = new DtbIFTChargeDaemon();
			daemonStatus16.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DtbIFTChargeDaemon", "DtbDaemon5.java", "DtbDaemon5", t, Logger.CRITICAL);
		}
						
		Logger.log("1:DtbIFTChargeDaemon Daemon15 ended at " + (new Date()), "DtbDaemon5.java", "DtbDaemon5", null, Logger.INFO);
		
		Logger.log("1:DtbNTBCustomerWorldCheckDaemon Daemon15 started at " + (new Date()), "DtbDaemon5.java", "DtbDaemon5", null, Logger.INFO);

		try
		{
			DtbNTBCustomerWorldCheckDaemon daemonStatus17 = new DtbNTBCustomerWorldCheckDaemon();
			daemonStatus17.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DtbNTBCustomerWorldCheckDaemon", "DtbDaemon5.java", "DtbDaemon5", t, Logger.CRITICAL);
		}
						
		Logger.log("1:DtbNTBCustomerWorldCheckDaemon Daemon15 ended at " + (new Date()), "DtbDaemon5.java", "DtbDaemon5", null, Logger.INFO);
		
	}
}