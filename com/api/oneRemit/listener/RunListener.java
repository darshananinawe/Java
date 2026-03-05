package com.api.oneRemit.listener;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import com.api.remitGuru.component.util.Logger;

@WebListener("ServletContextLostener for registering all MQ consumers")
public class RunListener implements ServletContextListener {

	@Override
	public void contextDestroyed(ServletContextEvent arg0) {
		// TODO Auto-generated method stub

	}

	@Override
	public void contextInitialized(ServletContextEvent arg0) {

		System.out.println("RunListener invoked");
		Logger.log("RunListener invoked", "RunListener.java", "RunListener", null, Logger.INFO);

		new Thread(() -> {
			MQFircoListener firco = new MQFircoListener(1); //Initial 
			MQMontranListener montran = new MQMontranListener(1);
			
			firco.init();
			montran.init();
			
			
			int fircoCounter = 1;
			int montranCounter = 1;

			while (true) {
				try {

					Thread.sleep(30 * 60000); // minute to milisecond

					boolean isFircoHealty = firco.isHealthy();

					if (!isFircoHealty) {
						fircoCounter +=1;
						firco.closeAllConnections();
						firco = null;
						firco = new MQFircoListener(fircoCounter);
						firco.init();
					}
					
					boolean isMontranHealthy = montran.isHealthy();

					if (!isMontranHealthy) {
						montranCounter +=1;
						montran.closeAllConnections();
						montran = null;
						montran = new MQMontranListener(montranCounter);
						montran.init();
					}
					
				} catch (Exception e) {
					Logger.log("Exception in Thread.sleep()", "RunListener.java", "RunListener", e, Logger.CRITICAL);
				}

			}
		}).start();

	}

}
