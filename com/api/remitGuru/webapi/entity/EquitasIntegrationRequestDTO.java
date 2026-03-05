package com.api.remitGuru.webapi.entity;




public class EquitasIntegrationRequestDTO extends RemitAPIRequestDTO{
	
	private String customerId;
	private String externalReferenceId;
	private String dealId;
	private String accessToken;
	private String reqBranchId;
	private String mobileNo;
	private String relatedRefNo;
	private String sourceCode;
	private String hostCode;
	private String txnBranch;
	private String sourceRefNo;
	private String txnRefNo;
	private String paymentTxnType;
	private String networkCode;
	private String otp;
	private String accountNumber;
	private String holdAmount;
	private String holdDesc;
	private String endDate;
	private String earmarkType;
	private String accountId;
	private String sendCurrCode;
	private String recvCurrCode;
	private String exRateCurrency;
	private String clientGenRefNo;
	private String rgtn;
	private String holdNumber;
	private String oldHoldAmount;
	private String newHoldAmount;
	private String oldEndDate;
	private String newEndDate;
	private String originalTransactionID;
	
	private String eventType;
	private String creationTimestamp;
	private String productType;
	private String productName;
	private String utilisationDate;
	private String utilisationAmt;
	private String utilisationCcy;
	
	private String cancellationDate;
	private String cancellationAmt;
	private String cancellationCcy;
	private String cancellationNearRate;
	
	
	private String id;
	private String partyId;
	private String partyName;
    private String amount;
    private String currency;
    
    private String name;
    private String tradeExternalReference;
    private String tradeDate;
    private String tradeTime;
    private String trader;
    private String systemDate;
    private String captureDate;
    private String sourceSystem;
    private String tradeStatus;
    private String comment1;
    private String comment2;
    private String comment3;
    private String deliverable;
    private String fixingDate;
    private String settlementDate;
    private String settlementCurrency;
    private String fixingSource;
    private String cutoff;
    private String buySellType;
    private String dealtCurrency;
    private String valueDate;
    private String spotDate;
    private String settlementMethod;
    private String currency1;
    private String currency2;
    private String quoteBasis;
    private String quotation;
    private String rate	;
    private String spotRate;
    private String fwdPoints;
    private String agreedMargin;
    private String ibPlusMargin;
    private String panNo;
    
    private String sendAmount;
    private String sendCurrency;
    
    private String apiCallFrom;
    
    private String tranRefId;
    private String reqRefNo;
    private String reqDateTime;
    private String rawMsg;
    private String msgType;
    private String txnAmntFCY;
    private String txnCurr;
    private String txnAmntINRequiv;
    private String txnDate;
    private String senderName;
    private String senderCountryName;
    private String senderCountryCode;
    private String senderCountryAddress;
    private String senderCountryCity;
    private String receiverName;
    private String receivingCountryName;
    private String receivingCountryCode;
    private String receivingCountryAddress;
    private String receivingCountryCity;
    private String senderBankBIC;
    private String senderBankName;
    private String senderBankAddress;
    private String senderBankCountry;
    private String senderBankCountryCode;
    private String beneBankBIC;
    private String beneBankName;
    private String beneBankAddress;
    private String beneBankCountry;
    private String beneBankCountryCode;
    private String senderCorrBankInvolved;
    private String receiverCorrBankInvolved;
    private String senderCorrBankBIC;
    private String senderCorrBankName;
    private String senderCorrBankAddress;
    private String senderCorrBankCountry;
    private String senderCorrBankCountryCode;
    private String receiverCorrBankBIC;
    private String receiverCorrBankName;
    private String receiverCorrBankAddress;
    private String receiverCorrBankCountry;
    private String receiverCorrBankCountryCode;
    private String remittance_Info;
    private String sender_To_Reciever_Info;
    private String sender_acct_num;
    private String receiver_acct_num;
    private String additional_field1;
    private String additional_field2;
    private String additional_field3;
    private String additional_field4;
    private String additional_field5;
    private String additional_field6;
    private String additional_field7;
    private String additional_field8;
    private String additional_field9;
    private String additional_field10;
    
    private String flgBenefAcctType;
    private String debitAccountNumber;
    private String transactionAmount;
    private String narrative;
    private String creditAccountNumber;
    private String transactionID;
    
    private String comment;
    private String decision;
    
    private String cmd;
    private String user;
    
    //FRM 
    
    private String eventSubType;
    private String eventName;
    private String host_id;
    private String sys_time;
    private String source_system;
    private String event_id;
    private String is_Post_transaction;
    private String channel;
    private String reg_type;
    private String source;
    private String succ_fail_Flg;
    private String error_Desc;
    private String event_date;
    private String device_Id;
    private String country_Code;
    private String error_code;
    private String rcre_time;
    private String longitude;
    private String latitude;
    private String postal_code;
    private String DOB_mismatch;
    private String CIN_mismatch;
    private String otp_sent_mobile_number;
    private String otp_sent_email_address;
    private String otp_delivery_status;
    private String otp_validation_status;
    private String password_set;
    private String password_mismatch;
    private String authentication_method;
    private String change_any_of_filed;
    private String net_add_place;
    
    private String ip_City;
    private String ip_State;
    
    private String ip_Country;
    private String add_entity1;
    private String add_entity2;
    private String add_entity3;
    private String add_entity4;
    private String add_entity5;
    private String add_entity6;
    private String add_entity7;
    private String add_entity8;
    private String add_entity9;
    private String add_entity10;
    private String vintage;
    private String otherbank_vintage;
    private String branch_ID;
    private String account_number;
    private String country;
    private String pan;
    private String ITR_filed;
    private String first_name;
    private String middle_name;
    private String last_name;
    private String mobile_Number;
    private String email_ID;
    private String gender;
    private String address;
    private String city;
    private String state;
    private String zip_code;
    private String nationality;
    private String permissible_account_number;
    private String account_status;
    private String account_clear_balance;
    private String account_type;
    private String cust_ID;
    private String cust_type;
    private String customer_program;
    private String KYC_status;
    
    private String otp_authentication;
    private String beneficiary;
    private String receiver_country;
    private String country_currency;
    private String delivery_option;
    private String swift_code;
    private String bank_name;
    private String bank_branch;
    private String bank_address;
    private String routing_number;
    private String receiver_account_number;
    private String nick_name;
    private String address_1;
    private String address_2;
    private String relationship;
    private String zippcode;
    private String isd_code;
    private String intermediary_bank_swift_code;
    private String intermediary_bank_name;
    private String intermediary_bank_address;
    private String intermediary_bank_country_name;
    private String intermediary_account_no;
    private String exchange_rate;
    private String user_type;
    private String cust_name;
    private String tran_date;
    private String payee_accounttype;
    private String user_id;
    
    private String last_login_ts;
    private String mac_id;
    private String account_id;
    private String last_login_ip;
    private String app_id;
    private String cust_id;
    private String cin_error;
    private String password_reset;
    private String reset_authentication_method;
    private String change_any_field;
    
    private String transaction_reference_number;
    private String purpose_of_transfer;
    private String total_fee;	
    private String conversion_rate;
    private String conversion_rate_applied;
    private String send_mode_code;
    private String program_code;
    private String booking_conversion_rate;
    private String booking_rate_applied;
    private String source_of_fund;
    private String swift_charge_type;
    private String document_details; 
    private String promo_details;
    private String receiver_nick_name;
    private String receiver_first_name;
    private String receiver_middle_name;
    private String receiver_last_name;
    private String receiver_bank_name;
    private String receiver_bank_account_number;
    private String receiver_bank_address;
    private String receiving_amount;
    private String receiver_currency;
    private String receiver_address1;
    private String receiver_address2;
    private String receiver_city;
    private String receiver_state;
    private String receiver_zip_code;
    private String receiver_bank_branch;
    private String sender_name;
    private String sender_bank;
    private String sender_currency;
    private String sender_bank_name;
    private String sender_bank_account_number;
    private String sender_bank_address;
    private String sender_amount;
    private String sender_address1;
    private String sender_address2;
    private String sender_city;
    private String sender_state;
    private String sender_country;
    private String sender_zip_code;
    private String sender_bank_branch;
    private String lrs_limit_exceed;
    private String intermediary_bank_city;
    private String intermediary_bank_state;
    private String intermediary_bank_country;
    private String intermediary_bank_zip_code;
    private String transfer_fee;
    private String estimate_delivery_date;
    private String transaction_initiation_date;
    private String country_providing_the_service;
    private String lien_mark;
    private String maker;
    private String checker;
    private String deal_id;
    private String aml;
    private String transactional_limit_flag_exceed_flag;
    private String cust_mobile_no;
    private String avl_bal;
    private String part_tran_type;
    private String daily_limit;
    private String txn_type;
    private String acct_open_date;
    private String payee_reg_flag;
    private String distance;
    
    //LRS
    private String txnAmount;
    private String tcnCcy;
    private String custDeclaredAmtINR;
    private String codPurpose;
    private String mccCode;
    private String refCustItNum;
    private String txnAmountINR ;
    private String Account_No;
    private String senderAccountId;
    private String otpType;
    
    private String txnID;
    private String otpId;
    
   
    
    
    public String getOtpId() {
		return otpId;
	}

	public void setOtpId(String otpId) {
		this.otpId = otpId;
	}

	public String getOtpType() {
		return otpType;
	}

	public void setOtpType(String otpType) {
		this.otpType = otpType;
	}

	public String getTxnID() {
		return txnID;
	}

	public void setTxnID(String txnID) {
		this.txnID = txnID;
	}

	public String getSenderAccountId() {
		return senderAccountId;
	}

	public void setSenderAccountId(String senderAccountId) {
		this.senderAccountId = senderAccountId;
	}

	public String getTxnAmountINR() {
		return txnAmountINR;
	}

	public void setTxnAmountINR(String txnAmountINR) {
		this.txnAmountINR = txnAmountINR;
	}

	public String getAccount_No() {
		return Account_No;
	}

	public void setAccount_No(String account_No) {
		Account_No = account_No;
	}

	public String getRefCustItNum() {
		return refCustItNum;
	}

	public void setRefCustItNum(String refCustItNum) {
		this.refCustItNum = refCustItNum;
	}

	public String getTxnAmount() {
		return txnAmount;
	}

	public void setTxnAmount(String txnAmount) {
		this.txnAmount = txnAmount;
	}

	public String getTcnCcy() {
		return tcnCcy;
	}

	public void setTcnCcy(String tcnCcy) {
		this.tcnCcy = tcnCcy;
	}

	public String getCustDeclaredAmtINR() {
		return custDeclaredAmtINR;
	}

	public void setCustDeclaredAmtINR(String custDeclaredAmtINR) {
		this.custDeclaredAmtINR = custDeclaredAmtINR;
	}

	public String getCodPurpose() {
		return codPurpose;
	}

	public void setCodPurpose(String codPurpose) {
		this.codPurpose = codPurpose;
	}

	public String getMccCode() {
		return mccCode;
	}

	public void setMccCode(String mccCode) {
		this.mccCode = mccCode;
	}

	public String getChange_any_of_filed() {
		return change_any_of_filed;
	}

	public void setChange_any_of_filed(String change_any_of_filed) {
		this.change_any_of_filed = change_any_of_filed;
	}

	public String getNet_add_place() {
		return net_add_place;
	}

	public void setNet_add_place(String net_add_place) {
		this.net_add_place = net_add_place;
	}
    
    public String getIp_City() {
		return ip_City;
	}

	public void setIp_City(String ip_City) {
		this.ip_City = ip_City;
	}

	public String getIp_State() {
		return ip_State;
	}

	public void setIp_State(String ip_State) {
		this.ip_State = ip_State;
	}

	public String getIp_Country() {
		return ip_Country;
	}

	public void setIp_Country(String ip_Country) {
		this.ip_Country = ip_Country;
	}

	
     public String getTransaction_reference_number() {
		return transaction_reference_number;
	}

	public void setTransaction_reference_number(String transaction_reference_number) {
		this.transaction_reference_number = transaction_reference_number;
	}

	public String getPurpose_of_transfer() {
		return purpose_of_transfer;
	}

	public void setPurpose_of_transfer(String purpose_of_transfer) {
		this.purpose_of_transfer = purpose_of_transfer;
	}

	public String getTotal_fee() {
		return total_fee;
	}

	public void setTotal_fee(String total_fee) {
		this.total_fee = total_fee;
	}

	public String getConversion_rate() {
		return conversion_rate;
	}

	public void setConversion_rate(String conversion_rate) {
		this.conversion_rate = conversion_rate;
	}

	public String getConversion_rate_applied() {
		return conversion_rate_applied;
	}

	public void setConversion_rate_applied(String conversion_rate_applied) {
		this.conversion_rate_applied = conversion_rate_applied;
	}

	public String getSend_mode_code() {
		return send_mode_code;
	}

	public void setSend_mode_code(String send_mode_code) {
		this.send_mode_code = send_mode_code;
	}

	public String getProgram_code() {
		return program_code;
	}

	public void setProgram_code(String program_code) {
		this.program_code = program_code;
	}

	public String getBooking_conversion_rate() {
		return booking_conversion_rate;
	}

	public void setBooking_conversion_rate(String booking_conversion_rate) {
		this.booking_conversion_rate = booking_conversion_rate;
	}

	public String getBooking_rate_applied() {
		return booking_rate_applied;
	}

	public void setBooking_rate_applied(String booking_rate_applied) {
		this.booking_rate_applied = booking_rate_applied;
	}

	public String getSource_of_fund() {
		return source_of_fund;
	}

	public void setSource_of_fund(String source_of_fund) {
		this.source_of_fund = source_of_fund;
	}

	public String getSwift_charge_type() {
		return swift_charge_type;
	}

	public void setSwift_charge_type(String swift_charge_type) {
		this.swift_charge_type = swift_charge_type;
	}

	public String getDocument_details() {
		return document_details;
	}

	public void setDocument_details(String document_details) {
		this.document_details = document_details;
	}

	public String getPromo_details() {
		return promo_details;
	}

	public void setPromo_details(String promo_details) {
		this.promo_details = promo_details;
	}

	public String getReceiver_nick_name() {
		return receiver_nick_name;
	}

	public void setReceiver_nick_name(String receiver_nick_name) {
		this.receiver_nick_name = receiver_nick_name;
	}

	public String getReceiver_first_name() {
		return receiver_first_name;
	}

	public void setReceiver_first_name(String receiver_first_name) {
		this.receiver_first_name = receiver_first_name;
	}

	public String getReceiver_middle_name() {
		return receiver_middle_name;
	}

	public void setReceiver_middle_name(String receiver_middle_name) {
		this.receiver_middle_name = receiver_middle_name;
	}

	public String getReceiver_last_name() {
		return receiver_last_name;
	}

	public void setReceiver_last_name(String receiver_last_name) {
		this.receiver_last_name = receiver_last_name;
	}

	public String getReceiver_bank_name() {
		return receiver_bank_name;
	}

	public void setReceiver_bank_name(String receiver_bank_name) {
		this.receiver_bank_name = receiver_bank_name;
	}

	public String getReceiver_bank_account_number() {
		return receiver_bank_account_number;
	}

	public void setReceiver_bank_account_number(String receiver_bank_account_number) {
		this.receiver_bank_account_number = receiver_bank_account_number;
	}

	public String getReceiver_bank_address() {
		return receiver_bank_address;
	}

	public void setReceiver_bank_address(String receiver_bank_address) {
		this.receiver_bank_address = receiver_bank_address;
	}

	public String getReceiving_amount() {
		return receiving_amount;
	}

	public void setReceiving_amount(String receiving_amount) {
		this.receiving_amount = receiving_amount;
	}

	public String getReceiver_currency() {
		return receiver_currency;
	}

	public void setReceiver_currency(String receiver_currency) {
		this.receiver_currency = receiver_currency;
	}

	public String getReceiver_address1() {
		return receiver_address1;
	}

	public void setReceiver_address1(String receiver_address1) {
		this.receiver_address1 = receiver_address1;
	}

	public String getReceiver_address2() {
		return receiver_address2;
	}

	public void setReceiver_address2(String receiver_address2) {
		this.receiver_address2 = receiver_address2;
	}

	public String getReceiver_city() {
		return receiver_city;
	}

	public void setReceiver_city(String receiver_city) {
		this.receiver_city = receiver_city;
	}

	public String getReceiver_state() {
		return receiver_state;
	}

	public void setReceiver_state(String receiver_state) {
		this.receiver_state = receiver_state;
	}

	public String getReceiver_zip_code() {
		return receiver_zip_code;
	}

	public void setReceiver_zip_code(String receiver_zip_code) {
		this.receiver_zip_code = receiver_zip_code;
	}

	public String getReceiver_bank_branch() {
		return receiver_bank_branch;
	}

	public void setReceiver_bank_branch(String receiver_bank_branch) {
		this.receiver_bank_branch = receiver_bank_branch;
	}

	public String getSender_name() {
		return sender_name;
	}

	public void setSender_name(String sender_name) {
		this.sender_name = sender_name;
	}

	public String getSender_bank() {
		return sender_bank;
	}

	public void setSender_bank(String sender_bank) {
		this.sender_bank = sender_bank;
	}

	public String getSender_currency() {
		return sender_currency;
	}

	public void setSender_currency(String sender_currency) {
		this.sender_currency = sender_currency;
	}

	public String getSender_bank_name() {
		return sender_bank_name;
	}

	public void setSender_bank_name(String sender_bank_name) {
		this.sender_bank_name = sender_bank_name;
	}

	public String getSender_bank_account_number() {
		return sender_bank_account_number;
	}

	public void setSender_bank_account_number(String sender_bank_account_number) {
		this.sender_bank_account_number = sender_bank_account_number;
	}

	public String getSender_bank_address() {
		return sender_bank_address;
	}

	public void setSender_bank_address(String sender_bank_address) {
		this.sender_bank_address = sender_bank_address;
	}

	public String getSender_amount() {
		return sender_amount;
	}

	public void setSender_amount(String sender_amount) {
		this.sender_amount = sender_amount;
	}

	public String getSender_address1() {
		return sender_address1;
	}

	public void setSender_address1(String sender_address1) {
		this.sender_address1 = sender_address1;
	}

	public String getSender_address2() {
		return sender_address2;
	}

	public void setSender_address2(String sender_address2) {
		this.sender_address2 = sender_address2;
	}

	public String getSender_city() {
		return sender_city;
	}

	public void setSender_city(String sender_city) {
		this.sender_city = sender_city;
	}

	public String getSender_state() {
		return sender_state;
	}

	public void setSender_state(String sender_state) {
		this.sender_state = sender_state;
	}

	public String getSender_country() {
		return sender_country;
	}

	public void setSender_country(String sender_country) {
		this.sender_country = sender_country;
	}

	public String getSender_zip_code() {
		return sender_zip_code;
	}

	public void setSender_zip_code(String sender_zip_code) {
		this.sender_zip_code = sender_zip_code;
	}

	public String getSender_bank_branch() {
		return sender_bank_branch;
	}

	public void setSender_bank_branch(String sender_bank_branch) {
		this.sender_bank_branch = sender_bank_branch;
	}

	public String getLrs_limit_exceed() {
		return lrs_limit_exceed;
	}

	public void setLrs_limit_exceed(String lrs_limit_exceed) {
		this.lrs_limit_exceed = lrs_limit_exceed;
	}

	public String getIntermediary_bank_city() {
		return intermediary_bank_city;
	}

	public void setIntermediary_bank_city(String intermediary_bank_city) {
		this.intermediary_bank_city = intermediary_bank_city;
	}

	public String getIntermediary_bank_state() {
		return intermediary_bank_state;
	}

	public void setIntermediary_bank_state(String intermediary_bank_state) {
		this.intermediary_bank_state = intermediary_bank_state;
	}

	public String getIntermediary_bank_country() {
		return intermediary_bank_country;
	}

	public void setIntermediary_bank_country(String intermediary_bank_country) {
		this.intermediary_bank_country = intermediary_bank_country;
	}

	public String getIntermediary_bank_zip_code() {
		return intermediary_bank_zip_code;
	}

	public void setIntermediary_bank_zip_code(String intermediary_bank_zip_code) {
		this.intermediary_bank_zip_code = intermediary_bank_zip_code;
	}

	public String getTransfer_fee() {
		return transfer_fee;
	}

	public void setTransfer_fee(String transfer_fee) {
		this.transfer_fee = transfer_fee;
	}

	public String getEstimate_delivery_date() {
		return estimate_delivery_date;
	}

	public void setEstimate_delivery_date(String estimate_delivery_date) {
		this.estimate_delivery_date = estimate_delivery_date;
	}

	public String getTransaction_initiation_date() {
		return transaction_initiation_date;
	}

	public void setTransaction_initiation_date(String transaction_initiation_date) {
		this.transaction_initiation_date = transaction_initiation_date;
	}

	public String getCountry_providing_the_service() {
		return country_providing_the_service;
	}

	public void setCountry_providing_the_service(String country_providing_the_service) {
		this.country_providing_the_service = country_providing_the_service;
	}

	public String getLien_mark() {
		return lien_mark;
	}

	public void setLien_mark(String lien_mark) {
		this.lien_mark = lien_mark;
	}

	public String getMaker() {
		return maker;
	}

	public void setMaker(String maker) {
		this.maker = maker;
	}

	public String getChecker() {
		return checker;
	}

	public void setChecker(String checker) {
		this.checker = checker;
	}

	public String getDeal_id() {
		return deal_id;
	}

	public void setDeal_id(String deal_id) {
		this.deal_id = deal_id;
	}

	public String getAml() {
		return aml;
	}

	public void setAml(String aml) {
		this.aml = aml;
	}

	public String getTransactional_limit_flag_exceed_flag() {
		return transactional_limit_flag_exceed_flag;
	}

	public void setTransactional_limit_flag_exceed_flag(String transactional_limit_flag_exceed_flag) {
		this.transactional_limit_flag_exceed_flag = transactional_limit_flag_exceed_flag;
	}

	public String getCust_mobile_no() {
		return cust_mobile_no;
	}

	public void setCust_mobile_no(String cust_mobile_no) {
		this.cust_mobile_no = cust_mobile_no;
	}

	public String getAvl_bal() {
		return avl_bal;
	}

	public void setAvl_bal(String avl_bal) {
		this.avl_bal = avl_bal;
	}

	public String getPart_tran_type() {
		return part_tran_type;
	}

	public void setPart_tran_type(String part_tran_type) {
		this.part_tran_type = part_tran_type;
	}

	public String getDaily_limit() {
		return daily_limit;
	}

	public void setDaily_limit(String daily_limit) {
		this.daily_limit = daily_limit;
	}

	public String getTxn_type() {
		return txn_type;
	}

	public void setTxn_type(String txn_type) {
		this.txn_type = txn_type;
	}

	public String getAcct_open_date() {
		return acct_open_date;
	}

	public void setAcct_open_date(String acct_open_date) {
		this.acct_open_date = acct_open_date;
	}

	public String getPayee_reg_flag() {
		return payee_reg_flag;
	}

	public void setPayee_reg_flag(String payee_reg_flag) {
		this.payee_reg_flag = payee_reg_flag;
	}

	public String getDistance() {
		return distance;
	}

	public void setDistance(String distance) {
		this.distance = distance;
	}

	public String getLast_login_ts() {
		return last_login_ts;
	}

	public void setLast_login_ts(String last_login_ts) {
		this.last_login_ts = last_login_ts;
	}

	public String getMac_id() {
		return mac_id;
	}

	public void setMac_id(String mac_id) {
		this.mac_id = mac_id;
	}

	public String getAccount_id() {
		return account_id;
	}

	public void setAccount_id(String account_id) {
		this.account_id = account_id;
	}

	public String getLast_login_ip() {
		return last_login_ip;
	}

	public void setLast_login_ip(String last_login_ip) {
		this.last_login_ip = last_login_ip;
	}

	public String getApp_id() {
		return app_id;
	}

	public void setApp_id(String app_id) {
		this.app_id = app_id;
	}

	public String getCust_id() {
		return cust_id;
	}

	public void setCust_id(String cust_id) {
		this.cust_id = cust_id;
	}

	public String getCin_error() {
		return cin_error;
	}

	public void setCin_error(String cin_error) {
		this.cin_error = cin_error;
	}

	public String getPassword_reset() {
		return password_reset;
	}

	public void setPassword_reset(String password_reset) {
		this.password_reset = password_reset;
	}

	public String getReset_authentication_method() {
		return reset_authentication_method;
	}

	public void setReset_authentication_method(String reset_authentication_method) {
		this.reset_authentication_method = reset_authentication_method;
	}

	public String getChange_any_field() {
		return change_any_field;
	}

	public void setChange_any_field(String change_any_field) {
		this.change_any_field = change_any_field;
	}

	public String getOtp_authentication() {
		return otp_authentication;
	}

	public void setOtp_authentication(String otp_authentication) {
		this.otp_authentication = otp_authentication;
	}

	public String getBeneficiary() {
		return beneficiary;
	}

	public void setBeneficiary(String beneficiary) {
		this.beneficiary = beneficiary;
	}

	public String getReceiver_country() {
		return receiver_country;
	}

	public void setReceiver_country(String receiver_country) {
		this.receiver_country = receiver_country;
	}

	public String getCountry_currency() {
		return country_currency;
	}

	public void setCountry_currency(String country_currency) {
		this.country_currency = country_currency;
	}

	public String getDelivery_option() {
		return delivery_option;
	}

	public void setDelivery_option(String delivery_option) {
		this.delivery_option = delivery_option;
	}

	public String getSwift_code() {
		return swift_code;
	}

	public void setSwift_code(String swift_code) {
		this.swift_code = swift_code;
	}

	public String getBank_name() {
		return bank_name;
	}

	public void setBank_name(String bank_name) {
		this.bank_name = bank_name;
	}

	public String getBank_branch() {
		return bank_branch;
	}

	public void setBank_branch(String bank_branch) {
		this.bank_branch = bank_branch;
	}

	public String getBank_address() {
		return bank_address;
	}

	public void setBank_address(String bank_address) {
		this.bank_address = bank_address;
	}

	public String getRouting_number() {
		return routing_number;
	}

	public void setRouting_number(String routing_number) {
		this.routing_number = routing_number;
	}

	public String getReceiver_account_number() {
		return receiver_account_number;
	}

	public void setReceiver_account_number(String receiver_account_number) {
		this.receiver_account_number = receiver_account_number;
	}

	public String getNick_name() {
		return nick_name;
	}

	public void setNick_name(String nick_name) {
		this.nick_name = nick_name;
	}

	public String getAddress_1() {
		return address_1;
	}

	public void setAddress_1(String address_1) {
		this.address_1 = address_1;
	}

	public String getAddress_2() {
		return address_2;
	}

	public void setAddress_2(String address_2) {
		this.address_2 = address_2;
	}

	public String getRelationship() {
		return relationship;
	}

	public void setRelationship(String relationship) {
		this.relationship = relationship;
	}

	public String getZippcode() {
		return zippcode;
	}

	public void setZippcode(String zippcode) {
		this.zippcode = zippcode;
	}

	public String getIsd_code() {
		return isd_code;
	}

	public void setIsd_code(String isd_code) {
		this.isd_code = isd_code;
	}

	public String getIntermediary_bank_swift_code() {
		return intermediary_bank_swift_code;
	}

	public void setIntermediary_bank_swift_code(String intermediary_bank_swift_code) {
		this.intermediary_bank_swift_code = intermediary_bank_swift_code;
	}

	public String getIntermediary_bank_name() {
		return intermediary_bank_name;
	}

	public void setIntermediary_bank_name(String intermediary_bank_name) {
		this.intermediary_bank_name = intermediary_bank_name;
	}

	public String getIntermediary_bank_address() {
		return intermediary_bank_address;
	}

	public void setIntermediary_bank_address(String intermediary_bank_address) {
		this.intermediary_bank_address = intermediary_bank_address;
	}

	public String getIntermediary_bank_country_name() {
		return intermediary_bank_country_name;
	}

	public void setIntermediary_bank_country_name(String intermediary_bank_country_name) {
		this.intermediary_bank_country_name = intermediary_bank_country_name;
	}

	public String getIntermediary_account_no() {
		return intermediary_account_no;
	}

	public void setIntermediary_account_no(String intermediary_account_no) {
		this.intermediary_account_no = intermediary_account_no;
	}

	public String getExchange_rate() {
		return exchange_rate;
	}

	public void setExchange_rate(String exchange_rate) {
		this.exchange_rate = exchange_rate;
	}

	public String getUser_type() {
		return user_type;
	}

	public void setUser_type(String user_type) {
		this.user_type = user_type;
	}

	public String getCust_name() {
		return cust_name;
	}

	public void setCust_name(String cust_name) {
		this.cust_name = cust_name;
	}

	public String getTran_date() {
		return tran_date;
	}

	public void setTran_date(String tran_date) {
		this.tran_date = tran_date;
	}

	public String getPayee_accounttype() {
		return payee_accounttype;
	}

	public void setPayee_accounttype(String payee_accounttype) {
		this.payee_accounttype = payee_accounttype;
	}

	public String getUser_id() {
		return user_id;
	}

	public void setUser_id(String user_id) {
		this.user_id = user_id;
	}

	public String getEventSubType() {
		return eventSubType;
	}

	public void setEventSubType(String eventSubType) {
		this.eventSubType = eventSubType;
	}

	public String getEventName() {
		return eventName;
	}

	public void setEventName(String eventName) {
		this.eventName = eventName;
	}

	public String getHost_id() {
		return host_id;
	}

	public void setHost_id(String host_id) {
		this.host_id = host_id;
	}

	public String getSys_time() {
		return sys_time;
	}

	public void setSys_time(String sys_time) {
		this.sys_time = sys_time;
	}

	public String getSource_system() {
		return source_system;
	}

	public void setSource_system(String source_system) {
		this.source_system = source_system;
	}

	public String getEvent_id() {
		return event_id;
	}

	public void setEvent_id(String event_id) {
		this.event_id = event_id;
	}

	public String getIs_Post_transaction() {
		return is_Post_transaction;
	}

	public void setIs_Post_transaction(String is_Post_transaction) {
		this.is_Post_transaction = is_Post_transaction;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public String getReg_type() {
		return reg_type;
	}

	public void setReg_type(String reg_type) {
		this.reg_type = reg_type;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getSucc_fail_Flg() {
		return succ_fail_Flg;
	}

	public void setSucc_fail_Flg(String succ_fail_Flg) {
		this.succ_fail_Flg = succ_fail_Flg;
	}

	public String getError_Desc() {
		return error_Desc;
	}

	public void setError_Desc(String error_Desc) {
		this.error_Desc = error_Desc;
	}

	public String getEvent_date() {
		return event_date;
	}

	public void setEvent_date(String event_date) {
		this.event_date = event_date;
	}

	public String getDevice_Id() {
		return device_Id;
	}

	public void setDevice_Id(String device_Id) {
		this.device_Id = device_Id;
	}

	public String getCountry_Code() {
		return country_Code;
	}

	public void setCountry_Code(String country_Code) {
		this.country_Code = country_Code;
	}

	public String getError_code() {
		return error_code;
	}

	public void setError_code(String error_code) {
		this.error_code = error_code;
	}

	public String getRcre_time() {
		return rcre_time;
	}

	public void setRcre_time(String rcre_time) {
		this.rcre_time = rcre_time;
	}

	public String getLongitude() {
		return longitude;
	}

	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}

	public String getLatitude() {
		return latitude;
	}

	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}

	public String getPostal_code() {
		return postal_code;
	}

	public void setPostal_code(String postal_code) {
		this.postal_code = postal_code;
	}

	public String getDOB_mismatch() {
		return DOB_mismatch;
	}

	public void setDOB_mismatch(String dOB_mismatch) {
		DOB_mismatch = dOB_mismatch;
	}

	public String getCIN_mismatch() {
		return CIN_mismatch;
	}

	public void setCIN_mismatch(String cIN_mismatch) {
		CIN_mismatch = cIN_mismatch;
	}

	public String getOtp_sent_mobile_number() {
		return otp_sent_mobile_number;
	}

	public void setOtp_sent_mobile_number(String otp_sent_mobile_number) {
		this.otp_sent_mobile_number = otp_sent_mobile_number;
	}

	public String getOtp_sent_email_address() {
		return otp_sent_email_address;
	}

	public void setOtp_sent_email_address(String otp_sent_email_address) {
		this.otp_sent_email_address = otp_sent_email_address;
	}

	public String getOtp_delivery_status() {
		return otp_delivery_status;
	}

	public void setOtp_delivery_status(String otp_delivery_status) {
		this.otp_delivery_status = otp_delivery_status;
	}

	public String getOtp_validation_status() {
		return otp_validation_status;
	}

	public void setOtp_validation_status(String otp_validation_status) {
		this.otp_validation_status = otp_validation_status;
	}

	public String getPassword_set() {
		return password_set;
	}

	public void setPassword_set(String password_set) {
		this.password_set = password_set;
	}

	public String getPassword_mismatch() {
		return password_mismatch;
	}

	public void setPassword_mismatch(String password_mismatch) {
		this.password_mismatch = password_mismatch;
	}

	public String getAuthentication_method() {
		return authentication_method;
	}

	public void setAuthentication_method(String authentication_method) {
		this.authentication_method = authentication_method;
	}

	
	public String getAdd_entity1() {
		return add_entity1;
	}

	public void setAdd_entity1(String add_entity1) {
		this.add_entity1 = add_entity1;
	}

	public String getAdd_entity2() {
		return add_entity2;
	}

	public void setAdd_entity2(String add_entity2) {
		this.add_entity2 = add_entity2;
	}

	public String getAdd_entity3() {
		return add_entity3;
	}

	public void setAdd_entity3(String add_entity3) {
		this.add_entity3 = add_entity3;
	}

	public String getAdd_entity4() {
		return add_entity4;
	}

	public void setAdd_entity4(String add_entity4) {
		this.add_entity4 = add_entity4;
	}

	public String getAdd_entity5() {
		return add_entity5;
	}

	public void setAdd_entity5(String add_entity5) {
		this.add_entity5 = add_entity5;
	}

	public String getAdd_entity6() {
		return add_entity6;
	}

	public void setAdd_entity6(String add_entity6) {
		this.add_entity6 = add_entity6;
	}

	public String getAdd_entity7() {
		return add_entity7;
	}

	public void setAdd_entity7(String add_entity7) {
		this.add_entity7 = add_entity7;
	}

	public String getAdd_entity8() {
		return add_entity8;
	}

	public void setAdd_entity8(String add_entity8) {
		this.add_entity8 = add_entity8;
	}

	public String getAdd_entity9() {
		return add_entity9;
	}

	public void setAdd_entity9(String add_entity9) {
		this.add_entity9 = add_entity9;
	}

	public String getAdd_entity10() {
		return add_entity10;
	}

	public void setAdd_entity10(String add_entity10) {
		this.add_entity10 = add_entity10;
	}

	public String getVintage() {
		return vintage;
	}

	public void setVintage(String vintage) {
		this.vintage = vintage;
	}

	public String getOtherbank_vintage() {
		return otherbank_vintage;
	}

	public void setOtherbank_vintage(String otherbank_vintage) {
		this.otherbank_vintage = otherbank_vintage;
	}

	public String getBranch_ID() {
		return branch_ID;
	}

	public void setBranch_ID(String branch_ID) {
		this.branch_ID = branch_ID;
	}

	public String getAccount_number() {
		return account_number;
	}

	public void setAccount_number(String account_number) {
		this.account_number = account_number;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getPan() {
		return pan;
	}

	public void setPan(String pan) {
		this.pan = pan;
	}

	public String getITR_filed() {
		return ITR_filed;
	}

	public void setITR_filed(String iTR_filed) {
		ITR_filed = iTR_filed;
	}

	public String getFirst_name() {
		return first_name;
	}

	public void setFirst_name(String first_name) {
		this.first_name = first_name;
	}

	public String getMiddle_name() {
		return middle_name;
	}

	public void setMiddle_name(String middle_name) {
		this.middle_name = middle_name;
	}

	public String getLast_name() {
		return last_name;
	}

	public void setLast_name(String last_name) {
		this.last_name = last_name;
	}

	public String getMobile_Number() {
		return mobile_Number;
	}

	public void setMobile_Number(String mobile_Number) {
		this.mobile_Number = mobile_Number;
	}

	public String getEmail_ID() {
		return email_ID;
	}

	public void setEmail_ID(String email_ID) {
		this.email_ID = email_ID;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getZip_code() {
		return zip_code;
	}

	public void setZip_code(String zip_code) {
		this.zip_code = zip_code;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	public String getPermissible_account_number() {
		return permissible_account_number;
	}

	public void setPermissible_account_number(String permissible_account_number) {
		this.permissible_account_number = permissible_account_number;
	}

	public String getAccount_status() {
		return account_status;
	}

	public void setAccount_status(String account_status) {
		this.account_status = account_status;
	}

	public String getAccount_clear_balance() {
		return account_clear_balance;
	}

	public void setAccount_clear_balance(String account_clear_balance) {
		this.account_clear_balance = account_clear_balance;
	}

	public String getAccount_type() {
		return account_type;
	}

	public void setAccount_type(String account_type) {
		this.account_type = account_type;
	}

	public String getCust_ID() {
		return cust_ID;
	}

	public void setCust_ID(String cust_ID) {
		this.cust_ID = cust_ID;
	}

	public String getCust_type() {
		return cust_type;
	}

	public void setCust_type(String cust_type) {
		this.cust_type = cust_type;
	}

	public String getCustomer_program() {
		return customer_program;
	}

	public void setCustomer_program(String customer_program) {
		this.customer_program = customer_program;
	}

	public String getKYC_status() {
		return KYC_status;
	}

	public void setKYC_status(String kYC_status) {
		KYC_status = kYC_status;
	}

	public String getCmd() {
		return cmd;
	}

	public void setCmd(String cmd) {
		this.cmd = cmd;
	}

	public String getUser() {
		return user;
	}

	public void setUser(String user) {
		this.user = user;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public String getDecision() {
		return decision;
	}

	public void setDecision(String decision) {
		this.decision = decision;
	}

	public String getFlgBenefAcctType() {
		return flgBenefAcctType;
	}

	public void setFlgBenefAcctType(String flgBenefAcctType) {
		this.flgBenefAcctType = flgBenefAcctType;
	}

	public String getDebitAccountNumber() {
		return debitAccountNumber;
	}

	public void setDebitAccountNumber(String debitAccountNumber) {
		this.debitAccountNumber = debitAccountNumber;
	}

	public String getTransactionAmount() {
		return transactionAmount;
	}

	public void setTransactionAmount(String transactionAmount) {
		this.transactionAmount = transactionAmount;
	}

	public String getNarrative() {
		return narrative;
	}

	public void setNarrative(String narrative) {
		this.narrative = narrative;
	}

	public String getCreditAccountNumber() {
		return creditAccountNumber;
	}

	public void setCreditAccountNumber(String creditAccountNumber) {
		this.creditAccountNumber = creditAccountNumber;
	}

	public String getTransactionID() {
		return transactionID;
	}

	public void setTransactionID(String transactionID) {
		this.transactionID = transactionID;
	}

	public String getTranRefId() {
		return tranRefId;
	}

	public void setTranRefId(String tranRefId) {
		this.tranRefId = tranRefId;
	}

	public String getReqRefNo() {
		return reqRefNo;
	}

	public void setReqRefNo(String reqRefNo) {
		this.reqRefNo = reqRefNo;
	}

	public String getReqDateTime() {
		return reqDateTime;
	}

	public void setReqDateTime(String reqDateTime) {
		this.reqDateTime = reqDateTime;
	}

	public String getRawMsg() {
		return rawMsg;
	}

	public void setRawMsg(String rawMsg) {
		this.rawMsg = rawMsg;
	}

	public String getMsgType() {
		return msgType;
	}

	public void setMsgType(String msgType) {
		this.msgType = msgType;
	}

	public String getTxnAmntFCY() {
		return txnAmntFCY;
	}

	public void setTxnAmntFCY(String txnAmntFCY) {
		this.txnAmntFCY = txnAmntFCY;
	}

	public String getTxnCurr() {
		return txnCurr;
	}

	public void setTxnCurr(String txnCurr) {
		this.txnCurr = txnCurr;
	}

	public String getTxnAmntINRequiv() {
		return txnAmntINRequiv;
	}

	public void setTxnAmntINRequiv(String txnAmntINRequiv) {
		this.txnAmntINRequiv = txnAmntINRequiv;
	}

	public String getTxnDate() {
		return txnDate;
	}

	public void setTxnDate(String txnDate) {
		this.txnDate = txnDate;
	}

	public String getSenderName() {
		return senderName;
	}

	public void setSenderName(String senderName) {
		this.senderName = senderName;
	}

	public String getSenderCountryName() {
		return senderCountryName;
	}

	public void setSenderCountryName(String senderCountryName) {
		this.senderCountryName = senderCountryName;
	}

	public String getSenderCountryCode() {
		return senderCountryCode;
	}

	public void setSenderCountryCode(String senderCountryCode) {
		this.senderCountryCode = senderCountryCode;
	}

	public String getSenderCountryAddress() {
		return senderCountryAddress;
	}

	public void setSenderCountryAddress(String senderCountryAddress) {
		this.senderCountryAddress = senderCountryAddress;
	}

	public String getSenderCountryCity() {
		return senderCountryCity;
	}

	public void setSenderCountryCity(String senderCountryCity) {
		this.senderCountryCity = senderCountryCity;
	}

	public String getReceiverName() {
		return receiverName;
	}

	public void setReceiverName(String receiverName) {
		this.receiverName = receiverName;
	}

	public String getReceivingCountryName() {
		return receivingCountryName;
	}

	public void setReceivingCountryName(String receivingCountryName) {
		this.receivingCountryName = receivingCountryName;
	}

	public String getReceivingCountryCode() {
		return receivingCountryCode;
	}

	public void setReceivingCountryCode(String receivingCountryCode) {
		this.receivingCountryCode = receivingCountryCode;
	}

	public String getReceivingCountryAddress() {
		return receivingCountryAddress;
	}

	public void setReceivingCountryAddress(String receivingCountryAddress) {
		this.receivingCountryAddress = receivingCountryAddress;
	}

	public String getReceivingCountryCity() {
		return receivingCountryCity;
	}

	public void setReceivingCountryCity(String receivingCountryCity) {
		this.receivingCountryCity = receivingCountryCity;
	}

	public String getSenderBankBIC() {
		return senderBankBIC;
	}

	public void setSenderBankBIC(String senderBankBIC) {
		this.senderBankBIC = senderBankBIC;
	}

	public String getSenderBankName() {
		return senderBankName;
	}

	public void setSenderBankName(String senderBankName) {
		this.senderBankName = senderBankName;
	}

	public String getSenderBankAddress() {
		return senderBankAddress;
	}

	public void setSenderBankAddress(String senderBankAddress) {
		this.senderBankAddress = senderBankAddress;
	}

	public String getSenderBankCountry() {
		return senderBankCountry;
	}

	public void setSenderBankCountry(String senderBankCountry) {
		this.senderBankCountry = senderBankCountry;
	}

	public String getSenderBankCountryCode() {
		return senderBankCountryCode;
	}

	public void setSenderBankCountryCode(String senderBankCountryCode) {
		this.senderBankCountryCode = senderBankCountryCode;
	}

	public String getBeneBankBIC() {
		return beneBankBIC;
	}

	public void setBeneBankBIC(String beneBankBIC) {
		this.beneBankBIC = beneBankBIC;
	}

	public String getBeneBankName() {
		return beneBankName;
	}

	public void setBeneBankName(String beneBankName) {
		this.beneBankName = beneBankName;
	}

	public String getBeneBankAddress() {
		return beneBankAddress;
	}

	public void setBeneBankAddress(String beneBankAddress) {
		this.beneBankAddress = beneBankAddress;
	}

	public String getBeneBankCountry() {
		return beneBankCountry;
	}

	public void setBeneBankCountry(String beneBankCountry) {
		this.beneBankCountry = beneBankCountry;
	}

	public String getBeneBankCountryCode() {
		return beneBankCountryCode;
	}

	public void setBeneBankCountryCode(String beneBankCountryCode) {
		this.beneBankCountryCode = beneBankCountryCode;
	}

	public String getSenderCorrBankInvolved() {
		return senderCorrBankInvolved;
	}

	public void setSenderCorrBankInvolved(String senderCorrBankInvolved) {
		this.senderCorrBankInvolved = senderCorrBankInvolved;
	}

	public String getReceiverCorrBankInvolved() {
		return receiverCorrBankInvolved;
	}

	public void setReceiverCorrBankInvolved(String receiverCorrBankInvolved) {
		this.receiverCorrBankInvolved = receiverCorrBankInvolved;
	}

	public String getSenderCorrBankBIC() {
		return senderCorrBankBIC;
	}

	public void setSenderCorrBankBIC(String senderCorrBankBIC) {
		this.senderCorrBankBIC = senderCorrBankBIC;
	}

	public String getSenderCorrBankName() {
		return senderCorrBankName;
	}

	public void setSenderCorrBankName(String senderCorrBankName) {
		this.senderCorrBankName = senderCorrBankName;
	}

	public String getSenderCorrBankAddress() {
		return senderCorrBankAddress;
	}

	public void setSenderCorrBankAddress(String senderCorrBankAddress) {
		this.senderCorrBankAddress = senderCorrBankAddress;
	}

	public String getSenderCorrBankCountry() {
		return senderCorrBankCountry;
	}

	public void setSenderCorrBankCountry(String senderCorrBankCountry) {
		this.senderCorrBankCountry = senderCorrBankCountry;
	}

	public String getSenderCorrBankCountryCode() {
		return senderCorrBankCountryCode;
	}

	public void setSenderCorrBankCountryCode(String senderCorrBankCountryCode) {
		this.senderCorrBankCountryCode = senderCorrBankCountryCode;
	}

	public String getReceiverCorrBankBIC() {
		return receiverCorrBankBIC;
	}

	public void setReceiverCorrBankBIC(String receiverCorrBankBIC) {
		this.receiverCorrBankBIC = receiverCorrBankBIC;
	}

	public String getReceiverCorrBankName() {
		return receiverCorrBankName;
	}

	public void setReceiverCorrBankName(String receiverCorrBankName) {
		this.receiverCorrBankName = receiverCorrBankName;
	}

	public String getReceiverCorrBankAddress() {
		return receiverCorrBankAddress;
	}

	public void setReceiverCorrBankAddress(String receiverCorrBankAddress) {
		this.receiverCorrBankAddress = receiverCorrBankAddress;
	}

	public String getReceiverCorrBankCountry() {
		return receiverCorrBankCountry;
	}

	public void setReceiverCorrBankCountry(String receiverCorrBankCountry) {
		this.receiverCorrBankCountry = receiverCorrBankCountry;
	}

	public String getReceiverCorrBankCountryCode() {
		return receiverCorrBankCountryCode;
	}

	public void setReceiverCorrBankCountryCode(String receiverCorrBankCountryCode) {
		this.receiverCorrBankCountryCode = receiverCorrBankCountryCode;
	}

	public String getRemittance_Info() {
		return remittance_Info;
	}

	public void setRemittance_Info(String remittance_Info) {
		this.remittance_Info = remittance_Info;
	}

	public String getSender_To_Reciever_Info() {
		return sender_To_Reciever_Info;
	}

	public void setSender_To_Reciever_Info(String sender_To_Reciever_Info) {
		this.sender_To_Reciever_Info = sender_To_Reciever_Info;
	}

	public String getSender_acct_num() {
		return sender_acct_num;
	}

	public void setSender_acct_num(String sender_acct_num) {
		this.sender_acct_num = sender_acct_num;
	}

	public String getReceiver_acct_num() {
		return receiver_acct_num;
	}

	public void setReceiver_acct_num(String receiver_acct_num) {
		this.receiver_acct_num = receiver_acct_num;
	}

	public String getAdditional_field1() {
		return additional_field1;
	}

	public void setAdditional_field1(String additional_field1) {
		this.additional_field1 = additional_field1;
	}

	public String getAdditional_field2() {
		return additional_field2;
	}

	public void setAdditional_field2(String additional_field2) {
		this.additional_field2 = additional_field2;
	}

	public String getAdditional_field3() {
		return additional_field3;
	}

	public void setAdditional_field3(String additional_field3) {
		this.additional_field3 = additional_field3;
	}

	public String getAdditional_field4() {
		return additional_field4;
	}

	public void setAdditional_field4(String additional_field4) {
		this.additional_field4 = additional_field4;
	}

	public String getAdditional_field5() {
		return additional_field5;
	}

	public void setAdditional_field5(String additional_field5) {
		this.additional_field5 = additional_field5;
	}

	public String getAdditional_field6() {
		return additional_field6;
	}

	public void setAdditional_field6(String additional_field6) {
		this.additional_field6 = additional_field6;
	}

	public String getAdditional_field7() {
		return additional_field7;
	}

	public void setAdditional_field7(String additional_field7) {
		this.additional_field7 = additional_field7;
	}

	public String getAdditional_field8() {
		return additional_field8;
	}

	public void setAdditional_field8(String additional_field8) {
		this.additional_field8 = additional_field8;
	}

	public String getAdditional_field9() {
		return additional_field9;
	}

	public void setAdditional_field9(String additional_field9) {
		this.additional_field9 = additional_field9;
	}

	public String getAdditional_field10() {
		return additional_field10;
	}

	public void setAdditional_field10(String additional_field10) {
		this.additional_field10 = additional_field10;
	}

	public String getApiCallFrom() {
		return apiCallFrom;
	}

	public void setApiCallFrom(String apiCallFrom) {
		this.apiCallFrom = apiCallFrom;
	}

	public String getSendAmount() {
		return sendAmount;
	}

	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}

	public String getSendCurrency() {
		return sendCurrency;
	}

	public void setSendCurrency(String sendCurrency) {
		this.sendCurrency = sendCurrency;
	}

	public String getPanNo() {
		return panNo;
	}

	public void setPanNo(String panNo) {
		this.panNo = panNo;
	}

	public String getCustomerId() {
		return customerId;
	}
	
	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}
	
	public String getExternalReferenceId() {
		return externalReferenceId;
	}
	
	public void setExternalReferenceId(String externalReferenceId) {
		this.externalReferenceId = externalReferenceId;
	}
	
	public String getDealId() {
		return dealId;
	}
	
	public void setDealId(String dealId) {
		this.dealId = dealId;
	}
	
	public String getAccessToken() {
		return accessToken;
	}
	
	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	
	public String getReqBranchId() {
		return reqBranchId;
	}
	
	public void setReqBranchId(String reqBranchId) {
		this.reqBranchId = reqBranchId;
	}
	
	public String getMobileNo() {
		return mobileNo;
	}
	
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	
	public String getRelatedRefNo() {
		return relatedRefNo;
	}
	
	public void setRelatedRefNo(String relatedRefNo) {
		this.relatedRefNo = relatedRefNo;
	}
	
	public String getSourceCode() {
		return sourceCode;
	}
	
	public void setSourceCode(String sourceCode) {
		this.sourceCode = sourceCode;
	}
	
	public String getHostCode() {
		return hostCode;
	}
	
	public void setHostCode(String hostCode) {
		this.hostCode = hostCode;
	}
	
	public String getTxnBranch() {
		return txnBranch;
	}
	
	public void setTxnBranch(String txnBranch) {
		this.txnBranch = txnBranch;
	}
	
	public String getSourceRefNo() {
		return sourceRefNo;
	}
	public void setSourceRefNo(String sourceRefNo) {
		this.sourceRefNo = sourceRefNo;
	}
	
	public String getTxnRefNo() {
		return txnRefNo;
	}
	
	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}
	
	public String getPaymentTxnType() {
		return paymentTxnType;
	}
	
	public void setPaymentTxnType(String paymentTxnType) {
		this.paymentTxnType = paymentTxnType;
	}
	
	public String getNetworkCode() {
		return networkCode;
	}
	
	public void setNetworkCode(String networkCode) {
		this.networkCode = networkCode;
	}
	
	public String getOtp() {
		return otp;
	}
	
	public void setOtp(String otp) {
		this.otp = otp;
	}
	
	public String getAccountNumber() {
		return accountNumber;
	}
	
	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}
	
	public String getHoldAmount() {
		return holdAmount;
	}
	
	public void setHoldAmount(String holdAmount) {
		this.holdAmount = holdAmount;
	}
	
	public String getHoldDesc() {
		return holdDesc;
	}
	
	public void setHoldDesc(String holdDesc) {
		this.holdDesc = holdDesc;
	}
	
	public String getEndDate() {
		return endDate;
	}
	
	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}
	
	public String getEarmarkType() {
		return earmarkType;
	}
	
	public void setEarmarkType(String earmarkType) {
		this.earmarkType = earmarkType;
	}
	
	public String getAccountId() {
		return accountId;
	}
	
	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}
	
	public String getSendCurrCode() {
		return sendCurrCode;
	}
	
	public void setSendCurrCode(String sendCurrCode) {
		this.sendCurrCode = sendCurrCode;
	}
	
	public String getRecvCurrCode() {
		return recvCurrCode;
	}
	public void setRecvCurrCode(String recvCurrCode) {
		this.recvCurrCode = recvCurrCode;
	}
	
	public String getExRateCurrency() {
		return exRateCurrency;
	}
	
	public void setExRateCurrency(String exRateCurrency) {
		this.exRateCurrency = exRateCurrency;
	}
	
	public String getClientGenRefNo() {
		return clientGenRefNo;
	}
	
	public void setClientGenRefNo(String clientGenRefNo) {
		this.clientGenRefNo = clientGenRefNo;
	}
	
	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getHoldNumber() {
		return holdNumber;
	}
	
	public void setHoldNumber(String holdNumber) {
		this.holdNumber = holdNumber;
	}
	
	public String getOldHoldAmount() {
		return oldHoldAmount;
	}
	
	public void setOldHoldAmount(String oldHoldAmount) {
		this.oldHoldAmount = oldHoldAmount;
	}
	
	public String getNewHoldAmount() {
		return newHoldAmount;
	}
	
	public void setNewHoldAmount(String newHoldAmount) {
		this.newHoldAmount = newHoldAmount;
	}
	
	public String getOldEndDate() {
		return oldEndDate;
	}
	
	public void setOldEndDate(String oldEndDate) {
		this.oldEndDate = oldEndDate;
	}
	
	public String getNewEndDate() {
		return newEndDate;
	}
	
	public void setNewEndDate(String newEndDate) {
		this.newEndDate = newEndDate;
	}
	
	public String getOriginalTransactionID() {
		return originalTransactionID;
	}
	
	public void setOriginalTransactionID(String originalTransactionID) {
		this.originalTransactionID = originalTransactionID;
	}
	
	public String getEventType() {
		return eventType;
	}
	
	public void setEventType(String eventType) {
		this.eventType = eventType;
	}
	
	public String getCreationTimestamp() {
		return creationTimestamp;
	}
	
	public void setCreationTimestamp(String creationTimestamp) {
		this.creationTimestamp = creationTimestamp;
	}
	
	public String getProductType() {
		return productType;
	}
	
	public void setProductType(String productType) {
		this.productType = productType;
	}
	
	public String getProductName() {
		return productName;
	}
	
	public void setProductName(String productName) {
		this.productName = productName;
	}
	
	public String getUtilisationDate() {
		return utilisationDate;
	}
	
	public void setUtilisationDate(String utilisationDate) {
		this.utilisationDate = utilisationDate;
	}
	
	public String getUtilisationAmt() {
		return utilisationAmt;
	}
	
	public void setUtilisationAmt(String utilisationAmt) {
		this.utilisationAmt = utilisationAmt;
	}
	
	public String getUtilisationCcy() {
		return utilisationCcy;
	}
	
	public void setUtilisationCcy(String utilisationCcy) {
		this.utilisationCcy = utilisationCcy;
	}
	
	public String getCancellationDate() {
		return cancellationDate;
	}
	
	public void setCancellationDate(String cancellationDate) {
		this.cancellationDate = cancellationDate;
	}
	
	public String getCancellationAmt() {
		return cancellationAmt;
	}
	
	public void setCancellationAmt(String cancellationAmt) {
		this.cancellationAmt = cancellationAmt;
	}
	
	public String getCancellationCcy() {
		return cancellationCcy;
	}
	
	public void setCancellationCcy(String cancellationCcy) {
		this.cancellationCcy = cancellationCcy;
	}
	
	public String getCancellationNearRate() {
		return cancellationNearRate;
	}
	
	public void setCancellationNearRate(String cancellationNearRate) {
		this.cancellationNearRate = cancellationNearRate;
	}
	
	public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}
	
	public String getPartyId() {
		return partyId;
	}
	
	public void setPartyId(String partyId) {
		this.partyId = partyId;
	}
	
	public String getPartyName() {
		return partyName;
	}
	
	public void setPartyName(String partyName) {
		this.partyName = partyName;
	}
	
	public String getAmount() {
		return amount;
	}
	
	public void setAmount(String amount) {
		this.amount = amount;
	}
	
	public String getCurrency() {
		return currency;
	}
	
	public void setCurrency(String currency) {
		this.currency = currency;
	}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}
	
	public String getTradeExternalReference() {
		return tradeExternalReference;
	}
	
	public void setTradeExternalReference(String tradeExternalReference) {
		this.tradeExternalReference = tradeExternalReference;
	}
	
	public String getTradeDate() {
		return tradeDate;
	}
	
	public void setTradeDate(String tradeDate) {
		this.tradeDate = tradeDate;
	}
	
	public String getTradeTime() {
		return tradeTime;
	}
	
	public void setTradeTime(String tradeTime) {
		this.tradeTime = tradeTime;
	}
	
	public String getTrader() {
		return trader;
	}
	
	public void setTrader(String trader) {
		this.trader = trader;
	}
	
	public String getSystemDate() {
		return systemDate;
	}
	
	public void setSystemDate(String systemDate) {
		this.systemDate = systemDate;
	}
	
	public String getCaptureDate() {
		return captureDate;
	}
	
	public void setCaptureDate(String captureDate) {
		this.captureDate = captureDate;
	}
	
	public String getSourceSystem() {
		return sourceSystem;
	}
	
	public void setSourceSystem(String sourceSystem) {
		this.sourceSystem = sourceSystem;
	}
	
	public String getTradeStatus() {
		return tradeStatus;
	}
	
	public void setTradeStatus(String tradeStatus) {
		this.tradeStatus = tradeStatus;
	}
	
	public String getComment1() {
		return comment1;
	}
	
	public void setComment1(String comment1) {
		this.comment1 = comment1;
	}
	
	public String getComment2() {
		return comment2;
	}
	
	public void setComment2(String comment2) {
		this.comment2 = comment2;
	}
	
	public String getComment3() {
		return comment3;
	}
	
	public void setComment3(String comment3) {
		this.comment3 = comment3;
	}
	
	public String getDeliverable() {
		return deliverable;
	}
	
	public void setDeliverable(String deliverable) {
		this.deliverable = deliverable;
	}
	
	public String getFixingDate() {
		return fixingDate;
	}
	
	public void setFixingDate(String fixingDate) {
		this.fixingDate = fixingDate;
	}
	
	public String getSettlementDate() {
		return settlementDate;
	}
	
	public void setSettlementDate(String settlementDate) {
		this.settlementDate = settlementDate;
	}
	
	public String getSettlementCurrency() {
		return settlementCurrency;
	}
	
	public void setSettlementCurrency(String settlementCurrency) {
		this.settlementCurrency = settlementCurrency;
	}
	
	public String getFixingSource() {
		return fixingSource;
	}
	
	public void setFixingSource(String fixingSource) {
		this.fixingSource = fixingSource;
	}
	
	public String getCutoff() {
		return cutoff;
	}
	
	public void setCutoff(String cutoff) {
		this.cutoff = cutoff;
	}
	
	public String getBuySellType() {
		return buySellType;
	}
	
	public void setBuySellType(String buySellType) {
		this.buySellType = buySellType;
	}
	
	public String getDealtCurrency() {
		return dealtCurrency;
	}
	
	public void setDealtCurrency(String dealtCurrency) {
		this.dealtCurrency = dealtCurrency;
	}
	
	public String getValueDate() {
		return valueDate;
	}
	
	public void setValueDate(String valueDate) {
		this.valueDate = valueDate;
	}
	
	public String getSpotDate() {
		return spotDate;
	}
	
	public void setSpotDate(String spotDate) {
		this.spotDate = spotDate;
	}
	
	public String getSettlementMethod() {
		return settlementMethod;
	}
	
	public void setSettlementMethod(String settlementMethod) {
		this.settlementMethod = settlementMethod;
	}
	
	public String getCurrency1() {
		return currency1;
	}
	
	public void setCurrency1(String currency1) {
		this.currency1 = currency1;
	}
	
	public String getCurrency2() {
		return currency2;
	}
	
	public void setCurrency2(String currency2) {
		this.currency2 = currency2;
	}
	
	public String getQuoteBasis() {
		return quoteBasis;
	}
	
	public void setQuoteBasis(String quoteBasis) {
		this.quoteBasis = quoteBasis;
	}
	
	public String getQuotation() {
		return quotation;
	}
	
	public void setQuotation(String quotation) {
		this.quotation = quotation;
	}
	
	public String getRate() {
		return rate;
	}
	
	public void setRate(String rate) {
		this.rate = rate;
	}
	
	public String getSpotRate() {
		return spotRate;
	}
	
	public void setSpotRate(String spotRate) {
		this.spotRate = spotRate;
	}
	
	public String getFwdPoints() {
		return fwdPoints;
	}
	
	public void setFwdPoints(String fwdPoints) {
		this.fwdPoints = fwdPoints;
	}
	
	public String getAgreedMargin() {
		return agreedMargin;
	}
	
	public void setAgreedMargin(String agreedMargin) {
		this.agreedMargin = agreedMargin;
	}
	
	public String getIbPlusMargin() {
		return ibPlusMargin;
	}
	
	public void setIbPlusMargin(String ibPlusMargin) {
		this.ibPlusMargin = ibPlusMargin;
	}

	@Override
	public String toString() {
		return "EquitasIntegrationRequestDTO [customerId=" + customerId + ", externalReferenceId=" + externalReferenceId
				+ ", dealId=" + dealId + ", accessToken=" + accessToken + ", reqBranchId=" + reqBranchId + ", mobileNo="
				+ mobileNo + ", relatedRefNo=" + relatedRefNo + ", sourceCode=" + sourceCode + ", hostCode=" + hostCode
				+ ", txnBranch=" + txnBranch + ", sourceRefNo=" + sourceRefNo + ", txnRefNo=" + txnRefNo
				+ ", paymentTxnType=" + paymentTxnType + ", networkCode=" + networkCode + ", otp=" + otp
				+ ", accountNumber=" + accountNumber + ", holdAmount=" + holdAmount + ", holdDesc=" + holdDesc
				+ ", endDate=" + endDate + ", earmarkType=" + earmarkType + ", accountId=" + accountId
				+ ", sendCurrCode=" + sendCurrCode + ", recvCurrCode=" + recvCurrCode + ", exRateCurrency="
				+ exRateCurrency + ", clientGenRefNo=" + clientGenRefNo + ", rgtn=" + rgtn + ", holdNumber="
				+ holdNumber + ", oldHoldAmount=" + oldHoldAmount + ", newHoldAmount=" + newHoldAmount + ", oldEndDate="
				+ oldEndDate + ", newEndDate=" + newEndDate + ", originalTransactionID=" + originalTransactionID
				+ ", eventType=" + eventType + ", creationTimestamp=" + creationTimestamp + ", productType="
				+ productType + ", productName=" + productName + ", utilisationDate=" + utilisationDate
				+ ", utilisationAmt=" + utilisationAmt + ", utilisationCcy=" + utilisationCcy + ", cancellationDate="
				+ cancellationDate + ", cancellationAmt=" + cancellationAmt + ", cancellationCcy=" + cancellationCcy
				+ ", cancellationNearRate=" + cancellationNearRate + ", id=" + id + ", partyId=" + partyId
				+ ", partyName=" + partyName + ", amount=" + amount + ", currency=" + currency + ", name=" + name
				+ ", tradeExternalReference=" + tradeExternalReference + ", tradeDate=" + tradeDate + ", tradeTime="
				+ tradeTime + ", trader=" + trader + ", systemDate=" + systemDate + ", captureDate=" + captureDate
				+ ", sourceSystem=" + sourceSystem + ", tradeStatus=" + tradeStatus + ", comment1=" + comment1
				+ ", comment2=" + comment2 + ", comment3=" + comment3 + ", deliverable=" + deliverable + ", fixingDate="
				+ fixingDate + ", settlementDate=" + settlementDate + ", settlementCurrency=" + settlementCurrency
				+ ", fixingSource=" + fixingSource + ", cutoff=" + cutoff + ", buySellType=" + buySellType
				+ ", dealtCurrency=" + dealtCurrency + ", valueDate=" + valueDate + ", spotDate=" + spotDate
				+ ", settlementMethod=" + settlementMethod + ", currency1=" + currency1 + ", currency2=" + currency2
				+ ", quoteBasis=" + quoteBasis + ", quotation=" + quotation + ", rate=" + rate + ", spotRate="
				+ spotRate + ", fwdPoints=" + fwdPoints + ", agreedMargin=" + agreedMargin + ", ibPlusMargin="
				+ ibPlusMargin + ", panNo=" + panNo + ", sendAmount=" + sendAmount + ", sendCurrency=" + sendCurrency
				+ ", apiCallFrom=" + apiCallFrom + ", tranRefId=" + tranRefId + ", reqRefNo=" + reqRefNo
				+ ", reqDateTime=" + reqDateTime + ", rawMsg=" + rawMsg + ", msgType=" + msgType + ", txnAmntFCY="
				+ txnAmntFCY + ", txnCurr=" + txnCurr + ", txnAmntINRequiv=" + txnAmntINRequiv + ", txnDate=" + txnDate
				+ ", senderName=" + senderName + ", senderCountryName=" + senderCountryName + ", senderCountryCode="
				+ senderCountryCode + ", senderCountryAddress=" + senderCountryAddress + ", senderCountryCity="
				+ senderCountryCity + ", receiverName=" + receiverName + ", receivingCountryName="
				+ receivingCountryName + ", receivingCountryCode=" + receivingCountryCode + ", receivingCountryAddress="
				+ receivingCountryAddress + ", receivingCountryCity=" + receivingCountryCity + ", senderBankBIC="
				+ senderBankBIC + ", senderBankName=" + senderBankName + ", senderBankAddress=" + senderBankAddress
				+ ", senderBankCountry=" + senderBankCountry + ", senderBankCountryCode=" + senderBankCountryCode
				+ ", beneBankBIC=" + beneBankBIC + ", beneBankName=" + beneBankName + ", beneBankAddress="
				+ beneBankAddress + ", beneBankCountry=" + beneBankCountry + ", beneBankCountryCode="
				+ beneBankCountryCode + ", senderCorrBankInvolved=" + senderCorrBankInvolved
				+ ", receiverCorrBankInvolved=" + receiverCorrBankInvolved + ", senderCorrBankBIC=" + senderCorrBankBIC
				+ ", senderCorrBankName=" + senderCorrBankName + ", senderCorrBankAddress=" + senderCorrBankAddress
				+ ", senderCorrBankCountry=" + senderCorrBankCountry + ", senderCorrBankCountryCode="
				+ senderCorrBankCountryCode + ", receiverCorrBankBIC=" + receiverCorrBankBIC + ", receiverCorrBankName="
				+ receiverCorrBankName + ", receiverCorrBankAddress=" + receiverCorrBankAddress
				+ ", receiverCorrBankCountry=" + receiverCorrBankCountry + ", receiverCorrBankCountryCode="
				+ receiverCorrBankCountryCode + ", remittance_Info=" + remittance_Info + ", sender_To_Reciever_Info="
				+ sender_To_Reciever_Info + ", sender_acct_num=" + sender_acct_num + ", receiver_acct_num="
				+ receiver_acct_num + ", additional_field1=" + additional_field1 + ", additional_field2="
				+ additional_field2 + ", additional_field3=" + additional_field3 + ", additional_field4="
				+ additional_field4 + ", additional_field5=" + additional_field5 + ", additional_field6="
				+ additional_field6 + ", additional_field7=" + additional_field7 + ", additional_field8="
				+ additional_field8 + ", additional_field9=" + additional_field9 + ", additional_field10="
				+ additional_field10 + ", flgBenefAcctType=" + flgBenefAcctType + ", debitAccountNumber="
				+ debitAccountNumber + ", transactionAmount=" + transactionAmount + ", narrative=" + narrative
				+ ", creditAccountNumber=" + creditAccountNumber + ", transactionID=" + transactionID + ", comment="
				+ comment + ", decision=" + decision + ", cmd=" + cmd + ", user=" + user + ", eventSubType="
				+ eventSubType + ", eventName=" + eventName + ", host_id=" + host_id + ", sys_time=" + sys_time
				+ ", source_system=" + source_system + ", event_id=" + event_id + ", is_Post_transaction="
				+ is_Post_transaction + ", channel=" + channel + ", reg_type=" + reg_type + ", source=" + source
				+ ", succ_fail_Flg=" + succ_fail_Flg + ", error_Desc=" + error_Desc + ", event_date=" + event_date
				+ ", device_Id=" + device_Id + ", country_Code=" + country_Code + ", error_code=" + error_code
				+ ", rcre_time=" + rcre_time + ", longitude=" + longitude + ", latitude=" + latitude + ", postal_code="
				+ postal_code + ", DOB_mismatch=" + DOB_mismatch + ", CIN_mismatch=" + CIN_mismatch
				+ ", otp_sent_mobile_number=" + otp_sent_mobile_number + ", otp_sent_email_address="
				+ otp_sent_email_address + ", otp_delivery_status=" + otp_delivery_status + ", otp_validation_status="
				+ otp_validation_status + ", password_set=" + password_set + ", password_mismatch=" + password_mismatch
				+ ", authentication_method=" + authentication_method + ", change_any_of_filed=" + change_any_of_filed
				+ ", net_add_place=" + net_add_place + ", ip_City=" + ip_City + ", ip_State=" + ip_State
				+ ", ip_Country=" + ip_Country + ", add_entity1=" + add_entity1 + ", add_entity2=" + add_entity2
				+ ", add_entity3=" + add_entity3 + ", add_entity4=" + add_entity4 + ", add_entity5=" + add_entity5
				+ ", add_entity6=" + add_entity6 + ", add_entity7=" + add_entity7 + ", add_entity8=" + add_entity8
				+ ", add_entity9=" + add_entity9 + ", add_entity10=" + add_entity10 + ", vintage=" + vintage
				+ ", otherbank_vintage=" + otherbank_vintage + ", branch_ID=" + branch_ID + ", account_number="
				+ account_number + ", country=" + country + ", pan=" + pan + ", ITR_filed=" + ITR_filed
				+ ", first_name=" + first_name + ", middle_name=" + middle_name + ", last_name=" + last_name
				+ ", mobile_Number=" + mobile_Number + ", email_ID=" + email_ID + ", gender=" + gender + ", address="
				+ address + ", city=" + city + ", state=" + state + ", zip_code=" + zip_code + ", nationality="
				+ nationality + ", permissible_account_number=" + permissible_account_number + ", account_status="
				+ account_status + ", account_clear_balance=" + account_clear_balance + ", account_type=" + account_type
				+ ", cust_ID=" + cust_ID + ", cust_type=" + cust_type + ", customer_program=" + customer_program
				+ ", KYC_status=" + KYC_status + ", otp_authentication=" + otp_authentication + ", beneficiary="
				+ beneficiary + ", receiver_country=" + receiver_country + ", country_currency=" + country_currency
				+ ", delivery_option=" + delivery_option + ", swift_code=" + swift_code + ", bank_name=" + bank_name
				+ ", bank_branch=" + bank_branch + ", bank_address=" + bank_address + ", routing_number="
				+ routing_number + ", receiver_account_number=" + receiver_account_number + ", nick_name=" + nick_name
				+ ", address_1=" + address_1 + ", address_2=" + address_2 + ", relationship=" + relationship
				+ ", zippcode=" + zippcode + ", isd_code=" + isd_code + ", intermediary_bank_swift_code="
				+ intermediary_bank_swift_code + ", intermediary_bank_name=" + intermediary_bank_name
				+ ", intermediary_bank_address=" + intermediary_bank_address + ", intermediary_bank_country_name="
				+ intermediary_bank_country_name + ", intermediary_account_no=" + intermediary_account_no
				+ ", exchange_rate=" + exchange_rate + ", user_type=" + user_type + ", cust_name=" + cust_name
				+ ", tran_date=" + tran_date + ", payee_accounttype=" + payee_accounttype + ", user_id=" + user_id
				+ ", last_login_ts=" + last_login_ts + ", mac_id=" + mac_id + ", account_id=" + account_id
				+ ", last_login_ip=" + last_login_ip + ", app_id=" + app_id + ", cust_id=" + cust_id + ", cin_error="
				+ cin_error + ", password_reset=" + password_reset + ", reset_authentication_method="
				+ reset_authentication_method + ", change_any_field=" + change_any_field
				+ ", transaction_reference_number=" + transaction_reference_number + ", purpose_of_transfer="
				+ purpose_of_transfer + ", total_fee=" + total_fee + ", conversion_rate=" + conversion_rate
				+ ", conversion_rate_applied=" + conversion_rate_applied + ", send_mode_code=" + send_mode_code
				+ ", program_code=" + program_code + ", booking_conversion_rate=" + booking_conversion_rate
				+ ", booking_rate_applied=" + booking_rate_applied + ", source_of_fund=" + source_of_fund
				+ ", swift_charge_type=" + swift_charge_type + ", document_details=" + document_details
				+ ", promo_details=" + promo_details + ", receiver_nick_name=" + receiver_nick_name
				+ ", receiver_first_name=" + receiver_first_name + ", receiver_middle_name=" + receiver_middle_name
				+ ", receiver_last_name=" + receiver_last_name + ", receiver_bank_name=" + receiver_bank_name
				+ ", receiver_bank_account_number=" + receiver_bank_account_number + ", receiver_bank_address="
				+ receiver_bank_address + ", receiving_amount=" + receiving_amount + ", receiver_currency="
				+ receiver_currency + ", receiver_address1=" + receiver_address1 + ", receiver_address2="
				+ receiver_address2 + ", receiver_city=" + receiver_city + ", receiver_state=" + receiver_state
				+ ", receiver_zip_code=" + receiver_zip_code + ", receiver_bank_branch=" + receiver_bank_branch
				+ ", sender_name=" + sender_name + ", sender_bank=" + sender_bank + ", sender_currency="
				+ sender_currency + ", sender_bank_name=" + sender_bank_name + ", sender_bank_account_number="
				+ sender_bank_account_number + ", sender_bank_address=" + sender_bank_address + ", sender_amount="
				+ sender_amount + ", sender_address1=" + sender_address1 + ", sender_address2=" + sender_address2
				+ ", sender_city=" + sender_city + ", sender_state=" + sender_state + ", sender_country="
				+ sender_country + ", sender_zip_code=" + sender_zip_code + ", sender_bank_branch=" + sender_bank_branch
				+ ", lrs_limit_exceed=" + lrs_limit_exceed + ", intermediary_bank_city=" + intermediary_bank_city
				+ ", intermediary_bank_state=" + intermediary_bank_state + ", intermediary_bank_country="
				+ intermediary_bank_country + ", intermediary_bank_zip_code=" + intermediary_bank_zip_code
				+ ", transfer_fee=" + transfer_fee + ", estimate_delivery_date=" + estimate_delivery_date
				+ ", transaction_initiation_date=" + transaction_initiation_date + ", country_providing_the_service="
				+ country_providing_the_service + ", lien_mark=" + lien_mark + ", maker=" + maker + ", checker="
				+ checker + ", deal_id=" + deal_id + ", aml=" + aml + ", transactional_limit_flag_exceed_flag="
				+ transactional_limit_flag_exceed_flag + ", cust_mobile_no=" + cust_mobile_no + ", avl_bal=" + avl_bal
				+ ", part_tran_type=" + part_tran_type + ", daily_limit=" + daily_limit + ", txn_type=" + txn_type
				+ ", acct_open_date=" + acct_open_date + ", payee_reg_flag=" + payee_reg_flag + ", distance=" + distance
				+ ", txnAmount=" + txnAmount + ", tcnCcy=" + tcnCcy + ", custDeclaredAmtINR=" + custDeclaredAmtINR
				+ ", codPurpose=" + codPurpose + ", mccCode=" + mccCode + ", refCustItNum=" + refCustItNum
				+ ", txnAmountINR=" + txnAmountINR + ", Account_No=" + Account_No + ", senderAccountId="
				+ senderAccountId + ", otpType=" + otpType + ", txnID=" + txnID + ", otpId=" + otpId + "]";
	}

	
}
