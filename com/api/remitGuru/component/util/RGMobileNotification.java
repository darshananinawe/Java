package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class RGMobileNotification {
		
	/**
	 *	Default no parameter constructor
	 */
	
	SQLRepository repository;

	public RGMobileNotification(){
		
		RGUtil rgutil = new RGUtil();
		repository = (SQLRepository)(rgutil.getRepositoryObject());
	}

	/*To address..*/
	public String to = null;

	/*Body of notification.*/
	public String body = null;

	/*eventId ..*/
	public String eventId = null;
	
	/*eventName ..*/
	public String eventName = null;
	
	/*groupId ..*/
	public String groupId = null;

	/*userId ..*/
	public String userId = null;
	
	/*subject ..*/
	public String subject = null;

	public String sendNotification(String notifyMobile, String notifyText, String[] data, String eventId, String eventName)
	{
		String output="";
		
		Logger.log("inside sendNotification : smsMobile : " + notifyMobile + " notifyText : " + notifyText + " eventId : " + eventId + " eventName : " + eventName, "RGMobileNotification.java", "RGMobileNotification", null, Logger.INFO, this.groupId);
		
		try
		{
			this.groupId	= data[0] == null ? "" : data[0];			
			this.to			= data[2] == null ? "" : data[2];
			this.userId		= data[3] == null ? "" : data[3];
			this.subject 	= data[10] == null ? "" : data[10];
			this.body		= notifyText == null ? "" : notifyText;
			this.eventId	= eventId == null ? "" : eventId;
			this.eventName	= eventName == null ? "" : eventName;
			
			Logger.log("inside sendNotification : this.groupId : " + this.groupId + " this.to : " + this.to + " this.userId : " + this.userId + " this.subject : " + this.subject, "RGMobileNotification.java", "RGMobileNotification", null, Logger.INFO, this.groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in sendSMS", "RGMobileNotification.java", "RGMobileNotification", t, Logger.CRITICAL, this.groupId);
		}

		try
		{
			ArrayList firebaseResult = new ArrayList();

			try
			{
				firebaseResult = getFireBaseTokens(this.groupId,  this.userId);
				Logger.log(" my receiverAdd Updated SuccessFully firebaseResult : " + firebaseResult.size(),"RGMobileNotification.java", "RGMobileNotification", null, Logger.INFO, this.groupId);
			}
			catch(Throwable t)
			{
				Logger.log("FireBase Token Not Found for this Device in my receiverAdd "+ t , "RGMobileNotification.java", "RGMobileNotification", t, Logger.CRITICAL, this.groupId);
			}
			
			if(firebaseResult != null && firebaseResult.size() > 0)
			{
				for(int i=0;i<firebaseResult.size();i++)
				{
					String [] temp	= (String [])firebaseResult.get(i);
					
					if(temp[0] != "" || temp[1]!= "" || temp[0] != null ||temp[1] != null )
					{
						String message = "" , Title = "", userAction = "";
						String tokenId    = temp[0];
						String server_key ="AAAAlj6YuuQ:APA91bFTI87S8sR4Cj60PjdEQpQikCrRb6lc5GyNwPWlqGvaHA2HhQmdG9bSsHuyrQ4lBszfNkGqk323ONunZIEIBuT0kSchcc8To-UbvXwPE4Hc7EttOEL3UuaeB_oFSFjMb7hcpFyw" ;

						message = this.body;
						Title = this.subject;
						userAction = this.eventName;
						
						List<String> putIds;
						String response = "";
						
						try
						{
							putIds = new ArrayList<String>();
							putIds.add(tokenId);
							output = send_FCM_Notification(tokenId, server_key, message,Title, userAction, this.groupId);
						}
						catch(Throwable t)
						{
							Logger.log("token is expired in my receiverAdd "+ t , "RGMobileNotification.java", "RGMobileNotification", t, Logger.CRITICAL, this.groupId);
						}
					}
				}
			}
		}
		catch (Exception e)
		{
			Logger.log("Error sending message in sendMessage()", "RGMobileNotification.java", "RGMobileNotification", e, Logger.CRITICAL, this.groupId);
			output = "Error";
		}
		
		if(output.indexOf("success") > -1)
		{
			Logger.log("Message sending successful : " + output, "RGMobileNotification.java", "RGMobileNotification", null, Logger.INFO, this.groupId);
			return "success";
		}
		else
		{
			Logger.log("Message sending failed : " + output, "RGMobileNotification.java", "RGMobileNotification", null, Logger.INFO, this.groupId);
			return "fail";
		}
	}
	
	public ArrayList getFireBaseTokens(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList firebaseResult		= new ArrayList();

		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append(" SELECT						");
		else
			query.append(" SELECT TOP 1					");
		query.append("  	token,		        		");
		query.append("  	deviceId          			");
		query.append("  FROM                 			");
		query.append("  	FirebaseToken       		");
		query.append("  WHERE                			");
		query.append("  	userId  = ?  	    		");
		query.append("  AND	isActive = 'Y'	 			");
		query.append("  AND groupId  = ? 				");
		query.append("  ORDER BY createdDate DESC		");
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  FETCH FIRST 1 rows only   	");

		params.add(userId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			firebaseResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log(" getFireBaseTokens query  in my receiverAdd : " + query.toString() + "\n params : " + params.toString() + "\n firebaseResult : " + firebaseResult.size(), "RGMobileNotification.java", "RGMobileNotification", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFireBaseTokens in my receiverAdd",  "RGMobileNotification.java", "RGMobileNotification", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return firebaseResult;
	}
	
	public String send_FCM_Notification(String tokenId, String server_key, String message, String title, String userAction,String groupId)
	{
		String response = "";
		try
		{
			URL url = new URL("https://fcm.googleapis.com/fcm/send");
			
			HttpURLConnection conn;
			conn = (HttpURLConnection) url.openConnection();
			
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Authorization","key="+server_key);
			conn.setRequestProperty("Content-Type","application/json");
			conn.setUseCaches(false);
			conn.setDoInput(true);
			conn.setDoOutput(true);
			
			//Create JSON Object & pass value
			JSONObject infoJson = new JSONObject();
			
			infoJson.put("title",title);
			infoJson.put("body", message);
			infoJson.put("user_action", userAction);
			
			JSONObject json = new JSONObject();
			
			json.put("to",tokenId.trim());
			json.put("data",infoJson);
			json.put("notification", infoJson);
			
			Logger.log(" json : " + json.toString() + "\n infoJson.toString : " + infoJson.toString(),  "RGMobileNotification.java", "RGMobileNotification", null , Logger.INFO, groupId);
			
			OutputStreamWriter wr = new OutputStreamWriter(conn.getOutputStream());
			wr.write(json.toString());
			wr.flush();
			
			int status = 0;
			if( null != conn )
			{
				status = conn.getResponseCode();
			}
			if( status != 0)
			{
				if( status == 200 )
				{
					BufferedReader reader = new BufferedReader(new 
					InputStreamReader(conn.getInputStream()));
					Logger.log("reader.readLine()"+reader.readLine(),   "RGMobileNotification.java", "RGMobileNotification", null , Logger.INFO, groupId);
					response = "success";
				}
				else if(status == 401)
				{
				 	Logger.log("Notification Response 401 : " + json.toString() ,   "RGMobileNotification.java", "RGMobileNotification", null , Logger.INFO, groupId);
				 	response = "fail";
				}
				else if(status == 501)
				{
					Logger.log("Notification Response : [ errorCode=ServerError ] : " + json.toString(),  "RGMobileNotification.java", "RGMobileNotification", null , Logger.INFO, groupId);
					response = "fail";
				}
				else if( status == 503)
				{
					Logger.log("Notification Response : FCM Service is Unavailable  TokenId : " + tokenId,   "RGMobileNotification.java", "RGMobileNotification", null , Logger.INFO, groupId);
					response = "fail";
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error occurred while sending push Notification! in my receiverAdd",  "RGMobileNotification.java", "RGMobileNotification", t, Logger.CRITICAL, groupId);
			response = "fail";
		}
		
		return response;
	}
	
	/**
	 * @param args
	 */
	public static void main(String[] args) {

		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		try
		{	
			Logger.log("Daemon started at : " + datetime, "RGMobileNotification.java", "RGMobileNotification", null, Logger.INFO);

			if(args[0] != null && !args[0].equals(""))
			{
				
			}
			
			datetime = bartDateFormat.format(currdt);
		}
		catch(Throwable t)
		{
			Logger.log("Error in starting WhatsappRemit Daemon", "RGMobileNotification.java", "RGMobileNotification", t, Logger.CRITICAL);
		}
		
		Logger.log("Daemon stoped at : " + datetime, "RGMobileNotification.java", "RGMobileNotification", null, Logger.INFO);
	}
}
