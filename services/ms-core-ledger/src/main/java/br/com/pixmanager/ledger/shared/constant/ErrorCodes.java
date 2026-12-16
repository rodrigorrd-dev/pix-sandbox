package br.com.pixmanager.ledger.shared.constant;

/** Catálogo ÚNICO de códigos de erro do serviço. São o campo {@code code} do contrato lido pelo ms-pix-manager. */
public final class ErrorCodes {

    private ErrorCodes() {}

    public static final String INVALID_PAYLOAD = "INVALID_PAYLOAD";
public static final String INVALID_CPF = "INVALID_CPF";
public static final String INVALID_CNPJ = "INVALID_CNPJ";
public static final String NOT_FOUND = "NOT_FOUND";
public static final String CONFLICT = "CONFLICT";
public static final String BUSINESS_RULE = "BUSINESS_RULE";
public static final String INTERNAL_ERROR = "INTERNAL_ERROR";
public static final String DEPENDENCY_FAILURE = "DEPENDENCY_FAILURE";
public static final String DEPENDENCY_UNAVAILABLE = "DEPENDENCY_UNAVAILABLE";
public static final String INSUFFICIENT_FUNDS = "INSUFFICIENT_FUNDS";
public static final String ACCOUNT_BLOCKED = "ACCOUNT_BLOCKED";
public static final String ACCOUNT_NOT_FOUND = "ACCOUNT_NOT_FOUND";
public static final String RESERVATION_NOT_FOUND = "RESERVATION_NOT_FOUND";
public static final String RESERVATION_ALREADY_DECIDED = "RESERVATION_ALREADY_DECIDED";
public static final String INVALID_AMOUNT = "INVALID_AMOUNT";
}
