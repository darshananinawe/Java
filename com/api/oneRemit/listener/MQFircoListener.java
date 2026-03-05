package com.api.oneRemit.listener;

import static com.ibm.msg.client.jms.JmsConstants.PASSWORD;
import static com.ibm.msg.client.jms.JmsConstants.USERID;
import static com.ibm.msg.client.jms.JmsConstants.USER_AUTHENTICATION_MQCSP;
import static com.ibm.msg.client.jms.JmsConstants.WMQ_PROVIDER;
import static com.ibm.msg.client.wmq.common.CommonConstants.WMQ_APPLICATIONNAME;
import static com.ibm.msg.client.wmq.common.CommonConstants.WMQ_CHANNEL;
import static com.ibm.msg.client.wmq.common.CommonConstants.WMQ_CM_CLIENT;
import static com.ibm.msg.client.wmq.common.CommonConstants.WMQ_CONNECTION_MODE;
import static com.ibm.msg.client.wmq.common.CommonConstants.WMQ_HOST_NAME;
import static com.ibm.msg.client.wmq.common.CommonConstants.WMQ_PORT;
import static com.ibm.msg.client.wmq.common.CommonConstants.WMQ_QUEUE_MANAGER;

import javax.annotation.PostConstruct;
import javax.jms.BytesMessage;
import javax.jms.Destination;
import javax.jms.ExceptionListener;
import javax.jms.JMSConsumer;
import javax.jms.JMSContext;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;
import javax.jms.TextMessage;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RiskProcessing;
import com.api.remitGuru.component.util.RiskProcessingFircoIndia;
import com.ibm.jms.JMSBytesMessage;
import com.ibm.msg.client.jms.JmsConnectionFactory;
import com.ibm.msg.client.jms.JmsFactoryFactory;

public class MQFircoListener implements MessageListener, ExceptionListener {
	
	private String HOST = null; 
	private String PORT = null; 
	private String CHANNEL = null;
	private String QMGR = null; 
	private String APP_USER = null;
	private String APP_PASSWORD = null; 
	private String QUEUE_NAME = null;
	private boolean isHealthy = true;
	private int initializations = 0;

	public MQFircoListener(int initializations) {
		 this.HOST = EnvProperties.getPropertyValue("MQ_FIRCO_HOST");
		 this.PORT = EnvProperties.getPropertyValue("MQ_FIRCO_PORT");
		 this.CHANNEL = EnvProperties.getPropertyValue("MQ_FIRCO_CHANNEL");
		 this.QMGR = EnvProperties.getPropertyValue("MQ_FIRCO_QMGR");
		 this.QUEUE_NAME = EnvProperties.getPropertyValue("MQ_FIRCO_QUEUE_NAME");
		 this.APP_USER = EnvProperties.getPropertyValue("MQ_FIRCO_USER") == null ? "" : EnvProperties.getPropertyValue("MQ_FIRCO_USER");
		 this.APP_PASSWORD = EnvProperties.getPropertyValue("MQ_FIRCO_PASSWORD") == null ? "" : EnvProperties.getPropertyValue("MQ_FIRCO_PASSWORD"); 
		 this.initializations = initializations;
	}

	JMSContext context = null;
	Destination destination = null;
	JMSConsumer consumer = null;
	
	@PostConstruct
	public void init() {

		if(null != HOST && !"".equals(HOST))
		{
			try {
				
				Logger.log("Connection props : Host:"+ HOST +":"
						+" PORT:"+ PORT +":"
						+" CHANNEL:"+ CHANNEL+":"
						+" USER:"+ APP_USER+":"
						+" QMGR:"+QMGR+":"
						+" QUEUE_NAME:"+QUEUE_NAME
						+ " Initializations : " + this.initializations
						, "MQFircoListener.java", "MQFircoListener", null, Logger.CONF);
	
				JmsFactoryFactory ff = JmsFactoryFactory.getInstance(WMQ_PROVIDER);
				JmsConnectionFactory cf = ff.createConnectionFactory();
	
				// Set the properties
				cf.setStringProperty(WMQ_HOST_NAME, HOST);
				cf.setIntProperty(WMQ_PORT, Integer.parseInt(PORT));
				cf.setStringProperty(WMQ_CHANNEL, CHANNEL);
				cf.setIntProperty(WMQ_CONNECTION_MODE, WMQ_CM_CLIENT);
				cf.setStringProperty(WMQ_QUEUE_MANAGER, QMGR);
				cf.setStringProperty(WMQ_APPLICATIONNAME, "Java client for Firco MQ");
				cf.setBooleanProperty(USER_AUTHENTICATION_MQCSP, true);
				if(null != APP_USER && ! "".equals(APP_USER)) {				
					cf.setStringProperty(USERID, APP_USER);
				}
				if(null != APP_PASSWORD && !"".equals(APP_PASSWORD)) {				
					cf.setStringProperty(PASSWORD, APP_PASSWORD);
				}
				// cf.setStringProperty(WMQConstants.WMQ_SSL_CIPHER_SUITE, "*TLS12");
				Logger.log("After setting all Props ..","MQFircoListener.java","MQFircoListener",null, Logger.INFO);
				// Create JMS objects
				context = cf.createContext();
				destination = context.createQueue("queue:///" + QUEUE_NAME);
				context.setExceptionListener(this);
				
				consumer = context.createConsumer(destination); // autoclosable
				
				Logger.log("Registering Receiver...","MQFircoListener.java","MQFircoListener",null, Logger.INFO);
				consumer.setMessageListener(this);
			
				Logger.log("Connected to MQ  update111111111111111 ","MQFircoListener.java","MQFircoListener",null, Logger.INFO);
				this.isHealthy = true;
			} catch (Exception e) {
				Logger.log("Error connecting to  MQ (OnStartup) . Initializations " + this.initializations,
						"MQFircoListener.java", "MQFircoListener", null, Logger.INFO);
				this.isHealthy = false;
			}
		}
	}


	@Override
	public void onMessage(Message message) {
		try {
			String msg = null;

			Logger.log("Received message "+ message,"MQFircoListener.java","MQFircoListener",null, Logger.INFO);
			
			
			Logger.log("  JMS Class : "+message.getClass(),"MQFircoListener.java","MQFircoListener",null, Logger.INFO);
			
			if(message instanceof TextMessage) {
				Logger.log("  inside TextMessage","MQFircoListener.java","MQFircoListener",null, Logger.INFO);

				msg = ((TextMessage) message).getText();
			}
			else if(message instanceof JMSBytesMessage) {
				Logger.log("  inside JMSBytesMessage","MQFircoListener.java","MQFircoListener",null, Logger.INFO);

				msg = ((JMSBytesMessage) message).getBody(String.class);
			}
			else if(message instanceof BytesMessage) {
				Logger.log("  inside BytesMessage","MQFircoListener.java","MQFircoListener",null, Logger.INFO);
				
				
				BytesMessage byteMessage = (BytesMessage) message;
				int length = new Long(byteMessage.getBodyLength()).intValue();
				byte[] textBytes = new byte[length];
				
				byteMessage.readBytes(textBytes,length);
				
				msg = new String(textBytes);
			}
			
			Logger.log("\n\n\n Message\n"+msg,"MQFircoListener.java","MQFircoListener",null, Logger.INFO);
			
			String[] tokens = msg.toUpperCase().split("[ ~]+"); // split by space or tilde
			boolean hasCA = false, hasIN = false, hasICA = false, hasIUK = false;

			// Match tokens exactly
			for (String token : tokens) {
				switch (token) {
				case "CA":
					hasCA = true;
					break;
				case "IN":
					hasIN = true;
					break;
				case "ICA":
					hasICA = true;
					break;
				case "IUK":
					hasIUK = true;
					break;
				}
			}

			String stpResult = "";
			RiskProcessing rp = new RiskProcessing();
			RiskProcessingFircoIndia rpIN = new RiskProcessingFircoIndia();

			Logger.log("started thread of THREAD_SLEEP_BEFORE_UPDATE_TIME", "MQFircoListener.java", "RiskProcessing", null, Logger.INFO);
			
			try 
			{
				int threadSleepTime = Integer.parseInt(EnvProperties.getPropertyValue("THREAD_SLEEP_BEFORE_UPDATE_TIME") == null ? "500" : EnvProperties.getPropertyValue("THREAD_SLEEP_BEFORE_UPDATE_TIME"));
				
				Logger.log("inside block of thread of THREAD_SLEEP_BEFORE_UPDATE_TIME :"+threadSleepTime, "MQFircoListener.java", "RiskProcessing", null, Logger.INFO);
				
				Thread.sleep(threadSleepTime);
			} 
			catch(Throwable t) 
			{
				Logger.log("Error in thread sleep",  "MQFircoListener.java", "MQFircoListener", t, Logger.CRITICAL);
			}
			
			Logger.log("ended thread of THREAD_SLEEP_BEFORE_UPDATE_TIME", "MQFircoListener.java", "RiskProcessing", null, Logger.INFO);
			
			try 
			{
				if (hasIN) 
				{
					stpResult = rpIN.transactionRiskProcess("", "", msg);
				} 
				else
				{
					stpResult = rp.transactionRiskProcess("", "", msg);
				}
				Logger.log("stpResult " + stpResult +"hasIN:" +hasIN +"hasCA:"+hasCA +"hasICA:"+hasICA +"hasIUK:"+hasIUK, "MQFircoListener.java", "RiskProcessing", null, Logger.INFO);
				
			}
			catch(Throwable t)
			{
				stpResult = "Error in calling STP process";
				Logger.log("Error in transactionRiskProcess for msg " + msg, "MQFircoListener.java", "MQFircoListener", t, Logger.CRITICAL);
			}
			
		} catch (JMSException e) {
			Logger.log("error in MQFircoListener onMessage ","MQFircoListener.java","MQFircoListener",e, Logger.CRITICAL);
		}
	}

	@Override
	public void onException(JMSException e) {
		Logger.log("Error connecting to  MQ (onException). Initializations " + this.initializations,
				"MQFircoListener.java", "MQFircoListener", null, Logger.INFO);
		this.isHealthy = false;
	}

	public boolean isHealthy() {
		return this.isHealthy;
	}

	public void closeAllConnections() {
		
		try {
			if (consumer != null) {
				consumer.close();
			}
		} catch (Exception e) {
			Logger.log("error in set null queue >>", "MQFircoListener.java", "MQFircoListener", e, Logger.CRITICAL);
		}

		try {
			if (context != null) {
				destination = null;
				context.close();
			}
		} catch (Exception e) {
			Logger.log("error in set null queue >>", "MQFircoListener.java", "MQFircoListener", e, Logger.CRITICAL);
		}
	}
}
