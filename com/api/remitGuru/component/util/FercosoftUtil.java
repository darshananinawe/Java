package com.api.remitGuru.component.util;

import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

//not in use
public class FercosoftUtil {
	
	SQLRepository repository;
	
	public FercosoftUtil ()
	{
		repository = new SQLRepository();
	}
	
	public void submitTxnToFercosft(String groupId, int mins)
	{
		ArrayList txnData = new ArrayList();
		
		try
		{
			txnData = getFercosoftTxnList(groupId, mins);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getFercosoftTxnList", "FercosoftUtil.java", "FercosoftUtil", t, Logger.CRITICAL,groupId);
		}
		
		if(null != txnData && txnData.size() > 0)
		{
			for(int i=0; i<txnData.size(); i++)
			{
				String[] temp = (String [])txnData.get(i);
				String rgtn = temp[0] == null ? "" : temp[0];
				Logger.log("Fercosoft process started for rgtn :"+rgtn+":", "FercosoftUtil.java", "FercosoftUtil", null, Logger.INFO, groupId);
				
				int updResult = updateTransactionStatus(groupId, rgtn);
				
				if(updResult > 0)
				{
					Logger.log("Calling Fercosoft integration for rgtn :"+rgtn+":", "FercosoftUtil.java", "FercosoftUtil", null, Logger.INFO, groupId);
					String fercoSoftResp = "", sendUserId = "", recvFirstName = "", recvMiddleName = "",  recvLastName = "";;
					try
					{
						//call fercosoft intg
						Integrations integrations = new Integrations();
						ArrayList<String> reqData = new ArrayList<String>();
						
						sendUserId 		= temp[2] == null ? "" : temp[2];
						recvFirstName 	= temp[3] == null ? "" : temp[3];
						recvMiddleName 	= temp[4] == null ? "" : temp[4];
						recvLastName 	= temp[5] == null ? "" : temp[5];
						
						reqData.add(groupId);
						reqData.add(sendUserId);
						reqData.add(recvFirstName);
						reqData.add(recvMiddleName);
						reqData.add(recvLastName);
						
						fercoSoftResp = integrations.FircosoftTrustIntegration(reqData,"SEND","ADD_SENDER");
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling for rgtn :"+rgtn+":", "FercosoftUtil.java", "FercosoftUtil", t, Logger.CRITICAL,groupId);
					}
					Logger.log("Fercosoft integration completed for rgtn :"+rgtn+": status :", "FercosoftUtil.java", "FercosoftUtil", null, Logger.INFO, groupId);
				}
				
			}
		}
	}
	
	public int updateTransactionStatus(String groupId, String rgtn)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult    			= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			updQry.append(" UPDATE TransactionStatusDetails	SET	"); 
			updQry.append("		statusCode = 107,				"); 
			updQry.append("		updatedBy	= -7,				");
			updQry.append("		updatedUlId	= -33,				");
			updQry.append("		updatedDate	= "+currentdatetime+"	"); 
			updQry.append(" WHERE								");
			updQry.append(" 	rgtn = ?						"); 
			
			params.add(rgtn);
			paramTypes.add(0);
				
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "FercosoftUtil.java", "FercosoftUtil", t, Logger.CRITICAL, groupId);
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
	
	public ArrayList getFercosoftTxnList(String groupId, int mins)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer selectQry          = new StringBuffer();

		try
		{
			selectQry.append("	SELECT 							");  
			selectQry.append("		a.rgtn,						");//0
			selectQry.append("		b.statusCode,				");//1
			selectQry.append("		a.sendUserId,				");//2
			selectQry.append("		a.recvFirstName,			");//3
			selectQry.append("		a.recvMiddleName,			");//4
			selectQry.append("		a.recvLastName,				");//5
			selectQry.append("		a.recvAccHolderName			");//6
			selectQry.append("	FROM							"); 
			selectQry.append("		Transactions a,				");
			selectQry.append("		TransactionStatusDetails b	");
			selectQry.append("	WHERE							"); 
			selectQry.append("		a.sendGroupId = ?			"); 
			selectQry.append("	AND	a.rgtn = b.rgtn			    ");
			selectQry.append("	AND	b.statusCode = 101		    ");
			selectQry.append("	AND	a.bookingDate >= DATEADD(mi, ?, GETDATE())  ");
			selectQry.append("	ORDER BY a.bookingDate ASC	    ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(mins);
			paramTypes.add(1);
			
			result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFercosoftTxnList", "FercosoftUtil.java", "FercosoftUtil", t, Logger.CRITICAL,groupId);	
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			selectQry	= null;
		}
		
		return result;
	}
	
}
