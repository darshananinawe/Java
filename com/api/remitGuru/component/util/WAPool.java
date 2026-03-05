/*
 * @(#)WAPool.java	21-JUN-2012
 *
 * Copyright 2012. All Rights Reserved.
 *
 * This software is the proprietary information of Avenues*******.
 * Use is subject to license terms.
 *
 */
package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.CharacterData;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class WAPool {

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */
	public WAPool(){
		
		repository = new SQLRepository();
	}

	public String eventId = null;

	/**
	 * This method is to generate the WA in specified format
	 * and update the WA_POOL table for the send_flag
	 *
	 */

	public int generateWA(String groupId)
	{
		String waId="";
		String waTo="";
		String waFrom="";
		String waText="";
		String waProvider="";
		String result="";
		int output = 0 ;
		//RGUserController rgUser = new RGUserController();
		//RGUser rgUser = new RGUser();

		ArrayList<String[]> waData=null;
		try
		{
			waData= getWAData(groupId); //rgUser
		}
		catch(Throwable t)
		{
			Logger.log("Error in getting data from getWAData. ", "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);
		}

		if(waData != null && waData.size() > 0)
		{
			for(int i=0; i<waData.size(); i++)
			{
				waId = ((String [])waData.get(i))[1];
				waTo = (((String [])waData.get(i))[2]).replaceAll("-","");
				waFrom = ((String [])waData.get(i))[3];
				waText = ((String [])waData.get(i))[4];
				waProvider = ((String [])waData.get(i))[5];

				result = waSend(waId,waTo,waFrom,waText,waProvider,groupId);
				
				//{"MESSAGEACK":{"GUID":{"SUBMITDATE":"2020-12-27 16:29:05","GUID":"kkcrg290569021f4400110-a6cREMITAVENU","ID":345}}}
				
            	if(result!= null && (result.contains("\"GUID\":\"") || result.contains("\"ID\":" + waId)))
				{
					try
					{
						output = updateWAPool(result,waId,"Y",groupId); //rgUser
					}
					catch(Throwable t)
					{
						output = -1;
						Logger.log("WAPool.java  -->  generateWA()  : unable Update the send flags to Y : waId : " + waId, "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);
					}
				}
				else
				{
					try
					{
						output = updateWAPool(result,waId,"F",groupId); //rgUser
					}
					catch(Throwable t)
					{
						output = -1;
						Logger.log("WAPool.java  -->  generateWA()  : unable Update the send flags to F: waId : " + waId, "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);
					}
				}

			}
		}
		return output;
	}

	/*
	* This method will actually send the WA corresponding to the service provider.
	*/
	public String waSend(String waId,String waTo,String waFrom,String waText,String waProvider, String groupId)
	{
		String URLString = null;
		ArrayList waProviderDtls = new ArrayList();
		//RGUserController rgUser = new RGUserController();

		try
		{
			waProviderDtls = getWAProviderDtls(waProvider, "", groupId); //rgUser
		}
		catch(Throwable t)
		{
			Logger.log("Error in getting wa provider details for wa provider id " + waProvider, "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);
		}

		String[] responseArr = new String[3];

		if(waProviderDtls != null && waProviderDtls.size() > 0)
		{
			String waPostingURL = ((String[])waProviderDtls.get(0))[3];
			String waUserId = ((String[])waProviderDtls.get(0))[1];
			String waUserPassword = ((String[])waProviderDtls.get(0))[2];
			String waResponseURL = ((String[])waProviderDtls.get(0))[5];
			String waProviderName = ((String[])waProviderDtls.get(0))[0];
			String waUdh = "0";
			String waVersion = "1.2";
			String waCoding = "1";
			String dlr_mask = "19";
			String dlr_url = waResponseURL; //+waId;
			
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			java.util.Date currdt = new java.util.Date();
	
			String datetime = dateFormat.format(currdt);

			if(waProviderName.contains("VALUE_FIRST"))
	        {
				URLString = "{\"@VER\":\"" + RGUtil.urlEncoder(waVersion) + "\",\"USER\":{\"@USERNAME\":\"" + (waUserId) + "\",\"@PASSWORD\":\"" + (waUserPassword) + "\",\"@UNIXTIMESTAMP\":\"" + (datetime) + "\"},\"DLR\":{\"@URL\":\"" + (dlr_url) + "\"},\"SMS\":[{\"@UDH\":\"" + RGUtil.urlEncoder(waUdh) + "\",\"@CODING\":\"" + RGUtil.urlEncoder(waCoding) + "\",\"@TEXT\":\"\",\"@TEMPLATEINFO\":\"" + RGUtil.urlEncoder(waText) + "\",\"@PROPERTY\":\"0\",\"@ID\":\""+ RGUtil.urlEncoder(waId) +"\",\"ADDRESS\":[{\"@FROM\":\"" + RGUtil.urlEncoder(waFrom) + "\",\"@TO\":\"" + RGUtil.urlEncoder(waTo) + "\",\"@SEQ\":\""+RGUtil.urlEncoder(waId)+"\",\"@TAG\":\"20200421\"}]}]}";
			}
		
			try
			{
				responseArr = postURLWA(waPostingURL, URLString, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error occurred in postURLWA", "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);
			}			
		}
		else
		{
			Logger.log("Error No wa provider details found for wa provider id " + waProvider, "WAPool.java", "WAPool", null, Logger.CRITICAL, groupId);
		}

		return responseArr != null ? (responseArr[2] == null ? "" : responseArr[2]) : "";
	}

	public String[] postURLWA(String postURL, String URLString,String groupId)
	{
		String responseStrArray[] = new String[3];
		int responseCode  = 0;
		String responseMsg = "";
		String responseStr = "";

		try
		{
			Logger.log("postURLWA postURL : " + postURL + " URLString : " + URLString, "WAPool.java", "WAPool", null, Logger.INFO, groupId);

//			System.setProperty("java.protocol.handler.pkgs", "com.sun.net.ssl.internal.www.protocol");
//			Security.addProvider(new com.sun.net.ssl.internal.ssl.Provider());

			OutputStream printout = null;
	        BufferedReader	input = null;
	        URL url = new URL(postURL);
	        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
	        //conn.setRequestMethod("GET"); //GET is set by default, but using this method we can change it to POST.

            StringBuffer sbResponse = new StringBuffer();
            conn.setRequestMethod("POST");

			// Sets the value of the doOutput field for this URLConnection to the specified value. Invoking the method setDoOutput(true) on the URLConnection, will always use the POST method.
            conn.setDoOutput(true);
			// No caching. Sets the value of the useCaches field of this URLConnection to the specified value.
			conn.setUseCaches(false);
			// Specify the content type. Sets the general request property
			//conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
			
			conn.setRequestProperty("Accept", "application/json");
			conn.setRequestProperty("Content-Type", "application/json");				
			conn.setRequestProperty("Content-Length", ""+URLString.length());
				
            printout = conn.getOutputStream();
            printout.write(URLString.getBytes());
            printout.flush();
            printout.close();

            responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) // success
            {
                input = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String inputLine;

                while ((inputLine = input.readLine()) != null)
                {
                    sbResponse.append(inputLine);
                }
                responseStr = input.readLine();
                input.close();
            }
            responseMsg = conn.getResponseMessage();
            responseStr = sbResponse.toString();
			responseStrArray[0] = responseCode + "";
			responseStrArray[1] = responseMsg;
			responseStrArray[2] = responseStr;

			Logger.log("postURLWA " + responseStrArray[0]+"\t"+responseStrArray[1]+"\t"+responseStrArray[2], "WAPool.java", "WAPool", null, Logger.INFO, groupId);

		}
		catch(Throwable t)
		{
			Logger.log("Error in postURLWA." , "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);

		}
		return responseStrArray;
	}

	
	public String sendInstantWA(String waId,String waTo,String waFrom,String waText,String waProviderId,String waProviderName,String groupId,String userId, String eventId)// change params to arraylist
	{
		this.eventId	= eventId == null ? "" : eventId;
		
		return sendInstantWA(waId,waTo,waFrom,waText,waProviderId,waProviderName,groupId,userId);
	}
	
	public String sendInstantWA(String waId,String waTo,String waFrom,String waText,String waProviderId,String waProviderName,String groupId,String userId)// change params to arraylist
	{
		String URLString = null;
		ArrayList waProviderDtls = new ArrayList();
		//RGUserController rgUser = new RGUserController();

		RGWhatsApp rgWA = new RGWhatsApp();
		String[] responseArr = new String[3];
		String sendFlag="F";
		ArrayList<String> waData = new ArrayList<String>();
		int waResult = -1;
		waTo = waTo.replaceAll("-","");

		try
		{
			waProviderDtls = getWAProviderDtls(waProviderId, waProviderName, groupId);//rgUser
		}
		catch(Throwable t)
		{
			Logger.log("Error in getting wa provider details for wa provider id " + waProviderId, "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);
		}

		if(waProviderDtls != null && waProviderDtls.size() > 0)
		{
			String waPostingURL = ((String[])waProviderDtls.get(0))[3];
			String waUserId = ((String[])waProviderDtls.get(0))[1];
			String waUserPassword = ((String[])waProviderDtls.get(0))[2];
			String waResponseURL = ((String[])waProviderDtls.get(0))[5];
			waProviderId = ((String[])waProviderDtls.get(0))[6];
			waProviderName = ((String[])waProviderDtls.get(0))[0];

			String waUdh = "0";
			String waVersion = "1.2";
			String waCoding = "1";
			String dlr_mask = "19";
			String dlr_url = waResponseURL; //+waId;
			
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			java.util.Date currdt = new java.util.Date();
	
			String datetime = dateFormat.format(currdt);

			if(waProviderName.contains("VALUE_FIRST"))
	        {
				URLString = "{\"@VER\":\"" + RGUtil.urlEncoder(waVersion) + "\",\"USER\":{\"@USERNAME\":\"" + (waUserId) + "\",\"@PASSWORD\":\"" + (waUserPassword) + "\",\"@UNIXTIMESTAMP\":\"" + (datetime) + "\"},\"DLR\":{\"@URL\":\"" + (dlr_url) + "\"},\"SMS\":[{\"@UDH\":\"" + RGUtil.urlEncoder(waUdh) + "\",\"@CODING\":\"" + RGUtil.urlEncoder(waCoding) + "\",\"@TEXT\":\"\",\"@TEMPLATEINFO\":\"" + RGUtil.urlEncoder(waText) + "\",\"@PROPERTY\":\"0\",\"@ID\":\""+ RGUtil.urlEncoder(waId) +"\",\"ADDRESS\":[{\"@FROM\":\"" + RGUtil.urlEncoder(waFrom) + "\",\"@TO\":\"" + RGUtil.urlEncoder(waTo) + "\",\"@SEQ\":\""+RGUtil.urlEncoder(waId)+"\",\"@TAG\":\"20200421\"}]}]}";			
			}

			Logger.log("URLString : " + URLString + "\nwaProviderId :" + waProviderId+ "\nwaProviderName :" + waProviderName, "WAPool.java", "WAPool", null, Logger.INFO, groupId);

			try
			{
				responseArr = postURLWA(waPostingURL,URLString,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error occurred in postURLWA", "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);
			}
		}
		else
		{
			Logger.log("No wa provider details found for wa provider id " + waProviderId +"\twaProviderName:" + waProviderName, "WAPool.java", "WAPool", null, Logger.CRITICAL, groupId);
		}

		if(waProviderName.equalsIgnoreCase("netCORE"))
		{
			String waResultRes = checkWAQueryBackResponse(responseArr[2], groupId);
			
			if("1".equals(waResultRes))
			{
				responseArr[2] = "WASent" + "~" +responseArr[2];
			}
		}
		
		if(responseArr.length > 1 && (responseArr[2].contains("\"GUID\":\"") || responseArr[2].contains("\"ID\":" + waId)))
		{
			sendFlag = "Y";
		}
		else
		{
			sendFlag = "N";
		}

		/* Add in WA Pool with send flag as Sent : Y or Fail : N. This is for audit purpose. */
		try
		{
			waData.add(groupId);			//0 groupId
			waData.add(userId);				//userId
			waData.add(sendFlag);			//sendFlag
			waData.add(waTo);				//waTo
			waData.add(waFrom);				//waFrom
			waData.add(waText);				//msg
			
			if(null != this.eventId)
				waData.add(this.eventId);		//eventId
			else
				waData.add("");				//eventId
			
			waData.add(responseArr[2]==null ? "" :responseArr[2]);		//response
			waData.add(waProviderId);			//waProviderId

			waResult = rgWA.addWAPool(waData);
		}
		catch(Throwable t)
		{
			Logger.log("Error calling addWAPool", "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			sendFlag = null;
			waData = null;
		}

		Logger.log("Response for mobile no " + waTo + " : " + responseArr[0] + " " + responseArr[1] + " " + responseArr[2] + "\nWA pool id : " + waResult, "WAPool.java", "WAPool", null, Logger.INFO,groupId);

		/* WA_pool add End*/

		return sendFlag; //responseArr[2];
	}

	public static String getCharacterDataFromElement(Element e,String groupId) 
	{
		String val = "";
		try
		{
			Node child = e.getFirstChild();
			if (child instanceof CharacterData) 
			{
				CharacterData cd = (CharacterData) child;
				val = cd.getData();
				//return cd.getData();
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error calling getCharacterDataFromElement", "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);
		}
		return val;
	}
	
	public static String checkWAQueryBackResponse(String serviceResponse,String groupId)
	{
		String result = "";

		try 
		{
			DocumentBuilderFactory dbf = RGUtil.getDocumentBuilderFactory();

			DocumentBuilder db = dbf.newDocumentBuilder();
			InputSource is = new InputSource();
			is.setCharacterStream(new StringReader(serviceResponse));

			Document doc = db.parse(is);
			NodeList nodes = doc.getElementsByTagName("MID");

			if (nodes.getLength() > 0)
			{
				Element element = (Element) nodes.item(0);

				try
				{
					result = element.getAttribute("ID").trim();
				}
				catch(Exception ex)
				{
					Logger.log("Error while fetching result", "WAPool.java", "WAPool", ex, Logger.CRITICAL,groupId);
				}
			}
	    }
		catch(Throwable t)
		{
			Logger.log("Error calling checkWAQueryBackResponse", "WAPool.java", "WAPool", t, Logger.CRITICAL,groupId);
		}
		return result; 
	}
	
	/**
	* This method will pick up the all the WA from the WA pool table which are not sent.
	*/	
	public ArrayList getWAData(String groupId)
	{
		ArrayList waVec = null;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT               ");
		query.append("		groupId,		");  
		query.append("		wa_id,			");  
		query.append("		wa_to,			");  
		query.append("		wa_from,		");  
		query.append("		msg,			"); 
		query.append("		waProviderId	"); 
		query.append(" FROM					");
		query.append("		WA_POOL			");
		query.append(" WHERE				");
		query.append("		send_flag = 'N'	");
		query.append(" AND	groupId = ?		");
		
		params.add(groupId); 
		paramTypes.add(0);

		try
		{
			waVec = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			waVec = null;
			Logger.log("Error in getWAData", "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return waVec;
	}	
	
	public ArrayList getWAProviderDtls(String waProvider, String waProviderName, String groupId) 
	{
		ArrayList waVec = null;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		waProviderName,	");  //0
		query.append("		waUserId,			");  
		query.append("		waUserPassword,	"); 
		query.append("		waPostingURL,		");
		query.append("		waTextLength,		"); //4
		query.append("		waResponseURL,		"); //5
		query.append("		waProviderId		"); //6
		query.append(" FROM						");
		query.append("		WAServiceProvider	");
		query.append(" WHERE					");
		query.append("		isActive = 'Y'		");
		
		if(waProvider!=null && !waProvider.equals(""))
		{
			query.append("	AND	waProviderId = ?	");
			params.add(waProvider); 
			paramTypes.add(0);
		}
		else if(waProviderName!=null && !waProviderName.equals(""))
		{
			query.append("	AND	waProviderName = ?	");
			params.add(waProviderName); 
			paramTypes.add(0);
		}

		try
		{
			waVec = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			waVec = null;
			Logger.log("Error in getWAProviderDtls", "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return waVec;
	}
	
	public int updateWAPool(String response,String waId,String flag, String groupId)
	{
		StringBuffer bufferUpd = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		bufferUpd = new StringBuffer();		
		int output = 0 ;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		if(flag.equals("Y"))
		{
			bufferUpd.append(" UPDATE WA_POOL				");
			bufferUpd.append(" SET send_flag = 'Y',			");
			bufferUpd.append("	   response =	?,			");
			bufferUpd.append("	   send_date = " + currentdatetime + "	");
			bufferUpd.append(" WHERE wa_id = ?				");
		}
		else if(flag.equals("F"))
		{
			bufferUpd.append(" UPDATE WA_POOL				");
			bufferUpd.append(" SET send_flag = 'F',			");
			bufferUpd.append("	   response =	?,			");
			bufferUpd.append("	   send_date = " + currentdatetime + "	");
			bufferUpd.append(" WHERE wa_id = ?				");
		}

		params.add(response);
		paramTypes.add(0);
		params.add(waId);
		paramTypes.add(0);
		
		try
		{	
			output = repository.executeQuery(bufferUpd, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("RGUser.java  -->  updateWAPool()  : unable Update the send flags to Y "+  bufferUpd.toString()+ " waId : " + waId, "WAPool.java", "WAPool", t, Logger.CRITICAL, groupId);
		}
		return output;		
	}
	
	/**
	 * This main method is to start the daemon
	 *
	 */
	public static void main(String [] args)
	{
		while(true)
		{
			try
			{
				SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
				java.util.Date currdt = new java.util.Date();

				String datetime = bartDateFormat.format(currdt);

				Logger.log("Daemon started at : " + datetime, "WAPool.java", "WAPool", null, Logger.INFO);

				WAPool wa = new WAPool();
				//GroupController group = new GroupController();

				//ArrayList groupList = group.getActiveGroupList(args[0]);

				//if(groupList != null && groupList.size() > 0)
				//{
					//for(int i=0; i<groupList.size(); i++)
					//{
						//String[] grpArr = (String[])groupList.get(i);

				String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";

				if(!activeGroupIds.equals(""))
				{
					String [] grpArr = activeGroupIds.split(",");
					for(int i=1 ; i < grpArr.length; i++)
					{
						Logger.log(i + " : Daemon Started for Group Id : " + (String)grpArr[i], "WAPool.java", "WAPool", null, Logger.INFO, (String)grpArr[i]);
						wa.generateWA((String)grpArr[i]);
						Logger.log(i + " : Daemon End for Group Id : " + (String)grpArr[i], "WAPool.java", "WAPool", null, Logger.INFO, (String)grpArr[i]);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in starting WA Daemon ", "WAPool.java", "WAPool", t, Logger.CRITICAL);
			}

			//code for delay
			try
			{
				Logger.log("inside delay code()", "WAPool.java", "WAPool", null, Logger.INFO);
				int interval = Integer.parseInt(EnvProperties.getValue("WA_DELAY"));
				Logger.log("inside delay code() interval : " + interval, "WAPool.java", "WAPool", null, Logger.INFO);
				Logger.log("Thread Sleep", "WAPool.java", "WAPool", null, Logger.INFO);

				Thread.sleep(1000*interval);
				Logger.log("Thread Activated", "WAPool.java", "WAPool", null, Logger.INFO);
			}
			catch(Exception e)
			{
				Logger.log("WAPool.java :  main() : Error Exception : ", "WAPool.java", "WAPool", e, Logger.CRITICAL);
			}
			//end code for delay
		}// end of while
	}
}