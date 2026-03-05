package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;


public class GenesysKYCIncomplete4HourDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callGenesysEncDecInsert(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GENESYS_KYC_INCOMPLETE_FOUR_HOUR");
		}
		catch(Exception e)
		{
			Logger.log("GENESYS_KYC_INCOMPLETE_FOUR_HOUR >> Exception in checking Daemon Status groupId : "+groupId, "GenesysKYCIncomplete4HourDaemon.java", "GenesysKYCIncomplete4HourDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("GENESYS_KYC_INCOMPLETE_FOUR_HOUR Daemon() >> Status " + daemonStatus + "Daemon Active " + daemonIsActive, "GenesysKYCIncomplete4HourDaemon.java", "GenesysKYCIncomplete4HourDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList userData = new ArrayList();
			
			try
			{
				userData  = getSenderKYCDtls(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "Error in getSenderKYCDtls() "+t, "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log( "getSenderKYCDtls userData size : "+userData.size() +" for groupid :"+ groupId, "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", null, Logger.INFO, groupId);
			
			if(userData != null && userData.size() > 0)
			{	
				try
				{
					for(int i=0; i<userData.size(); i++)
					{
						String [] temp	= (String [])userData.get(i);
						
						String kycStatus 	 	= temp[0] == null ? "" : temp[0];
						String experianStatus 	= temp[1] == null ? "" : temp[1];
						String tncDate 			= temp[2] == null ? "" : temp[2];
						String userId 	 		= temp[3] == null ? "" : temp[3];
						String emailId			= temp[4] == null ? "" : temp[4];
						String experianReason 	= temp[5] == null ? "" : temp[5];
						String mobile 	 	 	= temp[6] == null ? "" : temp[6];
						String firstName 	 	= temp[7] == null ? "" : temp[7];
						String lastName 	 	= temp[8] == null ? "" : temp[8];
						String dob 			 	= temp[9] == null ? "" : temp[9];
						String isMigCustomer 	= temp[10] == null ? "" : temp[10];
						String gender 		 	= temp[11] == null ? "" : temp[11];
						String riskRating 	 	= temp[12] == null ? "" : temp[12];
						String receiverCount    = temp[13] == null ? "" : temp[13];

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
							Logger.log( "Error in checkRequestTypeExists()  "+t, "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log( " checkRequestTypeExists  size : "+daemonData.size() +" for groupid :"+ groupId, "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", null, Logger.INFO, groupId);
						
						if(daemonData != null && !daemonData.isEmpty())
						{
							String[] temp1 = (String[]) daemonData.get(0);
							prevStatus = temp1[0] == null ? "" : temp1[0];
							prevID = temp1[1] == null ? "" : temp1[1];
							hydLeadId = temp1[2] == null ? "" : temp1[2];
						}
						

						if (prevStatus == null || "".equals(prevStatus) || "F".equalsIgnoreCase(prevStatus)) 
						{
								String campaignId = "602";

								if (hydLeadId == null || "".equals(hydLeadId))
								{
									DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
									hydLeadId = userId + LocalDateTime.now().format(formatter);
								}

								String hydLeadOwner = "";
								String app_stage = "KYC_INCOMPLETE";

								DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
								String app_start_date = LocalDateTime.now().format(formatter1);

								//String kyc_Status = "A".equalsIgnoreCase(kycStatus) ? "SUCCESS": ("P".equalsIgnoreCase(kycStatus) ? "PENDING" : "FAILED");

								String kyc_Status ="FAILED";
								
								tncDate = (tncDate != null && !tncDate.isEmpty()) ? "YES" : "NO";
								isMigCustomer = (!isMigCustomer.isEmpty() && isMigCustomer.equalsIgnoreCase("Y")) ? "YES" : "NO";
								kycStatus = (!kycStatus.isEmpty()&& kycStatus.equalsIgnoreCase("A")) ? "COMPLETED" : "FAILED";
								

								Integrations integration = new Integrations();
								HashMap<String, String> resMap = new HashMap<String, String>();
								ArrayList<String> occData = new ArrayList<>();
								occData.add(groupId); // 0
								occData.add(userId); // 1
								occData.add(campaignId); // 2
								occData.add(hydLeadId); // 3
								occData.add(hydLeadOwner); // 4
								occData.add(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))); // 5 date_of_upload
								occData.add("NA"); // 6
								occData.add(mobile.isEmpty() ? "NA" : mobile); // 7 mobile
								occData.add(emailId.isEmpty() ? "NA" : emailId); // 8 email
								occData.add(app_start_date); // 9
								occData.add(gender.isEmpty() ? "NA" : gender); // 10
								occData.add(app_stage); // 11
								occData.add(firstName.isEmpty() ? "NA" : firstName); // 12
								occData.add(lastName.isEmpty() ? "NA" : lastName);   // 13
								occData.add(dob.isEmpty() ? "NA" : dob);             // 14
								occData.add(kyc_Status); //15 kycStatus
								occData.add(experianReason.isEmpty() ? "NA" : experianReason); // 16
								occData.add(receiverCount.isEmpty() ? "NA" : receiverCount); // 17
								occData.add("NA"); // 18
								occData.add("NA"); // 19
								occData.add(tncDate.isEmpty() ? "NA" : tncDate); // 20
								occData.add(isMigCustomer.isEmpty() ? "NA" : isMigCustomer);     // 21
								occData.add(riskRating.isEmpty() ? "NA" : riskRating);           // 22
								occData.add("NA"); // 23


								try 
								{
									resMap = integration.genesysEncDecInsert(occData);
								} 
								catch (Throwable t) {
									Logger.log("ERROR in genesysEncDecInsert","GenesysKYCIncomplete4HourDaemon.jsp","GenesysKYCIncomplete4HourDaemon", t, Logger.CRITICAL);
								}

								Logger.log("genesysEncDecInsert response: " + resMap,"GenesysKYCIncomplete4HourDaemon.jsp", "GenesysKYCIncomplete4HourDaemon",null, Logger.INFO);

								if (null != resMap && resMap.size() > 0)
								{
									String apiStatus = resMap.get("apiStatus") == null ? "": resMap.get("apiStatus");
									Logger.log("genesysEncDecInsert Integration ApiStatus : " + apiStatus,"GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", null, Logger.INFO, groupId);

									ArrayList<String> reqExist = new ArrayList<>();
									reqExist.add(groupId);// 0
									reqExist.add(emailId);// 1
									reqExist.add(hydLeadId);// 2
									reqExist.add("Y");// 3 sendStatus
									reqExist.add(apiStatus);// 4 recvStatus
									reqExist.add(prevID);// 5
									reqExist.add(userId);// 6

									try 
									{
										int res = insertGenesysDaemonDtls(reqExist);
										Logger.log("res :" + res + " groupId :" + groupId,"GenesysKYCIncomplete4HourDaemon.jsp","GenesysKYCIncomplete4HourDaemon", null, Logger.INFO);
									} 
									catch (Throwable t)
									{
										Logger.log("ERROR in insertGenesysDaemonDtls","GenesysKYCIncomplete4HourDaemon.jsp","GenesysKYCIncomplete4HourDaemon", t, Logger.CRITICAL);
									}
								}
						} 
						else 
						{
							Logger.log("prevStatus :" + prevStatus + " emailId :" + emailId,"GenesysKYCIncomplete4HourDaemon.jsp", "GenesysKYCIncomplete4HourDaemon", null,Logger.INFO);
						}
					}
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error "+t, "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", t, Logger.CRITICAL, groupId);
				}
			}
			
			Logger.log("End Of Deamon  : "+userData.size(), "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check GenesysKYCIncomplete4HourDaemon Daemon Status :" + daemonStatus+": Active :" + daemonIsActive, "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", t, Logger.CRITICAL, groupId);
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					GenesysKYCIncomplete4HourDaemon genesysDaemon = new GenesysKYCIncomplete4HourDaemon();
					
					genesysDaemon.callGenesysEncDecInsert((String)grpArr[i]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", t, Logger.CRITICAL);
		}
	}
	
	public ArrayList getSenderKYCDtls(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append("SELECT 						");
		query.append("    a.kycStatus, 				");
		query.append("    a.experianStatus, 		");
		query.append("    b.tncAcceptedDate, 		");
		query.append("    b.userId, 				");
		query.append("    b.emailId, 				");//4
		query.append("    a.experianReason ,		");
		query.append("    b.mobile, 				");//6
		query.append("    b.firstName, 				");//7
		query.append("    b.lastName, 				");//8
		query.append("    u.dob, 					");//9
		query.append("    u.isMigCustomer, 			");
		query.append("    u.gender 		,			");
		query.append("    a.riskRating, 			");
		query.append("    (SELECT COUNT(r.nickname) FROM Receiver r WHERE r.userId = a.userId) AS receiverCount ");
		query.append("FROM							");
		query.append("    SENDER b 					");
		query.append("JOIN 							");
		query.append("    SenderKYCDetails a ON a.userId = b.userId ");
		query.append("JOIN UserMaster u ON b.userId = u.userId ");
		query.append("WHERE 						");
		query.append("    a.groupId = ? 			");
		query.append("    AND b.tncAcceptedDate IS NOT NULL 					");
		query.append(" 	  AND a.experianStatus = 'FAIL' AND (a.kycStatus = '' OR a.kycStatus IS NULL) ");
		query.append("    AND DATEDIFF(HOUR, a.experianUpdatedDate, GETDATE()) BETWEEN 25 AND 48  ");

		params.add(groupId); 
		paramTypes.add(0);

		try
		{
			Logger.log("getLeadRegistrationDtls query : "+query + "\n params : "+params, "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLeadRegistrationDtls", "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		RGUtil.decryptRowData(result, 4,6,7,8,9);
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
		    insQry.append("IF EXISTS (SELECT userId FROM GenesysDaemonDtls WHERE groupId = ? AND userId = ? AND applicationStage = 'KYC_INCOMPLETE') ");
		    insQry.append("BEGIN 							");
		    insQry.append("    UPDATE GenesysDaemonDtls 	");
		    insQry.append("    SET 							");
		    insQry.append("        recvStatus   = ?, 		");
		    insQry.append("        updatedDate  = GETDATE(),");
		    insQry.append("        updatedUlId  = '-33', 	");
		    insQry.append("        updatedBy    = '-7' 		");
		    insQry.append("    WHERE groupId = ? 			");
		    insQry.append("      AND userId = ? 			");
		    insQry.append("      AND applicationStage = 'KYC_INCOMPLETE' ");
		    insQry.append("      AND gsdId = ? 				");
		    insQry.append("END 								");
		    insQry.append("ELSE 							");
		    insQry.append("BEGIN 							");
		    insQry.append("    INSERT INTO GenesysDaemonDtls ( ");
		    insQry.append("        groupId,         "); // 0
		    insQry.append("        emailId,         "); // 1
		    insQry.append("        hydLeadId,       "); // 2
		    insQry.append("        applicationStage,"); // constant 'KYC_INCOMPLETE'
		    insQry.append("        schedulerFreq,   "); // constant '4_HOUR'
		    insQry.append("        sendStatus,      "); // 3
		    insQry.append("        recvStatus,      "); // 4 
		    insQry.append("        userId,      	"); // 5 
		    insQry.append("        createdBy,       ");
		    insQry.append("        createdDate,     ");
		    insQry.append("        createdUlId      ");
		    insQry.append("    ) VALUES ( 			");
		    insQry.append("        ?, ?, ?, 		");
		    insQry.append("        'KYC_INCOMPLETE', ");
		    insQry.append("        '4_HOUR', 		");
		    insQry.append("        ?, ?, ?,			");
		    insQry.append("        '-7', 			");
		    insQry.append("        GETDATE(), 		");
		    insQry.append("        '-33' 			");
		    insQry.append("    ) 					");
		    insQry.append("END 						");
	
		    // For IF EXISTS + UPDATE
		    params.add((String) genesysData.get(0)); // groupId
		    paramTypes.add(0);
		    params.add((String) genesysData.get(6)); // userId
		    paramTypes.add(0);
		    
		    params.add((String) genesysData.get(4)); // recvStatus
		    paramTypes.add(0);
		    params.add((String) genesysData.get(0)); // groupId (WHERE)
		    paramTypes.add(0);
		    params.add((String) genesysData.get(6)); // userId (WHERE)
		    paramTypes.add(0);
		    params.add((String) genesysData.get(5)); // gsdId (WHERE)
		    paramTypes.add(0);
	
		    // For ELSE + INSERT
		    params.add((String) genesysData.get(0)); // groupId
		    paramTypes.add(0);
		    params.add((String) genesysData.get(1)); // emailId
		    paramTypes.add(0);
		    params.add((String) genesysData.get(2)); // hydLeadId
		    paramTypes.add(0);
		    params.add((String) genesysData.get(3)); // sendStatus ("Y")
		    paramTypes.add(0);
		    params.add((String) genesysData.get(4)); // recvStatus
		    paramTypes.add(0);
		    params.add((String) genesysData.get(6)); // userId
		    paramTypes.add(0);
	
		    try 
		    {
		       insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) genesysData.get(0));
		    } 
		    catch (Throwable t)
		    {
		        Logger.log("Error in inner insertGenesysDaemonDtls", "GenesysKYCIncomplete4HourDaemon.java", "GenesysKYCIncomplete4HourDaemon", t, Logger.CRITICAL, (String) genesysData.get(0));
		        insertResult = -1;
		    }
		} 
		catch (Throwable t) 
		{
		    Logger.log("Error in outer insertGenesysDaemonDtls", "GenesysKYCIncomplete4HourDaemon.java", "GenesysKYCIncomplete4HourDaemon", t, Logger.CRITICAL, (String) genesysData.get(0));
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
		query.append("	groupId = ? AND userId=? AND  applicationStage='KYC_INCOMPLETE' ");
		
		params.add((String) reqData.get(0));
		paramTypes.add(0);
		params.add((String) reqData.get(1));
		paramTypes.add(0);

		try
		{
			Logger.log("checkRequestTypeExists query : "+query + "\n params : "+params, "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", null, Logger.INFO,(String) reqData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String) reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkRequestTypeExists", "GenesysKYCIncomplete4HourDaemon.java","GenesysKYCIncomplete4HourDaemon", t, Logger.CRITICAL,(String) reqData.get(0));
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
