package br.com.faculdade.appandroidstudio.sorveteria.ui.vendas;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import br.com.faculdade.appandroidstudio.R;
import br.com.faculdade.appandroidstudio.databinding.FragmentVendasBinding;
import br.com.faculdade.appandroidstudio.databinding.ItemProdutoPdvBinding;
import br.com.faculdade.appandroidstudio.sorveteria.data.SorveteriaRepository;
import br.com.faculdade.appandroidstudio.sorveteria.model.Categoria;
import br.com.faculdade.appandroidstudio.sorveteria.model.Produto;
import br.com.faculdade.appandroidstudio.sorveteria.ui.util.UiUtils;

/**
 * Catálogo para venda (busca, categorias, paginação, adicionar ao carrinho compartilhado).
 */
public class VendasFragment extends Fragment {

    private static final int ITENS_POR_PAGINA = 6;

    private FragmentVendasBinding binding;
    private SorveteriaRepository repo;
    private String categoriaFiltro = null;
    private int paginaAtual = 1;
    private final ProdutoAdapter produtoAdapter = new ProdutoAdapter(this::onAdicionar);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentVendasBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = SorveteriaRepository.get();

        binding.recyclerProdutos.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerProdutos.setAdapter(produtoAdapter);

        montarChipsCategoria();

        binding.inputBusca.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                paginaAtual = 1;
                atualizarListaProdutos();
            }
        });

        binding.btnPaginaAnterior.setOnClickListener(v -> {
            if (paginaAtual > 1) {
                paginaAtual--;
                atualizarListaProdutos();
            }
        });

        binding.btnPaginaProxima.setOnClickListener(v -> {
            if (binding.btnPaginaProxima.isEnabled()) {
                paginaAtual++;
                atualizarListaProdutos();
            }
        });

        atualizarListaProdutos();
    }

    private void montarChipsCategoria() {
        ChipGroup group = binding.chipCategorias;
        group.removeAllViews();
        group.setSingleSelection(true);

        Chip todas = criarChipCategoria(getString(R.string.pdv_categoria_todas), "ALL");
        group.addView(todas);

        for (String cat : Categoria.todas()) {
            group.addView(criarChipCategoria(cat, cat));
        }

        group.setOnCheckedChangeListener((g, checkedId) -> {
            if (checkedId == View.NO_ID) {
                return;
            }
            Chip selected = g.findViewById(checkedId);
            if (selected == null || selected.getTag() == null) {
                return;
            }
            String tag = String.valueOf(selected.getTag());
            categoriaFiltro = "ALL".equals(tag) ? null : tag;
            paginaAtual = 1;
            atualizarListaProdutos();
        });

        group.check(todas.getId());
    }

    private Chip criarChipCategoria(CharSequence label, String tag) {
        ContextThemeWrapper themed = new ContextThemeWrapper(requireContext(), R.style.Widget_Sorveteria_Chip);
        Chip chip = new Chip(themed, null, R.style.Widget_Sorveteria_Chip);
        chip.setText(label);
        chip.setTag(tag);
        chip.setCheckable(true);
        chip.setId(View.generateViewId());
        return chip;
    }

    private void onAdicionar(String produtoId) {
        repo.carrinhoAdicionarUm(produtoId);
        Toast.makeText(requireContext(), R.string.toast_item_carrinho, Toast.LENGTH_SHORT).show();
    }

    private void atualizarListaProdutos() {
        String q = binding.inputBusca.getText() == null ? "" : binding.inputBusca.getText().toString();
        SorveteriaRepository.PaginaProdutos pagina = repo.buscarProdutosPaginados(
                q, categoriaFiltro, paginaAtual, ITENS_POR_PAGINA);
        paginaAtual = pagina.paginaAtual;
        produtoAdapter.submit(pagina.itens);
        atualizarControlesPaginacao(pagina);
    }

    private void atualizarControlesPaginacao(SorveteriaRepository.PaginaProdutos pagina) {
        binding.textPaginaInfo.setText(
                getString(R.string.pdv_pagina_info, pagina.paginaAtual, pagina.totalPaginas));
        binding.btnPaginaAnterior.setEnabled(pagina.paginaAtual > 1);
        binding.btnPaginaProxima.setEnabled(pagina.paginaAtual < pagina.totalPaginas);
        boolean mostrarBarra = pagina.totalItens > ITENS_POR_PAGINA
                || pagina.totalPaginas > 1;
        binding.barPaginacao.setVisibility(mostrarBarra ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        atualizarListaProdutos();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private interface ProdutoClick {
        void onAdd(String produtoId);
    }

    private static final class ProdutoAdapter extends RecyclerView.Adapter<ProdutoAdapter.Holder> {

        private final List<Produto> data = new ArrayList<>();
        private final ProdutoClick click;

        ProdutoAdapter(ProdutoClick click) {
            this.click = click;
        }

        void submit(List<Produto> list) {
            data.clear();
            data.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inf = LayoutInflater.from(parent.getContext());
            return new Holder(ItemProdutoPdvBinding.inflate(inf, parent, false), click);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            h.bind(data.get(position));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static final class Holder extends RecyclerView.ViewHolder {
            private final ItemProdutoPdvBinding b;
            private final ProdutoClick click;

            Holder(ItemProdutoPdvBinding b, ProdutoClick click) {
                super(b.getRoot());
                this.b = b;
                this.click = click;
            }

            void bind(Produto p) {
                b.textNome.setText(p.getNome());
                b.textMeta.setText(p.getCategoria() + " · Estoque " + p.getEstoque());
                b.textPreco.setText(UiUtils.formatMoney(p.getPreco()));
                b.btnAdd.setOnClickListener(v -> click.onAdd(p.getId()));
            }
        }
    }
}
