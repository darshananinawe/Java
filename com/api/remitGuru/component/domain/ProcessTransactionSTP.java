package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.ThreadPoolTaskExecutor;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class ProcessTransactionSTP  implements Serializable{

	private static final long serialVersionUID = 1L;
	
	private SQLRepository repository;

	public ProcessTransactionSTP() {

		this.repository = new SQLRepository();
	}

	public int processTransactionSTP(String rgtnList, String fromStatus, String toStatus, String processName,
			String groupId) {

		int result = -1;

		Logger.log("Started ProcessTransactionSTP thread \n rgtnList : " + rgtnList + " - " + fromStatus + " - " + toStatus + " - " + processName + " - " + groupId, "ProcessTransactionSTP.java","ProcessTransactionSTP", null, Logger.INFO, groupId);

		try {
			String corePoolSizeval = EnvProperties.getPropertyValue("CORE_POOL_SIZE") ;
			String maxPoolSizeval = EnvProperties.getPropertyValue("MAX_POOL_SIZE") ;
			String queueSizeval = EnvProperties.getPropertyValue("QUEUE_SIZE") ;
			String keepAliveSecondsVal = EnvProperties.getPropertyValue("KEEP_ALIVE_SECONDS") ;
			
			int corePoolSize 	= corePoolSizeval.equals("") ? 1 : Integer.parseInt(corePoolSizeval);
			int maxPoolSize 	= maxPoolSizeval.equals("") ? 5 : Integer.parseInt(maxPoolSizeval);
			int queueSize 		= queueSizeval.equals("") ? 20 : Integer.parseInt(queueSizeval);
			int keepAliveSeconds = keepAliveSecondsVal.equals("") ? 60 : Integer.parseInt(keepAliveSecondsVal);
			
			ThreadPoolTaskExecutor executor = ThreadPoolTaskExecutor 
					.builder() 
					.setCorePoolSize(corePoolSize)
					.setMaxPoolSize(maxPoolSize)
					.setKeepAliveSeconds(keepAliveSeconds) 
					.setQueueCapacity(queueSize) 
					.build();

			updateTransactionStatus(rgtnList, groupId);
			
			executor.execute(new ProcessTransactionSTPExecutor(rgtnList, fromStatus, toStatus, processName, groupId));
			
			result = 1;
		} catch (Exception e) {
			result = -1;
			Logger.log("Error updating executing process thread", "ProcessTransactionSTP.java","ProcessTransactionSTP", e, Logger.CRITICAL, groupId);
		}

		Logger.log("End ProcessTransactionSTP thread result :" +result, "ProcessTransactionSTP.java","ProcessTransactionSTP", null, Logger.INFO, groupId);

		return result;
	}

	private int updateTransactionStatus(String rgtnList, String groupId) throws Exception {

		if (rgtnList.split(",").length < 1) {
			throw new IllegalArgumentException("Invalid rgtn List");
		}

		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try {
			updQry.append(" UPDATE	Transactions  SET		");
			updQry.append("		processingFlag 	= 'Y'		");
			updQry.append(" WHERE							");
			updQry.append(" 	rgtn IN (					");
			updQry.append(" " + rgtnList + "				");
			updQry.append(" 	)							");
			updQry.append("	AND	sendGroupId = ?				");

			params.add(groupId);
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);

		} catch (Throwable t) {
			Logger.log("Error updating transaction processing flag", "ProcessTransactionSTP.java","ProcessTransactionSTP", t, Logger.CRITICAL, groupId);
			throw new RuntimeException(t);
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}
}
