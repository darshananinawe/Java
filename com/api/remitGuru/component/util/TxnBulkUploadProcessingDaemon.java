package com.api.remitGuru.component.util;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.webapi.entity.ExchangeRateRequestDTO;
import com.api.remitGuru.webapi.entity.ExchnageRateResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionRequestDTO;
import com.api.remitGuru.webapi.entity.TransactionResponseDTO;
import com.api.remitGuru.webapi.service.ExchangeRate2;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;

public class TxnBulkUploadProcessingDaemon {

	private SQLRepository repository = new SQLRepository();

	// RGUtil rgUtil = new RGUtil();

	private TxnBulkUploadUtils txnBulkUploadUtils = new TxnBulkUploadUtils();

	private static final String CALLER_FILE_NAME = "TxnBulkUploadProcessingDaemon";
	private static final String LOG_FILE_NAME = "TxnBulkUploadProcessingDaemon";

	@SuppressWarnings({ "rawtypes" })
	public void startTxnBulkUploadProcessingDaemon(String groupId) {
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = txnBulkUploadUtils.checkDaemonStatus(groupId, "TXN_RECORD_PROCESSING_DEAMON");
		} catch (Exception e) {
			Logger.log("TXN_RECORD_PROCESSING_DEAMON () >> Exception in checking Daemon Status groupId : " + groupId, CALLER_FILE_NAME, LOG_FILE_NAME, e, Logger.CRITICAL, groupId);
		}

		if (daemonResult == null || daemonResult.isEmpty()) {
			Logger.log("TXN_RECORD_PROCESSING_DEAMON Not Found :" + daemonResult, CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.INFO, groupId);
			return;
		}

		for (int i = 0; i < daemonResult.size(); i++) {
			String temp[] = (String[]) daemonResult.get(i);
			daemonStatus = temp[1];
			daemonIsActive = temp[2];
		}

		if (!daemonStatus.equals("1") && !daemonIsActive.equals("Y")) {
			Logger.log("TXN_RECORD_PROCESSING_DEAMON Status :" + daemonStatus + ": Daemon Active :" + daemonIsActive, CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.INFO, groupId);
			return;
		}

		Logger.log("TXN_RECORD_PROCESSING_DEAMON >> Processing Started", CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.INFO, groupId);

		try {
			// get records for processing which are ready for booking and approved by checker
			// U - uploaded, V - valid, E - error, M - maker approved, C - checker approved
			List<String[]> recordsForProcessing = getUploadedRecords(groupId, "C");
			if (recordsForProcessing != null && !recordsForProcessing.isEmpty()) {
				validateInsertedRecords(groupId, recordsForProcessing);
			} else {
				Logger.log("No records found for processing  ", CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("4003 Error in calling getRecordsForProcessing()  ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
		}
	}

	private List<String[]> getUploadedRecords(String groupId, String recordStatus) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer selQry = new StringBuffer();
		ArrayList<String[]> result = new ArrayList<>();
		try {

			selQry.append(" SELECT							");
			selQry.append(" groupId					,		"); // 0
			selQry.append(" txnFileId				,		"); // 1
			selQry.append(" userId					,		"); // 2
			selQry.append(" roleId					,		"); // 3
			selQry.append(" loginId					,		"); // 4
			selQry.append(" corporateId				,		"); // 5
			selQry.append(" countryCode				,		"); // 6
			selQry.append(" agentId					,		"); // 7
			selQry.append(" branchId  				,		"); // 8
			selQry.append(" sendCountryCode			,		"); // 9
			selQry.append(" sendCurrencyCode		,		"); // 10
			selQry.append(" recvCountryCode			,		"); // 11
			selQry.append(" recvCurrencyCode		,		"); // 12
			selQry.append(" sendAmount				,		"); // 13
			selQry.append(" recvAmount				,		"); // 14
			selQry.append(" recvUserId				,		"); // 15
			selQry.append(" programCode				,		"); // 16
			selQry.append(" receiveModeCode			,		"); // 17
			selQry.append(" purpose  				,		"); // 18
			selQry.append(" sourceOfFunds			,		"); // 19
			selQry.append(" personalMsg				,		"); // 20
			selQry.append(" backendChargeAppliedTo  ,		"); //
			selQry.append(" payModeType1			,		"); //
			selQry.append(" payModeTypeAmount1  	,		"); //
			selQry.append(" payModeType2			,		"); //
			selQry.append(" payModeTypeAmount2		,		"); // 25
			selQry.append(" payModeType3			,		"); //
			selQry.append(" payModeTypeAmount3		,		"); //
			selQry.append(" payModeType4			,		"); //
			selQry.append(" payModeTypeAmount4		,		"); //
			selQry.append(" payModeType5			,		"); // 30
			selQry.append(" payModeTypeAmount5 		,		"); //
			selQry.append(" recordStatus			,		"); //
			selQry.append(" uploadedBy				,		"); //
			selQry.append(" uploadDate				,		"); //
			selQry.append(" createdBy				,		"); // 35
			selQry.append(" createdDate				,		"); // 36
			selQry.append("	uploadedBy				, 		"); // 37
			selQry.append("	updatedBy				,		"); // 38
			selQry.append("	processingPartner		,		"); // 39
			selQry.append("	txnRecordId						"); // 40
			selQry.append(" FROM							");
			selQry.append(" 		TxnBulkUploadRecords 	");
			selQry.append(" WHERE 							");
			selQry.append("			groupId		 = ?		");
			selQry.append(" AND 	recordStatus = ? 		");

			params.add(groupId); // groupId
			paramTypes.add(0);

			params.add(recordStatus); // recordStatus
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				Logger.log("Error in getUploadedRecords inner ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
			}

		} catch (Throwable t) {
			Logger.log("Error in getUploadedRecords outer ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, groupId);
		}
		return result;
	}

	private void validateInsertedRecords(String groupId, List<String[]> uploadedRecords) {

		if (uploadedRecords != null && !uploadedRecords.isEmpty()) {

			Map<String, String> purposeMap = txnBulkUploadUtils.getPurpose(groupId, "");
			ExchangeRate2 exchangeRate2 = new ExchangeRate2();
			SecureRandom random = new SecureRandom();
			for (String[] txnRecord : uploadedRecords) {

				String txnFileId = txnRecord[1];
				String txnRecordId = txnRecord[40];
				// String countryCode = txnRecord[6];
				String agentId = txnRecord[7];
				String branchId = txnRecord[8];

				boolean errorOccurred = false;
				String error = "";
				try {

					String agencyId = txnBulkUploadUtils.getAgencyIdOfAgent(groupId, agentId);
					Map<String, String> paymentModesMap = txnBulkUploadUtils.getPaymentModes(groupId, branchId, agencyId);

					TransactionRequestDTO txnReqDto = new TransactionRequestDTO();

					// Get Exchange Rate Token
					ExchnageRateResponseDTO exRateAPIRespDTO = getExchangeRate(groupId, agencyId, exchangeRate2, txnRecord);
					if (exRateAPIRespDTO != null && exRateAPIRespDTO.getExRateToken() != null) {
						txnReqDto.setExRateToken(exRateAPIRespDTO.getExRateToken());
					}

					txnReqDto.setRequestId(random.nextLong() + "");
					txnReqDto.setChannelId("BRANCH");
					txnReqDto.setClientId(txnRecord[0]);
					txnReqDto.setGroupId(txnRecord[0]);
					txnReqDto.setSessionId(random.nextLong() + "");
					txnReqDto.setIpAddress("0.0.0.0");
					txnReqDto.setRequestType("BOOKTRANSACTION");
					txnReqDto.setTxnType("TxnPage");
					txnReqDto.setPageName("TXNREVIEW");

					txnReqDto.setUserId(txnRecord[5]); // corporateId/sendUserId 5
//					txnReqDto.setCountryCode(txnRecord[6]); // 6 - not required
					txnReqDto.setAgentId(txnRecord[7]); // 7 agentId
					txnReqDto.setBranchId(txnRecord[8]); // 8 branchId
					txnReqDto.setEntityId(agencyId); // agencyId

					txnReqDto.setSendCountryCode(txnRecord[9]); // 9
					txnReqDto.setSendCurrencyCode(txnRecord[10]);// 10
					txnReqDto.setSendModeCode("CIP");
					txnReqDto.setEnteredAmtCurrency(txnRecord[10]);
					txnReqDto.setRecvCountryCode(txnRecord[11]); // 11
					txnReqDto.setRecvCurrencyCode(txnRecord[12]); // 12
					txnReqDto.setAmount(txnRecord[13]); // 13
					txnReqDto.setProgramCode(txnRecord[16]); // 16
					txnReqDto.setRecvModeCode(txnRecord[17]); // 17
					txnReqDto.setTxnPurposeId(txnRecord[18]); // 18
					txnReqDto.setTxnPurposeDesc(purposeMap.get(txnRecord[18]));// "txnPurposeDesc"
					txnReqDto.setSourceOfFunds(txnRecord[19]);// 19
					txnReqDto.setPersonalMessage(txnRecord[20]); // 20

//					txnReqDto.setRecvAmount(txnRecord[14]); // 14 - not required 
					txnReqDto.setRecvNickName(txnRecord[15]); // 15 setRecvUserId

//					txnReqDto.setBackendChargeAppliedTo(txnRecord[21]); // 21

					// below fields are not validated

					txnReqDto.setPaymentMode1(txnRecord[22]); // 22 PayModeType1 | paymentMode1 - CASH COLLECTION - from file , match against master
					txnReqDto.setPayModeTypeAmount1(txnRecord[23]); // 23 payModeTypeAmount1 - amount" - from file
					if (txnRecord[22] != null && !txnRecord[22].isEmpty() && txnRecord[23] != null && !txnRecord[23].isEmpty()) {
						List<String> totalPayableAmountAfterFee = txnBulkUploadUtils.getTotalPayableAmountAfterFeeForPaymentMode(paymentModesMap, txnRecord[22], txnRecord[23], exRateAPIRespDTO.getTotalFee());
						txnReqDto.setPayModeTypeCharges1(totalPayableAmountAfterFee.get(2)); // payModeTypeCharges1 - get from master after calculation - send amount and get the charges
						txnReqDto.setPayModeTypeFee1(totalPayableAmountAfterFee.get(3)); // payModeTypeFee1 - calculate this based on amount
					}

					txnReqDto.setPaymentMode2(txnRecord[24]); // 24 PayModeType2
					txnReqDto.setPayModeTypeAmount2(txnRecord[25]); // 25
					if (txnRecord[24] != null && !txnRecord[24].isEmpty() && !txnRecord[24].equals("NA") && txnRecord[25] != null && !txnRecord[25].isEmpty()) {
						List<String> totalPayableAmountAfterFee = txnBulkUploadUtils.getTotalPayableAmountAfterFeeForPaymentMode(paymentModesMap, txnRecord[24], txnRecord[25], null);
						txnReqDto.setPayModeTypeCharges2(totalPayableAmountAfterFee.get(2));
						txnReqDto.setPayModeTypeFee2(totalPayableAmountAfterFee.get(3));
					}

					txnReqDto.setPaymentMode3(txnRecord[26]); // 26
					txnReqDto.setPayModeTypeAmount3(txnRecord[27]);// 27
					if (txnRecord[26] != null && !txnRecord[26].isEmpty() && !txnRecord[26].equals("NA") && txnRecord[27] != null && !txnRecord[27].isEmpty()) {
						List<String> totalPayableAmountAfterFee = txnBulkUploadUtils.getTotalPayableAmountAfterFeeForPaymentMode(paymentModesMap, txnRecord[26], txnRecord[27], null);
						txnReqDto.setPayModeTypeCharges3(totalPayableAmountAfterFee.get(2));
						txnReqDto.setPayModeTypeFee3(totalPayableAmountAfterFee.get(3));
					}

					txnReqDto.setPaymentMode4(txnRecord[28]);// 28
					txnReqDto.setPayModeTypeAmount4(txnRecord[29]); // 29
					if (txnRecord[28] != null && !txnRecord[28].isEmpty() && !txnRecord[28].equals("NA") && txnRecord[29] != null && !txnRecord[29].isEmpty()) {
						List<String> totalPayableAmountAfterFee = txnBulkUploadUtils.getTotalPayableAmountAfterFeeForPaymentMode(paymentModesMap, txnRecord[28], txnRecord[29], null);
						txnReqDto.setPayModeTypeCharges4(totalPayableAmountAfterFee.get(2));
						txnReqDto.setPayModeTypeFee4(totalPayableAmountAfterFee.get(3));
					}

					txnReqDto.setPaymentMode5(txnRecord[30]); // 30
					txnReqDto.setPayModeTypeAmount5(txnRecord[31]); // 31
					if (txnRecord[30] != null && !txnRecord[30].isEmpty() && !txnRecord[30].equals("NA") && txnRecord[31] != null && !txnRecord[31].isEmpty()) {
						List<String> totalPayableAmountAfterFee = txnBulkUploadUtils.getTotalPayableAmountAfterFeeForPaymentMode(paymentModesMap, txnRecord[30], txnRecord[31], null);
						txnReqDto.setPayModeTypeCharges5(totalPayableAmountAfterFee.get(2));
						txnReqDto.setPayModeTypeFee5(totalPayableAmountAfterFee.get(3));
					}

					txnReqDto.setProcessingPartner(txnRecord[39]);

					txnReqDto.setOutwardFlag("N");
					txnReqDto.setPromoCode("");
					txnReqDto.setSendAccId("");
					txnReqDto.setAchAccId("");
					txnReqDto.setTwofa("N");
					txnReqDto.setExtraPaisa("0");
					txnReqDto.setFee("");
					txnReqDto.setExRate("");
					txnReqDto.setCorrBankId("ICIC"); // "corrBankId"

					TransactionResponseDTO txnRespDto = new TransactionResponseDTO();
					ExchangeRate2 exRate = ExchangeRate2.getExchangeRate2Object(txnReqDto.getGroupId());
					TransactionResponseDTO responseDTO = exRate.processTransaction(txnReqDto, txnRespDto);

					List<String> statusData = new ArrayList<>();
					if (responseDTO != null && responseDTO.getTxnRefno() != null && responseDTO.getStatus().equals("S")) {
						// update the record status as valid V
						statusData.add(groupId);// groupId
						statusData.add(txnFileId); // txnFileId
						statusData.add(txnRecordId); // txnRecordId
						statusData.add("B");// recordStatus - booked
						statusData.add("SYSTEM-DAEMON");// updatedBy
						statusData.add(responseDTO.getTxnRefno());// txnRefno
					} else {
						// update the record status as booking failed BE
						statusData.add(groupId);// groupId
						statusData.add(txnFileId); // txnFileId
						statusData.add(txnRecordId); // txnRecordId
						statusData.add("BF");// recordStatus - booked
						statusData.add("SYSTEM-DAEMON");// updatedBy
					}

					txnBulkUploadUtils.updateTxnRecordStatus(statusData);

				} catch (Exception e) {
					errorOccurred = true;
					error = e.toString();
					Logger.log("Error occurred while validating txn fields", CALLER_FILE_NAME, LOG_FILE_NAME, e, Logger.CRITICAL, groupId);
				} catch (SiteValidationException e) {
					errorOccurred = true;
					error = e.getData().toString();
					Logger.log("Error occurred while validating txn fields", CALLER_FILE_NAME, LOG_FILE_NAME, e, Logger.CRITICAL, groupId);
				} catch (Throwable e) {
					errorOccurred = true;
					error = e.getMessage();
					Logger.log("Error occurred while booking transaction", CALLER_FILE_NAME, LOG_FILE_NAME, e, Logger.CRITICAL, groupId);
				} finally {
					if (errorOccurred) {
						try {
							List<String> errorData = new ArrayList<>();
							errorData.add(groupId); // 0 groupId
							errorData.add(txnFileId); // 1 txnFileId
							errorData.add("NA"); // 2 recordNumber
							errorData.add(txnRecordId); // 3 recordId
							errorData.add("BE"); // 4 recordStatus - booking error
							errorData.add(error.toString());// 5 error
							errorData.add("SYSTEM-DAEMON");// 6 uploadedBy
							errorData.add("SYSTEM-DAEMON");// 7 updatedBy
							errorData.add("NA");// 8 corpRefNumber
							txnBulkUploadUtils.insertTxnFileErrorDetails(errorData);
						} catch (Throwable t) {
							Logger.log("Error in insertTxnFileErrorDetails", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, "RGEX");
						}

						try {
							// update the record status as E
							List<String> statusData = new ArrayList<>();
							statusData.add(groupId);// groupId
							statusData.add(txnFileId); // txnFileId
							statusData.add(txnRecordId); // txnRecordId
							statusData.add("BE");// recordStatus
							statusData.add("SYSTEM-DAEMON");// updatedBy

							txnBulkUploadUtils.updateTxnRecordStatus(statusData);
						} catch (Throwable t) {
							Logger.log("Error in updateTxnRecordStatus", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL, "RGEX");
						}
					}
				}
			}
		} else {
			Logger.log("Records not found for processing", CALLER_FILE_NAME, LOG_FILE_NAME, null, Logger.INFO, groupId);
		}
	}

	private ExchnageRateResponseDTO getExchangeRate(String groupId, String agencyId, ExchangeRate2 exchangeRate2, String[] txnRecord) {
		ExchnageRateResponseDTO exRateAPIRespDTO = null;
		try {
			exRateAPIRespDTO = new ExchnageRateResponseDTO();

			SecureRandom random = new SecureRandom();
			ExchangeRateRequestDTO exRateAPIReqDto = new ExchangeRateRequestDTO();

			exRateAPIReqDto.setRequestId(random.nextLong() + "");
			exRateAPIReqDto.setChannelId("BRANCH");
			exRateAPIReqDto.setClientId(txnRecord[0]);
			exRateAPIReqDto.setGroupId(txnRecord[0]);
			exRateAPIReqDto.setSessionId(random.nextLong() + "");
			exRateAPIReqDto.setIpAddress("0.0.0.0");
			exRateAPIReqDto.setPageName("TXNREVIEW");
			exRateAPIReqDto.setRequestType("EXCHANGERATE");

			exRateAPIReqDto.setUserId(txnRecord[5]); // corporateId/sendUserId 5
			exRateAPIReqDto.setAgentId(txnRecord[7]); // 7 agentId
			exRateAPIReqDto.setBranchId(txnRecord[8]); // 8 branchId

			exRateAPIReqDto.setSendCountryCode(txnRecord[9]); // 9
			exRateAPIReqDto.setSendCurrencyCode(txnRecord[10]);// 10
			exRateAPIReqDto.setSendModeCode("CIP");
			exRateAPIReqDto.setEnteredAmtCurrency(txnRecord[10]);
			exRateAPIReqDto.setRecvCountryCode(txnRecord[11]); // 11
			exRateAPIReqDto.setRecvCurrencyCode(txnRecord[12]); // 12
			exRateAPIReqDto.setAmount(txnRecord[13]); // 13
			exRateAPIReqDto.setProgramCode(txnRecord[16]); // 16
			exRateAPIReqDto.setRecvModeCode(txnRecord[17]); // 17

			exRateAPIReqDto.setRecvNickName(txnRecord[15]); // 15 setRecvUserId
			exRateAPIReqDto.setPromoCode("");
			exRateAPIReqDto.setPaymentMode1("");
			exRateAPIReqDto.setPaymentMode2("");

			exRateAPIReqDto.setProcessingPartner(txnRecord[39]);
			exRateAPIReqDto.setEntityId(agencyId); // agencyId

			exRateAPIRespDTO = exchangeRate2.calculateTxnValue(exRateAPIReqDto, exRateAPIRespDTO);
		} catch (Throwable t) {
			Logger.log("Exception in getExchangeRate ", CALLER_FILE_NAME, LOG_FILE_NAME, t, Logger.CRITICAL);
		}
		return exRateAPIRespDTO;
	}

}
