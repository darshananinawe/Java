package com.api.remitGuru.webapi.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import com.api.remitGuru.component.util.Logger;

public class CommissionMgmtPerTxnCalculation {

	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String logName = "CommissionMgmtPerTxnCalculation", logFileName = "CommissionMgmtPerTxnCalculation.java";

	public ArrayList getTransactionTableData(String groupId, String rgtn) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();

		try {
			selectQry.append(" SELECT															");
			selectQry.append("		a.receiveModeCode,											");// 0
			selectQry.append("		a.agencyId,													");// 1
			selectQry.append("		isNULL(b.PAYOUTPROCESSINGPARTNER,a.PROCESSINGPARTNER),		");// 2
			selectQry.append("		a.sendCountryCode,											");// 3
			selectQry.append("		a.sendCurrencyCode,											");// 4
			selectQry.append("		a.recvCountryCode,											");// 5
			selectQry.append("		a.recvCurrencyCode,											");// 6
			selectQry.append("		a.convSendAmount,											");// 7
			selectQry.append("		a.recvAmount,												");// 8
			selectQry.append("		a.bookingDate,												");// 9
			selectQry.append("		a.sendRoleId,												");// 10
			selectQry.append("		a.groupTxnFee,												");// 11
			selectQry.append("		a.custTxnFee,												");// 12
			selectQry.append("		a.totalspread,												");// 13
			selectQry.append("		a.feeFlatPercFlag											");// 14
			selectQry.append(" FROM																");
			selectQry.append(" 	 	transactions a,												");
			selectQry.append(" 	 	TransactionStatusDetails b									");
			selectQry.append(" WHERE  															");
			selectQry.append("		a.sendgroupid = ?											");
			selectQry.append(" AND	a.rgtn = ?													");
			selectQry.append(" AND	a.rgtn = b.rgtn												");

			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getTransactionTableData selectQry : " + selectQry + "\n params : " + params
						+ "\n result : " + result.size(), logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in getTransactionTableData inner", logFileName, logName, t, Logger.CRITICAL);
			}
		} catch (Throwable t) {
			Logger.log("Error in getTransactionTableData outer", logFileName, logName, t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public ArrayList getAgentCommissionDefinationTableData(String groupId, ArrayList transactionsData,
			String commissionType, String definationRule) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();
		
		String agencyTypeIdForSlab = getCheckAgencyTypeId(groupId,(String)transactionsData.get(1));

		try {
			selectQry.append(" SELECT 												");
			selectQry.append("		commissionStructure,							");// 0
			selectQry.append("		commissionOn,									");// 1
			selectQry.append("		share,											");// 2
			selectQry.append("		shareType,										");// 3
			selectQry.append("		shareCurrencyCode,								");// 4
			selectQry.append("		parentAgencyShare,								");// 5
			selectQry.append("		remitType										");// 6
			selectQry.append(" FROM													");
			selectQry.append(" 	 	AgentCommissionShareRuleDtls					");
			selectQry.append(" WHERE  												");
			selectQry.append("		groupid = ?										");
			selectQry.append(" AND commissionStructure = 'PER_TRANSACTION'			");
			selectQry.append(" AND ISACTIVE='Y'										");
			selectQry.append(" AND remitType = 'SEND'								");
			selectQry.append(" AND receiveModeCode = ?								");
			selectQry.append(" AND agencyId = ?										");
			selectQry.append(" AND recvCountryCode = ?								");
			selectQry.append(" AND recvCurrencyCode = ?								");
			selectQry.append(" AND sendCountryCode = ?								");
			selectQry.append(" AND sendCurrencyCode = ?								");
			selectQry.append(" AND roleid = ?										");
			selectQry.append(" AND CONVERT(date,?, 126) >= CONVERT(date,effectiveDate, 126)					");
			selectQry.append(" AND ? BETWEEN rangeFrom AND rangeTo				");
			selectQry.append(" AND commissionOn = ?								");
			if("4".equals(agencyTypeIdForSlab))
			{
				selectQry.append("	AND	AGENCYTYPEID = '4'							");	
			}
			else
			{
				selectQry.append("	AND agencyTypeID IN ('2','3','5','6')									");
			}

			params.add(groupId);
			paramTypes.add(0);
			params.add((String) transactionsData.get(0));
			paramTypes.add(0);
			if ("Both".equalsIgnoreCase(definationRule)) {
				params.add((String) transactionsData.get(1));
				paramTypes.add(0);
				params.add((String) transactionsData.get(5));
				paramTypes.add(0);
				params.add((String) transactionsData.get(6));
				paramTypes.add(0);
			} else if ("SpecificAgency".equalsIgnoreCase(definationRule)) {
				params.add((String) transactionsData.get(1));
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
			} else if ("SpecificCountryCurrency".equalsIgnoreCase(definationRule)) {
				params.add("0");
				paramTypes.add(0);
				params.add((String) transactionsData.get(5));
				paramTypes.add(0);
				params.add((String) transactionsData.get(6));
				paramTypes.add(0);
			} else if ("All".equalsIgnoreCase(definationRule)) {
				params.add("0");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
			}

			params.add((String) transactionsData.get(3));
			paramTypes.add(0);
			params.add((String) transactionsData.get(4));
			paramTypes.add(0);
			params.add((String) transactionsData.get(7));
			paramTypes.add(0);
			params.add((String) transactionsData.get(11));
			paramTypes.add(0);
			params.add((String) transactionsData.get(12));
			paramTypes.add(0);
			params.add(commissionType);
			paramTypes.add(0);
			/*
			 * params.add((String)transactionsData.get(1)); paramTypes.add(0);
			 */

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getAgentCommissionDefinationTableData selectQry : " + selectQry + "\n params : " + params
						+ "\n result : " + result.size(), logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in getAgentCommissionDefinationTableData inner", logFileName, logName, t,
						Logger.CRITICAL);
			}
		} catch (Throwable t) {
			Logger.log("Error in getAgentCommissionDefinationTableData outer", logFileName, logName, t,
					Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public ArrayList getRecvAgentCommissionDefinationTableData(String groupId, ArrayList transactionsData,
			String commissionType, String definationRule) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();
		
		String agencyTypeIdForSlab = getCheckAgencyTypeId(groupId,(String)transactionsData.get(2));

		try {
			selectQry.append(" SELECT TOP 1											");
			selectQry.append("		commissionStructure,							");// 0
			selectQry.append("		commissionOn,									");// 1
			selectQry.append("		share,											");// 2
			selectQry.append("		shareType,										");// 3
			selectQry.append("		shareCurrencyCode,								");// 4
			selectQry.append("		parentAgencyShare,								");// 5
			selectQry.append("		remitType										");// 6
			selectQry.append(" FROM													");
			selectQry.append(" 	 	AgentCommissionShareRuleDtls					");
			selectQry.append(" WHERE  												");
			selectQry.append("		groupid = ?										");
			selectQry.append(" AND commissionStructure = 'PER_TRANSACTION'			");
			selectQry.append(" AND ISACTIVE='Y'										");
			selectQry.append(" AND remitType = 'RECV'								");
			selectQry.append(" AND receiveModeCode = ?								");
			selectQry.append(" AND agencyId = ?										");
			selectQry.append(" AND sendCountryCode = ?								");
			selectQry.append(" AND sendCurrencyCode = ?								");
			selectQry.append(" AND recvCountryCode = ?								");
			selectQry.append(" AND recvCurrencyCode = ?								");
			selectQry.append(" AND roleid = ?										");
		//	selectQry.append(" AND CONVERT(date,?, 126) >= CONVERT(date,effectiveDate, 126)					");
			selectQry.append(" AND ? >= effectiveDate  							");
			selectQry.append(" AND ? BETWEEN rangeFrom AND rangeTo				");
			selectQry.append(" AND commissionOn = ?								");
			if("4".equals(agencyTypeIdForSlab))
			{
				selectQry.append("	AND	AGENCYTYPEID = '4'							");	
			}
			else
			{
				selectQry.append("	AND agencyTypeID IN ('2','3','5','6')									");
			}

			params.add(groupId);
			paramTypes.add(0);
			params.add((String) transactionsData.get(0));
			paramTypes.add(0);
			if ("Both".equalsIgnoreCase(definationRule)) {
				params.add((String) transactionsData.get(2));
				paramTypes.add(0);
				params.add((String) transactionsData.get(3));
				paramTypes.add(0);
				params.add((String) transactionsData.get(4));
				paramTypes.add(0);
			} else if ("SpecificAgency".equalsIgnoreCase(definationRule)) {
				params.add((String) transactionsData.get(2));
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
			} else if ("SpecificCountryCurrency".equalsIgnoreCase(definationRule)) {
				params.add("0");
				paramTypes.add(0);
				params.add((String) transactionsData.get(3));
				paramTypes.add(0);
				params.add((String) transactionsData.get(4));
				paramTypes.add(0);
			} else if ("All".equalsIgnoreCase(definationRule)) {
				params.add("0");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
			}

			params.add((String) transactionsData.get(5));
			paramTypes.add(0);
			params.add((String) transactionsData.get(6));
			paramTypes.add(0);
			params.add((String) transactionsData.get(7));
			paramTypes.add(0);
			params.add((String) transactionsData.get(11));
			paramTypes.add(0);
			params.add((String) transactionsData.get(13));
			paramTypes.add(0);
			params.add(commissionType);
			paramTypes.add(0);
			/*
			 * params.add((String)transactionsData.get(2)); paramTypes.add(0);
			 */

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getRecvAgentCommissionDefinationTableData selectQry : " + selectQry + "\n params : "
						+ params + "\n result : " + result.size(), logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in getRecvAgentCommissionDefinationTableData inner", logFileName, logName, t,
						Logger.CRITICAL);
			}
		} catch (Throwable t) {
			Logger.log("Error in getRecvAgentCommissionDefinationTableData outer", logFileName, logName, t,
					Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public ArrayList checkTxnExisting(String groupId, String rgtn, String commissionStructure, String remitType) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();

		try {
			selectQry.append(" SELECT									");
			selectQry.append("		calServiceChrgGroupShareAmnt,		");// 0
			selectQry.append("		calAddServiceChrgGroupShareAmnt,	");// 1
			selectQry.append("		calFxGainGroupShareAmnt,			");// 2
			selectQry.append("		calGroupShareAmntInShareCurncy,		");// 3
			selectQry.append("		sendCommissionon,					");// 4
			selectQry.append("		calSendShareAmnt,					");// 5
			selectQry.append("		calSendShareAmntInShareCurncy,		");// 6
			selectQry.append("		recvCommissionOn,					");// 7
			selectQry.append("		calRecvShareAmnt,					");// 8
			selectQry.append("		calRecvShareAmntInShareCurncy,		");// 9
			selectQry.append("		calParentAgntSendShareAmnt,			");// 10
			selectQry.append("		calRecvParentAgntShareAmnt,			");// 11
			selectQry.append("		calSndParntAgtShrAmtInShareCur,		");// 12
			selectQry.append("		calRecParntAgtShrAmtInShareCur,		");// 13
			selectQry.append("		isSendCommissionCal,				");// 14
			selectQry.append("		isRecvCommissionCal					");// 15
			selectQry.append(" FROM										");
			selectQry.append(" 	 	GroupTxnComissionDtls				");
			selectQry.append(" WHERE  									");
			selectQry.append("		groupId = ?							");
			selectQry.append("	AND RGTN = ?							");
			/*
			 * if("SEND".equalsIgnoreCase(remitType)) {
			 * selectQry.append("	AND isSendCommissionCal = 'W'		"); } else
			 * if("RECV".equalsIgnoreCase(remitType)) {
			 * selectQry.append("	AND isRecvCommissionCal = 'W'		"); }
			 */

			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" checkTxnExisting selectQry : " + selectQry + "\n params : " + params + "\n result : "
						+ result.size(), logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in checkTxnExisting inner", logFileName, logName, t, Logger.CRITICAL);
			}
		} catch (Throwable t) {
			Logger.log("Error in checkTxnExisting outer", logFileName, logName, t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public ArrayList getShareCurrencyRate(String groupId, String currencyCode, String currencyType) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();

		try {
			selectQry.append(" SELECT									");
			selectQry.append("		usd_recvcurr_transfer_rate			");
			selectQry.append(" FROM										");
			selectQry.append(" 	 	TreasuraryRateMaster				");
			selectQry.append(" WHERE  									");
			selectQry.append("		recvCurrencyCode = ?				");

			params.add(currencyCode);
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getShareCurrencyRate selectQry : " + selectQry + "\n params : " + params + "\n result : "
						+ result.size(), logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in getShareCurrencyRate inner", logFileName, logName, t, Logger.CRITICAL);
			}
		} catch (Throwable t) {
			Logger.log("Error in getShareCurrencyRate outer", logFileName, logName, t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public int insertGroupTxnComissionDtlsData(ArrayList groupTxnList, String remitType) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;

		try {
			insQry.append(" Insert INTO GroupTxnComissionDtls			");
			insQry.append(" (groupId,									");
			insQry.append(" RGTN,										");

			if ("SEND".equalsIgnoreCase(remitType)) {
				insQry.append(" sendCommissionStructure,				");
				insQry.append(" sendCommissionOn,						");
				insQry.append(" sendShare,								");
				insQry.append(" sendShareType,							");
				insQry.append(" sendSareCurrencyCode,					");
				insQry.append(" isSendCommissionCal,					");
				if ("FxGain".equalsIgnoreCase((String) groupTxnList.get(3))) {
					insQry.append(" calFxGainSendShareAmnt,					");
				}
			} else if ("RECV".equalsIgnoreCase(remitType)) {
				insQry.append(" recvCommissionStructure,				");
				insQry.append(" recvCommissionOn,						");
				insQry.append(" recvShare,								");
				insQry.append(" recvShareType,							");
				insQry.append(" recvSareCurrencyCode,					");
				insQry.append(" isRecvCommissionCal,					");
				if ("FxGain".equalsIgnoreCase((String) groupTxnList.get(3))) {
					insQry.append(" calFxGainRecvShareAmnt,					");
				}
			}
			insQry.append(" parentAgencyShare,							");
			insQry.append(" calSendShareAmnt,							");
			insQry.append(" calSendShareAmntInShareCurncy,				");
			insQry.append(" calParentAgntSendShareAmnt,					");
			insQry.append(" calSndParntAgtShrAmtInShareCur,				");
			insQry.append(" calRecvShareAmnt,							");
			insQry.append(" calRecvShareAmntInShareCurncy,				");
			insQry.append(" calRecvParentAgntShareAmnt,					");
			insQry.append(" calRecParntAgtShrAmtInShareCur,				");
			insQry.append(" calServiceChrgGroupShareAmnt,				");
			insQry.append(" calAddServiceChrgGroupShareAmnt,			");
			insQry.append(" calFxGainGroupShareAmnt,					");
			insQry.append(" calGroupShareAmntInShareCurncy,				");
			insQry.append(" createdBy,									");
			insQry.append(" createdDate)								");
			insQry.append(" Values										");
			insQry.append(" (?,?,?,?,?,?,?,'W',							");
			if ("FxGain".equalsIgnoreCase((String) groupTxnList.get(3))) {
				insQry.append(" ?,						");
			}
			insQry.append(" CAST(? as numeric(12,5)), CAST(? as numeric(12,5)), CAST(? as numeric(12,5)), CAST(? as numeric(12,5)), CAST(? as numeric(12,5))		");
			insQry.append(" , CAST(? as numeric(12,5)), CAST(? as numeric(12,5)), CAST(? as numeric(12,5)), CAST(? as numeric(12,5)), CAST(? as numeric(12,5))	");
			insQry.append(" , CAST(? as numeric(12,5)), CAST(? as numeric(12,5)), CAST(? as numeric(12,5))															");
			insQry.append(" ,?,GETDATE())							");

			params.add((String) groupTxnList.get(0));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(1));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(2));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(3));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(4));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(5));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(6));
			paramTypes.add(0);

			if ("FxGain".equalsIgnoreCase((String) groupTxnList.get(3)) && "SEND".equalsIgnoreCase(remitType)) {
				params.add((String) groupTxnList.get(10));
				paramTypes.add(0);
			} else if ("FxGain".equalsIgnoreCase((String) groupTxnList.get(3)) && "RECV".equalsIgnoreCase(remitType)) {
				params.add((String) groupTxnList.get(14));
				paramTypes.add(0);
			}
			params.add((String) groupTxnList.get(7));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(10));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(11));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(12));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(13));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(14));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(15));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(16));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(17));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(19));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(20));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(21));
			paramTypes.add(0);
			params.add((String) groupTxnList.get(22));
			paramTypes.add(0);
			params.add("SYSTEM");
			paramTypes.add(0);

			try {
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String) groupTxnList.get(0));

				Logger.log("insertGroupTxnComissionDtlsData insQry : " + insQry + " \n params : " + params
						+ "\n insertResult : " + insertResult, logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in insertGroupTxnComissionDtlsData Inner : ", logFileName, logName, t,
						Logger.CRITICAL);
				insertResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in insertGroupTxnComissionDtlsData : ", logFileName, logName, t, Logger.CRITICAL);
			insertResult = -1;
		} finally {
			params = null;
			paramTypes = null;
			insQry = null;
		}

		return insertResult;
	}

	public int updateTxnData(ArrayList groupRecvTxnList, String dataCalAmt, String dataCalShareAmt,
			String dataCalParentAmt, String dataCalParentShareAmt, String alfaNowCommission,
			String alfaNowCommissionInShare, String remitType, String commissionOn) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updResult = -1;

		try {
			if ("SEND".equalsIgnoreCase(remitType)) {
				updQry.append(" UPDATE	GroupTxnComissionDtls  SET				");
				updQry.append("		calSendShareAmnt				= CAST(? as numeric(12,5)),		");
				updQry.append("		calSendShareAmntInShareCurncy	= CAST(? as numeric(12,5)),		");
				updQry.append("		calParentAgntSendShareAmnt		= CAST(? as numeric(12,5)),		");
				updQry.append("		calSndParntAgtShrAmtInShareCur	= CAST(? as numeric(12,5)),		");
				if ("SERVICECHARGE".equalsIgnoreCase(commissionOn)) {
					updQry.append("		calServiceChrgGroupShareAmnt	= CAST(? as numeric(12,5)),	");
				} else if ("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn)) {
					updQry.append("		calAddServiceChrgGroupShareAmnt	= CAST(? as numeric(12,5)),	");
				} else if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
					updQry.append("		calFxGainGroupShareAmnt	= CAST(? as numeric(12,5)),			");
					updQry.append(" 	calFxGainSendShareAmnt = CAST(? as numeric(12,5)),			");
				}
				updQry.append("		calGroupShareAmntInShareCurncy	= CAST(? as numeric(12,5)),		");
				updQry.append("		sendCommissionOn				= ?,		");
				updQry.append("		sendShare						= CAST(? as numeric(12,5)),		");
				updQry.append("		sendShareType					= ?,		");
				if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
					updQry.append("		sendSareCurrencyCode			= ?,		");
				}
				updQry.append("		sendCommissionStructure			= ?,		");
				updQry.append("		isSendCommissionCal				= 'W'		");
				updQry.append(" WHERE											");
				updQry.append("		groupId				= ?						");
				updQry.append("	AND	RGTN				= ?						");

				if (!"".equalsIgnoreCase(dataCalAmt) && !"0".equalsIgnoreCase(dataCalAmt)) {
					params.add(dataCalAmt);
					paramTypes.add(0);
				} else {
					params.add((String) groupRecvTxnList.get(10));
					paramTypes.add(0);
				}
				if (!"".equalsIgnoreCase(dataCalShareAmt) && !"0".equalsIgnoreCase(dataCalShareAmt)) {
					params.add(dataCalShareAmt);
					paramTypes.add(0);
				} else {
					params.add((String) groupRecvTxnList.get(11));
					paramTypes.add(0);
				}

				if (!"".equalsIgnoreCase(dataCalParentAmt) && !"0".equalsIgnoreCase(dataCalParentAmt)) {
					params.add(dataCalParentAmt);
					paramTypes.add(0);
				} else {
					params.add((String) groupRecvTxnList.get(12));
					paramTypes.add(0);
				}

				if (!"".equalsIgnoreCase(dataCalParentShareAmt) && !"0".equalsIgnoreCase(dataCalParentShareAmt)) {
					params.add(dataCalParentShareAmt);
					paramTypes.add(0);
				} else {
					params.add((String) groupRecvTxnList.get(13));
					paramTypes.add(0);
				}

				if (!"PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn)) {
					params.add(alfaNowCommission);
					paramTypes.add(0);
					if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
						params.add((String) groupRecvTxnList.get(10));
						paramTypes.add(0);
					}
				}
				params.add(alfaNowCommissionInShare);
				paramTypes.add(0);
				params.add((String) groupRecvTxnList.get(3));
				paramTypes.add(0);
				params.add((String) groupRecvTxnList.get(4));
				paramTypes.add(0);
				params.add((String) groupRecvTxnList.get(5));
				paramTypes.add(0);
				if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
					params.add((String) groupRecvTxnList.get(6));
					paramTypes.add(0);
				}
				params.add((String) groupRecvTxnList.get(2));
				paramTypes.add(0);
				params.add((String) groupRecvTxnList.get(0));
				paramTypes.add(0);
				params.add((String) groupRecvTxnList.get(1));
				paramTypes.add(0);
			} else if ("RECV".equalsIgnoreCase(remitType)) {
				updQry.append(" UPDATE	GroupTxnComissionDtls  SET				");
				updQry.append("		calRecvShareAmnt				= CAST(? as numeric(12,5)),		");
				updQry.append("		calRecvShareAmntInShareCurncy	= CAST(? as numeric(12,5)),		");
				updQry.append("		calRecvParentAgntShareAmnt		= CAST(? as numeric(12,5)),		");
				updQry.append("		calRecParntAgtShrAmtInShareCur	= CAST(? as numeric(12,5)),		");
				
				if ("SERVICECHARGE".equalsIgnoreCase(commissionOn)) {
					updQry.append("		calServiceChrgGroupShareAmnt	= CAST(? as numeric(12,5)),	");
				} else if ("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn)) {
					updQry.append("		calAddServiceChrgGroupShareAmnt	= CAST(? as numeric(12,5)),	");
				} else if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
					updQry.append("		calFxGainGroupShareAmnt	= CAST(? as numeric(12,5)),			");
					updQry.append("		calFxGainRecvShareAmnt = CAST(? as numeric(12,5)),			");
				}
				
				updQry.append("		calGroupShareAmntInShareCurncy	= CAST(? as numeric(12,5)),		");
				updQry.append("		recvCommissionOn				= ?,							");
				updQry.append("		recvShare						= CAST(? as numeric(12,5)),		");
				updQry.append("		recvShareType					= ?,							");
				
				if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
					updQry.append("		recvSareCurrencyCode			= ?,		");
				}
				
				updQry.append("		recvCommissionStructure			= ?,		");
				updQry.append("		isRecvCommissionCal				= 'W'		");
				updQry.append(" WHERE											");
				updQry.append("		groupId				= ?						");
				updQry.append("	AND	isRecvCommissionCalculated = 'N'			");
				updQry.append("	AND	RGTN				= ?						");

				if (!"".equalsIgnoreCase(dataCalAmt) && !"0".equalsIgnoreCase(dataCalAmt)) {
					params.add(dataCalAmt);
					paramTypes.add(0);
				} else {
					params.add((String) groupRecvTxnList.get(14));
					paramTypes.add(0);
				}
				if (!"".equalsIgnoreCase(dataCalShareAmt) && !"0".equalsIgnoreCase(dataCalShareAmt)) {
					params.add(dataCalShareAmt);
					paramTypes.add(0);
				} else {
					params.add((String) groupRecvTxnList.get(15));
					paramTypes.add(0);
				}

				if (!"".equalsIgnoreCase(dataCalParentAmt) && !"0".equalsIgnoreCase(dataCalParentAmt)) {
					params.add(dataCalParentAmt);
					paramTypes.add(0);
				} else {
					params.add((String) groupRecvTxnList.get(16));
					paramTypes.add(0);
				}
				if (!"".equalsIgnoreCase(dataCalParentShareAmt) && !"0".equalsIgnoreCase(dataCalParentShareAmt)) {
					params.add(dataCalParentShareAmt);
					paramTypes.add(0);
				} else {
					params.add((String) groupRecvTxnList.get(17));
					paramTypes.add(0);
				}

				if (!"PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn)) {
					params.add(alfaNowCommission);
					paramTypes.add(0);

					if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
						params.add((String) groupRecvTxnList.get(14));
						paramTypes.add(0);
					}
				}
				params.add(alfaNowCommissionInShare);
				paramTypes.add(0);
				params.add((String) groupRecvTxnList.get(3));
				paramTypes.add(0);
				params.add((String) groupRecvTxnList.get(4));
				paramTypes.add(0);
				params.add((String) groupRecvTxnList.get(5));
				paramTypes.add(0);
				if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
					params.add((String) groupRecvTxnList.get(6));
					paramTypes.add(0);
				}
				params.add((String) groupRecvTxnList.get(2));
				paramTypes.add(0);
				params.add((String) groupRecvTxnList.get(0));
				paramTypes.add(0);
				params.add((String) groupRecvTxnList.get(1));
				paramTypes.add(0);
			}

			try {
				Logger.log(" commissionOn updQry : " + commissionOn, logFileName, logName, null, Logger.INFO);
				updResult = repository.executeQuery(updQry, params, paramTypes, (String) groupRecvTxnList.get(0));

				Logger.log(
						" updateTxnData updQry : " + updQry + "\n params : " + params + "\n updResult : " + updResult,
						logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateTxnData inner ", logFileName, logName, t, Logger.CRITICAL);
				updResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateTxnData outer", logFileName, logName, t, Logger.CRITICAL);
			updResult = -1;
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}
		return updResult;
	}

	public int updateTxnFlagData(String groupId, String rgtn, String remitType, String flag) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updResult = -1;

		try {
			if ("SEND".equalsIgnoreCase(remitType)) {
				updQry.append(" UPDATE	GroupTxnComissionDtls  SET				");
				updQry.append("		isSendCommissionCal				= ?			");
				updQry.append(" WHERE											");
				updQry.append("		groupId				= ?						");
				updQry.append("	AND	RGTN				= ?						");

				params.add(flag);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				params.add(rgtn);
				paramTypes.add(0);
			} else if ("RECV".equalsIgnoreCase(remitType)) {
				updQry.append(" UPDATE	GroupTxnComissionDtls  SET				");
				updQry.append("		isRecvCommissionCal				= ?			");
				updQry.append(" WHERE											");
				updQry.append("		groupId				= ?						");
				updQry.append("	AND	RGTN				= ?						");

				params.add(flag);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				params.add(rgtn);
				paramTypes.add(0);
			}

			try {
				updResult = repository.executeQuery(updQry, params, paramTypes, groupId);

				Logger.log(" updateTxnFlagData updQry : " + updQry + "\n params : " + params + "\n updResult : "
						+ updResult, logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateTxnFlagData inner ", logFileName, logName, t, Logger.CRITICAL);
				updResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateTxnFlagData outer", logFileName, logName, t, Logger.CRITICAL);
			updResult = -1;
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}
		return updResult;
	}
	
	
	public int updateTxnRecvCommissionCalculatedFlag(String groupId, String rgtn, String remitType, String flag) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updResult = -1;

		try {
			if ("SEND".equalsIgnoreCase(remitType)) {
				updQry.append(" UPDATE	GroupTxnComissionDtls  SET				");
				updQry.append("		isRecvCommissionCalculated				= ?	");
				updQry.append(" WHERE											");
				updQry.append("		groupId				= ?						");
				updQry.append("	AND	RGTN				= ?						");

				params.add(flag);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				params.add(rgtn);
				paramTypes.add(0);
			} else if ("RECV".equalsIgnoreCase(remitType)) {
				updQry.append(" UPDATE	GroupTxnComissionDtls  SET				");
				updQry.append("		isRecvCommissionCalculated	 = ?			");
				updQry.append(" WHERE											");
				updQry.append("		groupId				= ?						");
				updQry.append("	AND	RGTN				= ?						");

				params.add(flag);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				params.add(rgtn);
				paramTypes.add(0);
			}

			try {
				updResult = repository.executeQuery(updQry, params, paramTypes, groupId);

				Logger.log(" updateTxnRecvCommissionCalculatedFlag updQry : " + updQry + "\n params : " + params + "\n updResult : "
						+ updResult, logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateTxnRecvCommissionCalculatedFlag inner ", logFileName, logName, t, Logger.CRITICAL);
				updResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateTxnRecvCommissionCalculatedFlag outer", logFileName, logName, t, Logger.CRITICAL);
			updResult = -1;
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}
		return updResult;
	}

	public ArrayList getWtdAvgRate(String groupId, String processingPartner, String recvCurrencyCode) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();

		try {
			selectQry.append(" SELECT isnull(CASE															");
			selectQry.append(" WHEN FUNDING_TYPE = 'DEAL_AGENT' THEN CAST(									");
			selectQry.append("     (SELECT top 1 weightedAvgRate_RecvCur FROM								");
			selectQry.append(
					"         GroupBankDealBalance WHERE agencyId=am.AGENCYID and sellingCurrencyCode=?) AS varchar)			");
			selectQry.append(" WHEN FUNDING_TYPE = 'RATE_AGENT' THEN CAST(									");
			selectQry.append("     (SELECT top 1 currencyRate FROM 											");
			selectQry.append(
					"         GroupInterimRate WHERE processingpartner = am.AGENCYID and currencyCode=? ) AS varchar)	");
			selectQry.append(" ELSE 'No Rate Found' END, ' ') AS Rate FROM									");
			selectQry.append(" AGENCYMASTER am WHERE groupid=? AND AGENCYID =?								");

			params.add(recvCurrencyCode);
			paramTypes.add(0);
			params.add(recvCurrencyCode);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(processingPartner);
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getWtdAvgRate selectQry : " + selectQry + "\n params : " + params + "\n result : "
						+ result.size(), logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in getWtdAvgRate inner", logFileName, logName, t, Logger.CRITICAL);
			}
		} catch (Throwable t) {
			Logger.log("Error in getWtdAvgRate outer", logFileName, logName, t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public String callCommissionPerTxn(String groupId, String rgtn, String remitType) {

		int counter = 4;
		String noDefFoundSend = "false", noDefFoundRecv = "false";

		ArrayList commissionTypeData = new ArrayList();
		commissionTypeData.add("SERVICECHARGE");
		commissionTypeData.add("ADDITIONALSERVICECHARGE");
		commissionTypeData.add("FXGAIN");
		commissionTypeData.add("PRINCIPALAMOUNT");

		ArrayList getTransactionTableDataResult = new ArrayList();

		try {
			getTransactionTableDataResult = getTransactionTableData(groupId, rgtn);
			Logger.log("getTransactionTableDataResult :  " + getTransactionTableDataResult.size(), logFileName, logName,
					null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error in getTransactionTableDataResult ", logFileName, logName, t, Logger.CRITICAL);
		}

		if (getTransactionTableDataResult != null && getTransactionTableDataResult.size() > 0  && "SEND".equalsIgnoreCase(remitType)) {
			for (int i = 0; i < counter; i++) {
				ArrayList transactionsData = new ArrayList();
				double fxGainCharges = 0.0;
				String receiveModeCode = "", agencyId = "", processingPartner = "", sendCountryCode = "",
						sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", enteredAmount = "",
						recvAmount = "", bookingDate = "", sendRoleId = "", groupTxnFee = "", custTxnFee = "",
						totalspread = "", feeFlatPercFlag = "", amountToChargedOn = "";

				ArrayList getCurrencyResult = new ArrayList();
				ArrayList getShareCurrencyResult = new ArrayList();

				String commissionStructure = "", commissionOn = "", share = "", shareType = "", shareCurrencyCode = "",
						parentAgencyShare = "", usdShareCurrencyRate = "", usdCurrencyRate = "";
				String calShareAmt = "0", calSuperShareAmt = "0";
				String calSendShareAmnt = "0", calSendShareAmntInShareCurncy = "0", calParentAgntSendShareAmnt = "0",
						calSndParntAgtShrAmtInShareCur = "0";
				String calGroupShareAmnt = "0", calGroupShareAmntInShareCurncy = "0";
				

				String[] temp1 = (String[]) getTransactionTableDataResult.get(0);
				receiveModeCode = (temp1[0] == null) ? "" : temp1[0];
				agencyId = (temp1[1] == null) ? "" : temp1[1];
				processingPartner = (temp1[2] == null) ? "" : temp1[2];
				sendCountryCode = (temp1[3] == null) ? "" : temp1[3];
				sendCurrencyCode = (temp1[4] == null) ? "" : temp1[4];
				recvCountryCode = (temp1[5] == null) ? "" : temp1[5];
				recvCurrencyCode = (temp1[6] == null) ? "" : temp1[6];
				enteredAmount = (temp1[7] == null) ? "" : temp1[7];
				recvAmount = (temp1[8] == null) ? "" : temp1[8];
				bookingDate = (temp1[9] == null) ? "" : temp1[9];
				sendRoleId = (temp1[10] == null) ? "" : temp1[10];
				groupTxnFee = (temp1[11] == null) ? "" : temp1[11];
				custTxnFee = (temp1[12] == null) ? "" : temp1[12];
				totalspread = (temp1[13] == null) ? "" : temp1[13];
				feeFlatPercFlag = (temp1[14] == null) ? "" : temp1[14];

				Logger.log("Send Section : \n receiveModeCode : " + receiveModeCode + "\n agencyId : " + agencyId
						+ "\n processingPartner : " + processingPartner + "\n sendCountryCode : " + sendCountryCode
						+ "\n sendCurrencyCode : " + sendCurrencyCode + "\n recvCountryCode : " + recvCountryCode
						+ "\n recvCurrencyCode : " + recvCurrencyCode + "\n enteredAmount : " + enteredAmount
						+ "\n recvAmount : " + recvAmount + "\n bookingDate : " + bookingDate + "\n sendRoleId : "
						+ sendRoleId + "\n groupTxnFee : " + groupTxnFee + "\n custTxnFee : " + custTxnFee
						+ "\n totalspread : " + totalspread + "\n feeFlatPercFlag : " + feeFlatPercFlag, logFileName,
						logName, null, Logger.INFO);

				ArrayList getRgtnResult = new ArrayList();
				try {
					getRgtnResult = getRgtnChecked(groupId, rgtn, "SEND");
					Logger.log("getRgtnResult :  " + getRgtnResult.size(), logFileName, logName, null, Logger.INFO);
				} catch (Throwable t) {
					Logger.log("Error in getRgtnResult ", logFileName, logName, t, Logger.CRITICAL);
				}

				if (getRgtnResult != null && getRgtnResult.size() > 0) {
					Logger.log("Rgtn is already calculated :  " + rgtn, logFileName, logName, null, Logger.INFO);
				} else {
					transactionsData.add(receiveModeCode);
					transactionsData.add(agencyId);
					transactionsData.add(processingPartner);
					transactionsData.add(sendCountryCode);
					transactionsData.add(sendCurrencyCode);
					transactionsData.add(recvCountryCode);
					transactionsData.add(recvCurrencyCode);
					transactionsData.add(sendRoleId);
					transactionsData.add(groupTxnFee);
					transactionsData.add(custTxnFee);
					transactionsData.add(totalspread);
					transactionsData.add(bookingDate);
					transactionsData.add(enteredAmount);
					transactionsData.add(recvAmount);
					transactionsData.add(feeFlatPercFlag);

					if ("P".equalsIgnoreCase(feeFlatPercFlag)) {
						groupTxnFee = String
								.valueOf((Double.parseDouble(enteredAmount) * Double.parseDouble(groupTxnFee)) / 100);
						custTxnFee = String
								.valueOf((Double.parseDouble(enteredAmount) * Double.parseDouble(custTxnFee)) / 100);
						Logger.log("Send Section : \n Charges in Percentage  calculation :  " + groupTxnFee
								+ "\n custTxnFee : " + custTxnFee, logFileName, logName, null, Logger.INFO);
					}

					if ("SERVICECHARGE".equalsIgnoreCase((String) commissionTypeData.get(i))) {
						amountToChargedOn = groupTxnFee;
					} else if ("ADDITIONALSERVICECHARGE".equalsIgnoreCase((String) commissionTypeData.get(i))) {
						amountToChargedOn = custTxnFee;
					} else if ("PRINCIPALAMOUNT".equalsIgnoreCase((String) commissionTypeData.get(i))) {
						amountToChargedOn =  enteredAmount;
					}

					Logger.log("Send Section amountToChargedOn :  " + amountToChargedOn, logFileName, logName, null,
							Logger.INFO);  //Send Section amountToChargedOn :  0.000000 AC-1630
					// For Specific AGENCYID and CountryCurrency
					ArrayList getAgentCommissionDefinationTableDataResult = new ArrayList();

					try {
						getAgentCommissionDefinationTableDataResult = getAgentCommissionDefinationTableData(groupId,
								transactionsData, (String) commissionTypeData.get(i), "Both");
						Logger.log(
								"Send Section getAgentCommissionDefinationTableDataResult :  "
										+ getAgentCommissionDefinationTableDataResult.size(),
								logFileName, logName, null, Logger.INFO);
					} catch (Throwable t) {
						Logger.log("Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t,
								Logger.CRITICAL);
					}

					if (getAgentCommissionDefinationTableDataResult != null
							&& getAgentCommissionDefinationTableDataResult.size() > 0) {
						for (int j = 0; j < getAgentCommissionDefinationTableDataResult.size(); j++) {
							String[] temp10 = (String[]) getAgentCommissionDefinationTableDataResult.get(j);
							commissionStructure = (temp10[0] == null) ? "" : temp10[0];
							commissionOn = (temp10[1] == null) ? "" : temp10[1];
							share = (temp10[2] == null) ? "" : temp10[2];
							shareType = (temp10[3] == null) ? "" : temp10[3];
							shareCurrencyCode = (temp10[4] == null) ? "" : temp10[4];
							parentAgencyShare = (temp10[5] == null) ? "" : temp10[5];

							Logger.log(
									"\n 950 Send Section commissionStructure :  " + commissionStructure + "\n commissionOn : "
											+ commissionOn + "\n*** share : " + share + "\n shareType : " + shareType
											+ "\n shareCurrencyCode : " + shareCurrencyCode + "\n parentAgencyShare : "
											+ parentAgencyShare + "\n remitType : " + remitType,
									logFileName, logName, null, Logger.INFO);
							try {
								getCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV");
								Logger.log("Send Section getCurrencyResult :  " + getCurrencyResult.size(), logFileName,
										logName, null, Logger.INFO);
							} catch (Throwable t) {
								Logger.log("Error in getCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
							}

							try {
								if ("".equalsIgnoreCase(shareCurrencyCode)) {
									shareCurrencyCode = sendCurrencyCode;
								}
								getShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode, "RECV");
								Logger.log("Send Section getShareCurrencyResult :  " + getShareCurrencyResult.size(),
										logFileName, logName, null, Logger.INFO);
							} catch (Throwable t) {
								Logger.log("1087 Error in getShareCurrencyResult ", logFileName, logName, t,
										Logger.CRITICAL);
							}

							if (getShareCurrencyResult != null && getShareCurrencyResult.size() > 0) {
								String[] temp2 = (String[]) getShareCurrencyResult.get(0);
								usdShareCurrencyRate = (temp2[0] == null) ? "" : temp2[0];
							}

							try {
								if (getCurrencyResult != null && getCurrencyResult.size() > 0) {
									String[] temp3 = (String[]) getCurrencyResult.get(0);
									usdCurrencyRate = (temp3[0] == null) ? "" : temp3[0];

									Logger.log("\n 984 Send Section ServiceCharge Currency Rate :  \n Share Currency Rate : "
											+ usdShareCurrencyRate + " " + shareCurrencyCode
											+ "\n Send Currency Rate : " + usdCurrencyRate + " " + sendCurrencyCode,
											logFileName, logName, null, Logger.INFO);

									if ("FXGAIN".equalsIgnoreCase((String) commissionTypeData.get(i))) {
										double sendAmountInUsd = Double.parseDouble(enteredAmount)
												* Double.parseDouble(usdCurrencyRate);
										String wtdAvgRate = "";

										ArrayList getWtdAvgRateResult = new ArrayList();
										try {
											getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,
													recvCurrencyCode);
											Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(), logFileName,
													logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if (getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0) {
											String[] temp21 = (String[]) getWtdAvgRateResult.get(0);
											wtdAvgRate = (temp21[0] == null) ? "" : temp21[0];
										}

										double alfaNowPayingInUsd = Double.parseDouble(recvAmount)
												/ Double.parseDouble(wtdAvgRate);
										fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
										amountToChargedOn = String.valueOf(fxGainCharges);

										Logger.log(
												"\n 1015 Send Section : sendAmountInUsd Charges :  " + sendAmountInUsd
														+ "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd
														+ "\n wtdAvgRate : " + wtdAvgRate,
												logFileName, logName, null, Logger.INFO);
										Logger.log(
												"Send Section : FxGain Charges :  " + fxGainCharges
														+ "\n amountToChargedOn : " + amountToChargedOn,
												logFileName, logName, null, Logger.INFO);

										// Calculated Service Chrg in Equ USD
										calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
										
									

										calSuperShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
									}
									else {
										// Calculated Service Chrg in Equ USD
										calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
												* Double.parseDouble(usdCurrencyRate)));

										calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
												* Double.parseDouble(usdCurrencyRate)));
									}
									
									BigDecimal bdAmountToChargedOn = new BigDecimal(amountToChargedOn);
									bdAmountToChargedOn = bdAmountToChargedOn.setScale(6, RoundingMode.HALF_UP);
									Logger.log("\n 1038 Service Charge Amount : ServiceCharge Amount :  " + amountToChargedOn
											+ "\n 1039 *** Service charge in USD : " + calShareAmt + "\n calSuperShareAmt : "
											+ calSuperShareAmt + "\n recvCurrencyCode ; " + recvCurrencyCode + "\n bdAmountToChargedOn: " +bdAmountToChargedOn.toPlainString(),
											logFileName, logName, null, Logger.INFO);

									BigDecimal bdShare = BigDecimal.ZERO;
									BigDecimal bdRate = BigDecimal.ZERO;
									BigDecimal calSendShareAmntBD = BigDecimal.ZERO;
									BigDecimal bdCalParentAgntSendShareAmnt1 = BigDecimal.ZERO;

									if ("SEND".equalsIgnoreCase(remitType)) {
										if ("F".equalsIgnoreCase(shareType)) {
											calSendShareAmnt = String.valueOf(Double.parseDouble(share)
													* Double.parseDouble(usdShareCurrencyRate));

											if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
												calSendShareAmntInShareCurncy = String
														.valueOf((Double.parseDouble(share)));

												calSndParntAgtShrAmtInShareCur = String
														.valueOf(Double.parseDouble(parentAgencyShare));
											}
											
											calParentAgntSendShareAmnt = String
													.valueOf(Double.parseDouble(parentAgencyShare)
															* Double.parseDouble(usdShareCurrencyRate));
											
											//xxxxx AC-1630 Test xxxxxxxxxxxxxxxxxxxxxxx
											BigDecimal bdParentAgencyShare = new BigDecimal(parentAgencyShare);
											BigDecimal bdUsdShareCurrencyRate = new BigDecimal(usdShareCurrencyRate);

				
											 bdCalParentAgntSendShareAmnt1 = bdParentAgencyShare
											    .multiply(bdUsdShareCurrencyRate)
											    .setScale(8, RoundingMode.HALF_UP);
											
											
											if (share != null && !share.isEmpty()) {
											    bdShare = new BigDecimal(share);
											}
											
											if (usdShareCurrencyRate != null && !usdShareCurrencyRate.isEmpty()) {
												bdRate = new BigDecimal(usdShareCurrencyRate);
											}
											

											calSendShareAmntBD = bdShare.multiply(bdRate);
											calSendShareAmntBD = calSendShareAmntBD.setScale(8, RoundingMode.HALF_UP);
											
											
											//xxxxx AC-1630 Test xxxxxxxxxxxxxxxxxxxxxxx

											Logger.log("\n 1059 Send ServiceCharge Flat Calculation : \n calSendShareAmnt : "
													+ calSendShareAmnt + "\n calSendShareAmntInShareCurncy : "
													+ calSendShareAmntInShareCurncy + "\n calParentAgntSendShareAmnt : "
													+ calParentAgntSendShareAmnt
													+ "\n calSndParntAgtShrAmtInShareCur : "
													+ calSndParntAgtShrAmtInShareCur + "\n***1080 share value : " + share
													+ "\n parent agency share value : " + parentAgencyShare +"\n ***1074 bdShare: "+bdShare
													+"\n *** bdRate: "+bdRate+"\n ***calSendShareAmntBD: "+calSendShareAmntBD+"\n*** calSendShareAmtBD String: "+
													calSendShareAmntBD.toPlainString()+"\n ***1102 bdCalParentAgntSendShareAmnt: "+bdCalParentAgntSendShareAmnt1.toPlainString(),
													logFileName, logName, null, Logger.INFO);

										} else if ("P".equalsIgnoreCase(shareType)) {
											calSendShareAmnt = String.valueOf(
													(Double.parseDouble(calShareAmt) * Double.parseDouble(share))
															/ 100);

											if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
												calSendShareAmntInShareCurncy = String
														.valueOf((Double.parseDouble(amountToChargedOn)
																* Double.parseDouble(share)) / 100);

												calSndParntAgtShrAmtInShareCur = String
														.valueOf((Double.parseDouble(amountToChargedOn)
																* Double.parseDouble(parentAgencyShare)) / 100);
											}

											calParentAgntSendShareAmnt = String.valueOf((Double.parseDouble(calShareAmt)
													* Double.parseDouble(parentAgencyShare)) / 100);

											Logger.log(
													"\n 1087 Send ServiceCharge Percentage Calculation : \n calSendShareAmnt : "
															+ calSendShareAmnt + "\n calSendShareAmntInShareCurncy : "
															+ calSendShareAmntInShareCurncy
															+ "\n calParentAgntSendShareAmnt : "
															+ calParentAgntSendShareAmnt
															+ "\n calSndParntAgtShrAmtInShareCur : "
															+ calSndParntAgtShrAmtInShareCur + "\n share value : "
															+ share + "\n parent agency share value : "
															+ parentAgencyShare + "\n 1123 BD calSendShareAmntBD: "+calSendShareAmntBD.toPlainString(),
													logFileName, logName, null, Logger.INFO);
										}

										calGroupShareAmnt = String.valueOf(
												Double.parseDouble(calShareAmt) - Double.parseDouble(calSendShareAmnt)
														- Double.parseDouble(calParentAgntSendShareAmnt));
										calGroupShareAmntInShareCurncy = String.valueOf(Double.parseDouble(calShareAmt)
												- Double.parseDouble(calSendShareAmntInShareCurncy));
										
										//xxxxx AC-1630 Test xxxxxxxxxxxxxxxxxxxxxxx
										BigDecimal bdCalShareAmt = new BigDecimal(calShareAmt);
										BigDecimal bdCalSendShareAmnt = new BigDecimal(calSendShareAmnt);
										BigDecimal bdCalParentAgntSendShareAmnt = new BigDecimal(calParentAgntSendShareAmnt);
										
										BigDecimal bdCalShareAmt1 = bdAmountToChargedOn;

										
										BigDecimal bdCalGroupShareAmnt = bdCalShareAmt.subtract(bdCalSendShareAmnt)
										    .subtract(bdCalParentAgntSendShareAmnt);
										
										BigDecimal bdCalGroupShareAmnt1 = bdCalShareAmt1.subtract(calSendShareAmntBD)
											    .subtract(bdCalParentAgntSendShareAmnt);

										bdCalGroupShareAmnt = bdCalGroupShareAmnt.setScale(8, RoundingMode.HALF_UP);
										
										//xxxxx AC-1630 Test xxxxxxxxxxxxxxxxxxxxxxx

										Logger.log("\n 1136 Alfanow Send Commission for ServiceCharge : \n calGroupShareAmnt : "
												+ calGroupShareAmnt + "\n calShareAmt : " + calShareAmt
												+ "\n  calSendShareAmnt :  " + calSendShareAmnt
												+ "\n  calParentAgntSendShareAmnt :  " + calParentAgntSendShareAmnt 
												+ "\n bdCalShareAmt1: "+bdCalShareAmt1.toPlainString()
												+ "\n ***bdCalShareAmt: "+bdCalShareAmt.toPlainString()
												+ "\n ***bdCalSendShareAmnt: "+bdCalSendShareAmnt.toPlainString()
												+ "\n calSendShareAmntBD: "+calSendShareAmntBD.toPlainString()
												+ "\n *** 1145 BD bdCalGroupShareAmnt: "+bdCalGroupShareAmnt.toPlainString()
												+ "\n 1154 Raw BD Value bdCalGroupShareAmnt1"+bdCalGroupShareAmnt1.toPlainString(),
												logFileName, logName, null, Logger.INFO);
									}
								}
							} catch (Throwable t) {
								Logger.log("1195 Error in getShareCurrencyResult ", logFileName, logName, t,
										Logger.CRITICAL);
							}

							if ("SERVICECHARGE".equalsIgnoreCase(commissionOn)) {
								Logger.log("inside SERVICECHARGE :  " + commissionOn, logFileName, logName, null,
										Logger.INFO);
								ArrayList groupTxnList = new ArrayList(); 
								ArrayList cehckBookedTxnForSend = new ArrayList();

								groupTxnList.add(groupId); // 0
								groupTxnList.add(rgtn); // 1
								groupTxnList.add(commissionStructure); // 2
								groupTxnList.add(commissionOn); // 3
								groupTxnList.add(share); // 4
								groupTxnList.add(shareType); // 5
								groupTxnList.add(shareCurrencyCode); // 6
								groupTxnList.add(parentAgencyShare); // 7
								groupTxnList.add(calShareAmt); // 8
								groupTxnList.add(calSuperShareAmt); // 9
								groupTxnList.add(calSendShareAmnt); // 10
								groupTxnList.add(calSendShareAmntInShareCurncy); // 11
								groupTxnList.add(calParentAgntSendShareAmnt); // 12
								groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
								groupTxnList.add("0.00000"); // 14
								groupTxnList.add("0.00000"); // 15
								groupTxnList.add("0.00000"); // 16
								groupTxnList.add("0.00000"); // 17
								groupTxnList.add(remitType); // 18
								groupTxnList.add(calGroupShareAmnt); // 19
								groupTxnList.add("0"); // 20
								groupTxnList.add("0"); // 21
								groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

								try {
									cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn, commissionStructure,
											remitType);
									Logger.log("checkTxnExisting Method Size :  " + cehckBookedTxnForSend.size(),
											logFileName, logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in checkTxnExisting ", logFileName, logName, t, Logger.CRITICAL);
								}

								if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
									String alfaNowServiceChrgCommission = "0", alfaNowAddServiceChrgCommission = "0",
											alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
											commissionOnSendData = "", commissionOnRecvData = "",
											calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",
											calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0",
											isSendCommissionCal = "", isRecvCommissionCal = "";

									String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
									alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
									alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
									alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[1];
									alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
									commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
									calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
									calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
									commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
									calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
									calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
									isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
									isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

									Logger.log(
											"Send ServiceChargeexisting RGTN data \n alfaNowServiceChrgCommission :  "
													+ alfaNowServiceChrgCommission
													+ "\n alfaNowAddServiceChrgCommission : "
													+ alfaNowAddServiceChrgCommission + "\n alfaNowFxGainCommission : "
													+ alfaNowFxGainCommission + "\n alfaNowCommissionInShare : "
													+ alfaNowCommissionInShare + "\n commissionOnSendData : "
													+ commissionOnSendData + "\n calServiceChrgSendAmnt : "
													+ calServiceChrgSendAmnt + "\n calServiceChrgSendShareAmnt : "
													+ calServiceChrgSendShareAmnt + "\n commissionOnRecvData : "
													+ commissionOnRecvData + "\n calParentSendAgntShareAmnt : "
													+ calParentSendAgntShareAmnt,
											logFileName, logName, null, Logger.INFO);

									calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
											+ Double.parseDouble(calSendShareAmnt)));

									calParentSendAgntShareAmnt = String
											.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
													+ Double.parseDouble(calParentAgntSendShareAmnt)));

									calServiceChrgSendShareAmnt = String
											.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
													+ Double.parseDouble(calSendShareAmntInShareCurncy)));

									calParentSendAgntSendShareAmnt = String
											.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
													+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

									if ("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission)) {
										alfaNowServiceChrgCommission = String
												.valueOf((Double.parseDouble(calGroupShareAmnt)));
									} else {
										alfaNowServiceChrgCommission = String
												.valueOf((Double.parseDouble(alfaNowServiceChrgCommission)
														- Double.parseDouble(calSendShareAmnt)
														- Double.parseDouble(calParentAgntSendShareAmnt)));
									}

									alfaNowCommissionInShare = String
											.valueOf((Double.parseDouble(alfaNowCommissionInShare)
													+ Double.parseDouble(calSendShareAmntInShareCurncy)));

									Logger.log(
											"Send ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
													+ alfaNowServiceChrgCommission + "\n calServiceChrgSendAmnt : "
													+ calServiceChrgSendAmnt + "\n calServiceChrgSendShareAmnt : "
													+ calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : "
													+ calParentSendAgntShareAmnt,
											logFileName, logName, null, Logger.INFO);

									int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
											calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
											calParentSendAgntSendShareAmnt, alfaNowServiceChrgCommission,
											alfaNowCommissionInShare, "SEND", "SERVICECHARGE");
								} else {
									try {
										int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
										Logger.log("\n*** 1236 getShareCurrencyResult :  " + result + "\n GroupTxn Request:-" + groupTxnList.toString(), logFileName, logName, null,
												Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}
								}
							} else if ("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn)) {
								Logger.log("inside ADDITIONALSERVICECHARGE :  " + commissionOn, logFileName, logName,
										null, Logger.INFO);
								ArrayList groupTxnList = new ArrayList();
								ArrayList cehckBookedTxnForSend = new ArrayList();

								groupTxnList.add(groupId); // 0
								groupTxnList.add(rgtn); // 1
								groupTxnList.add(commissionStructure); // 2
								groupTxnList.add(commissionOn); // 3
								groupTxnList.add(share); // 4
								groupTxnList.add(shareType); // 5
								groupTxnList.add(shareCurrencyCode); // 6
								groupTxnList.add(parentAgencyShare); // 7
								groupTxnList.add(calShareAmt); // 8
								groupTxnList.add(calSuperShareAmt); // 9
								groupTxnList.add(calSendShareAmnt); // 10
								groupTxnList.add(calSendShareAmntInShareCurncy); // 11
								groupTxnList.add(calParentAgntSendShareAmnt); // 12
								groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
								groupTxnList.add("0.00000"); // 14
								groupTxnList.add("0.00000"); // 15
								groupTxnList.add("0.00000"); // 16
								groupTxnList.add("0.00000"); // 17
								groupTxnList.add(remitType); // 18
								groupTxnList.add("0"); // 19
								groupTxnList.add(calGroupShareAmnt); // 20
								groupTxnList.add("0"); // 21
								groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

								try {
									cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn, commissionStructure,
											remitType);
									Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(), logFileName,
											logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}

								if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
									String alfaNowServiceChrgCommission = "0", alfaNowAddServiceChrgCommission = "0",
											alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
											commissionOnSendData = "", commissionOnRecvData = "",
											calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",
											calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0",
											isSendCommissionCal = "", isRecvCommissionCal = "";
									String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
									alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
									alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
									alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
									alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
									commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
									calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
									calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
									commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
									calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
									calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
									isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
									isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

									Logger.log(
											"Send AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
													+ alfaNowServiceChrgCommission
													+ "\n alfaNowAddServiceChrgCommission : "
													+ alfaNowAddServiceChrgCommission + "\n alfaNowFxGainCommission : "
													+ alfaNowFxGainCommission + "\n alfaNowCommissionInShare : "
													+ alfaNowCommissionInShare + "\n commissionOnSendData : "
													+ commissionOnSendData + "\n calServiceChrgSendAmnt : "
													+ calServiceChrgSendAmnt + "\n calServiceChrgSendShareAmnt : "
													+ calServiceChrgSendShareAmnt + "\n commissionOnRecvData : "
													+ commissionOnRecvData + "\n calParentSendAgntShareAmnt : "
													+ calParentSendAgntShareAmnt,
											logFileName, logName, null, Logger.INFO);

									calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
											+ Double.parseDouble(calSendShareAmnt)));

									calParentSendAgntShareAmnt = String
											.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
													+ Double.parseDouble(calParentAgntSendShareAmnt)));

									calServiceChrgSendShareAmnt = String
											.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
													+ Double.parseDouble(calSendShareAmntInShareCurncy)));

									calParentSendAgntSendShareAmnt = String
											.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
													+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

									if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)) {
										alfaNowAddServiceChrgCommission = String
												.valueOf((Double.parseDouble(calGroupShareAmnt)));
									} else {
										alfaNowAddServiceChrgCommission = String
												.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission)
														- Double.parseDouble(calSendShareAmnt)
														- Double.parseDouble(calParentAgntSendShareAmnt)));
									}

									alfaNowCommissionInShare = String
											.valueOf((Double.parseDouble(alfaNowCommissionInShare)
													+ Double.parseDouble(calSendShareAmntInShareCurncy)));

									Logger.log(
											"Send AdditionalServiceCharge existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  "
													+ alfaNowAddServiceChrgCommission + "\n calServiceChrgSendAmnt : "
													+ calServiceChrgSendAmnt + "\n calServiceChrgSendShareAmnt : "
													+ calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : "
													+ calParentSendAgntShareAmnt,
											logFileName, logName, null, Logger.INFO);

									int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
											calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
											calParentSendAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
											alfaNowCommissionInShare, "SEND", "ADDITIONALSERVICECHARGE");
								} else {
									try {
										int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
										Logger.log("\n 1360 getShareCurrencyResult :  " + result +"\n GroupTxnList RequestBody:- " + groupTxnList.toString(), logFileName, logName, null,
												Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}
								}
							} else if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
								ArrayList groupTxnList = new ArrayList();
								ArrayList cehckBookedTxnForSend = new ArrayList();

								groupTxnList.add(groupId); // 0
								groupTxnList.add(rgtn); // 1
								groupTxnList.add(commissionStructure); // 2
								groupTxnList.add(commissionOn); // 3
								groupTxnList.add(share); // 4
								groupTxnList.add(shareType); // 5
								groupTxnList.add(shareCurrencyCode); // 6
								groupTxnList.add(parentAgencyShare); // 7
								groupTxnList.add(calShareAmt); // 8
								groupTxnList.add(calSuperShareAmt); // 9
								groupTxnList.add(calSendShareAmnt); // 10
								groupTxnList.add(calSendShareAmntInShareCurncy); // 11
								groupTxnList.add(calParentAgntSendShareAmnt); // 12
								groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
								groupTxnList.add("0.00000"); // 14
								groupTxnList.add("0.00000"); // 15
								groupTxnList.add("0.00000"); // 16
								groupTxnList.add("0.00000"); // 17
								groupTxnList.add(remitType); // 18
								groupTxnList.add("0"); // 19
								groupTxnList.add("0"); // 20
								groupTxnList.add(calGroupShareAmnt); // 21
								groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

								try {
									cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn, commissionStructure,
											remitType);
									Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(), logFileName,
											logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}

								if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
									String alfaNowServiceChrgCommission = "0", alfaNowAddServiceChrgCommission = "0",
											alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
											commissionOnSendData = "", commissionOnRecvData = "",
											calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",
											calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0",
											isSendCommissionCal = "", isRecvCommissionCal = "";
									String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
									alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
									alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
									alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
									alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
									commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
									calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
									calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
									commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
									calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
									calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
									isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
									isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

									Logger.log("Send FxGain existing RGTN data \n alfaNowServiceChrgCommission :  "
											+ alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : "
											+ alfaNowAddServiceChrgCommission + "\n alfaNowFxGainCommission : "
											+ alfaNowFxGainCommission + "\n alfaNowCommissionInShare : "
											+ alfaNowCommissionInShare + "\n commissionOnSendData : "
											+ commissionOnSendData + "\n calServiceChrgSendAmnt : "
											+ calServiceChrgSendAmnt + "\n calServiceChrgSendShareAmnt : "
											+ calServiceChrgSendShareAmnt + "\n commissionOnRecvData : "
											+ commissionOnRecvData + "\n calParentSendAgntShareAmnt : "
											+ calParentSendAgntShareAmnt, logFileName, logName, null, Logger.INFO);

									calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
											+ Double.parseDouble(calSendShareAmnt)));

									calParentSendAgntShareAmnt = String
											.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
													+ Double.parseDouble(calParentAgntSendShareAmnt)));

									calServiceChrgSendShareAmnt = String
											.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
													+ Double.parseDouble(calSendShareAmntInShareCurncy)));

									calParentSendAgntSendShareAmnt = String
											.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
													+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

									if ("0.00000".equalsIgnoreCase(alfaNowFxGainCommission)) {
										alfaNowFxGainCommission = String
												.valueOf((Double.parseDouble(calGroupShareAmnt)));
									} else {
										alfaNowFxGainCommission = String
												.valueOf((Double.parseDouble(alfaNowFxGainCommission)
														- Double.parseDouble(calSendShareAmnt)
														- Double.parseDouble(calParentAgntSendShareAmnt)));
									}

									alfaNowCommissionInShare = String
											.valueOf((Double.parseDouble(alfaNowCommissionInShare)
													+ Double.parseDouble(calSendShareAmntInShareCurncy)));

									Logger.log(
											"Send FxGain existing RGTN after calculation data \n alfaNowFxGainCommission :  "
													+ alfaNowFxGainCommission + "\n calServiceChrgSendAmnt : "
													+ calServiceChrgSendAmnt + "\n calServiceChrgSendShareAmnt : "
													+ calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : "
													+ calParentSendAgntShareAmnt,
											logFileName, logName, null, Logger.INFO);

									int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
											calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
											calParentSendAgntSendShareAmnt, alfaNowFxGainCommission,
											alfaNowCommissionInShare, "SEND", "FXGAIN");
								} else {
									try {
										int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
										Logger.log("\n 1479 getShareCurrencyResult :  " + result +"\n groupTxnList:-" + groupTxnList.toString(), logFileName, logName, null,
												Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}
								}
							} else if ("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn)) {
								Logger.log(" inside PRINCIPALAMOUNT :  " + commissionOn, logFileName, logName, null, Logger.INFO);
								ArrayList groupTxnList = new ArrayList();
								ArrayList cehckBookedTxnForSend = new ArrayList();

								groupTxnList.add(groupId); // 0
								groupTxnList.add(rgtn); // 1
								groupTxnList.add(commissionStructure); // 2
								groupTxnList.add(commissionOn); // 3
								groupTxnList.add(share); // 4
								groupTxnList.add(shareType); // 5
								groupTxnList.add(shareCurrencyCode); // 6
								groupTxnList.add(parentAgencyShare); // 7 as it is from defination
								groupTxnList.add(calShareAmt); // 8
								groupTxnList.add(calSuperShareAmt); // 9
								groupTxnList.add(calSendShareAmnt); // 10
								groupTxnList.add(calSendShareAmntInShareCurncy); // 11
								groupTxnList.add(calParentAgntSendShareAmnt); // 12
								groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
								groupTxnList.add("0.00000"); // 14
								groupTxnList.add("0.00000"); // 15
								groupTxnList.add("0.00000"); // 16
								groupTxnList.add("0.00000"); // 17
								groupTxnList.add(remitType); // 18
								groupTxnList.add("0"); // 19
								groupTxnList.add(calGroupShareAmnt); // 20
								groupTxnList.add("0"); // 21
								groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

								try {
									cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn, commissionStructure,
											remitType);
									Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(), logFileName,
											logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}

								if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
									String alfaNowServiceChrgCommission = "0", alfaNowAddServiceChrgCommission = "0",
											alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
											commissionOnSendData = "", commissionOnRecvData = "",
											calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",
											calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0",
											isSendCommissionCal = "", isRecvCommissionCal = "";
									String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
									alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
									alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
									alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
									alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
									commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
									calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
									calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
									commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
									calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
									calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
									isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
									isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

									Logger.log(
											"Send PRINCIPALAMOUNT existing RGTN data \n alfaNowServiceChrgCommission :  "
													+ alfaNowServiceChrgCommission
													+ "\n alfaNowAddServiceChrgCommission : "
													+ alfaNowAddServiceChrgCommission + "\n alfaNowFxGainCommission : "
													+ alfaNowFxGainCommission + "\n alfaNowCommissionInShare : "
													+ alfaNowCommissionInShare + "\n commissionOnSendData : "
													+ commissionOnSendData + "\n calServiceChrgSendAmnt : "
													+ calServiceChrgSendAmnt + "\n calServiceChrgSendShareAmnt : "
													+ calServiceChrgSendShareAmnt + "\n commissionOnRecvData : "
													+ commissionOnRecvData + "\n calParentSendAgntShareAmnt : "
													+ calParentSendAgntShareAmnt,
											logFileName, logName, null, Logger.INFO);

									calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
											+ Double.parseDouble(calSendShareAmnt)));

									calParentSendAgntShareAmnt = String
											.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
													+ Double.parseDouble(calParentAgntSendShareAmnt)));

									calServiceChrgSendShareAmnt = String
											.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
													+ Double.parseDouble(calSendShareAmntInShareCurncy)));

									calParentSendAgntSendShareAmnt = String
											.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
													+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

									if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)) {
										alfaNowAddServiceChrgCommission = String
												.valueOf((Double.parseDouble(calGroupShareAmnt)));
									} else {
										alfaNowAddServiceChrgCommission = String
												.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission)
														- Double.parseDouble(calSendShareAmnt)
														- Double.parseDouble(calParentAgntSendShareAmnt)));
									}

									alfaNowCommissionInShare = String
											.valueOf((Double.parseDouble(alfaNowCommissionInShare)
													+ Double.parseDouble(calSendShareAmntInShareCurncy)));

									Logger.log(
											"Send AdditionalServiceCharge existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  "
													+ alfaNowAddServiceChrgCommission + "\n calServiceChrgSendAmnt : "
													+ calServiceChrgSendAmnt + "\n calServiceChrgSendShareAmnt : "
													+ calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : "
													+ calParentSendAgntShareAmnt,
											logFileName, logName, null, Logger.INFO);

									int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
											calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
											calParentSendAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
											alfaNowCommissionInShare, "SEND", "PRINCIPALAMOUNT");
								} else {
									try {
										int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
										Logger.log("\n 1360 getShareCurrencyResult :  " + result +"\n GroupTxnList RequestBody:- " + groupTxnList.toString(), logFileName, logName, null,
												Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}
								}
							}
						}
					} else {
						// For Specific AGENCYID and All CountryCurrency
						ArrayList getAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

						try {
							getAgentCommissionDefinationForSpecificAgencyRes = getAgentCommissionDefinationTableData(
									groupId, transactionsData, (String) commissionTypeData.get(i), "SpecificAgency");
							Logger.log(
									"getAgentCommissionDefinationForSpecificAgencyRes :  "
											+ getAgentCommissionDefinationForSpecificAgencyRes.size(),
									logFileName, logName, null, Logger.INFO);
						} catch (Throwable t) {
							Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName,
									logName, t, Logger.CRITICAL);
						}

						if (getAgentCommissionDefinationForSpecificAgencyRes != null
								&& getAgentCommissionDefinationForSpecificAgencyRes.size() > 0) {
							for (int k = 0; k < getAgentCommissionDefinationForSpecificAgencyRes.size(); k++) {
								String[] temp11 = (String[]) getAgentCommissionDefinationForSpecificAgencyRes.get(k);
								commissionStructure = (temp11[0] == null) ? "" : temp11[0];
								commissionOn = (temp11[1] == null) ? "" : temp11[1];
								share = (temp11[2] == null) ? "" : temp11[2];
								shareType = (temp11[3] == null) ? "" : temp11[3];
								shareCurrencyCode = (temp11[4] == null) ? "" : temp11[4];
								parentAgencyShare = (temp11[5] == null) ? "" : temp11[5];

								try {
									getCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV");
									Logger.log("getRecvShareCurrencyResult :  " + getCurrencyResult.size(), logFileName,
											logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}

								try {
									if ("".equalsIgnoreCase(shareCurrencyCode)) {
										shareCurrencyCode = sendCurrencyCode;
									}
									getShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode, "RECV");
									Logger.log("getRecvShareCurrencyResult :  " + getCurrencyResult.size(), logFileName,
											logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}

								if (getShareCurrencyResult != null && getShareCurrencyResult.size() > 0) {
									String[] temp2 = (String[]) getShareCurrencyResult.get(0);
									usdShareCurrencyRate = (temp2[0] == null) ? "" : temp2[0];
								}

								try {
									if (getCurrencyResult != null && getCurrencyResult.size() > 0) {
										String[] temp3 = (String[]) getCurrencyResult.get(0);
										usdCurrencyRate = (temp3[0] == null) ? "" : temp3[0];

										Logger.log("Sennd ServiceCharge Currency Rate :  \n Share Currency Rate : "
												+ usdShareCurrencyRate + "\n Send Currency Rate : " + usdCurrencyRate,
												logFileName, logName, null, Logger.INFO);

										if ("FXGAIN".equalsIgnoreCase((String) commissionTypeData.get(i))) {
											double sendAmountInUsd = Double.parseDouble(enteredAmount)
													* Double.parseDouble(usdCurrencyRate);
											String wtdAvgRate = "";

											ArrayList getWtdAvgRateResult = new ArrayList();
											try {
												getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,
														recvCurrencyCode);
												Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(),
														logFileName, logName, null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t,
														Logger.CRITICAL);
											}

											if (getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0) {
												String[] temp21 = (String[]) getWtdAvgRateResult.get(0);
												wtdAvgRate = (temp21[0] == null) ? "" : temp21[0];
											}

											double alfaNowPayingInUsd = Double.parseDouble(recvAmount)
													/ Double.parseDouble(wtdAvgRate);
											fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
											amountToChargedOn = String.valueOf(fxGainCharges);

											Logger.log(
													"Send Section : sendAmountInUsd Charges :  " + sendAmountInUsd
															+ "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd
															+ "\n wtdAvgRate : " + wtdAvgRate,
													logFileName, logName, null, Logger.INFO);
											Logger.log(
													"Send Section : FxGain Charges :  " + fxGainCharges
															+ "\n amountToChargedOn : " + amountToChargedOn,
													logFileName, logName, null, Logger.INFO);

											// Calculated Service Chrg in Equ USD
											calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));

											calSuperShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
										}
										else {
											// Calculated Service Chrg in Equ USD
											calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
													* Double.parseDouble(usdCurrencyRate)));

											calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
													* Double.parseDouble(usdCurrencyRate)));
										}
										// xxxxxxxxxxxxxxxxxxxx AC-1630 xxxxxxxxxxxxxxxxxxxxxxxxxxxxx
										
										BigDecimal bdAmountToChargedOn = new BigDecimal(amountToChargedOn);
										bdAmountToChargedOn = bdAmountToChargedOn.setScale(6, RoundingMode.HALF_UP);
										
										// xxxxxxxxxxxxxxxxxxxxxxxxxxxxx AC-1630 xxxxxxxxxxxxxxxxxxxxxxxxxxxxx
										Logger.log(
												"\n 1658 Service Charge Amount : ServiceCharge Amount :  " + amountToChargedOn
														+ "\n 1661 Service charge in USD : " + calShareAmt
														+ "\n calSuperShareAmt : " + calSuperShareAmt
														+ "\n recvCurrencyCode ; " + recvCurrencyCode + "\n ***bdAmountToChargedOn: " +bdAmountToChargedOn.toPlainString(),
												logFileName, logName, null, Logger.INFO);
										
										BigDecimal bdShare = BigDecimal.ZERO;
										BigDecimal bdRate = BigDecimal.ZERO;
										BigDecimal calSendShareAmntBD = BigDecimal.ZERO;
										BigDecimal bdCalParentAgntSendShareAmnt1 = BigDecimal.ZERO;

										if ("SEND".equalsIgnoreCase(remitType)) {
											if ("F".equalsIgnoreCase(shareType)) {
												calSendShareAmnt = String.valueOf(Double.parseDouble(share)
														* Double.parseDouble(usdShareCurrencyRate));

												if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
													calSendShareAmntInShareCurncy = String
															.valueOf((Double.parseDouble(share)));

													calSndParntAgtShrAmtInShareCur = String
															.valueOf(Double.parseDouble(parentAgencyShare));
												}

												calParentAgntSendShareAmnt = String
														.valueOf(Double.parseDouble(parentAgencyShare)
																* Double.parseDouble(usdShareCurrencyRate));
												
												//xxxxx AC-1630 Test xxxxxxxxxxxxxxxxxxxxxxx
												BigDecimal bdParentAgencyShare = new BigDecimal(parentAgencyShare);
												BigDecimal bdUsdShareCurrencyRate = new BigDecimal(usdShareCurrencyRate);

					
												 bdCalParentAgntSendShareAmnt1 = bdParentAgencyShare
												    .multiply(bdUsdShareCurrencyRate)
												    .setScale(8, RoundingMode.HALF_UP);
												
												
												if (share != null && !share.isEmpty()) {
												    bdShare = new BigDecimal(share);
												}
												
												if (usdShareCurrencyRate != null && !usdShareCurrencyRate.isEmpty()) {
													bdRate = new BigDecimal(usdShareCurrencyRate);
												}
												

												calSendShareAmntBD = bdShare.multiply(bdRate);
												calSendShareAmntBD = calSendShareAmntBD.setScale(8, RoundingMode.HALF_UP);
												
												
												//xxxxx AC-1630 Test xxxxxxxxxxxxxxxxxxxxxxx

												Logger.log(
														"\n 1682 Send ServiceCharge Flat Calculation : \n calSendShareAmnt : "
																+ calSendShareAmnt
																+ "\n calSendShareAmntInShareCurncy : "
																+ calSendShareAmntInShareCurncy
																+ "\n calParentAgntSendShareAmnt : "
																+ calParentAgntSendShareAmnt
																+ "\n calSndParntAgtShrAmtInShareCur : "
																+ calSndParntAgtShrAmtInShareCur + "\n share value : "
																+ share + "\n parent agency share value : "
																+ parentAgencyShare +"\n ***1726 bdShare: "+bdShare
																+"\n *** bdRate: "+bdRate+"\n ***calSendShareAmntBD: "+calSendShareAmntBD+"\n*** calSendShareAmtBD String: "+
																calSendShareAmntBD.toPlainString()+"\n ***1728 bdCalParentAgntSendShareAmnt: "+bdCalParentAgntSendShareAmnt1.toPlainString(),
														logFileName, logName, null, Logger.INFO);

											} else if ("P".equalsIgnoreCase(shareType)) {
												calSendShareAmnt = String.valueOf(
														(Double.parseDouble(calShareAmt) * Double.parseDouble(share))
																/ 100);

												if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
													calSendShareAmntInShareCurncy = String
															.valueOf((Double.parseDouble(amountToChargedOn)
																	* Double.parseDouble(share)) / 100);

													calSndParntAgtShrAmtInShareCur = String
															.valueOf((Double.parseDouble(amountToChargedOn)
																	* Double.parseDouble(parentAgencyShare)) / 100);
												}

												calParentAgntSendShareAmnt = String
														.valueOf((Double.parseDouble(calShareAmt)
																* Double.parseDouble(parentAgencyShare)) / 100);

												Logger.log(
														"\n 1748 Send ServiceCharge Percentage Calculation : \n calSendShareAmnt : "
																+ calSendShareAmnt
																+ "\n calSendShareAmntInShareCurncy : "
																+ calSendShareAmntInShareCurncy
																+ "\n calParentAgntSendShareAmnt : "
																+ calParentAgntSendShareAmnt
																+ "\n calSndParntAgtShrAmtInShareCur : "
																+ calSndParntAgtShrAmtInShareCur + "\n 1755 share value : "
																+ share + "\n parent agency share value : "
																+ parentAgencyShare + "\n 1757 BD calSendShareAmntBD: "+calSendShareAmntBD.toPlainString(),
														logFileName, logName, null, Logger.INFO);
											}
											
											

											calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt)
													- Double.parseDouble(calSendShareAmnt)
													- Double.parseDouble(calParentAgntSendShareAmnt));
											calGroupShareAmntInShareCurncy = String
													.valueOf(Double.parseDouble(calShareAmt)
															- Double.parseDouble(calSendShareAmntInShareCurncy));

											//xxxxx AC-1630 Test xxxxxxxxxxxxxxxxxxxxxxx
											
											BigDecimal bdCalShareAmt = new BigDecimal(calShareAmt);
											BigDecimal bdCalSendShareAmnt = new BigDecimal(calSendShareAmnt);
											BigDecimal bdCalParentAgntSendShareAmnt_2 = new BigDecimal(calParentAgntSendShareAmnt);
											
											BigDecimal bdCalShareAmt1 = bdAmountToChargedOn;
											
											BigDecimal bdCalGroupShareAmnt = bdCalShareAmt.subtract(bdCalSendShareAmnt)
											    .subtract(bdCalParentAgntSendShareAmnt_2);
											
											BigDecimal bdCalGroupShareAmnt1 = bdCalShareAmt1.subtract(calSendShareAmntBD)
												    .subtract(bdCalParentAgntSendShareAmnt1);

											bdCalGroupShareAmnt = bdCalGroupShareAmnt.setScale(8, RoundingMode.HALF_UP);
											
											calGroupShareAmnt=bdCalGroupShareAmnt.toPlainString();
											
											
											//xxxxx AC-1630 Test xxxxxxxxxxxxxxxxxxxxxxx
											
											
											Logger.log(
														"\n 1789 Alfanow Send Commission for ServiceCharge : \n calGroupShareAmnt : "
																+ calGroupShareAmnt + "\n calShareAmt : " + calShareAmt
															+ "\n  calSendShareAmnt :  " + calSendShareAmnt
															+ "\n  calParentAgntSendShareAmnt :  "
															+ calParentAgntSendShareAmnt + "\n bdCalShareAmt1: "+bdCalShareAmt1.toPlainString()
															+ "\n ***bdCalShareAmt: "+bdCalShareAmt.toPlainString()
															+ "\n ***bdCalSendShareAmnt: "+bdCalSendShareAmnt.toPlainString()
															+ "\n calSendShareAmntBD: "+calSendShareAmntBD.toPlainString()
															+ "\n *** 1797 BD bdCalGroupShareAmnt: "+bdCalGroupShareAmnt.toPlainString()
															+ "\n 1798 Raw BD Value bdCalGroupShareAmnt1"+bdCalGroupShareAmnt1.toPlainString(),
													logFileName, logName, null, Logger.INFO);
										}
									}
								} catch (Throwable t) {
									Logger.log("1642 Error in getShareCurrencyResult ", logFileName, logName, t,
											Logger.CRITICAL);
								}

								if ("SERVICECHARGE".equalsIgnoreCase(commissionOn)) {
									ArrayList groupTxnList = new ArrayList();
									ArrayList cehckBookedTxnForSend = new ArrayList();

									groupTxnList.add(groupId); // 0
									groupTxnList.add(rgtn); // 1
									groupTxnList.add(commissionStructure); // 2
									groupTxnList.add(commissionOn); // 3
									groupTxnList.add(share); // 4
									groupTxnList.add(shareType); // 5
									groupTxnList.add(shareCurrencyCode); // 6
									groupTxnList.add(parentAgencyShare); // 7
									groupTxnList.add(calShareAmt); // 8
									groupTxnList.add(calSuperShareAmt); // 9
									groupTxnList.add(calSendShareAmnt); // 10
									groupTxnList.add(calSendShareAmntInShareCurncy); // 11
									groupTxnList.add(calParentAgntSendShareAmnt); // 12
									groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
									groupTxnList.add("0.00000"); // 14
									groupTxnList.add("0.00000"); // 15
									groupTxnList.add("0.00000"); // 16
									groupTxnList.add("0.00000"); // 17
									groupTxnList.add(remitType); // 18
									groupTxnList.add(calGroupShareAmnt); // 19
									groupTxnList.add("0"); // 20
									groupTxnList.add("0"); // 21
									groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

									try {
										cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn, commissionStructure,
												remitType);
										Logger.log("checkTxnExisting Method Size :  " + cehckBookedTxnForSend.size(),
												logFileName, logName, null, Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in checkTxnExisting ", logFileName, logName, t,
												Logger.CRITICAL);
									}

									if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
										String alfaNowServiceChrgCommission = "0",
												alfaNowAddServiceChrgCommission = "0", alfaNowFxGainCommission = "0",
												alfaNowCommissionInShare = "0", commissionOnSendData = "",
												commissionOnRecvData = "", calServiceChrgSendAmnt = "0",
												calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0",
												calParentSendAgntSendShareAmnt = "0", isSendCommissionCal = "",
												isRecvCommissionCal = "";
										String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
										alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
										alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
										alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[1];
										alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
										commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
										calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
										calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
										commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
										calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
										calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
										isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
										isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

										Logger.log(
												"Send ServiceChargeexisting RGTN data \n alfaNowServiceChrgCommission :  "
														+ alfaNowServiceChrgCommission
														+ "\n alfaNowAddServiceChrgCommission : "
														+ alfaNowAddServiceChrgCommission
														+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
														+ "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare
														+ "\n commissionOnSendData : " + commissionOnSendData
														+ "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt
														+ "\n calServiceChrgSendShareAmnt : "
														+ calServiceChrgSendShareAmnt + "\n commissionOnRecvData : "
														+ commissionOnRecvData + "\n calParentSendAgntShareAmnt : "
														+ calParentSendAgntShareAmnt,
												logFileName, logName, null, Logger.INFO);

										calServiceChrgSendAmnt = String
												.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
														+ Double.parseDouble(calSendShareAmnt)));

										calParentSendAgntShareAmnt = String
												.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
														+ Double.parseDouble(calParentAgntSendShareAmnt)));

										calServiceChrgSendShareAmnt = String
												.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
														+ Double.parseDouble(calSendShareAmntInShareCurncy)));

										calParentSendAgntSendShareAmnt = String
												.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
														+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

										if ("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission)) {
											alfaNowServiceChrgCommission = String
													.valueOf((Double.parseDouble(calGroupShareAmnt)));
										} else {
											alfaNowServiceChrgCommission = String
													.valueOf((Double.parseDouble(alfaNowServiceChrgCommission)
															- Double.parseDouble(calSendShareAmnt)
															- Double.parseDouble(calParentAgntSendShareAmnt)));
										}

										alfaNowCommissionInShare = String
												.valueOf((Double.parseDouble(alfaNowCommissionInShare)
														+ Double.parseDouble(calSendShareAmntInShareCurncy)));

										Logger.log(
												" \n 1856 Send ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
														+ alfaNowServiceChrgCommission + "\n calServiceChrgSendAmnt : "
														+ calServiceChrgSendAmnt + "\n calServiceChrgSendShareAmnt : "
														+ calServiceChrgSendShareAmnt
														+ "\n calParentSendAgntShareAmnt : "
														+ calParentSendAgntShareAmnt,
												logFileName, logName, null, Logger.INFO);

										int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
												calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
												calParentSendAgntSendShareAmnt, alfaNowServiceChrgCommission,
												alfaNowCommissionInShare, "SEND", "SERVICECHARGE");
									} else {
										try {
											int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
											Logger.log("\n *** 1807 getShareCurrencyResult :  " + result + "\n GroupTxn Request Body:- " + groupTxnList.toString(), logFileName, logName,
													null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}
									}
								} else if ("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn)) {
									Logger.log("inside ADDITIONALSERVICECHARGE :  " + commissionOn, logFileName,
											logName, null, Logger.INFO);
									ArrayList groupTxnList = new ArrayList();
									ArrayList cehckBookedTxnForSend = new ArrayList();

									groupTxnList.add(groupId); // 0
									groupTxnList.add(rgtn); // 1
									groupTxnList.add(commissionStructure); // 2
									groupTxnList.add(commissionOn); // 3
									groupTxnList.add(share); // 4
									groupTxnList.add(shareType); // 5
									groupTxnList.add(shareCurrencyCode); // 6
									groupTxnList.add(parentAgencyShare); // 7
									groupTxnList.add(calShareAmt); // 8
									groupTxnList.add(calSuperShareAmt); // 9
									groupTxnList.add(calSendShareAmnt); // 10
									groupTxnList.add(calSendShareAmntInShareCurncy); // 11
									groupTxnList.add(calParentAgntSendShareAmnt); // 12
									groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
									groupTxnList.add("0.00000"); // 14
									groupTxnList.add("0.00000"); // 15
									groupTxnList.add("0.00000"); // 16
									groupTxnList.add("0.00000"); // 17
									groupTxnList.add(remitType); // 18
									groupTxnList.add("0"); // 19
									groupTxnList.add(calGroupShareAmnt); // 20
									groupTxnList.add("0"); // 21
									groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

									try {
										cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn, commissionStructure,
												remitType);
										Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(),
												logFileName, logName, null, Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}

									if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
										String alfaNowServiceChrgCommission = "0",
												alfaNowAddServiceChrgCommission = "0", alfaNowFxGainCommission = "0",
												alfaNowCommissionInShare = "0", commissionOnSendData = "",
												commissionOnRecvData = "", calServiceChrgSendAmnt = "0",
												calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0",
												calParentSendAgntSendShareAmnt = "0", isSendCommissionCal = "",
												isRecvCommissionCal = "";
										String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
										alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
										alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
										alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
										alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
										commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
										calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
										calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
										commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
										calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
										calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
										isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
										isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

										Logger.log(
												"Send AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
														+ alfaNowServiceChrgCommission
														+ "\n alfaNowAddServiceChrgCommission : "
														+ alfaNowAddServiceChrgCommission
														+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
														+ "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare
														+ "\n commissionOnSendData : " + commissionOnSendData
														+ "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt
														+ "\n calServiceChrgSendShareAmnt : "
														+ calServiceChrgSendShareAmnt + "\n commissionOnRecvData : "
														+ commissionOnRecvData + "\n calParentSendAgntShareAmnt : "
														+ calParentSendAgntShareAmnt,
												logFileName, logName, null, Logger.INFO);

										calServiceChrgSendAmnt = String
												.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
														+ Double.parseDouble(calSendShareAmnt)));

										calParentSendAgntShareAmnt = String
												.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
														+ Double.parseDouble(calParentAgntSendShareAmnt)));

										calServiceChrgSendShareAmnt = String
												.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
														+ Double.parseDouble(calSendShareAmntInShareCurncy)));

										calParentSendAgntSendShareAmnt = String
												.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
														+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

										if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)) {
											alfaNowAddServiceChrgCommission = String
													.valueOf((Double.parseDouble(calGroupShareAmnt)));
										} else {
											alfaNowAddServiceChrgCommission = String
													.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission)
															- Double.parseDouble(calSendShareAmnt)
															- Double.parseDouble(calParentAgntSendShareAmnt)));
										}

										alfaNowCommissionInShare = String
												.valueOf((Double.parseDouble(alfaNowCommissionInShare)
														+ Double.parseDouble(calSendShareAmntInShareCurncy)));

										Logger.log(
												"Send AdditionalServiceCharge existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  "
														+ alfaNowAddServiceChrgCommission
														+ "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt
														+ "\n calServiceChrgSendShareAmnt : "
														+ calServiceChrgSendShareAmnt
														+ "\n calParentSendAgntShareAmnt : "
														+ calParentSendAgntShareAmnt,
												logFileName, logName, null, Logger.INFO);

										int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
												calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
												calParentSendAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
												alfaNowCommissionInShare, "SEND", "ADDITIONALSERVICECHARGE");
									} else {
										try {
											int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
											Logger.log("getShareCurrencyResult :  " + result, logFileName, logName,
													null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}
									}
								} else if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
									ArrayList groupTxnList = new ArrayList();
									ArrayList cehckBookedTxnForSend = new ArrayList();

									groupTxnList.add(groupId); // 0
									groupTxnList.add(rgtn); // 1
									groupTxnList.add(commissionStructure); // 2
									groupTxnList.add(commissionOn); // 3
									groupTxnList.add(share); // 4
									groupTxnList.add(shareType); // 5
									groupTxnList.add(shareCurrencyCode); // 6
									groupTxnList.add(parentAgencyShare); // 7
									groupTxnList.add(calShareAmt); // 8
									groupTxnList.add(calSuperShareAmt); // 9
									groupTxnList.add(calSendShareAmnt); // 10
									groupTxnList.add(calSendShareAmntInShareCurncy); // 11
									groupTxnList.add(calParentAgntSendShareAmnt); // 12
									groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
									groupTxnList.add("0.00000"); // 14
									groupTxnList.add("0.00000"); // 15
									groupTxnList.add("0.00000"); // 16
									groupTxnList.add("0.00000"); // 17
									groupTxnList.add(remitType); // 18
									groupTxnList.add("0"); // 19
									groupTxnList.add("0"); // 20
									groupTxnList.add(calGroupShareAmnt); // 21
									groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

									try {
										cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn, commissionStructure,
												remitType);
										Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(),
												logFileName, logName, null, Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}

									if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
										String alfaNowServiceChrgCommission = "0",
												alfaNowAddServiceChrgCommission = "0", alfaNowFxGainCommission = "0",
												alfaNowCommissionInShare = "0", commissionOnSendData = "",
												commissionOnRecvData = "", calServiceChrgSendAmnt = "0",
												calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0",
												calParentSendAgntSendShareAmnt = "0", isSendCommissionCal = "",
												isRecvCommissionCal = "";
										String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
										alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
										alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
										alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
										alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
										commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
										calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
										calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
										commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
										calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
										calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
										isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
										isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

										Logger.log("Send FxGain existing RGTN data \n alfaNowServiceChrgCommission :  "
												+ alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : "
												+ alfaNowAddServiceChrgCommission + "\n alfaNowFxGainCommission : "
												+ alfaNowFxGainCommission + "\n alfaNowCommissionInShare : "
												+ alfaNowCommissionInShare + "\n commissionOnSendData : "
												+ commissionOnSendData + "\n calServiceChrgSendAmnt : "
												+ calServiceChrgSendAmnt + "\n calServiceChrgSendShareAmnt : "
												+ calServiceChrgSendShareAmnt + "\n commissionOnRecvData : "
												+ commissionOnRecvData + "\n calParentSendAgntShareAmnt : "
												+ calParentSendAgntShareAmnt, logFileName, logName, null, Logger.INFO);

										calServiceChrgSendAmnt = String
												.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
														+ Double.parseDouble(calSendShareAmnt)));

										calParentSendAgntShareAmnt = String
												.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
														+ Double.parseDouble(calParentAgntSendShareAmnt)));

										calServiceChrgSendShareAmnt = String
												.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
														+ Double.parseDouble(calSendShareAmntInShareCurncy)));

										calParentSendAgntSendShareAmnt = String
												.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
														+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

										if ("0.00000".equalsIgnoreCase(alfaNowFxGainCommission)) {
											alfaNowFxGainCommission = String
													.valueOf((Double.parseDouble(calGroupShareAmnt)));
										} else {
											alfaNowFxGainCommission = String
													.valueOf((Double.parseDouble(alfaNowFxGainCommission)
															- Double.parseDouble(calSendShareAmnt)
															- Double.parseDouble(calParentAgntSendShareAmnt)));
										}

										alfaNowCommissionInShare = String
												.valueOf((Double.parseDouble(alfaNowCommissionInShare)
														+ Double.parseDouble(calSendShareAmntInShareCurncy)));

										Logger.log(
												"Send FxGain existing RGTN after calculation data \n alfaNowFxGainCommission :  "
														+ alfaNowFxGainCommission + "\n calServiceChrgSendAmnt : "
														+ calServiceChrgSendAmnt + "\n calServiceChrgSendShareAmnt : "
														+ calServiceChrgSendShareAmnt
														+ "\n calParentSendAgntShareAmnt : "
														+ calParentSendAgntShareAmnt,
												logFileName, logName, null, Logger.INFO);

										int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
												calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
												calParentSendAgntSendShareAmnt, alfaNowFxGainCommission,
												alfaNowCommissionInShare, "SEND", "FXGAIN");
									} else {
										try {
											int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
											Logger.log("getShareCurrencyResult :  " + result, logFileName, logName,
													null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}
									}
								}
								 else if ("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn)) {
										Logger.log("inside PRINCIPALAMOUNT :  " + commissionOn, logFileName,
												logName, null, Logger.INFO);
										ArrayList groupTxnList = new ArrayList();
										ArrayList cehckBookedTxnForSend = new ArrayList();

										groupTxnList.add(groupId); // 0
										groupTxnList.add(rgtn); // 1
										groupTxnList.add(commissionStructure); // 2
										groupTxnList.add(commissionOn); // 3
										groupTxnList.add(share); // 4
										groupTxnList.add(shareType); // 5
										groupTxnList.add(shareCurrencyCode); // 6
										groupTxnList.add(parentAgencyShare); // 7
										groupTxnList.add(calShareAmt); // 8
										groupTxnList.add(calSuperShareAmt); // 9
										groupTxnList.add(calSendShareAmnt); // 10
										groupTxnList.add(calSendShareAmntInShareCurncy); // 11
										groupTxnList.add(calParentAgntSendShareAmnt); // 12
										groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
										groupTxnList.add("0.00000"); // 14
										groupTxnList.add("0.00000"); // 15
										groupTxnList.add("0.00000"); // 16
										groupTxnList.add("0.00000"); // 17
										groupTxnList.add(remitType); // 18
										groupTxnList.add("0"); // 19
										groupTxnList.add(calGroupShareAmnt); // 20
										groupTxnList.add("0"); // 21
										groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

										try {
											cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn, commissionStructure,
													remitType);
											Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
										}

										if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
											String alfaNowServiceChrgCommission = "0",
													alfaNowAddServiceChrgCommission = "0", alfaNowFxGainCommission = "0",
													alfaNowCommissionInShare = "0", commissionOnSendData = "",
													commissionOnRecvData = "", calServiceChrgSendAmnt = "0",
													calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0",
													calParentSendAgntSendShareAmnt = "0", isSendCommissionCal = "",
													isRecvCommissionCal = "";
											String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
											alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
											alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
											alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
											alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
											commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
											calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
											calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
											commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
											calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
											calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
											isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
											isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

											Logger.log(
													"Send PRINCIPALAMOUNT existing RGTN data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n alfaNowAddServiceChrgCommission : "
															+ alfaNowAddServiceChrgCommission
															+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
															+ "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare
															+ "\n commissionOnSendData : " + commissionOnSendData
															+ "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt
															+ "\n calServiceChrgSendShareAmnt : "
															+ calServiceChrgSendShareAmnt + "\n commissionOnRecvData : "
															+ commissionOnRecvData + "\n calParentSendAgntShareAmnt : "
															+ calParentSendAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											calServiceChrgSendAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
															+ Double.parseDouble(calSendShareAmnt)));

											calParentSendAgntShareAmnt = String
													.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
															+ Double.parseDouble(calParentAgntSendShareAmnt)));

											calServiceChrgSendShareAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
															+ Double.parseDouble(calSendShareAmntInShareCurncy)));

											calParentSendAgntSendShareAmnt = String
													.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
															+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

											if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)) {
												alfaNowAddServiceChrgCommission = String
														.valueOf((Double.parseDouble(calGroupShareAmnt)));
											} else {
												alfaNowAddServiceChrgCommission = String
														.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission)
																- Double.parseDouble(calSendShareAmnt)
																- Double.parseDouble(calParentAgntSendShareAmnt)));
											}

											alfaNowCommissionInShare = String
													.valueOf((Double.parseDouble(alfaNowCommissionInShare)
															+ Double.parseDouble(calSendShareAmntInShareCurncy)));

											Logger.log(
													"Send PRINCIPALAMOUNT existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  "
															+ alfaNowAddServiceChrgCommission
															+ "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt
															+ "\n calServiceChrgSendShareAmnt : "
															+ calServiceChrgSendShareAmnt
															+ "\n calParentSendAgntShareAmnt : "
															+ calParentSendAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
													calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
													calParentSendAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
													alfaNowCommissionInShare, "SEND", "PRINCIPALAMOUNT");
										} else {
											try {
												int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
												Logger.log("getShareCurrencyResult :  " + result, logFileName, logName,
														null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getPurpose ", logFileName, logName, t,
														Logger.CRITICAL);
											}
										}
									}
							}
						} else {
							// For All AGENCYID and Specific CountryCurrency
							ArrayList getAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

							try {
								getAgentCommissionDefinationForSpecificCntCurrRes = getAgentCommissionDefinationTableData(
										groupId, transactionsData, (String) commissionTypeData.get(i),
										"SpecificCountryCurrency");
								Logger.log(
										"getAgentCommissionDefinationForSpecificCntCurrRes :  "
												+ getAgentCommissionDefinationForSpecificCntCurrRes.size(),
										logFileName, logName, null, Logger.INFO);
							} catch (Throwable t) {
								Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName,
										logName, t, Logger.CRITICAL);
							}

							if (getAgentCommissionDefinationForSpecificCntCurrRes != null
									&& getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0) {
								for (int l = 0; l < getAgentCommissionDefinationForSpecificCntCurrRes.size(); l++) {
									String[] temp12 = (String[]) getAgentCommissionDefinationForSpecificCntCurrRes
											.get(l);
									commissionStructure = (temp12[0] == null) ? "" : temp12[0];
									commissionOn = (temp12[1] == null) ? "" : temp12[1];
									share = (temp12[2] == null) ? "" : temp12[2];
									shareType = (temp12[3] == null) ? "" : temp12[3];
									shareCurrencyCode = (temp12[4] == null) ? "" : temp12[4];
									parentAgencyShare = (temp12[5] == null) ? "" : temp12[5];

									try {
										getCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV");
										Logger.log("getRecvShareCurrencyResult :  " + getCurrencyResult.size(),
												logFileName, logName, null, Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}

									try {
										if ("".equalsIgnoreCase(shareCurrencyCode)) {
											shareCurrencyCode = sendCurrencyCode;
										}
										getShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode,
												"RECV");
										Logger.log("getRecvShareCurrencyResult :  " + getCurrencyResult.size(),
												logFileName, logName, null, Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}

									if (getShareCurrencyResult != null && getShareCurrencyResult.size() > 0) {
										String[] temp2 = (String[]) getShareCurrencyResult.get(0);
										usdShareCurrencyRate = (temp2[0] == null) ? "" : temp2[0];
									}

									try {
										if (getCurrencyResult != null && getCurrencyResult.size() > 0) {
											String[] temp3 = (String[]) getCurrencyResult.get(0);
											usdCurrencyRate = (temp3[0] == null) ? "" : temp3[0];

											Logger.log("Sennd ServiceCharge Currency Rate :  \n Share Currency Rate : "
													+ usdShareCurrencyRate + "\n Send Currency Rate : "
													+ usdCurrencyRate, logFileName, logName, null, Logger.INFO);

											if ("FXGAIN".equalsIgnoreCase((String) commissionTypeData.get(i))) {
												double sendAmountInUsd = Double.parseDouble(enteredAmount)
														* Double.parseDouble(usdCurrencyRate);
												String wtdAvgRate = "";

												ArrayList getWtdAvgRateResult = new ArrayList();
												try {
													getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,
															recvCurrencyCode);
													Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(),
															logFileName, logName, null, Logger.INFO);
												} catch (Throwable t) {
													Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t,
															Logger.CRITICAL);
												}

												if (getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0) {
													String[] temp21 = (String[]) getWtdAvgRateResult.get(0);
													wtdAvgRate = (temp21[0] == null) ? "" : temp21[0];
												}

												double alfaNowPayingInUsd = Double.parseDouble(recvAmount)
														/ Double.parseDouble(wtdAvgRate);
												fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
												amountToChargedOn = String.valueOf(fxGainCharges);

												Logger.log(
														"Send Section : sendAmountInUsd Charges :  " + sendAmountInUsd
																+ "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd
																+ "\n wtdAvgRate : " + wtdAvgRate,
														logFileName, logName, null, Logger.INFO);
												Logger.log(
														"Send Section : FxGain Charges :  " + fxGainCharges
																+ "\n amountToChargedOn : " + amountToChargedOn,
														logFileName, logName, null, Logger.INFO);

												// Calculated Service Chrg in Equ USD
												calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));

												calSuperShareAmt = String
														.valueOf(Double.parseDouble(amountToChargedOn));
											}
											else {
												// Calculated Service Chrg in Equ USD
												calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
														* Double.parseDouble(usdCurrencyRate)));

												calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
														* Double.parseDouble(usdCurrencyRate)));
											}

											Logger.log(
													"Service Charge Amount : ServiceCharge Amount :  "
															+ amountToChargedOn + "\n Service charge in USD : "
															+ calShareAmt + "\n calSuperShareAmt : " + calSuperShareAmt
															+ "\n recvCurrencyCode ; " + recvCurrencyCode,
													logFileName, logName, null, Logger.INFO);

											if ("SEND".equalsIgnoreCase(remitType)) {
												if ("F".equalsIgnoreCase(shareType)) {
													calSendShareAmnt = String.valueOf(Double.parseDouble(share)
															* Double.parseDouble(usdShareCurrencyRate));

													if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
														calSendShareAmntInShareCurncy = String
																.valueOf((Double.parseDouble(share)));

														calSndParntAgtShrAmtInShareCur = String
																.valueOf(Double.parseDouble(parentAgencyShare));
													}

													calParentAgntSendShareAmnt = String
															.valueOf(Double.parseDouble(parentAgencyShare)
																	* Double.parseDouble(usdShareCurrencyRate));

													Logger.log(
															"Send ServiceCharge Flat Calculation : \n calSendShareAmnt : "
																	+ calSendShareAmnt
																	+ "\n calSendShareAmntInShareCurncy : "
																	+ calSendShareAmntInShareCurncy
																	+ "\n calParentAgntSendShareAmnt : "
																	+ calParentAgntSendShareAmnt
																	+ "\n calSndParntAgtShrAmtInShareCur : "
																	+ calSndParntAgtShrAmtInShareCur
																	+ "\n share value : " + share
																	+ "\n parent agency share value : "
																	+ parentAgencyShare,
															logFileName, logName, null, Logger.INFO);

												} else if ("P".equalsIgnoreCase(shareType)) {
													calSendShareAmnt = String.valueOf((Double.parseDouble(calShareAmt)
															* Double.parseDouble(share)) / 100);

													if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
														calSendShareAmntInShareCurncy = String
																.valueOf((Double.parseDouble(amountToChargedOn)
																		* Double.parseDouble(share)) / 100);

														calSndParntAgtShrAmtInShareCur = String
																.valueOf((Double.parseDouble(amountToChargedOn)
																		* Double.parseDouble(parentAgencyShare)) / 100);
													}

													calParentAgntSendShareAmnt = String
															.valueOf((Double.parseDouble(calShareAmt)
																	* Double.parseDouble(parentAgencyShare)) / 100);

													Logger.log(
															"Send ServiceCharge Percentage Calculation : \n calSendShareAmnt : "
																	+ calSendShareAmnt
																	+ "\n calSendShareAmntInShareCurncy : "
																	+ calSendShareAmntInShareCurncy
																	+ "\n calParentAgntSendShareAmnt : "
																	+ calParentAgntSendShareAmnt
																	+ "\n calSndParntAgtShrAmtInShareCur : "
																	+ calSndParntAgtShrAmtInShareCur
																	+ "\n share value : " + share
																	+ "\n parent agency share value : "
																	+ parentAgencyShare,
															logFileName, logName, null, Logger.INFO);
												}

												calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt)
														- Double.parseDouble(calSendShareAmnt)
														- Double.parseDouble(calParentAgntSendShareAmnt));
												calGroupShareAmntInShareCurncy = String
														.valueOf(Double.parseDouble(calShareAmt)
																- Double.parseDouble(calSendShareAmntInShareCurncy));

												Logger.log(
														"\n 2325 Alfanow Send Commission for ServiceCharge : \n calGroupShareAmnt : "
																+ calGroupShareAmnt + "\n calShareAmt : " + calShareAmt
																+ "\n  calSendShareAmnt :  " + calSendShareAmnt
																+ "\n  calParentAgntSendShareAmnt :  "
																+ calParentAgntSendShareAmnt,
														logFileName, logName, null, Logger.INFO);
											}
										}
									} catch (Throwable t) {
										Logger.log("2086 Error in getShareCurrencyResult ", logFileName, logName, t,
												Logger.CRITICAL);
									}

									if ("SERVICECHARGE".equalsIgnoreCase(commissionOn)) {
										Logger.log("inside SERVICECHARGE :  " + commissionOn, logFileName, logName,
												null, Logger.INFO);
										ArrayList groupTxnList = new ArrayList();
										ArrayList cehckBookedTxnForSend = new ArrayList();

										groupTxnList.add(groupId); // 0
										groupTxnList.add(rgtn); // 1
										groupTxnList.add(commissionStructure); // 2
										groupTxnList.add(commissionOn); // 3
										groupTxnList.add(share); // 4
										groupTxnList.add(shareType); // 5
										groupTxnList.add(shareCurrencyCode); // 6
										groupTxnList.add(parentAgencyShare); // 7
										groupTxnList.add(calShareAmt); // 8
										groupTxnList.add(calSuperShareAmt); // 9
										groupTxnList.add(calSendShareAmnt); // 10
										groupTxnList.add(calSendShareAmntInShareCurncy); // 11
										groupTxnList.add(calParentAgntSendShareAmnt); // 12
										groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
										groupTxnList.add("0.00000"); // 14
										groupTxnList.add("0.00000"); // 15
										groupTxnList.add("0.00000"); // 16
										groupTxnList.add("0.00000"); // 17
										groupTxnList.add(remitType); // 18
										groupTxnList.add(calGroupShareAmnt); // 19
										groupTxnList.add("0"); // 20
										groupTxnList.add("0"); // 21
										groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

										try {
											cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn, commissionStructure,
													remitType);
											Logger.log(
													"checkTxnExisting Method Size :  " + cehckBookedTxnForSend.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in checkTxnExisting ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
											String alfaNowServiceChrgCommission = "0",
													alfaNowAddServiceChrgCommission = "0",
													alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
													commissionOnSendData = "", commissionOnRecvData = "",
													calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",
													calParentSendAgntShareAmnt = "0",
													calParentSendAgntSendShareAmnt = "0", isSendCommissionCal = "",
													isRecvCommissionCal = "";
											String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
											alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
											alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
											alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[1];
											alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
											commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
											calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
											calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
											commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
											calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
											calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
											isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
											isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

											Logger.log(
													"Send ServiceChargeexisting RGTN data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n alfaNowAddServiceChrgCommission : "
															+ alfaNowAddServiceChrgCommission
															+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
															+ "\n alfaNowCommissionInShare : "
															+ alfaNowCommissionInShare + "\n commissionOnSendData : "
															+ commissionOnSendData + "\n calServiceChrgSendAmnt : "
															+ calServiceChrgSendAmnt
															+ "\n calServiceChrgSendShareAmnt : "
															+ calServiceChrgSendShareAmnt + "\n commissionOnRecvData : "
															+ commissionOnRecvData + "\n calParentSendAgntShareAmnt : "
															+ calParentSendAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											calServiceChrgSendAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
															+ Double.parseDouble(calSendShareAmnt)));

											calParentSendAgntShareAmnt = String
													.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
															+ Double.parseDouble(calParentAgntSendShareAmnt)));

											calServiceChrgSendShareAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
															+ Double.parseDouble(calSendShareAmntInShareCurncy)));

											calParentSendAgntSendShareAmnt = String
													.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
															+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

											if ("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission)) {
												alfaNowServiceChrgCommission = String
														.valueOf((Double.parseDouble(calGroupShareAmnt)));
											} else {
												alfaNowServiceChrgCommission = String
														.valueOf((Double.parseDouble(alfaNowServiceChrgCommission)
																- Double.parseDouble(calSendShareAmnt)
																- Double.parseDouble(calParentAgntSendShareAmnt)));
											}

											alfaNowCommissionInShare = String
													.valueOf((Double.parseDouble(alfaNowCommissionInShare)
															+ Double.parseDouble(calSendShareAmntInShareCurncy)));

											Logger.log(
													"Send ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt
															+ "\n calServiceChrgSendShareAmnt : "
															+ calServiceChrgSendShareAmnt
															+ "\n calParentSendAgntShareAmnt : "
															+ calParentSendAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
													calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
													calParentSendAgntSendShareAmnt, alfaNowServiceChrgCommission,
													alfaNowCommissionInShare, "SEND", "SERVICECHARGE");
										} else {
											try {
												int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
												Logger.log("\n 2465 fgetShareCurrencyResult :  " + result, logFileName, logName,
														null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getPurpose ", logFileName, logName, t,
														Logger.CRITICAL);
											}
										}
									} else if ("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn)) {
										Logger.log("inside ADDITIONALSERVICECHARGE :  " + commissionOn, logFileName,
												logName, null, Logger.INFO);
										ArrayList groupTxnList = new ArrayList();
										ArrayList cehckBookedTxnForSend = new ArrayList();

										groupTxnList.add(groupId); // 0
										groupTxnList.add(rgtn); // 1
										groupTxnList.add(commissionStructure); // 2
										groupTxnList.add(commissionOn); // 3
										groupTxnList.add(share); // 4
										groupTxnList.add(shareType); // 5
										groupTxnList.add(shareCurrencyCode); // 6
										groupTxnList.add(parentAgencyShare); // 7
										groupTxnList.add(calShareAmt); // 8
										groupTxnList.add(calSuperShareAmt); // 9
										groupTxnList.add(calSendShareAmnt); // 10
										groupTxnList.add(calSendShareAmntInShareCurncy); // 11
										groupTxnList.add(calParentAgntSendShareAmnt); // 12
										groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
										groupTxnList.add("0.00000"); // 14
										groupTxnList.add("0.00000"); // 15
										groupTxnList.add("0.00000"); // 16
										groupTxnList.add("0.00000"); // 17
										groupTxnList.add(remitType); // 18
										groupTxnList.add("0"); // 19
										groupTxnList.add(calGroupShareAmnt); // 20
										groupTxnList.add("0"); // 21
										groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

										try {
											cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn, commissionStructure,
													remitType);
											Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
											String alfaNowServiceChrgCommission = "0",
													alfaNowAddServiceChrgCommission = "0",
													alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
													commissionOnSendData = "", commissionOnRecvData = "",
													calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",
													calParentSendAgntShareAmnt = "0",
													calParentSendAgntSendShareAmnt = "0", isSendCommissionCal = "",
													isRecvCommissionCal = "";
											String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
											alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
											alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
											alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
											alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
											commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
											calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
											calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
											commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
											calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
											calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
											isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
											isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

											Logger.log(
													"Send AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n alfaNowAddServiceChrgCommission : "
															+ alfaNowAddServiceChrgCommission
															+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
															+ "\n alfaNowCommissionInShare : "
															+ alfaNowCommissionInShare + "\n commissionOnSendData : "
															+ commissionOnSendData + "\n calServiceChrgSendAmnt : "
															+ calServiceChrgSendAmnt
															+ "\n calServiceChrgSendShareAmnt : "
															+ calServiceChrgSendShareAmnt + "\n commissionOnRecvData : "
															+ commissionOnRecvData + "\n calParentSendAgntShareAmnt : "
															+ calParentSendAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											calServiceChrgSendAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
															+ Double.parseDouble(calSendShareAmnt)));

											calParentSendAgntShareAmnt = String
													.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
															+ Double.parseDouble(calParentAgntSendShareAmnt)));

											calServiceChrgSendShareAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
															+ Double.parseDouble(calSendShareAmntInShareCurncy)));

											calParentSendAgntSendShareAmnt = String
													.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
															+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

											if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)) {
												alfaNowAddServiceChrgCommission = String
														.valueOf((Double.parseDouble(calGroupShareAmnt)));
											} else {
												alfaNowAddServiceChrgCommission = String
														.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission)
																- Double.parseDouble(calSendShareAmnt)
																- Double.parseDouble(calParentAgntSendShareAmnt)));
											}

											alfaNowCommissionInShare = String
													.valueOf((Double.parseDouble(alfaNowCommissionInShare)
															+ Double.parseDouble(calSendShareAmntInShareCurncy)));

											Logger.log(
													"Send AdditionalServiceCharge existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  "
															+ alfaNowAddServiceChrgCommission
															+ "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt
															+ "\n calServiceChrgSendShareAmnt : "
															+ calServiceChrgSendShareAmnt
															+ "\n calParentSendAgntShareAmnt : "
															+ calParentSendAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
													calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
													calParentSendAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
													alfaNowCommissionInShare, "SEND", "ADDITIONALSERVICECHARGE");
										} else {
											try {
												int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
												Logger.log("getShareCurrencyResult :  " + result, logFileName, logName,
														null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getPurpose ", logFileName, logName, t,
														Logger.CRITICAL);
											}
										}
									} else if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
										ArrayList groupTxnList = new ArrayList();
										ArrayList cehckBookedTxnForSend = new ArrayList();

										groupTxnList.add(groupId); // 0
										groupTxnList.add(rgtn); // 1
										groupTxnList.add(commissionStructure); // 2
										groupTxnList.add(commissionOn); // 3
										groupTxnList.add(share); // 4
										groupTxnList.add(shareType); // 5
										groupTxnList.add(shareCurrencyCode); // 6
										groupTxnList.add(parentAgencyShare); // 7
										groupTxnList.add(calShareAmt); // 8
										groupTxnList.add(calSuperShareAmt); // 9
										groupTxnList.add(calSendShareAmnt); // 10
										groupTxnList.add(calSendShareAmntInShareCurncy); // 11
										groupTxnList.add(calParentAgntSendShareAmnt); // 12
										groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
										groupTxnList.add("0.00000"); // 14
										groupTxnList.add("0.00000"); // 15
										groupTxnList.add("0.00000"); // 16
										groupTxnList.add("0.00000"); // 17
										groupTxnList.add(remitType); // 18
										groupTxnList.add("0"); // 19
										groupTxnList.add("0"); // 20
										groupTxnList.add(calGroupShareAmnt); // 21
										groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

										try {
											cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn, commissionStructure,
													remitType);
											Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
											String alfaNowServiceChrgCommission = "0",
													alfaNowAddServiceChrgCommission = "0",
													alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
													commissionOnSendData = "", commissionOnRecvData = "",
													calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",
													calParentSendAgntShareAmnt = "0",
													calParentSendAgntSendShareAmnt = "0", isSendCommissionCal = "",
													isRecvCommissionCal = "";
											String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
											alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
											alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
											alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
											alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
											commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
											calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
											calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
											commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
											calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
											calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
											isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
											isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

											Logger.log(
													"Send FxGain existing RGTN data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n alfaNowAddServiceChrgCommission : "
															+ alfaNowAddServiceChrgCommission
															+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
															+ "\n alfaNowCommissionInShare : "
															+ alfaNowCommissionInShare + "\n commissionOnSendData : "
															+ commissionOnSendData + "\n calServiceChrgSendAmnt : "
															+ calServiceChrgSendAmnt
															+ "\n calServiceChrgSendShareAmnt : "
															+ calServiceChrgSendShareAmnt + "\n commissionOnRecvData : "
															+ commissionOnRecvData + "\n calParentSendAgntShareAmnt : "
															+ calParentSendAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											calServiceChrgSendAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
															+ Double.parseDouble(calSendShareAmnt)));

											calParentSendAgntShareAmnt = String
													.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
															+ Double.parseDouble(calParentAgntSendShareAmnt)));

											calServiceChrgSendShareAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
															+ Double.parseDouble(calSendShareAmntInShareCurncy)));

											calParentSendAgntSendShareAmnt = String
													.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
															+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

											if ("0.00000".equalsIgnoreCase(alfaNowFxGainCommission)) {
												alfaNowFxGainCommission = String
														.valueOf((Double.parseDouble(calGroupShareAmnt)));
											} else {
												alfaNowFxGainCommission = String
														.valueOf((Double.parseDouble(alfaNowFxGainCommission)
																- Double.parseDouble(calSendShareAmnt)
																- Double.parseDouble(calParentAgntSendShareAmnt)));
											}

											alfaNowCommissionInShare = String
													.valueOf((Double.parseDouble(alfaNowCommissionInShare)
															+ Double.parseDouble(calSendShareAmntInShareCurncy)));

											Logger.log(
													"Send FxGain existing RGTN after calculation data \n alfaNowFxGainCommission :  "
															+ alfaNowFxGainCommission + "\n calServiceChrgSendAmnt : "
															+ calServiceChrgSendAmnt
															+ "\n calServiceChrgSendShareAmnt : "
															+ calServiceChrgSendShareAmnt
															+ "\n calParentSendAgntShareAmnt : "
															+ calParentSendAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
													calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
													calParentSendAgntSendShareAmnt, alfaNowFxGainCommission,
													alfaNowCommissionInShare, "SEND", "FXGAIN");
										} else {
											try {
												int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
												Logger.log("getShareCurrencyResult :  " + result, logFileName, logName,
														null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getPurpose ", logFileName, logName, t,
														Logger.CRITICAL);
											}
										}
									}  else if ("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn)) {
										Logger.log("inside PRINCIPALAMOUNT :  " + commissionOn, logFileName,
												logName, null, Logger.INFO);
										ArrayList groupTxnList = new ArrayList();
										ArrayList cehckBookedTxnForSend = new ArrayList();

										groupTxnList.add(groupId); // 0
										groupTxnList.add(rgtn); // 1
										groupTxnList.add(commissionStructure); // 2
										groupTxnList.add(commissionOn); // 3
										groupTxnList.add(share); // 4
										groupTxnList.add(shareType); // 5
										groupTxnList.add(shareCurrencyCode); // 6
										groupTxnList.add(parentAgencyShare); // 7
										groupTxnList.add(calShareAmt); // 8
										groupTxnList.add(calSuperShareAmt); // 9
										groupTxnList.add(calSendShareAmnt); // 10
										groupTxnList.add(calSendShareAmntInShareCurncy); // 11
										groupTxnList.add(calParentAgntSendShareAmnt); // 12
										groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
										groupTxnList.add("0.00000"); // 14
										groupTxnList.add("0.00000"); // 15
										groupTxnList.add("0.00000"); // 16
										groupTxnList.add("0.00000"); // 17
										groupTxnList.add(remitType); // 18
										groupTxnList.add("0"); // 19
										groupTxnList.add(calGroupShareAmnt); // 20
										groupTxnList.add("0"); // 21
										groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

										try {
											cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn, commissionStructure,
													remitType);
											Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
											String alfaNowServiceChrgCommission = "0",
													alfaNowAddServiceChrgCommission = "0",
													alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
													commissionOnSendData = "", commissionOnRecvData = "",
													calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",
													calParentSendAgntShareAmnt = "0",
													calParentSendAgntSendShareAmnt = "0", isSendCommissionCal = "",
													isRecvCommissionCal = "";
											String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
											alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
											alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
											alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
											alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
											commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
											calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
											calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
											commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
											calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
											calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
											isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
											isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

											Logger.log(
													"Send PRINCIPALAMOUNT existing RGTN data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n alfaNowAddServiceChrgCommission : "
															+ alfaNowAddServiceChrgCommission
															+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
															+ "\n alfaNowCommissionInShare : "
															+ alfaNowCommissionInShare + "\n commissionOnSendData : "
															+ commissionOnSendData + "\n calServiceChrgSendAmnt : "
															+ calServiceChrgSendAmnt
															+ "\n calServiceChrgSendShareAmnt : "
															+ calServiceChrgSendShareAmnt + "\n commissionOnRecvData : "
															+ commissionOnRecvData + "\n calParentSendAgntShareAmnt : "
															+ calParentSendAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											calServiceChrgSendAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
															+ Double.parseDouble(calSendShareAmnt)));

											calParentSendAgntShareAmnt = String
													.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
															+ Double.parseDouble(calParentAgntSendShareAmnt)));

											calServiceChrgSendShareAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
															+ Double.parseDouble(calSendShareAmntInShareCurncy)));

											calParentSendAgntSendShareAmnt = String
													.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
															+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

											if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)) {
												alfaNowAddServiceChrgCommission = String
														.valueOf((Double.parseDouble(calGroupShareAmnt)));
											} else {
												alfaNowAddServiceChrgCommission = String
														.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission)
																- Double.parseDouble(calSendShareAmnt)
																- Double.parseDouble(calParentAgntSendShareAmnt)));
											}

											alfaNowCommissionInShare = String
													.valueOf((Double.parseDouble(alfaNowCommissionInShare)
															+ Double.parseDouble(calSendShareAmntInShareCurncy)));

											Logger.log(
													"Send PRINCIPALAMOUNT existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  "
															+ alfaNowAddServiceChrgCommission
															+ "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt
															+ "\n calServiceChrgSendShareAmnt : "
															+ calServiceChrgSendShareAmnt
															+ "\n calParentSendAgntShareAmnt : "
															+ calParentSendAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
													calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
													calParentSendAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
													alfaNowCommissionInShare, "SEND", "PRINCIPALAMOUNT");
										} else {
											try {
												int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
												Logger.log("getShareCurrencyResult :  " + result, logFileName, logName,
														null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getPurpose ", logFileName, logName, t,
														Logger.CRITICAL);
											}
										}
									}
								}
							} else {
								// For All AGENCYID and All CountryCurrency
								ArrayList getAgentCommissionDefinationForAllRes = new ArrayList();

								try {
									getAgentCommissionDefinationForAllRes = getAgentCommissionDefinationTableData(
											groupId, transactionsData, (String) commissionTypeData.get(i), "All");
									Logger.log(
											"getAgentCommissionDefinationForAllRes :  "
													+ getAgentCommissionDefinationForAllRes.size(),
											logFileName, logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName, logName,
											t, Logger.CRITICAL);
								}

								if (getAgentCommissionDefinationForAllRes != null
										&& getAgentCommissionDefinationForAllRes.size() > 0) {
									for (int a = 0; a < getAgentCommissionDefinationForAllRes.size(); a++) {
										String[] temp13 = (String[]) getAgentCommissionDefinationForAllRes.get(a);
										commissionStructure = (temp13[0] == null) ? "" : temp13[0];
										commissionOn = (temp13[1] == null) ? "" : temp13[1];
										share = (temp13[2] == null) ? "" : temp13[2];
										shareType = (temp13[3] == null) ? "" : temp13[3];
										shareCurrencyCode = (temp13[4] == null) ? "" : temp13[4];
										parentAgencyShare = (temp13[5] == null) ? "" : temp13[5];

										try {
											getCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV");
											Logger.log("getRecvShareCurrencyResult :  " + getCurrencyResult.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										try {
											if ("".equalsIgnoreCase(shareCurrencyCode)) {
												shareCurrencyCode = sendCurrencyCode;
											}
											getShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode,
													"RECV");
											Logger.log("getRecvShareCurrencyResult :  " + getCurrencyResult.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if (getShareCurrencyResult != null && getShareCurrencyResult.size() > 0) {
											String[] temp2 = (String[]) getShareCurrencyResult.get(0);
											usdShareCurrencyRate = (temp2[0] == null) ? "" : temp2[0];
										}

										try {
											if (getCurrencyResult != null && getCurrencyResult.size() > 0) {
												String[] temp3 = (String[]) getCurrencyResult.get(0);
												usdCurrencyRate = (temp3[0] == null) ? "" : temp3[0];

												Logger.log(
														"Sennd ServiceCharge Currency Rate :  \n Share Currency Rate : "
																+ usdShareCurrencyRate + "\n Send Currency Rate : "
																+ usdCurrencyRate,
														logFileName, logName, null, Logger.INFO);

												if ("FXGAIN".equalsIgnoreCase((String) commissionTypeData.get(i))) {
													double sendAmountInUsd = Double.parseDouble(enteredAmount)
															* Double.parseDouble(usdCurrencyRate);
													String wtdAvgRate = "";

													ArrayList getWtdAvgRateResult = new ArrayList();
													try {
														getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,
																recvCurrencyCode);
														Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(),
																logFileName, logName, null, Logger.INFO);
													} catch (Throwable t) {
														Logger.log("Error in getWtdAvgRateResult ", logFileName,
																logName, t, Logger.CRITICAL);
													}

													if (getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0) {
														String[] temp21 = (String[]) getWtdAvgRateResult.get(0);
														wtdAvgRate = (temp21[0] == null) ? "" : temp21[0];
													}

													Logger.log(
															"2464 Send Section : recvAmount :  " + recvAmount
																	+ "\n wtdAvgRate : " + wtdAvgRate,
															logFileName, logName, null, Logger.INFO);

													double alfaNowPayingInUsd = Double.parseDouble(recvAmount)
															/ Double.parseDouble(wtdAvgRate);
													fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
													amountToChargedOn = String.valueOf(fxGainCharges);

													Logger.log("Send Section : sendAmountInUsd Charges :  "
															+ sendAmountInUsd + "\n alfaNowPayingInUsd : "
															+ alfaNowPayingInUsd + "\n wtdAvgRate : " + wtdAvgRate,
															logFileName, logName, null, Logger.INFO);
													Logger.log(
															"Send Section : FxGain Charges :  " + fxGainCharges
																	+ "\n amountToChargedOn : " + amountToChargedOn,
															logFileName, logName, null, Logger.INFO);

													// Calculated Service Chrg in Equ USD
													calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));

													calSuperShareAmt = String
															.valueOf(Double.parseDouble(amountToChargedOn));
												}
												else {
													// Calculated Service Chrg in Equ USD
													calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
															* Double.parseDouble(usdCurrencyRate)));

													calSuperShareAmt = String
															.valueOf((Double.parseDouble(amountToChargedOn)
																	* Double.parseDouble(usdCurrencyRate)));
												}

												Logger.log("Service Charge Amount : ServiceCharge Amount :  "
														+ amountToChargedOn + "\n Service charge in USD : "
														+ calShareAmt + "\n calSuperShareAmt : " + calSuperShareAmt
														+ "\n recvCurrencyCode ; " + recvCurrencyCode, logFileName,
														logName, null, Logger.INFO);

												if ("SEND".equalsIgnoreCase(remitType)) {
													if ("F".equalsIgnoreCase(shareType)) {
														calSendShareAmnt = String.valueOf(Double.parseDouble(share)
																* Double.parseDouble(usdShareCurrencyRate));

														if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
															calSendShareAmntInShareCurncy = String
																	.valueOf((Double.parseDouble(share)));

															calSndParntAgtShrAmtInShareCur = String
																	.valueOf(Double.parseDouble(parentAgencyShare));
														}

														calParentAgntSendShareAmnt = String
																.valueOf(Double.parseDouble(parentAgencyShare)
																		* Double.parseDouble(usdShareCurrencyRate));

														Logger.log(
																"Send ServiceCharge Flat Calculation : \n calSendShareAmnt : "
																		+ calSendShareAmnt
																		+ "\n calSendShareAmntInShareCurncy : "
																		+ calSendShareAmntInShareCurncy
																		+ "\n calParentAgntSendShareAmnt : "
																		+ calParentAgntSendShareAmnt
																		+ "\n calSndParntAgtShrAmtInShareCur : "
																		+ calSndParntAgtShrAmtInShareCur
																		+ "\n share value : " + share
																		+ "\n parent agency share value : "
																		+ parentAgencyShare,
																logFileName, logName, null, Logger.INFO);

													} else if ("P".equalsIgnoreCase(shareType)) {
														calSendShareAmnt = String
																.valueOf((Double.parseDouble(calShareAmt)
																		* Double.parseDouble(share)) / 100);

														if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
															calSendShareAmntInShareCurncy = String
																	.valueOf((Double.parseDouble(amountToChargedOn)
																			* Double.parseDouble(share)) / 100);

															calSndParntAgtShrAmtInShareCur = String
																	.valueOf((Double.parseDouble(amountToChargedOn)
																			* Double.parseDouble(parentAgencyShare))
																			/ 100);
														}

														calParentAgntSendShareAmnt = String
																.valueOf((Double.parseDouble(calShareAmt)
																		* Double.parseDouble(parentAgencyShare)) / 100);

														Logger.log(
																"Send ServiceCharge Percentage Calculation : \n calSendShareAmnt : "
																		+ calSendShareAmnt
																		+ "\n calSendShareAmntInShareCurncy : "
																		+ calSendShareAmntInShareCurncy
																		+ "\n calParentAgntSendShareAmnt : "
																		+ calParentAgntSendShareAmnt
																		+ "\n calSndParntAgtShrAmtInShareCur : "
																		+ calSndParntAgtShrAmtInShareCur
																		+ "\n share value : " + share
																		+ "\n parent agency share value : "
																		+ parentAgencyShare,
																logFileName, logName, null, Logger.INFO);
													}

													calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt)
															- Double.parseDouble(calSendShareAmnt)
															- Double.parseDouble(calParentAgntSendShareAmnt));
													calGroupShareAmntInShareCurncy = String
															.valueOf(Double.parseDouble(calShareAmt) - Double
																	.parseDouble(calSendShareAmntInShareCurncy));

													Logger.log(
															"\n 2938 Alfanow Send Commission for ServiceCharge : \n calGroupShareAmnt : "
																	+ calGroupShareAmnt + "\n calShareAmt : "
																	+ calShareAmt + "\n  calSendShareAmnt :  "
																	+ calSendShareAmnt
																	+ "\n  calParentAgntSendShareAmnt :  "
																	+ calParentAgntSendShareAmnt,
															logFileName, logName, null, Logger.INFO);
												}
											}
										} catch (Throwable t) {
											Logger.log("2532 Error in getShareCurrencyResult ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if ("SERVICECHARGE".equalsIgnoreCase(commissionOn)) {
											Logger.log("inside SERVICECHARGE :  " + commissionOn, logFileName, logName,
													null, Logger.INFO);
											ArrayList groupTxnList = new ArrayList();
											ArrayList cehckBookedTxnForSend = new ArrayList();

											groupTxnList.add(groupId); // 0
											groupTxnList.add(rgtn); // 1
											groupTxnList.add(commissionStructure); // 2
											groupTxnList.add(commissionOn); // 3
											groupTxnList.add(share); // 4
											groupTxnList.add(shareType); // 5
											groupTxnList.add(shareCurrencyCode); // 6
											groupTxnList.add(parentAgencyShare); // 7
											groupTxnList.add(calShareAmt); // 8
											groupTxnList.add(calSuperShareAmt); // 9
											groupTxnList.add(calSendShareAmnt); // 10
											groupTxnList.add(calSendShareAmntInShareCurncy); // 11
											groupTxnList.add(calParentAgntSendShareAmnt); // 12
											groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
											groupTxnList.add("0.00000"); // 14
											groupTxnList.add("0.00000"); // 15
											groupTxnList.add("0.00000"); // 16
											groupTxnList.add("0.00000"); // 17
											groupTxnList.add(remitType); // 18
											groupTxnList.add(calGroupShareAmnt); // 19
											groupTxnList.add("0"); // 20
											groupTxnList.add("0"); // 21
											groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

											try {
												cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn,
														commissionStructure, remitType);
												Logger.log(
														"checkTxnExisting Method Size :  "
																+ cehckBookedTxnForSend.size(),
														logFileName, logName, null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in checkTxnExisting ", logFileName, logName, t,
														Logger.CRITICAL);
											}

											if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
												String alfaNowServiceChrgCommission = "0",
														alfaNowAddServiceChrgCommission = "0",
														alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
														commissionOnSendData = "", commissionOnRecvData = "",
														calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",
														calParentSendAgntShareAmnt = "0",
														calParentSendAgntSendShareAmnt = "0", isSendCommissionCal = "",
														isRecvCommissionCal = "";
												String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
												alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
												alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
												alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[1];
												alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
												commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
												calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
												calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
												commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
												calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
												calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
												isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
												isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

												Logger.log(
														"Send ServiceChargeexisting RGTN data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n alfaNowAddServiceChrgCommission : "
																+ alfaNowAddServiceChrgCommission
																+ "\n alfaNowFxGainCommission : "
																+ alfaNowFxGainCommission
																+ "\n alfaNowCommissionInShare : "
																+ alfaNowCommissionInShare
																+ "\n commissionOnSendData : " + commissionOnSendData
																+ "\n calServiceChrgSendAmnt : "
																+ calServiceChrgSendAmnt
																+ "\n calServiceChrgSendShareAmnt : "
																+ calServiceChrgSendShareAmnt
																+ "\n commissionOnRecvData : " + commissionOnRecvData
																+ "\n calParentSendAgntShareAmnt : "
																+ calParentSendAgntShareAmnt,
														logFileName, logName, null, Logger.INFO);

												calServiceChrgSendAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
																+ Double.parseDouble(calSendShareAmnt)));

												calParentSendAgntShareAmnt = String
														.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
																+ Double.parseDouble(calParentAgntSendShareAmnt)));

												calServiceChrgSendShareAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
																+ Double.parseDouble(calSendShareAmntInShareCurncy)));

												calParentSendAgntSendShareAmnt = String
														.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
																+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

												if ("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission)) {
													alfaNowServiceChrgCommission = String
															.valueOf((Double.parseDouble(calGroupShareAmnt)));
												} else {
													alfaNowServiceChrgCommission = String
															.valueOf((Double.parseDouble(alfaNowServiceChrgCommission)
																	- Double.parseDouble(calSendShareAmnt)
																	- Double.parseDouble(calParentAgntSendShareAmnt)));
												}

												alfaNowCommissionInShare = String
														.valueOf((Double.parseDouble(alfaNowCommissionInShare)
																+ Double.parseDouble(calSendShareAmntInShareCurncy)));

												Logger.log(
														"Send ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n calServiceChrgSendAmnt : "
																+ calServiceChrgSendAmnt
																+ "\n calServiceChrgSendShareAmnt : "
																+ calServiceChrgSendShareAmnt
																+ "\n calParentSendAgntShareAmnt : "
																+ calParentSendAgntShareAmnt,
														logFileName, logName, null, Logger.INFO);

												int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
														calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
														calParentSendAgntSendShareAmnt, alfaNowServiceChrgCommission,
														alfaNowCommissionInShare, "SEND", "SERVICECHARGE");
											} else {
												try {
													int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
													Logger.log("getShareCurrencyResult :  " + result, logFileName,
															logName, null, Logger.INFO);
												} catch (Throwable t) {
													Logger.log("Error in getPurpose ", logFileName, logName, t,
															Logger.CRITICAL);
												}
											}
										} else if ("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn)) {
											Logger.log("inside ADDITIONALSERVICECHARGE :  " + commissionOn, logFileName,
													logName, null, Logger.INFO);
											ArrayList groupTxnList = new ArrayList();
											ArrayList cehckBookedTxnForSend = new ArrayList();

											groupTxnList.add(groupId); // 0
											groupTxnList.add(rgtn); // 1
											groupTxnList.add(commissionStructure); // 2
											groupTxnList.add(commissionOn); // 3
											groupTxnList.add(share); // 4
											groupTxnList.add(shareType); // 5
											groupTxnList.add(shareCurrencyCode); // 6
											groupTxnList.add(parentAgencyShare); // 7
											groupTxnList.add(calShareAmt); // 8
											groupTxnList.add(calSuperShareAmt); // 9
											groupTxnList.add(calSendShareAmnt); // 10
											groupTxnList.add(calSendShareAmntInShareCurncy); // 11
											groupTxnList.add(calParentAgntSendShareAmnt); // 12
											groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
											groupTxnList.add("0.00000"); // 14
											groupTxnList.add("0.00000"); // 15
											groupTxnList.add("0.00000"); // 16
											groupTxnList.add("0.00000"); // 17
											groupTxnList.add(remitType); // 18
											groupTxnList.add("0"); // 19
											groupTxnList.add(calGroupShareAmnt); // 20
											groupTxnList.add("0"); // 21
											groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

											try {
												cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn,
														commissionStructure, remitType);
												Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(),
														logFileName, logName, null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getPurpose ", logFileName, logName, t,
														Logger.CRITICAL);
											}

											if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
												String alfaNowServiceChrgCommission = "0",
														alfaNowAddServiceChrgCommission = "0",
														alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
														commissionOnSendData = "", commissionOnRecvData = "",
														calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",
														calParentSendAgntShareAmnt = "0",
														calParentSendAgntSendShareAmnt = "0", isSendCommissionCal = "",
														isRecvCommissionCal = "";
												String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
												alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
												alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
												alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
												alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
												commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
												calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
												calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
												commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
												calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
												calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
												isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
												isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

												Logger.log(
														"Send AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n alfaNowAddServiceChrgCommission : "
																+ alfaNowAddServiceChrgCommission
																+ "\n alfaNowFxGainCommission : "
																+ alfaNowFxGainCommission
																+ "\n alfaNowCommissionInShare : "
																+ alfaNowCommissionInShare
																+ "\n commissionOnSendData : " + commissionOnSendData
																+ "\n calServiceChrgSendAmnt : "
																+ calServiceChrgSendAmnt
																+ "\n calServiceChrgSendShareAmnt : "
																+ calServiceChrgSendShareAmnt
																+ "\n commissionOnRecvData : " + commissionOnRecvData
																+ "\n calParentSendAgntShareAmnt : "
																+ calParentSendAgntShareAmnt,
														logFileName, logName, null, Logger.INFO);

												calServiceChrgSendAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
																+ Double.parseDouble(calSendShareAmnt)));

												calParentSendAgntShareAmnt = String
														.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
																+ Double.parseDouble(calParentAgntSendShareAmnt)));

												calServiceChrgSendShareAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
																+ Double.parseDouble(calSendShareAmntInShareCurncy)));

												calParentSendAgntSendShareAmnt = String
														.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
																+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

												if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)) {
													alfaNowAddServiceChrgCommission = String
															.valueOf((Double.parseDouble(calGroupShareAmnt)));
												} else {
													alfaNowAddServiceChrgCommission = String.valueOf(
															(Double.parseDouble(alfaNowAddServiceChrgCommission)
																	- Double.parseDouble(calSendShareAmnt)
																	- Double.parseDouble(calParentAgntSendShareAmnt)));
												}

												alfaNowCommissionInShare = String
														.valueOf((Double.parseDouble(alfaNowCommissionInShare)
																+ Double.parseDouble(calSendShareAmntInShareCurncy)));

												Logger.log(
														"Send AdditionalServiceCharge existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  "
																+ alfaNowAddServiceChrgCommission
																+ "\n calServiceChrgSendAmnt : "
																+ calServiceChrgSendAmnt
																+ "\n calServiceChrgSendShareAmnt : "
																+ calServiceChrgSendShareAmnt
																+ "\n calParentSendAgntShareAmnt : "
																+ calParentSendAgntShareAmnt,
														logFileName, logName, null, Logger.INFO);

												int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
														calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
														calParentSendAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
														alfaNowCommissionInShare, "SEND", "ADDITIONALSERVICECHARGE");
											} else {
												try {
													int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
													Logger.log("getShareCurrencyResult :  " + result, logFileName,
															logName, null, Logger.INFO);
												} catch (Throwable t) {
													Logger.log("Error in getPurpose ", logFileName, logName, t,
															Logger.CRITICAL);
												}
											}
										} else if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
											ArrayList groupTxnList = new ArrayList();
											ArrayList cehckBookedTxnForSend = new ArrayList();

											groupTxnList.add(groupId); // 0
											groupTxnList.add(rgtn); // 1
											groupTxnList.add(commissionStructure); // 2
											groupTxnList.add(commissionOn); // 3
											groupTxnList.add(share); // 4
											groupTxnList.add(shareType); // 5
											groupTxnList.add(shareCurrencyCode); // 6
											groupTxnList.add(parentAgencyShare); // 7
											groupTxnList.add(calShareAmt); // 8
											groupTxnList.add(calSuperShareAmt); // 9
											groupTxnList.add(calSendShareAmnt); // 10
											groupTxnList.add(calSendShareAmntInShareCurncy); // 11
											groupTxnList.add(calParentAgntSendShareAmnt); // 12
											groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
											groupTxnList.add("0.00000"); // 14
											groupTxnList.add("0.00000"); // 15
											groupTxnList.add("0.00000"); // 16
											groupTxnList.add("0.00000"); // 17
											groupTxnList.add(remitType); // 18
											groupTxnList.add("0"); // 19
											groupTxnList.add("0"); // 20
											groupTxnList.add(calGroupShareAmnt); // 21
											groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

											try {
												cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn,
														commissionStructure, remitType);
												Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(),
														logFileName, logName, null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getPurpose ", logFileName, logName, t,
														Logger.CRITICAL);
											}

											if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
												String alfaNowServiceChrgCommission = "0",
														alfaNowAddServiceChrgCommission = "0",
														alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
														commissionOnSendData = "", commissionOnRecvData = "",
														calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",
														calParentSendAgntShareAmnt = "0",
														calParentSendAgntSendShareAmnt = "0", isSendCommissionCal = "",
														isRecvCommissionCal = "";
												String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
												alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
												alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
												alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
												alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
												commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
												calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
												calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
												commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
												calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
												calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
												isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
												isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

												Logger.log(
														"Send FxGain existing RGTN data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n alfaNowAddServiceChrgCommission : "
																+ alfaNowAddServiceChrgCommission
																+ "\n alfaNowFxGainCommission : "
																+ alfaNowFxGainCommission
																+ "\n alfaNowCommissionInShare : "
																+ alfaNowCommissionInShare
																+ "\n commissionOnSendData : " + commissionOnSendData
																+ "\n calServiceChrgSendAmnt : "
																+ calServiceChrgSendAmnt
																+ "\n calServiceChrgSendShareAmnt : "
																+ calServiceChrgSendShareAmnt
																+ "\n commissionOnRecvData : " + commissionOnRecvData
																+ "\n calParentSendAgntShareAmnt : "
																+ calParentSendAgntShareAmnt,
														logFileName, logName, null, Logger.INFO);

												calServiceChrgSendAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
																+ Double.parseDouble(calSendShareAmnt)));

												calParentSendAgntShareAmnt = String
														.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
																+ Double.parseDouble(calParentAgntSendShareAmnt)));

												calServiceChrgSendShareAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
																+ Double.parseDouble(calSendShareAmntInShareCurncy)));

												calParentSendAgntSendShareAmnt = String
														.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
																+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

												if ("0.00000".equalsIgnoreCase(alfaNowFxGainCommission)) {
													alfaNowFxGainCommission = String
															.valueOf((Double.parseDouble(calGroupShareAmnt)));
												} else {
													alfaNowFxGainCommission = String
															.valueOf((Double.parseDouble(alfaNowFxGainCommission)
																	- Double.parseDouble(calSendShareAmnt)
																	- Double.parseDouble(calParentAgntSendShareAmnt)));
												}

												alfaNowCommissionInShare = String
														.valueOf((Double.parseDouble(alfaNowCommissionInShare)
																+ Double.parseDouble(calSendShareAmntInShareCurncy)));

												Logger.log(
														"Send FxGain existing RGTN after calculation data \n alfaNowFxGainCommission :  "
																+ alfaNowFxGainCommission
																+ "\n calServiceChrgSendAmnt : "
																+ calServiceChrgSendAmnt
																+ "\n calServiceChrgSendShareAmnt : "
																+ calServiceChrgSendShareAmnt
																+ "\n calParentSendAgntShareAmnt : "
																+ calParentSendAgntShareAmnt,
														logFileName, logName, null, Logger.INFO);

												int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
														calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
														calParentSendAgntSendShareAmnt, alfaNowFxGainCommission,
														alfaNowCommissionInShare, "SEND", "FXGAIN");
											} else {
												try {
													int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
													Logger.log("getShareCurrencyResult :  " + result, logFileName,
															logName, null, Logger.INFO);
												} catch (Throwable t) {
													Logger.log("Error in getPurpose ", logFileName, logName, t,
															Logger.CRITICAL);
												}
											}
										} else if ("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn)) {
											Logger.log("inside PRINCIPALAMOUNT :  " + commissionOn, logFileName,
													logName, null, Logger.INFO);
											ArrayList groupTxnList = new ArrayList();
											ArrayList cehckBookedTxnForSend = new ArrayList();

											groupTxnList.add(groupId); // 0
											groupTxnList.add(rgtn); // 1
											groupTxnList.add(commissionStructure); // 2
											groupTxnList.add(commissionOn); // 3
											groupTxnList.add(share); // 4
											groupTxnList.add(shareType); // 5
											groupTxnList.add(shareCurrencyCode); // 6
											groupTxnList.add(parentAgencyShare); // 7
											groupTxnList.add(calShareAmt); // 8
											groupTxnList.add(calSuperShareAmt); // 9
											groupTxnList.add(calSendShareAmnt); // 10
											groupTxnList.add(calSendShareAmntInShareCurncy); // 11
											groupTxnList.add(calParentAgntSendShareAmnt); // 12
											groupTxnList.add(calSndParntAgtShrAmtInShareCur); // 13
											groupTxnList.add("0.00000"); // 14
											groupTxnList.add("0.00000"); // 15
											groupTxnList.add("0.00000"); // 16
											groupTxnList.add("0.00000"); // 17
											groupTxnList.add(remitType); // 18
											groupTxnList.add("0"); // 19
											groupTxnList.add(calGroupShareAmnt); // 20
											groupTxnList.add("0"); // 21
											groupTxnList.add(calGroupShareAmntInShareCurncy); // 22

											try {
												cehckBookedTxnForSend = checkTxnExisting(groupId, rgtn,
														commissionStructure, remitType);
												Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(),
														logFileName, logName, null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getPurpose ", logFileName, logName, t,
														Logger.CRITICAL);
											}

											if (cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0) {
												String alfaNowServiceChrgCommission = "0",
														alfaNowAddServiceChrgCommission = "0",
														alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
														commissionOnSendData = "", commissionOnRecvData = "",
														calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",
														calParentSendAgntShareAmnt = "0",
														calParentSendAgntSendShareAmnt = "0", isSendCommissionCal = "",
														isRecvCommissionCal = "";
												String[] temp4 = (String[]) cehckBookedTxnForSend.get(0);
												alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
												alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
												alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
												alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
												commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
												calServiceChrgSendAmnt = (temp4[5] == null) ? "" : temp4[5];
												calServiceChrgSendShareAmnt = (temp4[6] == null) ? "" : temp4[6];
												commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
												calParentSendAgntShareAmnt = (temp4[10] == null) ? "" : temp4[10];
												calParentSendAgntSendShareAmnt = (temp4[12] == null) ? "" : temp4[12];
												isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
												isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

												Logger.log(
														"Send PRINCIPALAMOUNT existing RGTN data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n alfaNowAddServiceChrgCommission : "
																+ alfaNowAddServiceChrgCommission
																+ "\n alfaNowFxGainCommission : "
																+ alfaNowFxGainCommission
																+ "\n alfaNowCommissionInShare : "
																+ alfaNowCommissionInShare
																+ "\n commissionOnSendData : " + commissionOnSendData
																+ "\n calServiceChrgSendAmnt : "
																+ calServiceChrgSendAmnt
																+ "\n calServiceChrgSendShareAmnt : "
																+ calServiceChrgSendShareAmnt
																+ "\n commissionOnRecvData : " + commissionOnRecvData
																+ "\n calParentSendAgntShareAmnt : "
																+ calParentSendAgntShareAmnt,
														logFileName, logName, null, Logger.INFO);

												calServiceChrgSendAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgSendAmnt)
																+ Double.parseDouble(calSendShareAmnt)));

												calParentSendAgntShareAmnt = String
														.valueOf((Double.parseDouble(calParentSendAgntShareAmnt)
																+ Double.parseDouble(calParentAgntSendShareAmnt)));

												calServiceChrgSendShareAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt)
																+ Double.parseDouble(calSendShareAmntInShareCurncy)));

												calParentSendAgntSendShareAmnt = String
														.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt)
																+ Double.parseDouble(calSndParntAgtShrAmtInShareCur)));

												if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)) {
													alfaNowAddServiceChrgCommission = String
															.valueOf((Double.parseDouble(calGroupShareAmnt)));
												} else {
													alfaNowAddServiceChrgCommission = String.valueOf(
															(Double.parseDouble(alfaNowAddServiceChrgCommission)
																	- Double.parseDouble(calSendShareAmnt)
																	- Double.parseDouble(calParentAgntSendShareAmnt)));
												}

												alfaNowCommissionInShare = String
														.valueOf((Double.parseDouble(alfaNowCommissionInShare)
																+ Double.parseDouble(calSendShareAmntInShareCurncy)));

												Logger.log(
														"Send PRINCIPALAMOUNT existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  "
																+ alfaNowAddServiceChrgCommission
																+ "\n calServiceChrgSendAmnt : "
																+ calServiceChrgSendAmnt
																+ "\n calServiceChrgSendShareAmnt : "
																+ calServiceChrgSendShareAmnt
																+ "\n calParentSendAgntShareAmnt : "
																+ calParentSendAgntShareAmnt,
														logFileName, logName, null, Logger.INFO);

												int updateTxnDtls = updateTxnData(groupTxnList, calServiceChrgSendAmnt,
														calServiceChrgSendShareAmnt, calParentSendAgntShareAmnt,
														calParentSendAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
														alfaNowCommissionInShare, "SEND", "PRINCIPALAMOUNT");
											} else {
												try {
													int result = insertGroupTxnComissionDtlsData(groupTxnList, "SEND");
													Logger.log("getShareCurrencyResult :  " + result, logFileName,
															logName, null, Logger.INFO);
												} catch (Throwable t) {
													Logger.log("Error in getPurpose ", logFileName, logName, t,
															Logger.CRITICAL);
												}
											}
										} 
									}
								} else {
									noDefFoundSend = "true";									
								}
							}
						}
					}
				}
			}
			try {
				if (!"true".equalsIgnoreCase(noDefFoundSend)) {
					int updateTransactionStatus = updateTxnFlagData(groupId, rgtn, "SEND", "C");
					Logger.log("updateTxnFlagData :  " + updateTransactionStatus, logFileName, logName, null,
							Logger.INFO);
				}
			} catch (Throwable t) {
				Logger.log("Error in updateTxnFlagData ", logFileName, logName, t, Logger.CRITICAL);
			}
		}

		// Recv Calculation
		ArrayList getRecvTransactionTableDataResult = new ArrayList();

		try {
			getRecvTransactionTableDataResult = getTransactionTableData(groupId, rgtn);
			Logger.log("getRecvTransactionTableDataResult :  " + getRecvTransactionTableDataResult.size(), logFileName,
					logName, null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error in getRecvTransactionTableDataResult ", logFileName, logName, t, Logger.CRITICAL);
		}

		if (getRecvTransactionTableDataResult != null && getRecvTransactionTableDataResult.size() > 0  && "RECV".equalsIgnoreCase(remitType)) {
			for (int i = 0; i < counter; i++) {
				ArrayList transactionsData = new ArrayList();
				double fxGainCharges = 0.0;
				String receiveModeCode = "", agencyId = "", processingPartner = "", sendCountryCode = "",
						sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", enteredAmount = "",
						recvAmount = "", bookingDate = "", sendRoleId = "", groupTxnFee = "", custTxnFee = "",
						totalspread = "", feeFlatPercFlag = "", amountToChargedOn = "";

				ArrayList getRecvCurrencyResult = new ArrayList();
				ArrayList getShareCurrencyResult = new ArrayList();

				String commissionStructure = "", commissionOn = "", share = "", shareType = "", shareCurrencyCode = "",
						parentAgencyShare = "", usdShareCurrencyRate = "", usdCurrencyRate = "",
						usdAgentShareCurrencyRate = "";
				String calShareAmt = "0", calSuperShareAmt = "0";
				String calRecvShareAmnt = "0", calRecvShareAmntInShareCurncy = "0", calRecvParentAgntShareAmnt = "0",
						calRecParntAgtShrAmtInShareCur = "0";
				String calGroupShareAmnt = "0", calGroupShareAmntInShareCurncy = "0";

				String[] temp1 = (String[]) getRecvTransactionTableDataResult.get(0);
				receiveModeCode = (temp1[0] == null) ? "" : temp1[0];
				agencyId = (temp1[1] == null) ? "" : temp1[1];
				processingPartner = (temp1[2] == null) ? "" : temp1[2];
				sendCountryCode = (temp1[3] == null) ? "" : temp1[3];
				sendCurrencyCode = (temp1[4] == null) ? "" : temp1[4];
				recvCountryCode = (temp1[5] == null) ? "" : temp1[5];
				recvCurrencyCode = (temp1[6] == null) ? "" : temp1[6];
				enteredAmount = (temp1[7] == null) ? "" : temp1[7];
				recvAmount = (temp1[8] == null) ? "" : temp1[8];
				bookingDate = (temp1[9] == null) ? "" : temp1[9];
				sendRoleId = (temp1[10] == null) ? "" : temp1[10];
				groupTxnFee = (temp1[11] == null) ? "" : temp1[11];
				custTxnFee = (temp1[12] == null) ? "" : temp1[12];
				totalspread = (temp1[13] == null) ? "" : temp1[13];
				feeFlatPercFlag = (temp1[14] == null) ? "" : temp1[14];

				ArrayList getRgtnResult = new ArrayList();
				try {
					getRgtnResult = getRgtnChecked(groupId, rgtn, "RECV");
					Logger.log("getRgtnResult :  " + getRgtnResult.size(), logFileName, logName, null, Logger.INFO);
				} catch (Throwable t) {
					Logger.log("Error in getRgtnResult ", logFileName, logName, t, Logger.CRITICAL);
				}

				if (getRgtnResult != null && getRgtnResult.size() > 0) {
					Logger.log("Rgtn is already calculated :  " + rgtn, logFileName, logName, null, Logger.INFO);
				} else {
					transactionsData.add(receiveModeCode);
					transactionsData.add(agencyId);
					transactionsData.add(processingPartner);
					transactionsData.add(sendCountryCode);
					transactionsData.add(sendCurrencyCode);
					transactionsData.add(recvCountryCode);
					transactionsData.add(recvCurrencyCode);
					transactionsData.add(sendRoleId);
					transactionsData.add(groupTxnFee);
					transactionsData.add(custTxnFee);
					transactionsData.add(totalspread);
					
					Timestamp bookingDateTs = null; 
					try {
					    String bookingDateStr = (String) temp1[9]; 
					    bookingDateStr = bookingDateStr.replace("@", " "); 
					    SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm");
					    Date parsedDate = sdf.parse(bookingDateStr);
					    bookingDateTs = new Timestamp(parsedDate.getTime());
					    Logger.log("4126 BookingDate: " + bookingDate
								+ "\n bookingDateTs : " + bookingDateTs, logFileName, logName, null, Logger.INFO);
					} catch(Throwable t) {
					    Logger.log("Error in bookingDateTs ", logFileName, logName, t, Logger.CRITICAL);
					}
				
					transactionsData.add(bookingDateTs);
					//transactionsData.add(bookingDate);
					transactionsData.add(enteredAmount);
					transactionsData.add(recvAmount);
					transactionsData.add(feeFlatPercFlag);

					if ("P".equalsIgnoreCase(feeFlatPercFlag)) {
						groupTxnFee = String
								.valueOf((Double.parseDouble(enteredAmount) * Double.parseDouble(groupTxnFee)) / 100);
						custTxnFee = String
								.valueOf((Double.parseDouble(enteredAmount) * Double.parseDouble(custTxnFee)) / 100);
						Logger.log("Recv Section : \n Charges in Percentage  calculation :  " + groupTxnFee
								+ "\n custTxnFee : " + custTxnFee, logFileName, logName, null, Logger.INFO);
					}

					if ("SERVICECHARGE".equalsIgnoreCase((String) commissionTypeData.get(i))) {
						amountToChargedOn = groupTxnFee;
					} else if ("ADDITIONALSERVICECHARGE".equalsIgnoreCase((String) commissionTypeData.get(i))) {
						amountToChargedOn = custTxnFee;
					} else if ("PRINCIPALAMOUNT".equalsIgnoreCase((String) commissionTypeData.get(i))) {
						amountToChargedOn =  recvAmount;
					}

					// For Specific AGENCYID and CountryCurrency
					ArrayList getAgentCommissionDefinationTableDataResult = new ArrayList();

					try {
						getAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableData(groupId,
								transactionsData, (String) commissionTypeData.get(i), "Both");
						Logger.log(
								"getAgentCommissionDefinationTableDataResult :  "
										+ getAgentCommissionDefinationTableDataResult.size(),
								logFileName, logName, null, Logger.INFO);
					} catch (Throwable t) {
						Logger.log("Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t,
								Logger.CRITICAL);
					}

					if (getAgentCommissionDefinationTableDataResult != null
							&& getAgentCommissionDefinationTableDataResult.size() > 0) {
						for (int j = 0; j < getAgentCommissionDefinationTableDataResult.size(); j++) {
							String[] temp10 = (String[]) getAgentCommissionDefinationTableDataResult.get(j);
							commissionStructure = (temp10[0] == null) ? "" : temp10[0];
							commissionOn = (temp10[1] == null) ? "" : temp10[1];
							share = (temp10[2] == null) ? "" : temp10[2];
							shareType = (temp10[3] == null) ? "" : temp10[3];
							shareCurrencyCode = (temp10[4] == null) ? "" : temp10[4];
							parentAgencyShare = (temp10[5] == null) ? "" : temp10[5];

							try {
								getRecvCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV");
								Logger.log("getRecvShareCurrencyResult :  " + getRecvCurrencyResult.size(), logFileName,
										logName, null, Logger.INFO);
							} catch (Throwable t) {
								Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
							}

							try {
								if ("".equalsIgnoreCase(shareCurrencyCode)) {
									shareCurrencyCode = sendCurrencyCode;
								}

								getShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode, "RECV");
								Logger.log("getRecvShareCurrencyResult :  " + getRecvCurrencyResult.size(), logFileName,
										logName, null, Logger.INFO);
							} catch (Throwable t) {
								Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
							}

							if (getShareCurrencyResult != null && getShareCurrencyResult.size() > 0) {
								String[] temp2 = (String[]) getShareCurrencyResult.get(0);
								usdShareCurrencyRate = (temp2[0] == null) ? "" : temp2[0];
							}

							try {
								if (getRecvCurrencyResult != null && getRecvCurrencyResult.size() > 0) {
									String[] temp3 = (String[]) getRecvCurrencyResult.get(0);
									usdCurrencyRate = (temp3[0] == null) ? "" : temp3[0];

									Logger.log(
											"Receive AdditionalServiceCharge Currency Rate :  \n Share Currency Rate : "
													+ usdShareCurrencyRate + "\n Send Currency Rate : "
													+ usdCurrencyRate,
											logFileName, logName, null, Logger.INFO);

									if ("FXGAIN".equalsIgnoreCase((String) commissionTypeData.get(i))) {
										double sendAmountInUsd = Double.parseDouble(enteredAmount)
												* Double.parseDouble(usdCurrencyRate);
										String wtdAvgRate = "";

										ArrayList getWtdAvgRateResult = new ArrayList();
										try {
											getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,
													recvCurrencyCode);
											Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(), logFileName,
													logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if (getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0) {
											String[] temp22 = (String[]) getWtdAvgRateResult.get(0);
											wtdAvgRate = (temp22[0] == null) ? "" : temp22[0];
										}

										double alfaNowPayingInUsd = Double.parseDouble(recvAmount)
												/ Double.parseDouble(wtdAvgRate);
										fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
										amountToChargedOn = String.valueOf(fxGainCharges);

										Logger.log(
												"Recv Section : sendAmountInUsd Charges :  " + sendAmountInUsd
														+ "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd
														+ "\n wtdAvgRate : " + wtdAvgRate,
												logFileName, logName, null, Logger.INFO);
										Logger.log(
												"Recv Section : FxGain Charges :  " + fxGainCharges
														+ "\n amountToChargedOn : " + amountToChargedOn,
												logFileName, logName, null, Logger.INFO);

										// Calculated Service Chrg in Equ USD
										calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));

										calSuperShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
									}
									else {
										// Calculated Service Chrg in Equ USD
										calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
												* Double.parseDouble(usdCurrencyRate)));

										calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
												* Double.parseDouble(usdCurrencyRate)));
									}

									Logger.log(
											"Receive AdditionalServiceCharge Amount : AdditionalServiceCharge Amount :  "
													+ amountToChargedOn + "\n AdditionalServiceCharge charge in USD : "
													+ calShareAmt + "\n calSuperShareAmt : " + calSuperShareAmt
													+ "\n recvCurrencyCode ; " + recvCurrencyCode,
											logFileName, logName, null, Logger.INFO);

									if ("RECV".equalsIgnoreCase(remitType)) {
										if ("F".equalsIgnoreCase(shareType)) {
											if ("USD".equalsIgnoreCase(shareCurrencyCode)) {
												calRecvShareAmnt = String.valueOf(Double.parseDouble(share));

												calRecvParentAgntShareAmnt = String
														.valueOf(Double.parseDouble(parentAgencyShare));
											} else {
												ArrayList getShareCurrAvgRateResult = new ArrayList();
												try {
													getShareCurrAvgRateResult = getWtdAvgRate(groupId,
															processingPartner, recvCurrencyCode);
													Logger.log("getWtdAvgRate :  " + getShareCurrAvgRateResult.size(),
															logFileName, logName, null, Logger.INFO);
												} catch (Throwable t) {
													Logger.log("Error in getShareCurrAvgRateResult ", logFileName,
															logName, t, Logger.CRITICAL);
												}

												if (getShareCurrAvgRateResult != null
														&& getShareCurrAvgRateResult.size() > 0) {
													String[] temp23 = (String[]) getShareCurrAvgRateResult.get(0);
													usdAgentShareCurrencyRate = (temp23[0] == null) ? "" : temp23[0];
												}

												calRecvShareAmnt = String.valueOf(Double.parseDouble(share)
														/ Double.parseDouble(usdAgentShareCurrencyRate));

												calRecvParentAgntShareAmnt = String
														.valueOf(Double.parseDouble(parentAgencyShare)
																/ Double.parseDouble(usdAgentShareCurrencyRate));

												Logger.log(
														"3064 usdAgentShareCurrencyRate : " + usdAgentShareCurrencyRate
																+ "\n share : " + share,
														logFileName, logName, null, Logger.INFO);
											}

											if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
												calRecvShareAmntInShareCurncy = String
														.valueOf((Double.parseDouble(share)));

												calRecParntAgtShrAmtInShareCur = String
														.valueOf(Double.parseDouble(parentAgencyShare));
											}

											Logger.log(
													"3073 Receive AdditionalServiceCharge Flat Calculation : \n calRecvShareAmnt : "
															+ calRecvShareAmnt + "\n calRecvShareAmntInShareCurncy : "
															+ calRecvShareAmntInShareCurncy
															+ "\n calRecvParentAgntShareAmnt : "
															+ calRecvParentAgntShareAmnt
															+ "\n calRecParntAgtShrAmtInShareCur : "
															+ calRecParntAgtShrAmtInShareCur + "\n share value : "
															+ share + "\n parent agency share value : "
															+ parentAgencyShare,
													logFileName, logName, null, Logger.INFO);

										} else if ("P".equalsIgnoreCase(shareType)) {
											calRecvShareAmnt = String.valueOf(
													(Double.parseDouble(calShareAmt) * Double.parseDouble(share))
															/ 100);

											if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
												calRecvShareAmntInShareCurncy = String
														.valueOf((Double.parseDouble(amountToChargedOn)
																* Double.parseDouble(share)) / 100);

												calRecParntAgtShrAmtInShareCur = String
														.valueOf((Double.parseDouble(amountToChargedOn)
																* Double.parseDouble(parentAgencyShare)) / 100);
											}

											calRecvParentAgntShareAmnt = String.valueOf((Double.parseDouble(calShareAmt)
													* Double.parseDouble(parentAgencyShare)) / 100);

											Logger.log(
													"Receive AdditionalServiceCharge Percentage Calculation : \n calRecvShareAmnt : "
															+ calRecvShareAmnt + "\n calRecvShareAmntInShareCurncy : "
															+ calRecvShareAmntInShareCurncy
															+ "\n calRecvParentAgntShareAmnt : "
															+ calRecvParentAgntShareAmnt
															+ "\n calRecParntAgtShrAmtInShareCur : "
															+ calRecParntAgtShrAmtInShareCur + "\n share value : "
															+ share + "\n parent agency share value : "
															+ parentAgencyShare,
													logFileName, logName, null, Logger.INFO);
										}
										calGroupShareAmnt = String.valueOf(
												Double.parseDouble(calShareAmt) - Double.parseDouble(calRecvShareAmnt)
														- Double.parseDouble(calRecvParentAgntShareAmnt));
										calGroupShareAmntInShareCurncy = String.valueOf(Double.parseDouble(calShareAmt)
												- Double.parseDouble(calRecvShareAmntInShareCurncy));

										Logger.log(
												"Alfanow Receive Commission for AdditionalServiceCharge : \n calGroupShareAmnt : "
														+ calGroupShareAmnt + "\n calShareAmt : " + calShareAmt
														+ "\n  calRecvShareAmnt :  " + calRecvShareAmnt
														+ "\n  calRecvParentAgntShareAmnt :  "
														+ calRecvParentAgntShareAmnt,
												logFileName, logName, null, Logger.INFO);
									}
								}
							} catch (Throwable t) {
								Logger.log("3120 Error in getShareCurrencyResult ", logFileName, logName, t,
										Logger.CRITICAL);
							}

							if ("SERVICECHARGE".equalsIgnoreCase(commissionOn)) {
								ArrayList groupRecvTxnList = new ArrayList();
								ArrayList cehckBookedTxn = new ArrayList();

								groupRecvTxnList.add(groupId); // 0
								groupRecvTxnList.add(rgtn); // 1
								groupRecvTxnList.add(commissionStructure); // 2
								groupRecvTxnList.add(commissionOn); // 3
								groupRecvTxnList.add(share); // 4
								groupRecvTxnList.add(shareType); // 5
								groupRecvTxnList.add(shareCurrencyCode); // 6
								groupRecvTxnList.add(parentAgencyShare); // 7
								groupRecvTxnList.add(calShareAmt); // 8
								groupRecvTxnList.add(calSuperShareAmt); // 9
								groupRecvTxnList.add("0.00000"); // 10
								groupRecvTxnList.add("0.00000"); // 11
								groupRecvTxnList.add("0.00000"); // 12
								groupRecvTxnList.add("0.00000"); // 13
								groupRecvTxnList.add(calRecvShareAmnt); // 14
								groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
								groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
								groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
								groupRecvTxnList.add(remitType); // 18
								groupRecvTxnList.add(calGroupShareAmnt); // 19
								groupRecvTxnList.add("0"); // 20
								groupRecvTxnList.add("0"); // 21
								groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 22

								try {
									cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure, remitType);
									Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName,
											logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}

								if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
									String alfaNowServiceChrgCommission = "0", alfaNowAddServiceChrgCommission = "0",
											alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
											commissionOnSendData = "", commissionOnRecvData = "",
											calServiceChrgRecvShareAmnt = "0", calServiceChrgRecvAmnt = "0",
											calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0",
											isSendCommissionCal = "", isRecvCommissionCal = "";
									String[] temp4 = (String[]) cehckBookedTxn.get(0);
									alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
									alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
									alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
									alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
									commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
									commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
									calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
									calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
									calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
									calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
									isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
									isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

									Logger.log(
											"Receive ServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
													+ alfaNowServiceChrgCommission
													+ "\n alfaNowAddServiceChrgCommission : "
													+ alfaNowAddServiceChrgCommission + "\n alfaNowFxGainCommission : "
													+ alfaNowFxGainCommission + "\n alfaNowCommissionInShare : "
													+ alfaNowCommissionInShare + "\n commissionOnSendData : "
													+ commissionOnSendData + "\n calServiceChrgRecvAmnt : "
													+ calServiceChrgRecvAmnt + "\n calServiceChrgRecvShareAmnt : "
													+ calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : "
													+ commissionOnRecvData + "\n calParentRecvAgntShareAmnt : "
													+ calParentRecvAgntShareAmnt,
											logFileName, logName, null, Logger.INFO);

									calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
											+ Double.parseDouble(calRecvShareAmnt)));

									calParentRecvAgntShareAmnt = String
											.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
													+ Double.parseDouble(calRecvParentAgntShareAmnt)));

									calServiceChrgRecvShareAmnt = String
											.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
													+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

									calParentRecvAgntSendShareAmnt = String
											.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
													+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

									if ("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission)
											&& (!isSendCommissionCal.equalsIgnoreCase("C"))) {
										alfaNowServiceChrgCommission = String
												.valueOf((Double.parseDouble(calGroupShareAmnt)));
									} else {
										alfaNowServiceChrgCommission = String
												.valueOf((Double.parseDouble(alfaNowServiceChrgCommission)
														- Double.parseDouble(calRecvShareAmnt)
														- Double.parseDouble(calRecvParentAgntShareAmnt)));
									}

									alfaNowCommissionInShare = String
											.valueOf((Double.parseDouble(alfaNowCommissionInShare)
													- Double.parseDouble(calRecvShareAmntInShareCurncy)));

									Logger.log(
											"Receive ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
													+ alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : "
													+ calServiceChrgRecvAmnt + "\n calParentRecvAgntShareAmnt : "
													+ calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : "
													+ calServiceChrgRecvShareAmnt,
											logFileName, logName, null, Logger.INFO);

									int updateTxnDtls = updateTxnData(groupRecvTxnList, calServiceChrgRecvAmnt,
											calServiceChrgRecvShareAmnt, calParentRecvAgntShareAmnt,
											calParentRecvAgntSendShareAmnt, alfaNowServiceChrgCommission,
											alfaNowCommissionInShare, "RECV", "SERVICECHARGE");
								} else {
									int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList, "RECV");
								}
							} else if ("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn)) {
								ArrayList groupRecvTxnList = new ArrayList();
								ArrayList cehckBookedTxn = new ArrayList();

								groupRecvTxnList.add(groupId); // 0
								groupRecvTxnList.add(rgtn); // 1
								groupRecvTxnList.add(commissionStructure); // 2
								groupRecvTxnList.add(commissionOn); // 3
								groupRecvTxnList.add(share); // 4
								groupRecvTxnList.add(shareType); // 5
								groupRecvTxnList.add(shareCurrencyCode); // 6
								groupRecvTxnList.add(parentAgencyShare); // 7
								groupRecvTxnList.add(calShareAmt); // 8
								groupRecvTxnList.add(calSuperShareAmt); // 9
								groupRecvTxnList.add("0.00000"); // 10
								groupRecvTxnList.add("0.00000"); // 11
								groupRecvTxnList.add("0.00000"); // 12
								groupRecvTxnList.add("0.00000"); // 13
								groupRecvTxnList.add(calRecvShareAmnt); // 14
								groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
								groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
								groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
								groupRecvTxnList.add(remitType); // 18
								groupRecvTxnList.add("0"); // 19
								groupRecvTxnList.add(calGroupShareAmnt); // 20
								groupRecvTxnList.add("0"); // 21
								groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 20

								try {
									cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure, remitType);
									Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName,
											logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}

								if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
									String alfaNowServiceChrgCommission = "0", alfaNowAddServiceChrgCommission = "0",
											alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
											commissionOnSendData = "", commissionOnRecvData = "",
											calServiceChrgRecvShareAmnt = "0", calServiceChrgRecvAmnt = "0",
											calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0",
											isSendCommissionCal = "", isRecvCommissionCal = "";
									String[] temp4 = (String[]) cehckBookedTxn.get(0);
									alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
									alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
									alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
									alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
									commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
									commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
									calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
									calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
									calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
									calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
									isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
									isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

									Logger.log(
											"Receive AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
													+ alfaNowServiceChrgCommission
													+ "\n alfaNowAddServiceChrgCommission : "
													+ alfaNowAddServiceChrgCommission + "\n alfaNowFxGainCommission : "
													+ alfaNowFxGainCommission + "\n alfaNowCommissionInShare : "
													+ alfaNowCommissionInShare + "\n commissionOnSendData : "
													+ commissionOnSendData + "\n calServiceChrgRecvAmnt : "
													+ calServiceChrgRecvAmnt + "\n calServiceChrgRecvShareAmnt : "
													+ calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : "
													+ commissionOnRecvData + "\n calParentRecvAgntShareAmnt : "
													+ calParentRecvAgntShareAmnt,
											logFileName, logName, null, Logger.INFO);

									calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
											+ Double.parseDouble(calRecvShareAmnt)));

									calParentRecvAgntShareAmnt = String
											.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
													+ Double.parseDouble(calRecvParentAgntShareAmnt)));

									calServiceChrgRecvShareAmnt = String
											.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
													+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

									calParentRecvAgntSendShareAmnt = String
											.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
													+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

									if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)
											&& (!isSendCommissionCal.equalsIgnoreCase("C"))) {
										alfaNowAddServiceChrgCommission = String
												.valueOf((Double.parseDouble(calGroupShareAmnt)));
									} else {
										alfaNowAddServiceChrgCommission = String
												.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission)
														- Double.parseDouble(calRecvShareAmnt)
														- Double.parseDouble(calRecvParentAgntShareAmnt)));
									}

									alfaNowCommissionInShare = String
											.valueOf((Double.parseDouble(alfaNowCommissionInShare)
													- Double.parseDouble(calRecvShareAmntInShareCurncy)));

									Logger.log(
											"Receive AdditionalServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
													+ alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : "
													+ calServiceChrgRecvAmnt + "\n calParentRecvAgntShareAmnt : "
													+ calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : "
													+ calServiceChrgRecvShareAmnt,
											logFileName, logName, null, Logger.INFO);

									int updateTxnDtls = updateTxnData(groupRecvTxnList, calServiceChrgRecvAmnt,
											calServiceChrgRecvShareAmnt, calParentRecvAgntShareAmnt,
											calParentRecvAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
											alfaNowCommissionInShare, "RECV", "ADDITIONALSERVICECHARGE");
								} else {
									int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList, "RECV");
								}
							} else if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
								ArrayList groupRecvTxnList = new ArrayList();
								ArrayList cehckBookedTxn = new ArrayList();

								groupRecvTxnList.add(groupId); // 0
								groupRecvTxnList.add(rgtn); // 1
								groupRecvTxnList.add(commissionStructure); // 2
								groupRecvTxnList.add(commissionOn); // 3
								groupRecvTxnList.add(share); // 4
								groupRecvTxnList.add(shareType); // 5
								groupRecvTxnList.add(shareCurrencyCode); // 6
								groupRecvTxnList.add(parentAgencyShare); // 7
								groupRecvTxnList.add(calShareAmt); // 8
								groupRecvTxnList.add(calSuperShareAmt); // 9
								groupRecvTxnList.add("0.00000"); // 10
								groupRecvTxnList.add("0.00000"); // 11
								groupRecvTxnList.add("0.00000"); // 12
								groupRecvTxnList.add("0.00000"); // 13
								groupRecvTxnList.add(calRecvShareAmnt); // 14
								groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
								groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
								groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
								groupRecvTxnList.add(remitType); // 18
								groupRecvTxnList.add("0"); // 19
								groupRecvTxnList.add("0"); // 20
								groupRecvTxnList.add(calGroupShareAmnt); // 21
								groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 20

								try {
									cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure, remitType);
									Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName,
											logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}

								if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
									String alfaNowServiceChrgCommission = "0", alfaNowAddServiceChrgCommission = "0",
											alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
											commissionOnSendData = "", commissionOnRecvData = "",
											calServiceChrgRecvShareAmnt = "0", calServiceChrgRecvAmnt = "0",
											calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0",
											isSendCommissionCal = "", isRecvCommissionCal = "";
									String[] temp4 = (String[]) cehckBookedTxn.get(0);
									alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
									alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
									alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
									alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
									commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
									commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
									calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
									calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
									calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
									calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
									isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
									isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

									Logger.log("Receive FxGain existing RGTN data \n alfaNowServiceChrgCommission :  "
											+ alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : "
											+ alfaNowAddServiceChrgCommission + "\n alfaNowFxGainCommission : "
											+ alfaNowFxGainCommission + "\n alfaNowCommissionInShare : "
											+ alfaNowCommissionInShare + "\n commissionOnSendData : "
											+ commissionOnSendData + "\n calServiceChrgRecvAmnt : "
											+ calServiceChrgRecvAmnt + "\n calServiceChrgRecvShareAmnt : "
											+ calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : "
											+ commissionOnRecvData + "\n calParentRecvAgntShareAmnt : "
											+ calParentRecvAgntShareAmnt + "\n isSendCommissionCal : "
											+ isSendCommissionCal + "\n isRecvCommissionCal : " + isRecvCommissionCal,
											logFileName, logName, null, Logger.INFO);

									calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
											+ Double.parseDouble(calRecvShareAmnt)));

									calParentRecvAgntShareAmnt = String
											.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
													+ Double.parseDouble(calRecvParentAgntShareAmnt)));

									calServiceChrgRecvShareAmnt = String
											.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
													+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

									calParentRecvAgntSendShareAmnt = String
											.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
													+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

									if ("0.00000".equalsIgnoreCase(alfaNowFxGainCommission)) {
										alfaNowFxGainCommission = String
												.valueOf((Double.parseDouble(calGroupShareAmnt)));
									} else {
										alfaNowFxGainCommission = String
												.valueOf((Double.parseDouble(alfaNowFxGainCommission)
														- Double.parseDouble(calRecvShareAmnt)
														- Double.parseDouble(calRecvParentAgntShareAmnt)));
									}

									Logger.log(
											"Receive FxGain existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
													+ alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : "
													+ calServiceChrgRecvAmnt + "\n calParentRecvAgntShareAmnt : "
													+ calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : "
													+ calServiceChrgRecvShareAmnt,
											logFileName, logName, null, Logger.INFO);

									int updateTxnDtls = updateTxnData(groupRecvTxnList, calServiceChrgRecvAmnt,
											calServiceChrgRecvShareAmnt, calParentRecvAgntShareAmnt,
											calParentRecvAgntSendShareAmnt, alfaNowFxGainCommission,
											alfaNowCommissionInShare, "RECV", "FXGAIN");
								} else {
									int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList, "RECV");
								}
							} else if ("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn)) {
								ArrayList groupRecvTxnList = new ArrayList();
								ArrayList cehckBookedTxn = new ArrayList();
								Logger.log("\n RECV4254 RECV-BOTH Section commissionOn :  " + commissionOn, logFileName, logName, null, Logger.INFO);
								groupRecvTxnList.add(groupId); // 0
								groupRecvTxnList.add(rgtn); // 1
								groupRecvTxnList.add(commissionStructure); // 2
								groupRecvTxnList.add(commissionOn); // 3
								groupRecvTxnList.add(share); // 4
								groupRecvTxnList.add(shareType); // 5
								groupRecvTxnList.add(shareCurrencyCode); // 6
								groupRecvTxnList.add(parentAgencyShare); // 7
								groupRecvTxnList.add(calShareAmt); // 8
								groupRecvTxnList.add(calSuperShareAmt); // 9
								groupRecvTxnList.add("0.00000"); // 10
								groupRecvTxnList.add("0.00000"); // 11
								groupRecvTxnList.add("0.00000"); // 12
								groupRecvTxnList.add("0.00000"); // 13
								groupRecvTxnList.add(calRecvShareAmnt); // 14
								groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
								groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
								groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
								groupRecvTxnList.add(remitType); // 18
								groupRecvTxnList.add("0"); // 19
								groupRecvTxnList.add(calGroupShareAmnt); // 20
								groupRecvTxnList.add("0"); // 21
								groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 20

								try {
									cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure, remitType);
									Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}

								if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
									String alfaNowServiceChrgCommission = "0", alfaNowAddServiceChrgCommission = "0",
											alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
											commissionOnSendData = "", commissionOnRecvData = "",
											calServiceChrgRecvShareAmnt = "0", calServiceChrgRecvAmnt = "0",
											calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0",
											isSendCommissionCal = "", isRecvCommissionCal = "";
									String[] temp4 = (String[]) cehckBookedTxn.get(0);
									alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
									alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
									alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
									alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
									commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
									commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
									calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
									calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
									calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
									calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
									isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
									isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

									Logger.log( "Receive AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
													+ alfaNowServiceChrgCommission
													+ "\n alfaNowAddServiceChrgCommission : "
													+ alfaNowAddServiceChrgCommission + "\n alfaNowFxGainCommission : "
													+ alfaNowFxGainCommission + "\n alfaNowCommissionInShare : "
													+ alfaNowCommissionInShare + "\n commissionOnSendData : "
													+ commissionOnSendData + "\n calServiceChrgRecvAmnt : "
													+ calServiceChrgRecvAmnt + "\n calServiceChrgRecvShareAmnt : "
													+ calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : "
													+ commissionOnRecvData + "\n calParentRecvAgntShareAmnt : "
													+ calParentRecvAgntShareAmnt,
											logFileName, logName, null, Logger.INFO);

									calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
											+ Double.parseDouble(calRecvShareAmnt)));

									calParentRecvAgntShareAmnt = String
											.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
													+ Double.parseDouble(calRecvParentAgntShareAmnt)));

									calServiceChrgRecvShareAmnt = String
											.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
													+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

									calParentRecvAgntSendShareAmnt = String
											.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
													+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

									if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)
											&& (!isSendCommissionCal.equalsIgnoreCase("C"))) {
										alfaNowAddServiceChrgCommission = String
												.valueOf((Double.parseDouble(calGroupShareAmnt)));
									} else {
										alfaNowAddServiceChrgCommission = String
												.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission)
														- Double.parseDouble(calRecvShareAmnt)
														- Double.parseDouble(calRecvParentAgntShareAmnt)));
									}

									alfaNowCommissionInShare = String
											.valueOf((Double.parseDouble(alfaNowCommissionInShare)
													- Double.parseDouble(calRecvShareAmntInShareCurncy)));

									Logger.log(
											"Receive PRINCIPALAMOUNT RECV-BOTH existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
													+ alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : "
													+ calServiceChrgRecvAmnt + "\n calParentRecvAgntShareAmnt : "
													+ calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : "
													+ calServiceChrgRecvShareAmnt,
											logFileName, logName, null, Logger.INFO);

									int updateTxnDtls = updateTxnData(groupRecvTxnList, calServiceChrgRecvAmnt,
											calServiceChrgRecvShareAmnt, calParentRecvAgntShareAmnt,
											calParentRecvAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
											alfaNowCommissionInShare, "RECV", "PRINCIPALAMOUNT");
								} else {
									int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList, "RECV");
								}
							}
						}
					} else {
						// For Specific AGENCYID and All CountryCurrency
						ArrayList getAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

						try {
							getAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableData(
									groupId, transactionsData, (String) commissionTypeData.get(i), "SpecificAgency");
							Logger.log(
									"getAgentCommissionDefinationForSpecificAgencyRes :  "
											+ getAgentCommissionDefinationForSpecificAgencyRes.size(),
									logFileName, logName, null, Logger.INFO);
						} catch (Throwable t) {
							Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName,
									logName, t, Logger.CRITICAL);
						}

						if (getAgentCommissionDefinationForSpecificAgencyRes != null
								&& getAgentCommissionDefinationForSpecificAgencyRes.size() > 0) {
							for (int k = 0; k < getAgentCommissionDefinationForSpecificAgencyRes.size(); k++) {
								String[] temp11 = (String[]) getAgentCommissionDefinationForSpecificAgencyRes.get(k);
								commissionStructure = (temp11[0] == null) ? "" : temp11[0];
								commissionOn = (temp11[1] == null) ? "" : temp11[1];
								share = (temp11[2] == null) ? "" : temp11[2];
								shareType = (temp11[3] == null) ? "" : temp11[3];
								shareCurrencyCode = (temp11[4] == null) ? "" : temp11[4];
								parentAgencyShare = (temp11[5] == null) ? "" : temp11[5];

								try {
									getRecvCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV");
									Logger.log("getRecvShareCurrencyResult :  " + getRecvCurrencyResult.size(),
											logFileName, logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}

								try {
									if ("".equalsIgnoreCase(shareCurrencyCode)) {
										shareCurrencyCode = sendCurrencyCode;
									}

									getShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode, "RECV");
									Logger.log("getRecvShareCurrencyResult :  " + getRecvCurrencyResult.size(),
											logFileName, logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}

								if (getShareCurrencyResult != null && getShareCurrencyResult.size() > 0) {
									String[] temp2 = (String[]) getShareCurrencyResult.get(0);
									usdShareCurrencyRate = (temp2[0] == null) ? "" : temp2[0];
								}

								try {
									if (getRecvCurrencyResult != null && getRecvCurrencyResult.size() > 0) {
										String[] temp3 = (String[]) getRecvCurrencyResult.get(0);
										usdCurrencyRate = (temp3[0] == null) ? "" : temp3[0];

										Logger.log(
												"Receive AdditionalServiceCharge Currency Rate :  \n Share Currency Rate : "
														+ usdShareCurrencyRate + "\n Send Currency Rate : "
														+ usdCurrencyRate,
												logFileName, logName, null, Logger.INFO);

										if ("FXGAIN".equalsIgnoreCase((String) commissionTypeData.get(i))) {
											double sendAmountInUsd = Double.parseDouble(enteredAmount)
													* Double.parseDouble(usdCurrencyRate);
											String wtdAvgRate = "";

											ArrayList getWtdAvgRateResult = new ArrayList();
											try {
												getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,
														recvCurrencyCode);
												Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(),
														logFileName, logName, null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t,
														Logger.CRITICAL);
											}

											if (getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0) {
												String[] temp22 = (String[]) getWtdAvgRateResult.get(0);
												wtdAvgRate = (temp22[0] == null) ? "" : temp22[0];
											}

											double alfaNowPayingInUsd = Double.parseDouble(recvAmount)
													/ Double.parseDouble(wtdAvgRate);
											fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
											amountToChargedOn = String.valueOf(fxGainCharges);

											Logger.log(
													"Recv Section : sendAmountInUsd Charges :  " + sendAmountInUsd
															+ "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd
															+ "\n wtdAvgRate : " + wtdAvgRate,
													logFileName, logName, null, Logger.INFO);
											Logger.log(
													"Recv Section : FxGain Charges :  " + fxGainCharges
															+ "\n amountToChargedOn : " + amountToChargedOn,
													logFileName, logName, null, Logger.INFO);

											// Calculated Service Chrg in Equ USD
											calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));

											calSuperShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
										}
										else {
											// Calculated Service Chrg in Equ USD
											calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
													* Double.parseDouble(usdCurrencyRate)));

											calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
													* Double.parseDouble(usdCurrencyRate)));
										}

										Logger.log(
												"Receive AdditionalServiceCharge Amount : AdditionalServiceCharge Amount :  "
														+ amountToChargedOn
														+ "\n AdditionalServiceCharge charge in USD : " + calShareAmt
														+ "\n calSuperShareAmt : " + calSuperShareAmt
														+ "\n recvCurrencyCode ; " + recvCurrencyCode,
												logFileName, logName, null, Logger.INFO);

										if ("RECV".equalsIgnoreCase(remitType)) {
											if ("F".equalsIgnoreCase(shareType)) {
												if ("USD".equalsIgnoreCase(shareCurrencyCode)) {
													calRecvShareAmnt = String.valueOf(Double.parseDouble(share));

													calRecvParentAgntShareAmnt = String
															.valueOf(Double.parseDouble(parentAgencyShare));
												} else {
													ArrayList getShareCurrAvgRateResult = new ArrayList();
													try {
														getShareCurrAvgRateResult = getWtdAvgRate(groupId,
																processingPartner, recvCurrencyCode);
														Logger.log(
																"getWtdAvgRate :  " + getShareCurrAvgRateResult.size(),
																logFileName, logName, null, Logger.INFO);
													} catch (Throwable t) {
														Logger.log("Error in getShareCurrAvgRateResult ", logFileName,
																logName, t, Logger.CRITICAL);
													}

													if (getShareCurrAvgRateResult != null
															&& getShareCurrAvgRateResult.size() > 0) {
														String[] temp23 = (String[]) getShareCurrAvgRateResult.get(0);
														usdAgentShareCurrencyRate = (temp23[0] == null) ? ""
																: temp23[0];
													}

													//calRecvShareAmnt = String.valueOf(Double.parseDouble(share)
													//		/ Double.parseDouble(usdAgentShareCurrencyRate));
													
													BigDecimal shareValue = new BigDecimal(share);
													BigDecimal usdAgentShareRate = new BigDecimal(usdAgentShareCurrencyRate); 
													BigDecimal calRecvShareAmntD = shareValue.divide(usdAgentShareRate, 4, 4);
													calRecvShareAmnt = "" + calRecvShareAmntD;
													Logger.log("\n 4139 shareValue : " + shareValue + "\n usdAgentShareRate : " + usdAgentShareRate + "\n calRecvShareAmntD: " + calRecvShareAmntD, logFileName, logName, null, Logger.INFO);


													calRecvParentAgntShareAmnt = String
															.valueOf(Double.parseDouble(parentAgencyShare)
																	/ Double.parseDouble(usdAgentShareCurrencyRate));

													Logger.log(
															"3506 usdAgentShareCurrencyRate : "
																	+ usdAgentShareCurrencyRate + "\n share : " + share,
															logFileName, logName, null, Logger.INFO);
												}

												if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
													calRecvShareAmntInShareCurncy = String
															.valueOf((Double.parseDouble(share)));

													calRecParntAgtShrAmtInShareCur = String
															.valueOf(Double.parseDouble(parentAgencyShare));
												}

												Logger.log(
														"3515 Receive AdditionalServiceCharge Flat Calculation : \n calRecvShareAmnt : "
																+ calRecvShareAmnt
																+ "\n calRecvShareAmntInShareCurncy : "
																+ calRecvShareAmntInShareCurncy
																+ "\n calRecvParentAgntShareAmnt : "
																+ calRecvParentAgntShareAmnt
																+ "\n calRecParntAgtShrAmtInShareCur : "
																+ calRecParntAgtShrAmtInShareCur + "\n share value : "
																+ share + "\n parent agency share value : "
																+ parentAgencyShare,
														logFileName, logName, null, Logger.INFO);

											} else if ("P".equalsIgnoreCase(shareType)) {
												calRecvShareAmnt = String.valueOf(
														(Double.parseDouble(calShareAmt) * Double.parseDouble(share))
																/ 100);

												if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
													calRecvShareAmntInShareCurncy = String
															.valueOf((Double.parseDouble(amountToChargedOn)
																	* Double.parseDouble(share)) / 100);

													calRecParntAgtShrAmtInShareCur = String
															.valueOf((Double.parseDouble(amountToChargedOn)
																	* Double.parseDouble(parentAgencyShare)) / 100);
												}

												calRecvParentAgntShareAmnt = String
														.valueOf((Double.parseDouble(calShareAmt)
																* Double.parseDouble(parentAgencyShare)) / 100);

												Logger.log(
														"Receive AdditionalServiceCharge Percentage Calculation : \n calRecvShareAmnt : "
																+ calRecvShareAmnt
																+ "\n calRecvShareAmntInShareCurncy : "
																+ calRecvShareAmntInShareCurncy
																+ "\n calRecvParentAgntShareAmnt : "
																+ calRecvParentAgntShareAmnt
																+ "\n calRecParntAgtShrAmtInShareCur : "
																+ calRecParntAgtShrAmtInShareCur + "\n share value : "
																+ share + "\n parent agency share value : "
																+ parentAgencyShare,
														logFileName, logName, null, Logger.INFO);
											}
											calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt)
													- Double.parseDouble(calRecvShareAmnt)
													- Double.parseDouble(calRecvParentAgntShareAmnt));
											calGroupShareAmntInShareCurncy = String
													.valueOf(Double.parseDouble(calShareAmt)
															- Double.parseDouble(calRecvShareAmntInShareCurncy));

											Logger.log(
													"Alfanow Receive Commission for AdditionalServiceCharge : \n calGroupShareAmnt : "
															+ calGroupShareAmnt + "\n calShareAmt : " + calShareAmt
															+ "\n  calRecvShareAmnt :  " + calRecvShareAmnt
															+ "\n  calRecvParentAgntShareAmnt :  "
															+ calRecvParentAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);
										}
									}
								} catch (Throwable t) {
									Logger.log("3563 Error in getShareCurrencyResult ", logFileName, logName, t,
											Logger.CRITICAL);
								}

								if ("SERVICECHARGE".equalsIgnoreCase(commissionOn)) {
									ArrayList groupRecvTxnList = new ArrayList();
									ArrayList cehckBookedTxn = new ArrayList();

									groupRecvTxnList.add(groupId); // 0
									groupRecvTxnList.add(rgtn); // 1
									groupRecvTxnList.add(commissionStructure); // 2
									groupRecvTxnList.add(commissionOn); // 3
									groupRecvTxnList.add(share); // 4
									groupRecvTxnList.add(shareType); // 5
									groupRecvTxnList.add(shareCurrencyCode); // 6
									groupRecvTxnList.add(parentAgencyShare); // 7
									groupRecvTxnList.add(calShareAmt); // 8
									groupRecvTxnList.add(calSuperShareAmt); // 9
									groupRecvTxnList.add("0.00000"); // 10
									groupRecvTxnList.add("0.00000"); // 11
									groupRecvTxnList.add("0.00000"); // 12
									groupRecvTxnList.add("0.00000"); // 13
									groupRecvTxnList.add(calRecvShareAmnt); // 14
									groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
									groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
									groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
									groupRecvTxnList.add(remitType); // 18
									groupRecvTxnList.add(calGroupShareAmnt); // 19
									groupRecvTxnList.add("0"); // 20
									groupRecvTxnList.add("0"); // 21
									groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 22

									try {
										cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure,
												remitType);
										Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName,
												logName, null, Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}

									if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
										String alfaNowServiceChrgCommission = "0",
												alfaNowAddServiceChrgCommission = "0", alfaNowFxGainCommission = "0",
												alfaNowCommissionInShare = "0", commissionOnSendData = "",
												commissionOnRecvData = "", calServiceChrgRecvShareAmnt = "0",
												calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0",
												calParentRecvAgntSendShareAmnt = "0", isSendCommissionCal = "",
												isRecvCommissionCal = "";
										String[] temp4 = (String[]) cehckBookedTxn.get(0);
										alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
										alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
										alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
										alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
										commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
										commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
										calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
										calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
										calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
										calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
										isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
										isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

										Logger.log(
												"Receive ServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
														+ alfaNowServiceChrgCommission
														+ "\n alfaNowAddServiceChrgCommission : "
														+ alfaNowAddServiceChrgCommission
														+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
														+ "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare
														+ "\n commissionOnSendData : " + commissionOnSendData
														+ "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt
														+ "\n calServiceChrgRecvShareAmnt : "
														+ calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : "
														+ commissionOnRecvData + "\n calParentRecvAgntShareAmnt : "
														+ calParentRecvAgntShareAmnt,
												logFileName, logName, null, Logger.INFO);

										calServiceChrgRecvAmnt = String
												.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
														+ Double.parseDouble(calRecvShareAmnt)));

										calParentRecvAgntShareAmnt = String
												.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
														+ Double.parseDouble(calRecvParentAgntShareAmnt)));

										calServiceChrgRecvShareAmnt = String
												.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
														+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

										calParentRecvAgntSendShareAmnt = String
												.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
														+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

										if ("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission)
												&& (!isSendCommissionCal.equalsIgnoreCase("C"))) {
											alfaNowServiceChrgCommission = String
													.valueOf((Double.parseDouble(calGroupShareAmnt)));
										} else {
											alfaNowServiceChrgCommission = String
													.valueOf((Double.parseDouble(alfaNowServiceChrgCommission)
															- Double.parseDouble(calRecvShareAmnt)
															- Double.parseDouble(calRecvParentAgntShareAmnt)));
										}

										alfaNowCommissionInShare = String
												.valueOf((Double.parseDouble(alfaNowCommissionInShare)
														- Double.parseDouble(calRecvShareAmntInShareCurncy)));

										Logger.log(
												"Receive ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
														+ alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : "
														+ calServiceChrgRecvAmnt + "\n calParentRecvAgntShareAmnt : "
														+ calParentRecvAgntShareAmnt
														+ "\n calServiceChrgRecvShareAmnt : "
														+ calServiceChrgRecvShareAmnt,
												logFileName, logName, null, Logger.INFO);

										int updateTxnDtls = updateTxnData(groupRecvTxnList, calServiceChrgRecvAmnt,
												calServiceChrgRecvShareAmnt, calParentRecvAgntShareAmnt,
												calParentRecvAgntSendShareAmnt, alfaNowServiceChrgCommission,
												alfaNowCommissionInShare, "RECV", "SERVICECHARGE");
									} else {
										int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList, "RECV");
									}
								} else if ("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn)) {
									ArrayList groupRecvTxnList = new ArrayList();
									ArrayList cehckBookedTxn = new ArrayList();

									groupRecvTxnList.add(groupId); // 0
									groupRecvTxnList.add(rgtn); // 1
									groupRecvTxnList.add(commissionStructure); // 2
									groupRecvTxnList.add(commissionOn); // 3
									groupRecvTxnList.add(share); // 4
									groupRecvTxnList.add(shareType); // 5
									groupRecvTxnList.add(shareCurrencyCode); // 6
									groupRecvTxnList.add(parentAgencyShare); // 7
									groupRecvTxnList.add(calShareAmt); // 8
									groupRecvTxnList.add(calSuperShareAmt); // 9
									groupRecvTxnList.add("0.00000"); // 10
									groupRecvTxnList.add("0.00000"); // 11
									groupRecvTxnList.add("0.00000"); // 12
									groupRecvTxnList.add("0.00000"); // 13
									groupRecvTxnList.add(calRecvShareAmnt); // 14
									groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
									groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
									groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
									groupRecvTxnList.add(remitType); // 18
									groupRecvTxnList.add("0"); // 19
									groupRecvTxnList.add(calGroupShareAmnt); // 20
									groupRecvTxnList.add("0"); // 21
									groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 20

									try {
										cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure,
												remitType);
										Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName,
												logName, null, Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}

									if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
										String alfaNowServiceChrgCommission = "0",
												alfaNowAddServiceChrgCommission = "0", alfaNowFxGainCommission = "0",
												alfaNowCommissionInShare = "0", commissionOnSendData = "",
												commissionOnRecvData = "", calServiceChrgRecvShareAmnt = "0",
												calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0",
												calParentRecvAgntSendShareAmnt = "0", isSendCommissionCal = "",
												isRecvCommissionCal = "";
										String[] temp4 = (String[]) cehckBookedTxn.get(0);
										alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
										alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
										alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
										alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
										commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
										commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
										calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
										calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
										calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
										calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
										isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
										isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

										Logger.log(
												"Receive AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
														+ alfaNowServiceChrgCommission
														+ "\n alfaNowAddServiceChrgCommission : "
														+ alfaNowAddServiceChrgCommission
														+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
														+ "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare
														+ "\n commissionOnSendData : " + commissionOnSendData
														+ "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt
														+ "\n calServiceChrgRecvShareAmnt : "
														+ calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : "
														+ commissionOnRecvData + "\n calParentRecvAgntShareAmnt : "
														+ calParentRecvAgntShareAmnt,
												logFileName, logName, null, Logger.INFO);

										calServiceChrgRecvAmnt = String
												.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
														+ Double.parseDouble(calRecvShareAmnt)));

										calParentRecvAgntShareAmnt = String
												.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
														+ Double.parseDouble(calRecvParentAgntShareAmnt)));

										calServiceChrgRecvShareAmnt = String
												.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
														+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

										calParentRecvAgntSendShareAmnt = String
												.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
														+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

										if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)
												&& (!isSendCommissionCal.equalsIgnoreCase("C"))) {
											alfaNowAddServiceChrgCommission = String
													.valueOf((Double.parseDouble(calGroupShareAmnt)));
										} else {
											alfaNowAddServiceChrgCommission = String
													.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission)
															- Double.parseDouble(calRecvShareAmnt)
															- Double.parseDouble(calRecvParentAgntShareAmnt)));
										}

										alfaNowCommissionInShare = String
												.valueOf((Double.parseDouble(alfaNowCommissionInShare)
														- Double.parseDouble(calRecvShareAmntInShareCurncy)));

										Logger.log(
												"Receive AdditionalServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
														+ alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : "
														+ calServiceChrgRecvAmnt + "\n calParentRecvAgntShareAmnt : "
														+ calParentRecvAgntShareAmnt
														+ "\n calServiceChrgRecvShareAmnt : "
														+ calServiceChrgRecvShareAmnt,
												logFileName, logName, null, Logger.INFO);

										int updateTxnDtls = updateTxnData(groupRecvTxnList, calServiceChrgRecvAmnt,
												calServiceChrgRecvShareAmnt, calParentRecvAgntShareAmnt,
												calParentRecvAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
												alfaNowCommissionInShare, "RECV", "ADDITIONALSERVICECHARGE");
									} else {
										int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList, "RECV");
									}
								} else if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
									ArrayList groupRecvTxnList = new ArrayList();
									ArrayList cehckBookedTxn = new ArrayList();

									groupRecvTxnList.add(groupId); // 0
									groupRecvTxnList.add(rgtn); // 1
									groupRecvTxnList.add(commissionStructure); // 2
									groupRecvTxnList.add(commissionOn); // 3
									groupRecvTxnList.add(share); // 4
									groupRecvTxnList.add(shareType); // 5
									groupRecvTxnList.add(shareCurrencyCode); // 6
									groupRecvTxnList.add(parentAgencyShare); // 7
									groupRecvTxnList.add(calShareAmt); // 8
									groupRecvTxnList.add(calSuperShareAmt); // 9
									groupRecvTxnList.add("0.00000"); // 10
									groupRecvTxnList.add("0.00000"); // 11
									groupRecvTxnList.add("0.00000"); // 12
									groupRecvTxnList.add("0.00000"); // 13
									groupRecvTxnList.add(calRecvShareAmnt); // 14
									groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
									groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
									groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
									groupRecvTxnList.add(remitType); // 18
									groupRecvTxnList.add("0"); // 19
									groupRecvTxnList.add("0"); // 20
									groupRecvTxnList.add(calGroupShareAmnt); // 21
									groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 20

									try {
										cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure,
												remitType);
										Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName,
												logName, null, Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}

									if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
										String alfaNowServiceChrgCommission = "0",
												alfaNowAddServiceChrgCommission = "0", alfaNowFxGainCommission = "0",
												alfaNowCommissionInShare = "0", commissionOnSendData = "",
												commissionOnRecvData = "", calServiceChrgRecvShareAmnt = "0",
												calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0",
												calParentRecvAgntSendShareAmnt = "0", isSendCommissionCal = "",
												isRecvCommissionCal = "";
										String[] temp4 = (String[]) cehckBookedTxn.get(0);
										alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
										alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
										alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
										alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
										commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
										commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
										calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
										calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
										calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
										calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
										isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
										isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

										Logger.log(
												"Receive FxGain existing RGTN data \n alfaNowServiceChrgCommission :  "
														+ alfaNowServiceChrgCommission
														+ "\n alfaNowAddServiceChrgCommission : "
														+ alfaNowAddServiceChrgCommission
														+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
														+ "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare
														+ "\n commissionOnSendData : " + commissionOnSendData
														+ "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt
														+ "\n calServiceChrgRecvShareAmnt : "
														+ calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : "
														+ commissionOnRecvData + "\n calParentRecvAgntShareAmnt : "
														+ calParentRecvAgntShareAmnt + "\n isSendCommissionCal : "
														+ isSendCommissionCal + "\n isRecvCommissionCal : "
														+ isRecvCommissionCal,
												logFileName, logName, null, Logger.INFO);

										calServiceChrgRecvAmnt = String
												.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
														+ Double.parseDouble(calRecvShareAmnt)));

										calParentRecvAgntShareAmnt = String
												.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
														+ Double.parseDouble(calRecvParentAgntShareAmnt)));

										calServiceChrgRecvShareAmnt = String
												.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
														+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

										calParentRecvAgntSendShareAmnt = String
												.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
														+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

										if ("0.00000".equalsIgnoreCase(alfaNowFxGainCommission)) {
											alfaNowFxGainCommission = String
													.valueOf((Double.parseDouble(calGroupShareAmnt)));
										} else {
											alfaNowFxGainCommission = String
													.valueOf((Double.parseDouble(alfaNowFxGainCommission)
															- Double.parseDouble(calRecvShareAmnt)
															- Double.parseDouble(calRecvParentAgntShareAmnt)));
										}

										Logger.log(
												"Receive FxGain existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
														+ alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : "
														+ calServiceChrgRecvAmnt + "\n calParentRecvAgntShareAmnt : "
														+ calParentRecvAgntShareAmnt
														+ "\n calServiceChrgRecvShareAmnt : "
														+ calServiceChrgRecvShareAmnt,
												logFileName, logName, null, Logger.INFO);

										int updateTxnDtls = updateTxnData(groupRecvTxnList, calServiceChrgRecvAmnt,
												calServiceChrgRecvShareAmnt, calParentRecvAgntShareAmnt,
												calParentRecvAgntSendShareAmnt, alfaNowFxGainCommission,
												alfaNowCommissionInShare, "RECV", "FXGAIN");
									} else {
										int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList, "RECV");
									}
								}
								 else if ("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn)) {
										ArrayList groupRecvTxnList = new ArrayList();
										ArrayList cehckBookedTxn = new ArrayList();

										groupRecvTxnList.add(groupId); // 0
										groupRecvTxnList.add(rgtn); // 1
										groupRecvTxnList.add(commissionStructure); // 2
										groupRecvTxnList.add(commissionOn); // 3
										groupRecvTxnList.add(share); // 4
										groupRecvTxnList.add(shareType); // 5
										groupRecvTxnList.add(shareCurrencyCode); // 6
										groupRecvTxnList.add(parentAgencyShare); // 7
										groupRecvTxnList.add(calShareAmt); // 8
										groupRecvTxnList.add(calSuperShareAmt); // 9
										groupRecvTxnList.add("0.00000"); // 10
										groupRecvTxnList.add("0.00000"); // 11
										groupRecvTxnList.add("0.00000"); // 12
										groupRecvTxnList.add("0.00000"); // 13
										groupRecvTxnList.add(calRecvShareAmnt); // 14
										groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
										groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
										groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
										groupRecvTxnList.add(remitType); // 18
										groupRecvTxnList.add("0"); // 19
										groupRecvTxnList.add(calGroupShareAmnt); // 20
										groupRecvTxnList.add("0"); // 21
										groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 20

										try {
											cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure,
													remitType);
											Logger.log(" RECV-SpecificAgency getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName,
													logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
										}

										if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
											String alfaNowServiceChrgCommission = "0",
													alfaNowAddServiceChrgCommission = "0", alfaNowFxGainCommission = "0",
													alfaNowCommissionInShare = "0", commissionOnSendData = "",
													commissionOnRecvData = "", calServiceChrgRecvShareAmnt = "0",
													calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0",
													calParentRecvAgntSendShareAmnt = "0", isSendCommissionCal = "",
													isRecvCommissionCal = "";
											String[] temp4 = (String[]) cehckBookedTxn.get(0);
											alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
											alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
											alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
											alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
											commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
											commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
											calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
											calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
											calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
											calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
											isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
											isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

											Logger.log(
													"Receive PRINCIPALAMOUNT RECV-SpecificAgency existing RGTN data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n alfaNowAddServiceChrgCommission : "
															+ alfaNowAddServiceChrgCommission
															+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
															+ "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare
															+ "\n commissionOnSendData : " + commissionOnSendData
															+ "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt
															+ "\n calServiceChrgRecvShareAmnt : "
															+ calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : "
															+ commissionOnRecvData + "\n calParentRecvAgntShareAmnt : "
															+ calParentRecvAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											calServiceChrgRecvAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
															+ Double.parseDouble(calRecvShareAmnt)));

											calParentRecvAgntShareAmnt = String
													.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
															+ Double.parseDouble(calRecvParentAgntShareAmnt)));

											calServiceChrgRecvShareAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
															+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

											calParentRecvAgntSendShareAmnt = String
													.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
															+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

											if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)
													&& (!isSendCommissionCal.equalsIgnoreCase("C"))) {
												alfaNowAddServiceChrgCommission = String
														.valueOf((Double.parseDouble(calGroupShareAmnt)));
											} else {
												alfaNowAddServiceChrgCommission = String
														.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission)
																- Double.parseDouble(calRecvShareAmnt)
																- Double.parseDouble(calRecvParentAgntShareAmnt)));
											}

											alfaNowCommissionInShare = String
													.valueOf((Double.parseDouble(alfaNowCommissionInShare)
															- Double.parseDouble(calRecvShareAmntInShareCurncy)));

											Logger.log(
													"Receive PRINCIPALAMOUNT RECV-SpecificAgency existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : "
															+ calServiceChrgRecvAmnt + "\n calParentRecvAgntShareAmnt : "
															+ calParentRecvAgntShareAmnt
															+ "\n calServiceChrgRecvShareAmnt : "
															+ calServiceChrgRecvShareAmnt,
													logFileName, logName, null, Logger.INFO);

											int updateTxnDtls = updateTxnData(groupRecvTxnList, calServiceChrgRecvAmnt,
													calServiceChrgRecvShareAmnt, calParentRecvAgntShareAmnt,
													calParentRecvAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
													alfaNowCommissionInShare, "RECV", "PRINCIPALAMOUNT");
										} else {
											int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList, "RECV");
										}
									}
							}
						} else {
							// For All AGENCYID and Specific CountryCurrency
							ArrayList getAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

							try {
								getAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableData(
										groupId, transactionsData, (String) commissionTypeData.get(i),
										"SpecificCountryCurrency");
								Logger.log(
										"getAgentCommissionDefinationForSpecificCntCurrRes :  "
												+ getAgentCommissionDefinationForSpecificCntCurrRes.size(),
										logFileName, logName, null, Logger.INFO);
							} catch (Throwable t) {
								Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName,
										logName, t, Logger.CRITICAL);
							}

							if (getAgentCommissionDefinationForSpecificCntCurrRes != null
									&& getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0) {
								for (int l = 0; l < getAgentCommissionDefinationForSpecificCntCurrRes.size(); l++) {
									String[] temp12 = (String[]) getAgentCommissionDefinationForSpecificCntCurrRes
											.get(l);
									commissionStructure = (temp12[0] == null) ? "" : temp12[0];
									commissionOn = (temp12[1] == null) ? "" : temp12[1];
									share = (temp12[2] == null) ? "" : temp12[2];
									shareType = (temp12[3] == null) ? "" : temp12[3];
									shareCurrencyCode = (temp12[4] == null) ? "" : temp12[4];
									parentAgencyShare = (temp12[5] == null) ? "" : temp12[5];

									try {
										getRecvCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV");
										Logger.log("getRecvShareCurrencyResult :  " + getRecvCurrencyResult.size(),
												logFileName, logName, null, Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}

									try {
										if ("".equalsIgnoreCase(shareCurrencyCode)) {
											shareCurrencyCode = sendCurrencyCode;
										}

										getShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode,
												"RECV");
										Logger.log("getRecvShareCurrencyResult :  " + getRecvCurrencyResult.size(),
												logFileName, logName, null, Logger.INFO);
									} catch (Throwable t) {
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}

									if (getShareCurrencyResult != null && getShareCurrencyResult.size() > 0) {
										String[] temp2 = (String[]) getShareCurrencyResult.get(0);
										usdShareCurrencyRate = (temp2[0] == null) ? "" : temp2[0];
									}

									try {
										if (getRecvCurrencyResult != null && getRecvCurrencyResult.size() > 0) {
											String[] temp3 = (String[]) getRecvCurrencyResult.get(0);
											usdCurrencyRate = (temp3[0] == null) ? "" : temp3[0];

											Logger.log(
													"Receive AdditionalServiceCharge Currency Rate :  \n Share Currency Rate : "
															+ usdShareCurrencyRate + "\n Send Currency Rate : "
															+ usdCurrencyRate,
													logFileName, logName, null, Logger.INFO);

											if ("FXGAIN".equalsIgnoreCase((String) commissionTypeData.get(i))) {
												double sendAmountInUsd = Double.parseDouble(enteredAmount)
														* Double.parseDouble(usdCurrencyRate);
												String wtdAvgRate = "";

												ArrayList getWtdAvgRateResult = new ArrayList();
												try {
													getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,
															recvCurrencyCode);
													Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(),
															logFileName, logName, null, Logger.INFO);
												} catch (Throwable t) {
													Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t,
															Logger.CRITICAL);
												}

												if (getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0) {
													String[] temp22 = (String[]) getWtdAvgRateResult.get(0);
													wtdAvgRate = (temp22[0] == null) ? "" : temp22[0];
												}

												double alfaNowPayingInUsd = Double.parseDouble(recvAmount)
														/ Double.parseDouble(wtdAvgRate);
												fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
												amountToChargedOn = String.valueOf(fxGainCharges);

												Logger.log(
														"Recv Section : sendAmountInUsd Charges :  " + sendAmountInUsd
																+ "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd
																+ "\n wtdAvgRate : " + wtdAvgRate,
														logFileName, logName, null, Logger.INFO);
												Logger.log(
														"Recv Section : FxGain Charges :  " + fxGainCharges
																+ "\n amountToChargedOn : " + amountToChargedOn,
														logFileName, logName, null, Logger.INFO);

												// Calculated Service Chrg in Equ USD
												calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));

												calSuperShareAmt = String
														.valueOf(Double.parseDouble(amountToChargedOn));
											}
											else {
												// Calculated Service Chrg in Equ USD
												calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
														* Double.parseDouble(usdCurrencyRate)));

												calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
														* Double.parseDouble(usdCurrencyRate)));
											}

											Logger.log(
													"Receive AdditionalServiceCharge Amount : AdditionalServiceCharge Amount :  "
															+ amountToChargedOn
															+ "\n AdditionalServiceCharge charge in USD : "
															+ calShareAmt + "\n calSuperShareAmt : " + calSuperShareAmt
															+ "\n recvCurrencyCode ; " + recvCurrencyCode,
													logFileName, logName, null, Logger.INFO);

											if ("RECV".equalsIgnoreCase(remitType)) {
												if ("F".equalsIgnoreCase(shareType)) {
													if ("USD".equalsIgnoreCase(shareCurrencyCode)) {
														calRecvShareAmnt = String.valueOf(Double.parseDouble(share));

														calRecvParentAgntShareAmnt = String
																.valueOf(Double.parseDouble(parentAgencyShare));
													} else {
														ArrayList getShareCurrAvgRateResult = new ArrayList();
														try {
															getShareCurrAvgRateResult = getWtdAvgRate(groupId,
																	processingPartner, recvCurrencyCode);
															Logger.log(
																	"getWtdAvgRate :  "
																			+ getShareCurrAvgRateResult.size(),
																	logFileName, logName, null, Logger.INFO);
														} catch (Throwable t) {
															Logger.log("Error in getShareCurrAvgRateResult ",
																	logFileName, logName, t, Logger.CRITICAL);
														}

														if (getShareCurrAvgRateResult != null
																&& getShareCurrAvgRateResult.size() > 0) {
															String[] temp23 = (String[]) getShareCurrAvgRateResult
																	.get(0);
															usdAgentShareCurrencyRate = (temp23[0] == null) ? ""
																	: temp23[0];
														}

														calRecvShareAmnt = String.valueOf(Double.parseDouble(share)
																/ Double.parseDouble(usdAgentShareCurrencyRate));

														calRecvParentAgntShareAmnt = String
																.valueOf(Double.parseDouble(parentAgencyShare) / Double
																		.parseDouble(usdAgentShareCurrencyRate));

														Logger.log("3951 usdAgentShareCurrencyRate : "
																+ usdAgentShareCurrencyRate + "\n share : " + share,
																logFileName, logName, null, Logger.INFO);
													}

													if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
														calRecvShareAmntInShareCurncy = String
																.valueOf((Double.parseDouble(share)));

														calRecParntAgtShrAmtInShareCur = String
																.valueOf(Double.parseDouble(parentAgencyShare));
													}

													Logger.log(
															"3957 Receive AdditionalServiceCharge Flat Calculation : \n calRecvShareAmnt : "
																	+ calRecvShareAmnt
																	+ "\n calRecvShareAmntInShareCurncy : "
																	+ calRecvShareAmntInShareCurncy
																	+ "\n calRecvParentAgntShareAmnt : "
																	+ calRecvParentAgntShareAmnt
																	+ "\n calRecParntAgtShrAmtInShareCur : "
																	+ calRecParntAgtShrAmtInShareCur
																	+ "\n share value : " + share
																	+ "\n parent agency share value : "
																	+ parentAgencyShare,
															logFileName, logName, null, Logger.INFO);

												} else if ("P".equalsIgnoreCase(shareType)) {
													calRecvShareAmnt = String.valueOf((Double.parseDouble(calShareAmt)
															* Double.parseDouble(share)) / 100);

													if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
														calRecvShareAmntInShareCurncy = String
																.valueOf((Double.parseDouble(amountToChargedOn)
																		* Double.parseDouble(share)) / 100);

														calRecParntAgtShrAmtInShareCur = String
																.valueOf((Double.parseDouble(amountToChargedOn)
																		* Double.parseDouble(parentAgencyShare)) / 100);
													}

													calRecvParentAgntShareAmnt = String
															.valueOf((Double.parseDouble(calShareAmt)
																	* Double.parseDouble(parentAgencyShare)) / 100);

													Logger.log(
															"Receive AdditionalServiceCharge Percentage Calculation : \n calRecvShareAmnt : "
																	+ calRecvShareAmnt
																	+ "\n calRecvShareAmntInShareCurncy : "
																	+ calRecvShareAmntInShareCurncy
																	+ "\n calRecvParentAgntShareAmnt : "
																	+ calRecvParentAgntShareAmnt
																	+ "\n calRecParntAgtShrAmtInShareCur : "
																	+ calRecParntAgtShrAmtInShareCur
																	+ "\n share value : " + share
																	+ "\n parent agency share value : "
																	+ parentAgencyShare,
															logFileName, logName, null, Logger.INFO);
												}
												calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt)
														- Double.parseDouble(calRecvShareAmnt)
														- Double.parseDouble(calRecvParentAgntShareAmnt));
												calGroupShareAmntInShareCurncy = String
														.valueOf(Double.parseDouble(calShareAmt)
																- Double.parseDouble(calRecvShareAmntInShareCurncy));

												Logger.log(
														"Alfanow Receive Commission for AdditionalServiceCharge : \n calGroupShareAmnt : "
																+ calGroupShareAmnt + "\n calShareAmt : " + calShareAmt
																+ "\n  calRecvShareAmnt :  " + calRecvShareAmnt
																+ "\n  calRecvParentAgntShareAmnt :  "
																+ calRecvParentAgntShareAmnt,
														logFileName, logName, null, Logger.INFO);
											}
										}
									} catch (Throwable t) {
										Logger.log("4004 Error in getShareCurrencyResult ", logFileName, logName, t,
												Logger.CRITICAL);
									}

									if ("SERVICECHARGE".equalsIgnoreCase(commissionOn)) {
										ArrayList groupRecvTxnList = new ArrayList();
										ArrayList cehckBookedTxn = new ArrayList();

										groupRecvTxnList.add(groupId); // 0
										groupRecvTxnList.add(rgtn); // 1
										groupRecvTxnList.add(commissionStructure); // 2
										groupRecvTxnList.add(commissionOn); // 3
										groupRecvTxnList.add(share); // 4
										groupRecvTxnList.add(shareType); // 5
										groupRecvTxnList.add(shareCurrencyCode); // 6
										groupRecvTxnList.add(parentAgencyShare); // 7
										groupRecvTxnList.add(calShareAmt); // 8
										groupRecvTxnList.add(calSuperShareAmt); // 9
										groupRecvTxnList.add("0.00000"); // 10
										groupRecvTxnList.add("0.00000"); // 11
										groupRecvTxnList.add("0.00000"); // 12
										groupRecvTxnList.add("0.00000"); // 13
										groupRecvTxnList.add(calRecvShareAmnt); // 14
										groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
										groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
										groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
										groupRecvTxnList.add(remitType); // 18
										groupRecvTxnList.add(calGroupShareAmnt); // 19
										groupRecvTxnList.add("0"); // 20
										groupRecvTxnList.add("0"); // 21
										groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 22

										try {
											cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure,
													remitType);
											Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
											String alfaNowServiceChrgCommission = "0",
													alfaNowAddServiceChrgCommission = "0",
													alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
													commissionOnSendData = "", commissionOnRecvData = "",
													calServiceChrgRecvShareAmnt = "0", calServiceChrgRecvAmnt = "0",
													calParentRecvAgntShareAmnt = "0",
													calParentRecvAgntSendShareAmnt = "0", isSendCommissionCal = "",
													isRecvCommissionCal = "";
											String[] temp4 = (String[]) cehckBookedTxn.get(0);
											alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
											alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
											alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
											alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
											commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
											commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
											calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
											calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
											calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
											calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
											isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
											isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

											Logger.log(
													"Receive ServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n alfaNowAddServiceChrgCommission : "
															+ alfaNowAddServiceChrgCommission
															+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
															+ "\n alfaNowCommissionInShare : "
															+ alfaNowCommissionInShare + "\n commissionOnSendData : "
															+ commissionOnSendData + "\n calServiceChrgRecvAmnt : "
															+ calServiceChrgRecvAmnt
															+ "\n calServiceChrgRecvShareAmnt : "
															+ calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : "
															+ commissionOnRecvData + "\n calParentRecvAgntShareAmnt : "
															+ calParentRecvAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											calServiceChrgRecvAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
															+ Double.parseDouble(calRecvShareAmnt)));

											calParentRecvAgntShareAmnt = String
													.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
															+ Double.parseDouble(calRecvParentAgntShareAmnt)));

											calServiceChrgRecvShareAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
															+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

											calParentRecvAgntSendShareAmnt = String
													.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
															+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

											if ("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission)
													&& (!isSendCommissionCal.equalsIgnoreCase("C"))) {
												alfaNowServiceChrgCommission = String
														.valueOf((Double.parseDouble(calGroupShareAmnt)));
											} else {
												alfaNowServiceChrgCommission = String
														.valueOf((Double.parseDouble(alfaNowServiceChrgCommission)
																- Double.parseDouble(calRecvShareAmnt)
																- Double.parseDouble(calRecvParentAgntShareAmnt)));
											}

											alfaNowCommissionInShare = String
													.valueOf((Double.parseDouble(alfaNowCommissionInShare)
															- Double.parseDouble(calRecvShareAmntInShareCurncy)));

											Logger.log(
													"Receive ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt
															+ "\n calParentRecvAgntShareAmnt : "
															+ calParentRecvAgntShareAmnt
															+ "\n calServiceChrgRecvShareAmnt : "
															+ calServiceChrgRecvShareAmnt,
													logFileName, logName, null, Logger.INFO);

											int updateTxnDtls = updateTxnData(groupRecvTxnList, calServiceChrgRecvAmnt,
													calServiceChrgRecvShareAmnt, calParentRecvAgntShareAmnt,
													calParentRecvAgntSendShareAmnt, alfaNowServiceChrgCommission,
													alfaNowCommissionInShare, "RECV", "SERVICECHARGE");
										} else {
											int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,
													"RECV");
										}
									} else if ("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn)) {
										ArrayList groupRecvTxnList = new ArrayList();
										ArrayList cehckBookedTxn = new ArrayList();

										groupRecvTxnList.add(groupId); // 0
										groupRecvTxnList.add(rgtn); // 1
										groupRecvTxnList.add(commissionStructure); // 2
										groupRecvTxnList.add(commissionOn); // 3
										groupRecvTxnList.add(share); // 4
										groupRecvTxnList.add(shareType); // 5
										groupRecvTxnList.add(shareCurrencyCode); // 6
										groupRecvTxnList.add(parentAgencyShare); // 7
										groupRecvTxnList.add(calShareAmt); // 8
										groupRecvTxnList.add(calSuperShareAmt); // 9
										groupRecvTxnList.add("0.00000"); // 10
										groupRecvTxnList.add("0.00000"); // 11
										groupRecvTxnList.add("0.00000"); // 12
										groupRecvTxnList.add("0.00000"); // 13
										groupRecvTxnList.add(calRecvShareAmnt); // 14
										groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
										groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
										groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
										groupRecvTxnList.add(remitType); // 18
										groupRecvTxnList.add("0"); // 19
										groupRecvTxnList.add(calGroupShareAmnt); // 20
										groupRecvTxnList.add("0"); // 21
										groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 20

										try {
											cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure,
													remitType);
											Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
											String alfaNowServiceChrgCommission = "0",
													alfaNowAddServiceChrgCommission = "0",
													alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
													commissionOnSendData = "", commissionOnRecvData = "",
													calServiceChrgRecvShareAmnt = "0", calServiceChrgRecvAmnt = "0",
													calParentRecvAgntShareAmnt = "0",
													calParentRecvAgntSendShareAmnt = "0", isSendCommissionCal = "",
													isRecvCommissionCal = "";
											String[] temp4 = (String[]) cehckBookedTxn.get(0);
											alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
											alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
											alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
											alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
											commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
											commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
											calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
											calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
											calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
											calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
											isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
											isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

											Logger.log(
													"Receive AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n alfaNowAddServiceChrgCommission : "
															+ alfaNowAddServiceChrgCommission
															+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
															+ "\n alfaNowCommissionInShare : "
															+ alfaNowCommissionInShare + "\n commissionOnSendData : "
															+ commissionOnSendData + "\n calServiceChrgRecvAmnt : "
															+ calServiceChrgRecvAmnt
															+ "\n calServiceChrgRecvShareAmnt : "
															+ calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : "
															+ commissionOnRecvData + "\n calParentRecvAgntShareAmnt : "
															+ calParentRecvAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											calServiceChrgRecvAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
															+ Double.parseDouble(calRecvShareAmnt)));

											calParentRecvAgntShareAmnt = String
													.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
															+ Double.parseDouble(calRecvParentAgntShareAmnt)));

											calServiceChrgRecvShareAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
															+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

											calParentRecvAgntSendShareAmnt = String
													.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
															+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

											if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)
													&& (!isSendCommissionCal.equalsIgnoreCase("C"))) {
												alfaNowAddServiceChrgCommission = String
														.valueOf((Double.parseDouble(calGroupShareAmnt)));
											} else {
												alfaNowAddServiceChrgCommission = String
														.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission)
																- Double.parseDouble(calRecvShareAmnt)
																- Double.parseDouble(calRecvParentAgntShareAmnt)));
											}

											alfaNowCommissionInShare = String
													.valueOf((Double.parseDouble(alfaNowCommissionInShare)
															- Double.parseDouble(calRecvShareAmntInShareCurncy)));

											Logger.log(
													"Receive AdditionalServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt
															+ "\n calParentRecvAgntShareAmnt : "
															+ calParentRecvAgntShareAmnt
															+ "\n calServiceChrgRecvShareAmnt : "
															+ calServiceChrgRecvShareAmnt,
													logFileName, logName, null, Logger.INFO);

											int updateTxnDtls = updateTxnData(groupRecvTxnList, calServiceChrgRecvAmnt,
													calServiceChrgRecvShareAmnt, calParentRecvAgntShareAmnt,
													calParentRecvAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
													alfaNowCommissionInShare, "RECV", "ADDITIONALSERVICECHARGE");
										} else {
											int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,
													"RECV");
										}
									} else if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
										ArrayList groupRecvTxnList = new ArrayList();
										ArrayList cehckBookedTxn = new ArrayList();

										groupRecvTxnList.add(groupId); // 0
										groupRecvTxnList.add(rgtn); // 1
										groupRecvTxnList.add(commissionStructure); // 2
										groupRecvTxnList.add(commissionOn); // 3
										groupRecvTxnList.add(share); // 4
										groupRecvTxnList.add(shareType); // 5
										groupRecvTxnList.add(shareCurrencyCode); // 6
										groupRecvTxnList.add(parentAgencyShare); // 7
										groupRecvTxnList.add(calShareAmt); // 8
										groupRecvTxnList.add(calSuperShareAmt); // 9
										groupRecvTxnList.add("0.00000"); // 10
										groupRecvTxnList.add("0.00000"); // 11
										groupRecvTxnList.add("0.00000"); // 12
										groupRecvTxnList.add("0.00000"); // 13
										groupRecvTxnList.add(calRecvShareAmnt); // 14
										groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
										groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
										groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
										groupRecvTxnList.add(remitType); // 18
										groupRecvTxnList.add("0"); // 19
										groupRecvTxnList.add("0"); // 20
										groupRecvTxnList.add(calGroupShareAmnt); // 21
										groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 20

										try {
											cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure,
													remitType);
											Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
											String alfaNowServiceChrgCommission = "0",
													alfaNowAddServiceChrgCommission = "0",
													alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
													commissionOnSendData = "", commissionOnRecvData = "",
													calServiceChrgRecvShareAmnt = "0", calServiceChrgRecvAmnt = "0",
													calParentRecvAgntShareAmnt = "0",
													calParentRecvAgntSendShareAmnt = "0", isSendCommissionCal = "",
													isRecvCommissionCal = "";
											String[] temp4 = (String[]) cehckBookedTxn.get(0);
											alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
											alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
											alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
											alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
											commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
											commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
											calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
											calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
											calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
											calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
											isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
											isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

											Logger.log(
													"Receive FxGain existing RGTN data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n alfaNowAddServiceChrgCommission : "
															+ alfaNowAddServiceChrgCommission
															+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
															+ "\n alfaNowCommissionInShare : "
															+ alfaNowCommissionInShare + "\n commissionOnSendData : "
															+ commissionOnSendData + "\n calServiceChrgRecvAmnt : "
															+ calServiceChrgRecvAmnt
															+ "\n calServiceChrgRecvShareAmnt : "
															+ calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : "
															+ commissionOnRecvData + "\n calParentRecvAgntShareAmnt : "
															+ calParentRecvAgntShareAmnt + "\n isSendCommissionCal : "
															+ isSendCommissionCal + "\n isRecvCommissionCal : "
															+ isRecvCommissionCal,
													logFileName, logName, null, Logger.INFO);

											calServiceChrgRecvAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
															+ Double.parseDouble(calRecvShareAmnt)));

											calParentRecvAgntShareAmnt = String
													.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
															+ Double.parseDouble(calRecvParentAgntShareAmnt)));

											calServiceChrgRecvShareAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
															+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

											calParentRecvAgntSendShareAmnt = String
													.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
															+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

											if ("0.00000".equalsIgnoreCase(alfaNowFxGainCommission)) {
												alfaNowFxGainCommission = String
														.valueOf((Double.parseDouble(calGroupShareAmnt)));
											} else {
												alfaNowFxGainCommission = String
														.valueOf((Double.parseDouble(alfaNowFxGainCommission)
																- Double.parseDouble(calRecvShareAmnt)
																- Double.parseDouble(calRecvParentAgntShareAmnt)));
											}

											Logger.log(
													"Receive FxGain existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt
															+ "\n calParentRecvAgntShareAmnt : "
															+ calParentRecvAgntShareAmnt
															+ "\n calServiceChrgRecvShareAmnt : "
															+ calServiceChrgRecvShareAmnt,
													logFileName, logName, null, Logger.INFO);

											int updateTxnDtls = updateTxnData(groupRecvTxnList, calServiceChrgRecvAmnt,
													calServiceChrgRecvShareAmnt, calParentRecvAgntShareAmnt,
													calParentRecvAgntSendShareAmnt, alfaNowFxGainCommission,
													alfaNowCommissionInShare, "RECV", "FXGAIN");
										} else {
											int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,
													"RECV");
										}
									} else if ("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn)) {
										ArrayList groupRecvTxnList = new ArrayList();
										ArrayList cehckBookedTxn = new ArrayList();

										groupRecvTxnList.add(groupId); // 0
										groupRecvTxnList.add(rgtn); // 1
										groupRecvTxnList.add(commissionStructure); // 2
										groupRecvTxnList.add(commissionOn); // 3
										groupRecvTxnList.add(share); // 4
										groupRecvTxnList.add(shareType); // 5
										groupRecvTxnList.add(shareCurrencyCode); // 6
										groupRecvTxnList.add(parentAgencyShare); // 7
										groupRecvTxnList.add(calShareAmt); // 8
										groupRecvTxnList.add(calSuperShareAmt); // 9
										groupRecvTxnList.add("0.00000"); // 10
										groupRecvTxnList.add("0.00000"); // 11
										groupRecvTxnList.add("0.00000"); // 12
										groupRecvTxnList.add("0.00000"); // 13
										groupRecvTxnList.add(calRecvShareAmnt); // 14
										groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
										groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
										groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
										groupRecvTxnList.add(remitType); // 18
										groupRecvTxnList.add("0"); // 19
										groupRecvTxnList.add(calGroupShareAmnt); // 20
										groupRecvTxnList.add("0"); // 21
										groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 20

										try {
											cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure,
													remitType);
											Logger.log(" RECV-SpecificCountryCurrency getShareCurrencyResult :  " + cehckBookedTxn.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
											String alfaNowServiceChrgCommission = "0",
													alfaNowAddServiceChrgCommission = "0",
													alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
													commissionOnSendData = "", commissionOnRecvData = "",
													calServiceChrgRecvShareAmnt = "0", calServiceChrgRecvAmnt = "0",
													calParentRecvAgntShareAmnt = "0",
													calParentRecvAgntSendShareAmnt = "0", isSendCommissionCal = "",
													isRecvCommissionCal = "";
											String[] temp4 = (String[]) cehckBookedTxn.get(0);
											alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
											alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
											alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
											alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
											commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
											commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
											calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
											calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
											calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
											calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
											isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
											isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

											Logger.log(
													"Receive PRINCIPALAMOUNT RECV-SpecificCountryCurrency existing RGTN data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n alfaNowAddServiceChrgCommission : "
															+ alfaNowAddServiceChrgCommission
															+ "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission
															+ "\n alfaNowCommissionInShare : "
															+ alfaNowCommissionInShare + "\n commissionOnSendData : "
															+ commissionOnSendData + "\n calServiceChrgRecvAmnt : "
															+ calServiceChrgRecvAmnt
															+ "\n calServiceChrgRecvShareAmnt : "
															+ calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : "
															+ commissionOnRecvData + "\n calParentRecvAgntShareAmnt : "
															+ calParentRecvAgntShareAmnt,
													logFileName, logName, null, Logger.INFO);

											calServiceChrgRecvAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
															+ Double.parseDouble(calRecvShareAmnt)));

											calParentRecvAgntShareAmnt = String
													.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
															+ Double.parseDouble(calRecvParentAgntShareAmnt)));

											calServiceChrgRecvShareAmnt = String
													.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
															+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

											calParentRecvAgntSendShareAmnt = String
													.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
															+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

											if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)
													&& (!isSendCommissionCal.equalsIgnoreCase("C"))) {
												alfaNowAddServiceChrgCommission = String
														.valueOf((Double.parseDouble(calGroupShareAmnt)));
											} else {
												alfaNowAddServiceChrgCommission = String
														.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission)
																- Double.parseDouble(calRecvShareAmnt)
																- Double.parseDouble(calRecvParentAgntShareAmnt)));
											}

											alfaNowCommissionInShare = String
													.valueOf((Double.parseDouble(alfaNowCommissionInShare)
															- Double.parseDouble(calRecvShareAmntInShareCurncy)));

											Logger.log(
													"Receive PRINCIPALAMOUNT RECV-SpecificCountryCurrency existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
															+ alfaNowServiceChrgCommission
															+ "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt
															+ "\n calParentRecvAgntShareAmnt : "
															+ calParentRecvAgntShareAmnt
															+ "\n calServiceChrgRecvShareAmnt : "
															+ calServiceChrgRecvShareAmnt,
													logFileName, logName, null, Logger.INFO);

											int updateTxnDtls = updateTxnData(groupRecvTxnList, calServiceChrgRecvAmnt,
													calServiceChrgRecvShareAmnt, calParentRecvAgntShareAmnt,
													calParentRecvAgntSendShareAmnt, alfaNowAddServiceChrgCommission,
													alfaNowCommissionInShare, "RECV", "PRINCIPALAMOUNT");
										} else {
											int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,
													"RECV");
										}
									} 

								}
							} else {
								// For All AGENCYID and All CountryCurrency
								ArrayList getAgentCommissionDefinationForAllRes = new ArrayList();

								try {
									getAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableData(
											groupId, transactionsData, (String) commissionTypeData.get(i), "All");
									Logger.log(
											"getAgentCommissionDefinationForAllRes :  "
													+ getAgentCommissionDefinationForAllRes.size(),
											logFileName, logName, null, Logger.INFO);
								} catch (Throwable t) {
									Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName, logName,
											t, Logger.CRITICAL);
								}

								if (getAgentCommissionDefinationForAllRes != null
										&& getAgentCommissionDefinationForAllRes.size() > 0) {
									for (int a = 0; a < getAgentCommissionDefinationForAllRes.size(); a++) {
										String[] temp13 = (String[]) getAgentCommissionDefinationForAllRes.get(a);
										commissionStructure = (temp13[0] == null) ? "" : temp13[0];
										commissionOn = (temp13[1] == null) ? "" : temp13[1];
										share = (temp13[2] == null) ? "" : temp13[2];
										shareType = (temp13[3] == null) ? "" : temp13[3];
										shareCurrencyCode = (temp13[4] == null) ? "" : temp13[4];
										parentAgencyShare = (temp13[5] == null) ? "" : temp13[5];

										try {
											getRecvCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode,
													"RECV");
											Logger.log("getRecvShareCurrencyResult :  " + getRecvCurrencyResult.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										try {
											if ("".equalsIgnoreCase(shareCurrencyCode)) {
												shareCurrencyCode = sendCurrencyCode;
											}

											getShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode,
													"RECV");
											Logger.log("getRecvShareCurrencyResult :  " + getRecvCurrencyResult.size(),
													logFileName, logName, null, Logger.INFO);
										} catch (Throwable t) {
											Logger.log("Error in getPurpose ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if (getShareCurrencyResult != null && getShareCurrencyResult.size() > 0) {
											String[] temp2 = (String[]) getShareCurrencyResult.get(0);
											usdShareCurrencyRate = (temp2[0] == null) ? "" : temp2[0];
										}

										try {
											if (getRecvCurrencyResult != null && getRecvCurrencyResult.size() > 0) {
												String[] temp3 = (String[]) getRecvCurrencyResult.get(0);
												usdCurrencyRate = (temp3[0] == null) ? "" : temp3[0];

												Logger.log(
														"Receive AdditionalServiceCharge Currency Rate :  \n Share Currency Rate : "
																+ usdShareCurrencyRate + "\n Send Currency Rate : "
																+ usdCurrencyRate,
														logFileName, logName, null, Logger.INFO);

												if ("FXGAIN".equalsIgnoreCase((String) commissionTypeData.get(i))) {
													double sendAmountInUsd = Double.parseDouble(enteredAmount)
															* Double.parseDouble(usdCurrencyRate);
													String wtdAvgRate = "";

													ArrayList getWtdAvgRateResult = new ArrayList();
													try {
														getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,
																recvCurrencyCode);
														Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(),
																logFileName, logName, null, Logger.INFO);
													} catch (Throwable t) {
														Logger.log("Error in getWtdAvgRateResult ", logFileName,
																logName, t, Logger.CRITICAL);
													}

													if (getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0) {
														String[] temp22 = (String[]) getWtdAvgRateResult.get(0);
														wtdAvgRate = (temp22[0] == null) ? "" : temp22[0];
													}

													double alfaNowPayingInUsd = Double.parseDouble(recvAmount)
															/ Double.parseDouble(wtdAvgRate);
													fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
													amountToChargedOn = String.valueOf(fxGainCharges);

													Logger.log("Recv Section : sendAmountInUsd Charges :  "
															+ sendAmountInUsd + "\n alfaNowPayingInUsd : "
															+ alfaNowPayingInUsd + "\n wtdAvgRate : " + wtdAvgRate,
															logFileName, logName, null, Logger.INFO);
													Logger.log(
															"Recv Section : FxGain Charges :  " + fxGainCharges
																	+ "\n amountToChargedOn : " + amountToChargedOn,
															logFileName, logName, null, Logger.INFO);

													// Calculated Service Chrg in Equ USD
													calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));

													calSuperShareAmt = String
															.valueOf(Double.parseDouble(amountToChargedOn));
												}
												else {
													// Calculated Service Chrg in Equ USD
													calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn)
															* Double.parseDouble(usdCurrencyRate)));

													calSuperShareAmt = String
															.valueOf((Double.parseDouble(amountToChargedOn)
																	* Double.parseDouble(usdCurrencyRate)));
												}

												Logger.log(
														"Receive AdditionalServiceCharge Amount : AdditionalServiceCharge Amount :  "
																+ amountToChargedOn
																+ "\n AdditionalServiceCharge charge in USD : "
																+ calShareAmt + "\n calSuperShareAmt : "
																+ calSuperShareAmt + "\n recvCurrencyCode ; "
																+ recvCurrencyCode,
														logFileName, logName, null, Logger.INFO);

												if ("RECV".equalsIgnoreCase(remitType)) {
													if ("F".equalsIgnoreCase(shareType)) {
														if ("USD".equalsIgnoreCase(shareCurrencyCode)) {
															calRecvShareAmnt = String
																	.valueOf(Double.parseDouble(share));

															calRecvParentAgntShareAmnt = String
																	.valueOf(Double.parseDouble(parentAgencyShare));
														} else {
															ArrayList getShareCurrAvgRateResult = new ArrayList();
															try {
																getShareCurrAvgRateResult = getWtdAvgRate(groupId,
																		processingPartner, recvCurrencyCode);
																Logger.log(
																		"getWtdAvgRate :  "
																				+ getShareCurrAvgRateResult.size(),
																		logFileName, logName, null, Logger.INFO);
															} catch (Throwable t) {
																Logger.log("Error in getShareCurrAvgRateResult ",
																		logFileName, logName, t, Logger.CRITICAL);
															}

															if (getShareCurrAvgRateResult != null
																	&& getShareCurrAvgRateResult.size() > 0) {
																String[] temp23 = (String[]) getShareCurrAvgRateResult
																		.get(0);
																usdAgentShareCurrencyRate = (temp23[0] == null) ? ""
																		: temp23[0];
															}

															calRecvShareAmnt = String.valueOf(Double.parseDouble(share)
																	/ Double.parseDouble(usdAgentShareCurrencyRate));

															calRecvParentAgntShareAmnt = String.valueOf(
																	Double.parseDouble(parentAgencyShare) / Double
																			.parseDouble(usdAgentShareCurrencyRate));

															Logger.log("4399 usdAgentShareCurrencyRate : "
																	+ usdAgentShareCurrencyRate + "\n share : " + share,
																	logFileName, logName, null, Logger.INFO);
														}

														if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
															calRecvShareAmntInShareCurncy = String
																	.valueOf((Double.parseDouble(share)));

															calRecParntAgtShrAmtInShareCur = String
																	.valueOf(Double.parseDouble(parentAgencyShare));
														}

														Logger.log(
																"4402 Receive AdditionalServiceCharge Flat Calculation : \n calRecvShareAmnt : "
																		+ calRecvShareAmnt
																		+ "\n calRecvShareAmntInShareCurncy : "
																		+ calRecvShareAmntInShareCurncy
																		+ "\n calRecvParentAgntShareAmnt : "
																		+ calRecvParentAgntShareAmnt
																		+ "\n calRecParntAgtShrAmtInShareCur : "
																		+ calRecParntAgtShrAmtInShareCur
																		+ "\n share value : " + share
																		+ "\n parent agency share value : "
																		+ parentAgencyShare,
																logFileName, logName, null, Logger.INFO);

													} else if ("P".equalsIgnoreCase(shareType)) {
														calRecvShareAmnt = String
																.valueOf((Double.parseDouble(calShareAmt)
																		* Double.parseDouble(share)) / 100);

														calRecvParentAgntShareAmnt = String
																.valueOf((Double.parseDouble(calShareAmt)
																		* Double.parseDouble(parentAgencyShare)) / 100);

														if (!"FXGAIN".equalsIgnoreCase(commissionOn)) {
															calRecvShareAmntInShareCurncy = String
																	.valueOf((Double.parseDouble(amountToChargedOn)
																			* Double.parseDouble(share)) / 100);

															calRecParntAgtShrAmtInShareCur = String
																	.valueOf((Double.parseDouble(amountToChargedOn)
																			* Double.parseDouble(parentAgencyShare))
																			/ 100);
														}

														Logger.log(
																"Receive AdditionalServiceCharge Percentage Calculation : \n calRecvShareAmnt : "
																		+ calRecvShareAmnt
																		+ "\n calRecvShareAmntInShareCurncy : "
																		+ calRecvShareAmntInShareCurncy
																		+ "\n calRecvParentAgntShareAmnt : "
																		+ calRecvParentAgntShareAmnt
																		+ "\n calRecParntAgtShrAmtInShareCur : "
																		+ calRecParntAgtShrAmtInShareCur
																		+ "\n share value : " + share
																		+ "\n parent agency share value : "
																		+ parentAgencyShare,
																logFileName, logName, null, Logger.INFO);
													}
													calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt)
															- Double.parseDouble(calRecvShareAmnt)
															- Double.parseDouble(calRecvParentAgntShareAmnt));
													calGroupShareAmntInShareCurncy = String
															.valueOf(Double.parseDouble(calShareAmt) - Double
																	.parseDouble(calRecvShareAmntInShareCurncy));

													Logger.log(
															"Alfanow Receive Commission for AdditionalServiceCharge : \n calGroupShareAmnt : "
																	+ calGroupShareAmnt + "\n calShareAmt : "
																	+ calShareAmt + "\n  calRecvShareAmnt :  "
																	+ calRecvShareAmnt
																	+ "\n  calRecvParentAgntShareAmnt :  "
																	+ calRecvParentAgntShareAmnt,
															logFileName, logName, null, Logger.INFO);
												}
											}
										} catch (Throwable t) {
											Logger.log("4449 Error in getShareCurrencyResult ", logFileName, logName, t,
													Logger.CRITICAL);
										}

										if ("SERVICECHARGE".equalsIgnoreCase(commissionOn)) {
											ArrayList groupRecvTxnList = new ArrayList();
											ArrayList cehckBookedTxn = new ArrayList();

											groupRecvTxnList.add(groupId); // 0
											groupRecvTxnList.add(rgtn); // 1
											groupRecvTxnList.add(commissionStructure); // 2
											groupRecvTxnList.add(commissionOn); // 3
											groupRecvTxnList.add(share); // 4
											groupRecvTxnList.add(shareType); // 5
											groupRecvTxnList.add(shareCurrencyCode); // 6
											groupRecvTxnList.add(parentAgencyShare); // 7
											groupRecvTxnList.add(calShareAmt); // 8
											groupRecvTxnList.add(calSuperShareAmt); // 9
											groupRecvTxnList.add("0.00000"); // 10
											groupRecvTxnList.add("0.00000"); // 11
											groupRecvTxnList.add("0.00000"); // 12
											groupRecvTxnList.add("0.00000"); // 13
											groupRecvTxnList.add(calRecvShareAmnt); // 14
											groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
											groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
											groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
											groupRecvTxnList.add(remitType); // 18
											groupRecvTxnList.add(calGroupShareAmnt); // 19
											groupRecvTxnList.add("0"); // 20
											groupRecvTxnList.add("0"); // 21
											groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 22

											try {
												cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure,
														remitType);
												Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(),
														logFileName, logName, null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getPurpose ", logFileName, logName, t,
														Logger.CRITICAL);
											}

											if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
												String alfaNowServiceChrgCommission = "0",
														alfaNowAddServiceChrgCommission = "0",
														alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
														commissionOnSendData = "", commissionOnRecvData = "",
														calServiceChrgRecvShareAmnt = "0", calServiceChrgRecvAmnt = "0",
														calParentRecvAgntShareAmnt = "0",
														calParentRecvAgntSendShareAmnt = "0", isSendCommissionCal = "",
														isRecvCommissionCal = "";
												String[] temp4 = (String[]) cehckBookedTxn.get(0);
												alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
												alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
												alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
												alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
												commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
												commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
												calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
												calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
												calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
												calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
												isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
												isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

												Logger.log(
														"Receive ServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n alfaNowAddServiceChrgCommission : "
																+ alfaNowAddServiceChrgCommission
																+ "\n alfaNowFxGainCommission : "
																+ alfaNowFxGainCommission
																+ "\n alfaNowCommissionInShare : "
																+ alfaNowCommissionInShare
																+ "\n commissionOnSendData : " + commissionOnSendData
																+ "\n calServiceChrgRecvAmnt : "
																+ calServiceChrgRecvAmnt
																+ "\n calServiceChrgRecvShareAmnt : "
																+ calServiceChrgRecvShareAmnt
																+ "\n commissionOnRecvData : " + commissionOnRecvData
																+ "\n calParentRecvAgntShareAmnt : "
																+ calParentRecvAgntShareAmnt,
														logFileName, logName, null, Logger.INFO);

												calServiceChrgRecvAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
																+ Double.parseDouble(calRecvShareAmnt)));

												calParentRecvAgntShareAmnt = String
														.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
																+ Double.parseDouble(calRecvParentAgntShareAmnt)));

												calServiceChrgRecvShareAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
																+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

												calParentRecvAgntSendShareAmnt = String
														.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
																+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

												if ("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission)
														&& (!isSendCommissionCal.equalsIgnoreCase("C"))) {
													alfaNowServiceChrgCommission = String
															.valueOf((Double.parseDouble(calGroupShareAmnt)));
												} else {
													alfaNowServiceChrgCommission = String
															.valueOf((Double.parseDouble(alfaNowServiceChrgCommission)
																	- Double.parseDouble(calRecvShareAmnt)
																	- Double.parseDouble(calRecvParentAgntShareAmnt)));
												}

												alfaNowCommissionInShare = String
														.valueOf((Double.parseDouble(alfaNowCommissionInShare)
																- Double.parseDouble(calRecvShareAmntInShareCurncy)));

												Logger.log(
														"Receive ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n calServiceChrgRecvAmnt : "
																+ calServiceChrgRecvAmnt
																+ "\n calParentRecvAgntShareAmnt : "
																+ calParentRecvAgntShareAmnt
																+ "\n calServiceChrgRecvShareAmnt : "
																+ calServiceChrgRecvShareAmnt,
														logFileName, logName, null, Logger.INFO);

												int updateTxnDtls = updateTxnData(groupRecvTxnList,
														calServiceChrgRecvAmnt, calServiceChrgRecvShareAmnt,
														calParentRecvAgntShareAmnt, calParentRecvAgntSendShareAmnt,
														alfaNowServiceChrgCommission, alfaNowCommissionInShare, "RECV",
														"SERVICECHARGE");
											} else {
												int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,
														"RECV");
											}
										} else if ("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn)) {
											ArrayList groupRecvTxnList = new ArrayList();
											ArrayList cehckBookedTxn = new ArrayList();

											groupRecvTxnList.add(groupId); // 0
											groupRecvTxnList.add(rgtn); // 1
											groupRecvTxnList.add(commissionStructure); // 2
											groupRecvTxnList.add(commissionOn); // 3
											groupRecvTxnList.add(share); // 4
											groupRecvTxnList.add(shareType); // 5
											groupRecvTxnList.add(shareCurrencyCode); // 6
											groupRecvTxnList.add(parentAgencyShare); // 7
											groupRecvTxnList.add(calShareAmt); // 8
											groupRecvTxnList.add(calSuperShareAmt); // 9
											groupRecvTxnList.add("0.00000"); // 10
											groupRecvTxnList.add("0.00000"); // 11
											groupRecvTxnList.add("0.00000"); // 12
											groupRecvTxnList.add("0.00000"); // 13
											groupRecvTxnList.add(calRecvShareAmnt); // 14
											groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
											groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
											groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
											groupRecvTxnList.add(remitType); // 18
											groupRecvTxnList.add("0"); // 19
											groupRecvTxnList.add(calGroupShareAmnt); // 20
											groupRecvTxnList.add("0"); // 21
											groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 20

											try {
												cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure,
														remitType);
												Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(),
														logFileName, logName, null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getPurpose ", logFileName, logName, t,
														Logger.CRITICAL);
											}

											if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
												String alfaNowServiceChrgCommission = "0",
														alfaNowAddServiceChrgCommission = "0",
														alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
														commissionOnSendData = "", commissionOnRecvData = "",
														calServiceChrgRecvShareAmnt = "0", calServiceChrgRecvAmnt = "0",
														calParentRecvAgntShareAmnt = "0",
														calParentRecvAgntSendShareAmnt = "0", isSendCommissionCal = "",
														isRecvCommissionCal = "";
												String[] temp4 = (String[]) cehckBookedTxn.get(0);
												alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
												alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
												alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
												alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
												commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
												commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
												calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
												calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
												calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
												calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
												isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
												isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

												Logger.log(
														"Receive AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n alfaNowAddServiceChrgCommission : "
																+ alfaNowAddServiceChrgCommission
																+ "\n alfaNowFxGainCommission : "
																+ alfaNowFxGainCommission
																+ "\n alfaNowCommissionInShare : "
																+ alfaNowCommissionInShare
																+ "\n commissionOnSendData : " + commissionOnSendData
																+ "\n calServiceChrgRecvAmnt : "
																+ calServiceChrgRecvAmnt
																+ "\n calServiceChrgRecvShareAmnt : "
																+ calServiceChrgRecvShareAmnt
																+ "\n commissionOnRecvData : " + commissionOnRecvData
																+ "\n calParentRecvAgntShareAmnt : "
																+ calParentRecvAgntShareAmnt,
														logFileName, logName, null, Logger.INFO);

												calServiceChrgRecvAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
																+ Double.parseDouble(calRecvShareAmnt)));

												calParentRecvAgntShareAmnt = String
														.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
																+ Double.parseDouble(calRecvParentAgntShareAmnt)));

												calServiceChrgRecvShareAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
																+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

												calParentRecvAgntSendShareAmnt = String
														.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
																+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

												if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)
														&& (!isSendCommissionCal.equalsIgnoreCase("C"))) {
													alfaNowAddServiceChrgCommission = String
															.valueOf((Double.parseDouble(calGroupShareAmnt)));
												} else {
													alfaNowAddServiceChrgCommission = String.valueOf(
															(Double.parseDouble(alfaNowAddServiceChrgCommission)
																	- Double.parseDouble(calRecvShareAmnt)
																	- Double.parseDouble(calRecvParentAgntShareAmnt)));
												}

												alfaNowCommissionInShare = String
														.valueOf((Double.parseDouble(alfaNowCommissionInShare)
																- Double.parseDouble(calRecvShareAmntInShareCurncy)));

												Logger.log(
														"Receive AdditionalServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n calServiceChrgRecvAmnt : "
																+ calServiceChrgRecvAmnt
																+ "\n calParentRecvAgntShareAmnt : "
																+ calParentRecvAgntShareAmnt
																+ "\n calServiceChrgRecvShareAmnt : "
																+ calServiceChrgRecvShareAmnt,
														logFileName, logName, null, Logger.INFO);

												int updateTxnDtls = updateTxnData(groupRecvTxnList,
														calServiceChrgRecvAmnt, calServiceChrgRecvShareAmnt,
														calParentRecvAgntShareAmnt, calParentRecvAgntSendShareAmnt,
														alfaNowAddServiceChrgCommission, alfaNowCommissionInShare,
														"RECV", "ADDITIONALSERVICECHARGE");
											} else {
												int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,
														"RECV");
											}
										} else if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
											ArrayList groupRecvTxnList = new ArrayList();
											ArrayList cehckBookedTxn = new ArrayList();

											groupRecvTxnList.add(groupId); // 0
											groupRecvTxnList.add(rgtn); // 1
											groupRecvTxnList.add(commissionStructure); // 2
											groupRecvTxnList.add(commissionOn); // 3
											groupRecvTxnList.add(share); // 4
											groupRecvTxnList.add(shareType); // 5
											groupRecvTxnList.add(shareCurrencyCode); // 6
											groupRecvTxnList.add(parentAgencyShare); // 7
											groupRecvTxnList.add(calShareAmt); // 8
											groupRecvTxnList.add(calSuperShareAmt); // 9
											groupRecvTxnList.add("0.00000"); // 10
											groupRecvTxnList.add("0.00000"); // 11
											groupRecvTxnList.add("0.00000"); // 12
											groupRecvTxnList.add("0.00000"); // 13
											groupRecvTxnList.add(calRecvShareAmnt); // 14
											groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
											groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
											groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
											groupRecvTxnList.add(remitType); // 18
											groupRecvTxnList.add("0"); // 19
											groupRecvTxnList.add("0"); // 20
											groupRecvTxnList.add(calGroupShareAmnt); // 21
											groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 20

											try {
												cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure,
														remitType);
												Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(),
														logFileName, logName, null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getPurpose ", logFileName, logName, t,
														Logger.CRITICAL);
											}

											if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
												String alfaNowServiceChrgCommission = "0",
														alfaNowAddServiceChrgCommission = "0",
														alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
														commissionOnSendData = "", commissionOnRecvData = "",
														calServiceChrgRecvShareAmnt = "0", calServiceChrgRecvAmnt = "0",
														calParentRecvAgntShareAmnt = "0",
														calParentRecvAgntSendShareAmnt = "0", isSendCommissionCal = "",
														isRecvCommissionCal = "";
												String[] temp4 = (String[]) cehckBookedTxn.get(0);
												alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
												alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
												alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
												alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
												commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
												commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
												calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
												calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
												calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
												calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
												isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
												isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

												Logger.log(
														"Bhvin Receive FxGain existing RGTN data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n alfaNowAddServiceChrgCommission : "
																+ alfaNowAddServiceChrgCommission
																+ "\n alfaNowFxGainCommission : "
																+ alfaNowFxGainCommission
																+ "\n alfaNowCommissionInShare : "
																+ alfaNowCommissionInShare
																+ "\n commissionOnSendData : " + commissionOnSendData
																+ "\n calServiceChrgRecvAmnt : "
																+ calServiceChrgRecvAmnt
																+ "\n calServiceChrgRecvShareAmnt : "
																+ calServiceChrgRecvShareAmnt
																+ "\n commissionOnRecvData : " + commissionOnRecvData
																+ "\n calParentRecvAgntShareAmnt : "
																+ calParentRecvAgntShareAmnt
																+ "\n isSendCommissionCal : " + isSendCommissionCal
																+ "\n isRecvCommissionCal : " + isRecvCommissionCal,
														logFileName, logName, null, Logger.INFO);

												calServiceChrgRecvAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
																+ Double.parseDouble(calRecvShareAmnt)));

												calParentRecvAgntShareAmnt = String
														.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
																+ Double.parseDouble(calRecvParentAgntShareAmnt)));

												calServiceChrgRecvShareAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
																+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

												calParentRecvAgntSendShareAmnt = String
														.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
																+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

												if ("0.00000".equalsIgnoreCase(alfaNowFxGainCommission)) {
													alfaNowFxGainCommission = String
															.valueOf((Double.parseDouble(calGroupShareAmnt)));
												} else {
													alfaNowFxGainCommission = String
															.valueOf((Double.parseDouble(alfaNowFxGainCommission)
																	- Double.parseDouble(calRecvShareAmnt)
																	- Double.parseDouble(calRecvParentAgntShareAmnt)));
												}

												Logger.log(
														"Uday Receive FxGain existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n calServiceChrgRecvAmnt : "
																+ calServiceChrgRecvAmnt
																+ "\n calParentRecvAgntShareAmnt : "
																+ calParentRecvAgntShareAmnt
																+ "\n calServiceChrgRecvShareAmnt : "
																+ calServiceChrgRecvShareAmnt,
														logFileName, logName, null, Logger.INFO);

												int updateTxnDtls = updateTxnData(groupRecvTxnList,
														calServiceChrgRecvAmnt, calServiceChrgRecvShareAmnt,
														calParentRecvAgntShareAmnt, calParentRecvAgntSendShareAmnt,
														alfaNowFxGainCommission, alfaNowCommissionInShare, "RECV",
														"FXGAIN");
											} else {
												int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,
														"RECV");
											}
										} else if ("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn)) {
											ArrayList groupRecvTxnList = new ArrayList();
											ArrayList cehckBookedTxn = new ArrayList();

											groupRecvTxnList.add(groupId); // 0
											groupRecvTxnList.add(rgtn); // 1
											groupRecvTxnList.add(commissionStructure); // 2
											groupRecvTxnList.add(commissionOn); // 3
											groupRecvTxnList.add(share); // 4
											groupRecvTxnList.add(shareType); // 5
											groupRecvTxnList.add(shareCurrencyCode); // 6
											groupRecvTxnList.add(parentAgencyShare); // 7
											groupRecvTxnList.add(calShareAmt); // 8
											groupRecvTxnList.add(calSuperShareAmt); // 9
											groupRecvTxnList.add("0.00000"); // 10
											groupRecvTxnList.add("0.00000"); // 11
											groupRecvTxnList.add("0.00000"); // 12
											groupRecvTxnList.add("0.00000"); // 13
											groupRecvTxnList.add(calRecvShareAmnt); // 14
											groupRecvTxnList.add(calRecvShareAmntInShareCurncy); // 15
											groupRecvTxnList.add(calRecvParentAgntShareAmnt); // 16
											groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur); // 17
											groupRecvTxnList.add(remitType); // 18
											groupRecvTxnList.add("0"); // 19
											groupRecvTxnList.add(calGroupShareAmnt); // 20
											groupRecvTxnList.add("0"); // 21
											groupRecvTxnList.add(calGroupShareAmntInShareCurncy); // 20

											try {
												cehckBookedTxn = checkTxnExisting(groupId, rgtn, commissionStructure,
														remitType);
												Logger.log(" PRINCIPALAMOUNT RECV-ALL getShareCurrencyResult :  " + cehckBookedTxn.size(),
														logFileName, logName, null, Logger.INFO);
											} catch (Throwable t) {
												Logger.log("Error in getPurpose ", logFileName, logName, t,
														Logger.CRITICAL);
											}

											if (cehckBookedTxn != null && cehckBookedTxn.size() > 0) {
												String alfaNowServiceChrgCommission = "0",
														alfaNowAddServiceChrgCommission = "0",
														alfaNowFxGainCommission = "0", alfaNowCommissionInShare = "0",
														commissionOnSendData = "", commissionOnRecvData = "",
														calServiceChrgRecvShareAmnt = "0", calServiceChrgRecvAmnt = "0",
														calParentRecvAgntShareAmnt = "0",
														calParentRecvAgntSendShareAmnt = "0", isSendCommissionCal = "",
														isRecvCommissionCal = "";
												String[] temp4 = (String[]) cehckBookedTxn.get(0);
												alfaNowServiceChrgCommission = (temp4[0] == null) ? "" : temp4[0];
												alfaNowAddServiceChrgCommission = (temp4[1] == null) ? "" : temp4[1];
												alfaNowFxGainCommission = (temp4[2] == null) ? "" : temp4[2];
												alfaNowCommissionInShare = (temp4[3] == null) ? "" : temp4[3];
												commissionOnSendData = (temp4[4] == null) ? "" : temp4[4];
												commissionOnRecvData = (temp4[7] == null) ? "" : temp4[7];
												calServiceChrgRecvAmnt = (temp4[8] == null) ? "" : temp4[8];
												calServiceChrgRecvShareAmnt = (temp4[9] == null) ? "" : temp4[9];
												calParentRecvAgntShareAmnt = (temp4[11] == null) ? "" : temp4[11];
												calParentRecvAgntSendShareAmnt = (temp4[13] == null) ? "" : temp4[13];
												isSendCommissionCal = (temp4[14] == null) ? "" : temp4[14];
												isRecvCommissionCal = (temp4[15] == null) ? "" : temp4[15];

												Logger.log(
														"Receive PRINCIPALAMOUNT RECV-ALL existing RGTN data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n alfaNowAddServiceChrgCommission : "
																+ alfaNowAddServiceChrgCommission
																+ "\n alfaNowFxGainCommission : "
																+ alfaNowFxGainCommission
																+ "\n alfaNowCommissionInShare : "
																+ alfaNowCommissionInShare
																+ "\n commissionOnSendData : " + commissionOnSendData
																+ "\n calServiceChrgRecvAmnt : "
																+ calServiceChrgRecvAmnt
																+ "\n calServiceChrgRecvShareAmnt : "
																+ calServiceChrgRecvShareAmnt
																+ "\n commissionOnRecvData : " + commissionOnRecvData
																+ "\n calParentRecvAgntShareAmnt : "
																+ calParentRecvAgntShareAmnt,
														logFileName, logName, null, Logger.INFO);

												calServiceChrgRecvAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgRecvAmnt)
																+ Double.parseDouble(calRecvShareAmnt)));

												calParentRecvAgntShareAmnt = String
														.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt)
																+ Double.parseDouble(calRecvParentAgntShareAmnt)));

												calServiceChrgRecvShareAmnt = String
														.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt)
																+ Double.parseDouble(calRecvShareAmntInShareCurncy)));

												calParentRecvAgntSendShareAmnt = String
														.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt)
																+ Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

												if ("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission)
														&& (!isSendCommissionCal.equalsIgnoreCase("C"))) {
													alfaNowAddServiceChrgCommission = String
															.valueOf((Double.parseDouble(calGroupShareAmnt)));
												} else {
													alfaNowAddServiceChrgCommission = String.valueOf(
															(Double.parseDouble(alfaNowAddServiceChrgCommission)
																	- Double.parseDouble(calRecvShareAmnt)
																	- Double.parseDouble(calRecvParentAgntShareAmnt)));
												}

												alfaNowCommissionInShare = String
														.valueOf((Double.parseDouble(alfaNowCommissionInShare)
																- Double.parseDouble(calRecvShareAmntInShareCurncy)));

												Logger.log(
														"Receive PRINCIPALAMOUNT RECV-ALL existing RGTN after calculation data \n alfaNowServiceChrgCommission :  "
																+ alfaNowServiceChrgCommission
																+ "\n calServiceChrgRecvAmnt : "
																+ calServiceChrgRecvAmnt
																+ "\n calParentRecvAgntShareAmnt : "
																+ calParentRecvAgntShareAmnt
																+ "\n calServiceChrgRecvShareAmnt : "
																+ calServiceChrgRecvShareAmnt,
														logFileName, logName, null, Logger.INFO);

												int updateTxnDtls = updateTxnData(groupRecvTxnList,
														calServiceChrgRecvAmnt, calServiceChrgRecvShareAmnt,
														calParentRecvAgntShareAmnt, calParentRecvAgntSendShareAmnt,
														alfaNowAddServiceChrgCommission, alfaNowCommissionInShare,
														"RECV", "PRINCIPALAMOUNT");
											} else {
												int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,
														"RECV");
											}
										} 

									}
								} else {
									noDefFoundRecv = "true";
									Logger.log("No definations found Recv ", logFileName, logName, null, Logger.INFO);
								}
							}
						}
					}
				}
				
				try {
						if (i == 3) {
							int updateRcvCommCal = updateTxnRecvCommissionCalculatedFlag(groupId, rgtn, "RECV", "Y");
							Logger.log("updateTxnRecvCommissionCalculatedFlag updateRcvCommCal :  " + updateRcvCommCal, logFileName, logName, null, Logger.INFO);
						}
					} catch (Throwable t) {
						Logger.log("Error in updateTxnRecvCommissionCalculatedFlag ", logFileName, logName, t, Logger.CRITICAL);
					}
				
			}
			try {
				if (!"true".equalsIgnoreCase(noDefFoundRecv)) {
					int updateTransactionStatus = updateTxnFlagData(groupId, rgtn, "RECV", "C");
					Logger.log("updateTxnFlagData :  " + updateTransactionStatus, logFileName, logName, null,
							Logger.INFO);
				}
			} catch (Throwable t) {
				Logger.log("Error in updateTxnFlagData ", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		return "Per_Txn_done";
	}

	public ArrayList getRgtnChecked(String groupId, String rgtn, String remitType) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();

		try {
			selectQry.append(" SELECT									");
			selectQry.append("		RGTN								");
			selectQry.append(" FROM										");
			selectQry.append(" 	 	GroupTxnComissionDtls				");
			selectQry.append(" WHERE  									");
			selectQry.append("		groupId = ?							");
			selectQry.append("	AND	RGTN = ?							");
			if ("SEND".equalsIgnoreCase(remitType)) {
				selectQry.append("	AND	isSendCommissionCal = 'C'		");
			} else if ("RECV".equalsIgnoreCase(remitType)) {
				selectQry.append("	AND	isRecvCommissionCal = 'C'		");
				selectQry.append("	AND	isRecvCommissionCalculated = 'N'		");
			}

			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getRgtnChecked selectQry : " + selectQry + "\n params : " + params + "\n result : "
						+ result.size(), logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in getRgtnChecked inner", logFileName, logName, t, Logger.CRITICAL);
			}
		} catch (Throwable t) {
			Logger.log("Error in getRgtnChecked outer", logFileName, logName, t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public String getCheckAgencyTypeId(String groupId,String agencyId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                	= new ArrayList();
		String agencyTypeIdRes	= "";

		try
		{  
			selectQry.append(" SELECT TOP 1																	");
			selectQry.append("		AGENCYTYPEID															");//0
			selectQry.append(" FROM																			");
			selectQry.append(" 	 	AGENCYMASTER															");
			selectQry.append(" WHERE  																		");
			selectQry.append("		groupid = ?																");
			selectQry.append(" AND ISACTIVE='Y'																");
			selectQry.append(" AND agencyId = ?																");

			params.add(groupId);
			paramTypes.add(0);
			params.add(agencyId);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getCheckAgencyTypeId selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
				
				if(result != null && result.size() > 0)
				{
					for(int i=0;i<result.size();i++)
					{
						String [] temp21	= (String [])result.get(i);
						agencyTypeIdRes = temp21[0] == null ? "N" : temp21[0];
					}
				}
			}
			catch (Throwable t)
			{
				Logger.log("Error in getCheckAgencyTypeId inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCheckAgencyTypeId outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return agencyTypeIdRes.toUpperCase();
	}
}
