package com.api.oneRemit.daemon;

import java.util.ArrayList;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.ProcessPreFicoClearTranscations;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class PostFircoTransactionDaemon {
	
	SQLRepository repository = new SQLRepository();
	
	public void callProcessTransaction(String groupId)
	{
		ArrayList txnData = new ArrayList();
		
		try
		{
			txnData  = getTransactionList(groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getTransactionDtls()  ", "PostFircoTransactionDaemon.java","PostFircoTransactionDaemon", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("getTransactionList txnData size : "+txnData.size() +" for groupid :"+ groupId, "PostFircoTransactionDaemon.java","PostFircoTransactionDaemon", null, Logger.INFO, groupId);
		
		if(txnData != null && txnData.size() > 0)
		{	
			try
			{
				for(int i=0; i<txnData.size(); i++)
				{
					String [] temp	= (String [])txnData.get(i);
					
					String rgtn 	= temp[0] == null ? "" : temp[0];
					
					ProcessPreFicoClearTranscations pfc = new ProcessPreFicoClearTranscations();
					pfc.processTransaction(groupId,rgtn);
					
					Logger.log("transaction sent for processing rgtn : "+rgtn, "PostFircoTransactionDaemon.java","PostFircoTransactionDaemon", null, Logger.INFO, groupId);
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4004 Error in getTransactionDtls()  ", "PostFircoTransactionDaemon.java","PostFircoTransactionDaemon", t, Logger.CRITICAL, groupId);
			}
		}
	}
	
	public ArrayList getTransactionList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append(" SELECT							");					
		query.append("		a.rgtn,						");//0
		query.append("		a.sendUserId,				");//1
		query.append("		a.sendCountryCode,			");//2
		query.append("		a.recvCountryCode			");//3
		query.append(" FROM								");  
		query.append("		transactions a  ,			");  
		query.append("		transactionstatusdetails b  "); 
		query.append(" WHERE							");	
		query.append("	  	a.rgtn = b.rgtn				");		
		query.append(" AND a.sendGroupId = ? 			");	
		query.append(" AND b.statuscode in ('181')		");

		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			Logger.log("getTransactionList query : "+query + "\n params : "+params, "TransactionPostFircoDaemon.java","TransactionPostFircoDaemon", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "TransactionPostFircoDaemon.java","TransactionPostFircoDaemon", t, Logger.CRITICAL,groupId);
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
