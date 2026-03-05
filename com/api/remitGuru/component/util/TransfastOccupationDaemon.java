package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONObject;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;



public class TransfastOccupationDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callGetTransfastOccupation(String groupId)
	{
		TransFastIntegrations transInt = new TransFastIntegrations();

		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GET_TRANSFAST_OCCUPATION");
		}
		catch(Exception e)
		{
			Logger.log("GET_TRANSFAST_OCCUPATION() >> Exception in checking Daemon Status groupId : "+groupId, "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("GET_TRANSFAST_OCCUPATION Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			HashMap<String, String> resMap = new HashMap<String, String>();
			
			ArrayList<String> occData = new ArrayList<String>();
			occData.add(groupId);//0
			occData.add("-7");//1
						
			Logger.log("\n  groupId :"+groupId, "TransfastOccupationDaemon.jsp", "TransfastOccupationDaemon", null, Logger.INFO);
						
			try
			{
				resMap = transInt.transfastGetOccupation(occData);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling transfastPurposeIntegration : " , "TransfastOccupationDaemon.jsp", "TransfastOccupationDaemon", t, Logger.CRITICAL);
			}
			Logger.log(" transfastPurposeIntegration  response  :" + resMap , "TransfastOccupationDaemon.jsp", "TransfastOccupationDaemon", null, Logger.INFO);
						
			String apiStatus="F",occupation = "",id ="",name= "",totalCount="";
			int result=-1;
								
			if(resMap != null &&  resMap.size() > 0)
			{
				Logger.log("transfastGetOccupation-size :"+resMap.size(), "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", null, Logger.INFO,groupId);	
							
				apiStatus 	= resMap.get("apiStatus") == null ? "" : resMap.get("apiStatus");
				totalCount 	= resMap.get("totalCount") == null ? "" : resMap.get("totalCount");

							
				if ((!"".equals(apiStatus) && "S".equalsIgnoreCase(apiStatus)) && (null != totalCount && !"".equalsIgnoreCase(totalCount)))
				{
					occupation 	= resMap.get("senderOccupation") == null ? ""  : resMap.get("senderOccupation").trim();
				
					if (null != occupation && !"".equals(occupation) )
					{
						try
						{
							ArrayList transOccupationeData = new ArrayList();
							JSONArray ary1 = new JSONArray(occupation);
							String occList = "";
							for (int i = 0; i < ary1.length(); i++) 
							{
								JSONObject jsonobject1 = ary1.getJSONObject(i);
											
								id	                = Integer.toString(jsonobject1.getInt("Id"));
								name	            = jsonobject1.getString("Name").trim();
											
								if(i == ary1.length() - 1)
								{
									occList = occList + "'"+ id+ "'";		
								}
								else
								{
									occList = occList + "'"+ id+ "',";	
								}	
											
								transOccupationeData = new ArrayList();
											
								transOccupationeData.add(groupId);//0
								transOccupationeData.add(id);//1 
								transOccupationeData.add(name);//2 
								transOccupationeData.add("Y");// 3
								transOccupationeData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); 

								Logger.log(" read JSONData response occupationId :" + id +" name :"+name, "TransfastOccupationDaemon.jsp", "TransfastOccupationDaemon", null, Logger.INFO);
								
								try
								{
									result = addGroupOccupation(transOccupationeData); 
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling addGroupOccupation : " , "TransfastOccupationDaemon.jsp", "TransfastOccupationDaemon", t, Logger.CRITICAL);
								}
								
								Logger.log(" updateResult for Id:"+ id +"::"+ i +" result :"+result, "TransfastOccupationDaemon.jsp", "TransfastOccupationDaemon", null, Logger.INFO);
								
								Logger.log("\n updateResult for Id :"+ id +"::"+ i +" result :"+result, "TransfastOccupationDaemon.jsp", "TransfastOccupationDaemon", null, Logger.INFO);
								
						}
						Logger.log("\n OccupationList  :"+ occList +" groupId :"+groupId, "TransfastOccupationDaemon.jsp", "TransfastOccupationDaemon", null, Logger.INFO);
								
						if(null != occList && !"".equals(occList))
						{
							int inactiveResult		        = -1;
				
							try
							{
								inactiveResult = updateOccupationListStatus(groupId,occList);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updatePurposeListStatus : " , "TransfastOccupationDaemon.jsp", "TransfastOccupationDaemon", t, Logger.CRITICAL);
							}

							Logger.log("\n inactiveResult  :"+ inactiveResult +" groupId :"+groupId, "TransfastOccupationDaemon.jsp", "TransfastOccupationDaemon", null, Logger.INFO);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in reading JSONData response :", "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", t, Logger.CRITICAL);
					}
				}
			}
			Logger.log("Provider Block :"+occupation, "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", null, Logger.INFO,groupId);	
		}
	}
	else
	{
		Logger.log("Check TransfastOccupationDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", null, Logger.INFO, groupId);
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
		
		if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "FircosoftContinuityWrite.java", "FircosoftContinuityWrite", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	

	public int addGroupOccupation(ArrayList occupationData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	
	
		try
		{
			int result = checkOccupationExists(occupationData);
	
			if (result != -9)
			{
				insQry.append(" INSERT INTO Occupation ( ");
				insQry.append("		groupId,					");
				insQry.append("		occupationCode,				");
				insQry.append("		occupationName,				");
				insQry.append("		occupationDesc,				");
				insQry.append("		isActive,					");
				insQry.append("		createdBy,					");
				insQry.append("		createdUlId,					");
				insQry.append("		createdDate ) VALUES (		");
				insQry.append("		?, ?, ? , ? , ? ,'-7',?," + Constants.currentdatetime + " )");
	
				params.add((String)occupationData.get(0));
				paramTypes.add(0);
				params.add((String)occupationData.get(1));
				paramTypes.add(0);
				params.add((String)occupationData.get(2));
				paramTypes.add(0);
				params.add((String)occupationData.get(2));
				paramTypes.add(0);
				params.add((String)occupationData.get(3));
				paramTypes.add(0);
				params.add((String)occupationData.get(4));
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)occupationData.get(0));
	
					Logger.log("addGroupOccupation : "+ insQry.toString() + "\n params :" + params, "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in inner addGroupOccupation", "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupOccupation", "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		
		return insertResult;
	}
	public int checkOccupationExists(ArrayList occInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;
	
		StringBuffer selectRecordQry = new StringBuffer("SELECT occupationCode , occupationName FROM Occupation WHERE groupId = ?  AND occupationCode = ? ");
	
		params.add((String)occInfo.get(0));
		paramTypes.add(0);
		params.add((String)occInfo.get(1));
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,(String)occInfo.get(0));
	
			if(recordData != null && recordData.size() > 0)
			{
				result = -9;
			}
	
			Logger.log("checkOccupationExists : "+selectRecordQry.toString() + "\n recordData :" + recordData.size() + "\n result : " + result + "\n params : " + params, "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkOccupationExists", "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params 				= null;
			paramTypes 			= null;	
			recordData 			= null;
			selectRecordQry 	= null;
		}
	
		return result;
	}

	public int updateOccupationListStatus(String groupId, String occList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;
	
		StringBuffer selectRecordQry = new StringBuffer("update  Occupation set isActive = 'N' WHERE upper(groupId) = upper( ? )  and occupationCode not in ("+occList+") ");
	
		params.add(groupId);
		paramTypes.add(0);
		//params.add(occList);
		//paramTypes.add(0);
		
		try
		{
			result = repository.executeQuery(selectRecordQry, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateOccupationListStatus", "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}
	
		return result;
	}

	
	public static void main(String[] args) 
	{
		TransfastOccupationDaemon daemon = new TransfastOccupationDaemon();	
		daemon.processDeamon();
	}
	
	public void processDeamon()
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
					if("BT".equals((String)grpArr[i])|| "DTBT".equals((String)grpArr[i]) || "DTBU".equals((String)grpArr[i]) || "DTBK".equals((String)grpArr[i]) || "FOL".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastOccupationDaemon transDeamon = new TransfastOccupationDaemon();
					
						transDeamon.callGetTransfastOccupation((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TransfastOccupationDaemon.java", "TransfastOccupationDaemon", t, Logger.CRITICAL);
		}
	}
}
