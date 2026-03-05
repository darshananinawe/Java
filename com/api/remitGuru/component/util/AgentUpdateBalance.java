package com.api.remitGuru.component.util;

import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class AgentUpdateBalance 
{
	private static AgentUpdateBalance agntUpdBlanceObj;
	
	SQLRepository repository = new SQLRepository();
	
	private AgentUpdateBalance()
	{
		
	}
	
	public static synchronized AgentUpdateBalance getAgentUpdateBalanceObject()
	{
		if(agntUpdBlanceObj == null)
		{
			agntUpdBlanceObj = new AgentUpdateBalance();
		}
		return agntUpdBlanceObj;
	}
	
	public synchronized String checkAndUpdateAgentBalance(ArrayList balanceData, String groupId)
	{
		String balRes = "";
		
		try
		{
			balRes	= repository.checkAndUpdateAgentBalance(balanceData, groupId);
		}
		catch(Throwable t)
		{
		   Logger.log("Error in getRandomGenId", "AgentUpdateBalance.java", "AgentUpdateBalance", t, Logger.CRITICAL);		   
		}
		
		Logger.log("Staus Reponse of checkAndUpdateAgentBalance :"+balRes+": for data :"+balanceData+":","AgentUpdateBalance.java", "AgentUpdateBalance", null, Logger.INFO);
		
		return balRes;
	}
	
	public synchronized ArrayList getGroupAgentBalance(ArrayList balanceData)
	{
		ArrayList balRes = new ArrayList();
		
		try
		{
			balRes	= repository.getGroupAgentBalance(balanceData);
		}
		catch(Throwable t)
		{
		   Logger.log("Error in getGroupAgentBalance", "AgentUpdateBalance.java", "AgentUpdateBalance", t, Logger.CRITICAL);		   
		}
		
		Logger.log("Staus Reponse of getGroupAgentBalance :"+balRes+": for data :"+balanceData+":","AgentUpdateBalance.java", "AgentUpdateBalance", null, Logger.INFO);
		
		return balRes;
	}
	
	public synchronized int updateAgentBalance(ArrayList balanceData, boolean agentBalCheckFlag)
	{
		int updRes = -1;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry              = new StringBuffer();
		try
		{
			updQry.append("	Update GroupAgentBalance 							");
			updQry.append(" 	SET currentBalance = currentBalance - ?,		");
			updQry.append("   		availableBalance = availableBalance - ?,    ");
			updQry.append("   		claimType = ?,     							");
			updQry.append("   		remarks = ?,   								");
			updQry.append("   		updatedBy = ?,	     						");

			if("ORACLE".equals(SQLRepository.getDatabaseType((String)balanceData.get(0))))
				updQry.append("   		updatedDate = LOCALTIMESTAMP 				");
			else 
				updQry.append("   		updatedDate = getdate() 				");

			//updQry.append("   		updatedDate = LOCALTIMESTAMP 				");
			updQry.append("	WHERE 	    										");
			updQry.append("	  	 groupId	 = ?    							");
			updQry.append("	  	AND agencyId = ?    							");
			updQry.append("	  	AND countryCode = ?    							");
			updQry.append("	  	AND currencyCode = ?   							");
			
			if(agentBalCheckFlag)
			{
				updQry.append("	  	AND currentBalance >= ?   						");
				updQry.append("	  	AND availableBalance >= ?   					");
			}
			
			params.add((String)balanceData.get(4));//currentBalance
			paramTypes.add(0);
			params.add((String)balanceData.get(5));//availableBalance
			paramTypes.add(0);
			params.add((String)balanceData.get(6));//claimType
			paramTypes.add(0);
			params.add((String)balanceData.get(7));//remarks
			paramTypes.add(0);
			params.add((String)balanceData.get(8));//updatedBy
			paramTypes.add(0);
			params.add((String)balanceData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)balanceData.get(1));//agencyId
			paramTypes.add(0);
			params.add((String)balanceData.get(2));//countryCode
			paramTypes.add(0);
			params.add((String)balanceData.get(3));//currencyCode
			paramTypes.add(0);
			
			if(agentBalCheckFlag)
			{
				params.add((String)balanceData.get(4));//currentBalance
				paramTypes.add(0);
				params.add((String)balanceData.get(5));//availableBalance
				paramTypes.add(0);
			}
						
			updRes = repository.executeQuery(updQry, params, paramTypes, (String)balanceData.get(0));
		}
		catch(Throwable t)
        {
            Logger.log("ERROR: in updateAgentBalance while updating agent balance","AgentUpdateBalance.java", "AgentUpdateBalance", t, Logger.CRITICAL);
        }
		
		return updRes;
	}
	
	public int revertAgentBalance(ArrayList balanceData)
	{
		int updRes = -1;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry              = new StringBuffer();
		
		Logger.log("Reverting balance for transaction data :"+balanceData+":","AgentUpdateBalance.java", "AgentUpdateBalance", null, Logger.INFO);
		
		try
		{
			updQry.append("	Update GroupAgentBalance 							");
			updQry.append(" 	SET currentBalance = currentBalance + ?,		");
			updQry.append("   		availableBalance = availableBalance + ?,    ");
			updQry.append("   		claimType = ?,     							");
			updQry.append("   		remarks = ?,   								");
			updQry.append("   		updatedBy = ?,	     						");

			if("ORACLE".equals(SQLRepository.getDatabaseType((String)balanceData.get(0))))
				updQry.append("   		updatedDate = LOCALTIMESTAMP 				");
			else 
				updQry.append("   		updatedDate = getdate() 				");

			//updQry.append("   		updatedDate = LOCALTIMESTAMP 				");
			updQry.append("	WHERE 	    										");
			updQry.append("	  	 groupId	 = ?    							");
			updQry.append("	  	AND agencyId = ?    							");
			//updQry.append("	  	AND countryCode = ?    							");
			updQry.append("	  	AND currencyCode = ?   							");
			
			params.add((String)balanceData.get(22));//currentBalance
			paramTypes.add(0);
			params.add((String)balanceData.get(22));//availableBalance
			paramTypes.add(0);
			params.add((String)balanceData.get(5));//claimType
			paramTypes.add(0);
			params.add((String)balanceData.get(6));//remarks
			paramTypes.add(0);
			params.add((String)balanceData.get(7));//updatedBy
			paramTypes.add(0);
			params.add((String)balanceData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)balanceData.get(1));//agencyId
			paramTypes.add(0);
			//params.add((String)balanceData.get(2));//countryCode
			//paramTypes.add(0);
			params.add((String)balanceData.get(3));//currencyCode
			paramTypes.add(0);
			
			updRes = repository.executeQuery(updQry, params, paramTypes, (String)balanceData.get(0));
		}
		catch(Throwable t)
        {
            Logger.log("ERROR: in revertAgentBalance while reverting agent balance","AgentUpdateBalance.java", "AgentUpdateBalance", t, Logger.CRITICAL);
        }
		
		return updRes;
	}
	
}
