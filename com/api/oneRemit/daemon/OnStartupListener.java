package com.api.oneRemit.daemon;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.MailPool;
import com.api.remitGuru.component.util.SMSPool;

@WebListener("ServletContextListener for on-startup services")
public class OnStartupListener implements ServletContextListener{

	@Override
	public void contextInitialized(ServletContextEvent sce) {
	
		
		new MailPoolThread().start();
		new SMSPoolThread().start();
	}
	
	
	class MailPoolThread extends Thread{

		@Override
		public void run() {
			MailPool mailPool = new MailPool();
			Logger.log("Activating MailPool","OnStartupListener.java","OnStartupListener",null,Logger.INFO);
			mailPool.run();
		}
		
	}
	
	class SMSPoolThread extends Thread {
		@Override
		public void run() {
			SMSPool smsPool = new SMSPool();
			Logger.log("Activating SMSPool","OnStartupListener.java","OnStartupListener",null,Logger.INFO);
			smsPool.run();			
		}
	}

	@Override
	public void contextDestroyed(ServletContextEvent arg0) {
		// TODO Auto-generated method stub
		
	}
}
