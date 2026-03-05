package com.api.remitGuru.component.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class OTPReconDeamon {

	SQLRepository repository = new SQLRepository();

	RGUtil rgUtil = new RGUtil();
	private static final String logFileName = "OTPRecon";
	private static final String callingFileName = "OTPReconDeamon";

	public void generateOTPRecon(String groupId, String reportDate) {

		List<String[]> daemonResult = new ArrayList<>();
		String daemonStatus = "0";
		String daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "GENERATE_OTP_RECON_DAEMON");
		} catch (Exception e) {
			Logger.log("GENERATE_OTP_RECON_DAEMON () >> Exception in checking Daemon Status groupId : " + groupId, callingFileName, logFileName, e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && !daemonResult.isEmpty()) {
			for (int i = 0; i < daemonResult.size(); i++) {
				String[] temp = daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("GENERATE_OTP_RECON_DAEMON >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, callingFileName, logFileName, null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) {

			// get all the records of the previous day from DB
			List<String[]> e2faRecordsForTheDay = getE2FARecordsForTheDay(groupId, reportDate);
			// Process the data
			if (e2faRecordsForTheDay == null || e2faRecordsForTheDay.isEmpty()) {
				return;
			}

			Logger.log("e2faRecordsForTheDay size :" + e2faRecordsForTheDay.size(), callingFileName, logFileName, null, Logger.INFO, groupId);
			Map<String, List<E2FAObject>> dataMap = processE2FARecords(groupId, e2faRecordsForTheDay);

			// create file and save it to a location
			if (dataMap.isEmpty()) {
				Logger.log("e2faRecordsForTheDay is empty :" + dataMap, callingFileName, logFileName, null, Logger.INFO, groupId);
				return;
			}

			List<String> otpReconList = formatOTPReconData(dataMap);
			if (otpReconList.isEmpty()) {
				Logger.log("otpReconList is empty :" + dataMap, callingFileName, logFileName, null, Logger.INFO, groupId);
				return;
			}

			generateFile(groupId, otpReconList);
		}
	}

	private List<String[]> checkDaemonStatus(String groupId, String daemonName) {
		ArrayList<String[]> daemonResult = new ArrayList<>();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");

		if (!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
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
			Logger.log("Error in checkDaemonStatus", callingFileName, logFileName, t, Logger.CRITICAL, groupId);
		}

		return daemonResult;
	}

	private List<String[]> getE2FARecordsForTheDay(String groupId, String date) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList<String[]> result = new ArrayList<>();

		query.append(" SELECT    							");
		query.append(" ID, GROUPID, USERID, STATUS,  		");
		query.append(" OPERATION, APIREQUEST, APIRESPONSE, 	");
		query.append(" CREATEDBY, CREATEDDATE, TXNID, 		");
		query.append(" OTPTYPE, MOBILENO					");
		query.append(" FROM									");
		query.append(" E2FAREQRESDTLS 						");
		query.append(" WHERE								");
		query.append(" GROUPID = ?							");
		query.append(" AND 									");
		query.append(" TO_CHAR(CREATEDDATE, 'YYYYMMDD') 	");
		query.append(" =  									");
		if (date != null && !date.isEmpty()) {
			query.append(" TO_CHAR(TO_DATE(?, 'YYYY-MM-DD'), 'YYYYMMDD') ");
		} else {
			query.append(" TO_CHAR(SYSDATE-1, 'YYYYMMDD')	");
		}
		params.add(groupId);
		paramTypes.add(0);

		if (date != null && !date.isEmpty()) {
			params.add(date);
			paramTypes.add(0);
		}

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getTransactionStatusDetailsLists", callingFileName, logFileName, t, Logger.CRITICAL, groupId);
		}
		return result;
	}

	private Map<String, List<E2FAObject>> processE2FARecords(String groupId, List<String[]> e2faRecordsForTheDay) {

		Map<String, List<E2FAObject>> dataMap = new HashMap<>();

		for (int x = 0; x < e2faRecordsForTheDay.size(); x++) {

			String[] temp = e2faRecordsForTheDay.get(x);
			try {

				String id = temp[0] == null ? "" : temp[0];
				String groupIdFromDB = temp[1] == null ? "" : temp[1];
				String userId = temp[2] == null ? "" : temp[2];
				// String status = temp[3] == null ? "" : temp[3];
				String operation = temp[4] == null ? "" : temp[4];
				String apiRequest = temp[5] == null ? "" : temp[5];
				String apiResponse = temp[6] == null ? "" : temp[6];
				// String createdBy = temp[7] == null ? "" : temp[7];
				String createdDate = temp[8] == null ? "" : temp[8];
				String txnId = temp[9] == null ? "" : temp[9];
				String otpType = temp[10] == null ? "" : temp[10];
				String mobileNo = temp[11] == null ? "" : temp[11];

				if (apiRequest.isEmpty()) {
					continue; // no request then continue with next record
				}

				// check if its a generate or verify - E2FA_GENERATE_OTP | E2FA_VALIDATE_OTP
				JSONObject parsedRequest = new JSONObject(apiRequest);
				JSONObject requestString = null;
				if (parsedRequest.has("GenerateOTPRestRequestDTO")) {
					requestString = parsedRequest.getJSONObject("GenerateOTPRestRequestDTO").getJSONObject("requestString");
				} else if (parsedRequest.has("VerifyOTPRestRequestDTO")) {
					requestString = parsedRequest.getJSONObject("VerifyOTPRestRequestDTO").getJSONObject("requestString");
				} else {
					continue; // invalid request, continue with next record
				}

				// get refNo from request , i.e ORN
				String orn = requestString.has("refNo") ? requestString.getString("refNo") : "";
				// get linkData - mobileNo or email
				String linkData = requestString.has("linkData") ? requestString.getString("linkData") : "";

				// get datatimeGen from response if its a generate otp request | "datatimeGen":"11/16/2022 10:34" || DDMMYY & HHMMSS
				String datatimeGen = "";
				String statusCode = "";
				try {
					if (!apiResponse.isEmpty() && parsedRequest.has("GenerateOTPRestRequestDTO")) {
						datatimeGen = new JSONObject(apiResponse).getJSONObject("responseString").getString("datatimeGen");
					} else if (!apiResponse.isEmpty() && parsedRequest.has("VerifyOTPRestRequestDTO")) {
						JSONObject responseString = new JSONObject(apiResponse).getJSONObject("responseString");
						statusCode = responseString.has("statusCode") ? responseString.getString("statusCode") : "";
					}
				} catch (Exception e) {
					Logger.log("Error in parsing E2FA response ", callingFileName, logFileName, e, Logger.CRITICAL, groupId);
				}

				String txnDate = "";
				String txnTime = "";
				try {
					SimpleDateFormat outputFormat = new SimpleDateFormat("ddMMyy-HHmmss");
					if (datatimeGen.isEmpty()) {
						// get createdDate from DB
						SimpleDateFormat fromUser = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						String formatedDate = outputFormat.format(fromUser.parse(createdDate));
						String[] split = formatedDate.split("-");
						txnDate = split[0];
						txnTime = split[1];
					} else {
						SimpleDateFormat fromUser = new SimpleDateFormat("MM/dd/yyyy HH:mm");
						String formatedDate = outputFormat.format(fromUser.parse(datatimeGen));
						String[] split = formatedDate.split("-");
						txnDate = split[0];
						txnTime = split[1];
					}
				} catch (ParseException e) {
					Logger.log("Error in parsing date for OTP Recon", callingFileName, logFileName, e, Logger.CRITICAL, groupId);
				}

				String channelId = (orn.isEmpty() || orn.length() < 2) ? "" : orn.substring(0, 2);

				// if they are matching add them under one refNo in map
				if (dataMap.containsKey(orn)) {
					dataMap.get(orn).add(new E2FAObject(id, groupIdFromDB, userId, operation, txnId, channelId, orn, linkData, txnDate, txnTime, otpType, statusCode, mobileNo));
				} else {
					List<E2FAObject> list = new ArrayList<>();
					list.add(new E2FAObject(id, groupIdFromDB, userId, operation, txnId, channelId, orn, linkData, txnDate, txnTime, otpType, statusCode, mobileNo));
					dataMap.put(orn, list);
				}
			} catch (Throwable t) {
				Logger.log("Error in processE2FARecords", callingFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		}

		Logger.log("processE2FARecords :" + dataMap, callingFileName, logFileName, null, Logger.INFO, groupId);

		return dataMap;
	}

	private List<String> formatOTPReconData(Map<String, List<E2FAObject>> dataMap) {
//		Caller (Channel) id: Application Identifier: 2 digit: numeric: static value (45 for REMITNOW)
//		ORN: as given above
//		Mobile number| linkData : Mobile number without prefix : 10 digit : numeric / 
//		Transaction date: Date: DDMMYY : 6 digit : numeric (without field separator)
//		Transaction time: Time: HHMMSS : 6 digit : numeric (without field separator)
//	    Transaction Type: <Char>
//		Transaction Name: <Char>
//		Generation/Verification : G/V : If the transaction has only been generated then 'G', If the transaction has been generated and verified the 'V'
//		Status: 0/1, When the transaction is successful "0", when its failed for any reason "1".
//		Field separator:  " , " (comma)
//		Sample Record : 45,451081823456789,9000098200,140818,144015,Registration,Registration,V,0

		List<String> otpReconList = new ArrayList<>();

		for (Map.Entry<String, List<E2FAObject>> e2faEntry : dataMap.entrySet()) {

			List<E2FAObject> list = e2faEntry.getValue();

			E2FAObject otpGeneration = null;
			E2FAObject otpVerification = null;
			// check if its a generate or verify - E2FA_GENERATE_OTP | E2FA_VALIDATE_OTP
			for (E2FAObject e2fa : list) {
				if (e2fa.getOperation().equals("E2FA_GENERATE_OTP")) {
					otpGeneration = e2fa;
				} else if (e2fa.getOperation().equals("E2FA_VALIDATE_OTP")) {
					otpVerification = e2fa;
				}
			}

			if (otpGeneration == null) {
				continue;
			}

			String mobileNo = otpGeneration.getMobileNo();
			if (mobileNo != null && !mobileNo.isEmpty() && !mobileNo.contains("0000000000") && mobileNo.contains("-")) {
				mobileNo = mobileNo.split("-")[1];
			} else {
				mobileNo = "";
			}

			StringBuilder builder = new StringBuilder();
			builder.append(otpGeneration.getChannelId()).append(",");
			builder.append(otpGeneration.getOrn()).append(",");
			builder.append(mobileNo).append(",");
			builder.append(otpGeneration.getTxnDate()).append(",");
			builder.append(otpGeneration.getTxnTime()).append(",");

			// Transaction Type & Transaction Name
			switch (otpGeneration.getOtpType()) {
			case "TX":
				builder.append("Transaction").append(",");
				builder.append("Transaction").append(",");
				break;
			case "EP":
			default:
				builder.append("Registration").append(",");
				builder.append("Registration").append(",");
				break;
			}

			if (otpVerification != null && otpVerification.getOrn() != null && !otpVerification.getOrn().isEmpty()) {
				builder.append("V").append(",");
			} else {
				builder.append("G").append(",");
			}

			if (otpVerification != null && otpVerification.getStatusCode() != null && !otpVerification.getStatusCode().isEmpty() && otpVerification.getStatusCode().equals("00")) {
				builder.append("0");
			} else {
				builder.append("1");
			}

			otpReconList.add(builder.toString());

		}

//		Caller (Channel) id: 45
//		Record count : numeric 10 digit
//		Date : date DDMMYY : 6 digit : numeric ( without field separator)
//		Sample footer => 45,41986,140818
		StringBuilder footer = new StringBuilder();
		String firstRecord = otpReconList.get(0);
		String channelId = (firstRecord.isEmpty() || firstRecord.length() < 2) ? "45" : firstRecord.substring(0, 2);
		String dateForFooter = new SimpleDateFormat("ddMMyy").format(new Date()); // DDMMYY

		footer.append(channelId).append(",").append(otpReconList.size()).append(",").append(dateForFooter);
		otpReconList.add(footer.toString());

		return otpReconList;
	}

	private void generateFile(String groupId, List<String> otpReconList) {

		BufferedWriter writer = null;
		try {

			String fileLocation = EnvProperties.getValue("OTP_RECON_FILE_LOCATION"); // PATH/
			String fileName = EnvProperties.getValue("OTP_RECON_FILE_NAME"); // REMITNOW_
			String dateForFileName = new SimpleDateFormat("yyMMdd").format(new Date()); // YYMMDD

			Files.createDirectories(Paths.get(fileLocation));

			String filePath = fileLocation + fileName + dateForFileName + ".csv"; // (REMITNOW_YYMMDD.csv)

			writer = new BufferedWriter(new FileWriter(new File(filePath)));

			for (String data : otpReconList) {
				writer.append(data).append("\n");
			}

		} catch (IOException e) {
			Logger.log("Error in generateFile : " + otpReconList, callingFileName, logFileName, e, Logger.CRITICAL, groupId);
		} finally {
			try {
				writer.close();
			} catch (IOException e) {
				Logger.log("Error in generateFile : " + otpReconList, callingFileName, logFileName, e, Logger.CRITICAL, groupId);
			}
		}

	}

	class E2FAObject {

		String id;
		String groupId;
		String userId;
		String operation;
		String txnId;
		String channelId;
		String orn;
		String linkData;
		String txnDate;
		String txnTime;
		String otpType;
		String statusCode;
		String mobileNo;

		public E2FAObject() {
		}

		public E2FAObject(String id, String groupId, String userId, String operation, String txnId, String channelId, String orn, String linkData, String txnDate, String txnTime, String otpType, String statusCode, String mobileNo) {
			super();
			this.id = id;
			this.groupId = groupId;
			this.userId = userId;
			this.operation = operation;
			this.txnId = txnId;
			this.channelId = channelId;
			this.orn = orn;
			this.linkData = linkData;
			this.txnDate = txnDate;
			this.txnTime = txnTime;
			this.otpType = otpType;
			this.statusCode = statusCode;
			this.mobileNo = mobileNo;
		}

		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

		public String getGroupId() {
			return groupId;
		}

		public void setGroupId(String groupId) {
			this.groupId = groupId;
		}

		public String getUserId() {
			return userId;
		}

		public void setUserId(String userId) {
			this.userId = userId;
		}

		public String getOperation() {
			return operation;
		}

		public void setOperation(String operation) {
			this.operation = operation;
		}

		public String getTxnId() {
			return txnId;
		}

		public void setTxnId(String txnId) {
			this.txnId = txnId;
		}

		public String getChannelId() {
			return channelId;
		}

		public void setChannelId(String channelId) {
			this.channelId = channelId;
		}

		public String getOrn() {
			return orn;
		}

		public void setOrn(String orn) {
			this.orn = orn;
		}

		public String getLinkData() {
			return linkData;
		}

		public void setLinkData(String linkData) {
			this.linkData = linkData;
		}

		public String getTxnDate() {
			return txnDate;
		}

		public void setTxnDate(String txnDate) {
			this.txnDate = txnDate;
		}

		public String getTxnTime() {
			return txnTime;
		}

		public void setTxnTime(String txnTime) {
			this.txnTime = txnTime;
		}

		public String getOtpType() {
			return otpType;
		}

		public void setOtpType(String otpType) {
			this.otpType = otpType;
		}

		public String getStatusCode() {
			return statusCode;
		}

		public void setStatusCode(String statusCode) {
			this.statusCode = statusCode;
		}

		public String getMobileNo() {
			return mobileNo;
		}

		public void setMobileNo(String mobileNo) {
			this.mobileNo = mobileNo;
		}

		@Override
		public String toString() {
			return "E2FAObject [id=" + id + ", groupId=" + groupId + ", userId=" + userId + ", operation=" + operation + ", txnId=" + txnId + ", channelId=" + channelId + ", orn=" + orn + ", linkData=" + linkData + ", txnDate=" + txnDate + ", txnTime=" + txnTime + ", otpType=" + otpType + ", statusCode=" + statusCode + ", mobileNo=" + mobileNo
					+ "]";
		}

	}

}
