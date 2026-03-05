package com.api.remitGuru.webapi.entity;

public class AlfaNowPayoutAgentBranchDTO {

	private String payout_agent_id;
	private String payout_agent_branch_id;
	private String branch_name;
	private String branch_address;
	private String branch_city;
	private String branch_district;
	private String branch_state;
	private String contact_no;
	private String status;
	private String bank_identifier;
	private String swift_identifier;
	private String authority_identifier;
	private String cashpickup_available;
	private String banktransfer_available;
	private String wallettransfer_available;
	private String doortodoor_available;
	private String billpayment_available;
	private String cardpayment_available;
	private String last_update;
	private String filter;

	public AlfaNowPayoutAgentBranchDTO() {

	}

	public AlfaNowPayoutAgentBranchDTO(String payout_agent_id, String payout_agent_branch_id, String branch_name, String branch_address, String branch_city, String branch_district, String branch_state, String contact_no, String status, String bank_identifier, String swift_identifier, String authority_identifier, String cashpickup_available,
			String banktransfer_available, String wallettransfer_available, String doortodoor_available, String billpayment_available, String cardpayment_available, String last_update, String filter) {
		super();
		this.payout_agent_id = payout_agent_id;
		this.payout_agent_branch_id = payout_agent_branch_id;
		this.branch_name = branch_name;
		this.branch_address = branch_address;
		this.branch_city = branch_city;
		this.branch_district = branch_district;
		this.branch_state = branch_state;
		this.contact_no = contact_no;
		this.status = status;
		this.bank_identifier = bank_identifier;
		this.swift_identifier = swift_identifier;
		this.authority_identifier = authority_identifier;
		this.cashpickup_available = cashpickup_available;
		this.banktransfer_available = banktransfer_available;
		this.wallettransfer_available = wallettransfer_available;
		this.doortodoor_available = doortodoor_available;
		this.billpayment_available = billpayment_available;
		this.cardpayment_available = cardpayment_available;
		this.last_update = last_update;
		this.filter = filter;
	}

	public String getWallettransfer_available() {
		return wallettransfer_available;
	}

	public void setWallettransfer_available(String wallettransfer_available) {
		this.wallettransfer_available = wallettransfer_available;
	}

	public String getDoortodoor_available() {
		return doortodoor_available;
	}

	public void setDoortodoor_available(String doortodoor_available) {
		this.doortodoor_available = doortodoor_available;
	}

	public String getBillpayment_available() {
		return billpayment_available;
	}

	public void setBillpayment_available(String billpayment_available) {
		this.billpayment_available = billpayment_available;
	}

	public String getCardpayment_available() {
		return cardpayment_available;
	}

	public void setCardpayment_available(String cardpayment_available) {
		this.cardpayment_available = cardpayment_available;
	}

	public String getFilter() {
		return filter;
	}

	public void setFilter(String filter) {
		this.filter = filter;
	}

	public String getPayout_agent_id() {
		return payout_agent_id;
	}

	public void setPayout_agent_id(String payout_agent_id) {
		this.payout_agent_id = payout_agent_id;
	}

	public String getPayout_agent_branch_id() {
		return payout_agent_branch_id;
	}

	public void setPayout_agent_branch_id(String payout_agent_branch_id) {
		this.payout_agent_branch_id = payout_agent_branch_id;
	}

	public String getBranch_name() {
		return branch_name;
	}

	public void setBranch_name(String branch_name) {
		this.branch_name = branch_name;
	}

	public String getBranch_address() {
		return branch_address;
	}

	public void setBranch_address(String branch_address) {
		this.branch_address = branch_address;
	}

	public String getBranch_city() {
		return branch_city;
	}

	public void setBranch_city(String branch_city) {
		this.branch_city = branch_city;
	}

	public String getBranch_district() {
		return branch_district;
	}

	public void setBranch_district(String branch_district) {
		this.branch_district = branch_district;
	}

	public String getBranch_state() {
		return branch_state;
	}

	public void setBranch_state(String branch_state) {
		this.branch_state = branch_state;
	}

	public String getContact_no() {
		return contact_no;
	}

	public void setContact_no(String contact_no) {
		this.contact_no = contact_no;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getBank_identifier() {
		return bank_identifier;
	}

	public void setBank_identifier(String bank_identifier) {
		this.bank_identifier = bank_identifier;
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

	public String getCashpickup_available() {
		return cashpickup_available;
	}

	public void setCashpickup_available(String cashpickup_available) {
		this.cashpickup_available = cashpickup_available;
	}

	public String getBanktransfer_available() {
		return banktransfer_available;
	}

	public void setBanktransfer_available(String banktransfer_available) {
		this.banktransfer_available = banktransfer_available;
	}

	public String getLast_update() {
		return last_update;
	}

	public void setLast_update(String last_update) {
		this.last_update = last_update;
	}

	@Override
	public String toString() {
		return "AlfaNowPayoutAgentBranchDTO [payout_agent_id=" + payout_agent_id + ", payout_agent_branch_id=" + payout_agent_branch_id + ", branch_name=" + branch_name + ", branch_address=" + branch_address + ", branch_city=" + branch_city + ", branch_district=" + branch_district + ", branch_state=" + branch_state + ", contact_no=" + contact_no
				+ ", status=" + status + ", bank_identifier=" + bank_identifier + ", swift_identifier=" + swift_identifier + ", authority_identifier=" + authority_identifier + ", cashpickup_available=" + cashpickup_available + ", banktransfer_available=" + banktransfer_available + ", wallettransfer_available=" + wallettransfer_available
				+ ", doortodoor_available=" + doortodoor_available + ", billpayment_available=" + billpayment_available + ", cardpayment_available=" + cardpayment_available + ", last_update=" + last_update + ", filter=" + filter + "]";
	}

}
