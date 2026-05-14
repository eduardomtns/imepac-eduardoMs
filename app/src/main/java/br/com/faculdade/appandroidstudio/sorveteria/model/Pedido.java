package br.com.faculdade.appandroidstudio.sorveteria.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Pedido {

    private String id;
    private long criadoEm;
    private StatusPedido status;
    private MetodoPagamento pagamento;
    private String clienteId;
    private String nomeCliente;
    private final List<ItemPedido> itens = new ArrayList<>();

    public Pedido() {
        this.id = UUID.randomUUID().toString();
        this.criadoEm = System.currentTimeMillis();
        this.status = StatusPedido.EM_ANDAMENTO;
        this.pagamento = MetodoPagamento.DINHEIRO;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public long getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(long criadoEm) {
        this.criadoEm = criadoEm;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    public MetodoPagamento getPagamento() {
        return pagamento;
    }

    public void setPagamento(MetodoPagamento pagamento) {
        this.pagamento = pagamento;
    }

    public String getClienteId() {
        return clienteId;
    }

    public void setClienteId(String clienteId) {
        this.clienteId = clienteId;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public double getTotal() {
        double t = 0;
        for (ItemPedido i : itens) {
            t += i.subtotal();
        }
        return t;
    }
}
