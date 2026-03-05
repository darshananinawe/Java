package com.api.remitGuru.component.util;

import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RGUserController;

public class IcoreCifCreationDaemon {

	SQLRepository repository = new RGUtil().getRepositoryObject();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getIcoreCIFList(String groupId, int cifFailCount)
	{
	    StringBuffer query     = new StringBuffer();
	    ArrayList result       = new ArrayList();
	    ArrayList<Object> params        = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes   = new ArrayList<Integer>();

		query.append("SELECT userId 																");
		query.append("FROM ( 																		");
		query.append("    SELECT a.userId, i.failcount 												");
		query.append("    FROM UserMaster a 														");
		query.append("    LEFT JOIN ICoreReqRespDtls b 												");
		query.append("           ON b.reqType = 'CIFCREATION' 										");
		query.append("          AND b.status != 'S' 												");
		query.append("          AND a.groupId = b.groupId 											");
		query.append("          AND a.userId = b.userId 											");
		query.append("    LEFT JOIN ( 																");
		query.append("            SELECT userId, COUNT(userId) AS failcount 						");
		query.append("            FROM ICoreReqRespDtls 											");
		query.append("            WHERE reqType = 'CIFCREATION' 									");
		query.append("              AND status = 'F' 												");
		query.append("            GROUP BY userId 													");
		query.append("    ) i ON i.userId = a.userId 												");
		query.append("    JOIN senderKycdetails c 													");
		query.append("         ON a.groupId = c.groupId 											");
		query.append("        AND a.userId = c.userId 												");
		query.append("    WHERE (a.cif = ' ' OR a.cif IS NULL) 										");
		query.append("      AND a.groupId = ? 														");
		query.append("      AND (c.shuftiProStatus = 'SUCCESS' OR c.tuStatus = 'SUCCESS') 			");
		query.append("      AND c.fircoTrustStatus = 'Y' 											");
		query.append("    GROUP BY a.userId, i.failcount 											");
		query.append(") a1 																			");
		query.append("WHERE (failcount < ? OR failcount IS NULL) 									");

	    params.add(groupId);
	    paramTypes.add(0);
	    params.add(cifFailCount);
	    paramTypes.add(1);

	    try 
	    {
	        result = repository.getRepositoryItems(query, params, paramTypes, groupId);

	        Logger.log("getIcoreCIFList query : " + query +"\n params : " + params +"\n result size : " + result.size(),"IcoreCifCreationDaemon.java","IcoreCifCreationDaemon",null,Logger.INFO);

	    } 
	    catch (Throwable t)
	    {
	        Logger.log("Error in getIcoreCIFList","IcoreCifCreationDaemon.java","IcoreCifCreationDaemon",t,Logger.CRITICAL);
	    }

	    return result;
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
			Logger.log("Error in checkDaemonStatus", "IcoreCifCreationDaemon.java", "IcoreCifCreationDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}

	
	public void callCIFCreationIntegration(String groupId)
	{
		int cifFailCount = Integer.parseInt(EnvProperties.getPropertyValue("CIF_FAIL_COUNT") == null ? "0" : EnvProperties.getPropertyValue("CIF_FAIL_COUNT"));
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "ICORE_CIF_CREATION_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("ICORE_CIF_CREATION >> Exception in checking Daemon Status groupId : "+groupId, "IcoreCifCreationDaemon.java", "IcoreCifCreationDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("ICORE_CIF_CREATION_DAEMON >> Status " + daemonStatus + " daemonIsActive " + daemonIsActive, "IcoreCifCreationDaemon.java", "IcoreCifCreationDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			RGUserController rgUserCtrl = new RGUserController();
			
            ArrayList icoreCIFUsrDtls =  new ArrayList();
            
            icoreCIFUsrDtls = getIcoreCIFList(groupId,cifFailCount);
            
            if (icoreCIFUsrDtls != null && !icoreCIFUsrDtls.isEmpty()) 
            {
                for (int j = 0; j < icoreCIFUsrDtls.size(); j++) 
                {
                    String[] temp = (String[]) icoreCIFUsrDtls.get(j);
                    
                    String userId = temp[0] == null ? "" : temp[0];
                    
					String icoreRes = ""; 
					
					try
                     {						
						icoreRes = rgUserCtrl.sendToCIFCreation(groupId,userId);						 
                     } 
                     catch (Throwable t) 
                     {
                    	  Logger.log("ERROR: Could Not retrigger CIF for userId=" + userId,"IcoreCifCreationDaemon.java", "IcoreCifCreationDaemon",t, Logger.CRITICAL, groupId);
                     }

                     String integrationFlag = "", custId = "", status="";
                      								
                     if(icoreRes.indexOf("~") > -1)
                     {
                        String temp1[] = icoreRes.split("~", -1);
                      									
                        integrationFlag   = temp1[0] == null ? "" : temp1[0];
                        status			  = temp1[1] == null ? "" : temp1[1];
                        custId	 		  = temp1[2] == null ? "" : temp1[2];
                     }
                      								
                     Logger.log("icoreRes :"+icoreRes+" integrationFlag :"+integrationFlag+" status :"+status+" custId :"+custId, "IcoreCifCreationDaemon.java","IcoreCifCreationDaemon", null, Logger.INFO, groupId);
                      								
                     if(!"".equals(custId) && "S".equalsIgnoreCase(status))
                     {
	                     int updateResult = -1;
	                      									
	                     try
	                     {
	                      	updateResult  = rgUserCtrl.updateSenderCustId(groupId,userId,custId);
	                     }
	                     catch(Throwable t)
	                     {	
	                      	Logger.log( "4003 Error in updateSenderCustId()  ", "IcoreCifCreationDaemon.java","IcoreCifCreationDaemon", t, Logger.CRITICAL, groupId);
	                     }
	                      									
	                     Logger.log("updateSenderCustId updateResult :"+updateResult +" for userid :"+userId , "IcoreCifCreationDaemon.java","IcoreCifCreationDaemon", null, Logger.INFO, groupId);
	                  }
                    }
                }
            
            	Logger.log(" ICORE_CIF_CREATION_DAEMON call completed", "IcoreCifCreationDaemon.java", "IcoreCifCreationDaemon", null, Logger.INFO);
            }
		}
	}
