package br.com.faculdade.appandroidstudio.sorveteria.data;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import br.com.faculdade.appandroidstudio.sorveteria.model.Categoria;
import br.com.faculdade.appandroidstudio.sorveteria.model.Cliente;
import br.com.faculdade.appandroidstudio.sorveteria.model.Despesa;
import br.com.faculdade.appandroidstudio.sorveteria.model.ItemPedido;
import br.com.faculdade.appandroidstudio.sorveteria.model.MetodoPagamento;
import br.com.faculdade.appandroidstudio.sorveteria.model.Pedido;
import br.com.faculdade.appandroidstudio.sorveteria.model.Produto;
import br.com.faculdade.appandroidstudio.sorveteria.model.StatusPedido;

/**
 * Repositório em memória com dados de exemplo. Simula um backend local para demonstração.
 */
public final class SorveteriaRepository {

    public static final class CarrinhoLinha {
        public final Produto produto;
        public final int quantidade;

        public CarrinhoLinha(Produto produto, int quantidade) {
            this.produto = produto;
            this.quantidade = quantidade;
        }
    }

    /** Resultado de uma página do catálogo (busca + filtro de categoria). */
    public static final class PaginaProdutos {
        public final List<Produto> itens;
        public final int paginaAtual;
        public final int totalPaginas;
        public final int totalItens;

        public PaginaProdutos(List<Produto> itens, int paginaAtual, int totalPaginas, int totalItens) {
            this.itens = itens;
            this.paginaAtual = paginaAtual;
            this.totalPaginas = totalPaginas;
            this.totalItens = totalItens;
        }
    }

    private static final int ESTOQUE_BAIXO_LIMITE = 8;
    private static SorveteriaRepository instance;

    private final List<Produto> produtos = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Despesa> despesas = new ArrayList<>();
    private final Map<String, Integer> vendasPorProduto = new HashMap<>();
    /** Carrinho compartilhado entre telas de catálogo e checkout (memória). */
    private final LinkedHashMap<String, Integer> carrinhoQuantidades = new LinkedHashMap<>();

    private SorveteriaRepository() {
        seed();
    }

    public static synchronized SorveteriaRepository get() {
        if (instance == null) {
            instance = new SorveteriaRepository();
        }
        return instance;
    }

    public static int getEstoqueBaixoLimite() {
        return ESTOQUE_BAIXO_LIMITE;
    }

    private void seed() {
        produtos.clear();
        pedidos.clear();
        clientes.clear();
        despesas.clear();
        vendasPorProduto.clear();
        carrinhoQuantidades.clear();

        String p1 = id();
        String p2 = id();
        String p3 = id();
        String p4 = id();
        String p5 = id();
        String p6 = id();
        String p7 = id();
        String p8 = id();

        produtos.add(new Produto(p1, "Casquinha 2 bolas", 12.0, Categoria.SORVETE, 40, ""));
        produtos.add(new Produto(p2, "Sundae Chocolate", 18.0, Categoria.SORVETE, 22, ""));
        produtos.add(new Produto(p3, "Milkshake Morango 400ml", 16.0, Categoria.MILKSHAKE, 30, ""));
        produtos.add(new Produto(p4, "Milkshake Ovomaltine 500ml", 22.0, Categoria.MILKSHAKE, 6, ""));
        produtos.add(new Produto(p5, "Açaí 300ml + granola", 19.0, Categoria.ACAI, 15, ""));
        produtos.add(new Produto(p6, "Açaí 500ml premium", 28.0, Categoria.ACAI, 4, ""));
        produtos.add(new Produto(p7, "Água 500ml", 4.0, Categoria.BEBIDA, 60, ""));
        produtos.add(new Produto(p8, "Refrigerante lata", 6.5, Categoria.BEBIDA, 35, ""));

        produtos.add(new Produto(id(), "Casquinha 3 bolas", 15.0, Categoria.SORVETE, 28, ""));
        produtos.add(new Produto(id(), "Picolé Frutas vermelhas", 7.0, Categoria.SORVETE, 50, ""));
        produtos.add(new Produto(id(), "Picolé Brigadeiro", 8.0, Categoria.SORVETE, 45, ""));
        produtos.add(new Produto(id(), "Banana Split", 24.0, Categoria.SORVETE, 12, ""));
        produtos.add(new Produto(id(), "Taça Prestígio", 21.0, Categoria.SORVETE, 18, ""));
        produtos.add(new Produto(id(), "Sorvete pote 500ml", 26.0, Categoria.SORVETE, 20, ""));
        produtos.add(new Produto(id(), "Waffle com 2 bolas", 22.0, Categoria.SORVETE, 14, ""));
        produtos.add(new Produto(id(), "Brownie com bola", 19.0, Categoria.SORVETE, 16, ""));
        produtos.add(new Produto(id(), "Frozen Yogurt Morango", 17.0, Categoria.SORVETE, 25, ""));

        produtos.add(new Produto(id(), "Milkshake Baunilha 400ml", 15.0, Categoria.MILKSHAKE, 24, ""));
        produtos.add(new Produto(id(), "Milkshake Nutella 500ml", 24.0, Categoria.MILKSHAKE, 10, ""));
        produtos.add(new Produto(id(), "Milkshake Cookies 500ml", 23.0, Categoria.MILKSHAKE, 11, ""));
        produtos.add(new Produto(id(), "Milkshake Menta 400ml", 16.5, Categoria.MILKSHAKE, 18, ""));

        produtos.add(new Produto(id(), "Açaí 700ml família", 35.0, Categoria.ACAI, 8, ""));
        produtos.add(new Produto(id(), "Bowl Açaí fitness", 23.0, Categoria.ACAI, 12, ""));
        produtos.add(new Produto(id(), "Açaí com Nutella 400ml", 25.0, Categoria.ACAI, 9, ""));

        produtos.add(new Produto(id(), "Suco natural laranja", 9.0, Categoria.BEBIDA, 30, ""));
        produtos.add(new Produto(id(), "Chá gelado limão", 8.0, Categoria.BEBIDA, 28, ""));
        produtos.add(new Produto(id(), "Café gelado", 10.0, Categoria.BEBIDA, 22, ""));
        produtos.add(new Produto(id(), "Água de coco 300ml", 7.0, Categoria.BEBIDA, 40, ""));
        produtos.add(new Produto(id(), "Smoothie tropical", 14.0, Categoria.BEBIDA, 20, ""));

        Cliente c1 = new Cliente(id(), "Marina Souza", "(34) 99100-2233");
        Cliente c2 = new Cliente(id(), "Pedro Lima", "(34) 98877-4411");
        clientes.add(c1);
        clientes.add(c2);

        long hoje = startOfToday();
        Pedido ped1 = new Pedido();
        ped1.setCriadoEm(hoje + 60_000L);
        ped1.setStatus(StatusPedido.CONCLUIDO);
        ped1.setPagamento(MetodoPagamento.PIX);
        ped1.setClienteId(c1.getId());
        ped1.setNomeCliente(c1.getNome());
        ped1.getItens().add(new ItemPedido(p1, "Casquinha 2 bolas", 2, 12.0));
        pedidos.add(ped1);
        c1.getPedidoIds().add(ped1.getId());
        bumpVendas(p1, 2);

        Pedido ped2 = new Pedido();
        ped2.setCriadoEm(hoje + 120_000L);
        ped2.setStatus(StatusPedido.EM_ANDAMENTO);
        ped2.setPagamento(MetodoPagamento.CARTAO);
        ped2.setNomeCliente("Balcão");
        ped2.getItens().add(new ItemPedido(p3, "Milkshake Morango 400ml", 1, 16.0));
        ped2.getItens().add(new ItemPedido(p7, "Água 500ml", 1, 4.0));
        pedidos.add(ped2);
        bumpVendas(p3, 1);
        bumpVendas(p7, 1);

        Pedido ped3 = new Pedido();
        ped3.setCriadoEm(hoje - 86_400_000L);
        ped3.setStatus(StatusPedido.CANCELADO);
        ped3.setPagamento(MetodoPagamento.DINHEIRO);
        ped3.setNomeCliente("Balcão");
        ped3.getItens().add(new ItemPedido(p6, "Açaí 500ml premium", 1, 28.0));
        pedidos.add(ped3);

        Despesa d1 = new Despesa();
        d1.setDescricao("Leite e cream");
        d1.setValor(120.0);
        d1.setData(hoje);
        despesas.add(d1);

        Despesa d2 = new Despesa();
        d2.setDescricao("Embalagens");
        d2.setValor(45.0);
        d2.setData(hoje);
        despesas.add(d2);
    }

    private static String id() {
        return UUID.randomUUID().toString();
    }

    private void bumpVendas(String produtoId, int qtd) {
        Integer cur = vendasPorProduto.get(produtoId);
        vendasPorProduto.put(produtoId, (cur == null ? 0 : cur) + qtd);
    }

    private long startOfToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private long endOfToday() {
        return startOfToday() + 86_400_000L - 1L;
    }

    public List<Produto> getProdutos() {
        return new ArrayList<>(produtos);
    }

    public Produto findProduto(String id) {
        for (Produto p : produtos) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public List<Produto> buscarProdutos(String filtroTexto, String categoriaOuNull) {
        String f = filtroTexto == null ? "" : filtroTexto.trim().toLowerCase(Locale.ROOT);
        List<Produto> out = new ArrayList<>();
        for (Produto p : produtos) {
            if (categoriaOuNull != null && !categoriaOuNull.isEmpty()
                    && !categoriaOuNull.equals(p.getCategoria())) {
                continue;
            }
            if (!f.isEmpty() && !p.getNome().toLowerCase(Locale.ROOT).contains(f)) {
                continue;
            }
            out.add(p);
        }
        return out;
    }

    public PaginaProdutos buscarProdutosPaginados(String filtroTexto, String categoriaOuNull,
                                                    int pagina, int tamanhoPagina) {
        List<Produto> todos = buscarProdutos(filtroTexto, categoriaOuNull);
        int totalItens = todos.size();
        int porPagina = Math.max(1, tamanhoPagina);
        int totalPaginas = totalItens == 0 ? 1 : (int) Math.ceil((double) totalItens / porPagina);
        int paginaSegura = Math.max(1, Math.min(pagina, totalPaginas));
        int inicio = (paginaSegura - 1) * porPagina;
        int fim = Math.min(inicio + porPagina, totalItens);
        List<Produto> fatia = totalItens == 0
                ? new ArrayList<>()
                : new ArrayList<>(todos.subList(inicio, fim));
        return new PaginaProdutos(fatia, paginaSegura, totalPaginas, totalItens);
    }

    public void salvarProduto(Produto p) {
        if (p.getId() == null || p.getId().isEmpty()) {
            p.setId(id());
        }
        for (int i = 0; i < produtos.size(); i++) {
            if (produtos.get(i).getId().equals(p.getId())) {
                produtos.set(i, p);
                return;
            }
        }
        produtos.add(p);
    }

    public void removerProduto(String produtoId) {
        for (int i = 0; i < produtos.size(); i++) {
            if (produtos.get(i).getId().equals(produtoId)) {
                produtos.remove(i);
                return;
            }
        }
    }

    public void salvarCliente(Cliente c) {
        if (c.getId() == null || c.getId().isEmpty()) {
            c.setId(id());
        }
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getId().equals(c.getId())) {
                clientes.set(i, c);
                return;
            }
        }
        clientes.add(c);
    }

    public List<Cliente> getClientes() {
        return new ArrayList<>(clientes);
    }

    public Cliente findCliente(String id) {
        for (Cliente c : clientes) {
            if (c.getId().equals(id)) {
                return c;
            }
        }
        return null;
    }

    public List<Pedido> getPedidos() {
        List<Pedido> copy = new ArrayList<>(pedidos);
        copy.sort((a, b) -> Long.compare(b.getCriadoEm(), a.getCriadoEm()));
        return copy;
    }

    public List<Pedido> getPedidosPorStatus(StatusPedido status) {
        List<Pedido> out = new ArrayList<>();
        for (Pedido p : getPedidos()) {
            if (p.getStatus() == status) {
                out.add(p);
            }
        }
        return out;
    }

    public void atualizarStatusPedido(String pedidoId, StatusPedido novo) {
        for (Pedido p : pedidos) {
            if (p.getId().equals(pedidoId)) {
                p.setStatus(novo);
                return;
            }
        }
    }

    public List<Pedido> getPedidosDoCliente(String clienteId) {
        List<Pedido> out = new ArrayList<>();
        for (Pedido p : getPedidos()) {
            if (clienteId != null && clienteId.equals(p.getClienteId())) {
                out.add(p);
            }
        }
        return out;
    }

    public List<Pedido> getPedidosRecentes(int max) {
        List<Pedido> all = getPedidos();
        return all.subList(0, Math.min(max, all.size()));
    }

    public List<Produto> getMaisVendidos(int max) {
        List<Produto> ranked = new ArrayList<>(produtos);
        ranked.sort((a, b) -> {
            int va = vendasPorProduto.containsKey(a.getId()) ? vendasPorProduto.get(a.getId()) : 0;
            int vb = vendasPorProduto.containsKey(b.getId()) ? vendasPorProduto.get(b.getId()) : 0;
            return Integer.compare(vb, va);
        });
        return ranked.subList(0, Math.min(max, ranked.size()));
    }

    public double getFaturamentoHoje() {
        long s = startOfToday();
        long e = endOfToday();
        double total = 0;
        for (Pedido p : pedidos) {
            if (p.getStatus() != StatusPedido.CONCLUIDO) {
                continue;
            }
            if (p.getCriadoEm() >= s && p.getCriadoEm() <= e) {
                total += p.getTotal();
            }
        }
        return total;
    }

    public int getTotalPedidosHoje() {
        long s = startOfToday();
        long e = endOfToday();
        int n = 0;
        for (Pedido p : pedidos) {
            if (p.getCriadoEm() >= s && p.getCriadoEm() <= e) {
                n++;
            }
        }
        return n;
    }

    public double getTotalDespesasHoje() {
        long s = startOfToday();
        long e = endOfToday();
        double t = 0;
        for (Despesa d : despesas) {
            if (d.getData() >= s && d.getData() <= e) {
                t += d.getValor();
            }
        }
        return t;
    }

    public double getLucroEstimadoHoje() {
        double vendas = getFaturamentoHoje();
        double margem = vendas * 0.38;
        return margem - getTotalDespesasHoje();
    }

    public List<Despesa> getDespesas() {
        List<Despesa> copy = new ArrayList<>(despesas);
        copy.sort(Comparator.comparingLong(Despesa::getData).reversed());
        return copy;
    }

    public void addDespesa(Despesa d) {
        if (d.getId() == null || d.getId().isEmpty()) {
            d.setId(id());
        }
        despesas.add(d);
    }

    public void entradaEstoque(String produtoId, int qtd) {
        if (qtd <= 0) {
            return;
        }
        Produto p = findProduto(produtoId);
        if (p != null) {
            p.setEstoque(p.getEstoque() + qtd);
        }
    }

    public void saidaEstoque(String produtoId, int qtd) {
        if (qtd <= 0) {
            return;
        }
        Produto p = findProduto(produtoId);
        if (p != null) {
            p.setEstoque(Math.max(0, p.getEstoque() - qtd));
        }
    }

    /**
     * Registra venda: cria pedido concluído, baixa estoque, atualiza ranking e histórico do cliente.
     */
    public Pedido registrarVenda(List<ItemPedido> itens, MetodoPagamento pagamento, String clienteIdOuNull) {
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("Carrinho vazio");
        }
        for (ItemPedido line : itens) {
            Produto stock = findProduto(line.getProdutoId());
            if (stock == null) {
                throw new IllegalStateException("Produto não encontrado: " + line.getNomeProduto());
            }
            if (stock.getEstoque() < line.getQuantidade()) {
                throw new IllegalStateException("Estoque insuficiente para " + stock.getNome());
            }
        }

        Pedido ped = new Pedido();
        ped.setPagamento(pagamento);
        ped.setStatus(StatusPedido.CONCLUIDO);
        ped.getItens().addAll(cloneLines(itens));

        Cliente cli = clienteIdOuNull != null ? findCliente(clienteIdOuNull) : null;
        if (cli != null) {
            ped.setClienteId(cli.getId());
            ped.setNomeCliente(cli.getNome());
            cli.getPedidoIds().add(ped.getId());
        } else {
            ped.setNomeCliente("Balcão");
        }

        for (ItemPedido line : itens) {
            Produto stock = findProduto(line.getProdutoId());
            stock.setEstoque(stock.getEstoque() - line.getQuantidade());
            bumpVendas(line.getProdutoId(), line.getQuantidade());
        }

        pedidos.add(ped);
        carrinhoLimpar();
        return ped;
    }

    private static List<ItemPedido> cloneLines(List<ItemPedido> itens) {
        List<ItemPedido> copy = new ArrayList<>();
        for (ItemPedido i : itens) {
            copy.add(new ItemPedido(i.getProdutoId(), i.getNomeProduto(), i.getQuantidade(), i.getPrecoUnitario()));
        }
        return copy;
    }

    public List<Produto> getProdutosEstoqueBaixo() {
        List<Produto> out = new ArrayList<>();
        for (Produto p : produtos) {
            if (p.getEstoque() <= ESTOQUE_BAIXO_LIMITE) {
                out.add(p);
            }
        }
        out.sort(Comparator.comparingInt(Produto::getEstoque));
        return out;
    }

    public Map<String, Integer> getVendasSnapshot() {
        return Collections.unmodifiableMap(new HashMap<>(vendasPorProduto));
    }

    public synchronized void carrinhoLimpar() {
        carrinhoQuantidades.clear();
    }

    public synchronized void carrinhoAdicionarUm(String produtoId) {
        if (produtoId == null) {
            return;
        }
        Integer cur = carrinhoQuantidades.get(produtoId);
        int next = (cur == null ? 0 : cur) + 1;
        carrinhoQuantidades.put(produtoId, next);
    }

    public synchronized void carrinhoDelta(String produtoId, int delta) {
        if (produtoId == null || delta == 0) {
            return;
        }
        Integer cur = carrinhoQuantidades.get(produtoId);
        int base = cur == null ? 0 : cur;
        int next = Math.max(0, base + delta);
        if (next == 0) {
            carrinhoQuantidades.remove(produtoId);
        } else {
            carrinhoQuantidades.put(produtoId, next);
        }
    }

    public synchronized List<CarrinhoLinha> getCarrinhoLinhas() {
        List<CarrinhoLinha> out = new ArrayList<>();
        for (Map.Entry<String, Integer> e : carrinhoQuantidades.entrySet()) {
            if (e.getValue() == null || e.getValue() <= 0) {
                continue;
            }
            Produto p = findProduto(e.getKey());
            if (p != null) {
                out.add(new CarrinhoLinha(p, e.getValue()));
            }
        }
        return out;
    }

    public synchronized double getCarrinhoTotal() {
        double t = 0;
        for (CarrinhoLinha l : getCarrinhoLinhas()) {
            t += l.produto.getPreco() * l.quantidade;
        }
        return t;
    }

    public synchronized int getCarrinhoTotalItens() {
        int n = 0;
        for (CarrinhoLinha l : getCarrinhoLinhas()) {
            n += l.quantidade;
        }
        return n;
    }
}
