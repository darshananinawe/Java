package com.api.remitGuru.component.util;

public class MasterCardRequestUtils {

	public static void main(String[] args) {
		MasterCardRequestUtils cardRequestUtils = new MasterCardRequestUtils();
		cardRequestUtils.getRequestParamForDestinationCountry("MCPP", B2P, B2B, PAYMENT_CARD);
	}

	// Channel Types
	private static final String BANK_ACCOUNT = "Bank Account";
	private static final String CASH_PICK_UP = "Cash pick-up";
	private static final String MOBILE_WALLET = "Mobile wallet";
	private static final String PAYMENT_CARD = "Payment card";

	// Payment Types
	private static final String P2P = "P2P";
	private static final String P2B = "P2B";
	private static final String B2B = "B2B";
	private static final String B2P = "B2P";

	// Account Types used in Fable System
	private static final String ACCOUNT_TYPE_SAVING = "S";
	private static final String ACCOUNT_TYPE_CHECKING = "C";

	private void getRequestParamForDestinationCountry(String groupId, String countryCode, String channelType, String paymentType) {
		String destinationServiceTag = "";
		String bankAccountType = "";
		switch (paymentType) {
		case P2P:
			destinationServiceTag = getDestinationServiceTagForP2P(countryCode, channelType);
			break;
		case P2B:
			destinationServiceTag = getDestinationServiceTagForP2B(countryCode, channelType);
			break;
		case B2B:
			destinationServiceTag = getDestinationServiceTagForB2B(countryCode, channelType);
			break;
		case B2P:
			destinationServiceTag = getDestinationServiceTagForB2P(countryCode, channelType);
			break;
		}

		bankAccountType = getRecipientBankAccountType(countryCode, destinationServiceTag);

	}

	private String getDestinationServiceTagForP2P(String countryCode, String channelType) {
		String destinationServiceTag = "";
		switch (countryCode) {
		case "AUS":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "AUS-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		case "BGD":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "BGD-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "BGD-CA-DBBL";
				// BGD-CA-MTRADE
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		case "CAN":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "CAN-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		case "CHN":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "CHN-CD";
				break;
			}
			break;
		case "EGY":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "EGY-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		case "GBR":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "GBR-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		case "GHA":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "GHA-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "GHA-MW-AREEBA";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		case "IND":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "IND-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "IND-CA-TRAFAS";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		case "KEN":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "KEN-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "KEN-MW-EQUITY";
				// destinationServiceTag = "KEN-MW-SAFCOM";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		case "PAK":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "PAK-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "PAK-CA-MEEZAN";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "PAK-MW-MOBILI";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		case "PHL":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "PHL-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "PHL-CA-TRAFAS";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "PHL-MW-GLOBET";
//				destinationServiceTag = "PHL-MW-PAYMAYA";
//				destinationServiceTag = "PHL-MW-COINSPH";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		case "SEP":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "SEP-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		case "UKR":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "UKR-CD";
				break;
			}
			break;
		case "USA":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "USA-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;

		default:
			break;
		}
		return destinationServiceTag;
	}

	private String getDestinationServiceTagForP2B(String countryCode, String channelType) {
		String destinationServiceTag = "";
		switch (countryCode) {

		case "CAN":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "CAN-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;

		case "GBR":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "GBR-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;

		case "SEP":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "SEP-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;

		case "USA":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "USA-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		}
		return destinationServiceTag;
	}

	private String getDestinationServiceTagForB2B(String countryCode, String channelType) {
		String destinationServiceTag = "";
		switch (countryCode) {

		case "CAN":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "CAN-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;

		case "GBR":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "GBR-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;

		case "SEP":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "SEP-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;

		case "USA":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "USA-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;
		}
		return destinationServiceTag;
	}

	private String getDestinationServiceTagForB2P(String countryCode, String channelType) {
		String destinationServiceTag = "";
		switch (countryCode) {

		case "CAN":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "CAN-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;

		case "GBR":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "GBR-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;

		case "SEP":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "SEP-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;

		case "USA":
			switch (channelType) {
			case BANK_ACCOUNT:
				destinationServiceTag = "USA-BK";
				break;
			case CASH_PICK_UP:
				destinationServiceTag = "";
				break;
			case MOBILE_WALLET:
				destinationServiceTag = "";
				break;
			case PAYMENT_CARD:
				destinationServiceTag = "";
				break;
			}
			break;

		}
		return destinationServiceTag;
	}

	// ForSendingCountry
	private String getRecipientBankAccountType(String countryCode, String fableAccountType) {
		String bankAccountType = "";
		switch (countryCode) {
		case "EGY":
		case "GHA":
		case "PHL":
			switch (fableAccountType) {
			case ACCOUNT_TYPE_CHECKING:
				// - C (value to be used for Checking account)
				bankAccountType = "C";
				break;
			case ACCOUNT_TYPE_SAVING:
				// - P (value to be used for Saving account )
				bankAccountType = "P";
				break;
			}
			break;

		case "USA":
			switch (fableAccountType) {
			case ACCOUNT_TYPE_SAVING:
				bankAccountType = "savings";
				break;
			case ACCOUNT_TYPE_CHECKING:
				bankAccountType = "checking";
				break;
			default:
				bankAccountType = "GL";
				break;
			}
			break;
		}
		return bankAccountType;
	}

}
