package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;


public class GenesysRegPending30MinDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callGenesysEncDecInsert(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GENESYS_REG_PENDING_THIRTY_MIN");
		}
		catch(Exception e)
		{
			Logger.log("GENESYS_REG_PENDING_THIRTY_MIN >> Exception in checking Daemon Status groupId : "+groupId, "GenesysRegPending30MinDaemon.java", "GenesysRegPending30MinDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("GENESYS_REG_PENDING_THIRTY_MIN Daemon() >> Status " + daemonStatus + "Daemon Active " + daemonIsActive, "GenesysRegPending30MinDaemon.java", "GenesysRegPending30MinDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList userData = new ArrayList();
			
			try
			{
				userData  = getLeadRegistrationDtls(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getLeadRegistrationDtls()  ", "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log( " getLeadRegistrationDtls userData size : "+userData.size() +" for groupid :"+ groupId, "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", null, Logger.INFO, groupId);
			
			if(userData != null && userData.size() > 0)
			{	
				try
				{
					for(int i=0; i<userData.size(); i++)
					{
						String [] temp	= (String [])userData.get(i);
						
						String regFlag 	 = temp[0] == null ? "" : temp[0];
						String emailId 	 = temp[1] == null ? "" : temp[1];
						String firstName = temp[2] == null ? "" : temp[2];
						String middleName= temp[3] == null ? "" : temp[3];
						String lastName  = temp[4] == null ? "" : temp[4];
						String dob 	 	 = temp[5] == null ? "" : temp[5];
						String mobile 	 = temp[6] == null ? "" : temp[6];
						String kycStatus 	 	= temp[7] == null ? "" : temp[7];
						String experianStatus 	= temp[8] == null ? "" : temp[8];
						String tncDate 			= temp[9] == null ? "" : temp[9];
						String userId 	 		= temp[10] == null ? "" : temp[10];
						String experianReason 	= temp[11] == null ? "" : temp[11];
						String isMigCustomer 	= temp[12] == null ? "" : temp[12];
						String gender 		 	= temp[13] == null ? "" : temp[13];
						String riskRating 	 	= temp[14] == null ? "" : temp[14];
						String receiverCount    = temp[15] == null ? "" : temp[15];
						
						String prevStatus="",prevID="",hydLeadId="";
						
						ArrayList daemonData = new ArrayList();
						ArrayList daemonReqData = new ArrayList();
						daemonReqData.add(groupId);
						daemonReqData.add(emailId);
						
						try
						{
							daemonData  = checkRequestTypeExists(daemonReqData);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in checkRequestTypeExists()  ", "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log( " checkRequestTypeExists daemonData size : "+daemonData.size() +" for groupid :"+ groupId, "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", null, Logger.INFO, groupId);
						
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
							userId = userId.isEmpty() ? "-7" : userId;

							if(hydLeadId == null || "".equals(hydLeadId))
							{
								DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
								hydLeadId = userId + LocalDateTime.now().format(formatter);
							}

							String hydLeadOwner = "";
							String app_stage="REGISTRATION_PENDING";
							
							 DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
							String app_start_date=LocalDateTime.now().format(formatter1);
							
							String kyc_Status ="FAILED";
							
							tncDate = (tncDate != null && !tncDate.isEmpty()) ? "YES" : "NO";
							isMigCustomer = (!isMigCustomer.isEmpty() && isMigCustomer.equalsIgnoreCase("Y")) ? "YES" : "NO";
							
							
							Integrations integration = new Integrations();
							HashMap<String, String> resMap = new HashMap<String, String>();
							ArrayList<String> occData = new ArrayList<>();
							occData.add(groupId);// 0
							occData.add(userId);// 1
							occData.add(campaignId);// 2
							occData.add(hydLeadId);// 3
							occData.add(hydLeadOwner);// 4
							occData.add(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))); // 5date_of_upload
							occData.add("NA");// 6
							occData.add(mobile.isEmpty() ? "NA" : mobile);// 7
							occData.add(emailId.isEmpty() ? "NA" : emailId);// 8 (email)
							occData.add(app_start_date.isEmpty() ? "NA" : app_start_date);// 9
							occData.add(gender.isEmpty() ? "NA" : gender);// 10
							occData.add(app_stage);// 11
							occData.add(firstName.isEmpty() ? "NA" : firstName);// 12
							occData.add(lastName.isEmpty() ? "NA" : lastName);// 13
							occData.add(dob.isEmpty() ? "NA" : dob);// 14
							occData.add(kyc_Status.isEmpty() ? "NA" : kyc_Status); //15 kycStatus
							occData.add(experianReason.isEmpty() ? "NA" : experianReason); // 16
							occData.add(receiverCount.isEmpty() ? "NA" : receiverCount); // 17
							occData.add("NA");// 18
							occData.add("NA");// 19
							occData.add(tncDate.isEmpty() ? "NA" : tncDate); // 20
							occData.add(isMigCustomer.isEmpty() ? "NA" : isMigCustomer);// 21
							occData.add(riskRating.isEmpty() ? "NA" : riskRating);// 22
							occData.add("NA");// 23


							try 
							{
								resMap = integration.genesysEncDecInsert(occData);
							} 
							catch (Throwable t)
							{
								Logger.log("ERROR in genesysEncDecInsert", "GenesysRegPending30MinDaemon.jsp","GenesysRegPending30MinDaemon", t, Logger.CRITICAL);
							}

							Logger.log("genesysEncDecInsert response: " + resMap,"GenesysRegPending30MinDaemon.jsp", "GenesysRegPending30MinDaemon", null,Logger.INFO);

							if (null != resMap && resMap.size() > 0) 
							{
								String apiStatus = resMap.get("apiStatus") == null ? "": resMap.get("apiStatus");
								Logger.log("genesysEncDecInsert Integration ApiStatus : " + apiStatus,"GenesysRegPending30MinDaemon.java", "GenesysRegPending30MinDaemon",null, Logger.INFO, groupId);

								ArrayList<String> reqExist = new ArrayList<>();
								reqExist.add(groupId);
								reqExist.add(emailId);
								reqExist.add(hydLeadId);
								reqExist.add("Y");// sendStatus
								reqExist.add(apiStatus);// recvStatus
								reqExist.add(prevID);
								reqExist.add(userId);// 6

								try
								{
									int res = insertGenesysDaemonDtls(reqExist);
									Logger.log("res :" + res + " groupId :" + groupId,"GenesysRegPending30MinDaemon.jsp", "GenesysRegPending30MinDaemon",null, Logger.INFO);
								} 
								catch (Throwable t) 
								{
									Logger.log("ERROR in insertGenesysDaemonDtls","GenesysRegPending30MinDaemon.jsp", "GenesysRegPending30MinDaemon",t, Logger.CRITICAL);
								}
							}
						} 
						else 
						{
							Logger.log("prevStatus :" + prevStatus + " emailId :" + emailId,"GenesysRegPending30MinDaemon.jsp", "GenesysRegPending30MinDaemon", null,Logger.INFO);
						}
					}
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error "+t, "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", t, Logger.CRITICAL, groupId);
				}
			}
			
			Logger.log("End Of Deamon  : "+userData.size(), "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check GenesysRegPending30MinDaemon Daemon Status :" + daemonStatus+": Active :" + daemonIsActive, "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", t, Logger.CRITICAL, groupId);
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					GenesysRegPending30MinDaemon genesysDaemon = new GenesysRegPending30MinDaemon();
					
					genesysDaemon.callGenesysEncDecInsert((String)grpArr[i]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", t, Logger.CRITICAL);
		}
	}
	
	public ArrayList getLeadRegistrationDtls(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
				
		query.append("SELECT 							");
		query.append("    l.registrationFlag, 			");//0
		query.append("    l.emailId, 					");//1
		query.append("    l.firstName, 					");//2
		query.append("    l.middleName, 				");//3
		query.append("    l.lastName, 					");//4
		query.append("    l.dob, 						");//5
		query.append("    l.mobile, 					");//6
		query.append("    a.kycStatus, 					");//7
		query.append("    a.experianStatus, 			");//8
		query.append("    b.tncAcceptedDate, 			");//9
		query.append("    b.userId, 					");//10
		query.append("    a.experianReason, 			");//11
		query.append("    u.isMigCustomer, 				");//12
		query.append("    u.gender, 					");//13
		query.append("    a.riskRating, 				");//14
		query.append("    (SELECT COUNT(*) FROM Receiver r WHERE r.userId = a.userId) AS receiverCount 		");//15
		query.append("FROM Leads_Registration l 						");
		query.append(" LEFT JOIN UserMaster u ON l.emailId = u.loginId 		");
		query.append(" LEFT JOIN SENDER b ON u.userId = b.userId 			");
		query.append(" LEFT JOIN SenderKYCDetails a ON u.userId = a.userId 	");
		query.append("WHERE 											");
		query.append("    l.createdDate BETWEEN DATEADD(MINUTE, -45, CONVERT(datetime, dbo.getdate2(), 104)) ");
		query.append("    AND DATEADD(MINUTE, -30, CONVERT(datetime, dbo.getdate2(), 104)) 				   	 ");
		query.append("    AND l.groupId = ?	 											 					 ");
		query.append("    AND (a.experianStatus = '' OR a.experianStatus IS NULL)							 ");
		query.append("ORDER BY  l.createdDate DESC															 ");

		//query.append("    AND registrationFlag = 'P' 									 					 ");
		//query.append("    AND b.tncAcceptedDate IS NOT NULL 												 ");
		//query.append("    AND (a.kycStatus = '' OR a.kycStatus IS NULL) 									 ");

		params.add(groupId); 
		paramTypes.add(0);

		try
		{
			Logger.log("getLeadRegistrationDtls query : "+query + "\n params : "+params, "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLeadRegistrationDtls", "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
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
		    insQry.append("IF EXISTS (SELECT userId FROM GenesysDaemonDtls WHERE groupId = ? AND emailId = ? AND applicationStage = 'REGISTRATION_PENDING') ");
		    insQry.append("BEGIN 							");
		    insQry.append("    UPDATE GenesysDaemonDtls 	");
		    insQry.append("    SET 							");
		    insQry.append("        recvStatus   = ?, 		");
		    insQry.append("        updatedDate  = GETDATE(),");
		    insQry.append("        updatedUlId  = '-33', 	");
		    insQry.append("        updatedBy    = '-7' 		");
		    insQry.append("    WHERE groupId = ? 			");
		    insQry.append("      AND emailId = ? 			");
		    insQry.append("      AND applicationStage = 'REGISTRATION_PENDING' ");
		    insQry.append("      AND gsdId = ? 				");
		    insQry.append("END 								");
		    insQry.append("ELSE 							");
		    insQry.append("BEGIN 							");
		    insQry.append("    INSERT INTO GenesysDaemonDtls ( ");
		    insQry.append("        groupId,         "); // 0
		    insQry.append("        emailId,         "); // 1
		    insQry.append("        hydLeadId,       "); // 2
		    insQry.append("        applicationStage,"); // constant 'REGISTRARTION_PENDING'
		    insQry.append("        schedulerFreq,   "); // constant '30_MIN'
		    insQry.append("        sendStatus,      "); // 3
		    insQry.append("        recvStatus,      "); // 4
		    insQry.append("        userId,      	"); // 5 
		    insQry.append("        createdBy,       ");
		    insQry.append("        createdDate,     ");
		    insQry.append("        createdUlId      ");
		    insQry.append("    ) VALUES ( 			");
		    insQry.append("        ?, ?, ?, 		");
		    insQry.append("        'REGISTRATION_PENDING', ");
		    insQry.append("        '30_MIN', 		");
		    insQry.append("        ?, ?, ?,			");
		    insQry.append("        '-7', 			");
		    insQry.append("        GETDATE(), 		");
		    insQry.append("        '-33' 			");
		    insQry.append("    ) 					");
		    insQry.append("END 						");
	
		    // For IF EXISTS + UPDATE
		    params.add((String) genesysData.get(0)); // groupId
		    paramTypes.add(0);
		    params.add((String) genesysData.get(1)); // emailId
		    paramTypes.add(0);
		    params.add((String) genesysData.get(4)); // recvStatus
		    paramTypes.add(0);
		    params.add((String) genesysData.get(0)); // groupId (WHERE)
		    paramTypes.add(0);
		    params.add((String) genesysData.get(1)); // emailId (WHERE)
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
		        Logger.log("Error in inner insertGenesysDaemonDtls", "GenesysRegPending30MinDaemon.java", "GenesysRegPending30MinDaemon", t, Logger.CRITICAL, (String) genesysData.get(0));
		        insertResult = -1;
		    }
		} 
		catch (Throwable t) 
		{
		    Logger.log("Error in outer insertGenesysDaemonDtls", "GenesysRegPending30MinDaemon.java", "GenesysRegPending30MinDaemon", t, Logger.CRITICAL, (String) genesysData.get(0));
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
		query.append("	groupId = ? AND emailId=? AND  applicationStage='REGISTRATION_PENDING' ");
		
		params.add((String) reqData.get(0));
		paramTypes.add(0);
		params.add((String) reqData.get(1));
		paramTypes.add(0);

		try
		{
			Logger.log("checkRequestTypeExists query : "+query + "\n params : "+params, "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", null, Logger.INFO,(String) reqData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String) reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkRequestTypeExists", "GenesysRegPending30MinDaemon.java","GenesysRegPending30MinDaemon", t, Logger.CRITICAL,(String) reqData.get(0));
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
