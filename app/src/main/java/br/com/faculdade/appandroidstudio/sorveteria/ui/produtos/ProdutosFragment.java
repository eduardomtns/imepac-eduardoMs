package br.com.faculdade.appandroidstudio.sorveteria.ui.produtos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.com.faculdade.appandroidstudio.R;
import br.com.faculdade.appandroidstudio.databinding.DialogFormProdutoBinding;
import br.com.faculdade.appandroidstudio.databinding.FragmentProdutosBinding;
import br.com.faculdade.appandroidstudio.databinding.ItemProdutoAdminBinding;
import br.com.faculdade.appandroidstudio.sorveteria.data.SorveteriaRepository;
import br.com.faculdade.appandroidstudio.sorveteria.model.Categoria;
import br.com.faculdade.appandroidstudio.sorveteria.model.Produto;
import br.com.faculdade.appandroidstudio.sorveteria.ui.util.UiUtils;

public class ProdutosFragment extends Fragment {

    private FragmentProdutosBinding binding;
    private SorveteriaRepository repo;
    private final AdminAdapter adapter = new AdminAdapter();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProdutosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = SorveteriaRepository.get();
        binding.recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recycler.setAdapter(adapter);

        binding.fabAdd.setOnClickListener(v -> abrirFormulario(null));
        adapter.setOnEdit(this::abrirFormulario);
        adapter.setOnDelete(this::confirmarExcluir);

        recarregar();
    }

    private void recarregar() {
        adapter.submit(repo.getProdutos());
    }

    private void abrirFormulario(@Nullable Produto existente) {
        DialogFormProdutoBinding d = DialogFormProdutoBinding.inflate(getLayoutInflater());
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, Categoria.todas());
        d.spinnerCategoria.setAdapter(catAdapter);

        if (existente != null) {
            d.inputNome.setText(existente.getNome());
            d.inputPreco.setText(formatDouble(existente.getPreco()));
            d.inputEstoque.setText(String.valueOf(existente.getEstoque()));
            d.inputImagem.setText(existente.getImagemUri() == null ? "" : existente.getImagemUri());
            int idx = indexOfCategoria(existente.getCategoria());
            d.spinnerCategoria.setSelection(Math.max(0, idx));
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(existente == null ? R.string.produtos_novo : R.string.produtos_editar)
                .setView(d.getRoot())
                .setPositiveButton(R.string.action_salvar, (dialog, which) -> {
                    String nome = safeText(d.inputNome.getText());
                    String precoTxt = safeText(d.inputPreco.getText());
                    String estTxt = safeText(d.inputEstoque.getText());
                    if (nome.isEmpty() || precoTxt.isEmpty() || estTxt.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.msg_erro_generico, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    double preco;
                    int est;
                    try {
                        preco = Double.parseDouble(precoTxt.replace(",", "."));
                        est = Integer.parseInt(estTxt);
                    } catch (NumberFormatException ex) {
                        Toast.makeText(requireContext(), R.string.msg_erro_generico, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String cat = Categoria.todas()[d.spinnerCategoria.getSelectedItemPosition()];
                    String img = safeText(d.inputImagem.getText());

                    Produto p = existente != null ? existente : new Produto();
                    if (existente != null) {
                        p.setId(existente.getId());
                    }
                    p.setNome(nome);
                    p.setPreco(preco);
                    p.setEstoque(est);
                    p.setCategoria(cat);
                    p.setImagemUri(img.isEmpty() ? null : img);
                    repo.salvarProduto(p);
                    recarregar();
                })
                .setNegativeButton(R.string.action_cancelar, null)
                .show();
    }

    private static int indexOfCategoria(String categoria) {
        String[] todas = Categoria.todas();
        for (int i = 0; i < todas.length; i++) {
            if (todas[i].equalsIgnoreCase(categoria)) {
                return i;
            }
        }
        return 0;
    }

    private void confirmarExcluir(Produto p) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.produtos_excluir)
                .setMessage(p.getNome())
                .setPositiveButton(R.string.action_confirmar, (d, w) -> {
                    repo.removerProduto(p.getId());
                    recarregar();
                })
                .setNegativeButton(R.string.action_cancelar, null)
                .show();
    }

    private static String safeText(CharSequence s) {
        return s == null ? "" : s.toString().trim();
    }

    private static String formatDouble(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    @Override
    public void onResume() {
        super.onResume();
        recarregar();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private interface OnProdutoAction {
        void on(Produto p);
    }

    private final class AdminAdapter extends RecyclerView.Adapter<AdminAdapter.Holder> {

        private final List<Produto> data = new ArrayList<>();
        private OnProdutoAction onEdit;
        private OnProdutoAction onDelete;

        void setOnEdit(OnProdutoAction onEdit) {
            this.onEdit = onEdit;
        }

        void setOnDelete(OnProdutoAction onDelete) {
            this.onDelete = onDelete;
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
            return new Holder(ItemProdutoAdminBinding.inflate(inf, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            Produto p = data.get(position);
            h.bind(p, onEdit, onDelete);
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        final class Holder extends RecyclerView.ViewHolder {
            private final ItemProdutoAdminBinding b;

            Holder(ItemProdutoAdminBinding b) {
                super(b.getRoot());
                this.b = b;
            }

            void bind(Produto p, OnProdutoAction edit, OnProdutoAction del) {
                b.textNome.setText(p.getNome());
                b.textCategoria.setText(p.getCategoria());
                b.textPreco.setText(UiUtils.formatMoney(p.getPreco()));
                b.textEstoque.setText("Estoque " + p.getEstoque());
                boolean baixo = p.getEstoque() <= SorveteriaRepository.getEstoqueBaixoLimite();
                int color = ContextCompat.getColor(b.getRoot().getContext(),
                        baixo ? R.color.sorvet_error : R.color.sorvet_primary);
                b.textEstoque.getBackground().mutate().setTint(color);
                b.btnEditar.setOnClickListener(v -> {
                    if (edit != null) {
                        edit.on(p);
                    }
                });
                b.btnExcluir.setOnClickListener(v -> {
                    if (del != null) {
                        del.on(p);
                    }
                });
            }
        }
    }
}
