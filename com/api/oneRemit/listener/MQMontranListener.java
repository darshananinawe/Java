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

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Integrations;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.ibm.jms.JMSBytesMessage;
import com.ibm.msg.client.jms.JmsConnectionFactory;
import com.ibm.msg.client.jms.JmsFactoryFactory;

public class MQMontranListener implements MessageListener, ExceptionListener {
	
	private String HOST = null; 
	private String PORT = null; 
	private String CHANNEL = null;
	private String QMGR = null; 
	private String APP_USER = null;
	private String APP_PASSWORD = null; 
	private String QUEUE_NAME = null;
	private boolean isHealthy = true;
	private int initializations = 0;

	public MQMontranListener(int initializations) {
		 this.HOST = EnvProperties.getPropertyValue("MQ_MONTRAN_HOST");
		 this.PORT = EnvProperties.getPropertyValue("MQ_MONTRAN_PORT");
		 this.CHANNEL = EnvProperties.getPropertyValue("MQ_MONTRAN_CHANNEL");
		 this.QMGR = EnvProperties.getPropertyValue("MQ_MONTRAN_QMGR");
		 this.QUEUE_NAME = EnvProperties.getPropertyValue("MQ_MONTRAN_QUEUE_NAME");
		 this.APP_USER = EnvProperties.getPropertyValue("MQ_MONTRAN_USER") == null ? "" : EnvProperties.getPropertyValue("MQ_MONTRAN_USER");
		 this.APP_PASSWORD = EnvProperties.getPropertyValue("MQ_MONTRAN_PASSWORD") == null ? "" : EnvProperties.getPropertyValue("MQ_MONTRAN_PASSWORD"); 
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
						, "MQMontranListener.java", "MQMontranListener", null, Logger.CONF);
	
				JmsFactoryFactory ff = JmsFactoryFactory.getInstance(WMQ_PROVIDER);
				JmsConnectionFactory cf = ff.createConnectionFactory();
	
				// Set the properties
				cf.setStringProperty(WMQ_HOST_NAME, HOST);
				cf.setIntProperty(WMQ_PORT, Integer.parseInt(PORT));
				cf.setStringProperty(WMQ_CHANNEL, CHANNEL);
				cf.setIntProperty(WMQ_CONNECTION_MODE, WMQ_CM_CLIENT);
				cf.setStringProperty(WMQ_QUEUE_MANAGER, QMGR);
				cf.setStringProperty(WMQ_APPLICATIONNAME, "Java client for Montran MQ");
				cf.setBooleanProperty(USER_AUTHENTICATION_MQCSP, false);
				cf.setStringProperty(USERID, APP_USER);
				cf.setStringProperty(PASSWORD, APP_PASSWORD);
				// cf.setStringProperty(WMQConstants.WMQ_SSL_CIPHER_SUITE, "*TLS12");
				
				Logger.log("After setting all Props ..","MQMontranListener11111.java","MQMontranListener",null, Logger.INFO);
				// Create JMS objects
				context = cf.createContext();
				context.setExceptionListener(this);
				
				destination = context.createQueue("queue:///" + QUEUE_NAME);
	
				consumer = context.createConsumer(destination); // autoclosable
				
				Logger.log("Registering Receiver...","MQMontranListener11111.java","MQMontranListener",null, Logger.INFO);
				consumer.setMessageListener(this);
				
			
				Logger.log("Connected to MQ  update111111111111111 ","MQMontranListener11111.java","MQMontranListener",null, Logger.INFO);
				this.isHealthy = true;
	
			} catch (Exception e) {
				Logger.log("Error connecting to  MQ (OnStartup) . Initializations " + this.initializations,
						"MQMontranListener.java", "MQMontranListener", e, Logger.CRITICAL);
				this.isHealthy = false;
			}
		}
	}


	@Override
	public void onMessage(Message message) {
		try {
			String msg = null;

			Logger.log("Received message "+ message,"MQMontranListener.java","MQMontranListener",null, Logger.INFO);
			
			
			Logger.log("  JMS Class : "+message.getClass(),"MQMontranListener.java","MQMontranListener",null, Logger.INFO);
			
			if(message instanceof TextMessage) {
				Logger.log("  inside TextMessage","MQMontranListener.java","MQMontranListener",null, Logger.INFO);

				msg = ((TextMessage) message).getText();
			}
			else if(message instanceof JMSBytesMessage) {
				Logger.log("  inside JMSBytesMessage","MQMontranListener.java","MQMontranListener",null, Logger.INFO);

				msg = ((JMSBytesMessage) message).getBody(String.class);
			}
			else if(message instanceof BytesMessage) {
				Logger.log("  inside BytesMessage","MQMontranListener.java","MQMontranListener",null, Logger.INFO);
				
				
				BytesMessage byteMessage = (BytesMessage) message;
				int length = new Long(byteMessage.getBodyLength()).intValue();
				byte[] textBytes = new byte[length];
				
				byteMessage.readBytes(textBytes,length);
				
				msg = new String(textBytes);
			}
			
			Logger.log("\n\n\n Message\n"+msg,"MQMontranListener.java","MQMontranListener",null, Logger.INFO);
			
			String groupId = "", msgTemp = "";
			try
			{
				if (msg !=null && !msg.isEmpty()) 
				{
					msgTemp = msg.substring(1, msg.length() - 1);
				}
				
				String[] msgArr = msgTemp.split("\\|");
				String uniqueRefNo = msgArr[1];
				
				Logger.log("msgArr : "+msgArr+" uniqueRefNo : "+uniqueRefNo,"MQMontranListener.java","MQMontranListener",null, Logger.INFO);

				/*groupId  = uniqueRefNo.substring(0,2);
				
				if("CA".equals(groupId))
					groupId = "ICA";
				else if("UK".equals(groupId))
					groupId = "IUK";
				*/
				//String geoNo  = uniqueRefNo.substring(8,9);
				
				String geoNo="";

				if (uniqueRefNo.length() == 16) 
				{
					 geoNo = uniqueRefNo.substring(8, 10);
					
					if("12".equals(geoNo))
						groupId = "ICA";
					else if("11".equals(geoNo))
						groupId = "IUK";
					else if("3".equals(geoNo))
						groupId = "IUS";
				} 
				else 
				{
					 geoNo = uniqueRefNo.substring(15, 16); 

					if("2".equals(geoNo))
						groupId = "ICA";
					else if("1".equals(geoNo))
						groupId = "IUK";
					else if("3".equals(geoNo))
						groupId = "IUS";
				}

				Logger.log("geoNo : "+geoNo,"MQMontranListener.java","MQMontranListener",null, Logger.INFO);

			}
			catch(Throwable t)
			{
				Logger.log("Error in spliting for msg " + msg, "MQMontranListener.java", "MQMontranListener", t, Logger.CRITICAL);
			}
			
			Logger.log("groupId : "+groupId,"MQMontranListener.java","MQMontranListener",null, Logger.INFO);
			
			String wName = EnvProperties.getValue("WEB_NAME");
			String gId = groupId;
			CurrentThreadRequest.set(attributes -> {
				attributes.put(RequestAttributeTypes.GROUPID, gId)
				.put(RequestAttributeTypes.WEBNAME,wName);
			});
				
			Integrations intg = new Integrations();

			boolean res = false;
			try
			{
				res = intg.processNEFTIntegrationResponse(msg, groupId);
				
				Logger.log("stpResult " + res, "MQMontranListener.java", "MQMontranListener", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in processNEFTIntegrationResponse for msg " + msg, "MQMontranListener.java", "MQMontranListener", t, Logger.CRITICAL);
			}
			
		} catch (JMSException e) {
			Logger.log("error in MQMontranListener onMessage ","MQMontranListener.java","MQMontranListener",e, Logger.CRITICAL);
		}
	}


	@Override
	public void onException(JMSException e) {
		Logger.log("Error connecting to  MQ (onException). Initializations " + this.initializations,
				"MQMontranListener.java", "MQMontranListener", null, Logger.INFO);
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
			Logger.log("error in set null queue >>", "MQMontranListener.java", "MQMontranListener", e, Logger.CRITICAL);
		}

		try {
			if (context != null) {
				destination = null;
				context.close();
			}
		} catch (Exception e) {
			Logger.log("error in set null queue >>", "MQMontranListener.java", "MQMontranListener", e, Logger.CRITICAL);
		}
	}

}