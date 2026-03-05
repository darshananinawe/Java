package com.api.remitGuru.webapi.entity;

public class WizzFinancialRequestDTO extends RemitAPIRequestDTO{

    private static final long serialVersionUID = 1L;

    // ===== Common Identifiers =====
    private String accessToken;
    private String reqBranchId;
    private String customerId;
    private String customerReference;
    private String externalReferenceId;
    private String phoneId;
    private String addressId;
    private String bankAccountReference;
    private String paymentReference;
    private String quoteId;
    private String entityId;
    private String entityType;
    private String Amount;

    // ===== Personal / Customer Info =====
    private String firstName;
    private String middleName;
    private String lastName;
    private String fullLegalName;
    private String gender;
    private String dateOfBirth;
    private String placeOfBirth;
    private String nationality;
    private String occupation;
    private String employerName;
    private String contactEmail;

    // ===== Identity Documents =====
    private String documentNumber;
    private String documentType;
    private String countryIssued;
    private String issuedDate;
    private String expirationDate;

    // ===== Address Info =====
    private String address1;
    private String address2;
    private String addressType;
    private String city;
    private String state;
    private String country;
    private String zipCode;
    private String addressesCountry;
    private String addressesCity;
    private String addressesState;

    // ===== Phone Info =====
    private String code;
    private String number;
    private String phoneType;

    // ===== Social Links =====
    private String type;
    private String url;

    // ===== Bank Account Info =====
    private String currency;
    private String swiftCodeBic;
    private String bankName;
    private String bankAddress;
    private String accountNumber;
    private String accountName;
    private String accountType;
    private String branchName;
    private String ifsc;
    private String aba;
    private String country1; // for certain APIs where country is named differently

    // ===== Cash / Wallet Info =====
    private String pickupOrderNumber;
    private String walletId;
    private String name;

    // ===== Payment Related =====
    private String paymentExternalReference;
    private String sourcePaymentMethod;
    private String targetPaymentMethod;
    private String sourcePaymentMethodReference;
    private String targetPaymentMethodReference;
    private String paymentReason;
    private String description;
    private String paymentStatus;
    private String paymentStatusReason;
    private String cancellationReason;

    // ===== Amounts / Currency =====
    private String originalCurrency;
    private String settledCurrency;
    private String originalAmount;
    private String settledAmount;
    private String preSettledAmount;
    private String processingFee;
    private String payoutPaymentType;
    private String fxRate;

    // ===== Additional Metadata =====
    private String sourceOfFunds;
    private String entitiesRelationship;
    private String requestBody;
    private String id;
    private String countryCode;
    private String originatorReference;
    private String beneficiaryReference;
    
    private String docName;
    private String docType;
    
	public String getDocName() {
		return docName;
	}

	public String getDocType() {
		return docType;
	}

	public void setDocName(String docName) {
		this.docName = docName;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	
	public String getOriginatorReference() {
		return originatorReference;
	}

	public String getBeneficiaryReference() {
		return beneficiaryReference;
	}

	public void setOriginatorReference(String originatorReference) {
		this.originatorReference = originatorReference;
	}

	public void setBeneficiaryReference(String beneficiaryReference) {
		this.beneficiaryReference = beneficiaryReference;
	}

	public String getAmount() {
		return Amount;
	}

	public void setAmount(String amount) {
		Amount = amount;
	}

	public String getAccessToken() {
		return accessToken;
	}
	public String getReqBranchId() {
		return reqBranchId;
	}
	public String getCustomerId() {
		return customerId;
	}
	public String getCustomerReference() {
		return customerReference;
	}
	public String getExternalReferenceId() {
		return externalReferenceId;
	}
	public String getPhoneId() {
		return phoneId;
	}
	public String getAddressId() {
		return addressId;
	}
	public String getBankAccountReference() {
		return bankAccountReference;
	}
	public String getPaymentReference() {
		return paymentReference;
	}
	public String getQuoteId() {
		return quoteId;
	}
	public String getEntityId() {
		return entityId;
	}
	public String getEntityType() {
		return entityType;
	}
	public String getFirstName() {
		return firstName;
	}
	public String getMiddleName() {
		return middleName;
	}
	public String getLastName() {
		return lastName;
	}
	public String getFullLegalName() {
		return fullLegalName;
	}
	public String getGender() {
		return gender;
	}
	public String getDateOfBirth() {
		return dateOfBirth;
	}
	public String getPlaceOfBirth() {
		return placeOfBirth;
	}
	public String getNationality() {
		return nationality;
	}
	public String getOccupation() {
		return occupation;
	}
	public String getEmployerName() {
		return employerName;
	}
	public String getContactEmail() {
		return contactEmail;
	}
	public String getDocumentNumber() {
		return documentNumber;
	}
	public String getDocumentType() {
		return documentType;
	}
	public String getCountryIssued() {
		return countryIssued;
	}
	public String getIssuedDate() {
		return issuedDate;
	}
	public String getExpirationDate() {
		return expirationDate;
	}
	public String getAddress1() {
		return address1;
	}
	public String getAddress2() {
		return address2;
	}
	public String getAddressType() {
		return addressType;
	}
	public String getCity() {
		return city;
	}
	public String getState() {
		return state;
	}
	public String getCountry() {
		return country;
	}
	public String getZipCode() {
		return zipCode;
	}
	public String getAddressesCountry() {
		return addressesCountry;
	}
	public String getAddressesCity() {
		return addressesCity;
	}
	public String getAddressesState() {
		return addressesState;
	}
	public String getCode() {
		return code;
	}
	public String getNumber() {
		return number;
	}
	public String getPhoneType() {
		return phoneType;
	}
	public String getType() {
		return type;
	}
	public String getUrl() {
		return url;
	}
	public String getCurrency() {
		return currency;
	}
	public String getSwiftCodeBic() {
		return swiftCodeBic;
	}
	public String getBankName() {
		return bankName;
	}
	public String getBankAddress() {
		return bankAddress;
	}
	public String getAccountNumber() {
		return accountNumber;
	}
	public String getAccountName() {
		return accountName;
	}
	public String getAccountType() {
		return accountType;
	}
	public String getBranchName() {
		return branchName;
	}
	public String getIfsc() {
		return ifsc;
	}
	public String getAba() {
		return aba;
	}
	public String getCountry1() {
		return country1;
	}
	public String getPickupOrderNumber() {
		return pickupOrderNumber;
	}
	public String getWalletId() {
		return walletId;
	}
	public String getName() {
		return name;
	}
	public String getPaymentExternalReference() {
		return paymentExternalReference;
	}
	public String getSourcePaymentMethod() {
		return sourcePaymentMethod;
	}
	public String getTargetPaymentMethod() {
		return targetPaymentMethod;
	}
	public String getSourcePaymentMethodReference() {
		return sourcePaymentMethodReference;
	}
	public String getTargetPaymentMethodReference() {
		return targetPaymentMethodReference;
	}
	public String getPaymentReason() {
		return paymentReason;
	}
	public String getDescription() {
		return description;
	}
	public String getPaymentStatus() {
		return paymentStatus;
	}
	public String getPaymentStatusReason() {
		return paymentStatusReason;
	}
	public String getCancellationReason() {
		return cancellationReason;
	}
	public String getOriginalCurrency() {
		return originalCurrency;
	}
	public String getSettledCurrency() {
		return settledCurrency;
	}
	public String getOriginalAmount() {
		return originalAmount;
	}
	public String getSettledAmount() {
		return settledAmount;
	}
	public String getPreSettledAmount() {
		return preSettledAmount;
	}
	public String getProcessingFee() {
		return processingFee;
	}
	public String getPayoutPaymentType() {
		return payoutPaymentType;
	}
	public String getFxRate() {
		return fxRate;
	}
	public String getSourceOfFunds() {
		return sourceOfFunds;
	}
	public String getEntitiesRelationship() {
		return entitiesRelationship;
	}
	public String getRequestBody() {
		return requestBody;
	}
	public String getId() {
		return id;
	}
	public String getCountryCode() {
		return countryCode;
	}
	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	public void setReqBranchId(String reqBranchId) {
		this.reqBranchId = reqBranchId;
	}
	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}
	public void setCustomerReference(String customerReference) {
		this.customerReference = customerReference;
	}
	public void setExternalReferenceId(String externalReferenceId) {
		this.externalReferenceId = externalReferenceId;
	}
	public void setPhoneId(String phoneId) {
		this.phoneId = phoneId;
	}
	public void setAddressId(String addressId) {
		this.addressId = addressId;
	}
	public void setBankAccountReference(String bankAccountReference) {
		this.bankAccountReference = bankAccountReference;
	}
	public void setPaymentReference(String paymentReference) {
		this.paymentReference = paymentReference;
	}
	public void setQuoteId(String quoteId) {
		this.quoteId = quoteId;
	}
	public void setEntityId(String entityId) {
		this.entityId = entityId;
	}
	public void setEntityType(String entityType) {
		this.entityType = entityType;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public void setFullLegalName(String fullLegalName) {
		this.fullLegalName = fullLegalName;
	}
	public void setGender(String gender) {
		this.gender = gender;
	}
	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}
	public void setPlaceOfBirth(String placeOfBirth) {
		this.placeOfBirth = placeOfBirth;
	}
	public void setNationality(String nationality) {
		this.nationality = nationality;
	}
	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}
	public void setEmployerName(String employerName) {
		this.employerName = employerName;
	}
	public void setContactEmail(String contactEmail) {
		this.contactEmail = contactEmail;
	}
	public void setDocumentNumber(String documentNumber) {
		this.documentNumber = documentNumber;
	}
	public void setDocumentType(String documentType) {
		this.documentType = documentType;
	}
	public void setCountryIssued(String countryIssued) {
		this.countryIssued = countryIssued;
	}
	public void setIssuedDate(String issuedDate) {
		this.issuedDate = issuedDate;
	}
	public void setExpirationDate(String expirationDate) {
		this.expirationDate = expirationDate;
	}
	public void setAddress1(String address1) {
		this.address1 = address1;
	}
	public void setAddress2(String address2) {
		this.address2 = address2;
	}
	public void setAddressType(String addressType) {
		this.addressType = addressType;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public void setState(String state) {
		this.state = state;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public void setZipCode(String zipCode) {
		this.zipCode = zipCode;
	}
	public void setAddressesCountry(String addressesCountry) {
		this.addressesCountry = addressesCountry;
	}
	public void setAddressesCity(String addressesCity) {
		this.addressesCity = addressesCity;
	}
	public void setAddressesState(String addressesState) {
		this.addressesState = addressesState;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public void setNumber(String number) {
		this.number = number;
	}
	public void setPhoneType(String phoneType) {
		this.phoneType = phoneType;
	}
	public void setType(String type) {
		this.type = type;
	}
	public void setUrl(String url) {
		this.url = url;
	}
	public void setCurrency(String currency) {
		this.currency = currency;
	}
	public void setSwiftCodeBic(String swiftCodeBic) {
		this.swiftCodeBic = swiftCodeBic;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public void setBankAddress(String bankAddress) {
		this.bankAddress = bankAddress;
	}
	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}
	public void setAccountName(String accountName) {
		this.accountName = accountName;
	}
	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}
	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}
	public void setIfsc(String ifsc) {
		this.ifsc = ifsc;
	}
	public void setAba(String aba) {
		this.aba = aba;
	}
	public void setCountry1(String country1) {
		this.country1 = country1;
	}
	public void setPickupOrderNumber(String pickupOrderNumber) {
		this.pickupOrderNumber = pickupOrderNumber;
	}
	public void setWalletId(String walletId) {
		this.walletId = walletId;
	}
	public void setName(String name) {
		this.name = name;
	}
	public void setPaymentExternalReference(String paymentExternalReference) {
		this.paymentExternalReference = paymentExternalReference;
	}
	public void setSourcePaymentMethod(String sourcePaymentMethod) {
		this.sourcePaymentMethod = sourcePaymentMethod;
	}
	public void setTargetPaymentMethod(String targetPaymentMethod) {
		this.targetPaymentMethod = targetPaymentMethod;
	}
	public void setSourcePaymentMethodReference(String sourcePaymentMethodReference) {
		this.sourcePaymentMethodReference = sourcePaymentMethodReference;
	}
	public void setTargetPaymentMethodReference(String targetPaymentMethodReference) {
		this.targetPaymentMethodReference = targetPaymentMethodReference;
	}
	public void setPaymentReason(String paymentReason) {
		this.paymentReason = paymentReason;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public void setPaymentStatus(String paymentStatus) {
		this.paymentStatus = paymentStatus;
	}
	public void setPaymentStatusReason(String paymentStatusReason) {
		this.paymentStatusReason = paymentStatusReason;
	}
	public void setCancellationReason(String cancellationReason) {
		this.cancellationReason = cancellationReason;
	}
	public void setOriginalCurrency(String originalCurrency) {
		this.originalCurrency = originalCurrency;
	}
	public void setSettledCurrency(String settledCurrency) {
		this.settledCurrency = settledCurrency;
	}
	public void setOriginalAmount(String originalAmount) {
		this.originalAmount = originalAmount;
	}
	public void setSettledAmount(String settledAmount) {
		this.settledAmount = settledAmount;
	}
	public void setPreSettledAmount(String preSettledAmount) {
		this.preSettledAmount = preSettledAmount;
	}
	public void setProcessingFee(String processingFee) {
		this.processingFee = processingFee;
	}
	public void setPayoutPaymentType(String payoutPaymentType) {
		this.payoutPaymentType = payoutPaymentType;
	}
	public void setFxRate(String fxRate) {
		this.fxRate = fxRate;
	}
	public void setSourceOfFunds(String sourceOfFunds) {
		this.sourceOfFunds = sourceOfFunds;
	}
	public void setEntitiesRelationship(String entitiesRelationship) {
		this.entitiesRelationship = entitiesRelationship;
	}
	public void setRequestBody(String requestBody) {
		this.requestBody = requestBody;
	}
	public void setId(String id) {
		this.id = id;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

   
}