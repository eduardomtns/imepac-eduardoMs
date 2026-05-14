package br.com.faculdade.appandroidstudio.sorveteria.ui.estoque;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

import br.com.faculdade.appandroidstudio.R;
import br.com.faculdade.appandroidstudio.databinding.DialogInputQtdBinding;
import br.com.faculdade.appandroidstudio.databinding.FragmentEstoqueBinding;
import br.com.faculdade.appandroidstudio.databinding.ItemEstoqueRowBinding;
import br.com.faculdade.appandroidstudio.sorveteria.data.SorveteriaRepository;
import br.com.faculdade.appandroidstudio.sorveteria.model.Produto;

public class EstoqueFragment extends Fragment {

    private FragmentEstoqueBinding binding;
    private SorveteriaRepository repo;
    private final EstoqueAdapter adapter = new EstoqueAdapter();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEstoqueBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = SorveteriaRepository.get();
        binding.recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recycler.setAdapter(adapter);
        recarregar();
    }

    private void recarregar() {
        List<Produto> baixos = repo.getProdutosEstoqueBaixo();
        binding.textAlerta.setText(baixos.size() + " produto(s) abaixo do mínimo (" + SorveteriaRepository.getEstoqueBaixoLimite() + ")");
        adapter.submit(repo.getProdutos());
    }

    private void promptQuantidade(boolean entrada, Produto p) {
        DialogInputQtdBinding d = DialogInputQtdBinding.inflate(getLayoutInflater());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(entrada ? R.string.estoque_entrada : R.string.estoque_saida)
                .setMessage(p.getNome())
                .setView(d.getRoot())
                .setPositiveButton(R.string.action_confirmar, (dialog, which) -> {
                    String txt = d.inputQtd.getText() == null ? "" : d.inputQtd.getText().toString().trim();
                    int q;
                    try {
                        q = Integer.parseInt(txt);
                    } catch (NumberFormatException ex) {
                        Toast.makeText(requireContext(), R.string.msg_qtd_invalida, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (q <= 0) {
                        Toast.makeText(requireContext(), R.string.msg_qtd_invalida, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (entrada) {
                        repo.entradaEstoque(p.getId(), q);
                    } else {
                        repo.saidaEstoque(p.getId(), q);
                    }
                    recarregar();
                })
                .setNegativeButton(R.string.action_cancelar, null)
                .show();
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

    private final class EstoqueAdapter extends RecyclerView.Adapter<EstoqueAdapter.Holder> {

        private final List<Produto> data = new ArrayList<>();

        void submit(List<Produto> list) {
            data.clear();
            data.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inf = LayoutInflater.from(parent.getContext());
            return new Holder(ItemEstoqueRowBinding.inflate(inf, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            Produto p = data.get(position);
            h.bind(p);
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        final class Holder extends RecyclerView.ViewHolder {
            private final ItemEstoqueRowBinding b;

            Holder(ItemEstoqueRowBinding b) {
                super(b.getRoot());
                this.b = b;
            }

            void bind(Produto p) {
                b.textNome.setText(p.getNome());
                b.textQtd.setText("Estoque: " + p.getEstoque());
                boolean baixo = p.getEstoque() <= SorveteriaRepository.getEstoqueBaixoLimite();
                int color = ContextCompat.getColor(b.getRoot().getContext(),
                        baixo ? R.color.sorvet_error : R.color.sorvet_text_muted);
                b.textQtd.setTextColor(color);
                b.btnEntrada.setOnClickListener(v -> EstoqueFragment.this.promptQuantidade(true, p));
                b.btnSaida.setOnClickListener(v -> EstoqueFragment.this.promptQuantidade(false, p));
            }
        }
    }
}
