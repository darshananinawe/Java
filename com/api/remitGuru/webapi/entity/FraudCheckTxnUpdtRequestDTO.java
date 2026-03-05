package com.api.remitGuru.webapi.entity;

public class FraudCheckTxnUpdtRequestDTO extends RemitAPIRequestDTO {

	private String order_id;
	private String agent_code;
//	private String agent_updated_on;
	private String agent_dept;
	private String event;
	private String is_fraud;
	private String is_locked;
	private String order_total;
//	private String updated_on;
	private String status;
	private String fraud_type;
	private String note;

	private String account_is_active;
	private String account_is_fraud;

	public String getOrder_id() {
		return order_id;
	}

	public void setOrder_id(String order_id) {
		this.order_id = order_id;
	}

	public String getAgent_code() {
		return agent_code;
	}

	public void setAgent_code(String agent_code) {
		this.agent_code = agent_code;
	}

	public String getAgent_dept() {
		return agent_dept;
	}

	public void setAgent_dept(String agent_dept) {
		this.agent_dept = agent_dept;
	}

	public String getEvent() {
		return event;
	}

	public void setEvent(String event) {
		this.event = event;
	}

	public String getIs_fraud() {
		return is_fraud;
	}

	public void setIs_fraud(String is_fraud) {
		this.is_fraud = is_fraud;
	}

	public String getIs_locked() {
		return is_locked;
	}

	public void setIs_locked(String is_locked) {
		this.is_locked = is_locked;
	}

	public String getOrder_total() {
		return order_total;
	}

	public void setOrder_total(String order_total) {
		this.order_total = order_total;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getFraud_type() {
		return fraud_type;
	}

	public void setFraud_type(String fraud_type) {
		this.fraud_type = fraud_type;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getAccount_is_active() {
		return account_is_active;
	}

	public void setAccount_is_active(String account_is_active) {
		this.account_is_active = account_is_active;
	}

	public String getAccount_is_fraud() {
		return account_is_fraud;
	}

	public void setAccount_is_fraud(String account_is_fraud) {
		this.account_is_fraud = account_is_fraud;
	}

	@Override
	public String toString() {
		return "FraudCheckTxnUpdtRequestDTO [order_id=" + order_id + ", agent_code=" + agent_code + ",    agent_dept=" + agent_dept + ", event=" + event + ", is_fraud=" + is_fraud + ", is_locked=" + is_locked + ", order_total=" + order_total + ", status=" + status + ", fraud_type=" + fraud_type + ", note=" + note + ", account_is_active="
				+ account_is_active + ", account_is_fraud=" + account_is_fraud + "]";
	}

}
