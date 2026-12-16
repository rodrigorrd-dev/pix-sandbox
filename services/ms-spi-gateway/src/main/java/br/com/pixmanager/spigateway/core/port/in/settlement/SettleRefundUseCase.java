package br.com.pixmanager.spigateway.core.port.in.settlement;

public interface SettleRefundUseCase {

    void settle(String rtrId, String endToEndId);
}
