package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.Map;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.BankController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.webapi.entity.TransactionDataResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionRefNoRequestDTO;
import com.api.remitGuru.webapi.service.Transactions;

public class RexTransactionStatusUpdateHandler {

	private static final String callerFileName = "RexStatusUpdateDaemon", logFileName = "RexTransactionStatusUpdateHandler";
	private SQLRepository repository = new SQLRepository();

	public int insertRexData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);

		try {
			insQry.append(" INSERT INTO RexReqResDtls (		");
			insQry.append("			groupId,						");// 0
			insQry.append("			userId,							");// 1
			insQry.append("			rgtn,							");// 2
			insQry.append("			txnRefNo,						");// 3
			insQry.append("			mtRefNo,						");// 4
			insQry.append("			txnStatus,						");// 5
			insQry.append("			authorizeTxnStatus,				");// 6
			insQry.append("			createdBy,						");// 7
			insQry.append("			createdUlId,					");// 8
			insQry.append("			createdDate  )	VALUES	(		");
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,			    			");// 1
			insQry.append("		      ?,			    			");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 6
			insQry.append("		      ?,							");// 7
			insQry.append("		      ?,							");// 8
			insQry.append("		 " + Constants.currentdatetime + " )	");// createdDate

			params.add(data.get(0)); // groupId
			paramTypes.add(0);
			params.add(data.get(1)); // userId
			paramTypes.add(0);
			params.add(data.get(2)); // rgtn
			paramTypes.add(0);
			params.add(data.get(3)); // txnRefNo
			paramTypes.add(0);
			params.add(data.get(4)); // mtRefNo
			paramTypes.add(0);
			params.add(data.get(5)); // txnStatus
			paramTypes.add(0);
			params.add(data.get(6)); // authorizeTxnStatus
			paramTypes.add(0);
			params.add(data.get(7)); // createdBy
			paramTypes.add(0);
			params.add(data.get(8)); // createdUlId
			paramTypes.add(0);

			try {
				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertRexData inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertRexData outer catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	public void callSendAndAuthorizeTransaction(String groupId, String userId, String txnRefNo, String rgtn, String viaStatusCode) {
		try {
			// get transaction details
			TransactionRefNoRequestDTO txnRefNoReqDto = new TransactionRefNoRequestDTO();
			java.security.SecureRandom random = new java.security.SecureRandom();
			txnRefNoReqDto.setRequestId(random.nextLong() + "");
			txnRefNoReqDto.setRequestType("TXNDETAILS");
			txnRefNoReqDto.setGroupId(groupId);
			txnRefNoReqDto.setUserId(userId);
			txnRefNoReqDto.setRemitRequestId(random.nextLong() + "");
			txnRefNoReqDto.setTxnRefNo(txnRefNo);
			txnRefNoReqDto.setRgtn(rgtn);
			TransactionDataResponseDTO transactionDataDto = new Transactions().getTransactionDtl(txnRefNoReqDto);

			ArrayList<String[]> result = new ArrayList<String[]>();

			// get receiver details
			ArrayList<String> userData = new ArrayList<String>();
			userData.add(groupId);
			userData.add(userId);
			userData.add(""); // loginid
			userData.add(transactionDataDto.getReceiverNickName());
			userData.add(""); // search
			result = new ReceiverController().getReceiverDetails(userData);
			String[] receiver = (String[]) result.get(0);

			// get sender details
			RGUserController usrCntrl = new RGUserController();
			String loginid = usrCntrl.getLoginId(groupId, userId);
			result = usrCntrl.getSenderDetailsPartner(groupId, loginid, userId);
			String[] sender = (String[]) result.get(0);

			ArrayList<String> txnData = new ArrayList<>();
			txnData.add(groupId); // 0
			txnData.add(userId); // 1
			txnData.add(""); // 2 getCustomerNo
			txnData.add(sender[0] == null ? "" : sender[0]); // 3 getSenderFirstName
			txnData.add(sender[2] == null ? "" : sender[2]); // 4 getSenderLastName
			txnData.add(sender[1] == null ? "" : sender[1]); // 5 getSenderMiddleName1
			txnData.add(sender[4] == null ? "" : sender[4]); // 6 getSenderDOB
			txnData.add(sender[3] == null ? "" : sender[3].trim()); // 7 getSenderGender
			txnData.add(sender[8] == null ? "" : sender[8] + sender[20] == null ? "" : sender[20]); // 8 getSenderAddress
			txnData.add(sender[11] == null ? "" : sender[11]); // 9 getSenderPostorZipCode
			txnData.add((sender[10] == null || "NA".equals(sender[10])) ? "" : sender[10]); // 10 getSenderStateorCounty
			txnData.add(sender[9] == null ? "" : sender[9]); // 11 getSenderCity
			txnData.add(sender[12] == null ? "" : sender[12]); // 12 getSenderCountryCode
			txnData.add(sender[7] == null ? "" : sender[7]); // 13 getSenderTelephone / mobileNo
			txnData.add(sender[87] == null ? "" : sender[87]); // 14 getSenderDocType - uniqueIdentifierType
			txnData.add(sender[55] == null ? "" : sender[55]); // 15 getSenderDOC - uniqueIdentifierValue
			txnData.add(""); // 16 getSenderDOCDateOfIssue
			txnData.add(""); // 17 getSenderDOCDateOfExpiry
			txnData.add(""); // 18 getSenderDOCCountryOfIssue
			txnData.add(sender[69] == null ? "" : sender[69]); // 19 getSenderPlaceOfBirth
			txnData.add(sender[23] == null ? "" : sender[23]); // 20 getSenderOccupation
			txnData.add(sender[112] == null ? "" : sender[112]); // 21 getSenderSocialSecurityNo
			txnData.add(""); // 22 getSenderStateOfIssue
			txnData.add(sender[26] == null ? "" : sender[26]); // 23 getSenderNationality
			txnData.add(""); // 24 getReceiverNo
			txnData.add(receiver[6] == null ? "" : receiver[6]); // 25 getReceiverFirstName
			txnData.add(receiver[8] == null ? "" : receiver[8]); // 26 getReceiverLastName
			txnData.add(receiver[7] == null ? "" : receiver[7]); // 27 getReceiverMiddleName1
			txnData.add(receiver[10] == null ? "" : receiver[10]); // 28 getReceiverDOB
			txnData.add(receiver[9] == null ? "" : receiver[9]); // 29 getReceiverGender
			txnData.add(transactionDataDto.getRecvAddress() == null ? "" : transactionDataDto.getRecvAddress()); // 30 getRecvAddress
			txnData.add(transactionDataDto.getRecvZipCode() == null ? "" : transactionDataDto.getRecvZipCode()); // 31 getRecvZipCode
			txnData.add(receiver[13] == null ? "" : receiver[13]); // 32 getReceiverStateorCounty
			txnData.add(receiver[14] == null ? "" : receiver[14]); // 33 getReceiverCity
			txnData.add(transactionDataDto.getRecvCountry() == null ? "" : transactionDataDto.getRecvCountry()); // 34 getRecvCountry
			txnData.add(transactionDataDto.getRecvMobileNo() == null ? "" : transactionDataDto.getRecvMobileNo()); // 35 getRecvMobileNo
			txnData.add(""); // 36 getReceiverEmail
			txnData.add(receiver[32] == null ? "" : receiver[32]); // 37 getReceiverDocType
			txnData.add(receiver[33] == null ? "" : receiver[33]); // 38 getReceiverDOC
			txnData.add(""); // 39 getReceiverDOCDateOfIssue
			txnData.add(""); // 40 getReceiverDOCDateOfExpiry
			txnData.add(""); // 41 getReceiverDOCCountryOfIssue
			txnData.add(""); // 42 getReceiverPlaceOfBirth
			txnData.add(""); // 43 getTestQuestion
			txnData.add(""); // 44 getTestAnswer
			txnData.add("FAM"); // 45 getReasonForPayment - FAM-Family,SAV-Savings,TRE-Trade Remittance
			txnData.add(transactionDataDto.getSourceOfFund() == null ? "" : transactionDataDto.getSourceOfFund()); // 46 SourceOfFund
			txnData.add(receiver[23] == null ? "" : receiver[23]); // 47 getBankAccount
			txnData.add(receiver[26] == null ? "" : receiver[26]); // 48 getBank
			txnData.add(receiver[25] == null ? "" : receiver[25]); // 49 getLocalBankCode
			txnData.add(receiver[27] == null ? "" : receiver[27]); // 50 getBankBranch

			ArrayList bankResult = new BankController().getBankDetailsforIFSCAndBankName(groupId, receiver[25] == null ? "" : receiver[25], receiver[27] == null ? "" : receiver[27]);
			if (bankResult != null && bankResult.size() > 0) {
				String[] temp1 = (String[]) bankResult.get(0);
				txnData.add(temp1[6] == null ? "" : temp1[6]); // 51 getBankAddress
			} else {
				txnData.add(""); // 51 getBankAddress
			}

			txnData.add(receiver[28] == null ? "" : receiver[28]); // 52 getBankCity
			txnData.add(""); // 53 getiBAN
			txnData.add(receiver[29] == null ? "" : receiver[29]); // 54 getBankState
			txnData.add(receiver[12] == null ? "" : receiver[12]); // 55 getBankCountry
			txnData.add("0"); // 56 getcPFNumber - Default to 0 (zero) if not applicable
			txnData.add(transactionDataDto.getSendModeCode() == null ? "" : transactionDataDto.getSendModeCode()); // 57 getBankAccountType - 1-NRE, 2 -NRO, 3- Savings, 4-Current
			txnData.add(transactionDataDto.getRecvMobileNo() == null ? "" : transactionDataDto.getRecvMobileNo()); // 58 getRecvMobileNo
			txnData.add(receiver[55] == null ? "" : receiver[55]); // 59 getRelationship
			txnData.add(""); // 60 getTransServiceType - Its optional , 2 - IMPS, 3 - Own Bank Transfer ( India), 4 - NEFT,5 - RTGS,6 - UPI , India Bank - If the value is 2 for this tag, system will sent the transaction in IMPS mode, Else as NEFT.
			txnData.add(sender[36] == null ? "" : sender[36]); // 61 getEmployerName
			txnData.add(""); // 62 getEmployerAddress
			txnData.add(""); // 63 getEmployerPhone
			txnData.add(""); // 64 getSwiftCode - bank account connected via plaid, no swift data available
			txnData.add(""); // 65 getSortCode - Mandatory for United Kingdom, so left blank
			txnData.add(""); // 66 getAccountType , Beneficiary Account Type - Optional - I for Individual, C for Company
			txnData.add(""); // 67 getTransitNo
			txnData.add(""); // 68 getaCHCode
			txnData.add(""); // 69 getReceiverNationality
			txnData.add(rgtn); // 70 getPartnerTransactionNo
			txnData.add(transactionDataDto.getBookingDate() == null ? "" : transactionDataDto.getBookingDate()); // 71 getProcessDateTime
			txnData.add(transactionDataDto.getSendCountry() == null ? "" : transactionDataDto.getSendCountry()); // 72 getSourceCountry
			txnData.add(transactionDataDto.getEnteredAmtCurrency() == null ? "" : transactionDataDto.getEnteredAmtCurrency()); // 73 getSourceCurrency
			String[] countryCurrecny = transactionDataDto.getRecvCountry().split("-");
			txnData.add(countryCurrecny[0]); // 74 getDestinationCountry
			txnData.add(countryCurrecny[1]); // 75 getDestinationCurrency
			txnData.add("5"); // 76 getProductId 1 Cash, 5 Bank, 7 Card, 8 Wallet
			txnData.add(transactionDataDto.getSendAmount() == null ? "" : transactionDataDto.getSendAmount()); // 77 getLocalAmount
			txnData.add(transactionDataDto.getRecvAmount() == null ? "" : transactionDataDto.getRecvAmount()); // 78 getPayoutAmount
			txnData.add(transactionDataDto.getExRate() == null ? "" : transactionDataDto.getExRate()); // 79 getExchangeRate
			txnData.add(""); // 80 getPayoutAgentID
			txnData.add(transactionDataDto.getTotalFee() == null ? "" : transactionDataDto.getTotalFee()); // 81 getTransferCharge

			RexIntegration integration = new RexIntegration();
			Map<String, Object> txnResponse = integration.sendTransaction(txnData);

			if (txnResponse != null && txnResponse.isEmpty() && txnResponse.containsKey("MTRefNo") && txnResponse.get("MTRefNo") != null) {
				ArrayList<String> authorizeTxnData = new ArrayList<>();
				authorizeTxnData.add(groupId);
				authorizeTxnData.add(userId);
				String mtRefNo = (String) txnResponse.get("MTRefNo");
				String txnStatus = (String) txnResponse.get("Status");
				authorizeTxnData.add(mtRefNo);
				Map<String, Object> authorizeTransaction = integration.authorizeTransaction(authorizeTxnData);

				String authorizeTxnStatus = "";
				if (authorizeTransaction != null && authorizeTransaction.isEmpty() && authorizeTransaction.containsKey("Status") && authorizeTransaction.get("Status") != null) {
					authorizeTxnStatus = (String) authorizeTransaction.get("Status");
				}

				// add record in RexTxnStatusDetails table
				ArrayList<String> inserData = new ArrayList<>();
				inserData.add(groupId);
				inserData.add(userId);
				inserData.add(rgtn);
				inserData.add(txnRefNo);
				inserData.add(mtRefNo);
				inserData.add(txnStatus);
				inserData.add(authorizeTxnStatus);
				inserData.add(userId);
				inserData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				insertRexData(inserData);

			} else {
				Logger.log("callSendAndAuthorizeTransaction RexTransaction not created for RGTN = " + rgtn, "ViAmericaDaemon.java", "RexTransactionStatusUpdateHandler", null, Logger.INFO, groupId);
			}

		} catch (Throwable t) {
			Logger.log("callSendAndAuthorizeTransaction for RGTN = " + rgtn, "ViAmericaDaemon.java", "RexTransactionStatusUpdateHandler", null, Logger.INFO, groupId);
		}
	}

}
