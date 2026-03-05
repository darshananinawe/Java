package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONObject;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;



public class TransfastSourceOfFundDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callGetTransfastSourceOfFund(String groupId)
	{
		TransFastIntegrations transInt = new TransFastIntegrations();

		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GET_TRANSFAST_SOURCEOFFUND");
		}
		catch(Exception e)
		{
			Logger.log("GET_TRANSFAST_SOURCEOFFUND() >> Exception in checking Daemon Status groupId : "+groupId, "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("GET_TRANSFAST_SOURCEOFFUND Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			HashMap<String, String> resMap = new HashMap<String, String>();
			
			ArrayList<String> occData = new ArrayList<String>();
			occData.add(groupId);//0
			occData.add("-7");//1
						
			Logger.log("\n  groupId :"+groupId, "TransfastSourceOfFundDaemon.jsp", "TransfastSourceOfFundDaemon", null, Logger.INFO);
						
			try
			{
				resMap = transInt.transfastGetSourceOfFunds(occData);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling transfastPurposeIntegration : " , "TransfastSourceOfFundDaemon.jsp", "TransfastSourceOfFundDaemon", t, Logger.CRITICAL);
			}
			Logger.log(" transfastPurposeIntegration  response  :" + resMap , "TransfastSourceOfFundDaemon.jsp", "TransfastSourceOfFundDaemon", null, Logger.INFO);
						
			String apiStatus="F",sourceOfFund = "",id ="",name= "",totalCount="";
			int result=-1;
								
			if(resMap != null &&  resMap.size() > 0)
			{
				Logger.log("transfastGetsourceOfFund-size :"+resMap.size(), "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", null, Logger.INFO,groupId);	
							
				apiStatus 	= resMap.get("apiStatus") == null ? "" : resMap.get("apiStatus");
				totalCount 	= resMap.get("totalCount") == null ? "" : resMap.get("totalCount");

							
				if ((!"".equals(apiStatus) && "S".equalsIgnoreCase(apiStatus)) && (null != totalCount && !"".equalsIgnoreCase(totalCount)))
				{
					sourceOfFund 	= resMap.get("sourceOfFunds") == null ? ""  : resMap.get("sourceOfFunds").trim();
				
					if (null != sourceOfFund && !"".equals(sourceOfFund) )
					{
						try
						{
							ArrayList transsourceOfFundeData = new ArrayList();
							JSONArray ary1 = new JSONArray(sourceOfFund);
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
											
								transsourceOfFundeData = new ArrayList();
											
								transsourceOfFundeData.add(groupId);//0
								transsourceOfFundeData.add(id);//1 
								transsourceOfFundeData.add(name);//2 
								transsourceOfFundeData.add("Y");// 3
								transsourceOfFundeData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); 

								Logger.log(" read JSONData response sourceOfFundId :" + id +" name :"+name, "TransfastSourceOfFundDaemon.jsp", "TransfastSourceOfFundDaemon", null, Logger.INFO);
								
								try
								{
									result = addGroupsourceOfFund(transsourceOfFundeData); 
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling addGroupsourceOfFund : " , "TransfastSourceOfFundDaemon.jsp", "TransfastSourceOfFundDaemon", t, Logger.CRITICAL);
								}
								
								Logger.log(" updateResult for Id:"+ id +"::"+ i +" result :"+result, "TransfastSourceOfFundDaemon.jsp", "TransfastSourceOfFundDaemon", null, Logger.INFO);
								
								Logger.log("\n updateResult for Id :"+ id +"::"+ i +" result :"+result, "TransfastSourceOfFundDaemon.jsp", "TransfastSourceOfFundDaemon", null, Logger.INFO);
								
						}
						Logger.log("\n sourceOfFundList  :"+ occList +" groupId :"+groupId, "TransfastSourceOfFundDaemon.jsp", "TransfastSourceOfFundDaemon", null, Logger.INFO);
								
						if(null != occList && !"".equals(occList))
						{
							int inactiveResult		        = -1;
				
							try
							{
								inactiveResult = updatesourceOfFundListStatus(groupId,occList);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updatePurposeListStatus : " , "TransfastSourceOfFundDaemon.jsp", "TransfastSourceOfFundDaemon", t, Logger.CRITICAL);
							}

							Logger.log("\n inactiveResult  :"+ inactiveResult +" groupId :"+groupId, "TransfastSourceOfFundDaemon.jsp", "TransfastSourceOfFundDaemon", null, Logger.INFO);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in reading JSONData response :", "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", t, Logger.CRITICAL);
					}
				}
			}
			Logger.log("Provider Block :"+sourceOfFund, "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", null, Logger.INFO,groupId);	
		}
	}
	else
	{
		Logger.log("Check TransfastSourceOfFundDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	

	public int addGroupsourceOfFund(ArrayList sourceOfFundData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	
	
		try
		{
			int result = checkSourceOfFundExists(sourceOfFundData);
	
			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupSourceOfFund ( ");
				insQry.append("		groupId,					");
				insQry.append("		sourceOfFund,				");
				insQry.append("		displayName,				");
				insQry.append("		displayOrder,				");
				insQry.append("		isActive,					");
				insQry.append("		createdBy,					");
				insQry.append("		createdUlId,				");
				insQry.append("		createdDate ) VALUES (		");
				insQry.append("		?, ?, ? , ?, ? ,'-7',?," + Constants.currentdatetime + " )");
	
				params.add((String)sourceOfFundData.get(0));
				paramTypes.add(0);
				params.add((String)sourceOfFundData.get(1));
				paramTypes.add(0);
				params.add((String)sourceOfFundData.get(2));
				paramTypes.add(0);
				params.add((String)sourceOfFundData.get(1));
				paramTypes.add(0);
				params.add((String)sourceOfFundData.get(3));
				paramTypes.add(0);
				params.add((String)sourceOfFundData.get(4));
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)sourceOfFundData.get(0));
	
					Logger.log("addGroupOccupation : "+ insQry.toString() + "\n params :" + params, "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in inner addGroupOccupation", "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", t, Logger.CRITICAL);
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
			Logger.log("Error in addGroupOccupation", "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", t, Logger.CRITICAL);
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
	public int checkSourceOfFundExists(ArrayList occInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;
	
		StringBuffer selectRecordQry = new StringBuffer("SELECT sourceOfFund,displayName  FROM GroupSourceOfFund WHERE groupId = ?  AND sourceOfFund = ? ");
	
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
	
			Logger.log("checkSourceOfFundExists : "+selectRecordQry.toString() + "\n recordData :" + recordData.size() + "\n result : " + result + "\n params : " + params, "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkOccupationExists", "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", t, Logger.CRITICAL);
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

	public int updatesourceOfFundListStatus(String groupId, String occList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;
	
		StringBuffer selectRecordQry = new StringBuffer("update  GroupSourceOfFund set isActive = 'N' WHERE upper(groupId) = upper( ? )  and sourceOfFund not in ("+occList+") ");
	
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
			Logger.log("Error in updateOccupationListStatus", "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", t, Logger.CRITICAL, groupId);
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
		TransfastSourceOfFundDaemon daemon = new TransfastSourceOfFundDaemon();	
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
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastSourceOfFundDaemon transDeamon = new TransfastSourceOfFundDaemon();
					
						transDeamon.callGetTransfastSourceOfFund((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TransfastSourceOfFundDaemon.java", "TransfastSourceOfFundDaemon", t, Logger.CRITICAL);
		}
	}
}
