package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.web.controller.SQLRepositoryController;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class CarApiDeamon 
{
	
	SQLRepositoryController repository;
	
	public CarApiDeamon()
	{
		repository = new SQLRepositoryController();
	}
	
	public void proccessCarApiDeamon(String groupId)
	{
		
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "CAR_INTEGRATION_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("CAR_INTEGRATION_DAEMON  () >> Exception in checking Daemon Status groupId : "+groupId, "CarApiDeamon.java","CarApiDeamon", e, Logger.CRITICAL, groupId);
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

		Logger.log("CAR_INTEGRATION_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "CarApiDeamon.java","CarApiDeamon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			try
			{
				SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
				java.util.Date currdt = new java.util.Date();
				String datetime = bartDateFormat.format(currdt);
				
				Logger.log("Daemon started at :" + datetime+": for groupId : "+groupId, "CarApiDeamon.java", "CarApiDeamon", null, Logger.INFO, groupId);
				
				try
				{
					ArrayList<String[]> senderList = new ArrayList<String[]>();
					
					try
					{
						senderList = getSenderList(groupId);
					}
					catch(Throwable t)
					{
						Logger.log("Error in CarApiDeamon for groupId :"+groupId+":", "CarApiDeamon.java", "CarApiDeamon", t, Logger.CRITICAL, groupId);
					}
					
					if(null != senderList && senderList.size() >0)
					{
						for(int s=0; s < senderList.size(); s++)
						{
							String temp[] = (String[]) senderList.get(s);
							
							String userId 			= temp[1] == null ? "" : temp[1];
							String carStatus 		= temp[2] == null ? "" : temp[2];
							
							Logger.log("Car data for userId :"+userId+": carStatus :"+carStatus, "CarApiDeamon.java", "CarApiDeamon", null, Logger.INFO, groupId);
							
							//if("P".equals(carStatus) || ("F".equals(carStatus) && !"".equals(carResultCode)))
							//{
								HashMap<String,String> respMap = null;
								Integrations intg = new Integrations();
								try
								{
									respMap = intg.CARIntegration2(groupId, userId);
								}
								catch(Throwable t)
								{
									Logger.log("Error while calling carIntegration for groupId :"+groupId+": and userId :"+userId+":", "CarApiDeamon.java", "CarApiDeamon", t, Logger.CRITICAL, groupId);
								}
								
								Logger.log("respMap "+respMap+" for userId :"+userId, "CarApiDeamon.java", "CarApiDeamon", null, Logger.INFO, groupId);
								
								if(null != respMap && respMap.size() > 0)
								{
									String memSeqno = respMap.get("memSeqno")  == null ? "" : respMap.get("memSeqno");
									String memIdnum = respMap.get("memIdnum")  == null ? "" : respMap.get("memIdnum");
									String apiStatus = respMap.get("apiStatus") == null ? "" : respMap.get("apiStatus");
									
									int updResult = updateSenderCarStatus(groupId, userId, apiStatus,memIdnum,memSeqno);
									
									Logger.log("Car integration updated for userId :"+userId+": updResult :"+updResult+":", "CarApiDeamon.java", "CarApiDeamon", null, Logger.INFO, groupId);
								}
							//}
						}
					}
					else
					{
						Logger.log("NO sender data found to submit to CAR for groupId :"+groupId+":", "CarApiDeamon.java", "CarApiDeamon", null, Logger.INFO, groupId);
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in CarApiDeamon for groupId :"+groupId+":", "CarApiDeamon.java", "CarApiDeamon", t, Logger.CRITICAL, groupId);
				}
				Logger.log("Daemon for groupId :"+groupId+": stopped at :" + datetime+":", "CarApiDeamon.java", "CarApiDeamon", null, Logger.INFO, groupId);
				
			}
			catch(Throwable t)
			{
				Logger.log("Error in CarApiDeamon:", "CarApiDeamon.java", "CarApiDeamon", t, Logger.CRITICAL, groupId);
			}
		}
		else
		{
			Logger.log("Check CarApiDeamon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "CarApiDeamon.java","CarApiDeamon", null, Logger.INFO, groupId);
		}
	}
	
	public ArrayList<String[]> getSenderList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
	
		//to add result code for failure
		query.append(" SELECT						  ");
		query.append("		a.groupId,			      "); 
		query.append("		a.userId,				  ");
		query.append("		b.carStatus,			  ");
		query.append("		b.carResultCode			  ");
		query.append(" FROM							  ");
		query.append("		Sender a,SenderDataLinkDetails b ");
		query.append(" WHERE					      ");
		query.append("		a.groupId = ?			  ");
		query.append(" AND	b.carStatus in ('P','F')  ");	
		query.append(" AND	a.groupId = b.groupId	  ");
		query.append(" AND	a.userId = b.userId		  ");
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			Logger.log("getSenderList"+query+": result :"+result.size(), "CarApiDeamon.java", "CarApiDeamon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderList", "CarApiDeamon.java", "CarApiDeamon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public int updateSenderCarStatus(String groupId, String userId, String apiStatus, String memIdnum, String memSeqno)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult    			= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			updQry.append(" UPDATE SenderDataLinkDetails SET 	");
			updQry.append("		CARStatus	= ?,      			");	
			updQry.append("		memIdnum 	= ?,      			");	
			updQry.append("		memSeqno 	= ?,      			");	
			updQry.append("		updatedBy	= '-7',				");
			updQry.append("		updatedUlId	= '-33',			");
			updQry.append("		updatedDate	= "+currentdatetime+" ");
			updQry.append(" WHERE							  	");
			updQry.append("		groupId	      = ?       		");
			updQry.append("	AND	userId	      = ?       		");
			
			params.add(apiStatus);
			paramTypes.add(0);
			params.add(memIdnum);
			paramTypes.add(0);
			params.add(memSeqno);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateSenderCarStatus", "CarApiDeamon.java", "CarApiDeamon", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			updQry      = null;
		}

		return updateResult;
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
			Logger.log("Error in checkDaemonStatus", "CarApiDeamon.java","CarApiDeamon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
}