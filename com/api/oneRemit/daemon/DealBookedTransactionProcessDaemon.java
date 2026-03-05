package com.api.oneRemit.daemon;

import java.util.ArrayList;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.ProcessAmountArrivedTransaction;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class DealBookedTransactionProcessDaemon {
	
	SQLRepository repository = new SQLRepository();
	TransactionQueriesController txnQuriesCntrl = new TransactionQueriesController();
	
	public void callProcessTransaction(String groupId)
	{
		ArrayList txnData = new ArrayList();
		
		try
		{
			txnData  = getTransactionList(groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getTransactionDtls()  ", "DealBookedTransactionProcessDaemon.java","DealBookedTransactionProcessDaemon", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("getTransactionList txnData size : "+txnData.size() +" for groupid :"+ groupId, "DealBookedTransactionProcessDaemon.java","DealBookedTransactionProcessDaemon", null, Logger.INFO, groupId);
		
		if(txnData != null && txnData.size() > 0)
		{	
			try
			{
				for(int i=0; i<txnData.size(); i++)
				{
					String [] temp	= (String [])txnData.get(i);
					
					String rgtn 	= temp[0] == null ? "" : temp[0];
					
					ArrayList txnData1 = new ArrayList();
					try
					{
						txnData1 = txnQuriesCntrl.getTransactionDtl(groupId, "", rgtn);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling getTransactionDtl for rgtn :"+rgtn+":", "DealBookedTransactionProcessDaemon.java", "DealBookedTransactionProcessDaemon", t, Logger.CRITICAL, groupId);
					}
					
					ProcessAmountArrivedTransaction pamtTxn = new ProcessAmountArrivedTransaction();
					
					pamtTxn.amtArrivedProcessing(groupId, rgtn, txnData1,"AMT_COLL");
					
					Logger.log("transaction sent for processing AMT_COLL rgtn : "+rgtn, "DealBookedTransactionProcessDaemon.java","DealBookedTransactionProcessDaemon", null, Logger.INFO, groupId);
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4004 Error in getTransactionDtls()  ", "DealBookedTransactionProcessDaemon.java","DealBookedTransactionProcessDaemon", t, Logger.CRITICAL, groupId);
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
		query.append(" AND a.sendmodecode = 'ACH' 		");	
		query.append(" AND a.programcode = 'FER' 		");	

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
