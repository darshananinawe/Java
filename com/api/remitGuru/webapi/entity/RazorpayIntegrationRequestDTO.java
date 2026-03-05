package com.api.remitGuru.webapi.entity;

public class RazorpayIntegrationRequestDTO extends RemitAPIRequestDTO
{
	private String amount;
	private String receipt;
	private String currency;
	private String account_number;
	private String name;
	private String ifsc;
	private String rgtn;
	private String cid;
	private String accept_partial;
	private String first_min_partial_amount;
	private String reference_id;
	private String desc;
	private String contact;
	private String email;
	private String notifySms;
	private String notifyEmail;
	private String reminder_enable;
	private String orderMethod;
	private String razorpay_payment_id;
	private String razorpay_Refund_id;
	private String razorpay_payment_link_id;
	private String razorpay_payment_link_reference_id;
	private String razorpay_payment_link_status;
	private String razorpay_signature;
	
	
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public String getReceipt() {
		return receipt;
	}
	public void setReceipt(String receipt) {
		this.receipt = receipt;
	}
	public String getCurrency() {
		return currency;
	}
	public void setCurrency(String currency) {
		this.currency = currency;
	}
	public String getAccount_number() {
		return account_number;
	}
	public void setAccount_number(String account_number) {
		this.account_number = account_number;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getIfsc() {
		return ifsc;
	}
	public void setIfsc(String ifsc) {
		this.ifsc = ifsc;
	}
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	public String getCid() {
		return cid;
	}
	public void setCid(String cid) {
		this.cid = cid;
	}
	public String getAccept_partial() {
		return accept_partial;
	}
	public void setAccept_partial(String accept_partial) {
		this.accept_partial = accept_partial;
	}
	public String getFirst_min_partial_amount() {
		return first_min_partial_amount;
	}
	public void setFirst_min_partial_amount(String first_min_partial_amount) {
		this.first_min_partial_amount = first_min_partial_amount;
	}
	public String getReference_id() {
		return reference_id;
	}
	public void setReference_id(String reference_id) {
		this.reference_id = reference_id;
	}
	
	public String getDesc() {
		return desc;
	}
	public void setDesc(String desc) {
		this.desc = desc;
	}
	public String getContact() {
		return contact;
	}
	public void setContact(String contact) {
		this.contact = contact;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getNotifySms() {
		return notifySms;
	}
	public void setNotifySms(String notifySms) {
		this.notifySms = notifySms;
	}
	public String getNotifyEmail() {
		return notifyEmail;
	}
	public void setNotifyEmail(String notifyEmail) {
		this.notifyEmail = notifyEmail;
	}
	public String getReminder_enable() {
		return reminder_enable;
	}
	public void setReminder_enable(String reminder_enable) {
		this.reminder_enable = reminder_enable;
	}
	public String getOrderMethod() {
		return orderMethod;
	}
	public void setOrderMethod(String orderMethod) {
		this.orderMethod = orderMethod;
	}
	public String getRazorpay_payment_id() {
		return razorpay_payment_id;
	}
	public void setRazorpay_payment_id(String razorpay_payment_id) {
		this.razorpay_payment_id = razorpay_payment_id;
	}
	
	public String getRazorpay_Refund_id() {
		return razorpay_Refund_id;
	}
	public void setRazorpay_Refund_id(String razorpay_Refund_id) {
		this.razorpay_Refund_id = razorpay_Refund_id;
	}
	public String getRazorpay_payment_link_id() {
		return razorpay_payment_link_id;
	}
	public void setRazorpay_payment_link_id(String razorpay_payment_link_id) {
		this.razorpay_payment_link_id = razorpay_payment_link_id;
	}
	public String getRazorpay_payment_link_reference_id() {
		return razorpay_payment_link_reference_id;
	}
	public void setRazorpay_payment_link_reference_id(String razorpay_payment_link_reference_id) {
		this.razorpay_payment_link_reference_id = razorpay_payment_link_reference_id;
	}
	public String getRazorpay_payment_link_status() {
		return razorpay_payment_link_status;
	}
	public void setRazorpay_payment_link_status(String razorpay_payment_link_status) {
		this.razorpay_payment_link_status = razorpay_payment_link_status;
	}
	public String getRazorpay_signature() {
		return razorpay_signature;
	}
	public void setRazorpay_signature(String razorpay_signature) {
		this.razorpay_signature = razorpay_signature;
	}
}
