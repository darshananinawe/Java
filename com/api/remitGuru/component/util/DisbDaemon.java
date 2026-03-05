package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class DisbDaemon {

	SQLRepository repository = new RGUtil().getRepositoryObject();

	public void process(String strGroupId) {
		ArrayList<String[]> result = new ArrayList<String[]>();
//		String strGroupId = "IUK";

		BigDecimal accBal = new BigDecimal("0");
		BigDecimal minAmount = new BigDecimal("0");

		try {
			result = getPendingRgtnList(strGroupId);

			try {

				if (result != null && result.size() > 0) {
					minAmount = getMinAmount(strGroupId);

					String accNo = getGroupCountryWiseMandte(strGroupId, "IFT");

					String curr = result.get(0)[3];
					String mandateType = result.get(0)[4];

					HashMap<String, String> balApiResMap = new HashMap<String, String>();
					ArrayList<String> mandateAccData = new ArrayList<String>();
					mandateAccData.add(strGroupId);
					mandateAccData.add("-7"); // userId
					mandateAccData.add(accNo);// mandateAccNo
					mandateAccData.add(curr);// currencyDef --- need to add in table
					mandateAccData.add(mandateType);// mandateType

					balApiResMap = new Integrations().getAccBalanceCDCI(mandateAccData);
					accBal = new BigDecimal("0");

					if (null != balApiResMap && balApiResMap.size() > 0) {
						String apiStatus = balApiResMap.get("apiStatus");
						if ("S".equals(apiStatus)) {
							String accBalApi = balApiResMap.get("accBal");
							accBal = parseBalAmt(accBalApi);
						}
						else
							Logger.log("Balance API failed  accNo : " + accNo + " apiStatus : " + apiStatus, "DisbDaemon.java", "DisbDaemon", null, Logger.INFO,strGroupId);
					}
					else
						Logger.log("Balance API null  accNo : " + accNo, "DisbDaemon.java", "DisbDaemon", null, Logger.INFO,strGroupId);
				}

			} catch (Throwable t) {
				Logger.log("4003 Error in getMinAmount()  ", "DisbDaemon.java", "DisbDaemon", t, Logger.CRITICAL,strGroupId);
			}

		} catch (Throwable t) {
			Logger.log("4003 Error in getPendingRgtnList()  ", "DisbDaemon.java", "DisbDaemon", t, Logger.CRITICAL,strGroupId);
		}

		if (result != null && result.size() > 0) {
			String rgtnAcceptList = "";
			if (minAmount.compareTo(BigDecimal.ZERO) > 0 && accBal.compareTo(minAmount) > 0) // minAmt is not zero &
																								// CDCI balance is
																								// greater than minAmt
			{
				for (int i = 0; i < result.size(); i++) {
					String[] temp = (String[]) result.get(i);

					rgtnAcceptList += temp[0] + ",";
				}
				Logger.log("rgtnAcceptList  " + rgtnAcceptList, "DisbDaemon.java", "DisbDaemon", null, Logger.INFO,strGroupId);

				com.api.remitGuru.web.controller.ProcessTransactionSTPController ptstp = new com.api.remitGuru.web.controller.ProcessTransactionSTPController();
				try {
					ptstp.processTransactionSTP(rgtnAcceptList.substring(0, rgtnAcceptList.length() - 1), "202", "","TXN_DISB", strGroupId);
				} catch (Throwable t) {
					Logger.log("4003 Error in processTransactionSTP()  ", "DisbDaemon.java", "DisbDaemon", t,Logger.CRITICAL, strGroupId);
				}
			}
		}

	}

	private BigDecimal parseBalAmt(String accBalApi) {
		BigDecimal accBal = new BigDecimal("0");
		BigDecimal dividend = new BigDecimal("100");
		
		try {
			if (null != accBalApi && !"".equals(accBalApi)) {
				accBal = new BigDecimal(accBalApi);
				accBal = accBal.divide(dividend,2,0);
			}
		} catch (Throwable t) {
			Logger.log("Error while parsing amount :" + accBalApi + ":", "DisbDaemon.java", "DisbDaemon", t,Logger.CRITICAL);
		}
		return accBal;
	}

	public ArrayList getPendingRgtnList(String groupId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();

		try {
			selectQry.append("SELECT					");
			selectQry.append("		a.rgtn,				");// 0
			selectQry.append("		b.statusCode,		");// 1
			selectQry.append("		a.recvAccNumber, 	");// 2
			selectQry.append("		a.recvCurrencyCode, ");// 3
			selectQry.append("		b.mandateType 		");// 4
			selectQry.append("FROM						");
			selectQry.append("		Transactions a,				");
			selectQry.append("		TransactionStatusDetails b	");
			selectQry.append("WHERE						");
			selectQry.append("		a.rgtn = b.rgtn		");
			selectQry.append("AND	a.sendGroupId = ?	");
			selectQry.append("AND	b.statusCode in ('904','152','202','211','111')	");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			{
				selectQry.append("AND	b.updatedDate < (CURRENT_TIMESTAMP - interval '30' minute)  	");
			}
			else
			{
				selectQry.append("AND	b.updatedDate < DateADD(mi, -30, CURRENT_TIMESTAMP) 	");	
			}
			selectQry.append("AND	b.recordStatus = 'A' ");
			selectQry.append("AND   b.payAmount is not null ");
			selectQry.append("AND   b.payAmount > 0		 ");

			params.add(groupId);
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				Logger.log("Error in getPendingRgtnList execute query", "DisbDaemon.java", "DisbDaemon", t,Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in getPendingRgtnList ", "DisbDaemon.java", "DisbDaemon", t, Logger.CRITICAL, groupId);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}

	public BigDecimal getMinAmount(String groupId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList<String[]> result = new ArrayList();

		BigDecimal minAmt = new BigDecimal("0");
		try {
			selectQry.append("SELECT					");
			selectQry.append("		MIN(b.payAmount)	");// 0
			selectQry.append("FROM						");
			selectQry.append("		Transactions a,				");
			selectQry.append("		TransactionStatusDetails b	");
			selectQry.append("WHERE						");
			selectQry.append("		a.rgtn = b.rgtn		");
			selectQry.append("AND	a.sendGroupId = ?	");
			selectQry.append("AND	b.statusCode in ('904','152','202','211')	");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			{
				selectQry.append("AND	b.updatedDate < (CURRENT_TIMESTAMP - interval '30' minute )	");
			}
			else
			{
				selectQry.append("AND	b.updatedDate < DateADD(mi, -30, CURRENT_TIMESTAMP) 	");
			}
			selectQry.append("AND	b.recordStatus = 'A' ");
			selectQry.append("AND   b.payAmount is not null ");
			selectQry.append("AND   b.payAmount > 0		 ");

			params.add(groupId);
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				if (!result.isEmpty()) {
					String minAmtStr = result.get(0)[0];
					if (null != minAmtStr && !"".equals(minAmtStr)) {
						minAmt = new BigDecimal(minAmtStr);
					}
				}
			} catch (Throwable t) {
				Logger.log("Error in getPendingRgtnList execute query", "DisbDaemon.java", "DisbDaemon", t,Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in getPendingRgtnList ", "DisbDaemon.java", "DisbDaemon", t, Logger.CRITICAL, groupId);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return minAmt;
	}

	public String getGroupCountryWiseMandte(String groupId, String mandateCode) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		String vostroAcc = "";

		query.append(" SELECT					");
		query.append("		groupId,			");
		query.append("		countryCode,	    ");
		query.append("		mandateCode,		");
		query.append("		accountNo			");
		query.append(" FROM						");
		query.append("		GroupCountryMandate ");
		query.append(" WHERE 					");
		query.append("	   groupId = ?	    	");
		query.append(" AND isActive = 'Y'	    ");
		query.append(" AND mandateCode = ?	    ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(mandateCode);
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getGroupCountryWiseMandte", "DisbDaemon.java", "DisbDaemon", t, Logger.CRITICAL,groupId);
		} finally {
			query = null;
		}

		if (null != result && result.size() > 0) {
			String temp[] = (String[]) result.get(0);
			vostroAcc = temp[3];
		}

		return vostroAcc;
	}

}
