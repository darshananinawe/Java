package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
/**
 * @author adnan.sayed
 *
 */
public class staleTransactionDaemon {
	/**
	 * @param args
	 */
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	RGUtil rgUtil = new RGUtil();

	public void callStaleTxnDaemon(String groupId) {
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "staleTransaction_DAEMON");
		} catch (Exception e) {
			Logger.log("staleTransaction_DAEMON () >> Exception in checking Daemon Status groupId : " + groupId, "staleTransactionDaemon.java", "staleTransactionDaemon", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && daemonResult.size() > 0) {
			for (int i = 0; i < daemonResult.size(); i++) {
				String temp[] = (String[]) daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("\n\n staleTransaction_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "staleTransactionDaemon.java", "staleTransactionDaemon", null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) {
			int updateResult = -1;
			try {
				
					updateResult = updateStaleTransactionCritera(groupId);		
					
			} catch (Throwable t) {
				Logger.log("4003 Error in calling StaleIntegration()  ", "staleTransactionDaemon.java", "staleTransactionDaemon", t, Logger.CRITICAL, groupId);
			}
			// update TreasuryRate Integration data end
			Logger.log("\n 50 Final Result callStaleTxnDaemon updateResult :" + updateResult , "staleTransactionDaemon.java", "staleTransactionDaemon", null, Logger.INFO, groupId);

		} else {
			Logger.log("staleTransaction_DAEMON \n Daemon Status :" + daemonStatus + ": Stale Daemon Active :" + daemonIsActive, "staleTransactionDaemon.java", "staleTransactionDaemon", null, Logger.INFO, groupId);
		}
	}
	
	@SuppressWarnings("rawtypes")	
	public int updateStaleTransactionCritera(String groupId)
	{  
			ArrayList<Object> params		 = new ArrayList<Object>();
			ArrayList<Integer> paramTypes	 = new ArrayList<Integer>();
			ArrayList<String[]> result = new ArrayList<>();
		    long startTime = System.currentTimeMillis();
		    StringBuffer query = new StringBuffer();
		    int mailsSent = 0;
		    EventHandler eh = new EventHandler();

			/*updQry.append(" UPDATE 												");
			updQry.append(" TransactionStatusDetails							");
			updQry.append("	SET 												");
			updQry.append("		statusCode = '205'								");
			updQry.append("		,updatedBy = '-7'								");
			updQry.append("		,updatedDate = GETDATE()						");
			updQry.append("	FROM 												");
			updQry.append("		Transactions t									"); 
			updQry.append("		,TransactionStatusDetails tsd					"); 
			updQry.append("	WHERE												"); 
			updQry.append("	t.sendGroupId = ?									"); 
			updQry.append("	AND t.receiveModeCode in ('CP','DTD')				"); 
			updQry.append("	AND DATEDIFF(day, t.bookingDate, GETDATE()) >= 30	"); 
			updQry.append("	AND t.rgtn = tsd.rgtn								"); 
			updQry.append("	AND tsd.statusCode = '202'							"); 
			updQry.append("	AND tsd.recordStatus = 'A'							"); 
			
			params.add(groupID);
			paramTypes.add(0);*/
						
			try 
			{
				String StaleAfterDays = EnvProperties.getPropertyValue("ALN_STALE_AFTER_DAYS") == null ? "" : EnvProperties.getPropertyValue("ALN_STALE_AFTER_DAYS");
				StaleAfterDays = StaleAfterDays == "" ? "30" : StaleAfterDays;
							
			    Logger.log("*********** START OF TxnOnHoldDaemon For StaleAfterDays "+ StaleAfterDays +" **********", "staleTransactionDaemon.java", "staleTransactionDaemon", null, Logger.INFO, groupId);
			 
				query.append(" SELECT t.agencyid,  t.rgtn   	    			 ") 
				.append(" FROM transactions t	, transactionstatusdetails tsd   ") 
				.append(" WHERE t.sendgroupid = ?		                         ") 
				.append(" AND t.rgtn = tsd.rgtn                                  ") 
				.append(" AND tsd.statuscode = '402'                             ") 
				.append(" and ( DATEDIFF(DAY, t.bookingDate, GETDATE()) > " + StaleAfterDays + " )      "); 
				
			    params.add(groupId);
			    paramTypes.add(0);

			    try {
			        result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			        Logger.log("\n 105 selQry: " + query + "\n result : " + result.size() + " params " + params, "staleTransactionDaemon.jsp", "staleTransactionDaemon", null, Logger.INFO);
			    } catch (Throwable t) {
			        Logger.log("\n 107 Error in staleTransactionDaemon.", "staleTransactionDaemon.java", "staleTransactionDaemon", t, Logger.CRITICAL, groupId);
			    } finally {
			        query = null;
			    }

			    if (result != null && result.size() > 0) {
			        processRecordsInBatches(result, groupId);
			        Logger.log("\n 114 Number of records updated: " + result.size(), "staleTransactionDaemon.java", "staleTransactionDaemon", null, Logger.INFO, groupId);
			    }
				Logger.log(	"\n\n AT : 116" , "staleTransactionDaemon.jsp", "staleTransactionDaemon", null, Logger.INFO);	
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateSTALE", "staleTransactionDaemon.jsp", "staleTransactionDaemon", t, Logger.CRITICAL); 
			}
			finally
			{ 
				params         = null;
				paramTypes     = null;
			}

		    return mailsSent;
	}
	
	private void processRecordsInBatches(ArrayList<String[]> records, String groupId) {
	    final int batchSize = 50000; // Set an appropriate batch size based on performance testing
	    ArrayList<String[]> batch = new ArrayList<>();
	    for (int i = 0; i < records.size(); i++) {
	        batch.add(records.get(i));
	        if (batch.size() == batchSize || i == records.size() - 1) {
	            processBatch(batch, groupId);
	            batch.clear();
	        }
	    }
	}

	private void processBatch(ArrayList<String[]> batch, String groupId) {
	      StringBuffer query	=	new StringBuffer();		

		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();

	    query.append("UPDATE transactionstatusdetails SET statuscode = '205', updatedBy = 'SYSTEM', updatedDate = GETDATE() WHERE rgtn IN (");
	    for (int i = 0; i < batch.size(); i++) {
	        if (i > 0) query.append(", ");
	        query.append("?");
	        params.add(batch.get(i)[1]); // Add rgtn to params
	        paramTypes.add(0);
	    }
	    query.append(")");

	    try {
	        int updateResult = repository.executeQuery(query, params, paramTypes, groupId);
	        Logger.log("\n 160 Batch update result: " + updateResult + "\n query: " + query + "\n paramTypes: " + params, "staleTransactionDaemon.java", "staleTransactionDaemon", null, Logger.INFO, groupId);

	        for (String[] record : batch) {
	            String agencyID = record[0];
	            String rgtn = record[1];
	            EventHandler eh = new EventHandler();
	            eh.setGroupId(groupId);
	            eh.setLoginId(agencyID);
	            eh.setRgtn(rgtn);
	            eh.setEventName("ALN_TXN_EXPIRY_205");
	            eh.raiseEvent();
	            Logger.log("\n 171 Event raised for groupId: " + groupId + " agencyID: " + agencyID + " rgtn: " + rgtn, "staleTransactionDaemon.java", "staleTransactionDaemon", null, Logger.INFO, groupId);
	        }
	    } catch (Throwable t) {
	        Logger.log("Error in batch update", "staleTransactionDaemon.java", "staleTransactionDaemon", t, Logger.CRITICAL, groupId);
	    }
	}
	
	public ArrayList checkDaemonStatus(String groupId, String daemonName) {
		ArrayList daemonResult = new ArrayList();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");

		if (!"ORACLE".equals(repository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");

		query.append(" WHERE				");
		query.append(" 		groupId = ?		");
		query.append(" 	AND	daemonName = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(daemonName);
		paramTypes.add(0);

		try {
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in checkDaemonStatus", "staleTransactionDaemon.java", "staleTransactionDaemon", t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}
	
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		staleTransactionDaemon daemon = new staleTransactionDaemon();
		daemon.processDaemon();

	}
	
	public void processDaemon() {
		String daemon = "0";

		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();

		String datetime = bartDateFormat.format(currdt);

		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");

		try {
			if (!activeGroupIds.equals("")) {
				String[] grpArr = activeGroupIds.split(",");
				for (int i = 1; i < grpArr.length; i++) {
					if ("ALN".equals((String) grpArr[i])) {
						Logger.log("\n Daemon started at : " + datetime + " for groupId : " + ((String) grpArr[i]), "staleTransactionDaemon.java", "staleTransactionDaemon", null, Logger.INFO, ((String) grpArr[i]));
						
						staleTransactionDaemon callStaleDaemon = new staleTransactionDaemon();
						callStaleDaemon.callStaleTxnDaemon((String) grpArr[i]);
						
					}
				}
			}
			
		} catch (Throwable t) {
			Logger.log("Error in calling for loop Stale Daemon at Daemon : " + daemon, "staleTransactionDaemon.java", "staleTransactionDaemon", t, Logger.CRITICAL);
		}
	}

}
