package com.api.remitGuru.webapi.entity;

public class AlfaNowPayoutAgentDTO {

	private String payout_agent_id;
	private String agent_name;
	private String country_code;
	private String payout_currency;
	private String agent_type_code;
	private String agent_type;
	private String transfer_type;
	private String swift_identifier;
	private String authority_identifier;
	private String alt_code_1;
	private String last_updated;
	private String cashpickup_status;
	private String banktransfer_status;
	private String instanttransfer_status;
	private String billpayment_status;
	private String wallettransfer_status;
	private String cardpayment_status;
	private String doortodoor_status;
	private String bill_enquiry_available;
	private String account_enquiry_available;
	private String filter;

	public AlfaNowPayoutAgentDTO() {

	}

	public AlfaNowPayoutAgentDTO(String payout_agent_id, String agent_name, String country_code, String payout_currency, String agent_type_code, String agent_type, String transfer_type, String swift_identifier, String authority_identifier, String alt_code_1, String last_updated, String cashpickup_status, String banktransfer_status,
			String instanttransfer_status, String billpayment_status, String wallettransfer_status, String cardpayment_status, String doortodoor_status, String bill_enquiry_available, String account_enquiry_available, String filter) {
		super();
		this.payout_agent_id = payout_agent_id;
		this.agent_name = agent_name;
		this.country_code = country_code;
		this.payout_currency = payout_currency;
		this.agent_type_code = agent_type_code;
		this.agent_type = agent_type;
		this.transfer_type = transfer_type;
		this.swift_identifier = swift_identifier;
		this.authority_identifier = authority_identifier;
		this.alt_code_1 = alt_code_1;
		this.last_updated = last_updated;
		this.cashpickup_status = cashpickup_status;
		this.banktransfer_status = banktransfer_status;
		this.instanttransfer_status = instanttransfer_status;
		this.billpayment_status = billpayment_status;
		this.wallettransfer_status = wallettransfer_status;
		this.cardpayment_status = cardpayment_status;
		this.doortodoor_status = doortodoor_status;
		this.bill_enquiry_available = bill_enquiry_available;
		this.account_enquiry_available = account_enquiry_available;
		this.filter = filter;
	}

	public String getPayout_agent_id() {
		return payout_agent_id;
	}

	public void setPayout_agent_id(String payout_agent_id) {
		this.payout_agent_id = payout_agent_id;
	}

	public String getAgent_name() {
		return agent_name;
	}

	public void setAgent_name(String agent_name) {
		this.agent_name = agent_name;
	}

	public String getCountry_code() {
		return country_code;
	}

	public void setCountry_code(String country_code) {
		this.country_code = country_code;
	}

	public String getPayout_currency() {
		return payout_currency;
	}

	public void setPayout_currency(String payout_currency) {
		this.payout_currency = payout_currency;
	}

	public String getAgent_type_code() {
		return agent_type_code;
	}

	public void setAgent_type_code(String agent_type_code) {
		this.agent_type_code = agent_type_code;
	}

	public String getAgent_type() {
		return agent_type;
	}

	public void setAgent_type(String agent_type) {
		this.agent_type = agent_type;
	}

	public String getTransfer_type() {
		return transfer_type;
	}

	public void setTransfer_type(String transfer_type) {
		this.transfer_type = transfer_type;
	}

	public String getSwift_identifier() {
		return swift_identifier;
	}

	public void setSwift_identifier(String swift_identifier) {
		this.swift_identifier = swift_identifier;
	}

	public String getAuthority_identifier() {
		return authority_identifier;
	}

	public void setAuthority_identifier(String authority_identifier) {
		this.authority_identifier = authority_identifier;
	}

	public String getAlt_code_1() {
		return alt_code_1;
	}

	public void setAlt_code_1(String alt_code_1) {
		this.alt_code_1 = alt_code_1;
	}

	public String getLast_updated() {
		return last_updated;
	}

	public void setLast_updated(String last_updated) {
		this.last_updated = last_updated;
	}

	public String getCashpickup_status() {
		return cashpickup_status;
	}

	public void setCashpickup_status(String cashpickup_status) {
		this.cashpickup_status = cashpickup_status;
	}

	public String getBanktransfer_status() {
		return banktransfer_status;
	}

	public void setBanktransfer_status(String banktransfer_status) {
		this.banktransfer_status = banktransfer_status;
	}

	public String getInstanttransfer_status() {
		return instanttransfer_status;
	}

	public void setInstanttransfer_status(String instanttransfer_status) {
		this.instanttransfer_status = instanttransfer_status;
	}

	public String getBillpayment_status() {
		return billpayment_status;
	}

	public void setBillpayment_status(String billpayment_status) {
		this.billpayment_status = billpayment_status;
	}

	public String getWallettransfer_status() {
		return wallettransfer_status;
	}

	public void setWallettransfer_status(String wallettransfer_status) {
		this.wallettransfer_status = wallettransfer_status;
	}

	public String getCardpayment_status() {
		return cardpayment_status;
	}

	public void setCardpayment_status(String cardpayment_status) {
		this.cardpayment_status = cardpayment_status;
	}

	public String getDoortodoor_status() {
		return doortodoor_status;
	}

	public void setDoortodoor_status(String doortodoor_status) {
		this.doortodoor_status = doortodoor_status;
	}

	public String getBill_enquiry_available() {
		return bill_enquiry_available;
	}

	public void setBill_enquiry_available(String bill_enquiry_available) {
		this.bill_enquiry_available = bill_enquiry_available;
	}

	public String getAccount_enquiry_available() {
		return account_enquiry_available;
	}

	public void setAccount_enquiry_available(String account_enquiry_available) {
		this.account_enquiry_available = account_enquiry_available;
	}

	public String getFilter() {
		return filter;
	}

	public void setFilter(String filter) {
		this.filter = filter;
	}

	@Override
	public String toString() {
		return "AlfaNowPayoutAgentDTO [payout_agent_id=" + payout_agent_id + ", agent_name=" + agent_name + ", country_code=" + country_code + ", payout_currency=" + payout_currency + ", agent_type_code=" + agent_type_code + ", agent_type=" + agent_type + ", transfer_type=" + transfer_type + ", swift_identifier=" + swift_identifier
				+ ", authority_identifier=" + authority_identifier + ", alt_code_1=" + alt_code_1 + ", last_updated=" + last_updated + ", cashpickup_status=" + cashpickup_status + ", banktransfer_status=" + banktransfer_status + ", instanttransfer_status=" + instanttransfer_status + ", billpayment_status=" + billpayment_status
				+ ", wallettransfer_status=" + wallettransfer_status + ", cardpayment_status=" + cardpayment_status + ", doortodoor_status=" + doortodoor_status + ", bill_enquiry_available=" + bill_enquiry_available + ", account_enquiry_available=" + account_enquiry_available + ", filter=" + filter + "]";
	}

}
