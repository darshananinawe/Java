package com.api.oneRemit.daemon;

import java.util.Date;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransactionStatusWebhookDaemon;




public class TransactionStatusWebhookDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Webhook Daemon started at " + (new Date()), "TransactionStatusWebhookDaemon15.java", "WebhookDaemon15", null, Logger.INFO);

		try
		{
			TransactionStatusWebhookDaemon daemonRate08 = new TransactionStatusWebhookDaemon();
			daemonRate08.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "TransactionStatusWebhookDaemon15.java", "WebhookDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Webhook ended at " + (new Date()), "TransactionStatusWebhookDaemon15.java", "WebhookDaemon15", null, Logger.INFO);
		
	}
}
