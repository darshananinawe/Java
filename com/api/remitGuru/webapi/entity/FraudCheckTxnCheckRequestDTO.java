package com.api.remitGuru.webapi.entity;

public class FraudCheckTxnCheckRequestDTO extends RemitAPIRequestDTO {

	// customer
	private String id;
	private String address1;
	private String address2;
	private String company;
	private String city;
	private String region;
	private String postal_code;
	private String country;
	private String email;
	private String phone;
	private String first_name;
	private String last_name;

	// payment
	private String method;
	private String payment_type;
	private Object bin;
	private String last_4;
	private Object exp_date;
	private Object avs_result_code;
	private String cvv_result_code;
	private String payment_status;
	private String actual_amt;
	private String actual_ccy;

	// transaction
	private String order_id;
	private String ordered_on;
	private String order_total;
	private String order_currency;
	private String order_type;
	private String order_is_digital;
	private String order_status;
	private String event;
	private String user_id;
	private String order_source;
	private String order_count;
	private String total_spent;
	private String session_id;
	private String first_purchase_date;
	private String last_purchase_date;

	// account
	private String account_id;
	private String avail_funds;
	private String closed_on;
	private String credit_limit;
	private String is_active;
	private String is_fraud;
	private String late_status_label;
	private String status;
	private String pin_change_on;
	private String email_change_on;
	private String address_change_on;
	private String password_change_on;
	private String phone_change_on;
	private String current_balance;

	// device
	private String ip_address;
	private String user_agent;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getAddress1() {
		return address1;
	}

	public void setAddress1(String address1) {
		this.address1 = address1;
	}

	public String getAddress2() {
		return address2;
	}

	public void setAddress2(String address2) {
		this.address2 = address2;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getPostal_code() {
		return postal_code;
	}

	public void setPostal_code(String postal_code) {
		this.postal_code = postal_code;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getFirst_name() {
		return first_name;
	}

	public void setFirst_name(String first_name) {
		this.first_name = first_name;
	}

	public String getLast_name() {
		return last_name;
	}

	public void setLast_name(String last_name) {
		this.last_name = last_name;
	}

	public String getMethod() {
		return method;
	}

	public void setMethod(String method) {
		this.method = method;
	}

	public Object getBin() {
		return bin;
	}

	public void setBin(Object bin) {
		this.bin = bin;
	}

	public String getLast_4() {
		return last_4;
	}

	public void setLast_4(String last_4) {
		this.last_4 = last_4;
	}

	public Object getExp_date() {
		return exp_date;
	}

	public void setExp_date(Object exp_date) {
		this.exp_date = exp_date;
	}

	public Object getAvs_result_code() {
		return avs_result_code;
	}

	public void setAvs_result_code(Object avs_result_code) {
		this.avs_result_code = avs_result_code;
	}

	public String getCvv_result_code() {
		return cvv_result_code;
	}

	public void setCvv_result_code(String cvv_result_code) {
		this.cvv_result_code = cvv_result_code;
	}

	public String getPayment_status() {
		return payment_status;
	}

	public void setPayment_status(String payment_status) {
		this.payment_status = payment_status;
	}

	public String getActual_amt() {
		return actual_amt;
	}

	public void setActual_amt(String actual_amt) {
		this.actual_amt = actual_amt;
	}

	public String getActual_ccy() {
		return actual_ccy;
	}

	public void setActual_ccy(String actual_ccy) {
		this.actual_ccy = actual_ccy;
	}

	public String getOrder_id() {
		return order_id;
	}

	public void setOrder_id(String order_id) {
		this.order_id = order_id;
	}

	public String getOrdered_on() {
		return ordered_on;
	}

	public void setOrdered_on(String ordered_on) {
		this.ordered_on = ordered_on;
	}

	public String isOrder_is_digital() {
		return order_is_digital;
	}

	public void setOrder_is_digital(String order_is_digital) {
		this.order_is_digital = order_is_digital;
	}

	public String getOrder_total() {
		return order_total;
	}

	public void setOrder_total(String order_total) {
		this.order_total = order_total;
	}

	public String getOrder_currency() {
		return order_currency;
	}

	public void setOrder_currency(String order_currency) {
		this.order_currency = order_currency;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getEvent() {
		return event;
	}

	public void setEvent(String event) {
		this.event = event;
	}

	public String getUser_id() {
		return user_id;
	}

	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}

	public String getOrder_source() {
		return order_source;
	}

	public void setOrder_source(String order_source) {
		this.order_source = order_source;
	}

	public String getOrder_count() {
		return order_count;
	}

	public void setOrder_count(String order_count) {
		this.order_count = order_count;
	}

	public String getTotal_spent() {
		return total_spent;
	}

	public void setTotal_spent(String total_spent) {
		this.total_spent = total_spent;
	}

	public String getSession_id() {
		return session_id;
	}

	public void setSession_id(String session_id) {
		this.session_id = session_id;
	}

	public String getFirst_purchase_date() {
		return first_purchase_date;
	}

	public void setFirst_purchase_date(String first_purchase_date) {
		this.first_purchase_date = first_purchase_date;
	}

	public String getLast_purchase_date() {
		return last_purchase_date;
	}

	public void setLast_purchase_date(String last_purchase_date) {
		this.last_purchase_date = last_purchase_date;
	}

	public String getIp_address() {
		return ip_address;
	}

	public void setIp_address(String ip_address) {
		this.ip_address = ip_address;
	}

	public String getUser_agent() {
		return user_agent;
	}

	public void setUser_agent(String user_agent) {
		this.user_agent = user_agent;
	}

	public String getAccount_id() {
		return account_id;
	}

	public void setAccount_id(String account_id) {
		this.account_id = account_id;
	}

	public String getAvail_funds() {
		return avail_funds;
	}

	public void setAvail_funds(String avail_funds) {
		this.avail_funds = avail_funds;
	}

	public String getClosed_on() {
		return closed_on;
	}

	public void setClosed_on(String closed_on) {
		this.closed_on = closed_on;
	}

	public String getCredit_limit() {
		return credit_limit;
	}

	public void setCredit_limit(String credit_limit) {
		this.credit_limit = credit_limit;
	}

	public String getIs_active() {
		return is_active;
	}

	public void setIs_active(String is_active) {
		this.is_active = is_active;
	}

	public String getIs_fraud() {
		return is_fraud;
	}

	public void setIs_fraud(String is_fraud) {
		this.is_fraud = is_fraud;
	}

	public String getLate_status_label() {
		return late_status_label;
	}

	public void setLate_status_label(String late_status_label) {
		this.late_status_label = late_status_label;
	}

	public String getPin_change_on() {
		return pin_change_on;
	}

	public void setPin_change_on(String pin_change_on) {
		this.pin_change_on = pin_change_on;
	}

	public String getEmail_change_on() {
		return email_change_on;
	}

	public void setEmail_change_on(String email_change_on) {
		this.email_change_on = email_change_on;
	}

	public String getAddress_change_on() {
		return address_change_on;
	}

	public void setAddress_change_on(String address_change_on) {
		this.address_change_on = address_change_on;
	}

	public String getPassword_change_on() {
		return password_change_on;
	}

	public void setPassword_change_on(String password_change_on) {
		this.password_change_on = password_change_on;
	}

	public String getPhone_change_on() {
		return phone_change_on;
	}

	public void setPhone_change_on(String phone_change_on) {
		this.phone_change_on = phone_change_on;
	}

	public String getCurrent_balance() {
		return current_balance;
	}

	public void setCurrent_balance(String current_balance) {
		this.current_balance = current_balance;
	}

	public String getPayment_type() {
		return payment_type;
	}

	public void setPayment_type(String payment_type) {
		this.payment_type = payment_type;
	}

	public String getOrder_type() {
		return order_type;
	}

	public void setOrder_type(String order_type) {
		this.order_type = order_type;
	}

	public String getOrder_status() {
		return order_status;
	}

	public void setOrder_status(String order_status) {
		this.order_status = order_status;
	}

	public String getOrder_is_digital() {
		return order_is_digital;
	}

	@Override
	public String toString() {
		return "FraudCheckTxnCheckRequestDTO [id=" + id + ", address1=" + address1 + ", address2=" + address2 + ", company=" + company + ", city=" + city + ", region=" + region + ", postal_code=" + postal_code + ", country=" + country + ", email=" + email + ", phone=" + phone + ", first_name=" + first_name + ", last_name=" + last_name + ", method="
				+ method + ", payment_type=" + payment_type + ", bin=" + bin + ", last_4=" + last_4 + ", exp_date=" + exp_date + ", avs_result_code=" + avs_result_code + ", cvv_result_code=" + cvv_result_code + ", payment_status=" + payment_status + ", actual_amt=" + actual_amt + ", actual_ccy=" + actual_ccy + ", order_id=" + order_id
				+ ", ordered_on=" + ordered_on + ", order_total=" + order_total + ", order_currency=" + order_currency + ", order_type=" + order_type + ", order_is_digital=" + order_is_digital + ", order_status=" + order_status + ", event=" + event + ", user_id=" + user_id + ", order_source=" + order_source + ", order_count=" + order_count
				+ ", total_spent=" + total_spent + ", session_id=" + session_id + ", first_purchase_date=" + first_purchase_date + ", last_purchase_date=" + last_purchase_date + ", account_id=" + account_id + ", avail_funds=" + avail_funds + ", closed_on=" + closed_on + ", credit_limit=" + credit_limit + ", is_active=" + is_active + ", is_fraud="
				+ is_fraud + ", late_status_label=" + late_status_label + ", status=" + status + ", pin_change_on=" + pin_change_on + ", email_change_on=" + email_change_on + ", address_change_on=" + address_change_on + ", password_change_on=" + password_change_on + ", phone_change_on=" + phone_change_on + ", current_balance=" + current_balance
				+ ", ip_address=" + ip_address + ", user_agent=" + user_agent + "]";
	}

}
