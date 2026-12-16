package br.com.pixmanager.spigateway.core.domain.entity;

/** Liga/desliga a liquidação automática (BR-SPI-07). Estado em memória, de propósito. */
public final class AutoSettlement {

    private volatile boolean enabled;

    public AutoSettlement(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean enabled() {
        return enabled;
    }

    public void change(boolean value) {
        this.enabled = value;
    }
}
