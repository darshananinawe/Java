
package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;

public class DownloadYodleeProviderIdsDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	public int updateYodleeProviderDtls(ArrayList txnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		ArrayList providerId 			= new ArrayList();
		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		providerId = checkProviderExist((String)txnData.get(0),(String)txnData.get(2),(String)txnData.get(11));
		
		if(providerId != null && providerId.size() > 0)
		{
			
			try
			{		
				updQry.append(" UPDATE yodleeProviderIdMaster  SET ");
				updQry.append(" priority          =? ,   		   ");//3
				updQry.append(" bankName	      =? ,  		   ");//4
				updQry.append(" loginUrl          =? ,   		   ");//5
				updQry.append(" baseUrl           =? ,   		   ");//6
				updQry.append(" favicon           =? ,   		   ");//7
				updQry.append(" logo              =? ,   		   ");//8
				updQry.append(" status            =? ,   		   ");//9
				updQry.append(" isConsentRequired  =? ,   		    ");//10
				updQry.append("	updatedBy          = ?,			    ");//1
				updQry.append("	updatedDate        = " + currentdatetime +" , ");
				updQry.append("	updatedUlId        = ?       	    ");//12
				updQry.append(" WHERE  							    ");
				updQry.append(" groupId            = ?  AND		    ");//0
				updQry.append(" providerId         = ?	AND			");//2
				updQry.append(" countryCode        = ?				");//11
			
				params.add((String)txnData.get(3));
				paramTypes.add(0);
				params.add((String)txnData.get(4));
				paramTypes.add(0);
				params.add((String)txnData.get(5));
				paramTypes.add(0);
				params.add((String)txnData.get(6));
				paramTypes.add(0);	
				params.add((String)txnData.get(7));
				paramTypes.add(0);
				params.add((String)txnData.get(8));
				paramTypes.add(0);
				params.add((String)txnData.get(9));
				paramTypes.add(0);
				params.add((String)txnData.get(10));
				paramTypes.add(0);
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(12));
				paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(2));
				paramTypes.add(0);
				params.add((String)txnData.get(11));
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(updQry, params, paramTypes, (String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in UPDATE yodleeProviderIdMaster  inner catch", "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", t, Logger.CRITICAL,(String)txnData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in UPDATE yodleeProviderIdMaster ", "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
				insertResult = -1;
			}
			finally
			{	
				insQry	   = null;
				params     = null;
				paramTypes = null;
			}
		}
		else 
		{
			try
			{		
				insQry.append(" INSERT INTO yodleeProviderIdMaster (   ");
				insQry.append(" groupId        ,   		 	");//0
				insQry.append(" userId        ,   		 	");//1
				insQry.append(" providerId  ,   		 	");//2
				insQry.append(" priority  ,   	         	");//3
				insQry.append(" bankName  ,   			 	");//4
				insQry.append(" loginUrl	 ,   		 	");//5
				insQry.append(" baseUrl  ,   			 	");//6
				insQry.append(" favicon  ,   			 	");//7
				insQry.append(" logo  ,   			     	");//8
				insQry.append(" status  ,   			 	");//9
				insQry.append(" isConsentRequired  ,     	");//10
				insQry.append(" countryCode  ,     			");//11
				insQry.append("	createdBy,				 	");//1	
				insQry.append("	createdDate,				");
				insQry.append("	createdUlId   ,            	");//12
				insQry.append("	displayOrder  ,             ");//13
				insQry.append("	retryAttApplicable  ,		");//14
				insQry.append("	maxRetryAttempt  ,			");//15
				insQry.append("	last4digitFlag  )	VALUES	(	");//16
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,							");//2
				insQry.append("		      ?,							");//3
				insQry.append("		      ?,			    			");//4
				insQry.append("		      ?,			    			");//5
				insQry.append("		      ?,			    			");//6
				insQry.append("		      ?,			    			");//7
				insQry.append("		      ?,							");//8
				insQry.append("		      ?,							");//9
				insQry.append("		      ?,			    			");//10
				insQry.append("		      ?,			    			");//11
				insQry.append("		      ?,							");//1
				insQry.append("		 " + currentdatetime +" ,			");
				insQry.append("		      ?,							");//12
				insQry.append("		      ?,							");//13
				insQry.append("		      'Y',							");//14
				insQry.append("		      '3',							");//15
				insQry.append("		      ?)							");//16

				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(2));
				paramTypes.add(0);
				params.add((String)txnData.get(3));
				paramTypes.add(0);
				params.add((String)txnData.get(4));
				paramTypes.add(0);
				params.add((String)txnData.get(5));
				paramTypes.add(0);
				params.add((String)txnData.get(6));
				paramTypes.add(0);	
				params.add((String)txnData.get(7));
				paramTypes.add(0);
				params.add((String)txnData.get(8));
				paramTypes.add(0);
				params.add((String)txnData.get(9));
				paramTypes.add(0);
				params.add((String)txnData.get(10));
				paramTypes.add(0);
				params.add((String)txnData.get(11));
				paramTypes.add(0);
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(12));
				paramTypes.add(0);
				params.add((String)txnData.get(13));
				paramTypes.add(0);
				params.add((String)txnData.get(14));
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertdownloadYodleeProviderId inner catch", "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", t, Logger.CRITICAL,(String)txnData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertdownloadYodleeProviderId", "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
				insertResult = -1;
			}
			finally
			{	
				insQry	   = null;
				params     = null;
				paramTypes = null;
			}
		}
		return insertResult;
	}
	
	public ArrayList checkProviderExist(String groupId,String providerId,String CountryCode)
	{

		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		com.api.remitGuru.component.util.dao.SQLRepository repository	= new com.api.remitGuru.component.util.dao.SQLRepository()	;

		try
		{
			selectQry.append("SELECT groupId,providerId FROM  yodleeProviderIdMaster  where providerId=? AND groupId= ?  AND countryCode = ?");
			
			params.add(providerId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(CountryCode);
			paramTypes.add(0);
									
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in checkProviderExist execute query", "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkProviderExist ", "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	
	}
	
	public void downloadYodleeProviderId(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N",achId="";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "DOWNLOAD_PROVIDER_IDS");
		}
		catch(Exception e)
		{
			Logger.log("DOWNLOAD_PROVIDER_IDS >> Exception in checking Daemon Status groupId : "+groupId, "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", e, Logger.CRITICAL, groupId);
		}

		if(daemonResult != null && daemonResult.size() > 0)
		{
			for(int i=0; i < daemonResult.size(); i++)
			{
				String temp[] = (String [])daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}
		
		Logger.log("DOWNLOAD_PROVIDER_IDS >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			YodleeIntegration ydInt = new YodleeIntegration();
			HashMap<String, String> providerIdResp = new HashMap<>();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			userData.add("-7");
			userData.add("-7");

			try
			{
				providerIdResp  = ydInt.YodleeProviderIdsIntegration(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getYodleeProviderIdsIntegration  : ", "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", t, Logger.CRITICAL,groupId);
			}
			
			String apiStatus="F",priority = "",id ="",name= "",loginUrl= "",countryCode="";
			String baseUrl = "",favicon = "",logo= "",isConsentRequired= "",provider= "",status= "";
			
			if(providerIdResp != null &&  providerIdResp.size() > 0)
			{
				Logger.log("getYodleeProviderIdsIntegration-size :"+providerIdResp.size(), "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", null, Logger.INFO,groupId);	
				
				apiStatus 	= providerIdResp.get("status") == null ? "" : providerIdResp.get("status");
				
				if (!"".equals(apiStatus) && "S".equalsIgnoreCase(apiStatus))
				{
					provider 	= providerIdResp.get("response") == null ? ""  : providerIdResp.get("response").trim();
				}
				
				Logger.log("Provider Block :"+provider, "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", null, Logger.INFO,groupId);	

				if (null != provider && !"".equals(provider))
				{
					try 
					{
						JSONArray ary1 = new JSONArray(provider);
					
						for (int j = 0; j < ary1.length(); j++) 
						{
							JSONObject jsonobject1 = ary1.getJSONObject(j);
							
							priority 		    = jsonobject1.getString("PRIORITY").trim();
							id	                = Integer.toString(jsonobject1.getInt("id"));
							name	            = jsonobject1.getString("name").trim();
							loginUrl 		    = jsonobject1.getString("loginUrl").trim();
							baseUrl        	    = jsonobject1.getString("baseUrl").trim();
							favicon	            = jsonobject1.getString("favicon").trim();
							logo 			    = jsonobject1.getString("logo").trim();
							status	            = jsonobject1.getString("status").trim();
							countryCode	        = jsonobject1.getString("countryISOCode").trim();
							isConsentRequired	= Boolean.toString(jsonobject1.getBoolean("isConsentRequired"));
							
							int updResult=-1;
							
							if (null != id && !"".equals(id) && null != countryCode && !"".equals(countryCode))
							{
								ArrayList upData = new ArrayList();
								upData.add(groupId);//0
								upData.add("-7");//1
								upData.add(id);//2
								upData.add(priority);//3
								upData.add(name);//4
								upData.add(loginUrl);//5
								upData.add(baseUrl);//6
								upData.add(favicon);//7
								upData.add(logo);//8
								upData.add(status);//9
								upData.add(isConsentRequired);//10
								upData.add(countryCode);//11
								upData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//12
								upData.add("999");//13 DisplayOrder
								upData.add("N");//14 last4DigitFlag
								
								try
								{
									updResult = updateYodleeProviderDtls(upData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateYodleeProviderDtls " , "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("UpdateYodleeProviderDtls for providerId : "+id+",updResult:"+updResult, "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", null, Logger.INFO,groupId);
							}
						}
					} 
					catch (JSONException t) 
					{
						Logger.log("Error while calling parseTUResponse debitParty", "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", t, Logger.CRITICAL, groupId);
					}
					
				}
				else
				{
					Logger.log("getYodleeProviderIdsIntegration not Found Provider Block", "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", null, Logger.INFO,groupId);	
				}
			}
			else
			{
				Logger.log("getYodleeProviderIdsIntegration-size : Records Not Found"+providerIdResp.size(), "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", null, Logger.INFO,groupId);	
			}
		}
		else
		{
			Logger.log("downloadYodleeProviderId Daemon not Active:" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", null, Logger.INFO, groupId);
		}
	}
	
	public ArrayList checkDaemonStatus(String groupId, String daemonName)
	{
		ArrayList daemonResult   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");
		
		if(!"ORACLE".equals(repository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");
		
		query.append(" WHERE				");
		query.append(" 		groupId = ?		");
		query.append(" 	AND	daemonName = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(daemonName);
		paramTypes.add(0);

		try
		{
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "DownloadYodleeProviderIdsDaemon.java", "DownloadYodleeProviderIdsDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public static void main(String[] args) 
	{
		DownloadYodleeProviderIdsDaemon daemon = new DownloadYodleeProviderIdsDaemon();
		daemon.processDaemon();
	}

	public void processDaemon()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					if("BT".equals(((String)grpArr[i])) || "IUS".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "DownloadYodleeProviderIdsDaemon.java","DownloadYodleeProviderIdsDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						DownloadYodleeProviderIdsDaemon downRevTxn = new DownloadYodleeProviderIdsDaemon();
					
						downRevTxn.downloadYodleeProviderId((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "DownloadYodleeProviderIdsDaemon.java","DownloadYodleeProviderIdsDaemon", t, Logger.CRITICAL);
		}
	}
}


