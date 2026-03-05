package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import javax.net.ssl.HttpsURLConnection;

import org.json.JSONObject;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.transferWebServices.TransferRequestProcessorController;
import com.api.remitGuru.webapi.entity.IncomingWhatsAppMsg;

public class RGWhatsApp {
		
	/**
	 *	Default no parameter constructor
	 */
	SQLRepository repository;

	public RGWhatsApp(){
		
		RGUtil rgutil = new RGUtil();
		repository = (SQLRepository)(rgutil.getRepositoryObject());
	}

	/*To address..*/
	public String to = null;

	/*Body of wa.*/
	public String body = null;

	/*eventId ..*/
	public String eventId = null;
	
	/*groupId ..*/
	public String groupId = null;

	/*userId ..*/
	public String userId = null;
	
	public int sendWhatsApp(String to, String waContent, String[] data, String eventId)
	{	
		int send =-1;
		
		try
		{
			this.groupId	= data[0] == null ? "" : data[0];			
			this.to			= data[2] == null ? "" : data[2];
			this.userId		= data[3] == null ? "" : data[3];
			this.body		= waContent == null ? "" : waContent;
			this.eventId	= eventId == null ? "" : eventId;
					
			send = this.send();					
		}
		catch(Throwable t)
		{
			send = -1;
			Logger.log("Error in sendWhatsApp", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL, this.groupId);
		}

		return send;
	}

	/**
	 * <p>Method inserts wa details into database</p> 
	 *
     * Method Name 						: send()
     * 
	 *
     * @return							  The resultant int
	 */ 
	
	private int send()
	{		  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		int result = -1;
		ArrayList waProvider = new ArrayList();
		String currentdatetime = SQLRepository.getCurrentDatetime(this.groupId);
		
		try
		{
			waProvider = getWAProvider();
		}
		catch(Throwable t)
		{
			Logger.log("Error in getting wa provider", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL, this.groupId);
		}
		
		if(waProvider != null && waProvider.size() > 0)
		{
			String strSmsProvider = ((String[])waProvider.get(0))[0];
			String strSmsFrom = ((String[])waProvider.get(0))[1];
			
			query.append(" INSERT INTO WA_POOL (	");
			query.append("		groupId,			");
			query.append("		userId,				");
			query.append("		send_flag,			");
			query.append("		wa_to,				");
			query.append("		wa_from,			");		
			query.append("		msg,				");		
			query.append("		eventId,			");
			query.append("		created_date,		");
			query.append("		waProviderId)		");			
			query.append(" VALUES(					");
			query.append(" ? ,						");
			query.append(" ? ,						");
			query.append(" 'N',						");
			query.append(" ? ,						");
			query.append(" ? ,						");
			query.append(" ? ,						");
			query.append(" ? ,						");			
			query.append(" " + currentdatetime + ",				");
			query.append(" ? )						");	
			
			params.add(this.groupId); 
			paramTypes.add(0);
			params.add(this.userId); 
			paramTypes.add(0);
			params.add(this.to); 
			paramTypes.add(0);
			params.add(strSmsFrom); 
			paramTypes.add(0);		
			params.add(this.body); 
			paramTypes.add(0);		
			params.add(this.eventId); 
			paramTypes.add(0);
			params.add(strSmsProvider); 
			paramTypes.add(0);
	
			try
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType(this.groupId)))
					result = repository.retrieveIdentityOracle(query, params, paramTypes, this.groupId, new String [] { "WA_ID" });
				else
					result = repository.retrieveIdentity(query, params, paramTypes, this.groupId);
			}
			catch (Throwable t)
			{
				result = -1;
				Logger.log("Error in send", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL, this.groupId);
			}
			finally
			{
				query = null;
				params = null;
				paramTypes = null;		
			}
		}
		else
		{
			Logger.log("Could not get wa provider for group id : " + this.groupId + " and mobile number : " + this.to, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO, this.groupId);
		}
		
		return result;
	}

	private ArrayList getWAProvider() 
	{
		ArrayList waProvider = null;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
	
		if(this.groupId.equals("SC") || this.groupId.equals("SCB"))
		{
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append(" SELECT								");
			else
				query.append(" SELECT TOP 1							");
			query.append("		waProviderId,						");	
			query.append("		waFrom								");	
			query.append(" FROM										");
			query.append("		GroupWAServiceProvider				");
			query.append(" WHERE									");
			query.append("		groupId = ?							");
			query.append(" AND isActive='Y'							");			
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("  FETCH FIRST 1 rows only  			");
			
			params.add(this.groupId); 
			paramTypes.add(0);			
		}
		else
		{
			query.append(" SELECT									");
			query.append("		waProviderId,						");	
			query.append("		waFrom								");	
			query.append(" FROM										");
			query.append("		GroupWAServiceProvider				");
			query.append(" WHERE									");
			query.append("		groupId = ?							");
			query.append(" AND countryCode =						");
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("( SELECT								");
			else
				query.append("( SELECT TOP 1						");
			
			query.append("		 countryCode 	 					");
			query.append("		FROM Country						");
			query.append("		WHERE countryPhoneCode = ?			");
			query.append("		AND isActive = 'Y' 					");
			query.append("		ORDER BY displayOrder				");
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("  FETCH FIRST 1 rows only  			");
			query.append("		)				");
			query.append("		AND isActive='Y'					");
			
			
			params.add(this.groupId); 
			paramTypes.add(0);
			params.add(this.to != null ? ((this.to + "-").split("-"))[0] : ""); 
			paramTypes.add(0);
		}
			
		try
		{
			waProvider = repository.getRepositoryItems(query, params, paramTypes,this.groupId);
		}
		catch(Throwable t)
		{
			waProvider = null;
			Logger.log("Error in getWAProvider", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL, this.groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return waProvider;	
	}
	
	public ArrayList getWAProvider(String to, String groupId) 
	{
		ArrayList waProvider = null;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
	
		if(groupId.equals("SC") || "SCB".equals(groupId))
		{
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append(" SELECT								");
			else
				query.append(" SELECT TOP 1							");
			query.append("		waProviderId,						");	
			query.append("		waFrom								");	
			query.append(" FROM										");
			query.append("		GroupWAServiceProvider				");
			query.append(" WHERE									");
			query.append("		groupId = ?							");
			query.append("		AND isActive='Y'					");			
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("  FETCH FIRST 1 rows only  			");
			
			params.add(groupId); 
			paramTypes.add(0);			
		}
		else
		{
			query.append(" SELECT									");
			query.append("		waProviderId,						");	
			query.append("		waFrom								");	
			query.append(" FROM										");
			query.append("		GroupWAServiceProvider				");
			query.append(" WHERE									");
			query.append("		groupId = ?							");
			query.append("		AND countryCode =					");
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("( SELECT								");
			else
				query.append("( SELECT TOP 1						");
			
			query.append("		 countryCode 	 					");
			query.append("		FROM Country						");
			query.append("		WHERE countryPhoneCode = ?			");
			query.append("		AND isActive = 'Y' 					");
			query.append("		ORDER BY displayOrder				");
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("  FETCH FIRST 1 rows only  			");
			query.append("		)				");
			query.append("		AND isActive='Y'					");
			
			
			params.add(groupId); 
			paramTypes.add(0);
			params.add(to != null ? ((to + "-").split("-"))[0] : ""); 
			paramTypes.add(0);
		}
			
		try
		{
			waProvider = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			waProvider = null;
			Logger.log("Error in getWAProvider", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return waProvider;	
	}
	
	public int addWAPool(ArrayList data) 
    {
        ArrayList<Object> params = new ArrayList<Object>();
        ArrayList<Integer> paramTypes = new ArrayList<Integer>();
        StringBuffer query = new StringBuffer();
        int result = -1;   
        String currentdatetime = SQLRepository.getCurrentDatetime((String)data.get(0));

        query.append(" INSERT INTO WA_POOL (	");
        query.append("		groupId,			");//0
        query.append("		userId,				");//1
        query.append("		send_flag,			");//2
        query.append("		wa_to,				");//3
        query.append("		wa_from,			");//4
        query.append("		msg,				");//5
        query.append("		eventId,			");//6
        query.append("		created_date,		");
        query.append("		send_date,			");
        query.append("		response,			");//7
        query.append("		waProviderId,		");//8
        query.append("		WA_GUID,			");//9
        query.append("		request)			");//10
        query.append(" VALUES(					");
        query.append(" ? ,						");
        query.append(" ? ,						");
        query.append(" ?,						");
        query.append(" ? ,						");
        query.append(" ? ,						");
        query.append(" ? ,						");
        query.append(" ? ,						");        
        query.append(" " + currentdatetime + ",				");
        query.append(" " + currentdatetime + ",				");
		query.append(" ? ,						");
        query.append(" ? ,						");
        query.append(" ? ,						");
        query.append(" ? )						");

        params.add((String)data.get(0));//groupId
        paramTypes.add(0);
        params.add((String)data.get(1));//userId
        paramTypes.add(0);
        params.add((String)data.get(2));//sendFlag
        paramTypes.add(0);
        params.add((String)data.get(3));//waTo
        paramTypes.add(0);
        params.add((String)data.get(4));//waFrom
        paramTypes.add(0);
        params.add((String)data.get(5));//msg
        paramTypes.add(0);
        params.add((String)data.get(6));//eventId
        paramTypes.add(0);
        params.add((String)data.get(7));//response
        paramTypes.add(0);
        params.add((String)data.get(8));//waProviderId
        paramTypes.add(0);
        params.add((String)data.get(9));//WA_GUID
        paramTypes.add(0);
        params.add((String)data.get(10));//request
        paramTypes.add(0);

        try 
        {
        	if("ORACLE".equals(SQLRepository.getDatabaseType((String)data.get(0))))
				result = repository.retrieveIdentityOracle(query, params, paramTypes, (String)data.get(0), new String [] { "WA_ID" });
			else
				result = repository.retrieveIdentity(query, params, paramTypes,(String)data.get(0));
        }
        catch (Throwable t) 
        {
            result = -1;
            Logger.log("Error in addWAPool", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL, (String)data.get(0));
        } 
        finally 
        {
            query = null;
            params = null;
            paramTypes = null;
        }

        return result;
    }
	

	public String sendMessage(String smsMobile, String smsText, String[] data, String eventId)
	{
		String str1 = "", output="";

		try
		{
			this.groupId	= data[0] == null ? "" : data[0];			
			this.to			= data[2] == null ? "" : data[2];
			this.userId		= data[3] == null ? "" : data[3];
			this.body		= smsText == null ? "" : smsText;
			this.eventId	= eventId == null ? "" : eventId;
									
		}
		catch(Throwable t)
		{
			Logger.log("Error in sendSMS", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL, this.groupId);
		}

		try
		{
			this.body =  "'" + this.body.replaceAll("'","\"") + "'" ;
			String[] recvCommand = { "/bin/bash", "-c", "python yowsup-cli -c config.example -s "+ this.to.replaceAll("-","") +" "+this.body+" " };

			ProcessBuilder processBuilder = new ProcessBuilder();
			processBuilder.directory(new File(Constants.configFileRootPath + "whatsapp"));
			processBuilder.environment().put("PYTHONPATH", Constants.configFileRootPath + "whatsapp");
			processBuilder.command(recvCommand);
			Process process = processBuilder.start();
			process.waitFor();

			InputStream stream = process.getInputStream();
			BufferedReader recv_br = new BufferedReader(new InputStreamReader(stream));
			
			while ((str1 = recv_br.readLine()) != null) {
				output = output + str1 + "\n";
			}
		}
		catch (Exception e)
		{
			Logger.log("Error sending message in sendMessage()", "RGWhatsApp.java", "RGWhatsApp", e, Logger.CRITICAL, this.groupId);
			output = "Error";
		}
		
		if(output.indexOf("Sent message") > -1 || output.indexOf("Got sent receipt") > -1)
		{
			Logger.log("Message sending successful : " + output, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO, this.groupId);
			return "success";
		}
		else
		{
			Logger.log("Message sending failed : " + output, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO, this.groupId);
			return "fail";
		}
	}
	
	
	public String responseToMsg(IncomingWhatsAppMsg incomingWhatsAppMsg) {

		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		String whatsAppAPI_Response = "WhatsApp Msg sending Fail !!"; 
		try
		{	
			Logger.log("Daemon started at : " + datetime, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
			Logger.log("WhatsApp Data Received : incomingWhatsAppMsg : " + incomingWhatsAppMsg.toString(), "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);

			if(incomingWhatsAppMsg != null)
			{
				String error ="",wamText="",waFromMobile="",ipAddress = "127.0.0.1";
				String groupId = incomingWhatsAppMsg.getGroupId();
				
				String mediaType = incomingWhatsAppMsg.getMedia_type() != null ? incomingWhatsAppMsg.getMedia_type() : "";
				
				try
				{
					if(mediaType.equalsIgnoreCase("text")) {
						wamText = incomingWhatsAppMsg.getText() != null ? incomingWhatsAppMsg.getText() : "";
						waFromMobile = incomingWhatsAppMsg.getFrom() != null ? incomingWhatsAppMsg.getFrom() : "";
					}
				}
				catch(Exception e)
				{
					Logger.log("WhatsApp message processing error. " , "RGWhatsApp.java", "RGWhatsApp", e, Logger.CRITICAL);
					error = "1";
				}

				if(!error.equals(""))
				{
					Logger.log("Error in whatsApp Remittance Request : " + wamText +  " error :  " + error, "RGWhatsApp.java", "RGWhatsApp", null, Logger.CRITICAL);
				}
				else
				{
					Logger.log("Ready to process WAM Remittance Request : " + wamText +  " error :  " + error + "  waFromMobile : " + waFromMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);

					String smsMobile	= "";
					SecureRandom random = new SecureRandom();
					String requestId = String.valueOf(random.nextInt(100000000));
					
					if(waFromMobile.length() > 10)
						smsMobile = waFromMobile.substring(0,waFromMobile.length()-10) + "-" + waFromMobile.substring(waFromMobile.length() - 10,waFromMobile.length());
					else if(waFromMobile.length() == 10)
						smsMobile = waFromMobile.substring(0,waFromMobile.length()-8) + "-" + waFromMobile.substring(waFromMobile.length() - 8,waFromMobile.length());
					
					//smsMobile = waFromMobile; //Temp byPass 
					
					Logger.log("smsMobile after split : " + smsMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);

					if(smsMobile!=null && !smsMobile.equals(""))
					{
						String requestType = "";
						String temp [] = wamText.split("\\+");
						wamText = wamText.replaceAll("\\+"," ");

						if(temp[0].toUpperCase().equals("YESGURU"))
							requestType = "OTPCONFIRM";
						else if(temp[0].toUpperCase().equals("SENDGURU"))
							requestType = "SMSTRANSFER";
						else if(temp[0].toUpperCase().equals("GETSTATUS"))
							requestType = "LASTTXN";	
						
						if(!requestType.equals(""))
						{
							java.security.SecureRandom r1 = new java.security.SecureRandom();
							String key		= ""+ r1.nextInt();
									
							String data = "{\"requestId\":\"" + requestId + "\",\"requestType\":\"" + requestType + "\",\"channelId\":\"WHATSAPP\",\"clientId\":\""+groupId+"\",\"groupId\":\""+groupId+"\",\"smsMobile\":\"" + smsMobile + "\",\"smsMessage\":\"" + wamText + "\",\"ipAddress\":\"" + ipAddress + "\",\"key\":\"" + key + "\"}";
	
							Logger.log("JSON object Data : " + data, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
								
							ArrayList reqData = new ArrayList();
							String responseData = "";
	
							reqData.add(data);
							reqData.add("JSON");
							reqData.add(EnvProperties.getValue("WEB_NAME"));
							reqData.add(ipAddress);
							reqData.add(groupId);
	
							try
							{
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestHandler trh = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestHandler();
								responseData = trh.transferRequestHandler(reqData);
							}
							catch(Exception e)
							{
								responseData = "Invalid Request";
								Logger.log("Error in transferRequestHandler : " + reqData, "RGWhatsApp.java", "RGWhatsApp", e, Logger.CRITICAL);
							}	
	
							Logger.log("responseData : " + responseData, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
							
							String smsText = responseData;
							String respKey = "", rgtn="";
							if(!responseData.equals("Invalid Request"))
							{
								try
								{
									com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
	
									ArrayList reqData1 = new ArrayList();
									reqData1.add(responseData);
									Map responseHm = jsonParser.readJSONRequestData(reqData1);		
	
									smsText = (String)responseHm.get("smsMessage");
									respKey = (String)responseHm.get("key");
									rgtn = (String)responseHm.get("rgtn");
									rgtn = rgtn == null ? "" : rgtn;
	
									Logger.log("responseData smsText : " + smsText, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
								}
								catch(Exception e)
								{
									smsText = "Invalid Request";
									Logger.log("Error in readJSONRequestData : responseData : " + responseData, "RGWhatsApp.java", "RGWhatsApp", e, Logger.CRITICAL);
								}
							}
							
							String result1 = "", msg = "", userId = "";
							ArrayList mobileData = new ArrayList();	
	
					
							java.security.SecureRandom r = new java.security.SecureRandom();

							requestId = String.valueOf(r.nextInt(99999999));
	
							Logger.log("Send response sms -> smsText : " + smsText +  " smsMobile :  " + smsMobile + " requestId : " + requestId, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
	
							String str = "", output = "";
	
							if(smsText!=null && !smsText.equals("") && respKey.equalsIgnoreCase(key))
							//if(true) //byPass for checking whatsapp response 
							{
								TransferRequestProcessorController trnsfrReqProcCtrl = new TransferRequestProcessorController();
								mobileData.add(groupId);
								mobileData.add(smsMobile);
								mobileData.add("R");
								mobileData.add("WHATSAPP");
								
								try
								{
									mobileData = trnsfrReqProcCtrl.getSMSRemitUserDetails(mobileData);
								}
								catch(Throwable t)
								{
									Logger.log("Error calling getSMSRemitUserDetails()", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL);
								}
								
								if(mobileData != null && mobileData.size() > 0)
								{
									userId = ((String [])mobileData.get(0))[2];
								}
								else
								{
									Logger.log("Mobile number not registered for SMS Remittance." + smsMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.CRITICAL);
								}
								
								try
								{
									int addWAPool_result = -1, smsResult = -1;
									try
									{
										//smsText = "'" + smsText.replaceAll("'","\"") + "'" ;
										String whatsAppAPI_Username = "remitavenueWA";
										String whatsAppAPI_Password = "j@dj7(837";
										String whatsAppAPI_URL = "https://api.myvfirst.com/psms/servlet/psms.JsonEservice";
										String whatsAppAPI_TemplateInfo = "1043824103";
										if(smsText.contains("reply as YESGURU"))
											whatsAppAPI_TemplateInfo = "1043978665";
										else if(smsText.contains("RGTN:") && !rgtn.trim().equals(""))
											whatsAppAPI_TemplateInfo = "1043978443~"+rgtn;
											
										String whatsAppAPI_FromMobile = "918879859989";
										String unixTimestampMillis = String.valueOf(System.currentTimeMillis()); //unix timestamp in miliSec
										
										String whatsAppAPI_Request = "{\r\n" + 
												"   \"@VER\":\"1.2\",\r\n" + 
												"   \"USER\":{\r\n" + 
												"      \"@USERNAME\":\""+whatsAppAPI_Username+"\",\r\n" + 
												"      \"@PASSWORD\":\""+whatsAppAPI_Password+"\",\r\n" + 
												"      \"@UNIXTIMESTAMP\":\""+unixTimestampMillis+"\"\r\n" + 
												"   },\r\n" + 
												"   \"DLR\":{\r\n" + 
												"      \"@URL\":\"\"\r\n" + 
												"   },\r\n" + 
												"   \"SMS\":[\r\n" + 
												"      {\r\n" + 
												"         \"@UDH\":\"0\",\r\n" + 
												"         \"@CODING\":\"1\",\r\n" + 
												"         \"@TEXT\":\"\",\r\n" + 
												"         \"@TEMPLATEINFO\":\""+whatsAppAPI_TemplateInfo+"\",\r\n" + 
												"         \"@PROPERTY\":\"0\",\r\n" + 
												"         \"@ID\":\"2rttu\",\r\n" + 
												"         \"ADDRESS\":[\r\n" + 
												"            {\r\n" + 
												"               \"@FROM\":\""+whatsAppAPI_FromMobile+"\",\r\n" + 
												"               \"@TO\":\""+smsMobile.replace("-", "")+"\",\r\n" + 
												"               \"@SEQ\":\"1\",\r\n" + 
												"               \"@TAG\":\""+requestId+"\"\r\n" + 
												"            }\r\n" + 
												"         ]\r\n" + 
												"      }\r\n" + 
												"   ]\r\n" + 
												"}";
										
										whatsAppAPI_Response = sendHttpsRequestWithoutJKS(whatsAppAPI_Request, whatsAppAPI_URL, "", "", "application/json", null, "RGWhatsApp");
										
										String GUID = "", send_Flag = "N";
										JSONObject whatsApp_Res_Obj = new JSONObject(whatsAppAPI_Response); 
										if(whatsApp_Res_Obj.has("MESSAGEACK") 
												&& whatsApp_Res_Obj.getJSONObject("MESSAGEACK").has("GUID") 
												&& whatsApp_Res_Obj.getJSONObject("MESSAGEACK").getJSONObject("GUID").has("GUID")) {
											GUID = whatsApp_Res_Obj.getJSONObject("MESSAGEACK").getJSONObject("GUID").getString("GUID");
											send_Flag = "Y";
										}
									
	
										ArrayList<String> wa_pool = new ArrayList<String>();
										wa_pool.add(groupId); //0
										wa_pool.add(userId); //1
										wa_pool.add(send_Flag); //2
										wa_pool.add(smsMobile); //3
										wa_pool.add(whatsAppAPI_FromMobile); //4
										wa_pool.add(whatsAppAPI_TemplateInfo); //5
										wa_pool.add(eventId); //6
										wa_pool.add(whatsAppAPI_Response); //7
										wa_pool.add("-1");// providerId 8
										wa_pool.add(GUID);// 9
										wa_pool.add(whatsAppAPI_Request);// 10
										
										addWAPool_result = addWAPool(wa_pool);
	
										ArrayList<String> smsData = new ArrayList<String>();
										smsData.add(groupId);//0 groupId           
										smsData.add(userId);				//userId 										  
										smsData.add(send_Flag);//sendFlag    										  
										smsData.add(smsMobile);//smsTo       										  
										smsData.add(whatsAppAPI_FromMobile);//smsFrom     										  
										smsData.add(whatsAppAPI_TemplateInfo);//msg         										  
										smsData.add(eventId);//eventId     										  
										smsData.add(GUID);//response    										  
										smsData.add("-1");//smsProviderId
	
										com.api.remitGuru.component.util.RGSMS rgSms = new com.api.remitGuru.component.util.RGSMS();
										smsResult = rgSms.addSMSPool(smsData);
										
									}
									catch (Exception e)
									{
										Logger.log("Error sending message", "RGWhatsApp.java", "RGWhatsApp", e, Logger.CRITICAL);
									}
	
									Logger.log("Response for mobile no " + smsMobile + " : " + whatsAppAPI_Response + "addWAPool_result : " + addWAPool_result + "smsResult : " + smsResult, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
								}
								catch(Throwable t)
								{	
									Logger.log("Error calling sendInstantMessage", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL);
								}
								
								if(output.indexOf("Sent message") > -1 || output.indexOf("Got sent receipt") > -1)
								{
									Logger.log("Result of Message :" + output + "\nMessage : '" + smsText + "' sent successfully to " + smsMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);				
								}
								else
								{
									Logger.log("Result of Message :" + output + "\nMessage failed to " + smsMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);				
								}		
							}		
							else
							{
								Logger.log("Message Text Blank. " + smsText + " for mobile : " + smsMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.CRITICAL);
							}
						}
						else
						{
							Logger.log("Chat Invalid request type " + smsMobile + " requestType : " + requestType + "  wamText : "  + wamText , "RGWhatsApp.java", "RGWhatsAppChat", null, Logger.INFO);
							//Whats App Chat
							
							try
							{
								File file = new File(Constants.configFileRootPath + "whatsapp/rg_whatsapp.txt");
								
								if(!file.exists())
									file.createNewFile();
								
								BufferedWriter br = new BufferedWriter(new FileWriter(file,true));
								br.append(incomingWhatsAppMsg.toString() + "\n");
								br.close();
								br = null;
							}
							catch (Exception e)
							{
								Logger.log("Error writing file for wam : " + incomingWhatsAppMsg.toString(), "RGWhatsApp.java", "RGWhatsApp", e, Logger.CRITICAL);
							}
						}
					}
					else
					{
						Logger.log("Invalid mobile number" + smsMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.CRITICAL);
					}	
				}
			}
			
			datetime = bartDateFormat.format(currdt);
		}
		catch(Throwable t)
		{
			Logger.log("Error in starting WhatsappRemit Daemon", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL);
		}
		
		Logger.log("Daemon stoped at : " + datetime, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
		
		return whatsAppAPI_Response;
	}

	protected String sendHttpsRequestWithoutJKS(String jsonRequest,String URL, String token, String tokenType, String contentType, HashMap<String,String> headers, String logName)
	{
		StringBuffer  jsonString = new StringBuffer();
		try 
		{				
			Logger.log("url : "+URL +"\ntoken : "+ token + "\n tokenType : " + tokenType +"\n jsonRequest : "+jsonRequest + "\nheaders : " + headers, logName, logName, null, Logger.INFO);
			URL	url = new URL(URL);				
			HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
			
			connection.setRequestMethod("POST");
			if(!token.trim().equals("") && tokenType.equalsIgnoreCase("Bearer")) {
				connection.setRequestProperty("Authorization", "Bearer " + token);
				
			}
			if(!token.trim().equals("") && tokenType.equalsIgnoreCase("Basic")) {
				connection.setRequestProperty("Authorization", "Basic " + token);
			}
			
			if(headers != null && headers.size() > 0) {
				for(Entry<String, String>  keyValue : headers.entrySet()) {
					connection.setRequestProperty(keyValue.getKey(),keyValue.getValue());
				}
			}
			connection.setRequestProperty("content-type", contentType);			
			connection.setRequestProperty("Accept", "*/*");
			connection.setDoOutput(true);
			
			/*for (Map.Entry<String, List<String>> header : connection.getRequestProperties().entrySet()) {
			    Logger.log("Request Header : " + header.getKey() + ": " + header.getValue(), logName, logName, null, Logger.INFO);
			}*/
			
			OutputStream writer = connection.getOutputStream();
			byte[] input = jsonRequest.getBytes(StandardCharsets.UTF_8);
			writer.write(input, 0, input.length);
			writer.flush();
			writer.close();
			
			int responseCode = connection.getResponseCode();	
			BufferedReader br = null ;
			
			if(responseCode == 200)
				br = new BufferedReader(new InputStreamReader(connection.getInputStream()));
			else
				br = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
			
			String line = "";
			while ((line = br.readLine()) != null)
				jsonString.append(line);
	
			Logger.log("Response : " + jsonString.toString(), logName, logName,null,Logger.INFO);
			br.close();
			connection.disconnect();
		}
		catch(Throwable t)
		{
			Logger.log("Error in gettting sendHttpsRequestWithoutJKS : " + t, logName, logName,t,Logger.CRITICAL);
			jsonString = new StringBuffer("");
		}
		Logger.log("Final Response : " + jsonString.toString(), logName, logName,null,Logger.INFO);
		return jsonString.toString();
	}
	
	
	/**
	 * @param args
	 */
/*	public static void main(String[] args) {

		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		try
		{	
			Logger.log("Daemon started at : " + datetime, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);

			if(args[0] != null && !args[0].equals(""))
			{
				String wam = args[0].split("\\^")[0];//"12225558889@s.whatsapp.net [14-08-2014 17:38]:YESGURU";//SENDGURU 50 CAD rishi
				String messageId = args[0].split("\\^")[1];//1409733035-24
				String pushName = args[0].split("\\^")[2];//user's name
				
				String error ="",wamText="",waFromMobile="",ipAddress = "127.0.0.1";

				Logger.log("WAM Data Received : " + wam + "\nmessageId : "+messageId + "\npushName : "+pushName, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);

				try
				{
					wamText = wam.split("]:")[1];
					waFromMobile = wam.split("@")[0];
				}
				catch(Exception e)
				{
					Logger.log("WAM Data wam : " + wam, "RGWhatsApp.java", "RGWhatsApp", e, Logger.CRITICAL);
					error = "1";
				}

				if(!error.equals(""))
				{
					Logger.log("Error in whatsApp Remittance Request : " + wamText +  " error :  " + error, "RGWhatsApp.java", "RGWhatsApp", null, Logger.CRITICAL);
				}
				else
				{
					Logger.log("Ready to process WAM Remittance Request : " + wamText +  " error :  " + error + "  waFromMobile : " + waFromMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);

					String smsMobile	= "";
					SecureRandom random = new SecureRandom();
					String requestId = String.valueOf(random.nextInt(100000000));
					
					if(waFromMobile.length() > 10)
						smsMobile = waFromMobile.substring(0,waFromMobile.length()-10) + "-" + waFromMobile.substring(waFromMobile.length() - 10,waFromMobile.length());
					else if(waFromMobile.length() == 10)
						smsMobile = waFromMobile.substring(0,waFromMobile.length()-8) + "-" + waFromMobile.substring(waFromMobile.length() - 8,waFromMobile.length());
					
					Logger.log("smsMobile after split : " + smsMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);

					if(smsMobile!=null && !smsMobile.equals(""))
					{
						String requestType = "";
						String temp [] = wamText.split(" ");

						if(temp[0].toUpperCase().equals("YESGURU"))
							requestType = "OTPCONFIRM";
						else if(temp[0].toUpperCase().equals("SENDGURU"))
							requestType = "SMSTRANSFER";
						else if(temp[0].toUpperCase().equals("GETSTATUS"))
							requestType = "LASTTXN";	
						
						if(!requestType.equals(""))
						{
							java.security.SecureRandom r1 = new java.security.SecureRandom();
							String key		= ""+ r1.nextInt();
									
							String data = "{\"requestId\":\"" + requestId + "\",\"requestType\":\"" + requestType + "\",\"channelId\":\"WHATSAPP\",\"clientId\":\"RG\",\"groupId\":\"RG\",\"smsMobile\":\"" + smsMobile + "\",\"smsMessage\":\"" + wamText + "\",\"ipAddress\":\"" + ipAddress + "\",\"key\":\"" + key + "\"}";
	
							Logger.log("JSON object Data : " + data, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
								
							ArrayList reqData = new ArrayList();
							String responseData = "";
	
							reqData.add(data);
							reqData.add("JSON");
							reqData.add(EnvProperties.getValue("WEB_NAME"));
							reqData.add(ipAddress);
							reqData.add("RG");
	
							try
							{
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestHandler trh = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestHandler();
								responseData = trh.transferRequestHandler(reqData);
							}
							catch(Exception e)
							{
								responseData = "Invalid Request";
								Logger.log("Error in transferRequestHandler : " + reqData, "RGWhatsApp.java", "RGWhatsApp", e, Logger.CRITICAL);
							}	
	
							Logger.log("responseData : " + responseData, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
							
							String smsText = responseData;
							if(!responseData.equals("Invalid Request"))
							{
								try
								{
									com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
	
									ArrayList reqData1 = new ArrayList();
									reqData1.add(responseData);
									Map responseHm = jsonParser.readJSONRequestData(reqData1);		
	
									smsText = (String)responseHm.get("smsMessage");
	
									Logger.log("responseData smsText : " + smsText, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
								}
								catch(Exception e)
								{
									smsText = "Invalid Request";
									Logger.log("Error in readJSONRequestData : responseData : " + responseData, "RGWhatsApp.java", "RGWhatsApp", e, Logger.CRITICAL);
								}
							}
							
							String result1 = "", msg = "", userId = "";
							ArrayList mobileData = new ArrayList();	
	
					
							java.security.SecureRandom r = new java.security.SecureRandom();

							requestId = String.valueOf(r.nextInt(99999999));
	
							Logger.log("Send response sms -> smsText : " + smsText +  " smsMobile :  " + smsMobile + " requestId : " + requestId, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
	
							String str = "", output = "";
	
							if(smsText!=null && !smsText.equals(""))
							{
								TransferRequestProcessorController trnsfrReqProcCtrl = new TransferRequestProcessorController();
								mobileData.add("RG");
								mobileData.add(smsMobile);
								mobileData.add("R");
								mobileData.add("WHATSAPP");
								
								try
								{
									mobileData = trnsfrReqProcCtrl.getSMSRemitUserDetails(mobileData);
								}
								catch(Throwable t)
								{
									Logger.log("Error calling getSMSRemitUserDetails()", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL);
								}
								
								if(mobileData != null && mobileData.size() > 0)
								{
									userId = ((String [])mobileData.get(0))[2];
								}
								else
								{
									Logger.log("Mobile number not registered for SMS Remittance." + smsMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.CRITICAL);
								}
								
								try
								{
									try
									{
										smsText = "'" + smsText.replaceAll("'","\"") + "'" ;
										String[] recvCommand = { "/bin/bash", "-c", "python yowsup-cli -c config.example -s "+ smsMobile.replaceAll("-","") +" "+smsText+" " };
	
										ProcessBuilder processBuilder = new ProcessBuilder();
										processBuilder.directory(new File(Constants.configFileRootPath + "whatsapp"));
										processBuilder.environment().put("PYTHONPATH", Constants.configFileRootPath + "whatsapp");
										processBuilder.command(recvCommand);
										Process process = processBuilder.start();
										process.waitFor();
	
										InputStream stream = process.getInputStream();
										BufferedReader recv_br = new BufferedReader(new InputStreamReader(stream));
										
										while ((str = recv_br.readLine()) != null) {
											output = output + str + "\n";
										}
									}
									catch (Exception e)
									{
										Logger.log("Error sending message", "RGWhatsApp.java", "RGWhatsApp", e, Logger.CRITICAL);
									}
									
									ArrayList smsData = new ArrayList();
									int smsResult = -1;	
	
									String sendFlag = "F";
									if(output.indexOf("Sent message") > -1 || output.indexOf("Got sent receipt") > -1)
										sendFlag = "Y";
									
									com.api.remitGuru.component.util.RGSMS rgSms = new com.api.remitGuru.component.util.RGSMS();
	
									/* Add in SMS Pool with send flag as Sent : Y or Fail : N. This is for audit purpose. */
									/*try
									{
										smsData.add("RG");//0 groupId           
										smsData.add(userId.equals("") ? "0" : userId);				//userId 										  
										smsData.add(sendFlag);//sendFlag    										  
										smsData.add(smsMobile);//smsTo       										  
										smsData.add("REMGUR");//smsFrom     										  
										smsData.add(smsText);//msg         										  
										smsData.add("");//eventId     										  
										smsData.add(output==null ? "" :output);//response    										  
										smsData.add("-1");//smsProviderId
	
										smsResult = rgSms.addSMSPool(smsData);
									}
									catch(Throwable t)
									{	
										Logger.log("Error calling addSMSPool", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL);
									}
									finally
									{
										sendFlag = null;
										smsData = null;			
									}
	
									Logger.log("Response for mobile no " + smsMobile + " : " + output+ "\nSms pool id : " + smsResult, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
								}
								catch(Throwable t)
								{	
									Logger.log("Error calling sendInstantMessage", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL);
								}
								
								if(output.indexOf("Sent message") > -1 || output.indexOf("Got sent receipt") > -1)
								{
									Logger.log("Result of Message :" + output + "\nMessage : '" + smsText + "' sent successfully to " + smsMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);				
								}
								else
								{
									Logger.log("Result of Message :" + output + "\nMessage failed to " + smsMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);				
								}		
							}		
							else
							{
								Logger.log("Message Text Blank. " + smsText + " for mobile : " + smsMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.CRITICAL);
							}
						}
						else
						{
							Logger.log("Chat Invalid request type " + smsMobile + " requestType : " + requestType + "  wamText : "  + wamText , "RGWhatsApp.java", "RGWhatsAppChat", null, Logger.INFO);
							//Whats App Chat
							
							try
							{
								File file = new File(Constants.configFileRootPath + "whatsapp/rg_whatsapp.txt");
								
								if(!file.exists())
									file.createNewFile();
								
								BufferedWriter br = new BufferedWriter(new FileWriter(file,true));
								br.append(args[0] + "\n");
								br.close();
								br = null;
							}
							catch (Exception e)
							{
								Logger.log("Error writing file for wam : " + args[0], "RGWhatsApp.java", "RGWhatsApp", e, Logger.CRITICAL);
							}
						}
					}
					else
					{
						Logger.log("Invalid mobile number" + smsMobile, "RGWhatsApp.java", "RGWhatsApp", null, Logger.CRITICAL);
					}	
				}
			}
			
			datetime = bartDateFormat.format(currdt);
		}
		catch(Throwable t)
		{
			Logger.log("Error in starting WhatsappRemit Daemon", "RGWhatsApp.java", "RGWhatsApp", t, Logger.CRITICAL);
		}
		
		Logger.log("Daemon stoped at : " + datetime, "RGWhatsApp.java", "RGWhatsApp", null, Logger.INFO);
	}*/
}
