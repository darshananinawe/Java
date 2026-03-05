package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;


public class GenesysBeneNotAdded4HourDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callGenesysEncDecInsert(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GENESYS_BENE_NOT_ADDED_FOUR_HOUR");
		}
		catch(Exception e)
		{
			Logger.log("GENESYS_BENE_NOT_ADDED_FOUR_HOUR >> Exception in checking Daemon Status groupId : "+groupId, "GenesysBeneNotAdded4HourDaemon.java", "GenesysBeneNotAdded4HourDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("GENESYS_BENE_NOT_ADDED_FOUR_HOUR Daemon() >> Status " + daemonStatus + "Daemon Active " + daemonIsActive, "GenesysBeneNotAdded4HourDaemon.java", "GenesysBeneNotAdded4HourDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList userData = new ArrayList();
			
			try
			{
				userData  = getSenderDtls(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "Error in getSenderDtls() "+t, "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log( "getSenderDtls size : "+userData.size() +" for groupid :"+ groupId, "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", null, Logger.INFO, groupId);
			
			if(userData != null && userData.size() > 0)
			{	
				try
				{
					for(int i=0; i<userData.size(); i++)
					{
						String [] temp	= (String [])userData.get(i);
						
						String firstName 	 		= temp[0] == null ? "" : temp[0];
						String lastName 			= temp[1] == null ? "" : temp[1];
						String mobile 				= temp[2] == null ? "" : temp[2];
						String tncAcceptedDate 	 	= temp[3] == null ? "" : temp[3];
						String userId 				= temp[5] == null ? "" : temp[5];
						String verificationDayDiff 	= temp[6] == null ? "0" : temp[6];
						String receiverCount 		= temp[7] == null ? "0" : temp[7];

						String emailId 	 			= temp[8] == null ? "" : temp[8];
						String kycStatus 			= temp[9] == null ? "" : temp[9];
						String kycRemark 			= temp[10] == null ? "" : temp[10];
						String riskRating 	 		= temp[11] == null ? "" : temp[11];
						String dob 					= temp[12] == null ? "" : temp[12];
						String isMigCustomer 		= temp[13] == null ? "" : temp[13];
						String gender 				= temp[14] == null ? "" : temp[14];
						
						String prevStatus="",prevID="",hydLeadId="";
						
						ArrayList daemonData = new ArrayList();
						ArrayList daemonReqData = new ArrayList();
						daemonReqData.add(groupId);
						daemonReqData.add(userId);
						
						try
						{
							daemonData  = checkRequestTypeExists(daemonReqData);
						}
						catch(Throwable t)
						{	
							Logger.log( "Error in checkRequestTypeExists()  "+t, "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log( " checkRequestTypeExists  size : "+daemonData.size() +" for groupid :"+ groupId, "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", null, Logger.INFO, groupId);
						
						if(daemonData != null && !daemonData.isEmpty())
						{
							String[] temp1 = (String[]) daemonData.get(0);
							prevStatus = temp1[0] == null ? "" : temp1[0];
							prevID = temp1[1] == null ? "" : temp1[1];
							hydLeadId = temp1[2] == null ? "" : temp1[2];
						}
						
						int dayValue = Integer.parseInt(verificationDayDiff);
						int beneCount = Integer.parseInt(receiverCount);


						if (prevStatus == null || "".equals(prevStatus) || "F".equalsIgnoreCase(prevStatus)) 
						{
							if (dayValue>=7 && beneCount == 0 ) 
							{
								String campaignId = "602";

								if (hydLeadId == null || "".equals(hydLeadId))
								{
									DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
									hydLeadId = userId + LocalDateTime.now().format(formatter);
								}

								String hydLeadOwner = "";
								String app_stage = "BENE_NOT_ADDED";

								DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
								String app_start_date = LocalDateTime.now().format(formatter1);
								
								tncAcceptedDate = (tncAcceptedDate != null && !tncAcceptedDate.isEmpty()) ? "YES" : "NO";
								kycRemark = !kycRemark.isEmpty()&&(kycRemark.equalsIgnoreCase("Authenticated")||kycRemark.equalsIgnoreCase("SUCCESS")) ? "AUTHENTICATED" : "FAILED";
								isMigCustomer = (!isMigCustomer.isEmpty() && isMigCustomer.equalsIgnoreCase("Y")) ? "YES" : "NO";

								Integrations integration = new Integrations();
								HashMap<String, String> resMap = new HashMap<String, String>();
								ArrayList<String> occData = new ArrayList<>();
								occData.add(groupId); // 0
								occData.add(userId); // 1
								occData.add(campaignId); // 2
								occData.add(hydLeadId); // 3
								occData.add(hydLeadOwner); // 4
								occData.add(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))); // 5date_of_upload
								occData.add("NA"); // 6
								occData.add(mobile.isEmpty() ? "NA" : mobile); // 7
								occData.add(emailId.isEmpty() ? "NA" : emailId); // 8
								occData.add(app_start_date.isEmpty() ? "NA" : app_start_date); // 9
								occData.add(gender.isEmpty() ? "NA" : gender); // 10
								occData.add(app_stage.isEmpty() ? "NA" : app_stage); // 11
								occData.add(firstName.isEmpty() ? "NA" : firstName); // 12
								occData.add(lastName.isEmpty() ? "NA" : lastName); // 13
								occData.add(dob.isEmpty() ? "NA" : dob); // 14
								occData.add("COMPLETED"); // 15
								occData.add(kycRemark.isEmpty() ? "NA" : kycRemark); // 16
								occData.add(receiverCount.isEmpty() ? "NA" : receiverCount); // 17
								occData.add("NA"); // 18
								occData.add("NA"); // 19
								occData.add(tncAcceptedDate.isEmpty() ? "NA" : tncAcceptedDate); // 20
								occData.add(isMigCustomer.isEmpty() ? "NA" : isMigCustomer); // 21
								occData.add(riskRating.isEmpty() ? "NA" : riskRating); // 22
								occData.add("NA"); // 23


								try 
								{
									resMap = integration.genesysEncDecInsert(occData);
								} 
								catch (Throwable t) {
									Logger.log("ERROR in genesysEncDecInsert","GenesysBeneNotAdded4HourDaemon.jsp","GenesysBeneNotAdded4HourDaemon", t, Logger.CRITICAL);
								}

								Logger.log("genesysEncDecInsert response: " + resMap,"GenesysBeneNotAdded4HourDaemon.jsp", "GenesysBeneNotAdded4HourDaemon",null, Logger.INFO);

								if (null != resMap && resMap.size() > 0)
								{
									String apiStatus = resMap.get("apiStatus") == null ? "": resMap.get("apiStatus");
									Logger.log("genesysEncDecInsert Integration ApiStatus : " + apiStatus,"GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", null, Logger.INFO, groupId);

									ArrayList<String> reqExist = new ArrayList<>();
									reqExist.add(groupId);// 0
									reqExist.add(userId);// 1
									reqExist.add(hydLeadId);// 2
									reqExist.add("Y");// 3 sendStatus
									reqExist.add(apiStatus);// 4 recvStatus
									reqExist.add(prevID);// 5

									try 
									{
										int res = insertGenesysDaemonDtls(reqExist);
										Logger.log("res :" + res + " groupId :" + groupId,"GenesysBeneNotAdded4HourDaemon.jsp","GenesysBeneNotAdded4HourDaemon", null, Logger.INFO);
									} 
									catch (Throwable t)
									{
										Logger.log("ERROR in insertGenesysDaemonDtls","GenesysBeneNotAdded4HourDaemon.jsp","GenesysBeneNotAdded4HourDaemon", t, Logger.CRITICAL);
									}
								}
							} 
							else
							{
								Logger.log("dayValue: " + dayValue + " beneCount: " + beneCount + " For userId: "+ userId,"GenesysBeneNotAdded4HourDaemon.java", "GenesysBeneNotAdded4HourDaemon", null,Logger.INFO, groupId);
							}
						} 
						else 
						{
							Logger.log("prevStatus :" + prevStatus + " userId :" + userId,"GenesysBeneNotAdded4HourDaemon.jsp", "GenesysBeneNotAdded4HourDaemon", null,Logger.INFO);
						}
					}
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error "+t, "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", t, Logger.CRITICAL, groupId);
				}
			}
			Logger.log("End Of Deamon : "+userData.size(), "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check GenesysBeneNotAdded4HourDaemon Daemon Status :" + daemonStatus+": Active :" + daemonIsActive, "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", null, Logger.INFO, groupId);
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
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", t, Logger.CRITICAL, groupId);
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					GenesysBeneNotAdded4HourDaemon genesysDaemon = new GenesysBeneNotAdded4HourDaemon();
					
					genesysDaemon.callGenesysEncDecInsert((String)grpArr[i]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", t, Logger.CRITICAL);
		}
	}
	
	public ArrayList getSenderDtls(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append("SELECT 						");
		query.append("    b.firstName, 				");
		query.append("    b.lastName, 				");
		query.append("    b.mobile, 				");
		query.append("    b.tncAcceptedDate, 		");
		query.append("    b.registrationDate, 		");
		query.append("    b.userId, 				");
		query.append("    DATEDIFF(DAY, a.verificationUpdatedDate, GETDATE()) AS dayDiff, ");
		query.append("    ( 						");
		query.append("        SELECT COUNT(c.nickname) ");
		query.append("        FROM Receiver c 		");
		query.append("        WHERE c.userId = b.userId ");
		query.append("    ) AS receiverCount 	,	");
		query.append("    b.emailId, 				");//8
		query.append("    a.kycStatus, 				");
		query.append("    a.experianStatus, 		");
		query.append("    a.riskRating	,			");
		query.append("    c.dob, 					");
		query.append("    c.isMigCustomer, 			");
		query.append("    c.gender					");
		query.append("FROM 							");
		query.append("    Sender b 					");
		query.append("JOIN 							");
		query.append("    SenderKYCDetails a ON a.userId = b.userId ");
		query.append("JOIN 							");
		query.append("    UserMaster c ON c.userId = b.userId		");
		query.append("WHERE 						");
		query.append("    b.groupId = ? 			");
		query.append("    AND a.verificationStatus = 'SUCCESS'");

		params.add(groupId); 
		paramTypes.add(0);

		try
		{
			Logger.log("getSenderDtls query : "+query + "\n params : "+params, "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderDtls", "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		RGUtil.decryptRowData(result, 0,1,2,8,12);
		return result;
	}
	
	public int insertGenesysDaemonDtls(ArrayList genesysData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer insQry             = new StringBuffer();
		int insertResult                = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) genesysData.get(0));
	
		try 
		{
		    insQry.append("IF EXISTS (SELECT userId FROM GenesysDaemonDtls WHERE groupId = ? AND userId = ? AND applicationStage = 'BENE_NOT_ADDED') ");
		    insQry.append("BEGIN 							");
		    insQry.append("    UPDATE GenesysDaemonDtls 	");
		    insQry.append("    SET 							");
		    insQry.append("        recvStatus   = ?, 		");
		    insQry.append("        updatedDate  = GETDATE(),");
		    insQry.append("        updatedUlId  = '-33', 	");
		    insQry.append("        updatedBy    = '-7' 		");
		    insQry.append("    WHERE groupId = ? 			");
		    insQry.append("      AND userId = ? 			");
		    insQry.append("      AND applicationStage = 'BENE_NOT_ADDED' ");
		    insQry.append("      AND gsdId = ? 				");
		    insQry.append("END 								");
		    insQry.append("ELSE 							");
		    insQry.append("BEGIN 							");
		    insQry.append("    INSERT INTO GenesysDaemonDtls ( ");
		    insQry.append("        groupId,         "); // 0
		    insQry.append("        userId,         "); // 1
		    insQry.append("        hydLeadId,       "); // 2
		    insQry.append("        applicationStage,"); // constant 'BENE_NOT_ADDED'
		    insQry.append("        schedulerFreq,   "); // constant '4_HOUR'
		    insQry.append("        sendStatus,      "); // 3
		    insQry.append("        recvStatus,      "); // 4 
		    insQry.append("        createdBy,       ");
		    insQry.append("        createdDate,     ");
		    insQry.append("        createdUlId      ");
		    insQry.append("    ) VALUES ( 			");
		    insQry.append("        ?, ?, ?, 		");
		    insQry.append("        'BENE_NOT_ADDED', ");
		    insQry.append("        '4_HOUR', 		");
		    insQry.append("        ?, ?, 			");
		    insQry.append("        '-7', 			");
		    insQry.append("        GETDATE(), 		");
		    insQry.append("        '-33' 			");
		    insQry.append("    ) 					");
		    insQry.append("END 						");
	
		    // For IF EXISTS + UPDATE
		    params.add((String) genesysData.get(0)); // groupId
		    paramTypes.add(0);
		    params.add((String) genesysData.get(1)); // userId
		    paramTypes.add(0);
		    
		    params.add((String) genesysData.get(4)); // recvStatus
		    paramTypes.add(0);
		    params.add((String) genesysData.get(0)); // groupId (WHERE)
		    paramTypes.add(0);
		    params.add((String) genesysData.get(1)); // userId (WHERE)
		    paramTypes.add(0);
		    params.add((String) genesysData.get(5)); // gsdId (WHERE)
		    paramTypes.add(0);
	
		    // For ELSE + INSERT
		    params.add((String) genesysData.get(0)); // groupId
		    paramTypes.add(0);
		    params.add((String) genesysData.get(1)); // userId
		    paramTypes.add(0);
		    params.add((String) genesysData.get(2)); // hydLeadId
		    paramTypes.add(0);
		    params.add((String) genesysData.get(3)); // sendStatus ("Y")
		    paramTypes.add(0);
		    params.add((String) genesysData.get(4)); // recvStatus
		    paramTypes.add(0);
	
		    try 
		    {
		       insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) genesysData.get(0));
		    } 
		    catch (Throwable t)
		    {
		        Logger.log("Error in inner insertGenesysDaemonDtls", "GenesysBeneNotAdded4HourDaemon.java", "GenesysBeneNotAdded4HourDaemon", t, Logger.CRITICAL, (String) genesysData.get(0));
		        insertResult = -1;
		    }
		} 
		catch (Throwable t) 
		{
		    Logger.log("Error in outer insertGenesysDaemonDtls", "GenesysBeneNotAdded4HourDaemon.java", "GenesysBeneNotAdded4HourDaemon", t, Logger.CRITICAL, (String) genesysData.get(0));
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

	public ArrayList checkRequestTypeExists(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		
		query.append(" SELECT					");					
		query.append("		recvStatus,			");//0
		query.append("		gsdId,				");//1
		query.append("		hydLeadId			");//2
		query.append(" FROM						");  
		query.append("		GenesysDaemonDtls	");  
		query.append(" WHERE					");	
		query.append("	groupId = ? AND userId=? AND  applicationStage='BENE_NOT_ADDED' ");
		
		params.add((String) reqData.get(0));
		paramTypes.add(0);
		params.add((String) reqData.get(1));
		paramTypes.add(0);

		try
		{
			Logger.log("checkRequestTypeExists query : "+query + "\n params : "+params, "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", null, Logger.INFO,(String) reqData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String) reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkRequestTypeExists", "GenesysBeneNotAdded4HourDaemon.java","GenesysBeneNotAdded4HourDaemon", t, Logger.CRITICAL,(String) reqData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
}
