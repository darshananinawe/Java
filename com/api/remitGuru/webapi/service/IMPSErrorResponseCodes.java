package com.api.remitGuru.webapi.service;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class IMPSErrorResponseCodes {

	private static final String MSG_TRANSACTION_REJECTED = "Transaction Rejected";
	private static final String MSG_TRANSACTION_TIMEOUT = "Transaction Timeout";
	private static final String MSG_TECHNICAL_ERROR = "Technical Error Occurred";
	private static final String MSG_TRANSACTION_UNDER_PROCESS = "Transaction Under Process";
	private static final String MSG_TRANSACTION_SUCCESSFUL = "Transaction Successful";
	private static final String MSG_MIDDLEWARE_FAILURE = "Middleware Failure";
	private static final String MSG_TRANSACTION_NOTFOUND = "Transaction not found";

	public static ErrorCode getErrorCodeForActCode(String code) {
		ErrorCode errorCode = new ErrorCode();
		String status = "FAIL";
		switch (code) {

		case "000":
		case "0":
			status = "SUCCESS"; // only success scenario, rest are all for failures
			errorCode.setDescription("Successfully Processed");
			errorCode.setRepush("N");
			errorCode.setRetry("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_SUCCESSFUL);
			break;

		case "0M2":
		case "M2":
			errorCode.setDescription("Transaction declined by Beneficiary Bank. Please contact the Beneficiary Bank."
					+ "/ Amount limit Exceeded" + "Daily/Monthly limit exceeded ");
			errorCode.setRepush("N");
			errorCode.setRetry("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "0M6":
		case "M6":	
			errorCode.setDescription("Limit exceeded for sub-member bank."
					+ "We are unable to process your request currently. Please try after sometime.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0M7":
		case "M7":
			errorCode.setDescription("Transaction not permitted for this account type ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;

		case "0M9":
		case "M9":
			errorCode.setDescription("Invalid OTP");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "0MX":
		case "MX":
			errorCode.setDescription("Aadhaar Number belongs to ICICI");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "0MN":
		case "MN":
			errorCode.setDescription("Beneficiary bank is not enable for Foreign Inward Remittance");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0MW":
		case "MW":
			errorCode.setDescription("Transaction not allowed as beneficiary is PPI");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "0MT":
		case "MT":
			errorCode.setDescription("Transaction not allowed as general error");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "0MM":
		case "MM":
			errorCode.setDescription("Transaction not allowed as this is non-reloadable card");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "001":
		case "1":
			errorCode.setDescription("Invalid Beneficiary Mobile No / MAS");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "002":
		case "2":
			errorCode.setDescription("Amount limit exceeded for the customer");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "003":
		case "3":
			errorCode.setDescription("Frozen Account");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "004":
		case "4":
			errorCode.setDescription("NRE Account");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "005":
		case "5":
			errorCode.setDescription("Closed Account");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "006":
		case "6":
			errorCode.setDescription("NET Debit cap exceeded for member bank");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "007":
		case "7":
			errorCode.setDescription("Transaction not permitted for this account type");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "008":
		case "8":
			errorCode.setDescription("Transaction limit exceeded for this account type");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "009":
		case "9":
			errorCode.setDescription("Transaction not allowed as this is non-reloadable card");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "010":
		case "10":
			errorCode.setDescription("No routing for institution/network");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "011":
		case "11":
			status = "HOLD";
			errorCode.setDescription("Time out at NPCI");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_UNDER_PROCESS);
			break;
		case "":
			status = "HOLD";
			errorCode.setDescription("Connection time Out");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_TRANSACTION_UNDER_PROCESS);
			break;
		case "017":
		case "17":
			status = "HOLD";
			//errorCode.setDescription("Invalid transaction/Original not found");
			errorCode.setDescription("Transaction not found");
			errorCode.setRetry("Y");
			errorCode.setRepush("Y");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_NOTFOUND);
			break;
		case "012":
		case "12":
			//errorCode.setDescription("Invalid transaction/Original not found");
			errorCode.setDescription("Bank not live on IMPS account / IFSC based fund transfer");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "013":
		case "13":
			errorCode.setDescription("Invalid amount ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "014":
		case "14":
			errorCode.setDescription("Duplicate transaction in IMPS");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "015":
		case "15":
			errorCode.setDescription("Beneficiary is Merchant");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "016":
		case "16":
			errorCode.setDescription("Format Error");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		/*case "017":
			errorCode.setDescription("Customer cancellation");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;*/
		case "018":
		case "18":
			errorCode.setDescription("NPCI/Issuing bank is not connected or down");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "019":
		case "19":
			errorCode.setDescription("Unconfigured RC");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "020":
		case "20":
			errorCode.setDescription("Invalid Response Code");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "021":
		case "21":
			errorCode.setDescription("Decline on verification");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "022":
		case "22":
			errorCode.setDescription("Suspected malfunction");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "023":
		case "23":
			errorCode.setDescription("Technical Decline" + " / Remitter and beneficiary accounts cannot be same ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "024":
		case "24":
			errorCode.setDescription("Transaction not allowed - Amount greater then 2 lakh");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "025":
		case "25":
			errorCode.setDescription("Technical Decline" + " / Fund Transfer Transaction not found for respective account.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "026":
		case "26":
			errorCode.setDescription("Technical Decline");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "027":
		case "27":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "028":
		case "28":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "029":
		case "29":
			errorCode.setDescription("SUSPECTED FRAUD, DECLINE TRANSACTIONS DECLINED BASIS RISK SCORE");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "030":
		case "30":
			status = "HOLD";
			errorCode.setDescription("No transaction response from NPCI");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "031":
		case "31":
			status = "HOLD";
			errorCode.setDescription("No transaction response from CDCI");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "032":
		case "32":
			status = "HOLD";
			errorCode.setDescription("Time out at ICICI CBS for outward transaction (Beneficiary non-ICICI customer)");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "033":
		case "33":
			status = "HOLD";
			errorCode.setDescription("Time out at ICICI CBS  for intra transaction (Beneficiary ICICI customer)");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "034":
		case "34":
			errorCode.setDescription("Suspected fraud");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "035":
		case "35":
			errorCode.setDescription("Invalid Message");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "036":
		case "36":
			errorCode.setDescription("Transaction to this bank branch is restricted as of now. Please add an alternative Bank account of the Beneficiary to enable payment.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "037":
		case "37":
			errorCode.setDescription("Invalid Amount");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "038":
		case "38":	
			errorCode.setDescription("Transfer amount exceeds limit");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "039":
		case "39":			
			errorCode.setDescription("No credit account ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "040":
		case "40":
			errorCode.setDescription("Requested function not supported ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "041":
		case "41":			
			errorCode.setDescription("Transaction not processed as client txn date expired");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "042":
		case "42":	
			errorCode.setDescription("No universal account ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "043":
		case "43":
			errorCode.setDescription("Stolen card ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "044":
		case "44":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "045":
		case "45":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "046":
		case "46":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "047":
		case "47":	
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "048":
		case "48":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "049":
		case "49":
			errorCode.setDescription("SUSPECTED FRAUD, DECLINE TRANSACTIONS DECLINED BASED ON MODEL RISK SCORE");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "050":
		case "50":
			status = "HOLD";
			errorCode.setDescription("CHECK TRANSACTION LIMIT EXCEEDED");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "051":
		case "51":
			errorCode.setDescription("Transaction declined by beneficiary bank due to insufficient funds");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "052":
		case "52":
			errorCode.setDescription("Invalid Account");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "053":
		case "53":
			errorCode.setDescription("No savings account");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "054":
		case "54":
			errorCode.setDescription("Expired card");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "055":
		case "55":
			errorCode.setDescription("Incorrect personal identification number / Grid validation failed");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "056":
		case "56":
			errorCode.setDescription("No card record ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "057":
		case "57":
			errorCode.setDescription("Transaction not permitted for this account type.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "058":
		case "58":
			errorCode.setDescription("Transaction not permitted to terminal");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "059":
		case "59":
			errorCode.setDescription("Suspected fraud");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "060":
		case "60":
			errorCode.setDescription("Reason Unknown (Technical decline by IMPS)");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "061":
		case "61":
			errorCode.setDescription("Reason Unknown (Technical decline by CBS)");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "062":
		case "62":
			errorCode.setDescription("Transaction to this bank branch is restricted as of now. Please add an alternative Bank account of the Beneficiary to enable payment.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "063":
		case "63":
			status = "HOLD";
			errorCode.setDescription("No response from IMPS switch");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "064":
		case "64":
			errorCode.setDescription("Decline");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "065":
		case "65":
			errorCode.setDescription("Exceed Amount limit");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "067":
		case "67":
			errorCode.setDescription("Card capture");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "066":
		case "66":
			errorCode.setDescription("Card acceptor call acquirer security department ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "068":
		case "68":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "069":
		case "69":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "070":
		case "70":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "071":
		case "71":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "072":
		case "72":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "073":
		case "73":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "074":
		case "74":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "075":
		case "75":
			errorCode.setDescription("Allowable number of PIN tries exceeded ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "076":
		case "76":
			errorCode.setDescription("Technical Decline / " + "Invalid remitter mobile number");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "077":
		case "77":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "078":
		case "78":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "079":
		case "79":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "080":
		case "80":
			errorCode.setDescription("Initial request is already been processed");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "081":
		case "81":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "082":
		case "82":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "083":
		case "83":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "084":
		case "84":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "085":
		case "85":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "086":
		case "86":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "087":
		case "87":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "088":
		case "88":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "089":
		case "89":
			//errorCode.setDescription("Invalid account / Mobile number not registered for account ");
			errorCode.setDescription(EnvProperties.getMessage("message.recvIMPSAdd.invalidAccNo", SQLRepository.getDBLanguage(null)));
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "090":
		case "90":
			errorCode.setDescription("Cutoff is in process ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "091":
		case "91":		
			errorCode.setDescription("Transaction timed out at Beneficiary Bank. Please check with Bene Bank before initiating again. "
							+ "IMPS threshold time exceeded" + "Verification received before original");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			// errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			errorCode.setMessage(MSG_TRANSACTION_TIMEOUT);
			break;
		case "092":
		case "92":
			errorCode.setDescription("Incorrect/ Invalid Beneficiary Details. " + "Invalid IFSC code" + "Invalid NBIN");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "093":
		case "93":
			errorCode.setDescription("Transaction cannot be completed. Violation of law");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "094":
		case "94":
			errorCode.setDescription("Duplicate transaction.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "095":
		case "95":
			errorCode.setDescription("Reconcile error");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "096":
		case "96":
			errorCode.setDescription("Unable to process");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "097":
		case "97":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "098":
		case "98":
			errorCode.setDescription("ICICI CBS Host timed out");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "099":
		case "99":
			errorCode.setDescription("Technical Decline ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "101":
			errorCode.setDescription("IMPS Switch Not reachable");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "102":
			errorCode.setDescription("Connectivity disconnected, transaction in processing mode.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "201":
			errorCode.setDescription("Invalid Beneficiary IFSC Code or NBIN");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "202":
			errorCode.setDescription("Customer Limit Exceeded");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "203":
			errorCode.setDescription("Foreign inward remittance not allowed");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "204":
			errorCode.setDescription("Transaction not allowed as invalid payment reference");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "205":
			errorCode.setDescription("Transaction amount less then Rs.1");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "206":
			errorCode.setDescription("Transaction not allowed as invalid remitter account");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "207":
			errorCode.setDescription("Customer Limit Exceeded");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "208":
			errorCode.setDescription("Foreign inward remittance for P2P only");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "403":
			errorCode.setDescription("Unauthorized API Access");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "901":
			errorCode.setDescription("Invalid BC");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "902":
			errorCode.setDescription("Authentication failed");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "903":
			errorCode.setDescription("Invalid NRI Retailer");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "904":
			errorCode.setDescription("No response from DCMS");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "905":
			errorCode.setDescription("Card Validation failed");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "915":
		case "916":
			errorCode.setDescription("NRI Nodal Account not supported");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "917":
			errorCode.setDescription("NRI Retailer code maNRIng not Found");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "918":
			errorCode.setDescription("NRI Nodal Account not supportedNRI daily amount high");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "919":
			errorCode.setDescription("NRI monthly amount high");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "920":
			errorCode.setDescription("NRI min invalid amount");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "921":
			errorCode.setDescription("NRI max invalid amount");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "U01":
			errorCode.setDescription("The request is duplicate");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "U02":
			errorCode.setDescription("Amount CAP is exceeded");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "U03":
			errorCode.setDescription("Net debit CAP is exceeded");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TECHNICAL_ERROR);
			break;
		case "U04":
			errorCode.setDescription("Request is not found");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "U06":
			errorCode.setDescription("Transaction ID is mismatched");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "U17":
			errorCode.setDescription("Beneficiary is not registered");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "U28":
			errorCode.setDescription("Beneficiary not available");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "U48":
			errorCode.setDescription("Transaction id is not present");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "U49":
			errorCode.setDescription("Request message id is not present");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "U52":
			errorCode.setDescription("Beneficiary OrgId not found");
			errorCode.setRetry("Y");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "959":
			status = "HOLD";
			errorCode.setDescription("Zero Bytes/Blank response received from back end");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
		case "891":
			errorCode.setDescription("Transaction timed out. Please check with Beneficiary Bank before initiating a new transaction. "
							+ "Sub-member CBS unreachable/" + " ICICI CBS unreachable / "
							+ "Transaction timed out at Beneficiary Bank It will be settled in next 5 working days");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			// errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			errorCode.setMessage(MSG_TRANSACTION_TIMEOUT);
			break;
		case "04":
			errorCode.setDescription("Not reconciled totals provided.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "100":
			errorCode.setDescription("Original not found");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "893":
			errorCode.setDescription("NFS Host unreachable");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "830":
			errorCode.setDescription("Format Error" + "missing.fields " + "extra.fields");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "08":
			errorCode.setDescription("Host not connected");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "152":
			errorCode.setDescription("Invalid MPin");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "998":
			errorCode.setDescription("Sorry your MPIN has been locked");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "997":
			errorCode.setDescription(
					"Dear Customer You are not registered with ICICI Bank Mobile Banking. To register please visit your nearest branch or ATM.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "995":
			errorCode.setDescription("Incomplete/Invalid Aadhar number.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "05":
			errorCode.setDescription("Insufficient data to process transaction");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "0MJ":
		case "MJ":
			errorCode.setDescription("Customer transaction limit exceeded ");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0MI":
		case "MI":
			errorCode.setDescription("Foreign inward remittance not allowed");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "0M0":
		case "M0":
			errorCode.setDescription("Verification successful but original credit transaction declined"
					+ " / Transaction declined by Beneficiary Bank. Please contact the Beneficiary Bank.");

			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0M1":
		case "M1":
			errorCode.setDescription(
					"Invalid Beneficiary Mobile Number/MMID" + " / Invalid Merchant " + "/ Invalid IFSC code");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "0M3":
		case "M3":
			//errorCode.setDescription("Account blocked/Frozen" + "Beneficiary account is blocked/frozen.");
			errorCode.setDescription(EnvProperties.getMessage("message.recvIMPSAdd.accFrozen", SQLRepository.getDBLanguage(null)));
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0M4":
		case "M4":
			errorCode.setDescription("NRE Account" + "Beneficiary account is an NRE Account.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0M5":
		case "M5":
			//errorCode.setDescription("Account closed." + "Beneficiary account is closed. ");
			errorCode.setDescription(EnvProperties.getMessage("message.recvIMPSAdd.accClosed", SQLRepository.getDBLanguage(null)));
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "0M8":
		case "M8":	
			errorCode.setDescription("Transaction not permitted for this account type");

			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "0MG":
		case "MG":
			errorCode.setDescription("Functionality not supported by issuing bank");

			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0MH":
		case "MH":
			errorCode.setDescription("OTP Transaction Limit exceeded");

			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0MK":
		case "MK":
			errorCode.setDescription("Beneficiary not Merchant");

			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0ML":
		case "ML":
			errorCode.setDescription("Beneficiary is Merchant");

			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0MP":
		case "MP":
			errorCode.setDescription("Functionality not supported by beneficiary bank");

			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0MQ":
		case "MQ":
			errorCode.setDescription("Transaction not allowed as invalid payment reference");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0MR":
		case "MR":
			errorCode.setDescription("Transaction not allowed as invalid amount");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0MS":
		case "MS":
			errorCode.setDescription("Transaction not allowed as invalid remitter account number.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0MV":
		case "MV":
			errorCode.setDescription("Aadhar Number not in NPCI Database / " + "This Bank is not enabled for Aadhar funds transfer.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0MU":
		case "MU":
			errorCode.setDescription("Banks not enabled for Aadhar funds transfer."
					+ " Aadhar Number is not available in NPCI Database.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		case "0MZ":
		case "MZ":
			errorCode.setDescription("OTP expired");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;

		case "950":
			errorCode.setDescription("No Response from backend within specific time period. Read Time Out");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			// errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
			errorCode.setMessage(MSG_TRANSACTION_TIMEOUT);
			break;
		case "952":
			status = "HOLD";
			errorCode.setDescription("If the Proccode or IP is not registered at ESB side");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
			break;
		case "953":
			status = "HOLD";
			errorCode.setDescription("ISO response Parsing Failure");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
			break;
		case "954":
			status = "HOLD";
			errorCode.setDescription("Back end down/Read Time Out");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
			break;
		case "955":
			status = "HOLD";
			errorCode.setDescription("Generic Error/Unhandled Exception");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
			break;
		case "956":
			status = "HOLD";
			errorCode.setDescription("Request xml validation failure");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
			break;
		case "957":
			status = "HOLD";
			errorCode.setDescription("Response xml validation failure");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
			break;
		case "958":
			status = "HOLD";
			errorCode.setDescription("Due to incorrect response from backend. http error");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
			break;
		case "116":
			status = "HOLD";
			errorCode.setDescription("Insufficient funds.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
			break;
		case "960":
			errorCode.setDescription("ISO Request parsing failure");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
			break;
		case "961":
			errorCode.setDescription("If service is disabled at ESB side.");

			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
			break;
		case "967":
			errorCode.setDescription("Invalid key in the request message");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_MIDDLEWARE_FAILURE);
			break;
		case "120":
			status = "HOLD";
			errorCode.setDescription("Connectivity disconnected, transaction in processing mode.");
			errorCode.setRetry("N");
			errorCode.setRepush("N");
			errorCode.setEnquiryRequired("Y");
			errorCode.setMessage(MSG_TRANSACTION_UNDER_PROCESS);
			break;
		default:
			errorCode.setDescription("Something went wrong");
			errorCode.setRepush("N");
			errorCode.setRetry("N");
			errorCode.setEnquiryRequired("N");
			errorCode.setMessage(MSG_TRANSACTION_REJECTED);
			break;
		}

		errorCode.setStatus(status);
		errorCode.setResponseCode(code);

		return errorCode;
	}

	public static class ErrorCode {

		private String status;
		private String responseCode;
		private String description;
		private String message;
		private String retry;
		private String enquiryRequired;
		private String repush = "N";

		public String getRepush() {
			return repush;
		}

		public void setRepush(String repush) {
			this.repush = repush;
		}

		public String getRetry() {
			return retry;
		}

		public void setRetry(String retry) {
			this.retry = retry;
		}

		public String getEnquiryRequired() {
			return enquiryRequired;
		}

		public void setEnquiryRequired(String enquiryRequired) {
			this.enquiryRequired = enquiryRequired;
		}

		public String getMessage() {
			return message;
		}

		public void setMessage(String message) {
			this.message = message;
		}

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public String getResponseCode() {
			return responseCode;
		}

		public void setResponseCode(String responseCode) {
			this.responseCode = responseCode;
		}

		public String getDescription() {
			return description;
		}

		public void setDescription(String description) {
			this.description = description;
		}

	}
}
