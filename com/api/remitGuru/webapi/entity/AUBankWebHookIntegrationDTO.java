package com.api.remitGuru.webapi.entity;

import java.util.List;
import java.util.Map;

public class AUBankWebHookIntegrationDTO extends RemitAPIRequestDTO {

    private String accountId;
    private List<String> contains;
    private String entity;
    private String event;
    private Payload payload;

    // Getters and Setters

    public static class Payload {
        private Order order;
        public Order getOrder() {
			return order;
		}
		public void setOrder(Order order) {
			this.order = order;
		}
		public Payment getPayment() {
			return payment;
		}
		public void setPayment(Payment payment) {
			this.payment = payment;
		}
		public PaymentLink getPaymentLink() {
			return paymentLink;
		}
		public void setPaymentLink(PaymentLink paymentLink) {
			this.paymentLink = paymentLink;
		}
		private Payment payment;
        private PaymentLink paymentLink;

        // Getters and Setters
    }

    public static class Order {
        private OrderEntity entity;

		public OrderEntity getEntity() {
			return entity;
		}

		public void setEntity(OrderEntity entity) {
			this.entity = entity;
		}

        // Getters and Setters
    }

    public static class OrderEntity {
        public String getId() {
			return id;
		}
		public void setId(String id) {
			this.id = id;
		}
		public String getMerchantId() {
			return merchantId;
		}
		public void setMerchantId(String merchantId) {
			this.merchantId = merchantId;
		}
		public String getProductId() {
			return productId;
		}
		public void setProductId(String productId) {
			this.productId = productId;
		}
		public String getProductType() {
			return productType;
		}
		public void setProductType(String productType) {
			this.productType = productType;
		}
		public String getPublicKey() {
			return publicKey;
		}
		public void setPublicKey(String publicKey) {
			this.publicKey = publicKey;
		}
		public String getReceipt() {
			return receipt;
		}
		public void setReceipt(String receipt) {
			this.receipt = receipt;
		}
		public String getStatus() {
			return status;
		}
		public void setStatus(String status) {
			this.status = status;
		}
		public String getCurrency() {
			return currency;
		}
		public void setCurrency(String currency) {
			this.currency = currency;
		}
		public Integer getAmount() {
			return amount;
		}
		public void setAmount(Integer amount) {
			this.amount = amount;
		}
		public Integer getAmountDue() {
			return amountDue;
		}
		public void setAmountDue(Integer amountDue) {
			this.amountDue = amountDue;
		}
		public Integer getAmountPaid() {
			return amountPaid;
		}
		public void setAmountPaid(Integer amountPaid) {
			this.amountPaid = amountPaid;
		}
		public Boolean getAuthorized() {
			return authorized;
		}
		public void setAuthorized(Boolean authorized) {
			this.authorized = authorized;
		}
		public Boolean getPaymentCapture() {
			return paymentCapture;
		}
		public void setPaymentCapture(Boolean paymentCapture) {
			this.paymentCapture = paymentCapture;
		}
		public Integer getAttempts() {
			return attempts;
		}
		public void setAttempts(Integer attempts) {
			this.attempts = attempts;
		}
		public Boolean getAppOffer() {
			return appOffer;
		}
		public void setAppOffer(Boolean appOffer) {
			this.appOffer = appOffer;
		}
		public Boolean getDiscount() {
			return discount;
		}
		public void setDiscount(Boolean discount) {
			this.discount = discount;
		}
		public Boolean getPartialPayment() {
			return partialPayment;
		}
		public void setPartialPayment(Boolean partialPayment) {
			this.partialPayment = partialPayment;
		}
		
		public Long getUpdatedAt() {
			return updatedAt;
		}
		public void setUpdatedAt(Long updatedAt) {
			this.updatedAt = updatedAt;
		}
		public List<Object> getNotes() {
			return notes;
		}
		public void setNotes(List<Object> notes) {
			this.notes = notes;
		}
		public Map<String, Object> getOffers() {
			return offers;
		}
		public void setOffers(Map<String, Object> offers) {
			this.offers = offers;
		}
		public List<Object> getOrderMetas() {
			return orderMetas;
		}
		public void setOrderMetas(List<Object> orderMetas) {
			this.orderMetas = orderMetas;
		}
		public List<Object> getOrderRelationships() {
			return orderRelationships;
		}
		public void setOrderRelationships(List<Object> orderRelationships) {
			this.orderRelationships = orderRelationships;
		}
		public String getBank() {
			return bank;
		}
		public void setBank(String bank) {
			this.bank = bank;
		}
		public String getBankAccount() {
			return bankAccount;
		}
		public void setBankAccount(String bankAccount) {
			this.bankAccount = bankAccount;
		}
		public String getCheckoutConfigId() {
			return checkoutConfigId;
		}
		public void setCheckoutConfigId(String checkoutConfigId) {
			this.checkoutConfigId = checkoutConfigId;
		}
		public String getLateAuthConfigId() {
			return lateAuthConfigId;
		}
		public void setLateAuthConfigId(String lateAuthConfigId) {
			this.lateAuthConfigId = lateAuthConfigId;
		}
		public String getCustomerId() {
			return customerId;
		}
		public void setCustomerId(String customerId) {
			this.customerId = customerId;
		}
		public String getPayerName() {
			return payerName;
		}
		public void setPayerName(String payerName) {
			this.payerName = payerName;
		}
		public String getProviderContext() {
			return providerContext;
		}
		public void setProviderContext(String providerContext) {
			this.providerContext = providerContext;
		}
		public String getPublicResponse() {
			return publicResponse;
		}
		public void setPublicResponse(String publicResponse) {
			this.publicResponse = publicResponse;
		}
		public String getReference2() {
			return reference2;
		}
		public void setReference2(String reference2) {
			this.reference2 = reference2;
		}
		public String getReference3() {
			return reference3;
		}
		public void setReference3(String reference3) {
			this.reference3 = reference3;
		}
		public String getReference4() {
			return reference4;
		}
		public void setReference4(String reference4) {
			this.reference4 = reference4;
		}
		public String getReference5() {
			return reference5;
		}
		public void setReference5(String reference5) {
			this.reference5 = reference5;
		}
		public String getReference6() {
			return reference6;
		}
		public void setReference6(String reference6) {
			this.reference6 = reference6;
		}
		public String getReference7() {
			return reference7;
		}
		public void setReference7(String reference7) {
			this.reference7 = reference7;
		}
		public String getReference8() {
			return reference8;
		}
		public void setReference8(String reference8) {
			this.reference8 = reference8;
		}
		public String getSource() {
			return source;
		}
		public void setSource(String source) {
			this.source = source;
		}
		public String getTransfers() {
			return transfers;
		}
		public void setTransfers(String transfers) {
			this.transfers = transfers;
		}
		private String id;
        private String merchantId;
        private String productId;
        private String productType;
        private String publicKey;
        private String receipt;
        private String status;
        private String currency;
        private Integer amount;
        private Integer amountDue;
        private Integer amountPaid;
        private Boolean authorized;
        private Boolean paymentCapture;
        private Integer attempts;
        private Boolean appOffer;
        private Boolean discount;
        private Boolean partialPayment;
        private Long updatedAt;
        private List<Object> notes;
        private Map<String, Object> offers;
        private List<Object> orderMetas;
        private List<Object> orderRelationships;

        // nullable fields
        private String bank;
        private String bankAccount;
        private String checkoutConfigId;
        private String lateAuthConfigId;
        private String customerId;
        private String payerName;
        private String providerContext;
        private String publicResponse;
        private String reference2;
        private String reference3;
        private String reference4;
        private String reference5;
        private String reference6;
        private String reference7;
        private String reference8;
        private String source;
        private String transfers;

        // Getters and Setters
    }

    public static class Payment {
        private PaymentEntity entity;

		public PaymentEntity getEntity() {
			return entity;
		}

		public void setEntity(PaymentEntity entity) {
			this.entity = entity;
		}

        // Getters and Setters
    }

    public static class PaymentEntity {
        private String id;
        private String entity;
        private Integer amount;
        private Integer baseAmount;
        private Integer amountRefunded;
        private Integer amountTransferred;
        private String currency;
        private String status;
        private Boolean captured;
        private Boolean international;
        private String method;
        private String orderId;
        private String description;
        private String contact;
        private String email;
        private String vpa;
        private Integer fee;
        private String feeBearer;
        private Integer tax;

        private AcquirerData acquirerData;
        private Upi upi;

        // nullable fields
        private String bank;
        private String cardId;
        private String card;
        private String invoiceId;
        private String refundStatus;
        private String wallet;
        private List<Object> notes;

        private String errorCode;
        private String errorDescription;
        private String errorReason;
        private String errorSource;
        private String errorStep;
		public String getId() {
			return id;
		}
		public void setId(String id) {
			this.id = id;
		}
		public String getEntity() {
			return entity;
		}
		public void setEntity(String entity) {
			this.entity = entity;
		}
		public Integer getAmount() {
			return amount;
		}
		public void setAmount(Integer amount) {
			this.amount = amount;
		}
		public Integer getBaseAmount() {
			return baseAmount;
		}
		public void setBaseAmount(Integer baseAmount) {
			this.baseAmount = baseAmount;
		}
		public Integer getAmountRefunded() {
			return amountRefunded;
		}
		public void setAmountRefunded(Integer amountRefunded) {
			this.amountRefunded = amountRefunded;
		}
		public Integer getAmountTransferred() {
			return amountTransferred;
		}
		public void setAmountTransferred(Integer amountTransferred) {
			this.amountTransferred = amountTransferred;
		}
		public String getCurrency() {
			return currency;
		}
		public void setCurrency(String currency) {
			this.currency = currency;
		}
		public String getStatus() {
			return status;
		}
		public void setStatus(String status) {
			this.status = status;
		}
		public Boolean getCaptured() {
			return captured;
		}
		public void setCaptured(Boolean captured) {
			this.captured = captured;
		}
		public Boolean getInternational() {
			return international;
		}
		public void setInternational(Boolean international) {
			this.international = international;
		}
		public String getMethod() {
			return method;
		}
		public void setMethod(String method) {
			this.method = method;
		}
		public String getOrderId() {
			return orderId;
		}
		public void setOrderId(String orderId) {
			this.orderId = orderId;
		}
		public String getDescription() {
			return description;
		}
		public void setDescription(String description) {
			this.description = description;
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
		public String getVpa() {
			return vpa;
		}
		public void setVpa(String vpa) {
			this.vpa = vpa;
		}
		public Integer getFee() {
			return fee;
		}
		public void setFee(Integer fee) {
			this.fee = fee;
		}
		public String getFeeBearer() {
			return feeBearer;
		}
		public void setFeeBearer(String feeBearer) {
			this.feeBearer = feeBearer;
		}
		public Integer getTax() {
			return tax;
		}
		public void setTax(Integer tax) {
			this.tax = tax;
		}
		
		public AcquirerData getAcquirerData() {
			return acquirerData;
		}
		public void setAcquirerData(AcquirerData acquirerData) {
			this.acquirerData = acquirerData;
		}
		public Upi getUpi() {
			return upi;
		}
		public void setUpi(Upi upi) {
			this.upi = upi;
		}
		public String getBank() {
			return bank;
		}
		public void setBank(String bank) {
			this.bank = bank;
		}
		public String getCardId() {
			return cardId;
		}
		public void setCardId(String cardId) {
			this.cardId = cardId;
		}
		public String getCard() {
			return card;
		}
		public void setCard(String card) {
			this.card = card;
		}
		public String getInvoiceId() {
			return invoiceId;
		}
		public void setInvoiceId(String invoiceId) {
			this.invoiceId = invoiceId;
		}
		public String getRefundStatus() {
			return refundStatus;
		}
		public void setRefundStatus(String refundStatus) {
			this.refundStatus = refundStatus;
		}
		public String getWallet() {
			return wallet;
		}
		public void setWallet(String wallet) {
			this.wallet = wallet;
		}
		public List<Object> getNotes() {
			return notes;
		}
		public void setNotes(List<Object> notes) {
			this.notes = notes;
		}
		public String getErrorCode() {
			return errorCode;
		}
		public void setErrorCode(String errorCode) {
			this.errorCode = errorCode;
		}
		public String getErrorDescription() {
			return errorDescription;
		}
		public void setErrorDescription(String errorDescription) {
			this.errorDescription = errorDescription;
		}
		public String getErrorReason() {
			return errorReason;
		}
		public void setErrorReason(String errorReason) {
			this.errorReason = errorReason;
		}
		public String getErrorSource() {
			return errorSource;
		}
		public void setErrorSource(String errorSource) {
			this.errorSource = errorSource;
		}
		public String getErrorStep() {
			return errorStep;
		}
		public void setErrorStep(String errorStep) {
			this.errorStep = errorStep;
		}

        // Getters and Setters
    }

    public static class AcquirerData {
        private String rrn;

		public String getRrn() {
			return rrn;
		}

		public void setRrn(String rrn) {
			this.rrn = rrn;
		}

        // Getters and Setters
    }

    public static class Upi {
        private String payerAccountType;
        private String vpa;
		public String getPayerAccountType() {
			return payerAccountType;
		}
		public void setPayerAccountType(String payerAccountType) {
			this.payerAccountType = payerAccountType;
		}
		public String getVpa() {
			return vpa;
		}
		public void setVpa(String vpa) {
			this.vpa = vpa;
		}

        // Getters and Setters
    }

    public static class PaymentLink {
        private PaymentLinkEntity entity;

		public PaymentLinkEntity getEntity() {
			return entity;
		}

		public void setEntity(PaymentLinkEntity entity) {
			this.entity = entity;
		}

        // Getters and Setters
    }

    public static class PaymentLinkEntity {
        private String id;
        private String status;
        private String description;
        private String currency;
        private Integer amount;
        private Integer amountPaid;
        private Long updatedAt;
        private Boolean acceptPartial;
        private Integer firstMinPartialAmount;
        private Boolean reminderEnable;
        private String orderId;
        private String referenceId;
        private String shortUrl;
        private String userId;
        private Boolean upiLink;
        private Boolean whatsappLink;

        private Customer customer;
        private Notify notify;
        private Reminders reminders;

        private String notes;
        private Long cancelledAt;
        private Long expireBy;
        private Long expiredAt;
		public String getId() {
			return id;
		}
		public void setId(String id) {
			this.id = id;
		}
		public String getStatus() {
			return status;
		}
		public void setStatus(String status) {
			this.status = status;
		}
		public String getDescription() {
			return description;
		}
		public void setDescription(String description) {
			this.description = description;
		}
		public String getCurrency() {
			return currency;
		}
		public void setCurrency(String currency) {
			this.currency = currency;
		}
		public Integer getAmount() {
			return amount;
		}
		public void setAmount(Integer amount) {
			this.amount = amount;
		}
		public Integer getAmountPaid() {
			return amountPaid;
		}
		public void setAmountPaid(Integer amountPaid) {
			this.amountPaid = amountPaid;
		}
		
		public Long getUpdatedAt() {
			return updatedAt;
		}
		public void setUpdatedAt(Long updatedAt) {
			this.updatedAt = updatedAt;
		}
		public Boolean getAcceptPartial() {
			return acceptPartial;
		}
		public void setAcceptPartial(Boolean acceptPartial) {
			this.acceptPartial = acceptPartial;
		}
		public Integer getFirstMinPartialAmount() {
			return firstMinPartialAmount;
		}
		public void setFirstMinPartialAmount(Integer firstMinPartialAmount) {
			this.firstMinPartialAmount = firstMinPartialAmount;
		}
		public Boolean getReminderEnable() {
			return reminderEnable;
		}
		public void setReminderEnable(Boolean reminderEnable) {
			this.reminderEnable = reminderEnable;
		}
		public String getOrderId() {
			return orderId;
		}
		public void setOrderId(String orderId) {
			this.orderId = orderId;
		}
		public String getReferenceId() {
			return referenceId;
		}
		public void setReferenceId(String referenceId) {
			this.referenceId = referenceId;
		}
		public String getShortUrl() {
			return shortUrl;
		}
		public void setShortUrl(String shortUrl) {
			this.shortUrl = shortUrl;
		}
		public String getUserId() {
			return userId;
		}
		public void setUserId(String userId) {
			this.userId = userId;
		}
		public Boolean getUpiLink() {
			return upiLink;
		}
		public void setUpiLink(Boolean upiLink) {
			this.upiLink = upiLink;
		}
		public Boolean getWhatsappLink() {
			return whatsappLink;
		}
		public void setWhatsappLink(Boolean whatsappLink) {
			this.whatsappLink = whatsappLink;
		}
		public Customer getCustomer() {
			return customer;
		}
		public void setCustomer(Customer customer) {
			this.customer = customer;
		}
		public Notify getNotify() {
			return notify;
		}
		public void setNotify(Notify notify) {
			this.notify = notify;
		}
		public Reminders getReminders() {
			return reminders;
		}
		public void setReminders(Reminders reminders) {
			this.reminders = reminders;
		}
		public String getNotes() {
			return notes;
		}
		public void setNotes(String notes) {
			this.notes = notes;
		}
		public Long getCancelledAt() {
			return cancelledAt;
		}
		public void setCancelledAt(Long cancelledAt) {
			this.cancelledAt = cancelledAt;
		}
		public Long getExpireBy() {
			return expireBy;
		}
		public void setExpireBy(Long expireBy) {
			this.expireBy = expireBy;
		}
		public Long getExpiredAt() {
			return expiredAt;
		}
		public void setExpiredAt(Long expiredAt) {
			this.expiredAt = expiredAt;
		}

        // Getters and Setters
    }

    public static class Customer {
        private String contact;
        private String email;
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

        // Getters and Setters
    }

    public static class Notify {
        private Boolean email;
        private Boolean sms;
        private Boolean whatsapp;
		public Boolean getEmail() {
			return email;
		}
		public void setEmail(Boolean email) {
			this.email = email;
		}
		public Boolean getSms() {
			return sms;
		}
		public void setSms(Boolean sms) {
			this.sms = sms;
		}
		public Boolean getWhatsapp() {
			return whatsapp;
		}
		public void setWhatsapp(Boolean whatsapp) {
			this.whatsapp = whatsapp;
		}

        // Getters and Setters
    }

    public static class Reminders {
        private String status;

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}

        // Getters and Setters
    }

    // ===== Getters and Setters for parent DTO fields =====

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public List<String> getContains() {
        return contains;
    }

    public void setContains(List<String> contains) {
        this.contains = contains;
    }

    public String getEntity() {
        return entity;
    }

    public void setEntity(String entity) {
        this.entity = entity;
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(Payload payload) {
        this.payload = payload;
    }
}

